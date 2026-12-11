package frc.team449.auto
import com.ctre.phoenix6.swerve.SwerveRequest
import edu.wpi.first.math.controller.PIDController
import edu.wpi.first.math.kinematics.ChassisSpeeds
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.Commands
import edu.wpi.first.wpilibj2.command.WaitCommand
import frc.robot.lib.BLine.FollowPath
import frc.robot.lib.BLine.Path
import frc.team449.subsystems.drive.DriveSubsystem
import frc.team449.subsystems.elevator.ElevatorSubsystem
import org.littletonrobotics.junction.Logger
import org.littletonrobotics.junction.networktables.LoggedDashboardChooser

class BLineRoutines(
    private val drive: DriveSubsystem,
    private val elevator: ElevatorSubsystem
) {
    private val translationController = PIDController(0.0, 0.0, 0.0)
    private val rotationController = PIDController(0.0, 0.0, 0.0)
    private val crossTrackController = PIDController(0.0, 0.0, 0.0)

    private val applySpeedsRequest = SwerveRequest.ApplyRobotSpeeds()

    private val baseBuilder =
        FollowPath.Builder(
            drive,
            drive::pose,
            drive::robotRelativeSpeeds,
            { speeds: ChassisSpeeds ->
                drive.setControl(applySpeedsRequest.withSpeeds(speeds))
            },
            translationController,
            rotationController,
            crossTrackController
        ).withDefaultShouldFlip()

    fun registerEventTriggers() {
        FollowPath.registerEventTrigger("deploy and start intake", Commands.none()) // deploy and start rollers
        FollowPath.registerEventTrigger("stop intake rollers", Commands.none()) // stop intake rollers
        FollowPath.registerEventTrigger("oven pos", Commands.none()) //go into oven pos
        FollowPath.registerEventTrigger("outtake", Commands.none()) //outtake
        FollowPath.registerEventTrigger("put up intake", Commands.none()) //set intake to default pos
        FollowPath.registerEventTrigger("ramp pos", Commands.none()) //go into ramp pos
        FollowPath.registerEventTrigger("start intake", Commands.none())// run intake rollers

    }

    fun logFollowPath() {
        FollowPath.setPoseLoggingConsumer { pair ->
            Logger.recordOutput(pair.first, pair.second)
        }

        FollowPath.setTranslationListLoggingConsumer { pair ->
            Logger.recordOutput(pair.first, *pair.second)
        }

        FollowPath.setDoubleLoggingConsumer {
                pair ->
            Logger.recordOutput(pair.first, pair.second)
        }
        FollowPath.setBooleanLoggingConsumer {
                pair ->
            Logger.recordOutput(pair.first, pair.second)
        }
    }

    init {
        logFollowPath()
        registerEventTriggers()
    }

    private fun carrotCakeOptimizer(mirror: Boolean): Command {
        val standardBuilder = baseBuilder.withShouldMirror { mirror }
        val resetBuilder = baseBuilder.withPoseReset(drive::resetOdometry).withShouldMirror { mirror }

        return Commands.sequence(
            resetBuilder.build(Path("startToIntakeCarrot.json")), //deploy intake and begin rollers
            standardBuilder.build(Path("carrotToOven.json")), //stop rollers and go into oven pos
            // outtake in oven w/ wait command of about 2 seconds           outtake into oven
            standardBuilder.build(Path("ovenToRamp.json")), //stop outtaking, go into ramp position, begin intaking
            standardBuilder.build(Path("rampToTable.json")) //stop intaking, return to default pos
        )
    }

    private fun carrotCake3OutOf4(mirror: Boolean): Command {
        val standardBuilder = baseBuilder.withShouldMirror { mirror }
        val resetBuilder = baseBuilder.withPoseReset(drive::resetOdometry).withShouldMirror { mirror }

        return Commands.sequence(
            resetBuilder.build(Path("startToIntakeCarrot.json")), //deploy intake and begin rollers
            standardBuilder.build(Path("carrotToOven.json")), //stop rollers and go into oven pos
            // outtake in oven w/ wait command of about 2 seconds           outtake into oven
            WaitCommand(2.0),
            standardBuilder.build(Path("ovenToRamp.json")),  //stop outtaking, go ihto ramp position, begin intaking
        )
    }

    private fun partnerWorkAround(mirror: Boolean): Command {
        val standardBuilder = baseBuilder.withShouldMirror{ mirror }
        val resetBuilder = baseBuilder.withPoseReset(drive::resetOdometry).withShouldMirror{mirror}

        return Commands.sequence(
            resetBuilder.build(Path("4startToFartherCarrot.json")),
            standardBuilder.build(Path("4FartherCarrotToWait.json")),
            WaitCommand(4.5),
            standardBuilder.build(Path("4WaitToOven.json")),
            //outtake command
        )
    }

    private fun justTaxiAndPlayD(mirror: Boolean): Command {
        val resetBuilder = baseBuilder.withPoseReset(drive::resetOdometry).withShouldMirror { mirror }

        return Commands.sequence(
            resetBuilder.build(Path("taxiToPlay.json"))
        )
    }

    fun createAutoChooser(autoChooser: LoggedDashboardChooser<Command>) {
        autoChooser.addOption("(B) Carrot Cake Optimizer!", carrotCakeOptimizer(true))
        autoChooser.addOption("(R) Carrot Cake Optimizer!", carrotCakeOptimizer(false))
        autoChooser.addOption("(B) Carrot Cake Without Table", carrotCake3OutOf4(true))
        autoChooser.addOption("(R) Carrot Cake Without Table", carrotCake3OutOf4(false))
        autoChooser.addOption("(B) Partner Workaround", partnerWorkAround(true))
        autoChooser.addOption("(R) Partner Workaround", partnerWorkAround(false))
        autoChooser.addOption("(B) Taxi + defense", justTaxiAndPlayD(true))
        autoChooser.addOption("(R) Taxi + defense", justTaxiAndPlayD(false))
        autoChooser.addOption("Do nothing", Commands.none())
    }
}

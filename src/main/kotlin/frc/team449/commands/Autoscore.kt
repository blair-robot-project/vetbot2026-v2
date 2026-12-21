package frc.team449.commands

import com.ctre.phoenix6.swerve.SwerveModule
import com.ctre.phoenix6.swerve.SwerveRequest
import com.pathplanner.lib.config.PIDConstants
import com.pathplanner.lib.config.RobotConfig
import com.pathplanner.lib.controllers.PPHolonomicDriveController
import com.pathplanner.lib.path.GoalEndState
import com.pathplanner.lib.path.PathConstraints
import com.pathplanner.lib.path.PathPlannerPath
import com.pathplanner.lib.pathfinding.LocalADStar
import com.pathplanner.lib.trajectory.PathPlannerTrajectory
import com.pathplanner.lib.trajectory.PathPlannerTrajectoryState
import edu.wpi.first.math.controller.PIDController
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.kinematics.ChassisSpeeds
import edu.wpi.first.wpilibj.Timer
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.CommandScheduler
import frc.team449.Constants
import frc.team449.RobotContainer
import frc.team449.subsystem.drive.DriveSubsystem
import org.littletonrobotics.junction.Logger
import kotlin.collections.mutableListOf
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

class Autoscore(
    val robotContainer: RobotContainer,
    val setpoint: Pose2d
) : Command() {

    var path: PathPlannerPath? = null
    var trajectory: PathPlannerTrajectory? = null

    val timer = Timer()
    var startTime = 0.0

    var pathSpeeds = ChassisSpeeds()

    var desiredX = 0.0
    var desiredY = 0.0
    var desiredOmega = 0.0

    val pathController = PPHolonomicDriveController(
        PIDConstants(1.0, 0.0, 0.0),
        PIDConstants(0.0, 0.0, 0.0))

    val swerveRequest = SwerveRequest.RobotCentric()
        .withDriveRequestType(SwerveModule.DriveRequestType.Velocity)

    val xPIDController = PIDController(5.0, 0.0, 0.0)
    val yPIDController = PIDController(5.0, 0.0, 0.0)
    val omegaPIDController = PIDController(3.5, 0.0, 0.0)

    override fun initialize() {
        addRequirements(robotContainer.drive)
        robotContainer.adStar.setStartPosition(robotContainer.drive.pose.translation)
        robotContainer.adStar.setGoalPosition(setpoint.translation)

        xPIDController.setpoint = setpoint.x
        yPIDController.setpoint = setpoint.y
        omegaPIDController.setpoint = setpoint.rotation.radians
        omegaPIDController.enableContinuousInput(-Math.PI, Math.PI)

        println("starting autoscore, current pose: ${robotContainer.drive.pose}, target: ${setpoint}")

        timer.restart()
    }

    override fun execute() {
        if (robotContainer.drive.pose.translation.getDistance(setpoint.translation) > 0.1) {
            //robotContainer.adStar.setStartPosition(robotContainer.drive.pose.translation)
            Logger.recordOutput("Autoscore/IsPathNull", path == null)
            Logger.recordOutput("Autoscore/IsTrajectoryNull", trajectory == null)
            Logger.recordOutput("Autoscore/NewPathAvailable", robotContainer.adStar.isNewPathAvailable)
            if (robotContainer.adStar.isNewPathAvailable) {
                //robotContainer.adStar.setStartPosition(robotContainer.drive.pose.translation)
                path = robotContainer.adStar.getCurrentPath(
                    PathConstraints(
                        Constants.DriveConstants.MAX_LINEAR_SPEED_METERS_PER_SEC/2,
                        Constants.DriveConstants.MAX_LINEAR_SPEED_METERS_PER_SEC/2,
                        Constants.DriveConstants.MAX_ANGULAR_SPEED_RADS_PER_SEC,
                        Constants.DriveConstants.MAX_ANGULAR_SPEED_RADS_PER_SEC
                    ),
                    GoalEndState(0.0, setpoint.rotation)
                )

                if (path != null) {
                    trajectory = path!!.generateTrajectory(
                        robotContainer.drive.fieldRelativeSpeeds,
                        robotContainer.drive.pose.rotation,
                        RobotConfig.fromGUISettings()
                    )
                    if (trajectory != null) {
                        //startTime = trajectory!!.initialState.timeSeconds
                        startTime = timer.get()
                    }
                }
            }

            if (trajectory != null) {
                val poses = mutableListOf<Pose2d>()
                for (state in trajectory!!.states) {
                    poses.add(state.pose)
                }

                Logger.recordOutput("Autoscore/States", *poses.toTypedArray())

                Logger.recordOutput("Autoscore/ExpectedTime", trajectory!!.totalTimeSeconds)
                val currentState = trajectory!!.sample(timer.get() - startTime)
                Logger.recordOutput("Autoscore/CurrentStatePose", currentState.pose)
                Logger.recordOutput("Autoscore/Time", timer.get() - startTime)



                pathSpeeds = pathController.calculateRobotRelativeSpeeds(robotContainer.drive.pose, currentState)


                desiredX = pathSpeeds.vxMetersPerSecond
                desiredY = pathSpeeds.vyMetersPerSecond
                desiredOmega = omegaPIDController.calculate(robotContainer.drive.pose.rotation.radians)

                combineSpeeds()

                Logger.recordOutput("Autoscore/DesiredX", desiredX)
                Logger.recordOutput("Autoscore/DesiredY", desiredY)
                Logger.recordOutput("Autoscore/DesiredOmega", desiredOmega)
                Logger.recordOutput("Autoscore/Trajectory setpoint", trajectory!!.endState.pose)
            }
            Logger.recordOutput("Autoscore/Stage", "Pathfinding")
        }

        else {
            val pidX = xPIDController.calculate(robotContainer.drive.pose.translation.x)
            val pidY = yPIDController.calculate(robotContainer.drive.pose.translation.y)
            val pidOmega = 0.0
                //omegaPIDController.calculate(robotContainer.drive.pose.rotation.radians)
            val fieldSpeeds = ChassisSpeeds(pidX, pidY, pidOmega)
            val robotSpeeds = ChassisSpeeds.fromFieldRelativeSpeeds(fieldSpeeds, robotContainer.drive.pose.rotation)

            desiredX = robotSpeeds.vxMetersPerSecond
            desiredY = robotSpeeds.vyMetersPerSecond
            desiredOmega = 0.0
                //robotSpeeds.omegaRadiansPerSecond

            Logger.recordOutput("Autoscore/Stage", "PID")
        }

        robotContainer.drive.setControl(
            swerveRequest
                .withVelocityX(desiredX)
                .withVelocityY(desiredY)
                .withRotationalRate(desiredOmega)
        )

        Logger.recordOutput("Autoscore/DistToSetpoint", robotContainer.drive.pose.translation.getDistance(setpoint.translation))
    }

    override fun isFinished(): Boolean {
        return robotContainer.drive.pose.translation.getDistance(setpoint.translation) < 0.05
                //&& abs(robotContainer.drive.pose.rotation.radians - setpoint.rotation.radians) < 0.05
    }

    override fun end(interrupted: Boolean) {
        println("autoscore command finished!!")
    }

    fun combineSpeeds() {
        val controllerX = robotContainer.driveController.leftX
        val controllerY = robotContainer.driveController.leftY
        val controllerOmega = robotContainer.driveController.rightX

        if (controllerX>0.1 || controllerY>0.1) {
            robotContainer.adStar.setStartPosition(robotContainer.drive.pose.translation)
        }

        val fieldSpeeds = ChassisSpeeds(controllerX, controllerY, controllerOmega)
        val robotSpeeds = ChassisSpeeds.fromFieldRelativeSpeeds(fieldSpeeds, robotContainer.drive.pose.rotation)

        desiredX += robotSpeeds.vxMetersPerSecond * 3 // this technically goes above the max speed; jst for demo purposes?
        desiredY += robotSpeeds.vyMetersPerSecond * 3
        desiredOmega += robotSpeeds.omegaRadiansPerSecond.pow(2)*sign(robotSpeeds.omegaRadiansPerSecond) * 2
    }
}

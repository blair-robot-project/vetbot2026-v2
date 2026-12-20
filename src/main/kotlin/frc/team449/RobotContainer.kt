package frc.team449
import com.pathplanner.lib.pathfinding.LocalADStar
import edu.wpi.first.math.geometry.Pose3d
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.PrintCommand
import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.Constants.Mode
import frc.team449.Constants.VisionConstants
import frc.team449.commands.AutoAuto
import frc.team449.generated.TunerConstants
import frc.team449.subsystem.RobotActions
import frc.team449.subsystem.drive.DriveIO
import frc.team449.subsystem.drive.DriveIOHardware
import frc.team449.subsystem.drive.DriveIOSim
import frc.team449.subsystem.drive.DriveSubsystem
import frc.team449.subsystem.elevator.ElevatorIO
import frc.team449.subsystem.elevator.ElevatorIOHardware
import frc.team449.subsystem.elevator.ElevatorIOSim
import frc.team449.subsystem.elevator.ElevatorSubsystem
import frc.team449.subsystem.intake.IntakeIO
import frc.team449.subsystem.intake.IntakeIOHardware
import frc.team449.subsystem.intake.IntakeIOSim
import frc.team449.subsystem.intake.IntakeSubsystem
import frc.team449.subsystem.manip.ManipIO
import frc.team449.subsystem.manip.ManipIOHardware
import frc.team449.subsystem.manip.ManipIOSim
import frc.team449.subsystem.manip.ManipSubsystem
import frc.team449.subsystem.vision.QuestNav
import frc.team449.subsystem.vision.VisionIOPhoton
import frc.team449.subsystem.vision.VisionSubsystem

object RobotContainer {
    val driveController = CommandXboxController(0)
    var autonomousCommand: Command = PrintCommand("If you see this, you probably didn't run an auto.")

    val adStar = LocalADStar()
    val autoauto = AutoAuto()

    val drive: DriveSubsystem =
        DriveSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    DriveIOHardware(
                        TunerConstants.DrivetrainConstants,
                        arrayOf(
                            TunerConstants.FrontLeft,
                            TunerConstants.FrontRight,
                            TunerConstants.BackLeft,
                            TunerConstants.BackRight,
                        ),
                    )
                }

                Mode.SIM -> {
                    DriveIOSim(
                        TunerConstants.DrivetrainConstants,
                        arrayOf(
                            TunerConstants.FrontLeft,
                            TunerConstants.FrontRight,
                            TunerConstants.BackLeft,
                            TunerConstants.BackRight,
                        ),
                    )
                }

                Mode.REPLAY -> {
                    object : DriveIO {}
                }
            },
        )

    val questNav: QuestNav =
        QuestNav(
            drive::addVisionMeasurement,
            VisionConstants.ROBOT_QUESTNAV,
        )

    val vision: VisionSubsystem =
        VisionSubsystem(
            drive::addVisionMeasurement,
            { questNav.isTracking },
            VisionIOPhoton(
                VisionConstants.CAMERA_ONE_NAME,
                VisionConstants.ROBOT_TO_CAMERA_ONE.minus(Pose3d.kZero),
            ),
            VisionIOPhoton(
                VisionConstants.CAMERA_TWO_NAME,
                VisionConstants.ROBOT_TO_CAMERA_TWO.minus(Pose3d.kZero),
            )
        )

    val intake: IntakeSubsystem =
        IntakeSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    IntakeIOHardware()
                }

                Mode.SIM -> {
                    IntakeIOSim()
                }

                Mode.REPLAY -> {
                    object : IntakeIO {}
                }
            },
        )

    val manipulator: ManipSubsystem =
        ManipSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    ManipIOHardware()
                }

                Mode.SIM -> {
                    ManipIOSim()
                }

                Mode.REPLAY -> {
                    object : ManipIO {}
                }
            },
        )

    val elevator: ElevatorSubsystem =
        ElevatorSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    ElevatorIOHardware()
                }

                Mode.SIM -> {
                    ElevatorIOSim()
                }

                Mode.REPLAY -> {
                    object : ElevatorIO {}
                }
            },
        )

    val bindings: Bindings = Bindings(this)
    val actions = RobotActions(this)
//    val autoChooser = LoggedDashboardChooser<Command>("Auto Routines")
//    val autoRoutines = BLineRoutines(drive, intake)
}

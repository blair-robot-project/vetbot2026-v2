package frc.team449
import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.Constants.Mode
import frc.team449.Constants.VisionConstants
import frc.team449.generated.TunerConstants
import frc.team449.subsystems.drive.DriveIO
import frc.team449.subsystems.drive.DriveIOHardware
import frc.team449.subsystems.drive.DriveIOSim
import frc.team449.subsystems.drive.DriveSubsystem
import frc.team449.subsystems.vision.QuestNav
import frc.team449.subsystems.vision.VisionIOPhotonSim
import frc.team449.subsystems.vision.VisionSubsystem
import frc.team449.subsystems.elevator.ElevatorIO
import frc.team449.subsystems.elevator.ElevatorIOHardware
import frc.team449.subsystems.elevator.ElevatorIOSim
import frc.team449.subsystems.elevator.ElevatorSubsystem
import frc.team449.subsystems.intake.IntakeSubsystem
import frc.team449.subsystems.intake.IntakeIO
import frc.team449.subsystems.intake.IntakeIOHardware
import frc.team449.subsystems.intake.IntakeIOSim
import frc.team449.subsystems.manip.ManipIOSubsystem
import frc.team449.subsystems.manip.ManipIOSim
import frc.team449.subsystems.manip.ManipIO
import frc.team449.subsystems.manip.ManipIOHardware

object RobotContainer {
    val driveController = CommandXboxController(0)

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
            VisionIOPhotonSim(
                VisionConstants.CAMERA_ONE_NAME,
                VisionConstants.ROBOT_TO_CAMERA_ONE,
                { drive.pose },
            ),
            VisionIOPhotonSim(
                VisionConstants.CAMERA_TWO_NAME,
                VisionConstants.ROBOT_TO_CAMERA_TWO,
                { drive.pose },
            ),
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

    val manipulator: ManipIOSubsystem =
        ManipIOSubsystem(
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
}

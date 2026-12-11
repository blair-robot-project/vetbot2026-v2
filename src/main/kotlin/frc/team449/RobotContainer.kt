package frc.team449

import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.Constants.Mode
import frc.team449.generated.TunerConstants
import frc.team449.subsystems.auto.BLineRoutines
import frc.team449.subsystems.drive.DriveIO
import frc.team449.subsystems.drive.DriveIOHardware
import frc.team449.subsystems.drive.DriveIOSim
import frc.team449.subsystems.drive.DriveSubsystem
import frc.team449.subsystems.elevator.ElevatorIO
import frc.team449.subsystems.elevator.ElevatorIOHardware
import frc.team449.subsystems.elevator.ElevatorIOSim
import frc.team449.subsystems.elevator.ElevatorSubsystem
import frc.team449.subsystems.intake.IntakeIO
import frc.team449.subsystems.intake.IntakeIOHardware
import frc.team449.subsystems.intake.IntakeIOSim
import frc.team449.subsystems.intake.IntakeSubsystem
import frc.team449.subsystems.manip.ManipIO
import frc.team449.subsystems.manip.ManipIOHardware
import frc.team449.subsystems.manip.ManipIOSim
import frc.team449.subsystems.manip.ManipIOSubsystem
import org.littletonrobotics.junction.networktables.LoggedDashboardChooser
import frc.team449.subsystems.intake.IntakeIO
import frc.team449.subsystems.intake.IntakeIOHardware
import frc.team449.subsystems.intake.IntakeIOSim
import frc.team449.subsystems.intake.IntakeSubsystem
import frc.team449.subsystems.manip.ManipIO
import frc.team449.subsystems.manip.ManipIOHardware
import frc.team449.subsystems.manip.ManipIOSim
import frc.team449.subsystems.manip.ManipIOSubsystem

object RobotContainer {
    val driveController: CommandXboxController = CommandXboxController(0)

    val intake: IntakeSubsystem = IntakeSubsystem(
        when (Constants.CURRENT_MODE) {
            Constants.Mode.REAL -> {
                IntakeIOHardware()
            }

            Constants.Mode.SIM -> {
                IntakeIOSim()
            }

            Constants.Mode.REPLAY -> {
                object : IntakeIO {}
            }
        }
    )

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
            }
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

    val bindings = Bindings(this)
    val autoRoutines = BLineRoutines(drive, intake) // or a list of all the other subsystems?
    val autoChooser = LoggedDashboardChooser<Command>("Auto Routines")
}

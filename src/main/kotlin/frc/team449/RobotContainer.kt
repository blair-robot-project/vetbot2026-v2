package frc.team449

import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.Constants.Mode
import frc.team449.generated.TunerConstants
import frc.team449.subsystems.drive.DriveIO
import frc.team449.subsystems.drive.DriveIOHardware
import frc.team449.subsystems.drive.DriveIOSim
import frc.team449.subsystems.drive.DriveSubsystem
import frc.team449.subsystems.elevator.ElevatorIO
import frc.team449.subsystems.elevator.ElevatorIOHardware
import frc.team449.subsystems.elevator.ElevatorIOSim
import frc.team449.subsystems.elevator.ElevatorSubsystem
import edu.wpi.first.wpilibj2.command.Command
import first.robot.auto.BLineRoutines
import org.littletonrobotics.junction.networktables.LoggedDashboardChooser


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

    val bindings = Bindings(this)
    val autoRoutines = BLineRoutines(DriveSubsystem, robotActions) //or a list of all the other subsystems?
    val autoChooser = LoggedDashboardChooser<Command>("Auto Routines")

}

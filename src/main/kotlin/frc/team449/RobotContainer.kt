package frc.team449

import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.subsystems.elevator.ElevatorIO
import frc.team449.subsystems.elevator.ElevatorIOHardware
import frc.team449.subsystems.elevator.ElevatorIOSim
import frc.team449.subsystems.elevator.ElevatorSubsystem
import frc.team449.Constants.Mode

object RobotContainer {
    val driverController: CommandXboxController = CommandXboxController(0)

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

}

package frc.team449

import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.intake.IntakeIOHardware
import frc.team449.intake.IntakeIOSim
import frc.team449.intake.IntakeSubsystem
import frc.team449.intake.IntakeIO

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


    val bindings = Bindings(this)
}

package frc.team449

import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.intake.IntakeIOSim
import frc.team449.intake.IntakeSubsystem

object RobotContainer {
    val driveController: CommandXboxController = CommandXboxController(0)

    val intake: IntakeSubsystem = IntakeSubsystem(IntakeIOSim())

    val bindings = Bindings(this)
}

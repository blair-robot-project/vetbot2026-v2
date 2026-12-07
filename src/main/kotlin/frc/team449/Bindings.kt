package frc.team449
import edu.wpi.first.wpilibj2.command.button.Trigger
import frc.team449.commands.SwerveRequestCommand
import kotlin.math.abs

class Bindings(
    val robotContainer: RobotContainer
) {
    val driver = robotContainer.driveController

    val joysticksMovedPastDeadband: Trigger =
        Trigger {
            abs(driver.leftY) > Constants.DriveConstants.INTERRUPT_DEADBAND ||
                abs(driver.leftX) > Constants.DriveConstants.INTERRUPT_DEADBAND ||
                abs(driver.rightX) > Constants.DriveConstants.INTERRUPT_DEADBAND
        }
            .debounce(0.1)

    fun setDefaultCommands() {
        robotContainer.drive.defaultCommand =
            SwerveRequestCommand(
                robotContainer.drive,
                { -driver.leftY },
                { -driver.leftX },
                { -driver.rightX },
            )
    }

    fun bindControls() {
        driver
            .a()
            .onTrue(
                robotContainer.drive
                    .xLock()
                    .until(joysticksMovedPastDeadband),
            )
        driver
            .b()
            .onTrue(
                robotContainer.elevator.moveElevator(0.982)
            ).onFalse(
                robotContainer.elevator.moveElevator(0.0)
            )
        driver
            .a()
            .onTrue(
                robotContainer.manipulator.setWristPosition(Math.PI / 2)
            ).onFalse(
                robotContainer.manipulator.setWristPosition(0.0)
            )
    }
}

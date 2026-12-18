package frc.team449
import edu.wpi.first.math.geometry.Rotation2d
import edu.wpi.first.wpilibj2.command.button.Trigger
import frc.team449.Constants.PantryLevel
import frc.team449.RobotContainer.actions
import frc.team449.commands.SwerveRequestCommand
import kotlin.math.abs

class Bindings(
    val robotContainer: RobotContainer,
) {
    val driver = robotContainer.driveController

    val joysticksMovedPastDeadband: Trigger =
        Trigger {
            abs(driver.leftY) > Constants.DriveConstants.INTERRUPT_DEADBAND ||
                abs(driver.leftX) > Constants.DriveConstants.INTERRUPT_DEADBAND ||
                abs(driver.rightX) > Constants.DriveConstants.INTERRUPT_DEADBAND
        }.debounce(0.1)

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
            .povRight()
            .onTrue(
                robotContainer.drive
                    .xLock()
                    .until(joysticksMovedPastDeadband),
            )

        // Reset Gyro
        driver
            .povUp()
            .onTrue(
                robotContainer.drive.seedFieldCentric(Rotation2d.kZero),
            )

        driver
            .leftTrigger()
            .whileTrue(actions.deployAndIntake())
            .onFalse(actions.retractIntake())

        driver
            .leftBumper()
            .onTrue(actions.stow())

        driver
            .rightTrigger()
            .onTrue(actions.outtakeCarrot())

        driver.povDown().onTrue(
            actions.safeManip()
        )

        driver
            .a()
            .onTrue(actions.toPantry(PantryLevel.L1))

        driver
            .b()
            .onTrue(actions.toPantry(PantryLevel.L2))

        driver
            .y()
            .onTrue(actions.toPantry(PantryLevel.L3))

        driver
            .x()
            .onTrue(actions.ovenPos())

    }
}

package frc.team449
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.geometry.Rotation2d
import edu.wpi.first.wpilibj2.command.Commands
import edu.wpi.first.wpilibj2.command.PrintCommand
import edu.wpi.first.wpilibj2.command.Subsystem
import edu.wpi.first.wpilibj2.command.button.Trigger
import frc.team449.Constants.PantryLevel
import frc.team449.RobotContainer.actions
import frc.team449.commands.Autoscore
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

//        driver
//            .leftBumper()
//            .onTrue(actions.stow())

        driver
            .rightTrigger()
            .onTrue(actions.outtakeCarrot())

        driver.povDown().onTrue(
            actions.safeManip()
        )

        driver
            .a()
            .onTrue(actions.pantryPos(PantryLevel.L1))

//        driver
//            .b()
//            .onTrue(actions.pantryPos(PantryLevel.L2))
//
//        driver
//            .y()
//            .onTrue(actions.pantryPos(PantryLevel.L3))

//        driver.b().onTrue(Autoscore(
//            robotContainer,
//            Pose2d(5.0, 6.45, Rotation2d(-1.5))
//        ))

        //driver.b().onTrue(Autoscore(robotContainer, Constants.FieldConstants.RED_DEPOT_WALL))



        driver.b().onTrue((
                Commands.defer(
                    { Autoscore(robotContainer, robotContainer.autoauto.getNext()) },
                    mutableSetOf<Subsystem>(robotContainer.drive)
                )).repeatedly())

        driver.x().onTrue(actions.ovenPos())

//        // L1
//        driver.a().onTrue(
//            Commands.sequence(
//                robotContainer.intake.pivotUpFull(),
//                robotContainer.manipulator.setWristPosition(0.0).withTimeout(0.5),
//                Commands.parallel(manip.setRollerVoltage(7.0),
//                    PrintCommand("TRANSITIONING CARROT"),
//                    intake.outtake()).withTimeout(1.0),
//                manip.stopRoller(),
//                intake.stopRollers(),
//                manip.setWristPosition(PI/6/2)
//            ))
//
//        driver.b().onTrue(
//            Commands.sequence(
//                robotContainer.intake.pivotUpFull(),
//                robotContainer.manipulator.setWristPosition(0.0).withTimeout(0.5),
//                Commands.parallel(manip.setRollerVoltage(7.0),
//                    PrintCommand("TRANSITIONING CARROT"),
//                intake.outtake()).withTimeout(1.0),
//                manip.stopRoller(),
//                intake.stopRollers(),
//                manip.setWristPosition(PI/4 + PI/5)
//            )
//        )
//
//
    }
}

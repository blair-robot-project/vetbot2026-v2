package frc.team449
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.Commands
import edu.wpi.first.wpilibj2.command.button.Trigger
import frc.team449.Constants.ElevatorConstants
import frc.team449.Constants.ManipConstants
import frc.team449.commands.AutoAlignCommand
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

    fun scoreAtWristAndElevatorPos(
        elevatorPos: Double,
        manipPos: Double
    ): Command =
        Commands.sequence(
            robotContainer.drive.xLock().alongWith(
                robotContainer.manipulator.setWristPosition(ManipConstants.PASSING_POS_RADS),
                robotContainer.elevator.moveElevator(0.0),
                Commands.waitUntil {
                    robotContainer.manipulator.wristPositionWithinTolerance() &&
                        robotContainer.elevator.withinTolerance()
                },
                Commands.waitSeconds(0.1),
                robotContainer.manipulator.setRollerVoltage(ManipConstants.ROLL_VOLTAGE),
                Commands.waitSeconds(0.1),
                robotContainer.manipulator.setRollerVoltage(0.0),
                Commands
                    .parallel(
                        robotContainer.elevator.moveElevator(
                            elevatorPos,
                        ),
                        robotContainer.manipulator.setWristPosition(
                            manipPos,
                        ),
                    ),
            ),
        )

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
                robotContainer.drive.resetOdometry(
                    robotContainer.drive.pose,
                ),
            )

        // Oven
        driver
            .x()
            .toggleOnTrue(
                robotContainer.intake.outtakeInOven(),
            ).toggleOnFalse(
                robotContainer.intake.setToDefault(),
            )

        // L1
        driver
            .a()
            .onTrue(
                scoreAtWristAndElevatorPos(
                    ElevatorConstants.LEVEL_ONE_POS_METERS,
                    ManipConstants.LEVEL_ONE_POS_RADS,
                ),
            )
        // L2
        driver
            .b()
            .onTrue(
                scoreAtWristAndElevatorPos(
                    ElevatorConstants.LEVEL_TWO_POS_METERS,
                    ManipConstants.LEVEL_TWO_POS_RADS,
                ),
            )
        // L3
        driver
            .y()
            .onTrue(
                scoreAtWristAndElevatorPos(
                    ElevatorConstants.LEVEL_THREE_POS_METERS,
                    ManipConstants.LEVEL_THREE_POS_RADS,
                ),
            )
        // Intake deploy and retract
        driver
            .leftTrigger()
            .onTrue(
                robotContainer.intake.deployAndRun(),
            ).onFalse(
                robotContainer.intake.setToDefault(),
            )

        // Shoot
        driver
            .rightBumper()
            .onTrue(
                robotContainer.manipulator.setRollerVoltage(-ManipConstants.ROLL_VOLTAGE),
            ).onFalse(
                robotContainer.manipulator.setRollerVoltage(0.0),
            )
        // Auto Align
        driver
            .rightTrigger()
            .onTrue(
                AutoAlignCommand(
                    robotContainer.drive,
                    Pose2d.kZero, // Figure some shi out
                ),
            )

        // Elevator Down
        driver
            .leftBumper()
            .onTrue(
                robotContainer.elevator.moveElevator(0.1),
            )
    }
}

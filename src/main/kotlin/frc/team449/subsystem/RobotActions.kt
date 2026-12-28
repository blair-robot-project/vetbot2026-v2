package frc.team449.subsystem

import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.Commands
import edu.wpi.first.wpilibj2.command.ConditionalCommand
import edu.wpi.first.wpilibj2.command.WaitCommand
import frc.team449.Constants.ElevatorConstants
import frc.team449.Constants.IntakeConstants
import frc.team449.Constants.ManipConstants
import frc.team449.Constants.PantryLevel
import frc.team449.RobotContainer
import frc.team449.subsystem.elevator.ElevatorSubsystem
import frc.team449.subsystem.intake.IntakeSubsystem
import frc.team449.subsystem.manip.ManipSubsystem

class RobotActions(
    robotContainer: RobotContainer
) {
    val intake: IntakeSubsystem = robotContainer.intake
    val manip: ManipSubsystem = robotContainer.manipulator
    val elevator: ElevatorSubsystem = robotContainer.elevator

    fun deployAndIntake(): Command =
        Commands
            .sequence(
                intake.setPivot(IntakeConstants.PIVOT_DOWN_RADS),
                intake.setIntakeRollers(
                    IntakeConstants.INTAKE_TOP_IN,
                    IntakeConstants.INTAKE_SIDE_IN,
                ),
            ).withName("deployAndIntake")

    fun retractIntake(): Command =
        Commands
            .sequence(
                intake.setPivot(IntakeConstants.PIVOT_FEED_MANIP_RADS),
                intake.setIntakeRollers(0.0, 0.0),
            ).withName("retractIntake")

    fun ovenPos(): Command =
        Commands
            .sequence(
                intake.setPivot(IntakeConstants.PIVOT_OVEN_ANGLE_RADS),
            ).withName("ovenPos")

    fun outtakeCarrot(): Command =
        ConditionalCommand(
            intake.setIntakeRollers(
                IntakeConstants.INTAKE_TOP_OUT,
                IntakeConstants.INTAKE_SIDE_OUT,
            ),
            manip.setManipRoller(ManipConstants.MANIP_OUTTAKE_VOLTAGE),
            intake.scoringInOven(),
        ).andThen(
            elevator.setElevatorPos(ElevatorConstants.STOW_ELEVATOR),
        ).withName("outtakeCarrot")

    fun pantryPos(pos: PantryLevel): Command =
        Commands
            .sequence(
                intake.setPivot(IntakeConstants.PIVOT_FEED_MANIP_RADS),
                manip.setWristPosition(ManipConstants.STOW_MANIP).alongWith(
                    elevator.setElevatorPos(ElevatorConstants.STOW_ELEVATOR),
                ),
                manip.setManipRoller(ManipConstants.MANIP_INTAKE_VOLTAGE),
                intake.setIntakeRollers(
                    IntakeConstants.INTAKE_TOP_OUT,
                    IntakeConstants.INTAKE_SIDE_OUT,
                ),
                WaitCommand(2.0),
                Commands.parallel(
                    intake.setIntakeRollers(0.0, 0.0),
                    manip.setWristPosition(pos.manipPos).andThen(
                        WaitCommand(1.0).andThen(manip.setManipRoller(0.0)),
                    ),
                    elevator.setElevatorPos(pos.elevatorPos),
                ),
            ).withName("pantryPos")

    fun safeManip(): Command =
        Commands.sequence(
            manip.setWristPosition(11.0),
        )

    fun stow(): Command =
        Commands
            .sequence(
                manip.setWristPosition(ManipConstants.STOW_MANIP),
                manip.setManipRoller(0.0).alongWith(intake.setIntakeRollers(0.0, 0.0)),
                elevator.setElevatorPos(ElevatorConstants.STOW_ELEVATOR),
            ).withName("stow")
}

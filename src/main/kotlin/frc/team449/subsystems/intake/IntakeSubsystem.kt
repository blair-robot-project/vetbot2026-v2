package frc.team449.subsystems.intake

import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.Commands
import edu.wpi.first.wpilibj2.command.SubsystemBase
import frc.team449.Constants.IntakeConstants
import org.littletonrobotics.junction.Logger

class IntakeSubsystem(
    private val io: IntakeIO
) : SubsystemBase() {
    private val inputs: IntakeInputsAutoLogged = IntakeInputsAutoLogged()

    var pivotTargetRads: Double = 0.0 // Angle = Radians.of(0.0)
    val pivotAngleRads: Double
        get() = inputs.rightPivotPositionRads

    var topRollerTargetVolts: Double = 0.0
    val topRollerVolts: Double
        get() = inputs.topRollerAppliedVolts

    var bottomRollerTargetVolts: Double = 0.0
    val bottomRollerVolts: Double
        get() = inputs.bottomRollerAppliedVolts

    override fun periodic() {
        io.updateInputs(inputs)
        Logger.processInputs("Intake", inputs)
        Logger.recordOutput("Intake/Intake pivot target pos rads", pivotTargetRads)
        Logger.recordOutput("Intake/Top Roller target volts", topRollerTargetVolts)
        Logger.recordOutput("Intake/Bottom Roller target volts", bottomRollerTargetVolts)
    }

    fun setPivot(pos: Double): Command =
        runOnce {
            pivotTargetRads = pos
            io.setPivotAngle(pos)
        }

    fun runRollers(topVolts: Double, bottomVolts: Double): Command = runOnce {
        topRollerTargetVolts = topVolts
        bottomRollerTargetVolts = bottomVolts
        io.setRollerVoltage(topVolts, bottomVolts)
    }

    fun deployAndRun(): Command =
        Commands.sequence(
            setPivot(IntakeConstants.PIVOT_DOWN_RADS),
                    runRollers(5.0, 5.0)
        )

    fun setToDefault(): Command =
        Commands.sequence(
            runRollers(0.0, 0.0),
            setPivot(IntakeConstants.PIVOT_FEED_MANIP_ANGLE_RADS)
        )

    fun feedManip(): Command =
        Commands.sequence(
            setPivot(IntakeConstants.PIVOT_FEED_MANIP_ANGLE_RADS),
            runRollers(-5.0, -5.0)
        )

    fun deployAndOuttake(): Command =
        Commands.sequence(
            setPivot(IntakeConstants.PIVOT_DOWN_RADS),
            runRollers(-5.0, -5.0)
        )

    fun getDepotDirectly(): Command =
        Commands.sequence(
            setPivot(IntakeConstants.PIVOT_DEPOT_ANGLE_RADS),
            runRollers(5.0, 5.0)
        )

    fun outtakeInOven(): Command =
        Commands.sequence(
            setPivot(IntakeConstants.PIVOT_OVEN_ANGLE_RADS),
            runRollers(-5.0, -5.0)
        )
}

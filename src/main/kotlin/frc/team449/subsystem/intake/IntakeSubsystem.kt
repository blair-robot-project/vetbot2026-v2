package frc.team449.subsystem.intake

import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import frc.team449.Constants
import org.littletonrobotics.junction.Logger
import java.util.function.BooleanSupplier
import kotlin.math.abs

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
        get() = inputs.sideRollerAppliedVolts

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
            io.setPivotAngle(pivotTargetRads)
        }

    fun setIntakeRollers(
        topVolts: Double,
        bottomVolts: Double
    ): Command =
        runOnce {
            topRollerTargetVolts = topVolts
            bottomRollerTargetVolts = bottomVolts
            io.setRollerVoltage(topRollerTargetVolts, bottomRollerTargetVolts)
        }

    fun scoringInOven() =
        BooleanSupplier {
            abs(pivotAngleRads - Constants.IntakeConstants.PIVOT_OVEN_ANGLE_RADS) < 0.3
        }
}

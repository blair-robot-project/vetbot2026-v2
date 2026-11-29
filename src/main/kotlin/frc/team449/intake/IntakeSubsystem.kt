package frc.team449.intake

import edu.wpi.first.units.Units.Radians
import edu.wpi.first.units.measure.Angle
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import first.robot.Constants.IntakeConstants
import org.littletonrobotics.junction.Logger

class IntakeSubsystem(
    private val io: IntakeIO
) : SubsystemBase() {
    private val inputs: IntakeInputsAutoLogged = IntakeInputsAutoLogged()

    var pivotTargetRads: Angle = Radians.of(0.0)
    val pivotAngleRads: Double
        get() = inputs.rightPivotPositionRads

    var rollerTargetVolts: Double = 0.0
    val rollerVolts: Double
        get() = inputs.topRollerAppliedVolts

    override fun periodic() {
        io.updateInputs(inputs)
        Logger.processInputs("Intake", inputs)
        Logger.recordOutput("Intake pivot target pos rads", pivotTargetRads)
        Logger.recordOutput("Roller target volts", rollerTargetVolts)
    }

    fun setPivot(pos: Angle) {
        pivotTargetRads = pos
        io.setPivotAngle(pos)
    }

    fun runRollers(volts: Double) {
        rollerTargetVolts = volts
        io.setRollerVoltage(volts)
    }

    fun deployAndRun(): Command =
        runOnce {
            runRollers(5.0)
            setPivot(IntakeConstants.PIVOT_DOWN_RADS)
        }

    fun setToDefault(): Command =
        runOnce {
            runRollers(0.0)
            setPivot(IntakeConstants.PIVOT_DOWN_RADS)
        }

    fun feedManip(): Command =
        runOnce {
            setPivot(IntakeConstants.PIVOT_FEED_MANIP_ANGLE_RADS)
            runRollers(-5.0)
        }

    fun deployAndOuttake(): Command =
        runOnce {
            setPivot(IntakeConstants.PIVOT_DOWN_RADS)
            runRollers(-5.0)
        }

    fun getDepotDirectly(): Command =
        runOnce {
            setPivot(IntakeConstants.PIVOT_DEPOT_ANGLE_RADS)
            runRollers(5.0)
        }

    fun outtakeInOven(): Command =
        runOnce {
            setPivot(IntakeConstants.PIVOT_OVEN_ANGLE_RADS)
            runRollers(-5.0)
        }
}

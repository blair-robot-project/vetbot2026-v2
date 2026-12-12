package frc.team449.subsystems.manip

import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import frc.team449.Constants.ManipConstants
import org.littletonrobotics.junction.Logger
import kotlin.math.abs

class ManipIOSubsystem(
    private val io: ManipIO
) : SubsystemBase() {
    private val inputs: ManipIOInputsAutoLogged = ManipIOInputsAutoLogged()
    val wristPivotAngle: Double
        get() = inputs.wristMotorAngle.radians
    var rollerTargetVoltage: Double = 0.0
    var wristTargetRads: Double = 0.0
    override fun periodic() {
        io.updateInputs(inputs)
        Logger.processInputs("Manipulator", inputs)
        Logger.recordOutput("Manipulator/WristTarget", wristTargetRads)
        Logger.recordOutput("Manipulator/RollerTargetVoltage", rollerTargetVoltage)
        Logger.recordOutput("Manipulator/inTolerance", wristPositionWithinTolerance())

    }

    fun setRollerVoltage(voltage: Double): Command =
        runOnce {
            rollerTargetVoltage = voltage
            io.setRollerVoltage(voltage)
        }

    fun setWristPosition(setpoint: Double): Command =
        runOnce {
            wristTargetRads = setpoint.coerceIn(ManipConstants.MIN_ANGLE_RADS, ManipConstants.MAX_ANGLE_RADS)
            io.setWristAngle(wristTargetRads)
        }

    fun wristPositionWithinTolerance(): Boolean = abs(wristTargetRads - wristTargetRads) < 0.10

    // does NOT freeze the wrist
    fun stopRoller(): Command =
        runOnce {
            rollerTargetVoltage = 0.0
            io.setRollerVoltage(0.0)
        }
}

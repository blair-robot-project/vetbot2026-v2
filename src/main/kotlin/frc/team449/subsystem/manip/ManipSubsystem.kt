package frc.team449.subsystem.manip

import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import org.littletonrobotics.junction.Logger
import kotlin.math.PI
import kotlin.math.abs

class ManipSubsystem(
    private val io: ManipIO,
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

    fun setManipRoller(voltage: Double): Command =
        runOnce {
            rollerTargetVoltage = voltage
            io.setRollerVoltage(rollerTargetVoltage)
        }

    fun setWristPosition(setpoint: Double): Command =
        runOnce {
            wristTargetRads = setpoint
            io.setWristAngle(wristTargetRads)
        }

    fun wristPositionWithinTolerance(): Boolean = abs(wristTargetRads - wristTargetRads) < PI / 12.0
}

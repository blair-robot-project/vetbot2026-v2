package frc.team449.subsystems.manip

import edu.wpi.first.math.geometry.Rotation2d
import org.littletonrobotics.junction.AutoLog

interface ManipIO {
    @AutoLog
    open class ManipIOInputs {
        @JvmField var rollerMotorAppliedVoltage = 0.0

        @JvmField var rollerMotorVelocity = 0.0

        @JvmField var wristMotorVoltage = 0.0

        @JvmField var wristMotorVelocity = 0.0

        @JvmField var wristMotorAngle = Rotation2d()

        @JvmField var rollerMotorConnected: Boolean = false

        @JvmField var wristMotorConnected: Boolean = false

        @JvmField var wristSupplyCurrentAmps: Double = 0.0

        @JvmField var wristStatorCurrentAmps: Double = 0.0

        @JvmField var rollerSupplyCurrentAmps: Double = 0.0

        @JvmField var rollerStatorCurrentAmps: Double = 0.0
    }

    fun updateInputs(inputs: ManipIOInputs) {}

    fun setRollerVoltage(voltage: Double) {}

    fun setWristAngle(angleRads: Double) {}
}

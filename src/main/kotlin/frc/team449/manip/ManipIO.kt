package frc.team449.manip

import edu.wpi.first.math.geometry.Rotation2d
import org.littletonrobotics.junction.AutoLog

interface ManipIO {
    @AutoLog
    open class ManipIOInputs {
        @JvmField var rollerMotorAppliedVoltage = 0.0

        @JvmField var rollerMotorPosition = 0.0

        @JvmField var rollerMotorVelocity = 0.0

        @JvmField var wristMotorVoltage = 0.0

        @JvmField var wristMotorVelocity = 0.0

        @JvmField var wristMotorAngle = Rotation2d()
    }

    fun updateInputs(inputs: ManipIOInputs) {}

    fun setRollerVoltage(voltage: Double) {}

    fun setWristAngle(angleRads: Double) {}
}

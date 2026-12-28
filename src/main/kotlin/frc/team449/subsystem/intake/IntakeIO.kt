package frc.team449.subsystem.intake

import org.littletonrobotics.junction.AutoLog

interface IntakeIO {
    @AutoLog
    open class IntakeInputs {
        @JvmField var rightPivotConnected: Boolean = false

        @JvmField var rightPivotAppliedVolts: Double = 0.0

        @JvmField var rightPivotVelocityRadsPerSec: Double = 0.0

        @JvmField var rightPivotSupplyCurrentAmps: Double = 0.0

        @JvmField var rightPivotStatorCurrentAmps: Double = 0.0

        @JvmField var rightPivotTempCelsius: Double = 0.0

        @JvmField var rightPivotPositionRads: Double = 0.0

        @JvmField var leftPivotConnected: Boolean = false

        @JvmField var leftPivotAppliedVolts: Double = 0.0

        @JvmField var leftPivotVelocityRadsPerSec: Double = 0.0

        @JvmField var leftPivotSupplyCurrentAmps: Double = 0.0

        @JvmField var leftPivotStatorCurrentAmps: Double = 0.0

        @JvmField var leftPivotTempCelsius: Double = 0.0

        @JvmField var leftPivotPositionRads: Double = 0.0

        @JvmField var topRollerConnected: Boolean = false

        @JvmField var topRollerAppliedVolts: Double = 0.0

        @JvmField var topRollerVelocityRadsPerSec: Double = 0.0

        @JvmField var topRollerSupplyCurrentAmps: Double = 0.0

        @JvmField var topRollerStatorCurrentAmps: Double = 0.0

        @JvmField var topRollerTempCelsius: Double = 0.0

        @JvmField var sideRollerConnected: Boolean = false

        @JvmField var sideRollerAppliedVolts: Double = 0.0

        @JvmField var sideRollerVelocityRadsPerSec: Double = 0.0

        @JvmField var sideRollerSupplyCurrentAmps: Double = 0.0

        @JvmField var sideRollerStatorCurrentAmps: Double = 0.0

        @JvmField var sideRollerTempCelsius: Double = 0.0
    }

    fun updateInputs(inputs: IntakeInputs) {}

    fun setPivotAngle(angle: Double) {}

    fun setRollerVoltage(topVolts: Double, sideVolts: Double) {}
}

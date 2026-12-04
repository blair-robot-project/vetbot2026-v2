package frc.team449.subsystems.elevator

import org.littletonrobotics.junction.AutoLog

interface ElevatorIO {
    @AutoLog
    open class ElevatorIOInputs {
        @JvmField var bottomConnected: Boolean = false

        @JvmField var bottomAppliedVoltage: Double = 0.0

        @JvmField var bottomVelocityRadPerSec: Double = 0.0

        @JvmField var bottomSupplyCurrentAmps: Double = 0.0

        @JvmField var bottomStatorCurrentAmps: Double = 0.0

        @JvmField var bottomTempCelsius: Double = 0.0

        @JvmField var topConnected: Boolean = false

        @JvmField var topAppliedVoltage: Double = 0.0

        @JvmField var topVelocityRadPerSec: Double = 0.0

        @JvmField var topSupplyCurrentAmps: Double = 0.0

        @JvmField var topStatorCurrentAmps: Double = 0.0

        @JvmField var topTempCelsius: Double = 0.0

        @JvmField var elevatorPosMeters: Double = 0.0
    }

    fun updateInputs(input: ElevatorIOInputs) {}

    fun setPosition(posMeters: Double) {}
}

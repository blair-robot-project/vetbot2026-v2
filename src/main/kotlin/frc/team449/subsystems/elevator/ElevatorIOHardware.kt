package frc.team449.subsystems.elevator

import com.ctre.phoenix6.BaseStatusSignal
import com.ctre.phoenix6.configs.Slot0Configs
import com.ctre.phoenix6.configs.TalonFXConfiguration
import com.ctre.phoenix6.controls.PositionVoltage
import com.ctre.phoenix6.hardware.TalonFX
import edu.wpi.first.units.Units
import frc.team449.Constants.ElevatorConstants

open class ElevatorIOHardware : ElevatorIO {
    val bottomMotor = TalonFX(ElevatorConstants.BOTTOM_ID)
    val topMotor = TalonFX(ElevatorConstants.TOP_ID)

    val positionRequest = PositionVoltage(0.0)

    private val bottomVoltage = bottomMotor.motorVoltage
    private val bottomVelocity = bottomMotor.velocity
    private val bottomSupplyCurrent = bottomMotor.supplyCurrent
    private val bottomStatorCurrent = bottomMotor.statorCurrent
    private val bottomTemp = bottomMotor.deviceTemp

    private val topVoltage = topMotor.motorVoltage
    private val topVelocity = topMotor.velocity
    private val topSupplyCurrent = topMotor.supplyCurrent
    private val topStatorCurrent = topMotor.statorCurrent
    private val topTemp = topMotor.deviceTemp

    private val isBottomConnected: Boolean =
        BaseStatusSignal.isAllGood(
            bottomVoltage,
            bottomVelocity,
            bottomStatorCurrent,
        )
    private val isTopConnected: Boolean =
        BaseStatusSignal.isAllGood(
            topVoltage,
            topVelocity,
            topStatorCurrent,
        )

    private val elevatorSignals =
        arrayOf(
            bottomVoltage,
            bottomVelocity,
            bottomSupplyCurrent,
            bottomStatorCurrent,
            bottomTemp,
            topVoltage,
            topVelocity,
            topSupplyCurrent,
            topStatorCurrent,
            topTemp,
        )

    init {
        bottomMotor.configurator.apply(bottomMotorConfig, 0.25)
        topMotor.configurator.apply(topMotorConfig, 0.25)
    }

    override fun updateInputs(input: ElevatorIO.ElevatorIOInputs) {
        BaseStatusSignal.refreshAll(*elevatorSignals)
        input.bottomConnected = isBottomConnected
        input.bottomAppliedVoltage = bottomVoltage.value.`in`(Units.Volts)
        input.bottomVelocityRadPerSec = bottomVelocity.value.`in`(Units.RadiansPerSecond)
        input.bottomSupplyCurrentAmps = bottomSupplyCurrent.value.`in`(Units.Amps)
        input.bottomStatorCurrentAmps = bottomStatorCurrent.value.`in`(Units.Amps)
        input.bottomTempCelsius = bottomTemp.value.`in`(Units.Celsius)

        input.topConnected = isTopConnected
        input.topAppliedVoltage = topVoltage.value.`in`(Units.Volts)
        input.topVelocityRadPerSec = topVelocity.value.`in`(Units.RadiansPerSecond)
        input.topSupplyCurrentAmps = topSupplyCurrent.value.`in`(Units.Amps)
        input.topStatorCurrentAmps = topStatorCurrent.value.`in`(Units.Amps)
        input.topTempCelsius = topTemp.value.`in`(Units.Celsius)

        input.elevatorPosMeters = bottomMotor.position.valueAsDouble
    }

    override fun setPosition(posMeters: Double) {
        positionRequest.withPosition(posMeters)
        bottomMotor.setControl(positionRequest)
        topMotor.setControl(positionRequest)
    }

    companion object {
        val talonSlot0Configs =
            Slot0Configs().apply {
                kP = ElevatorConstants.KP
                kI = ElevatorConstants.KI
                kD = ElevatorConstants.KD
                kA = ElevatorConstants.KA
                kV = ElevatorConstants.KV
                kG = ElevatorConstants.KG
            }
        val bottomMotorConfig =
            TalonFXConfiguration().apply {
                CurrentLimits.apply {
                    SupplyCurrentLimit = ElevatorConstants.TALON_SUPPLY_LIMIT
                    StatorCurrentLimit = ElevatorConstants.TALON_STATOR_LIMIT
                }
                MotorOutput.apply {
                    Inverted = ElevatorConstants.BOTTOM_INVERSION
                    NeutralMode = ElevatorConstants.TALON_NEUTRAL_MODE
                }
                Feedback.apply {
                    SensorToMechanismRatio = ElevatorConstants.GEAR_RATIO / (ElevatorConstants.DRUM_RADIUS * 2.0 * Math.PI)
                }
                Slot0 = talonSlot0Configs
            }
        val topMotorConfig =
            TalonFXConfiguration().apply {
                CurrentLimits.apply {
                    SupplyCurrentLimit = ElevatorConstants.TALON_SUPPLY_LIMIT
                    StatorCurrentLimit = ElevatorConstants.TALON_STATOR_LIMIT
                }
                MotorOutput.apply {
                    Inverted = ElevatorConstants.TOP_INVERSION
                    NeutralMode = ElevatorConstants.TALON_NEUTRAL_MODE
                }
                Feedback.apply {
                    SensorToMechanismRatio = ElevatorConstants.GEAR_RATIO / (ElevatorConstants.DRUM_RADIUS * 2.0 * Math.PI)
                }
                Slot0 = talonSlot0Configs
            }
    }
}

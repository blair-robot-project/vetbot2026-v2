package frc.team449.subsystem.manip

import com.ctre.phoenix6.BaseStatusSignal
import com.ctre.phoenix6.CANBus
import com.ctre.phoenix6.configs.Slot0Configs
import com.ctre.phoenix6.configs.TalonFXConfiguration
import com.ctre.phoenix6.controls.PositionVoltage
import com.ctre.phoenix6.controls.VoltageOut
import com.ctre.phoenix6.hardware.TalonFX
import com.ctre.phoenix6.signals.GravityTypeValue
import edu.wpi.first.math.geometry.Rotation2d
import edu.wpi.first.units.Units
import edu.wpi.first.units.Units.Radians
import frc.team449.Constants.ManipConstants

open class ManipIOHardware : ManipIO {

    val rollerMotor = TalonFX(ManipConstants.ROLL_ID, CANBus())
    val wristMotor = TalonFX(ManipConstants.WRIST_ID, CANBus())

    private val rollVoltageRequest = VoltageOut(0.0)
    private val wristPositionRequest = PositionVoltage(0.0)

    private val rollerVoltage = rollerMotor.motorVoltage
    private val rollerVelocity = rollerMotor.velocity
    private val rollerSupply = rollerMotor.supplyCurrent
    private val rollerStator = rollerMotor.statorCurrent

    private val wristVoltage = wristMotor.motorVoltage
    private val wristPosition = wristMotor.position
    private val wristVelocity = wristMotor.velocity
    private val wristSupply = wristMotor.supplyCurrent
    private val wristStator = wristMotor.statorCurrent

    private val manipSignals =
        arrayOf(
            rollerVoltage,
            rollerVelocity,
            rollerSupply,
            rollerStator,
            wristVoltage,
            wristPosition,
            wristVelocity,
            wristSupply,
            wristStator,
        )

    private val rollerMotorIsConnected: Boolean
        get() =
            BaseStatusSignal.isAllGood(
                rollerVoltage,
                rollerVelocity,
                rollerSupply,
                rollerStator,
            )

    private val wristMotorIsConnected: Boolean
        get() =
            BaseStatusSignal.isAllGood(
                wristVoltage,
                wristPosition,
                wristVelocity,
                wristSupply,
                wristStator,
            )

    init {
        rollerMotor.configurator.apply(rollMotorConfig)
        wristMotor.configurator.apply(wristMotorConfig)
    }

    override fun updateInputs(inputs: ManipIO.ManipIOInputs) {
        BaseStatusSignal.refreshAll(*manipSignals)
        inputs.rollerMotorConnected = rollerMotorIsConnected
        inputs.rollerMotorAppliedVoltage = rollerVoltage.value.`in`(Units.Volts)
        inputs.rollerMotorVelocity = rollerVelocity.value.`in`(Units.RadiansPerSecond)
        inputs.rollerStatorCurrentAmps = rollerStator.value.`in`(Units.Amps)
        inputs.rollerSupplyCurrentAmps = rollerSupply.value.`in`(Units.Amps)
        inputs.wristMotorConnected = wristMotorIsConnected
        inputs.wristMotorAngle = Rotation2d(wristPosition.value.`in`(Units.Radians))
        inputs.wristMotorVelocity = wristVelocity.value.`in`(Units.RadiansPerSecond)
        inputs.wristMotorVoltage = wristVoltage.value.`in`(Units.Volts)
        inputs.wristStatorCurrentAmps = wristStator.value.`in`(Units.Amps)
        inputs.wristSupplyCurrentAmps = wristSupply.value.`in`(Units.Amps)
    }

    override fun setRollerVoltage(voltage: Double) {
        rollerMotor.setControl(rollVoltageRequest.withOutput(voltage))
    }

    override fun setWristAngle(angleRads: Double) {
        wristMotor.setControl(
            wristPositionRequest.withPosition(
                edu.wpi.first.math.util.Units
                    .radiansToRotations(angleRads)
            )
        )
    }

    companion object {
        val wristSlot0Configs =
            Slot0Configs().apply {
                kP = ManipConstants.WRIST_KP
                kI = ManipConstants.WRIST_KI
                kD = ManipConstants.WRIST_KD
                kS = ManipConstants.WRIST_KS
                kV = ManipConstants.WRIST_KV
                kG = ManipConstants.WRIST_KG
                GravityType = GravityTypeValue.Arm_Cosine
            }

        val rollMotorConfig =
            TalonFXConfiguration().apply {
                CurrentLimits.apply {
                    SupplyCurrentLimit = ManipConstants.ROLL_SUPPLY_LIMIT
                    StatorCurrentLimit = ManipConstants.ROLL_STATOR_LIMIT
                }
                MotorOutput.apply {
                    Inverted = ManipConstants.ROLL_INVERSION
                    NeutralMode = ManipConstants.ROLL_NEUTRAL_MODE
                }
            }

        val wristMotorConfig =
            TalonFXConfiguration().apply {
                CurrentLimits.apply {
                    SupplyCurrentLimit = ManipConstants.WRIST_SUPPLY_LIMIT
                    StatorCurrentLimit = ManipConstants.WRIST_STATOR_LIMIT
                }
                MotorOutput.apply {
                    Inverted = ManipConstants.WRIST_INVERSION
                    NeutralMode = ManipConstants.WRIST_NEUTRAL_MODE
                }
                Feedback.apply {
                    SensorToMechanismRatio = ManipConstants.WRIST_GEARING
                }
                Slot0 = wristSlot0Configs
            }
    }
}

package frc.team449.manip

import edu.wpi.first.math.system.plant.DCMotor
import edu.wpi.first.math.system.plant.LinearSystemId
import edu.wpi.first.math.util.Units
import edu.wpi.first.wpilibj.DriverStation
import edu.wpi.first.wpilibj.RobotController
import edu.wpi.first.wpilibj.simulation.FlywheelSim
import edu.wpi.first.wpilibj.simulation.SingleJointedArmSim
import frc.team449.Constants
import frc.team449.Constants.ManipConstants
import org.littletonrobotics.junction.Logger


class ManipIOSim : ManipIOHardware() {
    private val rollerSim: FlywheelSim =
        FlywheelSim(
            LinearSystemId.createFlywheelSystem(
                DCMotor.getKrakenX44(1),
                ManipConstants.ROLL_MOI_KG_MM,
                ManipConstants.ROLL_GEARING,
            ),
            DCMotor.getKrakenX44(1)
        )

    private val wristSim: SingleJointedArmSim =
        SingleJointedArmSim(
            DCMotor.getKrakenX44(1),
            ManipConstants.WRIST_GEARING,
            ManipConstants.WRIST_MOI_KG_MM,
            ManipConstants.ARM_LENGTH_METERS,
            ManipConstants.MIN_ANGLE_RADS,
            ManipConstants.MAX_ANGLE_RADS,
            true,
            ManipConstants.MIN_ANGLE_RADS,
        )

    private val rollerMotorSim = rollerMotor.simState
    private val wristMotorSim = wristMotor.simState
    init {
        wristMotorSim.setRawRotorPosition(
            Units.radiansToRotations(ManipConstants.MIN_ANGLE_RADS) * ManipConstants.WRIST_GEARING
        )
    }

    override fun updateInputs(inputs: ManipIO.ManipIOInputs) {

        // roller
        rollerMotorSim.setSupplyVoltage(12.0)
        rollerSim.setInput(rollerMotorSim.motorVoltage)
        rollerSim.update(Constants.LOOP_TIME)
        Logger.recordOutput("ManipSim/rollerDeviceId", rollerMotor.deviceID)
        Logger.recordOutput("ManipSim/rollerSimStateVolts", rollerMotorSim.motorVoltage)
        Logger.recordOutput("ManipSim/enabled", DriverStation.isEnabled())

        val rollRotorRps = Units.radiansToRotations(rollerSim.angularVelocityRadPerSec) * ManipConstants.ROLL_GEARING
        rollerMotorSim.setRotorVelocity(rollRotorRps)

        // wrist
        wristMotorSim.setSupplyVoltage(RobotController.getBatteryVoltage())
        wristSim.setInput(wristMotorSim.motorVoltage)
        wristSim.update(Constants.LOOP_TIME)
        wristMotorSim.setRawRotorPosition(
            Units.radiansToRotations(wristSim.angleRads) * ManipConstants.WRIST_GEARING,
        )
        wristMotorSim.setRotorVelocity(
            Units.radiansToRotations(wristSim.velocityRadPerSec) * ManipConstants.WRIST_GEARING,
        )
        super.updateInputs(inputs)

    }
}

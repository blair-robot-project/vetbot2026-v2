package frc.team449.intake

import com.revrobotics.sim.SparkMaxSim
import edu.wpi.first.math.system.plant.DCMotor
import edu.wpi.first.math.system.plant.LinearSystemId
import edu.wpi.first.math.util.Units
import edu.wpi.first.wpilibj.simulation.FlywheelSim
import edu.wpi.first.wpilibj.simulation.RoboRioSim
import edu.wpi.first.wpilibj.simulation.SingleJointedArmSim
import first.robot.Constants
import first.robot.Constants.IntakeConstants

class IntakeIOSim : IntakeIOHardware() {
    var pivotSim =
        SingleJointedArmSim(
            DCMotor.getKrakenX44(2),
            IntakeConstants.PIVOT_GEARING,
            IntakeConstants.PIVOT_MOI_KG_MM,
            IntakeConstants.PIVOT_ARM_LENGTH,
            IntakeConstants.PIVOT_MIN_RADS,
            IntakeConstants.PIVOT_MAX_RADS,
            true,
            IntakeConstants.PIVOT_MIN_RADS,
        )

    var topRollerFlywheelSim =
        FlywheelSim(
            LinearSystemId.createFlywheelSystem(
                DCMotor.getKrakenX60(1),
                IntakeConstants.ROLLER_MOI_KG_MM,
                IntakeConstants.ROLLER_GEARING,
            ),
            DCMotor.getKrakenX60(2),
        )

    var bottomRollerFlywheelSim =
        FlywheelSim(
            LinearSystemId.createFlywheelSystem(
                DCMotor.getNEO(1),
                IntakeConstants.ROLLER_MOI_KG_MM,
                IntakeConstants.ROLLER_GEARING
            ),
            DCMotor.getNEO(1)
        )

    private val rightPivotSim = rightPivot.simState
    private val leftPivotSim = leftPivot.simState
    private val topRollerSim = topRoller.simState
    private val bottomRollerSim = SparkMaxSim(bottomRoller, DCMotor.getNEO(1))

    override fun updateInputs(inputs: IntakeIO.IntakeInputs) {
        super.updateInputs(inputs)

        rightPivotSim.setSupplyVoltage(12.0)
        leftPivotSim.setSupplyVoltage(12.0)
        pivotSim.update(Constants.LOOP_TIME)
        pivotSim.setInput(rightPivotSim.motorVoltage)

        rightPivotSim.setRotorVelocity(
            Units.radiansToRotations(pivotSim.velocityRadPerSec) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )
        rightPivotSim.setRawRotorPosition(
            Units.radiansToRotations(pivotSim.angleRads) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )
        leftPivotSim.setRotorVelocity(
            Units.radiansToRotations(pivotSim.velocityRadPerSec) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )
        leftPivotSim.setRawRotorPosition(
            Units.radiansToRotations(pivotSim.angleRads) *
                IntakeConstants.PIVOT_SENSOR_MECH_RATIO,
        )

        topRollerSim.setSupplyVoltage(12.0)
        topRollerFlywheelSim.setInput(topRollerSim.motorVoltage)
        topRollerFlywheelSim.update(Constants.LOOP_TIME)
        topRollerSim.setRotorVelocity(
            Units.radiansToRotations(topRollerFlywheelSim.angularVelocityRadPerSec) *
                IntakeConstants.ROLLER_SENSOR_MECH_RATIO,
        )

        bottomRollerSim.busVoltage = 12.0
        bottomRollerFlywheelSim.update(Constants.LOOP_TIME)
        bottomRollerFlywheelSim.setInput(bottomRollerSim.appliedOutput * 12.0)
        bottomRollerSim.iterate(
            Units.radiansPerSecondToRotationsPerMinute(
                bottomRollerFlywheelSim.angularVelocityRadPerSec * IntakeConstants.ROLLER_SENSOR_MECH_RATIO
            ),
            RoboRioSim.getVInVoltage(),
            Constants.LOOP_TIME
        )
    }
}

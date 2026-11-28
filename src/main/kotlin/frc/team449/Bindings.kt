package frc.team449
import frc.team449.Constants.ManipConstants

class Bindings(
    val robotContainer: RobotContainer
) {
    val driver = robotContainer.driverController

    fun bindControls() {
        val manip = robotContainer.manipulator

        driver.a().whileTrue(manip.setRollerVoltage(ManipConstants.ROLL_VOLTAGE))
        driver.a().onFalse(manip.stopRoller())

        driver.b().whileTrue(manip.setRollerVoltage(-ManipConstants.ROLL_VOLTAGE))
        driver.b().onFalse(manip.stopRoller())

        driver.x().onTrue(manip.setWristPosition(ManipConstants.MAX_ANGLE_RADS))
        driver.y().onTrue(manip.setWristPosition(ManipConstants.MIN_ANGLE_RADS))
    }
}

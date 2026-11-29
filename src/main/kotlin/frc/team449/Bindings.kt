package frc.team449

import edu.wpi.first.units.Units.Radians

class Bindings(
    val robotContainer: RobotContainer
) {
    val driver = robotContainer.driveController

    fun bindControls() {
        driver
            .x()
            .onTrue(
                robotContainer.intake.setPivot(Radians.of(2.0)),
            ).onFalse(
                robotContainer.intake.setPivot(Radians.of(0.0))
            )
    }
}

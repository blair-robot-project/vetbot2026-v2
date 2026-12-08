package frc.team449

class Bindings(
    val robotContainer: RobotContainer
) {
    val driver = robotContainer.driveController

    fun bindControls() {
        driver.a().onTrue(
            robotContainer.intake.setPivot(0.5)
        )

        driver.b().onTrue(
            robotContainer.intake.setPivot(2.0)
        )

        driver.x().onTrue(
            robotContainer.intake.setPivot(0.0)
        )

        driver.y().onTrue(
            robotContainer.intake.runRollers(12.0, 12.0)
        ).onFalse(
            robotContainer.intake.runRollers(0.0, 0.0)
        )
    }
}

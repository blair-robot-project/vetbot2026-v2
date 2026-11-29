package frc.team449

class Bindings(
    val robotContainer: RobotContainer
) {
    val driver = robotContainer.driveController

    fun bindControls() {
        driver
            .x()
            .whileTrue(
                robotContainer.intake.deployAndRun(),
            ).onFalse(
                robotContainer.intake.setToDefault()
            )

        driver
            .y()
            .onTrue(
                robotContainer.intake.feedManip()
            ).onFalse(
                robotContainer.intake.setToDefault()
            )

        driver
            .leftBumper()
            .onTrue(
                robotContainer.intake.deployAndOuttake()
            ).onFalse(
                robotContainer.intake.setToDefault()
            )

        driver
            .a()
            .onTrue(
                robotContainer.intake.outtakeInOven()
            ).onFalse(
                robotContainer.intake.setToDefault()
            )

        driver
            .b()
            .onTrue(
                robotContainer.intake.getDepotDirectly()
            ).onFalse(
                robotContainer.intake.setToDefault()
            )
    }
}

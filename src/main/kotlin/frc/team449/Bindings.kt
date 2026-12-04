package frc.team449

import edu.wpi.first.units.Units.Radians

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
            robotContainer.intake.runRollers(12.0)
        ).onFalse(
            robotContainer.intake.runRollers(0.0)
        )

        /*
        driver
            .x()
            .onTrue(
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

         */
    }
}

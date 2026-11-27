package frc.team449.intake

import edu.wpi.first.wpilibj2.command.SubsystemBase
import first.robot.Constants.IntakeConstants
import org.littletonrobotics.junction.Logger
import org.wpilib.command3.Command
import edu.wpi.first.math.util.Units
import edu.wpi.first.units.Units.Radians
import edu.wpi.first.units.measure.Angle
import edu.wpi.first.wpilibj2.command.Command

class IntakeSubsystem(
    private val io: IntakeIO,
) : SubsystemBase() {
    private val inputs: IntakeInputsAutoLogged = IntakeInputsAutoLogged()

    var pivotTargetRads: Angle = Units.Radians.of(0.0)
    var pivotAngleRads: Angle = Units.Radians.of(0.0)

    var rollerTargetVolts: Double = 0.0
    var rollerVolts: Double = 0.0

    override fun periodic() {
        io.updateInputs(inputs)
        Logger.processInputs("Intake", inputs)
        Logger.recordOutput("Intake pivot target pos rads", pivotTargetRads)
        Logger.recordOutput("Roller target volts", rollerTargetVolts)
    }

    // Put down (set pivot motors to pivot down rads)
    fun setPivot(pos: Double): Command =
        runOnce{
            pivotTargetRads = pos.`in`(Radians)
            io.setPivotAngle(Units.Radians.of(pos)
        }

    // Run rollers
    fun runRollers(volts: Double): Command =
        Command
            .requiring(
                this,
            ).executing { coroutine ->
                rollerTargetVolts = volts
                while (true) {
                    io.setRollerVoltage(volts)
                    coroutine.yield()
                }
            }.named("run rollers")

    // Pick up piece: put the pivot down, runRollers
    fun pickUpPiece(): Command =
        Command
            .requiring(
                this,
            ).executing { coroutine ->
                while (true) {
                    setPivot(IntakeConstants.PIVOT_DOWN_RADS)
                    coroutine.await(runRollers(5.0))
                    coroutine.yield()
                }
            }.named("pick up piece")

    // Feed to manip
    // put the pivot up
    // run rollers backwards
    fun feedToManip(): Command =
        Command
            .requiring(
                this,
            ).executing { coroutine ->
                while (true) {
                    setPivot(IntakeConstants.PIVOT_FEED_MANIP_ANGLE_RADS)
                    coroutine.await(runRollers(-5.0))
                    coroutine.yield()
                }
            }.named("feed to manip")

    fun downAndOuttake(): Command =
        Command
            .requiring(
                this,
            ).executing { coroutine ->
                while (true) {
                    setPivot(IntakeConstants.PIVOT_DOWN_RADS)
                    coroutine.await(runRollers(-5.0))
                    coroutine.yield()
                }
            }.named("down and outtake")

    fun getDepotDirectly(): Command =
        Command
            .requiring(
                this,
            ).executing { coroutine ->
                while (true) {
                    setPivot(IntakeConstants.PIVOT_DEPOT_ANGLE_RADS)
                    coroutine.await(runRollers(5.0))
                    coroutine.yield()
                }
            }.named("intake depot directly")

    fun outtakeInOven(): Command =
        Command
            .requiring(
                this,
            ).executing { coroutine ->
                while (true) {
                    setPivot(IntakeConstants.PIVOT_OVEN_ANGLE_RADS)
                    coroutine.await(runRollers(-5.0))
                    coroutine.yield()
                }
            }.named("outtake in oven")

    fun resetToNormalAndStop(): Command =
        Command
            .requiring(this)
            .executing { coroutine ->
                while (true) {
                    setPivot(IntakeConstants.PIVOT_DOWN_RADS)
                    coroutine.await(runRollers(0.0))
                    coroutine.yield()
                }
            }.named("reset to normal and stop")
}

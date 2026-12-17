package frc.team449.subsystem.elevator

import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import org.littletonrobotics.junction.Logger
import kotlin.math.abs

class ElevatorSubsystem(
    private val io: ElevatorIO
) : SubsystemBase() {
    private val inputs: ElevatorIOInputsAutoLogged = ElevatorIOInputsAutoLogged()

    var elevatorTargetPosition: Double = 0.0
    val elevatorPos: Double
        get() = inputs.elevatorPosMeters

    override fun periodic() {
        io.updateInputs(inputs)
        Logger.processInputs("Elevator", inputs)

        Logger.recordOutput("Elevator/Target Position", elevatorTargetPosition)
        Logger.recordOutput("Elevator/ActiveCommands", currentCommand?.name ?: "None")
        Logger.recordOutput("Elevator/inTolerance", withinTolerance())
    }

    fun setElevatorPos(m: Double): Command =
        runOnce {
            elevatorTargetPosition = m
            io.setPosition(m)
        }.withName("Move Elevator")

    fun withinTolerance(): Boolean = abs(elevatorPos - elevatorTargetPosition) < 0.1
}

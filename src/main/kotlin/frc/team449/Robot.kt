package frc.team449

import com.ctre.phoenix6.SignalLogger
import edu.wpi.first.hal.FRCNetComm
import edu.wpi.first.hal.HAL
import edu.wpi.first.math.geometry.Pose3d
import edu.wpi.first.math.geometry.Rotation3d
import edu.wpi.first.wpilibj.DataLogManager
import edu.wpi.first.wpilibj.DriverStation
import edu.wpi.first.wpilibj.PowerDistribution
import edu.wpi.first.wpilibj.RobotController
import edu.wpi.first.wpilibj2.command.CommandScheduler
import org.littletonrobotics.junction.LogFileUtil
import org.littletonrobotics.junction.LoggedPowerDistribution
import org.littletonrobotics.junction.LoggedRobot
import org.littletonrobotics.junction.Logger
import org.littletonrobotics.junction.networktables.LoggedNetworkString
import org.littletonrobotics.junction.networktables.NT4Publisher
import org.littletonrobotics.junction.wpilog.WPILOGReader
import org.littletonrobotics.junction.wpilog.WPILOGWriter

class Robot : LoggedRobot() {
    private val robotContainer = RobotContainer

    private val batteryInfo = LoggedNetworkString("Battery Name", "ENTER BATTERY NAME")

    init {
        DataLogManager.start()

        DriverStation.startDataLog(DataLogManager.getLog(), true)
        Logger.addDataReceiver(NT4Publisher())

        Logger.start()
        robotContainer.bindings.bindControls()
    }

    init {
        println("Initializing Robot!")
        DataLogManager.start()

        HAL.report(FRCNetComm.tResourceType.kResourceType_Language, FRCNetComm.tInstances.kLanguage_Kotlin)
        DriverStation.silenceJoystickConnectionWarning(true)
        DriverStation.startDataLog(DataLogManager.getLog(), true)

        when (Constants.CURRENT_MODE) {
            Constants.Mode.REAL -> {
                Logger.addDataReceiver(WPILOGWriter())
                Logger.addDataReceiver(NT4Publisher())
            }

            Constants.Mode.SIM -> {
                Logger.addDataReceiver(NT4Publisher())
            }

            Constants.Mode.REPLAY -> {
                this.setUseTiming(false) // run as fast as possible
                val logPath: String = LogFileUtil.findReplayLog()
                Logger.setReplaySource(WPILOGReader(logPath))
                Logger.addDataReceiver(WPILOGWriter(LogFileUtil.addPathSuffix(logPath, "_sim")))
            }
        }

        // TODO: correct PDH CAN ID
        LoggedPowerDistribution.getInstance(0, PowerDistribution.ModuleType.kRev)

        SignalLogger.enableAutoLogging(false)
        Logger.start()
    }

    override fun robotInit() {
        robotContainer.bindings.setDefaultCommands()
        robotContainer.bindings.bindControls()
    }

    override fun robotPeriodic() {
        CommandScheduler.getInstance().run()
        logComponents()
        logBattery()
    }

    override fun autonomousInit() {
    }

    override fun autonomousPeriodic() {}

    override fun teleopInit() {
        robotContainer.drive.setOperatorPerspectiveForward()
    }

    override fun teleopPeriodic() {}

    fun logBattery() {
        Logger.recordOutput("Battery/Battery Voltage", RobotController.getBatteryVoltage())
        Logger.recordOutput("Battery/Name", batteryInfo.get())
    }

    fun logComponents() {
        val intakePivotAngle = 0.0
        val elevatorPos = robotContainer.elevator.elevatorPos
        val manipPivotAngle = robotContainer.manipulator.wristPivotAngle
        Logger.recordOutput(
            "FinalComponentsPoses",
            // Manip to Elevator Piece
            Pose3d(
                -0.125 - 0.015,
                0.0,
                0.735 + 0.235 + elevatorPos,
                Rotation3d.kZero
            ),
            // Manip Pivot Point
            Pose3d(
                0.140 - 0.010,
                0.0,
                0.800 + 0.275 + elevatorPos,
                Rotation3d(
                    0.0,
                    Math.PI / 4 - robotContainer.manipulator.wristPivotAngle,
                    0.0
                )
            ),
            // Stage 2 of Elevator
            Pose3d(
                -0.123,
                0.0,
                -0.140 + 0.235 + elevatorPos,
                Rotation3d.kZero
            ),
            // Stage 1 of Elevator
            Pose3d(
                -0.123,
                0.0,
                0.065,
                Rotation3d.kZero
            ),
            // Drivetrain to Intake
            Pose3d(
                0.054,
                0.0,
                0.044,
                Rotation3d.kZero
            ),
            // Intake Pivot
            Pose3d(
                0.287808,
                0.0,
                0.291,
                Rotation3d(
                    0.0,
                    -Math.PI / 2,
                    0.0
                )
            )
        )
        Logger.recordOutput("ZeroedComponentsPoses",
                Pose3d.kZero,
                Pose3d.kZero,
                Pose3d.kZero,
                Pose3d.kZero,
                Pose3d.kZero,
                Pose3d.kZero
        )
    }
}

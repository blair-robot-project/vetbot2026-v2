package frc.team449

import com.ctre.phoenix6.SignalLogger
import com.pathplanner.lib.commands.PathfindingCommand
import edu.wpi.first.hal.FRCNetComm
import edu.wpi.first.hal.HAL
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
import org.photonvision.PhotonCamera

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
        PhotonCamera.setVersionCheckEnabled(false)
        DriverStation.startDataLog(DataLogManager.getLog(), true)

        when (Constants.CURRENT_MODE) {
            Constants.Mode.REAL -> {
                Logger.addDataReceiver(WPILOGWriter("/home/lvuser/logs/bb"))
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
        CommandScheduler.getInstance().schedule(PathfindingCommand.warmupCommand())
    }

    override fun robotPeriodic() {
        CommandScheduler.getInstance().run()
//        robotContainer.questNav.questNav.setPose(
//            robotContainer.vision.latestPoseForQuest.transformBy(
//                Constants.VisionConstants.ROBOT_QUESTNAV
//            )
//        )
        logBattery()
    }

    override fun autonomousInit() {
    }

    override fun autonomousPeriodic() {}

    override fun teleopInit() {
        robotContainer.actions.safeManip()
//        robotContainer.drive.setOperatorPerspectiveForward()
    }

    override fun teleopPeriodic() {}

    fun logBattery() {
        Logger.recordOutput("Battery/Battery Voltage", RobotController.getBatteryVoltage())
        Logger.recordOutput("Battery/Name", batteryInfo.get())
    }
}

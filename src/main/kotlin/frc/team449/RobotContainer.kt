package frc.team449

import first.robot.subsystems.drive.DriveSubsystem
import frc.team449.Constants.VisionConstants
import frc.team449.subsystems.vision.QuestNav
import frc.team449.subsystems.vision.VisionIOPhotonSim
import frc.team449.subsystems.vision.VisionSubsystem
import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.team449.Constants.Mode
import frc.team449.Constants.VisionConstants
import frc.team449.generated.TunerConstants
import frc.team449.subsystems.drive.DriveIO
import frc.team449.subsystems.drive.DriveIOHardware
import frc.team449.subsystems.drive.DriveIOSim
import frc.team449.subsystems.drive.DriveSubsystem
import frc.team449.subsystems.vision.QuestNav
import frc.team449.subsystems.vision.VisionIOPhotonSim
import frc.team449.subsystems.vision.VisionSubsystem

object RobotContainer {
    val driveController = CommandXboxController(0)

    val drive: DriveSubsystem =
        DriveSubsystem(
            when (Constants.CURRENT_MODE) {
                Mode.REAL -> {
                    DriveIOHardware(
                        TunerConstants.DrivetrainConstants,
                        arrayOf(
                            TunerConstants.FrontLeft,
                            TunerConstants.FrontRight,
                            TunerConstants.BackLeft,
                            TunerConstants.BackRight,
                        ),
                    )
                }

                Mode.SIM -> {
                    DriveIOSim(
                        TunerConstants.DrivetrainConstants,
                        arrayOf(
                            TunerConstants.FrontLeft,
                            TunerConstants.FrontRight,
                            TunerConstants.BackLeft,
                            TunerConstants.BackRight,
                        ),
                    )
                }

                Mode.REPLAY -> {
                    object : DriveIO {}
                }
            },
        )

    val questNav: QuestNav =
        QuestNav(
            drive::addVisionMeasurement,
            VisionConstants.ROBOT_QUESTNAV,
        )
    val vision: VisionSubsystem =
        VisionSubsystem(
            drive::addVisionMeasurement,
            { questNav.isTracking },
            VisionIOPhotonSim(
                VisionConstants.CAMERA_ONE_NAME,
                VisionConstants.ROBOT_TO_CAMERA_ONE,
                { drive.pose },
            ),
            VisionIOPhotonSim(
                VisionConstants.CAMERA_TWO_NAME,
                VisionConstants.ROBOT_TO_CAMERA_TWO,
                { drive.pose },
            ),
        )

    val bindings = Bindings(this)
}

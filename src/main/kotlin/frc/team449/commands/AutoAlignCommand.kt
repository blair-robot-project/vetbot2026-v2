package frc.team449.commands

import com.ctre.phoenix6.swerve.SwerveRequest
import edu.wpi.first.math.controller.PIDController
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.kinematics.ChassisSpeeds
import edu.wpi.first.wpilibj2.command.Command
import frc.team449.Constants
import frc.team449.subsystem.drive.DriveSubsystem
import kotlin.math.PI
import kotlin.math.abs

class AutoAlignCommand(
    private val drive: DriveSubsystem,
    private val targetPose: Pose2d
) : Command() {
    init {
        addRequirements(drive)
    }

    private val xPID: PIDController =
        PIDController(
            Constants.DriveConstants.DRIVE_KP,
            Constants.DriveConstants.DRIVE_KI,
            Constants.DriveConstants.DRIVE_KD,
        )

    private val yPID: PIDController =
        PIDController(
            Constants.DriveConstants.DRIVE_KP,
            Constants.DriveConstants.DRIVE_KI,
            Constants.DriveConstants.DRIVE_KD,
        )

    private val turnPID: PIDController =
        PIDController(
            Constants.DriveConstants.TURN_KP,
            Constants.DriveConstants.TURN_KI,
            Constants.DriveConstants.TURN_KD,
        )

    private val velocityRequest = SwerveRequest.ApplyFieldSpeeds()

    override fun initialize() {
        turnPID.enableContinuousInput(-PI, PI)

        xPID.setTolerance(Constants.DriveConstants.DRIVE_TOL)
        yPID.setTolerance(Constants.DriveConstants.DRIVE_TOL)
        turnPID.setTolerance(Constants.DriveConstants.TURN_TOL)

        xPID.setpoint = targetPose.x
        yPID.setpoint = targetPose.y
        turnPID.setpoint = targetPose.rotation.radians
    }

    override fun execute() {
        drive.setControl(
            velocityRequest.withSpeeds(
                ChassisSpeeds.fromFieldRelativeSpeeds(
                    xPID.calculate(drive.pose.x),
                    yPID.calculate(drive.pose.y),
                    turnPID.calculate(drive.pose.rotation.radians),
                    drive.pose.rotation,
                ),
            ),
        )
    }

    override fun isFinished(): Boolean =
        abs(drive.pose.x - targetPose.x) < Constants.DriveConstants.DRIVE_TOL &&
            abs(drive.pose.y - targetPose.y) < Constants.DriveConstants.DRIVE_TOL &&
            abs(drive.pose.rotation.radians - targetPose.rotation.radians) < Constants.DriveConstants.TURN_TOL
}

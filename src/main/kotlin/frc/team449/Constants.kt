package frc.team449

import com.ctre.phoenix6.signals.InvertedValue
import com.ctre.phoenix6.signals.NeutralModeValue
import com.revrobotics.spark.SparkLowLevel.MotorType
import edu.wpi.first.apriltag.AprilTagFieldLayout
import edu.wpi.first.math.VecBuilder
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.geometry.Pose3d
import edu.wpi.first.math.geometry.Rotation2d
import edu.wpi.first.math.geometry.Rotation3d
import edu.wpi.first.math.geometry.Transform3d
import edu.wpi.first.math.util.Units
import edu.wpi.first.wpilibj.Filesystem
import edu.wpi.first.wpilibj.RobotBase
import kotlin.math.PI

object Constants {

    // --- OPERATIONAL MODES ---
    enum class Mode {
        REAL,
        SIM,
        REPLAY
    }

    val CURRENT_MODE: Mode = if (RobotBase.isReal()) Mode.REAL else Mode.SIM
    val LOOP_TIME = 0.02

    // --- PHYSICAL SPECS ---
    const val ROBOT_MASS_KG = 59.8
    const val ROBOT_WIDTH_INCHES = 37.4 // including bumpers (front to rear)
    const val ROBOT_LENGTH_INCHES = 37.4 // including bumpers (left to right)

    object DriveConstants {
        // --- LOOP TIMING ---
        const val ODOMETRY_LOOP_HZ = 100.0

        // --- PHYSICAL SPECS ---
        const val TRACKWIDTH_INCHES = 24.25 // front to rear
        const val WHEELBASE_INCHES = 24.25 // left to right
        const val WHEEL_COF = 1.4

        // --- SPEED LIMITS (STANDARD) ---
        const val MAX_LINEAR_SPEED_METERS_PER_SEC = 4.7244
        const val MAX_ANGULAR_SPEED_RADS_PER_SEC = 2 * PI

        // --- SPEED LIMITS (SLOW) ---
        const val SLOW_LINEAR_SPEED_METERS_PER_SEC = 1.5
        const val SLOW_ANGULAR_SPEED_RADS_PER_SEC = 0.5804

        // --- DEADBANDS & TOLERANCE ---
        const val TRANSLATION_DEADBAND = 0.1
        const val ANGULAR_DEADBAND = 0.1
        const val INTERRUPT_DEADBAND = 0.25
        const val MODULE_ALIGN_TOLERANCE_DEG = 5.0

        // --- PID CONSTANTS ---
        const val DRIVE_KP = 1.0
        const val DRIVE_KI = 0.0
        const val DRIVE_KD = 0.1
        const val DRIVE_TOL = 0.5

        const val TURN_KP = 1.0
        const val TURN_KI = 0.0
        const val TURN_KD = 0.1
        const val TURN_TOL = 0.2
    }

    object FieldConstants {

        val RED_DEPOT_SIDE = Pose2d(3.935, 7.757, Rotation2d(Math.PI/2))
        val RED_DEPOT_WALL = Pose2d(0.473, 7.243, Rotation2d(Math.PI))
        val RED_RAMP = Pose2d(13.735, 5.911, Rotation2d(0.0))
        val RED_PANTRY = Pose2d(14.991, 0.473, Rotation2d(-Math.PI/2))
        val RED_OVEN = Pose2d(15.989, 5.158, Rotation2d(Math.PI/2))

        val BLUE_DEPOT_SIDE = Pose2d(12.523, 7.755, Rotation2d(0.0))
        val BLUE_DEPOT_WALL = Pose2d(15.998, 7.237, Rotation2d(-Math.PI/2))
        val BLUE_RAMP = Pose2d(2.636, 5.862, Rotation2d(Math.PI/2))
        val BLUE_PANTRY = Pose2d(1.5, 0.477, Rotation2d(-Math.PI/2))
        val BLUE_OVEN = Pose2d(0.472, 5.121, Rotation2d(Math.PI/2))

        // --- FIELD DIMENSIONS ---
        const val FIELD_LENGTH_METERS = 648 * 0.0254
        const val FIELD_WIDTH_METERS = 324 * 0.0254

        // --- FIELD ELEMENT DIMENSIONS ---
        const val TABLE_LENGTH_METERS = 47 * 0.0254
        const val RAMP_LENGTH_METERS = 90.750 * 0.0254
        const val RAMP_HEIGHT_METERS = 24 * 0.0254
        const val RAMP_WALL_DIST_METERS = 81.531 * 0.0254
        const val PANTRY_LENGTH_METERS = 97 * 0.0254
        const val PANTRY_HEIGHT_METERS = 7 * 0.0254
        const val PANTRY_WALL_DIST_METERS = 12 * 0.0254
        const val DEPOT_LENGTH_METERS = 5 * 0.0254
        const val DEPOT_HEIGHT_METERS = 27 * 0.0254
        const val DEPOT_WALL_DIST_VERT_METERS = 27.766 * 0.0254
        const val DEPOT_WALL_DIST_HORIZ_METERS = 142.611 * 0.0254
    }

    object IntakeConstants {
        // IDS (they need to be checked)
        const val LEFT_PIVOT_ID = 9
        const val RIGHT_PIVOT_ID = 10

        const val TOP_ROLLER_ID = 11
        const val BOTTOM_ROLLER_ID = 12

        // rev weirdo
        val BOTTOM_ROLLER_TYPE = MotorType.kBrushless
        const val BOTTOM_ROLLER_SUPPLY_LIMIT = 60

        // hardware config info
        const val PIVOT_SUPPLY_LIMIT = 40.0
        const val PIVOT_STATOR_LIMIT = 80.0
        const val ROLLER_SUPPLY_LIMIT = 60.0
        const val ROLLER_STATOR_LIMIT = 90.0

        val RIGHT_PIVOT_NEUTRAL_MODE = NeutralModeValue.Brake
        val RIGHT_PIVOT_INVERSION = InvertedValue.Clockwise_Positive
        val LEFT_PIVOT_NEUTRAL_MODE = NeutralModeValue.Brake
        val LEFT_PIVOT_INVERSION = InvertedValue.Clockwise_Positive
        val TOP_ROLLER_NEUTRAL_MODE = NeutralModeValue.Brake
        val TOP_ROLLER_INVERSION = InvertedValue.CounterClockwise_Positive
        const val BOTTOM_ROLLER_INVERSION = true

        const val PIVOT_SENSOR_MECH_RATIO = 48.0
        const val TOP_ROLLER_SENSOR_MECH_RATIO = 3.0
        const val BOTTOM_ROLLER_SENSOR_MECH_RATIO = 2.0
        const val BOTTOM_ROLLER_GEARING = 2.0

        // SIM STUFF
        const val PIVOT_GEARING = 48.0
        const val PIVOT_MOI_KG_MM = 0.65112881
        const val PIVOT_ARM_LENGTH = 0.4
        const val PIVOT_MIN_RADS = 0.0
        const val PIVOT_MAX_RADS = 2.305

        const val ROLLER_MOI_KG_MM = 0.047
        const val TOP_ROLLER_GEARING = 3.0

        // SUBSYSTEM STUFF
        const val PIVOT_DOWN_RADS: Double = 0.0
        const val PIVOT_FEED_MANIP_RADS: Double = 2.24

        const val PIVOT_OVEN_ANGLE_RADS: Double = -0.6

        const val INTAKE_TOP_IN = 4.0
        const val INTAKE_SIDE_IN = 4.0
        const val INTAKE_TOP_OUT = -4.0
        const val INTAKE_SIDE_OUT = -4.0
    }

    object ElevatorConstants {
        // --- MOTOR IDS ---
        const val BOTTOM_ID = 13
        const val TOP_ID = 14

        // --- PID VALUES ---
        const val KP: Double = 16.667
        const val KI: Double = 0.1
        const val KD: Double = 0.552
        const val KA: Double = 0.03
        const val KV: Double = 5.236
        const val KG: Double = 0.294

        // --- TALON SETTINGS ---
        const val TALON_STATOR_LIMIT: Double = 60.0
        const val TALON_SUPPLY_LIMIT: Double = 90.0

        val TALON_NEUTRAL_MODE = NeutralModeValue.Brake

        // --- TALON INVERSION ---
        val BOTTOM_INVERSION = InvertedValue.CounterClockwise_Positive
        val TOP_INVERSION = InvertedValue.Clockwise_Positive

        // --- MECHANICAL SPECS ---
        const val DRUM_RADIUS: Double = 0.028648
        val CARRIAGE_MASS: Double = Units.lbsToKilograms(4.341 + 9.119)
        const val GEAR_RATIO: Double = 50.0 / 12.0
        const val MIN_ELEVATOR_HEIGHT: Double = 0.0
        const val MAX_ELEVATOR_HEIGHT: Double = 0.982
        const val TOTAL_MAX_ELEVATOR_HEIGHT: Double = 2.0574

        // --- SCORING CONSTANTS ---
        const val LEVEL_ONE_POS_METERS: Double = 0.200 // Double Check all Scoring Constants
        const val LEVEL_TWO_POS_METERS: Double = 0.4118
        const val LEVEL_THREE_POS_METERS: Double = 0.758
        const val STOW_ELEVATOR: Double = 0.0
    }

    object ManipConstants {
        const val ROLL_ID = 16
        const val WRIST_ID = 15

        // --- HARDWARE CONFIGURATION ---
        val ROLL_INVERSION = InvertedValue.CounterClockwise_Positive
        val WRIST_INVERSION = InvertedValue.Clockwise_Positive
        val WRIST_NEUTRAL_MODE = NeutralModeValue.Brake
        val ROLL_NEUTRAL_MODE = NeutralModeValue.Coast

        // --- CURRENT LIMITS (amps) ---
        const val ROLL_SUPPLY_LIMIT = 30.0
        const val ROLL_STATOR_LIMIT = 60.0
        const val WRIST_SUPPLY_LIMIT = 60.0
        const val WRIST_STATOR_LIMIT = 80.0

        // --- VELOCITY GAINS (Slot0) ---
        const val WRIST_KP = 2.50
        const val WRIST_KI = 0.0
        const val WRIST_KD = 0.0
        const val WRIST_KS = 0.00
        const val WRIST_KV = 0.0
        const val WRIST_KG = 0.0

        // --- PHYSICAL SPECS & GEARING (motor:mechanism, >1 is a reduction) ---
        const val ROLL_GEARING = 56.0 / 16.0
        const val ROLL_MOI_KG_MM = 0.0082

        // --- WRIST PIVOT (sim) ---
        const val WRIST_MOI_KG_MM = 0.034
        const val ARM_LENGTH_METERS = 0.314
        const val MIN_ANGLE_RADS = 0.0
        const val MAX_ANGLE_RADS = Math.PI
        const val WRIST_GEARING = 32.0 / 12.0

        const val MANIP_OUTTAKE_VOLTAGE = -7.0
        const val MANIP_INTAKE_VOLTAGE = 6.0

        // --- SCORING ---
        const val LEVEL_ONE_POS_RADS: Double = 11.7
        const val LEVEL_TWO_POS_RADS: Double = 11.7
        const val LEVEL_THREE_POS_RADS: Double = 11.7
        const val STOW_MANIP: Double = 3.30
    }

    enum class PantryLevel(
        val elevatorPos: Double,
        val manipPos: Double
    ) {
        L1(ElevatorConstants.LEVEL_ONE_POS_METERS, ManipConstants.LEVEL_ONE_POS_RADS),
        L2(ElevatorConstants.LEVEL_TWO_POS_METERS, ManipConstants.LEVEL_TWO_POS_RADS),
        L3(ElevatorConstants.LEVEL_THREE_POS_METERS, ManipConstants.LEVEL_THREE_POS_RADS)
    }

    object VisionConstants {
        // --- APRIL TAG FIELD ---
        val BUNNYBOTS_FIELD_LAYOUT: AprilTagFieldLayout =
            AprilTagFieldLayout(
                Filesystem.getDeployDirectory().absolutePath + "/Bunnybots_2026.json",
            )

        // --- QUESTNAV STDDEV ---
        val QUESTNAV_STD_DEV =
            VecBuilder.fill(
                0.02,
                0.02,
                0.0872665,
            )

        // --- ROBOT TO QUESTNAV TRANSFORMATION
        val ROBOT_QUESTNAV = Transform3d(
            -0.2361,
            0.006,
            0.378,
            Rotation3d(
                0.0,
                0.0,
                180.0
            ),
        )

        // --- STD DEVS ---
        const val LINEAR_STD_DEV_BASELINE_METERS = 0.02

        // --- CAMERA NAMES ---
        const val CAMERA_ONE_NAME: String = "arducam-right"
        const val CAMERA_TWO_NAME: String = "arducam-left"

        // --- ROBOT TO CAMERA TRANSFORMATION ---
        val ROBOT_TO_CAMERA_ONE: Pose3d = Pose3d(
            -0.200,
            -0.174,
            0.162,
            Rotation3d(
                0.0,
                0.0,
                Units.degreesToRadians(0.0)
            )
        )
        val ROBOT_TO_CAMERA_TWO: Pose3d = Pose3d(
            -0.200,
            -0.174,
            0.162,
            Rotation3d(
                0.0,
                0.0,
                Units.degreesToRadians(0.0)
            )
        )

        // --- THRESHOLDS ---
        const val MAX_AMBIGUITY = 0.15 // check rly quick
        const val MAX_Z_ERROR_METERS = 0.5 // check
        const val ANGULAR_STD_DEV_BASELINE_RADIANS = 0.06

        val CAMERA_STD_DEV_FACTORS: DoubleArray =
            doubleArrayOf(
                1.0,
                1.0,
            )
    }
}

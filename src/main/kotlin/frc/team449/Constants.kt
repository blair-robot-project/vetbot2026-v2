package frc.team449

import kotlin.math.PI
import com.ctre.phoenix6.signals.InvertedValue
import com.ctre.phoenix6.signals.NeutralModeValue
import edu.wpi.first.math.util.Units
import edu.wpi.first.wpilibj.RobotBase

object Constants{
    // --- OPERATIONAL MODES ---
    enum class Mode {
        REAL,
        SIM,
        REPLAY
    }

    val CURRENT_MODE: Mode = if (RobotBase.isReal()) Mode.REAL else Mode.SIM
    const val TUNING_MODE: Boolean = false

    // --- SYSTEM TIMING ---
    const val LOOP_TIME = 0.02

    // --- PHYSICAL SPECS ---
    const val ROBOT_MASS_KG = 59.8
    const val ROBOT_WIDTH_INCHES = 37.4 // including bumpers (front to rear)
    const val ROBOT_LENGTH_INCHES = 37.4 // including bumpers (left to right)

    object DriveConstants {
        // --- LOOP TIMING ---
        const val ODOMETRY_LOOP_HZ = 100.0

        // --- PHYSICAL SPECS ---
        const val TRACKWIDTH_INCHES = 21.75 // front to rear
        const val WHEELBASE_INCHES = 21.75 // left to right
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
    }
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
    }

    object FieldConstants {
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
        const val MAX_ELEVATOR_HEIGHT: Double = 2.0574
    }
}

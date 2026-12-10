package frc.team449

import com.ctre.phoenix6.signals.InvertedValue
import com.ctre.phoenix6.signals.NeutralModeValue
import com.revrobotics.spark.SparkLowLevel.MotorType
import edu.wpi.first.wpilibj.RobotBase

/**
 * The Constants class provides a convenient place for teams to hold robot-wide numerical or boolean
 * constants. This class should not be used for any other purpose. All constants should be declared
 * globally (i.e. public static). Do not put anything functional in this class.
 *
 *
 * It is advised to statically import this class (or one of its inner classes) wherever the
 * constants are needed, to reduce verbosity.
 */
object Constants {
    const val LOOP_TIME = 0.02

    enum class Mode {
        REAL,
        SIM,
        REPLAY
    }

    val CURRENT_MODE: Mode = if (RobotBase.isReal()) Mode.REAL else Mode.SIM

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
        val RIGHT_PIVOT_INVERSION = InvertedValue.CounterClockwise_Positive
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
        const val PIVOT_FEED_MANIP_ANGLE_RADS: Double = 2.305
        const val PIVOT_DOWN_RADS: Double = 0.0
        const val PIVOT_DEPOT_ANGLE_RADS: Double = 0.0
        const val PIVOT_OVEN_ANGLE_RADS: Double = 0.63112701
    }
}

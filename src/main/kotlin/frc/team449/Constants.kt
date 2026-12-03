package frc.team449

import com.ctre.phoenix6.signals.InvertedValue
import com.ctre.phoenix6.signals.NeutralModeValue
import edu.wpi.first.wpilibj.RobotBase

object Constants {
    const val LOOP_TIME = 0.02

    object ManipConstants {
        const val ROLL_ID = 16
        const val WRIST_ID = 15

        // --- HARDWARE CONFIGURATION ---
        val ROLL_INVERSION = InvertedValue.CounterClockwise_Positive
        val WRIST_INVERSION = InvertedValue.CounterClockwise_Positive
        val WRIST_NEUTRAL_MODE = NeutralModeValue.Brake
        val ROLL_NEUTRAL_MODE = NeutralModeValue.Coast

        // --- CURRENT LIMITS (amps) ---
        const val ROLL_SUPPLY_LIMIT = 30.0
        const val ROLL_STATOR_LIMIT = 60.0
        const val WRIST_SUPPLY_LIMIT = 30.0
        const val WRIST_STATOR_LIMIT = 60.0

        // --- VELOCITY GAINS (Slot0) ---
        const val WRIST_KP = 20.0
        const val WRIST_KI = 0.0
        const val WRIST_KD = 0.0
        const val WRIST_KS = 0.0
        const val WRIST_KV = 0.12
        const val WRIST_KG = 0.5

        // --- PHYSICAL SPECS & GEARING (motor:mechanism, >1 is a reduction) ---
        const val ROLL_GEARING = 56.0 / 16.0
        const val ROLL_MOI_KG_MM = 0.0082

        // --- WRIST PIVOT (sim) ---
        const val WRIST_MOI_KG_MM = 0.034
        const val ARM_LENGTH_METERS = 0.314
        const val MIN_ANGLE_RADS = 0.0
        const val MAX_ANGLE_RADS = Math.PI
        const val WRIST_GEARING = 32.0 / 12.0

        const val ROLL_VOLTAGE = 6.0 // random

        // --- OPERATIONAL MODES ---
        enum class Mode {
            REAL,
            SIM,
            REPLAY
        }

        val CURRENT_MODE: Mode = if (RobotBase.isReal()) Mode.REAL else Mode.SIM
    }
}

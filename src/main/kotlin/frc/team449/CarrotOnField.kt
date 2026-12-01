package frc.team449

import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.geometry.Rotation2d
import edu.wpi.first.math.geometry.Translation2d
import edu.wpi.first.units.Units
import edu.wpi.first.units.Units.Inches
import edu.wpi.first.units.Units.Kilograms
import org.dyn4j.geometry.Circle
import org.dyn4j.geometry.Rectangle
import org.ironmaple.simulation.gamepieces.GamePieceOnFieldSimulation

class CarrotOnField(
    initialPosition: Translation2d,
    horizontal: Boolean,
    initialRotation: Rotation2d = Rotation2d.kZero
) : GamePieceOnFieldSimulation(
    if (horizontal) CARROT_HORIZONTAL_INFO else CARROT_VERTICAL_INFO,
    Pose2d(
        initialPosition,
        initialRotation,
    ),
) {
    companion object {
        val CARROT_HORIZONTAL_INFO =
            GamePieceInfo(
                "Horizontal Carrot",
                Rectangle(
                    Inches.of(18.0).`in`(Units.Meters),
                    Inches.of(6.0).`in`(Units.Meters),
                ),
                Inches.of(6.0),
                Kilograms.of(0.647),
                1.8,
                5.0,
                0.8,
            )

        val CARROT_VERTICAL_INFO =
            GamePieceInfo(
                "Vertical Carrot",
                Circle(
                    Inches.of(6.0).`in`(Units.Meters),
                ),
                Inches.of(18.0),
                Kilograms.of(0.647),
                1.8,
                5.0,
                0.8,
            )
    }
}

package frc.team449.commands

import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.wpilibj.DriverStation
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import frc.team449.Constants
import frc.team449.RobotContainer
import kotlin.random.Random

class AutoAuto: SubsystemBase() {

    // save different starting versions of weights for different game strats

    val weights = mutableMapOf(
        // intake:
        "depot-side" to mutableListOf(0.0, 0.0, 0.0, 0.2, 0.2, 0.25, 0.35),
        "depot-wall" to mutableListOf(0.0, 0.0, 0.0, 0.2, 0.2, 0.25, 0.35),
        "ramp" to mutableListOf(0.0, 0.0, 0.0, 0.0, 0.2, 0.3, 0.5), // it has to be a carrot cake?

        // assume only hold 1 game piece at a time
        // score:
        "oven" to mutableListOf(0.6, 0.4, 0.0, 0.0, 0.0, 0.0, 0.0),
        "l1" to mutableListOf(0.6, 0.4, 0.0, 0.0, 0.0, 0.0, 0.0),
        "l2" to mutableListOf(0.6, 0.4, 0.0, 0.0, 0.0, 0.0, 0.0),
        "l3" to mutableListOf(0.6, 0.4, 0.0, 0.0, 0.0, 0.0, 0.0)
    )

    val actions = mutableListOf("depot-side", "depot-wall", "ramp", "oven", "l1", "l2", "l3")

    var state = "l1" // arbitrary, shld match with end of auto
    var lastState = state

    var pose = Pose2d()

    var cycles = 0

    var carrotsToCake = 0

//    fun next(): Command =
//        runOnce {
//            update()
//        }

    fun getNext(): Pose2d {
        cycles++
        println(state)

        if (state == "oven") {
            carrotsToCake++
        }

        if (state == "ramp") {
            carrotsToCake=0
        }

        val currentWeights = weights[state]
        val random = Random.nextDouble()
        var totalWeight = 0.0
        for (weight in currentWeights!!.indices) {
            totalWeight += currentWeights[weight]
            if (random < totalWeight) {
                lastState = state
                state = actions[weight]
                break
            }
        }

        if (carrotsToCake == 3) {
            state = "ramp"
        }

        if (carrotsToCake == 2 && lastState != "oven") {
            state = "oven"
        }

        when (state) {
            "depot-side" -> {
                pose = if (DriverStation.getAlliance()
                        .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
                ) {
                    Constants.FieldConstants.BLUE_DEPOT_SIDE
                } else Constants.FieldConstants.RED_DEPOT_SIDE
            }

            "depot-wall" -> {
                pose = if (DriverStation.getAlliance()
                        .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
                ) {
                    Constants.FieldConstants.BLUE_DEPOT_WALL
                } else Constants.FieldConstants.RED_DEPOT_WALL
            }

            "ramp" -> {
                pose = if (DriverStation.getAlliance()
                        .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
                ) {
                    Constants.FieldConstants.BLUE_RAMP
                } else Constants.FieldConstants.RED_RAMP
            }

            "l1" -> {
                pose = if (DriverStation.getAlliance()
                        .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
                ) {
                    Constants.FieldConstants.BLUE_PANTRY
                } else Constants.FieldConstants.RED_PANTRY
            }

            "l2" -> {
                pose = if (DriverStation.getAlliance()
                        .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
                ) {
                    Constants.FieldConstants.BLUE_PANTRY
                } else Constants.FieldConstants.RED_PANTRY
            }

            "l3" -> {
                pose = if (DriverStation.getAlliance()
                        .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
                ) {
                    Constants.FieldConstants.BLUE_PANTRY
                } else Constants.FieldConstants.RED_PANTRY
            }

            "oven" -> {
                pose = if (DriverStation.getAlliance()
                        .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
                ) {
                    Constants.FieldConstants.BLUE_OVEN
                } else Constants.FieldConstants.RED_OVEN
            }
        }

        return pose
    }
//
//    fun getCurrentPose(): Pose2d {
//        println("returning pose: $pose")
//        return pose
//    }

}
package frc.team449.commands

import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.wpilibj.DriverStation
import edu.wpi.first.wpilibj2.command.SubsystemBase
import frc.team449.Constants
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

    val bluePoses = mutableMapOf(
        "depot-side" to Constants.FieldConstants.BLUE_DEPOT_SIDE,
        "depot-wall" to Constants.FieldConstants.BLUE_DEPOT_WALL,
        "ramp" to Constants.FieldConstants.BLUE_RAMP,
        "oven" to Constants.FieldConstants.BLUE_OVEN,
        "l1" to Constants.FieldConstants.BLUE_PANTRY,
        "l2" to Constants.FieldConstants.BLUE_PANTRY,
        "l3" to Constants.FieldConstants.BLUE_PANTRY
    )

    val redPoses = mutableMapOf(
        "depot-side" to Constants.FieldConstants.RED_DEPOT_SIDE,
        "depot-wall" to Constants.FieldConstants.RED_DEPOT_WALL,
        "ramp" to Constants.FieldConstants.RED_RAMP,
        "oven" to Constants.FieldConstants.RED_OVEN,
        "l1" to Constants.FieldConstants.RED_PANTRY,
        "l2" to Constants.FieldConstants.RED_PANTRY,
        "l3" to Constants.FieldConstants.RED_PANTRY
    )

    val actions = mutableListOf("depot-side", "depot-wall", "ramp", "oven", "l1", "l2", "l3")

    //var state = ""
    var lastState = "depot-side" // arbitrary, shld match with end of auto
    // u assume u ALREADY DID the lastState

    var pose = Pose2d()

    var cycles = 0

    var carrotsToCake = 0

    var carrotsL1 = 0
    var carrotsL2 = 0
    var carrotsL3 = 0

//    fun next(): Command =
//        runOnce {
//            update()
//        }

    fun getNext(): Pose2d {
        cycles++

        if (lastState == "oven") {
            carrotsToCake++
        }

        if (lastState == "ramp") {
            carrotsToCake=0
        }

        if (lastState == "l1") { // so we assume you've already done this
            carrotsL1 ++

            val newL1WeightDepot = weights["depot-side"]!![4] * (5.0-carrotsL1)/(6.0-carrotsL1)
            val newL1WeightRamp = weights["depot-side"]!![4] * (5.0-carrotsL1)/(6.0-carrotsL1)
            updateCarrotLevel(4, newL1WeightDepot, newL1WeightRamp)
        }
        if (lastState == "l2") {
            carrotsL2 ++

            val newL2WeightDepot = weights["depot-side"]!![5] * (5.0-carrotsL2)/(6.0-carrotsL2)
            val newL2WeightRamp = weights["ramp"]!![5] * (5.0-carrotsL2)/(6.0-carrotsL2)
            updateCarrotLevel(5, newL2WeightDepot, newL2WeightRamp)
        }
        if (lastState == "l3") {
            carrotsL3 ++

            //val newL3WeightDepot = 0.35 - 0.07 * carrotsL3 // shldnt be the hardcoded init, it shld be the running one or smth
            val newL3WeightDepot = weights["depot-side"]!![6] * (5.0-carrotsL3)/(6.0-carrotsL3) // some bs lowkey
            val newL3WeightRamp = weights["ramp"]!![6] * (5.0-carrotsL3)/(6.0-carrotsL3)

            updateCarrotLevel(6, newL3WeightDepot, newL3WeightRamp)
        }

        println("last state (ALREADY DONE): $lastState")
        println("carrots l1: $carrotsL1, carrots l2: $carrotsL2, carrots l3: $carrotsL3")
        println()
        printWeights()

        val currentWeights = weights[lastState]
        val random = Random.nextDouble()
        var totalWeight = 0.0
        for (weight in currentWeights!!.indices) {
            totalWeight += currentWeights[weight]
            if (random < totalWeight) {

                lastState = actions[weight] // this is what we wanna tell the autoscore to do after this func
                // state = "" // most pointless variable ive seen in my life
                break
            }
        }

        // now the lastState is not actually done, and state is what u wanna go to

        if (carrotsToCake == 3) {
            lastState = "ramp"
        }

        if (carrotsToCake == 2 && (lastState == "l1" || lastState == "l2" || lastState == "l3")) {
            lastState = "oven"
        }

        println("chosen state: $lastState")

        pose = if (DriverStation.getAlliance()
                .orElse(DriverStation.Alliance.Blue) == DriverStation.Alliance.Blue
        ) {
            bluePoses[lastState]!!
        } else redPoses[lastState]!!

        return pose
    }

    fun updateCarrotLevel(index: Int, newWeightDepot: Double, newWeightRamp: Double) { // index 4, 5, 6 -> l1, l2, l3
        //println("updating carrot level${index-3}")
        val depotWeightChange = weights["depot-side"]!![index] - newWeightDepot
        //println("depot weight change $depotWeightChange")
        val rampWeightChange = weights["ramp"]!![index] - newWeightRamp

        weights["depot-side"]!![index] = newWeightDepot
        weights["depot-wall"]!![index] = newWeightDepot
        weights["ramp"]!![index] = newWeightRamp

        if (index == 6) { // l3
            //println("weights for l3")
            val weight1 = distWeightsOnLevel(5, depotWeightChange, rampWeightChange)
            val weight2 = distWeightsOnLevel(4, weight1.first, weight1.second)
            addToOven(weight2.first, weight2.second)
        }
        if (index == 5) { // l2
            //println("weights for l2")
            val weight1 = distWeightsOnLevel(6, depotWeightChange, rampWeightChange)
            //println("remaining depot weight after giving to l3: ${weight1.first}")
            val weight2 = distWeightsOnLevel(4, weight1.first, weight1.second)
            addToOven(weight2.first, weight2.second)
        }
        if (index == 4) { // l1
            //println("weights for l1")
            val weight1 = distWeightsOnLevel(6, depotWeightChange, rampWeightChange)
            val weight2 = distWeightsOnLevel(5, weight1.first, weight1.second)
            addToOven(weight2.first, weight2.second)
        }

        // oven is unlimited so jst add weight to that
    }

    fun distWeightsOnLevel(index: Int, remWeightDepot: Double, remWeightRamp: Double): Pair<Double, Double> {
        var weightDepot = remWeightDepot
        var weightRamp = remWeightRamp

        var carrotsOnLevel = 0
        when (index) {
            6 -> carrotsOnLevel = carrotsL3
            5 -> carrotsOnLevel = carrotsL2
            4 -> carrotsOnLevel = carrotsL1
        }

        weights["depot-side"]!![index] += ((5-carrotsOnLevel)/5.0) * weightDepot
        weights["depot-wall"]!![index] += ((5-carrotsOnLevel)/5.0) * weightDepot
        weightDepot -= ((5-carrotsOnLevel)/5.0) * weightDepot

        weights["ramp"]!![index] += ((5-carrotsOnLevel)/5.0) * weightRamp
        weightRamp -= ((5-carrotsOnLevel)/5.0) * weightRamp

        return Pair(weightDepot, weightRamp)
    }

    fun addToOven(remWeightDepot: Double, remWeightRamp: Double) {
        weights["depot-side"]!![3] += remWeightDepot
        weights["depot-wall"]!![3] += remWeightDepot
        weights["ramp"]!![3] += remWeightRamp
    }

    fun printWeights() {
        println("from depot side: ")
        for (weight in weights["depot-side"]!!) {
            print("%.2f".format(weight))
            print(" ")
        }

        println()

        println("from depot wall: ")
        for (weight in weights["depot-wall"]!!) {
            print("%.2f".format(weight))
            print(" ")
        }
        println()

        println("from ramp: ")
        for (weight in weights["ramp"]!!) {
            print("%.2f".format(weight))
            print(" ")
        }
        println()
        //println("---------------------------------------------------------")
    }

}
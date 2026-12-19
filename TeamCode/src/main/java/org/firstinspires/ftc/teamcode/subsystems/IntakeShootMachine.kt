package org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.subsystems

import android.util.Log
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.GerthaHardwareMap
import org.firstinspires.ftc.teamcode.GerthaHardwareMap.*
import kotlin.math.abs

class IntakeShootMachine(private val hw: GerthaHardwareMap, private var isAuto: Boolean = false) {

    //TODO first loop justTransitioned, switch to continuous??

    enum class State {
        OFF,
        ON, //Intake and transfer
        OUTTAKE, //eject
        PRE_SHOOT, //Ball stop
        SHOOT //check for nectar
    }

    lateinit var state: State
    lateinit var prevState: State

    var continuous = false;

    var justTransitioned = true

    companion object {
        private val INTAKE_POWER = 1.0
        private val OUTTAKE_POWER = -1.0
        private val SHOOT_POWER = 1.0
    }

    private var conditionContiniousStartTimeNs: Long = 0L
    private var stateStartTimeNs: Long = 0L

    private var lastDistance = 0.0

    fun init(){
        state = State.OFF
        prevState = State.ON
        hw.pollenBallStop.position = POLLEN_STOP
        //??
    }

    fun update(robotState: RobotState, gamepadState: GamepadState){

//        val chokeRed = hw.color.red()
//        val chokeBlue = hw.color.blue()
//        val chokeGreen = hw.color.green()

        val wedgeRed = hw.wedgeColor.red()
        val wedgeBlue = hw.wedgeColor.blue()
        val wedgeGreen = hw.wedgeColor.green()

        if (state != State.SHOOT || state != State.PRE_SHOOT){

//            if(chokeRed < 400) {
//                if (chokeBlue - chokeGreen > 20 && chokeBlue - chokeRed > 20) {
//                    Log.i("color", "blue with $chokeRed, $chokeGreen, $chokeBlue")
//                    state = State.OUTTAKE
//                }
//                else if (chokeRed - chokeBlue > 20 && chokeRed - chokeGreen > 20) {
//                    Log.i("color", "red with $chokeRed, $chokeGreen, $chokeBlue")
//                    state = State.OUTTAKE
//                }
//            }

            if (wedgeRed < 170){
                if (wedgeBlue - wedgeGreen > 20 && wedgeBlue - wedgeRed > 20) {
                    Log.i("color", "blue with $wedgeRed, $wedgeGreen, $wedgeBlue")
                    state = State.OUTTAKE
                }
                else if (wedgeRed - wedgeBlue > 20 && wedgeRed - wedgeGreen > 20) {
                    Log.i("color", "red with $wedgeRed, $wedgeGreen, $wedgeBlue")
                    state = State.OUTTAKE
                }
            }
        }

        justTransitioned = (state != prevState)
        if (justTransitioned){
            Log.i("lastStateTime", getElapsedSec(stateStartTimeNs).toString())
            clearTimers()
        }

        prevState = state

        Log.i("intake", state.toString())

        when (state) {
            State.OFF -> {
                if (justTransitioned) {
                    hw.setIntakePower(0.0)
                }
                if (gamepadState.rb1){
                    state = State.ON
                } else if (gamepadState.lb1) {
                    state = State.OUTTAKE
                } else if (gamepadState.b2 || gamepadState.b1) {
                    state = State.PRE_SHOOT
                }
            }
            State.ON -> {
                val chokeDistance = hw.color.getDistance(DistanceUnit.CM)
                if (justTransitioned) {
                    hw.pollenBallStop.position = POLLEN_STOP
                    hw.setIntakePower(INTAKE_POWER)
                }
                if(chokeDistance < DISTANCE_THRESHOLD) {
                   if (conditionContiniousStartTimeNs == 0L){
                       conditionContiniousStartTimeNs = System.nanoTime()
                   } else if (getElapsedSec(conditionContiniousStartTimeNs) > 0.6){
                       state = State.OFF
                   }
                } else {
                    conditionContiniousStartTimeNs = 0L
                }

                if (gamepadState.rb1){
                    state = State.OFF
                }
                if (gamepadState.lb1){
                    state = State.OUTTAKE
                }
            }
            State.OUTTAKE -> {
                if (justTransitioned) {
                    hw.setIntakePower(OUTTAKE_POWER)
                }
                if (getElapsedSec(stateStartTimeNs) > 0.1){
                    state = State.OFF
                }
            }
            State.PRE_SHOOT -> {
                if (justTransitioned){
                    if (hw.pollenBallStop.position != POLLEN_GO) {
                        hw.pollenBallStop.position = POLLEN_GO
                    }
                }
                if(abs(hw.pollenShooter.velocity - AUTO_SHOOT_SPEED) < 40.0 && isAuto) {
                    if (conditionContiniousStartTimeNs == 0L){
                        conditionContiniousStartTimeNs = System.nanoTime()
                    } else if (getElapsedSec(conditionContiniousStartTimeNs) > 0.6){
                        Log.i("shoot", "continuous done was continuous")
                        isAuto = false
                        state = State.SHOOT
                    }
                } else {
                    conditionContiniousStartTimeNs = 0L
                }
                if (getElapsedSec(stateStartTimeNs) > 5.0 || !isAuto){
                    Log.i("shoot", "timed out or wasn't first shot")
                    state = State.SHOOT
                }


            }
            State.SHOOT -> {
                if (justTransitioned){
                    hw.setIntakePower(SHOOT_POWER)
                    hw.PUSH_THRESHOLD = 0.0
                    clearTimers()
                    Log.i("intake", getElapsedSec(stateStartTimeNs).toString())
                }
                Log.i("powerI", hw.rightIntake.power.toString())
                if (getElapsedSec(stateStartTimeNs) > 1.5){
                    state = State.OFF
                    hw.pollenBallStop.position = POLLEN_STOP
                    hw.PUSH_THRESHOLD = 60.0
                }
            }

        }

        Log.i("intake", state.toString())
    }
    private fun getElapsedSec(startTimeNs: Long): Double {
        return (System.nanoTime() - startTimeNs) / 1_000_000_000.0
    }

    private fun clearTimers() {
        val now = System.nanoTime()
        conditionContiniousStartTimeNs = 0L
        stateStartTimeNs = now
    }
}
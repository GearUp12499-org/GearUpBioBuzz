package org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.GerthaHardwareMap
import org.firstinspires.ftc.teamcode.ShooterImpl
import org.firstinspires.ftc.teamcode.hardware.RobotPose
import org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.hardware.PoseSet
import org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.subsystems.AimingMachine
import org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.subsystems.GamepadState
import org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.subsystems.RobotState
import org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.subsystems.TurretImplPID

@TeleOp
class TurretTest: LinearOpMode() {

    lateinit var hw: GerthaHardwareMap

    override fun runOpMode() {

        hw = GerthaHardwareMap(hardwareMap)
        val poseSet = PoseSet(true)
        val robotState = RobotState(hw, poseSet = poseSet)
        val aimingMachine = AimingMachine(hw, poseSet, robotState)
        val gamepadState = GamepadState(gamepad1, gamepad2)

        var target = 0.0

        robotState.init(RobotPose(0.0, 0.0, 0.0))

        waitForStart()

        aimingMachine.init()
        aimingMachine.state = AimingMachine.State.TEST_TURRET
        while (opModeIsActive()){
            val start = System.nanoTime()
            if (gamepadState.rt1) {
                aimingMachine.TEST += 90.0
            }
            else if (gamepadState.lt1) {
                aimingMachine.TEST -= 90.0
            }

            if (gamepadState.rb1){
                TurretImplPID.kv += 0.0001
            }
            else if (gamepadState.lb1) {
                TurretImplPID.kv -= 0.0001
            }

            if (gamepadState.a1) {
                TurretImplPID.ki += 0.0001
            }
            else if (gamepadState.b1) {
                TurretImplPID.ki -= 0.0001
            }

            if (gamepadState.start1) {
                TurretImplPID.kd += 0.00001
            }
            else if (gamepadState.jx1 > 0.5) {
                TurretImplPID.kd -= 0.00001
            }

            if(gamepadState.a2) {
                TurretImplPID.ks += 0.001
            }
            else if (gamepadState.b2) {
                TurretImplPID.ks -= 0.001
            }

            val currentTicks = hw.pollenTurretEncoder.getCurrentPosition()
            telemetry.addData("ks", TurretImplPID.ks)
            telemetry.addData("kp", TurretImplPID.kp)
            telemetry.addData("ki", TurretImplPID.ki)
            telemetry.addData("kd", TurretImplPID.kd*10)
            telemetry.addData("kv", TurretImplPID.kv)
            telemetry.addData("additional fudge", aimingMachine.TEST)
            telemetry.addData("right hive", robotState.rightHive)
//            telemetry.addData("ticks", currentTicks)
            telemetry.addData("degrees", currentTicks/ TurretImplPID.TICKS_PER_DEGREE)
            telemetry.update()

//            turretImplPID.targetDeg = target

            robotState.update()
            gamepadState.update()
            aimingMachine.update(robotState, gamepadState)

            while ((System.nanoTime()-start)/1e9 < 0.055){
                sleep(1)
            }


        }
    }
}
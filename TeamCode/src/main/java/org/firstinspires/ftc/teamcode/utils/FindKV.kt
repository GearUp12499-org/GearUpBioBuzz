package org.firstinspires.ftc.teamcode.utils

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.GerthaHardwareMap

@TeleOp
class FindKV: LinearOpMode() {
    override fun runOpMode() {
        val hardware = GerthaHardwareMap(hardwareMap)
        var power = 0.0
        waitForStart()
        while(opModeIsActive()){
            if(gamepad1.aWasPressed()){
                power += 0.001
            }
            if(gamepad1.bWasPressed()){
                power -= 0.001
            }
            hardware.pollenTurret.power = power
            telemetry.addData("Power",hardware.pollenTurret.power)
            telemetry.update()
        }
    }

}
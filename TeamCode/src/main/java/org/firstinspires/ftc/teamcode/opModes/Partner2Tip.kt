package org.firstinspires.ftc.teamcode.opModes

import org.firstinspires.ftc.teamcode.hardware.RobotPose
import org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.opModes.LinearAuto

abstract class Partner2Tip(isRed: Boolean) : LinearAuto(isRed) {

    override val autoSequence = listOf(
        State.WAIT_FOR_LEFT_TIP,
        State.DRIVE_TO_SCORE,
        State.SHOOT,
        State.DRIVE_TO_OTHER_FLOWER,
        State.PICKUP_OTHER_FLOWER,
        State.SCAN_HIVE,
        State.SHOOT,
//        State.DRIVE_TO_DRIVER_FLOWER,
//        State.PICKUP_DRIVER_FLOWER,
//        State.SCAN_HIVE,
//        State.DRIVE_TO_SCORE,
//        State.SHOOT,
//        State.DRIVE_TO_GARDEN,
//        State.PICKUP_GARDEN,
//        State.DRIVE_TO_SCAN_POS,
//        State.SCAN_HIVE,
//        State.DRIVE_TO_SCORE,
//        State.SHOOT,
        State.PREPARK,
        State.PARK
    )

    override var startPose = poseSet.CORNER_START
}
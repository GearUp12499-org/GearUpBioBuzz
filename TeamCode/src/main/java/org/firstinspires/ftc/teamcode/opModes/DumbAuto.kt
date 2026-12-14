package org.firstinspires.ftc.teamcode.org.firstinspires.ftc.teamcode.opModes

abstract class DumbAuto(isRed: Boolean): LinearAuto(isRed) {

    override val autoSequence = listOf(
//        State.WAIT_FOR_LEFT_TIP,
//        State.DRIVE_TO_SCORE,
//        State.SHOOT,
//        State.WAIT_UNDER_HIVE,
//        State.WAIT_FOR_TIME,
//        State.DRIVE_TO_LEFT_SCORE,
        State.PREPARK,
        State.PARK
//        State.PREPARK,
////        State.PARK_LEFT
//        State.WAIT_FOR_LEFT_TIP,
//        State.PREPARK,
//        State.PARK_LEFT
    )

    override var startPose = poseSet.CORNER_START
}
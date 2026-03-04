package org.firstinspires.ftc.teamcode.testing._1_10

import com.andreidurlea.corecontrol.opModesFeature.CoreTeleOp
import com.qualcomm.robotcore.eventloop.opmode.TeleOp

@TeleOp(name = "Test 1 (Kotlin)", group = "Z_CoreControl Testing: OpModeFeature")
class Test1CoreOpMode : CoreTeleOp() {
    override fun onMainLoop() {
        telemetry.addLine("Test Passed!")

    }
}
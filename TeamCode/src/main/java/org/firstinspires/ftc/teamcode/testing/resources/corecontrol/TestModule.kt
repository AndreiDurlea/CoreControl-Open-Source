package org.firstinspires.ftc.teamcode.testing.resources.corecontrol

import com.qualcomm.robotcore.hardware.HardwareMap
import com.andreidurlea.corecontrol.modulesFeature.Module

object TestModule : Module(TestSubModule, TestSubModule2) {

    var string = ""
    override fun onInit() {
        string = "Initialized "
    }
    override fun onStart() {
        string += "Started "
    }

    override fun telemetry(): String = string
}
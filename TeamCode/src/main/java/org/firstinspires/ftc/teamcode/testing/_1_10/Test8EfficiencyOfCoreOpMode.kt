package org.firstinspires.ftc.teamcode.testing._1_10

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.andreidurlea.corecontrol.commandsFeature.EmptyCommand
import com.andreidurlea.corecontrol.opModesFeature.CoreTeleOp
import org.firstinspires.ftc.teamcode.testing.resources.corecontrol.TestModule

@TeleOp(name = "Test 8 (Kotlin)", group = "Z_CoreControl Testing: OpModeFeature")
class Test8EfficiencyOfCoreOpMode : CoreTeleOp(
    TestModule, TestModule, TestModule, TestModule, TestModule,
    // 5 Modules, insane
    displayCommandsLogTelemetry = false,
    displayCommandsTelemetry = false,
    displayModulesTelemetry = false
) {

    override fun onLoop() {

        EmptyCommand().register() // 2 Commands each loop, insane
        EmptyCommand().register()
    }
}
package org.firstinspires.ftc.teamcode.demo;

import com.andreidurlea.corecontrol.buttonsFeature.Button;
import com.andreidurlea.corecontrol.opModesFeature.CoreTeleOp;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import kotlin.Unit;

@TeleOp(name = "Demo TeleOp", group = "Demo")
public class DemoTeleOp extends CoreTeleOp {

    Button switchModule = new Button(() -> gamepad1.cross);

    @Override public void registerModules() {
        addModule(DemoModule.INSTANCE);
        addModule(DemoSubmodule.INSTANCE);
    }

    @Override public void onMainLoop() {
        if(switchModule.getPressed()) {
            DemoModule.INSTANCE.autoSequence.register();
        }

        if(switchModule.getReleased()) {
            // runs smth
        }
    }
}

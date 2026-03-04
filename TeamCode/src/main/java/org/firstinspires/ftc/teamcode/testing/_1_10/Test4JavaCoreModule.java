package org.firstinspires.ftc.teamcode.testing._1_10;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.andreidurlea.corecontrol.opModesFeature.CoreTeleOp;
import org.firstinspires.ftc.teamcode.testing.resources.corecontrol.TestJavaModule;
import org.firstinspires.ftc.teamcode.testing.resources.corecontrol.TestJavaSubModule;

@TeleOp(name="Test 4 (Java)", group="Z_CoreControl Testing: OpModeFeature")
public class Test4JavaCoreModule extends CoreTeleOp {
    @Override public void registerModules() {
        addModule(TestJavaModule.INSTANCE, TestJavaSubModule.INSTANCE);
    }
}

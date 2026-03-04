package org.firstinspires.ftc.teamcode.testing.resources.corecontrol;

import com.qualcomm.robotcore.hardware.HardwareMap;

import com.andreidurlea.corecontrol.modulesFeature.Module;

public class TestJavaModule extends Module {
    String string = "";

    public static TestJavaModule INSTANCE = new TestJavaModule();

    @Override public void onInit() {
        string += "Initialized ";
    }

    @Override public void onStart() {
        string += "Started ";
    }

    @Override public String telemetry() {
        return string;
    }
}

package org.firstinspires.ftc.teamcode.demo;

import com.andreidurlea.corecontrol.commandsFeature.EmptyCommand;
import com.andreidurlea.corecontrol.modulesFeature.CoreModule;
import com.andreidurlea.corecontrol.opModesFeature.CoreAuto;

public class DemoAuto extends CoreAuto {
    public DemoAuto() {
        super(
                new DemoModule[]{
                        DemoModule.INSTANCE,
                },
                new EmptyCommand(),
                new EmptyCommand()
        );
    }
}

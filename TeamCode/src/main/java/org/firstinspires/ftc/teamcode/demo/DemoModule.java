package org.firstinspires.ftc.teamcode.demo;

import static com.andreidurlea.corecontrol.commandsFeature.SequentialCommandGroupKt.sequentially;
import static com.andreidurlea.corecontrol.miscellaneous.GlobalObjectsKt.hardwareMapEverywhere;
import static com.andreidurlea.corecontrol.miscellaneous.GlobalObjectsKt.telemetryEverywhere;

import com.andreidurlea.corecontrol.commandsFeature.Command;
import com.andreidurlea.corecontrol.commandsFeature.InstantCommand;
import com.andreidurlea.corecontrol.commandsFeature.ParallelCommandGroup;
import com.andreidurlea.corecontrol.commandsFeature.RacingCommandGroup;
import com.andreidurlea.corecontrol.commandsFeature.SequentialCommandGroup;
import com.andreidurlea.corecontrol.commandsFeature.TimedCommand;
import com.andreidurlea.corecontrol.modulesFeature.Module;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import kotlin.Unit;

public class DemoModule extends Module {

    public DemoModule(Module... dependencies) {
        super(
                dependencies
        );
    }

    static DemoModule INSTANCE = new DemoModule(DemoSubmodule.INSTANCE);
    Servo myServo;
    DcMotor myMotor;

    Command moveServoBackAndForth = new Command(
            () -> myServo.setPosition(0.0),
            () -> {},
            () -> { //onEnd
                myServo.setPosition(1.0);
            },
            () -> false
    );

    InstantCommand moveServoToMiddle = new InstantCommand(
            () -> {
                myServo.setPosition(0.5);
            }
    );

    TimedCommand moveServoToEndForTwoSeconds = new TimedCommand(
            2000,
            () -> {
                myServo.setPosition(1.0);
            },
            () -> {
                myServo.setPosition(0.0);
            }
    );

    ParallelCommandGroup complexCommand = new ParallelCommandGroup(
            moveServoBackAndForth,
            moveServoToEndForTwoSeconds
    );

    SequentialCommandGroup fullSequence = new SequentialCommandGroup(
            moveServoToMiddle,
            complexCommand
    );

    RacingCommandGroup racingCommand = new RacingCommandGroup(
            moveServoBackAndForth,
            moveServoToEndForTwoSeconds
    );

    SequentialCommandGroup autoSequence = sequentially(
            new ParallelCommandGroup(
                    moveServoToMiddle,
                    new TimedCommand(
                            1000,
                            () -> {
                                // do something else
                            },
                            () -> {
                                // end something else
                            }
                    )
            ),
            new RacingCommandGroup(

            )
    );

    @Override public void onInit() {
        myServo = hardwareMapEverywhere.get(Servo.class, "myServo");
    }

    @Override public void onInitLoop() {

    }

    @Override public void onStart() {
        myServo.setPosition(0.5);
    }

    @Override public void onMainLoop() {
        myServo.setPosition(1.0);
        Servo newServo = hardwareMapEverywhere.get(Servo.class, "myNewServo");
        telemetryEverywhere.addLine("New servo position: " + newServo.getPosition());
    }

    @Override public void onStop() {
        myServo.setPosition(0.0);
    }

    @Override public String telemetry() {
        return "" + INSTANCE.isBusy();
    }

}

package org.firstinspires.ftc.teamcode.testing._1_10

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.andreidurlea.corecontrol.buttonsFeature.Button
import com.andreidurlea.corecontrol.commandsFeature.ConditionalCommandGroup
import com.andreidurlea.corecontrol.commandsFeature.ParallelCommandGroup
import com.andreidurlea.corecontrol.commandsFeature.RacingCommandGroup
import com.andreidurlea.corecontrol.commandsFeature.SelectCommandGroup
import com.andreidurlea.corecontrol.commandsFeature.SequentialCommandGroup
import com.andreidurlea.corecontrol.commandsFeature.TimedCommand
import com.andreidurlea.corecontrol.commandsFeature.inParallel
import com.andreidurlea.corecontrol.commandsFeature.racing
import com.andreidurlea.corecontrol.commandsFeature.sequentially
import com.andreidurlea.corecontrol.commandsFeature.wait
import com.andreidurlea.corecontrol.commandsFeature.withTiming
import com.andreidurlea.corecontrol.opModesFeature.TestTeleOp

@TeleOp(name = "Test 6 (Kotlin)", group = "Z_CoreControl Testing: OpModeFeature")
class Test6CoreCommandGroups : TestTeleOp(displayCommandsLogTelemetry = true) {

    val addSequential = Button({ gamepad1.circle })
    val addConditional = Button({ gamepad1.cross })
    val addParallel = Button({ gamepad1.square })

    val addRacing = Button ({ gamepad1.dpad_up })
    val addSelect = Button ({ gamepad1.dpad_down })

    val addComplexCommandGroup = Button ({ gamepad1.triangle })

    val sequential = SequentialCommandGroup(
        wait(2000),
        wait(2500),
        wait(3000)
    )

    val conditional = ConditionalCommandGroup(
        { addConditional.toggled },
        withTiming(2.0, name = "First Wait"),
        withTiming(3.0, name = "Second Wait")
    )

    val parallel = ParallelCommandGroup(
        wait(2000),
        wait(3000),
        wait(4000)
    )

    val raceGroup = RacingCommandGroup(
        wait(3.0),
        wait(20.0),
        wait(50.0)
    )

    val selection = SelectCommandGroup(
        {
            when {
                gamepad1.dpad_left -> TimedCommand(2000, name = "Left Selected")
                gamepad1.dpad_right -> TimedCommand(3000, name = "Right Selected")
                else -> TimedCommand(1000, name = "Default Selected")
            }
        }
    )

    val complexCommandGroup = SequentialCommandGroup(
        TimedCommand(2000, name = "Step 1"),
        ParallelCommandGroup(
            TimedCommand(2000, name = "Step 2.1"),
            TimedCommand(3.0, name = "Step 2.2"),
        ),
        TimedCommand(4000, name = "Step 3"),
    )

    override fun onMainLoop() {
        if (addSequential.pressed) {
            sequential.register()
        }
        if (addConditional.pressed) {
            conditional.register()
        }
        if (addParallel.pressed) {
            parallel.register()
        }

        if (addSelect.pressed) {
            selection.register()
        }
        if(addRacing.pressed) {
            raceGroup.register()
        }

        if (addComplexCommandGroup.pressed) {
            complexCommandGroup.register()
        }

    }
}
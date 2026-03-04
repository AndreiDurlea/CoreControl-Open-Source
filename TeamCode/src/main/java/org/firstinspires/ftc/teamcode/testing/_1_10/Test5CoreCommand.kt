package org.firstinspires.ftc.teamcode.testing._1_10

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.andreidurlea.corecontrol.buttonsFeature.Button
import com.andreidurlea.corecontrol.commandsFeature.EmptyCommand
import com.andreidurlea.corecontrol.commandsFeature.InstantCommand
import com.andreidurlea.corecontrol.commandsFeature.TimedCommand
import com.andreidurlea.corecontrol.opModesFeature.CoreTeleOp

@TeleOp(name = "Test 5 (Kotlin)", group = "Z_CoreControl Testing: OpModeFeature")
class Test5CoreCommand : CoreTeleOp(displayCommandsLogTelemetry = true) {

    var instantCommandsRun = 0
    var timedCommandsRun = 0

    val emptyCommand = EmptyCommand()
    val instantCommand = InstantCommand({ instantCommandsRun ++ })
    val timedCommand = TimedCommand(2000, { timedCommandsRun ++ })

    val addEmptyCommand = Button({ gamepad1.cross })
    val addInstantCommand = Button({ gamepad1.circle })
    val addTimedCommand = Button({ gamepad1.square })

    override fun onMainLoop() {
        if (addEmptyCommand.pressed) {
            emptyCommand.register()
        }
        if (addInstantCommand.pressed) {
            instantCommand.register()
        }
        if (addTimedCommand.pressed) {
            timedCommand.register()
        }

        telemetry.addData("Instant Commands Run", instantCommandsRun)
        telemetry.addData("Timed Commands Run", timedCommandsRun)
    }
}
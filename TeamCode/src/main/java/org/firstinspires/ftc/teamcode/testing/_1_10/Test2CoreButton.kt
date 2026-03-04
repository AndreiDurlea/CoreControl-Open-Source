package org.firstinspires.ftc.teamcode.testing._1_10

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.andreidurlea.corecontrol.buttonsFeature.AnalogButton
import com.andreidurlea.corecontrol.buttonsFeature.Button
import com.andreidurlea.corecontrol.opModesFeature.CoreTeleOp

@TeleOp(name = "Test 2 (Kotlin)", group = "Z_CoreControl Testing: OpModeFeature")
class Test2CoreButton: CoreTeleOp() {
    val testButton = Button({ gamepad1.cross })
    val testAnalogButton = AnalogButton({ gamepad1.left_trigger })

    var pressed = false
    var released = false
    var doublePressed = false

    override fun onMainLoop() {
        if(testButton.pressed) { pressed = true }
        if(testButton.released) { released = true }
        if(testButton.doublePressed) { doublePressed = true }


        telemetry.addLine("Button was ever pressed: $pressed")
        telemetry.addLine("Button was ever released: $released")
        telemetry.addLine("Button was ever double pressed: $doublePressed")

        telemetry.addLine("Button toggled state: ${testButton.toggled}")
        telemetry.addLine("Button held: ${testButton.held}")

        telemetry.addLine("Analog Button held: ${testAnalogButton.held}")
        telemetry.addLine("Analog Button value: ${testAnalogButton.value}")
        telemetry.addLine("Analog Button two digit value: ${testAnalogButton.twoDigitValue}")
    }
}
package org.firstinspires.ftc.teamcode.testing._1_10

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp

@TeleOp(name = "Test 7 (No CoreControl)", group = "Z_CoreControl Testing: OpModeFeature")
class Test7EfficiencyOfOpMode() : OpMode() {
    var startLoopTimeMs = 0.0
    var endLoopTimeMs = 0.0

    var startUserCodeTimeMs = 0.0
    var endUserCodeTimeMs = 0.0

    var loopTimeMs = 0.0
    val loopTimeHz: Double
        get() = if (loopTimeMs == 0.0) 0.0 else 1000.0 / loopTimeMs

    var userCodeTimeMs: Double = 0.0
    val userCodeTimeHz: Double
        get() = if (userCodeTimeMs == 0.0) 0.0 else 1000.0 / userCodeTimeMs

    override fun init() {

    }

    override fun loop() {
        endLoopTimeMs = System.nanoTime() / 1_000_000.0
        loopTimeMs = endLoopTimeMs - startLoopTimeMs

        startUserCodeTimeMs = System.nanoTime() / 1_000_000.0

        telemetry.addLine("OpMode taking ${(loopTimeMs + userCodeTimeMs * 100.0).toInt().toDouble() / 100.0}" +
                " ms per loop" +
                if (loopTimeHz == 0.0) ""
                else " (${(loopTimeHz * 10.0).toInt().toDouble() / 10.0} Hz)")
        telemetry.addLine("Your code taking ${(userCodeTimeMs * 100.0).toInt().toDouble() / 100.0}" +
                " ms per loop" +
                if (userCodeTimeHz == 0.0) ""
                else " (${(userCodeTimeHz * 10.0).toInt().toDouble() / 10.0} Hz)")
        telemetry.addLine()
        telemetry.update()

        startLoopTimeMs = System.nanoTime() / 1_000_000.0

        endUserCodeTimeMs = System.nanoTime() / 1_000_000.0
        userCodeTimeMs = endUserCodeTimeMs - startUserCodeTimeMs
    }
}
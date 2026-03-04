package com.andreidurlea.corecontrol.miscellaneous

import com.andreidurlea.corecontrol.modulesFeature.CommandScheduler
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.Telemetry

lateinit var telemetryEverywhere: Telemetry
lateinit var hardwareMapEverywhere: HardwareMap

val nowMs
    get() = CommandScheduler.nowMs
val nowS
    get() = CommandScheduler.nowS
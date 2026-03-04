package com.andreidurlea.corecontrol.opModesFeature

import com.andreidurlea.corecontrol.modulesFeature.CoreModule

/**
 * [CoreOpMode] is the CoreControl equivalent of a generic
 * [OpMode][com.qualcomm.robotcore.eventloop.opmode.OpMode], with lots of automatic telemetry.
 * It serves as a base for creating OpModes with built-in support for
 * [modules][com.andreidurlea.corecontrol.modulesFeature.Module] and
 * [command][com.andreidurlea.corecontrol.commandsFeature.Command] scheduling, as well
 * as other quality-of-life features provided by the CoreControl library.
 *
 * It's an alias for [CoreTeleOp]. See its documentation for more details.
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
abstract class CoreOpMode @JvmOverloads constructor(

    /** The modules to register to this OpMode */
    vararg modules: CoreModule,

    /** Whether or not to display telemetry for all registered modules automatically. */
    displayModulesTelemetry: Boolean = true,

    /** Whether or not to display telemetry for all commands automatically. */
    displayCommandsTelemetry: Boolean = false,

    /**
     * _**IMPORTANT**_: Will lag the OpMode _**significantly**_ over time as more commands are run.
     * Use with caution.
     * Whether or not to display telemetry for all previous commands automatically.
     */
    displayCommandsLogTelemetry: Boolean = false,

    /**
     * The maximum time the [CommandScheduler][com.andreidurlea.corecontrol.modulesFeature.CommandScheduler]
     * can spend executing [commands][com.andreidurlea.corecontrol.commandsFeature.Command] before
     * stopping for hardware reads and executing OpMode logic
     *
     * Default is `40` milliseconds, which is a good balance between command execution and
     * OpMode responsiveness.
     */
    maximumCommandProcessingTimeMs: Long = 40 // in milliseconds
) : CoreInternalOpMode(
    *modules,
    displayModulesTelemetry = displayModulesTelemetry,
    displayCommandsTelemetry = displayCommandsTelemetry,
    displayCommandsLogTelemetry = displayCommandsLogTelemetry,
    maximumCommandProcessingTimeMs = maximumCommandProcessingTimeMs
)
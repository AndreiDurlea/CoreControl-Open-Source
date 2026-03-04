package com.andreidurlea.corecontrol.opModesFeature

import com.andreidurlea.corecontrol.commandsFeature.CoreCommand
import com.andreidurlea.corecontrol.commandsFeature.EmptyCommand
import com.andreidurlea.corecontrol.modulesFeature.CoreModule

/**
 * [CoreAuto] is the CoreControl equivalent of an Autonomous
 * [OpMode][com.qualcomm.robotcore.eventloop.opmode.OpMode].
 * It serves as a base for creating Autonomous OpModes with built-in support for
 * [modules][com.andreidurlea.corecontrol.modulesFeature.Module] and
 * [command][com.andreidurlea.corecontrol.commandsFeature.Command] scheduling, as well as other
 * quality-of-life features provided by the CoreControl library.
 *
 * It is made up of two main commands:
 * - An `initCommand`, registered once when the OpMode is initialized
 * - A `startCommand`, registered once when the OpMode is started
 *
 * To define an autonomous mode, simply extend this class and implement your desired functionality.
 * _**Java**_ example
 * ```java
 * @Autonomous(name = "My Auto", group = "Main")
 * public class MyAuto extends CoreAuto(
 *     new MyInitCommand()
 *     new MyStartCommand(),
 * ) {
 *     @Override
 *     public void initTelemetryAndLogging() {
 *         // Telemetry and logging initialization code here
 *     }
 *
 *     @Override
 *     public void mainTelemetryAndLogging() {
 *         // Main loop telemetry and logging code here
 *     }
 * }
 *
 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * @Autonomous(name = "My Auto", group = "Main")
 * class MyAuto : CoreAuto(
 *     initCommand = MyInitCommand(),
 *     startCommand = MyStartCommand(),
 * ) {
 *     override fun initTelemetryAndLogging() {
 *         // Telemetry and logging initialization code here
 *     }
 *
 *     override fun mainTelemetryAndLogging() {
 *         // Main loop telemetry and logging code here
 *     }
 * }
 * ```
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
abstract class CoreAuto @JvmOverloads constructor(
    vararg modules: CoreModule = arrayOf(),

    val initCommand: CoreCommand = EmptyCommand(name = "No Auto initCommand provided"),
    val startCommand: CoreCommand,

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
     * The maximum time the [CommandScheduler][org.firstinspires.ftc.teamcode.lib.modulesFeature.CommandScheduler]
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
) {

    /**
     * Override this method to initialize telemetry and logging systems before the auto starts.
     * This method is called on loop during the initialization phase.
     */
    open fun initTelemetryAndLogging() {}

    /**
     * Override this method to open telemetry and logging systems while the auto is running.
     * This method is called o loop during the main phase.
     */
    open fun mainTelemetryAndLogging() {}

    /**
     * You may not override or call this method for auto OpModes. Use the [initCommand] parameter
     * instead.
     */
    final override fun onInit() {
        initCommand.register()
    }

    /**
     * You may not override or call this method for auto OpModes. Use [initTelemetryAndLogging]
     * instead.
     */
    final override fun onInitLoop() {
        initTelemetryAndLogging()
    }

    /**
     * You may not override or call this method for auto OpModes. Use the [startCommand] parameter
     * instead.
     */
    final override fun onStart() {
        startCommand.register()
    }

    /**
     * You may not override or call this method for auto OpModes. Use [mainTelemetryAndLogging]
     * instead.
     */
    final override fun onMainLoop() {
        mainTelemetryAndLogging()
    }

    /**
     * You may not override or call this method for auto OpModes.
     */
    final override fun onStop() {}

    /**
     * You may not override or call this method for auto OpModes. It does nothing.
     */
    final override fun preLoop() {}

    /**
     * You may not override or call this method for auto OpModes. It does nothing.
     */
    final override fun postLoop() {}
}
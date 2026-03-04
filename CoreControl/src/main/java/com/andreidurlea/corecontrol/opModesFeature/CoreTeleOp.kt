package com.andreidurlea.corecontrol.opModesFeature

import com.andreidurlea.corecontrol.modulesFeature.CoreModule

/**
 * [CoreTeleOp] is the CoreControl equivalent of a TeleOp
 * [OpMode][com.qualcomm.robotcore.eventloop.opmode.OpMode].
 * It serves as a base for creating TeleOp OpModes with built-in support for
 * [modules][com.andreidurlea.corecontrol.modulesFeature.Module] and
 * [command][com.andreidurlea.corecontrol.commandsFeature.Command] scheduling, as well as other
 * quality-of-life features provided by the CoreControl library.
 *
 * To define a teleop mode, simply extend this class and implement your desired functionality.
 *
 * _**Java**_ example
 * ```java
 * @TeleOp(name = "My TeleOp", group = "Main")
 * public class MyTeleOp extends CoreTeleOp {
 *     @Override
 *     public void onInit() {
 *         // Initialization code here
 *     }
 *
 *     @Override
 *     public void onMainLoop() {
 *         // Main loop code here
 *     }
 * }
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * @TeleOp(name = "My TeleOp", group = "Main")
 * class MyTeleOp : CoreTeleOp() {
 *     override fun onInit() {
 *         // Initialization code here
 *     }
 *
 *     override fun onMainLoop() {
 *         // Main loop code here
 *     }
 * }
 * ```
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
abstract class CoreTeleOp @JvmOverloads constructor(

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
)
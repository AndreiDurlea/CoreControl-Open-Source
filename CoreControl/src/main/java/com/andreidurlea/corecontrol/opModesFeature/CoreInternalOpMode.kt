package com.andreidurlea.corecontrol.opModesFeature

import com.andreidurlea.corecontrol.miscellaneous.hardwareMapEverywhere
import com.andreidurlea.corecontrol.miscellaneous.telemetryEverywhere
import com.andreidurlea.corecontrol.modulesFeature.CommandScheduler
import com.andreidurlea.corecontrol.modulesFeature.CoreModule
import com.andreidurlea.corecontrol.modulesFeature.internalModules
import com.qualcomm.robotcore.eventloop.opmode.OpMode
/**
 * [CoreInternalOpMode] extends SDK's OpMode and provides additional lifecycle methods for implementing your
 * own code. It includes methods for initialization, pre-start loop, start, loop, and stop phases of
 * the OpMode.
 *
 * @see onInit
 * @see onInitLoop
 * @see onStart
 * @see onMainLoop
 * @see onStop
 * @author Durly of ByteForce#19234
 * @version 1
 */
sealed class CoreInternalOpMode @JvmOverloads constructor(
    /**
     * The modules this OpMode utilizes. These modules will have their lifecycle methods
     * called automatically at the appropriate times.
     *
     * @see org.firstinspires.ftc.teamcode.lib.modulesFeature.Module
     */
    vararg modules : CoreModule,

    /** Whether or not to display telemetry for all registered modules automatically. */
    val displayModulesTelemetry: Boolean = true,

    /** Whether or not to display telemetry for all commands automatically. */
    val displayCommandsTelemetry: Boolean = false,

    /**
     * _**IMPORTANT**_: Will lag the OpMode _**significantly**_ over time as more commands are run.
     * Use with caution.
     * Whether or not to display telemetry for all previous commands automatically.
     */
    val displayCommandsLogTelemetry: Boolean = false,

    /**
     * The maximum time the [CommandScheduler][org.firstinspires.ftc.teamcode.lib.modulesFeature.CommandScheduler]
     * can spend executing [commands][com.andreidurlea.corecontrol.commandsFeature.Command] before
     * stopping for hardware reads and executing OpMode logic
     *
     * Default is `40` milliseconds, which is a good balance between command execution and
     * OpMode responsiveness.
     */
    val maximumCommandProcessingTimeMs: Long = 40 // in milliseconds
) : OpMode() {

    // ---------------------------------------------------------------------------------------------
    // Properties
    // ---------------------------------------------------------------------------------------------

    /**
     * The list of modules this OpMode utilizes. These modules will have their lifecycle methods
     * called automatically at the appropriate times.
     */
    val modules = modules.toMutableList()

    private var startLoopTimeMs = 0.0
    private var endLoopTimeMs = 0.0

    /**
     * Loop time in milliseconds (ms). This is the time taken to execute one loop of the OpMode,
     * including all module loops and command scheduling, but also hardware reads, user code, and
     * other things the SDK does on it own in the background.
     */
    var loopTimeMs = 0.0
        private set

    val totalLoopTimeHz: Double
        get() = if (loopTimeMs + userCodeTimeMs == 0.0) 0.0 else 1000.0 / (loopTimeMs + userCodeTimeMs)

    private var startUserCodeTimeMs = 0.0
    private var endUserCodeTimeMs = 0.0

    var userCodeTimeMs: Double = 0.0
        private set

    val userCodeTimeHz: Double
        get() = if (userCodeTimeMs == 0.0) 0.0 else 1000.0 / userCodeTimeMs

    var initTimestampMs = 0.0
        private set

    var startTimestampMs = 0.0
        private set

    val timeSinceInitMs: Double
        get() = CommandScheduler.nowMs - initTimestampMs

    val timeSinceStartMs: Double
        get() = CommandScheduler.nowMs - startTimestampMs

    val initTimeMs: Double
        get() = maxOf(CommandScheduler.nowMs, startTimestampMs) - initTimestampMs



    // ---------------------------------------------------------------------------------------------
    // Utility methods
    // ---------------------------------------------------------------------------------------------

    /**
     * Adds a module to the OpMode's module list. Then, if any submodules are provided, registers
     * them to the main module, overwriting any previously registered submodules.
     * @param module The module to be added. Its lifecycle methods will be called automatically at
     * the appropriate times by the OpMode framework.
     * @param subModules Optional submodules to be registered to the main module. Their lifecycle
     * methods will be called automatically at the appropriate times by the OpMode framework, as
     * children of [module].
     */
    fun addModule(module: CoreModule, vararg subModules: CoreModule) {
        modules.add(module)

        if(subModules.isNotEmpty()) {
            module.registerNewSubModules(*subModules)
        }
    }

    private fun CoreModule.displayTelemetry(level: Int = 0) {
        var string = ""
        for(i in 1..level) {
            string += "-- "
        }
        string += ("  >>  ${this::class.simpleName}"
                + " [${(this.loopTimeMs * 10).toInt().toDouble() / 10.0}ms]: "
                + this.telemetry())

        telemetry.addLine(string)

        for(submodule in submodules)
            submodule.displayTelemetry(level + 1)
    }

    private fun displayModulesTelemetry() {
        telemetry.addLine()
        telemetry.addLine("--- MODULES TELEMETRY ----------------------------------")
        telemetry.addLine()

        modules.forEach {
            it.displayTelemetry(0)
        }
        if(modules.isEmpty()) telemetry.addLine("No modules registered.")
    }

    private fun displayLoopTimeTelemetry() {
        telemetry.addLine("OpMode taking ${(loopTimeMs + userCodeTimeMs * 100.0).toInt().toDouble() / 100.0}" +
                " ms per loop" +
                if (totalLoopTimeHz == 0.0) ""
                else " (${(totalLoopTimeHz * 10.0).toInt().toDouble() / 10.0} Hz)")
//        telemetry.addLine("Your code + CoreControl taking ${(userCodeTimeMs * 100.0).toInt().toDouble() / 100.0}" +
//                " ms per loop" +
//                if (userCodeTimeHz == 0.0) ""
//                else " (${(userCodeTimeHz * 10.0).toInt().toDouble() / 10.0} Hz)")
        telemetry.addLine()
    }



    // ---------------------------------------------------------------------------------------------
    // Lifecycle Management via OpMode's Methods (Methods are not to be called/overridden directly)
    // ---------------------------------------------------------------------------------------------

    /**
     * **Don't call this method directly.** This method is called by the framework when the
     * OpMode is initialized. If you want to add your own initialization code, override the [onInit]
     * method instead.
     * @see onInit
     */
    final override fun init() {
        initTimestampMs = CommandScheduler.nowMs
        internalModules.forEach { it.internalBeforeInit() }

        CommandScheduler.maximumLoopTimeMs = maximumCommandProcessingTimeMs
        CommandScheduler.isTelemetryEnabled = displayCommandsTelemetry
        CommandScheduler.isCommandLoggingEnabled = displayCommandsLogTelemetry

        telemetryEverywhere = telemetry
        hardwareMapEverywhere = hardwareMap

        registerModules()

        // Initialize all modules
        internalModules.forEach { it.internalInit() }
        modules.forEach { it.internalInit() }

        onInit()
    }
    /**
     * **Don't call this method directly.** This method is called by the framework multiple
     * times per second (on loop) while the robot is being initialized, before the OpMode is
     * started. If you want to add your own initialization loop code, override the [onInitLoop]
     * method instead.
     * @see onInitLoop
     */
    final override fun init_loop() {
        endLoopTimeMs = CommandScheduler.nowMs
        loopTimeMs = endLoopTimeMs - startLoopTimeMs

        startUserCodeTimeMs = CommandScheduler.nowMs

        displayLoopTimeTelemetry()

        internalModules.forEach { it.internalInitLoop() }
        modules.forEach { it.internalInitLoop() }

        preLoop()
        onLoop()
        onInitLoop()
        postLoop()

        if(displayModulesTelemetry) displayModulesTelemetry()
        if(displayCommandsTelemetry) CommandScheduler.displayTelemetry()

        telemetryEverywhere.update()

        startLoopTimeMs = CommandScheduler.nowMs

        endUserCodeTimeMs = CommandScheduler.nowMs
        userCodeTimeMs = endUserCodeTimeMs - startUserCodeTimeMs
    }

    /**
     * **Don't call this method directly.** This method is called by the framework when the
     * OpMode is started. If you want to add your own start code, override the [onStart] method
     * instead.
     * @see onStart
     */
    final override fun start() {
        startTimestampMs = CommandScheduler.nowMs

        internalModules.forEach { it.internalStart() }
        modules.forEach { it.internalStart() }

        onStart()
    }

    /**
     * **Don't call this method directly.** This method is called by the framework multiple
     * times per second (on loop) while the OpMode is active. If you want to add your own loop code,
     * override the [onMainLoop] method instead.
     * @see onMainLoop
     */
    final override fun loop() {
        endLoopTimeMs = CommandScheduler.nowMs
        loopTimeMs = endLoopTimeMs - startLoopTimeMs

        startUserCodeTimeMs = CommandScheduler.nowMs

        displayLoopTimeTelemetry()

        // Run main loop for all modules
        internalModules.forEach { it.internalMainLoop() }
        modules.forEach { it.internalMainLoop() }

        preLoop()
        onLoop()
        onMainLoop()
        postLoop()

        if(displayModulesTelemetry) displayModulesTelemetry()
        if(displayCommandsTelemetry) CommandScheduler.displayTelemetry()
        telemetry.update()

        startLoopTimeMs = CommandScheduler.nowMs

        endUserCodeTimeMs = CommandScheduler.nowMs
        userCodeTimeMs = endUserCodeTimeMs - startUserCodeTimeMs
    }

    /**
     * **Don't call this method directly.** This method is called by the framework when the
     * OpMode is stopped. If you want to add your own stop code, override the [onStop] method
     * instead.
     * @see onStop
     */
    final override fun stop() {
        internalModules.forEach { it.internalStop() }
        modules.forEach { it.internalStop() }

        onStop()
    }



    // ---------------------------------------------------------------------------------------------
    // User Lifecycle Methods (to Override)
    // ---------------------------------------------------------------------------------------------

    /** Called once when the OpMode object is created. This happens when the user first
     * selects the OpMode from the driver station, **_before_** INIT is pressed. Override this
     * method to register Modules to the OpMode.
     *
     * This is useful for **_registering modules if you can't do that in the constructor_**. (Like
     * in java where you may not want to create singletons)
     *
     * **_Java_** Example:
     *
     * _**STEP 1**_: First, create your module instances, to use them globally in all your code.
     * ```java
     * public class MyModule extends Module {
     *     public static MyModule INSTANCE; // This is a KEY line, to access the module globally
     *
     *     (the rest of your module code...)
     * }
     * ```
     *
     * _**STEP 2**_: Then, register them in the OpMode's registerModules() method.
     * ```java
     * public class MyOpMode extends CoreTeleOp {
     *     @Override public void registerModules() {
     *         // After you did STEP 1, then initialize simply add the INSTANCE variable here
     *         addModule(MyModule.INSTANCE, MySubmodule.INSTANCE);
     *         addModule(MyOtherModule.INSTANCE);
     *         // You can call addModule() multiple times to add more modules.
     *         // addModule's first parameter is the main module, and the rest are submodules of that module. (All of them will have their lifecycle methods called automatically at the appropriate times by the OpMode framework, but the submodules will be children of the main module.)
     *     }
     *     (the rest of your OpMode code...)
     * }
     *    // Now module and its submodules will have their lifecycle methods called automatically at the appropriate times by the OpMode framework.
     * ```
     *
     * **_Kotlin_** Example:
     * _**STEP 1**_: First, create your module instances, to use them globally in all your code.
     * This is easy in Kotlin as you can use `object` to create singletons.
     *
     * ```kotlin
     * object MyModule : Module(MySubmodule1, MySubmodule2) {
     *    // You may also register submodules in the constructor
     *    // by passing them as parameters to the Module constructor.
     *    // Or you can register them in registerModules() below.
     *    (your module code...)
     * }
     * ```
     *
     * _**STEP 2**_: Then, register them in the OpMode's constructor method.
     * ```kotlin
     * class MyOpMode : CoreTeleOp(MyModule, MyOtherModule) {
     *     // After you did STEP 1, simply adding the main module here is enough. It and its submodules will have their lifecycle methods called automatically at the appropriate times by the OpMode framework.
     *
     *     // However, if you want to register modules in this method instead, you can do so like this:
     *     override fun registerModules() {
     *         addModule(MyModule, MySubmodule1, MySubmodule2)
     *         addModule(MyOtherModule)
     *     // You can call addModule() multiple times to add more modules.
     *     // addModule's first parameter is the main module, and the rest are submodules of that module. (All of them will have their lifecycle methods called automatically at the appropriate times by the OpMode framework, but the submodules will be children of the main module.)
     *     (the rest of your OpMode code...)
     * }
     * ```
     *
     * Although, if you use kotlin ```objects``` (Singletons), you can just register them
     * directly in the constructor, like so:
     * ```kotlin
     * class MyOpMode : CoreInternalOpMode(MyCustomModule, MyOtherModule)
     * ```
     * where `MyCustomModule` and `MyOtherModule` are defined as
     * ```
     * object MyCustomModule : Module() { ... }
     * ```
     *
     *
     * @param none
     */
    protected open fun registerModules() {}

    /**
     * Called when the OpMode is first initializing (When INIT is pressed). Override this
     * method to add your own initialization code to the OpMode. Use [hardwareMapEverywhere] to
     * access the hardware map.
     * @param none
     */
    protected open fun onInit() {}

    /**
     * Called repeatedly when the OpMode is initializing (After INIT was pressed, waiting for
     * START). Override this method to add your own looping initialization code to the OpMode.
     * @param none
     */
    protected open fun onInitLoop() {}

    /**
     * Called when the OpMode is started (When PLAY is pressed). Override this method to add
     * your own start code to the OpMode.
     * @param none
     */
    protected open fun onStart() {}

    /**
     * Called repeatedly while the OpMode is active (After PLAY is pressed, before STOP).
     * Override this method to add your own looping code to the OpMode.
     * @param none
     */
    protected open fun onMainLoop() {}

    /**
     * Called when the OpMode is stopped (When STOP is pressed). Override this method to add
     * your own stop code to the OpMode.
     * @param none
     */
    protected open fun onStop() {}

    /**
     * Called repeatedly during both the initialization phase and main loop phases. Override this
     * method to add custom logic that needs to run repeatedly at all times. **This method is run
     * _after_ [onInitLoop] and [onMainLoop] each loop.**
     * @see onInitLoop
     * @see onMainLoop
     */
    protected open fun postLoop() {}

    /**
     * Called repeatedly during both the initialization phase and main loop phases. Override this
     * method to add custom logic that needs to run repeatedly at all times. **This method is run
     * _before_ [onInitLoop] and [onMainLoop] each loop.**
     *
     * @see onInitLoop
     * @see onMainLoop
     */
    protected open fun onLoop() {}

    /**
     * Called repeatedly during both the initialization phase and main loop phases. Override this
     * method to add custom logic that needs to run repeatedly at all times. **This method is run
     * _before_ [onInitLoop] and [onMainLoop] each loop.**
     * @see onInitLoop
     * @see onMainLoop
     */
    protected open fun preLoop() {}
}
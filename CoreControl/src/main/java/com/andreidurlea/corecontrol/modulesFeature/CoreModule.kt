package com.andreidurlea.corecontrol.modulesFeature

import com.qualcomm.robotcore.hardware.HardwareMap

/**
 * [CoreModule] is a sealed class that defines the core functionality for creating various modules
 * within the robot control framework. It provides a structure for defining module-specific behavior
 * and interactions, while allowing for hierarchical organization through submodules and parent
 * modules. It also includes lifecycle methods that can be overridden to implement custom behavior
 * at specific phases of the OpMode.
 *
 * @see Module
 * @author Durly of ByteForce#19234
 * @version 1
 */
sealed class CoreModule {

    // What does a module need to do? Only have executable lifecycle methods for each step of an
    // OpMode's lifecycle. Init, Init Loop, Start, Main Loop, Stop. Nothing more, nothing less. I
    // also decided to make this methods open in case their behavior needs to be overridden for
    // some reason. But generally, a module should only need to implement these five methods.

    // Also, CoreModule includes the ability to have submodules and a parent module, so that
    // modules can be composed of other modules. This allows for hierarchical organization and
    // management of robot modules. A module can be anything from a single sensor or motor to
    // a complex mechanism like a drivetrain or an arm. Modules can be composed of other modules,
    // allowing for hierarchical organization and management of robot modules.

    // This is its *core* functionality
    // Anything more complex is handled by its extensions



    // ---------------------------------------------------------------------------------------------
    // Properties
    // ---------------------------------------------------------------------------------------------

    /**
     * Indicates whether this module is busy. A module is busy when a
     * [command][com.andreidurlea.corecontrol.commandsFeature.Command] which depends on it
     * ([Command.usingModule][com.andreidurlea.corecontrol.commandsFeature.Command.usingModule]) is
     * currently running.
     *
     * This is purely an indicator and does not prevent commands from being started.
     */
    var isBusy: Boolean = false
        internal set

    var startLoopTimeMs: Double = 0.0
    var endLoopTimeMs: Double = 0.0

    var loopTimeMs: Double = 0.0
        private set
    val loopTimeHz: Double
        get() = if (loopTimeMs == 0.0) 0.0 else 1000.0 / loopTimeMs

    internal abstract val submodules : MutableList<CoreModule>



    // ---------------------------------------------------------------------------------------------
    // User Utility Methods
    // ---------------------------------------------------------------------------------------------

    fun registerNewSubModules(vararg modules: CoreModule) {
        submodules.clear()
        for (module in modules) {
            submodules.add(module)
        }
    }



    // ---------------------------------------------------------------------------------------------
    // Internal Lifecycle Methods (to be called by parent or framework, NOT by user)
    // ---------------------------------------------------------------------------------------------

    internal open fun internalInit() {
        for (submodule in submodules) {
            this.isBusy = true
            submodule.internalInit()
        }
        onInit()
    }

    internal open fun internalInitLoop() {
        startLoopTimeMs = CommandScheduler.nowMs
        for (submodule in submodules) {
            submodule.internalInitLoop()
        }
        preLoop()
        onLoop()
        onInitLoop()
        postLoop()
        endLoopTimeMs = CommandScheduler.nowMs
        loopTimeMs = endLoopTimeMs - startLoopTimeMs
    }
    internal open fun internalStart() {
        for (submodule in submodules) {
            submodule.internalStart()
        }
        onStart()
    }
    internal open fun internalMainLoop() {
        startLoopTimeMs = CommandScheduler.nowMs
        for (submodule in submodules) {
            submodule.internalMainLoop()
        }
        preLoop()
        onLoop()
        onMainLoop()
        postLoop()
        endLoopTimeMs = CommandScheduler.nowMs
        loopTimeMs = endLoopTimeMs - startLoopTimeMs
    }
    internal open fun internalStop() {
        for (submodule in submodules) {
            submodule.internalStop()
        }
        onStop()
    }


    // ---------------------------------------------------------------------------------------------
    // User Lifecycle Methods (to Override)
    // ---------------------------------------------------------------------------------------------

    /**
     * Override this method to provide telemetry information specific to this module.
     * This method is called during the telemetry update phase of the OpMode, if module telemetry is
     * enabled.
     * @return A [String] containing telemetry data. Default implementation returns
     * "No telemetry provided."
     */
    open fun telemetry() : String {
        return "No telemetry provided."
    }

    /**
     * Called when the OpMode is first initializing (When INIT is pressed). Override this
     * method to add your own initialization code to this [module][Module]. Use the provided
     * [hardwareMapEverywhere][com.andreidurlea.corecontrol.miscellaneous.hardwareMapEverywhere]
     * to access the hardware map here.
     */
    open fun onInit() {}

    /**
     * Called repeatedly when the OpMode is initializing (After INIT was pressed, waiting for
     * START). Override this method to add your own looping initialization code to this [module]
     * [Module].
     * @param none
     */
    open fun onInitLoop() {}

    /**
     * Called when the OpMode is started (When PLAY is pressed). Override this method to add
     * your own start code to the this [module][Module].
     * @param none
     */
    open fun onStart() {}

    /**
     * Called repeatedly while the OpMode is active (After PLAY is pressed, before STOP).
     * Override this method to add your own looping code to this [module]
     * [Module].
     * @param none
     */
    open fun onMainLoop() {}

    /**
     * Called when the OpMode is stopped (When STOP is pressed). Override this method to add
     * your own stop code to this [module][Module].
     * @param none
     */
    open fun onStop() {}

    /**
     * Called repeatedly during both the initialization phase and main loop phases. Override this
     * method to add custom logic that needs to run repeatedly at all times. **This method is run
     * _after_ [onInitLoop] and [onMainLoop] each loop.**
     * @see onInitLoop
     * @see onMainLoop
     */
    open fun postLoop() {}

    /**
     * Called repeatedly during both the initialization phase and main loop phases. Override this
     * method to add custom logic that needs to run repeatedly at all times. **This method is run
     * _before_ [onInitLoop] and [onMainLoop] each loop.**
     * @see onInitLoop
     * @see onMainLoop
     */
    open fun onLoop() {}

    /**
     * Called repeatedly during both the initialization phase and main loop phases. Override this
     * method to add custom logic that needs to run repeatedly at all times. **This method is run
     * _before_ [onInitLoop] and [onMainLoop] each loop.**
     * @see onInitLoop
     * @see onMainLoop
     */
    open fun preLoop() {}
}
package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction
import com.andreidurlea.corecontrol.modulesFeature.CommandScheduler
import com.andreidurlea.corecontrol.modulesFeature.CoreModule

/**
 * [CoreCommand] is an abstract class for an executable piece of code, a 'command' with lifecycle \
 * methods for starting, looping, and stopping. They contain lambda functions (Read about them in
 * [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs) that are run at appropriate
 * times by [CommandScheduler][CommandScheduler] to handle their execution flow. This class is given
 * extensive functionality through the [Command][Command] class, which extends it.
 *
 * @see CommandScheduler
 * @see Command
 * @author Durly of ByteForce#19234
 * @version 1
 */
sealed class CoreCommand : () -> Unit {

    // ---------------------------------------------------------------------------------------------
    // Lifecycle Lambda Functions
    // ---------------------------------------------------------------------------------------------

    abstract var onStart : RunnableAction
    abstract var onLoop: RunnableAction
    abstract var onStop : RunnableAction

    abstract var shouldStop : BooleanProvider

    internal var originalOnStart = RunnableAction { }
    internal var originalOnLoop =RunnableAction  { }
    internal var originalOnStop = RunnableAction { }
    internal var originalShouldStop = BooleanProvider { false }



    // ---------------------------------------------------------------------------------------------
    // Properties
    // ---------------------------------------------------------------------------------------------

    abstract var name : String

    val timeSinceStartMs: Double
        get() = (if (isRegistered) CommandScheduler.nowMs - startTimeMs else -1.0)

    val timeSinceStartSeconds: Double
        get() = timeSinceStartMs / 1000.0

    var startTimeMs : Double = -1.0
        internal set

    var endTimeMs : Double = -1.0
        internal set

    val timeActiveMs : Double
        get() =
            if (startTimeMs == -1.0) -1.0
            else if (endTimeMs != -1.0) endTimeMs - startTimeMs
            else CommandScheduler.nowMs - startTimeMs

    var started : Boolean = false
        internal set
    var finished : Boolean = false
        internal set
    val isRunning : Boolean
        get() = started && !finished

    var registerId : Int = -1
        internal set
    var isRegistered : Boolean = false
        internal set
    var inAGroup : Boolean = false
        internal set

    private var moduleDependencies : MutableList<CoreModule> = mutableListOf()



    // ---------------------------------------------------------------------------------------------
    // Internal Lifecycle Methods
    // ---------------------------------------------------------------------------------------------

    internal open var reset: () -> Unit = {
        started = false
        finished = false

        inAGroup = false
        isRegistered = false
        registerId = -1
    }

    internal open var prepare: () -> Unit = {

        originalOnStart = onStart
        originalOnLoop = onLoop
        originalOnStop = onStop
        originalShouldStop = shouldStop

        startTimeMs = CommandScheduler.nowMs
        endTimeMs = -1.0
    }

    internal open var internalStart: () -> Unit = {
        if (!started) {
            markAllDependenciesBusy()
            onStart.run()
            started = true
            startTimeMs = CommandScheduler.nowMs
        }
    }
    internal open var internalLoop: () -> Unit = {
        if (started && !finished) {
            onLoop.run()
        }
    }
    internal open var internalStop: () -> Unit = {
        endTimeMs = CommandScheduler.nowMs
        onStop.run()
        markAllDependenciesFree()
    }

    private fun markAllDependenciesBusy() {
        for (module in moduleDependencies) {
            module.isBusy = true
        }
    }

    private fun markAllDependenciesFree() {
        for (module in moduleDependencies) {
            module.isBusy = false
        }
    }



    // ---------------------------------------------------------------------------------------------
    // Utility Methods
    // ---------------------------------------------------------------------------------------------

    /**
     * Registers this command with the [CommandScheduler], making it eligible for execution in the
     * next cycle. If the command is already registered, this method has no effect.
     */
    fun register() {
        if(!this.isRegistered) {
            this.prepare()
            this.isRegistered = true

            CommandScheduler += this

            this.registerId = CommandScheduler.nextId
        }
    }

    /**
     * Starts the command by registering it with the [CommandScheduler]. This is a convenience method
     * that simply calls [register]. If the command is already registered, this method has no effect.
     */
    fun start() {
        this.register()
    }

    /**
     * Forces this command to stop immediately if it is currently registered and running. This method
     * calls the internal stop logic and resets the command's state, making it ready for potential
     * future execution. If the command is not registered, this method has no effect.
     */
    fun forceStop() {
        if(this.isRunning) {
            this.finished = true
        }
    }

    override fun invoke() {
        this.register()
    }

    // Author's Note:
    // What does a command need to do? Only have executable lifecycle methods for each step of its
    // execution. Start, Loop, Stop. Nothing more, nothing less.

    // This is its *core* functionality
    // Anything more complex is handled by its extensions, like Command

    // To Mihai Caldeș and future developers of this project, including me in the future:
    // Let's keep being revolutionary.

    /**
     * Specifies a single [CoreModule] that this command depends on. The command will mark the
     * module as busy during its runtime. You may keep track of that to decide whether to start
     * certain commands or not.
     *
     * This will NOT lock you out of starting the command if the module is busy, or, conversely,
     * prevent you from starting other commands while it is busy. It is merely an indicator.
     */
    fun usingModule(module: CoreModule) : CoreCommand {
        this.moduleDependencies = mutableListOf(module)

        return this
    }

    /**
     *  Specifies multiple [CoreModule]s that this command depends on. The command will mark the
     *  modules as busy during its runtime. You may keep track of that to decide whether to start
     *  certain commands or not.
     *
     *  This will NOT lock you out of starting the command if the modules are busy, or, conversely,
     *  prevent you from starting other commands while they are busy. It is merely an indicator.
     */
    fun usingModules(vararg modules: CoreModule) : CoreCommand {
        this.moduleDependencies = modules.toMutableList()

        return this
    }
}
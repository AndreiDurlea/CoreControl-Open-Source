package com.andreidurlea.corecontrol.modulesFeature

import com.andreidurlea.corecontrol.commandsFeature.CoreCommand
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.util.ElapsedTime
import com.andreidurlea.corecontrol.miscellaneous.telemetryEverywhere
import java.util.LinkedList
import java.util.Queue
import java.util.function.IntFunction

/**
 * [CommandScheduler] is a [Module] built-in to every OpMode to manage and execute
 * [Command][com.andreidurlea.corecontrol.commandsFeature.Command] objects at the appropriate times.
 *
 * _'It's a scheduler of sorts!'_
 *
 * @see org.firstinspires.ftc.teamcode.lib.commandsFeature.CoreCommand
 * @see com.andreidurlea.corecontrol.commandsFeature.Command
 * @see Module
 * @author Durly of ByteForce#19234
 * @version 1
 */
internal object CommandScheduler : InternalModule(), MutableList<CoreCommand> by mutableListOf() {

    // ---------------------------------------------------------------------------------------------
    // Properties
    // ---------------------------------------------------------------------------------------------

    private val timer = ElapsedTime()

    /** The current time in milliseconds */
    val nowMs: Double
        get() = nowS * 1000.0

    /** The current time in seconds */
    val nowS: Double
        get() = timer.seconds()

    /** The number of commands currently running */
    val currentCommands : Int
        get() = this.size

    /**
     * The number of commands that have been run this opMode
     */
    var totalCommandsRun: Int = 0
        private set

    /** Whether or not there are no commands currently running */
    val empty : Boolean
        get() = this.isEmpty()

    private var removeQueue: Queue<Int> = LinkedList()

    private var currentCommandIndex: Int = 0
    internal var maximumLoopTimeMs: Long = 40
    internal var isTelemetryEnabled: Boolean = true
    internal var isCommandLoggingEnabled: Boolean = false

    internal var commandLog: MutableList<String> = mutableListOf()

    internal val nextId
        get() = currentCommandIndex + 1



    // ---------------------------------------------------------------------------------------------
    // Lifecycle Methods
    // ---------------------------------------------------------------------------------------------

    override fun beforeInit() {
        this.clear()
        commandLog.clear()

        timer.reset()
        currentCommandIndex = 0
        totalCommandsRun = 0
    }

    override fun onInit() {

    }

    override fun onLoop() {
        while(loopTimeMs < maximumLoopTimeMs && currentCommandIndex < this.size) {
            val command = this[currentCommandIndex]

            if (!command.started)
                command.internalStart()

            if(command.shouldStop.getAsBoolean()) {
                command.finished = true
                command.internalStop()
            }

            if(!command.finished) {
                command.internalLoop()
            }
            else {
                removeQueue += currentCommandIndex

                if(isCommandLoggingEnabled) {
                    commandLog.add(
                        "${command.name} " +
                                if(command.timeActiveMs < 1000)
                                    "[${(command.timeActiveMs / 1000.0).toInt()}s]"
                                else
                                    "[${(command.timeActiveMs / 100.0).toInt().toDouble() / 10.0}s]"
                    )
                }
                totalCommandsRun ++
                command.reset()
            }

            currentCommandIndex ++
        }

        for(index in removeQueue.sortedDescending()) {
            if(index < currentCommandIndex) {
                currentCommandIndex --
            }
            this.removeAt(index)
        }
        removeQueue.clear()

        if(currentCommandIndex >= this.size) {
            currentCommandIndex = 0
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Automatic Telemetry
    // ---------------------------------------------------------------------------------------------

    fun displayTelemetry() {
        telemetryEverywhere.addLine()
        telemetryEverywhere.addLine("--- COMMAND LOG TELEMETRY --------------------------")
        telemetryEverywhere.addLine()
        telemetryEverywhere.addLine(
            "Commands taking: " +
                    "${(loopTimeMs * 100.0).toInt().toDouble() / 100.0} ms per loop"
        )
        telemetryEverywhere.addLine()

        if (this.size > 0) {
            telemetryEverywhere.addLine("Commands Running: " + this.size.toString())
            telemetryEverywhere.addLine()
            for (i in 0 until this.size) {
                val command = this[i]
                telemetryEverywhere.addLine(
                    command.name
                            + " [${
                        (command.timeActiveMs / 100.0).toInt().toDouble() / 10.0
                    }s]",
                )
            }
        } else {
            telemetryEverywhere.addLine("No commands running right now")
        }
        telemetryEverywhere.addLine()

        telemetryEverywhere.addLine(
            "Next Command: " +
                    if (currentCommandIndex < this.size) this[currentCommandIndex].name
                    else "None"
        )
        telemetryEverywhere.addLine("Total Commands Run: $totalCommandsRun")
        for (entry in commandLog) {
            telemetryEverywhere.addLine(entry)
        }
        if (!isCommandLoggingEnabled) {
            telemetryEverywhere.addLine("Command Logging Disabled")
        } else {
            if (commandLog.isEmpty()) {
                if (totalCommandsRun == 0) {
                    telemetryEverywhere.addLine("No commands have been run yet")
                } else {
                    telemetryEverywhere.addLine("No commands have finished yet")
                }
            }
        }
        telemetryEverywhere.addLine()

    }



    // ---------------------------------------------------------------------------------------------
    // Workaround for JVM bug: https://youtrack.jetbrains.com/issue/KT-55947
    // ---------------------------------------------------------------------------------------------

    override fun <T : Any?> toArray(generator : IntFunction<Array<out T?>?>) : Array<out T?> {
        return super.toArray(generator)
    }
}
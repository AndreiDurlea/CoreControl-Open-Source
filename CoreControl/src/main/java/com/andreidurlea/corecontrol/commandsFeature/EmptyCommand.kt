package com.andreidurlea.corecontrol.commandsFeature

import android.R
import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction

/** An [EmptyCommand] is a command that does nothing and stops immediately. It can be used as a
 * placeholder or default command in command groups or other scenarios where a command is required
 * but no action is needed.
 *
 * You may simply use it as such:
 *
 * _**Java**_ example
 * ```java
 * ConditionalCommandGroup group = new ConditionalCommandGroup(
 *     { ... }, // condition
 *     new InstantCommand( ... ), // do something if the condition is true
 *     new EmptyCommand() // do nothing if the condition is false
 * });
 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * val group = ConditionalCommandGroup(
 *     { ... }, // condition
 *     InstantCommand { ... }, // do something if the condition is true
 *     EmptyCommand() // do nothing if the condition is false
 * )
 * ```
 *
 * @param name The name of the command.
 *
 * @see Command
 * @see ConditionalCommandGroup
 * @author Durly of ByteForce#19234
 * @version 1
 */
class EmptyCommand(override var name : String = "Empty Command") : CoreCommand() {
    /**
     * This implementation does nothing.
     */
    override var onStart = RunnableAction {}

    /**
     * This implementation does nothing.
     */
    override var onLoop = RunnableAction {}

    /**
     * This implementation does nothing.
     */
    override var onStop = RunnableAction {}

    /**
     * This implementation always returns `true`, meaning the command stops immediately after
     * starting.
     */
    override var shouldStop = BooleanProvider { true }
}

/**
 * Creates and returns an [EmptyCommand], a command that does nothing and stops immediately. It can
 * be used as a placeholder or default command in command groups or other scenarios where a command
 * is required but no action is needed.
 *
 * You may simply use it as such:
 *
 * _**Java**_ example
 * ```java
 * ConditionalCommandGroup group = new chooseOne(
 *     {...}, // condition
 *     instant(() -> {...}), // do something if the condition is true
 *     doNothing() // do nothing if the condition is false
 * });
 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * val group = chooseOne(
 *     {...}, // condition
 *     instant({...}), // do something if the condition is true
 *     doNothing() // do nothing if the condition is false
 * )
 * ```
 *
 * @see Command
 * @see EmptyCommand
 * @see ConditionalCommandGroup
 * @author Durly of ByteForce#19234
 * @version 1
 */
fun doNothing() = EmptyCommand()
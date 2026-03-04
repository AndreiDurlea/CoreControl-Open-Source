package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction
import kotlin.collections.contains
import kotlin.collections.set

/**
 * A [SequentialCommandGroup] is a group of any number of commands that are executed in sequence,
 * one after the other. When one command finishes (i.e., its [CoreCommand.shouldStop] returns true),
 * the next command in the group starts automatically.
 *
 * **_IMPORTANT_**: Read [Command] docs first before tackling command groups.
 *
 * **_NOTE_**: You may also create a [SequentialCommandGroup] by using the [sequentially]
 * function, which provides a more concise syntax. I recommend using it.
 *
 * When you register a [SequentialCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `SequentialCommandGroup(...).register()`, `SequentialCommandGroup(...).start()` or just
 * `SequentialCommandGroup(...)()`, it will:
 * - start the first command in the group
 * - when that command finishes, the next command in the group starts automatically
 * - (...) this continues until all commands in the group have finished (...)
 * - when the last command in the group finishes, the entire group stops.
 *
 * You may use a [SequentialCommandGroup] to run a series of commands in a specific order. For
 * example, you may define a sequential command group that:
 * 1. drives a robot forward for 2 seconds (by executing a [TimedCommand]),
 * 2. then turns 90 degrees (by executing an [InstantCommand]),
 * 3. then stops the robot (by executing another [InstantCommand])
 *
 * Here's some example code of how to create and register a [SequentialCommandGroup]:
 *
 * _**Java**_ example
 * ```java
 * SequentialCommandGroup commandGroup = new SequentialCommandGroup(
 *     new TimedCommand(2000, () -> { driveForward(); }),
 *     new InstantCommand(() -> { turn(90); }),
 *     new InstantCommand(() -> { stop(); })
 * );
 *
 * // to run it, call
 * commandGroup.register();
 * // or just
 * commandGroup(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it
 * SequentialCommandGroup(...).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * val commandGroup = SequentialCommandGroup(
 *     TimedCommand(2000, { driveForward() }),
 *     InstantCommand({ turn(90) }),
 *     InstantCommand({ stop() })
 * )
 *
 * // to run it, call
 * commandGroup.register()
 * // or just
 * commandGroup() // this works because the invocation of this special lambda function is overridden to register
 *
 * // you can also just run it straight away without creating a variable for it
 * SequentialCommandGroup(...).register()
 * ```
 *
 * **_IMPORTANT_**: This command group is also a type of [Command], so it can be used anywhere a
 * command is expected, such as in other command groups.
 *
 * **_IMPORTANT_**: If this command group has an infinitely looping command (i.e., a command whose
 * [Command.shouldStop] always returns `false`), the entire command group will never finish. This
 * may be obvious, but it's worth mentioning.
 *
 * @param sequentialCommands The commands to be executed in sequence.
 * @param name The name of the command group. Default is "Unnamed Sequential Group".
 *
 * @see Command
 * @see InstantCommand
 * @see TimedCommand
 *
 * @author Durly of ByteForce#19234
 * @version 1
 *
 */
open class SequentialCommandGroup @JvmOverloads constructor(
    vararg sequentialCommands: CoreCommand,
    override var name: String = "Unnamed Sequential Group"
) : CoreCommand() {

    private val commands: MutableList<CoreCommand> = sequentialCommands.toMutableList()
    private var currentCommandIndex = 0
    private val originalOnStops = mutableMapOf<CoreCommand, RunnableAction>()

    val currentCommandNumber
        get() = currentCommandIndex + 1
    val currentCommand: CoreCommand?
        get() = if (currentCommandIndex < commands.size) commands[currentCommandIndex] else null
    val totalCommands: Int
        get() = commands.size


    init {
        name += "(containing ${commands.size} commands)"
    }

    final override var onStart: RunnableAction = RunnableAction{
        currentCommandIndex = 0

        for (command in commands) {
            command.inAGroup = true

            if (command !in originalOnStops) {
                originalOnStops[command] = command.originalOnStop
            }
            command.onStop = RunnableAction {
                originalOnStops[command]?.run()
                this.currentCommandIndex++
                if (this.currentCommandIndex < this.commands.size) {
                    this.commands[currentCommandIndex].register()
                }
            }
        }
        if (commands.isNotEmpty()) {
            commands[0].register()
        }
    }

    /**
     * This implementation does nothing.
     */
    final override var onLoop: RunnableAction = RunnableAction {}

    /**
     * This implementation does nothing.
     */
    final override var onStop: RunnableAction = RunnableAction {}

    final override var shouldStop: BooleanProvider = BooleanProvider {
        currentCommandIndex >= commands.size
    }
}

/**
 * It creates a [SequentialCommandGroup] which is a group of any number of commands that are
 * executed in sequence, one after the other. When one command finishes (i.e., its
 * [Command.shouldStop] returns true), the next command in the group starts automatically.
 *
 * **_IMPORTANT_**: Read [Command] docs first before tackling command groups.
 *
 * **_NOTE_**: You may also create a [SequentialCommandGroup] by using the [sequentially]
 * function, which provides a more concise syntax. I recommend using it.
 *
 * When you register a [SequentialCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `sequentially(...).register()`, `sequentially(...).start()` or just `sequentially(...)()`, it will:
 * - start the first command in the group
 * - when that command finishes, the next command in the group starts automatically
 * - (...) this continues until all commands in the group have finished (...)
 * - when the last command in the group finishes, the entire group stops.
 *
 * You may use a [SequentialCommandGroup] to run a series of commands in a specific order. For
 * example, you may define a sequential command group that:
 * 1. drives a robot forward for 2 seconds (by executing a [TimedCommand]),
 * 2. then turns 90 degrees (by executing an [InstantCommand]),
 * 3. then stops the robot (by executing another [InstantCommand])
 *
 * Here's some example code of how to create and register a [SequentialCommandGroup]:
 *
 * _**Java**_ example
 * ```java
 * SequentialCommandGroup commandGroup = sequentially(
 *     new TimedCommand(2000, () -> { driveForward(); }),
 *     new InstantCommand(() -> { turn(90); }),
 *     new InstantCommand(() -> { stop(); })
 * );
 *
 * // to run it, call
 * commandGroup.register();
 * // or just
 * commandGroup(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it
 * sequentially(
 *     new TimedCommand(2000, () -> { driveForward(); }),
 *     new InstantCommand(() -> { turn(90); }),
 *     new InstantCommand(() -> { stop(); })
 * ).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * val commandGroup = sequentially(
 *     TimedCommand(2000, { driveForward() }),
 *     InstantCommand({ turn(90) }),
 *     InstantCommand({ stop() })
 * )
 *
 * // to run it, call
 * commandGroup.register()
 * // or just
 * commandGroup() // this works because the invocation of this special lambda function is overridden to register
 *
 * // you can also just run it straight away without creating a variable for it
 * sequentially(
 *     TimedCommand(2000, { driveForward() }),
 *     InstantCommand({ turn(90) }),
 *     InstantCommand({ stop() })
 * ).register()
 * ```
 *
 * **_IMPORTANT_**: This command group is also a type of [Command], so it can be used anywhere a
 * command is expected, such as in other command groups.
 *
 * **_IMPORTANT_**: If this command group has an infinitely looping command (i.e., a command whose
 * [Command.shouldStop] always returns `false`), the entire command group will never finish. This
 * may be obvious, but it's worth mentioning.
 *
 * @param sequentialCommands The sequentialCommands to be executed in sequence.
 * @param name The name of the command group. Default is "Unnamed Sequential Group".
 *
 * @see Command
 * @see InstantCommand
 * @see TimedCommand
 * @see SequentialCommandGroup
 *
 * @author Durly of ByteForce#19234
 * @version 1
 *
 */
@JvmOverloads
fun sequentially(
    vararg sequentialCommands: CoreCommand,
    name: String = "Unnamed Sequential Group"
) = SequentialCommandGroup(
    *sequentialCommands,
    name = name
)
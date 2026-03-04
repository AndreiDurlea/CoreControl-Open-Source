package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction
import com.andreidurlea.corecontrol.modulesFeature.CommandScheduler

/**
 * A [ParallelCommandGroup] is a group of any number of commands that are executed in parallel,
 * all at the same time. Each command in the group is started simultaneously, and the group is
 * considered finished when all contained commands have completed.
 *
 * **_IMPORTANT_**: Read [Command] docs first before tackling command groups.
 *
 * **_NOTE_**: You may also create a [ParallelCommandGroup] by using the [inParallel] function,
 * which provides a more concise syntax. I recommend using it.
 *
 * When you register a [ParallelCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `ParallelCommandGroup(...).register()`, `ParallelCommandGroup(...).start()` or just
 * `ParallelCommandGroup(...)()`, it will:
 * - start all commands in the group simultaneously
 * - when each command finishes, it is marked as complete
 * - when all commands have finished, the entire group stops
 *
 * You may use a [ParallelCommandGroup] to run multiple commands at the same time. For example,
 * you may define a parallel command group that:
 * 1. drives a robot forward for 2 seconds (by executing a [TimedCommand]),
 * 2. and simultaneously raises an arm (by executing another [TimedCommand])
 *
 * Here's some example code of how to create and register a [ParallelCommandGroup]:
 *
 * _**Java**_ example:
 * ```java
 * ParallelCommandGroup commandGroup = new ParallelCommandGroup(
 *     new TimedCommand(2000, () -> { driveForward(); }),
 *     new TimedCommand(2000, () -> { raiseArm(); })
 * );
 *
 * // to run it, call
 * commandGroup.register();
 * // or just
 * commandGroup();
 * }
 *
 * // you can also just run it straight away without creating a variable for it
 * ParallelCommandGroup(
 *     new TimedCommand(2000, () -> { driveForward(); }),
 *     new TimedCommand(2000, () -> { raiseArm(); })
 * ).register();
 * ```
 *
 * Example usage in Kotlin:
 * ```kotlin
 * val commandGroup = ParallelCommandGroup(
 *     TimedCommand(2000, { driveForward() }),
 *     TimedCommand(2000, { raiseArm() })
 * )
 *
 * // to run it, call
 * commandGroup.register()
 * // or just
 * commandGroup()
 *
 * // you can also just run it straight away without creating a variable for it
 * ParallelCommandGroup(
 *     TimedCommand(2000, { driveForward() }),
 *     TimedCommand(2000, { raiseArm() })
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
 * @param parallelCommands The commands to be executed in parallel.
 * @param name The name of the command group. Default is "Parallel Command Group".
 *
 * @see Command
 * @see InstantCommand
 * @see TimedCommand
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
open class ParallelCommandGroup @JvmOverloads constructor(
    vararg parallelCommands: CoreCommand,
    override var name: String = "Parallel Command Group",

) : CoreCommand() {

    private val commands: MutableList<CoreCommand> = parallelCommands.toMutableList()
    private var commandsFinished = 0
    val totalCommands: Int
        get() = commands.size

    // This implementation makes the onStop function of each command include a call to the next
    // command

    init {
        name += "(containing ${commands.size} commands)"
    }

    final override var onStart: RunnableAction = RunnableAction {
        for (command in commands) {
            command.inAGroup = true
            command.register()

            command.onStop = RunnableAction {
                command.originalOnStop.run()
                this.commandsFinished ++
            }
        }
    }

    final override var reset = {
        super.reset()
        commandsFinished = 0
    }

    /**
     * This implementation does nothing.
     */
    final override var onLoop: RunnableAction = RunnableAction {}

    /**
     * This implementation does nothing.
     */
    final override var onStop: RunnableAction = RunnableAction  {}

    final override var shouldStop: BooleanProvider = BooleanProvider  {
        commandsFinished >= commands.size
    }
}
/**
 * It creates a [ParallelCommandGroup], which is a group of any number of commands that are
 * executed in parallel, all at the same time. Each command in the group is started simultaneously,
 * and the group is considered finished when all contained commands have completed.
 *
 * **_IMPORTANT_**: Read [Command] docs first before tackling command groups.
 *
 * When you register a [ParallelCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `inParallel(...).register()`, `inParallel(...).start()` or just `inParallel(...)()`, it will:
 * - start all commands in the group simultaneously
 * - when each command finishes, it is marked as complete
 * - when all commands have finished, the entire group stops
 *
 * You may use a [ParallelCommandGroup] to run multiple commands at the same time. For example,
 * you may define a parallel command group that:
 * 1. drives a robot forward for 2 seconds (by executing a [TimedCommand]),
 * 2. and simultaneously raises an arm (by executing another [TimedCommand])
 *
 * _**Java**_ example:
 * ```java
 * ParallelCommandGroup commandGroup = inParallel(
 *     new TimedCommand(2000, () -> { driveForward(); }),
 *     new TimedCommand(2000, () -> { raiseArm(); })
 * );
 *
 * // to run it, call
 * commandGroup.register();
 * // or just
 * commandGroup();
 *
 * // you can also just run it straight away without creating a variable for it
 * inParallel(
 *     new TimedCommand(2000, () -> { driveForward(); }),
 *     new TimedCommand(2000, () -> { raiseArm(); })
 * ).register();
 *
 * ```
 * _**Kotlin**_ example:
 * ```kotlin
 * val commandGroup = inParallel(
 *     TimedCommand(2000, { driveForward() }),
 *     TimedCommand(2000, { raiseArm() })
 * )
 *
 * // to run it, call
 * commandGroup.register()
 * // or just
 * commandGroup()
 *
 * // you can also just run it straight away without creating a variable for it
 * inParallel(
 *     TimedCommand(2000, { driveForward() }),
 *     TimedCommand(2000, { raiseArm() })
 * ).register()
 * ```
 *
 * **_IMPORTANT_**: This command group is also a type of [Command], so it can be used anywhere a
 * command is expected, such as in other command groups.
 *
 * **_IMPORTANT_**: If this command group has an infinitely looping command (i.e., a command whose
 * [Command.shouldStop] always returns `false`), the entire command group will never finish.
 *
 * @param parallelCommands The commands to be executed in parallel.
 * @param name The name of the command group. Default is "Parallel Command Group".
 *
 * @see Command
 * @see InstantCommand
 * @see TimedCommand
 * @see ParallelCommandGroup
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
@JvmOverloads
fun inParallel(
    vararg parallelCommands: CoreCommand,
    name: String = "Parallel Command Group"
) = ParallelCommandGroup(
    *parallelCommands,
    name = name
)

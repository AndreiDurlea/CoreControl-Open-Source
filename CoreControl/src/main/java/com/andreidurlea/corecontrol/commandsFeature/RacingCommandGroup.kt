package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction
import com.andreidurlea.corecontrol.modulesFeature.CommandScheduler

/**
 * [RacingCommandGroup] is a group of any number of commands that are executed in parallel,
 * all at the same time. Each command in the group is started simultaneously, and the group
 * is considered finished when any one of the contained commands has completed. When one
 * command finishes, all other commands in the group are stopped immediately.
 *
 * **_IMPORTANT_**: Read [CoreCommand] docs first before tackling command groups.
 *
 * **_NOTE_**: You may also create a [RacingCommandGroup] by using the [racing] function,
 * which provides a more concise syntax. I recommend using it.
 *
 * When you register a [RacingCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `RacingCommandGroup(...).register()`, `RacingCommandGroup(...).start()` or just
 * `RacingCommandGroup(...)()`, it will:
 * - start all commands in the group simultaneously
 * - when one command finishes, all other commands are stopped immediately
 * - the entire group then stops
 *
 * You may use a [RacingCommandGroup] to run multiple commands at the same time, but only let one of
 * them finish. For example you may define a racing command group that:
 * 1. drives a robot forward until a distance sensor reads less than 10 cm (by executing a custom
 *   command that checks the distance sensor),
 * 2. or stops after 5 seconds (by executing a [WaitCommand])
 * 3. or stops when a touch sensor is pressed (by executing another custom command that checks
 *   the touch sensor)
 *
 * Here's some example code of how to create and register a [RacingCommandGroup]:
 * _**Java**_ example:
 * ```java
 * RacingCommandGroup commandGroup = new RacingCommandGroup(
 *     new DriveUntilDistanceCommand(distanceSensor, 10),
 *     new WaitCommand(5000),
 *     new StopWhenTouchSensorPressedCommand(touchSensor)
 * );
 *
 * // to run it, call
 * commandGroup.register();
 * // or just
 * commandGroup();
 *
 * // you can also just run it straight away without creating a variable for it
 * RacingCommandGroup(
 *     new DriveUntilDistanceCommand(distanceSensor, 10),
 *     new WaitCommand(5000),
 *     new StopWhenTouchSensorPressedCommand(touchSensor)
 * ).register();
 * ```
 *
 * _**Kotlin**_ example:
 *
 * ```kotlin
 * val commandGroup = RacingCommandGroup(
 *     DriveUntilDistanceCommand(distanceSensor, 10),
 *     WaitCommand(5000),
 *     StopWhenTouchSensorPressedCommand(touchSensor)
 * )
 *
 * // to run it, call
 * commandGroup.register()
 * // or just
 * commandGroup()
 *
 * // you can also just run it straight away without creating a variable for it
 * RacingCommandGroup(
 *     DriveUntilDistanceCommand(distanceSensor, 10),
 *     WaitCommand(5000),
 *     StopWhenTouchSensorPressedCommand(touchSensor)
 * ).register()
 * ```
 *
 * * **_IMPORTANT_**: This command group is also a type of [CoreCommand], so it can be used
 * anywhere a command is expected, such as in other command groups.
 *
 * * **_IMPORTANT_**: If a command in this command group finishes very quickly (for example,
 * a command that finishes instantly), all other commands in the group will be stopped almost
 * immediately after they start. This may be obvious, but it's worth mentioning.
 *
 * @param racingCommands The commands to be executed in parallel, racing to finish first.
 * @param name The name of the command group.
 *
 * @see Command
 * @see InstantCommand
 * @see TimedCommand
 *
 * @author Durly of ByteForce#19234
 * @version 1
 *
 */
open class RacingCommandGroup @JvmOverloads constructor(
    vararg racingCommands: CoreCommand,
    override var name: String = "Unnamed Racing Group"
) : CoreCommand() {

    private var commandsFinished = 0

    final override var onStart = RunnableAction {
        for (command in racingCommands) {
            command.inAGroup = true
            command.register()

            command.onStop = RunnableAction {
                command.originalOnStop.run()
                this.commandsFinished ++
            }
        }
    }

    final override var onLoop = RunnableAction {}

    final override var onStop = RunnableAction {
        for (command in racingCommands) {
            command.forceStop()
        }
    }

    final override var shouldStop = BooleanProvider {
        commandsFinished > 0
    }

    final override var reset = {
        super.reset()
        commandsFinished = 0
    }
}

/**
 * It creates a [RacingCommandGroup], which is a group of any number of commands that are executed
 * in parallel, all at the same time. Each command in the group is started simultaneously, and the
 * group is considered finished when any one of the contained commands has completed. When one
 * command finishes, all other commands in the group are stopped immediately.
 *
 * **_IMPORTANT_**: Read [CoreCommand] docs first before tackling command groups.
 *
 *
 * When you register a [RacingCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `racing(...).register()`, `racing(...).start()` or just
 * `racing(...)()`, it will:
 * - start all commands in the group simultaneously
 * - when one command finishes, all other commands are stopped immediately
 * - the entire group then stops
 *
 * You may use a [RacingCommandGroup] to run multiple commands at the same time, but only let one of
 * them finish. For example you may define a racing command group that:
 * 1. drives a robot forward until a distance sensor reads less than 10 cm (by executing a custom
 *   command that checks the distance sensor),
 * 2. or stops after 5 seconds (by executing a [WaitCommand])
 * 3. or stops when a touch sensor is pressed (by executing another custom command that checks
 *   the touch sensor)
 *
 * Here's some example code of how to create and register a [RacingCommandGroup]:
 * _**Java**_ example:
 * ```java
 * RacingCommandGroup commandGroup = racing(
 *     new DriveUntilDistanceCommand(distanceSensor, 10),
 *     wait(5000),
 *     new StopWhenTouchSensorPressedCommand(touchSensor)
 * );
 *
 * // to run it, call
 * commandGroup.register();
 * // or just
 * commandGroup();
 *
 * // you can also just run it straight away without creating a variable for it
 * racing(
 *     new DriveUntilDistanceCommand(distanceSensor, 10),
 *     wait(5000),
 *     new StopWhenTouchSensorPressedCommand(touchSensor)
 * ).register();
 * ```
 *
 * _**Kotlin**_ example:
 *
 * ```kotlin
 * val commandGroup = racing(
 *     DriveUntilDistanceCommand(distanceSensor, 10),
 *     WaitCommand(5000),
 *     StopWhenTouchSensorPressedCommand(touchSensor)
 * )
 *
 * // to run it, call
 * commandGroup.register()
 * // or just
 * commandGroup()
 *
 * // you can also just run it straight away without creating a variable for it
 * racing(
 *     DriveUntilDistanceCommand(distanceSensor, 10),
 *     WaitCommand(5000),
 *     StopWhenTouchSensorPressedCommand(touchSensor)
 * ).register()
 * ```
 *
 * * **_IMPORTANT_**: This command group is also a type of [CoreCommand], so it can be used
 * anywhere a command is expected, such as in other command groups.
 *
 * * **_IMPORTANT_**: If a command in this command group finishes very quickly (for example,
 * a command that finishes instantly), all other commands in the group will be stopped almost
 * immediately after they start. This may be obvious, but it's worth mentioning.
 *
 * @param racingCommands The commands to be executed in parallel, racing to finish first.
 * @param name The name of the command group.
 *
 * @see Command
 * @see InstantCommand
 * @see TimedCommand
 * @see RacingCommandGroup
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
@JvmOverloads
fun racing(
    vararg racingCommands: CoreCommand,
    name: String = "Unnamed Racing Group"
): RacingCommandGroup {
    return RacingCommandGroup(*racingCommands, name = name)
}
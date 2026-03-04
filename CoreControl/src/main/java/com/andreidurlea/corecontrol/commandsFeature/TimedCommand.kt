package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction

/**
 * [TimedCommand] is a type of [Command] that runs for a specified duration in seconds. It allows
 * for custom start, loop, and stop behaviors, as well the condition to stop early via the built-in
 * timer.
 *
 * _**NOTE**_: You may also create a [TimedCommand] by using the [withTiming] function, which
 * provides a more concise syntax. I recommend using it.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `command.register()`,
 * `command.start()` or just `command()`, it will be managed to:
 * - start by calling [onStart],
 * - then repeatedly call [onLoop] until the specified duration ([durationSeconds]) has elapsed or
 * [shouldStopBeforeTimeout] returns *true*,
 * - then call [onStop].
 *
 * You may use this command to run reusable pieces of code in multiple places, such as across
 * multiple opModes or command groups. For example, you may define a command that
 * 1. makes your drivetrain start following a trajectory (by calling [onStart]),
 * 2. for a set amount of time (until [durationSeconds] has expired) or until it reaches its
 * destination (by waiting for [shouldStopBeforeTimeout] to return `true`),
 * 3. then stopping the drivetrain. (by calling [onStop])
 * In this example, using [TimedCommand] would allow you to introduce a simple 'time-out'
 * functionality to your trajectory-following command, preventing it from running indefinitely if
 * something goes wrong (such as the robot getting stuck on an obstacle).
 *
 * Most of the parameters are lambda functions (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs)). They have a simple syntax and can
 * be written as such:
 *
 * _**Java**_ example
 * ```java
 * TimedCommand command = new TimedCommand(
 *     5.0, // duration in seconds
 *     () -> { your onStart code }, // onStart
 *     () -> { your onLoop code },  // onLoop
 *     () -> { your onStop code },  // onStop
 *     () -> { your shouldStopBeforeTimeout code returning a boolean } // shouldStopBeforeTimeout
 * );
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it
 * new TimedCommand(
 *     5.0,
 *     () -> { your onStart code },
 *     () -> { your onLoop code },
 *     () -> { your onStop code },
 *     () -> { your shouldStopBeforeTimeout code returning a boolean }
 * ).register();

 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * val command = TimedCommand(
 *     5.0, // duration in seconds
 *     { your onStart code }, // onStart
 *     { your onLoop code },  // onLoop
 *     { your onStop code },  // onStop
 *     { your shouldStopBeforeTimeout code returning a boolean } // shouldStopBeforeTimeout
 * )
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it
 * TimedCommand(
 *     5.0,
 *     { your onStart code },
 *     { your onLoop code },
 *     { your onStop code },
 *     { your shouldStopBeforeTimeout code returning a boolean }
 * ).register()

 * ```
 * @param durationSeconds The duration for which the command should run, in seconds.
 * @param durationMs The duration for which the command should run, in milliseconds. This is an
 * alternative to [durationSeconds] for convenience. Each TimedCommand instance will use either
 * `durationMs` or `durationSeconds`, depending on which constructor is used.
 * @param onStart a _**lambda function**_ that will be executed once when the command starts.
 * @param onLoop a _**lambda function**_ that will be executed repeatedly
 * until the command stops.
 * @param onStop a _**lambda function**_ that will be executed once when the command stops.
 * @param shouldStopBeforeTimeout a _**lambda function**_ that returns a Boolean value
 * determining whether the command should stop early. The command will stop when this function
 * returns `true` or when the specified duration has elapsed, whichever comes first. By default,
 * it returns `false`, meaning the command will run for the full duration unless specified
 * otherwise.
 * @param name its name, for identification purposes. By default, it's "Unnamed Timed Command".
 *
 * @see Command
 * @author Durly of ByteForce#19234
 * @version 1
 */
open class TimedCommand @JvmOverloads constructor(

    /**
     * The duration for which the command should run, in seconds.
     */
    val durationSeconds: Double,

    /**
     * The code to be executed when the command starts. A lambda function with no parameters and no
     * return value.
     */
    final override var onStart: RunnableAction = RunnableAction {},

    /**
     * The code to be executed repeatedly while the command is running. A lambda function with no
     * parameters and no return value.
     */
    final override var onLoop: RunnableAction = RunnableAction {},

    /**
     * The code to be executed when the command stops. A lambda function with no parameters and no
     * return value.
     */
    final override var onStop: RunnableAction = RunnableAction {},

    /**
     * A lambda function that returns a Boolean indicating whether the command should stop. This
     * allows for additional custom stopping conditions beyond the time limit. By default, it
     * always returns false.
     */
    shouldStopBeforeTimeout: BooleanProvider = BooleanProvider { false },

    /**
     * Name of the command for identification purposes. By default, it's "Unnamed Timed Command".
     */
    override var name: String = "Unnamed Timed Command"

) : CoreCommand() {

    @JvmOverloads constructor(
        /**
         * The duration for which the command should run, in seconds.
         */
        durationMs: Long,

        /**
         * The code to be executed when the command starts. A lambda function with no parameters and no
         * return value.
         */
        onStart: RunnableAction = RunnableAction {},

        /**
         * The code to be executed repeatedly while the command is running. A lambda function with no
         * parameters and no return value.
         */
        onLoop: RunnableAction = RunnableAction {},

        /**
         * The code to be executed when the command stops. A lambda function with no parameters and no
         * return value.
         */
        onStop: RunnableAction = RunnableAction {},

        /**
         * A lambda function that returns a Boolean indicating whether the command should stop. This
         * allows for additional custom stopping conditions beyond the time limit. By default, it
         * always returns false.
         */
        shouldStopBeforeTimeout: BooleanProvider = BooleanProvider { false },

        /**
         * Name of the command for identification purposes. By default, it's "Unnamed Timed Command".
         */
        name: String = "Unnamed Timed Command"
    ) : this(
        (durationMs.toDouble() / 1000.0),
        onStart,
        onLoop,
        onStop,
        shouldStopBeforeTimeout,
        name
    )

    final override var shouldStop = BooleanProvider {
        (timeActiveMs >= durationSeconds * 1000) || shouldStopBeforeTimeout.getAsBoolean()
    }
}

/**
 * It generates a [TimedCommand] which is a type of [Command] that runs for a specified duration in
 * seconds. It allows for custom start, loop, and stop behaviors, as well the condition to stop
 * early via the built-in timer.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `withTiming(...).register()`,
 * `withTiming(...).start()` or just `withTiming(...)()`, it will be managed to:
 * - start by calling [onStart],
 * - then repeatedly call [onLoop] until the specified duration ([durationSeconds]) has elapsed or
 * [shouldStopBeforeTimeout] returns *true*,
 * - then call [onStop].
 *
 * You may use this command to run reusable pieces of code in multiple places, such as across
 * multiple opModes or command groups. For example, you may define a command that
 * 1. makes your drivetrain start following a trajectory (by calling [onStart]),
 * 2. for a set amount of time (until [durationSeconds] has expired) or until it reaches its
 * destination (by waiting for [shouldStopBeforeTimeout] to return `true`),
 * 3. then stopping the drivetrain. (by calling [onStop])
 * In this example, using [TimedCommand] would allow you to introduce a simple 'time-out'
 * functionality to your trajectory-following command, preventing it from running indefinitely if
 * something goes wrong (such as the robot getting stuck on an obstacle).
 *
 * Most of the parameters are lambda functions (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs)). They have a simple syntax and can
 * be written as such:
 *
 * _**Java**_ example
 * ```java
 * TimedCommand command = withTiming(
 *     5.0, // duration in seconds
 *     () -> { your onStart code }, // onStart
 *     () -> { your onLoop code },  // onLoop
 *     () -> { your onStop code },  // onStop
 *     () -> { your shouldStopBeforeTimeout code returning a boolean } // shouldStopBeforeTimeout
 * );
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it
 * withTiming(
 *     5.0,
 *     () -> { your onStart code },
 *     () -> { your onLoop code },
 *     () -> { your onStop code },
 *     () -> { your shouldStopBeforeTimeout code returning a boolean }
 * ).register();

 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * val command = withTiming(
 *     5.0, // duration in seconds
 *     { your onStart code }, // onStart
 *     { your onLoop code },  // onLoop
 *     { your onStop code },  // onStop
 *     { your shouldStopBeforeTimeout code returning a boolean } // shouldStopBeforeTimeout
 * )
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it
 * withTiming(
 *     5.0,
 *     { your onStart code },
 *     { your onLoop code },
 *     { your onStop code },
 *     { your shouldStopBeforeTimeout code returning a boolean }
 * ).register()

 * ```
 * @param durationSeconds The duration for which the command should run, in seconds.
 * @param onStart a _**lambda function**_ that will be executed once when the command starts.
 * @param onLoop a _**lambda function**_ that will be executed repeatedly
 * until the command stops.
 * @param onStop a _**lambda function**_ that will be executed once when the command stops.
 * @param shouldStopBeforeTimeout a _**lambda function**_ that returns a Boolean value
 * determining whether the command should stop early. The command will stop when this function
 * returns `true` or when the specified duration has elapsed, whichever comes first. By default,
 * it returns `false`, meaning the command will run for the full duration unless specified
 * otherwise.
 * @param name its name, for identification purposes. By default, it's "Unnamed Timed Command".
 *
 * @see Command
 * @see TimedCommand
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
@JvmOverloads
fun withTiming (
    durationSeconds: Double,
    onStart: RunnableAction = RunnableAction {},
    onLoop: RunnableAction = RunnableAction {},
    onStop: RunnableAction = RunnableAction {},
    shouldStopBeforeTimeout: BooleanProvider = BooleanProvider { false },
    name: String = "Unnamed Timed Command"
) = TimedCommand(durationSeconds, onStart, onLoop, onStop, shouldStopBeforeTimeout, name)

/**
 * It generates a [TimedCommand] which is a type of [Command] that runs for a specified duration in
 * seconds. It allows for custom start, loop, and stop behaviors, as well the condition to stop
 * early via the built-in timer.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `withTiming(...).register()`,
 * `withTiming(...).start()` or just `withTiming(...)()`, it will be managed to:
 * - start by calling [onStart],
 * - then repeatedly call [onLoop] until the specified duration ([durationMs]) has elapsed or
 * [shouldStopBeforeTimeout] returns *true*,
 * - then call [onStop].
 *
 * You may use this command to run reusable pieces of code in multiple places, such as across
 * multiple opModes or command groups. For example, you may define a command that
 * 1. makes your drivetrain start following a trajectory (by calling [onStart]),
 * 2. for a set amount of time (until [durationMs] has expired) or until it reaches its
 * destination (by waiting for [shouldStopBeforeTimeout] to return `true`),
 * 3. then stopping the drivetrain. (by calling [onStop])
 * In this example, using [TimedCommand] would allow you to introduce a simple 'time-out'
 * functionality to your trajectory-following command, preventing it from running indefinitely if
 * something goes wrong (such as the robot getting stuck on an obstacle).
 *
 * Most of the parameters are lambda functions (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs)). They have a simple syntax and can
 * be written as such:
 *
 * _**Java**_ example
 * ```java
 * TimedCommand command = withTiming(
 *     5000, // duration in milliseconds
 *     () -> { your onStart code }, // onStart
 *     () -> { your onLoop code },  // onLoop
 *     () -> { your onStop code },  // onStop
 *     () -> { your shouldStopBeforeTimeout code returning a boolean } // shouldStopBeforeTimeout
 * );
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it
 * withTiming(
 *     5000,
 *     () -> { your onStart code },
 *     () -> { your onLoop code },
 *     () -> { your onStop code },
 *     () -> { your shouldStopBeforeTimeout code returning a boolean }
 * ).register();

 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * val command = withTiming(
 *     55000, // duration in milliseconds
 *     { your onStart code }, // onStart
 *     { your onLoop code },  // onLoop
 *     { your onStop code },  // onStop
 *     { your shouldStopBeforeTimeout code returning a boolean } // shouldStopBeforeTimeout
 * )
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it
 * withTiming(
 *     5000,
 *     { your onStart code },
 *     { your onLoop code },
 *     { your onStop code },
 *     { your shouldStopBeforeTimeout code returning a boolean }
 * ).register()

 * ```
 * @param durationMs The duration for which the command should run, in milliseconds.
 * @param onStart a _**lambda function**_ that will be executed once when the command starts.
 * @param onLoop a _**lambda function**_ that will be executed repeatedly
 * until the command stops.
 * @param onStop a _**lambda function**_ that will be executed once when the command stops.
 * @param shouldStopBeforeTimeout a _**lambda function**_ that returns a Boolean value
 * determining whether the command should stop early. The command will stop when this function
 * returns `true` or when the specified duration has elapsed, whichever comes first. By default,
 * it returns `false`, meaning the command will run for the full duration unless specified
 * otherwise.
 * @param name its name, for identification purposes. By default, it's "Unnamed Timed Command".
 *
 * @see Command
 * @see TimedCommand
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
@JvmOverloads
fun withTiming (
    durationMs: Long,
    onStart: RunnableAction = RunnableAction {},
    onLoop: RunnableAction = RunnableAction {},
    onStop: RunnableAction = RunnableAction {},
    shouldStopBeforeTimeout: BooleanProvider = BooleanProvider { false },
    name: String = "Unnamed Timed Command"
) = TimedCommand(durationMs, onStart, onLoop, onStop, shouldStopBeforeTimeout, name)
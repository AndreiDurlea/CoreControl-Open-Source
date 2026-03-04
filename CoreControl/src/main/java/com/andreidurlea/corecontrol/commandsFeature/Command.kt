package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction

/**
 * A [Command] is a reusable piece of code that can be used to define actions with start, looping,
 * and stop behaviors, with a stop condition.
 *
 * _**NOTE**_: You may also create a [Command] by using the [lifecycle] function, which provides a more
 * concise syntax. I recommend using it.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `command.register()`,
 * `command.start()` or just `command()`, it will be managed to:
 * - start by calling [onStart],
 * - then repeatedly call [onLoop] until [shouldStop] returns *true*,
 * - then call [onStop].
 *
 * You may use this command to run reusable pieces of code in multiple places, such as across
 * multiple opModes or command groups. For example, you may define a command that
 * 1. makes your intake start spinning, (by calling [onStart])
 * 2. until a sensor detects an element inside, (by waiting for [shouldStop] to return `true`)
 * 3. then stopping the intake. (by calling [onStop])
 *
 * Most of the parameters are lambda functions (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs)). They have a simple syntax and can
 * be written as such:
 *
 * _**Java**_ example
 * ```java
 * Command command = new Command(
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
 * new Command(
 *     () -> { your onStart code },
 *     () -> { your onLoop code },
 *     () -> { your onStop code },
 *     () -> { your shouldStopBeforeTimeout code returning a boolean }
 * ).register();

 * ```
 * * _**Kotlin**_ example
 * ```kotlin
 * val command = Command(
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
 * Command(
 *     { your onStart code },
 *     { your onLoop code },
 *     { your onStop code },
 *     { your shouldStopBeforeTimeout code returning a boolean }
 * ).register()

 * ```
 *
 * @param onStart a _**lambda function**_ that will be executed once when the command starts.
 * @param onLoop a _**lambda function**_ that will be executed repeatedly until the command stops.
 * @param onStop a _**lambda function**_ that will be executed once when the command stops.
 * @param shouldStop a _**lambda function**_ that returns a Boolean value, determining when the
 * command should stop. The command will stop when this function returns `true`. By default,
 * it returns `true` immediately, meaning the command will only run its [onStart] method and then
 * [onStop].
 * @param name its name, for identification purposes. By default, it's "Unnamed Command".
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
open class Command @JvmOverloads constructor (
    /**
     * Called once when the command is started.
     * @see onLoop
     * @see onStop
     */
    final override var onStart : RunnableAction = RunnableAction {},

    /**
     * Called repeatedly until the command is stopped (when [shouldStop] returns *true*).
     * @see onStart
     * @see onStop
     * @see shouldStop
     */
    final override var onLoop: RunnableAction = RunnableAction {},

    /**
     * Called once when the command is stopped or interrupted.
     * @see onStart
     * @see onLoop
     * @see shouldStop
     */
    final override var onStop : RunnableAction = RunnableAction {},

    /**
     * Function that determines when the command should stop. The command will stop when this
     * function returns *true*. By default, it returns *true* immediately, meaning the command
     * will only run its [onStart] method and then [onStop].
     */
    final override var shouldStop : BooleanProvider = BooleanProvider { true },

    /**
     * Name of the command for identification purposes. By default, it's "Unnamed Command".
     */
    final override var name : String = "Unnamed Command"

) : CoreCommand()

/**
 * Creates a [Command] which is a reusable piece of code that can be used to define actions with
 * start, looping, and stop behaviors, with a stop condition.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `lifecycle().register()`, 
 * `lifecycle().start()` or just `lifecycle()()`, it will be managed to:
 * - start by calling [onStart],
 * - then repeatedly call [onLoop] until [shouldStop] returns *true*,
 * - then call [onStop].
 *
 * You may use this command to run reusable pieces of code in multiple places, such as across
 * multiple opModes or command groups. For example, you may define a command that
 * 1. makes your intake start spinning, (by calling [onStart])
 * 2. until a sensor detects an element inside, (by waiting for [shouldStop] to return `true`)
 * 3. then stopping the intake. (by calling [onStop])
 *
 * Most of the parameters are lambda functions (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs)). They have a simple syntax and can
 * be written as such:
 *
 * _**Java**_ example
 * ```java
 * Command command = lifecycle(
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
 * // you can also just register it straight away without creating a variable for it
 * lifecycle(
 *     () -> { your onStart code },
 *     () -> { your onLoop code },
 *     () -> { your onStop code },
 *     () -> { your shouldStopBeforeTimeout code returning a boolean }
 * ).register();

 * ```
 * * _**Kotlin**_ example
 * ```kotlin
 * val command = lifecycle(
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
 * // you can also just register it straight away without creating a variable for it
 * lifecycle(
 *     { your onStart code },
 *     { your onLoop code },
 *     { your onStop code },
 *     { your shouldStopBeforeTimeout code returning a boolean }
 * ).register()

 * ```
 *
 * @param onStart a _**lambda function**_ that will be executed once when the command starts.
 * @param onLoop a _**lambda function**_ that will be executed repeatedly until the command stops.
 * @param onStop a _**lambda function**_ that will be executed once when the command stops.
 * @param shouldStop a _**lambda function**_ that returns a Boolean value, determining when the
 * command should stop. The command will stop when this function returns `true`. By default,
 * it returns `true` immediately, meaning the command will only run its [onStart] method and then
 * [onStop].
 * @param name its name, for identification purposes. By default, it's "Unnamed Command".
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
@JvmOverloads
fun lifecycle(
    onStart: RunnableAction = RunnableAction {},
    onLoop: RunnableAction = RunnableAction {},
    onStop: RunnableAction = RunnableAction {},
    shouldStop: BooleanProvider = BooleanProvider { true },
    name: String = "Unnamed Command"
) = Command(onStart, onLoop, onStop, shouldStop, name)
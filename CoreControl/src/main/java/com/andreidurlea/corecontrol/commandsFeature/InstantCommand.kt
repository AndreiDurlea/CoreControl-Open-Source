package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction

/**
 * [InstantCommand] is a type of [Command] that runs a specified block of code and then stops.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `command.register()`,
 * `command.start()` or just `command()`, it will:
 * - execute a specified block of code (the [run] parameter) only once
 * - then stop immediately.
 *
 * You may use this command to run reusable pieces of code in multiple places such as across
 * multiple opModes or command groups. For example, you may define an instant command that
 * - sets one or more servo positions to 0.5 (by executing the [run] code), or
 * - reset a multitude of sensors, or
 * - change a PIDController's target etc.
 *
 * The main parameters is a lambda function (just a piece of executable code in a variable, read
 * about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs)). It's a simple syntax and can be
 * written as such:
 *
 * _**Java**_ example
 * ```java
 * InstantCommand command = new InstantCommand(() -> { your code });
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it
 * new InstantCommand(() -> { your code }).register();
 * // for example, when making a command group
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * val command = InstantCommand({ your code })
 *
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it
 * InstantCommand({ your code }).register()
 * // for example, when making a command group
 * ```
 *
 * _**NOTE:**_ Since all command types are internally lambda functions, you can also use them
 * directly as the `run` parameter. For example, you can pass a [Command] or a [TimedCommand] as the
 * `run` parameter, and it will execute that command when the [InstantCommand] is run. This allows
 * for flexible and reusable command structures.
 *
 * _**IMPORTANT:**_ The code block you provide should not take a long time to execute, as it will block
 * the command execution flow. If you need to perform a long-running task, consider using a
 * [Command] with appropriate lifecycle methods instead.
 *
 * @param run the _**lambda function**_ to be executed once the command is started.
 * @param name its name, for identification purposes. By default, it's "Unnamed Instant Command".
 *
 * @see Command
 * @version 1
 * @author Durly of ByteForce#19234
 */
open class InstantCommand @JvmOverloads constructor(

    /**
     * The code to be run by the instant command. A lambda function with no parameters and no return
     * value.
     */
    val run: RunnableAction,

    /**
     * Name of the command for identification purposes. By default, it's "Unnamed Instant Command".
     */
    override var name: String = "Unnamed Instant Command"

) : CoreCommand() {

    // ---------------------------------------------------------------------------------------------
    // CoreCommand Overrides
    // ---------------------------------------------------------------------------------------------

    /**
     * This implementation runs the [run] lambda function once when the command starts.
     */
    final override var onStart: RunnableAction = RunnableAction {
        run.run()
    }

    /**
     * This implementation does nothing, as the command stops immediately after [onStart].
     */
    final override var onLoop: RunnableAction = RunnableAction {}

    /**
     * This implementation does nothing, as the command stops immediately after [onStart].
     */
    final override var onStop: RunnableAction = RunnableAction {}
    final override var shouldStop: BooleanProvider = BooleanProvider { true }

}
/**
 * It creates an [InstantCommand], which is a type of [Command] that runs a specified block of code
 * and then stops.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `instant(...).register()`,
 * `instant(...).start()` or just `instant(...)()`, it will:
 * - execute a specified block of code (the [run] parameter) only once
 * - then stop immediately.
 *
 * You may use this command to run reusable pieces of code in multiple places such as across
 * multiple opModes or command groups. For example, you may define an instant command that
 * - sets one or more servo positions to 0.5 (by executing the [run] code), or
 * - reset a multitude of sensors, or
 * - change a PIDController's target etc.
 *
 * The main parameters is a lambda function (just a piece of executable code in a variable, read
 * about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs)). It's a simple syntax and can be
 * written as such:
 *
 * _**Java**_ example
 * ```java
 * InstantCommand command = instant(() -> { your code });
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it
 * instant(() -> { your code }).register();
 * // for example, when making a command group
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * val command = instant({ your code })
 *
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it
 * instant({ your code }).register()
 * // for example, when making a command group
 * ```
 *
 * _**NOTE:**_ Since all command types are internally lambda functions, you can also use them
 * directly as the `run` parameter. For example, you can pass a [Command] or a [TimedCommand] as the
 * `run` parameter, and it will execute that command when the [InstantCommand] is run. This allows
 * for flexible and reusable command structures.
 *
 * _**IMPORTANT:**_ The code block you provide should not take a long time to execute, as it will block
 * the command execution flow. If you need to perform a long-running task, consider using a
 * [Command] with appropriate lifecycle methods instead.
 *
 * @param run the _**lambda function**_ to be executed once the command is started.
 * @param name its name, for identification purposes. By default, it's "Unnamed Instant Command".
 *
 * @see Command
 * @see InstantCommand
 * @version 1
 * @author Durly of ByteForce#19234
 */
@JvmOverloads
fun instant(run: RunnableAction, name: String = "Unnamed Instant Command") = InstantCommand(run, name)

/**
 * Just an alias to [instant], for more natural language when writing code.
 * @see instant
 * @see InstantCommand
 */
@JvmOverloads
fun instantly(run: RunnableAction, name: String = "Unnamed Instant Command") = InstantCommand(run, name)

/**
 * Just an alias to [instant], for more natural language when writing code.
 * @see instant
 * @see InstantCommand
 */
@JvmOverloads
fun runNow(run: RunnableAction, name: String = "Unnamed Instant Command") = InstantCommand(run, name)
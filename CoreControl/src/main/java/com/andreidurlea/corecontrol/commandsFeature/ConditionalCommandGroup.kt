package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction

/**
 * A [ConditionalCommandGroup] is a group of two commands that runs one of them based on a specified
 * condition.
 *
 * **_IMPORTANT_**: Read [Command] docs first before tackling command groups.
 *
 * **_NOTE_**: You may also create a [ConditionalCommandGroup] by using the [chooseOne]
 * function, which provides a more concise syntax. I recommend using it.

 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `command.register()`,
 * `command.start()` or just `command()`, it will:
 * - evaluate the [condition],
 * - if the condition is true, it will register and run [commandIfTrue],
 * - if the condition is false, it will register and run [commandIfFalse],
 *
 * You may use this command to run different pieces of code based on certain conditions, such as
 * sensor readings or game states. For example, you may define a command that
 * 1. checks if a sensor detects an obstacle (by evaluating the [condition]),
 * 2. if true, executes a command to stop the robot (by running [commandIfTrue]),
 * 3. if false, executes a command to continue moving forward (by running [commandIfFalse]).
 *
 * The condition parameter is a lambda function (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs, or just check out [Command] docs).
 *
 * Here's some example code for how to use [ConditionalCommandGroup]:
 *
 * _**Java**_ example
 * ```java
 * ConditionalCommandGroup command = new ConditionalCommandGroup(
 *     () -> { your condition code returning a boolean }, // condition
 *     new Command( your Command params for true command ),
 *     new Command( your Command params for false command )
 *     // you can use any command types here, timed, instant, a group etc.
 * );
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it, for example when making another command group and including this one in it
 * new ConditionalCommandGroup(
 *     () -> { your condition code returning a boolean },
 *     new Command( your Command params for true command ),
 *     new InstantCommand( your Command params for false command )
 * ).register();
 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * val command = ConditionalCommandGroup(
 *     { your condition code returning a boolean }, // condition
 *     Command( your Command params for true command )
 *     InstantCommand( your Command params for false command )
 *     // you can use any command type here, timed, instant, a group etc.
 * )
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it, for example when making another command group and including this one in it
 * ConditionalCommandGroup(
 *     { your condition code returning a boolean },
 *     Command( your Command params for true command ),
 *     InstantCommand( your Command params for false command )
 *     // you can use any command type here, timed, instant, a group etc.
 * ).register()
 * ```
 *
 * **_IMPORTANT_**: This command group is also a type of [Command], so it can be used anywhere a
 * command is expected, such as in other command groups.
 *
 * **_IMPORTANT_**: This command group does NOT repeat or re-evaluate the condition after the first
 * evaluation. It only checks the condition once, when it is registered.
 *
 * @param condition a _**lambda function**_ that returns a Boolean value, determining which command
 * to run. If it returns `true`, [commandIfTrue] will be executed; if it returns `false`,
 * [commandIfFalse] will be executed.
 * @param commandIfTrue the [CoreCommand] to execute if the [condition] evaluates to true. Defaults
 * to an [EmptyCommand] that does nothing.
 * @param commandIfFalse the [CoreCommand] to execute if the [condition] evaluates to false.
 * Defaults to an [EmptyCommand] that does nothing.
 * @param name the name of the command group, for easier identification and debugging. Defaults to
 * "Conditional Command Group".
 *
 * @see Command
 * @see TimedCommand
 * @see InstantCommand
 * @see EmptyCommand
 * @author Durly of ByteForce#19234
 * @version 1
 */
open class ConditionalCommandGroup @JvmOverloads constructor(
    private val condition: BooleanProvider,
    val commandIfTrue: CoreCommand = EmptyCommand(),
    val commandIfFalse: CoreCommand = EmptyCommand(),
    override var name: String = "Conditional Command Group"
) : CoreCommand() {

    /**
     * This implementation evaluates the [condition] and registers either [commandIfTrue] or
     * [commandIfFalse] based on the result.
     */
    final override var onStart: RunnableAction = RunnableAction {
        if (condition.getAsBoolean()) {
            commandIfTrue.register()
            val originalInternalStop = commandIfTrue.internalStop
            commandIfTrue.internalStop = {
                originalInternalStop()
                this.forceStop()
            }
        } else {
            commandIfFalse.register()
            val originalInternalStop = commandIfFalse.internalStop
            commandIfFalse.internalStop = {
                originalInternalStop()
                this.forceStop()
            }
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

    /**
     * This implementation always returns `false`, meaning the command group itself does not
     * determine when to stop; instead, it relies on the completion of the selected command.
     */
    final override var shouldStop: BooleanProvider = BooleanProvider { false }
}

/**
 * It creates a [ConditionalCommandGroup], which is a group of two commands that runs one of them
 * based on a specified condition.
 *
 * **_IMPORTANT_**: Read [Command] docs first before tackling command groups.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `chooseOne(...).register()`,
 * `chooseOne(...).start()` or just `chooseOne(...)()`, it will:
 * - evaluate the [condition],
 * - if the condition is true, it will register and run [commandIfTrue],
 * - if the condition is false, it will register and run [commandIfFalse],
 *
 * You may use this command to run different pieces of code based on certain conditions, such as
 * sensor readings or game states. For example, you may define a command that
 * 1. checks if a sensor detects an obstacle (by evaluating the [condition]),
 * 2. if true, executes a command to stop the robot (by running [commandIfTrue]),
 * 3. if false, executes a command to continue moving forward (by running [commandIfFalse]).
 *
 * The condition parameter is a lambda function (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs, or just check out [Command] docs).
 *
 * Here's some example code for how to use [chooseOne]:
 *
 * _**Java**_ example
 * ```java
 * ConditionalCommandGroup command = chooseOne(
 *     () -> { your condition code returning a boolean }, // condition
 *     new Command( your Command params for true command ),
 *     new Command( your Command params for false command )
 *     // you can use any command types here, timed, instant, a group etc.
 * );
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it, for example when making another command group and including this one in it
 * chooseOne(
 *     () -> { your condition code returning a boolean },
 *     new Command( your Command params for true command ),
 *     new InstantCommand( your Command params for false command )
 * ).register();
 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * val command = chooseOne(
 *     { your condition code returning a boolean }, // condition
 *     Command( your Command params for true command )
 *     InstantCommand( your Command params for false command )
 *     // you can use any command type here, timed, instant, a group etc.
 * )
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it, for example when making another command group and including this one in it
 * chooseOne(
 *     { your condition code returning a boolean },
 *     Command( your Command params for true command ),
 *     InstantCommand( your Command params for false command )
 *     // you can use any command type here, timed, instant, a group etc.
 * ).register()
 * ```
 *
 * **_IMPORTANT_**: A command group is also a type of [Command], so it can be used anywhere a
 * command is expected, such as in other command groups.
 *
 * **_IMPORTANT_**: This type of command group does NOT repeat or re-evaluate the condition after
 * the first evaluation. It only checks the condition once, when it is registered.
 *
 * @param condition a _**lambda function**_ that returns a Boolean value, determining which command
 * to run. If it returns `true`, [commandIfTrue] will be executed; if it returns `false`,
 * [commandIfFalse] will be executed.
 * @param commandIfTrue the [CoreCommand] to execute if the [condition] evaluates to true. Defaults
 * to an [EmptyCommand] that does nothing.
 * @param commandIfFalse the [CoreCommand] to execute if the [condition] evaluates to false.
 * Defaults to an [EmptyCommand] that does nothing.
 * @param name the name of the command group, for easier identification and debugging. Defaults to
 * "Conditional Command Group".
 *
 * @see Command
 * @see TimedCommand
 * @see InstantCommand
 * @see EmptyCommand
 * @see ConditionalCommandGroup
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
fun chooseOne(
    condition: () -> Boolean,
    commandIfTrue: CoreCommand = EmptyCommand(),
    commandIfFalse: CoreCommand = EmptyCommand(),
    name: String = "Unnamed Conditional Group (contains " +
            "${if (commandIfFalse is EmptyCommand && commandIfTrue is EmptyCommand) 1 else 2}" +
            " commands)"

) = ConditionalCommandGroup(condition, commandIfTrue, commandIfFalse, name)

/**
 * It creates a [ConditionalCommandGroup] that runs a single command if a specified condition is
 * true.
 *
 * **_IMPORTANT_**: Read [Command] docs first before tackling command groups.
 *
 * When you register it _**(ONLY IN AN OPMODE !!)**_ by calling `runIf(...).register()`,
 * `runIf(...).start()` or just `runIf(...)()`, it will:
 * - evaluate the [condition],
 * - if the condition is true, it will register and run [commandIfTrue],
 * - if the condition is false, it will do nothing.
 *
 * You may use this command to run a piece of code based on certain conditions, such as
 * sensor readings or game states. For example, you may define a command that
 * 1. checks if a sensor detects an obstacle (by evaluating the [condition]),
 * 2. if true, executes a command to stop the robot (by running [commandIfTrue]).
 *
 * The condition parameter is a lambda function (just a piece of executable code in a variable,
 * read about them in [Java](https://www.w3schools.com/java/java_lambda.asp)
 * /[Kotlin](https://kotlinlang.org/docs/lambdas.html) docs, or just check out [Command] docs).
 *
 * Here's some example code for how to use [runIf]:
 *
 * _**Java**_ example
 * ```java
 * ConditionalCommandGroup command = runIf(
 *     () -> { your condition code returning a boolean },
 *     new Command( your Command params for the command )
 *     // you can use any command types here, timed, instant, a group etc.
 * );
 *
 * // to run it, call
 * command.register();
 * // or just
 * command(); // this works because the invocation of this special lambda function is overridden to register the command to the CommandScheduler
 *
 * // you can also just run it straight away without creating a variable for it, for example when making another command group and including this one in it
 * runIf(
 *     () -> { your condition code returning a boolean },
 *     new Command( your Command params for the command )
 * ).register();
 * ```
 *
 * _Kotlin_ example
 * ```kotlin
 * val command = runIf(
 *     { your condition code returning a boolean },
 *     Command( your Command params for the command )
 *     // you can use any command type here, timed, instant, a group etc.
 * )
 * // to run it, call
 * command.register()
 * // or just
 * command()
 *
 * // you can also just run it straight away without creating a variable for it, for example when making another command group and including this one in it
 * runIf(
 *     { your condition code returning a boolean },
 *     Command( your Command params for the command )
 * ).register()
 * ```
 *
 * **_IMPORTANT_**: A command group is also a type of [Command], so it can be used anywhere a
 * command is expected, such as in other command groups.
 *
 * **_IMPORTANT_**: This type of command group does NOT repeat or re-evaluate the condition after
 * the first evaluation. It only checks the condition once, when it is registered.
 *
 * @param condition a _**lambda function**_ that returns a Boolean value, determining whether to
 * run the command. If it returns `true`, [commandIfTrue] will be executed
 * @param commandIfTrue the [CoreCommand] to execute if the [condition] evaluates to true.
 * @param name the name of the command group, for easier identification and debugging. Defaults to
 * "Unnamed Conditional Group".
 *
 * @see Command
 * @see TimedCommand
 * @see InstantCommand
 * @see EmptyCommand
 * @see ConditionalCommandGroup
 * @see chooseOne
 */
@JvmOverloads
fun runIf(
    condition: BooleanProvider,
    commandIfTrue: CoreCommand,
    name: String = "Unnamed Conditional Group (contains 1 command)"
) = ConditionalCommandGroup(condition, commandIfTrue, EmptyCommand(), name)
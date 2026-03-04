package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.CommandProvider

/**
 * [SelectCommandGroup] is a command that, when executed, selects and registers another command to
 * run. It is useful when you want to decide at runtime which command to execute based on certain
 * conditions.
 *
 * **_IMPORTANT_**: Read [CoreCommand] docs first before tackling command groups.
 *
 * **_NOTE_**: You may also create a [SelectCommandGroup] by using the [select] function,
 * which provides a more concise syntax. I recommend using it.
 *
 * * When you register a [SelectCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `SelectCommandGroup(...).register()`, `SelectCommandGroup(...).start()` or just
 * `SelectCommandGroup(...)()`, it will:
 * - execute the provided function to select a command
 * - register and start the selected command
 *
 * You may use a [SelectCommandGroup] to dynamically choose which command to run based on
 * runtime conditions.
 *
 * Here's some example code of how to create and register a [SelectCommandGroup]:
 * _**Java**_ example:
 * ```java
 * SelectCommandGroup selection = new SelectCommandGroup(
 *     () -> {
 *         when (case) {
 *             1 -> return new CommandA();
 *             2 -> return new CommandB();
 *             3 -> return new CommandC();
 *             else -> return new DefaultCommand();
 *         }
 *     }
 * );
 *
 * // to run it, call
 * selection.register();
 *
 * // you can also just run it straight away without creating a variable for it
 * SelectCommandGroup(
 *     () -> {
 *     when (case) {
 *         1 -> return new CommandA();
 *         2 -> return new CommandB();
 *         3 -> return new CommandC();
 *         else -> return new DefaultCommand();
 *     }
 * }
 * ).register();
 * ```
 *
 * _**Kotlin**_ example:
 * ```kotlin
 * val selection = SelectCommandGroup({
 *     when (case) {
 *         1 -> CommandA()
 *         2 -> CommandB()
 *         3 -> CommandC()
 *         else -> DefaultCommand()
 *     }
 * })
 *
 * // to run it, call
 * selection.register()
 *
 * // you can also just run it straight away without creating a variable for it
 * SelectCommandGroup({
 *     when (case) {
 *         1 -> CommandA()
 *         2 -> CommandB()
 *         3 -> CommandC()
 *         else -> DefaultCommand()
 *     }
 * }).register()
 * ```
 *
 * @param selectCommand A lambda function that returns the [Command] to be selected and executed
 * when the [SelectCommandGroup] is registered.
 * @param name The name of the command group.
 *
 * @see Command
 * @see InstantCommand
 *
 * @author Durly of ByteForce#19234
 * @version 1
 *
 */
class SelectCommandGroup @JvmOverloads constructor(
    /**
     * The lambda function that selects and returns a [Command] to be executed.
     */
    selectCommand: CommandProvider,
    name: String = "Unnamed Deadline Group"
) : InstantCommand(
    { selectCommand.getCommand().register() },
    name
)

/**
 * Creates a [SelectCommandGroup] with the specified command selection function and name.
 * [SelectCommandGroup] is a command that, when executed, selects and registers another command to
 * run. It is useful when you want to decide at runtime which command to execute based on certain
 * conditions.
 *
 * **_IMPORTANT_**: Read [CoreCommand] docs first before tackling command groups.
 *
 * When you register a [SelectCommandGroup] (_**ONLY IN AN OPMODE !!**_) by calling
 * `select(...).register()`, `select(...).start()` or just
 * `select(...)()`, it will:
 * - execute the provided function to select a command
 * - register and start the selected command
 *
 * You may use a [SelectCommandGroup] to dynamically choose which command to run based on
 * runtime conditions.
 *
 * Here's some example code of how to create and register a [SelectCommandGroup]:
 * _**Java**_ example:
 * ```java
 * SelectCommandGroup selection = new select(
 *     () -> {
 *         when (case) {
 *             1 -> return new CommandA();
 *             2 -> return new CommandB();
 *             3 -> return new CommandC();
 *             else -> return new DefaultCommand();
 *         }
 *     }
 * );
 *
 * // to run it, call
 * selection.register();
 *
 * // you can also just run it straight away without creating a variable for it
 * select(
 *     () -> {
 *     when (case) {
 *         1 -> return new CommandA();
 *         2 -> return new CommandB();
 *         3 -> return new CommandC();
 *         else -> return new DefaultCommand();
 *     }
 * }
 * ).register();
 * ```
 *
 * _**Kotlin**_ example:
 * ```kotlin
 * val selection = select({
 *     when (case) {
 *         1 -> CommandA()
 *         2 -> CommandB()
 *         3 -> CommandC()
 *         else -> DefaultCommand()
 *     }
 * })
 *
 * // to run it, call
 * selection.register()
 *
 * // you can also just run it straight away without creating a variable for it
 * select({
 *     when (case) {
 *         1 -> CommandA()
 *         2 -> CommandB()
 *         3 -> CommandC()
 *         else -> DefaultCommand()
 *     }
 * }).register()
 * ```
 *
 * @param selectCommand A lambda function that returns the [Command] to be selected and executed
 * when the [SelectCommandGroup] is registered.
 * @param name The name of the command group.
 *
 * @see Command
 * @see SelectCommandGroup
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
@JvmOverloads
fun select(
    selectCommand: CommandProvider,
    name: String = "Unnamed Deadline Group"
) = SelectCommandGroup(
    selectCommand,
    name
)
package com.andreidurlea.corecontrol.commandsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.RunnableAction

/**
 * [WaitUntilCommand] is an empty [Command] that waits until the specified stop condition is met.
 * You may use it to, well, wait.
 *
 * Some example usages:
 *
 * _**Java**_ example
 * ```java
 * sequentially(
 *     instant(() -> { doSomething(); }),
 *     waitUntil(() -> sensor.seesElement()); // waits until the sensor sees smth
 *     instant(() -> { doSomethingElse(); })
 * ).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * sequentially(
 *     InstantCommand({ doSomething() }),
 *     WaitUntilCommand { sensor.seesElement() }, // waits until the sensor sees smth
 *     InstantCommand({ doSomethingElse() })
 * ).register()
 * ```
 * @param stopCondition a lambda that returns true when the command should stop waiting.
 * @author Durly of ByteForce#19234
 * @version 1
 */
open class WaitUntilCommand(
    stopCondition: BooleanProvider,
    override var name: String = "Unnamed Wait-until Command"
) : CoreCommand() {
    final override var onStart = RunnableAction {}
    final override var onLoop = RunnableAction {}
    final override var onStop = RunnableAction {}

    final override var shouldStop = stopCondition
}

/**
 * Creates an empty [Command] that waits until the specified stop condition is met.
 * You may use it to, well, wait.
 *
 * Some example usages:
 *
 * _**Java**_ example
 * ```java
 * sequentially(
 *     instant(() -> { doSomething(); }),
 *     waitUntil(() -> sensor.seesElement()); // waits until the sensor sees smth
 *     instant(() -> { doSomethingElse(); })
 * ).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * sequentially(
 *     instant { doSomething() },
 *     waitUntil { sensor.seesElement() }, // waits until the sensor sees smth
 *     instant { doSomethingElse() }
 * ).register()
 * ```
 */
fun waitUntil(
    stopCondition: BooleanProvider,
    name: String = "Unnamed Wait-until Command"
): WaitUntilCommand {
    return WaitUntilCommand(stopCondition, name)
}
package com.andreidurlea.corecontrol.commandsFeature

/**
 * [WaitCommand] is an empty [TimedCommand] that waits for the specified duration. You may use it
 * to, well, wait.
 *
 * Some example usages:
 *
 * _**Java**_ example
 * ```java
 * SequentialCommandGroup(
 *     InstantCommand(() -> { doSomething(); }),
 *     WaitCommand(2.5); // waits for 2.5 seconds
 *     InstantCommand(() -> { doSomethingElse(); })
 * ).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * SequentialCommandGroup(
 *     InstantCommand({ doSomething() }),
 *     WaitCommand(2.5), // waits for 2.5 seconds
 *     InstantCommand({ doSomethingElse() })
 * ).register()
 * ```
 * @param durationSeconds the duration to wait, in seconds.
 * @author Durly of ByteForce#19234
 * @version 1
 */
class WaitCommand (
    durationSeconds: Double,
) : TimedCommand(durationSeconds, name = "Wait for ${durationSeconds}s") {
    constructor (
        durationMs: Long,
    ) : this(durationMs / 1000.0)
}

/**
 * Creates an empty [TimedCommand] that waits for the specified duration. You may use it to, well,
 * wait.
 *
 * Some example usages:
 *
 * _**Java**_ example
 * ```java
 * sequentially(
 *     instant(() -> { doSomething(); }),
 *     wait(2.5); // waits for 2.5 seconds
 *     instant(() -> { doSomethingElse(); })
 * ).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * sequentially(
 *     instant { doSomething() },
 *     wait(2.5), // waits for 2.5 seconds
 *     instant { doSomethingElse() }
 * ).register()
 * ```
 * @param durationSeconds the duration to wait, in seconds.
 * @author Durly of ByteForce#19234
 * @version 1
 */
fun wait(
    durationSeconds: Double,
): TimedCommand {
    return TimedCommand(durationSeconds, name = "Wait for ${durationSeconds}s")
}

/**
 * Creates an empty [TimedCommand] that waits for the specified duration. You may use it to, well,
 * wait.
 *
 * Some example usages:
 *
 * _**Java**_ example
 * ```java
 * sequentially(
 *     instant(() -> { doSomething(); }),
 *     wait(2500); // waits for 2500 milliseconds
 *     instant(() -> { doSomethingElse(); })
 * ).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * sequentially(
 *     instant { doSomething() },
 *     wait(2500), // waits for 2500 milliseconds
 *     instant { doSomethingElse() }
 * ).register()
 * ```
 * @param durationMs the duration to wait, in milliseconds.
 * @author Durly of ByteForce#19234
 * @version 1
 */
fun wait(
    durationMs: Long,
): TimedCommand {
    return TimedCommand(durationMs, name = "Wait for ${durationMs}ms")
}

/**
 * Creates an empty [TimedCommand] that waits for the specified duration. You may use it to, well,
 * wait.
 *
 * Some example usages:
 *
 * _**Java**_ example
 * ```java
 * sequentially(
 *     instant(() -> { doSomething(); }),
 *     sleep(2.5); // waits for 2.5 seconds
 *     instant(() -> { doSomethingElse(); })
 * ).register();
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * sequentially(
 *     instant { doSomething() },
 *     sleep(2.5), // waits for 2.5 seconds
 *     instant { doSomethingElse() }
 * ).register()
 * ```
 * @param durationSeconds the duration to wait, in seconds.
 * @author Durly of ByteForce#19234
 * @version 1
 */
fun sleep(
    durationSeconds: Double,
): TimedCommand {
    return TimedCommand(durationSeconds, name = "Wait for ${durationSeconds}s")
}

/**
 * Creates an empty [TimedCommand] that waits for the specified duration. You may use it to, well,
 * wait.
 *
 * Some example usages:
 *
 * _**Java**_ example
 * ```java
 * sequentially(
 *     instant(() -> { doSomething(); }),
 *     sleep(2500); // waits for 2500 milliseconds
 *     instant(() -> { doSomethingElse(); })
 * ).register();
 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * sequentially(
 *     instant { doSomething() },
 *     sleep(2500), // waits for 2500 milliseconds
 *     instant { doSomethingElse() }
 * ).register()
 * ```
 * @param durationMs the duration to wait, in milliseconds.
 * @author Durly of ByteForce#19234
 * @version 1
 */
fun sleep(
    durationMs: Long,
): TimedCommand {
    return TimedCommand(durationMs, name = "Wait for ${durationMs}ms")
}

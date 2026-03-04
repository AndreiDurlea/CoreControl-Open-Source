package com.andreidurlea.corecontrol.buttonsFeature

import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.Constants

/**
 * [Button] is a wrapper around a gamepad input that provides additional functionality such as
 * detecting single clicks, double clicks, and managing button states.
 *
 * You register a button inside of an OpMode and use its properties as such:
 *
 * _**Java**_ example
 * ```java
 * class MyOpMode extends CoreInternalOpMode {
 *     ...
 *     Button button1 = new Button( () -> gamepad1.cross );
 *     Button button2 = new Button( () -> gamepad1.circle );
 *     ...
 *     @Override
 *     public void onLoop() {
 *         if (button1.pressed) { // if it was just pressed
 *             shooter.shoot();
 *         }
 *         if (button2.held) { // if it's being held down
 *             rollers.spin();
 *         }
 *         else { // if it's not held down
 *             rollers.stop();
 *         }
 *     }
 *     ...
 * }
 * ```
 * _**Kotlin**_ example
 *
 * ```kotlin
 * class MyOpMode : CoreInternalOpMode() {
 *     ...
 *     val button1 = Button { gamepad1.cross }
 *     val button2 = Button { gamepad1.circle }
 *     ...
 *     override fun onLoop() {
 *         if (button1.pressed) { // if it was just pressed
 *             shooter.shoot()
 *         }
 *         if (button2.held) { // if it's being held down
 *             rollers.spin()
 *         }
 *         else { // if it's not held down
 *             rollers.stop()
 *         }
 *     }
 *     ...
 * }
 * ```
 *
 * If you do not wish to create a custom named variable for each button, you will find two Gamepad
 * objects in every OpMode, `gamepad1` and `gamepad2` from the default SDK. You can still use their
 * properties directly. However...
 *
 * ..here's a list of _**all**_ useful state properties found in a [Button]:
 * - [pressed]: returns true only once when the button is initially pressed
 * - [released]: returns true only once when the button is released
 * - [held]: returns true as long as the button is being held down
 * - [notHeld]: returns true as long as the button is NOT being held down
 * - [toggled]: returns true or false, toggling its state each time the button is [pressed] (press
 * to turn on, press again to turn off, like a light switch)
 * - [doublePressed]: returns true only once when the button is double-clicked ([pressed] twice
 * within the [desired interval][doubleClickIntervalMs])
 *
 * And here's a list of _**all**_ time-related properties found in a [Button]:
 * - [lastPressTimeMs]: returns the time in milliseconds since the button was last [pressed]
 * - [lastReleaseTimeMs]: returns the time in milliseconds since the button was last [released]
 * - [holdDurationMs]: returns the time in milliseconds that the button has been continuously
 * [held], or 0 if it's not currently held
 *
 * _**IMPORTANT**_: [Button] is designed for on/off buttons (digital buttons), like X, Y, Square,
 * Options etc., not for analog inputs like triggers or joysticks axis. For those, use
 * [AnalogButton].
 *
 * _**IMPORTANT**_: [Button] must be instantiated ONLY inside an OpMode.
 *
 * @param button a _**lambda function**_ (just a piece of executable code in a variable, read about
 * them in [Java](https://www.w3schools.com/java/java_lambda.asp)/
 * [Kotlin](https://kotlinlang.org/docs/lambdas.html) docs) that returns a Boolean value
 * representing the current state of the button (pressed or not pressed). See syntax above.
 * @param doubleClickIntervalMs the maximum time interval (in milliseconds) between two
 * [presses][pressed] for them to be considered a double-click. Default is 300 milliseconds.
 *
 * @see AnalogButton
 * @author Durly of ByteForce#19234
 * @version 1
 */
class Button @JvmOverloads constructor(
    /**
     * The lambda function that returns the current state of the button (pressed or not pressed).
     *
     * _**Java**_ example:
     * ```
     * Button button1 = new Button( () -> gamepad1.cross )
     * ```
     * _**Kotlin**_ example:
     * ```
     * val button1 = Button { gamepad1.cross }
     * ```
     */
    button: BooleanProvider,
    /** The maximum time interval (in milliseconds) between two
     * [presses][pressed] for them to be considered a double-click. Default is
     * 300ms.
     */
    doubleClickIntervalMs: Long = Constants.DEFAULT_DOUBLE_CLICK_INTERVAL_MS
) : CoreButton ({ button.getAsBoolean() }, doubleClickIntervalMs)
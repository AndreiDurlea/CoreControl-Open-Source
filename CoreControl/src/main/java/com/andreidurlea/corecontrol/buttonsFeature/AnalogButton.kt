package com.andreidurlea.corecontrol.buttonsFeature

import com.andreidurlea.corecontrol.miscellaneous.FloatProvider

/**
 * [AnalogButton] is a wrapper around an analog input (e.g., a trigger or joystick axis) that
 * provides button-like functionality. It treats the analog input as "pressed" when its value
 * exceeds a specified threshold (default is 0.2). It also supports double-click detection and other
 * [Button] features.
 *
 * You register an analog button inside of an OpMode and use its properties as such:
 *
 * _**Java**_ example
 * ```java
 * class MyOpMode extends CoreInternalOpMode {
 *     ...
 *     AnalogButton leftTrigger = new AnalogButton( () -> gamepad1.left_trigger );
 *     AnalogButton rightTrigger = new AnalogButton( () -> gamepad1.right_trigger, 0.5 ); // custom threshold of 0.5
 *     ...
 *     @Override
 *     public void onLoop() {
 *         if (leftTrigger.pressed) { // if it was just pressed
 *             shooter.shoot();
 *         }
 *         intake.setPower(rightTrigger.value);
 *         ...
 *     }
 *     ...
 * }
 * ```
 * _**Kotlin**_ example
 * ```kotlin
 * class MyOpMode : CoreInternalOpMode() {
 *     ...
 *     val leftTrigger = AnalogButton { gamepad1.left_trigger }
 *     val rightTrigger = AnalogButton({ gamepad1.right_trigger }, 0.5) // custom threshold of 0.5
 *     ...
 *     override fun onLoop() {
 *         if (leftTrigger.pressed) { // if it was just pressed
 *             shooter.shoot()
 *         }
 *         intake.power = rightTrigger.value
 *         ...
 *     }
 *     ...
 * }
 * ```
 *
 * If you do not wish to create a custom named variable for each analog button, you will find two
 * Gamepad objects in every OpMode, `gamepad1` and `gamepad2` from the default SDK. You can still
 * use their properties directly. However...
 *
 * ..here's a list of _**all**_ useful state properties found in an [AnalogButton]:
 * - [held]: True if the button is currently being held down.
 * - [value]: The current value of the analog input, ranging from 0.0 to 1.0.
 * - [pressed]: True if the button was just pressed (transitioned from not held to held).
 * - [released]: True if the button was just released (transitioned from held to not
 *  held).
 * - [toggled]: A boolean that flips its value each time the button is pressed.
 * - [doublePressed]: True if the button was double-pressed within the specified.
 *
 * And here's a list of _**all**_ time-related properties found in an [AnalogButton]:
 * - [holdDurationMs]: The duration the button has been held, in milliseconds.
 * - [doubleClickIntervalMs]: The maximum interval between two presses to be considered a
 * double-press, in milliseconds.
 * - [lastPressTimeMs]: The timestamp of the last press event, in milliseconds.
 * - [lastReleaseTimeMs]: The timestamp of the last release event, in milliseconds.
 *
 * _**IMPORTANT**_: [AnalogButton] is designed for analog buttons, like triggers or joystick axes,
 * not digital buttons (X, Y, Square, Circle, etc.). For digital buttons, use [Button].
 *
 * _**IMPORTANT**_: [AnalogButton] must be instantiated ONLY inside of an OpMode
 *
 * @param button A lambda that returns the current value of the analog input (0.0 to 1.0).
 * @param pressThreshold The threshold above which the button is considered "pressed". Default is
 * 0.2.
 * @param doubleClickIntervalMs The maximum interval between two presses to be considered a
 * double-press, in milliseconds. Default is 300 ms.
 *
 * @see Button
 * @author Durly of ByteForce#19234
 * @version 1
 */
class AnalogButton @JvmOverloads constructor(
    val analogButton: FloatProvider,
    pressThreshold: Double = 0.2,
    doubleClickIntervalMs: Long = 250L
) : CoreButton( { analogButton.getAsFloat() > pressThreshold }, doubleClickIntervalMs) {

    // ---------------------------------------------------------------------------------------------
    // Properties
    // ---------------------------------------------------------------------------------------------

    /**
     * The current value of the button's analog input, ranging from 0.0 to 1.0.
     */
    val value: Double
        get() = analogButton.getAsFloat().toDouble()

    /**
     * Gets the current value of the analog button. Ranging from 0.0 to 1.0.
     */
    fun getRawValue(): Double = value

    /**
     * The current value of the button's analog input, rounded to two decimal places.
     */
    val twoDigitValue: Double
        get() = (analogButton.getAsFloat().toDouble() * 100.0).toInt().toDouble() / 100.0

    /**
     * Gets the current value of the analog button, rounded to two decimal places. Ranging from
     * 0.0 to 1.0.
     */
    fun getTwoDigitsOfValue(): Double = twoDigitValue
}
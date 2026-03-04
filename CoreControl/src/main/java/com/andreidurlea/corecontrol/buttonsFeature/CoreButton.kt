package com.andreidurlea.corecontrol.buttonsFeature

import com.andreidurlea.corecontrol.modulesFeature.AllButtons
import com.andreidurlea.corecontrol.modulesFeature.CommandScheduler

/**
 * [CoreButton] is a class that represents a button with various states and behaviors. It can be
 * used to track whether the button is currently [held], [pressed], [released], [toggled], or
 * [double-pressed][doublePressed]. It also keeps track of the duration the button has been held.
 *
 * The button state is updated through the [update] method, which should be called periodically (e.g., in a main loop).
 * The button is registered with the [AllButtons] upon creation.
 *
 * @see Button
 * @see AnalogButton
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
sealed class CoreButton(
    val button: () -> Boolean,
    val doubleClickIntervalMs: Long
) : () -> Boolean {

    // ---------------------------------------------------------------------------------------------
    // Initialization Block
    // ---------------------------------------------------------------------------------------------

    init {
        register()
    }



    // ---------------------------------------------------------------------------------------------
    // Timestamp Properties
    // ---------------------------------------------------------------------------------------------

    /**
     * The timestamp of the last time the button was pressed, in milliseconds.
     */
    var lastPressTimeMs = 0.0
        private set

    /**
     * The timestamp of the last time the button was released, in milliseconds.
     */
    var lastReleaseTimeMs = 0.0
        private set

    /**
     * The duration the button has been held, in milliseconds. When the button is not held at all,
     * this value is 0.
     */
    var holdDurationMs = 0.0
        private set



    // ---------------------------------------------------------------------------------------------
    // State Properties
    // ---------------------------------------------------------------------------------------------

    private var previouslyHeld = false

    /**
     * Indicates whether the button is currently being [held] down.
     */
    var held = false
        private set

    /** Returns whether the button is currently being held down.
     * @see held
     */
    fun isHeld(): Boolean = held

    /** Indicates whether the button is currently not being [held] down.
     * @see held
     */
    var notHeld = false
        get() = !held
        private set

    /** Returns whether the button is currently not being held down.
     * @see held
     */
    fun isNotHeld(): Boolean = !held

    /**
     * Indicates whether the button was just [pressed] (transitioned from [not held][notHeld] to
     * [held]).
     * @see held
     */
    val pressed
        get() = held && !previouslyHeld

    /** Returns whether the button was just [pressed] (transitioned from [not held][notHeld] to
     * [held]).
     * @see held
     */
    fun wasPressed(): Boolean = pressed

    /**
     * Indicates whether the button was just [released] (transitioned from [held] to
     * [not held][notHeld]).
     * @see held
     */
    val released
        get() = !held && previouslyHeld

    /** Returns whether the button was just [released] (transitioned from [held] to
     * [not held][notHeld]).
     * @see held
     */
    fun wasReleased(): Boolean = released

    /** Indicates whether the button is in a toggled state. Each time the button is [pressed],
     * the [toggled] state flips (from `true` to `false`, or from `false` to `true`). Kind of like
     * an on/off switch.
     *
     * @see pressed
     */
    var toggled = false
        get() {
            if (pressed) {
                field = !field
            }
            return field
        }
        private set

    /**
     * Returns whether the button is in a toggled state. Each time the button is [pressed],
     * the [toggled] state flips (from `true` to `false`, or
     * from `false` to `true`). Kind of like an on/off switch.
     */
    fun isToggled(): Boolean = toggled

    /**
     * Indicates whether the button was double-pressed. A double-press is defined as two
     * [presses][pressed] occurring within the [doubleClickIntervalMs] (which by default is 300
     * milliseconds). Kind of like a double-click with a mouse.
     */
    val doublePressed
        get() = pressed &&
                (CommandScheduler.nowMs - lastReleaseTimeMs <= doubleClickIntervalMs)

    /** Returns whether the button was double-pressed. A double-press is defined as two
     * [presses][pressed] occurring within the [doubleClickIntervalMs] (which by default is 300
     * milliseconds). Kind of like a double-click with a mouse.
     */
    fun wasDoublePressed(): Boolean = doublePressed

    internal open fun update() {
        previouslyHeld = held
        held = button()
        if (pressed) {
            lastPressTimeMs = CommandScheduler.nowMs
        }
        if (released) {
            lastReleaseTimeMs = CommandScheduler.nowMs
        }

        holdDurationMs = if (held) {
            CommandScheduler.nowMs - lastPressTimeMs
        } else {
            0.0
        }
    }

    private fun register() {
        AllButtons += this
    }

    final override fun invoke() = held
}
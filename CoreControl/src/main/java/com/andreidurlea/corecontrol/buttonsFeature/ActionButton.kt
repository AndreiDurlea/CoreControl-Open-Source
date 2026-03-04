package com.andreidurlea.corecontrol.buttonsFeature

import com.andreidurlea.corecontrol.commandsFeature.CoreCommand
import com.andreidurlea.corecontrol.miscellaneous.BooleanProvider
import com.andreidurlea.corecontrol.miscellaneous.Constants

enum class ButtonState {
    WHEN_PRESSED,
    WHEN_RELEASED,
    WHEN_DOUBLE_PRESSED
}

class ActionButton @JvmOverloads constructor(
    button: BooleanProvider,
    val commandToRun: CoreCommand,
    val whenToTrigger: ButtonState = ButtonState.WHEN_PRESSED,

    doubleClickIntervalMs: Long = Constants.DEFAULT_DOUBLE_CLICK_INTERVAL_MS
) : CoreButton({ button.getAsBoolean() }, doubleClickIntervalMs) {

    fun checkStateAndRegisterCommand() {
        when (whenToTrigger) {
            ButtonState.WHEN_PRESSED -> { if (pressed) { commandToRun.register() } }
            ButtonState.WHEN_RELEASED -> { if (released) { commandToRun.register() } }
            ButtonState.WHEN_DOUBLE_PRESSED -> { if (doublePressed) { commandToRun.register() } }
        }
    }
}
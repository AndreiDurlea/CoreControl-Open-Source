package com.andreidurlea.corecontrol.modulesFeature

import com.andreidurlea.corecontrol.buttonsFeature.ActionButton
import com.andreidurlea.corecontrol.buttonsFeature.CoreButton
import java.util.function.IntFunction

internal object AllButtons : InternalModule(), MutableList<CoreButton> by mutableListOf() {

    // ---------------------------------------------------------------------------------------------
    // Lifecycle Methods
    // ---------------------------------------------------------------------------------------------

    override fun preLoop() {
        for (button in this) {
            button.update()

            if(button is ActionButton) {
                button.checkStateAndRegisterCommand()
            }
        }
    }

    override fun onStop() {
        this.clear()
    }



    // ---------------------------------------------------------------------------------------------
    // Workaround for JVM bug: https://youtrack.jetbrains.com/issue/KT-55947
    // ---------------------------------------------------------------------------------------------

    override fun <T : Any?> toArray(generator : IntFunction<Array<out T?>?>) : Array<out T?> {
        return super.toArray(generator)
    }
}

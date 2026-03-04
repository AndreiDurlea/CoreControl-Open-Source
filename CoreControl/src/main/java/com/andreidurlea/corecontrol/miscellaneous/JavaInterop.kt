package com.andreidurlea.corecontrol.miscellaneous

import com.andreidurlea.corecontrol.commandsFeature.Command
import com.andreidurlea.corecontrol.commandsFeature.CoreCommand

fun interface RunnableAction {
    fun run()
}

fun interface FloatProvider {
    fun getAsFloat(): Float
}

fun interface BooleanProvider {
    fun getAsBoolean(): Boolean
}

fun interface CommandProvider {
    fun getCommand(): CoreCommand
}
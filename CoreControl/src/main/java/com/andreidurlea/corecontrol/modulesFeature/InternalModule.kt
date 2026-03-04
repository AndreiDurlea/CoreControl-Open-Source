package com.andreidurlea.corecontrol.modulesFeature

import kotlin.collections.forEach

sealed class InternalModule @JvmOverloads constructor(
    vararg submodules: InternalModule,
) : CoreModule() {

    // ---------------------------------------------------------------------------------------------
    // Initialization Block & Overrides
    // ---------------------------------------------------------------------------------------------

    override val submodules = mutableListOf<CoreModule>(*submodules)

    open fun beforeInit() {}

    internal fun internalBeforeInit() {
        submodules.forEach { if (it is InternalModule) { it.internalBeforeInit() } }
        beforeInit()
    }
}
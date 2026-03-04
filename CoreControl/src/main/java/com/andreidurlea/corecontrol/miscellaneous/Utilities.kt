package com.andreidurlea.corecontrol.miscellaneous

@JvmOverloads
fun lowPassFilter(input: Double, lastOutput: Double, alpha: Double = 0.5): Double {
    alpha.coerceIn(0.0, 1.0)
    return (input * (1.0 - alpha)) + (lastOutput * alpha)
}

class LowPassFilter @JvmOverloads constructor(
    var alpha: Double = 0.5,
) {
    init {
        alpha = alpha.coerceIn(0.0, 1.0)
    }

    var previousValue = 0.0
        private set
    var currentValue = 0.0
        private set

    val delta: Double
        get() = currentValue - previousValue

    fun filterValue(input: Double): Double {
        currentValue = lowPassFilter(input, previousValue, alpha)
        previousValue = currentValue

        return currentValue
    }

    fun setGain(alpha: Double) {
        this.alpha = alpha.coerceIn(0.0, 1.0)
    }
}

@JvmOverloads
fun globalSleep(durationMs: Long, reason: String = "No reason provided") {

    telemetryEverywhere.addLine("SLEEPING for $durationMs ms: $reason")
    telemetryEverywhere.update()

    try {
        Thread.sleep(durationMs)
    } catch (e: InterruptedException) {
        println("Sleep interrupted during: $reason")
        throw e
    }
}
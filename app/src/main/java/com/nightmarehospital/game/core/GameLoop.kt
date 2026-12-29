package com.nightmarehospital.game.core

class GameLoop {
    private var lastFrameNs: Long = 0L
    var deltaTime: Float = 0.016f
        private set

    fun reset() {
        lastFrameNs = System.nanoTime()
        deltaTime = 0.016f
    }

    fun tick(): Float {
        val now = System.nanoTime()
        if (lastFrameNs == 0L) {
            lastFrameNs = now
            deltaTime = 0.016f
            return deltaTime
        }
        val dt = (now - lastFrameNs) / 1_000_000_000f
        lastFrameNs = now
        // Clamp to prevent huge jumps after pause or GC
        deltaTime = dt.coerceIn(0.001f, 0.05f)
        return deltaTime
    }
}

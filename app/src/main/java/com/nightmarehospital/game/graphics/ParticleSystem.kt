package com.nightmarehospital.game.graphics

import android.opengl.GLES30
import com.nightmarehospital.game.math.Vec3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sin
import kotlin.random.Random

class ParticleSystem(private val maxParticles: Int = 140) {
    private val positions = FloatArray(maxParticles * 3)
    private val phases = FloatArray(maxParticles)
    private val buffer = ByteBuffer.allocateDirect(maxParticles * 3 * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer()
    private val rng = Random(1337)
    private var time = 0f

    init {
        for (i in 0 until maxParticles) {
            positions[i * 3] = (rng.nextFloat() - 0.5f) * 14f
            positions[i * 3 + 1] = rng.nextFloat() * 3.1f + 0.2f
            positions[i * 3 + 2] = (rng.nextFloat() - 0.5f) * 14f
            phases[i] = rng.nextFloat() * 6.28f
        }
    }

    fun update(dt: Float, center: Vec3, activeCount: Int) {
        time += dt
        val count = activeCount.coerceIn(0, maxParticles)
        for (i in 0 until count) {
            val base = i * 3
            positions[base] += sin(time * 0.45f + phases[i]) * dt * 0.14f
            positions[base + 1] += dt * 0.06f * sin(time * 0.7f + phases[i])
            positions[base + 2] += sin(time * 0.35f + phases[i] * 1.4f) * dt * 0.14f
            // Keep particles centered around the player
            if (positions[base] - center.x > 7.5f) positions[base] -= 15f
            if (positions[base] - center.x < -7.5f) positions[base] += 15f
            if (positions[base + 2] - center.z > 7.5f) positions[base + 2] -= 15f
            if (positions[base + 2] - center.z < -7.5f) positions[base + 2] += 15f
            if (positions[base + 1] > 3.2f) positions[base + 1] = 0.25f
            if (positions[base + 1] < 0.2f) positions[base + 1] = 3.0f
        }
        buffer.position(0)
        buffer.put(positions, 0, count * 3)
        buffer.position(0)
    }

    fun draw(shader: ShaderProgram, view: FloatArray, proj: FloatArray, activeCount: Int) {
        val count = activeCount.coerceIn(0, maxParticles)
        if (count <= 0) return
        shader.use()
        shader.setMat4("uView", view)
        shader.setMat4("uProjection", proj)
        shader.setFloat("uPointSize", 26f)
        shader.setVec4("uColor", 0.78f, 0.80f, 0.74f, 0.28f)

        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glDepthMask(false)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, buffer)
        GLES30.glDrawArrays(GLES30.GL_POINTS, 0, count)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDepthMask(true)
        GLES30.glDisable(GLES30.GL_BLEND)
    }
}

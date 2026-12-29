package com.nightmarehospital.game.player

import com.nightmarehospital.game.core.GameState
import com.nightmarehospital.game.math.Collision
import com.nightmarehospital.game.math.Vec3
import com.nightmarehospital.game.world.HospitalMap
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class PlayerController(
    val camera: CameraController,
    private val map: HospitalMap
) {
    val position = Vec3(0f, 0f, 2.0f)
    val radius = 0.36f
    private var stepAccum = 0f

    fun update(
        dt: Float,
        moveX: Float, // -1 left .. 1 right
        moveY: Float, // -1 back .. 1 forward
        wantsRun: Boolean,
        state: GameState,
        onFootstep: () -> Unit
    ) {
        if (state.isHiding) {
            state.isRunning = false
            camera.update(position, true, true, 0f, false, dt)
            state.playerPos.copyFrom(position)
            state.playerYaw = camera.yawDeg
            state.playerPitch = camera.pitchDeg
            return
        }

        val inputMag = sqrt(moveX * moveX + moveY * moveY).coerceAtMost(1f)
        val canRun = wantsRun && !state.isCrouching && state.stamina > 6f && inputMag > 0.2f
        state.isRunning = canRun

        if (canRun) {
            state.stamina = (state.stamina - 22f * dt).coerceAtLeast(0f)
        } else {
            state.stamina = (state.stamina + 14f * dt).coerceAtMost(100f)
        }

        val speed = when {
            state.isCrouching -> 1.75f
            canRun -> 4.75f
            else -> 2.95f
        }

        if (inputMag > 0.05f) {
            val yawRad = Math.toRadians(camera.yawDeg.toDouble()).toFloat()
            val fwdX = sin(yawRad)
            val fwdZ = cos(yawRad)
            val rgtX = -cos(yawRad)
            val rgtZ = sin(yawRad)

            var dx = fwdX * moveY + rgtX * moveX
            var dz = fwdZ * moveY + rgtZ * moveX
            val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.001f)
            dx = (dx / len) * inputMag * speed * dt
            dz = (dz / len) * inputMag * speed * dt

            position.x += dx
            position.z += dz
            Collision.resolveCircleVsAABBs(position, radius, map.getAllColliders())

            stepAccum += inputMag * speed * dt
            val stepDist = if (canRun) 1.55f else if (state.isCrouching) 2.2f else 1.85f
            if (stepAccum >= stepDist) {
                stepAccum = 0f
                onFootstep()
                if (canRun) state.emitNoise(position, 1.0f)
                else if (!state.isCrouching) state.emitNoise(position, 0.45f)
            }
        }

        // Flashlight battery drain
        if (state.flashlightOn) {
            state.flashlightBattery = (state.flashlightBattery - state.difficulty.batteryDrainRate * dt).coerceAtLeast(0f)
            if (state.flashlightBattery <= 0.1f) {
                state.flashlightOn = false
                state.showToast("Flashlight battery died! Find a battery.")
            }
        }

        state.currentRoomName = map.getRoomNameAt(position.x, position.z)
        camera.update(position, state.isCrouching, false, inputMag, canRun, dt)
        state.playerPos.copyFrom(position)
        state.playerYaw = camera.yawDeg
        state.playerPitch = camera.pitchDeg
    }
}

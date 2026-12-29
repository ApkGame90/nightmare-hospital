package com.nightmarehospital.game.player

import com.nightmarehospital.game.math.Mat4
import com.nightmarehospital.game.math.Vec3
import kotlin.math.cos
import kotlin.math.sin

class CameraController {
    var yawDeg: Float = 180f // Face north into the hospital reception corridor
    var pitchDeg: Float = 0f
    var eyeHeight: Float = 1.65f
    var bobTimer: Float = 0f
    var bobAmount: Float = 0f

    val eyePos = Vec3()
    val forward = Vec3()
    val right = Vec3()
    val viewMatrix = FloatArray(16)
    val projMatrix = FloatArray(16)

    fun setAspect(width: Int, height: Int) {
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Mat4.perspective(projMatrix, 68f, aspect, 0.1f, 75f)
    }

    fun rotate(deltaYaw: Float, deltaPitch: Float) {
        yawDeg += deltaYaw
        pitchDeg = (pitchDeg + deltaPitch).coerceIn(-72f, 72f)
    }

    fun update(playerPos: Vec3, isCrouching: Boolean, isHiding: Boolean, moveMag: Float, isRunning: Boolean, dt: Float) {
        val targetHeight = when {
            isHiding -> 0.55f
            isCrouching -> 1.05f
            else -> 1.65f
        }
        eyeHeight += (targetHeight - eyeHeight) * (dt * 8f).coerceAtMost(1f)

        val bobSpeed = if (isRunning) 11f else if (isCrouching) 5.5f else 7.8f
        if (moveMag > 0.1f && !isHiding) {
            bobTimer += dt * bobSpeed
            bobAmount = (if (isRunning) 0.065f else 0.032f) * moveMag
        } else {
            bobAmount *= (1f - (dt * 6f).coerceAtMost(1f))
        }

        val yawRad = Math.toRadians(yawDeg.toDouble()).toFloat()
        val pitchRad = Math.toRadians(pitchDeg.toDouble()).toFloat()
        forward.set(
            sin(yawRad) * cos(pitchRad),
            sin(pitchRad),
            cos(yawRad) * cos(pitchRad)
        )
        // Right vector on XZ plane
        right.set(cos(yawRad), 0f, -sin(yawRad))

        eyePos.set(
            playerPos.x,
            playerPos.y + eyeHeight + sin(bobTimer) * bobAmount,
            playerPos.z
        )
        val target = Vec3(
            eyePos.x + forward.x,
            eyePos.y + forward.y,
            eyePos.z + forward.z
        )
        Mat4.lookAt(viewMatrix, eyePos, target)
    }
}

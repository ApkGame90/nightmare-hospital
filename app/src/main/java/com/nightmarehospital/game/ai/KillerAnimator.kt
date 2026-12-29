package com.nightmarehospital.game.ai

import com.nightmarehospital.game.core.KillerState
import kotlin.math.sin

class KillerAnimator {
    var phase: Float = 0f
        private set

    var leftLegAngle: Float = 0f
        private set
    var rightLegAngle: Float = 0f
        private set
    var leftArmAngle: Float = 0f
        private set
    var rightArmAngle: Float = 0f
        private set
    var headYawOffset: Float = 0f
        private set
    var torsoBob: Float = 0f
        private set
    var weaponSwing: Float = 0f
        private set

    fun update(dt: Float, state: KillerState) {
        val speed = when (state) {
            KillerState.CHASE -> 11.5f
            KillerState.ATTACK -> 16.0f
            KillerState.INVESTIGATE -> 7.0f
            KillerState.SEARCH -> 3.0f
            else -> 5.6f
        }
        phase += dt * speed

        when (state) {
            KillerState.CHASE -> {
                leftLegAngle = sin(phase) * 38f
                rightLegAngle = -sin(phase) * 38f
                leftArmAngle = -sin(phase) * 34f
                rightArmAngle = 35f + sin(phase) * 28f
                headYawOffset = sin(phase * 0.5f) * 6f
                torsoBob = kotlin.math.abs(sin(phase)) * 0.08f
                weaponSwing = 28f + sin(phase) * 18f
            }
            KillerState.ATTACK -> {
                leftLegAngle = 14f
                rightLegAngle = -14f
                leftArmAngle = -18f
                rightArmAngle = 115f - kotlin.math.abs(sin(phase)) * 85f
                headYawOffset = 0f
                torsoBob = 0.04f
                weaponSwing = 85f - kotlin.math.abs(sin(phase)) * 95f
            }
            KillerState.SEARCH -> {
                leftLegAngle *= 0.85f
                rightLegAngle *= 0.85f
                leftArmAngle = 10f
                rightArmAngle = 18f
                headYawOffset = sin(phase * 0.85f) * 36f
                torsoBob = sin(phase * 0.7f) * 0.02f
                weaponSwing = 12f
            }
            else -> {
                leftLegAngle = sin(phase) * 22f
                rightLegAngle = -sin(phase) * 22f
                leftArmAngle = -sin(phase) * 16f
                rightArmAngle = sin(phase) * 14f + 8f
                headYawOffset = sin(phase * 0.35f) * 10f
                torsoBob = kotlin.math.abs(sin(phase)) * 0.04f
                weaponSwing = 8f + sin(phase) * 5f
            }
        }
    }
}

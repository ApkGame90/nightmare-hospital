package com.nightmarehospital.game.world

import com.nightmarehospital.game.core.ItemType
import com.nightmarehospital.game.math.AABB
import com.nightmarehospital.game.math.Vec3

class DoorEntity(
    val id: String,
    val label: String,
    val pos: Vec3,
    val yawDeg: Float,
    var isLocked: Boolean = false,
    val requiredItem: ItemType? = null,
    val requiresPower: Boolean = false,
    var isOpen: Boolean = false
) {
    var openAmount: Float = if (isOpen) 1f else 0f // 0..1 smooth swing animation

    fun update(dt: Float) {
        val target = if (isOpen) 1f else 0f
        openAmount += (target - openAmount) * (dt * 5.5f).coerceAtMost(1f)
    }

    fun getCurrentAngleDeg(): Float = yawDeg + openAmount * 88f

    fun getCollider(): AABB? {
        if (openAmount > 0.65f) return null
        val hw = if (yawDeg == 0f || yawDeg == 180f) 0.65f else 0.14f
        val hd = if (yawDeg == 0f || yawDeg == 180f) 0.14f else 0.65f
        return AABB(pos.x - hw, pos.z - hd, pos.x + hw, pos.z + hd, 0f, 2.4f)
    }
}

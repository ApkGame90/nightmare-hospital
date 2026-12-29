package com.nightmarehospital.game.math

import kotlin.math.max
import kotlin.math.min

data class AABB(
    val minX: Float,
    val minZ: Float,
    val maxX: Float,
    val maxZ: Float,
    val minY: Float = 0f,
    val maxY: Float = 3.2f
) {
    fun intersectsCircleXZ(cx: Float, cz: Float, radius: Float): Boolean {
        val closestX = max(minX, min(cx, maxX))
        val closestZ = max(minZ, min(cz, maxZ))
        val dx = cx - closestX
        val dz = cz - closestZ
        return dx * dx + dz * dz < radius * radius
    }

    fun containsXZ(x: Float, z: Float): Boolean {
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ
    }
}

object Collision {
    fun resolveCircleVsAABBs(
        pos: Vec3,
        radius: Float,
        boxes: List<AABB>
    ) {
        for (i in boxes.indices) {
            val b = boxes[i]
            val closestX = max(b.minX, min(pos.x, b.maxX))
            val closestZ = max(b.minZ, min(pos.z, b.maxZ))
            val dx = pos.x - closestX
            val dz = pos.z - closestZ
            val distSq = dx * dx + dz * dz
            if (distSq < radius * radius) {
                if (distSq > 1e-6f) {
                    val dist = kotlin.math.sqrt(distSq)
                    val push = radius - dist
                    pos.x += (dx / dist) * push
                    pos.z += (dz / dist) * push
                } else {
                    // Inside box center fallback: push to nearest edge
                    val dl = pos.x - b.minX
                    val dr = b.maxX - pos.x
                    val db = pos.z - b.minZ
                    val dt = b.maxZ - pos.z
                    val m = minOf(dl, dr, db, dt)
                    when (m) {
                        dl -> pos.x = b.minX - radius
                        dr -> pos.x = b.maxX + radius
                        db -> pos.z = b.minZ - radius
                        else -> pos.z = b.maxZ + radius
                    }
                }
            }
        }
    }

    fun hasLineOfSightXZ(
        fromX: Float, fromZ: Float,
        toX: Float, toZ: Float,
        boxes: List<AABB>,
        step: Float = 0.4f
    ): Boolean {
        val dx = toX - fromX
        val dz = toZ - fromZ
        val dist = kotlin.math.sqrt(dx * dx + dz * dz)
        if (dist < 0.05f) return true
        val steps = (dist / step).toInt().coerceAtLeast(1)
        for (s in 1 until steps) {
            val t = s.toFloat() / steps.toFloat()
            val px = fromX + dx * t
            val pz = fromZ + dz * t
            for (b in boxes) {
                if (b.maxY > 1.4f && b.containsXZ(px, pz)) return false
            }
        }
        return true
    }
}

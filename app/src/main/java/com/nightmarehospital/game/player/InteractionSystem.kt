package com.nightmarehospital.game.player

import com.nightmarehospital.game.core.GameState
import com.nightmarehospital.game.math.Vec3
import com.nightmarehospital.game.world.*

sealed class InteractionTarget(val prompt: String, val distance: Float) {
    class Pickup(val entity: PickupEntity, dist: Float) :
        InteractionTarget("Pick up ${entity.itemType.displayName}", dist)

    class Door(val entity: DoorEntity, dist: Float) :
        InteractionTarget(
            when {
                entity.isLocked -> "Unlock ${entity.label}"
                entity.isOpen -> "Close ${entity.label}"
                else -> "Open ${entity.label}"
            },
            dist
        )

    class Hide(val spot: HidingSpot, dist: Float) :
        InteractionTarget(spot.label, dist)

    class Objective(val entity: InteractableEntity, dist: Float) :
        InteractionTarget("Use ${entity.label}", dist)

    class ExitHiding(val spot: HidingSpot) :
        InteractionTarget("Leave hiding spot", 0f)
}

class InteractionSystem(private val map: HospitalMap) {

    fun findNearest(playerPos: Vec3, state: GameState): InteractionTarget? {
        if (state.isHiding) {
            val spot = map.hidingSpots.find { it.id == state.currentHidingId }
            return spot?.let { InteractionTarget.ExitHiding(it) }
        }

        var best: InteractionTarget? = null
        var bestDist = 2.6f

        for (p in map.pickups) {
            if (p.isCollected) continue
            val d = playerPos.distanceXZ(p.pos)
            if (d < bestDist) {
                bestDist = d
                best = InteractionTarget.Pickup(p, d)
            }
        }

        for (dEntity in map.doors) {
            val d = playerPos.distanceXZ(dEntity.pos)
            if (d < bestDist.coerceAtMost(2.5f)) {
                bestDist = d
                best = InteractionTarget.Door(dEntity, d)
            }
        }

        for (spot in map.hidingSpots) {
            val d = playerPos.distanceXZ(spot.exitPos)
            if (d < bestDist.coerceAtMost(2.2f)) {
                bestDist = d
                best = InteractionTarget.Hide(spot, d)
            }
        }

        for (obj in map.interactables) {
            val d = playerPos.distanceXZ(obj.pos)
            if (d < obj.radius && d < bestDist + 0.8f) {
                bestDist = d
                best = InteractionTarget.Objective(obj, d)
            }
        }

        return best
    }
}

package com.nightmarehospital.game.world

import com.nightmarehospital.game.math.AABB
import com.nightmarehospital.game.math.Vec3

class HospitalMap(
    val rooms: List<RoomZone>,
    val walls: List<WallBox>,
    val props: List<PropInstance>,
    val decals: List<BloodDecal>,
    val lights: List<PointLightData>,
    val doors: List<DoorEntity>,
    val hidingSpots: List<HidingSpot>,
    val pickups: List<PickupEntity>,
    val interactables: List<InteractableEntity>,
    val patrolWaypoints: List<Vec3>
) {
    private val staticColliders: List<AABB> = buildStaticColliders()

    private fun buildStaticColliders(): List<AABB> {
        val list = ArrayList<AABB>()
        for (w in walls) {
            if (!w.blocksPlayer) continue
            list.add(
                AABB(
                    w.cx - w.sx * 0.5f,
                    w.cz - w.sz * 0.5f,
                    w.cx + w.sx * 0.5f,
                    w.cz + w.sz * 0.5f,
                    w.cy - w.sy * 0.5f,
                    w.cy + w.sy * 0.5f
                )
            )
        }
        for (p in props) {
            if (p.solidRadiusX > 0.01f && p.solidRadiusZ > 0.01f) {
                list.add(
                    AABB(
                        p.pos.x - p.solidRadiusX,
                        p.pos.z - p.solidRadiusZ,
                        p.pos.x + p.solidRadiusX,
                        p.pos.z + p.solidRadiusZ,
                        0f,
                        1.8f
                    )
                )
            }
        }
        return list
    }

    fun getAllColliders(): List<AABB> {
        val result = ArrayList<AABB>(staticColliders.size + doors.size)
        result.addAll(staticColliders)
        for (d in doors) {
            d.getCollider()?.let { result.add(it) }
        }
        return result
    }

    fun getStaticColliders(): List<AABB> = staticColliders

    fun getRoomNameAt(x: Float, z: Float): String {
        for (r in rooms) {
            if (r.contains(x, z)) return r.name
        }
        return "HOSPITAL CORRIDOR"
    }
}

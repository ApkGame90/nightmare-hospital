package com.nightmarehospital.game.world

import com.nightmarehospital.game.core.ItemType
import com.nightmarehospital.game.math.Vec3

data class RoomZone(
    val name: String,
    val minX: Float,
    val minZ: Float,
    val maxX: Float,
    val maxZ: Float,
    val floorTexture: String,
    val wallTexture: String,
    val hasCeiling: Boolean = true,
    val uvScale: Float = 2.0f
) {
    fun contains(x: Float, z: Float): Boolean = x in minX..maxX && z in minZ..maxZ
}

data class WallBox(
    val cx: Float,
    val cy: Float,
    val cz: Float,
    val sx: Float,
    val sy: Float,
    val sz: Float,
    val texture: String,
    val normalTexture: String = "",
    val uvScaleX: Float = 1f,
    val uvScaleY: Float = 1f,
    val blocksPlayer: Boolean = true
)

data class PropInstance(
    val modelFile: String,
    val pos: Vec3,
    val rotYDeg: Float = 0f,
    val scale: Float = 1f,
    val solidRadiusX: Float = 0f,
    val solidRadiusZ: Float = 0f
)

data class BloodDecal(
    val pos: Vec3,
    val size: Float,
    val rotYDeg: Float
)

data class PointLightData(
    val pos: Vec3,
    val colorR: Float,
    val colorG: Float,
    val colorB: Float,
    val radius: Float,
    val flickers: Boolean = false,
    val requiresPower: Boolean = false
)

class PickupEntity(
    val id: String,
    val itemType: ItemType,
    var pos: Vec3,
    var isCollected: Boolean = false
)

enum class InteractableType {
    GENERATOR_PANEL,
    SECURITY_TERMINAL,
    AMBULANCE_ESCAPE,
    MAIN_ENTRANCE_EXIT,
    ROOFTOP_BEACON
}

data class InteractableEntity(
    val id: String,
    val type: InteractableType,
    val label: String,
    val pos: Vec3,
    val radius: Float = 2.1f
)

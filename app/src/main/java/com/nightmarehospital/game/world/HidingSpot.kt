package com.nightmarehospital.game.world

import com.nightmarehospital.game.math.Vec3

enum class HidingType {
    UNDER_BED,
    WARDROBE
}

class HidingSpot(
    val id: String,
    val type: HidingType,
    val hidePos: Vec3,
    val exitPos: Vec3,
    val lookYawDeg: Float
) {
    val label: String
        get() = if (type == HidingType.UNDER_BED) "Hide under bed" else "Hide inside wardrobe"
}

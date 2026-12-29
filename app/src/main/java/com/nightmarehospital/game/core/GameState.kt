package com.nightmarehospital.game.core

import com.nightmarehospital.game.math.Vec3

class GameState {
    var phase: GamePhase = GamePhase.PLAYING
    var difficulty: Difficulty = Difficulty.NORMAL
    var activeEnding: EndingType? = null

    // Puzzle / progression flags
    var powerRestored: Boolean = false
    var securityLockDisabled: Boolean = false
    var ambulanceRepaired: Boolean = false
    var rooftopUnlocked: Boolean = false
    var beaconActivated: Boolean = false
    var generatorPanelOpened: Boolean = false
    var documentsCollected: Int = 0
    var elapsedSeconds: Float = 0f

    // Player runtime snapshot
    var playerPos: Vec3 = Vec3(0f, 0f, 0f)
    var playerYaw: Float = 0f
    var playerPitch: Float = 0f
    var flashlightBattery: Float = 100f
    var flashlightOn: Boolean = true
    var stamina: Float = 100f
    var isCrouching: Boolean = false
    var isRunning: Boolean = false
    var isHiding: Boolean = false
    var currentHidingId: String? = null
    var currentRoomName: String = "RECEPTION"
    var dangerLevel: Float = 0f // 0..1 proximity & chase indicator

    // Killer noise event
    var lastNoisePos: Vec3? = null
    var lastNoiseStrength: Float = 0f
    var lastNoiseTimer: Float = 0f

    // UI transient message
    var toastMessage: String = ""
    var toastTimer: Float = 0f

    fun showToast(msg: String, duration: Float = 2.6f) {
        toastMessage = msg
        toastTimer = duration
    }

    fun emitNoise(pos: Vec3, strength: Float) {
        lastNoisePos = Vec3(pos.x, pos.y, pos.z)
        lastNoiseStrength = strength
        lastNoiseTimer = 0.25f
    }

    fun getCurrentObjective(): String {
        return when {
            beaconActivated -> "Escape via the Rooftop Helipad!"
            ambulanceRepaired -> "Start the Ambulance in the Parking Garage!"
            powerRestored && securityLockDisabled -> "Escape through the Main Entrance!"
            powerRestored -> "Disable Main Entrance lock at Security Room."
            else -> "Find tools & keys to escape via Garage, Entrance, or Roof."
        }
    }
}

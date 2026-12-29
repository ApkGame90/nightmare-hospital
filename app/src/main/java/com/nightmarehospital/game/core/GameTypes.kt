package com.nightmarehospital.game.core

enum class Difficulty(
    val displayName: String,
    val killerPatrolSpeed: Float,
    val killerChaseSpeed: Float,
    val visionRange: Float,
    val hearingRange: Float,
    val hidingGraceMultiplier: Float,
    val batteryDrainRate: Float,
    val showHints: Boolean
) {
    EASY("EASY", 1.75f, 3.05f, 9.5f, 8.5f, 1.8f, 0.35f, true),
    NORMAL("NORMAL", 2.25f, 3.85f, 13.0f, 12.0f, 1.0f, 0.65f, true),
    HARD("HARD", 2.75f, 4.45f, 16.5f, 15.5f, 0.55f, 1.05f, false)
}

enum class GraphicsQuality(
    val displayName: String,
    val shaderLevel: Int,
    val particleCount: Int,
    val fogDensity: Float,
    val ambientStrength: Float
) {
    LOW("LOW", 0, 28, 0.095f, 0.24f),
    MEDIUM("MEDIUM", 1, 70, 0.075f, 0.20f),
    HIGH("HIGH", 2, 130, 0.062f, 0.17f)
}

enum class KillerState {
    PATROL,
    INVESTIGATE,
    CHASE,
    SEARCH,
    ATTACK,
    RETURN_TO_PATROL
}

enum class ItemType(val displayName: String, val modelFile: String, val description: String) {
    AMBULANCE_KEY("Ambulance Key", "key_item.glb", "Starts the abandoned ambulance in the parking garage."),
    SCREWDRIVER("Screwdriver", "screwdriver.glb", "Opens the generator panel and rooftop vent locks."),
    PLIERS("Insulated Pliers", "pliers.glb", "Cuts damaged wiring and repairs the ambulance starter."),
    BATTERY("Flashlight Battery", "battery_item.glb", "Restores your flashlight charge to 100%."),
    FUSE("High-Voltage Fuse", "fuse_item.glb", "Restores power in the basement generator room."),
    SECURITY_CARD("Security Keycard", "keycard.glb", "Disables the magnetic lock on the Main Entrance."),
    ROOFTOP_KEY("Rooftop Access Key", "key_item.glb", "Unlocks the stairwell hatch leading to the roof."),
    ROOFTOP_BEACON("Radio Flare Kit", "battery_item.glb", "Activates the emergency rescue beacon on the rooftop."),
    DOCUMENT_1("Dr. Vance Log #1", "document_item.glb", "Quarantine order for Ward 4 — Subject 09 escaped."),
    DOCUMENT_2("Security Incident Report", "document_item.glb", "Night guard reports masked surgeon stalking halls."),
    DOCUMENT_3("Autopsy Summary", "document_item.glb", "All doors locked manually from the generator relay."),
    DOCUMENT_4("Founder's Confession", "document_item.glb", "St. Jude kept illegal trials hidden in the basement.")
}

enum class EndingType(val title: String, val summary: String) {
    AMBULANCE(
        "ENDING 1: AMBULANCE ESCAPE",
        "The engine roars to life in the parking garage. You smash through the chain gate into the freezing night while the masked surgeon disappears in your cracked rearview mirror."
    ),
    MAIN_ENTRANCE(
        "ENDING 2: MAIN ENTRANCE",
        "With backup power restored and the magnetic locks disabled, the heavy reception doors slide open. You sprint into the fog beyond St. Jude's iron fence."
    ),
    ROOFTOP(
        "ENDING 3: ROOFTOP RESCUE",
        "Your emergency beacon lights up the clouds above the helipad. Within minutes, distant rotor blades cut through the storm as you leave the nightmare behind."
    ),
    SECRET_TRUTH(
        "SECRET ENDING: THE TRUTH",
        "You escaped with every suppressed file from St. Jude. By morning, federal investigators seal the hospital forever—and finally uncover what happened in Ward 4."
    )
}

enum class GamePhase {
    PLAYING,
    PAUSED,
    PLAYER_DEAD,
    ESCAPED
}

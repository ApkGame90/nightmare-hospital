package com.nightmarehospital.game.core

import android.content.Context
import com.nightmarehospital.game.ai.KillerAI
import com.nightmarehospital.game.audio.AudioManager
import com.nightmarehospital.game.gameplay.EndingSequence
import com.nightmarehospital.game.gameplay.InventorySystem
import com.nightmarehospital.game.gameplay.PuzzleSystem
import com.nightmarehospital.game.math.Vec3
import com.nightmarehospital.game.player.CameraController
import com.nightmarehospital.game.player.InteractionSystem
import com.nightmarehospital.game.player.InteractionTarget
import com.nightmarehospital.game.player.PlayerController
import com.nightmarehospital.game.save.SaveSystem
import com.nightmarehospital.game.world.HospitalMap
import com.nightmarehospital.game.world.LevelBuilder
import com.nightmarehospital.game.world.PickupEntity

class GameEngine(
    context: Context,
    val config: GameConfig,
    continueSave: Boolean
) {
    val map: HospitalMap = LevelBuilder.buildHospital()
    val state = GameState()
    val inventory = InventorySystem()
    val camera = CameraController()
    val player = PlayerController(camera, map)
    val killer = KillerAI(map)
    val interactions = InteractionSystem(map)
    val puzzles = PuzzleSystem(map, inventory)
    val audio = AudioManager(context, config)
    val saveSystem = SaveSystem(context)
    private val loop = GameLoop()

    // Live input state written from UI thread
    @Volatile var inputMoveX: Float = 0f
    @Volatile var inputMoveY: Float = 0f
    @Volatile var inputRun: Boolean = false

    @Volatile var currentTarget: InteractionTarget? = null
    var onPhaseChanged: ((GamePhase, EndingSequence?) -> Unit)? = null

    init {
        state.difficulty = config.difficulty
        if (continueSave && saveSystem.load(state, inventory, map)) {
            player.position.copyFrom(state.playerPos)
            camera.yawDeg = state.playerYaw
            camera.pitchDeg = state.playerPitch
            state.showToast("Game loaded.")
        } else {
            player.position.set(0f, 0f, 2.0f)
            state.showToast("St. Jude Hospital — Find a way out before he finds you.")
        }
        audio.startAmbience()
        loop.reset()
    }

    fun tick(): Float {
        val dt = loop.tick()
        if (state.phase != GamePhase.PLAYING) return dt

        state.elapsedSeconds += dt
        if (state.toastTimer > 0f) state.toastTimer = (state.toastTimer - dt).coerceAtLeast(0f)
        if (state.lastNoiseTimer > 0f) state.lastNoiseTimer = (state.lastNoiseTimer - dt).coerceAtLeast(0f)

        player.update(
            dt = dt,
            moveX = inputMoveX,
            moveY = inputMoveY,
            wantsRun = inputRun,
            state = state,
            onFootstep = { audio.play("footstep_player.wav", if (state.isRunning) 0.72f else if (state.isCrouching) 0.25f else 0.48f) }
        )

        for (door in map.doors) door.update(dt)

        killer.update(
            dt = dt,
            gameState = state,
            onFootstep = { dist -> audio.playPositional("footstep_killer.wav", dist, 18f) },
            onSpotted = {
                audio.play("jumpscare.wav", 0.65f)
                audio.setChaseMode(true)
            },
            onKillPlayer = {
                state.phase = GamePhase.PLAYER_DEAD
                audio.play("jumpscare.wav", 1.0f)
                audio.setChaseMode(false)
                onPhaseChanged?.invoke(GamePhase.PLAYER_DEAD, null)
            }
        )

        if (killer.state != KillerState.CHASE && killer.state != KillerState.ATTACK) {
            audio.setChaseMode(false)
        }

        audio.updateDynamicAudio(dt, state.dangerLevel)
        currentTarget = interactions.findNearest(player.position, state)
        return dt
    }

    fun onInteractPressed() {
        if (state.phase != GamePhase.PLAYING) return
        val target = currentTarget ?: return
        when (target) {
            is InteractionTarget.Pickup -> {
                val p = target.entity
                if (p.itemType == ItemType.BATTERY) {
                    p.isCollected = true
                    state.flashlightBattery = 100f
                    state.flashlightOn = true
                    state.showToast("Battery replaced! Flashlight at 100%.")
                    audio.play("item_pickup.wav", 0.85f)
                } else if (inventory.add(p.itemType)) {
                    p.isCollected = true
                    state.documentsCollected = inventory.getDocumentCount()
                    state.showToast("Collected: ${p.itemType.displayName}")
                    audio.play("item_pickup.wav", 0.8f)
                } else {
                    state.showToast("Inventory full! Drop an item first.")
                }
            }
            is InteractionTarget.Door -> {
                puzzles.handleDoor(
                    target.entity, state,
                    onUnlocked = { audio.play("door_creak.wav", 0.78f) },
                    onLocked = { audio.play("door_locked.wav", 0.75f) }
                )
            }
            is InteractionTarget.Hide -> {
                val spot = target.spot
                state.isHiding = true
                state.currentHidingId = spot.id
                player.position.copyFrom(spot.hidePos)
                camera.yawDeg = spot.lookYawDeg
                state.showToast("Hidden. Stay quiet until he leaves.")
            }
            is InteractionTarget.ExitHiding -> {
                val spot = target.spot
                state.isHiding = false
                state.currentHidingId = null
                player.position.copyFrom(spot.exitPos)
            }
            is InteractionTarget.Objective -> {
                puzzles.handleInteractable(
                    target.entity, state,
                    onGeneratorStarted = { audio.play("generator_start.wav", 0.95f) },
                    onEscape = { ending ->
                        state.activeEnding = ending
                        state.phase = GamePhase.ESCAPED
                        audio.setChaseMode(false)
                        saveSystem.clearSave()
                        val seq = EndingSequence(ending, inventory.getDocumentCount(), state.elapsedSeconds)
                        onPhaseChanged?.invoke(GamePhase.ESCAPED, seq)
                    }
                )
            }
        }
    }

    fun toggleFlashlight() {
        if (state.flashlightBattery <= 0.1f) {
            state.showToast("Battery depleted.")
            return
        }
        state.flashlightOn = !state.flashlightOn
        audio.play("flashlight_click.wav", 0.7f)
    }

    fun toggleCrouch() {
        if (state.isHiding) return
        state.isCrouching = !state.isCrouching
    }

    fun dropLastItem() {
        val dropped = inventory.dropLast() ?: run {
            state.showToast("Nothing to drop.")
            return
        }
        val dropPos = Vec3(player.position.x, 0.05f, player.position.z)
        val existing = map.pickups.find { it.itemType == dropped && it.isCollected }
        if (existing != null) {
            existing.pos = dropPos
            existing.isCollected = false
        }
        state.emitNoise(dropPos, 1.35f) // Distracts killer!
        audio.play("door_locked.wav", 0.6f)
        state.showToast("Dropped ${dropped.displayName} (made noise!).")
    }

    fun pause() {
        if (state.phase == GamePhase.PLAYING) {
            state.phase = GamePhase.PAUSED
            audio.pauseAll()
        }
    }

    fun resume() {
        if (state.phase == GamePhase.PAUSED) {
            state.phase = GamePhase.PLAYING
            loop.reset()
            audio.resumeAll()
        }
    }

    fun saveNow() {
        saveSystem.save(state, inventory, map)
        state.showToast("Progress saved.")
    }

    fun release() {
        audio.release()
    }
}

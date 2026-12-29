package com.nightmarehospital.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.nightmarehospital.game.core.GameConfig

class AudioManager(private val context: Context, private val config: GameConfig) {
    private val soundPool: SoundPool
    private val soundIds = HashMap<String, Int>()
    private var ambiencePlayer: MediaPlayer? = null
    private var chasePlayer: MediaPlayer? = null
    private var isChaseActive = false
    private var heartbeatCooldown = 0f
    private var screamCooldown = 28f

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attrs)
            .build()

        loadSfx("footstep_player.wav")
        loadSfx("footstep_killer.wav")
        loadSfx("killer_breathing.wav")
        loadSfx("heartbeat.wav")
        loadSfx("door_creak.wav")
        loadSfx("door_locked.wav")
        loadSfx("flashlight_click.wav")
        loadSfx("item_pickup.wav")
        loadSfx("distant_scream.wav")
        loadSfx("generator_start.wav")
        loadSfx("jumpscare.wav")

        ambiencePlayer = createLoopingPlayer("audio/ambience_drone.wav")
        chasePlayer = createLoopingPlayer("audio/chase_music.wav")
    }

    private fun loadSfx(fileName: String) {
        try {
            val afd = context.assets.openFd("audio/$fileName")
            soundIds[fileName] = soundPool.load(afd, 1)
            afd.close()
        } catch (e: Exception) {
            Log.w("AudioManager", "SFX missing $fileName: ${e.message}")
        }
    }

    private fun createLoopingPlayer(assetPath: String): MediaPlayer? {
        return try {
            val afd = context.assets.openFd(assetPath)
            MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                prepare()
            }
        } catch (e: Exception) {
            Log.w("AudioManager", "Music missing $assetPath: ${e.message}")
            null
        }
    }

    fun startAmbience() {
        if (!config.soundEnabled) return
        val vol = config.masterVolume * 0.48f
        ambiencePlayer?.setVolume(vol, vol)
        if (ambiencePlayer?.isPlaying == false) ambiencePlayer?.start()
    }

    fun setChaseMode(active: Boolean) {
        if (isChaseActive == active) return
        isChaseActive = active
        if (!config.soundEnabled) return
        val vol = config.masterVolume * 0.65f
        if (active) {
            chasePlayer?.setVolume(vol, vol)
            chasePlayer?.start()
        } else {
            chasePlayer?.pause()
        }
    }

    fun updateDynamicAudio(dt: Float, dangerLevel: Float) {
        if (!config.soundEnabled) return
        if (dangerLevel > 0.35f) {
            heartbeatCooldown -= dt
            if (heartbeatCooldown <= 0f) {
                play("heartbeat.wav", dangerLevel * 0.85f)
                heartbeatCooldown = (1.1f - dangerLevel * 0.55f).coerceAtLeast(0.45f)
            }
        }
        screamCooldown -= dt
        if (screamCooldown <= 0f) {
            play("distant_scream.wav", 0.35f)
            screamCooldown = 34f + (Math.random() * 25.0).toFloat()
        }
    }

    fun play(fileName: String, volumeScale: Float = 1.0f) {
        if (!config.soundEnabled) return
        val id = soundIds[fileName] ?: return
        val v = (config.masterVolume * volumeScale).coerceIn(0f, 1f)
        soundPool.play(id, v, v, 1, 0, 1.0f)
    }

    fun playPositional(fileName: String, distance: Float, maxDist: Float = 18f) {
        val atten = (1f - distance / maxDist).coerceIn(0f, 1f)
        if (atten > 0.05f) {
            play(fileName, atten * atten)
        }
    }

    fun pauseAll() {
        ambiencePlayer?.pause()
        chasePlayer?.pause()
    }

    fun resumeAll() {
        if (!config.soundEnabled) return
        ambiencePlayer?.start()
        if (isChaseActive) chasePlayer?.start()
    }

    fun release() {
        ambiencePlayer?.release()
        chasePlayer?.release()
        ambiencePlayer = null
        chasePlayer = null
        soundPool.release()
    }
}

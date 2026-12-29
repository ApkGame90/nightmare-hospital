package com.nightmarehospital.game

import android.annotation.SuppressLint
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.nightmarehospital.game.core.GameConfig
import com.nightmarehospital.game.core.GameEngine
import com.nightmarehospital.game.core.GamePhase
import com.nightmarehospital.game.graphics.HorrorRenderer
import com.nightmarehospital.game.ui.HudOverlay
import com.nightmarehospital.game.ui.MenuDialogs
import com.nightmarehospital.game.ui.TouchControlsView

class GameActivity : AppCompatActivity() {

    private lateinit var glSurfaceView: GLSurfaceView
    private lateinit var engine: GameEngine
    private lateinit var renderer: HorrorRenderer
    private lateinit var config: GameConfig
    private lateinit var hud: HudOverlay
    private lateinit var touchControls: TouchControlsView
    private val uiHandler = Handler(Looper.getMainLooper())

    private val hudRunnable = object : Runnable {
        override fun run() {
            if (!isFinishing) {
                hud.update(engine)
                uiHandler.postDelayed(this, 80L)
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        config = GameConfig(this)
        val continueSave = intent.getBooleanExtra("continue_save", false)
        engine = GameEngine(this, config, continueSave)
        renderer = HorrorRenderer(this, engine, config)

        glSurfaceView = findViewById(R.id.glSurfaceView)
        glSurfaceView.setEGLContextClientVersion(3)
        glSurfaceView.preserveEGLContextOnPause = true
        glSurfaceView.setRenderer(renderer)
        glSurfaceView.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY

        hud = HudOverlay(findViewById(R.id.gameRoot))
        touchControls = findViewById(R.id.touchControlsView)
        touchControls.touchSensitivity = config.touchSensitivity
        touchControls.onMoveChanged = { x, y ->
            engine.inputMoveX = x
            engine.inputMoveY = y
        }
        touchControls.onLookChanged = { dx, dy ->
            engine.camera.rotate(dx, dy)
        }

        findViewById<Button>(R.id.btnInteract).setOnClickListener { engine.onInteractPressed() }
        findViewById<Button>(R.id.btnFlashlight).setOnClickListener { engine.toggleFlashlight() }
        findViewById<Button>(R.id.btnCrouch).setOnClickListener { engine.toggleCrouch() }
        findViewById<Button>(R.id.btnDrop).setOnClickListener { engine.dropLastItem() }
        findViewById<Button>(R.id.btnInventory).setOnClickListener {
            MenuDialogs.showInventory(this, engine.inventory)
        }
        findViewById<Button>(R.id.btnRun).setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { engine.inputRun = true; true }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { engine.inputRun = false; true }
                else -> false
            }
        }
        findViewById<Button>(R.id.btnPause).setOnClickListener { openPause() }

        engine.onPhaseChanged = { phase, ending ->
            runOnUiThread {
                when (phase) {
                    GamePhase.PLAYER_DEAD -> MenuDialogs.showDeathDialog(
                        this,
                        onRetry = { recreate() },
                        onMenu = { finish() }
                    )
                    GamePhase.ESCAPED -> ending?.let {
                        MenuDialogs.showEndingDialog(this, it) { finish() }
                    }
                    else -> {}
                }
            }
        }
    }

    private fun openPause() {
        engine.pause()
        MenuDialogs.showPauseMenu(
            this,
            onResume = { engine.resume() },
            onSave = { engine.saveNow() },
            onSettings = {
                MenuDialogs.showSettings(this, config) {
                    touchControls.touchSensitivity = config.touchSensitivity
                }
            },
            onQuit = { finish() }
        )
    }

    override fun onResume() {
        super.onResume()
        glSurfaceView.onResume()
        engine.resume()
        uiHandler.post(hudRunnable)
    }

    override fun onPause() {
        uiHandler.removeCallbacks(hudRunnable)
        engine.pause()
        glSurfaceView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        uiHandler.removeCallbacks(hudRunnable)
        engine.release()
        super.onDestroy()
    }
}

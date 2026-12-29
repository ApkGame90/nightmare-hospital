package com.nightmarehospital.game

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.nightmarehospital.game.core.GameConfig
import com.nightmarehospital.game.save.SaveSystem
import com.nightmarehospital.game.ui.MenuDialogs

class MainMenuActivity : AppCompatActivity() {

    private lateinit var config: GameConfig
    private lateinit var saveSystem: SaveSystem
    private lateinit var btnContinue: Button
    private lateinit var tvStatusInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        config = GameConfig(this)
        saveSystem = SaveSystem(this)

        val btnNewGame = findViewById<Button>(R.id.btnNewGame)
        btnContinue = findViewById(R.id.btnContinue)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        tvStatusInfo = findViewById(R.id.tvStatusInfo)

        btnNewGame.setOnClickListener {
            saveSystem.clearSave()
            launchGame(continueSave = false)
        }

        btnContinue.setOnClickListener {
            launchGame(continueSave = true)
        }

        btnSettings.setOnClickListener {
            MenuDialogs.showSettings(this, config) { refreshStatus() }
        }

        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        btnContinue.visibility = if (saveSystem.hasSave()) View.VISIBLE else View.GONE
        tvStatusInfo.text = "MODE: ${config.difficulty.displayName}  |  GRAPHICS: ${config.graphicsQuality.displayName}  |  AUDIO: ${if (config.soundEnabled) "ON" else "OFF"}"
    }

    private fun launchGame(continueSave: Boolean) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra("continue_save", continueSave)
        startActivity(intent)
    }
}

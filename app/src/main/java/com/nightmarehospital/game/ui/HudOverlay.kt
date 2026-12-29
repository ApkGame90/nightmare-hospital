package com.nightmarehospital.game.ui

import android.view.View
import android.widget.Button
import android.widget.TextView
import com.nightmarehospital.game.R
import com.nightmarehospital.game.core.GameEngine

class HudOverlay(root: View) {
    private val tvRoomName: TextView = root.findViewById(R.id.tvRoomName)
    private val tvObjective: TextView = root.findViewById(R.id.tvObjective)
    private val tvBattery: TextView = root.findViewById(R.id.tvBattery)
    private val tvStamina: TextView = root.findViewById(R.id.tvStamina)
    private val tvDocs: TextView = root.findViewById(R.id.tvDocs)
    private val tvPrompt: TextView = root.findViewById(R.id.tvPrompt)
    private val tvMessage: TextView = root.findViewById(R.id.tvMessage)
    private val dangerVignette: View = root.findViewById(R.id.dangerVignette)
    private val btnInteract: Button = root.findViewById(R.id.btnInteract)

    fun update(engine: GameEngine) {
        val s = engine.state
        tvRoomName.text = s.currentRoomName
        tvObjective.text = if (s.difficulty.showHints) s.getCurrentObjective() else "Escape St. Jude."
        tvBattery.text = "LIGHT ${s.flashlightBattery.toInt()}%"
        tvStamina.text = "STAMINA ${s.stamina.toInt()}%"
        tvDocs.text = "DOCS ${s.documentsCollected}/4"

        val target = engine.currentTarget
        if (target != null) {
            tvPrompt.text = target.prompt
            tvPrompt.visibility = View.VISIBLE
            btnInteract.alpha = 1.0f
        } else {
            tvPrompt.visibility = View.GONE
            btnInteract.alpha = 0.45f
        }

        if (s.toastTimer > 0f && s.toastMessage.isNotEmpty()) {
            tvMessage.text = s.toastMessage
            tvMessage.visibility = View.VISIBLE
        } else {
            tvMessage.visibility = View.GONE
        }

        dangerVignette.alpha = (s.dangerLevel * 0.42f).coerceIn(0f, 0.48f)
    }
}

package com.nightmarehospital.game.ui

import android.app.AlertDialog
import android.content.Context
import com.nightmarehospital.game.core.Difficulty
import com.nightmarehospital.game.core.GameConfig
import com.nightmarehospital.game.core.GraphicsQuality
import com.nightmarehospital.game.gameplay.EndingSequence
import com.nightmarehospital.game.gameplay.InventorySystem

object MenuDialogs {

    fun showSettings(context: Context, config: GameConfig, onUpdated: () -> Unit = {}) {
        val items = arrayOf(
            "Difficulty: ${config.difficulty.displayName}",
            "Graphics Quality: ${config.graphicsQuality.displayName}",
            "Sound: ${if (config.soundEnabled) "ON" else "OFF"}",
            "Look Sensitivity: ${String.format("%.1f", config.touchSensitivity)}x"
        )
        AlertDialog.Builder(context)
            .setTitle("SETTINGS")
            .setItems(items) { dialog, which ->
                when (which) {
                    0 -> {
                        val next = (config.difficulty.ordinal + 1) % Difficulty.entries.size
                        config.difficulty = Difficulty.entries[next]
                    }
                    1 -> {
                        val next = (config.graphicsQuality.ordinal + 1) % GraphicsQuality.entries.size
                        config.graphicsQuality = GraphicsQuality.entries[next]
                    }
                    2 -> config.soundEnabled = !config.soundEnabled
                    3 -> {
                        val next = when {
                            config.touchSensitivity < 0.9f -> 1.0f
                            config.touchSensitivity < 1.3f -> 1.4f
                            config.touchSensitivity < 1.7f -> 1.8f
                            else -> 0.7f
                        }
                        config.touchSensitivity = next
                    }
                }
                onUpdated()
                dialog.dismiss()
                showSettings(context, config, onUpdated)
            }
            .setPositiveButton("CLOSE", null)
            .show()
    }

    fun showInventory(context: Context, inventory: InventorySystem) {
        val sb = StringBuilder()
        val items = inventory.getItems()
        sb.append("ITEMS (${items.size}/${inventory.maxSlots}):\n")
        if (items.isEmpty()) {
            sb.append("  • Empty\n")
        } else {
            for (it in items) {
                sb.append("  • ${it.displayName} — ${it.description}\n")
            }
        }
        sb.append("\nSECRET DOCUMENTS (${inventory.getDocumentCount()}/4):\n")
        if (inventory.documents.isEmpty()) {
            sb.append("  • None found yet\n")
        } else {
            for (d in inventory.documents) {
                sb.append("  • ${d.displayName}: ${d.description}\n")
            }
        }
        AlertDialog.Builder(context)
            .setTitle("INVENTORY & FILES")
            .setMessage(sb.toString().trim())
            .setPositiveButton("CLOSE", null)
            .show()
    }

    fun showPauseMenu(
        context: Context,
        onResume: () -> Unit,
        onSave: () -> Unit,
        onSettings: () -> Unit,
        onQuit: () -> Unit
    ) {
        AlertDialog.Builder(context)
            .setTitle("PAUSED")
            .setCancelable(false)
            .setItems(arrayOf("RESUME", "SAVE GAME", "SETTINGS", "MAIN MENU")) { _, which ->
                when (which) {
                    0 -> onResume()
                    1 -> { onSave(); onResume() }
                    2 -> { onSettings(); onResume() }
                    3 -> onQuit()
                }
            }
            .show()
    }

    fun showDeathDialog(context: Context, onRetry: () -> Unit, onMenu: () -> Unit) {
        AlertDialog.Builder(context)
            .setTitle("YOU DID NOT SURVIVE")
            .setMessage("The masked surgeon found you in the corridors of St. Jude.")
            .setCancelable(false)
            .setPositiveButton("TRY AGAIN") { _, _ -> onRetry() }
            .setNegativeButton("MAIN MENU") { _, _ -> onMenu() }
            .show()
    }

    fun showEndingDialog(context: Context, seq: EndingSequence, onMenu: () -> Unit) {
        AlertDialog.Builder(context)
            .setTitle(seq.ending.title)
            .setMessage(seq.getDetailText())
            .setCancelable(false)
            .setPositiveButton("MAIN MENU") { _, _ -> onMenu() }
            .show()
    }
}

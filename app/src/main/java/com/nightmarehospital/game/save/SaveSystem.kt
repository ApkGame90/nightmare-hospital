package com.nightmarehospital.game.save

import android.content.Context
import com.nightmarehospital.game.core.Difficulty
import com.nightmarehospital.game.core.GameState
import com.nightmarehospital.game.gameplay.InventorySystem
import com.nightmarehospital.game.world.HospitalMap
import org.json.JSONArray
import org.json.JSONObject

class SaveSystem(context: Context) {
    private val prefs = context.getSharedPreferences("nh_save_slot", Context.MODE_PRIVATE)

    fun hasSave(): Boolean = prefs.contains("save_json")

    fun clearSave() {
        prefs.edit().remove("save_json").apply()
    }

    fun save(state: GameState, inventory: InventorySystem, map: HospitalMap) {
        val json = JSONObject().apply {
            put("difficulty", state.difficulty.name)
            put("px", state.playerPos.x)
            put("py", state.playerPos.y)
            put("pz", state.playerPos.z)
            put("yaw", state.playerYaw)
            put("pitch", state.playerPitch)
            put("battery", state.flashlightBattery)
            put("elapsed", state.elapsedSeconds)
            put("power", state.powerRestored)
            put("secDisabled", state.securityLockDisabled)
            put("ambRepaired", state.ambulanceRepaired)
            put("genOpened", state.generatorPanelOpened)
            put("roofUnlocked", state.rooftopUnlocked)
            put("beaconActive", state.beaconActivated)
            put("items", JSONArray(inventory.getItems().map { it.name }))
            put("docs", JSONArray(inventory.documents.map { it.name }))
            put("collected", JSONArray(map.pickups.filter { it.isCollected }.map { it.id }))
            put("unlockedDoors", JSONArray(map.doors.filter { !it.isLocked }.map { it.id }))
        }
        prefs.edit().putString("save_json", json.toString()).apply()
    }

    fun load(state: GameState, inventory: InventorySystem, map: HospitalMap): Boolean {
        val raw = prefs.getString("save_json", null) ?: return false
        return try {
            val json = JSONObject(raw)
            state.difficulty = runCatching { Difficulty.valueOf(json.getString("difficulty")) }
                .getOrDefault(Difficulty.NORMAL)
            state.playerPos.set(
                json.getDouble("px").toFloat(),
                json.getDouble("py").toFloat(),
                json.getDouble("pz").toFloat()
            )
            state.playerYaw = json.optDouble("yaw", 180.0).toFloat()
            state.playerPitch = json.optDouble("pitch", 0.0).toFloat()
            state.flashlightBattery = json.optDouble("battery", 100.0).toFloat()
            state.elapsedSeconds = json.optDouble("elapsed", 0.0).toFloat()
            state.powerRestored = json.optBoolean("power", false)
            state.securityLockDisabled = json.optBoolean("secDisabled", false)
            state.ambulanceRepaired = json.optBoolean("ambRepaired", false)
            state.generatorPanelOpened = json.optBoolean("genOpened", false)
            state.rooftopUnlocked = json.optBoolean("roofUnlocked", false)
            state.beaconActivated = json.optBoolean("beaconActive", false)

            val itemArr = json.optJSONArray("items") ?: JSONArray()
            val itemList = (0 until itemArr.length()).map { itemArr.getString(it) }
            val docArr = json.optJSONArray("docs") ?: JSONArray()
            val docList = (0 until docArr.length()).map { docArr.getString(it) }
            inventory.restore(itemList, docList)
            state.documentsCollected = inventory.getDocumentCount()

            val colArr = json.optJSONArray("collected") ?: JSONArray()
            val colSet = (0 until colArr.length()).map { colArr.getString(it) }.toSet()
            for (p in map.pickups) {
                p.isCollected = colSet.contains(p.id)
            }

            val unlockArr = json.optJSONArray("unlockedDoors") ?: JSONArray()
            val unlockSet = (0 until unlockArr.length()).map { unlockArr.getString(it) }.toSet()
            for (d in map.doors) {
                if (unlockSet.contains(d.id)) d.isLocked = false
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}

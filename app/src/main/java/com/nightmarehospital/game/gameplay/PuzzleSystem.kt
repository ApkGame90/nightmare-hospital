package com.nightmarehospital.game.gameplay

import com.nightmarehospital.game.core.EndingType
import com.nightmarehospital.game.core.GameState
import com.nightmarehospital.game.core.ItemType
import com.nightmarehospital.game.world.DoorEntity
import com.nightmarehospital.game.world.HospitalMap
import com.nightmarehospital.game.world.InteractableEntity
import com.nightmarehospital.game.world.InteractableType

class PuzzleSystem(
    private val map: HospitalMap,
    private val inventory: InventorySystem
) {
    fun handleDoor(door: DoorEntity, state: GameState, onUnlocked: () -> Unit, onLocked: () -> Unit) {
        if (!door.isLocked) {
            door.isOpen = !door.isOpen
            state.emitNoise(door.pos, 0.8f)
            onUnlocked()
            return
        }

        if (door.requiresPower) {
            if (state.powerRestored && state.securityLockDisabled) {
                door.isLocked = false
                door.isOpen = true
                state.showToast("Main Entrance unlocked!")
                onUnlocked()
            } else if (!state.powerRestored) {
                state.showToast("No power. Restore the Basement Generator first.")
                onLocked()
            } else {
                state.showToast("Magnetic lock active. Disable it in the Security Room.")
                onLocked()
            }
            return
        }

        val req = door.requiredItem
        if (req != null && inventory.has(req)) {
            door.isLocked = false
            door.isOpen = true
            state.showToast("Unlocked ${door.label} using ${req.displayName}!")
            state.emitNoise(door.pos, 0.9f)
            onUnlocked()
        } else {
            val needMsg = req?.displayName ?: "Key"
            state.showToast("Locked. Requires: $needMsg")
            onLocked()
        }
    }

    fun handleInteractable(
        entity: InteractableEntity,
        state: GameState,
        onGeneratorStarted: () -> Unit,
        onEscape: (EndingType) -> Unit
    ) {
        when (entity.type) {
            InteractableType.GENERATOR_PANEL -> {
                when {
                    state.powerRestored -> state.showToast("Generator is already running.")
                    !state.generatorPanelOpened -> {
                        if (inventory.has(ItemType.SCREWDRIVER)) {
                            state.generatorPanelOpened = true
                            state.showToast("Panel opened! Now install the High-Voltage Fuse.")
                            state.emitNoise(entity.pos, 1.1f)
                        } else {
                            state.showToast("Sealed shut. Need a Screwdriver.")
                        }
                    }
                    inventory.has(ItemType.FUSE) -> {
                        inventory.remove(ItemType.FUSE)
                        state.powerRestored = true
                        state.showToast("Electricity restored! Emergency lights are online.")
                        state.emitNoise(entity.pos, 1.4f)
                        onGeneratorStarted()
                    }
                    else -> state.showToast("Missing High-Voltage Fuse (check Laboratory).")
                }
            }

            InteractableType.SECURITY_TERMINAL -> {
                when {
                    !state.powerRestored -> state.showToast("Terminal offline. Restore Generator power first.")
                    state.securityLockDisabled -> state.showToast("Security locks are already disabled.")
                    inventory.has(ItemType.SECURITY_CARD) -> {
                        state.securityLockDisabled = true
                        map.doors.find { it.id == "door_main_exit" }?.isLocked = false
                        state.showToast("Security locks disabled! Escape through Main Entrance.")
                        state.emitNoise(entity.pos, 0.8f)
                    }
                    else -> state.showToast("Access denied. Insert Security Keycard.")
                }
            }

            InteractableType.AMBULANCE_ESCAPE -> {
                when {
                    !state.ambulanceRepaired -> {
                        if (inventory.has(ItemType.PLIERS)) {
                            state.ambulanceRepaired = true
                            state.showToast("Wiring repaired! Now start it with the Ambulance Key.")
                            state.emitNoise(entity.pos, 1.1f)
                        } else {
                            state.showToast("Starter wiring damaged. Need Insulated Pliers.")
                        }
                    }
                    inventory.has(ItemType.AMBULANCE_KEY) -> {
                        val ending = if (inventory.getDocumentCount() >= 4) {
                            EndingType.SECRET_TRUTH
                        } else {
                            EndingType.AMBULANCE
                        }
                        onEscape(ending)
                    }
                    else -> state.showToast("Need the Ambulance Key to start the engine.")
                }
            }

            InteractableType.MAIN_ENTRANCE_EXIT -> {
                if (state.powerRestored && state.securityLockDisabled) {
                    val ending = if (inventory.getDocumentCount() >= 4) {
                        EndingType.SECRET_TRUTH
                    } else {
                        EndingType.MAIN_ENTRANCE
                    }
                    onEscape(ending)
                } else {
                    state.showToast("Main Entrance sealed. Restore power & disable security lock.")
                }
            }

            InteractableType.ROOFTOP_BEACON -> {
                when {
                    state.beaconActivated -> {
                        val ending = if (inventory.getDocumentCount() >= 4) {
                            EndingType.SECRET_TRUTH
                        } else {
                            EndingType.ROOFTOP
                        }
                        onEscape(ending)
                    }
                    inventory.has(ItemType.ROOFTOP_BEACON) -> {
                        state.beaconActivated = true
                        inventory.remove(ItemType.ROOFTOP_BEACON)
                        state.showToast("Rescue beacon activated! Hold on and interact to evacuate!")
                        state.emitNoise(entity.pos, 1.5f)
                        onEscape(
                            if (inventory.getDocumentCount() >= 4) EndingType.SECRET_TRUTH
                            else EndingType.ROOFTOP
                        )
                    }
                    else -> state.showToast("Need Radio Flare Kit (check the Basement).")
                }
            }
        }
    }
}

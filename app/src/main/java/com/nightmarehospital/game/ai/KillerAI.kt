package com.nightmarehospital.game.ai

import com.nightmarehospital.game.core.GameState
import com.nightmarehospital.game.core.KillerState
import com.nightmarehospital.game.math.Collision
import com.nightmarehospital.game.math.Vec3
import com.nightmarehospital.game.world.HospitalMap
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class KillerAI(private val map: HospitalMap) {
    val position = Vec3(10.5f, 0f, -11.5f)
    var yawDeg: Float = 0f
    var state: KillerState = KillerState.PATROL
        private set
    val animator = KillerAnimator()

    private val pathfinder = Pathfinding(1.25f)
    private var path: List<Vec3> = emptyList()
    private var pathIndex = 0
    private var waypointIndex = 0
    private var stateTimer = 0f
    private var repathTimer = 0f
    private var stepAccum = 0f
    private var lastKnownPlayerPos = Vec3()
    private var investigatePos = Vec3()

    init {
        pathfinder.bake(map.getStaticColliders())
    }

    fun update(
        dt: Float,
        gameState: GameState,
        onFootstep: (distance: Float) -> Unit,
        onSpotted: () -> Unit,
        onKillPlayer: () -> Unit
    ) {
        val diff = gameState.difficulty
        val distToPlayer = position.distanceXZ(gameState.playerPos)
        gameState.dangerLevel = when {
            state == KillerState.CHASE || state == KillerState.ATTACK -> 1f
            distToPlayer < 14f -> (1f - distToPlayer / 14f).coerceIn(0f, 0.85f)
            else -> 0f
        }

        val canSeePlayer = checkVision(gameState)
        val heardNoise = checkHearing(gameState)

        when (state) {
            KillerState.PATROL, KillerState.RETURN_TO_PATROL -> {
                if (canSeePlayer) {
                    lastKnownPlayerPos.copyFrom(gameState.playerPos)
                    transitionTo(KillerState.CHASE)
                    onSpotted()
                } else if (heardNoise != null) {
                    investigatePos.copyFrom(heardNoise)
                    transitionTo(KillerState.INVESTIGATE)
                }
            }
            KillerState.INVESTIGATE -> {
                if (canSeePlayer) {
                    lastKnownPlayerPos.copyFrom(gameState.playerPos)
                    transitionTo(KillerState.CHASE)
                    onSpotted()
                } else if (heardNoise != null) {
                    investigatePos.copyFrom(heardNoise)
                    repathTimer = 0f
                }
            }
            KillerState.CHASE -> {
                if (canSeePlayer) {
                    lastKnownPlayerPos.copyFrom(gameState.playerPos)
                    stateTimer = 0f
                    if (distToPlayer < 1.35f && !gameState.isHiding) {
                        transitionTo(KillerState.ATTACK)
                    }
                } else {
                    stateTimer += dt
                    if (stateTimer > 3.5f * diff.hidingGraceMultiplier) {
                        transitionTo(KillerState.SEARCH)
                    }
                }
            }
            KillerState.SEARCH -> {
                stateTimer += dt
                if (canSeePlayer) {
                    lastKnownPlayerPos.copyFrom(gameState.playerPos)
                    transitionTo(KillerState.CHASE)
                    onSpotted()
                } else if (heardNoise != null) {
                    investigatePos.copyFrom(heardNoise)
                    transitionTo(KillerState.INVESTIGATE)
                } else if (stateTimer > 5.0f) {
                    transitionTo(KillerState.RETURN_TO_PATROL)
                }
            }
            KillerState.ATTACK -> {
                stateTimer += dt
                if (stateTimer > 0.65f) {
                    if (distToPlayer < 1.75f && !gameState.isHiding) {
                        onKillPlayer()
                    } else {
                        transitionTo(KillerState.CHASE)
                    }
                }
            }
        }

        // Open unlocked doors when killer is right next to them
        for (door in map.doors) {
            if (!door.isLocked && !door.isOpen && position.distanceXZ(door.pos) < 1.55f) {
                door.isOpen = true
            }
        }

        // Compute movement target and speed
        val target = when (state) {
            KillerState.CHASE -> lastKnownPlayerPos
            KillerState.INVESTIGATE -> investigatePos
            KillerState.PATROL, KillerState.RETURN_TO_PATROL -> map.patrolWaypoints[waypointIndex]
            else -> null
        }

        val speed = when (state) {
            KillerState.CHASE -> diff.killerChaseSpeed
            KillerState.INVESTIGATE -> diff.killerPatrolSpeed * 1.18f
            KillerState.PATROL, KillerState.RETURN_TO_PATROL -> diff.killerPatrolSpeed
            else -> 0f
        }

        if (target != null && speed > 0f) {
            repathTimer -= dt
            if (repathTimer <= 0f || path.isEmpty()) {
                path = pathfinder.findPath(position, target)
                pathIndex = 0
                repathTimer = if (state == KillerState.CHASE) 0.45f else 1.2f
            }

            if (pathIndex < path.size) {
                val wp = path[pathIndex]
                val dx = wp.x - position.x
                val dz = wp.z - position.z
                val d = kotlin.math.sqrt(dx * dx + dz * dz)
                if (d < 0.55f) {
                    pathIndex++
                } else {
                    val step = (speed * dt).coerceAtMost(d)
                    position.x += (dx / d) * step
                    position.z += (dz / d) * step
                    yawDeg = Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat()
                    Collision.resolveCircleVsAABBs(position, 0.38f, map.getStaticColliders())

                    stepAccum += step
                    if (stepAccum >= 1.25f) {
                        stepAccum = 0f
                        onFootstep(distToPlayer)
                    }
                }
            } else {
                // Reached target
                when (state) {
                    KillerState.INVESTIGATE -> transitionTo(KillerState.SEARCH)
                    KillerState.PATROL, KillerState.RETURN_TO_PATROL -> {
                        waypointIndex = (waypointIndex + 1) % map.patrolWaypoints.size
                        path = emptyList()
                        state = KillerState.PATROL
                    }
                    else -> {}
                }
            }
        }

        animator.update(dt, state)
    }

    private fun checkVision(gameState: GameState): Boolean {
        if (gameState.isHiding) return false
        val dist = position.distanceXZ(gameState.playerPos)
        val effectiveRange = gameState.difficulty.visionRange * (if (gameState.flashlightOn) 1.15f else 0.72f)
        if (dist > effectiveRange) return false

        val dx = gameState.playerPos.x - position.x
        val dz = gameState.playerPos.z - position.z
        val len = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
        val yawRad = Math.toRadians(yawDeg.toDouble()).toFloat()
        val fwdX = sin(yawRad)
        val fwdZ = cos(yawRad)
        val dot = (dx / len) * fwdX + (dz / len) * fwdZ
        // Wide FOV when very close
        if (dist > 2.2f && dot < 0.25f) return false

        return Collision.hasLineOfSightXZ(
            position.x, position.z,
            gameState.playerPos.x, gameState.playerPos.z,
            map.getStaticColliders()
        )
    }

    private fun checkHearing(gameState: GameState): Vec3? {
        val noisePos = gameState.lastNoisePos ?: return null
        if (gameState.lastNoiseTimer <= 0f) return null
        val dist = position.distanceXZ(noisePos)
        val maxRange = gameState.difficulty.hearingRange * gameState.lastNoiseStrength
        return if (dist <= maxRange) noisePos else null
    }

    private fun transitionTo(newState: KillerState) {
        if (state == newState) return
        state = newState
        stateTimer = 0f
        repathTimer = 0f
    }

    fun reset(pos: Vec3 = Vec3(10.5f, 0f, -11.5f)) {
        position.copyFrom(pos)
        state = KillerState.PATROL
        path = emptyList()
        pathIndex = 0
        stateTimer = 0f
        repathTimer = 0f
    }
}

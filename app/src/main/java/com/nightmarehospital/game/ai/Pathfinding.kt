package com.nightmarehospital.game.ai

import com.nightmarehospital.game.math.AABB
import com.nightmarehospital.game.math.Vec3
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Lightweight 2D grid A* pathfinder covering the hospital floor plan (-24..24 on X and Z).
 */
class Pathfinding(private val cellSize: Float = 1.25f) {
    private val minCoord = -24f
    private val maxCoord = 24f
    private val gridSize = ((maxCoord - minCoord) / cellSize).roundToInt()
    private val blocked = BooleanArray(gridSize * gridSize)

    fun bake(staticColliders: List<AABB>) {
        blocked.fill(false)
        for (gz in 0 until gridSize) {
            val wz = minCoord + (gz + 0.5f) * cellSize
            for (gx in 0 until gridSize) {
                val wx = minCoord + (gx + 0.5f) * cellSize
                for (box in staticColliders) {
                    if (box.maxY > 1.3f && box.intersectsCircleXZ(wx, wz, 0.42f)) {
                        blocked[gz * gridSize + gx] = true
                        break
                    }
                }
            }
        }
    }

    private fun toCell(v: Float): Int = ((v - minCoord) / cellSize).toInt().coerceIn(0, gridSize - 1)
    private fun toWorld(c: Int): Float = minCoord + (c + 0.5f) * cellSize
    private fun idx(x: Int, z: Int): Int = z * gridSize + x

    fun findPath(start: Vec3, goal: Vec3): List<Vec3> {
        val sx = toCell(start.x)
        val sz = toCell(start.z)
        val gx = toCell(goal.x)
        val gz = toCell(goal.z)

        val open = PriorityQueue<Pair<Int, Float>>(compareBy { it.second })
        val gScore = FloatArray(gridSize * gridSize) { Float.MAX_VALUE }
        val cameFrom = IntArray(gridSize * gridSize) { -1 }
        val closed = BooleanArray(gridSize * gridSize)

        val startIdx = idx(sx, sz)
        val goalIdx = idx(gx, gz)
        gScore[startIdx] = 0f
        open.add(startIdx to (abs(gx - sx) + abs(gz - sz)).toFloat())

        val dirs = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1),
            intArrayOf(1, 1), intArrayOf(-1, 1), intArrayOf(1, -1), intArrayOf(-1, -1)
        )

        var iterations = 0
        var bestReached = startIdx
        var bestH = Float.MAX_VALUE

        while (open.isNotEmpty() && iterations < 550) {
            iterations++
            val current = open.poll()?.first ?: break
            if (current == goalIdx) {
                bestReached = current
                break
            }
            if (closed[current]) continue
            closed[current] = true

            val cx = current % gridSize
            val cz = current / gridSize
            val ch = (abs(gx - cx) + abs(gz - cz)).toFloat()
            if (ch < bestH) {
                bestH = ch
                bestReached = current
            }

            for (d in dirs) {
                val nx = cx + d[0]
                val nz = cz + d[1]
                if (nx !in 0 until gridSize || nz !in 0 until gridSize) continue
                val nIdx = idx(nx, nz)
                if (closed[nIdx]) continue
                if (blocked[nIdx] && nIdx != goalIdx) continue
                val stepCost = if (d[0] != 0 && d[1] != 0) 1.414f else 1.0f
                val tentative = gScore[current] + stepCost
                if (tentative < gScore[nIdx]) {
                    cameFrom[nIdx] = current
                    gScore[nIdx] = tentative
                    val f = tentative + abs(gx - nx) + abs(gz - nz)
                    open.add(nIdx to f)
                }
            }
        }

        val path = ArrayList<Vec3>()
        var cur = bestReached
        while (cur != -1 && cur != startIdx) {
            path.add(Vec3(toWorld(cur % gridSize), 0f, toWorld(cur / gridSize)))
            cur = cameFrom[cur]
        }
        path.reverse()
        return path
    }
}

package com.nightmarehospital.game.graphics

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder

class GlbLoader(private val context: Context) {
    private val cache = HashMap<String, GlbModel>()

    fun load(fileName: String): GlbModel? {
        cache[fileName]?.let { return it }
        return try {
            val bytes = context.assets.open("models/$fileName").use { it.readBytes() }
            val model = parseGlb(fileName, bytes)
            cache[fileName] = model
            model
        } catch (e: Exception) {
            Log.e("GlbLoader", "Failed to load $fileName: ${e.message}")
            null
        }
    }

    private fun parseGlb(fileName: String, bytes: ByteArray): GlbModel {
        val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val magic = bb.int
        require(magic == 0x46546C67) { "Invalid GLB magic in $fileName" }
        bb.int // version 2
        bb.int // total length

        // JSON chunk
        val jsonLen = bb.int
        val jsonType = bb.int
        require(jsonType == 0x4E4F534A) { "Expected JSON chunk in $fileName" }
        val jsonBytes = ByteArray(jsonLen)
        bb.get(jsonBytes)
        val json = JSONObject(String(jsonBytes, Charsets.UTF_8))

        // BIN chunk
        val binLen = bb.int
        val binType = bb.int
        require(binType == 0x004E4942) { "Expected BIN chunk in $fileName" }
        val binStart = bb.position()
        val binBuf = ByteBuffer.wrap(bytes, binStart, binLen).order(ByteOrder.LITTLE_ENDIAN)

        val bufferViews = json.getJSONArray("bufferViews")
        val accessors = json.getJSONArray("accessors")
        val meshes = json.getJSONArray("meshes")
        val nodes = json.getJSONArray("nodes")
        val materials = json.optJSONArray("materials")

        fun readFloats(accIdx: Int): FloatArray {
            val acc = accessors.getJSONObject(accIdx)
            val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
            val offset = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0)
            val count = acc.getInt("count")
            val comps = when (acc.getString("type")) {
                "VEC2" -> 2
                "VEC3" -> 3
                "VEC4" -> 4
                else -> 1
            }
            val out = FloatArray(count * comps)
            binBuf.position(binStart + offset)
            for (i in out.indices) {
                out[i] = binBuf.float
            }
            return out
        }

        fun readIndices(accIdx: Int): IntArray {
            val acc = accessors.getJSONObject(accIdx)
            val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
            val offset = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0)
            val count = acc.getInt("count")
            val compType = acc.getInt("componentType")
            val out = IntArray(count)
            binBuf.position(binStart + offset)
            for (i in 0 until count) {
                out[i] = when (compType) {
                    5125 -> binBuf.int
                    5123 -> binBuf.short.toInt() and 0xFFFF
                    else -> binBuf.get().toInt() and 0xFF
                }
            }
            return out
        }

        val parts = ArrayList<ModelPart>()
        for (ni in 0 until nodes.length()) {
            val node = nodes.getJSONObject(ni)
            if (!node.has("mesh")) continue
            val meshObj = meshes.getJSONObject(node.getInt("mesh"))
            val prim = meshObj.getJSONArray("primitives").getJSONObject(0)
            val attrs = prim.getJSONObject("attributes")
            val pos = readFloats(attrs.getInt("POSITION"))
            val norm = if (attrs.has("NORMAL")) readFloats(attrs.getInt("NORMAL")) else FloatArray(pos.size)
            val vCount = pos.size / 3
            val uvs = if (attrs.has("TEXCOORD_0")) readFloats(attrs.getInt("TEXCOORD_0")) else FloatArray(vCount * 2)
            val indices = readIndices(prim.getInt("indices"))

            val interleaved = FloatArray(vCount * 8)
            for (v in 0 until vCount) {
                val dst = v * 8
                interleaved[dst] = pos[v * 3]
                interleaved[dst + 1] = pos[v * 3 + 1]
                interleaved[dst + 2] = pos[v * 3 + 2]
                interleaved[dst + 3] = norm[v * 3]
                interleaved[dst + 4] = norm[v * 3 + 1]
                interleaved[dst + 5] = norm[v * 3 + 2]
                interleaved[dst + 6] = uvs[v * 2]
                interleaved[dst + 7] = uvs[v * 2 + 1]
            }

            var baseColor = floatArrayOf(0.8f, 0.8f, 0.8f, 1.0f)
            var metallic = 0.1f
            var roughness = 0.75f
            var texName = ""
            if (materials != null && prim.has("material")) {
                val mat = materials.getJSONObject(prim.getInt("material"))
                val pbr = mat.optJSONObject("pbrMetallicRoughness")
                if (pbr != null) {
                    val col = pbr.optJSONArray("baseColorFactor")
                    if (col != null && col.length() >= 4) {
                        baseColor = floatArrayOf(
                            col.getDouble(0).toFloat(),
                            col.getDouble(1).toFloat(),
                            col.getDouble(2).toFloat(),
                            col.getDouble(3).toFloat()
                        )
                    }
                    metallic = pbr.optDouble("metallicFactor", 0.1).toFloat()
                    roughness = pbr.optDouble("roughnessFactor", 0.75).toFloat()
                }
                texName = mat.optJSONObject("extras")?.optString("texture", "") ?: ""
            }

            val trans = node.optJSONArray("translation")
            val px = trans?.optDouble(0, 0.0)?.toFloat() ?: 0f
            val py = trans?.optDouble(1, 0.0)?.toFloat() ?: 0f
            val pz = trans?.optDouble(2, 0.0)?.toFloat() ?: 0f

            parts.add(
                ModelPart(
                    name = node.optString("name", "part_$ni"),
                    mesh = Mesh(interleaved, indices),
                    baseColor = baseColor,
                    metallic = metallic,
                    roughness = roughness,
                    pivotX = px,
                    pivotY = py,
                    pivotZ = pz,
                    textureName = texName
                )
            )
        }
        return GlbModel(fileName, parts)
    }

    fun releaseAll() {
        for (m in cache.values) m.release()
        cache.clear()
    }
}

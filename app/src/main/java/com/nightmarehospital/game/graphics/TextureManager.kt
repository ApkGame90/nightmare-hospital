package com.nightmarehospital.game.graphics

import android.content.Context
import android.graphics.BitmapFactory
import android.opengl.GLES30
import android.opengl.GLUtils
import android.util.Log

class TextureManager(private val context: Context) {
    private val cache = HashMap<String, Int>()

    fun get(fileName: String): Int {
        if (fileName.isEmpty()) return 0
        cache[fileName]?.let { return it }
        return loadTexture("textures/$fileName").also { cache[fileName] = it }
    }

    private fun loadTexture(assetPath: String): Int {
        val ids = IntArray(1)
        GLES30.glGenTextures(1, ids, 0)
        val texId = ids[0]
        try {
            val bitmap = context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return 0
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_REPEAT)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_REPEAT)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
            GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0)
            GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
            bitmap.recycle()
        } catch (e: Exception) {
            Log.e("TextureManager", "Failed to load texture $assetPath: ${e.message}")
            GLES30.glDeleteTextures(1, ids, 0)
            return 0
        }
        return texId
    }

    fun releaseAll() {
        for (id in cache.values) {
            if (id != 0) GLES30.glDeleteTextures(1, intArrayOf(id), 0)
        }
        cache.clear()
    }
}

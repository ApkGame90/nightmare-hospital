package com.nightmarehospital.game.graphics

import android.content.Context
import android.opengl.GLES30
import android.util.Log

class ShaderProgram(vertexSource: String, fragmentSource: String) {
    val programId: Int
    private val uniformCache = HashMap<String, Int>()

    init {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertexSource)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentSource)
        programId = GLES30.glCreateProgram()
        GLES30.glAttachShader(programId, vs)
        GLES30.glAttachShader(programId, fs)
        GLES30.glLinkProgram(programId)

        val status = IntArray(1)
        GLES30.glGetProgramiv(programId, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetProgramInfoLog(programId)
            GLES30.glDeleteProgram(programId)
            throw RuntimeException("Shader link failed: $log")
        }
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
    }

    fun use() {
        GLES30.glUseProgram(programId)
    }

    fun loc(name: String): Int = uniformCache.getOrPut(name) {
        GLES30.glGetUniformLocation(programId, name)
    }

    fun setInt(name: String, value: Int) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform1i(l, value)
    }

    fun setFloat(name: String, value: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform1f(l, value)
    }

    fun setVec2(name: String, x: Float, y: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform2f(l, x, y)
    }

    fun setVec3(name: String, x: Float, y: Float, z: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform3f(l, x, y, z)
    }

    fun setVec4(name: String, x: Float, y: Float, z: Float, w: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform4f(l, x, y, z, w)
    }

    fun setMat3(name: String, mat: FloatArray) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniformMatrix3fv(l, 1, false, mat, 0)
    }

    fun setMat4(name: String, mat: FloatArray) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniformMatrix4fv(l, 1, false, mat, 0)
    }

    fun release() {
        GLES30.glDeleteProgram(programId)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            Log.e("ShaderProgram", "Compile error: $log")
            GLES30.glDeleteShader(shader)
            throw RuntimeException("Shader compile failed: $log")
        }
        return shader
    }

    companion object {
        fun fromAssets(context: Context, vertPath: String, fragPath: String): ShaderProgram {
            val v = context.assets.open(vertPath).bufferedReader().use { it.readText() }
            val f = context.assets.open(fragPath).bufferedReader().use { it.readText() }
            return ShaderProgram(v, f)
        }
    }
}

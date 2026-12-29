package com.nightmarehospital.game.math

import android.opengl.Matrix

object Mat4 {
    fun identity(out: FloatArray) {
        Matrix.setIdentityM(out, 0)
    }

    fun perspective(out: FloatArray, fovDeg: Float, aspect: Float, near: Float, far: Float) {
        Matrix.perspectiveM(out, 0, fovDeg, aspect, near, far)
    }

    fun lookAt(out: FloatArray, eye: Vec3, target: Vec3, up: Vec3 = Vec3.UP) {
        Matrix.setLookAtM(out, 0, eye.x, eye.y, eye.z, target.x, target.y, target.z, up.x, up.y, up.z)
    }

    fun setTRS(
        out: FloatArray,
        tx: Float, ty: Float, tz: Float,
        rotYDeg: Float = 0f,
        rotXDeg: Float = 0f,
        rotZDeg: Float = 0f,
        sx: Float = 1f, sy: Float = 1f, sz: Float = 1f
    ) {
        Matrix.setIdentityM(out, 0)
        Matrix.translateM(out, 0, tx, ty, tz)
        if (rotYDeg != 0f) Matrix.rotateM(out, 0, rotYDeg, 0f, 1f, 0f)
        if (rotXDeg != 0f) Matrix.rotateM(out, 0, rotXDeg, 1f, 0f, 0f)
        if (rotZDeg != 0f) Matrix.rotateM(out, 0, rotZDeg, 0f, 0f, 1f)
        if (sx != 1f || sy != 1f || sz != 1f) Matrix.scaleM(out, 0, sx, sy, sz)
    }

    fun extractNormalMat3(model: FloatArray, out9: FloatArray) {
        val inv = FloatArray(16)
        if (Matrix.invertM(inv, 0, model, 0)) {
            out9[0] = inv[0]; out9[1] = inv[4]; out9[2] = inv[8]
            out9[3] = inv[1]; out9[4] = inv[5]; out9[5] = inv[9]
            out9[6] = inv[2]; out9[7] = inv[6]; out9[8] = inv[10]
        } else {
            out9[0] = 1f; out9[1] = 0f; out9[2] = 0f
            out9[3] = 0f; out9[4] = 1f; out9[5] = 0f
            out9[6] = 0f; out9[7] = 0f; out9[8] = 1f
        }
    }
}

package com.nightmarehospital.game.graphics

object GeometryBuilder {

    fun createUnitBox(): Mesh {
        val v = floatArrayOf(
            // +Z
            -0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 0f, 1f,
             0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 1f, 1f,
             0.5f,  0.5f, 0.5f, 0f, 0f, 1f, 1f, 0f,
            -0.5f,  0.5f, 0.5f, 0f, 0f, 1f, 0f, 0f,
            // -Z
             0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 0f, 1f,
            -0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 1f, 1f,
            -0.5f,  0.5f, -0.5f, 0f, 0f, -1f, 1f, 0f,
             0.5f,  0.5f, -0.5f, 0f, 0f, -1f, 0f, 0f,
            // +X
             0.5f, -0.5f,  0.5f, 1f, 0f, 0f, 0f, 1f,
             0.5f, -0.5f, -0.5f, 1f, 0f, 0f, 1f, 1f,
             0.5f,  0.5f, -0.5f, 1f, 0f, 0f, 1f, 0f,
             0.5f,  0.5f,  0.5f, 1f, 0f, 0f, 0f, 0f,
            // -X
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f, 0f, 1f,
            -0.5f, -0.5f,  0.5f, -1f, 0f, 0f, 1f, 1f,
            -0.5f,  0.5f,  0.5f, -1f, 0f, 0f, 1f, 0f,
            -0.5f,  0.5f, -0.5f, -1f, 0f, 0f, 0f, 0f,
            // +Y
            -0.5f,  0.5f,  0.5f, 0f, 1f, 0f, 0f, 1f,
             0.5f,  0.5f,  0.5f, 0f, 1f, 0f, 1f, 1f,
             0.5f,  0.5f, -0.5f, 0f, 1f, 0f, 1f, 0f,
            -0.5f,  0.5f, -0.5f, 0f, 1f, 0f, 0f, 0f,
            // -Y
            -0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 0f, 1f,
             0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 1f, 1f,
             0.5f, -0.5f,  0.5f, 0f, -1f, 0f, 1f, 0f,
            -0.5f, -0.5f,  0.5f, 0f, -1f, 0f, 0f, 0f
        )
        val idx = IntArray(36)
        for (f in 0 until 6) {
            val vb = f * 4
            val ib = f * 6
            idx[ib] = vb; idx[ib + 1] = vb + 1; idx[ib + 2] = vb + 2
            idx[ib + 3] = vb; idx[ib + 4] = vb + 2; idx[ib + 5] = vb + 3
        }
        return Mesh(v, idx)
    }

    fun createFlatQuad(): Mesh {
        val v = floatArrayOf(
            -0.5f, 0f,  0.5f, 0f, 1f, 0f, 0f, 1f,
             0.5f, 0f,  0.5f, 0f, 1f, 0f, 1f, 1f,
             0.5f, 0f, -0.5f, 0f, 1f, 0f, 1f, 0f,
            -0.5f, 0f, -0.5f, 0f, 1f, 0f, 0f, 0f
        )
        return Mesh(v, intArrayOf(0, 1, 2, 0, 2, 3))
    }
}

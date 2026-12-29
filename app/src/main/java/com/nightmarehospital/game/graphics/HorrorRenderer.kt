package com.nightmarehospital.game.graphics

import android.content.Context
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.nightmarehospital.game.core.GameConfig
import com.nightmarehospital.game.core.GameEngine
import com.nightmarehospital.game.math.Mat4
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

class HorrorRenderer(
    private val context: Context,
    private val engine: GameEngine,
    private val config: GameConfig
) : GLSurfaceView.Renderer {

    private lateinit var mainShader: ShaderProgram
    private lateinit var dustShader: ShaderProgram
    private lateinit var textures: TextureManager
    private lateinit var glbLoader: GlbLoader
    private lateinit var boxMesh: Mesh
    private lateinit var quadMesh: Mesh
    private lateinit var particles: ParticleSystem

    private var killerModel: GlbModel? = null
    private var doorModel: GlbModel? = null

    private val modelMat = FloatArray(16)
    private val partMat = FloatArray(16)
    private val normalMat = FloatArray(9)
    private var flickerTime = 0f

    override fun onSurfaceCreated(gl: GL10?, eglConfig: EGLConfig?) {
        GLES30.glClearColor(0.02f, 0.025f, 0.028f, 1.0f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)

        mainShader = ShaderProgram.fromAssets(context, "shaders/pbr_horror.vert", "shaders/pbr_horror.frag")
        dustShader = ShaderProgram.fromAssets(context, "shaders/dust_particle.vert", "shaders/dust_particle.frag")
        textures = TextureManager(context)
        glbLoader = GlbLoader(context)
        boxMesh = GeometryBuilder.createUnitBox()
        quadMesh = GeometryBuilder.createFlatQuad()
        particles = ParticleSystem(140)

        // Preload key GLB models on GL thread
        killerModel = glbLoader.load("killer_body.glb")
        doorModel = glbLoader.load("door_panel.glb")
        for (p in engine.map.props) glbLoader.load(p.modelFile)
        for (i in engine.map.pickups) glbLoader.load(i.itemType.modelFile)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        engine.player.camera.setAspect(width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        val dt = engine.tick()
        flickerTime += dt
        val quality = config.graphicsQuality

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val cam = engine.player.camera
        val state = engine.state

        mainShader.use()
        mainShader.setMat4("uView", cam.viewMatrix)
        mainShader.setMat4("uProjection", cam.projMatrix)
        mainShader.setVec3("uCameraPos", cam.eyePos.x, cam.eyePos.y, cam.eyePos.z)
        mainShader.setVec3("uFogColor", 0.024f, 0.030f, 0.032f)
        mainShader.setFloat("uFogDensity", quality.fogDensity)
        mainShader.setFloat("uAmbientStrength", if (state.powerRestored) quality.ambientStrength * 1.45f else quality.ambientStrength)
        mainShader.setInt("uQualityLevel", quality.shaderLevel)

        // Flashlight uniform
        mainShader.setInt("uFlashlightOn", if (state.flashlightOn) 1 else 0)
        mainShader.setVec3("uFlashlightPos", cam.eyePos.x, cam.eyePos.y, cam.eyePos.z)
        mainShader.setVec3("uFlashlightDir", cam.forward.x, cam.forward.y, cam.forward.z)
        val batteryFactor = (state.flashlightBattery / 100f).coerceIn(0.15f, 1f)
        val lowFlicker = if (state.flashlightBattery < 18f && sin(flickerTime * 29f) > 0.6f) 0.45f else 1f
        mainShader.setFloat("uFlashlightPower", batteryFactor * lowFlicker)

        // Point lights (up to 8)
        val lights = engine.map.lights
        val count = lights.size.coerceAtMost(8)
        mainShader.setInt("uNumLights", count)
        for (i in 0 until count) {
            val l = lights[i]
            val active = !l.requiresPower || state.powerRestored
            val flick = if (l.flickers) (0.72f + 0.28f * sin(flickerTime * (6.5f + i * 2.1f))) else 1f
            val scale = if (active) flick else 0.14f
            mainShader.setVec3("uLightPos[$i]", l.pos.x, l.pos.y, l.pos.z)
            mainShader.setVec3("uLightColor[$i]", l.colorR * scale, l.colorG * scale, l.colorB * scale)
            mainShader.setFloat("uLightRadius[$i]", l.radius)
        }

        // 1. Rooms (floors & ceilings)
        for (r in engine.map.rooms) {
            val w = r.maxX - r.minX
            val d = r.maxZ - r.minZ
            val cx = (r.minX + r.maxX) * 0.5f
            val cz = (r.minZ + r.maxZ) * 0.5f
            val floorTex = textures.get(r.floorTexture)
            val floorNorm = if (r.floorTexture == "floor_tile_dirty.png") textures.get("floor_tile_normal.png") else 0

            Mat4.setTRS(modelMat, cx, 0f, cz, sx = w, sy = 1f, sz = d)
            drawMeshWithMaterial(quadMesh, modelMat, floorTex, floorNorm, r.uvScale, r.uvScale, 1f, 1f, 1f, 1f, 0.08f, 0.72f, 0f)

            if (r.hasCeiling) {
                val ceilTex = textures.get("ceiling_stained.png")
                Mat4.setTRS(modelMat, cx, 3.2f, cz, rotXDeg = 180f, sx = w, sy = 1f, sz = d)
                drawMeshWithMaterial(quadMesh, modelMat, ceilTex, 0, r.uvScale, r.uvScale, 0.8f, 0.8f, 0.78f, 1f, 0.02f, 0.9f, 0f)
            }
        }

        // 2. Walls
        for (w in engine.map.walls) {
            val tex = textures.get(w.texture)
            val norm = if (w.normalTexture.isNotEmpty()) textures.get(w.normalTexture) else 0
            Mat4.setTRS(modelMat, w.cx, w.cy, w.cz, sx = w.sx, sy = w.sy, sz = w.sz)
            drawMeshWithMaterial(boxMesh, modelMat, tex, norm, w.uvScaleX, w.uvScaleY, 1f, 1f, 1f, 1f, 0.05f, 0.85f, 0f)
        }

        // 3. Doors (animated GLB)
        doorModel?.let { dm ->
            for (door in engine.map.doors) {
                Mat4.setTRS(modelMat, door.pos.x, door.pos.y, door.pos.z, rotYDeg = door.getCurrentAngleDeg())
                drawModel(dm, modelMat, 0f)
            }
        }

        // 4. Environmental furniture & hospital props (GLB)
        for (prop in engine.map.props) {
            val model = glbLoader.load(prop.modelFile) ?: continue
            Mat4.setTRS(modelMat, prop.pos.x, prop.pos.y, prop.pos.z, rotYDeg = prop.rotYDeg, sx = prop.scale, sy = prop.scale, sz = prop.scale)
            drawModel(model, modelMat, 0f)
        }

        // 5. Interactive Pickups & Documents (gentle bob & spin)
        for (item in engine.map.pickups) {
            if (item.isCollected) continue
            val model = glbLoader.load(item.itemType.modelFile) ?: continue
            val bobY = 0.24f + sin(flickerTime * 2.8f + item.pos.x) * 0.06f
            Mat4.setTRS(modelMat, item.pos.x, bobY, item.pos.z, rotYDeg = flickerTime * 42f, sx = 1.25f, sy = 1.25f, sz = 1.25f)
            drawModel(model, modelMat, 0.22f)
        }

        // 6. Articulated Masked Killer (GLB hierarchical node animation!)
        drawKiller()

        // 7. Blood decals (blended transparent quads on floor)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glDepthMask(false)
        val bloodTex = textures.get("blood_decal.png")
        for (dec in engine.map.decals) {
            Mat4.setTRS(modelMat, dec.pos.x, dec.pos.y, dec.pos.z, rotYDeg = dec.rotYDeg, sx = dec.size, sy = 1f, sz = dec.size)
            drawMeshWithMaterial(quadMesh, modelMat, bloodTex, 0, 1f, 1f, 1f, 1f, 1f, 0.9f, 0.1f, 0.35f, 0f)
        }
        GLES30.glDepthMask(true)
        GLES30.glDisable(GLES30.GL_BLEND)

        // 8. Atmospheric floating dust particles
        particles.update(dt, cam.eyePos, quality.particleCount)
        particles.draw(dustShader, cam.viewMatrix, cam.projMatrix, quality.particleCount)
    }

    private fun drawKiller() {
        val km = killerModel ?: return
        val killer = engine.killer
        val anim = killer.animator

        Mat4.setTRS(modelMat, killer.position.x, killer.position.y + anim.torsoBob, killer.position.z, rotYDeg = killer.yawDeg)

        for (part in km.parts) {
            val local = FloatArray(16)
            Matrix.setIdentityM(local, 0)
            Matrix.translateM(local, 0, part.pivotX, part.pivotY, part.pivotZ)
            when (part.name) {
                "left_leg" -> Matrix.rotateM(local, 0, anim.leftLegAngle, 1f, 0f, 0f)
                "right_leg" -> Matrix.rotateM(local, 0, anim.rightLegAngle, 1f, 0f, 0f)
                "left_arm" -> Matrix.rotateM(local, 0, anim.leftArmAngle, 1f, 0f, 0f)
                "right_arm" -> Matrix.rotateM(local, 0, anim.rightArmAngle, 1f, 0f, 0f)
                "weapon" -> Matrix.rotateM(local, 0, anim.weaponSwing, 1f, 0f, 0f)
                "head" -> Matrix.rotateM(local, 0, anim.headYawOffset, 0f, 1f, 0f)
            }
            Matrix.multiplyMM(partMat, 0, modelMat, 0, local, 0)
            val tex = textures.get(part.textureName)
            val emissive = if (part.name == "head") 0.08f else 0f
            drawMeshWithMaterial(
                part.mesh, partMat, tex, 0, 1f, 1f,
                part.baseColor[0], part.baseColor[1], part.baseColor[2], part.baseColor[3],
                part.metallic, part.roughness, emissive
            )
        }
    }

    private fun drawModel(model: GlbModel, baseMat: FloatArray, emissive: Float) {
        for (part in model.parts) {
            val local = FloatArray(16)
            Matrix.setIdentityM(local, 0)
            Matrix.translateM(local, 0, part.pivotX, part.pivotY, part.pivotZ)
            Matrix.multiplyMM(partMat, 0, baseMat, 0, local, 0)
            val tex = textures.get(part.textureName)
            drawMeshWithMaterial(
                part.mesh, partMat, tex, 0, 1f, 1f,
                part.baseColor[0], part.baseColor[1], part.baseColor[2], part.baseColor[3],
                part.metallic, part.roughness, emissive
            )
        }
    }

    private fun drawMeshWithMaterial(
        mesh: Mesh,
        mat: FloatArray,
        albedoTex: Int,
        normalTex: Int,
        uvX: Float,
        uvY: Float,
        r: Float, g: Float, b: Float, a: Float,
        metallic: Float,
        roughness: Float,
        emissive: Float
    ) {
        Mat4.extractNormalMat3(mat, normalMat)
        mainShader.setMat4("uModel", mat)
        mainShader.setMat3("uNormalMatrix", normalMat)
        mainShader.setVec4("uBaseColor", r, g, b, a)
        mainShader.setVec2("uUvScale", uvX, uvY)
        mainShader.setFloat("uMetallic", metallic)
        mainShader.setFloat("uRoughness", roughness)
        mainShader.setFloat("uEmissive", emissive)

        if (albedoTex != 0) {
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, albedoTex)
            mainShader.setInt("uAlbedoMap", 0)
            mainShader.setInt("uUseAlbedoMap", 1)
        } else {
            mainShader.setInt("uUseAlbedoMap", 0)
        }

        if (normalTex != 0) {
            GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, normalTex)
            mainShader.setInt("uNormalMap", 1)
            mainShader.setInt("uUseNormalMap", 1)
        } else {
            mainShader.setInt("uUseNormalMap", 0)
        }

        mesh.draw()
    }

    fun release() {
        textures.releaseAll()
        glbLoader.releaseAll()
        boxMesh.release()
        quadMesh.release()
        mainShader.release()
        dustShader.release()
    }
}

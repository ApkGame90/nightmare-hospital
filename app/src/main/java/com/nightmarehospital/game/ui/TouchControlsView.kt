package com.nightmarehospital.game.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class TouchControlsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var onMoveChanged: ((x: Float, y: Float) -> Unit)? = null
    var onLookChanged: ((dx: Float, dy: Float) -> Unit)? = null
    var touchSensitivity: Float = 1.0f

    private var movePointerId = -1
    private var lookPointerId = -1
    private var joyCenterX = 0f
    private var joyCenterY = 0f
    private var joyThumbX = 0f
    private var joyThumbY = 0f
    private val joyRadius = 120f

    private var lastLookX = 0f
    private var lastLookY = 0f

    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(65, 220, 220, 210)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 190, 45, 45)
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (movePointerId != -1) {
            canvas.drawCircle(joyCenterX, joyCenterY, joyRadius, basePaint)
            canvas.drawCircle(joyThumbX, joyThumbY, 44f, thumbPaint)
        } else {
            val defaultX = width * 0.14f
            val defaultY = height * 0.72f
            canvas.drawCircle(defaultX, defaultY, joyRadius * 0.78f, basePaint)
            canvas.drawCircle(defaultX, defaultY, 28f, thumbPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                val x = event.getX(idx)
                val y = event.getY(idx)
                if (x < width * 0.45f && movePointerId == -1) {
                    movePointerId = id
                    joyCenterX = x
                    joyCenterY = y
                    joyThumbX = x
                    joyThumbY = y
                    invalidate()
                } else if (lookPointerId == -1) {
                    lookPointerId = id
                    lastLookX = x
                    lastLookY = y
                }
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val x = event.getX(i)
                    val y = event.getY(i)
                    if (id == movePointerId) {
                        val dx = x - joyCenterX
                        val dy = y - joyCenterY
                        val dist = hypot(dx, dy)
                        val clamped = dist.coerceAtMost(joyRadius)
                        if (dist > 1f) {
                            joyThumbX = joyCenterX + (dx / dist) * clamped
                            joyThumbY = joyCenterY + (dy / dist) * clamped
                        } else {
                            joyThumbX = x
                            joyThumbY = y
                        }
                        onMoveChanged?.invoke(
                            (joyThumbX - joyCenterX) / joyRadius,
                            -(joyThumbY - joyCenterY) / joyRadius
                        )
                        invalidate()
                    } else if (id == lookPointerId) {
                        val dx = (x - lastLookX) * 0.22f * touchSensitivity
                        val dy = (lastLookY - y) * 0.18f * touchSensitivity
                        lastLookX = x
                        lastLookY = y
                        onLookChanged?.invoke(-dx, dy)
                    }
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                if (id == movePointerId || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    movePointerId = -1
                    onMoveChanged?.invoke(0f, 0f)
                    invalidate()
                }
                if (id == lookPointerId || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    lookPointerId = -1
                }
            }
        }
        return true
    }
}

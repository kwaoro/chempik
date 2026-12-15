package com.example.chempik.PRESENTATION.gamecircle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.random.Random

class CircleGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private class Ring(var cx: Float, var cy: Float, var r: Float)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#F857A6")
    }

    private val rings = mutableListOf<Ring>()
    private var started = false
    private var nextIndex = 0 // очереди: 0 — самое большое кольцо

    var onGameStarted: (() -> Unit)? = null
    var onGameFinished: (() -> Unit)? = null
    var onWrongTap: (() -> Unit)? = null

    private fun dp(v: Int) = v * resources.displayMetrics.density

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (!started) buildStartRings()
    }

    // Состояние Start: концентрические кольца в центре, как на макете
    private fun buildStartRings() {
        rings.clear()
        val maxR = min(width, height) * 0.22f
        val count = 8
        for (i in 0 until count) {
            rings.add(Ring(width / 2f, height / 2f, maxR * (count - i) / count))
        }
        nextIndex = 0
    }

    private fun scatter() {
        rings.clear()
        val padding = dp(24)
        for (i in 0 until 8) {
            val r = dp(30) + Random.nextFloat() * dp(55)
            rings.add(
                Ring(
                    padding + Random.nextFloat() * (width - 2 * padding),
                    padding + Random.nextFloat() * (height - 2 * padding),
                    r
                )
            )
        }
        // сортируем по убыванию радиуса: первый в очереди — самый большой
        rings.sortByDescending { it.r }
        nextIndex = 0
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true

        if (!started) {
            started = true
            scatter()
            onGameStarted?.invoke()
            invalidate()
            return true
        }

        val tolerance = paint.strokeWidth * 2

        // ищем кольцо, чью линию задел тап
        var hitIndex = -1
        var bestDist = Float.MAX_VALUE
        rings.forEachIndexed { i, ring ->
            if (i < nextIndex) return@forEachIndexed // собранные не реагируют
            val dist = abs(hypot(event.x - ring.cx, event.y - ring.cy) - ring.r)
            if (dist <= tolerance && dist < bestDist) {
                bestDist = dist
                hitIndex = i
            }
        }
        if (hitIndex == -1) return true

        if (hitIndex == nextIndex) {
            nextIndex++
            invalidate()
            if (nextIndex == rings.size) onGameFinished?.invoke()
        } else {
            onWrongTap?.invoke()
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.strokeWidth = dp(6)
        rings.forEachIndexed { i, ring ->
            if (started && i < nextIndex) return@forEachIndexed // собранные исчезают
            canvas.drawCircle(ring.cx, ring.cy, ring.r, paint)
        }
    }
}

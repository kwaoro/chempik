package com.example.chempik.PRESENTATION.statistics

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

// Ломаная линия на карточке earnings — белый путь по случайным точкам-заглушке
class SparkView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    // точки 0..1 — высота линии в каждой позиции; потом заменится данными сервера
    var values: List<Float> = listOf(0.4f, 0.7f, 0.3f, 0.9f, 0.5f, 0.8f, 0.35f, 1f, 0.6f, 0.75f, 0.45f)
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2) return
        val stroke = 2.dp
        paint.strokeWidth = stroke
        val inset = stroke
        path.reset()
        values.forEachIndexed { i, v ->
            val x = inset + i * (width - 2 * inset) / (values.size - 1)
            val y = inset + (1 - v) * (height - 2 * inset)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, paint)
    }

    private val Int.dp get() = (this * resources.displayMetrics.density).toFloat()
}

// Кольцо Played Games: серый трек + розовый сегмент + синий сегмент
// Кольцо Played Games: серый трек + розовый сегмент + синий сегмент
// Кольцо Played Games: серый трек + розовый сегмент + синий сегмент
// Кольцо Played Games: серый трек + розовый сегмент + синий поверх
class DonutView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(cx, cy)

        // 1) серый трек: верхне-левая четверть, от 9 часов (180°) до 12 (270°)
        arc(canvas, cx, cy, r * 0.70f, r * 0.14f, 180f, 90f, 0xFFEDEDED.toInt())

        // 2) светлая розовая подложка — шире основного сегмента, эффект «слоёв»
        arc(canvas, cx, cy, r * 0.70f, r * 0.22f, -90f, 270f, 0x40F857A6)

        // 3) основной розовый сегмент: больше половины круга, от 12 часов до 9
        arc(canvas, cx, cy, r * 0.70f, r * 0.15f, -90f, 270f, 0xFFFF5C8A.toInt())

        // 4) синий поверх розового: от 12 часов по часовой, вынесен наружу
        arc(canvas, cx, cy, r * 0.80f, r * 0.16f, -90f, 90f, 0xFF7EC0EE.toInt())
    }

    private fun arc(
        canvas: Canvas, cx: Float, cy: Float, radius: Float, stroke: Float,
        startDeg: Float, sweep: Float, color: Int
    ) {
        paint.strokeWidth = stroke
        paint.color = color
        paint.strokeCap = Paint.Cap.BUTT
        val half = stroke / 2f
        rect.set(cx - radius - half, cy - radius - half, cx + radius + half, cy + radius + half)
        canvas.drawArc(rect, startDeg, sweep, false, paint)
    }
}

// Столбики Scheduled Games: серая пиллюра + розовое заполнение + подписи дней
class BarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
        textSize = 12.dp
        textAlign = Paint.Align.CENTER
    }
    private val rect = RectF()

    var days = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
    // высоты 0..1, заглушки с макета
    var values = listOf(0.55f, 0.75f, 0.35f, 0.2f, 0.55f, 0.7f, 0.9f)
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val labelH = 20.dp
        val chartH = height - labelH
        val gap = 8.dp
        val barW = (width - gap * (days.size - 1)) / days.size

        bgPaint.color = 0xFFEDEDED.toInt()
        barPaint.color = 0xFFFF5C8A.toInt()

        days.forEachIndexed { i, day ->
            val x = i * (barW + gap)
            // серая пиллюра на всю высоту графика
            rect.set(x, 0f, x + barW, chartH)
            canvas.drawRoundRect(rect, barW / 2f, barW / 2f, bgPaint)
            // розовое заполнение снизу
            val barH = values[i] * chartH
            rect.set(x, chartH - barH, x + barW, chartH)
            canvas.drawRoundRect(rect, barW / 2f, barW / 2f, barPaint)
            // подпись дня
            canvas.drawText(day, x + barW / 2f, chartH + 16.dp, textPaint)
        }
    }

    private val Int.dp get() = (this * resources.displayMetrics.density).toFloat()
}

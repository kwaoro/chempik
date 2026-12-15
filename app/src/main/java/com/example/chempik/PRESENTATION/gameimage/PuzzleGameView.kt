package com.example.chempik.PRESENTATION.gameimage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.min
import kotlin.random.Random

class PuzzleGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        private const val GRID = 3
    }

    private var bitmap: Bitmap? = null
    private val srcRects = mutableListOf<Rect>()        // кусок i — его область на исходной картинке
    private val pieces = IntArray(GRID * GRID) { it }    // клетка -> номер куска

    private val piecePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 2f * resources.displayMetrics.density
        alpha = 200
    }

    private val boardRect = RectF()
    private var cellSize = 0f

    private var selectedCell = -1
    private var dragX = 0f
    private var dragY = 0f
    private var started = false

    var onGameStarted: (() -> Unit)? = null
    var onGameFinished: (() -> Unit)? = null

    /** Рандом по игре: активити выбирает картинку на весь бой */
    fun setPuzzleImage(resId: Int) {
        bitmap = BitmapFactory.decodeResource(resources, resId)
        computeSrcRects()
        shuffle()
        invalidate()
    }

    // --- подготовка ---

    private fun computeSrcRects() {
        val bmp = bitmap ?: return
        // центр-кроп до квадрата, чтобы кусочки не растягивались
        val side = min(bmp.width, bmp.height)
        val left = (bmp.width - side) / 2
        val top = (bmp.height - side) / 2
        val piece = side / GRID
        srcRects.clear()
        for (row in 0 until GRID) {
            for (col in 0 until GRID) {
                srcRects.add(
                    Rect(left + col * piece, top + row * piece,
                        left + (col + 1) * piece, top + (row + 1) * piece)
                )
            }
        }
    }

    private fun shuffle() {
        do {
            for (i in pieces.size - 1 downTo 1) {
                val j = Random.nextInt(i + 1)
                val t = pieces[i]; pieces[i] = pieces[j]; pieces[j] = t
            }
        } while (isSolved()) // перемешали в «уже собрано» — перемешиваем снова
    }

    private fun isSolved(): Boolean = pieces.indices.all { pieces[it] == it }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val side = min(w, h).toFloat()
        val left = (w - side) / 2f
        val top = (h - side) / 2f
        boardRect.set(left, top, left + side, top + side)
        cellSize = side / GRID
        invalidate()
    }

    // --- взаимодействие ---

    private fun cellAt(x: Float, y: Float): Int? {
        if (!boardRect.contains(x, y)) return null
        val col = ((x - boardRect.left) / cellSize).toInt().coerceIn(0, GRID - 1)
        val row = ((y - boardRect.top) / cellSize).toInt().coerceIn(0, GRID - 1)
        return row * GRID + col
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val cell = cellAt(event.x, event.y) ?: return true
                selectedCell = cell
                dragX = event.x; dragY = event.y
                if (!started) {
                    started = true
                    onGameStarted?.invoke() // первый ход — таймер пошёл
                }
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> {
                if (selectedCell != -1) {
                    dragX = event.x; dragY = event.y
                    invalidate()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (selectedCell != -1) {
                    val target = cellAt(event.x, event.y)
                    if (target != null && target != selectedCell) {
                        // обмен кусочками местами
                        val t = pieces[target]
                        pieces[target] = pieces[selectedCell]
                        pieces[selectedCell] = t
                        if (isSolved()) {
                            selectedCell = -1
                            invalidate()
                            onGameFinished?.invoke() // собрано — игра завершается автоматически
                            return true
                        }
                    }
                    selectedCell = -1
                    invalidate()
                }
            }
        }
        return true
    }

    // --- отрисовка ---

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bmp = bitmap ?: return

        // все кусочки по своим клеткам, кроме поднятого
        for (cell in pieces.indices) {
            if (cell == selectedCell) continue
            drawPiece(canvas, bmp, pieces[cell], cellRect(cell))
        }

        // поднятый кусочек едет за пальцем
        if (selectedCell != -1) {
            val lifted = RectF(
                dragX - cellSize / 2, dragY - cellSize / 2,
                dragX + cellSize / 2, dragY + cellSize / 2
            )
            drawPiece(canvas, bmp, pieces[selectedCell], lifted)
        }

        // сетка поверх — видны границы клеток
        for (i in 1 until GRID) {
            val offset = i * cellSize
            canvas.drawLine(boardRect.left + offset, boardRect.top,
                boardRect.left + offset, boardRect.bottom, linePaint)
            canvas.drawLine(boardRect.left, boardRect.top + offset,
                boardRect.right, boardRect.top + offset, linePaint)
        }
    }

    private fun cellRect(cell: Int): RectF {
        val col = cell % GRID
        val row = cell / GRID
        return RectF(
            boardRect.left + col * cellSize, boardRect.top + row * cellSize,
            boardRect.left + (col + 1) * cellSize, boardRect.top + (row + 1) * cellSize
        )
    }

    private fun drawPiece(canvas: Canvas, bmp: Bitmap, piece: Int, dst: RectF) {
        if (piece !in srcRects.indices) return
        canvas.drawBitmap(bmp, srcRects[piece], dst, piecePaint)
    }
}

package com.venice.s2vision

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.view.View

class EspView(ctx: Context) : View(ctx) {

    var imgW = 1
    var imgH = 1
    var thickness = 5f
    var lines = true
    var color = 0xFFFF3030.toInt()
    var boxes: List<Pair<Vision.Box, Long>> = emptyList()

    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.YELLOW
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        alpha = 150
    }

    override fun onDraw(c: Canvas) {
        if (width == 0 || height == 0) return
        val sx = width.toFloat() / imgW
        val sy = height.toFloat() / imgH
        val now = SystemClock.elapsedRealtime()

        stroke.strokeWidth = thickness
        stroke.color = color
        fill.color = color
        fill.alpha = 55
        linePaint.color = color

        val cxScreen = width / 2f
        val cyScreen = height / 2f

        for ((b, t) in boxes) {
            if (now - t > 600) continue
            val l = b.l * sx
            val r = b.r * sx
            val top = b.t * sy
            val bot = b.b * sy
            val w = r - l
            val h = bot - top
            val cx = (l + r) / 2f

            // полупрозрачная заливка — силуэт врага заметен сразу
            c.drawRect(l, top, r, bot, fill)
            // толстая яркая рамка
            c.drawRect(l, top, r, bot, stroke)
            // линия от центра экрана к врагу
            if (lines) c.drawLine(cxScreen, cyScreen, cx, (top + bot) / 2f, linePaint)
            // жёлтая точка на голове (верх 14% рамки)
            val headY = top + h * 0.14f
            val headR = (w * 0.13f).coerceIn(8f, 24f)
            c.drawCircle(cx, headY, headR, headPaint)
        }
    }
}

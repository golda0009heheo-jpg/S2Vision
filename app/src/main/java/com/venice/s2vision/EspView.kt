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
    var thickness = 6f
    var lines = true
    var color = 0xFFFF2D2D.toInt()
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
        alpha = 160
    }
    private val fovPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = 0xFFFF2D2D.toInt()
        alpha = 90
    }

    override fun onDraw(c: Canvas) {
        if (width == 0 || height == 0 || imgW <= 0 || imgH <= 0) return
        val sx = width.toFloat() / imgW
        val sy = height.toFloat() / imgH
        val now = SystemClock.elapsedRealtime()

        stroke.strokeWidth = thickness
        stroke.color = color
        fill.color = color
        fill.alpha = 60
        linePaint.color = color

        val cxScreen = width / 2f
        val cyScreen = height / 2f

        c.drawCircle(cxScreen, cyScreen, height * 0.35f, fovPaint)

        for ((b, t) in boxes) {
            if (now - t > 700) continue
            val l = b.l * sx
            val r = b.r * sx
            val top = b.t * sy
            val bot = b.b * sy
            val w = r - l
            val h = bot - top
            val cx = (l + r) / 2f

            c.drawRect(l, top, r, bot, fill)
            c.drawRect(l, top, r, bot, stroke)

            if (lines) c.drawLine(cxScreen, cyScreen, cx, (top + bot) / 2f, linePaint)

            val headY = top + h * 0.14f
            val headR = (w * 0.14f).coerceIn(8f, 26f)
            c.drawCircle(cx, headY, headR, headPaint)
            c.drawLine(cx, top - 18f, cx, top - 4f, stroke)
        }
    }
}

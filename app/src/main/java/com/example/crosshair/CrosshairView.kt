package com.example.crosshair

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

class CrosshairView(ctx: Context, private val prefs: Prefs) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val d = ctx.resources.displayMetrics.density

    override fun onDraw(c: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val t = prefs.thickness * d
        paint.color = prefs.color
        paint.strokeWidth = t
        when (prefs.shape) {
            0 -> {
                paint.style = Paint.Style.STROKE
                val gap = t * 2
                c.drawLine(cx, 0f, cx, cy - gap, paint)
                c.drawLine(cx, cy + gap, cx, height.toFloat(), paint)
                c.drawLine(0f, cy, cx - gap, cy, paint)
                c.drawLine(cx + gap, cy, width.toFloat(), cy, paint)
                paint.style = Paint.Style.FILL
                c.drawCircle(cx, cy, t / 2, paint)
            }
            1 -> {
                paint.style = Paint.Style.FILL
                c.drawCircle(cx, cy, t * 1.5f, paint)
            }
            else -> {
                paint.style = Paint.Style.STROKE
                c.drawCircle(cx, cy, width / 2f - t, paint)
                paint.style = Paint.Style.FILL
                c.drawCircle(cx, cy, t, paint)
            }
        }
    }
}

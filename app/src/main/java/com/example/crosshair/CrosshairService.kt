package com.example.crosshair

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager

class CrosshairService : Service() {
    private var view: CrosshairView? = null

    companion object { @Volatile var running = false }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        show()
        running = true
        return START_STICKY
    }

    private fun show() {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        view?.let { runCatching { wm.removeView(it) } }
        val prefs = Prefs(this)
        val size = (prefs.sizeDp * resources.displayMetrics.density).toInt()
        val v = CrosshairView(this, prefs)
        val lp = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }
        wm.addView(v, lp)
        view = v
    }

    override fun onDestroy() {
        running = false
        view?.let { runCatching { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it) } }
        view = null
        super.onDestroy()
    }
}

package com.example.crosshair

import android.content.Context
import android.graphics.Color

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("cfg", Context.MODE_PRIVATE)
    var sizeDp: Int
        get() = sp.getInt("size", 40)
        set(v) = sp.edit().putInt("size", v).apply()
    var thickness: Int
        get() = sp.getInt("thick", 2)
        set(v) = sp.edit().putInt("thick", v).apply()
    var color: Int
        get() = sp.getInt("color", Color.RED)
        set(v) = sp.edit().putInt("color", v).apply()
    // 0 = plus, 1 = dot, 2 = circle + dot
    var shape: Int
        get() = sp.getInt("shape", 0)
        set(v) = sp.edit().putInt("shape", v).apply()
}

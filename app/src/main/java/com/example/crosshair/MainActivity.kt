package com.example.crosshair

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var prefs: Prefs

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        prefs = Prefs(this)
        val d = resources.displayMetrics.density
        val pad = (16 * d).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }

        fun label(t: String) = TextView(this).apply { text = t; setPadding(0, pad, 0, 0) }

        val toggle = Button(this)
        fun updateToggle() { toggle.text = if (CrosshairService.running) "Matikan Crosshair" else "Nyalakan Crosshair" }
        toggle.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                Toast.makeText(this, "Izinkan 'Tampil di atas aplikasi lain'", Toast.LENGTH_LONG).show()
            } else {
                val svc = Intent(this, CrosshairService::class.java)
                if (CrosshairService.running) stopService(svc) else startService(svc)
                CrosshairService.running = !CrosshairService.running
                updateToggle()
            }
        }
        updateToggle()
        root.addView(toggle)

        fun apply() {
            if (CrosshairService.running) startService(Intent(this, CrosshairService::class.java))
        }

        fun seek(title: String, max: Int, min: Int, value: Int, onChange: (Int) -> Unit) {
            root.addView(label(title))
            root.addView(SeekBar(this).apply {
                this.max = max - min
                progress = value - min
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) { onChange(p + min); apply() }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            })
        }
        seek("Ukuran", 120, 16, prefs.sizeDp) { prefs.sizeDp = it }
        seek("Ketebalan", 8, 1, prefs.thickness) { prefs.thickness = it }

        fun row(title: String, items: List<Pair<String, () -> Unit>>) {
            root.addView(label(title))
            val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            items.forEach { (name, action) ->
                r.addView(Button(this).apply {
                    text = name
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    setOnClickListener { action(); apply() }
                })
            }
            root.addView(r)
        }
        row("Bentuk", listOf(
            "Plus" to { prefs.shape = 0 },
            "Titik" to { prefs.shape = 1 },
            "Lingkaran" to { prefs.shape = 2 }
        ))
        row("Warna", listOf(
            "Merah" to { prefs.color = Color.RED },
            "Hijau" to { prefs.color = Color.GREEN },
            "Biru" to { prefs.color = Color.CYAN },
            "Kuning" to { prefs.color = Color.YELLOW }
        ))

        root.addView(TextView(this).apply {
            text = "\nTambahkan tile 'Crosshair' lewat Edit di Control Center / Quick Settings."
            setPadding(0, pad, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() { super.onResume(); recreateIfNeeded() }
    private fun recreateIfNeeded() {}
}

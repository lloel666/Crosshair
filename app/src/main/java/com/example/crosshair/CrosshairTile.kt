package com.example.crosshair

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class CrosshairTile : TileService() {

    override fun onStartListening() = refresh()

    override fun onClick() {
        if (!Settings.canDrawOverlays(this)) {
            val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivityAndCollapse(i)
            return
        }
        val svc = Intent(this, CrosshairService::class.java)
        if (CrosshairService.running) stopService(svc) else startService(svc)
        CrosshairService.running = !CrosshairService.running
        refresh()
    }

    private fun refresh() {
        val t = qsTile ?: return
        t.state = if (CrosshairService.running) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        t.updateTile()
    }
}

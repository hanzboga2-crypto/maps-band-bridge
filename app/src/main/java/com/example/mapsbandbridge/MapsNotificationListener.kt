package com.example.mapsbandbridge

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat

class MapsNotificationListener : NotificationListenerService() {

    private var lastSentTime = 0L
    private var lastContent = ""

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.google.android.apps.maps") return

        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getString(Notification.EXTRA_TEXT) ?: ""

        if (title.isEmpty() && text.isEmpty()) return

        val formatted = parseDirection(title, text)
        val combinedContent = "${formatted.first}|${formatted.second}"

        val currentTime = System.currentTimeMillis()
        if (combinedContent != lastContent && (currentTime - lastSentTime > 4000)) {
            sendToHuaweiBand(formatted.first, formatted.second)
            lastContent = combinedContent
            lastSentTime = currentTime
        }
    }

    private fun parseDirection(title: String, text: String): Pair<String, String> {
        val combined = "$title $text".lowercase()

        val arrow = when {
            combined.contains("putar balik") || combined.contains("u-turn") -> "↩"
            combined.contains("bundaran") || combined.contains("roundabout") -> "↻"
            combined.contains("serong kiri") || combined.contains("slight left") -> "↖"
            combined.contains("serong kanan") || combined.contains("slight right") -> "↗"
            combined.contains("kiri") || combined.contains("left") -> "⬅"
            combined.contains("kanan") || combined.contains("right") -> "➡"
            combined.contains("lurus") || combined.contains("straight") -> "⬆"
            else -> "📍"
        }

        return Pair("$arrow $title", text)
    }

    private fun sendToHuaweiBand(title: String, content: String) {
        val builder = NotificationCompat.Builder(this, "maps_band_channel")
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, builder.build())
    }
}

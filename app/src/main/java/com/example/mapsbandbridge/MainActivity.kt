package com.example.mapsbandbridge

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 128, 64, 64)
        }

        val statusText = TextView(this).apply {
            text = "Maps Band Bridge untuk Huawei Band 9\n\n1. Beri Izin Notifikasi (Android 13+)\n2. Aktifkan Akses Notifikasi\n3. Aktifkan aplikasi ini di Huawei Health"
            textSize = 16f
            setPadding(0, 0, 0, 48)
        }

        val btnPermission = Button(this).apply {
            text = "1. Aktifkan Akses Notifikasi"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        val btnTest = Button(this).apply {
            text = "2. Kirim Tes Panah ke Jam"
            setOnClickListener {
                sendTestNotification()
            }
        }

        layout.addView(statusText)
        layout.addView(btnPermission)
        layout.addView(btnTest)
        setContentView(layout)

        requestNotificationPermission()
        createNotificationChannel()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "maps_band_channel",
                "Navigasi Huawei Band",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Meneruskan instruksi arah Google Maps ke Huawei Band 9"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun sendTestNotification() {
        val builder = NotificationCompat.Builder(this, "maps_band_channel")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("➡ 100 m Belok Kanan")
            .setContentText("Jl. Pajajaran, Bogor (Tes Koneksi)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(999, builder.build())
        Toast.makeText(this, "Notifikasi tes dikirim!", Toast.LENGTH_SHORT).show()
    }
}

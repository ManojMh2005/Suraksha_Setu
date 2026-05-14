package com.example.myapplication

import android.app.*
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.IBinder
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ShakeService : Service() {

    private lateinit var sensorManager: SensorManager
    private lateinit var shakeDetector: ShakeDetector
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()

        shakeDetector = ShakeDetector {
            sendSosFromShake()
        }

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorManager.registerListener(
            shakeDetector,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_UI
        )
    }

    private fun sendSosFromShake() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("safeCircle")
            .get()
            .addOnSuccessListener { result ->
                val sms = SmsManager.getDefault()
                val msg = "🚨 SHAKE SOS! I need help! This was triggered automatically."
                for (doc in result) {
                    val phone = doc.getString("phone") ?: continue
                    try { sms.sendTextMessage(phone, null, msg, null, null) } catch (e: Exception) {}
                }
            }
    }

    private fun startForegroundNotification() {
        val channelId = "shake_service"
        val channel = NotificationChannel(
            channelId, "Shake SOS Service",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Suraksha-Setu Active")
            .setContentText("Shake 3 times to trigger SOS 🛡️")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(shakeDetector)
    }
}
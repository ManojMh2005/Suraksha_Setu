package com.example.myapplication

import android.content.Context
import android.telephony.SmsManager
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object SmsHelper {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun sendSosToAllContacts(context: Context, lat: Double, lng: Double) {
        val userId = auth.currentUser?.uid ?: "default_user"
        val locationUrl = "https://maps.google.com/?q=$lat,$lng"
        val message = "🚨 SOS ALERT! I need help!\nMy live location: $locationUrl"

        db.collection("users")
            .document(userId)
            .collection("contacts")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(context, "No emergency contacts found!", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                val smsManager = SmsManager.getDefault()
                var sentCount = 0

                for (doc in result) {
                    val contact = doc.toObject(Contact::class.java)
                    try {
                        smsManager.sendTextMessage(
                            contact.phone, null, message, null, null
                        )
                        sentCount++
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Failed to send to ${contact.name}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                Toast.makeText(
                    context,
                    "SOS sent to $sentCount contact(s)!",
                    Toast.LENGTH_LONG
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to fetch contacts", Toast.LENGTH_SHORT).show()
            }
    }
}
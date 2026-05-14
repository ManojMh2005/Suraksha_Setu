package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.animation.AnimatorInflater
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment : Fragment() {

    private lateinit var locationHelper: LocationHelper
    private var locationText: TextView? = null
    private var sosButton: Button? = null
    private var currentLat = 0.0
    private var currentLng = 0.0

    // ✅ Siren variables
    private var sirenPlayer: MediaPlayer? = null
    private var isSirenOn = false

    private val locLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) fetchLocation()
    }

    private val smsLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) sendSos() else Toast.makeText(requireContext(), "SMS permission denied", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        locationText = view.findViewById(R.id.locationText)
        sosButton = view.findViewById(R.id.sosButton)
        // Add this import at top of file


// Add inside onViewCreated after sosButton is found:
        val pulseRing = view.findViewById<View>(R.id.pulseRing)
        val pulseAnim = AnimatorInflater.loadAnimator(requireContext(), R.animator.pulse)
        pulseAnim.setTarget(pulseRing)
        pulseAnim.start()
        locationHelper = LocationHelper(requireContext())

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) fetchLocation()
        else locLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)

        sosButton?.setOnClickListener {
            if (!isSirenOn) {
                // ✅ Start siren
                startSiren()
                sosButton?.text = "🔴 STOP SOS"
                sosButton?.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#B71C1C")
                    )
            } else {
                // ✅ Stop siren
                stopSiren()
                sosButton?.text = "🆘 SOS"
                sosButton?.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#F44336")
                    )
            }

            // ✅ Also send SMS
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) sendSos()
            else smsLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    // ✅ Start siren from res/raw/siren.mp3
    private fun startSiren() {
        sirenPlayer = MediaPlayer.create(requireContext(), R.raw.siren)
        sirenPlayer?.isLooping = true
        sirenPlayer?.start()
        isSirenOn = true
    }

    // ✅ Stop siren
    private fun stopSiren() {
        sirenPlayer?.stop()
        sirenPlayer?.release()
        sirenPlayer = null
        isSirenOn = false
    }

    private fun fetchLocation() {
        locationHelper.getLocation { location ->
            if (location != null) {
                currentLat = location.latitude
                currentLng = location.longitude
                locationText?.text = getString(R.string.location_coordinates, location.latitude, location.longitude)
            } else {
                locationText?.text = getString(R.string.location_unavailable)
            }
        }
    }

    private fun sendSos() {
        if (currentLat == 0.0 && currentLng == 0.0) {
            Toast.makeText(requireContext(), "Location not ready yet", Toast.LENGTH_SHORT).show()
            return
        }
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("users").document(userId).collection("safeCircle")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(requireContext(), "No contacts found!", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }
                val msg = "🚨 SOS! I need help! Location: https://maps.google.com/?q=$currentLat,$currentLng"
                val sms = android.telephony.SmsManager.getDefault()
                var count = 0
                for (doc in result) {
                    val phone = doc.getString("phone") ?: continue
                    try { sms.sendTextMessage(phone, null, msg, null, null); count++ } catch (e: Exception) {}
                }
                Toast.makeText(requireContext(), "✅ SOS sent to $count contact(s)!", Toast.LENGTH_LONG).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopSiren() // ✅ auto stop siren when leaving screen
        locationText = null
        sosButton = null
    }
}
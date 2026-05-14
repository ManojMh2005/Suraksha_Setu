package com.example.myapplication.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.example.myapplication.R

class HelpFragment : Fragment(R.layout.fragment_help) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Tap to call
        view.findViewById<LinearLayout>(R.id.callPolice).setOnClickListener {
            dialNumber("100")
        }
        view.findViewById<LinearLayout>(R.id.callAmbulance).setOnClickListener {
            dialNumber("108")
        }
        view.findViewById<LinearLayout>(R.id.callWomen).setOnClickListener {
            dialNumber("1091")
        }
        view.findViewById<LinearLayout>(R.id.callDisaster).setOnClickListener {
            dialNumber("112")
        }
    }

    private fun dialNumber(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        startActivity(intent)
    }
}
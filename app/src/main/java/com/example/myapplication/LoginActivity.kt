package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginBtn: Button
    private lateinit var signupBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        nameInput     = findViewById(R.id.nameInput)
        emailInput    = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginBtn      = findViewById(R.id.loginBtn)
        signupBtn     = findViewById(R.id.signupBtn)

        loginBtn.setOnClickListener {
            val email    = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            } else {
                // TODO: Add real login logic here
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }

        signupBtn.setOnClickListener {
            val name
            = nameInput.text.toString().trim()
            val email    = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            } else {
                // TODO: Add real signup logic here
                Toast.makeText(this, getString(R.string.signup_success), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
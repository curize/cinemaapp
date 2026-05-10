package com.example.kinomobile

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE)
        val userName = prefs.getString("user_name", "Гость") ?: "Гость"
        val userEmail = prefs.getString("user_email", "") ?: ""

        findViewById<TextView>(R.id.tvProfileName).text = userName
        findViewById<TextView>(R.id.tvProfileEmail).text = userEmail
        findViewById<TextView>(R.id.tvAvatarInitials).text = userName.take(2).uppercase()
        findViewById<TextView>(R.id.tvTicketsCount).text = "0"

        findViewById<TextView>(R.id.btnLogout).setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
package com.example.kinomobile.models

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kinomobile.LoginActivity
import com.example.kinomobile.R
import com.example.kinomobile.ReportsActivity
import com.example.kinomobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminActivity : AppCompatActivity() {

    private var token = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE)
        token = prefs.getString("token", "") ?: ""

        if (token.isEmpty()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        loadDailyStats()
        setupButtons()
    }

    private fun loadDailyStats() {
        RetrofitClient.instance.getDailyStats("Bearer $token")
            .enqueue(object : Callback<DailyStats> {
                override fun onResponse(call: Call<DailyStats>, response: Response<DailyStats>) {
                    if (response.isSuccessful && response.body() != null) {
                        val stats = response.body()!!
                        findViewById<TextView>(R.id.tvTicketsSold).text = stats.tickets_sold.toString()
                        findViewById<TextView>(R.id.tvRevenue).text = "${String.format("%.0f", stats.revenue)} ₽"
                    } else {
                        findViewById<TextView>(R.id.tvTicketsSold).text = "0"
                        findViewById<TextView>(R.id.tvRevenue).text = "0 ₽"
                    }
                }

                override fun onFailure(call: Call<DailyStats>, t: Throwable) {
                    findViewById<TextView>(R.id.tvTicketsSold).text = "0"
                    findViewById<TextView>(R.id.tvRevenue).text = "0 ₽"
                }
            })
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnManageFilms).setOnClickListener {
            Toast.makeText(this, "Управление фильмами", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnManageSeances).setOnClickListener {
            Toast.makeText(this, "Управление сеансами", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnManageDiscounts).setOnClickListener {
            Toast.makeText(this, "Управление скидками", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnReports).setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }
        findViewById<Button>(R.id.btnManageClients).setOnClickListener {
            Toast.makeText(this, "Управление клиентами", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnLogoutAdmin).setOnClickListener {
            getSharedPreferences("cinema_prefs", MODE_PRIVATE).edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
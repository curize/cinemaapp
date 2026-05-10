package com.example.kinomobile

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kinomobile.models.DailyStats
import com.example.kinomobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReportsActivity : AppCompatActivity() {

    private var token = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        val prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE)
        token = prefs.getString("token", "") ?: ""

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.btnRefresh).setOnClickListener { loadStats() }

        loadStats()
    }

    private fun loadStats() {
        RetrofitClient.instance.getDailyStats("Bearer $token")
            .enqueue(object : Callback<DailyStats> {
                override fun onResponse(call: Call<DailyStats>, response: Response<DailyStats>) {
                    if (response.isSuccessful && response.body() != null) {
                        val stats = response.body()!!
                        findViewById<TextView>(R.id.tvTicketsSold).text = stats.tickets_sold.toString()
                        findViewById<TextView>(R.id.tvRevenue).text = "${String.format("%.0f", stats.revenue)} ₽"
                        findViewById<TextView>(R.id.tvRefunds).text = stats.refunds.toString()
                        findViewById<TextView>(R.id.tvTopFilm).text = stats.top_film
                    } else {
                        Toast.makeText(this@ReportsActivity, "Нет данных", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<DailyStats>, t: Throwable) {
                    Toast.makeText(this@ReportsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
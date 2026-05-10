package com.example.kinomobile

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kinomobile.models.Seance
import com.example.kinomobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var rvSeances: RecyclerView
    private var token = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE)
        token = prefs.getString("token", "") ?: ""

        if (token.isEmpty()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        rvSeances = findViewById(R.id.rvSeances)
        rvSeances.layoutManager = LinearLayoutManager(this)
        loadSeances()
    }

    private fun loadSeances() {
        RetrofitClient.instance.getSeances("Bearer $token").enqueue(object : Callback<List<Seance>> {
            override fun onResponse(call: Call<List<Seance>>, response: Response<List<Seance>>) {
                if (response.isSuccessful && response.body() != null) {
                    val list = response.body()!!
                    val adapter = SeanceAdapter(list) { seance ->
                        val intent = Intent(this@MainActivity, SeatSelectionActivity::class.java)
                        intent.putExtra("seance_id", seance.id)
                        intent.putExtra("base_price", seance.base_price)
                        intent.putExtra("token", token)
                        startActivity(intent)
                    }
                    rvSeances.adapter = adapter
                } else {
                    Toast.makeText(this@MainActivity, "Ошибка загрузки сеансов", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<List<Seance>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Сетевая ошибка", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
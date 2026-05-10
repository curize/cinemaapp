package com.example.kinomobile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kinomobile.models.Client
import com.example.kinomobile.models.Seance
import com.example.kinomobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CashierActivity : AppCompatActivity() {

    private var token = ""
    private var foundClient: Client? = null
    private var selectedSeance: Seance? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cashier)

        val prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE)
        token = prefs.getString("token", "") ?: ""

        if (token.isEmpty()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        findViewById<TextView>(R.id.tvCashierName).text = prefs.getString("user_name", "Кассир") ?: "Кассир"

        loadSeances()

        findViewById<Button>(R.id.btnSearchClient).setOnClickListener {
            val query = findViewById<EditText>(R.id.etClientSearch).text.toString().trim()
            if (query.isEmpty()) {
                Toast.makeText(this, "Введите email или телефон", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            searchClient(query)
        }

        findViewById<Button>(R.id.btnSellTicket).setOnClickListener {
            val client = foundClient
            val seance = selectedSeance
            if (client == null) {
                Toast.makeText(this, "Сначала найдите клиента", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (seance == null) {
                Toast.makeText(this, "Выберите сеанс", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, SeatSelectionActivity::class.java).apply {
                putExtra("seance_id", seance.id)
                putExtra("base_price", seance.base_price)
                putExtra("film_title", seance.title)
                putExtra("seance_info", "${seance.hall_name} • ${seance.start_time}")
                putExtra("token", token)
                putExtra("client_id", client.id)
                putExtra("discount_percent", client.discount_percent)
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnReturnTicket).setOnClickListener {
            Toast.makeText(this, "Возврат билетов — введите номер билета", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnLogoutCashier).setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun searchClient(query: String) {
        RetrofitClient.instance.searchClient("Bearer $token", query)
            .enqueue(object : Callback<Client> {
                override fun onResponse(call: Call<Client>, response: Response<Client>) {
                    if (response.isSuccessful && response.body() != null) {
                        foundClient = response.body()!!
                        displayClientInfo(foundClient!!)
                    } else {
                        findViewById<TextView>(R.id.cardClientInfo).visibility = View.GONE
                        Toast.makeText(this@CashierActivity, "Клиент не найден", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Client>, t: Throwable) {
                    Toast.makeText(this@CashierActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun displayClientInfo(client: Client) {
        findViewById<TextView>(R.id.cardClientInfo).visibility = View.VISIBLE
        findViewById<TextView>(R.id.tvClientName).text = client.full_name
        findViewById<TextView>(R.id.tvClientPhone).text = client.phone
        val discountText = if (client.discount_percent > 0) {
            "Льгота: ${client.discount_type_label} — −${client.discount_percent}%"
        } else {
            "Без льготы"
        }
        findViewById<TextView>(R.id.tvClientDiscount).text = discountText
    }

    private fun loadSeances() {
        RetrofitClient.instance.getSeances("Bearer $token")
            .enqueue(object : Callback<List<Seance>> {
                override fun onResponse(call: Call<List<Seance>>, response: Response<List<Seance>>) {
                    if (response.isSuccessful && response.body() != null) {
                        val seances = response.body()!!
                        val rv = findViewById<RecyclerView>(R.id.rvCashierSeances)
                        rv.layoutManager = LinearLayoutManager(this@CashierActivity)
                        val adapter = SeanceAdapter(seances) { seance ->
                            selectedSeance = seance
                            Toast.makeText(this@CashierActivity, "Выбран: ${seance.title}", Toast.LENGTH_SHORT).show()
                        }
                        rv.adapter = adapter
                    }
                }

                override fun onFailure(call: Call<List<Seance>>, t: Throwable) {
                    Toast.makeText(this@CashierActivity, "Ошибка загрузки сеансов", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
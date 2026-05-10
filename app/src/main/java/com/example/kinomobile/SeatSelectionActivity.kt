package com.example.kinomobile

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kinomobile.models.Seat
import com.example.kinomobile.models.TicketRequest
import com.example.kinomobile.models.TicketResponse
import com.example.kinomobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SeatSelectionActivity : AppCompatActivity() {
    private lateinit var rvSeats: RecyclerView
    private lateinit var btnBuy: Button
    private var token = ""
    private var seanceId = 0
    private var basePrice = 0.0
    private var selectedSeat: Seat? = null
    private lateinit var seatAdapter: SeatAdapter
    private var allSeats: List<List<Seat>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seat_selection)

        rvSeats = findViewById(R.id.rvSeats)
        btnBuy = findViewById(R.id.btnBuy)

        token = intent.getStringExtra("token") ?: ""
        seanceId = intent.getIntExtra("seance_id", 0)
        basePrice = intent.getDoubleExtra("base_price", 0.0)

        if (token.isEmpty() || seanceId == 0) {
            Toast.makeText(this, "Ошибка данных", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadHallLayout()
        btnBuy.setOnClickListener {
            if (selectedSeat != null) {
                buyTicket(selectedSeat!!)
            } else {
                Toast.makeText(this, "Выберите место", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadHallLayout() {
        RetrofitClient.instance.getHallLayout("Bearer $token", seanceId).enqueue(object : Callback<List<List<Seat>>> {
            override fun onResponse(call: Call<List<List<Seat>>>, response: Response<List<List<Seat>>>) {
                if (response.isSuccessful && response.body() != null) {
                    allSeats = response.body()!!
                    if (allSeats.isNotEmpty() && allSeats[0].isNotEmpty()) {
                        val cols = allSeats[0].size
                        rvSeats.layoutManager = GridLayoutManager(this@SeatSelectionActivity, cols)
                        seatAdapter = SeatAdapter(allSeats) { seat ->
                            selectedSeat = seat
                            btnBuy.isEnabled = true
                            Toast.makeText(
                                this@SeatSelectionActivity,
                                "Выбран ряд ${seat.row}, место ${seat.seat}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        rvSeats.adapter = seatAdapter
                    } else {
                        Toast.makeText(this@SeatSelectionActivity, "Нет данных о местах", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@SeatSelectionActivity, "Ошибка загрузки схемы зала", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<List<Seat>>>, t: Throwable) {
                Toast.makeText(this@SeatSelectionActivity, "Сетевая ошибка: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun buyTicket(seat: Seat) {
        val request = TicketRequest(seanceId, 1, seat.row, seat.seat, 0)
        RetrofitClient.instance.sellTicket("Bearer $token", request).enqueue(object : Callback<TicketResponse> {
            override fun onResponse(call: Call<TicketResponse>, response: Response<TicketResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val ticket = response.body()!!
                    Toast.makeText(
                        this@SeatSelectionActivity,
                        "Билет куплен! Цена: ${ticket.final_price} руб.",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Неизвестная ошибка"
                    Toast.makeText(this@SeatSelectionActivity, "Ошибка: $errorBody", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<TicketResponse>, t: Throwable) {
                Toast.makeText(this@SeatSelectionActivity, "Ошибка сети: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
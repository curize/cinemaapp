package com.example.kinomobile

import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import com.example.kinomobile.models.Seat

class SeatAdapter(
    private val seats: List<List<Seat>>,
    private val onSeatClick: (Seat) -> Unit
) : RecyclerView.Adapter<SeatAdapter.SeatViewHolder>() {

    class SeatViewHolder(val button: Button) : RecyclerView.ViewHolder(button)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeatViewHolder {
        val button = Button(parent.context)
        button.layoutParams = ViewGroup.LayoutParams(100, 100)
        return SeatViewHolder(button)
    }

    override fun onBindViewHolder(holder: SeatViewHolder, position: Int) {
        val rows = seats.size
        val cols = if (rows > 0) seats[0].size else 0
        val row = position / cols
        val col = position % cols
        val seat = seats[row][col]
        holder.button.text = seat.seat.toString()
        holder.button.isEnabled = seat.available
        holder.button.setBackgroundColor(if (seat.available) android.graphics.Color.GREEN else android.graphics.Color.GRAY)
        holder.button.setOnClickListener {
            if (seat.available) onSeatClick(seat)
        }
    }

    override fun getItemCount(): Int {
        if (seats.isEmpty()) return 0
        return seats.size * seats[0].size
    }
}
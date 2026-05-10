package com.example.kinomobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kinomobile.models.Seance

class SeanceAdapter(
    private val seances: List<Seance>,
    private val onItemClick: (Seance) -> Unit
) : RecyclerView.Adapter<SeanceAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvHall: TextView = itemView.findViewById(R.id.tvHall)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_seance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val seance = seances[position]
        holder.tvTitle.text = seance.title
        holder.tvHall.text = seance.hall_name

        // Берём только время из строки (пример: "2024-05-10T15:30:00" -> "15:30")
        val time = if (seance.start_time.length >= 16) {
            seance.start_time.substring(11, 16)
        } else {
            seance.start_time
        }
        holder.tvTime.text = time

        holder.tvPrice.text = "${seance.base_price} ₽"
        holder.itemView.setOnClickListener { onItemClick(seance) }
    }

    override fun getItemCount() = seances.size
}
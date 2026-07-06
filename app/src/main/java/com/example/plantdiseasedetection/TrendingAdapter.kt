package com.example.plantdiseasedetection

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TrendingAdapter(
    private val list: List<TrendingModel>
) : RecyclerView.Adapter<TrendingAdapter.TrendViewHolder>() {

    inner class TrendViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.imgTrending)
        val name: TextView = itemView.findViewById(R.id.tvTrendingName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrendViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.trending_item, parent, false)
        return TrendViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrendViewHolder, position: Int) {
        val item = list[position]
        holder.img.setImageResource(item.image)
        holder.name.text = item.name
    }

    override fun getItemCount(): Int = list.size
}

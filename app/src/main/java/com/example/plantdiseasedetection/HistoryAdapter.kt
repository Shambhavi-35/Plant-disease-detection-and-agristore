package com.example.plantdiseasedetection

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class HistoryAdapter(
    private val context: Context,
    private val historyList: MutableList<HistoryItem>,
    private val onDeleteClick: (position: Int) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    // This class holds the views for a single item
    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPlant: ImageView = itemView.findViewById(R.id.tvPlant)
        val tvDisease: TextView = itemView.findViewById(R.id.tvDisease)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    // Called when RecyclerView needs a new ViewHolder (a new item row)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view =
            LayoutInflater.from(context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    // Returns the total number of items in the list
    override fun getItemCount(): Int {
        return historyList.size
    }

    // Called to display the data at a specific position
    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val currentItem = historyList[position]

        // Bind data to the views
        holder.tvDisease.text = "Disease: ${currentItem.disease}"
        holder.tvDate.text = "Date: ${currentItem.date}"

        try {
            Glide.with(context).load(Uri.parse(currentItem.imageUri)).into(holder.ivPlant)
        } catch (e: Exception) {
            holder.ivPlant.setImageResource(R.drawable.ic_broken_image) // Fallback image
        }

        // Set the click listener for the delete button
        holder.btnDelete.setOnClickListener {
            onDeleteClick(position)
        }
    }
}

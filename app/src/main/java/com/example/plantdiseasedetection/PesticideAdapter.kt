package com.example.plantdiseasedetection

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PesticideAdapter(
    private val productList: List<Pesticide>,
    private val onClick: (Pesticide) -> Unit
) : RecyclerView.Adapter<PesticideAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.pesticide_item, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val item = productList[position]
        holder.tvName.text = item.name
        holder.tvPrice.text = item.price
        holder.img.setImageResource(item.imageRes)

        holder.btnViewDetails.setOnClickListener {
            onClick(item)
        }
    }

    override fun getItemCount(): Int = productList.size

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvPesticideName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPesticidePrice)
        val img: ImageView = itemView.findViewById(R.id.imgPesticide)
        val btnViewDetails: Button = itemView.findViewById(R.id.btnViewDetails)
    }
}

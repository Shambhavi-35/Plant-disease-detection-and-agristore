package com.example.plantdiseasedetection

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import android.content.Intent


class CheckoutActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        // Get product data from Intent
        val productName = intent.getStringExtra("productName") ?: "Unknown Product"
        val productPrice = intent.getStringExtra("productPrice") ?: "₹ 0"
        val productImage = intent.getIntExtra("productImage", R.drawable.ic_sample_crop)
        val quantity = intent.getIntExtra("quantity", 1)

        // Initialize views
        val imgProduct: ImageView = findViewById(R.id.img_checkout_product)
        val tvName: TextView = findViewById(R.id.tv_checkout_name)
        val tvPrice: TextView = findViewById(R.id.tv_checkout_price)
        val tvQuantity: TextView = findViewById(R.id.tv_checkout_quantity)
        val tvTotal: TextView = findViewById(R.id.tv_checkout_total)
        val placeOrderBtn: Button = findViewById(R.id.btn_place_order)
        val btnCancel: Button = findViewById(R.id.btn_cancel_checkout)

        // Set product details
        imgProduct.setImageResource(productImage)
        tvName.text = productName
        tvPrice.text = productPrice
        tvQuantity.text = "Quantity: $quantity"

        // Calculate total
        val numericPrice = productPrice.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
        val total = numericPrice * quantity
        tvTotal.text = "Total: ₹$total"

        // Button actions
        placeOrderBtn.setOnClickListener {
            val intent = Intent(this, OrderSuccessActivity::class.java)
            startActivity(intent)
        }

        btnCancel.setOnClickListener {
            Toast.makeText(this, "Order cancelled.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}

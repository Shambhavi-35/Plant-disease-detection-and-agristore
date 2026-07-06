package com.example.plantdiseasedetection

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class PlaceOrderActivity : AppCompatActivity() {

    private lateinit var mapImage: ImageView
    private lateinit var pinMarker: ImageView
    private lateinit var tvAddress: TextView
    private lateinit var btnRefresh: Button
    private lateinit var btnProceed: Button

    // Firestore reference
    private lateinit var db: FirebaseFirestore

    private val fakeAddresses = listOf(
        "No. 221, MG Road, Bengaluru, Karnataka",
        "Near Lalbagh Botanical Garden, Bengaluru",
        "Opp. Infosys Campus, Mysuru, Karnataka",
        "Plot 8, Tech Park, Hubballi, Karnataka"
    )

    private val fakeLatLngs = listOf(
        Pair(250f, 300f),
        Pair(320f, 260f),
        Pair(180f, 320f),
        Pair(260f, 280f)
    )

    private var currentIndex = 0
    private var selectedAddress = fakeAddresses[0]

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_place_order)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        db = FirebaseFirestore.getInstance()

        mapImage = findViewById(R.id.mapImage)
        pinMarker = findViewById(R.id.pinMarker)
        tvAddress = findViewById(R.id.tvCurrentAddress)
        btnRefresh = findViewById(R.id.btn_refresh_location)
        btnProceed = findViewById(R.id.btn_proceed_payment)

        tvAddress.text = "📍 $selectedAddress"

        // Animate marker pulse
        val pulse = ObjectAnimator.ofPropertyValuesHolder(
            pinMarker,
            PropertyValuesHolder.ofFloat("scaleX", 1f, 1.1f, 1f),
            PropertyValuesHolder.ofFloat("scaleY", 1f, 1.1f, 1f)
        )
        pulse.duration = 1200
        pulse.repeatCount = ObjectAnimator.INFINITE
        pulse.start()

        // Refresh fake location
        btnRefresh.setOnClickListener {
            currentIndex = (currentIndex + 1) % fakeAddresses.size
            selectedAddress = fakeAddresses[currentIndex]
            tvAddress.text = "📍 $selectedAddress"

            val latLng = fakeLatLngs[currentIndex]
            pinMarker.animate()
                .x(latLng.first + Random.nextInt(-10, 10))
                .y(latLng.second + Random.nextInt(-10, 10))
                .setDuration(800)
                .start()
        }

        // Proceed button -> save to Firestore + go to payment
        btnProceed.setOnClickListener {
            val intent = Intent(this, PaymentMethodActivity::class.java)
            startActivity(intent)
        }

    }

    private fun saveOrderToFirestore() {
        val orderData = hashMapOf(
            "orderId" to System.currentTimeMillis().toString(),
            "userName" to "Shambhavi",
            "productName" to "Organic Plant Pesticide",
            "price" to "₹299",
            "deliveryAddress" to selectedAddress,
            "paymentStatus" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("orders")
            .add(orderData)
            .addOnSuccessListener { documentRef ->
                Toast.makeText(this, "Order saved successfully!", Toast.LENGTH_SHORT).show()

                // Move to payment screen with delivery address
                val intent = Intent(this, PaymentMethodActivity::class.java)
                intent.putExtra("deliveryAddress", selectedAddress)
                intent.putExtra("orderId", documentRef.id)
                startActivity(intent)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

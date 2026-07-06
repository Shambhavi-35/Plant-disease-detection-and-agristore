package com.example.plantdiseasedetection

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class PaymentMethodActivity : AppCompatActivity() {

    private lateinit var radioGroup: RadioGroup
    private lateinit var rbDemoCard: RadioButton
    private lateinit var rbDemoUpi: RadioButton
    private lateinit var rbCod: RadioButton
    private lateinit var btnSimulatePayment: Button
    private lateinit var tvAddressShown: TextView

    private var selectedPayment: String = "Cash on Delivery"
    private var deliveryAddress: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_method)

        // Initialize views
        radioGroup = findViewById(R.id.rg_payment)
        rbDemoCard = findViewById(R.id.rb_demo_card)
        rbDemoUpi = findViewById(R.id.rb_demo_upi)
        rbCod = findViewById(R.id.rb_cod)
        btnSimulatePayment = findViewById(R.id.btn_simulate_payment)
        tvAddressShown = findViewById(R.id.tv_address_shown)

        // Get or simulate delivery address
        deliveryAddress = intent.getStringExtra("deliveryAddress")
            ?: "12th Cross Road, Indiranagar, Bengaluru"
        tvAddressShown.text = "📍 Deliver to: $deliveryAddress"

        // Handle payment method selection
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            selectedPayment = when (checkedId) {
                R.id.rb_demo_card -> "Demo Card"
                R.id.rb_demo_upi -> "Demo UPI"
                R.id.rb_cod -> "Cash on Delivery"
                else -> "Unknown"
            }
        }

        // Simulate payment button click
        btnSimulatePayment.setOnClickListener {
            if (radioGroup.checkedRadioButtonId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show fake progress (like real payment process)
            val progressDialog = ProgressDialog(this)
            progressDialog.setMessage("Processing $selectedPayment...")
            progressDialog.setCancelable(false)
            progressDialog.show()

            Handler(Looper.getMainLooper()).postDelayed({
                progressDialog.dismiss()
                Toast.makeText(
                    this,
                    "$selectedPayment successful!",
                    Toast.LENGTH_SHORT
                ).show()

                // Move to success screen
                val intent = Intent(this, OrderSuccessActivity::class.java)
                intent.putExtra("address", deliveryAddress)
                intent.putExtra("paymentMethod", selectedPayment)
                startActivity(intent)
                finish()
            }, 2500) // 2.5 seconds delay for realism
        }
    }
}

package com.example.plantdiseasedetection

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import com.airbnb.lottie.LottieAnimationView

class OrderSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_success)

        val successAnimation: LottieAnimationView = findViewById(R.id.successAnimation)
        val backToHomeBtn: Button = findViewById(R.id.backToHomeBtn)

        // Start animation manually (optional)
        successAnimation.playAnimation()

        backToHomeBtn.setOnClickListener {
            val intent = Intent(this, PesticideHomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }
}

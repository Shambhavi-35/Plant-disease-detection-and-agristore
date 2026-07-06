package com.example.plantdiseasedetection

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etPassword: EditText
    private lateinit var cbRememberMe: CheckBox
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvSignUp: TextView

    // Use two separate SharedPreferences files for clarity and better management
    private lateinit var loginPrefs: SharedPreferences
    private lateinit var userSessionPrefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize views
        etFullName = findViewById(R.id.et_full_name)
        etPassword = findViewById(R.id.et_password)
        cbRememberMe = findViewById(R.id.cbRememberMe)
        btnLogin = findViewById(R.id.btn_login)
        tvForgotPassword = findViewById(R.id.tv_forgot_password)
        tvSignUp = findViewById(R.id.tv_sign_up)

        // Initialize SharedPreferences
        loginPrefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE)
        userSessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)

        // 1. Check if user is already logged in to skip this screen
        checkLoginStatus()

        // 2. Load credentials only if "Remember Me" was explicitly checked
        loadCredentials()

        // Toggle password visibility
        cbRememberMe.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            } else {
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            }
            etPassword.setSelection(etPassword.text.length)
        }

        // Login Button Click
        btnLogin.setOnClickListener {
            handleLogin()
        }

        // Sign Up Click
        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Forgot Password Click
        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot Password clicked!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkLoginStatus() {
        if (userSessionPrefs.getBoolean("isLoggedIn", false)) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish() // Prevents returning to login screen
        }
    }

    private fun loadCredentials() {
        val remember = loginPrefs.getBoolean("rememberMe", false)
        if (remember) {
            etFullName.setText(loginPrefs.getString("name", ""))
            etPassword.setText(loginPrefs.getString("password", ""))
            cbRememberMe.isChecked = true
        }
    }

    private fun handleLogin() {
        // We still need to read from the original "UserData" to verify the credentials
        val registrationPrefs = getSharedPreferences("UserData", MODE_PRIVATE)
        val registeredName = registrationPrefs.getString("name", "")
        val registeredPass = registrationPrefs.getString("password", "")

        val name = etFullName.text.toString().trim()
        val pass = etPassword.text.toString().trim()

        if (name.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (name == registeredName && pass == registeredPass) {
            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()

            // --- THIS IS THE FIX ---
            val editor = loginPrefs.edit()
            if (cbRememberMe.isChecked) {
                // If checkbox is checked, save the credentials
                editor.putBoolean("rememberMe", true)
                editor.putString("name", name)
                editor.putString("password", pass)
            } else {
                // If checkbox is NOT checked, clear any previously saved credentials
                editor.clear()
            }
            editor.apply()

            // --- Mark user as logged in in the session preference ---
            userSessionPrefs.edit().putBoolean("isLoggedIn", true).apply()

            startActivity(Intent(this, HomeActivity::class.java))
            finishAffinity() // Closes this and any previous activities (like Register)
        } else {
            Toast.makeText(this, "Incorrect Full Name or Password", Toast.LENGTH_SHORT).show()
        }
    }
}

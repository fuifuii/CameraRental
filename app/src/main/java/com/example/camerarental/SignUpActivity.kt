package com.example.camerarental

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignUpActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)

        findViewById<Button>(R.id.btnSignUp).setOnClickListener { attemptSignUp() }

        // Back to Login (the previous screen)
        findViewById<TextView>(R.id.tvGoLogin).setOnClickListener { finish() }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun attemptSignUp() {
        val name = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val password = etPassword.text.toString()
        val confirm = etConfirmPassword.text.toString()

        // Validation: each problem shows a Toast and stops
        if (name.isEmpty()) {
            showToast("Please enter your full name.")
            return
        }
        if (email.isEmpty()) {
            showToast("Please enter your email address.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email address.")
            return
        }
        if (phone.isEmpty()) {
            showToast("Please enter your phone number.")
            return
        }
        if (!isValidPhone(phone)) {
            showToast("Please enter a valid phone number (9 to 12 digits).")
            return
        }
        if (password.isEmpty()) {
            showToast("Please enter a password.")
            return
        }
        if (password.length < 6) {
            showToast("Password must be at least 6 characters.")
            return
        }
        if (confirm.isEmpty()) {
            showToast("Please confirm your password.")
            return
        }
        if (password != confirm) {
            showToast("Passwords do not match.")
            return
        }
        if (db.emailExists(email)) {
            showToast("This email is already registered. Please log in.")
            return
        }

        // Save to SQLite
        val newId = db.registerUser(name, email, phone, password)
        if (newId == -1L) {
            showToast("Registration failed. Please try again.")
            return
        }

        showToast("Account created! Please log in.")

        // Pre-fill the email on the Login screen via the saved-email preference
        session.setSavedEmailForLogin(email)
        finish()
    }

    // Malaysian-style numbers: optional +, then 9 to 12 digits
    private fun isValidPhone(phone: String): Boolean {
        return phone.matches(Regex("^\\+?[0-9]{9,12}$"))
    }
}
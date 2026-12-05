package com.example.camerarental

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var cbRemember: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        cbRemember = findViewById(R.id.cbRemember)

        // Remember Me: pre-fill the saved email
        val savedEmail = session.getSavedEmail()
        if (savedEmail.isNotEmpty()) {
            etEmail.setText(savedEmail)
            cbRemember.isChecked = true
        }

        findViewById<Button>(R.id.btnLogin).setOnClickListener { attemptLogin() }

        findViewById<TextView>(R.id.tvGoSignUp).setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        // 1. Validation (each problem shows a Toast and stops)
        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email address.", Toast.LENGTH_SHORT).show()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_SHORT).show()
            return
        }
        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter your password.", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Check the credentials against the SQLite database
        val user = db.loginUser(email, password)
        if (user == null) {
            Toast.makeText(this, "Incorrect email or password.", Toast.LENGTH_SHORT).show()
            return
        }

        // 3. Save the session (SharedPreferences) and open Home
        session.saveLogin(user, cbRemember.isChecked)
        Toast.makeText(this, "Welcome, ${user.fullName}!", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
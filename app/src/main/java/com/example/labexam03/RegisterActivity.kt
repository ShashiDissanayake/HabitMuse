package com.example.labexam03

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.labexam03.utils.PreferencesManager

class RegisterActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvLogin: TextView
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        preferencesManager = PreferencesManager(this)

        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
        tvLogin = findViewById(R.id.tvLogin)
    }

    private fun setupClickListeners() {
        btnRegister.setOnClickListener {
            validateAndRegister()
        }

        tvLogin.setOnClickListener {
            finish() // Go back to login
        }
    }

    private fun validateAndRegister() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Validation
        when {
            name.isEmpty() -> {
                etName.error = "Name is required"
                etName.requestFocus()
                return
            }
            name.length < 3 -> {
                etName.error = "Name must be at least 3 characters"
                etName.requestFocus()
                return
            }
            email.isEmpty() -> {
                etEmail.error = "Email is required"
                etEmail.requestFocus()
                return
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                etEmail.error = "Please enter a valid email"
                etEmail.requestFocus()
                return
            }
            password.isEmpty() -> {
                etPassword.error = "Password is required"
                etPassword.requestFocus()
                return
            }
            password.length < 6 -> {
                etPassword.error = "Password must be at least 6 characters"
                etPassword.requestFocus()
                return
            }
            !password.matches(".*[A-Z].*".toRegex()) -> {
                etPassword.error = "Password must contain at least one uppercase letter"
                etPassword.requestFocus()
                return
            }
            !password.matches(".*[0-9].*".toRegex()) -> {
                etPassword.error = "Password must contain at least one number"
                etPassword.requestFocus()
                return
            }
            confirmPassword.isEmpty() -> {
                etConfirmPassword.error = "Please confirm your password"
                etConfirmPassword.requestFocus()
                return
            }
            password != confirmPassword -> {
                etConfirmPassword.error = "Passwords do not match"
                etConfirmPassword.requestFocus()
                return
            }
        }

        // Check if user already exists
        if (preferencesManager.isUserRegistered()) {
            Toast.makeText(this, "User already registered. Please login.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Save user data
        preferencesManager.saveUserData(name, email, password)
        Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_SHORT).show()

        // Navigate to login
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
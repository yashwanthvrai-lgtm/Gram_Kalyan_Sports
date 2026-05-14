package com.gramakalyana.gram_kalyan_sports

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.gramakalyana.gram_kalyan_sports.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val village = binding.etVillageName.text.toString().trim()
            val user = binding.etUsername.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            Log.d("GK_SPORTS", "Admin Login Clicked: $village, $user")

            if (village.isNotEmpty() && user.isNotEmpty() && pass.isNotEmpty()) {
                navigateToMain(village, true)
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnViewer.setOnClickListener {
            Log.d("GK_SPORTS", "Viewer Mode Clicked")
            navigateToMain("Guest", false)
        }
    }

    private fun navigateToMain(village: String, isAdmin: Boolean) {
        try {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("villageName", village)
            intent.putExtra("isAdmin", isAdmin)
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Log.e("GK_SPORTS", "Navigation Error: ${e.message}")
            Toast.makeText(this, "Error opening Dashboard", Toast.LENGTH_SHORT).show()
        }
    }
}

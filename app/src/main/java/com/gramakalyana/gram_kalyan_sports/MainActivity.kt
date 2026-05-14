package com.gramakalyana.gram_kalyan_sports

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.database.*
import com.gramakalyana.gram_kalyan_sports.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var database: DatabaseReference? = null
    private var isAdmin: Boolean = false
    private var villageName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        isAdmin = intent.getBooleanExtra("isAdmin", false)
        villageName = intent.getStringExtra("villageName") ?: "Guest"

        binding.tvVillageHeader.text = "Village: $villageName"
        binding.tvRoleBadge.text = if (isAdmin) "ADMIN" else "VIEWER"
        
        // Apply entrance animations
        val slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        binding.cardCreate.startAnimation(slideUp)
        binding.cardLive.startAnimation(slideUp)
        binding.cardHistory.startAnimation(slideUp)

        // Initialize Firebase safely
        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                database = FirebaseDatabase.getInstance().getReference("matches")
                listenToMatches()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setupClickListeners()
        setupBottomNavigation()
    }

    private fun setupClickListeners() {
        binding.cardCreate.setOnClickListener {
            animateClick(it) {
                if (isAdmin) {
                    startActivity(Intent(this, CreateMatchActivity::class.java))
                } else {
                    Toast.makeText(this, "Viewer mode — cannot create matches", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.cardLive.setOnClickListener {
            animateClick(it) {
                val intent = Intent(this, MatchListActivity::class.java)
                intent.putExtra("filter", "live")
                intent.putExtra("isAdmin", isAdmin)
                startActivity(intent)
            }
        }

        binding.cardHistory.setOnClickListener {
            animateClick(it) {
                val intent = Intent(this, MatchListActivity::class.java)
                intent.putExtra("filter", "history")
                intent.putExtra("isAdmin", isAdmin)
                startActivity(intent)
            }
        }

        binding.cardLeaderboard.setOnClickListener {
            animateClick(it) {
                Toast.makeText(this, "Leaderboard coming soon!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_live -> {
                    val intent = Intent(this, MatchListActivity::class.java)
                    intent.putExtra("filter", "live")
                    intent.putExtra("isAdmin", isAdmin)
                    startActivity(intent)
                    false
                }
                R.id.nav_history -> {
                    val intent = Intent(this, MatchListActivity::class.java)
                    intent.putExtra("filter", "history")
                    intent.putExtra("isAdmin", isAdmin)
                    startActivity(intent)
                    false
                }
                R.id.nav_leaderboard -> {
                    Toast.makeText(this, "Stats feature coming soon", Toast.LENGTH_SHORT).show()
                    false
                }
                else -> false
            }
        }
    }

    private fun animateClick(view: View, onEnd: () -> Unit) {
        view.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(100)
                    .withEndAction { onEnd() }
                    .start()
            }
            .start()
    }

    private fun listenToMatches() {
        database?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var liveCount = 0
                var totalCount = 0
                var doneCount = 0
                
                for (matchSnap in snapshot.children) {
                    val status = matchSnap.child("status").getValue(String::class.java)
                    totalCount++
                    if (status == "In Progress") {
                        liveCount++
                    } else if (status == "Finished") {
                        doneCount++
                    }
                }
                
                binding.tvLiveMatchesCount.text = liveCount.toString()
                binding.tvTotalMatchesCount.text = totalCount.toString()
                binding.tvHistoryCount.text = doneCount.toString()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}

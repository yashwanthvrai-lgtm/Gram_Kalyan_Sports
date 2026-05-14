package com.gramakalyana.gram_kalyan_sports

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.FirebaseApp
import com.google.firebase.database.*
import com.gramakalyana.gram_kalyan_sports.databinding.ActivityLeaderboardBinding

class LeaderboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLeaderboardBinding
    private var database: DatabaseReference? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        setupRecyclerView()

        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                database = FirebaseDatabase.getInstance().getReference("matches")
                fetchLeaderboardData()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        binding.rvLeaderboard.layoutManager = LinearLayoutManager(this)
    }

    private fun fetchLeaderboardData() {
        database?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val winMap = mutableMapOf<String, Int>()
                for (matchSnap in snapshot.children) {
                    val match = matchSnap.getValue(Match::class.java)
                    if (match != null && match.status == "Finished" && match.winner.isNotEmpty()) {
                        winMap[match.winner] = winMap.getOrDefault(match.winner, 0) + 1
                    }
                }
                
                val sortedLeaderboard = winMap.toList()
                    .sortedByDescending { it.second }
                    .map { LeaderboardItem(it.first, it.second) }

                binding.rvLeaderboard.adapter = LeaderboardAdapter(sortedLeaderboard)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}

data class LeaderboardItem(val teamName: String, val wins: Int)

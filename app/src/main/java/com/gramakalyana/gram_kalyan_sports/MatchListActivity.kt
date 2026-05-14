package com.gramakalyana.gram_kalyan_sports

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.FirebaseApp
import com.google.firebase.database.*
import com.gramakalyana.gram_kalyan_sports.databinding.ActivityMatchListBinding

class MatchListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMatchListBinding
    private var database: DatabaseReference? = null
    private lateinit var adapter: MatchAdapter
    private var isAdmin: Boolean = false
    private var filter: String? = "live"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatchListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        isAdmin = intent.getBooleanExtra("isAdmin", false)
        filter = intent.getStringExtra("filter")

        binding.tvListTitle.text = if (filter == "live") "Live Tournaments" else "Archived Matches"
        binding.btnBack.setOnClickListener { finish() }

        setupRecyclerView()

        // Initialize Firebase safely
        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                database = FirebaseDatabase.getInstance().getReference("matches")
                fetchMatches()
            } else {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Demo Mode: No Data"
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        adapter = MatchAdapter(emptyList()) { match ->
            val intent = Intent(this, ScoreboardActivity::class.java)
            intent.putExtra("matchId", match.matchId)
            intent.putExtra("isAdmin", isAdmin)
            startActivity(intent)
        }
        binding.rvMatches.layoutManager = LinearLayoutManager(this)
        binding.rvMatches.adapter = adapter
    }

    private fun fetchMatches() {
        binding.pbLoading.visibility = View.VISIBLE
        database?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                binding.pbLoading.visibility = View.GONE
                val matchList = mutableListOf<Match>()
                for (matchSnap in snapshot.children) {
                    val match = matchSnap.getValue(Match::class.java)
                    if (match != null) {
                        if (filter == "live" && match.status == "In Progress") {
                            matchList.add(match)
                        } else if (filter == "history" && match.status == "Finished") {
                            matchList.add(match)
                        }
                    }
                }
                
                if (matchList.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                }
                
                adapter.updateList(matchList.sortedByDescending { it.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {
                binding.pbLoading.visibility = View.GONE
                Toast.makeText(this@MatchListActivity, "Sync failed", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

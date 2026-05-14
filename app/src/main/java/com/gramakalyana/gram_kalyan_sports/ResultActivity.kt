package com.gramakalyana.gram_kalyan_sports

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.database.*
import com.gramakalyana.gram_kalyan_sports.databinding.ActivityResultBinding
import java.text.SimpleDateFormat
import java.util.*

class ResultActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResultBinding
    private var database: DatabaseReference? = null
    private var summaryText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val matchId = intent.getStringExtra("matchId")
        if (matchId == null) {
            finish()
            return
        }

        // Trophy Animation
        val pulse = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        binding.tvTrophy.startAnimation(pulse)

        // Initialize Firebase safely
        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                database = FirebaseDatabase.getInstance().getReference("matches").child(matchId)
                fetchMatchResult()
            } else {
                Toast.makeText(this, "Demo Mode: Viewing Results", Toast.LENGTH_SHORT).show()
                // Placeholder data for demo
                binding.tvWinnerName.text = intent.getStringExtra("winner") ?: "TEAM A"
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        binding.btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "GK Sports Result")
            shareIntent.putExtra(Intent.EXTRA_TEXT, summaryText)
            startActivity(Intent.createChooser(shareIntent, "Share result via"))
        }

        binding.btnBackDashboard.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
    }

    private fun fetchMatchResult() {
        database?.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return

                val match = snapshot.getValue(Match::class.java) ?: return

                val duration = String.format("%02d:%02d", match.timerSeconds / 60, match.timerSeconds % 60)
                val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                val dateStr = sdf.format(Date(match.timestamp))

                binding.tvWinnerName.text = match.winner.uppercase()
                binding.tvResMatchName.text = match.matchName
                
                if (match.sport == "Cricket") {
                    binding.tvResScore.text = "${match.teamA} ${match.scoreA}/${match.wicketsA} - ${match.teamB} ${match.scoreB}/${match.wicketsB}"
                } else {
                    binding.tvResScore.text = "${match.teamA} ${match.scoreA} - ${match.scoreB} ${match.teamB}"
                }
                
                binding.tvResSport.text = match.sport
                binding.tvResDuration.text = duration
                binding.tvResDate.text = dateStr
                
                // Demo MVP logic: pick first player of winning team
                val winnersList = if (match.winner == match.teamA) match.playersA else match.playersB
                binding.tvMvpName.text = winnersList.split(",").firstOrNull() ?: "Tournament Star"

                summaryText = """
                    🏆 GK SPORTS HUB RESULT 🏆
                    Tournament Winner: ${match.winner}
                    Match: ${match.matchName}
                    Score: ${binding.tvResScore.text}
                    Sport: ${match.sport}
                    Venue: ${match.village}
                """.trimIndent()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}

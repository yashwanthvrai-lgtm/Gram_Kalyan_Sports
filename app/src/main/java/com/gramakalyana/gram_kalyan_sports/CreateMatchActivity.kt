package com.gramakalyana.gram_kalyan_sports

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.gramakalyana.gram_kalyan_sports.databinding.ActivityCreateMatchBinding
import java.util.UUID

class CreateMatchActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateMatchBinding
    private var database: DatabaseReference? = null
    private var selectedSport: String = "Cricket"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase safely
        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                database = FirebaseDatabase.getInstance().getReference("matches")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setupSportSelection()
        
        binding.btnBack.setOnClickListener { 
            it.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100).withEndAction {
                finish()
            }.start()
        }

        binding.btnStartMatch.setOnClickListener {
            // Button click animation
            it.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                it.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                saveMatch()
            }.start()
        }
        
        // Initial player fields for default sport
        updatePlayerFields(selectedSport)
    }

    private fun setupSportSelection() {
        val sportMap = mapOf(
            binding.cardCricket to "Cricket",
            binding.cardFootball to "Football",
            binding.cardVolleyball to "Volleyball",
            binding.cardKabaddi to "Kabaddi"
        )

        sportMap.forEach { (card, sport) ->
            card.setOnClickListener {
                selectedSport = sport
                updateSportUI(sportMap.keys, card)
                updatePlayerFields(sport)
                
                // Scale animation for feedback
                card.animate().scaleX(1.05f).scaleY(1.05f).setDuration(100).withEndAction {
                    card.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                }.start()
            }
        }
        
        // Default selection
        updateSportUI(sportMap.keys, binding.cardCricket)
    }

    private fun updateSportUI(allCards: Set<MaterialCardView>, selected: MaterialCardView) {
        allCards.forEach { card ->
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_surface))
            card.strokeWidth = 0
            card.elevation = 4f
        }
        // Highlight selected with yellow glow effect using stroke
        selected.setCardBackgroundColor(ContextCompat.getColor(this, R.color.input_bg))
        selected.strokeColor = ContextCompat.getColor(this, R.color.accent_yellow)
        selected.strokeWidth = 6
        selected.elevation = 12f
    }

    private fun updatePlayerFields(sport: String) {
        val count = when (sport) {
            "Kabaddi" -> 7
            "Volleyball" -> 6
            "Cricket" -> 11
            "Football" -> 11
            else -> 11
        }

        binding.containerPlayersA.removeAllViews()
        binding.containerPlayersB.removeAllViews()

        for (i in 1..count) {
            binding.containerPlayersA.addView(createPlayerEditText("Team A Player $i"))
            binding.containerPlayersB.addView(createPlayerEditText("Team B Player $i"))
        }
    }

    private fun createPlayerEditText(hint: String): EditText {
        val et = EditText(this)
        val density = resources.displayMetrics.density
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (50 * density).toInt()
        )
        params.topMargin = (12 * density).toInt()
        et.layoutParams = params
        et.hint = hint
        et.setPadding((16 * density).toInt(), 0, (16 * density).toInt(), 0)
        et.setBackgroundResource(R.drawable.premium_input_bg)
        et.setTextColor(ContextCompat.getColor(this, R.color.white))
        et.setHintTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        et.textSize = 14f
        return et
    }

    private fun saveMatch() {
        val matchName = binding.etMatchName.text.toString().trim()
        val village = binding.etGroundName.text.toString().trim()
        val winScore = binding.etWinningScore.text.toString().toIntOrNull() ?: 0
        val teamA = binding.etTeamAName.text.toString().trim()
        val teamB = binding.etTeamBName.text.toString().trim()

        if (matchName.isEmpty() || teamA.isEmpty() || teamB.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val playersA = getPlayersList(binding.containerPlayersA)
        val playersB = getPlayersList(binding.containerPlayersB)

        val matchId = database?.push()?.key ?: "demo_${UUID.randomUUID()}"
        
        val matchData = mapOf(
            "matchId" to matchId,
            "matchName" to matchName,
            "village" to village,
            "sport" to selectedSport,
            "matchType" to "Standard",
            "winScore" to winScore,
            "teamA" to teamA,
            "teamB" to teamB,
            "scoreA" to 0,
            "scoreB" to 0,
            "wicketsA" to 0,
            "wicketsB" to 0,
            "status" to "In Progress",
            "winner" to "",
            "playersA" to playersA,
            "playersB" to playersB,
            "timerSeconds" to 0,
            "timestamp" to System.currentTimeMillis()
        )

        if (database != null) {
            database?.child(matchId)?.setValue(matchData)?.addOnSuccessListener {
                navigateToScoreboard(matchId)
            }?.addOnFailureListener {
                Toast.makeText(this, "Firebase Error: ${it.message}", Toast.LENGTH_SHORT).show()
                navigateToScoreboard(matchId)
            }
        } else {
            Toast.makeText(this, "Demo Mode: Starting Match", Toast.LENGTH_SHORT).show()
            navigateToScoreboard(matchId)
        }
    }

    private fun navigateToScoreboard(matchId: String) {
        val intent = Intent(this, ScoreboardActivity::class.java)
        intent.putExtra("matchId", matchId)
        intent.putExtra("isAdmin", true)
        startActivity(intent)
        finish()
    }

    private fun getPlayersList(container: LinearLayout): String {
        val players = mutableListOf<String>()
        for (i in 0 until container.childCount) {
            val view = container.getChildAt(i)
            if (view is EditText) {
                players.add(view.text.toString().ifEmpty { "Player ${i + 1}" })
            }
        }
        return players.joinToString(",")
    }
}

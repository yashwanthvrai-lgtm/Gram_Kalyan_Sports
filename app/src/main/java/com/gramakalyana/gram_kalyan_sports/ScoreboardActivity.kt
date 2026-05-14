package com.gramakalyana.gram_kalyan_sports

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.database.*
import com.gramakalyana.gram_kalyan_sports.databinding.ActivityScoreboardBinding

class ScoreboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityScoreboardBinding
    private var database: DatabaseReference? = null
    private var matchListener: ValueEventListener? = null
    private var matchId: String? = null
    private var isAdmin: Boolean = false
    
    private var scoreA = 0
    private var scoreB = 0
    private var wicketsA = 0
    private var wicketsB = 0
    private var winScore = 0
    private var teamAName = ""
    private var teamBName = ""
    private var sport = ""
    
    private var timerSeconds = 0
    private var isTimerRunning = false
    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (isTimerRunning) {
                timerSeconds++
                updateTimerUI()
                if (isAdmin && database != null) {
                    database?.child("timerSeconds")?.setValue(timerSeconds)
                }
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScoreboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        matchId = intent.getStringExtra("matchId")
        isAdmin = intent.getBooleanExtra("isAdmin", false)

        if (matchId == null) {
            finish()
            return
        }

        setupUI()
        startLiveGlow()

        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                database = FirebaseDatabase.getInstance().getReference("matches").child(matchId!!)
                listenToMatchUpdates()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupUI() {
        if (!isAdmin) {
            binding.layoutAdminControls.visibility = View.GONE
            binding.tvViewerBadge.visibility = View.VISIBLE
        }

        binding.btnAPlus1.setOnClickListener { updateScore("scoreA", 1) }
        binding.btnAMinus1.setOnClickListener { updateScore("scoreA", -1) }
        binding.btnBPlus1.setOnClickListener { updateScore("scoreB", 1) }
        binding.btnBMinus1.setOnClickListener { updateScore("scoreB", -1) }

        binding.btnCA4.setOnClickListener { updateScore("scoreA", 4) }
        binding.btnCA6.setOnClickListener { updateScore("scoreA", 6) }
        binding.btnCAw.setOnClickListener { updateWickets("wicketsA", 1) }
        
        binding.btnCB4.setOnClickListener { updateScore("scoreB", 4) }
        binding.btnCB6.setOnClickListener { updateScore("scoreB", 6) }
        binding.btnCBw.setOnClickListener { updateWickets("wicketsB", 1) }

        binding.btnShareScore.setOnClickListener { shareScore() }

        binding.btnTimerControl.setOnClickListener {
            if (isTimerRunning) {
                isTimerRunning = false
                binding.btnTimerControl.text = "Start"
                binding.btnTimerControl.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_media_play, 0, 0, 0)
            } else {
                isTimerRunning = true
                binding.btnTimerControl.text = "Pause"
                binding.btnTimerControl.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_media_pause, 0, 0, 0)
                handler.post(timerRunnable)
            }
        }

        binding.btnEndMatch.setOnClickListener {
            showPremiumEndDialog()
        }
    }

    private fun shareScore() {
        val shareText = if (sport == "Cricket") {
            "$teamAName: $scoreA/$wicketsA\n$teamBName: $scoreB/$wicketsB"
        } else {
            "$teamAName: $scoreA\n$teamBName: $scoreB"
        }
        
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, shareText)
        startActivity(Intent.createChooser(intent, "Share via"))
    }

    private fun startLiveGlow() {
        val anim = AlphaAnimation(1.0f, 0.4f)
        anim.duration = 800
        anim.repeatMode = Animation.REVERSE
        anim.repeatCount = Animation.INFINITE
        binding.liveIndicator.startAnimation(anim)
    }

    private fun listenToMatchUpdates() {
        matchListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return
                val match = snapshot.getValue(Match::class.java) ?: return
                
                teamAName = match.teamA
                teamBName = match.teamB
                scoreA = match.scoreA
                scoreB = match.scoreB
                wicketsA = match.wicketsA
                wicketsB = match.wicketsB
                winScore = match.winScore
                sport = match.sport
                
                if (!isTimerRunning && !isAdmin) {
                    timerSeconds = match.timerSeconds
                    updateTimerUI()
                }

                binding.tvTeamAName.text = teamAName
                binding.tvTeamBName.text = teamBName
                binding.tvTeamABadge.text = if(teamAName.isNotEmpty()) teamAName.take(1).uppercase() else "A"
                binding.tvTeamBBadge.text = if(teamBName.isNotEmpty()) teamBName.take(1).uppercase() else "B"
                
                if (sport == "Cricket") {
                    binding.tvScoreA.text = "$scoreA/$wicketsA"
                    binding.tvScoreB.text = "$scoreB/$wicketsB"
                    binding.layoutCricketControls.visibility = View.VISIBLE
                } else {
                    binding.tvScoreA.text = scoreA.toString()
                    binding.tvScoreB.text = scoreB.toString()
                    binding.layoutCricketControls.visibility = View.GONE
                }

                binding.tvSportName.text = sport.uppercase()
                binding.tvMatchTitle.text = match.matchName
                binding.tvPlayersA.text = match.playersA.replace(",", "\n")
                binding.tvPlayersB.text = match.playersB.replace(",", "\n")

                if (match.status == "Finished") {
                    binding.tvStatusBadge.text = "FINISHED"
                    binding.liveIndicator.clearAnimation()
                    binding.liveIndicator.visibility = View.GONE
                    isTimerRunning = false
                }
                checkAutoWinner()
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        database?.addValueEventListener(matchListener!!)
    }

    private fun updateScore(field: String, delta: Int) {
        val currentScore = if (field == "scoreA") scoreA else scoreB
        val newScore = (currentScore + delta).coerceAtLeast(0)
        
        animateScore(if (field == "scoreA") binding.tvScoreA else binding.tvScoreB)

        if (database != null) {
            database?.child(field)?.setValue(newScore)
        } else {
            if (field == "scoreA") scoreA = newScore else scoreB = newScore
            binding.tvScoreA.text = if (sport == "Cricket") "$scoreA/$wicketsA" else scoreA.toString()
            binding.tvScoreB.text = if (sport == "Cricket") "$scoreB/$wicketsB" else scoreB.toString()
        }
    }

    private fun animateScore(view: View) {
        view.animate().scaleX(1.4f).scaleY(1.4f).setDuration(100).withEndAction {
            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
        }.start()
    }

    private fun updateWickets(field: String, delta: Int) {
        val currentWickets = if (field == "wicketsA") wicketsA else wicketsB
        val newWickets = (currentWickets + delta).coerceAtLeast(0).coerceAtMost(10)
        
        if (database != null) {
            database?.child(field)?.setValue(newWickets)
        } else {
            if (field == "wicketsA") wicketsA = newWickets else wicketsB = newWickets
            binding.tvScoreA.text = "$scoreA/$wicketsA"
            binding.tvScoreB.text = "$scoreB/$wicketsB"
        }
    }

    private fun checkAutoWinner() {
        if (winScore > 0 && isAdmin) {
            if (scoreA >= winScore) declareWinner(teamAName)
            else if (scoreB >= winScore) declareWinner(teamBName)
        }
    }

    private fun showPremiumEndDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_premium_confirm, null)
        val builder = AlertDialog.Builder(this, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
            .setView(dialogView)
        
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        val winner = if (scoreA > scoreB) teamAName else if (scoreB > scoreA) teamBName else "Draw"
        dialogView.findViewById<TextView>(R.id.dialog_message).text = "Current Leader: $winner\nConfirm results to end tournament match."
        
        dialogView.findViewById<Button>(R.id.btn_cancel).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<Button>(R.id.btn_confirm).setOnClickListener {
            dialog.dismiss()
            declareWinner(winner)
        }
        
        dialog.show()
        // Adjust width to not be full screen despite theme
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * 0.9).toInt(), android.view.ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun declareWinner(winnerName: String) {
        isTimerRunning = false
        if (database == null) {
            navigateToResult(winnerName)
            return
        }
        val updates = mapOf("status" to "Finished", "winner" to winnerName)
        database?.updateChildren(updates)?.addOnSuccessListener { navigateToResult(winnerName) }
    }

    private fun navigateToResult(winner: String) {
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("matchId", matchId)
        intent.putExtra("winner", winner)
        startActivity(intent)
        finish()
    }

    private fun updateTimerUI() {
        val mins = timerSeconds / 60
        val secs = timerSeconds % 60
        binding.tvTimer.text = String.format("%02d:%02d", mins, secs)
    }

    override fun onDestroy() {
        super.onDestroy()
        isTimerRunning = false
        handler.removeCallbacks(timerRunnable)
        matchListener?.let { database?.removeEventListener(it) }
    }
}

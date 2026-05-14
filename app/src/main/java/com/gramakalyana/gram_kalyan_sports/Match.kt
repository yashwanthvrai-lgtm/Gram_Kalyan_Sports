package com.gramakalyana.gram_kalyan_sports

data class Match(
    val matchId: String = "",
    val matchName: String = "",
    val village: String = "",
    val tournamentName: String = "",
    val sport: String = "",
    val matchType: String = "",
    val teamA: String = "",
    val teamB: String = "",
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val wicketsA: Int = 0,
    val wicketsB: Int = 0,
    val status: String = "",
    val winner: String = "",
    val winScore: Int = 0,
    val playersA: String = "",
    val playersB: String = "",
    val timerSeconds: Int = 0,
    val timestamp: Long = 0L
)
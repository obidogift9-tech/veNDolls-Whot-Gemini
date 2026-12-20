package com.example.util

import android.content.Context
import android.content.Intent

object ShareScoreHelper {
  fun shareScore(
    context: Context,
    gameName: String,
    scoreSummary: String,
    totalCoins: Int,
  ) {
    val text = buildString {
      append("🎮 veNDolls Games — $gameName\n")
      append("$scoreSummary\n")
      append("Total Virtual Coins: $totalCoins 🪙\n")
      append("Come beat my score on veNDolls Naija Games (Free Fun Mode)!")
    }
    runCatching {
      val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "My $gameName Score on veNDolls!")
        putExtra(Intent.EXTRA_TEXT, text)
      }
      val chooser = Intent.createChooser(sendIntent, "Share My Score")
      chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(chooser)
    }
  }
}

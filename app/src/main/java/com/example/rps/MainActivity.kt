package com.example.rps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import com.example.rps.R

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RockPaperScissorsGame()
        }
    }
}

@Composable
fun RockPaperScissorsGame() {
    var result by remember { mutableStateOf("Choose Rock, Paper, or Scissors! Level 1") }
    var level by remember { mutableStateOf(1) }
    var wins by remember { mutableStateOf(0) }
    var showLevelUp by remember { mutableStateOf(false) }
    val choices = arrayOf("Rock", "Paper", "Scissors")

    // Handle level-up message display after a win
    LaunchedEffect(wins, level) {
        if (showLevelUp && level <= 100) {
            result = "Level $level: Choose Rock, Paper, or Scissors!"
            showLevelUp = false
        } else if (showLevelUp && level > 100) {
            result = "Congratulations! You completed all 100 levels!"
            showLevelUp = false
        }
    }

    val boxColor = when {
        result.contains("You win!") -> Color(0xFF4CAF50) // Green for player win
        result.contains("Machine wins!") -> Color(0xFFF44336) // Red for machine win
        result.contains("It's a tie!") || result.contains("Choose") || result.contains("Congratulations") -> Color(0xFF9E9E9E) // Gray for tie or initial state
        else -> Color(0xFF9E9E9E) // Default gray
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE91E63),
                        Color(0xFF5C6BC0)
                    )
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .border(2.dp, Color.Black)
                    .background(boxColor)
                    .padding(16.dp)
            ) {
                Text(
                    text = result,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        if (level <= 100) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        val gameResult = playGame("Rock", choices, level)
                        if (gameResult.isWin) {
                            wins++
                            if (wins >= 3) { // Three wins per level
                                level++
                                wins = 0
                                result = "Level $level: Choose Rock, Paper, or Scissors!"
                                showLevelUp = false
                            }
                        } else {
                            result = gameResult.result
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .size(100.dp, 100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.rock),
                        contentDescription = "Rock",
                        modifier = Modifier.size(64.dp)
                    )
                }

                Button(
                    onClick = {
                        val gameResult = playGame("Paper", choices, level)
                        if (gameResult.isWin) {
                            wins++
                            if (wins >= 3) {
                                level++
                                wins = 0
                                result = "Level $level: Choose Rock, Paper, or Scissors!"
                                showLevelUp = false
                            }
                        } else {
                            result = gameResult.result
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .size(100.dp, 100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.paper),
                        contentDescription = "Paper",
                        modifier = Modifier.size(64.dp)
                    )
                }

                Button(
                    onClick = {
                        val gameResult = playGame("Scissors", choices, level)
                        if (gameResult.isWin) {
                            wins++
                            if (wins >= 3) {
                                level++
                                wins = 0
                                result = "Level $level: Choose Rock, Paper, or Scissors!"
                                showLevelUp = false
                            }
                        } else {
                            result = gameResult.result
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .size(100.dp, 100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.scissor),
                        contentDescription = "Scissors",
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
        }
    }
}

data class GameResult(val result: String, val isWin: Boolean)

fun playGame(playerChoice: String, choices: Array<String>, level: Int): GameResult {
    // Increase difficulty by biasing computer choice in higher levels
    val machineChoice = if (level > 50 && Random.nextFloat() < 0.3f) {
        // 30% chance to counter player's choice in levels > 50
        when (playerChoice) {
            "Rock" -> "Paper"
            "Paper" -> "Scissors"
            "Scissors" -> "Rock"
            else -> choices[Random.nextInt(choices.size)]
        }
    } else {
        choices[Random.nextInt(choices.size)]
    }
    val result = determineWinner(playerChoice, machineChoice)
    val isWin = result == "You win!"
    return GameResult(
        "Level $level\nYou chose: $playerChoice\nMachine chose: $machineChoice\nResult: $result",
        isWin
    )
}

fun determineWinner(player: String, machine: String): String {
    if (player == machine) {
        return "It's a tie!"
    }
    return when (player) {
        "Rock" -> if (machine == "Scissors") "You win!" else "Machine wins!"
        "Paper" -> if (machine == "Rock") "You win!" else "Machine wins!"
        "Scissors" -> if (machine == "Paper") "You win!" else "Machine wins!"
        else -> "Invalid choice!"
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewRockPaperScissorsGame() {
    RockPaperScissorsGame()
}
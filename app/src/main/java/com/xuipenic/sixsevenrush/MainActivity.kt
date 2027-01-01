package com.xuipenic.sixsevenrush

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val Night = Color(0xFF070B19)
private val Panel = Color(0xFF111A31)
private val Cyan = Color(0xFF48E5FF)
private val Purple = Color(0xFF9B75FF)
private val White = Color(0xFFF5F7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("67rush", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                GameScreen(prefs.getInt("best", 0)) { value ->
                    prefs.edit().putInt("best", value).apply()
                }
            }
        }
    }
}

@Composable
private fun GameScreen(initialBest: Int, onBestChanged: (Int) -> Unit) {
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(initialBest) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var combo by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var targetX by remember { mutableIntStateOf(0) }
    var targetY by remember { mutableIntStateOf(0) }
    var targetKey by remember { mutableIntStateOf(0) }

    fun startGame() {
        score = 0
        combo = 0
        timeLeft = 30
        targetX = 0
        targetY = 0
        targetKey++
        finished = false
        running = true
    }

    LaunchedEffect(running) {
        while (running && timeLeft > 0) {
            delay(1000)
            timeLeft--
            if (timeLeft <= 0) {
                running = false
                finished = true
            }
        }
    }

    val pulse by animateFloatAsState(
        targetValue = if (running) 1.04f else 1f,
        animationSpec = tween(650),
        label = "pulse"
    )

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF101A38), Night, Color(0xFF170E2B))))
            .padding(20.dp)
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(18.dp))
            Text("67 RUSH", color = White, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
            Text("THE SIX SEVEN CHALLENGE", color = Cyan, fontSize = 11.sp, letterSpacing = 3.sp)
            Spacer(Modifier.height(28.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("SCORE", score.toString(), Modifier.weight(1f))
                StatCard("TIME", timeLeft.toString() + "s", Modifier.weight(1f))
                StatCard("BEST", best.toString(), Modifier.weight(1f))
            }

            Spacer(Modifier.height(18.dp))
            Surface(color = Panel.copy(alpha = 0.9f), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("COMBO", color = Color(0xFF9BA9C9), fontSize = 11.sp, letterSpacing = 2.sp)
                        Text("x" + combo, color = Purple, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(if (running) "KEEP TAPPING!" else "READY?", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            Spacer(Modifier.height(18.dp))
            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .background(Color(0xFF0B1226).copy(alpha = 0.72f), RoundedCornerShape(28.dp))
                    .padding(12.dp)
            ) {
                val maxX = (maxWidth - 112.dp).coerceAtLeast(0.dp).value.toInt()
                val maxY = (maxHeight - 112.dp).coerceAtLeast(0.dp).value.toInt()

                if (running) {
                    Box(
                        modifier = Modifier.offset(targetX.coerceIn(0, maxX).dp, targetY.coerceIn(0, maxY).dp)
                            .size(104.dp).scale(pulse)
                            .background(Brush.linearGradient(listOf(Cyan, Purple)), CircleShape)
                            .clickable {
                                combo++
                                score += 1 + (combo / 5)
                                if (score > best) {
                                    best = score
                                    onBestChanged(best)
                                }
                                targetX = Random.nextInt(0, maxX + 1)
                                targetY = Random.nextInt(0, maxY + 1)
                                targetKey++
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(targetKey, label = "target") {
                            Text("67", color = Night, fontSize = 38.sp, fontWeight = FontWeight.Black)
                        }
                    }
                } else {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(if (finished) "TIME'S UP!" else "READY TO RUSH?", color = White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(8.dp))
                        Text(if (finished) "Твой результат: " + score else "Нажимай на 67 как можно быстрее!", color = Color(0xFFABB8D5), textAlign = TextAlign.Center, fontSize = 14.sp)
                        Spacer(Modifier.height(22.dp))
                        Text("67", color = Cyan, fontSize = 72.sp, fontWeight = FontWeight.Black)
                        Text("TAP TO START", color = Purple, fontSize = 11.sp, letterSpacing = 3.sp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { if (running) { running = false; finished = true } else startGame() },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Night)
            ) {
                Text(if (running) "END ROUND" else if (finished) "PLAY AGAIN" else "START GAME", fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("30 SECONDS • ONE LEGEND • 67", color = Color(0xFF667493), fontSize = 10.sp, letterSpacing = 2.sp)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Panel, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(vertical = 14.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Color(0xFF8E9BB8), fontSize = 10.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(5.dp))
            Text(value, color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

package com.lifeleveling

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0B1020)
private val Panel = Color(0xFF171F35)
private val Violet = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF5CE1E6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LifeLevelingApp() }
    }
}

@Composable
fun LifeLevelingApp() {
    var xp by remember { mutableIntStateOf(120) }
    var coins by remember { mutableIntStateOf(35) }
    var completed by remember { mutableIntStateOf(0) }
    val quests = listOf("Morning routine", "Study for 25 minutes", "Drink water", "Evening reflection")

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            secondary = Cyan,
            background = Night,
            surface = Panel
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF151B36), Night))),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("LIFE LEVELING", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Your life. Your level.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Text("PLAYER DASHBOARD  •  LEVEL 02", color = Color.LightGray, fontSize = 11.sp)
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("PLAYER", color = Color.LightGray, fontSize = 11.sp)
                                    Text("Rookie Hunter", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("✦  $coins", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Text("$xp / 200 XP", color = Violet, fontWeight = FontWeight.Bold)
                            LinearProgressIndicator(progress = { (xp / 200f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Violet)
                        }
                    }
                }
                item {
                    Text("DAILY QUESTS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("$completed of 4 completed", color = Color.LightGray, fontSize = 12.sp)
                }
                items(quests.size) { index ->
                    var done by remember { mutableStateOf(false) }
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(quests[index], color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("+20 XP  •  +5 coins", color = Cyan, fontSize = 11.sp)
                            }
                            Checkbox(
                                checked = done,
                                onCheckedChange = {
                                    done = it
                                    if (it) { xp += 20; coins += 5; completed++ }
                                    else { xp -= 20; coins -= 5; completed-- }
                                }
                            )
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("COMING NEXT", color = Violet, fontWeight = FontWeight.Bold)
                            Text("Habits • Focus Timer • Journal • AI Assistant • Camera Workout Counter • Cloud Sync",
                                color = Color.White, fontSize = 13.sp)
                            Text("Prototype 0.1.0 — progress is currently stored only while this screen is open.",
                                color = Color.LightGray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

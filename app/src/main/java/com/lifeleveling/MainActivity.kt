package com.lifeleveling

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Night = Color(0xFF090E1D)
private val Panel = Color(0xFF151F35)
private val Violet = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF5CE1E6)
private data class Quest(val name: String, val done: Boolean = false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LifeLevelingApp(getSharedPreferences("life_leveling", Context.MODE_PRIVATE)) }
    }
}

@Composable
private fun LifeLevelingApp(prefs: android.content.SharedPreferences) {
    var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
    var coins by remember { mutableIntStateOf(prefs.getInt("coins", 0)) }
    var water by remember { mutableIntStateOf(prefs.getInt("water", 0)) }
    var reps by remember { mutableIntStateOf(prefs.getInt("reps", 0)) }
    var journal by remember { mutableStateOf(prefs.getString("journal", "") ?: "") }
    var tab by remember { mutableStateOf(if (prefs.getBoolean("profile_done", false)) "Home" else "Profile") }
    var playerName by remember { mutableStateOf(prefs.getString("player_name", "") ?: "") }
    var age by remember { mutableStateOf(prefs.getString("age", "") ?: "") }
    var height by remember { mutableStateOf(prefs.getString("height", "") ?: "") }
    var weight by remember { mutableStateOf(prefs.getString("weight", "") ?: "") }
    var wakeTime by remember { mutableStateOf(prefs.getString("wake_time", "06:00") ?: "06:00") }
    var studyTime by remember { mutableStateOf(prefs.getString("study_time", "18:00") ?: "18:00") }
    var sleepTime by remember { mutableStateOf(prefs.getString("sleep_time", "22:30") ?: "22:30") }
    var workoutTime by remember { mutableStateOf(prefs.getString("workout_time", "07:00") ?: "07:00") }
    var profileSaved by remember { mutableStateOf(prefs.getBoolean("profile_done", false)) }
    var newQuest by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    val quests = remember {
        mutableStateListOf<Quest>().apply {
            val saved = prefs.getStringSet("quests", null)
            if (saved == null) addAll(listOf(Quest("Morning routine"), Quest("Study for 25 minutes"), Quest("Drink water"), Quest("Evening reflection")))
            else saved.forEach { row -> val p = row.split("|", limit = 2); add(Quest(p.getOrElse(0) { "" }, p.getOrElse(1) { "0" } == "1")) }
        }
    }
    fun persist() {
        prefs.edit().putInt("xp", xp).putInt("coins", coins).putInt("water", water)
            .putInt("reps", reps).putString("journal", journal)
            .putStringSet("quests", quests.map { it.name + "|" + if (it.done) "1" else "0" }.toSet()).apply()
    }
    val level = xp / 200 + 1
    LaunchedEffect(running) {
        while (running && seconds > 0) { delay(1000); seconds-- }
        if (seconds == 0) running = false
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Violet, secondary = Cyan, background = Night, surface = Panel)) {
        Scaffold(containerColor = Night, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Home", "Quests", "Focus", "Health", "Journal", "Profile").forEach { item ->
                    NavigationBarItem(selected = tab == item, onClick = { tab = item },
                        icon = { Text(when(item) { "Home" -> "⌂"; "Quests" -> "✦"; "Focus" -> "◷"; "Health" -> "♡"; else -> "▤" }) },
                        label = { Text(item, fontSize = 10.sp) })
                }
            }
        }) { pad ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(pad)
                    .background(Brush.verticalGradient(listOf(Color(0xFF182344), Night))),
                contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("LIFE LEVELING", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Your life. Your level.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text("PLAYER DASHBOARD  •  LEVEL $level", color = Color.LightGray, fontSize = 11.sp)
                }
                when (tab) {
                    "Home" -> {
                        item {
                            PanelCard {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("PLAYER RANK", color = Color.LightGray, fontSize = 10.sp)
                                        Text(rank(level), color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text("✦ $coins", color = Cyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("$xp / ${level * 200} XP", color = Violet, fontWeight = FontWeight.Bold)
                                LinearProgressIndicator(progress = { (xp % 200) / 200f }, modifier = Modifier.fillMaxWidth())
                                Text("Level $level", color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                        item { PanelCard { Text("TODAY'S PROGRESS", color = Cyan, fontWeight = FontWeight.Bold); Text("${quests.count { it.done }} / ${quests.size} quests completed", color = Color.White); Text("Water: $water glasses  •  Workout reps: $reps", color = Color.LightGray); Text("Player: ${playerName.ifBlank { "Not set" }}", color = Color.LightGray) } }
                        item { Text("QUICK ACTIONS", color = Color.White, fontWeight = FontWeight.Bold) }
                        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Quests", "Focus", "Health").forEach { t -> Button(onClick = { tab = t }, modifier = Modifier.weight(1f)) { Text(t, fontSize = 11.sp) } } } }
                    }
                    "Quests" -> {
                        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("DAILY QUESTS", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold); Button(onClick = { showAdd = true }) { Text("+ Add") } } }
                        itemsIndexed(quests) { i, q ->
                            PanelCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { Text(q.name, color = Color.White, fontWeight = FontWeight.SemiBold); Text("+20 XP  •  +5 coins", color = Cyan, fontSize = 11.sp) }
                                    Checkbox(checked = q.done, onCheckedChange = { checked ->
                                        quests[i] = q.copy(done = checked)
                                        xp = (xp + if (checked) 20 else -20).coerceAtLeast(0)
                                        coins = (coins + if (checked) 5 else -5).coerceAtLeast(0)
                                        persist()
                                    })
                                }
                            }
                        }
                    }
                    "Focus" -> {
                        item { PanelCard {
                            Text("FOCUS SESSION", color = Cyan, fontWeight = FontWeight.Bold)
                            Text(String.format("%02d:%02d", seconds / 60, seconds % 60), color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) { Text(if (running) "Pause" else "Start") }
                                OutlinedButton(onClick = { running = false; seconds = 25 * 60 }, modifier = Modifier.weight(1f)) { Text("Reset") }
                            }
                            Text("Complete a focus session to earn 25 XP.", color = Color.LightGray, fontSize = 11.sp)
                        } }
                        item { Button(onClick = { xp += 25; coins += 5; persist() }, modifier = Modifier.fillMaxWidth()) { Text("Claim session reward (+25 XP)") } }
                    }
                    "Profile" -> {
                        item { PanelCard {
                            Text(if (profileSaved) "PLAYER PROFILE" else "WELCOME • PLAYER SETUP", color = Cyan, fontWeight = FontWeight.Bold)
                            Text("Set up your details and daily routine. Height and weight are optional and stay on this device.", color = Color.LightGray, fontSize = 12.sp)
                            OutlinedTextField(value = playerName, onValueChange = { playerName = it }, label = { Text("Player name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = age, onValueChange = { age = it.filter(Char::isDigit).take(3) }, label = { Text("Age (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = height, onValueChange = { height = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) }, label = { Text("Height in cm (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = weight, onValueChange = { weight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) }, label = { Text("Weight in kg (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Text("DAILY ROUTINE • 24-HOUR TIME (HH:MM)", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            OutlinedTextField(value = wakeTime, onValueChange = { wakeTime = it.take(5) }, label = { Text("Wake-up time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = studyTime, onValueChange = { studyTime = it.take(5) }, label = { Text("Study time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = workoutTime, onValueChange = { workoutTime = it.take(5) }, label = { Text("Workout time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = sleepTime, onValueChange = { sleepTime = it.take(5) }, label = { Text("Sleep time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = {
                                prefs.edit().putString("player_name", playerName.trim()).putString("age", age)
                                    .putString("height", height).putString("weight", weight)
                                    .putString("wake_time", wakeTime).putString("study_time", studyTime)
                                    .putString("workout_time", workoutTime).putString("sleep_time", sleepTime)
                                    .putBoolean("profile_done", true).apply()
                                profileSaved = true
                            }, modifier = Modifier.fillMaxWidth(), enabled = playerName.isNotBlank()) { Text("SAVE PLAYER PROFILE") }
                            if (profileSaved) Text("Profile saved on this phone. These are schedule preferences; alarm notifications are not enabled yet.", color = Color.LightGray, fontSize = 11.sp)
                        } }
                    }
                    "Health" -> {
                        item { PanelCard {
                            Text("WATER TRACKER", color = Cyan, fontWeight = FontWeight.Bold)
                            Text("$water glasses today", color = Color.White, fontSize = 25.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { water++; persist() }, modifier = Modifier.weight(1f)) { Text("+ Add glass") }
                                OutlinedButton(onClick = { water = (water - 1).coerceAtLeast(0); persist() }) { Text("−") }
                            }
                        } }
                        item { PanelCard {
                            Text("WORKOUT TRACKER", color = Cyan, fontWeight = FontWeight.Bold)
                            Text("$reps reps recorded", color = Color.White, fontSize = 24.sp)
                            Text("Manual counter for push-ups, squats or other exercises.", color = Color.LightGray, fontSize = 11.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { reps++; persist() }, modifier = Modifier.weight(1f)) { Text("+1 rep") }
                                OutlinedButton(onClick = { reps = (reps - 1).coerceAtLeast(0); persist() }) { Text("Undo") }
                            }
                        } }
                        item { Text("Camera-based automatic rep counting is not included in this first build.", color = Color.LightGray, fontSize = 11.sp) }
                    }
                    else -> {
                        item { PanelCard {
                            Text("JOURNAL", color = Cyan, fontWeight = FontWeight.Bold)
                            Text("Write a note about your day.", color = Color.LightGray, fontSize = 12.sp)
                            BasicTextField(value = journal, onValueChange = { journal = it; persist() },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp).background(Color(0xFF0D1528), RoundedCornerShape(12.dp)).padding(12.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                                decorationBox = { inner -> if (journal.isEmpty()) Text("Today I learned…", color = Color.Gray); inner() })
                            Text("Saved automatically on this device.", color = Color.LightGray, fontSize = 10.sp)
                        } }
                    }
                }
                item { Text("LIFE LEVELING • OFFLINE EDITION", color = Color.Gray, fontSize = 10.sp) }
            }
        }
    }
    if (showAdd) AlertDialog(
        onDismissRequest = { showAdd = false },
        title = { Text("New quest") },
        text = { OutlinedTextField(value = newQuest, onValueChange = { newQuest = it }, label = { Text("Quest name") }) },
        confirmButton = { TextButton(onClick = { if (newQuest.isNotBlank()) { quests.add(Quest(newQuest.trim())); newQuest = ""; persist() }; showAdd = false }) { Text("Add") } },
        dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
    )
}

@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}
private fun rank(level: Int) = when { level >= 30 -> "S-Rank Hunter"; level >= 20 -> "A-Rank Hunter"; level >= 10 -> "B-Rank Hunter"; level >= 5 -> "C-Rank Hunter"; else -> "Rookie Hunter" }

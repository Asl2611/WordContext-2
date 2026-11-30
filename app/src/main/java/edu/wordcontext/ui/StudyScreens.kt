package edu.wordcontext.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import edu.wordcontext.data.Preferences
import edu.wordcontext.model.*

@Composable fun Home(state: StudyState, start: () -> Unit, statistics: () -> Unit) {
    val active = state.lesson?.takeIf { it.currentId() != null }
    val learned = state.progress.size
    Page {
        Title("Your word studio")
        Text("Choose words that fit real university sentences. Read the reason behind every answer.")
        Card(colors = CardDefaults.cardColors(containerColor = forest, contentColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BookArt()
                Text(active?.label ?: state.prefs.level + " practice", style = MaterialTheme.typography.labelLarge)
                Text(if (active == null) "Words in context" else "Continue your lesson",
                    style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Serif)
                Text(if (active == null) "5 questions · Campus, society and the environment"
                    else "Question " + (active.position + 1) + " of " + active.ids().size)
                Button(onClick = start, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE5AF), contentColor = forest)) {
                    Text(if (active == null) "Start practice" else "Resume lesson")
                }
            }
        }
        Section("Your progress")
        Panel {
            Text(if (learned == 0) "Your first answer starts your word record." else
                "$learned of ${Bank.items.size} words practised")
            TextButton(onClick = statistics) { Text("View statistics") }
        }
    }
}

@Composable fun Statistics(state: StudyState, review: () -> Unit) {
    val rows = state.progress
    val attempts = rows.sumOf { it.attempts }
    val correct = rows.sumOf { it.hits }
    val missed = rows.filter { it.needsReview }
    Page {
        Title("Your statistics")
        if (attempts == 0) Text("Complete a practice question to see your accuracy and words to revisit.")
        else {
            Panel {
                Text("${Learning.accuracy(correct, attempts)}% accuracy", style = MaterialTheme.typography.headlineMedium)
                Text("$correct correct out of $attempts answers · ${rows.size} different words")
            }
            Section("Accuracy by topic")
            Panel {
                Bank.items.map { it.topic }.distinct().forEach { topic ->
                    val group = rows.filter { Bank.byId[it.itemId]?.topic == topic }
                    val total = group.sumOf { it.attempts }
                    val hits = group.sumOf { it.hits }
                    Text(if (total == 0) "$topic · No answers yet" else "$topic · $hits of $total correct")
                }
            }
            Section("Words to revisit")
            Panel {
                if (missed.isEmpty()) Text("Your latest answer was correct for every word you practised.")
                else {
                    Text(missed.joinToString(", ") { Bank.byId.getValue(it.itemId).answer })
                    Text("A word leaves this list after you answer it correctly.")
                    if (state.lesson?.currentId() == null) Button(onClick = review) { Text("Review missed words") }
                    else Text("Finish your current lesson to start a review.")
                }
            }
        }
    }
}

@Composable fun Settings(prefs: Preferences, level: (Level) -> Unit, hints: (Boolean) -> Unit, erase: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    Page {
        Title("Settings")
        Section("Practice preferences")
        Panel {
            Text("Level for the next lesson")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Level.entries.forEach { value ->
                    FilterChip(selected = prefs.level == value.name, onClick = { level(value) },
                        label = { Text(value.name) })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Part-of-speech hint", Modifier.weight(1f))
                Switch(checked = prefs.showHint, onCheckedChange = hints, modifier = Modifier.semantics { contentDescription = "Part-of-speech hint" })
            }
        }
        Section("Privacy and storage")
        Panel {
            Text("Answers, lesson position and saved definitions stay on this device. No account or location is required.")
            Text("A dictionary lookup sends the selected word to Free Dictionary API. The service also receives ordinary connection information such as your IP address. Practice works without a lookup.")
            OutlinedButton(onClick = { confirm = true }) { Text("Erase learning data") }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Erase learning data?") },
        text = { Text("This removes answers, the current lesson and stored definitions from this device. Your level and hint settings stay as selected.") },
        confirmButton = { TextButton(onClick = { confirm = false; erase() }) { Text("Erase data") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}


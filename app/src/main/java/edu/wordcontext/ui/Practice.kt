package edu.wordcontext.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import edu.wordcontext.data.Lesson
import edu.wordcontext.model.Bank
import edu.wordcontext.model.Item

@Composable fun Practice(state: StudyState, lookup: Lookup, answer: (Lesson, String) -> Unit,
    advance: (Lesson) -> Unit, define: (Item) -> Unit, statistics: () -> Unit, home: () -> Unit) {
    val lesson = state.lesson
    val item = lesson?.currentId()?.let(Bank.byId::get)
    if (lesson == null || item == null) {
        Page {
            Title(if (lesson == null) "No active lesson" else "Lesson complete")
            if (lesson != null) {
                val total = lesson.ids().size
                Text("You answered ${lesson.hits} of $total correctly.")
                Text("Read your topic results and revisit missed words in Statistics.")
                Button(onClick = statistics) { Text("See my statistics") }
            }
            OutlinedButton(onClick = home) { Text("Return home") }
        }
        return
    }
    androidx.compose.runtime.key(lesson.token, lesson.position) {
        Page {
            Text("${lesson.label}   ·   ${lesson.position + 1} of ${lesson.ids().size}", style = MaterialTheme.typography.labelLarge)
            LinearProgressIndicator(progress = { (lesson.position + 1f) / lesson.ids().size }, modifier = Modifier.fillMaxWidth())
            Title(if (lesson.choice == null) "Choose the word" else "Answer feedback")
            Panel {
                Text(item.topic, style = MaterialTheme.typography.labelLarge)
                Text(item.sentence, fontFamily = FontFamily.Serif, style = MaterialTheme.typography.headlineSmall)
                if (state.prefs.showHint) Text("Hint · " + item.partOfSpeech, style = MaterialTheme.typography.bodyMedium)
            }
            if (lesson.choice == null) {
                item.choices.forEach { option ->
                    OutlinedButton(onClick = { answer(lesson, option) }, modifier = Modifier.fillMaxWidth()) { Text(option) }
                }
            } else {
                val hit = lesson.choice == item.answer
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Section(if (hit) "Correct · " + item.answer else "Best fit · " + item.answer)
                        if (!hit) Text("Your answer · " + lesson.choice)
                        Text(item.feedback(lesson.choice))
                    }
                }
                Button(onClick = { advance(lesson) }, Modifier.fillMaxWidth()) {
                    Text(if (lesson.position + 1 == lesson.ids().size) "Finish lesson" else "Next question")
                }
                Panel {
                    Section("Dictionary")
                    Text("Look up “${item.answer}”. The service receives this word on the first lookup. Saved entries open offline.")
                    when {
                        lookup is Lookup.Found && lookup.note.word == item.answer -> {
                            Text(lookup.note.meaning)
                            Text(listOf("Free Dictionary API", lookup.note.source, lookup.note.license)
                                .filter { it.isNotBlank() }.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                        }
                        lookup is Lookup.Loading && lookup.word == item.answer -> Text("Looking up the word…")
                        else -> {
                            if (lookup is Lookup.Message && lookup.word == item.answer) Text(lookup.text)
                            OutlinedButton(onClick = { define(item) }) { Text("Look up definition") }
                        }
                    }
                }
            }
        }
    }
}

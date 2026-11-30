package edu.wordcontext.model

import kotlin.math.roundToInt
import kotlin.random.Random

enum class Level { B1, B2 }

data class Item(
    val id: String,
    val level: Level,
    val topic: String,
    val sentence: String,
    val answer: String,
    val partOfSpeech: String,
    val explanation: String,
    val alternatives: Map<String, String>
) {
    val choices: List<String> get() = (alternatives.keys + answer).sorted()
    fun feedback(choice: String): String = listOfNotNull(alternatives[choice], explanation).joinToString(" ")
}

data class Record(val id: String, val attempts: Int, val hits: Int, val needsReview: Boolean)

object Learning {
    const val setSize = 5

    fun accuracy(hits: Int, attempts: Int): Int? =
        if (attempts == 0) null else (100.0 * hits / attempts).roundToInt()

    fun deck(level: Level, history: List<Record>, review: Boolean, random: Random = Random.Default): List<Item> {
        val records = history.associateBy { it.id }
        val eligible = Bank.items.filter {
            if (review) records[it.id]?.needsReview == true else it.level == level
        }
        // Shuffle ties before ranking. New and less practised items get a turn.
        return eligible.shuffled(random).sortedBy { records[it.id]?.attempts ?: 0 }.take(setSize)
    }
}

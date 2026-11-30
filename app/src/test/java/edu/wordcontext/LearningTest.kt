package edu.wordcontext

import edu.wordcontext.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class LearningTest {
    @Test fun bankHasThreeDistinctChoicesAndUsefulFeedbackForEveryChoice() {
        assertEquals(Bank.items.size, Bank.byId.size)
        for (item in Bank.items) {
            assertEquals(3, item.choices.distinct().size)
            assertTrue(item.sentence.contains("___"))
            assertTrue(item.choices.contains(item.answer))
            assertEquals(item.explanation, item.feedback(item.answer))
            item.alternatives.forEach { (word, reason) ->
                assertTrue(item.feedback(word).contains(reason))
            }
        }
    }
    @Test fun regularLessonsChooseFiveUniqueWordsAtTheRequestedLevel() {
        for (level in Level.entries) {
            val deck = Learning.deck(level, emptyList(), false, Random(4))
            assertEquals(5, deck.distinctBy { it.id }.size)
            assertTrue(deck.all { it.level == level })
        }
    }
    @Test fun newWordsComeBeforePreviouslyAnsweredWords() {
        val used = Bank.items.filter { it.level == Level.B1 }.take(4).map { Record(it.id, 2, 1, true) }
        val deck = Learning.deck(Level.B1, used, false, Random(2))
        assertTrue(deck.none { item -> used.any { it.id == item.id } })
    }
    @Test fun reviewUsesLatestMistakesAcrossLevels() {
        val history = listOf(Record("bias", 2, 1, true), Record("reduce", 3, 2, false))
        assertEquals(listOf("bias"), Learning.deck(Level.B1, history, true).map { it.id })
        assertTrue(Learning.deck(Level.B2, emptyList(), true).isEmpty())
    }
    @Test fun accuracyHandlesNoAnswersAndRoundsOnlyAtDisplay() {
        assertNull(Learning.accuracy(0, 0))
        assertEquals(67, Learning.accuracy(2, 3))
        assertEquals(0, Learning.accuracy(0, 1))
        assertEquals(100, Learning.accuracy(1, 1))
    }
}

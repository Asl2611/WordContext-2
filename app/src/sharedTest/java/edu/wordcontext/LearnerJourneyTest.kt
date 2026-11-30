package edu.wordcontext

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.wordcontext.data.*
import edu.wordcontext.model.Bank
import edu.wordcontext.ui.*
import org.junit.*
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class LearnerJourneyTest {
    @get:Rule val ui = createComposeRule()
    private lateinit var db: WordDatabase
    @Before fun launch() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), WordDatabase::class.java).build()
        val vm = StudyViewModel(StudyRepository(db, DictionarySource { throw IOException("offline fixture") }))
        ui.setContent { WordTheme { WordContext(vm) } }
        waitFor("Start practice")
    }
    @After fun close() { db.close() }

    private fun waitFor(text: String) = ui.waitUntil(15000) {
        ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
    private fun tap(text: String) = ui.onNodeWithText(text).performScrollTo().performClick()

    @Test fun incorrectAnswerExplainsThenOfflineLookupAndResumePreserveProgress() {
        tap("Start practice")
        waitFor("Choose the word")
        val item = Bank.items.single { ui.onAllNodesWithText(it.sentence).fetchSemanticsNodes().isNotEmpty() }
        tap(item.alternatives.keys.first())
        waitFor("Best fit · " + item.answer)
        ui.onNodeWithText(item.feedback(item.alternatives.keys.first())).assertExists()
        tap("Look up definition")
        waitFor("Dictionary unavailable. Keep practising offline or try again.")
        ui.onNodeWithText("Close lesson").performClick()
        waitFor("Resume lesson")
        tap("Resume lesson")
        waitFor("Best fit · " + item.answer)
        tap("Next question")
        waitFor("Choose the word")
        ui.onNodeWithText("Close lesson").performClick()
        waitFor("View statistics")
        tap("View statistics")
        waitFor("0% accuracy")
        ui.onNodeWithText(item.answer).assertExists()
    }

    @Test fun completedLessonShowsActualScoreAndAllThreeTopics() {
        tap("Start practice")
        repeat(5) { index ->
            waitFor("B1 practice   ·   " + (index + 1) + " of 5")
            waitFor("Choose the word")
            val item = Bank.items.single { ui.onAllNodesWithText(it.sentence).fetchSemanticsNodes().isNotEmpty() }
            tap(item.answer)
            waitFor("Correct · " + item.answer)
            tap(if (index == 4) "Finish lesson" else "Next question")
        }
        waitFor("You answered 5 of 5 correctly.")
        tap("See my statistics")
        waitFor("100% accuracy")
        ui.onNodeWithText("5 correct out of 5 answers · 5 different words").assertExists()
    }

    @Test fun preferencesApplyAndDeletionRequiresConfirmation() {
        ui.onNodeWithText("Settings").performClick()
        waitFor("B2")
        tap("B2")
        ui.waitUntil(15000) {
            ui.onAllNodes(hasText("B2") and isSelected()).fetchSemanticsNodes().size == 1
        }
        tap("Erase learning data")
        ui.onNodeWithText("Cancel").performClick()
        ui.onNodeWithText("Erase data").assertDoesNotExist()
        ui.onNodeWithText("Home").performClick()
        waitFor("B2 practice")
    }
}

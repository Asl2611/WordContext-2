package edu.wordcontext

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.wordcontext.data.*
import edu.wordcontext.model.*
import kotlinx.coroutines.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private val name = "test-" + UUID.randomUUID()
    private lateinit var db: WordDatabase
    private lateinit var repo: StudyRepository
    private var calls = 0
    private fun open() {
        db = Room.databaseBuilder(context, WordDatabase::class.java, name).build()
        repo = StudyRepository(db, DictionarySource {
            calls++
            WordNote(it.answer, "A test definition", "fixture", "test")
        })
    }
    @Before fun setup() = open()
    @After fun close() { db.close(); context.deleteDatabase(name) }

    @Test fun concurrentDuplicateAnswersAndStaleNavigationAreSafe() = runBlocking {
        repo.start(false)
        val first = db.study().lesson()!!
        val id = first.currentId()!!
        coroutineScope { repeat(4) { launch(Dispatchers.Default) { repo.answer(first.token, 0, id) } } }
        assertEquals(Progress(id, 1, 1, false), db.study().progressFor(id))
        repo.advance(first.token, 0)
        repo.advance(first.token, 0)
        repo.answer(first.token, 0, id)
        assertEquals(1, db.study().lesson()!!.position)
        assertEquals(1, db.study().progress().size)
    }

    @Test fun reopenPreservesFeedbackAndThePendingSession() = runBlocking {
        repo.start(false)
        val first = db.study().lesson()!!
        val wrong = Bank.byId.getValue(first.currentId()!!).alternatives.keys.first()
        repo.answer(first.token, 0, wrong)
        db.close()
        open()
        repo.start(false)
        assertEquals(first.token, db.study().lesson()!!.token)
        assertEquals(wrong, db.study().lesson()!!.choice)
        assertTrue(db.study().progress().single().needsReview)
    }

    @Test fun reviewRemovesAWordAfterACorrectRetryButKeepsPastAttempt() = runBlocking {
        repo.start(false)
        val first = db.study().lesson()!!
        val id = first.currentId()!!
        for ((index, key) in first.ids().withIndex()) {
            val choice = if (index == 0) Bank.byId.getValue(key).alternatives.keys.first() else key
            repo.answer(first.token, index, choice)
            repo.advance(first.token, index)
        }
        assertTrue(repo.start(true))
        val review = db.study().lesson()!!
        assertEquals(listOf(id), review.ids())
        repo.answer(review.token, 0, id)
        repo.advance(review.token, 0)
        assertFalse(repo.start(true))
        assertEquals(Progress(id, 2, 1, false), db.study().progressFor(id))
    }

    @Test fun eraseRemovesAllLearningRecordsAndKeepsPreferences() = runBlocking {
        repo.changeLevel(Level.B2)
        repo.toggleHints(false)
        repo.start(false)
        val lesson = db.study().lesson()!!
        val item = Bank.byId.getValue(lesson.currentId()!!)
        repo.answer(lesson.token, 0, item.answer)
        repo.definition(item)
        repo.definition(item)
        assertEquals(1, calls)
        repo.eraseLearningData()
        assertNull(db.study().lesson())
        assertTrue(db.study().progress().isEmpty())
        assertNull(db.study().note(item.answer))
        assertEquals(Preferences(level = "B2", showHint = false), db.study().prefs())
    }
}

package edu.wordcontext.data

import androidx.room.withTransaction
import edu.wordcontext.model.Bank
import edu.wordcontext.model.Item
import edu.wordcontext.model.Learning
import edu.wordcontext.model.Level
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class StudyRepository(private val db: WordDatabase, private val dictionary: DictionarySource) {
    private val dao = db.study()
    private val cacheLock = Mutex()
    val progress = dao.watchProgress()
    val lesson = dao.watchLesson()
    val preferences = dao.watchPrefs().map { it ?: Preferences() }

    suspend fun start(review: Boolean): Boolean = db.withTransaction {
        val active = dao.lesson()
        if (active?.currentId() != null) return@withTransaction true
        val level = Level.valueOf((dao.prefs() ?: Preferences()).level)
        val deck = Learning.deck(level, dao.progress().map { it.record() }, review)
        if (deck.isEmpty()) return@withTransaction false
        dao.save(Lesson(token = UUID.randomUUID().toString(), order = deck.joinToString(",") { it.id },
            label = if (review) "Mistake review" else level.name + " practice"))
        true
    }

    // Guard the action shown on screen against repeated taps and stale UI events.
    suspend fun answer(token: String, position: Int, choice: String) = db.withTransaction {
        val lesson = dao.lesson() ?: return@withTransaction
        if (lesson.token != token || lesson.position != position || lesson.choice != null) return@withTransaction
        val item = Bank.byId[lesson.currentId()] ?: return@withTransaction
        if (choice !in item.choices) return@withTransaction
        val hit = if (choice == item.answer) 1 else 0
        val previous = dao.progressFor(item.id)
        dao.save(Progress(item.id, (previous?.attempts ?: 0) + 1, (previous?.hits ?: 0) + hit, hit == 0))
        dao.save(lesson.copy(choice = choice, hits = lesson.hits + hit))
    }

    suspend fun advance(token: String, position: Int) = db.withTransaction {
        val lesson = dao.lesson() ?: return@withTransaction
        if (lesson.token == token && lesson.position == position && lesson.choice != null) {
            dao.save(lesson.copy(position = position + 1, choice = null))
        }
    }

    suspend fun changeLevel(level: Level) = db.withTransaction {
        dao.save((dao.prefs() ?: Preferences()).copy(level = level.name))
    }

    suspend fun toggleHints(enabled: Boolean) = db.withTransaction {
        dao.save((dao.prefs() ?: Preferences()).copy(showHint = enabled))
    }

    suspend fun definition(item: Item): WordNote? = cacheLock.withLock {
        dao.note(item.answer) ?: dictionary.fetch(item)?.also { dao.save(it) }
    }

    suspend fun eraseLearningData() = cacheLock.withLock {
        db.withTransaction {
            dao.clearLesson()
            dao.clearProgress()
            dao.clearNotes()
        }
    }
}

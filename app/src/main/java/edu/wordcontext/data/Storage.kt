package edu.wordcontext.data

import androidx.room.*
import edu.wordcontext.model.Record
import kotlinx.coroutines.flow.Flow

@Entity
data class Progress(@PrimaryKey val itemId: String, val attempts: Int, val hits: Int, val needsReview: Boolean) {
    fun record() = Record(itemId, attempts, hits, needsReview)
}

@Entity
data class Lesson(
    @PrimaryKey val slot: Int = 1,
    val token: String,
    val order: String,
    val position: Int = 0,
    val choice: String? = null,
    val hits: Int = 0,
    val label: String
) {
    fun ids() = order.split(",")
    fun currentId() = ids().getOrNull(position)
}

@Entity
data class Preferences(@PrimaryKey val slot: Int = 1, val level: String = "B1", val showHint: Boolean = true)

@Entity
data class WordNote(@PrimaryKey val word: String, val meaning: String, val source: String, val license: String)

@Dao
interface StudyDao {
    @Query("SELECT * FROM Progress ORDER BY itemId") fun watchProgress(): Flow<List<Progress>>
    @Query("SELECT * FROM Progress") suspend fun progress(): List<Progress>
    @Query("SELECT * FROM Progress WHERE itemId = :id") suspend fun progressFor(id: String): Progress?
    @Upsert suspend fun save(record: Progress)
    @Query("SELECT * FROM Lesson WHERE slot = 1") fun watchLesson(): Flow<Lesson?>
    @Query("SELECT * FROM Lesson WHERE slot = 1") suspend fun lesson(): Lesson?
    @Upsert suspend fun save(lesson: Lesson)
    @Query("SELECT * FROM Preferences WHERE slot = 1") fun watchPrefs(): Flow<Preferences?>
    @Query("SELECT * FROM Preferences WHERE slot = 1") suspend fun prefs(): Preferences?
    @Upsert suspend fun save(prefs: Preferences)
    @Query("SELECT * FROM WordNote WHERE word = :word") suspend fun note(word: String): WordNote?
    @Upsert suspend fun save(note: WordNote)
    @Query("DELETE FROM Progress") suspend fun clearProgress()
    @Query("DELETE FROM Lesson") suspend fun clearLesson()
    @Query("DELETE FROM WordNote") suspend fun clearNotes()
}

@Database(entities = [Progress::class, Lesson::class, Preferences::class, WordNote::class], version = 1, exportSchema = false)
abstract class WordDatabase : RoomDatabase() {
    abstract fun study(): StudyDao
}

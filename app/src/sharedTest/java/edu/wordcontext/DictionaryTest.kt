package edu.wordcontext

import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.wordcontext.data.parseDefinition
import edu.wordcontext.model.Bank
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DictionaryTest {
    private val item = Bank.byId.getValue("present")

    @Test fun matchesPartOfSpeechAcrossEntriesAndRetainsAttribution() {
        val entries = JSONArray("""[
          {"meanings":[{"partOfSpeech":"noun","definitions":[{"definition":"A gift."}]}]},
          {"meanings":[{"partOfSpeech":"verb","definitions":[{"definition":"To show or offer."}]}],
           "sourceUrls":["https://example.org/entry"],"license":{"name":"Example licence"}}
        ]""")
        val note = parseDefinition(entries, item)!!
        assertEquals("To show or offer.", note.meaning)
        assertEquals("https://example.org/entry", note.source)
        assertEquals("Example licence", note.license)
    }

    @Test fun emptyAndUnmatchedEntriesLeaveCourseFeedbackAvailable() {
        assertNull(parseDefinition(JSONArray(), item))
        val entries = JSONArray("""[{"meanings":[{"partOfSpeech":"noun","definitions":[]}]}]""")
        assertNull(parseDefinition(entries, item))
        assertTrue(item.feedback(item.answer).isNotBlank())
    }
}

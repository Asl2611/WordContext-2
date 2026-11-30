package edu.wordcontext.data

import edu.wordcontext.model.Item
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

fun interface DictionarySource {
    suspend fun fetch(item: Item): WordNote?
}

class OnlineDictionary : DictionarySource {
    override suspend fun fetch(item: Item): WordNote? = withContext(Dispatchers.IO) {
        // Only a word from the authored bank enters the request.
        val url = URL("https://api.dictionaryapi.dev/api/v2/entries/en/" + item.answer)
        val connection = url.openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 5500
            connection.readTimeout = 5500
            connection.instanceFollowRedirects = false
            when (val code = connection.responseCode) {
                404 -> null
                200 -> connection.inputStream.bufferedReader().use {
                    extract(JSONArray(it.readText()), item)
                }
                else -> throw IOException("Dictionary response $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun extract(entries: JSONArray, item: Item): WordNote? {
        for (entryIndex in 0 until entries.length()) {
            val entry = entries.getJSONObject(entryIndex)
            val meanings = entry.optJSONArray("meanings") ?: continue
            for (index in 0 until meanings.length()) {
                val meaning = meanings.getJSONObject(index)
                if (meaning.optString("partOfSpeech") != item.partOfSpeech) continue
                val first = meaning.optJSONArray("definitions")?.optJSONObject(0) ?: continue
                val definition = first.optString("definition").trim()
                if (definition.isBlank()) continue
                return WordNote(item.answer, definition,
                    entry.optJSONArray("sourceUrls")?.optString(0).orEmpty(),
                    entry.optJSONObject("license")?.optString("name").orEmpty())
            }
        }
        return null
    }
}

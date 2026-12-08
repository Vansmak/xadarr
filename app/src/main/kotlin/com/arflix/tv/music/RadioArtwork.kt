package com.arflix.tv.music

import android.util.Log
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Album covers for songs heard on radio stations that don't send their own (Music Assistant
 * only has the station logo then). Looks the song up by artist + title in the iTunes Search
 * API -- free, no key -- and caches the answer (including "none") per song for the session.
 *
 * Self-contained on purpose: this package is also compiled into the standalone Xadarr Music app.
 */
object RadioArtwork {
    private const val TAG = "RadioArtwork"
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private const val NONE = ""
    private val cache = LruCache<String, String>(128)

    private fun norm(s: String) = s.lowercase().replace(Regex("\\(.*?\\)|\\[.*?]"), " ")
        .replace(Regex("[^a-z0-9]+"), " ").trim()

    /** Cached answer only (null = not looked up yet, "" = looked up, nothing found). */
    fun cached(artist: String, title: String): String? = cache.get(norm(artist) + "|" + norm(title))

    suspend fun coverFor(artist: String, title: String): String? = withContext(Dispatchers.IO) {
        val key = norm(artist) + "|" + norm(title)
        cache.get(key)?.let { return@withContext it.takeIf { u -> u != NONE } }
        val found = try {
            lookup(artist, title)
        } catch (e: Exception) {
            // A network failure isn't cached, so the next song change can try again.
            Log.d(TAG, "lookup failed: ${e.message}")
            return@withContext null
        }
        cache.put(key, found ?: NONE)
        found
    }

    private fun lookup(artist: String, title: String): String? {
        val url = "https://itunes.apple.com/search".toHttpUrl().newBuilder()
            .addQueryParameter("term", "$artist $title")
            .addQueryParameter("media", "music")
            .addQueryParameter("entity", "song")
            .addQueryParameter("limit", "10")
            .build()
        val body = client.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) throw IllegalStateException("HTTP ${r.code}")
            r.body?.string().orEmpty()
        }
        val results = JSONObject(body).optJSONArray("results") ?: return null
        val a = norm(artist)
        val t = norm(title)
        var fallback: String? = null
        for (i in 0 until results.length()) {
            val r = results.optJSONObject(i) ?: continue
            val art = r.optString("artworkUrl100").takeIf { it.isNotBlank() } ?: continue
            val big = art.replace("100x100bb", "600x600bb")
            val ra = norm(r.optString("artistName"))
            val rt = norm(r.optString("trackName"))
            val artistOk = ra.isNotEmpty() && (ra.contains(a) || a.contains(ra))
            if (artistOk && (rt == t || rt.startsWith(t) || t.startsWith(rt))) return big
            if (artistOk && fallback == null) fallback = big
        }
        // Right artist, song not matched: their artwork beats the station logo.
        return fallback
    }
}

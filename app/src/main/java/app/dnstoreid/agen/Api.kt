package app.dnstoreid.agen

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Klien provider OpenAI-compatible. Tanpa dependency: HttpURLConnection + org.json.
 * Base URL dinormalisasi otomatis; kalau provider butuh /v1, dicoba sekali lalu diingat.
 */
object Api {

    @Volatile
    var resolvedBase: String? = null
        private set

    fun norm(base: String): String = base.trim().trimEnd('/')

    private fun candidates(base: String): List<String> {
        val b = norm(base)
        if (b.isEmpty()) return emptyList()
        val hasV1 = Regex("/v\\d+$").containsMatchIn(b)
        return if (hasV1) listOf(b) else listOf(b, "$b/v1")
    }

    private fun open(url: String, key: String, method: String, body: ByteArray?): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 20_000
        c.readTimeout = 300_000
        c.setRequestProperty("Authorization", "Bearer $key")
        c.setRequestProperty("Content-Type", "application/json")
        c.setRequestProperty("Accept", "application/json")
        if (body != null) {
            c.doOutput = true
            c.setFixedLengthStreamingMode(body.size)
            c.outputStream.use { it.write(body) }
        }
        return c
    }

    private fun text(c: HttpURLConnection): String {
        val s = if (c.responseCode in 200..299) c.inputStream else (c.errorStream ?: c.inputStream)
        val t = s.bufferedReader().use { it.readText() }
        if (c.responseCode !in 200..299) throw RuntimeException("HTTP ${c.responseCode}: ${t.take(280)}")
        return t
    }

    /** Daftar model otomatis dari provider. */
    suspend fun models(base: String, key: String): List<String> = withContext(Dispatchers.IO) {
        var last: Exception? = null
        val bases = resolvedBase?.let { listOf(it) } ?: candidates(base)
        for (b in bases) {
            try {
                val t = text(open("$b/models", key, "GET", null))
                val arr = JSONObject(t).optJSONArray("data") ?: JSONArray()
                val ids = (0 until arr.length()).mapNotNull {
                    arr.optJSONObject(it)?.optString("id")?.takeIf { s -> s.isNotBlank() }
                }.distinct()
                if (ids.isNotEmpty()) {
                    resolvedBase = b
                    return@withContext ids.sorted()
                }
            } catch (e: Exception) {
                last = e
            }
        }
        throw last ?: RuntimeException("provider tidak mengembalikan daftar model")
    }

    /** Satu langkah chat. Mengembalikan message dari choices[0]. */
    suspend fun chat(base: String, key: String, model: String, messages: JSONArray, tools: JSONArray?): JSONObject =
        withContext(Dispatchers.IO) {
        val b = resolvedBase ?: candidates(base).firstOrNull() ?: norm(base)
        fun body(withTools: Boolean): ByteArray {
            val o = JSONObject()
                .put("model", model)
                .put("messages", messages)
                .put("temperature", 0.3)
            if (withTools && tools != null && tools.length() > 0) {
                o.put("tools", tools)
                o.put("tool_choice", "auto")
            }
            return o.toString().toByteArray(StandardCharsets.UTF_8)
        }
        val wantTools = tools != null && tools.length() > 0
        val t = try {
            text(open("$b/chat/completions", key, "POST", body(wantTools)))
        } catch (e: Exception) {
            // sebagian provider menolak parameter tools → ulangi tanpa tools
            if (wantTools && e.message.orEmpty().contains("HTTP 4")) {
                text(open("$b/chat/completions", key, "POST", body(false)))
            } else throw e
        }
        val msg = JSONObject(t).optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")
            ?: throw RuntimeException("jawaban provider tanpa choices[0].message")
        return@withContext msg
    }
}
package io.github.kartikeya27.news

import com.google.gson.JsonParser
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Explicitly supplied endpoint; never contacts a live service during tests. */
internal class HttpNewsSource(
    private val endpoint: HttpUrl,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(5, TimeUnit.SECONDS).retryOnConnectionFailure(false).build()
) {
    fun load(): List<String> {
        val request = Request.Builder().url(endpoint).header("Accept", "application/json").build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("News HTTP ${response.code}")
            val body = response.body?.string() ?: throw IOException("Empty response")
            return try {
                val rows = JsonParser.parseString(body).asJsonArray
                rows.map { row ->
                    val title = row.asJsonObject.get("title")
                    require(title != null && title.isJsonPrimitive && title.asJsonPrimitive.isString)
                    title.asString.also { require(it.isNotBlank()) }
                }
            } catch (e: RuntimeException) {
                throw IOException("Invalid news payload", e)
            }
        }
    }
}

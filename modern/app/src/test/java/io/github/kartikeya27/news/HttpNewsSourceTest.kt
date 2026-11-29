package io.github.kartikeya27.news

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import java.util.concurrent.TimeUnit

class HttpNewsSourceTest {
    @Test fun parsesNewsAndSendsExpectedRequest() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""[{"title":"First"},{"title":"Second"}]"""))
            val source = HttpNewsSource(server.url("/news"))
            assertEquals(listOf("First", "Second"), source.load())
            val request = server.takeRequest(2, TimeUnit.SECONDS)!!
            assertEquals("/news", request.path)
            assertEquals("application/json", request.getHeader("Accept"))
        }
    }
    @Test fun handlesServiceUnavailableAndRecovery() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(503))
            server.enqueue(MockResponse().setBody("""[{"title":"Recovered"}]"""))
            val source = HttpNewsSource(server.url("/news"))
            assertThrows(IOException::class.java) { source.load() }
            assertEquals(listOf("Recovered"), source.load())
        }
    }
    @Test fun rejectsMalformedPayload() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""[{"wrong":"value"}]"""))
            assertThrows(IOException::class.java) { HttpNewsSource(server.url("/news")).load() }
        }
    }
}

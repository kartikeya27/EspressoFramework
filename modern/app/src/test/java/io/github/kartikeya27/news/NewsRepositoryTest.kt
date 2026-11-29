package io.github.kartikeya27.news

import org.junit.Assert.*
import org.junit.Test

class NewsRepositoryTest {
    private val repository = NewsRepository()
    @Test fun validFixtureCredentials() = assertTrue(repository.login("demo", "demo"))
    @Test fun invalidCredentials() = assertFalse(repository.login("demo", "incorrect"))
    @Test fun onlineNews() = assertEquals(3, repository.headlines(true).size)
    @Test(expected = IllegalStateException::class)
    fun offlineNewsFails() { repository.headlines(false) }
}

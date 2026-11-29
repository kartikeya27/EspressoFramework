package io.github.kartikeya27.news

internal class NewsRepository {
    fun login(username: String, password: String): Boolean =
        username == "demo" && password == "demo"

    fun headlines(online: Boolean): List<String> {
        check(online) { "Failed to load news" }
        return listOf("Technology news", "Science news", "Business news")
    }
}

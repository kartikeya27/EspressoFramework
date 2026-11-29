package io.github.kartikeya27.news

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.text.InputType

class MainActivity : Activity() {
    private val repository = NewsRepository()
    private val preferences by lazy { getSharedPreferences("session", MODE_PRIVATE) }
    private lateinit var container: LinearLayout
    private var online = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        online = savedInstanceState?.getBoolean("online", true) ?: true
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }
        setContentView(container)
        if (preferences.getBoolean("logged_in", false)) news() else login()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("online", online)
        super.onSaveInstanceState(outState)
    }
    private fun text(value: String) {
        container.addView(TextView(this).apply { text = value; textSize = 20f })
    }
    private fun button(label: String, action: () -> Unit) {
        container.addView(Button(this).apply { text = label; setOnClickListener { action() } })
    }
    private fun field(label: String, secret: Boolean = false): EditText =
        EditText(this).apply {
            hint = label
            contentDescription = label
            if (secret) inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            container.addView(this)
        }
    private fun login() {
        container.removeAllViews()
        text("Login")
        val username = field("Username")
        val password = field("Password", true)
        button("Sign in") {
            if (repository.login(username.text.toString(), password.text.toString())) {
                preferences.edit().putBoolean("logged_in", true).apply()
                news()
            } else {
                username.error = "Invalid credentials"
                password.error = "Invalid credentials"
            }
        }
    }
    private fun news() {
        container.removeAllViews()
        text("News")
        // Explicit fault injection in this synthetic fixture; no live network dependency.
        button(if (online) "Simulate offline" else "Restore connection") {
            online = !online
            news()
        }
        if (!online) {
            text("Failed to load news")
            button("Retry") { news() }
        } else {
            repository.headlines(true).forEach { headline ->
                button(headline) { detail(headline) }
            }
        }
        button("Sign out") {
            preferences.edit().clear().apply()
            login()
        }
    }
    private fun detail(headline: String) {
        container.removeAllViews()
        text("Article: $headline")
        button("Back to news") { news() }
    }
}

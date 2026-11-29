package io.github.kartikeya27.news

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

class ComposeNewsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { NewsScreen() } }
    }
}

@Composable
internal fun NewsScreen(repository: NewsRepository = NewsRepository()) {
    var online by rememberSaveable { mutableStateOf(true) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val headlines = remember(online) { runCatching { repository.headlines(online) } }
    Column(Modifier.padding(24.dp)) {
        Text("Compose news")
        Button(onClick = { online = !online; selected = null }, modifier = Modifier.testTag("connection")) {
            Text(if (online) "Simulate offline" else "Restore connection")
        }
        if (headlines.isFailure) {
            Text("Failed to load news", Modifier.testTag("error"))
        } else if (selected != null) {
            Text("Article: ${selected}", Modifier.testTag("article"))
            Button(onClick = { selected = null }, modifier = Modifier.testTag("back")) { Text("Back") }
        } else {
            headlines.getOrThrow().forEachIndexed { index, title ->
                Button(onClick = { selected = title }, modifier = Modifier.testTag("headline-$index")) { Text(title) }
            }
        }
    }
}

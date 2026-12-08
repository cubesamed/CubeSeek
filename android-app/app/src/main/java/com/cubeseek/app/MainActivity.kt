package com.cubeseek.app

import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Dark = Color(0xFF151214)
private val Panel = Color(0xFF241F23)
private val Pink = Color(0xFFF18AB7)
private val White = Color(0xFFF5F0F3)
private val Muted = Color(0xFFB9ADB5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CubeSeekApp() }
    }
}

private fun extractVideoId(value: String): String? {
    val input = value.trim()
    if (input.matches(Regex("[A-Za-z0-9_-]{11}"))) return input
    val pattern = Regex("""(?:v=|youtu\.be/|embed/|shorts/)([A-Za-z0-9_-]{11})""")
    return pattern.find(input)?.groupValues?.get(1)
}

@Composable
fun CubeSeekApp() {
    var page by remember { mutableStateOf("Home") }
    var input by remember { mutableStateOf("") }
    var currentVideo by remember { mutableStateOf<String?>(null) }
    var playerOpen by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Play a few songs and your most played tracks show up here as shortcuts.") }

    val queue = remember { mutableStateListOf<String>() }
    val history = remember { mutableStateListOf<String>() }

    fun play(id: String) {
        currentVideo = id
        playerOpen = true
        history.remove(id)
        history.add(0, id)
        message = "Now playing: $id"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Dark)
    ) {
        if (playerOpen && currentVideo != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "‹  Back",
                    color = Pink,
                    fontSize = 18.sp,
                    modifier = Modifier.clickable { playerOpen = false }
                )
                Spacer(Modifier.width(24.dp))
                Text("NOW PLAYING", color = White, fontWeight = FontWeight.Bold)
            }

            YouTubePlayer(
                videoId = currentVideo!!,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "YouTube embedded player",
                color = Pink,
                modifier = Modifier.padding(16.dp)
            )
            Text(
                "Video ID: ${currentVideo}",
                color = Muted,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Playback is provided by YouTube. Its player controls and branding remain visible.",
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("CubeSeek", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("♫", color = Pink, fontSize = 28.sp)
            }

            when (page) {
                "Home" -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("ϟ", color = Pink, fontSize = 55.sp)
                        Spacer(Modifier.height(16.dp))
                        Text("Speed dial", color = Pink, fontSize = 20.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(message, color = Muted, modifier = Modifier.padding(24.dp))
                    }
                }

                "Search" -> {
                    Column(Modifier.padding(18.dp).weight(1f)) {
                        Text("Search YouTube", color = White, fontSize = 23.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Paste a YouTube video link or 11-character video ID.",
                            color = Muted
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            label = { Text("YouTube link or video ID") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White,
                                unfocusedTextColor = White,
                                focusedBorderColor = Pink,
                                unfocusedBorderColor = Muted,
                                focusedLabelColor = Pink
                            )
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val id = extractVideoId(input)
                                if (id != null) {
                                    play(id)
                                } else {
                                    message = "That doesn't look like a valid YouTube video link or ID."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Pink)
                        ) {
                            Text("Play video", color = Dark)
                        }
                        Text(message, color = Muted, modifier = Modifier.padding(top = 12.dp))
                    }
                }

                "Queue" -> {
                    Column(Modifier.padding(18.dp).weight(1f)) {
                        Text("Up next", color = White, fontSize = 23.sp)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            label = { Text("YouTube link or video ID") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(onClick = {
                            val id = extractVideoId(input)
                            if (id != null) {
                                queue.add(id)
                                input = ""
                            } else {
                                message = "Enter a valid YouTube link or video ID."
                            }
                        }) { Text("Add to queue") }
                        LazyColumn {
                            items(queue) { id ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(id, color = White)
                                    Text(
                                        "PLAY",
                                        color = Pink,
                                        modifier = Modifier.clickable { play(id) }
                                    )
                                }
                            }
                        }
                    }
                }

                "Library" -> {
                    Column(Modifier.padding(20.dp).weight(1f)) {
                        Text("Your Library", color = White, fontSize = 23.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Your saved music will appear here.", color = Muted)
                        Text("Recently played", color = Pink, modifier = Modifier.padding(top = 24.dp))
                        history.forEach { id ->
                            Text(
                                id,
                                color = White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { play(id) }
                                    .padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            if (currentVideo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Panel)
                        .clickable { playerOpen = true }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("♫", color = Pink, fontSize = 24.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("CubeSeek player", color = White, fontWeight = FontWeight.Bold)
                        Text("Video: $currentVideo", color = Muted, fontSize = 12.sp)
                    }
                    Text("OPEN  ›", color = Pink)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Panel)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Home", "Search", "Queue", "Library").forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { page = item }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            when (item) {
                                "Home" -> "⌂"
                                "Search" -> "⌕"
                                "Queue" -> "♫"
                                else -> "▣"
                            },
                            color = if (page == item) Pink else Muted,
                            fontSize = 23.sp
                        )
                        Text(
                            item,
                            color = if (page == item) Pink else Muted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun YouTubePlayer(videoId: String, modifier: Modifier = Modifier) {
    val html = """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <style>
            html, body { margin:0; padding:0; background:#000; width:100%; height:100%; }
            iframe { width:100%; height:100%; border:0; }
          </style>
        </head>
        <body>
          <iframe
            src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0"
            title="YouTube player"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
            referrerpolicy="strict-origin-when-cross-origin"
            allowfullscreen>
          </iframe>
        </body>
        </html>
    """.trimIndent()

    key(videoId) {
        AndroidView(
            modifier = modifier.height(230.dp),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = true
                    webChromeClient = WebChromeClient()
                    webViewClient = WebViewClient()
                    setBackgroundColor(android.graphics.Color.BLACK)
                    loadDataWithBaseURL(
                        "https://www.youtube.com",
                        html,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            }
        )
    }
}

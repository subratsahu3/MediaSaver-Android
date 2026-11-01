package com.mediasaver.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MediaSaverApp() }
    }
}

private enum class MediaKind { VIDEO, AUDIO }

private data class DownloadItem(
    val title: String,
    val url: String,
    val kind: String,
    val status: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediaSaverApp() {
    val context = LocalContext.current
    var url by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(MediaKind.VIDEO) }
    var message by remember { mutableStateOf("Paste a direct media file URL to get started.") }
    var history by remember { mutableStateOf(loadHistory(context)) }
    var showHistory by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = if (androidx.compose.foundation.isSystemInDarkTheme())
            darkColorScheme() else lightColorScheme()
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("MediaSaver", fontWeight = FontWeight.Bold)
                            Text("Your authorized media downloads", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showHistory = !showHistory }) {
                            Icon(Icons.Default.History, contentDescription = "Toggle download history")
                        }
                    }
                )
            }
        ) { padding ->
            if (showHistory) {
                HistoryScreen(history, Modifier.padding(padding))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Save media you’re allowed to download", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Use a direct HTTPS link to a media file, or a source that explicitly permits downloads.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Text("Choose media type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = kind == MediaKind.VIDEO,
                            onClick = { kind = MediaKind.VIDEO },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = { Icon(Icons.Default.VideoLibrary, contentDescription = null) }
                        ) { Text("Video") }
                        SegmentedButton(
                            selected = kind == MediaKind.AUDIO,
                            onClick = { kind = MediaKind.AUDIO },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = { Icon(Icons.Default.MusicNote, contentDescription = null) }
                        ) { Text("Audio") }
                    }

                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Direct media URL") },
                        placeholder = { Text("https://example.com/media.mp4") },
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            val result = enqueueDownload(context, url, kind)
                            message = result
                            if (result.startsWith("Download added")) {
                                history = loadHistory(context)
                                url = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Download")
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(message, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                    }

                    Text(
                        "Downloads are saved in your device’s Downloads folder. This starter does not extract media from YouTube or bypass platform restrictions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(items: List<DownloadItem>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Download history", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (items.isEmpty()) {
            Text("No downloads yet. Your authorized downloads will appear here.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.title, fontWeight = FontWeight.SemiBold)
                            Text("${item.kind} • ${item.status}", style = MaterialTheme.typography.labelMedium)
                            Text(item.url, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

private fun enqueueDownload(context: Context, rawUrl: String, kind: MediaKind): String {
    val parsed = runCatching { Uri.parse(rawUrl.trim()) }.getOrNull()
        ?: return "Please enter a valid URL."

    val scheme = parsed.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return "Only HTTP or HTTPS links are supported."
    val host = parsed.host?.lowercase().orEmpty()
    if (host == "youtube.com" || host.endsWith(".youtube.com") ||
        host == "youtu.be" || host.endsWith(".youtu.be")) {
        return "YouTube links are not supported by this downloader. Use YouTube’s official offline/download options."
    }
    if (parsed.lastPathSegment.isNullOrBlank()) return "The URL should point directly to a downloadable file."

    return try {
        val request = DownloadManager.Request(parsed)
            .setTitle(parsed.lastPathSegment ?: "Media download")
            .setDescription("MediaSaver • ${kind.name.lowercase()}")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "MediaSaver_${System.currentTimeMillis()}_${parsed.lastPathSegment}"
            )

        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        manager.enqueue(request)
        saveHistory(
            context,
            DownloadItem(
                title = parsed.lastPathSegment ?: "Media download",
                url = rawUrl.trim(),
                kind = kind.name,
                status = "Queued"
            )
        )
        "Download added. Check the Android notification and Downloads folder for progress."
    } catch (error: Exception) {
        "Could not start download: ${error.localizedMessage ?: "unknown error"}"
    }
}

private const val PREFS = "mediasaver_history"
private const val HISTORY_KEY = "items"

private fun loadHistory(context: Context): List<DownloadItem> {
    val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(HISTORY_KEY, "[]")
        ?: "[]"
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            DownloadItem(
                obj.optString("title"),
                obj.optString("url"),
                obj.optString("kind"),
                obj.optString("status")
            )
        }.reversed()
    }.getOrDefault(emptyList())
}

private fun saveHistory(context: Context, item: DownloadItem) {
    val existing = loadHistory(context).toMutableList()
    existing.add(item)
    val array = JSONArray()
    existing.takeLast(50).forEach {
        array.put(JSONObject().apply {
            put("title", it.title)
            put("url", it.url)
            put("kind", it.kind)
            put("status", it.status)
        })
    }
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putString(HISTORY_KEY, array.toString()).apply()
}

package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.data.local.VideoEntity
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.OctagonMonogram
import com.example.ui.components.SoundClipBar

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoPlayerScreen(
    videoId: String,
    viewModel: BeltLedgerViewModel,
    onBack: () -> Unit,
    onFighterClick: (String) -> Unit,
    onSelectVideo: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val video by viewModel.observeVideo(videoId).collectAsStateWithLifecycle(initialValue = null)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val v = video
    if (v == null) {
        Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val badgeColor = videoCategoryColor(
        v.category,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )

    val relatedFighters = remember(v.relatedFighterIds, state.allFighters) {
        val ids = v.relatedFighterIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        state.allFighters.filter { it.id in ids }
    }

    val upNext = remember(v.id, v.category, state.videos) {
        state.videos.filter { it.id != v.id }
            .sortedByDescending { it.category == v.category }
            .take(6)
    }

    var activeEmbed by remember(v.id) { mutableStateOf(false) }

    fun openExternal() {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(v.watchUrl)))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("video_player_screen"),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item(key = "topbar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("video_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Navigate back")
                }
                Text(
                    text = v.category.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor,
                )
                Row {
                    IconButton(onClick = { viewModel.toggleVideoBookmark(v) }) {
                        Icon(
                            imageVector = if (v.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save to Watch Later",
                            tint = if (v.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${v.title}\n${v.watchUrl}\n— via UFC It's Time")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share video")
                    }
                }
            }
        }

        item(key = "video_sfx") {
            SoundClipBar(
                title = "ARENA HYPE CLIP",
                quotePreview = "\"Tap for crowd roar & commentary callout!\"",
                sfx = FightSfx.CROWD_ROAR,
                voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "VIDEO_SFX",
                realClipQuery = "${v.title} UFC",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.CROWD_ROAR,
                        callout = "Oh! Watch this finish! The crowd is going wild!",
                        label = "VIDEO_SFX",
                        voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        // Video Theater Area
        item(key = "theater") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
            ) {
                if (activeEmbed && v.youtubeVideoId.isNotEmpty()) {
                    YouTubeEmbedWebView(
                        youtubeVideoId = v.youtubeVideoId,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    VideoThumbnailImage(video = v, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.25f),
                                    1f to Color.Black.copy(alpha = 0.72f),
                                ),
                            ),
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(72.dp)
                            .clickable {
                                if (v.youtubeVideoId.isNotEmpty()) {
                                    activeEmbed = true
                                } else {
                                    openExternal()
                                }
                            }
                            .testTag("play_video_button"),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play video",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(42.dp),
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.8f),
                    ) {
                        Text(
                            text = if (v.youtubeVideoId.isNotEmpty()) {
                                "TAP PLAY FOR IN-APP STREAM • ${v.durationLabel}"
                            } else {
                                "TAP TO WATCH ON YOUTUBE • ${v.durationLabel}"
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Video Metadata + Controls
        item(key = "details") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(shape = RoundedCornerShape(5.dp), color = badgeColor.copy(alpha = 0.16f)) {
                        Text(
                            text = v.category.uppercase(),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor,
                        )
                    }
                    Text(
                        text = "${v.eventName} • ${v.publishedLabel} • ${v.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = v.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Text(
                    text = "Source: ${v.sourceChannel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            if (v.youtubeVideoId.isNotEmpty() && !activeEmbed) {
                                activeEmbed = true
                            } else {
                                openExternal()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = if (v.youtubeVideoId.isNotEmpty() && !activeEmbed) Icons.Rounded.PlayArrow else Icons.Rounded.OpenInBrowser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (v.youtubeVideoId.isNotEmpty() && !activeEmbed) "Play Here" else "Open in YouTube",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }

                    if (v.youtubeVideoId.isNotEmpty() && !activeEmbed) {
                        OutlinedButton(
                            onClick = { openExternal() },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.OpenInBrowser, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("YouTube", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Text(
                        text = v.description,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        if (relatedFighters.isNotEmpty()) {
            item(key = "fighters_header") {
                Text(
                    text = "FEATURED FIGHTERS",
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            item(key = "fighters_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(relatedFighters, key = { it.id }) { fighter ->
                        Surface(
                            modifier = Modifier.clickable { onFighterClick(fighter.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OctagonMonogram(
                                    name = fighter.name,
                                    isChampion = fighter.isChampion,
                                    isSpecialTitle = fighter.isSpecialTitle,
                                    size = 38.dp,
                                )
                                Column {
                                    Text(
                                        text = fighter.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        text = "${fighter.division} • ${fighter.recordString}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "up_next_header") {
            Text(
                text = "UP NEXT",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        items(upNext, key = { "next-${it.id}" }) { next ->
            VideoListCard(
                video = next,
                onClick = { onSelectVideo(next.id) },
                onToggleBookmark = { viewModel.toggleVideoBookmark(next) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeEmbedWebView(
    youtubeVideoId: String,
    modifier: Modifier = Modifier,
) {
    val embedHtml = remember(youtubeVideoId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
            <style>
                html, body { margin: 0; padding: 0; background: #000; width: 100%; height: 100%; overflow: hidden; }
                iframe { width: 100%; height: 100%; border: 0; }
            </style>
        </head>
        <body>
            <iframe
                src="https://www.youtube-nocookie.com/embed/$youtubeVideoId?autoplay=1&rel=0&modestbranding=1&playsinline=1"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                allowfullscreen>
            </iframe>
        </body>
        </html>
        """.trimIndent()
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(youtubeVideoId) {
        onDispose {
            webViewRef?.destroy()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                loadDataWithBaseURL("https://www.youtube-nocookie.com", embedHtml, "text/html", "UTF-8", null)
                webViewRef = this
            }
        },
        update = { webView ->
            webViewRef = webView
        },
    )
}

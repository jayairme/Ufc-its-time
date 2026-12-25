package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.OctagonMonogram
import com.example.ui.components.SoundClipBar

@Composable
fun ArticleDetailScreen(
    articleId: String,
    viewModel: BeltLedgerViewModel,
    onBack: () -> Unit,
    onFighterClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val article by viewModel.observeArticle(articleId).collectAsStateWithLifecycle(initialValue = null)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val a = article
    if (a == null) {
        Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val relatedFighters = remember(a.relatedFighterIds, state.allFighters) {
        val ids = a.relatedFighterIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        state.allFighters.filter { it.id in ids }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        item(key = "topbar") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Navigate back")
                }
                Row {
                    IconButton(onClick = { viewModel.toggleBookmark(a) }) {
                        Icon(
                            imageVector = if (a.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Toggle bookmark",
                            tint = if (a.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${a.title}\n\n${a.summary}\n— via UFC It's Time")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share article"))
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share article")
                    }
                }
            }
        }

        item(key = "article_sfx") {
            SoundClipBar(
                title = "FIGHT WIRE BREAKING",
                quotePreview = "\"Breaking MMA news inside the Octagon!\"",
                sfx = FightSfx.OCTAGON_THUD,
                voiceStyle = VoiceStyle.DANA_WHITE_STYLE,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "ARTICLE_SFX",
                realClipQuery = "${a.title} UFC",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.OCTAGON_THUD,
                        callout = "Breaking MMA news! ${a.title}",
                        label = "ARTICLE_SFX",
                        voiceStyle = VoiceStyle.DANA_WHITE_STYLE,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        item(key = "content") {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "${a.category.uppercase()} • ${a.publishedLabel} • ${a.readTimeMinutes} MIN READ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = a.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "By ${a.author} — ${a.source}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (a.pullQuote.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.FormatQuote, null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "\"${a.pullQuote}\"",
                                style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (a.quoteAttribution.isNotEmpty()) {
                                Text(
                                    text = "— ${a.quoteAttribution}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                a.body.split("\n\n").forEach { paragraph ->
                    Text(
                        text = paragraph.trim(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (a.sourceUrl.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(a.sourceUrl)))
                        },
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Open Full Source Story")
                    }
                }
            }
        }

        if (relatedFighters.isNotEmpty()) {
            item(key = "related_header") {
                Text(
                    text = "FIGHTERS MENTIONED",
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            item(key = "related_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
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
                                    size = 40.dp,
                                )
                                Column {
                                    Text(
                                        fighter.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        "${fighter.division} • ${fighter.recordString}",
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
    }
}

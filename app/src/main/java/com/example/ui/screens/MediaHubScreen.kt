package com.example.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.data.local.VideoEntity
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SoundClipBar
import com.example.ui.theme.SteelIce

private val videoCategories = listOf(
    "All",
    "Full Fight",
    "Highlight",
    "Presser",
    "Interview",
    "Backstory",
)

@DrawableRes
fun videoFallbackDrawable(artKey: String): Int = when (artKey) {
    "event" -> R.drawable.img_event_fight_night
    "archive" -> R.drawable.img_archive_history
    "news" -> R.drawable.img_news_interview
    else -> R.drawable.img_hero_champions
}

fun videoCategoryColor(category: String, primary: Color, secondary: Color, muted: Color): Color = when (category) {
    "Full Fight" -> primary
    "Highlight" -> secondary
    "Presser" -> SteelIce
    "Interview" -> Color(0xFF34C77B)
    "Backstory" -> Color(0xFFD9A441)
    else -> muted
}

@Composable
fun VideoThumbnailImage(
    video: VideoEntity,
    modifier: Modifier = Modifier,
) {
    val fallbackRes = videoFallbackDrawable(video.thumbnailArtKey)
    val previewPainter = painterResource(fallbackRes)
    val model: Any = if (video.youtubeVideoId.isNotEmpty() && !LocalInspectionMode.current) {
        "https://img.youtube.com/vi/${video.youtubeVideoId}/hqdefault.jpg"
    } else {
        fallbackRes
    }

    AsyncImage(
        model = model,
        contentDescription = video.title,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Composable
fun MediaHubScreen(
    viewModel: BeltLedgerViewModel,
    onVideoClick: (String) -> Unit,
    onArticleClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tab by viewModel.mediaTab.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TabRow(
            selectedTabIndex = tab,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[tab]),
                    color = MaterialTheme.colorScheme.primary,
                )
            },
        ) {
            Tab(
                selected = tab == 0,
                onClick = {
                    viewModel.mediaTab.value = 0
                    viewModel.playSoundClip(FightSfx.CROWD_ROAR, "Fight highlights!", "MEDIA_SFX", VoiceStyle.JOE_ROGAN_STYLE)
                },
                icon = { Icon(Icons.Rounded.OndemandVideo, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("VIDEO VAULT", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)) },
                modifier = Modifier.testTag("media_tab_videos"),
            )
            Tab(
                selected = tab == 1,
                onClick = {
                    viewModel.mediaTab.value = 1
                    viewModel.playSoundClip(FightSfx.AIR_HORN, "Breaking fight news!", "MEDIA_SFX", VoiceStyle.DANA_WHITE_STYLE)
                },
                icon = { Icon(Icons.Rounded.Newspaper, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("NEWS & PRESS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)) },
                modifier = Modifier.testTag("media_tab_news"),
            )
        }

        SoundClipBar(
            title = "OH! HE TAGGED HIM!",
            quotePreview = "\"Oh! What a knockout! This crowd is losing their mind!\"",
            sfx = FightSfx.CROWD_ROAR,
            voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
            soundEnabled = soundEnabled,
            isPlaying = activeClip == "MEDIA_SFX",
            realClipQuery = "Joe Rogan oh he tagged him he's hurt UFC",
            onPlay = {
                viewModel.playSoundClip(
                    sfx = FightSfx.CROWD_ROAR,
                    callout = "Oh! He tagged him! What a knockout! This crowd is losing their mind!",
                    label = "MEDIA_SFX",
                    voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                )
            },
            onToggleMute = { viewModel.toggleSoundMute() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        if (tab == 0) {
            VideoVaultContent(
                viewModel = viewModel,
                onVideoClick = onVideoClick,
                modifier = Modifier.weight(1f),
            )
        } else {
            NewsScreen(
                viewModel = viewModel,
                onArticleClick = onArticleClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun VideoVaultContent(
    viewModel: BeltLedgerViewModel,
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val category by viewModel.videoCategory.collectAsStateWithLifecycle()
    val query by viewModel.videoQuery.collectAsStateWithLifecycle()
    val savedOnly by viewModel.videoBookmarksOnly.collectAsStateWithLifecycle()

    val filtered = remember(state.videos, category, query, savedOnly) {
        val q = query.trim().lowercase()
        state.videos.filter { video ->
            val matchCat = category == "All" || video.category.equals(category, ignoreCase = true)
            val matchSaved = !savedOnly || video.isBookmarked
            val matchQuery = q.isEmpty() ||
                video.title.lowercase().contains(q) ||
                video.eventName.lowercase().contains(q) ||
                video.category.lowercase().contains(q) ||
                video.description.lowercase().contains(q)
            matchCat && matchSaved && matchQuery
        }
    }

    val featuredVideo = remember(state.videos) {
        state.videos.firstOrNull { it.youtubeVideoId.isNotEmpty() && it.isFeatured }
            ?: state.videos.firstOrNull()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("videos_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        if (featuredVideo != null && category == "All" && query.isEmpty() && !savedOnly) {
            item(key = "featured_hero") {
                FeaturedVideoHeroCard(
                    video = featuredVideo,
                    onClick = { onVideoClick(featuredVideo.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }

        item(key = "search") {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.videoQuery.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("video_search_input"),
                placeholder = { Text("Search full fights, KOs, pressers, stories…", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.videoQuery.value = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        }

        item(key = "category_chips") {
            LazyRow(
                modifier = Modifier.padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "saved_chip") {
                    FilterChipPill(
                        label = if (savedOnly) "★ Watch Later" else "☆ Watch Later",
                        selected = savedOnly,
                        onClick = { viewModel.videoBookmarksOnly.value = !savedOnly },
                    )
                }
                items(videoCategories, key = { it }) { cat ->
                    FilterChipPill(
                        label = when (cat) {
                            "Full Fight" -> "Full Fights"
                            "Highlight" -> "Highlights"
                            "Presser" -> "Pressers"
                            "Interview" -> "Interviews"
                            "Backstory" -> "Backstories"
                            else -> "All"
                        },
                        selected = category == cat,
                        onClick = { viewModel.videoCategory.value = cat },
                        modifier = Modifier.testTag("video_filter_${cat.lowercase().replace(" ", "_")}"),
                    )
                }
            }
        }

        item(key = "count_label") {
            Text(
                text = "${filtered.size} VIDEOS",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        items(filtered, key = { it.id }) { video ->
            VideoListCard(
                video = video,
                onClick = { onVideoClick(video.id) },
                onToggleBookmark = { viewModel.toggleVideoBookmark(video) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun FeaturedVideoHeroCard(
    video: VideoEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeColor = videoCategoryColor(
        video.category,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("featured_video_hero"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
        ) {
            VideoThumbnailImage(
                video = video,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.15f),
                            0.55f to Color.Black.copy(alpha = 0.55f),
                            1f to Color.Black.copy(alpha = 0.92f),
                        ),
                    ),
            )

            // Center Play button
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(62.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play featured video",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }

            // Duration top-right
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.78f),
            ) {
                Text(
                    text = video.durationLabel,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }

            // Featured label + title bottom
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(shape = RoundedCornerShape(5.dp), color = badgeColor) {
                        Text(
                            text = "FEATURED • ${video.category.uppercase()}",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black,
                        )
                    }
                    Text(
                        text = video.eventName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun VideoListCard(
    video: VideoEntity,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeColor = videoCategoryColor(
        video.category,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("video_card_${video.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(128.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(10.dp)),
            ) {
                VideoThumbnailImage(video = video, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f)),
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(34.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${video.title}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color.Black.copy(alpha = 0.82f),
                ) {
                    Text(
                        text = video.durationLabel,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = video.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor,
                    )
                    if (video.youtubeVideoId.isNotEmpty()) {
                        Text(
                            text = "• IN-APP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${video.eventName} • ${video.sourceChannel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (video.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Save to Watch Later",
                    tint = if (video.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

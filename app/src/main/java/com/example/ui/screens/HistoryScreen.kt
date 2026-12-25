package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocationOn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.data.local.EventEntity
import com.example.data.local.FightHistoryEntity
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.FilterChipPill
import com.example.ui.components.HeroBanner
import com.example.ui.components.MethodPill
import com.example.ui.components.SoundClipBar
import com.example.ui.theme.LossCoral
import com.example.ui.theme.VictoryEmerald

private val eras = listOf("All Eras", "2025–2026", "2020–2024", "2010–2019", "2000–2009", "1993–1999")
private val resultFilters = listOf("All", "KO/TKO", "Submission", "Decision")

@Composable
fun HistoryScreen(
    viewModel: BeltLedgerViewModel,
    onFighterClick: (String) -> Unit,
    onEventClick: (String) -> Unit,
    onVideoClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val videoByBoutId = remember(state.videos) {
        state.videos.filter { it.relatedBoutId != null }.associateBy { it.relatedBoutId!! }
    }
    val tab by viewModel.historyTab.collectAsStateWithLifecycle()
    val query by viewModel.historyQuery.collectAsStateWithLifecycle()
    val era by viewModel.historyEra.collectAsStateWithLifecycle()
    val resultFilter by viewModel.historyResultFilter.collectAsStateWithLifecycle()
    val titleOnly by viewModel.historyTitleOnly.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val filteredFights = remember(state.fights, query, era, resultFilter, titleOnly) {
        val q = query.trim().lowercase()
        state.fights.filter { bout ->
            val matchEra = era == "All Eras" || bout.era == era
            val matchResult = resultFilter == "All" || bout.resultType == resultFilter
            val matchTitle = !titleOnly || bout.isTitleBout
            val matchQuery = q.isEmpty() ||
                bout.winnerName.lowercase().contains(q) ||
                bout.loserName.lowercase().contains(q) ||
                bout.eventName.lowercase().contains(q) ||
                bout.methodDetail.lowercase().contains(q) ||
                bout.division.lowercase().contains(q)
            matchEra && matchResult && matchTitle && matchQuery
        }
    }

    val filteredEvents = remember(state.archiveEvents, query, era) {
        val q = query.trim().lowercase()
        state.archiveEvents.filter { ev ->
            val matchEra = era == "All Eras" || ev.era == era
            val matchQuery = q.isEmpty() ||
                ev.name.lowercase().contains(q) ||
                ev.mainEventHeadline.lowercase().contains(q) ||
                ev.city.lowercase().contains(q)
            matchEra && matchQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("history_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item(key = "hero") {
            HeroBanner(
                drawableRes = R.drawable.img_archive_history,
                contentDescription = "Vintage steel octagon chain-link fence macro",
                height = 190.dp,
            ) {
                Column {
                    Text(
                        text = "UFC 1 (1993) → UFC 335 (2026)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "FIGHT ARCHIVE",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Complete win/loss history, title lineages, and milestone cards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "history_sfx") {
            SoundClipBar(
                title = "IT IS ALL OVER!",
                quotePreview = "\"And it is all over! Just like that!\"",
                sfx = FightSfx.TRIPLE_BELL,
                voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "HISTORY_SFX",
                realClipQuery = "Joe Rogan Mike Goldberg it is all over UFC",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.TRIPLE_BELL,
                        callout = "And it is all over! Just like that! What a classic in the Octagon!",
                        label = "HISTORY_SFX",
                        voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
            )
        }

        item(key = "tabs") {
            TabRow(
                selectedTabIndex = tab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[tab]),
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier.padding(top = 6.dp),
            ) {
                Tab(
                    selected = tab == 0,
                    onClick = { viewModel.historyTab.value = 0 },
                    text = { Text("BOUTS (${filteredFights.size})", style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("history_tab_bouts"),
                )
                Tab(
                    selected = tab == 1,
                    onClick = { viewModel.historyTab.value = 1 },
                    text = { Text("LANDMARK EVENTS (${filteredEvents.size})", style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("history_tab_events"),
                )
            }
        }

        item(key = "search") {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.historyQuery.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)
                    .testTag("history_search_input"),
                placeholder = { Text("Search fighter, event, or finish…", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.historyQuery.value = "" }) {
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

        item(key = "era_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(eras, key = { it }) { itemEra ->
                    FilterChipPill(
                        label = itemEra,
                        selected = era == itemEra,
                        onClick = { viewModel.historyEra.value = itemEra },
                    )
                }
            }
        }

        if (tab == 0) {
            item(key = "result_filters") {
                LazyRow(
                    modifier = Modifier.padding(bottom = 6.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "title_chip") {
                        FilterChipPill(
                            label = if (titleOnly) "★ Title Bouts" else "☆ Title Bouts",
                            selected = titleOnly,
                            onClick = { viewModel.historyTitleOnly.value = !titleOnly },
                        )
                    }
                    items(resultFilters, key = { it }) { r ->
                        FilterChipPill(
                            label = r,
                            selected = resultFilter == r,
                            onClick = { viewModel.historyResultFilter.value = r },
                        )
                    }
                }
            }

            items(filteredFights, key = { it.id }) { bout ->
                val linkedVideo = videoByBoutId[bout.id]
                HistoryBoutCard(
                    bout = bout,
                    hasVideo = linkedVideo != null,
                    onWatchClick = { linkedVideo?.let { onVideoClick(it.id) } },
                    onWinnerClick = { bout.winnerId?.let(onFighterClick) },
                    onLoserClick = { bout.loserId?.let(onFighterClick) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                )
            }
        } else {
            items(filteredEvents, key = { it.id }) { event ->
                ArchiveEventCard(
                    event = event,
                    onClick = { onEventClick(event.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun HistoryBoutCard(
    bout: FightHistoryEntity,
    hasVideo: Boolean = false,
    onWatchClick: () -> Unit = {},
    onWinnerClick: () -> Unit,
    onLoserClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (bout.isTitleBout) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bout.eventName.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "• ${bout.dateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                MethodPill(resultType = bout.resultType)
            }

            if (bout.isTitleBout && bout.titleDescription.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = bout.titleDescription.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = bout.winnerId != null, onClick = onWinnerClick),
                ) {
                    Text(
                        text = if (bout.resultType == "Draw") "DRAW" else "WINNER",
                        style = MaterialTheme.typography.labelSmall,
                        color = VictoryEmerald,
                    )
                    Text(
                        text = bout.winnerName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "DEF.",
                    modifier = Modifier.padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = bout.loserId != null, onClick = onLoserClick),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = if (bout.resultType == "Draw") "DRAW" else "DEFEATED",
                        style = MaterialTheme.typography.labelSmall,
                        color = LossCoral,
                    )
                    Text(
                        text = bout.loserName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = bout.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${bout.methodDetail} • R${bout.round} (${bout.time})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (bout.bonusTag.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = bout.bonusTag.uppercase(),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    if (hasVideo) {
                        Surface(
                            modifier = Modifier.clickable(onClick = onWatchClick),
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "WATCH",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveEventCard(
    event: EventEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = event.era,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = event.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = event.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = event.mainEventHeadline,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Text(
                    text = "${event.venue}, ${event.city}" + if (event.attendance.isNotEmpty()) " • Att: ${event.attendance}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

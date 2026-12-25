package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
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
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.data.local.FighterEntity
import com.example.ui.BeltLedgerViewModel
import com.example.ui.RosterSort
import com.example.ui.components.FilterChipPill
import com.example.ui.components.OctagonMonogram
import com.example.ui.components.RankBeltPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoundClipBar
import com.example.ui.theme.LossCoral
import com.example.ui.theme.VictoryEmerald

private val rosterDivisions = listOf(
    "All",
    "Heavyweight",
    "Light Heavyweight",
    "Middleweight",
    "Welterweight",
    "Lightweight",
    "Featherweight",
    "Bantamweight",
    "Flyweight",
    "Women's Bantamweight",
    "Women's Flyweight",
    "Women's Strawweight",
)

@Composable
fun RosterScreen(
    viewModel: BeltLedgerViewModel,
    onFighterClick: (String) -> Unit,
    onOpenJoeRogan: () -> Unit = {},
    onOpenDanaWhite: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val rosterTab by viewModel.rosterTab.collectAsStateWithLifecycle()
    val query by viewModel.rosterQuery.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()
    val division by viewModel.rosterDivision.collectAsStateWithLifecycle()
    val sort by viewModel.rosterSort.collectAsStateWithLifecycle()
    val favOnly by viewModel.rosterFavoritesOnly.collectAsStateWithLifecycle()

    val filteredRoster = remember(state.activeRoster, query, division, sort, favOnly) {
        val base = state.activeRoster.filter { fighter ->
            val matchDiv = division == "All" || fighter.division == division
            val matchFav = !favOnly || fighter.isFavorite
            val q = query.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                fighter.name.lowercase().contains(q) ||
                fighter.nickname.lowercase().contains(q) ||
                fighter.division.lowercase().contains(q) ||
                fighter.gym.lowercase().contains(q) ||
                fighter.country.lowercase().contains(q)
            matchDiv && matchFav && matchQuery
        }
        when (sort) {
            RosterSort.RANK -> base.sortedWith(compareByDescending<FighterEntity> { it.isChampion }.thenBy { it.rankOrder }.thenBy { it.name })
            RosterSort.WINS -> base.sortedByDescending { it.wins }
            RosterSort.NAME -> base.sortedBy { it.name }
            RosterSort.FINISHES -> base.sortedByDescending { it.finishRatePct }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TabRow(
            selectedTabIndex = rosterTab,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[rosterTab]),
                    color = MaterialTheme.colorScheme.primary,
                )
            },
        ) {
            Tab(
                selected = rosterTab == 0,
                onClick = {
                    viewModel.rosterTab.value = 0
                    viewModel.playSoundClip(FightSfx.RING_BELL, "Active roster!", "ROSTER_SFX", VoiceStyle.UFC_ANNOUNCER)
                },
                icon = { Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("ACTIVE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1) },
                modifier = Modifier.testTag("roster_tab_fighters"),
            )
            Tab(
                selected = rosterTab == 1,
                onClick = {
                    viewModel.rosterTab.value = 1
                    viewModel.playSoundClip(FightSfx.TRIPLE_BELL, "All-time legends!", "ALL_TIME_SFX", VoiceStyle.JOE_ROGAN_STYLE)
                },
                icon = { Icon(Icons.Rounded.HistoryEdu, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("1993–NOW", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1) },
                modifier = Modifier.testTag("roster_tab_all_time"),
            )
            Tab(
                selected = rosterTab == 2,
                onClick = {
                    viewModel.rosterTab.value = 2
                    viewModel.playSoundClip(FightSfx.WALKOUT_BOOM, "We are live from Las Vegas!", "ORG_SFX", VoiceStyle.DANA_WHITE_STYLE)
                },
                icon = { Icon(Icons.Rounded.Business, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("UFC ORG", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1) },
                modifier = Modifier.testTag("roster_tab_org"),
            )
        }

        when (rosterTab) {
            1 -> {
                AllTimeFightersContent(
                    viewModel = viewModel,
                    onFighterClick = onFighterClick,
                    modifier = Modifier.weight(1f),
                )
                return@Column
            }
            2 -> {
                UfcOrgContent(
                    viewModel = viewModel,
                    onOpenJoeRogan = onOpenJoeRogan,
                    onOpenDanaWhite = onOpenDanaWhite,
                    modifier = Modifier.weight(1f),
                )
                return@Column
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .testTag("roster_list"),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
        item(key = "header") {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionHeader(
                    eyebrow = "CONTRACTED ATHLETES",
                    title = "ACTIVE ROSTER",
                    trailing = {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Text(
                                text = "${filteredRoster.size} FIGHTERS",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                )

                SoundClipBar(
                    title = "TALE OF THE TAPE",
                    quotePreview = "\"Fighting out of the blue corner...\"",
                    sfx = FightSfx.RING_BELL,
                    voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                    soundEnabled = soundEnabled,
                    isPlaying = activeClip == "ROSTER_SFX",
                    realClipQuery = "UFC Octagon fighter introductions Bruce Buffer",
                    onPlay = {
                        viewModel.playSoundClip(
                            sfx = FightSfx.RING_BELL,
                            callout = "Fighting out of the blue corner! Tale of the tape!",
                            label = "ROSTER_SFX",
                            voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                        )
                    },
                    onToggleMute = { viewModel.toggleSoundMute() },
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.rosterQuery.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("roster_search_input"),
                    placeholder = {
                        Text(
                            text = "Search fighters, gyms, or countries…",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.rosterQuery.value = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                )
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
        }

        item(key = "division_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(rosterDivisions, key = { it }) { div ->
                    FilterChipPill(
                        label = div.replace("Women's ", "W-"),
                        selected = division == div,
                        onClick = { viewModel.rosterDivision.value = div },
                    )
                }
            }
        }

        item(key = "sort_row") {
            LazyRow(
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item(key = "fav_chip") {
                    FilterChipPill(
                        label = if (favOnly) "★ Saved" else "☆ Saved",
                        selected = favOnly,
                        onClick = { viewModel.rosterFavoritesOnly.value = !favOnly },
                    )
                }
                items(RosterSort.entries, key = { it.name }) { s ->
                    FilterChipPill(
                        label = "Sort: ${s.label}",
                        selected = sort == s,
                        onClick = { viewModel.rosterSort.value = s },
                    )
                }
            }
        }

        if (filteredRoster.isEmpty()) {
            item(key = "empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 56.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = "No fighters match",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Try clearing your search, switching divisions, or searching all UFC history.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (query.trim().length >= 2) {
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    viewModel.rosterTab.value = 1
                                    viewModel.searchAllTimeFighters(query)
                                },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Search All-Time UFC (1993–Now)")
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredRoster, key = { it.id }) { fighter ->
                RosterRowCard(
                    fighter = fighter,
                    onClick = { onFighterClick(fighter.id) },
                    onToggleFavorite = { viewModel.toggleFavorite(fighter) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                )
            }
        }
    }
    }
}

@Composable
private fun RosterRowCard(
    fighter: FighterEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("roster_card_${fighter.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (fighter.isChampion) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OctagonMonogram(
                name = fighter.name,
                isChampion = fighter.isChampion,
                isSpecialTitle = fighter.isSpecialTitle,
                size = 54.dp,
                photoUrl = fighter.photoUrl,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RankBeltPill(
                        label = fighter.rankLabel,
                        isChampion = fighter.isChampion,
                        isSpecialTitle = fighter.isSpecialTitle,
                    )
                    Text(
                        text = fighter.division,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = fighter.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${fighter.fightingStyle} • ${fighter.gym}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = fighter.recordString,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = fighter.currentStreak,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (fighter.currentStreak.startsWith("W")) VictoryEmerald else LossCoral,
                    )
                    Text(
                        text = "${fighter.finishRatePct}% FIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_fighter_${fighter.id}"),
            ) {
                Icon(
                    imageVector = if (fighter.isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (fighter.isFavorite) "Remove ${fighter.name} from saved" else "Save ${fighter.name}",
                    tint = if (fighter.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

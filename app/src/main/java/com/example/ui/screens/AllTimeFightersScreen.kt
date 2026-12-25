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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.data.local.FighterEntity
import com.example.data.repository.AllTimeFighterBio
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.FilterChipPill
import com.example.ui.components.OctagonMonogram
import com.example.ui.components.OrgPhotoFrame
import com.example.ui.components.RankBeltPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoundClipBar

private val allTimeEras = listOf(
    "All Eras",
    "1993–1999",
    "2000–2009",
    "2010–2019",
    "2020–Now",
)

private val suggestedSearches = listOf(
    "Teila Tuli",
    "Stephan Bonnar",
    "Matt Serra",
    "Kevin Randleman",
    "Cris Cyborg",
    "Tony Ferguson",
)

@Composable
fun AllTimeFightersContent(
    viewModel: BeltLedgerViewModel,
    onFighterClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val era by viewModel.allTimeEraFilter.collectAsStateWithLifecycle()
    val query by viewModel.allTimeQuery.collectAsStateWithLifecycle()
    val liveResults by viewModel.allTimeResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearchingAllTime.collectAsStateWithLifecycle()
    val searchError by viewModel.allTimeError.collectAsStateWithLifecycle()
    val hasSearched by viewModel.hasSearchedAllTime.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    var selectedBio by remember { mutableStateOf<AllTimeFighterBio?>(null) }

    val archiveFighters = remember(state.allFighters, era, query) {
        val q = query.trim().lowercase()
        state.allFighters
            .filter { f ->
                val matchEra = when (era) {
                    "1993–1999" -> f.ufcDebutYear in 1993..1999
                    "2000–2009" -> f.ufcDebutYear in 2000..2009
                    "2010–2019" -> f.ufcDebutYear in 2010..2019
                    "2020–Now" -> f.ufcDebutYear >= 2020
                    else -> true
                }
                val matchQ = q.isEmpty() ||
                    f.name.lowercase().contains(q) ||
                    f.nickname.lowercase().contains(q) ||
                    f.bio.lowercase().contains(q) ||
                    f.country.lowercase().contains(q)
                matchEra && matchQ
            }
            .sortedWith(compareBy<FighterEntity> { it.ufcDebutYear }.thenBy { it.name })
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("all_time_fighters_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionHeader(
                    eyebrow = "UFC 1 (1993) TO PRESENT",
                    title = "ALL-TIME FIGHTER BIOS",
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HistoryEdu,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "${state.allFighters.size} icons & active fighters saved offline. Search ANY of the 3,000+ UFC fighters since UFC 1 below for live photos & bios.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                SoundClipBar(
                    title = "ONCE IN A LIFETIME",
                    quotePreview = "\"Since UFC 1, nineteen ninety-three, history lives here!\"",
                    sfx = FightSfx.TRIPLE_BELL,
                    voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                    soundEnabled = soundEnabled,
                    isPlaying = activeClip == "ALL_TIME_SFX",
                    realClipQuery = "Joe Rogan best UFC commentary calls",
                    onPlay = {
                        viewModel.playSoundClip(
                            sfx = FightSfx.TRIPLE_BELL,
                            callout = "Since UFC one, nineteen ninety-three! This is once in a lifetime history!",
                            label = "ALL_TIME_SFX",
                            voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                        )
                    },
                    onToggleMute = { viewModel.toggleSoundMute() },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { viewModel.allTimeQuery.value = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("all_time_search_input"),
                        placeholder = {
                            Text("Search any fighter (1993–now)…", style = MaterialTheme.typography.bodyMedium)
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.clearAllTimeSearch() }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { viewModel.searchAllTimeFighters(query) }),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    )
                    Button(
                        onClick = { viewModel.searchAllTimeFighters(query) },
                        enabled = query.trim().length >= 2 && !isSearching,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("all_time_search_button"),
                    ) {
                        if (isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(Icons.Rounded.Public, contentDescription = "Search live archive", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (!hasSearched) {
            item(key = "suggestions") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "TRY LIVE LOOKUP",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(suggestedSearches, key = { it }) { sample ->
                            FilterChipPill(
                                label = sample,
                                selected = false,
                                onClick = { viewModel.searchAllTimeFighters(sample) },
                            )
                        }
                    }
                }
            }
        }

        // Live Wikipedia results section
        if (isSearching || searchError != null || liveResults.isNotEmpty() || hasSearched) {
            item(key = "live_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isSearching) "SEARCHING ALL-TIME UFC ARCHIVE…" else "LIVE ARCHIVE RESULTS (${liveResults.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (hasSearched && !isSearching) {
                        Text(
                            text = "CLEAR",
                            modifier = Modifier
                                .clickable { viewModel.clearAllTimeSearch() }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (searchError != null) {
                item(key = "live_error") {
                    Text(
                        text = searchError.orEmpty(),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            } else if (!isSearching && hasSearched && liveResults.isEmpty()) {
                item(key = "live_empty") {
                    Text(
                        text = "No extra Wikipedia fighter bios matched \"$query\". Try a full last name or tap a different spelling.",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(liveResults, key = { "wiki-${it.pageId}" }) { item ->
                    LiveFighterBioCard(
                        bio = item,
                        onClick = { selectedBio = item },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Bundled Offline Archive (1993–Present)
        item(key = "era_chips") {
            Column(modifier = Modifier.padding(top = 14.dp)) {
                Text(
                    text = "OFFLINE UFC 1–PRESENT LIBRARY",
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(allTimeEras, key = { it }) { e ->
                        FilterChipPill(
                            label = e,
                            selected = era == e,
                            onClick = { viewModel.allTimeEraFilter.value = e },
                            modifier = Modifier.testTag("all_time_era_${e.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }
        }

        item(key = "offline_count") {
            Text(
                text = "${archiveFighters.size} FIGHTERS IN ${era.uppercase()}",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(archiveFighters, key = { "arch-${it.id}" }) { fighter ->
            AllTimeLocalFighterCard(
                fighter = fighter,
                onClick = { onFighterClick(fighter.id) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
            )
        }
    }

    selectedBio?.let { bio ->
        LiveFighterBioDialog(
            bio = bio,
            onSaveOffline = {
                viewModel.saveAllTimeFighter(bio)
                selectedBio = null
            },
            onDismiss = { selectedBio = null },
        )
    }
}

@Composable
private fun LiveFighterBioCard(
    bio: AllTimeFighterBio,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OrgPhotoFrame(
                name = bio.title,
                photoUrl = bio.photoUrl,
                isLandmark = false,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "LIVE WIKIPEDIA BIO",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = bio.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = bio.extract,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AllTimeLocalFighterCard(
    fighter: FighterEntity,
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
        Row(
            modifier = Modifier.padding(12.dp),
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
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RankBeltPill(
                        label = if (fighter.isChampion) "CHAMP" else fighter.rankLabel,
                        isChampion = fighter.isChampion,
                        isSpecialTitle = fighter.isSpecialTitle,
                    )
                    Text(
                        text = "DEBUT ${fighter.ufcDebutYear} • ${fighter.division}",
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
                    text = fighter.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LiveFighterBioDialog(
    bio: AllTimeFighterBio,
    onSaveOffline: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                ) {
                    OrgPhotoFrame(
                        name = bio.title,
                        photoUrl = bio.photoUrl,
                        isLandmark = false,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.2f),
                                    0.6f to Color.Transparent,
                                    1f to MaterialTheme.colorScheme.surface,
                                ),
                            ),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                    ) {
                        Surface(shape = RoundedCornerShape(20.dp), color = Color.Black.copy(alpha = 0.55f)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.padding(6.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "ALL-TIME UFC ARCHIVE • WIKIPEDIA",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = bio.title.substringBefore(" ("),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = bio.extract,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onSaveOffline,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Offline", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(bio.wikiUrl))
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Full Record", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

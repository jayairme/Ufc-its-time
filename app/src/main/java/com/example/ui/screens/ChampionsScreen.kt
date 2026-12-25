package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.FighterEntity
import com.example.data.local.VideoEntity
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.ui.BeltLedgerViewModel
import com.example.ui.ChampFilter
import com.example.ui.components.FilterChipPill
import com.example.ui.components.HeroBanner
import com.example.ui.components.OctagonMonogram
import com.example.ui.components.RankBeltPill
import com.example.ui.components.SoundClipBar
import com.example.ui.theme.VictoryEmerald

@Composable
fun ChampionsScreen(
    viewModel: BeltLedgerViewModel,
    onFighterClick: (String) -> Unit,
    onVideoClick: (String) -> Unit = {},
    onSeeAllVideos: () -> Unit = {},
    onOpenOrg: () -> Unit = {},
    onOpenJoeRogan: () -> Unit = {},
    onOpenDanaWhite: () -> Unit = {},
    onOpenFreedom250: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val filter by viewModel.champFilter.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val filteredChampions = remember(state.champions, filter) {
        when (filter) {
            ChampFilter.ALL -> state.champions
            ChampFilter.MEN -> state.champions.filter { it.gender == "Men" && !it.isSpecialTitle }
            ChampFilter.WOMEN -> state.champions.filter { it.gender == "Women" }
            ChampFilter.SPECIAL -> state.champions.filter { it.isSpecialTitle }
        }
    }

    val p4pTop = remember(state.champions) {
        state.champions.filter { it.p4pRank != null }.sortedBy { it.p4pRank }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("champions_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item(key = "hero") {
            Box {
                HeroBanner(
                    drawableRes = R.drawable.img_hero_champions,
                    contentDescription = "Championship octagon under golden spotlights",
                    height = 300.dp,
                ) {
                    val pulseTransition = rememberInfiniteTransition(label = "title_energy")
                    val glowAlpha by pulseTransition.animateFloat(
                        initialValue = 0.45f,
                        targetValue = 0.92f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "glow_alpha",
                    )

                    val ufcMetallicBrush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFF7D6),
                            Color(0xFFFFD15C),
                            Color(0xFFE5B84B),
                            Color(0xFFB87B14),
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(0f, 220f),
                    )
                    val itsTimeElectricBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFFFE599),
                            Color(0xFFFF6B6B),
                        ),
                    )

                    Column {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD15C),
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "12 ACTIVE BELTHOLDERS • LIVE VAULT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFFFF0C2),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        // Monumental, electrifying stacked walkout lockup
                        Box {
                            Box(
                                modifier = Modifier
                                    .width(240.dp)
                                    .height(110.dp)
                                    .offset(x = (-10).dp, y = 4.dp)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFFE5B84B).copy(alpha = glowAlpha * 0.42f),
                                                Color(0xFFE03E3E).copy(alpha = glowAlpha * 0.24f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                            )
                            Column {
                                Text(
                                    text = "UFC",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 86.sp,
                                        lineHeight = 76.sp,
                                        letterSpacing = 5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic,
                                        brush = ufcMetallicBrush,
                                        shadow = Shadow(
                                            color = Color(0xFFE5B84B).copy(alpha = glowAlpha),
                                            offset = Offset(0f, 0f),
                                            blurRadius = 32f,
                                        ),
                                    ),
                                )
                                Text(
                                    text = "IT'S TIME!",
                                    modifier = Modifier.offset(y = (-6).dp),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 50.sp,
                                        lineHeight = 46.sp,
                                        letterSpacing = 3.sp,
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic,
                                        brush = itsTimeElectricBrush,
                                        shadow = Shadow(
                                            color = Color(0xFFE03E3E).copy(alpha = glowAlpha),
                                            offset = Offset(0f, 2f),
                                            blurRadius = 26f,
                                        ),
                                    ),
                                )
                            }
                        }
                        // Razor-sharp crimson-to-gold energy bar under title
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFFE03E3E),
                                            Color(0xFFFFD15C),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Champions, full fights, knockouts, pressers & backstories.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Subtle theme toggle button in top-right safe area
                IconButton(
                    onClick = { viewModel.toggleTheme(!state.prefs.darkTheme) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp, end = 12.dp)
                        .testTag("theme_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (state.prefs.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (state.prefs.darkTheme) "Switch to light theme" else "Switch to dark theme",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        item(key = "champs_sfx") {
            SoundClipBar(
                title = "IT'S TIME! WALKOUT",
                quotePreview = "\"It's time! Five rounds for the undisputed title!\"",
                sfx = FightSfx.WALKOUT_BOOM,
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "CHAMPS_SFX",
                realClipQuery = "UFC Bruce Buffer it's time announcement",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.WALKOUT_BOOM,
                        callout = "It's time! Five rounds for the undisputed championship of the world!",
                        label = "CHAMPS_SFX",
                        voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }

        if (p4pTop.isNotEmpty()) {
            item(key = "p4p_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "POUND-FOR-POUND SPOTLIGHT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            item(key = "p4p_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(p4pTop.take(6), key = { "p4p-${it.id}" }) { fighter ->
                        P4PSpotlightCard(
                            fighter = fighter,
                            onClick = { onFighterClick(fighter.id) },
                        )
                    }
                }
            }
        }

        if (state.orgMembers.isNotEmpty()) {
            item(key = "ufc_org_spotlight") {
                UfcOrgSpotlightBanner(
                    members = state.orgMembers,
                    onClick = onOpenOrg,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
            item(key = "freedom_250_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable(onClick = onOpenFreedom250)
                        .testTag("champs_freedom_250_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0A1628),
                    border = BorderStroke(1.2.dp, Color(0xFFFFD15C).copy(alpha = 0.72f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFD62839).copy(alpha = 0.28f),
                                        Color(0xFF0A1628),
                                    ),
                                ),
                            )
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFD62839),
                        ) {
                            Text(
                                text = "7/7\nKO",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = Color.White,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SPECIAL SHOWCASE • JUNE 14, 2026",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFD15C),
                            )
                            Text(
                                text = "UFC Freedom 250 — White House",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Gaethje vs. Topuria • Gane vs. Pereira",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open Freedom 250 White House card",
                            tint = Color(0xFFFFD15C),
                        )
                    }
                }
            }
            item(key = "rogan_spotlight") {
                val rogan = remember(state.orgMembers) { state.orgMembers.firstOrNull { it.id == "joe-rogan" } }
                val dana = remember(state.orgMembers) { state.orgMembers.firstOrNull { it.id == "dana-white" } }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenDanaWhite)
                            .testTag("champs_dana_white_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OctagonMonogram(
                                name = "Dana White",
                                isChampion = true,
                                size = 42.dp,
                                photoUrl = dana?.photoUrl.orEmpty(),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("CEO BIO", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary, maxLines = 1)
                                Text("Dana White", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenJoeRogan)
                            .testTag("champs_joe_rogan_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OctagonMonogram(
                                name = "Joe Rogan",
                                isChampion = true,
                                size = 42.dp,
                                photoUrl = rogan?.photoUrl.orEmpty(),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ICON BIO", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary, maxLines = 1)
                                Text("Joe Rogan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        if (state.videos.isNotEmpty()) {
            item(key = "videos_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "FILM, PRESSERS & BACKSTORIES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "SEE ALL",
                        modifier = Modifier
                            .clickable(onClick = onSeeAllVideos)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item(key = "videos_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.videos.filter { it.isFeatured }.ifEmpty { state.videos.take(4) }, key = { "feat-v-${it.id}" }) { vid ->
                        MiniVideoReelCard(video = vid, onClick = { onVideoClick(vid.id) })
                    }
                }
            }
        }

        item(key = "filter_chips") {
            LazyRow(
                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ChampFilter.entries, key = { it.name }) { chip ->
                    FilterChipPill(
                        label = chip.label,
                        selected = filter == chip,
                        onClick = { viewModel.champFilter.value = chip },
                        modifier = Modifier.testTag("champ_filter_${chip.name.lowercase()}"),
                    )
                }
            }
        }

        items(filteredChampions, key = { it.id }) { champion ->
            ChampionCard(
                fighter = champion,
                onClick = { onFighterClick(champion.id) },
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("champion_card_${champion.id}"),
            )
        }
    }
}

@Composable
private fun P4PSpotlightCard(
    fighter: FighterEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(156.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "P4P #${fighter.p4pRank}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = fighter.currentStreak,
                    style = MaterialTheme.typography.labelSmall,
                    color = VictoryEmerald,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OctagonMonogram(
                    name = fighter.name,
                    isChampion = true,
                    isSpecialTitle = fighter.isSpecialTitle,
                    size = 42.dp,
                    photoUrl = fighter.photoUrl,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fighter.recordString,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = "${fighter.finishRatePct}% FIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = fighter.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = fighter.division,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UfcOrgSpotlightBanner(
    members: List<com.example.data.local.OrgMemberEntity>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val featured = remember(members) {
        val picks = listOf("dana-white", "bruce-buffer", "org-ufc-apex", "joe-rogan")
        picks.mapNotNull { id -> members.firstOrNull { it.id == id } }.ifEmpty { members.take(4) }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("ufc_org_banner"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.surface,
                        ),
                    ),
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                featured.take(4).forEachIndexed { idx, m ->
                    OctagonMonogram(
                        name = m.name,
                        isChampion = idx == 0,
                        isSpecialTitle = false,
                        size = 42.dp,
                        photoUrl = m.photoUrl,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "INSIDE THE UFC",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "President, Org & Crew",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Dana White, UFC Apex, execs & broadcasters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open UFC Organization and Team gallery",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ChampionCard(
    fighter: FighterEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (fighter.isSpecialTitle) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = 0.11f),
                            MaterialTheme.colorScheme.surface,
                        ),
                    ),
                )
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OctagonMonogram(
                        name = fighter.name,
                        isChampion = true,
                        isSpecialTitle = fighter.isSpecialTitle,
                        size = 64.dp,
                        photoUrl = fighter.photoUrl,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            RankBeltPill(
                                label = fighter.rankLabel,
                                isChampion = true,
                                isSpecialTitle = fighter.isSpecialTitle,
                            )
                            Text(
                                text = "${fighter.division.uppercase()} (${fighter.weightLimitLbs})",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = fighter.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "\"${fighter.nickname}\" • ${fighter.country}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open ${fighter.name} bio",
                        tint = accent,
                    )
                }

                // Compact bio snippet
                Text(
                    text = fighter.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                // Key stats strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatCell("PRO RECORD", fighter.recordString)
                    StatCell("KO / SUB / DEC", "${fighter.winsKo}-${fighter.winsSub}-${fighter.winsDec}")
                    StatCell("DEFENSES", "${fighter.titleDefenses}")
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = VictoryEmerald,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = fighter.currentStreak,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = VictoryEmerald,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun MiniVideoReelCard(
    video: VideoEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(192.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                VideoThumbnailImage(video = video, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.28f)),
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(34.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${video.title}",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.8f),
                ) {
                    Text(
                        text = video.durationLabel,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = androidx.compose.ui.graphics.Color.White,
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = video.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

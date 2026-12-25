package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.OrgPhotoFrame
import com.example.ui.components.SoundClipBar
import com.example.ui.theme.SteelIce
import com.example.ui.theme.VictoryEmerald

private data class DanaChapter(
    val eyebrow: String,
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val body: String,
)

private data class DanaTimelineItem(
    val year: String,
    val headline: String,
    val detail: String,
)

private data class DanaPad(
    val label: String,
    val sub: String,
    val sfx: FightSfx,
    val callout: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DanaWhiteScreen(
    viewModel: BeltLedgerViewModel,
    onBack: () -> Unit,
    onOpenFreedom250: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val danaMember = remember(state.orgMembers) {
        state.orgMembers.firstOrNull { it.id == "dana-white" }
    }
    val photoUrl = danaMember?.photoUrl.orEmpty()

    val chapters = remember {
        listOf(
            DanaChapter(
                eyebrow = "ORIGINS & BOXING ROOTS",
                title = "Manchester, Las Vegas & Managing Fighters",
                icon = Icons.Rounded.SportsMma,
                accent = Color(0xFFE5B84B),
                body = "Born Dana Frederick White Jr. on July 28, 1969, in Manchester, Connecticut, Dana grew up splitting time between Massachusetts, Maine, and Las Vegas. He started out training boxercise classes in Boston before relocating to Las Vegas, where he worked as a boxing trainer and managed rising MMA stars Tito Ortiz and Chuck Liddell.\n\nIt was during contract negotiations with UFC's then-owners SEG that White learned the promotion might go up for sale — and immediately called his childhood friends Lorenzo and Frank Fertitta.",
            ),
            DanaChapter(
                eyebrow = "SAVING THE UFC (2001–2005)",
                title = "The $2 Million Gamble & The Ultimate Fighter",
                icon = Icons.Rounded.Tv,
                accent = Color(0xFFE03E3E),
                body = "In January 2001, Zuffa LLC — backed by the Fertitta brothers with Dana White installed as President — bought the struggling UFC for roughly $2 million. The sport was banned from cable PPV, fighting for athletic commission sanctioning state by state.\n\nDown tens of millions, White and the Fertittas bet everything on funding Season 1 of The Ultimate Fighter on Spike TV in 2005. On April 9, 2005, Forrest Griffin and Stephan Bonnar delivered an unforgettable free-TV brawl that instantly ignited UFC's mainstream explosion.",
            ),
            DanaChapter(
                eyebrow = "GLOBAL EMPIRE & TKO MERGER",
                title = "From $2M to a $4B Sale & Public Sports Giant",
                icon = Icons.Rounded.Business,
                accent = SteelIce,
                body = "Over the next decade, White spearheaded international expansion across the UK, Canada, Brazil, Europe, Australia, and the Middle East while building icons like Anderson Silva, Georges St-Pierre, Ronda Rousey, and Conor McGregor.\n\nIn 2016, WME-IMG (Endeavor) acquired the UFC for $4 billion with White remaining President (and later named CEO in 2023). The 2023 merger uniting UFC and WWE formed TKO Group Holdings (NYSE: TKO), turning the promotion into one of the most valuable live sports properties on Earth.",
            ),
            DanaChapter(
                eyebrow = "2026: PARAMOUNT+ & FREEDOM 250",
                title = "A New Broadcast Era & The White House Card",
                icon = Icons.Rounded.Public,
                accent = VictoryEmerald,
                body = "Entering 2026, Dana White guided the UFC into a landmark broadcast shift to Paramount+ with select CBS simulcasts — eliminating separate PPV charges for U.S. fans on numbered events.\n\nOn June 14, 2026, he staged the most ambitious venue production in combat sports history: UFC Freedom 250 live from the South Lawn of the White House in Washington, D.C., delivering seven consecutive knockout/TKO finishes.",
            ),
        )
    }

    val timeline = remember {
        listOf(
            DanaTimelineItem("1997", "Enters MMA Management", "Managed Tito Ortiz and Chuck Liddell in Las Vegas."),
            DanaTimelineItem("2001", "Appointed UFC President", "Zuffa LLC acquires UFC for $2M; state commission push begins."),
            DanaTimelineItem("2005", "TUF 1 Breakthrough", "Griffin vs. Bonnar finale draws millions and secures Spike TV future."),
            DanaTimelineItem("2009", "UFC 100 Landmark", "First UFC event to smash 1.6 million PPV buys."),
            DanaTimelineItem("2013", "Women Enter the Octagon", "Reversed past stance to sign Ronda Rousey for UFC 157."),
            DanaTimelineItem("2016", "$4B Endeavor Sale", "Landmark acquisition & debut at Madison Square Garden (UFC 205)."),
            DanaTimelineItem("2019", "UFC Apex Opens", "Launched corporate broadcast and live production campus in Las Vegas."),
            DanaTimelineItem("2023", "CEO & TKO Merger", "Named UFC CEO as UFC and WWE unite under TKO Group Holdings."),
            DanaTimelineItem("2026", "Paramount+ & Freedom 250", "New U.S. broadcast home plus the historic White House South Lawn card."),
        )
    }

    val danaCalls = remember {
        listOf(
            "\"If you don't know, now you know!\"",
            "\"We're live!\"",
            "\"That's what we do!\"",
            "\"Performance of the Night!\"",
            "\"This card is stacked.\"",
            "\"Let's go!\"",
        )
    }

    val pads = remember {
        listOf(
            DanaPad("NOW YOU KNOW", "Walkout Boom", FightSfx.WALKOUT_BOOM, "If you don't know, now you know!"),
            DanaPad("BONUS ALERT", "Ring Bell", FightSfx.RING_BELL, "Fifty thousand dollar Performance of the Night bonus!"),
            DanaPad("STACKED CARD", "Arena Horn", FightSfx.AIR_HORN, "This fight card is officially stacked!"),
            DanaPad("IT'S LIVE!", "Crowd Roar", FightSfx.CROWD_ROAR, "We are live from Las Vegas! Let's go!"),
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("dana_white_screen"),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
            ) {
                OrgPhotoFrame(
                    name = "Dana White",
                    photoUrl = photoUrl,
                    isLandmark = false,
                    accentColor = MaterialTheme.colorScheme.primary,
                    fallbackDrawable = R.drawable.img_news_interview,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.35f),
                                0.45f to Color.Black.copy(alpha = 0.42f),
                                0.85f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                1f to MaterialTheme.colorScheme.background,
                            ),
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dana_back_button")) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Go back", tint = Color.White, modifier = Modifier.padding(8.dp))
                        }
                    }
                    IconButton(onClick = { viewModel.toggleSoundMute() }) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (soundEnabled) "Mute SFX" else "Unmute SFX",
                                tint = if (soundEnabled) MaterialTheme.colorScheme.primary else Color.White,
                                modifier = Modifier.padding(8.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = "UFC PRESIDENT & CEO • SINCE 2001",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Text(
                        text = "DANA WHITE",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                    )
                    Text(
                        text = "The promoter who turned a $2M gamble into a global combat sports empire.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }

        item(key = "metrics") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DanaStatTile("LEADER", "2001", "25+ Yrs", Modifier.weight(1f))
                DanaStatTile("EVENTS", "700+", "Produced", Modifier.weight(1f))
                DanaStatTile("DEAL", "$4B+", "2016 Sale", Modifier.weight(1f))
                DanaStatTile("PARENT", "TKO", "CEO", Modifier.weight(1f))
            }
        }

        item(key = "sound_bar") {
            SoundClipBar(
                title = "FIGHT WEEK ANTHEM",
                quotePreview = "\"If you don't know, now you know!\"",
                sfx = FightSfx.WALKOUT_BOOM,
                voiceStyle = VoiceStyle.DANA_WHITE_STYLE,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "DANA_SFX",
                realClipQuery = "Dana White best UFC soundbites",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.WALKOUT_BOOM,
                        callout = "If you don't know, now you know! Welcome to Fight Week!",
                        label = "DANA_SFX",
                        voiceStyle = VoiceStyle.DANA_WHITE_STYLE,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        item(key = "freedom_link") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable(onClick = onOpenFreedom250)
                    .testTag("dana_freedom_250_banner"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0E1E3A),
                border = BorderStroke(1.dp, Color(0xFFE5B84B).copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.EmojiEvents, null, tint = Color(0xFFE5B84B), modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SIGNATURE 2026 PRODUCTION",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFD15C),
                        )
                        Text(
                            text = "UFC Freedom 250 — White House Card",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Text(
                            text = "Explore the full 7/7 KO South Lawn showcase",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                        )
                    }
                }
            }
        }

        item(key = "soundboard") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "PRESSER SOUNDBOARD (SYNTH SFX + VOICE)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                pads.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { pad ->
                            val playing = activeClip == pad.label
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(enabled = soundEnabled) {
                                        viewModel.playSoundClip(
                                            pad.sfx,
                                            pad.callout,
                                            pad.label,
                                            voiceStyle = VoiceStyle.DANA_WHITE_STYLE,
                                        )
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (playing) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                                else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (playing) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = if (playing) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play ${pad.label}",
                                        tint = if (playing) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column {
                                        Text(pad.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                                        Text(pad.sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "bio_hdr") {
            Text(
                text = "COMPLETE BIOGRAPHY",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        chapters.forEach { ch ->
            item(key = "d_ch_${ch.eyebrow}") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ch.accent.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(shape = RoundedCornerShape(8.dp), color = ch.accent.copy(alpha = 0.16f)) {
                                Icon(ch.icon, null, tint = ch.accent, modifier = Modifier.padding(6.dp).size(18.dp))
                            }
                            Column {
                                Text(ch.eyebrow, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ch.accent)
                                Text(ch.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        Text(ch.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item(key = "quotes") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SIGNATURE PHRASES", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        danaCalls.forEach { line ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.clickable(enabled = soundEnabled) {
                                    viewModel.playSoundClip(FightSfx.RING_BELL, line.replace("\"", ""), line)
                                },
                            ) {
                                Text(
                                    text = line,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "timeline") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Timeline, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("EXECUTIVE TIMELINE (1997–2026)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    }
                    timeline.forEach { node ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                modifier = Modifier.width(54.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(node.year, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(node.headline, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                Text(node.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        item(key = "wiki_link") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.WorkspacePremium, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("HONORS & LEADERSHIP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = "• Nevada Boxing Hall of Fame Inductee\n• World MMA Awards — Leading Man of the Year (record wins)\n• Armed Forces Foundation Patriot Award\n• Architect of UFC's global expansion & Paramount+ / CBS era",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://en.wikipedia.org/wiki/Dana_White")))
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Read Full Wikipedia Profile")
                    }
                }
            }
        }
    }
}

@Composable
private fun DanaStatTile(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

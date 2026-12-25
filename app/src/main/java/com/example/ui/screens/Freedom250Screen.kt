package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.BeltLedgerApp
import com.example.R
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.OctagonMonogram
import com.example.ui.components.SoundClipBar

private val NavyDeep = Color(0xFF071124)
private val NavyCard = Color(0xFF0F203D)
private val FreedomCrimson = Color(0xFFD62839)
private val FreedomGold = Color(0xFFFFD15C)
private val FreedomIvory = Color(0xFFF8F6F0)

private data class FreedomBout(
    val order: String,
    val label: String,
    val division: String,
    val winnerName: String,
    val winnerId: String?,
    val loserName: String,
    val loserId: String?,
    val method: String,
    val roundTime: String,
    val isTitle: Boolean,
    val recap: String,
)

private val freedom250Card = listOf(
    FreedomBout(
        order = "MAIN EVENT",
        label = "LIGHTWEIGHT CHAMPIONSHIP",
        division = "155 LBS",
        winnerName = "Justin Gaethje",
        winnerId = "justin-gaethje",
        loserName = "Ilia Topuria",
        loserId = "ilia-topuria",
        method = "TKO (Corner Stoppage)",
        roundTime = "END OF R4",
        isTitle = true,
        recap = "Surviving a heavy early knockdown, 'The Highlight' battered Topuria with ferocious leg kicks and relentless pressure until Topuria's corner halted the title bout before Round 5.",
    ),
    FreedomBout(
        order = "CO-MAIN",
        label = "INTERIM HEAVYWEIGHT TITLE",
        division = "265 LBS",
        winnerName = "Ciryl Gane",
        winnerId = "ciryl-gane",
        loserName = "Alex Pereira",
        loserId = "alex-pereira",
        method = "TKO (Punches)",
        roundTime = "R2 • 1:27",
        isTitle = true,
        recap = "Surgical footwork and blistering speed shut down Pereira's historic three-division bid on the South Lawn, setting up Gane's undisputed Heavyweight reign.",
    ),
    FreedomBout(
        order = "FEATURED",
        label = "BANTAMWEIGHT BOUT",
        division = "135 LBS",
        winnerName = "Sean O'Malley",
        winnerId = "sean-omalley",
        loserName = "Aiemann Zahabi",
        loserId = null,
        method = "KO (Punch)",
        roundTime = "R2 • 4:02",
        isTitle = false,
        recap = "Sniper precision under Washington D.C. floodlights — 'Suga' flatlined Zahabi with a textbook counter right hand late in Round 2.",
    ),
    FreedomBout(
        order = "MAIN CARD",
        label = "HEAVYWEIGHT BOUT",
        division = "265 LBS",
        winnerName = "Josh Hokit",
        winnerId = "josh-hokit",
        loserName = "Derrick Lewis",
        loserId = null,
        method = "TKO (Punches)",
        roundTime = "R2 • 4:09",
        isTitle = false,
        recap = "Former college wrestling standout Josh Hokit overwhelmed heavyweight KO king Derrick Lewis to announce himself as a genuine title threat.",
    ),
    FreedomBout(
        order = "MAIN CARD",
        label = "LIGHTWEIGHT BOUT",
        division = "155 LBS",
        winnerName = "Mauricio Ruffy",
        winnerId = null,
        loserName = "Michael Chandler",
        loserId = null,
        method = "TKO (Strikes)",
        roundTime = "R1 • 4:29",
        isTitle = false,
        recap = "Electric Round 1 fireworks as Ruffy kept the White House South Lawn roaring with a blistering first-frame stoppage.",
    ),
    FreedomBout(
        order = "MAIN CARD",
        label = "MIDDLEWEIGHT BOUT",
        division = "185 LBS",
        winnerName = "Bo Nickal",
        winnerId = null,
        loserName = "Kyle Daukaus",
        loserId = null,
        method = "TKO (Punches)",
        roundTime = "R1 • 4:34",
        isTitle = false,
        recap = "Three-time NCAA wrestling champ Bo Nickal brought the home-crowd energy to a boil with a thunderous Round 1 TKO finish.",
    ),
    FreedomBout(
        order = "OPENER",
        label = "FEATHERWEIGHT BOUT",
        division = "145 LBS",
        winnerName = "Diego Lopes",
        winnerId = "diego-lopes",
        loserName = "Steve Garcia",
        loserId = "steve-garcia",
        method = "KO (Strikes)",
        roundTime = "R2 • 2:42",
        isTitle = false,
        recap = "Kickstarting a 7-for-7 knockout night on the South Lawn, Diego Lopes dropped Garcia with fearless exchanges in Round 2.",
    ),
)

@Composable
fun Freedom250Screen(
    viewModel: BeltLedgerViewModel,
    onBack: () -> Unit,
    onFighterClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val fighterMap = remember(state.allFighters) {
        state.allFighters.associateBy { it.id }
    }

    var whiteHousePhoto by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val app = context.applicationContext as? BeltLedgerApp
        if (app != null) {
            runCatching {
                val res = app.photoApi.fetchPageImages(titlesPipeSeparated = "White House", thumbSize = 800)
                val url = res.query?.pages?.firstOrNull()?.thumbnail?.source.orEmpty()
                if (url.startsWith("https://") && !url.lowercase().endsWith(".svg")) {
                    whiteHousePhoto = url
                }
            }
        }
    }

    val pulse = rememberInfiniteTransition(label = "freedom_glow")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow",
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeep)
            .testTag("freedom_250_screen"),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        // Monumental White House Hero
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp),
            ) {
                AsyncImage(
                    model = R.drawable.img_event_fight_night,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (whiteHousePhoto.isNotBlank() && !LocalInspectionMode.current) {
                    AsyncImage(
                        model = whiteHousePhoto,
                        contentDescription = "The White House South Lawn in Washington, D.C.",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Patriotic navy/crimson nocturnal spotlight overlay + subtle star particles
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to NavyDeep.copy(alpha = 0.55f),
                                0.45f to Color(0xFF1A0E24).copy(alpha = 0.62f),
                                0.85f to NavyDeep.copy(alpha = 0.96f),
                                1f to NavyDeep,
                            ),
                        ),
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stars = listOf(
                        Offset(0.12f, 0.22f), Offset(0.28f, 0.14f), Offset(0.52f, 0.18f),
                        Offset(0.74f, 0.12f), Offset(0.88f, 0.25f), Offset(0.21f, 0.36f),
                        Offset(0.82f, 0.4f), Offset(0.42f, 0.28f), Offset(0.65f, 0.31f),
                    )
                    stars.forEachIndexed { idx, p ->
                        val alpha = if (idx % 2 == 0) glowAlpha * 0.85f else (1.1f - glowAlpha) * 0.7f
                        drawCircle(
                            color = FreedomGold.copy(alpha = alpha.coerceIn(0.15f, 0.95f)),
                            radius = if (idx % 3 == 0) 4.2f else 2.6f,
                            center = Offset(size.width * p.x, size.height * p.y),
                        )
                    }
                }

                // Back & Sound controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("freedom_back_button")) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Go back", tint = Color.White, modifier = Modifier.padding(8.dp))
                        }
                    }
                    IconButton(onClick = { viewModel.toggleSoundMute() }) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (soundEnabled) "Mute SFX" else "Unmute SFX",
                                tint = if (soundEnabled) FreedomGold else Color.White,
                                modifier = Modifier.padding(8.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = FreedomCrimson,
                        border = BorderStroke(1.dp, FreedomGold.copy(alpha = 0.75f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Flag, null, tint = FreedomGold, modifier = Modifier.size(13.dp))
                            Text(
                                text = "JUNE 14, 2026 • WHITE HOUSE SOUTH LAWN",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }

                    Text(
                        text = "UFC FREEDOM 250",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            brush = Brush.horizontalGradient(listOf(FreedomIvory, FreedomGold, FreedomCrimson)),
                        ),
                    )
                    // Patriotic tri-color stripe bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                    ) {
                        Box(Modifier.weight(1f).fillMaxSize().background(FreedomCrimson))
                        Box(Modifier.weight(1f).fillMaxSize().background(FreedomIvory))
                        Box(Modifier.weight(1f).fillMaxSize().background(FreedomGold))
                    }
                    Text(
                        text = "Historic America 250th Anniversary card in Washington, D.C. — every single bout ended by knockout.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDDE5F0),
                    )
                }
            }
        }

        // Historic stats banner
        item(key = "stats") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FreedomStatTile("7 / 7", "KO / TKO", FreedomCrimson, Modifier.weight(1f))
                FreedomStatTile("2", "TITLE BOUTS", FreedomGold, Modifier.weight(1f))
                FreedomStatTile("D.C.", "SOUTH LAWN", Color(0xFF7FB3FF), Modifier.weight(1f))
                FreedomStatTile("250TH", "ANNIV. CARD", FreedomIvory, Modifier.weight(1f))
            }
        }

        // Commemorative sound clip bar
        item(key = "sound_bar") {
            SoundClipBar(
                title = "WHITE HOUSE WALKOUT",
                quotePreview = "\"Live from the South Lawn of the White House!\"",
                sfx = FightSfx.WALKOUT_BOOM,
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "FREEDOM_MAIN",
                realClipQuery = "UFC Freedom 250 White House highlights",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.WALKOUT_BOOM,
                        callout = "It's time! Live from the South Lawn of the White House, UFC Freedom 250!",
                        label = "FREEDOM_MAIN",
                        voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        // Historic venue spotlight card
        item(key = "venue_note") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = NavyCard,
                border = BorderStroke(1.dp, FreedomGold.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(shape = CircleShape, color = FreedomGold.copy(alpha = 0.16f)) {
                        Icon(Icons.Rounded.AccountBalance, null, tint = FreedomGold, modifier = Modifier.padding(10.dp).size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "100% FINISH RATE • UNPRECEDENTED NIGHT",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = FreedomGold,
                        )
                        Text(
                            text = "Never before had the UFC built an Octagon on the South Lawn of the White House — and all seven bouts ended in decisive KO/TKO victories capped by Justin Gaethje dethroning Ilia Topuria.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5E0EF),
                        )
                    }
                }
            }
        }

        // Sound effects mini pads
        item(key = "mini_pads") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val quick = listOf(
                    Triple("KO ROAR", FightSfx.CROWD_ROAR, "Seven for seven knockouts on the South Lawn!"),
                    Triple("FINAL BELL", FightSfx.TRIPLE_BELL, "And new undisputed lightweight champion, Justin Gaethje!"),
                    Triple("TITLE HORN", FightSfx.AIR_HORN, "History made in Washington D.C.!"),
                )
                quick.forEach { (label, sfx, line) ->
                    val playing = activeClip == "F250_$label"
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = soundEnabled) {
                                viewModel.playSoundClip(sfx, line, "F250_$label")
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (playing) FreedomCrimson.copy(alpha = 0.3f) else NavyCard,
                        border = BorderStroke(1.dp, if (playing) FreedomGold else Color.White.copy(alpha = 0.16f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (playing) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                                contentDescription = "Play $label",
                                tint = FreedomGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FreedomIvory,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        item(key = "card_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Star, null, tint = FreedomGold, modifier = Modifier.size(16.dp))
                Text(
                    text = "COMPLETE 7-BOUT RESULTS CARD",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = FreedomGold,
                )
            }
        }

        items(freedom250Card, key = { "${it.order}_${it.winnerName}" }) { bout ->
            val winner = bout.winnerId?.let { fighterMap[it] }
            val loser = bout.loserId?.let { fighterMap[it] }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable(enabled = winner != null) {
                        if (winner != null) onFighterClick(winner.id)
                    },
                shape = RoundedCornerShape(18.dp),
                color = NavyCard,
                border = BorderStroke(
                    width = if (bout.isTitle) 1.4.dp else 1.dp,
                    color = if (bout.isTitle) FreedomGold.copy(alpha = 0.7f) else FreedomCrimson.copy(alpha = 0.35f),
                ),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (bout.isTitle) {
                                Icon(Icons.Rounded.EmojiEvents, null, tint = FreedomGold, modifier = Modifier.size(15.dp))
                            } else {
                                Icon(Icons.Rounded.Whatshot, null, tint = FreedomCrimson, modifier = Modifier.size(15.dp))
                            }
                            Text(
                                text = "${bout.order} • ${bout.label}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (bout.isTitle) FreedomGold else Color(0xFFFF8F9B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = FreedomCrimson,
                        ) {
                            Text(
                                text = bout.roundTime,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OctagonMonogram(
                            name = bout.winnerName,
                            isChampion = bout.isTitle,
                            size = 54.dp,
                            photoUrl = winner?.photoUrl.orEmpty(),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bout.winnerName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = FreedomIvory,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "def. ${bout.loserName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB6C4DA),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${bout.method} • ${bout.division}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FreedomGold,
                            )
                        }
                        if (loser != null) {
                            OctagonMonogram(
                                name = bout.loserName,
                                isChampion = false,
                                size = 44.dp,
                                photoUrl = loser.photoUrl,
                            )
                        }
                    }

                    Text(
                        text = bout.recap,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5E0EF),
                    )
                }
            }
        }

        item(key = "footer") {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Arena sound effects are original synthesized audio paired with optional on-device announcer voice.",
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF93A5C0),
            )
        }
    }
}

@Composable
private fun FreedomStatTile(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = NavyCard,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = color, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = FreedomIvory.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

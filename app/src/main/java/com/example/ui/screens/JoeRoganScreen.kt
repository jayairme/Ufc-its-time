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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.ui.components.openRealClipSearch
import com.example.ui.theme.SteelIce
import com.example.ui.theme.VictoryEmerald

private data class BioChapter(
    val eyebrow: String,
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val body: String,
)

private data class TimelineNode(
    val year: String,
    val headline: String,
    val detail: String,
)

private data class SoundboardPad(
    val label: String,
    val sub: String,
    val sfx: FightSfx,
    val callout: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JoeRoganScreen(
    viewModel: BeltLedgerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val roganMember = remember(state.orgMembers) {
        state.orgMembers.firstOrNull { it.id == "joe-rogan" }
    }
    val photoUrl = roganMember?.photoUrl.orEmpty()

    val chapters = remember {
        listOf(
            BioChapter(
                eyebrow = "ORIGINS & MARTIAL ARTS",
                title = "From Taekwondo Champ to Dual BJJ Black Belt",
                icon = Icons.Rounded.SportsMartialArts,
                accent = Color(0xFFE5B84B),
                body = "Born Joseph James Rogan on August 11, 1967, in Newark, New Jersey, Joe Rogan fell in love with combat sports in his teens after experiencing bullying. By age 19 he won the U.S. Open Taekwondo Championship heavyweight title, compiled a 2–1 amateur kickboxing record, and taught martial arts around Boston.\n\nLater, watching Royce Gracie dominate early UFC tournaments inspired Rogan to dive head-first into Brazilian Jiu-Jitsu. He went on to earn black belts under two legends: gi BJJ under Jean Jacques Machado and no-gi submission grappling under Eddie Bravo (10th Planet Jiu-Jitsu).",
            ),
            BioChapter(
                eyebrow = "COMEDY & TELEVISION",
                title = "Stand-Up Clubs, NewsRadio & Fear Factor",
                icon = Icons.Rounded.TheaterComedy,
                accent = Color(0xFFE03E3E),
                body = "Rogan launched his stand-up comedy career in Boston in August 1988, developing an energetic, observational, and raw stage style. After relocating to Los Angeles, he broke out on television as Joe Garrelli on NBC's hit sitcom NewsRadio (1995–1999).\n\nIn 2001, he became the host of NBC's reality phenomenon Fear Factor, which ran for six seasons and brought him into millions of living rooms every week — building the mainstream profile that helped give the UFC a recognizable crossover voice.",
            ),
            BioChapter(
                eyebrow = "OCTAGON BROADCAST ICON",
                title = "Voice of the UFC (UFC 12 to Present)",
                icon = Icons.Rounded.Mic,
                accent = SteelIce,
                body = "Joe Rogan's UFC journey began on February 7, 1997, at UFC 12 in Dothan, Alabama, where he debuted as a backstage and post-fight interviewer. When Zuffa acquired the UFC in 2001, Dana White convinced Rogan to return — initially working for free tickets before signing on full-time as color commentator at UFC 37.5 in 2002.\n\nFor over two decades alongside Mike Goldberg, and later Jon Anik and Daniel Cormier, Rogan revolutionized sports commentary by translating complex BJJ submissions, Muay Thai clinches, and octagon footwork in real time for casual and hardcore fans alike. Today he focuses on major U.S. numbered events and historic championship cards.",
            ),
            BioChapter(
                eyebrow = "GLOBAL MEDIA PHENOMENON",
                title = "The Joe Rogan Experience",
                icon = Icons.Rounded.Podcasts,
                accent = VictoryEmerald,
                body = "On December 24, 2009, Rogan uploaded the very first episode of The Joe Rogan Experience (JRE) from his home. Over the following decade, JRE grew into the world's most listened-to long-form podcast — hosting UFC champions, coaches, scientists, comedians, musicians, and cultural figures for unedited three-hour conversations.\n\nRegular MMA companions with Brendan Schaub, Eddie Bravo, Bryan Callen, and Matt Serra helped keep fight storytelling front and center for tens of millions of listeners worldwide.",
            ),
        )
    }

    val timeline = remember {
        listOf(
            TimelineNode("1987", "US Open Taekwondo Champion", "Won the lightweight/heavyweight tournament division at age 19 in New England."),
            TimelineNode("1988", "First Stand-Up Set", "Performed his inaugural comedy routine at Stitches Comedy Club in Boston."),
            TimelineNode("1995", "NewsRadio Breakout", "Cast as electrician Joe Garrelli on NBC's cult classic sitcom."),
            TimelineNode("1997", "UFC 12 Debut", "Joined the Octagon broadcast team as a backstage interviewer in Alabama."),
            TimelineNode("2001", "Fear Factor Host", "Launched six seasons hosting NBC's smash reality series."),
            TimelineNode("2002", "Color Commentator", "Returned under Dana White at UFC 37.5 as full-time ringside analyst."),
            TimelineNode("2009", "JRE Podcast Launched", "Premiered The Joe Rogan Experience on December 24, 2009."),
            TimelineNode("2012", "BJJ Black Belts", "Awarded black belts by both Eddie Bravo (10th Planet) and Jean Jacques Machado."),
            TimelineNode("2020", "Exclusive Media Deal", "Signed landmark podcast deal relocating studio operations to Austin, Texas."),
            TimelineNode("2026", "29+ Years in the UFC", "Still calling flagship U.S. numbered UFC events and historic title clashes."),
        )
    }

    val signatureCalls = remember {
        listOf(
            "\"OH! HE TAGGED HIM!\"",
            "\"He's hurt!\"",
            "\"IT IS ALL OVER!\"",
            "\"That's tight — it's locked in!\"",
            "\"Watch the calf kicks!\"",
            "\"Steel sharpens steel\"",
            "\"High-level problem solving\"",
            "\"This crowd is losing their mind!\"",
        )
    }

    val soundPads = remember {
        listOf(
            SoundboardPad("OH! HE'S HURT", "Canvas Slam", FightSfx.OCTAGON_THUD, "Oh! He tagged him! He's hurt!"),
            SoundboardPad("KO ROAR", "Arena Crowd", FightSfx.CROWD_ROAR, "Unbelievable knockout! This arena is going crazy!"),
            SoundboardPad("TRIPLE BELL", "Fight Over", FightSfx.TRIPLE_BELL, "And it is all over! What a finish!"),
            SoundboardPad("10-SEC CLAP", "Warning", FightSfx.TEN_SEC_CLAP, "Ten seconds remaining in the round!"),
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("joe_rogan_screen"),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
            ) {
                OrgPhotoFrame(
                    name = "Joe Rogan",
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
                                0.48f to Color.Black.copy(alpha = 0.45f),
                                0.85f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                1f to MaterialTheme.colorScheme.background,
                            ),
                        ),
                )

                // Top bar inside hero
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("rogan_back_button"),
                    ) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Go back",
                                tint = Color.White,
                                modifier = Modifier.padding(8.dp),
                            )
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

                // Bottom hero lockup
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            text = "UFC COLOR COMMENTATOR • SINCE UFC 12 (1997)",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Text(
                        text = "JOE ROGAN",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                    )
                    Text(
                        text = "Martial artist, dual BJJ black belt, comedian, podcaster & the iconic voice of the Octagon.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }

        // Key metrics strip
        item(key = "metrics") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RoganStatTile("UFC DEBUT", "1997", "UFC 12", Modifier.weight(1f))
                RoganStatTile("TENURE", "29+ YRS", "Broadcast", Modifier.weight(1f))
                RoganStatTile("BJJ", "2 BLACK", "Belts", Modifier.weight(1f))
                RoganStatTile("TKD", "US OPEN", "Champion", Modifier.weight(1f))
            }
        }

        // Featured sound clip bar
        item(key = "sound_bar") {
            SoundClipBar(
                title = "COMMENTARY DESK CALL",
                quotePreview = "\"OH! He tagged him! Unbelievable moment!\"",
                sfx = FightSfx.CROWD_ROAR,
                voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "ROGAN_DESK",
                realClipQuery = "Joe Rogan best UFC commentary reactions",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.CROWD_ROAR,
                        callout = "Oh! He tagged him! Unbelievable moment inside the Octagon!",
                        label = "ROGAN_DESK",
                        voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        // 4-Pad Arena Soundboard
        item(key = "soundboard") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "JOE ROGAN & UFC SOUNDBOARD (SYNTH SFX + VOICE)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    soundPads.chunked(2).forEach { rowPads ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowPads.forEach { pad ->
                                val playing = activeClip == pad.label
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = soundEnabled) {
                                            viewModel.playSoundClip(
                                                sfx = pad.sfx,
                                                callout = pad.callout,
                                                label = pad.label,
                                                voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                                            )
                                        }
                                        .testTag("rogan_pad_${pad.label.lowercase().replace(" ", "_")}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (playing) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (playing) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.outline,
                                    ),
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
                                            Text(
                                                text = pad.label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = pad.sub,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { openRealClipSearch(context, "Joe Rogan UFC funniest and best commentary clips") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rogan_real_clips_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Hear Real Joe Rogan UFC Clips on YouTube",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Extensive Bio Chapters
        item(key = "bio_divider") {
            Text(
                text = "COMPLETE BIOGRAPHY",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        chapters.forEach { chapter ->
            item(key = "ch_${chapter.eyebrow}") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, chapter.accent.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = chapter.accent.copy(alpha = 0.16f),
                            ) {
                                Icon(
                                    imageVector = chapter.icon,
                                    contentDescription = null,
                                    tint = chapter.accent,
                                    modifier = Modifier.padding(6.dp).size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = chapter.eyebrow,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = chapter.accent,
                                )
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Text(
                            text = chapter.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Signature Calls
        item(key = "calls") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "SIGNATURE BROADCAST CALLS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        signatureCalls.forEach { line ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.clickable(enabled = soundEnabled) {
                                    viewModel.playSoundClip(
                                        FightSfx.WALKOUT_BOOM,
                                        line.replace("\"", ""),
                                        line,
                                        voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
                                    )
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

        // Career Timeline
        item(key = "timeline") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.Timeline, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "CAREER TIMELINE (1987–2026)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    timeline.forEach { node ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                modifier = Modifier.width(54.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(
                                        text = node.year,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = node.headline,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = node.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Awards & Wikipedia link
        item(key = "awards") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "HONORS & RECOGNITION",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "• World MMA Awards — MMA Personality of the Year (multiple wins)\n• Wrestling Observer Newsletter — Best Television Announcer (2×)\n• Black Belt in BJJ (Jean Jacques Machado & 10th Planet Jiu-Jitsu)\n• U.S. Open Taekwondo Championship Winner",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://en.wikipedia.org/wiki/Joe_Rogan"))
                            runCatching { context.startActivity(intent) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Read Full Wikipedia Profile")
                    }
                }
            }
        }
    }
}

@Composable
private fun RoganStatTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

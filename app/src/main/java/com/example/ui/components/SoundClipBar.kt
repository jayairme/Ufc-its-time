package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle

fun openRealClipSearch(context: Context, query: String) {
    val encoded = Uri.encode(query)
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded"))
    runCatching { context.startActivity(intent) }
}

/**
 * Compact UFC & Joe Rogan themed sound clip strip placed on every tab/page.
 * Plays offline synthesized arena SFX + styled announcer callout via TextToSpeech,
 * with an optional one-tap headphones button to hear the real broadcast clip on YouTube.
 */
@Composable
fun SoundClipBar(
    title: String,
    quotePreview: String,
    sfx: FightSfx,
    soundEnabled: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onToggleMute: () -> Unit,
    voiceStyle: VoiceStyle = VoiceStyle.UFC_ANNOUNCER,
    realClipQuery: String? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val pulse = rememberInfiniteTransition(label = "sound_pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isPlaying) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "play_scale",
    )

    val accent = when (voiceStyle) {
        VoiceStyle.JOE_ROGAN_STYLE -> MaterialTheme.colorScheme.secondary
        VoiceStyle.DANA_WHITE_STYLE -> MaterialTheme.colorScheme.primary
        VoiceStyle.UFC_ANNOUNCER -> MaterialTheme.colorScheme.primary
    }
    val secondary = MaterialTheme.colorScheme.secondary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = soundEnabled, onClick = onPlay)
            .testTag("sound_clip_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isPlaying) secondary else accent.copy(alpha = 0.45f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            (if (isPlaying) secondary else accent).copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.surface,
                        ),
                    ),
                )
                .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                modifier = Modifier
                    .size(38.dp)
                    .scale(scale),
                shape = CircleShape,
                color = if (soundEnabled) accent else MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                        contentDescription = "Play $title sound clip",
                        tint = if (soundEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = if (isPlaying) {
                        "PLAYING • ${voiceStyle.badge} • ${sfx.label.uppercase()}"
                    } else {
                        "${voiceStyle.badge} CLIP: $title"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isPlaying) secondary else accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = quotePreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!realClipQuery.isNullOrBlank()) {
                IconButton(
                    onClick = { openRealClipSearch(context, realClipQuery) },
                    modifier = Modifier.testTag("real_clip_${title.lowercase().replace(" ", "_")}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = "Hear real $title clip on YouTube",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("sound_mute_toggle"),
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) "Mute sound clips" else "Unmute sound clips",
                    tint = if (soundEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

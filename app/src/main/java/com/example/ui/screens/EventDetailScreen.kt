package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SoundClipBar
import com.example.ui.util.TimeZoneFormatter

@Composable
fun EventDetailScreen(
    eventId: String,
    viewModel: BeltLedgerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val event by viewModel.observeEvent(eventId).collectAsStateWithLifecycle(initialValue = null)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tz = state.prefs.timeZoneLabel
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val ev = event
        if (granted && ev != null) {
            viewModel.setEventReminder(ev, true, ev.reminderLeadMinutes)
        }
    }

    val ev = event
    if (ev == null) {
        Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val boutLines = ev.featuredBoutLines.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item(key = "top_bar") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Navigate back")
                }
                Text(
                    text = if (ev.isUpcoming) "EVENT BRIEF" else "ARCHIVE EVENT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        item(key = "summary") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(ev.name, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                Text(ev.subtitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text(ev.dateLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text("${ev.venue}, ${ev.city}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item(key = "event_sfx") {
            SoundClipBar(
                title = "FIGHT NIGHT CALL",
                quotePreview = "\"${ev.name} — ${ev.mainEventHeadline}!\"",
                sfx = FightSfx.WALKOUT_BOOM,
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "EVENT_DETAIL_SFX",
                realClipQuery = "${ev.name} UFC highlights",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.WALKOUT_BOOM,
                        callout = "It's time! ${ev.name}! ${ev.mainEventHeadline}!",
                        label = "EVENT_DETAIL_SFX",
                        voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        item(key = "watch") {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LiveTv, null, tint = MaterialTheme.colorScheme.primary)
                        Text("HOW TO WATCH", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(ev.watchPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text("Broadcast: ${ev.watchBroadcast}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    Text("Prelims: ${ev.watchPrelims}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(ev.watchNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("EARLY PRELIMS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(TimeZoneFormatter.convertFromEt(ev.earlyPrelimsEt, tz), style = MaterialTheme.typography.labelLarge)
                        }
                        Column {
                            Text("PRELIMS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(TimeZoneFormatter.convertFromEt(ev.prelimsEt, tz), style = MaterialTheme.typography.labelLarge)
                        }
                        Column {
                            Text("MAIN CARD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(TimeZoneFormatter.convertFromEt(ev.mainCardEt, tz), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        if (ev.isUpcoming) {
            item(key = "alerts") {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("SHOWTIME NOTIFICATION LEAD TIME", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1440 to "24h", 60 to "1h", 15 to "15m").forEach { (mins, label) ->
                                FilterChipPill(
                                    label = "$label before",
                                    selected = ev.reminderLeadMinutes == mins,
                                    onClick = { viewModel.setEventReminder(ev, ev.reminderEnabled, mins) },
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.setEventReminder(ev, !ev.reminderEnabled, ev.reminderLeadMinutes)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ev.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = if (ev.reminderEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            ),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(if (ev.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (ev.reminderEnabled) "Reminder Active — Tap to Disable" else "Enable Fight Night Reminder")
                        }
                    }
                }
            }
        }

        item(key = "card_header") {
            Text(
                text = "FEATURED FIGHT CARD",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        itemsIndexed(boutLines) { index, line ->
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (index == 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = when (index) {
                            0 -> "MAIN EVENT"
                            1 -> "CO-MAIN EVENT"
                            else -> "MAIN CARD BOUT"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(line, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

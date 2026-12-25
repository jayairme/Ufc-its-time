package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.data.local.EventEntity
import com.example.ui.BeltLedgerViewModel
import com.example.ui.components.FilterChipPill
import com.example.ui.components.HeroBanner
import com.example.ui.components.SoundClipBar
import com.example.ui.util.TimeZoneFormatter

@Composable
fun EventsScreen(
    viewModel: BeltLedgerViewModel,
    onEventClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val zone = state.prefs.timeZoneLabel
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val activeClip by viewModel.activeClipLabel.collectAsStateWithLifecycle()

    var pendingEventForAlert by remember { mutableStateOf<EventEntity?>(null) }
    var pendingIsTest by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val ev = pendingEventForAlert
        if (granted && ev != null) {
            if (pendingIsTest) {
                viewModel.sendTestNotification(ev)
            } else {
                viewModel.setEventReminder(ev, enabled = true, leadMinutes = ev.reminderLeadMinutes)
            }
        }
        pendingEventForAlert = null
        pendingIsTest = false
    }

    fun requestOrRunNotification(event: EventEntity, isTest: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                pendingEventForAlert = event
                pendingIsTest = isTest
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        if (isTest) {
            viewModel.sendTestNotification(event)
        } else {
            viewModel.setEventReminder(event, enabled = !event.reminderEnabled, leadMinutes = event.reminderLeadMinutes)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("events_list"),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item(key = "hero") {
            HeroBanner(
                drawableRes = R.drawable.img_event_fight_night,
                contentDescription = "Packed fight night arena lit in crimson and gold",
                height = 200.dp,
            ) {
                Column {
                    Text(
                        text = "UPCOMING 2027 SCHEDULE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "EVENTS & SHOWTIMES",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Paramount+ & CBS broadcast guide with live walkout alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "events_sfx") {
            SoundClipBar(
                title = "10-SECOND CLAPPER",
                quotePreview = "\"Seconds out! Ten seconds remaining in the round!\"",
                sfx = FightSfx.TEN_SEC_CLAP,
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                soundEnabled = soundEnabled,
                isPlaying = activeClip == "EVENTS_SFX",
                realClipQuery = "UFC 10 second clapper sound effect",
                onPlay = {
                    viewModel.playSoundClip(
                        sfx = FightSfx.TEN_SEC_CLAP,
                        callout = "Seconds out! Ten seconds remaining in the round!",
                        label = "EVENTS_SFX",
                        voiceStyle = VoiceStyle.UFC_ANNOUNCER,
                    )
                },
                onToggleMute = { viewModel.toggleSoundMute() },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
            )
        }

        // 12-Hour Automatic Sync Status & Controls
        item(key = "auto_sync_status") {
            AutoSyncStatusCard(
                enabled = state.prefs.autoSyncEnabled,
                lastSyncMillis = state.prefs.lastSyncMillis,
                summary = state.prefs.lastSyncSummary,
                isSyncing = state.isSyncing,
                onToggle = { viewModel.toggleAutoSync(it, context) },
                onSyncNow = { viewModel.refreshLiveNews() },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp),
            )
        }

        // Dedicated How to Watch Overview Card
        item(key = "how_to_watch_banner") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LiveTv,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "HOW TO WATCH UFC IN 2026–2027",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Every live Fight Night and numbered card streams exclusively on Paramount+ in the U.S. — with NO separate PPV fee. Select numbered cards also simulcast on CBS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Timezone switcher
        item(key = "tz_selector") {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "DISPLAY SHOWTIMES IN",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(TimeZoneFormatter.supportedZones, key = { it }) { tz ->
                        FilterChipPill(
                            label = tz,
                            selected = zone == tz,
                            onClick = { viewModel.setTimeZone(tz) },
                            modifier = Modifier.testTag("tz_chip_${tz.lowercase()}"),
                        )
                    }
                }
            }
        }

        items(state.upcomingEvents, key = { it.id }) { event ->
            UpcomingEventCard(
                event = event,
                timeZone = zone,
                onClick = { onEventClick(event.id) },
                onToggleAlert = { requestOrRunNotification(event, isTest = false) },
                onSendTest = { requestOrRunNotification(event, isTest = true) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun UpcomingEventCard(
    event: EventEntity,
    timeZone: String,
    onClick: () -> Unit,
    onToggleAlert: () -> Unit,
    onSendTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (event.isNumbered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (event.isNumbered) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accent.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = if (event.isNumbered) "NUMBERED CARD" else "FIGHT NIGHT",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(
                        text = event.dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = event.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = event.mainEventHeadline,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(
                        text = "${event.venue} • ${event.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Showtime strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ShowtimeCol("EARLY", TimeZoneFormatter.convertFromEt(event.earlyPrelimsEt, timeZone))
                ShowtimeCol("PRELIMS", TimeZoneFormatter.convertFromEt(event.prelimsEt, timeZone))
                ShowtimeCol("MAIN CARD", TimeZoneFormatter.convertFromEt(event.mainCardEt, timeZone), highlight = true)
            }

            // How to Watch pill row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.LiveTv, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Text(
                    text = "Watch: ${event.watchBroadcast}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Notification Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onToggleAlert,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("alert_button_${event.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (event.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = if (event.reminderEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = if (event.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (event.reminderEnabled) "Alert On" else "Notify Me",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }

                OutlinedButton(
                    onClick = onSendTest,
                    modifier = Modifier.height(48.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ShowtimeCol(label: String, time: String, highlight: Boolean = false) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = time,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun AutoSyncStatusCard(
    enabled: Boolean,
    lastSyncMillis: Long,
    summary: String,
    isSyncing: Boolean,
    onToggle: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lastSyncLabel = remember(lastSyncMillis) {
        if (lastSyncMillis <= 0L) {
            "Pending first sync"
        } else {
            val mins = ((System.currentTimeMillis() - lastSyncMillis) / 60_000L).coerceAtLeast(0L)
            when {
                mins < 1L -> "Just now"
                mins < 60L -> "${mins}m ago"
                mins < 1_440L -> "${mins / 60L}h ago"
                else -> "${mins / 1_440L}d ago"
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("auto_sync_status_card"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = null,
                    tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = if (isSyncing) "SYNCING LIVE DATA…" else if (enabled) "AUTO-SYNC • EVERY 12 HOURS" else "AUTO-SYNC PAUSED",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (summary.isNotBlank() && lastSyncMillis > 0L) {
                        "Last: $lastSyncLabel • $summary"
                    } else {
                        "Fights, events & headlines • $lastSyncLabel"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(
                onClick = onSyncNow,
                enabled = !isSyncing,
                modifier = Modifier.testTag("sync_now_button"),
            ) {
                Text(
                    text = "Sync",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("auto_sync_toggle"),
            )
        }
    }
}

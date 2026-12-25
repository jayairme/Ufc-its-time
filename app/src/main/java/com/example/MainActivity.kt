package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.notifications.FightAlertReceiver
import com.example.ui.BeltLedgerViewModel
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.ChampionsScreen
import com.example.ui.screens.DanaWhiteScreen
import com.example.ui.screens.EventDetailScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.FighterDetailScreen
import com.example.ui.screens.Freedom250Screen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.JoeRoganScreen
import com.example.ui.screens.MediaHubScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.BeltLedgerTheme

const val ROUTE_CHAMPIONS = "champions"
const val ROUTE_ROSTER = "roster"
const val ROUTE_HISTORY = "history"
const val ROUTE_EVENTS = "events"
const val ROUTE_MEDIA = "media"
const val ROUTE_FIGHTER_DETAIL = "fighter/{fighterId}"
const val ROUTE_EVENT_DETAIL = "event/{eventId}"
const val ROUTE_ARTICLE_DETAIL = "article/{articleId}"
const val ROUTE_VIDEO_PLAYER = "video/{videoId}"
const val ROUTE_JOE_ROGAN = "joe_rogan"
const val ROUTE_DANA_WHITE = "dana_white"
const val ROUTE_FREEDOM_250 = "freedom_250"

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val topDestinations = listOf(
    NavDestination(ROUTE_CHAMPIONS, "Champs", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    NavDestination(ROUTE_ROSTER, "Roster", Icons.Rounded.Groups, Icons.Outlined.Groups),
    NavDestination(ROUTE_HISTORY, "History", Icons.Rounded.History, Icons.Outlined.History),
    NavDestination(ROUTE_EVENTS, "Events", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDestination(ROUTE_MEDIA, "Media", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FightAlertReceiver.ensureChannel(this)

        val app = application as BeltLedgerApp
        val vmFactory = BeltLedgerViewModel.Factory(app.repository, app.audioEngine)

        setContent {
            val viewModel: BeltLedgerViewModel = viewModel(factory = vmFactory)
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            BeltLedgerTheme(darkTheme = state.prefs.darkTheme) {
                UfcItsTimeApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun UfcItsTimeApp(viewModel: BeltLedgerViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = topDestinations.any { it.route == currentRoute }

    val snackbarHostState = remember { SnackbarHostState() }
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Automatically play a deep male announcer + MMA arena SFX clip when entering any page or tab
    LaunchedEffect(currentRoute) {
        when (currentRoute) {
            ROUTE_CHAMPIONS -> viewModel.playSoundClip(
                sfx = FightSfx.WALKOUT_BOOM,
                callout = "It's time! UFC Champions!",
                label = "CHAMPS_SFX",
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
            )
            ROUTE_ROSTER -> viewModel.playSoundClip(
                sfx = FightSfx.RING_BELL,
                callout = "Tale of the tape!",
                label = "ROSTER_SFX",
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
            )
            ROUTE_HISTORY -> viewModel.playSoundClip(
                sfx = FightSfx.TRIPLE_BELL,
                callout = "And it is all over!",
                label = "HISTORY_SFX",
                voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
            )
            ROUTE_EVENTS -> viewModel.playSoundClip(
                sfx = FightSfx.TEN_SEC_CLAP,
                callout = "Ten seconds remaining!",
                label = "EVENTS_SFX",
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
            )
            ROUTE_MEDIA -> viewModel.playSoundClip(
                sfx = FightSfx.CROWD_ROAR,
                callout = "Oh! He tagged him!",
                label = "MEDIA_SFX",
                voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
            )
            ROUTE_JOE_ROGAN -> viewModel.playSoundClip(
                sfx = FightSfx.OCTAGON_THUD,
                callout = "Joe Rogan! Voice of the Octagon!",
                label = "ROGAN_DESK",
                voiceStyle = VoiceStyle.JOE_ROGAN_STYLE,
            )
            ROUTE_DANA_WHITE -> viewModel.playSoundClip(
                sfx = FightSfx.WALKOUT_BOOM,
                callout = "If you don't know, now you know!",
                label = "DANA_SFX",
                voiceStyle = VoiceStyle.DANA_WHITE_STYLE,
            )
            ROUTE_FREEDOM_250 -> viewModel.playSoundClip(
                sfx = FightSfx.AIR_HORN,
                callout = "Live from the White House! UFC Freedom 250!",
                label = "FREEDOM_MAIN",
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
            )
            ROUTE_FIGHTER_DETAIL -> viewModel.playSoundClip(
                sfx = FightSfx.RING_BELL,
                callout = "Fighter profile!",
                label = "FIGHTER_SFX",
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
            )
            ROUTE_EVENT_DETAIL -> viewModel.playSoundClip(
                sfx = FightSfx.TEN_SEC_CLAP,
                callout = "Fight night preview!",
                label = "EVENT_DETAIL_SFX",
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
            )
            ROUTE_ARTICLE_DETAIL -> viewModel.playSoundClip(
                sfx = FightSfx.OCTAGON_THUD,
                callout = null,
                label = "ARTICLE_SFX",
                voiceStyle = VoiceStyle.UFC_ANNOUNCER,
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(navController, dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isTopLevel && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(navController, dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}"),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_CHAMPIONS,
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 960.dp),
                ) {
                    composable(ROUTE_CHAMPIONS) {
                        ChampionsScreen(
                            viewModel = viewModel,
                            onFighterClick = { id -> navController.navigate("fighter/$id") },
                            onVideoClick = { id -> navController.navigate("video/$id") },
                            onSeeAllVideos = {
                                viewModel.mediaTab.value = 0
                                navigateTopLevel(navController, ROUTE_MEDIA)
                            },
                            onOpenOrg = {
                                viewModel.rosterTab.value = 2
                                navigateTopLevel(navController, ROUTE_ROSTER)
                            },
                            onOpenJoeRogan = { navController.navigate(ROUTE_JOE_ROGAN) },
                            onOpenDanaWhite = { navController.navigate(ROUTE_DANA_WHITE) },
                            onOpenFreedom250 = { navController.navigate(ROUTE_FREEDOM_250) },
                        )
                    }
                    composable(ROUTE_ROSTER) {
                        RosterScreen(
                            viewModel = viewModel,
                            onFighterClick = { id -> navController.navigate("fighter/$id") },
                            onOpenJoeRogan = { navController.navigate(ROUTE_JOE_ROGAN) },
                            onOpenDanaWhite = { navController.navigate(ROUTE_DANA_WHITE) },
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        HistoryScreen(
                            viewModel = viewModel,
                            onFighterClick = { id -> navController.navigate("fighter/$id") },
                            onEventClick = { id -> navController.navigate("event/$id") },
                            onVideoClick = { id -> navController.navigate("video/$id") },
                        )
                    }
                    composable(ROUTE_EVENTS) {
                        EventsScreen(
                            viewModel = viewModel,
                            onEventClick = { id -> navController.navigate("event/$id") },
                        )
                    }
                    composable(ROUTE_MEDIA) {
                        MediaHubScreen(
                            viewModel = viewModel,
                            onVideoClick = { id -> navController.navigate("video/$id") },
                            onArticleClick = { id -> navController.navigate("article/$id") },
                        )
                    }
                    composable(
                        route = ROUTE_FIGHTER_DETAIL,
                        arguments = listOf(navArgument("fighterId") { type = NavType.StringType }),
                    ) { entry ->
                        val fighterId = entry.arguments?.getString("fighterId").orEmpty()
                        FighterDetailScreen(
                            fighterId = fighterId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onVideoClick = { id -> navController.navigate("video/$id") },
                        )
                    }
                    composable(
                        route = ROUTE_EVENT_DETAIL,
                        arguments = listOf(navArgument("eventId") { type = NavType.StringType }),
                    ) { entry ->
                        val eventId = entry.arguments?.getString("eventId").orEmpty()
                        EventDetailScreen(
                            eventId = eventId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(
                        route = ROUTE_ARTICLE_DETAIL,
                        arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                    ) { entry ->
                        val articleId = entry.arguments?.getString("articleId").orEmpty()
                        ArticleDetailScreen(
                            articleId = articleId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onFighterClick = { id -> navController.navigate("fighter/$id") },
                        )
                    }
                    composable(
                        route = ROUTE_VIDEO_PLAYER,
                        arguments = listOf(navArgument("videoId") { type = NavType.StringType }),
                    ) { entry ->
                        val videoId = entry.arguments?.getString("videoId").orEmpty()
                        VideoPlayerScreen(
                            videoId = videoId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onFighterClick = { id -> navController.navigate("fighter/$id") },
                            onSelectVideo = { id -> navController.navigate("video/$id") },
                        )
                    }
                    composable(ROUTE_JOE_ROGAN) {
                        JoeRoganScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(ROUTE_DANA_WHITE) {
                        DanaWhiteScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenFreedom250 = { navController.navigate(ROUTE_FREEDOM_250) },
                        )
                    }
                    composable(ROUTE_FREEDOM_250) {
                        Freedom250Screen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onFighterClick = { id -> navController.navigate("fighter/$id") },
                        )
                    }
                }
            }
        }
    }
}

private fun navigateTopLevel(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

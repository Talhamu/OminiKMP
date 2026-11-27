package com.fitfat.user.app.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.fitfat.user.ui.theme.Omni
import org.jetbrains.compose.resources.*
import omini.shared.generated.resources.*
import com.fitfat.user.features.home.model.*
import com.fitfat.user.features.home.viewmodel.*
import com.fitfat.user.ui.components.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.navigation.compose.*
import androidx.savedstate.read
import com.fitfat.user.features.home.view.SessionListScreen
import com.fitfat.user.features.home.view.HomeScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitfat.user.features.session.service.SessionDetailService
import com.fitfat.user.features.session.view.SessionDetailScreen
import com.fitfat.user.features.session.viewmodel.SessionDetailViewModel
import kotlin.io.encoding.Base64
import com.fitfat.user.features.impact.service.ImpactDetailService
import com.fitfat.user.features.impact.view.ImpactDetailScreen
import com.fitfat.user.features.impact.viewmodel.ImpactDetailViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OmniNavigation(home: HomeViewModel, details: SessionDetailService, impacts: ImpactDetailService) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "home"
    val listState = rememberLazyListState(
        cacheWindow = remember { LazyLayoutCacheWindow(aheadFraction = .5f, behindFraction = .5f) },
    )
    val openSession: (String) -> Unit = remember(nav) {
        { id -> nav.navigate("session/" + Base64.UrlSafe.encode(id.encodeToByteArray())) { launchSingleTop = true } }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Omni.background).safeDrawingPadding()) {
        // Route lambdas retain a stable state holder as the window changes size.
        // Capturing a changing Boolean recreates the NavHost graph builder on rotation.
        val wide by rememberUpdatedState(maxWidth >= Omni.tabletWidth)
        val density = LocalDensity.current
        var bottomBarHeight by remember { mutableStateOf(if (wide) 68.dp else 60.dp) }
        Box(Modifier.fillMaxSize()) {
            NavHost(
                nav, startDestination = "home", modifier = Modifier.fillMaxSize(),
                enterTransition = { fadeIn(tween(250)) },
                exitTransition = { fadeOut(tween(250)) },
                popEnterTransition = { fadeIn(tween(250)) },
                popExitTransition = { fadeOut(tween(250)) },
            ) {
                composable("home") {
                    Box(Modifier.fillMaxSize().padding(bottom = bottomBarHeight)) {
                        HomeScreen(home, wide, listState,
                            viewAll = { nav.navigate("sessions") },
                            logout = { nav.navigate("logged-out") { popUpTo("home") { inclusive = true } } },
                            open = openSession)
                    }
                }
                composable("sessions") {
                    SessionListScreen(home.state, wide, { nav.popBackStack() }, openSession)
                }
                composable("logged-out") {
                    Column(Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Label(stringResource(Res.string.logged_out), 24, weight = FontWeight.Bold)
                        Button(onClick = {
                            home.load(Period.Week, SessionFilter.All)
                            nav.navigate("home") { popUpTo("logged-out") { inclusive = true } }
                        }) { Text(stringResource(Res.string.enter_demo)) }
                    }
                }
                composable("profile") {
                    Box(Modifier.fillMaxSize().padding(bottom = bottomBarHeight)) {
                        Label(stringResource(Res.string.profile), 28, Modifier.padding(20.dp), weight = FontWeight.Bold)
                    }
                }
                composable("session/{id}") { destination ->
                    val id = remember(destination) {
                        Base64.UrlSafe.decode(requireNotNull(destination.arguments).read { getString("id") }).decodeToString()
                    }
                    val vm = viewModel(key = id) { SessionDetailViewModel(id, details) }
                    val backLabel = if (nav.previousBackStackEntry?.destination?.route == "sessions")
                        Res.string.all_sessions else Res.string.home
                    SessionDetailScreen(vm, wide, backLabel = backLabel, back = { nav.popBackStack() }, deleted = {
                        home.load()
                        nav.popBackStack()
                    }, openImpact = { impactId ->
                        nav.navigate("impact/" + Base64.UrlSafe.encode(id.encodeToByteArray()) + "/" +
                            Base64.UrlSafe.encode(impactId.encodeToByteArray())) { launchSingleTop = true }
                    })
                }
                composable("impact/{sessionId}/{impactId}") { destination ->
                    val ids = remember(destination) {
                        requireNotNull(destination.arguments).read {
                            Base64.UrlSafe.decode(getString("sessionId")).decodeToString() to
                                Base64.UrlSafe.decode(getString("impactId")).decodeToString()
                        }
                    }
                    val vm = viewModel(key = "${ids.first}/${ids.second}") {
                        ImpactDetailViewModel(ids.first, ids.second, impacts)
                    }
                    ImpactDetailScreen(vm, wide, back = { nav.popBackStack() })
                }
            }
            if (route == "home" || route == "profile") {
                Row(Modifier.fillMaxWidth().align(Alignment.BottomCenter).background(Omni.background)
                    .onSizeChanged { bottomBarHeight = with(density) { it.height.toDp() } }) {
                    listOf("home" to Res.string.home, "profile" to Res.string.profile).forEach { (key, label) ->
                        val active = key == route
                        val color = if (active) Omni.blue else Omni.muted
                        Column(Modifier.weight(1f).selectable(active, role = Role.Tab) {
                            if (!active) {
                                if (key == "home") nav.popBackStack("home", false)
                                else nav.navigate("profile") { launchSingleTop = true }
                            }
                        }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Glyph(if (key == "home") Res.drawable.home_icon else Res.drawable.profile_icon,
                                if (wide) 30 else 26, color)
                            Label(stringResource(label), if (wide) 18 else 14, color = color)
                        }
                    }
                }
            }
        }
    }
}

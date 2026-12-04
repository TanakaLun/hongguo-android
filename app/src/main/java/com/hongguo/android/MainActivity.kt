package com.hongguo.android

import com.hongguo.android.ui.components.*
import androidx.compose.foundation.isSystemInDarkTheme
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.SnackbarResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.EnterExitState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountViewModel
import com.hongguo.tv.TvMode
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.navBackStackOf

private val GlassRailWidth = 60.dp
private val GlassRailMargin = 8.dp
internal val MainTabs = listOf(AppTab.HOME, AppTab.CATEGORY, AppTab.FAVORITES, AppTab.MINE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (TvMode.redirectFromPhoneIfNeeded(this)) return
        applyThemeWindow(storedThemePalette())
        setContent {
            val model: HongguoViewModel = viewModel()
            val state by model.state.collectAsStateWithLifecycle()
            val snackbar = remember { SnackbarHostState() }
            // The style picks each page's layout; the mode picks light or dark colors for it.
            val layout = state.themeStyle
            val dark = resolveDark(state.themeMode, layout, isSystemInDarkTheme())
            // 沉浸暗场's video feed stays dark in every mode, with its status bar and bottom bar.
            val feedDark = layout == AppThemeStyle.IMMERSIVE && state.tab == AppTab.HOME && state.selectedCard == null
            // A detail page's blurred header and the account page's cinema hero run behind the transparent status bar.
            var detailPictureUnderBar by remember(state.selectedCard?.id) { mutableStateOf(true) }
            var accountHeroUnderBar by remember(state.tab, state.accountPageVisit) { mutableStateOf(true) }
            val statusBarOverPicture = (state.selectedCard != null && !isWideLayout() && detailPictureUnderBar) ||
                (state.selectedCard == null && state.tab == AppTab.ACCOUNT && accountHeroUnderBar)
            // The player owns the system bars while open; the theme re-applies them when it closes.
            HongguoTheme(layout, dark = dark, windowDark = dark || feedDark, statusBarOverPicture = statusBarOverPicture, applyToWindow = !state.playerOpen) {
                CompositionLocalProvider(
                    LocalDetailPictureUnderBar provides { detailPictureUnderBar = it },
                    LocalAccountHeroUnderBar provides { accountHeroUnderBar = it },
                ) {
                val accountModel: AccountViewModel = viewModel()
                val accountState by accountModel.state.collectAsStateWithLifecycle()
                val updateModel: UpdateViewModel = viewModel()
                val updateState by updateModel.state.collectAsStateWithLifecycle()
                val signedIn = accountState.sessionStatus == AccountSessionStatus.LOGGED_IN
                BackHandler(enabled = state.playerOpen || state.selectedCard != null || state.tab != AppTab.HOME) {
                    when {
                        state.playerOpen -> model.closePlayer()
                        state.selectedCard != null -> model.closeDetail()
                        state.tab == AppTab.SEARCH -> model.closeSearch()
                        state.tab == AppTab.RANK -> model.closeRank()
                        state.tab == AppTab.ACCOUNT -> model.closeAccount()
                        state.tab == AppTab.SETTINGS -> model.closeSettings()
                        state.tab == AppTab.THEME_STYLE -> model.closeThemeStyle()
                        state.tab == AppTab.PLAYBACK_SETTINGS -> model.closePlaybackSettings()
                        state.tab == AppTab.ACCOUNT_SETTINGS -> model.closeAccountSettings()
                        state.tab == AppTab.STORAGE_SETTINGS -> model.closeStorageSettings()
                        state.tab == AppTab.ABOUT -> model.closeAbout()
                        state.tab in setOf(AppTab.HISTORY, AppTab.FAVORITES) -> model.closeLibrary()
                        state.tab in setOf(AppTab.PLAY_HISTORY, AppTab.LOCAL_FAVORITES) -> model.closeMyLibrary()
                        else -> model.selectTab(AppTab.HOME)
                    }
                }
                // The player rises over the detail page and fades away when closed.
                AnimatedContent(targetState = state.playerOpen && state.detail != null, label = "player_transition",
                    transitionSpec = {
                        if (targetState) (slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 8 } + fadeIn(tween(220)))
                            .togetherWith(fadeOut(tween(180)))
                        else fadeIn(tween(220)).togetherWith(slideOutVertically(tween(260)) { it / 10 } + fadeOut(tween(200)))
                    }) { playerShown ->
                // False as soon as the player starts closing (or the page starts leaving), not when the fade ends.
                val playerActive = transition.targetState == EnterExitState.Visible
                if (playerShown) EpisodePlayerScreen(state, model, accountModel, active = playerActive)
                else {
                    val showNav = state.selectedCard == null && state.tab !in setOf(
                        AppTab.SEARCH, AppTab.RANK, AppTab.ACCOUNT, AppTab.SETTINGS, AppTab.THEME_STYLE,
                        AppTab.PLAYBACK_SETTINGS, AppTab.ACCOUNT_SETTINGS, AppTab.STORAGE_SETTINGS, AppTab.ABOUT, AppTab.PLAY_HISTORY, AppTab.LOCAL_FAVORITES,
                    )
                    // 液态玻璃: the bar floats as a liquid-glass capsule and the page runs underneath it.
                    val floatingNav = showNav && state.navBarStyle == NavBarStyle.GLASS && supportsLiquidGlass()
                    val backdrop = rememberGlassBackdrop()
                    val wide = isWideLayout()
                    val glassRail = floatingNav && wide
                    val glassBottom = floatingNav && !wide
                    val navClearance = if (glassBottom) floatingNavClearance() else 0.dp
                    val railClearance = if (glassRail) GlassRailWidth + GlassRailMargin * 2 else 0.dp
                    var previewSurfaceVisible by remember { mutableStateOf(false) }
                    val reportPreviewSurface = remember { { visible: Boolean -> previewSurfaceVisible = visible } }
                    val glassOverVideo = floatingNav && feedDark && previewSurfaceVisible
                    Row(Modifier.fillMaxSize()) {
                    if (wide && showNav && !floatingNav) {
                        HongguoTheme(layout, dark = dark || feedDark, applyToWindow = false) {
                             AppNavigation(state.tab, model::selectTab, style = layout, vertical = true)
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                    Scaffold(containerColor = Canvas,
                        snackbarHost = { SnackbarHost(snackbar, Modifier.testTag("app_snackbar")
                            .padding(start = railClearance, bottom = if (glassBottom) 76.dp else 0.dp)) }, bottomBar = {
                        if (showNav && !floatingNav && !wide) HongguoTheme(layout, dark = dark || feedDark, applyToWindow = false) {
                            AppNavigation(state.tab, model::selectTab, style = layout)
                        }
                    }) { insets ->
                        val direction = LocalLayoutDirection.current
                        // The top inset is applied per page: 沉浸暗场's feed and detail picture run up under the transparent
                        // status bar instead of leaving a solid band above them.
                        val topInset = insets.calculateTopPadding()
                        val safe = WindowInsets.safeDrawing.asPaddingValues()
                        val safeStart = if (glassRail) maxOf(safe.calculateStartPadding(direction), insets.calculateStartPadding(direction))
                            else insets.calculateStartPadding(direction)
                        val safeEnd = if (glassRail) maxOf(safe.calculateEndPadding(direction), insets.calculateEndPadding(direction))
                            else insets.calculateEndPadding(direction)
                        val pagePadding = PaddingValues(start = safeStart, top = 0.dp, end = safeEnd,
                            bottom = if (glassBottom) 0.dp else insets.calculateBottomPadding())
                        Box(Modifier.fillMaxSize()) {
                        CompositionLocalProvider(LocalNavClearance provides navClearance) {
                        // A detail page keeps drawing its last state while it slides out after 返回.
                        val lastDetail = remember { LastDetailState() }
                        SideEffect {
                            state.selectedCard?.let {
                                lastDetail.id = it.id
                                lastDetail.state = state
                            }
                        }
                        // Project the ViewModel navigation state onto a miuix-nav back stack. Settings
                        // subpages are pushed on top of their real parent (the hub, or the page that
                        // opened them), so a predictive-back pop reveals that parent instead of
                        // replacing the top route with a different page.
                        val settingsParent = if (state.tab in SettingsSubPages) model.navParentOf(state.tab) else null
                        val desiredRoutes = remember(state.selectedCard?.id, state.tab, settingsParent) {
                            buildList {
                                add(AppRoute.Main)
                                when {
                                    state.tab == AppTab.SETTINGS -> add(AppRoute.Settings)
                                    state.tab in SettingsSubPages -> {
                                        when (settingsParent) {
                                            AppTab.SETTINGS -> add(AppRoute.Settings)
                                            null, state.tab -> Unit
                                            in MainTabs -> Unit
                                            else -> add(AppRoute.Tab(settingsParent))
                                        }
                                        add(AppRoute.SettingsChild(state.tab))
                                    }
                                    state.tab !in MainTabs -> add(AppRoute.Tab(state.tab))
                                }
                                state.selectedCard?.let { add(AppRoute.Detail(it.id)) }
                            }
                        }
                        val navBackStack = remember { navBackStackOf(*desiredRoutes.toTypedArray()) }
                        LaunchedEffect(desiredRoutes) { navBackStack.reconcileWith(desiredRoutes) }
                        Column(Modifier.fillMaxSize()
                            .then(if (floatingNav && !glassOverVideo) Modifier.glassBackdropSource(backdrop).background(Canvas) else Modifier)
                            .padding(pagePadding).semantics { testTagsAsResourceId = true }) {
                            NavDisplay(
                                backStack = navBackStack,
                                modifier = Modifier.fillMaxSize(),
                                onBack = {
                                    when {
                                        state.playerOpen -> model.closePlayer()
                                        state.selectedCard != null -> {
                                            navBackStack.removeLastOrNull()
                                            model.closeDetail()
                                        }
                                        state.tab != AppTab.HOME -> {
                                            navBackStack.removeLastOrNull()
                                            closeSecondaryTab(state.tab, model)
                                        }
                                        else -> Unit
                                    }
                                },
                            ) {
                                entry<AppRoute.Main> {
                                    EntryActive {
                                        MainPagerPage(
                                            state = state, model = model, accountModel = accountModel,
                                            accountState = accountState, signedIn = signedIn,
                                            updateState = updateState, updateModel = updateModel,
                                            layout = layout, topInset = topInset, railClearance = railClearance,
                                            floatingNav = floatingNav, reportPreviewSurface = reportPreviewSurface,
                                        )
                                    }
                                }
                                entry<AppRoute.Tab> { route ->
                                    EntryActive {
                                        SecondaryTabPage(
                                            tab = route.tab, state = state, model = model,
                                            accountModel = accountModel, accountState = accountState,
                                            updateState = updateState, updateModel = updateModel,
                                            layout = layout, topInset = topInset, railClearance = railClearance,
                                        )
                                    }
                                }
                                entry<AppRoute.Settings> {
                                    EntryActive {
                                        SecondaryTabPage(
                                            tab = AppTab.SETTINGS, state = state, model = model,
                                            accountModel = accountModel, accountState = accountState,
                                            updateState = updateState, updateModel = updateModel,
                                            layout = layout, topInset = topInset, railClearance = railClearance,
                                        )
                                    }
                                }
                                entry<AppRoute.SettingsChild> { route ->
                                    EntryActive {
                                        SecondaryTabPage(
                                            tab = route.tab, state = state, model = model,
                                            accountModel = accountModel, accountState = accountState,
                                            updateState = updateState, updateModel = updateModel,
                                            layout = layout, topInset = topInset, railClearance = railClearance,
                                        )
                                    }
                                }
                                entry<AppRoute.Detail> { route ->
                                    EntryActive {
                                        val detailState = when {
                                            state.selectedCard?.id == route.cardId -> state
                                            lastDetail.id == route.cardId -> lastDetail.state
                                            else -> null
                                        }
                                        if (detailState != null) {
                                            DetailPage(
                                                detailState = detailState, model = model,
                                                accountModel = accountModel, layout = layout,
                                                railClearance = railClearance,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                        if (floatingNav) HongguoTheme(layout, dark = dark || feedDark, applyToWindow = false) {
                            val placement = if (glassRail) Modifier.align(Alignment.CenterStart)
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                                .padding(start = GlassRailMargin, top = GlassRailMargin, bottom = GlassRailMargin)
                                .size(GlassRailWidth, 256.dp)
                            else Modifier.align(Alignment.BottomCenter)
                                .padding(horizontal = 16.dp)
                                .widthIn(max = 460.dp)
                            AppNavigation(state.tab, model::selectTab, placement,
                                style = layout, backdrop = backdrop, vertical = glassRail, overVideo = glassOverVideo)
                        }
                        }
                    }
                    }
                    }
                }
                }
                if (state.themeOnboardingPending) {
                    ThemeOnboardingDialog(current = state.themeStyle,
                        onConfirm = { choice -> model.completeThemeOnboarding(choice) },
                        onSkip = { model.completeThemeOnboarding(null) })
                }
                // The "change it in settings" hint waits for any update dialog, and survives rotation: it is only
                // cleared after it has been shown. A dialog appearing mid-way cancels it and it is shown again later.
                val themeHint = state.themeHint
                LaunchedEffect(themeHint, updateState.visible, state.themeOnboardingPending) {
                    if (themeHint == null || updateState.visible || state.themeOnboardingPending) return@LaunchedEffect
                    snackbar.showSnackbar(themeHint, withDismissAction = true, duration = SnackbarDuration.Long)
                    model.consumeThemeHint()
                }
                val updateNotice = updateState.notice
                LaunchedEffect(updateNotice, state.playerOpen) {
                    if (updateNotice == null) return@LaunchedEffect
                    val failed = updateState.error != null && !updateState.downloading
                    updateModel.consumeNotice()
                    if (state.playerOpen) {
                        Toast.makeText(this@MainActivity, updateNotice, Toast.LENGTH_SHORT).show()
                        return@LaunchedEffect
                    }
                    val result = snackbar.showSnackbar(
                        message = updateNotice,
                        actionLabel = if (failed) "查看" else null,
                        duration = if (failed) SnackbarDuration.Long else SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) updateModel.showUpdateDialog()
                }
                // A startup update prompt waits until the theme picker has been answered, so two dialogs never stack.
                UpdateDialogs(updateState, updateModel, this@MainActivity, deferred = state.themeOnboardingPending)
                ReservationResultDialog(accountState.reservationResult, accountModel::consumeReservationResult)
                }
            }
        }
    }
}

/**
 * The saved theme, read before composition so the window and system bars match it from the first Compose frame.
 * The system's starting window (themes.xml) is drawn earlier and stays light; a dark splash would need a
 * separate starting theme.
 */
private fun ComponentActivity.storedThemePalette(): HongguoPalette {
    val preferences = getSharedPreferences(ThemePreferences.FILE, android.content.Context.MODE_PRIVATE)
    val systemDark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    val style = AppThemeStyle.fromKey(preferences.getString(ThemePreferences.STYLE, null))
    val mode = ThemeMode.stored(preferences.getString(ThemePreferences.MODE, null),
        preferences.getBoolean(ThemePreferences.DARK_FOLLOWS_SYSTEM, false))
    // 沉浸暗场 opens on its always-dark feed.
    return style.palette(resolveDark(mode, style, systemDark) || style == AppThemeStyle.IMMERSIVE)
}

internal fun mainTabIndex(tab: AppTab): Int = MainTabs.indexOf(tab).coerceAtLeast(0)

/** Mirrors the back stack pop onto the ViewModel's own origin-aware close action. */
private fun closeSecondaryTab(tab: AppTab, model: HongguoViewModel) {
    when (tab) {
        AppTab.SEARCH -> model.closeSearch()
        AppTab.RANK -> model.closeRank()
        AppTab.ACCOUNT -> model.closeAccount()
        AppTab.SETTINGS -> model.closeSettings()
        AppTab.THEME_STYLE -> model.closeThemeStyle()
        AppTab.PLAYBACK_SETTINGS -> model.closePlaybackSettings()
        AppTab.ACCOUNT_SETTINGS -> model.closeAccountSettings()
        AppTab.STORAGE_SETTINGS -> model.closeStorageSettings()
        AppTab.ABOUT -> model.closeAbout()
        AppTab.HISTORY, AppTab.FAVORITES -> model.closeLibrary()
        AppTab.PLAY_HISTORY, AppTab.LOCAL_FAVORITES -> model.closeMyLibrary()
        else -> model.selectTab(AppTab.HOME)
    }
}

@Composable
internal fun MainTabContent(
    tab: AppTab,
    state: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    accountState: com.hongguo.account.AccountState,
    signedIn: Boolean,
    updateState: UpdateUiState,
    updateModel: UpdateViewModel,
    layout: AppThemeStyle,
    railClearance: Dp,
    reportPreviewSurface: ((Boolean) -> Unit)?,
) {
    when (tab) {
        AppTab.HOME -> when (layout) {
            AppThemeStyle.IMMERSIVE -> HongguoTheme(layout, dark = true, applyToWindow = false) {
                ImmersiveHome(state, model, railClearance, reportPreviewSurface)
            }
            AppThemeStyle.CARDS -> CardsHome(state, model)
            AppThemeStyle.WARM -> {
                BrandHeader()
                HomeScreen(state, model)
            }
        }
        AppTab.CATEGORY -> when (layout) {
            AppThemeStyle.IMMERSIVE -> ImmersiveTheater(state, model)
            AppThemeStyle.CARDS -> CardsDiscover(state, model)
            AppThemeStyle.WARM -> CategoryScreen(state, model)
        }
        AppTab.FAVORITES -> when (layout) {
            AppThemeStyle.IMMERSIVE -> ImmersiveLibrary(state, model, accountModel)
            AppThemeStyle.CARDS -> CardsLibrary(state, model, accountModel)
            AppThemeStyle.WARM -> LibraryScreen(state, model, accountModel)
        }
        AppTab.MINE -> MyScreen(
            state,
            model,
            updateState = updateState,
            updateModel = updateModel,
            accountName = if (accountState.sessionStatus == AccountSessionStatus.WEBSITE_ONLY) {
                accountState.websiteProfile?.nickname ?: "官网登录已保存"
            } else {
                accountState.profile?.nickname
            },
            accountAvatar = if (accountState.sessionStatus == AccountSessionStatus.WEBSITE_ONLY) {
                accountState.websiteProfile?.avatarUrl
            } else {
                accountState.profile?.avatarUrl
            },
            accountStatus = when (accountState.sessionStatus) {
                AccountSessionStatus.WEBSITE_ONLY -> "官网已登录，手机云账号未接通"
                AccountSessionStatus.LOGGED_IN -> if (accountState.syncEnabled) "观看进度同步已开启" else "观看进度同步已关闭"
                AccountSessionStatus.NEEDS_VERIFICATION -> "已保存账号，等待重新验证"
                else -> "登录后查看收藏、历史与预约"
            },
            accountSignedIn = signedIn,
            onOpenAccountSection = model::openAccountSection,
        )
        else -> Unit
    }
}

@Composable
private fun BrandHeader() {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // Minimal red-fruit brand mark, shared with the launcher icon (res/drawable/ic_logo.xml, vector).
        Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(34.dp))
        Text("红果剧场", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

/** False while a page is animating out, so its back handlers and taps stand down. */
internal val LocalPageActive = compositionLocalOf { true }

/** The detail page last shown, so it can keep drawing its drama while it slides out. Not observable state. */
internal class LastDetailState {
    var id: String? = null
    var state: HongguoUiState? = null
}

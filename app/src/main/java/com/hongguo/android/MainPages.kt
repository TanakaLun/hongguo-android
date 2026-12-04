package com.hongguo.android

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.hongguo.account.AccountState
import com.hongguo.account.AccountViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.nav.core.NavKey

/**
 * Presentation routes. The ViewModel's [HongguoUiState] stays the source of truth for business
 * behavior; this hierarchy is projected from it so `miuix-nav` can own transitions, predictive
 * back, and per-entry lifecycle/saveable state.
 */
internal sealed interface AppRoute : NavKey {
    /** The four primary destinations live on a single [HorizontalPager] under this route. */
    data object Main : AppRoute

    /** A secondary destination (search, rank, account, …). */
    data class Tab(val tab: AppTab) : AppRoute

    /** The 软件设置 hub, kept on the stack so its subpages pop back onto it. */
    data object Settings : AppRoute

    /** A 设置 subpage (外观/播放/账号/存储/关于); its real parent stays below it on the stack. */
    data class SettingsChild(val tab: AppTab) : AppRoute

    /** A drama detail page, identified by its card id so a leaving entry keeps its data. */
    data class Detail(val cardId: String) : AppRoute
}

/** Settings subpages are pushed on top of their parent instead of replacing it. */
internal val SettingsSubPages = setOf(
    AppTab.THEME_STYLE, AppTab.PLAYBACK_SETTINGS, AppTab.ACCOUNT_SETTINGS,
    AppTab.STORAGE_SETTINGS, AppTab.ABOUT,
)

/** True only while the entry owning this scope is the active top route. */
@Composable
internal fun EntryActive(content: @Composable () -> Unit) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    CompositionLocalProvider(
        LocalPageActive provides (lifecycleState == Lifecycle.State.RESUMED),
        content = content,
    )
}

@Composable
internal fun MainPagerPage(
    state: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    accountState: AccountState,
    signedIn: Boolean,
    updateState: UpdateUiState,
    updateModel: UpdateViewModel,
    layout: AppThemeStyle,
    topInset: Dp,
    railClearance: Dp,
    floatingNav: Boolean,
    reportPreviewSurface: ((Boolean) -> Unit)?,
) {
    val pageStates = rememberSaveableStateHolder()
    val pagerState = rememberPagerState(initialPage = mainTabIndex(state.tab), pageCount = { MainTabs.size })
    // Secondary destinations are pushed on top of Main; they must not scroll the covered pager.
    LaunchedEffect(state.tab) {
        if (state.tab in MainTabs) {
            val index = mainTabIndex(state.tab)
            if (pagerState.currentPage != index) pagerState.scrollToPage(index)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { page ->
            // Ignore the initial emission while a secondary destination owns the screen, and never
            // fight a programmatic jump: only user page changes update the selected tab.
            if (model.state.value.tab !in MainTabs) return@collect
            val tab = MainTabs[page.coerceIn(MainTabs.indices)]
            if (model.state.value.tab != tab) model.selectTab(tab)
        }
    }
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
    ) { page ->
        val tab = MainTabs[page]
        pageStates.SaveableStateProvider("main_${tab.name}") {
            val immersiveHome = layout == AppThemeStyle.IMMERSIVE && tab == AppTab.HOME
            Column(
                Modifier.fillMaxSize().background(Canvas)
                    .padding(start = if (immersiveHome) 0.dp else railClearance,
                        top = if (immersiveHome) 0.dp else topInset),
            ) {
                MainTabContent(
                    tab = tab,
                    state = state,
                    model = model,
                    accountModel = accountModel,
                    accountState = accountState,
                    signedIn = signedIn,
                    updateState = updateState,
                    updateModel = updateModel,
                    layout = layout,
                    railClearance = railClearance,
                    reportPreviewSurface = if (floatingNav) reportPreviewSurface else null,
                )
            }
        }
    }
}

@Composable
internal fun SecondaryTabPage(
    tab: AppTab,
    state: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    accountState: AccountState,
    updateState: UpdateUiState,
    updateModel: UpdateViewModel,
    layout: AppThemeStyle,
    topInset: Dp,
    railClearance: Dp,
) {
    val tabState = if (state.tab == tab) state else state.copy(tab = tab)
    Column(
        Modifier.fillMaxSize().background(Canvas).padding(
            start = railClearance,
            top = if (tab == AppTab.ACCOUNT) 0.dp else topInset,
        ),
    ) {
        when (tab) {
            AppTab.HOME, AppTab.CATEGORY, AppTab.FAVORITES, AppTab.MINE -> Unit
            AppTab.RANK -> RankScreen(state, model)
            AppTab.SEARCH -> SearchScreen(
                state, model,
                trending = if (layout == AppThemeStyle.CARDS) state.home.items.take(10) else emptyList(),
            )
            AppTab.HISTORY -> when (layout) {
                AppThemeStyle.IMMERSIVE -> ImmersiveLibrary(tabState, model, accountModel)
                AppThemeStyle.CARDS -> CardsLibrary(tabState, model, accountModel)
                AppThemeStyle.WARM -> LibraryScreen(tabState, model, accountModel)
            }
            AppTab.ACCOUNT -> AccountScreen(
                accountModel, onBack = model::closeAccount,
                accountPageVisit = state.accountPageVisit,
                onOpenHistory = model::openPlayHistory,
                onOpenLibrary = model::openLibrary,
                onRemoveFavorite = model::removeFavorite,
                onAccountSettings = { model.selectTab(AppTab.ACCOUNT_SETTINGS) },
                latestHistory = state.history.firstOrNull(),
                historyCount = state.history.size,
            )
            AppTab.SETTINGS -> SystemSettingsScreen(
                tabState,
                accountState = accountState,
                onAppearance = { model.selectTab(AppTab.THEME_STYLE) },
                onPlayback = { model.selectTab(AppTab.PLAYBACK_SETTINGS) },
                onAccount = { model.selectTab(AppTab.ACCOUNT_SETTINGS) },
                onStorage = { model.selectTab(AppTab.STORAGE_SETTINGS) },
                onBack = model::closeSettings,
            )
            AppTab.THEME_STYLE -> ThemeStyleScreen(tabState, model, model::closeThemeStyle)
            AppTab.PLAYBACK_SETTINGS -> PlaybackSettingsScreen(tabState, model, model::closePlaybackSettings)
            AppTab.ACCOUNT_SETTINGS -> AccountSettingsScreen(
                accountModel,
                historyCount = state.history.size,
                favoriteCount = state.chaseFavorites.size,
                onOpenHistory = model::openPlayHistory,
                onOpenAccount = { model.selectTab(AppTab.ACCOUNT) },
                onBack = model::closeAccountSettings,
            )
            AppTab.STORAGE_SETTINGS -> StorageSettingsScreen(updateState, updateModel, model::closeStorageSettings)
            AppTab.ABOUT -> AboutSoftwareScreen(updateState, updateModel, model::closeAbout)
            AppTab.PLAY_HISTORY -> PlayHistoryScreen(tabState, model)
            AppTab.LOCAL_FAVORITES -> LocalFavoritesScreen(tabState, model)
        }
    }
}

@Composable
internal fun DetailPage(
    detailState: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    layout: AppThemeStyle,
    railClearance: Dp,
) {
    // A detail page's picture runs behind the transparent status bar.
    Box(Modifier.fillMaxSize().background(Canvas)) {
        Column(Modifier.fillMaxSize().padding(start = railClearance, top = 0.dp)) {
            when (layout) {
                AppThemeStyle.IMMERSIVE -> ImmersiveDetail(detailState, model, accountModel)
                AppThemeStyle.CARDS -> CardsDetail(detailState, model, accountModel)
                AppThemeStyle.WARM -> DetailScreen(detailState, model, accountModel)
            }
        }
    }
}

/** Reconciles the presentation stack with the routes projected from current state. */
internal fun MutableList<NavKey>.reconcileWith(target: List<AppRoute>) {
    var shared = 0
    while (shared < size && shared < target.size && this[shared] == target[shared]) shared++
    while (size > shared) removeAt(lastIndex)
    for (i in shared until target.size) add(target[i])
}

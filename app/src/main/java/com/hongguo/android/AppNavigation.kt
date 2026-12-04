package com.hongguo.android

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail as MiuixNavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem as MiuixNavigationRailItem
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Locale

@Composable
internal fun AppNavigation(
    selected: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    style: AppThemeStyle = AppThemeStyle.WARM,
    backdrop: GlassBackdrop? = null,
    vertical: Boolean = false,
    overVideo: Boolean = false,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    val tabs = navTabs(style)
    val active = normalizedTab(selected)
    val choose: (Int) -> Unit = { index ->
        keyboard?.hide()
        focus.clearFocus()
        onSelect(tabs[index].tab)
    }
    val glassItems = remember(tabs, active) {
        tabs.map { item ->
            GlassNavigationItem(
                icon = if (item.tab == active) item.selectedIcon else item.icon,
                label = item.label,
                contentDescription = item.label,
            )
        }
    }
    val glass = supportsLiquidGlass() && (backdrop != null || vertical && style == AppThemeStyle.IMMERSIVE && overVideo)

    if (vertical) {
        if (glass) {
            GlassNavigationRail(
                items = glassItems,
                selectedIndex = tabs.indexOfFirst { it.tab == active }.coerceAtLeast(0),
                onSelect = choose,
                backdrop = null,
                modifier = modifier,
                state = rememberGlassNavigationRailState(),
                defaultWindowInsetsPadding = true,
            )
        } else {
            MiuixNavigationRail(
                modifier = modifier,
                color = if (style == AppThemeStyle.CARDS) CardSurface else Canvas,
                defaultWindowInsetsPadding = true,
            ) {
                tabs.forEachIndexed { index, item ->
                    MiuixNavigationRailItem(
                        selected = item.tab == active,
                        onClick = { choose(index) },
                        icon = if (item.tab == active) item.selectedIcon else item.icon,
                        label = item.label,
                        modifier = Modifier.testTag("nav_rail_${item.tab.name.lowercase(Locale.ROOT)}"),
                    )
                }
            }
        }
    } else if (glass) {
        GlassNavigationBar(
            items = glassItems,
            selectedIndex = tabs.indexOfFirst { it.tab == active }.coerceAtLeast(0),
            onSelect = choose,
            backdrop = null,
            modifier = modifier,
            defaultWindowInsetsPadding = true,
        )
    } else {
        MiuixNavigationBar(
            modifier = modifier,
            color = if (style == AppThemeStyle.CARDS) CardSurface else Canvas,
            defaultWindowInsetsPadding = true,
        ) {
            tabs.forEachIndexed { index, item ->
                MiuixNavigationBarItem(
                    selected = item.tab == active,
                    onClick = { choose(index) },
                    icon = if (item.tab == active) item.selectedIcon else item.icon,
                    label = item.label,
                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase(Locale.ROOT)}"),
                )
            }
        }
    }
}

private fun normalizedTab(selected: AppTab): AppTab = when (selected) {
    AppTab.HISTORY -> AppTab.FAVORITES
    AppTab.ACCOUNT,
    AppTab.SETTINGS,
    AppTab.THEME_STYLE,
    AppTab.PLAYBACK_SETTINGS,
    AppTab.ACCOUNT_SETTINGS,
    AppTab.STORAGE_SETTINGS,
    AppTab.ABOUT,
    AppTab.PLAY_HISTORY,
    AppTab.LOCAL_FAVORITES,
    -> AppTab.MINE
    else -> selected
}

internal fun navTabs(style: AppThemeStyle): List<AppNavTab> = when (style) {
    AppThemeStyle.IMMERSIVE -> listOf(
        AppNavTab(AppTab.HOME, "首页", AppIcons.Home, AppIcons.HomeFilled),
        AppNavTab(AppTab.CATEGORY, "发现", AppIcons.Explore, AppIcons.ExploreFilled),
        AppNavTab(AppTab.FAVORITES, "片单", AppIcons.VideoLibrary, AppIcons.VideoLibraryFilled),
        AppNavTab(AppTab.MINE, "我的", AppIcons.Person, AppIcons.PersonFilled),
    )
    AppThemeStyle.CARDS -> listOf(
        AppNavTab(AppTab.HOME, "首页", AppIcons.Home, AppIcons.HomeFilled),
        AppNavTab(AppTab.CATEGORY, "发现", AppIcons.Explore, AppIcons.ExploreFilled),
        AppNavTab(AppTab.FAVORITES, "片单", AppIcons.VideoLibrary, AppIcons.VideoLibraryFilled),
        AppNavTab(AppTab.MINE, "我的", AppIcons.Person, AppIcons.PersonFilled),
    )
    AppThemeStyle.WARM -> listOf(
        AppNavTab(AppTab.HOME, "首页", AppIcons.Home, AppIcons.Home),
        AppNavTab(AppTab.CATEGORY, "发现", AppIcons.Explore, AppIcons.Explore),
        AppNavTab(AppTab.FAVORITES, "片单", AppIcons.VideoLibrary, AppIcons.VideoLibrary),
        AppNavTab(AppTab.MINE, "我的", AppIcons.Person, AppIcons.Person),
    )
}

internal data class AppNavTab(
    val tab: AppTab,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

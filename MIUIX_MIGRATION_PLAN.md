# Miuix UI Migration Plan

## Objective and acceptance criteria

- Replace every app-owned Compose Material 3 UI primitive with a Miuix component or a thin app adapter whose rendering is delegated to Miuix.
- Keep Android platform interop only where it is essential (Media3 `PlayerView`, WebView login, window/system-bar integration, and TV focus handling).
- Match `../miuix/example` for theme composition, Miuix component usage, `miuix-nav` route/back-stack behavior, and `HorizontalPager`-based tab pages.
- Preserve account, discovery, library, playback, preferences, update, immersive, and TV behavior while migrating incrementally.
- Require CI to run the debug Android build, JVM tests, and lint on each pull request.

## Current UI assessment

`MainActivity.kt` is a large UI composition root: it owns global theme selection, multiple ViewModels, responsive navigation placement, page transitions, insets, overlays, and a large `AppTab` dispatch. `HongguoViewModel` combines business state and tab routing. Phone UI is spread across several parallel screen families (`Warm`, `Immersive`, and `Cards`) and uses a hand-built navigation bar/rail. Screen files directly depend on Material 3 controls and colors; `RankScreen` uses Material tab rows but does not coordinate page content with a pager. Player and TV surfaces additionally contain platform/media-specific controls that must not be blindly converted.

This structure makes a single-shot replacement risky. Introduce Miuix behind the existing screen/business seams first, then replace routing and screen families without changing data/repository contracts.

## Target architecture

```text
MainActivity (Android window, lifecycle, ViewModels)
  └─ HongguoMiuixApp (MiuixTheme + Miuix Scaffold + snackbar/popup hosts)
       ├─ Main destinations: Miuix NavigationBar/Rail ↔ HorizontalPager
       │    ├─ Home / Discover / Library / Mine
       │    └─ Page state retained across tab switches
       └─ Detail/search/rank/account/settings/player routes: miuix-nav NavDisplay
            └─ Screen wiring → immutable screen state + event callbacks → Miuix UI

Business/data modules: HongguoViewModel, AccountViewModel, repositories,
playback, persistence, update installer — unchanged by visual migration.
```

Use a small `ui` package for Miuix theme tokens, reusable adapters for transitional signature differences, tab/navigation coordination, and route keys. Adapters may translate the existing screen call sites but must render Miuix `Text`, `Button`, `Surface`, `TextField`, `Switch`, `Slider`, `OverlayDialog`, `OverlayBottomSheet`, progress, tabs, and navigation components rather than reimplement their visuals.

## Phased execution

1. **Build and reference setup (this change):** include the sibling Miuix source build, align wrapper/plugin versions with `../miuix`, add a PR CI workflow, document the migration contract, replace the app theme foundation with `MiuixTheme` while retaining the existing palette, and establish Miuix component adapters.
2. **Application shell:** replace the root Material scaffold with Miuix `Scaffold`; migrate classic navigation to Miuix `NavigationBar`/`NavigationRail`; put the four primary destinations on a saved `HorizontalPager`; preserve system-bar and wide-window behavior.
3. **Navigation:** model detail and secondary screens as stable `NavKey` routes; render them through `miuix-nav` `NavDisplay`; preserve origin/back behavior and add route/back-stack tests.
4. **Screen families:** keep Warm/Immersive/Cards as presentation variants, but route all of them through one
   state-driven dispatch (`MainTabContent`, `SecondaryTabPage`, `DetailPage`) and shared Miuix primitives instead
   of duplicating navigation, settings, account, and player flows per style.
5. **Component migration:** migrate search/forms, settings/preferences, filters/tabs, dialogs/sheets, cards/lists, progress/snackbars, then player and TV chrome. Keep native/media rendering and input-specific focus code behind explicit platform seams.
6. **Quality gate and cleanup:** add Miuix UI tests for navigation, selection, dialogs, theme modes, and screen state; remove transitional Material adapters and Material 3 dependencies only after import/search checks show zero app-owned Compose Material 3 use; run CI and device smoke tests.

## Verification and constraints

- Every phase must compile with the repository Gradle wrapper and pass relevant unit/UI tests before moving on.
- `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` is the local/CI compile gate.
- Run `:app:connectedDebugAndroidTest` on an Android emulator for navigation, account, library, player and TV regressions when an emulator is available.
- No API credentials, account records, signing keys, or local machine properties are copied into CI.
- Keep the existing package, persisted preference keys, business repositories, and playback state semantics stable.

## Progress

- [x] Inspect current app UI, Miuix module/version, and `miuix/example` conventions.
- [x] Add source-based Miuix build integration, CI, and initial Miuix theme/component infrastructure.
- [x] Convert the app shell and primary tabs to the Miuix example structure (`MiuixTheme`, Miuix `Scaffold`,
      Miuix `NavigationBar`/`NavigationRail`, `HorizontalPager` for HOME/CATEGORY/FAVORITES/MINE).
- [x] Model secondary screens as `miuix-nav` routes (`AppRoute.Main`/`Tab`/`Detail`) and render them through
      `NavDisplay`; the ViewModel stays the source of truth and the route stack is reconciled from state.
- [x] Make the screen families state-driven: one dispatch (`MainTabContent`/`SecondaryTabPage`) selects the
      Warm/Immersive/Cards presentation, so business flows are shared while each style keeps its own layout.
- [x] Settings family is fully on Miuix preference/list components, laid out like `example/`:
      `SmallTitle` section headers, one `Card` per group, `SwitchPreference` for toggles, `ArrowPreference`
      for navigation/action rows, `BasicComponent` for read-only rows, `RadioButtonPreference` for the
      three-state appearance mode and `OverlayDropdownPreference` for quality/speed/nav-bar/display-mode options.
      Every existing `testTag` was kept.
- [x] Fix the dropdown crash: `ListPopupLayout` installs a `NavigationBackHandler`, and `MiuixPopupHost` /
      Compose `Dialog` windows resolve `LocalNavigationEventDispatcherOwner` from a `ViewTreeHostDefaultKey`
      tag. `androidx.activity 1.10.1` does not implement `NavigationEventDispatcherOwner`, so the tag was
      never installed and every popup threw `No NavigationEventDispatcher was provided`. Bumping
      `activity-compose` to `1.13.0` gives both `ComponentActivity` and `ComponentDialog` a dispatcher owner
      (which also enables `miuix-nav` entry-scoped predictive back).
- [x] Player transport and TV focus chrome intentionally stay custom: they are video-surface/focus-specific
      widgets with no Miuix equivalent. They still render through the shared Miuix design layer for colors and
      typography.
- [x] Rename the transitional adapter to `ui/components/HongguoComponents.kt`; it is now the app's permanent
      Miuix design layer (every primitive delegates to Miuix), not a Material compatibility shim.
- [x] Remove Material 3 and Material icons from production dependencies; no `androidx.compose.material3`
      import remains in `app/src/main/java`.
- [x] Synced to Miuix `d15a2e27` (88 upstream commits): AGP `9.5.3`, Kotlin `2.5.0`, Compose MP `1.13.0`,
      Gradle `9.9.3`. `miuix-icons`/`miuix-glass-icons` were replaced upstream by `miuix-icons-symbol`; the app
      does not import either directly, so only the pins changed.
- [x] Settings typography follows the Miuix type ramp: preference row titles use `headline1` (17sp) instead of
      a 24sp bold override, section headers use `subtitle` (14sp bold), and page headers use the real
      `TopAppBar` collapsed band (`title3`, 20sp Medium) instead of a hand-rolled 22sp headline.
- [x] 外观设置 mirrors `example/ThemeSettingsPage`: the three style previews sit directly on the page with a
      3dp selected ring and a `body2` label, followed by grouped `Card` sections.
- [x] Settings subpages are real stack children (`AppRoute.Settings` + `AppRoute.SettingsChild`) pushed on top
      of their origin page, so predictive back pops onto that page instead of swapping routes underneath.
- [x] The floating liquid-glass navigation bar is inset 16dp from the sides and capped at 460dp, so it no
      longer touches the screen edges on phones.
- [x] CI gate is green: `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` on GitHub Actions.
- [x] Merged upstream `OOIUa/hongguo-android` v0.8.7 (13 commits): split-episode playback API, landscape player
      gestures (volume/brightness/seek, hold-to-speed), danmaku emoji, unified device+account favorites
      (`chaseFavorites`), clock/battery in the landscape chrome, and release version `0.8.7` (53).
- [x] The upstream gesture settings were rebuilt as Miuix `RadioButtonPreference` groups (one `Card` per
      side) instead of the custom segmented chips; the `settings_gesture_*_<key>` tags are unchanged.
- [ ] Device acceptance (user): navigation gestures/back, pager state, liquid glass fallback below Android 13.

## CI notes

- GitHub Actions checks the app out at `app/` and `compose-miuix-ui/miuix` at `miuix/`, so
  `includeBuild("../miuix")` resolves in the workspace.
- The app pins AGP `9.5.3` and Kotlin `2.5.0` to match the pinned Miuix commit `d15a2e27`; mixing AGP or
  Kotlin versions in one composite build is rejected by Gradle. Bump both together.
- `miuix-blur` declares `minSdk 33`; the manifest overrides it with `tools:overrideLibrary` and liquid-glass
  surfaces are only composed when `supportsLiquidGlass()` is true, falling back to the classic bar on older devices.
- Material 3 is no longer a production dependency; only instrumentation tests still reference it until they are
  moved to the Miuix test surface.
- The three theme styles remain separate layouts by design; only their state, navigation, and component
  layer are shared.

## Device acceptance checklist

- [ ] Four primary tabs: swipe the pager, tap the navigation bar/rail, and confirm both stay in sync.
- [ ] Detail: open from home, discovery, search results, and rank; back button and predictive-back swipe both
      return to the page the user came from.
- [ ] Secondary routes: search, rank, account, settings, appearance, playback, account settings, storage,
      about, play history, local favorites; each back gesture lands on its origin.
- [ ] Player overlays a detail page, and back closes the player before the detail page.
- [ ] Liquid glass appears on Android 13+; Android 12 and below fall back to the classic navigation bar.
- [ ] Warm / Immersive / Cards layouts render correctly in light and dark mode, including rotation.
- [ ] Settings switches, quality/speed dropdowns, and theme choices persist across restart.


# Jetpack Navigation 3 & Adaptive UI — Code-Level Implementation Guide

> Companion to [ARCHITECTURE.md](ARCHITECTURE.md) (which contains the high-level architecture diagram, decision matrix, and all 16 form-factor screenshots).
> This guide walks **code-block by code-block** through every key implementation decision in **Navigation3Example**, explaining **what Google / Android / Material 3 recommendation led to each piece of code** and linking directly to the official documentation.

---

## Table of Contents
1. [Why Jetpack Navigation 3 Over Navigation 2?](#1-why-jetpack-navigation-3-over-navigation-2)
2. [Gradle Dependencies & Serialization Setup](#2-gradle-dependencies--serialization-setup)
3. [Bit 1 — `@Serializable NavKey` Destinations (`AppRoutes.kt`)](#3-bit-1--serializable-navkey-destinations-approuteskt)
4. [Bit 2 — Multi-Backstack State, `NavEntryDecorator`s & "Exit Through Home" (`NavigationState.kt`)](#4-bit-2--multi-backstack-state-naventrydecorators--exit-through-home-navigationstatekt)
5. [Bit 3 — Stateless `Navigator`, Multi-Pane Sibling Replacement & Reselection (`Navigator.kt`)](#5-bit-3--stateless-navigator-multi-pane-sibling-replacement--reselection-navigatorkt)
6. [Bit 4 — 5-Tier `WindowSizeClass` V2 & M3 Expressive Navigation Engine (`AdaptiveDiagnosticSnapshot.kt`)](#6-bit-4--5-tier-windowsizeclass-v2--m3-expressive-navigation-engine-adaptivediagnosticsnapshotkt)
7. [Bit 5 — `NavigationSuiteScaffold` Nuances & Programmatic Hiding (`AdaptiveAppScaffold.kt`)](#7-bit-5--navigationsuitescaffold-nuances--programmatic-hiding-adaptiveappscaffoldkt)
8. [Bit 6 — Chained `SceneStrategy` Pipeline & Co-Planar Back-Button Suppression](#8-bit-6--chained-scenestrategy-pipeline--co-planar-back-button-suppression)
9. [Bit 7 — Pixel-Accurate Foldable Hinge Geometry via `windowToLocal` (`FoldablePostureLayouts.kt`)](#9-bit-7--pixel-accurate-foldable-hinge-geometry-via-windowtolocal-foldableposturelayoutskt)
10. [Bit 8 — Android 17 (API 37) Resizability, Anti-Stretch `640dp`, Edge-to-Edge, IME & Keyboard Shortcuts](#10-bit-8--android-17-api-37-resizability-anti-stretch-640dp-edge-to-edge-ime--keyboard-shortcuts)
11. [Complete Directory of Official Google & Material Design 3 References](#11-complete-directory-of-official-google--material-design-3-references)

---

## 1. Why Jetpack Navigation 3 Over Navigation 2?

In **Jetpack Navigation 2** (`NavHost` + `NavController`), the navigation library owned a private, imperative back stack designed around **one fullscreen destination at a time**. When foldables, tablets, and desktop windowing arrived, developers had to bolt standalone `NavigableListDetailPaneScaffold` instances *inside* a single `NavHost` destination—creating **two competing back stacks** (one inside the scaffold, one inside `NavController`) that fought over Predictive Back and lost state when resizing between 1-pane and 2-pane modes.

**Jetpack Navigation 3** was built from scratch for Compose and Adaptive UI around four principles:
1. **You Own the Back Stack:** Your back stack is just a Compose `SnapshotStateList<NavKey>` (`NavBackStack<NavKey>`). Navigating forward is `stack.add(key)`; popping is `stack.removeLastOrNull()`.
2. **Adaptive `Scene`s Are First-Class:** `NavDisplay` delegates layout to a prioritized list of `SceneStrategy` instances (`DialogSceneStrategy`, `ListDetailSceneStrategy`, `SupportingPaneSceneStrategy`, `SinglePaneSceneStrategy`) that can render **1, 2, or 3 `NavEntry` items from the exact same back stack simultaneously**!
3. **Composable `NavEntryDecorator` Scoping:** Saved UI state (`SaveableStateHolder`) and `ViewModelStore` lifecycles attach cleanly to individual `NavEntry` instances.
4. **No Black-Box DSL Flags:** Complex multi-tab or list-detail replacement logic is ordinary, testable Kotlin collection code instead of opaque `popUpTo(...) { saveState = true } + restoreState = true` combinations.

- **Official Docs:**
  - [Jetpack Navigation 3 Overview](https://developer.android.com/guide/navigation/navigation-3)
  - [Migrate from Navigation 2 to Navigation 3](https://developer.android.com/guide/navigation/navigation-3/migration-guide)

---

## 2. Gradle Dependencies & Serialization Setup

**Files:** [`gradle/libs.versions.toml`](gradle/libs.versions.toml) & [`app/build.gradle.kts`](app/build.gradle.kts)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // REQUIRED for @Serializable NavKey persistence via rememberNavBackStack & NavKeySerializer
    alias(libs.plugins.kotlin.serialization)
}
```

| Artifact | Version | Why Google Recommends It |
| :--- | :--- | :--- |
| `androidx.navigation3:navigation3-runtime` | `1.2.2` | Core `NavKey`, `NavEntry`, `rememberNavBackStack`, `NavKeySerializer`, `rememberDecoratedNavEntries`, `rememberSaveableStateHolderNavEntryDecorator`. |
| `androidx.navigation3:navigation3-ui` | `1.2.2` | `NavDisplay`, `Scene`, `SceneStrategy`, `DialogSceneStrategy`, Predictive Back transitions. |
| `androidx.lifecycle:lifecycle-viewmodel-navigation3` | `2.11.1` | `rememberViewModelStoreNavEntryDecorator()` so `viewModel()` inside any destination clears when that `NavEntry` is popped rather than leaking to the Activity. |
| `androidx.compose.material3.adaptive:adaptive-navigation3` | `1.3.0` | Bridges Material 3 Adaptive layouts into Navigation 3 via `ListDetailSceneStrategy` and `SupportingPaneSceneStrategy`. |
| `androidx.compose.material3:material3` + `material3-adaptive-navigation-suite` | `1.5.0` | **Material 3 Expressive** components: `NavigationSuiteScaffold`, `ShortNavigationBarCompact`, `ShortNavigationBarMedium`, `WideNavigationRailCollapsed`, `WideNavigationRailExpanded`, and `NavigationSuiteScaffoldState`. |
| `androidx.window:window` + `window-core` | `1.5.1` | `FoldingFeature` hardware posture stream and 5-tier `WindowSizeClass` V2 (`BREAKPOINTS_V2` adding `1200dp` Large & `1600dp` Extra-Large). |

---

## 3. Bit 1 — `@Serializable NavKey` Destinations (`AppRoutes.kt`)

**File:** [`app/src/main/java/com/jaydevtrivedi/navigation3example/navigation/AppRoutes.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/navigation/AppRoutes.kt)

```kotlin
@Serializable
data object InboxListRoute : NavKey

@Serializable
data class InboxDetailRoute(val messageId: String) : NavKey

@Serializable
data class SenderProfileExtraRoute(val senderName: String, val role: String) : NavKey

@Serializable
data object ArchitectureSummaryDialogRoute : NavKey
```

### Why We Implemented It This Way
1. **Why implement `NavKey` + `@Serializable`?**
   `rememberNavBackStack(...)` serializes every route into Android's `SavedStateRegistry` `Bundle` using `kotlinx.serialization`. When the user rotates from Portrait to Landscape, folds/unfolds a device, resizes a freeform desktop window, or returns after background OS process death, the entire back stack is reconstructed automatically.
2. **Why pass compact IDs (`messageId: String`) instead of full `InboxBriefingItem` objects?**
   Android's Binder/SavedState `Bundle` has strict size budgets (~500 KB–1 MB shared across the entire process). Google's state-saving guidance explicitly recommends storing **minimal, stable identifiers** in navigation keys and resolving full UI models from your repository/state layer.
3. **Why is `ArchitectureSummaryDialogRoute` a `NavKey` instead of `var showDialog by remember { mutableStateOf(false) }`?**
   Representing modal dialogs as `@Serializable NavKey` destinations via `DialogSceneStrategy.dialog()` means:
   - System Predictive Back automatically dismisses the dialog cleanly,
   - Rotating or unfolding the device keeps the dialog open on top of the newly reflowed multi-pane layout, and
   - Deep links or shortcuts (like our FAB) can open it from anywhere via `navigator.navigate(ArchitectureSummaryDialogRoute)`.

- **Official Docs:**
  - [Save and manage navigation state in Navigation 3](https://developer.android.com/guide/navigation/navigation-3/save-state)
  - [Navigation 3 Dialog Recipe](https://developer.android.com/guide/navigation/navigation-3/recipes/dialog)

---

## 4. Bit 2 — Multi-Backstack State, `NavEntryDecorator`s & "Exit Through Home" (`NavigationState.kt`)

**File:** [`app/src/main/java/com/jaydevtrivedi/navigation3example/navigation/NavigationState.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/navigation/NavigationState.kt)

```kotlin
@Composable
fun rememberNavigationState(
    startRoute: NavKey = InboxListRoute,
    topLevelRoutes: List<NavKey> = TopLevelDestination.entries.map { it.rootKey },
    initialBackStackOverrides: Map<NavKey, List<NavKey>> = emptyMap(),
): NavigationState {
    // 1. Persist polymorphic active tab key using Navigation 3's NavKeySerializer
    val topLevelRouteState = rememberSerializable(
        startRoute,
        stateSerializer = NavKeySerializer(),
    ) {
        mutableStateOf(startRoute)
    }

    // 2. Create 4 independent SavedState-backed NavBackStacks (one per top-level tab)
    val backStacks = topLevelRoutes.associateWith { rootKey ->
        val initialStack = initialBackStackOverrides[rootKey] ?: listOf(rootKey)
        rememberNavBackStack(*initialStack.toTypedArray())
    }
    ...
}
```

And inside `NavigationState.toDecoratedEntries(...)`:

```kotlin
@Composable
fun toDecoratedEntries(
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): List<NavEntry<NavKey>> {
    val decoratedPerTab = backStacks.mapValues { (_, stack) ->
        val decorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator<NavKey>(),
        )
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = decorators,
            entryProvider = entryProvider,
        )
    }

    val activeRoots = if (topLevelRoute == startRoute) {
        listOf(startRoute)
    } else {
        listOf(startRoute, topLevelRoute)
    }

    return activeRoots.flatMap { decoratedPerTab[it].orEmpty() }
}
```

### Why Every Line Here Is Critical
1. **Why `rememberSerializable(..., stateSerializer = NavKeySerializer())`?**
   `topLevelRoute` has static type `NavKey` (an interface), not a concrete class. Standard `rememberSaveable` throws an `IllegalArgumentException` on non-`Parcelable` interfaces unless a custom serializer is supplied. `NavKeySerializer()` is Navigation 3's built-in polymorphic `KSerializer<NavKey>` for Android `SavedState`.
2. **Why keep `decoratedPerTab = backStacks.mapValues { ... }` in composition for *all* 4 tabs even when only 1 tab is visible?**
   If you only called `rememberDecoratedNavEntries` for the *currently selected* tab, switching from `Explore` to `Inbox` would dispose `Explore`'s `SaveableStateHolder` and `ViewModelStore`! Keeping all 4 decorators alive in the `mapValues` loop preserves every background tab's sub-routes, scroll position, and `ViewModel` instances until explicitly popped.
3. **Why attach BOTH `rememberSaveableStateHolderNavEntryDecorator` AND `rememberViewModelStoreNavEntryDecorator`?**
   - `SaveableStateHolderNavEntryDecorator` scopes Compose `rememberSaveable` (like `rememberLazyListState()`, text field drafts, and bookmark toggles) to each `NavEntry`.
   - `ViewModelStoreNavEntryDecorator` scopes `androidx.lifecycle.ViewModel` instances (`hiltViewModel()` / `viewModel()`) to each `NavEntry` so popping `InboxDetailRoute("123")` immediately calls `ViewModel.onCleared()`.
4. **Why concatenate `listOf(startRoute, topLevelRoute)` when `topLevelRoute != startRoute`?**
   Android & Material Design specify **"Exit Through Home"**: if the user launches the app (landing on `Inbox`), taps `Studio`, and swipes System Back from `Studio`'s root screen, the app should **return to `Inbox`**, not abruptly close to the launcher! By feeding `[Inbox entries] + [Studio entries]` to `NavDisplay`, Android's **Predictive Back** gesture even knows the underlying `Inbox` scene is one swipe beneath `Studio`!

- **Official Docs:**
  - [Navigation 3 Multiple Back Stacks Recipe](https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks)
  - [Navigation 3 Common UI Recipe](https://developer.android.com/guide/navigation/navigation-3/recipes/common-ui)

---

## 5. Bit 3 — Stateless `Navigator`, Multi-Pane Sibling Replacement & Reselection (`Navigator.kt`)

**File:** [`app/src/main/java/com/jaydevtrivedi/navigation3example/navigation/Navigator.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/navigation/Navigator.kt)

```kotlin
fun navigateToInboxDetail(detail: InboxDetailRoute) {
    val stack = state.backStacks[InboxListRoute] ?: return
    state.topLevelRoute = InboxListRoute
    stack.removeAll { it is InboxDetailRoute || it is SenderProfileExtraRoute }
    stack.add(detail)
}
```

### Why We Didn't Just Call `stack.add(detail)` for List-Detail Selection
Imagine a user on a `1280×800dp` tablet where the Inbox List (left pane) and Detail thread (right pane) are side-by-side. They click Thread 1, Thread 2, Thread 3, Thread 4.
- **Anti-pattern (`stack.add`):** The stack becomes `[List, Detail(1), Detail(2), Detail(3), Detail(4)]`. Pressing Back forces the user to step backward through Threads 3, 2, and 1!
- **Recommended Pattern (`removeAll` sibling details + `add`):** The stack stays `[List, Detail(4)]`! Switching threads in 2-pane mode feels instantaneous, any open `SenderProfileExtraRoute` from the previous thread is cleaned up, and pressing Back exits cleanly in **one step**.

And for **Top-Level Tab Reselection** (`onReselectTopLevel`):
```kotlin
fun onReselectTopLevel(rootRoute: NavKey) {
    val stack = state.backStacks[rootRoute] ?: return
    if (stack.size > 1) {
        while (stack.size > 1) stack.removeLastOrNull()
    } else {
        _reselectEvents.tryEmit(rootRoute)
    }
}
```
Tapping an already-selected icon in `ShortNavigationBar` or `WideNavigationRail` first pops nested sub-screens back to the tab's root; if already at the root, it emits on `reselectEvents` so `InboxListPaneScreen` and `ExploreAdaptiveGridScreen` smoothly `animateScrollToItem(0)`!

- **Official Docs:**
  - [Material List-Detail Recipe in Navigation 3](https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail)
  - [Material Design 3 Navigation Bar Behavior](https://m3.material.io/components/navigation-bar/guidelines)

---

## 6. Bit 4 — 5-Tier `WindowSizeClass` V2 & M3 Expressive Navigation Engine (`AdaptiveDiagnosticSnapshot.kt`)

**File:** [`app/src/main/java/com/jaydevtrivedi/navigation3example/adaptive/AdaptiveDiagnosticSnapshot.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/adaptive/AdaptiveDiagnosticSnapshot.kt)

```kotlin
val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
val containerSizePx = LocalWindowInfo.current.containerSize
```

### Key Google Recommendations Here
1. **Why `currentWindowAdaptiveInfoV2()` Instead of v1 `currentWindowAdaptiveInfo()`?**
   Legacy `WindowSizeClass` v1 stopped at `EXPANDED (>= 840dp)`, treating an `850dp` unfolded phone identically to a `1640dp` desktop monitor! `currentWindowAdaptiveInfoV2()` activates Jetpack WindowManager `1.5+` **`BREAKPOINTS_V2`**, giving 5 width tiers:
   - `COMPACT`: `< 600dp` (Phone Portrait / Fold Cover)
   - `MEDIUM`: `600–839dp` (Inner Foldable Portrait / Small Tablet)
   - `EXPANDED`: `840–1199dp` (Wide Phone Landscape / Inner Foldable Landscape / Tablet)
   - `LARGE`: `1200–1599dp` (Trifold / 13" Tablet Landscape)
   - `EXTRA_LARGE`: `>= 1600dp` (Chromebook / Desktop Windowing / External Display)
2. **Why `LocalWindowInfo.current.containerSize` Instead of `LocalConfiguration.current.screenWidthDp`?**
   Google deprecated relying on `Configuration` screen dimensions for layout math because in multi-window split-screen, freeform desktop window dragging, and letterboxed containers, `LocalWindowInfo.current.containerSize` tracks the live Compose window container in real time without assuming fullscreen ownership.
3. **Why Our 5-Priority `NavigationSuiteType` Ladder Beats Default `NavigationSuiteScaffoldDefaults`:**

```kotlin
NavSuiteOverride.AUTO_GOOGLE -> when {
    // 1. Foldable Tabletop -> Horizontal bottom ShortNavigationBar on flat lower half
    postureKind == FoldPostureKind.TABLETOP ->
        NavigationSuiteType.ShortNavigationBarMedium

    // 2. Phone Landscape (height < 480dp) -> Side collapsed rail reclaims ~20% vertical height!
    heightTier == HeightSizeTier.COMPACT ->
        NavigationSuiteType.WideNavigationRailCollapsed

    // 3. Phone Portrait (width < 600dp) -> Thumb-friendly vertical ShortNavigationBar
    widthTier == WidthSizeTier.COMPACT ->
        NavigationSuiteType.ShortNavigationBarCompact

    // 4. Large / XL (>= 1200dp) OR user clicked rail menu button -> Expanded WideNavigationRail!
    widthTier == WidthSizeTier.LARGE ||
        widthTier == WidthSizeTier.EXTRA_LARGE ||
        isRailManuallyExpanded ->
        NavigationSuiteType.WideNavigationRailExpanded

    // 5. Medium & Expanded (600–1199dp) -> Collapsed WideNavigationRail on leading edge
    else -> NavigationSuiteType.WideNavigationRailCollapsed
}
```
Notice **two crucial upgrades** over legacy Material 3 setups:
- **Tabletop Awareness:** When a foldable rests half-opened horizontally on a desk (`Tabletop`), a side rail would span across the physical horizontal hinge crease! Priority #1 switches to `ShortNavigationBarMedium` (horizontal inline items) anchored safely on the flat desk half.
- **Unified `WideNavigationRail` Replaces `PermanentNavigationDrawer`:** In **Material 3 Expressive (`1.5.0`)**, Google unified side rails and permanent drawers into `WideNavigationRailCollapsed` <-> `WideNavigationRailExpanded` so expanding at `>= 1200dp` (or via the menu toggle button) morphs in place instead of swapping out widget trees!

- **Official Docs:**
  - [Use window size classes (`BREAKPOINTS_V2`)](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes)
  - [Build adaptive navigation (`NavigationSuiteScaffold`, `ShortNavigationBar`, `WideNavigationRail`)](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation)
  - [Material Design 3 Navigation Rail (Collapsed & Expanded)](https://m3.material.io/components/navigation-rail/overview)

---

## 7. Bit 5 — `NavigationSuiteScaffold` Nuances & Programmatic Hiding (`AdaptiveAppScaffold.kt`)

**File:** [`app/src/main/java/com/jaydevtrivedi/navigation3example/ui/AdaptiveAppScaffold.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/AdaptiveAppScaffold.kt)

### Nuance A: Syncing `NavigationSuiteItem(navigationSuiteType = ...)`
```kotlin
NavigationSuiteItem(
    navigationSuiteType = snapshot.resolvedSuiteType, // <-- DO NOT OMIT!
    selected = isSelected,
    onClick = { navigator.navigate(destination.rootKey) },
    ...
)
```
In `material3-adaptive-navigation-suite:1.5.0`, the composable `NavigationSuiteItem` overload has its own default parameter `navigationSuiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfo())`. If you customize `NavigationSuiteScaffold(navigationSuiteType = customType)` (for Tabletop or Inspector Overrides) **without** also passing `customType` into `NavigationSuiteItem`, the container and item layout styles will desynchronize! Passing `snapshot.resolvedSuiteType` to both keeps them 100% synchronized.

### Nuance B: Conditional Immersive Hiding via `NavigationSuiteScaffoldState`
```kotlin
val isNavHiddenImmersive =
    isImmersiveRequested && widthTier == WidthSizeTier.COMPACT && recommendedMaxPanes == 1

val navScaffoldVisibilityState = rememberNavigationSuiteScaffoldState(
    initialValue = if (snapshot.isNavHiddenImmersive) {
        NavigationSuiteScaffoldValue.Hidden
    } else {
        NavigationSuiteScaffoldValue.Visible
    },
)
LaunchedEffect(snapshot.isNavHiddenImmersive) {
    if (snapshot.isNavHiddenImmersive) navScaffoldVisibilityState.hide()
    else navScaffoldVisibilityState.show()
}
```
Per Google's adaptive media guidance:
1. Hiding primary navigation for fullscreen playback only makes sense on **compact 1-pane viewports**. If the user unfolds their phone or resizes a window to `>= 600dp`, `LaunchedEffect(snapshot.supportsSideBySidePanes)` automatically exits compact immersive mode and restores the side rail.
2. Supplying `initialValue` synchronously prevents a 1-frame visible flash on static Compose Previews and configuration recreation, while `hide()` / `show()` animates live toggles smoothly.

### Nuance C: Never Wrap `NavigationSuiteScaffold` in `Modifier.safeDrawingPadding()`
`NavigationSuiteScaffold` internally consumes system bar insets so `ShortNavigationBar` extends behind the translucent gesture bar and `WideNavigationRail` extends top-to-bottom behind the status bar. Wrapping it in `safeDrawingPadding()` creates ugly opaque letterbox gutters around your navigation chrome!

- **Official Docs:**
  - [Build adaptive navigation — Hide navigation](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation)

---

## 8. Bit 6 — Chained `SceneStrategy` Pipeline & Co-Planar Back-Button Suppression

**Files:** [`AdaptiveAppScaffold.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/AdaptiveAppScaffold.kt) & [`InboxScreens.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/screens/inbox/InboxScreens.kt)

```kotlin
val dialogStrategy = remember { DialogSceneStrategy<NavKey>() }
val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(
    backNavigationBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange,
    directive = directive,
)
val supportingPaneStrategy = rememberSupportingPaneSceneStrategy<NavKey>(
    backNavigationBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange,
    directive = directive,
)

NavDisplay(
    entries = navigationState.toDecoratedEntries(entryProvider),
    sceneStrategies = listOf(
        dialogStrategy,
        listDetailStrategy,
        supportingPaneStrategy,
    ),
    onBack = { navigator.goBack() },
)
```

### How Scene Evaluation Works
1. **Priority Chain:** For each frame, `NavDisplay` asks each `SceneStrategy` in `sceneStrategies` if it can render the top entries of `entries`:
   - If the top entry has `DialogSceneStrategy.dialog()` metadata (`ArchitectureSummaryDialogRoute`), `dialogStrategy` renders it as a modal dialog *over* the scene calculated for the entries underneath!
   - Otherwise, if entries carry `ListDetailSceneStrategy.listPane(...)` / `detailPane()` / `extraPane()`, `listDetailStrategy` checks `directive.maxHorizontalPartitions`:
     - `1 partition (< 840dp flat)`: Renders the topmost entry fullscreen (`SinglePane` behavior).
     - `2 partitions (840–1199dp)`: Renders **List + Detail** side-by-side (or **List + `detailPlaceholder`** when only `[InboxListRoute]` is on the stack!).
     - `3 partitions (>= 1200dp V2)`: Can render **List + Detail + Author Extra Pane** simultaneously!
   - Otherwise, if entries carry `SupportingPaneSceneStrategy.mainPane()` / `supportingPane()`, `supportingPaneStrategy` renders the 70/30 Studio + Chapters split on wide screens.
   - Otherwise, `NavDisplay` falls back automatically to `SinglePaneSceneStrategy`.
2. **Why `BackNavigationBehavior.PopUntilCurrentDestinationChange`?**
    ensures back navigation always produces a visible destination state transition across multi-pane partitions.
3. **Distinct `sceneKey`s When Combining `ListDetailSceneStrategy` + `SupportingPaneSceneStrategy` (`adaptive-navigation3:1.3.0`):**
   Internally, both `ListDetailSceneStrategy` and `SupportingPaneSceneStrategy` return instances of the same `ThreePaneScaffoldScene` class and default `sceneKey: Any = Unit`. Because `NavDisplay` keys its `AnimatedContent` slots by `(scene::class, scene.key)`, leaving both at `Unit` causes `AnimatedContent` to reuse the same `MutableThreePaneScaffoldState` (`SeekableTransitionState`) across `ListDetailPaneScaffold` and `SupportingPaneScaffold`, throwing `IllegalStateException: An instance of SeekableTransitionState has been used in different Transitions` when switching tabs on `>= 840dp` tablets! Passing explicit `sceneKey = "InboxListDetailScene"` and `sceneKey = "StudioSupportingPaneScene"` isolates each scaffold's `ThreePaneScaffoldScene` transition state cleanly.
4. **Co-Planar Back Arrow Suppression in `InboxDetailPaneScreen`:**
```kotlin
navigationIcon = {
    if (!snapshot.supportsSideBySidePanes) {
        AdaptivePlainTooltip(tooltipText = "Navigate back to Inbox list") {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Inbox list")
            }
        }
    }
}
```
Google's canonical **List-Detail** guideline states: **never show an in-app Back arrow inside the Detail pane's `TopAppBar` when the List pane is simultaneously visible right beside it**—only show it when the Detail pane occupies a fullscreen 1-pane viewport!

- **Official Docs:**
  - [Create custom layouts using Scenes in Navigation 3](https://developer.android.com/guide/navigation/navigation-3/scenes)
  - [Material List-Detail Recipe](https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail)
  - [Material 3 Canonical List-Detail Layout](https://m3.material.io/foundations/layout/canonical-layouts/list-detail)

---

## 9. Bit 7 — Pixel-Accurate Foldable Hinge Geometry via `windowToLocal` (`FoldablePostureLayouts.kt`)

**File:** [`app/src/main/java/com/jaydevtrivedi/navigation3example/ui/components/FoldablePostureLayouts.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/components/FoldablePostureLayouts.kt)

```kotlin
BoxWithConstraints(
    modifier = modifier
        .fillMaxSize()
        .onGloballyPositioned { coordinates ->
            if (hingeBoundsInWindowPx != null) {
                localHingeTopPx = coordinates.windowToLocal(
                    Offset(0f, hingeBoundsInWindowPx.top),
                ).y
                localHingeBottomPx = coordinates.windowToLocal(
                    Offset(0f, hingeBoundsInWindowPx.bottom),
                ).y
            }
        },
)
```

### Why Naive `Modifier.weight(0.5f)` Splits Fail on Real Foldables
`FoldingFeature.bounds` is reported in **Activity Window pixels** from `(0, 0)` at the top-left corner of the display. Inside our app:
- Above `TabletopSplitContainer`, we have the status bar, `AdaptiveTelemetryBanner`, and Studio's `TopAppBar` (~160–220dp of top chrome), plus `ShortNavigationBarMedium` at the bottom (~64dp).
- Left of `BookPostureDualPageContainer`, we have `WideNavigationRailCollapsed` (~80–96dp).

If we divided the remaining content container `50% / 50%`, the visual split would miss the physical hinge by ~80dp, placing buttons or text directly over the physical fold! Using `coordinates.windowToLocal(...)` translates the window-space hinge rectangle into the exact local pixel space of our container.

- **Official Docs:**
  - [Make your app fold aware](https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/make-your-app-fold-aware)
  - [Learn about foldables & postures](https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/learn-about-foldables)

---

## 10. Bit 8 — Android 17 (API 37) Resizability, Anti-Stretch `640dp`, Edge-to-Edge, IME & Keyboard Shortcuts

| Best Practice | Where Implemented | Code Pattern & Google Rationale |
| :--- | :--- | :--- |
| **Zero Manifest Orientation / Resize Locks** | [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) | Omits `android:screenOrientation`, `resizableActivity="false"`, and `android:configChanges`. Mandatory on Android 16/17 (`sw >= 600dp` ignores locks). |
| **Bounded Single-Pane Anti-Stretch (`<= 640dp`)** | [`LabScreens.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/screens/lab/LabScreens.kt) | `Box(Alignment.TopCenter) { Column(Modifier.widthIn(max = 640.dp)) }` prevents switches and text inputs from stretching awkwardly across `1280dp–1640dp` displays (Play Large-Screen Quality Tier 1/2). |
| **Density-Responsive Multi-Column Feeds** | [`ExploreScreens.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/screens/explore/ExploreScreens.kt) | `LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 185.dp))` scales automatically from 2 columns (phone) -> 3–4 (foldable) -> 6+ (tablet/desktop). |
| **Scroll-Hiding `TopAppBar`** | [`ExploreScreens.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/screens/explore/ExploreScreens.kt) | `TopAppBarDefaults.enterAlwaysScrollBehavior()` + `Modifier.nestedScroll(...)` reclaims vertical height during downward scroll—vital in `< 480dp` phone landscape. |
| **Zero Double Insets on Nested Scaffolds & IME** | [`InboxScreens.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/screens/inbox/InboxScreens.kt), [`ExploreScreens.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/screens/explore/ExploreScreens.kt) | Inner pane `TopAppBar`s pass `windowInsets = WindowInsets(0, 0, 0, 0)` (top status bar already consumed by `AdaptiveTelemetryBanner`), while scrollable lists call `consumeWindowInsets(innerPadding).imePadding()`. |
| **Lifecycle Click Guard (`dropUnlessResumed`)** | All 4 feature screens | `clickable(onClick = dropUnlessResumed { ... })` from `lifecycle-runtime-compose` ignores duplicate clicks while a Predictive Back or scene transition is mid-flight. |
| **Hover / Focus / Long-Press Tooltips** | [`AdaptiveTooltipBox.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/components/AdaptiveTooltipBox.kt) | Wraps icon-only buttons, rail expand toggles, and FABs in Material 3 `TooltipBox` for mouse, trackpad, stylus hover, and touch long-press accessibility. |
| **Hardware Keyboard Shortcuts + System Sheet** | [`AdaptiveAppScaffold.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/ui/AdaptiveAppScaffold.kt), [`MainActivity.kt`](app/src/main/java/com/jaydevtrivedi/navigation3example/MainActivity.kt) | `onPreviewKeyEvent` handles `Ctrl+1..4`, `Ctrl+F`, and `Esc` (filtering `repeatCount == 0`), while `MainActivity.onProvideKeyboardShortcuts` publishes them to Android's `Meta + /` Shortcut Helper. |

---

## 11. Complete Directory of Official Google & Material Design 3 References

### Jetpack Navigation 3
- **Navigation 3 Overview:** https://developer.android.com/guide/navigation/navigation-3
- **Save & Manage Navigation State (`rememberNavBackStack`, `NavKey`, Decorators):** https://developer.android.com/guide/navigation/navigation-3/save-state
- **Create Custom Layouts Using Scenes (`Scene`, `SceneStrategy`, `NavDisplay`):** https://developer.android.com/guide/navigation/navigation-3/scenes
- **Multiple Back Stacks & "Exit Through Home" Recipe:** https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks
- **Material 3 Adaptive `ListDetailSceneStrategy` Recipe:** https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail
- **`DialogSceneStrategy` Recipe:** https://developer.android.com/guide/navigation/navigation-3/recipes/dialog
- **Migrate from Navigation 2 to Navigation 3:** https://developer.android.com/guide/navigation/navigation-3/migration-guide

### Adaptive Layouts, Foldables & Material 3 Expressive
- **Build Adaptive Navigation (`NavigationSuiteScaffold`, `ShortNavigationBar`, `WideNavigationRail`):** https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation
- **Support Different Display Sizes:** https://developer.android.com/develop/ui/compose/layouts/adaptive/support-different-display-sizes
- **Use Window Size Classes (`BREAKPOINTS_V2` — `1200dp` Large & `1600dp` Extra-Large):** https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes
- **Learn About Foldables (`Tabletop` & `Book` Postures):** https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/learn-about-foldables
- **Make Your App Fold Aware (`FoldingFeature` & Hinge Bounds):** https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/make-your-app-fold-aware
- **Material Design 3 Navigation Rail (Collapsed & Expanded Replacement for Drawer):** https://m3.material.io/components/navigation-rail/overview
- **Material Design 3 Navigation Bar (`ShortNavigationBar` Vertical & Horizontal):** https://m3.material.io/components/navigation-bar/overview
- **Material Design 3 Canonical Layouts (List-Detail, Supporting Pane, Feed):** https://m3.material.io/foundations/layout/canonical-layouts/overview

### Android 16/17 Platform Resizability, Insets & Desktop Input
- **Android 16/17 Adaptive Layout Behavior Changes (`sw >= 600dp` Mandatory Resizability):** https://developer.android.com/about/versions/16/behavior-changes-16#adaptive-layouts
- **Google Play Large Screen App Quality Guidelines:** https://developer.android.com/docs/quality-guidelines/large-screen-app-quality
- **Window Insets & Edge-to-Edge in Compose:** https://developer.android.com/develop/ui/compose/system/insets
- **Hardware Keyboard Commands in Compose:** https://developer.android.com/develop/ui/compose/touch-input/keyboard-input/commands

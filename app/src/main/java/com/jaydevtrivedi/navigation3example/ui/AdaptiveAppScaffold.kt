package com.jaydevtrivedi.navigation3example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.SupportingPaneSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberSupportingPaneSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldValue
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.jaydevtrivedi.navigation3example.adaptive.FoldPostureKind
import com.jaydevtrivedi.navigation3example.adaptive.NavSuiteOverride
import com.jaydevtrivedi.navigation3example.adaptive.PostureSimulation
import com.jaydevtrivedi.navigation3example.adaptive.rememberAdaptiveDiagnosticSnapshot
import com.jaydevtrivedi.navigation3example.navigation.ArchitectureSummaryDialogRoute
import com.jaydevtrivedi.navigation3example.navigation.ExploreGridRoute
import com.jaydevtrivedi.navigation3example.navigation.ExploreTopicDetailRoute
import com.jaydevtrivedi.navigation3example.navigation.InboxDetailRoute
import com.jaydevtrivedi.navigation3example.navigation.InboxListRoute
import com.jaydevtrivedi.navigation3example.navigation.LabSettingsRoute
import com.jaydevtrivedi.navigation3example.navigation.Navigator
import com.jaydevtrivedi.navigation3example.navigation.SenderProfileExtraRoute
import com.jaydevtrivedi.navigation3example.navigation.StudioMainRoute
import com.jaydevtrivedi.navigation3example.navigation.StudioQueueSupportingRoute
import com.jaydevtrivedi.navigation3example.navigation.TopLevelDestination
import com.jaydevtrivedi.navigation3example.navigation.rememberNavigationState
import com.jaydevtrivedi.navigation3example.ui.components.AdaptivePlainTooltip
import com.jaydevtrivedi.navigation3example.ui.components.AdaptiveTelemetryBanner
import com.jaydevtrivedi.navigation3example.ui.screens.explore.ExploreAdaptiveGridScreen
import com.jaydevtrivedi.navigation3example.ui.screens.explore.ExploreTopicDetailScreen
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.InboxDetailPaneScreen
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.InboxDetailPlaceholderPane
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.InboxListPaneScreen
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.SAMPLE_INBOX_ITEMS
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.SenderExtraPaneScreen
import com.jaydevtrivedi.navigation3example.ui.screens.lab.ArchitectureSummaryDialogContent
import com.jaydevtrivedi.navigation3example.ui.screens.lab.LabStateAndAntiStretchScreen
import com.jaydevtrivedi.navigation3example.ui.screens.studio.StudioMainPaneScreen
import com.jaydevtrivedi.navigation3example.ui.screens.studio.StudioSupportingQueuePaneScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Root adaptive application shell integrating:
 * 1. **Material 3 Expressive `NavigationSuiteScaffold`** (`ShortNavigationBar` + `WideNavigationRail` +
 *    `NavigationSuiteScaffoldState` programmatic show/hide).
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation
 * 2. **Jetpack Navigation 3 `NavDisplay` + Chained `SceneStrategy` Pipeline**
 *    (`DialogSceneStrategy` -> `ListDetailSceneStrategy` -> `SupportingPaneSceneStrategy` -> `SinglePaneSceneStrategy`).
 *    Ref: https://developer.android.com/guide/navigation/navigation-3/scenes
 * 3. **Live Self-Descriptive `AdaptiveTelemetryBanner`** for orientation, `dp` window bounds,
 *    `WindowSizeClass` V2 tier, and foldable posture inspection.
 * 4. **Hardware Keyboard Shortcuts** (`Ctrl+1..4`, `Ctrl+F`, `Esc`) via `Modifier.onPreviewKeyEvent`.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AdaptiveNavigationDemoApp(
    initialStartRoute: NavKey = InboxListRoute,
    initialBackStackOverrides: Map<NavKey, List<NavKey>> = emptyMap(),
    initialNavOverride: NavSuiteOverride = NavSuiteOverride.AUTO_GOOGLE,
    initialPostureSimulation: PostureSimulation = PostureSimulation.AUTO_HARDWARE,
    initiallyExpandedInspector: Boolean = false,
    initialImmersiveRequested: Boolean = false,
) {
    val navigationState = rememberNavigationState(
        startRoute = initialStartRoute,
        initialBackStackOverrides = initialBackStackOverrides,
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }

    var navOverride by rememberSaveable(initialNavOverride) { mutableStateOf(initialNavOverride) }
    var postureSimulation by rememberSaveable(initialPostureSimulation) {
        mutableStateOf(initialPostureSimulation)
    }
    var isRailManuallyExpanded by rememberSaveable { mutableStateOf(false) }
    var isImmersiveRequested by rememberSaveable(initialImmersiveRequested) {
        mutableStateOf(initialImmersiveRequested)
    }

    val snapshot = rememberAdaptiveDiagnosticSnapshot(
        navOverride = navOverride,
        postureSimulation = postureSimulation,
        isRailManuallyExpanded = isRailManuallyExpanded,
        isImmersiveRequested = isImmersiveRequested,
    )

    // Deactivate compact immersive fullscreen automatically when resized/unfolded into multi-pane
    LaunchedEffect(snapshot.supportsSideBySidePanes) {
        if (snapshot.supportsSideBySidePanes && isImmersiveRequested) {
            isImmersiveRequested = false
        }
    }

    // Initialize `NavigationSuiteScaffoldState` synchronously (`Hidden` vs `Visible`) so static
    // Compose Previews and configuration restores never flash a 1-frame visible navigation bar,
    // while `LaunchedEffect` animates runtime transitions smoothly via `hide()` / `show()`.
    val navScaffoldVisibilityState = rememberNavigationSuiteScaffoldState(
        initialValue = if (snapshot.isNavHiddenImmersive) {
            NavigationSuiteScaffoldValue.Hidden
        } else {
            NavigationSuiteScaffoldValue.Visible
        },
    )
    LaunchedEffect(snapshot.isNavHiddenImmersive) {
        if (snapshot.isNavHiddenImmersive) {
            navScaffoldVisibilityState.hide()
        } else {
            navScaffoldVisibilityState.show()
        }
    }

    val exploreSearchFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()

    // Customize Material 3 Adaptive's `PaneScaffoldDirective` so separating foldable postures
    // leave a clean 16.dp partition gutter around hinges instead of abutting panes across creases.
    val directive = remember(snapshot.windowAdaptiveInfo, snapshot.postureKind, snapshot.recommendedMaxPanes) {
        val spacer = if (snapshot.postureKind == FoldPostureKind.FLAT) 0.dp else 16.dp
        calculatePaneScaffoldDirective(snapshot.windowAdaptiveInfo).copy(
            maxHorizontalPartitions = snapshot.recommendedMaxPanes,
            horizontalPartitionSpacerSize = spacer,
            verticalPartitionSpacerSize = spacer,
        )
    }

    // Navigation 3 SceneStrategies:
    // Why `BackNavigationBehavior.PopUntilCurrentDestinationChange`?
    // When both List + Detail panes are visible side-by-side, popping a single entry must advance
    // the visible destination state cleanly rather than stranding an inconsistent split state.
    // Ref: https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail
    val dialogStrategy = remember { DialogSceneStrategy<NavKey>() }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(
        backNavigationBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange,
        directive = directive,
    )
    val supportingPaneStrategy = rememberSupportingPaneSceneStrategy<NavKey>(
        backNavigationBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange,
        directive = directive,
    )

    val activeSelectedInboxId = navigationState.backStacks[InboxListRoute]
        ?.filterIsInstance<InboxDetailRoute>()
        ?.lastOrNull()
        ?.messageId

    val activeSceneDescription = buildActiveSceneDescription(
        topLevelRoute = navigationState.topLevelRoute,
        currentLeaf = navigationState.currentLeafRoute,
        supportsSideBySide = snapshot.supportsSideBySidePanes,
        supportsThreePanes = snapshot.supportsThreePanes,
        postureKind = snapshot.postureKind,
    )

    // IMPORTANT (`adaptive-navigation3:1.3.0` nuance):
    // Both `ListDetailSceneStrategy` and `SupportingPaneSceneStrategy` internally construct the
    // same `ThreePaneScaffoldScene` class and default `sceneKey` to `Unit`. Because Navigation 3's
    // `NavDisplay` keys `AnimatedContent` by `(scene::class, scene.key)`, leaving both at `Unit`
    // causes `AnimatedContent` to reuse the same `MutableThreePaneScaffoldState`
    // (`SeekableTransitionState`) across `ListDetailPaneScaffold` and `SupportingPaneScaffold`,
    // crashing with `IllegalStateException: An instance of SeekableTransitionState has been used in
    // different Transitions` when switching between Inbox and Studio on ≥840dp multi-pane screens!
    // Supplying distinct `sceneKey`s isolates each scaffold's `ThreePaneScaffoldScene` slot.
    val entryProvider = entryProvider<NavKey> {
        entry<InboxListRoute>(
            metadata = ListDetailSceneStrategy.listPane(
                sceneKey = INBOX_LIST_DETAIL_SCENE_KEY,
                detailPlaceholder = {
                    InboxDetailPlaceholderPane(
                        snapshot = snapshot,
                        onOpenFirstItem = {
                            navigator.navigateToInboxDetail(
                                InboxDetailRoute(SAMPLE_INBOX_ITEMS.first().id),
                            )
                        },
                    )
                },
            ),
        ) {
            InboxListPaneScreen(
                snapshot = snapshot,
                selectedMessageId = activeSelectedInboxId,
                reselectEvents = navigator.reselectEvents,
                onSelectMessage = { id ->
                    navigator.navigateToInboxDetail(InboxDetailRoute(id))
                },
            )
        }

        entry<InboxDetailRoute>(
            metadata = ListDetailSceneStrategy.detailPane(
                sceneKey = INBOX_LIST_DETAIL_SCENE_KEY,
            ),
        ) { detail ->
            InboxDetailPaneScreen(
                messageId = detail.messageId,
                snapshot = snapshot,
                onBack = { navigator.goBack() },
                onOpenSenderExtraPane = { sender, role ->
                    navigator.navigate(SenderProfileExtraRoute(senderName = sender, role = role))
                },
            )
        }

        entry<SenderProfileExtraRoute>(
            metadata = ListDetailSceneStrategy.extraPane(
                sceneKey = INBOX_LIST_DETAIL_SCENE_KEY,
            ),
        ) { extra ->
            SenderExtraPaneScreen(
                senderName = extra.senderName,
                role = extra.role,
                snapshot = snapshot,
                onCloseExtraPane = { navigator.goBack() },
            )
        }

        entry<StudioMainRoute>(
            metadata = SupportingPaneSceneStrategy.mainPane(
                sceneKey = STUDIO_SUPPORTING_PANE_SCENE_KEY,
            ),
        ) {
            StudioMainPaneScreen(
                snapshot = snapshot,
                isImmersiveRequested = isImmersiveRequested,
                onToggleImmersive = { isImmersiveRequested = it },
                onOpenSupportingQueue = { navigator.navigate(StudioQueueSupportingRoute) },
                onSimulatePosture = { postureSimulation = it },
            )
        }

        entry<StudioQueueSupportingRoute>(
            metadata = SupportingPaneSceneStrategy.supportingPane(
                sceneKey = STUDIO_SUPPORTING_PANE_SCENE_KEY,
            ),
        ) {
            StudioSupportingQueuePaneScreen(
                snapshot = snapshot,
                onDismissSupportingPane = { navigator.goBack() },
            )
        }

        entry<ExploreGridRoute> {
            ExploreAdaptiveGridScreen(
                snapshot = snapshot,
                searchFocusRequester = exploreSearchFocusRequester,
                reselectEvents = navigator.reselectEvents,
                onOpenTopicDetail = { id -> navigator.navigate(ExploreTopicDetailRoute(id)) },
            )
        }

        entry<ExploreTopicDetailRoute> { detail ->
            ExploreTopicDetailScreen(
                topicId = detail.topicId,
                snapshot = snapshot,
                onBack = { navigator.goBack() },
            )
        }

        entry<LabSettingsRoute> {
            LabStateAndAntiStretchScreen(
                snapshot = snapshot,
                onOpenArchitectureDialog = { navigator.navigate(ArchitectureSummaryDialogRoute) },
            )
        }

        entry<ArchitectureSummaryDialogRoute>(
            metadata = DialogSceneStrategy.dialog(),
        ) {
            ArchitectureSummaryDialogContent(
                snapshot = snapshot,
                onDismiss = { navigator.goBack() },
            )
        }
    }

    // Do NOT apply safeDrawingPadding() on NavigationSuiteScaffold itself (preserves edge-to-edge).
    NavigationSuiteScaffold(
        navigationSuiteType = snapshot.resolvedSuiteType,
        state = navScaffoldVisibilityState,
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown || event.nativeKeyEvent.repeatCount > 0) {
                    return@onPreviewKeyEvent false
                }
                when {
                    event.isCtrlPressed && event.key == Key.One -> {
                        navigator.navigate(InboxListRoute); true
                    }
                    event.isCtrlPressed && event.key == Key.Two -> {
                        navigator.navigate(StudioMainRoute); true
                    }
                    event.isCtrlPressed && event.key == Key.Three -> {
                        navigator.navigate(ExploreGridRoute); true
                    }
                    event.isCtrlPressed && event.key == Key.Four -> {
                        navigator.navigate(LabSettingsRoute); true
                    }
                    event.isCtrlPressed && event.key == Key.F -> {
                        navigator.navigate(ExploreGridRoute)
                        coroutineScope.launch {
                            delay(80)
                            runCatching { exploreSearchFocusRequester.requestFocus() }
                        }
                        true
                    }
                    event.key == Key.Escape -> {
                        when {
                            isImmersiveRequested -> {
                                isImmersiveRequested = false; true
                            }
                            navigationState.currentLeafRoute == ArchitectureSummaryDialogRoute -> {
                                navigator.goBack(); true
                            }
                            else -> false
                        }
                    }
                    else -> false
                }
            },
        primaryActionContent = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (snapshot.isRailCapableOfManualExpand) {
                    AdaptivePlainTooltip(
                        tooltipText = if (snapshot.isRailManuallyExpanded) {
                            "Collapse WideNavigationRail"
                        } else {
                            "Expand WideNavigationRail (M3 Expressive Drawer Replacement)"
                        },
                    ) {
                        IconButton(
                            onClick = { isRailManuallyExpanded = !isRailManuallyExpanded },
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Icon(
                                imageVector = if (snapshot.isRailManuallyExpanded) {
                                    Icons.AutoMirrored.Filled.MenuOpen
                                } else {
                                    Icons.Default.Menu
                                },
                                contentDescription = "Toggle Expanded Navigation Rail",
                            )
                        }
                    }
                }

                AdaptivePlainTooltip(
                    tooltipText = "Open Architecture Summary Dialog (DialogSceneStrategy)",
                ) {
                    FloatingActionButton(
                        onClick = { navigator.navigate(ArchitectureSummaryDialogRoute) },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Architecture,
                            contentDescription = "Open Architecture Summary Dialog",
                        )
                    }
                }
            }
        },
        navigationItems = {
            TopLevelDestination.entries.forEach { destination ->
                val isSelected = navigationState.topLevelRoute == destination.rootKey
                // IMPORTANT (`material3-adaptive-navigation-suite:1.5.0` nuance):
                // `NavigationSuiteItem` defaults its own `navigationSuiteType` parameter to
                // `NavigationSuiteScaffoldDefaults.navigationSuiteType(...)` independently of the
                // parent `NavigationSuiteScaffold`! Passing `snapshot.resolvedSuiteType` explicitly
                // guarantees item orientation (vertical vs horizontal inline labels) always matches
                // our custom Tabletop, Phone Landscape, and Inspector Override rules.
                NavigationSuiteItem(
                    navigationSuiteType = snapshot.resolvedSuiteType,
                    selected = isSelected,
                    onClick = { navigator.navigate(destination.rootKey) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) {
                                destination.selectedIcon
                            } else {
                                destination.unselectedIcon
                            },
                            contentDescription = "${destination.label} (${destination.shortcutHint})",
                        )
                    },
                    badge = destination.badgeText?.let { count ->
                        { Badge { Text(count) } }
                    },
                    label = { Text(destination.label) },
                )
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AdaptiveTelemetryBanner(
                snapshot = snapshot,
                activeSceneDescription = activeSceneDescription,
                onNavOverrideChange = { navOverride = it },
                onPostureSimulationChange = { postureSimulation = it },
                currentPostureSimulation = postureSimulation,
                initiallyExpandedControls = initiallyExpandedInspector,
            )

            // Navigation 3 `NavDisplay` evaluates `sceneStrategies` in priority order:
            // 1. `dialogStrategy` (floating modal `NavKey` overlays)
            // 2. `listDetailStrategy` (1-, 2-, or 3-pane Inbox `ListDetailScene`)
            // 3. `supportingPaneStrategy` (70/30 Studio `SupportingPaneScene`)
            // 4. Implicit fallback: `SinglePaneSceneStrategy` (compact phones & Explore/Lab tabs)
            // Ref: https://developer.android.com/guide/navigation/navigation-3/scenes
            NavDisplay(
                entries = navigationState.toDecoratedEntries(entryProvider),
                sceneStrategies = listOf(
                    dialogStrategy,
                    listDetailStrategy,
                    supportingPaneStrategy,
                ),
                onBack = { navigator.goBack() },
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }
    }
}

private fun buildActiveSceneDescription(
    topLevelRoute: NavKey,
    currentLeaf: NavKey,
    supportsSideBySide: Boolean,
    supportsThreePanes: Boolean,
    postureKind: FoldPostureKind,
): String {
    if (currentLeaf == ArchitectureSummaryDialogRoute) {
        return "DialogScene Overlay"
    }
    return when (topLevelRoute) {
        InboxListRoute -> when {
            currentLeaf is SenderProfileExtraRoute && supportsThreePanes ->
                "ListDetailScene (3 Panes: List + Detail + Extra)"
            supportsSideBySide ->
                "ListDetailScene (2 Panes: List + Detail)"
            else ->
                "SinglePane Stack (Inbox)"
        }
        StudioMainRoute -> when {
            postureKind == FoldPostureKind.TABLETOP ->
                "Tabletop Hinge Split (Top Stage + Bottom Deck)"
            postureKind == FoldPostureKind.BOOK ->
                "Book Vertical Hinge Split (Left + Right Page)"
            currentLeaf == StudioQueueSupportingRoute && supportsSideBySide ->
                "SupportingPaneScene (Main + Supporting)"
            else ->
                "SinglePane (Studio)"
        }
        ExploreGridRoute -> "Adaptive Grid Scene"
        LabSettingsRoute -> "Bounded SinglePane (≤640dp)"
        else -> "SinglePane"
    }
}

private const val INBOX_LIST_DETAIL_SCENE_KEY = "InboxListDetailScene"
private const val STUDIO_SUPPORTING_PANE_SCENE_KEY = "StudioSupportingPaneScene"

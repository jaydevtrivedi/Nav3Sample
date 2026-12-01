package com.jaydevtrivedi.navigation3example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Type-safe serializable [NavKey] destinations for **Jetpack Navigation 3**.
 *
 * ### Why `@Serializable` + `NavKey`?
 * In Navigation 2, routes were opaque strings or graph nodes owned internally by `NavController`.
 * In Navigation 3, **you own the back stack** as a `SnapshotStateList<NavKey>` created via
 * `rememberNavBackStack(...)`. Implementing [NavKey] + `@Serializable` enables `NavKeySerializer`
 * to save and restore every tab's back stack across:
 * 1. Portrait <-> Landscape orientation changes,
 * 2. Foldable open/close & posture transitions,
 * 3. Freeform desktop window resizing, and
 * 4. Background OS process death.
 *
 * ### Why Lightweight IDs Instead of Large Domain Objects?
 * Per Google's Navigation 3 state-saving guidance, keys are persisted inside Android's `SavedState`
 * `Bundle`, so routes carry compact identifiers (`messageId`, `topicId`) rather than heavy payloads.
 *
 * Official Google References:
 * - Navigation 3 Overview: https://developer.android.com/guide/navigation/navigation-3
 * - Save & Manage Navigation State: https://developer.android.com/guide/navigation/navigation-3/save-state
 * - Migrate from Nav 2 to Nav 3: https://developer.android.com/guide/navigation/navigation-3/migration-guide
 */

/** Root destination of Tab 1 (Inbox); annotated with `ListDetailSceneStrategy.listPane(...)` in `entryProvider`. */
@Serializable
data object InboxListRoute : NavKey

/** Primary detail pane in Tab 1; annotated with `ListDetailSceneStrategy.detailPane()`. */
@Serializable
data class InboxDetailRoute(val messageId: String) : NavKey

/** Optional 3rd pane in Tab 1 (shown simultaneously on XL/Large screens); `ListDetailSceneStrategy.extraPane()`. */
@Serializable
data class SenderProfileExtraRoute(val senderName: String, val role: String) : NavKey

/** Root destination of Tab 2 (Studio); annotated with `SupportingPaneSceneStrategy.mainPane()`. */
@Serializable
data object StudioMainRoute : NavKey

/** Secondary 30% side pane in Tab 2 on wide screens; annotated with `SupportingPaneSceneStrategy.supportingPane()`. */
@Serializable
data object StudioQueueSupportingRoute : NavKey

/** Root destination of Tab 3 (Explore); hosts a fluid `LazyVerticalGrid(GridCells.Adaptive)`. */
@Serializable
data object ExploreGridRoute : NavKey

/** Child destination pushed onto Tab 3's independent back stack to demonstrate per-tab state retention. */
@Serializable
data class ExploreTopicDetailRoute(val topicId: String) : NavKey

/** Root destination of Tab 4 (State Lab); demonstrates bounded `widthIn(max = 640.dp)` anti-stretch forms. */
@Serializable
data object LabSettingsRoute : NavKey

/**
 * Modal overlay destination rendered via `DialogSceneStrategy.dialog()`.
 * Because it is a true [NavKey] on the back stack (not an ephemeral boolean `if (showDialog)`),
 * rotating or folding the device preserves the open dialog and Predictive Back dismisses it cleanly.
 * Ref: https://developer.android.com/guide/navigation/navigation-3/recipes/dialog
 */
@Serializable
data object ArchitectureSummaryDialogRoute : NavKey

/**
 * Top-level primary navigation destinations rendered inside `NavigationSuiteScaffold`
 * across `ShortNavigationBar`, `WideNavigationRail`, or `PermanentDrawerSheet`.
 */
enum class TopLevelDestination(
    val rootKey: NavKey,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val shortcutHint: String,
    val badgeText: String? = null,
    val patternTag: String,
) {
    INBOX(
        rootKey = InboxListRoute,
        label = "Inbox",
        selectedIcon = Icons.Filled.Inbox,
        unselectedIcon = Icons.Outlined.Inbox,
        shortcutHint = "Ctrl+1",
        badgeText = "4",
        patternTag = "List-Detail Scene (1–3 Panes)",
    ),
    STUDIO(
        rootKey = StudioMainRoute,
        label = "Studio",
        selectedIcon = Icons.Filled.Slideshow,
        unselectedIcon = Icons.Outlined.Slideshow,
        shortcutHint = "Ctrl+2",
        patternTag = "Tabletop / Book + Supporting Pane",
    ),
    EXPLORE(
        rootKey = ExploreGridRoute,
        label = "Explore",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        shortcutHint = "Ctrl+3",
        patternTag = "Adaptive Grid + Scroll Bar + IME",
    ),
    LAB(
        rootKey = LabSettingsRoute,
        label = "State Lab",
        selectedIcon = Icons.Filled.Science,
        unselectedIcon = Icons.Outlined.Science,
        shortcutHint = "Ctrl+4",
        patternTag = "State Survival + Anti-Stretch + Dialog",
    );

    companion object {
        val iconArchitecture = Icons.AutoMirrored.Filled.LibraryBooks
        val iconArchitectureOutlined = Icons.AutoMirrored.Outlined.LibraryBooks

        fun fromRootKey(key: NavKey): TopLevelDestination =
            entries.firstOrNull { it.rootKey == key } ?: INBOX
    }
}

package com.jaydevtrivedi.navigation3example.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer

/**
 * Creates and persists **multi-backstack Navigation 3 state** across configuration changes
 * (rotation, folding/unfolding, split-screen resize) and OS process death.
 *
 * ### Why `rememberSerializable` + `NavKeySerializer()`?
 * `topLevelRoute` is polymorphic (`NavKey` interface implemented by multiple `@Serializable`
 * route objects). Standard `rememberSaveable` cannot serialize an open interface without a custom
 * `Saver`; Navigation 3 provides [NavKeySerializer] specifically so `rememberSerializable` can
 * persist any `@Serializable NavKey` subtype using `kotlinx.serialization` reflection on Android.
 *
 * ### Why One `rememberNavBackStack` Per Top-Level Tab?
 * Following Google's official **Navigation 3 Multiple Back Stacks Recipe**, each top-level tab
 * (`Inbox`, `Studio`, `Explore`, `State Lab`) owns an isolated `NavBackStack<NavKey>`. Switching
 * tabs only updates `topLevelRouteState`, leaving every other tab's sub-route stack untouched.
 *
 * Official Google References:
 * - Multiple Back Stacks Recipe: https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks
 * - Save & Manage Navigation State: https://developer.android.com/guide/navigation/navigation-3/save-state
 */
@Composable
fun rememberNavigationState(
    startRoute: NavKey = InboxListRoute,
    topLevelRoutes: List<NavKey> = TopLevelDestination.entries.map { it.rootKey },
    initialBackStackOverrides: Map<NavKey, List<NavKey>> = emptyMap(),
): NavigationState {
    // Persists which top-level tab is currently selected across Activity recreation & process death.
    val topLevelRouteState = rememberSerializable(
        startRoute,
        stateSerializer = NavKeySerializer(),
    ) {
        mutableStateOf(startRoute)
    }

    // Allocates an independent, SavedState-backed SnapshotStateList<NavKey> for every top-level tab.
    val backStacks = topLevelRoutes.associateWith { rootKey ->
        val initialStack = initialBackStackOverrides[rootKey] ?: listOf(rootKey)
        rememberNavBackStack(*initialStack.toTypedArray())
    }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(
            startRoute = startRoute,
            topLevelRouteState = topLevelRouteState,
            backStacks = backStacks,
        )
    }
}

/**
 * Holds independent [NavBackStack] instances for each top-level destination and produces
 * decorated [NavEntry] lists consumed directly by `NavDisplay`.
 *
 * ### Architectural Highlights:
 * 1. **Per-Entry State & ViewModel Scoping (`NavEntryDecorator`):**
 *    - [rememberSaveableStateHolderNavEntryDecorator] gives each `NavEntry` its own
 *      `SaveableStateHolder`, so `rememberSaveable` values (scroll offsets, text fields, counters)
 *      stay alive while the entry remains on *any* tab's back stack and are cleared automatically
 *      when that entry is popped!
 *    - [rememberViewModelStoreNavEntryDecorator] (from `lifecycle-viewmodel-navigation3`) scopes
 *      `viewModel()` instances to the individual `NavEntry` instead of the whole `Activity`,
 *      preventing memory leaks when detail screens are popped.
 *
 * 2. **Google's Canonical "Exit Through Home" Pattern:**
 *    - When on [startRoute] (`Inbox`), only `[Inbox stack]` is passed to `NavDisplay`.
 *    - When on a secondary tab (e.g. `Studio`), `[Inbox stack] + [Studio stack]` is passed to
 *      `NavDisplay`. This enables Android's **Predictive Back gesture** to preview and animate back
 *      to `Inbox` when backing out of the root of `Studio`, rather than abruptly closing the app!
 *
 * Ref: https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks
 */
class NavigationState(
    val startRoute: NavKey,
    topLevelRouteState: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
) {
    var topLevelRoute: NavKey by topLevelRouteState

    val currentTabStack: NavBackStack<NavKey>
        get() = backStacks[topLevelRoute] ?: error("Missing back stack for $topLevelRoute")

    val currentLeafRoute: NavKey
        get() = currentTabStack.lastOrNull() ?: topLevelRoute

    @Composable
    fun toDecoratedEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>,
    ): List<NavEntry<NavKey>> {
        // Decorate each tab's back stack independently while keeping inactive tabs' decorators
        // in composition so switching tabs never drops cached SaveableState or ViewModels.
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

        // Concatenate `[startRoute, topLevelRoute]` when on a non-home tab to implement
        // Material & Android's "exit through home" back-stack contract.
        val activeRoots = if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }

        return activeRoots.flatMap { decoratedPerTab[it].orEmpty() }
    }
}

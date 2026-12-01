package com.jaydevtrivedi.navigation3example.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Stateless event handler that mutates [NavigationState] in response to UI clicks,
 * hardware keyboard shortcuts, and system Predictive Back gestures.
 *
 * ### Why Separate `NavigationState` and `Navigator`?
 * Google's Navigation 3 architecture separates **observable snapshot state** ([NavigationState],
 * read during composition) from **imperative navigation policy** ([Navigator], invoked in event
 * callbacks). Because [NavigationState.backStacks] are plain `SnapshotStateList<NavKey>` collections,
 * custom back-stack surgery (like sibling detail replacement or tab reselection) is just standard
 * Kotlin list manipulation—no fragile `popUpTo` / `launchSingleTop` DSL flags required!
 *
 * Official Google References:
 * - Multiple Back Stacks Recipe: https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks
 * - Material List-Detail Recipe: https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail
 */
class Navigator(val state: NavigationState) {
    private val _reselectEvents = MutableSharedFlow<NavKey>(extraBufferCapacity = 1)
    val reselectEvents: SharedFlow<NavKey> = _reselectEvents.asSharedFlow()

    /**
     * Navigates to a top-level destination (switching tabs) or pushes a child destination onto
     * the currently active tab's back stack.
     *
     * Guards `activeStack.lastOrNull() != route` so rapid double-taps or repeated keyboard shortcuts
     * never push duplicate consecutive entries onto the stack.
     */
    fun navigate(route: NavKey) {
        if (route in state.backStacks.keys) {
            if (state.topLevelRoute == route) {
                onReselectTopLevel(route)
            } else {
                state.topLevelRoute = route
            }
        } else {
            val activeStack = state.currentTabStack
            if (activeStack.lastOrNull() != route) {
                activeStack.add(route)
            }
        }
    }

    /**
     * Replaces any existing [InboxDetailRoute] (and child [SenderProfileExtraRoute]) on the Inbox
     * stack instead of pushing unbounded sibling details.
     *
     * **Why this matters for Adaptive List-Detail (`ListDetailSceneStrategy`):**
     * When the List pane and Detail pane are visible side-by-side (`>= 840dp`), users click freely
     * between 5–10 inbox threads. If each click pushed onto the stack, pressing System Back would
     * step backward through all 10 previously clicked threads instead of exiting the detail view!
     * Replacing sibling detail entries guarantees 1 predictable Back press returns to the list.
     *
     * Ref: https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail
     */
    fun navigateToInboxDetail(detail: InboxDetailRoute) {
        val stack = state.backStacks[InboxListRoute] ?: return
        state.topLevelRoute = InboxListRoute
        stack.removeAll { it is InboxDetailRoute || it is SenderProfileExtraRoute }
        stack.add(detail)
    }

    /**
     * Implements Material 3's **Top-Level Reselection** UX pattern when tapping an already-active
     * item in `ShortNavigationBar`, `WideNavigationRail`, or `PermanentDrawerSheet`:
     * - If deeper in that tab's back stack (`stack.size > 1`), pops back to the tab's root screen.
     * - If already at the tab's root, emits [reselectEvents] so `LazyColumn` / `LazyVerticalGrid`
     *   smoothly animates back to item `0`.
     *
     * Ref: https://m3.material.io/components/navigation-bar/guidelines
     */
    fun onReselectTopLevel(rootRoute: NavKey) {
        val stack = state.backStacks[rootRoute] ?: return
        if (stack.size > 1) {
            while (stack.size > 1) {
                stack.removeLastOrNull()
            }
        } else {
            _reselectEvents.tryEmit(rootRoute)
        }
    }

    /**
     * Handles `NavDisplay(onBack = ...)` and explicit close/back buttons:
     * - If at the root of a non-home tab, switches back to [NavigationState.startRoute] ("exit through home").
     * - Otherwise pops the top leaf [NavKey] from the active tab's stack.
     */
    fun goBack() {
        val currentStack = state.currentTabStack
        val currentLeaf = currentStack.lastOrNull() ?: return
        if (currentLeaf == state.topLevelRoute) {
            if (state.topLevelRoute != state.startRoute) {
                state.topLevelRoute = state.startRoute
            }
        } else {
            currentStack.removeLastOrNull()
        }
    }
}

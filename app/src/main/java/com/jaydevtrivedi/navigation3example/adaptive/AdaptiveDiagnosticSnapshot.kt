package com.jaydevtrivedi.navigation3example.adaptive

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.collectFoldingFeaturesAsState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.window.core.layout.WindowSizeClass
import androidx.window.layout.FoldingFeature

/**
 * Interactive override modes for educational comparison in the demo app.
 */
enum class NavSuiteOverride(val label: String, val shortLabel: String) {
    AUTO_GOOGLE("Auto (Google M3 Expressive)", "Auto"),
    SHORT_BAR_COMPACT("Force ShortNavigationBar (Vertical)", "Bar (V)"),
    SHORT_BAR_MEDIUM("Force ShortNavigationBar (Horizontal)", "Bar (H)"),
    WIDE_RAIL_COLLAPSED("Force WideNavigationRail (Collapsed)", "Rail"),
    WIDE_RAIL_EXPANDED("Force WideNavigationRail (Expanded)", "Expanded Rail"),
    LEGACY_DRAWER("Force Legacy NavigationDrawer", "Legacy Drawer"),
}

/**
 * Allows testing and screenshotting foldable postures even on flat emulators or Compose Previews.
 */
enum class PostureSimulation(val label: String) {
    AUTO_HARDWARE("Auto Hardware Sensor"),
    SIMULATE_TABLETOP("Simulate Tabletop (Horizontal Hinge)"),
    SIMULATE_BOOK("Simulate Book (Vertical Hinge)"),
}

enum class WidthSizeTier(
    val title: String,
    val rangeText: String,
    val typicalDevices: String,
) {
    COMPACT("COMPACT WIDTH", "< 600dp", "Phone Portrait / Cover Screen"),
    MEDIUM("MEDIUM WIDTH", "600–839dp", "Inner Foldable Portrait / Small Tablet"),
    EXPANDED("EXPANDED WIDTH", "840–1199dp", "Phone Landscape (Wide) / Inner Foldable / Tablet"),
    LARGE("LARGE WIDTH", "1200–1599dp", "Trifold / 13\" Tablet Landscape"),
    EXTRA_LARGE("EXTRA-LARGE WIDTH", "≥ 1600dp", "Desktop Window / External Monitor"),
}

enum class HeightSizeTier(
    val title: String,
    val rangeText: String,
) {
    COMPACT("COMPACT HEIGHT", "< 480dp"),
    MEDIUM("MEDIUM HEIGHT", "480–899dp"),
    EXPANDED("EXPANDED HEIGHT", "≥ 900dp"),
}

enum class FoldPostureKind(
    val badgeText: String,
    val summary: String,
) {
    FLAT(
        badgeText = "FLAT POSTURE",
        summary = "Standard flat viewport (no half-opened hinge separation).",
    ),
    TABLETOP(
        badgeText = "TABLETOP POSTURE (H-HINGE)",
        summary = "Half-opened horizontal hinge: upright top viewing area + flat bottom touch controls.",
    ),
    BOOK(
        badgeText = "BOOK POSTURE (V-HINGE)",
        summary = "Half-opened vertical hinge: dual side-by-side pages avoiding physical crease.",
    ),
    SEPARATING_FLAT(
        badgeText = "DUAL-SCREEN HINGE (FLAT)",
        summary = "Flat posture with physical separating hinge (`isSeparating = true`); panes split cleanly.",
    ),
}

/**
 * Self-descriptive snapshot of every window, orientation, foldable posture, and navigation
 * decision active in the current frame.
 */
@Immutable
data class AdaptiveDiagnosticSnapshot(
    val widthDp: Int,
    val heightDp: Int,
    val isLandscape: Boolean,
    val orientationTitle: String,
    val widthTier: WidthSizeTier,
    val heightTier: HeightSizeTier,
    val postureKind: FoldPostureKind,
    val isSimulatedPosture: Boolean,
    val hingeBoundsInWindowPx: Rect?,
    val isHingeOccluding: Boolean,
    val resolvedSuiteType: NavigationSuiteType,
    val isNavHiddenImmersive: Boolean,
    val navOverride: NavSuiteOverride,
    val isRailManuallyExpanded: Boolean,
    val activeNavComponentTitle: String,
    val whyThisLayoutExplanation: String,
    val recommendedMaxPanes: Int,
    val windowAdaptiveInfo: WindowAdaptiveInfo,
) {
    val dimensionsBadge: String
        get() = "${widthDp}×${heightDp} dp"

    val headlineIdentity: String
        get() = "$orientationTitle ($dimensionsBadge) • ${widthTier.title} (${widthTier.rangeText})"

    val supportsSideBySidePanes: Boolean
        get() = recommendedMaxPanes >= 2

    val supportsThreePanes: Boolean
        get() = recommendedMaxPanes >= 3

    val isRailCapableOfManualExpand: Boolean
        get() = navOverride == NavSuiteOverride.AUTO_GOOGLE &&
            (resolvedSuiteType == NavigationSuiteType.WideNavigationRailCollapsed ||
                resolvedSuiteType == NavigationSuiteType.WideNavigationRailExpanded)
}

/**
 * Computes a live, reactive [AdaptiveDiagnosticSnapshot] from Jetpack WindowManager and
 * Material 3 Adaptive APIs on every window resize, orientation rotation, or hinge angle update.
 *
 * ### Key Google Recommendations Driving This Implementation:
 * 1. **Use `currentWindowAdaptiveInfoV2()` (`BREAKPOINTS_V2`):**
 *    Upgrades legacy 3-tier `WindowSizeClass` (`Compact`, `Medium`, `Expanded`) with two wider
 *    tiers—`LARGE (1200–1599dp)` and `EXTRA_LARGE (>= 1600dp)`—essential for trifold phones,
 *    13" tablets, and Android Desktop Windowing.
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes
 *
 * 2. **Measure Actual App Window (`LocalWindowInfo.current.containerSize`), NOT Physical Display:**
 *    In split-screen, desktop freeform windows, or foldable continuity, `Configuration.screenWidthDp`
 *    can diverge or require Activity recreation. `LocalWindowInfo.current.containerSize` reflects the
 *    exact live Compose window bounds in pixels without assuming fullscreen ownership.
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/support-different-display-sizes
 *
 * 3. **Observe `FoldingFeature` Dynamically (`collectFoldingFeaturesAsState()`):**
 *    Detects `HALF_OPENED` + `HORIZONTAL` (**Tabletop**), `HALF_OPENED` + `VERTICAL` (**Book**),
 *    `isSeparating`, and `OcclusionType.FULL` hinges in real time without sensor boilerplate.
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/learn-about-foldables
 *
 * 4. **Material 3 Expressive Unified Navigation Chrome (`ShortNavigationBar` + `WideNavigationRail`):**
 *    Replaces legacy `NavigationBar` + `PermanentNavigationDrawer` with smooth unified transitions.
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberAdaptiveDiagnosticSnapshot(
    navOverride: NavSuiteOverride = NavSuiteOverride.AUTO_GOOGLE,
    postureSimulation: PostureSimulation = PostureSimulation.AUTO_HARDWARE,
    isRailManuallyExpanded: Boolean = false,
    isImmersiveRequested: Boolean = false,
): AdaptiveDiagnosticSnapshot {
    // Queries WindowSizeClass V2 (5 width tiers up to 1600dp+) + WindowPosture
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val density = LocalDensity.current
    // Live window container size in px (accurate in split-screen & freeform desktop windows)
    val containerSizePx = LocalWindowInfo.current.containerSize
    val dpSize = with(density) { containerSizePx.toSize().toDpSize() }

    val widthDp = dpSize.width.value.toInt().coerceAtLeast(1)
    val heightDp = dpSize.height.value.toInt().coerceAtLeast(1)
    val isLandscape = widthDp > heightDp

    // Inner foldable displays often have near-square ~1:1 aspect ratios (e.g. 673x841 or 841x673);
    // calling that out explicitly helps developers understand foldable orientation nuances.
    val aspectRatio = widthDp.toFloat() / heightDp.toFloat()
    val orientationTitle = when {
        aspectRatio in 0.88f..1.14f ->
            if (isLandscape) "SQUARE-FOLD LANDSCAPE" else "SQUARE-FOLD PORTRAIT"
        isLandscape -> "LANDSCAPE"
        else -> "PORTRAIT"
    }

    // Evaluate width from widest tier downward using WindowSizeClass V2 lower-bound constants
    val wsc = windowAdaptiveInfo.windowSizeClass
    val widthTier = when {
        wsc.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND) ->
            WidthSizeTier.EXTRA_LARGE
        wsc.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND) ->
            WidthSizeTier.LARGE
        wsc.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) ->
            WidthSizeTier.EXPANDED
        wsc.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) ->
            WidthSizeTier.MEDIUM
        else -> WidthSizeTier.COMPACT
    }

    val heightTier = when {
        wsc.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND) ->
            HeightSizeTier.EXPANDED
        wsc.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) ->
            HeightSizeTier.MEDIUM
        else -> HeightSizeTier.COMPACT
    }

    // Reactive Jetpack WindowManager stream of physical hinge features
    val foldingFeatures by collectFoldingFeaturesAsState()
    val hardwareFold = foldingFeatures.firstOrNull()

    val postureKind = when (postureSimulation) {
        PostureSimulation.SIMULATE_TABLETOP -> FoldPostureKind.TABLETOP
        PostureSimulation.SIMULATE_BOOK -> FoldPostureKind.BOOK
        PostureSimulation.AUTO_HARDWARE -> when {
            windowAdaptiveInfo.windowPosture.isTabletop ||
                (hardwareFold?.state == FoldingFeature.State.HALF_OPENED &&
                    hardwareFold.orientation == FoldingFeature.Orientation.HORIZONTAL) ->
                FoldPostureKind.TABLETOP
            hardwareFold?.state == FoldingFeature.State.HALF_OPENED &&
                hardwareFold.orientation == FoldingFeature.Orientation.VERTICAL ->
                FoldPostureKind.BOOK
            hardwareFold?.isSeparating == true ->
                FoldPostureKind.SEPARATING_FLAT
            else -> FoldPostureKind.FLAT
        }
    }

    val hingeBoundsPx: Rect? = when (postureSimulation) {
        PostureSimulation.SIMULATE_TABLETOP -> {
            val midY = containerSizePx.height / 2f
            val halfHingePx = with(density) { 8.dp.toPx() }
            Rect(0f, midY - halfHingePx, containerSizePx.width.toFloat(), midY + halfHingePx)
        }
        PostureSimulation.SIMULATE_BOOK -> {
            val midX = containerSizePx.width / 2f
            val halfHingePx = with(density) { 8.dp.toPx() }
            Rect(midX - halfHingePx, 0f, midX + halfHingePx, containerSizePx.height.toFloat())
        }
        PostureSimulation.AUTO_HARDWARE -> hardwareFold?.bounds?.toComposeRect()
    }

    val isOccluding = hardwareFold?.occlusionType == FoldingFeature.OcclusionType.FULL

    // Align reported max pane count directly with Material 3 Adaptive's PaneScaffoldDirective
    // (1 pane on <840dp flat, 2 panes on 840-1199dp or Book hinge, 3 panes on >=1200dp V2).
    val baseDirective = calculatePaneScaffoldDirective(windowAdaptiveInfo)
    val recommendedMaxPanes = if (postureKind == FoldPostureKind.BOOK) {
        maxOf(baseDirective.maxHorizontalPartitions, 2)
    } else {
        baseDirective.maxHorizontalPartitions
    }

    // Google Adaptive Media Rule: Only hide primary navigation for fullscreen media on COMPACT
    // single-pane screens; multi-pane viewports have ample space to keep rail navigation visible.
    val isNavHiddenImmersive = isImmersiveRequested && widthTier == WidthSizeTier.COMPACT && recommendedMaxPanes == 1

    val resolvedSuiteType = when (navOverride) {
        NavSuiteOverride.SHORT_BAR_COMPACT -> NavigationSuiteType.ShortNavigationBarCompact
        NavSuiteOverride.SHORT_BAR_MEDIUM -> NavigationSuiteType.ShortNavigationBarMedium
        NavSuiteOverride.WIDE_RAIL_COLLAPSED -> NavigationSuiteType.WideNavigationRailCollapsed
        NavSuiteOverride.WIDE_RAIL_EXPANDED -> NavigationSuiteType.WideNavigationRailExpanded
        NavSuiteOverride.LEGACY_DRAWER -> NavigationSuiteType.NavigationDrawer
        NavSuiteOverride.AUTO_GOOGLE -> when {
            // Priority 1 — Foldable Tabletop: bottom horizontal ShortNavigationBar keeps touch
            // targets flat on the desk surface below the horizontal hinge crease.
            postureKind == FoldPostureKind.TABLETOP ->
                NavigationSuiteType.ShortNavigationBarMedium

            // Priority 2 — Phone Landscape (Compact height < 480dp): vertical pixels are scarce,
            // so switching from a bottom bar to a leading WideNavigationRail saves ~20% height.
            heightTier == HeightSizeTier.COMPACT ->
                NavigationSuiteType.WideNavigationRailCollapsed

            // Priority 3 — Phone Portrait / Cover Screen (Compact width < 600dp): thumb-friendly
            // bottom ShortNavigationBar with vertical icon + label items.
            widthTier == WidthSizeTier.COMPACT ->
                NavigationSuiteType.ShortNavigationBarCompact

            // Priority 4 — Large / Trifold / Desktop (>= 1200dp) OR user clicked rail expand icon:
            // Expanded WideNavigationRail replaces legacy PermanentNavigationDrawer in M3 Expressive!
            widthTier == WidthSizeTier.LARGE ||
                widthTier == WidthSizeTier.EXTRA_LARGE ||
                isRailManuallyExpanded ->
                NavigationSuiteType.WideNavigationRailExpanded

            // Priority 5 — Medium & Expanded widths (600–1199dp: unfolded foldables & tablets):
            // Collapsed WideNavigationRail on the start edge.
            else -> NavigationSuiteType.WideNavigationRailCollapsed
        }
    }

    val activeNavComponentTitle = if (isNavHiddenImmersive) {
        "Hidden (Immersive Single-Pane Mode)"
    } else {
        when (resolvedSuiteType) {
            NavigationSuiteType.ShortNavigationBarCompact ->
                "ShortNavigationBar • Compact (Vertical Items)"
            NavigationSuiteType.ShortNavigationBarMedium ->
                "ShortNavigationBar • Medium (Horizontal Items)"
            NavigationSuiteType.WideNavigationRailCollapsed ->
                "WideNavigationRail • Collapsed (Start Edge)"
            NavigationSuiteType.WideNavigationRailExpanded ->
                "WideNavigationRail • Expanded (M3 Expressive Drawer Replacement)"
            NavigationSuiteType.NavigationDrawer ->
                "PermanentDrawerSheet (Legacy M3 NavigationDrawer)"
            NavigationSuiteType.NavigationBar ->
                "NavigationBar (Legacy 80dp Bottom Bar)"
            NavigationSuiteType.NavigationRail ->
                "NavigationRail (Legacy Side Rail)"
            else -> resolvedSuiteType.toString()
        }
    }

    val whyThisLayoutExplanation = buildExplanation(
        navOverride = navOverride,
        isNavHiddenImmersive = isNavHiddenImmersive,
        postureKind = postureKind,
        widthTier = widthTier,
        heightTier = heightTier,
        isLandscape = isLandscape,
        isRailManuallyExpanded = isRailManuallyExpanded,
        recommendedMaxPanes = recommendedMaxPanes,
    )

    return AdaptiveDiagnosticSnapshot(
        widthDp = widthDp,
        heightDp = heightDp,
        isLandscape = isLandscape,
        orientationTitle = orientationTitle,
        widthTier = widthTier,
        heightTier = heightTier,
        postureKind = postureKind,
        isSimulatedPosture = postureSimulation != PostureSimulation.AUTO_HARDWARE,
        hingeBoundsInWindowPx = hingeBoundsPx,
        isHingeOccluding = isOccluding,
        resolvedSuiteType = resolvedSuiteType,
        isNavHiddenImmersive = isNavHiddenImmersive,
        navOverride = navOverride,
        isRailManuallyExpanded = isRailManuallyExpanded,
        activeNavComponentTitle = activeNavComponentTitle,
        whyThisLayoutExplanation = whyThisLayoutExplanation,
        recommendedMaxPanes = recommendedMaxPanes,
        windowAdaptiveInfo = windowAdaptiveInfo,
    )
}

private fun buildExplanation(
    navOverride: NavSuiteOverride,
    isNavHiddenImmersive: Boolean,
    postureKind: FoldPostureKind,
    widthTier: WidthSizeTier,
    heightTier: HeightSizeTier,
    isLandscape: Boolean,
    isRailManuallyExpanded: Boolean,
    recommendedMaxPanes: Int,
): String {
    if (isNavHiddenImmersive) {
        return "Navigation bar is hidden via NavigationSuiteScaffoldState.hide() to maximize compact fullscreen media. Expanding to ≥600dp automatically restores rail navigation."
    }
    if (navOverride != NavSuiteOverride.AUTO_GOOGLE) {
        return "Manual Inspector Override active (${navOverride.label}). Switch back to 'Auto' to let WindowSizeClass V2 & WindowPosture select optimal navigation."
    }
    return when {
        postureKind == FoldPostureKind.TABLETOP ->
            "Foldable Tabletop detected: Bottom ShortNavigationBar (Horizontal) keeps touch targets on the flat lower surface instead of straddling the horizontal crease."
        heightTier == HeightSizeTier.COMPACT ->
            "Compact Height (<480dp, Phone Landscape): Switched from bottom bar to side WideNavigationRail so vertical content isn't squeezed ($recommendedMaxPanes-pane layout)."
        widthTier == WidthSizeTier.COMPACT ->
            "Compact Width (<600dp, Phone Portrait): Bottom ShortNavigationBar (Vertical) optimizes one-handed thumb reach with 1-pane stack navigation."
        widthTier == WidthSizeTier.LARGE || widthTier == WidthSizeTier.EXTRA_LARGE ->
            "Large/XL Window (${widthTier.rangeText}): Auto-expanded WideNavigationRail replaces legacy NavigationDrawer alongside up to $recommendedMaxPanes simultaneous panes."
        isRailManuallyExpanded ->
            "User expanded WideNavigationRail via menu toggle: Inline labels replace a separate NavigationDrawer while keeping $recommendedMaxPanes-pane content visible."
        recommendedMaxPanes == 1 ->
            "${widthTier.title} (${if (isLandscape) "Landscape" else "Portrait"}): Collapsed WideNavigationRail on leading edge pairs with a spacious 1-pane view (2-pane splits start at ≥840dp or Book hinge)."
        else ->
            "${widthTier.title} (${if (isLandscape) "Landscape" else "Portrait"}): Collapsed WideNavigationRail on leading edge unlocks $recommendedMaxPanes-pane side-by-side adaptive Scenes."
    }
}

fun Dp.formatWholeDp(): String = "${value.toInt()}dp"

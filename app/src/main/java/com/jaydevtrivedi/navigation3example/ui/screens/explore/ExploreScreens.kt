package com.jaydevtrivedi.navigation3example.ui.screens.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavKey
import com.jaydevtrivedi.navigation3example.adaptive.AdaptiveDiagnosticSnapshot
import com.jaydevtrivedi.navigation3example.navigation.ExploreGridRoute
import com.jaydevtrivedi.navigation3example.ui.components.AdaptivePlainTooltip
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.PaneSelfDescriptiveCallout
import kotlinx.coroutines.flow.Flow

data class AdaptivePatternCardItem(
    val id: String,
    val badge: String,
    val title: String,
    val windowRule: String,
    val detailExplanation: String,
)

private val ADAPTIVE_PATTERN_CARDS = listOf(
    AdaptivePatternCardItem(
        id = "short-bar-compact",
        badge = "W < 600dp • Portrait",
        title = "ShortNavigationBar (Compact)",
        windowRule = "Vertical icon + label at bottom edge",
        detailExplanation = "Replaces legacy 80dp NavigationBar with a sleeker 64dp flexible container optimized for single-hand portrait phone reach.",
    ),
    AdaptivePatternCardItem(
        id = "rail-landscape",
        badge = "H < 480dp • Landscape",
        title = "Collapsed Rail in Phone Landscape",
        windowRule = "Start-edge WideNavigationRail",
        detailExplanation = "Rotating a phone to landscape makes vertical height scarce (<480dp). Moving navigation to the start rail reclaims ~20% vertical reading space.",
    ),
    AdaptivePatternCardItem(
        id = "short-bar-tabletop",
        badge = "Posture.Tabletop",
        title = "ShortNavigationBar (Medium)",
        windowRule = "Horizontal inline icon + label",
        detailExplanation = "When half-folded horizontally on a desk, navigation stays flat on the bottom half with inline horizontal items.",
    ),
    AdaptivePatternCardItem(
        id = "wide-rail-expanded",
        badge = "W ≥ 1200dp • Large/XL",
        title = "WideNavigationRail (Expanded)",
        windowRule = "Replaces PermanentNavigationDrawer",
        detailExplanation = "Material 3 Expressive unifies rail and drawer into WideNavigationRail so expanding/collapsing animates smoothly in place.",
    ),
    AdaptivePatternCardItem(
        id = "adaptive-grid",
        badge = "GridCells.Adaptive(180.dp)",
        title = "Fluid Multi-Column Grids",
        windowRule = "1–2 cols Phone → 3–4 Foldable → 5+ Desktop",
        detailExplanation = "Instead of stretching a single-column LazyColumn across wide screens, GridCells.Adaptive automatically adds columns.",
    ),
    AdaptivePatternCardItem(
        id = "scroll-appbar",
        badge = "enterAlwaysScrollBehavior",
        title = "Scroll-Hiding TopAppBars",
        windowRule = "Independent scroll state per tab",
        detailExplanation = "Collapses TopAppBar when scrolling down to consume content and reveals immediately on upward scroll, crucial in short landscape windows.",
    ),
    AdaptivePatternCardItem(
        id = "ime-rulers",
        badge = "WindowInsetsRulers.Ime",
        title = "Zero-Jank IME Inset Fitting",
        windowRule = "fitInside(WindowInsetsRulers.Ime.current)",
        detailExplanation = "Prevents soft keyboards from obscuring inputs without double-padding nested Scaffolds.",
    ),
    AdaptivePatternCardItem(
        id = "keyboard-shortcuts",
        badge = "Ctrl+1..4 • Ctrl+F • Esc",
        title = "Desktop & Folio Keyboard Support",
        windowRule = "onPreviewKeyEvent + Shortcut Helper",
        detailExplanation = "Supports hardware keyboards on tablets, foldables, Chromebooks, and Android Desktop Windowing.",
    ),
)

/**
 * **Tab 3 — Explore Fluid Multi-Column Feed (`GridCells.Adaptive` + Scroll-Hiding TopAppBar + IME).**
 *
 * ### Google Recommendations Implemented Here:
 * 1. **Density-Responsive Multi-Column Feeds (`GridCells.Adaptive(minSize = 185.dp)`):**
 *    Replaces rigid `LazyColumn` or hardcoded `GridCells.Fixed(2)` feeds so cards scale naturally
 *    from 2 columns on portrait phones -> 3–4 columns on unfolded foldables -> 6+ columns on
 *    1280dp–1640dp tablets and desktop windows.
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/canonical-layouts#feed
 * 2. **Scroll-Hiding App Bar (`TopAppBarDefaults.enterAlwaysScrollBehavior()`):**
 *    Particularly critical in **Phone Landscape (`height < 480dp`)** where vertical height is scarce:
 *    scrolling down collapses the `TopAppBar` immediately, and scrolling up reveals it at any offset.
 * 3. **Clean IME Keyboard Inset Consumption (`consumeWindowInsets(innerPadding).imePadding()`):**
 *    Ensures the soft keyboard pushes grid content smoothly without double-counting bottom navigation
 *    bar insets.
 *    Ref: https://developer.android.com/develop/ui/compose/system/insets
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreAdaptiveGridScreen(
    snapshot: AdaptiveDiagnosticSnapshot,
    searchFocusRequester: FocusRequester,
    reselectEvents: Flow<NavKey>,
    onOpenTopicDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(reselectEvents) {
        reselectEvents.collect { key ->
            if (key == ExploreGridRoute) {
                gridState.animateScrollToItem(0)
            }
        }
    }

    val filteredItems = ADAPTIVE_PATTERN_CARDS.filter {
        query.isBlank() ||
            it.title.contains(query, ignoreCase = true) ||
            it.badge.contains(query, ignoreCase = true) ||
            it.detailExplanation.contains(query, ignoreCase = true)
    }

    val approxColumns = (snapshot.widthDp / 195).coerceAtLeast(1)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                scrollBehavior = scrollBehavior,
                title = {
                    Column {
                        Text(
                            text = "Explore • ADAPTIVE GRID (~$approxColumns Columns)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${snapshot.orientationTitle} • ${snapshot.dimensionsBadge} • Scroll down to auto-hide bar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(minSize = 185.dp),
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 18.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaneSelfDescriptiveCallout(
                        paneBadge = "ADAPTIVE VERTICAL GRID • GridCells.Adaptive(185.dp) • ${snapshot.dimensionsBadge}",
                        explanation = "In ${snapshot.orientationTitle} (${snapshot.widthTier.title}), this LazyVerticalGrid automatically flows into ~$approxColumns column(s). Press Ctrl+F on a physical keyboard to focus the search bar!",
                    )
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                AdaptivePlainTooltip(tooltipText = "Clear filter") {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear filter")
                                    }
                                }
                            }
                        },
                        label = { Text("Filter Google Adaptive Rules (Saved across rotation • Ctrl+F)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester),
                    )
                }
            }

            items(filteredItems, key = { it.id }) { card ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = dropUnlessResumed { onOpenTopicDetail(card.id) }),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = card.badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = card.windowRule,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = card.detailExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreTopicDetailScreen(
    topicId: String,
    snapshot: AdaptiveDiagnosticSnapshot,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val card = ADAPTIVE_PATTERN_CARDS.firstOrNull { it.id == topicId } ?: ADAPTIVE_PATTERN_CARDS.first()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    AdaptivePlainTooltip(tooltipText = "Back to Explore Grid") {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    Text(
                        text = "${card.title} • (${snapshot.dimensionsBadge})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PaneSelfDescriptiveCallout(
                paneBadge = "EXPLORE SUB-DESTINATION • INDEPENDENT TAB BACK STACK",
                explanation = "Switch to Inbox or Studio using ${snapshot.activeNavComponentTitle} and come back to Explore—Navigation 3's per-tab SaveableStateHolderNavEntryDecorator keeps this sub-screen intact!",
            )
            Text(card.badge, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(card.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Trigger Condition: ${card.windowRule}", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(card.detailExplanation, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

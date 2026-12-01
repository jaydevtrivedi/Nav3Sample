package com.jaydevtrivedi.navigation3example.ui.screens.inbox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavKey
import com.jaydevtrivedi.navigation3example.adaptive.AdaptiveDiagnosticSnapshot
import com.jaydevtrivedi.navigation3example.navigation.InboxListRoute
import com.jaydevtrivedi.navigation3example.ui.components.AdaptivePlainTooltip
import kotlinx.coroutines.flow.Flow

data class InboxBriefingItem(
    val id: String,
    val title: String,
    val sender: String,
    val senderRole: String,
    val categoryTag: String,
    val previewSummary: String,
    val keyTakeaways: List<String>,
)

val SAMPLE_INBOX_ITEMS = listOf(
    InboxBriefingItem(
        id = "m3-expressive",
        title = "Why M3 Expressive Replaced NavigationDrawer with WideNavigationRail",
        sender = "Material Design Systems",
        senderRole = "Adaptive Components Lead",
        categoryTag = "Navigation Chrome",
        previewSummary = "ShortNavigationBar + Collapsed/Expanded WideNavigationRail unify adaptive transitions across all 5 breakpoints.",
        keyTakeaways = listOf(
            "Phone Portrait (<600dpW): ShortNavigationBarCompact (vertical items) sits within natural thumb arc.",
            "Phone Landscape (<480dpH): Side WideNavigationRailCollapsed saves precious vertical height.",
            "Foldable Tabletop: ShortNavigationBarMedium (horizontal items) stays on the flat lower half.",
            "Large/Desktop (≥1200dpW): WideNavigationRailExpanded replaces PermanentNavigationDrawer smoothly.",
        ),
    ),
    InboxBriefingItem(
        id = "nav3-scenes",
        title = "Jetpack Navigation 3 Scenes vs Standalone ListDetailPaneScaffold",
        sender = "Android Architecture Team",
        senderRole = "Navigation 3 Maintainer",
        categoryTag = "Navigation 3",
        previewSummary = "A single user-owned NavBackStack drives 1-pane, 2-pane, and 3-pane layouts via ListDetailSceneStrategy metadata.",
        keyTakeaways = listOf(
            "You own the back stack as serializable NavKey items persisted via rememberNavBackStack.",
            "Metadata roles (listPane, detailPane, extraPane) let NavDisplay render 1, 2, or 3 entries simultaneously.",
            "Detail screens omit the TopAppBar back arrow when displayed side-by-side with the list pane.",
        ),
    ),
    InboxBriefingItem(
        id = "android17-resizability",
        title = "Android 17 (API 37) Mandatory Large-Screen Resizability Checklist",
        sender = "Android WindowManager Team",
        senderRole = "Foldables & Desktop Eng",
        categoryTag = "API 37 Platform",
        previewSummary = "Screen orientation locks and aspect-ratio restrictions are ignored on displays with smallest width ≥ 600dp.",
        keyTakeaways = listOf(
            "Never declare android:screenOrientation or android:configChanges to mask state-loss bugs.",
            "Use BREAKPOINTS_V2 (currentWindowAdaptiveInfoV2) to support Large (1200dp) & Extra-Large (1600dp) windows.",
            "Cap single-column forms & cards (e.g. widthIn(max = 640.dp)) so UI never stretches awkwardly.",
        ),
    ),
    InboxBriefingItem(
        id = "foldable-hinges",
        title = "Foldable Hinges: Tabletop, Book Posture & windowToLocal Coordinate Math",
        sender = "Pixel Fold UX Lab",
        senderRole = "Posture & Sensor Specialist",
        categoryTag = "Foldables",
        previewSummary = "Never hardcode a 50/50 split when system bars, app bars, or navigation rails offset your composable.",
        keyTakeaways = listOf(
            "Observe FoldingFeature dynamically via collectFoldingFeaturesAsState().",
            "Convert FoldingFeature.bounds using coordinates.windowToLocal(...) inside onGloballyPositioned.",
            "Avoid placing interactive controls across separating or occluding hinges.",
        ),
    ),
)

/**
 * **Tab 1 — Inbox Primary List Pane (`ListDetailSceneStrategy.listPane(...)`).**
 *
 * ### Google Recommendations Implemented Here:
 * - **Single Back Stack -> 1, 2, or 3 Panes:** Driven by `ListDetailSceneStrategy` rather than a
 *   manual `if (isExpanded) Row { ... }` branch, so scroll position (`rememberLazyListState`) and
 *   selection state survive seamlessly when rotating a phone or unfolding a foldable.
 *   Ref: https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail
 * - **Lifecycle-Guarded Clicks (`dropUnlessResumed`):** Prevents rapid double-taps during transition
 *   animations from firing duplicate navigation actions.
 * - **Zero Double Status-Bar Padding (`windowInsets = WindowInsets(0, 0, 0, 0)`):** Because our root
 *   `AdaptiveTelemetryBanner` above `NavDisplay` already consumes top status-bar insets, inner pane
 *   `TopAppBar`s zero out top insets so panes don't add phantom vertical gaps.
 *   Ref: https://developer.android.com/develop/ui/compose/system/insets
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxListPaneScreen(
    snapshot: AdaptiveDiagnosticSnapshot,
    selectedMessageId: String?,
    reselectEvents: Flow<NavKey>,
    onSelectMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    var starredIds by rememberSaveable { mutableStateOf(listOf("m3-expressive")) }

    LaunchedEffect(reselectEvents) {
        reselectEvents.collect { key ->
            if (key == InboxListRoute) {
                listState.animateScrollToItem(0)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "Inbox • PANE 1 (ListRole)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${snapshot.orientationTitle} • ${snapshot.dimensionsBadge} • ${
                                if (snapshot.supportsSideBySidePanes) "Multi-Pane Split Active" else "Single-Pane Stack Active"
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "pane-explainer") {
                PaneSelfDescriptiveCallout(
                    paneBadge = "LIST-DETAIL SCENE • PANE 1 OF ${snapshot.recommendedMaxPanes}",
                    explanation = if (snapshot.supportsSideBySidePanes) {
                        "Because window width is ${snapshot.widthDp}dp (${snapshot.widthTier.title}), ListDetailSceneStrategy places this List Pane beside the Detail Pane${if (snapshot.supportsThreePanes) " (and Extra Pane on ≥1600dp)" else ""}."
                    } else {
                        "Because window width is ${snapshot.widthDp}dp (${snapshot.widthTier.title}, <840dp flat), ListDetailSceneStrategy shows 1 pane at a time. Rotate/expand ≥840dp or tap an item to push Detail."
                    },
                )
            }

            items(SAMPLE_INBOX_ITEMS, key = { it.id }) { item ->
                val isSelected = item.id == selectedMessageId && snapshot.supportsSideBySidePanes
                val isStarred = item.id in starredIds

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = dropUnlessResumed { onSelectMessage(item.id) }),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                    border = if (isSelected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AssistChip(
                                onClick = { onSelectMessage(item.id) },
                                label = { Text(item.categoryTag, style = MaterialTheme.typography.labelSmall) },
                            )
                            Spacer(Modifier.weight(1f))
                            AdaptivePlainTooltip(
                                tooltipText = if (isStarred) "Remove bookmark (saved across rotation)" else "Bookmark thread (saved across rotation)",
                            ) {
                                IconButton(
                                    onClick = {
                                        starredIds = if (isStarred) {
                                            starredIds - item.id
                                        } else {
                                            starredIds + item.id
                                        }
                                    },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isStarred) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark ${item.title}",
                                        tint = if (isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${item.sender} • ${item.senderRole}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = item.previewSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InboxDetailPlaceholderPane(
    snapshot: AdaptiveDiagnosticSnapshot,
    onOpenFirstItem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp),
                    )
                    Text(
                        text = "PANE 2: DETAIL PLACEHOLDER (${snapshot.orientationTitle} • ${snapshot.dimensionsBadge})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "No thread is pushed onto the Inbox NavBackStack yet. ListDetailSceneStrategy renders this detailPlaceholder automatically on ${snapshot.widthTier.title} screens so the right half isn't blank!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = onOpenFirstItem) {
                        Text("Open First Architecture Thread")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxDetailPaneScreen(
    messageId: String,
    snapshot: AdaptiveDiagnosticSnapshot,
    onBack: () -> Unit,
    onOpenSenderExtraPane: (sender: String, role: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val item = SAMPLE_INBOX_ITEMS.firstOrNull { it.id == messageId } ?: SAMPLE_INBOX_ITEMS.first()
    val scrollState = rememberScrollState()
    var readerReactionCount by rememberSaveable(messageId) { mutableStateOf(1) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    // GOOGLE ADAPTIVE UX RULE (List-Detail Co-Planar Back Button):
                    // When the Detail pane is displayed side-by-side next to the List pane
                    // (`snapshot.supportsSideBySidePanes == true`), the user can already see and tap
                    // any list item directly—showing an in-app Back arrow inside the right pane is
                    // confusing and redundant. Only render the Back arrow in 1-pane fullscreen mode!
                    // Ref: https://m3.material.io/foundations/layout/canonical-layouts/list-detail
                    if (!snapshot.supportsSideBySidePanes) {
                        AdaptivePlainTooltip(tooltipText = "Navigate back to Inbox list") {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Inbox list",
                                )
                            }
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Thread • PANE 2 (DetailRole)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (snapshot.supportsSideBySidePanes) {
                                "Back arrow hidden (co-planar with List in ${snapshot.dimensionsBadge})"
                            } else {
                                "Back arrow visible (fullscreen Compact ${snapshot.dimensionsBadge})"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                actions = {
                    AdaptivePlainTooltip(tooltipText = "Inspect Author in Pane 3 (ExtraRole)") {
                        IconButton(
                            onClick = dropUnlessResumed {
                                onOpenSenderExtraPane(item.sender, item.senderRole)
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Open Author Extra Pane",
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .verticalScroll(scrollState)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 20.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PaneSelfDescriptiveCallout(
                paneBadge = "DETAIL PANE • ${snapshot.orientationTitle} (${snapshot.dimensionsBadge})",
                explanation = if (snapshot.supportsSideBySidePanes) {
                    "Rendered side-by-side next to Inbox List. Notice the TopAppBar omits the Back arrow per Google Adaptive guidelines. Tap 'Open Pane 3' below to test the Extra Pane!"
                } else {
                    "Rendered full-width on Compact screen. Rotate to Landscape or expand window ≥600dp to see this exact NavEntry snap into a 2-pane split without losing state!"
                },
            )

            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "From: ${item.sender} (${item.senderRole})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            HorizontalDivider()
            Text(
                text = item.previewSummary,
                style = MaterialTheme.typography.bodyLarge,
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Google Recommended Implementation Rules:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    item.keyTakeaways.forEachIndexed { idx, bullet ->
                        Text(
                            text = "${idx + 1}. $bullet",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = dropUnlessResumed {
                        onOpenSenderExtraPane(item.sender, item.senderRole)
                    },
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (snapshot.supportsThreePanes) {
                            "Open Author Extra Pane (3-Pane Side-by-Side)"
                        } else {
                            "Open Author Extra Pane (Reflows on <1200dp)"
                        },
                    )
                }

                AssistChip(
                    onClick = { readerReactionCount++ },
                    label = { Text("Saved Helpful Count: $readerReactionCount") },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SenderExtraPaneScreen(
    senderName: String,
    role: String,
    snapshot: AdaptiveDiagnosticSnapshot,
    onCloseExtraPane: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "Author • PANE 3 (ExtraRole)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${snapshot.widthTier.title} • ${snapshot.dimensionsBadge}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
                actions = {
                    AdaptivePlainTooltip(tooltipText = "Dismiss Extra Pane") {
                        IconButton(onClick = onCloseExtraPane) {
                            Icon(Icons.Default.Close, contentDescription = "Close Extra Pane")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PaneSelfDescriptiveCallout(
                paneBadge = "TERTIARY EXTRA PANE • ListDetailSceneStrategy.extraPane()",
                explanation = "On Extra-Large / Large displays, List + Detail + Extra panes can display simultaneously. On smaller displays, ListDetailSceneStrategy adapts this pane automatically.",
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(senderName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(role, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Scoped to NavEntry via Navigation 3 metadata. Pressing System Back or Close pops only this ExtraPane entry!",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
fun PaneSelfDescriptiveCallout(
    paneBadge: String,
    explanation: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = paneBadge,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

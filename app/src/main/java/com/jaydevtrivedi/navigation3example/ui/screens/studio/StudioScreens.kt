package com.jaydevtrivedi.navigation3example.ui.screens.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.jaydevtrivedi.navigation3example.adaptive.AdaptiveDiagnosticSnapshot
import com.jaydevtrivedi.navigation3example.adaptive.FoldPostureKind
import com.jaydevtrivedi.navigation3example.adaptive.PostureSimulation
import com.jaydevtrivedi.navigation3example.ui.components.AdaptivePlainTooltip
import com.jaydevtrivedi.navigation3example.ui.components.BookPostureDualPageContainer
import com.jaydevtrivedi.navigation3example.ui.components.TabletopSplitContainer
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.PaneSelfDescriptiveCallout

private val STUDIO_CHAPTERS = listOf(
    "Ch 1 • Compact Portrait → Bottom ShortNavigationBar",
    "Ch 2 • Phone Landscape → Side Collapsed Rail",
    "Ch 3 • Foldable Tabletop → Split Above/Below Crease",
    "Ch 4 • Foldable Book → Dual Left/Right Pages",
    "Ch 5 • Large 1200dp+ → Expanded Rail + Supporting Pane",
)

/**
 * **Tab 2 — Studio Main Stage (`SupportingPaneSceneStrategy.mainPane()` + Foldable Postures).**
 *
 * ### Google Recommendations Implemented Here:
 * 1. **Supporting Pane Canonical Layout (`SupportingPaneSceneStrategy`):**
 *    Unlike `ListDetailSceneStrategy` (~40/60 split), a media stage or creative canvas deserves
 *    ~70% primary focus while auxiliary chapters/queues dock in a ~30% trailing supporting pane on
 *    wide screens (and push as a stacked screen on compact phones).
 *    Ref: https://m3.material.io/foundations/layout/canonical-layouts/supporting-pane
 * 2. **Foldable Tabletop & Book Posture Adaptation:**
 *    - `FoldPostureKind.TABLETOP`: Places non-interactive video/stage content on the upright top
 *      half above the horizontal crease and interactive sliders/buttons on the flat desk half below.
 *    - `FoldPostureKind.BOOK`: Splits stage and controls into dual left/right pages so no text or
 *      touch targets straddle the vertical crease.
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/learn-about-foldables
 * 3. **Conditional Immersive Navigation Hiding (`NavigationSuiteScaffoldState`):**
 *    Hiding primary navigation is enabled *only* on compact 1-pane screens (`!supportsSideBySidePanes`),
 *    auto-restoring rail navigation as soon as the window unfolds or resizes >= 600dp.
 *    Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioMainPaneScreen(
    snapshot: AdaptiveDiagnosticSnapshot,
    isImmersiveRequested: Boolean,
    onToggleImmersive: (Boolean) -> Unit,
    onOpenSupportingQueue: () -> Unit,
    onSimulatePosture: (PostureSimulation) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPlaying by rememberSaveable { mutableStateOf(true) }
    var progress by rememberSaveable { mutableFloatStateOf(0.42f) }
    var chapterIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "Studio • MAIN PANE (${snapshot.postureKind.badgeText})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${snapshot.orientationTitle} • ${snapshot.dimensionsBadge} • ${snapshot.widthTier.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                actions = {
                    AdaptivePlainTooltip(
                        tooltipText = if (snapshot.supportsSideBySidePanes) {
                            "Fullscreen Nav Hiding disabled on ≥600dp multi-pane screens (Google rule)"
                        } else if (isImmersiveRequested) {
                            "Exit Immersive Fullscreen (Show Navigation Bar) [Esc]"
                        } else {
                            "Enter Immersive Fullscreen (Hide Navigation Bar via ScaffoldState)"
                        },
                    ) {
                        IconButton(
                            onClick = { onToggleImmersive(!isImmersiveRequested) },
                            enabled = !snapshot.supportsSideBySidePanes || isImmersiveRequested,
                        ) {
                            Icon(
                                imageVector = if (snapshot.isNavHiddenImmersive) {
                                    Icons.Default.FullscreenExit
                                } else {
                                    Icons.Default.Fullscreen
                                },
                                contentDescription = "Toggle Immersive Navigation Visibility",
                            )
                        }
                    }

                    AdaptivePlainTooltip(tooltipText = "Open Chapters Supporting Pane") {
                        IconButton(onClick = dropUnlessResumed(block = onOpenSupportingQueue)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "Open Chapters Supporting Pane",
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .padding(innerPadding),
        ) {
            when (snapshot.postureKind) {
                FoldPostureKind.TABLETOP -> {
                    TabletopSplitContainer(
                        hingeBoundsInWindowPx = snapshot.hingeBoundsInWindowPx,
                        isHingeOccluding = snapshot.isHingeOccluding,
                        uprightTopViewingContent = {
                            StudioViewingStageCard(
                                snapshot = snapshot,
                                chapterTitle = STUDIO_CHAPTERS[chapterIndex],
                                isPlaying = isPlaying,
                                progress = progress,
                                postureLabel = "UPRIGHT TOP SCREEN (Above Horizontal Hinge)",
                            )
                        },
                        flatBottomControlsContent = {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StudioControlsDeckCard(
                                    deckLabel = "FLAT BOTTOM SURFACE CONTROLS (Below Horizontal Hinge)",
                                    isPlaying = isPlaying,
                                    progress = progress,
                                    onPlayPause = { isPlaying = !isPlaying },
                                    onSeek = { progress = it },
                                    onPrev = {
                                        chapterIndex = (chapterIndex - 1 + STUDIO_CHAPTERS.size) % STUDIO_CHAPTERS.size
                                    },
                                    onNext = {
                                        chapterIndex = (chapterIndex + 1) % STUDIO_CHAPTERS.size
                                    },
                                    onOpenSupportingQueue = onOpenSupportingQueue,
                                    onSimulatePosture = onSimulatePosture,
                                )
                            }
                        },
                    )
                }

                FoldPostureKind.BOOK -> {
                    BookPostureDualPageContainer(
                        hingeBoundsInWindowPx = snapshot.hingeBoundsInWindowPx,
                        leftPageContent = {
                            StudioViewingStageCard(
                                snapshot = snapshot,
                                chapterTitle = STUDIO_CHAPTERS[chapterIndex],
                                isPlaying = isPlaying,
                                progress = progress,
                                postureLabel = "BOOK LEFT PAGE (Left of Vertical Hinge)",
                            )
                        },
                        rightPageContent = {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StudioControlsDeckCard(
                                    deckLabel = "BOOK RIGHT PAGE • Controls & Notes (Right of Vertical Hinge)",
                                    isPlaying = isPlaying,
                                    progress = progress,
                                    onPlayPause = { isPlaying = !isPlaying },
                                    onSeek = { progress = it },
                                    onPrev = {
                                        chapterIndex = (chapterIndex - 1 + STUDIO_CHAPTERS.size) % STUDIO_CHAPTERS.size
                                    },
                                    onNext = {
                                        chapterIndex = (chapterIndex + 1) % STUDIO_CHAPTERS.size
                                    },
                                    onOpenSupportingQueue = onOpenSupportingQueue,
                                    onSimulatePosture = onSimulatePosture,
                                )
                            }
                        },
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PaneSelfDescriptiveCallout(
                            paneBadge = "SUPPORTING-PANE SCENE + FOLDABLE POSTURE DEMO • ${snapshot.orientationTitle} (${snapshot.dimensionsBadge})",
                            explanation = "Currently in FLAT posture. Fold a foldable emulator to Half-Opened, or tap 'Simulate Tabletop' / 'Simulate Book' below to watch the stage & controls split around the hinge!",
                        )

                        Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                            StudioViewingStageCard(
                                snapshot = snapshot,
                                chapterTitle = STUDIO_CHAPTERS[chapterIndex],
                                isPlaying = isPlaying,
                                progress = progress,
                                postureLabel = "FLAT VIEWPORT STAGE (${snapshot.dimensionsBadge})",
                            )
                        }

                        StudioControlsDeckCard(
                            deckLabel = "TRANSPORT & ADAPTIVE POSTURE CONTROLS",
                            isPlaying = isPlaying,
                            progress = progress,
                            onPlayPause = { isPlaying = !isPlaying },
                            onSeek = { progress = it },
                            onPrev = {
                                chapterIndex = (chapterIndex - 1 + STUDIO_CHAPTERS.size) % STUDIO_CHAPTERS.size
                            },
                            onNext = {
                                chapterIndex = (chapterIndex + 1) % STUDIO_CHAPTERS.size
                            },
                            onOpenSupportingQueue = onOpenSupportingQueue,
                            onSimulatePosture = onSimulatePosture,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioViewingStageCard(
    snapshot: AdaptiveDiagnosticSnapshot,
    chapterTitle: String,
    isPlaying: Boolean,
    progress: Float,
    postureLabel: String,
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.tertiaryContainer,
                        ),
                    ),
                )
                .padding(16.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize(),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = postureLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = chapterTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "State: ${if (isPlaying) "PLAYING" else "PAUSED"} (${(progress * 100).toInt()}%) • Preserved across rotation & fold!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "Active Chrome: ${snapshot.activeNavComponentTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioControlsDeckCard(
    deckLabel: String,
    isPlaying: Boolean,
    progress: Float,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenSupportingQueue: () -> Unit,
    onSimulatePosture: (PostureSimulation) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = deckLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
            )

            Slider(
                value = progress,
                onValueChange = onSeek,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilledTonalButton(onClick = onPrev) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous chapter")
                }
                Button(onClick = onPlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlaying) "Pause" else "Play")
                }
                FilledTonalButton(onClick = onNext) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next chapter")
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(onClick = dropUnlessResumed(block = onOpenSupportingQueue)) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Supporting Chapters Pane")
                }
                OutlinedButton(onClick = { onSimulatePosture(PostureSimulation.SIMULATE_TABLETOP) }) {
                    Text("Simulate Tabletop")
                }
                OutlinedButton(onClick = { onSimulatePosture(PostureSimulation.SIMULATE_BOOK) }) {
                    Text("Simulate Book")
                }
                OutlinedButton(onClick = { onSimulatePosture(PostureSimulation.AUTO_HARDWARE) }) {
                    Text("Reset Flat/Auto")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSupportingQueuePaneScreen(
    snapshot: AdaptiveDiagnosticSnapshot,
    onDismissSupportingPane: () -> Unit,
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
                            text = "Chapters • SUPPORTING PANE",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${snapshot.orientationTitle} • ${snapshot.dimensionsBadge}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
                actions = {
                    AdaptivePlainTooltip(tooltipText = "Close Supporting Pane") {
                        IconButton(onClick = onDismissSupportingPane) {
                            Icon(Icons.Default.Close, contentDescription = "Close Supporting Pane")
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
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PaneSelfDescriptiveCallout(
                paneBadge = "SupportingPaneSceneStrategy.supportingPane()",
                explanation = "On wide screens, this Supporting Pane docks alongside Studio Main Pane. With BackNavigationBehavior.PopUntilCurrentDestinationChange, pressing Back cleanly dismisses it!",
            )
            STUDIO_CHAPTERS.forEachIndexed { idx, title ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${idx + 1}. $title",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}

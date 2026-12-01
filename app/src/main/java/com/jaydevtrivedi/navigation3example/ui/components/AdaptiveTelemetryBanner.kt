package com.jaydevtrivedi.navigation3example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewSidebar
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jaydevtrivedi.navigation3example.adaptive.AdaptiveDiagnosticSnapshot
import com.jaydevtrivedi.navigation3example.adaptive.FoldPostureKind
import com.jaydevtrivedi.navigation3example.adaptive.NavSuiteOverride
import com.jaydevtrivedi.navigation3example.adaptive.PostureSimulation

/**
 * Self-descriptive live diagnostic banner shown across all screens so any viewer or screenshot
 * immediately identifies:
 * 1. Exact Orientation + Window Dimensions (`dp`)
 * 2. WindowSizeClass V2 Width & Height Tiers (Compact / Medium / Expanded / Large / Extra-Large)
 * 3. Foldable Posture (`Flat`, `Tabletop`, `Book`, `Dual-Screen Hinge`)
 * 4. Active Material 3 Expressive Navigation Component + Why Google chose it
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdaptiveTelemetryBanner(
    snapshot: AdaptiveDiagnosticSnapshot,
    activeSceneDescription: String,
    onNavOverrideChange: (NavSuiteOverride) -> Unit,
    onPostureSimulationChange: (PostureSimulation) -> Unit,
    currentPostureSimulation: PostureSimulation,
    modifier: Modifier = Modifier,
    initiallyExpandedControls: Boolean = false,
) {
    var controlsExpanded by rememberSaveable(initiallyExpandedControls) {
        mutableStateOf(initiallyExpandedControls)
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snapshot.headlineIdentity,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Nav: ${snapshot.activeNavComponentTitle}  •  Scene: $activeSceneDescription",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                AdaptivePlainTooltip(
                    tooltipText = if (controlsExpanded) {
                        "Collapse Adaptive Inspector Controls"
                    } else {
                        "Expand Adaptive Inspector & Posture Simulator"
                    },
                ) {
                    IconButton(
                        onClick = { controlsExpanded = !controlsExpanded },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (controlsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (controlsExpanded) {
                                "Collapse Adaptive Inspector Controls"
                            } else {
                                "Expand Adaptive Inspector Controls"
                            },
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TelemetryBadge(
                    icon = Icons.Default.ScreenRotation,
                    text = "${snapshot.orientationTitle} • ${snapshot.dimensionsBadge}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                TelemetryBadge(
                    icon = Icons.Default.Tune,
                    text = "W:${snapshot.widthTier.rangeText} | H:${snapshot.heightTier.rangeText}",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                TelemetryBadge(
                    icon = Icons.Default.DevicesFold,
                    text = buildString {
                        append(snapshot.postureKind.badgeText)
                        if (snapshot.isSimulatedPosture) append(" [SIM]")
                    },
                    containerColor = if (snapshot.postureKind != FoldPostureKind.FLAT) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (snapshot.postureKind != FoldPostureKind.FLAT) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                TelemetryBadge(
                    icon = Icons.AutoMirrored.Filled.ViewSidebar,
                    text = "Max Panes: ${snapshot.recommendedMaxPanes} (${snapshot.widthTier.typicalDevices})",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = snapshot.whyThisLayoutExplanation,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AnimatedVisibility(visible = controlsExpanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    HorizontalDivider()
                    Text(
                        text = "Override Navigation Component (Compare M3 Expressive vs Legacy):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        NavSuiteOverride.entries.forEach { option ->
                            FilterChip(
                                selected = snapshot.navOverride == option,
                                onClick = { onNavOverrideChange(option) },
                                label = { Text(option.shortLabel, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }

                    Text(
                        text = "Foldable Posture Simulator (Test Tabletop & Book on Any Screen):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PostureSimulation.entries.forEach { sim ->
                            FilterChip(
                                selected = currentPostureSimulation == sim,
                                onClick = { onPostureSimulationChange(sim) },
                                label = { Text(sim.label, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryBadge(
    icon: ImageVector,
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(containerColor, RoundedCornerShape(8.dp))
            .border(0.5.dp, contentColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
        )
    }
}

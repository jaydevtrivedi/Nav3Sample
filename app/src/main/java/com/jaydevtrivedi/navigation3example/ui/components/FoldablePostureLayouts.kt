package com.jaydevtrivedi.navigation3example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Foldable **Tabletop** layout (`FoldingFeature.State.HALF_OPENED` + `Orientation.HORIZONTAL`).
 *
 * ### Why `coordinates.windowToLocal(...)` Instead of a Hardcoded `weight(0.5f)` Split?
 * `FoldingFeature.bounds` from Jetpack WindowManager is reported in **Activity Window coordinates**.
 * Inside a real app, status bars, top app bars, our `AdaptiveTelemetryBanner`, or bottom
 * `ShortNavigationBar` shift the Y-origin of this composable! If you split `50% / 50%`, the UI seam
 * will miss the physical crease by 60–140dp. Converting `hingeBoundsInWindowPx` via
 * `coordinates.windowToLocal(...)` inside `Modifier.onGloballyPositioned` aligns the top viewing
 * stage and bottom touch deck pixel-accurately around the real physical fold.
 *
 * Official Google References:
 * - Make your app fold aware: https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/make-your-app-fold-aware
 * - Learn about foldables & postures: https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/learn-about-foldables
 */
@Composable
fun TabletopSplitContainer(
    hingeBoundsInWindowPx: Rect?,
    isHingeOccluding: Boolean,
    uprightTopViewingContent: @Composable () -> Unit,
    flatBottomControlsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var localHingeTopPx by remember { mutableFloatStateOf(-1f) }
    var localHingeBottomPx by remember { mutableFloatStateOf(-1f) }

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
    ) {
        val totalHeightDp = maxHeight
        val fallbackTopDp = totalHeightDp * 0.48f
        val topPaneHeightDp = if (localHingeTopPx > 40f) {
            with(density) { localHingeTopPx.toDp() }.coerceIn(120.dp, totalHeightDp - 140.dp)
        } else {
            fallbackTopDp
        }
        val rawHingeThicknessDp = if (localHingeBottomPx > localHingeTopPx) {
            with(density) { (localHingeBottomPx - localHingeTopPx).toDp() }
        } else {
            24.dp
        }
        val hingeStripHeightDp = rawHingeThicknessDp.coerceAtLeast(24.dp)

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topPaneHeightDp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                uprightTopViewingContent()
            }

            HingeCreaseIndicator(
                label = buildString {
                    append("PHYSICAL HORIZONTAL HINGE CREASE • TABLETOP SPLIT")
                    if (isHingeOccluding) append(" • OCCLUDING")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(hingeStripHeightDp),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                flatBottomControlsContent()
            }
        }
    }
}

/**
 * Foldable Book posture layout (`HALF_OPENED` + `VERTICAL` hinge).
 *
 * Translates vertical hinge bounds into local X coordinates so the left and right pages
 * never place interactive buttons or text across the physical vertical fold.
 */
@Composable
fun BookPostureDualPageContainer(
    hingeBoundsInWindowPx: Rect?,
    leftPageContent: @Composable () -> Unit,
    rightPageContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var localHingeLeftPx by remember { mutableFloatStateOf(-1f) }
    var localHingeRightPx by remember { mutableFloatStateOf(-1f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                if (hingeBoundsInWindowPx != null) {
                    localHingeLeftPx = coordinates.windowToLocal(
                        Offset(hingeBoundsInWindowPx.left, 0f),
                    ).x
                    localHingeRightPx = coordinates.windowToLocal(
                        Offset(hingeBoundsInWindowPx.right, 0f),
                    ).x
                }
            },
    ) {
        val totalWidthDp = maxWidth
        val leftWidthDp = if (localHingeLeftPx > 80f) {
            with(density) { localHingeLeftPx.toDp() }.coerceIn(180.dp, totalWidthDp - 200.dp)
        } else {
            (totalWidthDp - 24.dp) * 0.5f
        }
        val hingeWidthDp = if (localHingeRightPx > localHingeLeftPx) {
            with(density) { (localHingeRightPx - localHingeLeftPx).toDp() }.coerceAtLeast(20.dp)
        } else {
            20.dp
        }

        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .width(leftWidthDp)
                    .fillMaxHeight()
                    .padding(12.dp),
            ) {
                leftPageContent()
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(hingeWidthDp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)),
            ) {
                Spacer(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight(0.85f)
                        .background(
                            MaterialTheme.colorScheme.tertiary,
                            RoundedCornerShape(2.dp),
                        ),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(12.dp),
            ) {
                rightPageContent()
            }
        }
    }
}

@Composable
private fun HingeCreaseIndicator(
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 12.dp),
    ) {
        Text(
            text = "══  $label  ══",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

package com.jaydevtrivedi.navigation3example.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Reusable Material 3 tooltip wrapper for icon-only actions, primary FABs, and rail toggles.
 * Supports mouse/trackpad hover, stylus hover, keyboard focus, and touch long-press without
 * leaking experimental Material 3 types to callers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptivePlainTooltip(
    tooltipText: String,
    modifier: Modifier = Modifier,
    placeAbove: Boolean = true,
    content: @Composable () -> Unit,
) {
    val anchorPosition = if (placeAbove) {
        TooltipAnchorPosition.Above
    } else {
        TooltipAnchorPosition.Below
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = anchorPosition,
        ),
        tooltip = {
            PlainTooltip {
                Text(text = tooltipText)
            }
        },
        state = rememberTooltipState(),
        modifier = modifier,
        content = content,
    )
}

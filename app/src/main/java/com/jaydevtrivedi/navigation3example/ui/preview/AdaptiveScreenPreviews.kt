package com.jaydevtrivedi.navigation3example.ui.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jaydevtrivedi.navigation3example.adaptive.NavSuiteOverride
import com.jaydevtrivedi.navigation3example.adaptive.PostureSimulation
import com.jaydevtrivedi.navigation3example.adaptive.rememberAdaptiveDiagnosticSnapshot
import com.jaydevtrivedi.navigation3example.navigation.ArchitectureSummaryDialogRoute
import com.jaydevtrivedi.navigation3example.navigation.ExploreGridRoute
import com.jaydevtrivedi.navigation3example.navigation.InboxDetailRoute
import com.jaydevtrivedi.navigation3example.navigation.InboxListRoute
import com.jaydevtrivedi.navigation3example.navigation.LabSettingsRoute
import com.jaydevtrivedi.navigation3example.navigation.SenderProfileExtraRoute
import com.jaydevtrivedi.navigation3example.navigation.StudioMainRoute
import com.jaydevtrivedi.navigation3example.navigation.StudioQueueSupportingRoute
import com.jaydevtrivedi.navigation3example.ui.AdaptiveNavigationDemoApp
import com.jaydevtrivedi.navigation3example.ui.screens.lab.ArchitectureSummaryDialogContent
import com.jaydevtrivedi.navigation3example.ui.theme.Navigation3ExampleTheme

/**
 * Reusable Multipreview annotation covering all major Android form factors and orientations.
 */
@Preview(name = "1. Phone Portrait (411x891)", device = Devices.PHONE, showBackground = true)
@Preview(
    name = "2. Phone Landscape (891x411)",
    device = "spec:width=891dp,height=411dp,dpi=420",
    showBackground = true,
)
@Preview(name = "3. Foldable Unfolded (673x841)", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "4. Tablet Landscape (1280x800)", device = Devices.TABLET, showBackground = true)
@Preview(
    name = "5. Desktop Extra-Large (1640x960)",
    device = "spec:width=1640dp,height=960dp,dpi=320",
    showBackground = true,
)
annotation class FormFactorPreviews

@FormFactorPreviews
@Composable
fun AllFormFactorsInboxMultiPreview() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = InboxListRoute,
            initialBackStackOverrides = mapOf(
                InboxListRoute to listOf(InboxListRoute, InboxDetailRoute("m3-expressive")),
            ),
        )
    }
}

@Preview(
    name = "01 • Inbox • Phone Portrait (412x915dp • ShortNavigationBar Vertical • 1-Pane)",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview01_Inbox_PhonePortrait_CompactBar() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = InboxListRoute,
        )
    }
}

@Preview(
    name = "02 • Inbox • Phone Landscape (915x412dp • Collapsed Side Rail + 2-Pane Split)",
    device = "spec:width=915dp,height=412dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview02_Inbox_PhoneLandscape_SideRail() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = InboxListRoute,
            initialBackStackOverrides = mapOf(
                InboxListRoute to listOf(InboxListRoute, InboxDetailRoute("m3-expressive")),
            ),
        )
    }
}

@Preview(
    name = "03 • Inbox • Unfolded Foldable Portrait (673x841dp • Medium Width • Rail + 1-Pane)",
    device = "spec:width=673dp,height=841dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview03_Inbox_FoldableUnfolded_MediumPortrait() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = InboxListRoute,
        )
    }
}

@Preview(
    name = "03b • Inbox • Unfolded Foldable Landscape (860x680dp • Expanded Width • 2-Pane Placeholder)",
    device = "spec:width=860dp,height=680dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview03b_Inbox_FoldableLandscape_Placeholder() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = InboxListRoute,
        )
    }
}

@Preview(
    name = "04 • Inbox • Desktop Extra-Large (1640x960dp • Expanded Rail + 3 Simultaneous Panes)",
    device = "spec:width=1640dp,height=960dp,dpi=320",
    showBackground = true,
)
@Composable
fun Preview04_Inbox_DesktopXL_ThreePanes() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = InboxListRoute,
            initialBackStackOverrides = mapOf(
                InboxListRoute to listOf(
                    InboxListRoute,
                    InboxDetailRoute("nav3-scenes"),
                    SenderProfileExtraRoute("Android Architecture Team", "Navigation 3 Maintainer"),
                ),
            ),
        )
    }
}

@Preview(
    name = "05 • Studio • Foldable Tabletop Posture (841x673dp • Horizontal Hinge + Bottom Horizontal Bar)",
    device = "spec:width=841dp,height=673dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview05_Studio_FoldableTabletop() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = StudioMainRoute,
            initialPostureSimulation = PostureSimulation.SIMULATE_TABLETOP,
        )
    }
}

@Preview(
    name = "06 • Studio • Foldable Book Posture (841x673dp • Vertical Hinge Dual Pages)",
    device = "spec:width=841dp,height=673dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview06_Studio_FoldableBook() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = StudioMainRoute,
            initialPostureSimulation = PostureSimulation.SIMULATE_BOOK,
        )
    }
}

@Preview(
    name = "07 • Studio • Tablet Supporting Pane (1100x760dp • Main + Supporting Chapters)",
    device = "spec:width=1100dp,height=760dp,dpi=320",
    showBackground = true,
)
@Composable
fun Preview07_Studio_TabletSupportingPane() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = StudioMainRoute,
            initialBackStackOverrides = mapOf(
                StudioMainRoute to listOf(StudioMainRoute, StudioQueueSupportingRoute),
            ),
        )
    }
}

@Preview(
    name = "08 • Explore • Phone Portrait vs Tablet Adaptive Grid (412x915dp)",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview08_Explore_PhonePortrait_Grid() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = ExploreGridRoute,
        )
    }
}

@Preview(
    name = "09 • Explore • Large Tablet Landscape (1280x800dp • Multi-Column Grid + Expanded Rail)",
    device = "spec:width=1280dp,height=800dp,dpi=320",
    showBackground = true,
)
@Composable
fun Preview09_Explore_TabletLarge_Grid() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = ExploreGridRoute,
        )
    }
}

@Preview(
    name = "10 • State Lab • Wide Tablet Anti-Stretch (1280x800dp • Bounded 640dp Container + Inspector Open)",
    device = "spec:width=1280dp,height=800dp,dpi=320",
    showBackground = true,
)
@Composable
fun Preview10_Lab_WideScreen_AntiStretch() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = LabSettingsRoute,
            initiallyExpandedInspector = true,
        )
    }
}

@Preview(
    name = "11 • State Lab • Legacy PermanentDrawer Comparison + DialogScene (1280x800dp)",
    device = "spec:width=1280dp,height=800dp,dpi=320",
    showBackground = true,
)
@Composable
fun Preview11_Lab_LegacyDrawer_And_DialogScene() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = LabSettingsRoute,
            initialNavOverride = NavSuiteOverride.LEGACY_DRAWER,
            initialBackStackOverrides = mapOf(
                LabSettingsRoute to listOf(LabSettingsRoute, ArchitectureSummaryDialogRoute),
            ),
        )
    }
}

@Preview(
    name = "12 • Studio • Phone Portrait Flat (412x915dp • Compact Bar + Single-Pane Stage)",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview12_Studio_PhonePortrait_Flat() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = StudioMainRoute,
        )
    }
}

@Preview(
    name = "13 • State Lab • Phone Portrait (412x915dp • Compact Form + ShortNavigationBar)",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview13_Lab_PhonePortrait() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = LabSettingsRoute,
        )
    }
}

@Preview(
    name = "14 • Studio • Phone Portrait Immersive Mode (412x915dp • NavigationSuiteScaffoldState.hide())",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
)
@Composable
fun Preview14_Studio_PhonePortrait_ImmersiveHiddenNav() {
    Navigation3ExampleTheme(dynamicColor = false) {
        AdaptiveNavigationDemoApp(
            initialStartRoute = StudioMainRoute,
            initialImmersiveRequested = true,
        )
    }
}

@Preview(
    name = "15 • Navigation 3 DialogScene Destination Card (800x480dp)",
    device = "spec:width=800dp,height=480dp,dpi=320",
    showBackground = true,
)
@Composable
fun Preview15_DialogScene_ArchitectureSummary() {
    Navigation3ExampleTheme(dynamicColor = false) {
        val snapshot = rememberAdaptiveDiagnosticSnapshot()
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
            ArchitectureSummaryDialogContent(
                snapshot = snapshot,
                onDismiss = {},
            )
        }
    }
}

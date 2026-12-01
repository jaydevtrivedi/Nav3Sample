package com.jaydevtrivedi.navigation3example.ui.screens.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.jaydevtrivedi.navigation3example.adaptive.AdaptiveDiagnosticSnapshot
import com.jaydevtrivedi.navigation3example.ui.screens.inbox.PaneSelfDescriptiveCallout

/**
 * **Tab 4 — State Survival, Bounded Anti-Stretch Single-Pane & `DialogSceneStrategy` Lab.**
 *
 * ### Google Recommendations Implemented Here:
 * 1. **Anti-Stretch Maximum Width (`Modifier.widthIn(max = 640.dp)` centered in `Box`):**
 *    Google Play's **Large Screen App Quality Guidelines** flag single-column forms, switches, and
 *    text inputs that stretch edge-to-edge across 1280dp+ windows (separating labels from toggles by
 *    over 1000dp!). Capping single-pane utility screens at `640.dp` preserves readability and fast
 *    pointer/eye travel while keeping balanced margins.
 *    Ref: https://developer.android.com/docs/quality-guidelines/large-screen-app-quality
 * 2. **Zero-Lock Configuration Survival (`rememberSaveable` + Navigation 3 Decorators):**
 *    Demonstrates Android 17 (API 37) compliance where Activity recreation on rotation/fold/resize
 *    preserves counters, draft text, and switches without `android:configChanges` hacks.
 * 3. **First-Class Modal Destinations (`DialogSceneStrategy.dialog()`):**
 *    Launches `ArchitectureSummaryDialogRoute` onto the Navigation 3 back stack rather than holding
 *    transient local boolean state, so dialogs survive rotation and participate in Predictive Back.
 *    Ref: https://developer.android.com/guide/navigation/navigation-3/recipes/dialog
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabStateAndAntiStretchScreen(
    snapshot: AdaptiveDiagnosticSnapshot,
    onOpenArchitectureDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var rotationSurvivalCounter by rememberSaveable { mutableIntStateOf(0) }
    var draftNote by rememberSaveable {
        mutableStateOf("Rotate portrait ↔ landscape or fold/unfold—this text survives!")
    }
    var verifyEdgeToEdgeCheck by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "State Lab • BOUNDED SINGLE-PANE (Max 640dp)",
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
            )
        },
    ) { innerPadding ->
        // Android 17 Play Adaptive Quality Rule:
        // Never stretch single-column forms edge-to-edge on wide screens—center with widthIn(max = 640.dp)!
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PaneSelfDescriptiveCallout(
                    paneBadge = "ANTI-STRETCH SINGLE-PANE • widthIn(max = 640.dp) in ${snapshot.widthDp}dp Window",
                    explanation = if (snapshot.widthDp > 660) {
                        "Window is ${snapshot.widthDp}dp wide, so this form intentionally caps its width at 640dp with balanced margins instead of stretching switches & text fields awkwardly across ${snapshot.widthDp}dp!"
                    } else {
                        "Window is ${snapshot.widthDp}dp (<640dp), so this container fills the compact width naturally. Widen the window to ≥700dp to see automatic max-width centering!"
                    },
                )

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "1. Configuration Change & Process Death Survival",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "No android:configChanges or screenOrientation locks are used in AndroidManifest.xml (mandatory on Android 17 API 37). State is preserved via rememberSaveable + Navigation 3 SaveableStateHolderNavEntryDecorator.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FilledTonalButton(onClick = { rotationSurvivalCounter++ }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Increment Counter: $rotationSurvivalCounter")
                            }
                        }

                        OutlinedTextField(
                            value = draftNote,
                            onValueChange = { draftNote = it },
                            label = { Text("Saveable Draft Note") },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Saveable Toggle State",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = verifyEdgeToEdgeCheck,
                                onCheckedChange = { verifyEdgeToEdgeCheck = it },
                            )
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Keyboard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "2. Hardware Keyboard Shortcuts & DialogSceneStrategy",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "• Ctrl+1..4 : Switch Inbox / Studio / Explore / State Lab\n• Ctrl+F : Jump to Explore & focus search field\n• Esc : Exit immersive mode or dismiss DialogScene",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Button(
                            onClick = dropUnlessResumed(block = onOpenArchitectureDialog),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Open Navigation 3 DialogScene Destination")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArchitectureSummaryDialogContent(
    snapshot: AdaptiveDiagnosticSnapshot,
    onDismiss: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 6.dp,
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Navigation 3 DialogSceneStrategy",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Active Window: ${snapshot.orientationTitle} • ${snapshot.dimensionsBadge} (${snapshot.widthTier.title})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            HorizontalDivider()
            Text(
                text = "This modal dialog is a first-class @Serializable NavKey on the back stack using DialogSceneStrategy.dialog()! Rotating the screen or folding the device keeps this dialog open without losing underlying multi-pane state.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(onClick = onDismiss) {
                    Text("Close Dialog (or press Esc / Back)")
                }
            }
        }
    }
}

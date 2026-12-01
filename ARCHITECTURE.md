# Adaptive Navigation & Jetpack Navigation 3 — Architecture Guide

This repository (**Navigation3Example**) is an educational, production-grade Android Compose reference app demonstrating:
- **Material 3 Expressive Adaptive Navigation** (`ShortNavigationBarCompact`, `ShortNavigationBarMedium`, `WideNavigationRailCollapsed`, `WideNavigationRailExpanded`, plus side-by-side comparison with legacy `PermanentDrawerSheet`)
- **Jetpack Navigation 3 (`1.2.2`)** with 4 independent saveable multi-backstacks and chained `SceneStrategy` (`DialogSceneStrategy` → `ListDetailSceneStrategy` → `SupportingPaneSceneStrategy`)
- **Portrait vs. Landscape Ergonomics** (automatic bottom bar ↔ leading side rail transitions on `<480dp` compact height)
- **Foldable Postures** (`Tabletop` horizontal hinge & `Book` vertical hinge with `windowToLocal` coordinate math)
- **Android 17 (API 37) Large-Screen & Desktop Best Practices** (`BREAKPOINTS_V2` `1200dp`/`1600dp` tiers, `widthIn(max = 640.dp)` anti-stretch containers, `GridCells.Adaptive`, `WindowInsetsRulers.Ime`, tooltips, and `Ctrl+1..4` / `Ctrl+F` / `Esc` hardware keyboard shortcuts)

Every screen renders **self-descriptive live telemetry** showing exact `widthDp × heightDp`, orientation, `WindowSizeClass` V2 tier, foldable posture, active navigation component, and active Navigation 3 scene/pane role.

> **Looking for the code-by-code walkthrough & official Google documentation links?**
> Read [**NAVIGATION3_IMPLEMENTATION_GUIDE.md**](NAVIGATION3_IMPLEMENTATION_GUIDE.md) for a detailed breakdown of every Kotlin file, why each Navigation 3 & Material 3 Expressive API was chosen, and curated official Android Developers & Material Design 3 links.

---

## 1. System Architecture

```mermaid
flowchart TD
    WM["WindowManager + LocalWindowInfo"] --> WAI["currentWindowAdaptiveInfoV2() + collectFoldingFeaturesAsState()"]
    WAI --> SNAP["AdaptiveDiagnosticSnapshot"]
    SNAP --> CHROME["NavigationSuiteScaffold (M3 Expressive)"]
    SNAP --> DIR["PaneScaffoldDirective (1, 2, or 3 Partitions)"]

    CHROME --> BAR_V["ShortNavigationBarCompact (<600dp Portrait)"]
    CHROME --> BAR_H["ShortNavigationBarMedium (Tabletop Hinge)"]
    CHROME --> RAIL_C["WideNavigationRailCollapsed (<480dpH Landscape & 600-1199dpW)"]
    CHROME --> RAIL_E["WideNavigationRailExpanded (>=1200dpW Large/XL or User Toggle)"]
    CHROME --> LEGACY["PermanentDrawerSheet (Inspector Comparison Mode)"]

    NAVSTATE["NavigationState (4 Independent Saveable NavBackStacks)"] --> NAV["Navigator (Intent Handler + Reselect SharedFlow)"]
    NAVSTATE --> ENTRIES["Decorated NavEntries (SaveableStateHolder + ViewModelStore)"]
    DIR --> SCENES["Chained SceneStrategies: Dialog -> ListDetail -> SupportingPane -> SinglePane"]
    ENTRIES --> NAVDISPLAY["NavDisplay"]
    SCENES --> NAVDISPLAY
```

### Package & File Map

- `MainActivity.kt` — Edge-to-edge configuration, translucent 3-button nav contrast (`isNavigationBarContrastEnforced = false`), and system keyboard shortcut helper (`onProvideKeyboardShortcuts`).
- `adaptive/AdaptiveDiagnosticSnapshot.kt` — Computes live `widthDp × heightDp`, orientation, 5-tier `WindowSizeClass` V2 (`COMPACT`, `MEDIUM`, `EXPANDED`, `LARGE`, `EXTRA_LARGE`), `FoldingFeature` posture + simulation, `PaneScaffoldDirective` max panes, and `NavigationSuiteType`.
- `navigation/AppRoutes.kt` — `@Serializable` `NavKey` destinations and `TopLevelDestination` metadata.
- `navigation/NavigationState.kt` — Multi-backstack holder using `rememberNavBackStack`, `rememberSerializable`, `rememberSaveableStateHolderNavEntryDecorator`, and `rememberViewModelStoreNavEntryDecorator`.
- `navigation/Navigator.kt` — Navigation intents, smart detail replacement in multi-pane mode, tab reselection `SharedFlow<NavKey>`, and back-stack popping.
- `ui/AdaptiveAppScaffold.kt` — Root `NavigationSuiteScaffold` + `NavDisplay` + chained `SceneStrategy` + rail expand toggle + immersive nav hiding.
- `ui/components/FoldablePostureLayouts.kt` — `TabletopSplitContainer` & `BookPostureDualPageContainer` using `coordinates.windowToLocal(...)`.
- `ui/components/AdaptiveTelemetryBanner.kt` — Persistent self-descriptive header strip + expandable override/posture simulator.
- `ui/screens/inbox/InboxScreens.kt` — Tab 1: 1/2/3-pane `ListDetailSceneStrategy` demo (`listPane`, `detailPlaceholder`, `detailPane` hiding Back arrow when co-planar, `extraPane`).
- `ui/screens/studio/StudioScreens.kt` — Tab 2: `SupportingPaneSceneStrategy` + Foldable `Tabletop`/`Book` posture splits + compact immersive nav hiding.
- `ui/screens/explore/ExploreScreens.kt` — Tab 3: `LazyVerticalGrid(GridCells.Adaptive(185.dp))` + `enterAlwaysScrollBehavior` + IME inset fitting.
- `ui/screens/lab/LabScreens.kt` — Tab 4: `widthIn(max = 640.dp)` anti-stretch form + `rememberSaveable` survival tests + `DialogSceneStrategy` trigger.
- `ui/preview/AdaptiveScreenPreviews.kt` — `@FormFactorPreviews` + 16 self-descriptive Compose Previews (`Preview01`..`Preview15`).

---

## 2. Adaptive Navigation Decision Matrix (2025–2026 Google Guidance)

| Form Factor & Orientation | Window Dimensions | `WindowSizeClass` V2 Tier | Active Navigation Chrome | Max Horizontal Panes | Why Google Recommends This |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Phone Portrait / Fold Cover** | `< 600dp` W, `≥ 480dp` H (`411×914dp`) | `COMPACT` W • `EXPANDED` H | `ShortNavigationBarCompact` (Bottom Vertical) | **1 Pane** | Ergonomic thumb arc for one-handed portrait grip. |
| **Phone Portrait (Immersive Media)** | `< 600dp` W + Fullscreen Media | `COMPACT` W | **Hidden** (`NavigationSuiteScaffoldState.hide()`) | **1 Pane** | Maximizes fullscreen media on small viewports; auto-shows when resized `≥ 600dp`. |
| **Phone Landscape** | `≥ 600dp` W, `< 480dp` H (`914×411dp`) | `EXPANDED` W • `COMPACT` H | `WideNavigationRailCollapsed` (Start Side) | **2 Panes** (`≥ 840dp` W) | Preserves scarce vertical height (`< 480dp`) while placing destinations under left thumb. |
| **Unfolded Foldable Portrait** | `600–839dp` W (`672×840dp`) | `MEDIUM` W • `MEDIUM` H | `WideNavigationRailCollapsed` (Start Side) | **1 Spacious Pane** | Side rail fits two-handed posture without cramping dual columns below `840dp`. |
| **Unfolded Foldable Landscape / Tablet** | `840–1199dp` W (`859×680dp`, `1100×760dp`) | `EXPANDED` W • `MEDIUM` H | `WideNavigationRailCollapsed` (User-expandable) | **2 Panes** | Unlocks comfortable side-by-side `ListDetailScene` & `SupportingPaneScene`. |
| **Foldable Tabletop (H-Hinge)** | Half-opened Horizontal Hinge (`840×672dp`) | `EXPANDED` W • `Tabletop` | `ShortNavigationBarMedium` (Bottom Horizontal) | **Top Stage + Bottom Controls** | Keeps interactive navigation and transport controls on the flat desk surface below the crease. |
| **Foldable Book (V-Hinge)** | Half-opened Vertical Hinge (`840×672dp`) | `EXPANDED` W • `Book` | `WideNavigationRailCollapsed` (Start Side) | **2 Pages** (Left + Right) | Splits stage and controls cleanly around the physical vertical crease. |
| **Large Tablet / Trifold** | `1200–1599dp` W (`1280×800dp`) | `LARGE` W (`BREAKPOINTS_V2`) | `WideNavigationRailExpanded` (Auto-Expanded) | **Up to 3 Panes** | Replaces legacy `PermanentNavigationDrawer` with smooth inline rail expansion. |
| **Desktop / External Monitor** | `≥ 1600dp` W (`1640×960dp`) | `EXTRA_LARGE` W (`BREAKPOINTS_V2`) | `WideNavigationRailExpanded` (Auto-Expanded) | **3 Simultaneous Panes** | Displays `List + Detail + Extra` panes simultaneously with keyboard shortcut support. |

---

## 3. Complete Visual Gallery (All Orientations, Sizes & Postures)

### 3.1 Inbox (`ListDetailSceneStrategy`: 1-Pane → 2-Pane → Placeholder → 3-Pane)

| 01 • Phone Portrait (`411×914dp`) | 02 • Phone Landscape (`914×411dp`) |
| :---: | :---: |
| ![01 Inbox Phone Portrait](docs/screenshots/01_inbox_phone_portrait_compact_bar.png) | ![02 Inbox Phone Landscape](docs/screenshots/02_inbox_phone_landscape_side_rail_2pane.png) |
| **`ShortNavigationBarCompact` + 1-Pane Stack** | **`WideNavigationRailCollapsed` + 2-Pane Split (Detail Back Arrow Hidden)** |

| 03 • Foldable Portrait (`672×840dp`) | 04 • Foldable Landscape (`859×680dp`) |
| :---: | :---: |
| ![03 Inbox Foldable Portrait](docs/screenshots/03_inbox_foldable_portrait_medium_rail.png) | ![04 Inbox Foldable Landscape Placeholder](docs/screenshots/04_inbox_foldable_landscape_2pane_placeholder.png) |
| **`MEDIUM WIDTH`: Collapsed Rail + Spacious 1-Pane List** | **`EXPANDED WIDTH`: Collapsed Rail + 2-Pane `detailPlaceholder`** |

#### 05 • Desktop Extra-Large (`1640×960dp` — Auto-Expanded Rail + 3 Simultaneous Panes: List + Detail + Author Extra)
![05 Inbox Desktop XL 3-Pane](docs/screenshots/05_inbox_desktop_xl_3pane_expanded_rail.png)

---

### 3.2 Studio (Foldable `Tabletop` & `Book` Hinges, Immersive Nav Hiding & `SupportingPaneScene`)

| 06 • Phone Portrait Flat (`411×914dp`) | 07 • Phone Portrait Immersive (`411×914dp`) |
| :---: | :---: |
| ![06 Studio Phone Portrait Flat](docs/screenshots/06_studio_phone_portrait_flat.png) | ![07 Studio Phone Portrait Immersive](docs/screenshots/07_studio_phone_portrait_immersive_hidden_nav.png) |
| **Standard Compact Bar + Flat Stage** | **Bottom Bar Hidden via `NavigationSuiteScaffoldState.hide()`** |

| 08 • Foldable Tabletop (`840×672dp`) | 09 • Foldable Book (`840×672dp`) |
| :---: | :---: |
| ![08 Studio Foldable Tabletop](docs/screenshots/08_studio_foldable_tabletop_horizontal_hinge.png) | ![09 Studio Foldable Book](docs/screenshots/09_studio_foldable_book_vertical_hinge.png) |
| **Horizontal Hinge + `ShortNavigationBarMedium` on Flat Bottom Half** | **Vertical Hinge Dual Pages (`windowToLocal` Crease Avoidance)** |

#### 10 • Tablet Landscape `SupportingPaneSceneStrategy` (`1100×760dp` — Main Stage + Supporting Chapters Queue)
![10 Studio Tablet Supporting Pane](docs/screenshots/10_studio_tablet_supporting_pane.png)

---

### 3.3 Explore (`GridCells.Adaptive(185.dp)` Scaling & Scroll-Hiding App Bar)

| 11 • Phone Portrait 2-Column Grid (`411×914dp`) | 12 • Large Tablet 6-Column Grid + Expanded Rail (`1280×800dp`) |
| :---: | :---: |
| ![11 Explore Phone Portrait](docs/screenshots/11_explore_phone_portrait_2col_grid.png) | ![12 Explore Tablet Large](docs/screenshots/12_explore_tablet_large_6col_grid_expanded_rail.png) |

---

### 3.4 State Lab (Anti-Stretch `640dp` Cap, Telemetry Inspector, Legacy Drawer & `DialogScene`)

| 13 • Phone Portrait (`411×914dp`) | 14 • Large Tablet Bounded `640dp` + Inspector (`1280×800dp`) |
| :---: | :---: |
| ![13 Lab Phone Portrait](docs/screenshots/13_lab_phone_portrait_compact.png) | ![14 Lab Wide Screen Anti-Stretch](docs/screenshots/14_lab_tablet_large_640dp_antistretch_inspector.png) |

| 15 • Legacy `PermanentDrawerSheet` Comparison (`1280×800dp`) | 16 • Navigation 3 `DialogSceneStrategy` Card |
| :---: | :---: |
| ![15 Lab Legacy Drawer](docs/screenshots/15_lab_legacy_permanent_drawer_comparison.png) | ![16 Navigation 3 DialogScene](docs/screenshots/16_nav3_dialog_scene_destination.png) |

---

## 4. Deep Dive: Key Engineering Patterns

### 4.1 Why Material 3 Expressive Replaced `NavigationDrawer` with `WideNavigationRail`
Legacy `PermanentNavigationDrawer` was a completely separate container from `NavigationRail`, causing layout discontinuities when resizing across `1200dp` or toggling destination labels. In **Material 3 Expressive (`material3:1.5.0`)**:
- `WideNavigationRailCollapsed` and `WideNavigationRailExpanded` are two states of the **same component**, enabling smooth in-place expansion and collapse via the rail's top menu button or automatically at `LARGE (≥ 1200dp)` / `EXTRA_LARGE (≥ 1600dp)` widths.
- For phone portrait (`< 600dp` width), `ShortNavigationBarCompact` uses vertical icon+label items, while foldable **Tabletop** posture switches to `ShortNavigationBarMedium` (horizontal inline items) on the flat desk half.
- Legacy `NavigationSuiteType.NavigationDrawer` (`PermanentDrawerSheet`) remains available inside the app's **Telemetry Inspector Override** for side-by-side educational comparison (see Screenshot #15).

### 4.2 Jetpack Navigation 3 Multi-Backstack & "Exit Through Home"
Unlike Navigation 2's opaque internal back stack, **Navigation 3** gives direct state ownership over `NavBackStack<NavKey>` lists:
- **4 Independent Saveable Stacks:** `NavigationState.kt` creates one `rememberNavBackStack` per top-level tab (`Inbox`, `Studio`, `Explore`, `State Lab`) and persists `topLevelRoute` via `rememberSerializable(serializer = NavKeySerializer())`.
- **Entry-Scoped State & ViewModels:** `rememberDecoratedNavEntries` attaches `rememberSaveableStateHolderNavEntryDecorator()` and `rememberViewModelStoreNavEntryDecorator()` so every entry preserves scroll offsets, form inputs, and `ViewModel` lifecycles across rotation, folding, and tab switches.
- **Canonical Back Unwinding:** When viewing a non-start tab (e.g. `Studio`), `toDecoratedEntries` concatenates `[Inbox stack] + [Studio stack]`. Pressing System Back unwinds `Studio`, returns to `Inbox`, and exits the Activity from the root of `Inbox`.
- **Smart Detail Replacement:** `Navigator.navigateToInboxDetail(...)` replaces the active `InboxDetailRoute` when clicking different threads in multi-pane mode so back-stack history doesn't accumulate redundant sibling detail entries.

### 4.3 Chained Adaptive `SceneStrategy` Pipeline
`AdaptiveAppScaffold.kt` composes four scene behaviors into a single `NavDisplay`:
```kotlin
sceneStrategy = dialogStrategy then listDetailStrategy then supportingPaneStrategy
```
1. **`DialogSceneStrategy`:** Renders `ArchitectureSummaryDialogRoute` as a modal overlay without tearing down multi-pane state underneath.
2. **`ListDetailSceneStrategy`:** Consumes `listPane(detailPlaceholder = ...)`, `detailPane()`, and `extraPane()` metadata in Inbox. Detail screens automatically hide their `TopAppBar` Back arrow whenever `snapshot.supportsSideBySidePanes` is `true`.
3. **`SupportingPaneSceneStrategy`:** Consumes `mainPane()` and `supportingPane()` metadata in Studio for a 70/30 main stage + chapter queue split on wide screens, collapsing cleanly into a 1-pane stack on phones.

### 4.4 Pixel-Accurate Foldable Hinge Geometry (`windowToLocal`)
Splitting a foldable screen `50% / 50%` breaks whenever a side `WideNavigationRail`, status bar, or top banner offsets your composable! In `FoldablePostureLayouts.kt`, `TabletopSplitContainer` and `BookPostureDualPageContainer` measure their own bounds via `Modifier.onGloballyPositioned` and translate `FoldingFeature.bounds` from window coordinates into local coordinates:
```kotlin
val topLeftLocal = coordinates.windowToLocal(hingeBoundsInWindowPx.topLeft)
val bottomRightLocal = coordinates.windowToLocal(hingeBoundsInWindowPx.bottomRight)
```
This keeps both panes aligned accurately around the physical crease in both `Tabletop` and `Book` postures.

### 4.5 Android 17 (API 37) Mandatory Large-Screen Resizability Checklist
- **Zero Manifest Restrictions:** No `android:screenOrientation`, `android:resizableActivity="false"`, or `android:configChanges` flags—ensuring full compliance on `sw >= 600dp` tablets, foldables, and desktop windowing.
- **5-Tier `BREAKPOINTS_V2`:** Uses `currentWindowAdaptiveInfoV2()` to support `COMPACT (<600dp)`, `MEDIUM (600–839dp)`, `EXPANDED (840–1199dp)`, `LARGE (1200–1599dp)`, and `EXTRA_LARGE (≥1600dp)`.
- **Anti-Stretch Single-Column Cap:** Single-pane forms in `LabScreens.kt` cap width with `Modifier.widthIn(max = 640.dp)` centered in wide viewports.
- **Edge-to-Edge, IME & Desktop Inputs:** Uses `enableEdgeToEdge()`, `WindowInsetsRulers.Ime` fitting, `AdaptivePlainTooltip` hover tooltips, `dropUnlessResumed` navigation guards, and hardware keyboard shortcuts.

---

## 5. Building, Previewing & Testing

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

- **Compose Previews:** Open `AdaptiveScreenPreviews.kt` in Android Studio's Split/Design view to inspect `@FormFactorPreviews` and `Preview01` through `Preview15` across all screen sizes and postures.
- **Interactive Telemetry Inspector:** Tap the tune icon in the top-right of the **Adaptive Telemetry Banner** on any screen to override the navigation component (`Auto`, `Bar (V)`, `Bar (H)`, `Rail`, `Expanded Rail`, `Legacy Drawer`) or simulate `Tabletop` / `Book` postures live.
- **Hardware Keyboard Shortcuts:** Press `Ctrl+1..4` to switch tabs, `Ctrl+F` to focus Explore search, `Esc` to dismiss dialogs/immersive mode, or `Cmd + /` (`Meta + /`) to open Android's system Keyboard Shortcuts sheet.

package com.jaydevtrivedi.navigation3example

import android.os.Bundle
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.KeyboardShortcutInfo
import android.view.Menu
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jaydevtrivedi.navigation3example.ui.AdaptiveNavigationDemoApp
import com.jaydevtrivedi.navigation3example.ui.theme.Navigation3ExampleTheme

/**
 * Single-Activity entry point following Google's Modern Android Architecture & Adaptive guidelines.
 *
 * ### Key Platform Best Practices Implemented Here:
 * 1. **Edge-to-Edge by Default (`enableEdgeToEdge()`):** Required on Android 15+ (API 35–37) so
 *    `NavigationSuiteScaffold` (`ShortNavigationBar` & `WideNavigationRail`) draws seamlessly behind
 *    translucent status and gesture bars.
 *    Ref: https://developer.android.com/develop/ui/compose/system/insets
 * 2. **Unenforced 3-Button / Gesture Contrast Scrim (`isNavigationBarContrastEnforced = false`):**
 *    Prevents the OS from drawing a semi-opaque dark/light scrim over Material 3's custom surface
 *    tonal container inside `ShortNavigationBar`.
 * 3. **System Keyboard Shortcut Helper (`onProvideKeyboardShortcuts`):**
 *    Exposes discoverable `Ctrl+1..4`, `Ctrl+F`, and `Esc` shortcuts when users press `Meta + /`
 *    (`Cmd + /` or `Search + /`) on tablets, foldables with keyboard folios, Chromebooks, and
 *    Android Desktop Windowing.
 *    Ref: https://developer.android.com/develop/ui/compose/touch-input/keyboard-input/commands
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Prevent system navigation-bar contrast scrim from tinting edge-to-edge ShortNavigationBar
        window.isNavigationBarContrastEnforced = false

        setContent {
            Navigation3ExampleTheme {
                AdaptiveNavigationDemoApp()
            }
        }
    }

    /**
     * Publishes our app's hardware keyboard shortcuts to Android's system Keyboard Shortcut Helper
     * (accessible via `Meta + /` on tablets, foldables, Chromebooks, and Desktop Windowing).
     */
    override fun onProvideKeyboardShortcuts(
        data: MutableList<KeyboardShortcutGroup>,
        menu: Menu?,
        deviceId: Int,
    ) {
        val navigationShortcuts = KeyboardShortcutGroup(
            "Adaptive Navigation",
            listOf(
                KeyboardShortcutInfo("Inbox (List-Detail)", KeyEvent.KEYCODE_1, KeyEvent.META_CTRL_ON),
                KeyboardShortcutInfo("Studio (Foldable Postures)", KeyEvent.KEYCODE_2, KeyEvent.META_CTRL_ON),
                KeyboardShortcutInfo("Explore (Adaptive Grid)", KeyEvent.KEYCODE_3, KeyEvent.META_CTRL_ON),
                KeyboardShortcutInfo("State Lab (Anti-Stretch)", KeyEvent.KEYCODE_4, KeyEvent.META_CTRL_ON),
                KeyboardShortcutInfo("Filter Explore Rules", KeyEvent.KEYCODE_F, KeyEvent.META_CTRL_ON),
                KeyboardShortcutInfo("Dismiss Dialog / Exit Immersive", KeyEvent.KEYCODE_ESCAPE, 0),
            ),
        )
        data.add(navigationShortcuts)
        super.onProvideKeyboardShortcuts(data, menu, deviceId)
    }
}

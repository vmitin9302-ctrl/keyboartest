# AuraKey — Ultra-Modern Android Keyboard

**AuraKey** is a modern, customizable Android Input Method Editor (IME) built with **Kotlin** and **Jetpack Compose**.

## Features

- **6 Built-in Themes** (`Obsidian Glass`, `Aurora Borealis`, `Cyber Neon`, `Nordic Frost`, `Sunset Velvet`, `Monet Dynamic`)
- **Deep Visual Customization**: key corner radius, keyboard height scale, key spacing, key borders, opacity, popup preview bubble, and collapsible quick toolbar
- **Multi-Language Layouts**:
  - English (`QWERTY`)
  - Russian (`ЙЦУКЕН`)
  - German (`QWERTZ`)
  - Symbols Page 1 & 2, dedicated Numpad (auto-activates for number/phone fields), optional Number Row, and long-press alternate characters
- **Smart Typing & Gestures**:
  - Spacebar trackpad (swipe left/right to move cursor)
  - Swipe-left on Backspace for rapid word deletion
  - Swipe-up on Shift for Caps Lock
  - Bilingual autocomplete suggestions, auto-capitalization, double-space period, and Incognito Mode
- **Built-in Panels**:
  - Categorized Emoji & Kaomoji picker with Recent history
  - Clipboard History manager with Pin/Unpin and one-tap paste
  - Precision Text Editing & Cursor Control Pad (D-pad, Select All, Copy, Cut, Paste)
  - One-Handed Mode (Left / Right / Full Width)
- **Companion App**:
  - 2-step setup wizard with live IME status detection
  - Interactive Test Playground
  - Theme Studio with live preview, Typing & Haptics settings

## Build & Test

```bash
./gradlew testDebugUnitTest assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

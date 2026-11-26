# Widget Counter

Home-screen counters for Android. Name what you're counting, then tap **+** or **−** right on the widget.

Two widgets:

- **Counter**: one paint-chip-style counter. Resizable from a slim strip up to a large chip.
- **Counter group**: up to six counters stacked on one card, each in its own colour.

Tap a counter's colour block to rename it, recolour it or reset it. The app lists every placed widget and can add new ones directly.

## Build

Requires JDK 17+ and the Android SDK (platform 35).

```powershell
.\gradlew.bat assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/app-debug.apk`. Install it on a phone with USB debugging on:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Code map

- `app/src/main/java/com/widgetcounter/app/widget/`: Glance widgets (single and group), − / + action
- `app/src/main/java/com/widgetcounter/app/ui/`: app home, editor, shared Compose chip components, theme
- `app/src/main/java/com/widgetcounter/app/data/`: counter model, swatch palette, per-widget storage

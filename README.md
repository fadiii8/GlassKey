# GlassKey

GlassKey is an LSPosed module that applies a translucent liquid-glass treatment to Samsung Keyboard (Honeyboard).

## Primary target

- Package scope: `com.samsung.android.honeyboard`
- Hook entry: `dev.whoisfadi.glasskey.HookEntry`
- Framework: libxposed API 101
- Minimum Android version: Android 12 (API 31)

## Setup

1. Install the GlassKey APK.
2. Enable GlassKey in LSPosed.
3. Open the GlassKey module scope and select **Samsung Keyboard / Honeyboard**.
4. Apply the scope, then restart Samsung Keyboard or reboot.
5. Open a text field and check the keyboard panel.

Do not select unrelated apps in the LSPosed scope.

## Blur compatibility

GlassKey requests Android cross-window blur using the IME window's background blur and blur-behind radius. Actual live blur is controlled by Android's compositor and the device vendor. It requires Android 12+ and `WindowManager.isCrossWindowBlurEnabled()` to be true. Samsung firmware, power-saving modes, accessibility/display settings, or compositor policy may disable it. In that case GlassKey leaves a translucent glass tint as a fallback; it cannot force the system compositor to provide blur.

The Samsung Keyboard view hierarchy is proprietary and can change between One UI versions. The key styling uses size/clickability heuristics, so exact key coverage and compatibility need testing on each supported Honeyboard build.

## Build

The repository uses Android Gradle Plugin 8.5.2, Gradle 8.9, and Java 17. Run:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

## Testing checklist

- Confirm Samsung Keyboard package name is `com.samsung.android.honeyboard` on the target firmware.
- Confirm the LSPosed module is enabled and scoped only to Honeyboard.
- Test light and dark mode.
- Test blur with cross-window blur enabled and disabled.
- Test keyboard open/close, emoji panel, number/symbol layouts, and landscape mode.
- Check LSPosed logs for `GlassKey` hook and blur-state messages.

## Credits

Developer: @whoisfadi

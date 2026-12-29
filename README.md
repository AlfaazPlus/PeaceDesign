# PeaceDesign

Shared KMP + Compose Multiplatform code for QuranApp and SunnahApp.

## What's inside

Everything lives in a single `:peacedesign` module under `com.alfaazplus.peacedesign`:

- `device` — `DeviceProfile` and `DeviceTier` for tuning buffers, paging, and caches based on device RAM/CPU.
- `theme` — color helpers (`Color.alpha()`, `ColorScheme.applyAmoled()`) and shared Material 3 color palettes (`theme/colors`).
- `ui/components` — reusable Compose components like `GroupedCard` and its helpers.

UI components stay resource-free (pass strings, painters, or slots directly) so they work the same with QuranApp's Compose Resources and SunnahApp's Android resources.

## Setup

Add it as a submodule:

```bash
git submodule add https://github.com/AlfaazPlus/PeaceDesign.git peacedesign
```

Include it in `settings.gradle.kts`:

```kotlin
include(":peacedesign")
```

And add the dependency where you need it:

```kotlin
implementation(project(":peacedesign"))
```

## Cloning & updating

```bash
# Fresh clone
git clone --recurse-submodules <app-repo-url>

# Already cloned
git submodule update --init --recursive

# Pull latest changes into an app
git -C peacedesign pull
git add peacedesign
git commit -m "Update PeaceDesign"
```

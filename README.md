# PeaceDesign

Shared KMP + Compose Multiplatform code for QuranApp and SunnahApp.

## What's inside

Everything lives in a single `:peacedesign` module under `com.alfaazplus.peacedesign`:

UI components stay mostly resource-free (pass strings, painters, or slots directly) so they work the same with QuranApp's Compose Resources and SunnahApp's Android resources.

Components should be opinionated with consistent defaults and concise APIs: expose only practical overrides (such as `containerColor`, `border`, or `offset`), and keep internal sizing, spacing, and minor styling private instead of adding parameters for every detail.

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

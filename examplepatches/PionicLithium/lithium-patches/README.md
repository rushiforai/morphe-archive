# Lithium Morphe Patches

A single Morphe patch source for multiple Android apps. Add this repository to
Morphe Manager once; patches for every supported app are published together in
one `.mpp` bundle and appear under their respective apps.

> **Unofficial project.** Each patch has its own compatibility notes under
> `apps/<app-slug>/README.md`. A successful build does not prove that a patch
> works on every version of its target app.

## Add this source to Morphe Manager
```text
https://github.com/PionicLithium/lithium-patches
```

Or use the source deep link:

```text
https://morphe.software/add-source?github=PionicLithium/lithium-patches
```

## Repository layout

```text
names-patches/
├── apps/
│   ├── meteofrance/
│   │   ├── README.md
│   │   └── src/main/kotlin/app/names/patches/meteofrance/
│   │       └── SkipStartupAdsPatch.kt
│   └── <another-app>/
│       ├── README.md
│       ├── src/main/kotlin/...
│       └── src/main/resources/...
├── patches/                 # Shared Morphe Gradle patch/bundle module
├── extensions/              # Shared extension/proguard configuration
├── .github/workflows/       # One release pipeline for the whole source
└── ...
```

Each app is kept in its own folder under `apps/`. The shared `patches` Gradle module automatically discovers
those directories and compiles them into one bundle.
To add another app:

## Current app patches

| App folder | Android package | Patch | Status |
|---|---|---|---|
| `apps/meteofrance` | `fr.meteo` | Skip selected full-screen Google Mobile Ads calls | v8.8.0: Experimental; APK hook not verified |

See [`apps/meteofrance/README.md`](apps/meteofrance/README.md) before applying it.

## Build locally

Requirements: JDK 21, `curl` and `unzip` on Linux/macOS, and a GitHub classic PAT
with `read:packages` access to the Morphe GitHub Packages registry.

Add these to `~/.gradle/gradle.properties`:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_CLASSIC_PAT_WITH_READ_PACKAGES
```

Then build the combined patch bundle:

```bash
./gradlew buildAndroid
```

The `.mpp` bundle is written under `patches/build/libs/`. Import it into Morphe
Manager as a local source or apply it with Morphe Desktop.

## License

GPL-3.0-only. See [LICENSE](LICENSE). Individual app patches may have additional
notices in their own app folders.

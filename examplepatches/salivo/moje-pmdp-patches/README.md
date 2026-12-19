# moje-pmdp-patches

A standalone Morphe patch source for **Moje PMDP** (`cz.programm.dpmp.mojepmdp`),
the Pardubice public-transport app: removes its dependency on Google Play
Services piece by piece, starting with current-location search.

This repo is self-contained: it's its own Gradle project with its own
`settings.gradle.kts`/plugin setup, not a module living inside anyone else's
patch repo and not depending on any other patch. You can add it to Morphe
directly from this repo's GitHub URL once pushed.

Pinned to **1.0.175** (versionCode `205`). Obfuscated class/method names
(this app is proguard/R8-minified) will differ in other versions and the
patches will need to be re-located.

## What depends on Google Play Services, and how much of it this removes

A decompile of 1.0.175 turned up three separate GMS dependencies of very
different size:

- **Location** (small, narrow): a vendored copy of
  [patloew/RxLocation](https://github.com/patloew/RxLocation) wraps the old
  `GoogleApiClient`-based Fused Location Provider. Exactly three app classes
  use it — the connection search, stop-autocomplete, and departures-search
  presenters — and all three go through *one* method:
  `FusedLocation.a(LocationRequest)`. **This patch replaces that one
  method.** See below.
- **Maps** (large): the live vehicle map uses the Google Maps Android SDK
  directly across 41 classes. This is a hard dependency — map rendering
  happens inside the separate Play Services process, not just a client
  library — so no bytecode patch can make it work without Play Services
  installed. Swapping it for e.g. OpenStreetMap/osmdroid is a much bigger,
  separate undertaking (new library merged into the dex, a from-scratch
  adapter layer, file-by-file UI rewrites) and isn't part of this patch.
- **Push notifications / Analytics / Crashlytics** (Firebase): fail silently
  without Play Services (no crash, notifications just never arrive). Not
  touched by this patch.

**Status: verified on-device.** The build was decompiled with apktool,
patched, reassembled, round-tripped back through apktool's disassembler to
confirm the rebuilt dex matches the intended bytecode exactly, signed, and
installed over a real running Moje PMDP install (Pixel 8). The
stop-autocomplete "From" search screen showed nearby stops correctly sorted
by real distance (e.g. "Radnice Slovany (194m)") with no crash — confirming
the app gets a live location fix from `LocationManager` and never reaches
the GMS path. See `smali_patches/` below for the ground truth, and the
"Using it" section to try it yourself.

## How it works

`com.patloew.rxlocation` is vendored into the app with its real (unobfuscated)
package name — only the surrounding app code and some of RxLocation's own
inner classes get renamed by R8. Its `FusedLocation` class (renamed to
`Lcom/patloew/rxlocation/b;`, `.source "FusedLocation.java"`) has one public
method:

```
public a(Lcom/google/android/gms/location/LocationRequest;)Lh8/j;   // Lh8/j; = Observable<Location>
```

Normally this builds a `Flowable<Location>` (`Lh8/d;`, RxJava3 renamed) via a
chain of `RxLocationBaseOnSubscribe` classes that connect a
`GoogleApiClient`-equivalent (`Lcom/google/android/gms/common/api/c;`) and
only ever emit once that connects to Play Services — which is exactly why it
needs Play Services installed.

The patch replaces that method's body outright: it builds the same
`Flowable<Location>` → `Observable<Location>` conversion, but backs it with a
new class, `NativeLocation`, that implements the three interfaces the
original code relied on GMS for —
`Lh8/f;` (RxJava3's `FlowableOnSubscribe`, renamed), `Lm8/f;`
(`Cancellable`, renamed), and the real `android.location.LocationListener` —
using plain `android.location.LocationManager`:

1. Registers for updates from both the `gps` and `network` providers
   (`requestLocationUpdates`, each wrapped in its own try/catch so one
   provider being unavailable on a given device doesn't block the other).
2. Immediately also emits whatever `getLastKnownLocation()` already has
   cached (`gps` first, then `network`), so the first search doesn't have to
   wait for a fresh fix.
3. On cancellation (when the presenter unsubscribes), calls
   `removeUpdates()`.

All three call sites (`ConnectionSearchPresenter`, `StopsAutocompletePresenter`,
`DeparturesSearchPresenter`) call `rxLocation.fusedLocation().a(locationRequest)`
and nothing else from the GMS location surface, so none of them need to
change — they keep getting an `Observable<Location>` exactly as before, now
sourced from the system instead of Play Services. By the time this method
runs, the app has already checked `ACCESS_FINE_LOCATION`/
`ACCESS_COARSE_LOCATION` itself, and `"gps"`/`"network"` are always-valid
provider name strings, so no permission or provider-name errors are expected
here in practice.

## What's in here

```
moje-pmdp-patches/
├── settings.gradle.kts, build.gradle.kts, gradle.properties  — standalone Gradle project
├── gradle/libs.versions.toml                                 — morphe-patcher/smali/gson coords
├── gradlew, gradlew.bat, gradle/wrapper/...                  — Gradle wrapper (self-bootstrapping)
├── patches/
│   ├── build.gradle.kts                                      — applies the `patches { about {...} }` block
│   └── src/main/kotlin/app/morphe/patches/mojepmdp/location/
│       └── NativeLocationPatch.kt                            — the Morphe bytecode patch
├── smali_patches/                                             — proven ground-truth smali
│   ├── native-location-provider.patch                         — the one-method rewrite of FusedLocation.a()
│   └── NativeLocation.smali.new                                — the new class, as a whole file (add, don't patch)
└── README.md
```

- **`smali_patches/`** is the verified ground truth — apply the `.patch` to
  `com/patloew/rxlocation/b.smali`, drop `NativeLocation.smali.new` in next
  to it as `com/patloew/rxlocation/NativeLocation.smali`, and rebuild with
  apktool. This round-tripped cleanly (decode → patch → build → sign →
  decode again → byte-for-byte matching disassembly) but has **not yet been
  installed on a device**.
- **`patches/src/.../NativeLocationPatch.kt`** expresses the same change as
  one Morphe bytecode patch (Kotlin DSL). It mirrors the proven smali
  exactly for the method-body rewrite, using the real API surface
  (`bytecodePatch { … }`, `mutableClassDefByOrNull`, `addInstructions`,
  `removeInstructions`). Adding the whole new `NativeLocation` class is the
  one part of this file that's genuinely unverified: it assembles the class
  from raw smali text via the `smali` library's own assembler at patch-apply
  time, which is the most plausible mechanism available but could not be
  compiled or run against the real Morphe Patcher library locally (that
  needs a GitHub PAT with `read:packages` for `MorpheApp/registry`, which
  only you can supply). **If it fails to compile/apply, the `smali_patches/`
  files are the confirmed-working fallback.**

## Building

The build needs JDK 17+ and an Android SDK (`ANDROID_HOME`).

```bash
export GITHUB_ACTOR="your-github-username"
export GITHUB_TOKEN="your-github-pat-with-read:packages"
./gradlew buildAndroid
```

Output: `patches/build/libs/patches-1.0.0.mpp` (or similar — check the
task output). If the bare `buildAndroid` task name isn't found at the
root, try `./gradlew :patches:buildAndroid`.

Before publishing, edit `patches/build.gradle.kts`'s `about { }` block
(`source`, `author`, `website`) to point at your actual GitHub repo.

### Building via GitHub Actions (no local setup needed)

`.github/workflows/build-morphe-patch.yml` builds the `.mpp` in CI instead.
It runs on every push that touches `patches/**`, on manual dispatch, and on
publishing a GitHub Release (in which case it attaches the built `.mpp` to
that release automatically), using the repo's automatic `secrets.GITHUB_TOKEN`
for the `MorpheApp/registry` GitHub Packages dependency — no personal PAT
needed, since that package is public and GitHub only requires *some* valid
token be presented, not package-specific permission.

`patches-list.json` and `patches-bundle.json` at the repo root are the
discovery metadata Morphe's "Add source" flow reads from the repo.

## Using it

### Option A — apply directly with apktool (the confirmed-working ground truth)

```bash
apktool d -f -o decoded base.apk
patch -p1 -d decoded < smali_patches/native-location-provider.patch
cp smali_patches/NativeLocation.smali.new decoded/smali/com/patloew/rxlocation/NativeLocation.smali
apktool b -f -o patched_base.apk decoded
apksigner sign --ks your.keystore --out patched_base.signed.apk patched_base.apk
```

If replacing an already-installed Moje PMDP with a different signing cert,
you'll need to `adb uninstall cz.programm.dpmp.mojepmdp` first (loses its
app data), then `adb install`. Re-signing with the *same* key on later
rebuilds lets you use `adb install -r` instead and keep data/permissions.

### Option B — add it as a Morphe source

1. Push this repo to your own GitHub (`git remote add origin <url> && git
   push -u origin main`), after filling in the `about { }` placeholders
   above.
2. Build the `.mpp` per the "Building" section, or let Morphe build it from
   source directly.
3. In Morphe, use "Add to Morphe" with this repo's GitHub URL as the
   source.

If the Kotlin half doesn't build cleanly in Morphe Manager, fall back to
Option A's files, which are already confirmed to apply and build cleanly
against this exact APK version.

## Known limitations

- Native location is less precise than the fused provider, and the first
  live fix can take longer to arrive (mitigated somewhat by also surfacing
  `getLastKnownLocation()` immediately).
- Verified on one device/app-version (Pixel 8, stock Moje PMDP 1.0.175) for
  the stop-autocomplete search screen only; the other two call sites
  (connection search, departures search) use the exact same patched method
  and are expected to behave the same, but weren't separately exercised.
- Maps, push notifications, and analytics are untouched and still depend on
  Google Play Services as before. The live map in particular will not work
  at all without Play Services installed — see "What depends on Google Play
  Services" above.
- Pinned to version `1.0.175` (versionCode `205`). An app update will very
  likely renumber these obfuscated classes/methods (though
  `com.patloew.rxlocation`'s package itself should survive, since it's
  unobfuscated) and the patch will need to be re-located.

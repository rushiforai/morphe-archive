# Third-party notices and source

Lens Enhanced is an independent work. The name Morphe describes compatibility
only. No Google, Yandex, Microsoft, TinEye, AKS-Labs or Morphe endorsement is
implied. No right to distribute a Google APK or use a provider's trademarks
is granted. Each service retains its own terms.

* **MorpheApp/morphe-patches-template** (uploaded main), copyright 2025
  Morphe where marked. GPL version 3 and the section 7 naming condition in
  NOTICE. Includes adaptations of build scripts, the wrapper configuration,
  ProGuard rules, and PatchListGenerator.kt. This project changes the build,
  catalogue, patch logic, runtime, tests and documentation. Keep NOTICE and
  the enclosed licences with source and binaries.
* **MorpheApp/morphe-patcher** f6c415d, **morphe-patches** 99002f1,
  **morphe-manager** f0426d5 and **morphe-desktop** 5a8a848 have GPLv3
  licence files and their own NOTICE terms, including attribution and
  trademark limitations. Consulted as references. Patcher 2.9.2 is provided
  by the host. See licenses for the patcher and reference patch notices.
  **morphe-patches-gradle-plugin** 2.3.1 uses GPLv3 with naming restrictions.
  The documentation b3bc424 archive lacks a root licence. No text copied.
* **AKS-Labs/CircleToSearch** e78ef73028bcd4f9a53abe74df87c832fcde1beb,
  copyright (C) 2025 AKS-Labs. GPLv3, with version 3 or later headers in
  ImageSearchUploader.kt and ImageUtils.kt. Providers.java and Pixels.java
  adapt protocols and bitmap techniques, including the ZXing approach in
  QrScanner.kt. Replaced injected pages with HTTPS requests and restricted
  results. Implemented separate input, crop, consent, cancellation and
  cleanup logic. No chat automation, overlay or models included. The vendored
  translator-rs subproject has an MIT licence, copyright 2026 David, and is
  outside this distribution.
* **ZXing core 3.5.4**, copyright ZXing authors, Apache-2.0, is compiled
  into the extension by R8. No Play Services client, model download or
  network library is needed for decoding. See licenses/Apache-2.0.txt and
  [corresponding source](https://repo.maven.apache.org/maven2/com/google/zxing/core/3.5.4/core-3.5.4-sources.jar).
  The source distribution includes this source archive in third-party/.
* **JetBrains IntelliJ IDEA Annotations 13.0** (org.jetbrains:annotations),
  copyright 2000–2013 JetBrains s.r.o. and 2006 Sascha Weinreuter,
  Apache-2.0. The extension DEX includes org.intellij.lang.annotations and
  org.jetbrains.annotations classes. The source ZIP includes the unmodified
  [source JAR](https://repo.maven.apache.org/maven2/org/jetbrains/annotations/13.0/annotations-13.0-sources.jar)
  under third-party/ with individual headers. See licenses/Apache-2.0.txt.
* The Gradle wrapper is from Gradle (Apache-2.0). Build and test tools
  include the Kotlin JVM plugin, Android Gradle Plugin and R8, Gson,
  Animal Sniffer, Apache-licensed Robolectric and the test-only JSON-java
  library, and JUnit 4 (EPL-1.0). They are not added to the host APK.
  Build tools can contact their artifact repositories. The extension never
  uses a package registry or fetches runtime libraries.

Source for Lens Enhanced is distributed alongside the bundle under GPLv3.
Preserve original notices and these modifications when redistributing. Offer
the corresponding source for the exact distributed version, including build
scripts and third-party source, with the same access as the binary.

## Appearance components added in 0.1.0-dev.5

* [Material Color Utilities](https://github.com/material-foundation/material-color-utilities)
  (@material/material-color-utilities 0.4.0), Google LLC, Apache-2.0.
  SchemeTonalSpot generates light and dark colour role tables in Palettes.java.
  See licenses/Material-Color-Utilities-Apache-2.0.txt.
* [Lucide](https://github.com/lucide-icons/lucide) (lucide-static 1.96.0),
  copyright (c) 2026 Lucide Icons and Contributors, ISC. Includes icons
  derived from [Feather](https://github.com/feathericons/feather), copyright
  (c) 2013-present Cole Bemis, MIT. Selected outlines converted to Android
  Path operations in LucidePaths.java, scaled and tinted at display time.
  Both notices are in licenses/Lucide-ISC-Feather-MIT.txt.
* [svgpath](https://github.com/fontello/svgpath) 2.8.0, copyright (C)
  2013-2015 by Vitaly Puzrin, MIT. Development conversion tool for the paths,
  see licenses/svgpath-MIT.txt.
* [Android framework](https://android.googlesource.com/platform/frameworks/base/)
  system widgets, ripple drawables, property animators and Android 12+ palette
  resources are provided by the device. Framework API implementations are
  generally Apache-2.0. No framework source is copied into the bundle.

The pinned development tools only regenerate static data. None of their
JavaScript, package managers or network clients is included at runtime.
Source for the conversion is in tools/design/. Keep the above licence files
and notices with redistributions.

## Source index and compatibility

The [Morphe template](https://github.com/MorpheApp/morphe-patches-template)
also supplies the basis for the release workflow, semantic-release settings
and bundle metadata. Modified for Lens Enhanced with manual dispatch, project
asset names and release checks. Retain the GPLv3 text and project-name
restriction in NOTICE. Morphe is used only to identify compatible software.

- [CircleToSearch](https://github.com/AKS-Labs/CircleToSearch/tree/e78ef73028bcd4f9a53abe74df87c832fcde1beb) — participating GPLv3-or-later files used under v3.
- [Gradle wrapper](https://github.com/gradle/gradle) — Apache-2.0.
- [Morphe Gradle plugin](https://github.com/MorpheApp/morphe-patches-gradle-plugin), [Patcher](https://github.com/MorpheApp/morphe-patcher), [patches](https://github.com/MorpheApp/morphe-patches), [Manager](https://github.com/MorpheApp/morphe-manager) and [Desktop](https://github.com/MorpheApp/morphe-desktop) — GPLv3 with applicable notices.
- [ZXing](https://github.com/zxing/zxing) and [JetBrains annotations](https://github.com/JetBrains/java-annotations) — Apache-2.0.

GPLv3 permits the included Apache-2.0, MIT and ISC components with their
notices retained. This assessment covers the distributed code. The separate
build and test tools retain their own terms. The Google APK and service
rights are outside this licence. No Google APK is distributed.

## Build, test and release tools

These tools run separately. The release does not redistribute their
executables, apart from the Gradle wrapper identified above.

| Source | Licence |
|---|---|
| [Morphe changelog](https://github.com/MorpheApp/changelog/tree/bd1d5aab2a103879ddda6df6158deb6a9e7122ac) | MIT |
| [semantic-release](https://github.com/semantic-release/semantic-release), [commit analyzer](https://github.com/semantic-release/commit-analyzer), [release notes](https://github.com/semantic-release/release-notes-generator), [exec](https://github.com/semantic-release/exec), [git](https://github.com/semantic-release/git), [GitHub](https://github.com/semantic-release/github) | MIT |
| [Conventional Commits preset](https://github.com/conventional-changelog/conventional-changelog) | ISC |
| [Checkout](https://github.com/actions/checkout), [Setup Java](https://github.com/actions/setup-java), [Setup Node](https://github.com/actions/setup-node) | MIT |
| [Kotlin](https://github.com/JetBrains/kotlin), [coroutines](https://github.com/Kotlin/kotlinx.coroutines), [Gson](https://github.com/google/gson), [Gummy Bears signatures](https://repo.maven.apache.org/maven2/com/toasttab/android/gummy-bears-api-26/), [Android Gradle plugin](https://android.googlesource.com/platform/tools/base/) | Apache-2.0 |
| [Gradle Animal Sniffer plugin](https://github.com/xvik/gradle-animalsniffer-plugin), [Robolectric](https://github.com/robolectric/robolectric) | MIT for the plugin, Apache-2.0 for Robolectric |
| [R8 and D8](https://r8.googlesource.com/r8/) | BSD-style |
| [JUnit 4](https://github.com/junit-team/junit4) | EPL-1.0 |
| [JSON-java](https://github.com/stleary/JSON-java) | Public domain for the pinned version |

See package-lock.json for the resolved release packages and their licence
metadata. The Android SDK is obtained separately under its own terms.

# Third-Party Licenses, Upstream Attribution & Origin Notices

**GPhotos-MediaScanner** is an independent open-source project licensed under the **GNU General Public License version 3 (GPLv3)** (see [`LICENSE`](LICENSE)).

This project is **not** affiliated with, endorsed by, sponsored by, or authored by **Google LLC**, the **Morphe project**, or **rushiranpise**.

---

## 1. Upstream Build Template & Tooling Attribution

This repository was scaffolded from and builds against the following GPLv3 open-source projects, whose exact revisions were inspected during development and whose required notices (`LICENSE` and `NOTICE`) are preserved verbatim:

| Upstream Project | Repository URL | Inspected Commit / Release | License & Notices | Usage in `GPhotos-MediaScanner` |
| :--- | :--- | :--- | :--- | :--- |
| **morphe-patches-template** | https://github.com/MorpheApp/morphe-patches-template | `e00dc144a0afda98fa6fdc52e5113e4d7f6a7198` | **GPLv3** + Morphe `NOTICE` (Section 7c Project Name Restriction) | Gradle project scaffold, wrapper, `PatchListGenerator.kt`, and extension library layout |
| **morphe-patcher** | https://github.com/MorpheApp/morphe-patcher | `0aed87c4e3264cf9233feab7ed26cf2543a08b96` (v2.4.0); `026b0b741eb9f8b75a26db416cb170a9ec999166` (v1.8.0) | **GPLv3** + Morphe `NOTICE` (Sections 7c & 7e) | Compile-time / test-time dependency (`app.morphe:morphe-patcher`) used to build and verify `.mpp` bundles |
| **morphe-patches-gradle-plugin** | https://github.com/MorpheApp/morphe-patches-gradle-plugin | `2.1.1` | **GPLv3** | Gradle plugin (`app.morphe.patches`) used to package `.mpp` / `.mpe` bundles |
| **rushiranpise/morphe-patches** | https://github.com/rushiranpise/morphe-patches | `13b8a3d714ab048101da69a358f42ac7932c34e9` (`v1.23.1`) | **GPLv3** + Morphe `NOTICE` (Section 7c) | Static & runtime coexistence verification target only (zero source code copied; zero upstream files modified) |

---

## 2. Compliance with Morphe `NOTICE` (GPLv3 Sections 7c & 7e)

In accordance with [`NOTICE`](NOTICE):
1. **Distinct Project Identity**: This project is named **`GPhotos-MediaScanner`** and uses an independent Java/Kotlin extension namespace (`app.morphe.extension.gphotos.mediascanner`) and isolated extension archive (`extensions/gphotos-mediascanner.mpe`).
2. **Descriptive Compatibility References Only**: References to "Morphe" in documentation, release notes, and compatibility tables appear strictly in a secondary, descriptive context (e.g., *"compatible with Morphe"* or *"for use with Morphe Manager"*) and do not imply authorship or endorsement by the Morphe project.
3. **Preserved Baseline Artifact Note (`v1.0.0-beta.1`)**: The `v1.0.0-beta.1` prebuilt `.mpp` artifact (`SHA-256: 1a01459b8d9ceaade9ce3303269984588dcc6f9173b39dbbff4c3fe80024478e`) is preserved byte-for-byte as tested on physical hardware; its internal `META-INF/MANIFEST.MF` `Name` metadata field from initial template compilation will be updated to `GPhotos-MediaScanner` in subsequent rebuilt releases (`v1.0.0-beta.2` / `v1.0.0`).

---

## 3. Test-Only Dependencies

- **SQLite JDBC (`org.xerial:sqlite-jdbc:3.46.0.0`)**: Apache License 2.0 (test runtime only; never bundled into `.mpp`).
- **Kotlin Standard Library & Coroutines (`org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1`)**: Apache License 2.0.
- **Gson (`com.google.code.gson:gson`)**: Apache License 2.0 (`compileOnly` / patch list generator only; never bundled into patched APKs).

---

## 4. Non-Redistribution of Proprietary Software

This repository does **not** contain or distribute:
- Proprietary Google Photos APKs (`com.google.android.apps.photos`), DEX files, or Google resources;
- Private signing keys, keystores, or credentials;
- MicroG / GmsCore binaries;
- Personal user media, account databases, or emulator userdata images.

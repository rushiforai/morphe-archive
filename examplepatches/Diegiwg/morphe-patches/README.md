# 🧩 Diegiwg Patches

Personal [Morphe](https://morphe.software) patch bundle. It is organized like the official
Morphe Patches repository so patches for different apps (for example 2048, YouTube, Music and
Reddit) can live together in one bundle.

## ❓ About

Patches for Android apps I use daily.

### How to use these patches

Click the button below, or manually add this repository URL to Morphe Manager:
https://github.com/Diegiwg/morphe-patches

<a href="https://morphe.software/add-source?github=Diegiwg/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.2](https://github.com/Diegiwg/morphe-patches/releases/tag/v1.0.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**2048**](PATCHES.md#2048-comandrobabyoriginal2048) | 2 | `3.7` | [`com.androbaby.original2048`](https://play.google.com/store/apps/details?id=com.androbaby.original2048) |
<!-- PATCHES_END -->

## 📦 Repository layout

```text
patches/src/main/kotlin/app/diegiwg/patches/
├── original2048/          # Patches and fingerprints for com.androbaby.original2048
│   ├── ad/                # RemoveAdsPatch.kt
│   ├── shared/            # Constants.kt and Fingerprints.kt
│   └── undo/              # AddMultiStepUndoPatch.kt
└── shared/                # Shared patches for future apps

extensions/
└── original2048/          # Runtime helper classes injected as a DEX extension
    └── src/main/java/app/diegiwg/extension/original2048/
```

Each app is isolated in its own package under `patches/.../patches/<app>/`, with a `Compatibility`
declaration in its `shared/Constants.kt`. Future apps (YouTube, YouTube Music, Reddit, ...) should
follow the same layout.

## 🧑‍💻 Development

- Build the patches bundle: `./gradlew :patches:buildAndroid`
- The bundle is written to `patches/build/libs/patches-*.mpp`.
- Test it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):

  ```bash
  java -jar morphe-desktop.jar patch \
    -p patches/build/libs/patches-*.mpp \
    -o patched.apk \
    app.apk
  ```

- Use `--validate` while developing and `--continue-on-error` to inspect multiple failures.
- Extensions are compiled to `.mpe` DEX files by the `buildOriginal2048Extension` task in
  `patches/build.gradle.kts`, so building this repository does not require the Android SDK.
- Make changes on the `dev` branch. Use [Semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index)
  messages (`feat:`, `fix:`, `chore:`) so the release workflow can version the bundle.

See the [Morphe Patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md)
for the patch API, fingerprinting and bytecode modification examples.

## 📜 License

Diegiwg Patches are licensed under the [GNU General Public License v3.0](LICENSE).

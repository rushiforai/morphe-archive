# Contributing to SwiftKey Reborn

Contributions, bug fixes, layout presets, translations, and voice engine improvements are welcome.

## Project Layout

- `patches/` — Kotlin Morphe patches (bytecode & resource hooks)
- `extensions/swiftkey/` — Java/Kotlin runtime injected into `swiftkey.mpe` (voice engines, studios, settings, backup)
- `catalog/` — Morphe `patches-list.json` generator
- `docs/` — guides, screenshots, and brand assets

## Local Build & Tests

Requirements: JDK 21, Python 3.11+, Android SDK (`platforms;android-36`).

```sh
python scripts/bootstrap.py
./gradlew buildAndroid :extensions:swiftkey:test --console=plain
```

Check that the generated catalog matches what is committed:

```sh
git diff --exit-code -- patches-list.json
```

## Rules

- Never commit original or patched `.apk` files, signing keys, or API keys.
- Keep `main` targeting stable SwiftKey (`9.13.21.4`) and `beta` targeting SwiftKey Beta (`9.13.22.5`).
- Add JVM unit tests in `extensions/swiftkey/src/test/` for non-trivial runtime logic (backup, layout codec, voice config, themes).
- See [docs/dev/BUILDING.md](../docs/dev/BUILDING.md) and [docs/dev/DEV_WORKFLOW.md](../docs/dev/DEV_WORKFLOW.md) for full details.

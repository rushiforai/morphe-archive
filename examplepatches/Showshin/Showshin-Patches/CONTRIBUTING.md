# Contributing to Showshin's Patches

Thanks for helping improve **Showshin's Patches**! Keep contributions focused, clean, and aligned with the project's fair-play rules.

## Fair-Play Policy

This project is strictly for **post-game analysis, offline training, and UI/QoL improvements**. Issues or pull requests that add engine assistance, auto-play, or move hints during live games against human opponents will be closed.

## Reporting Bugs & Requesting Features

- Check the [latest release](https://github.com/Showshin/Showshin-Patches/releases/latest) and [CHANGELOG.md](CHANGELOG.md) first to make sure the issue isn't already fixed.
- **Fastest way to report a bug:** open **More → Showshin's Patches → Report a bug** inside the app — it automatically attaches recent logs.
- Otherwise, open an issue using the **Bug Report** or **Feature Request** form and include your patch version, Chess.com version + build number (e.g. `4.10.40 — 280191`), install type (non-root / clone / root mount), and logs.

## Development Setup

Requirements:
- **JDK 17** (required by the Morphe Gradle plugin)
- **Android SDK** (`ANDROID_HOME`)
- GitHub Packages credentials with `read:packages` scope (`GITHUB_ACTOR` + `GITHUB_TOKEN`, or `gpr.user` + `gpr.key` in `~/.gradle/gradle.properties`)

Build the patch bundle and regenerate `patches-list.json`:

```bash
./gradlew :patches:clean :patches:buildAndroid :patches:generatePatchesList
```

## Verification Before Opening a PR

1. **DEX verification:** Patch a supported Chess.com APK/APKM with `morphe-desktop` using `--verify-with-sdk=$ANDROID_HOME` and confirm **0 new DEX errors** across target builds.
2. **Runtime test:** Install with `-e "Clone Chess.com"` (`com.chess.showshin`) on a real Android device or emulator and verify your change works with no `FATAL` / `VerifyError` in `logcat`.
3. **Translations:** If you add or modify user-facing text in `Strings.java`, update all **10 languages** (`en`, `vi`, `ru`, `es`, `zh`, `pt`, `fr`, `de`, `hi`, `id`) so keys remain 100% in sync.

## Pull Request Guidelines

- Keep PRs small and scoped to one bug fix or feature.
- Follow the existing code style and UI tokens (`UiKit`) — avoid unnecessary abstractions or new dependencies.
- All contributions are licensed under **GPL-3.0** (see [LICENSE](LICENSE)).

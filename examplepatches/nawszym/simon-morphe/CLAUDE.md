# CLAUDE.md

`AGENTS.md` is the authoritative engineering guide for this repository. Read it
first: it documents the bundle layout, version-locked fingerprints, the build
pipeline and the rules that must not be broken.

Quick facts:

- One bundle serves KICK `com.kick.mobile` 1.9.0 and Twitch
  `tv.twitch.android.app` 13.0.0.2.
- Kotlin patch code lives in `patches/src/main/kotlin/app/morphe/patches/`;
  runtime Java is in `extension/src/` (Java 8) and injected scripts are in
  `extension/js/`.
- Each feature patch declares `compatibleWith(...)`, `dependsOn(settingsPatch)`
  and `extendWith("extensions/<App><Feature>.mpe")`.
- Generated artefacts (`patches-list.json`, `extension/generated/**`,
  `extension/dex/**`, `dist/**`, `remote/**`, `patch-classes/**`,
  `patch-dex/**`, `build/**`) are rebuilt, never edited by hand.
- Build command:
  `powershell -ExecutionPolicy Bypass -File scripts\build-patch.ps1`.
- A version bump touches six scripts, `CHANGELOG.md`, `patches-list.json`,
  `patches-bundle.json` and the root `.mpp`.
- The ad-blocking script is MIT-derived: keep its attribution header.

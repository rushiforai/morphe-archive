# Withdrawn apps

Source of apps that are not in the bundle for now. Nothing in this folder is compiled, tested or released, and nobody should
call it supported. What we know about each app stays in `docs/app-notes/<app>.md`.

## WeMuslim (`com.fyxtech.muslim`), withdrawn 25 December 2026

**Why:** the app checks its own signature and closes at start when it was signed again, as every normal patched install is.
Seen on the emulator with 3.6.0 (153), for the untouched app signed again and for our patches alike. The patch that worked around
the check was faulty and out of scope, and was removed. Do not bring it back or replace it.

**What would bring it back:** someone shows that the patched app starts and that the patches do their work on an install that keeps the
developer's signature (Root Mount), or a later version of the app that starts after it was signed again. The original app
is the control. If only Root Mount works, the owner decides whether that is enough.

| Here | Its place |
|---|---|
| `wemuslim/patches/wemuslim/` | `patches/src/main/kotlin/app/template/patches/wemuslim/` |
| `wemuslim/tests/WeMuslimSmokeTest.kt` | `patches/src/test/kotlin/` |
| `wemuslim/extension/` | `extensions/wemuslim/` |

To restore: `git mv` the three back; put the entry below into `Constants.kt`, the package into
"Tools & utilities" in `.github/scripts/app-categories.json` and `:extensions:wemuslim:testDebugUnitTest` into the Test step of
`release.yml`. Take back the WeMuslim line under "Good to know" in the README, and update its entries in `docs/patch-blocklist.md`,
`docs/patch-candidates.md` and `docs/app-notes/wemuslim.md`. Then the usual checks for the then newest version. All of it last compiled and passed its tests at commit `092a5f82` (3.6.0).

```kotlin
    val COMPATIBILITY_WEMUSLIM = Compatibility(
        name = "WeMuslim",
        packageName = "com.fyxtech.muslim",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00A63B,
        signatures = setOf("5d8c442d9373ce3ce62410957a6ae3ab3a559097ff1e83f59888cf78fcdbee0c"), // CN=athan, O=yalla
        targets = listOf(AppTarget(version = "3.6.0", versionCode = 153))
    )
```

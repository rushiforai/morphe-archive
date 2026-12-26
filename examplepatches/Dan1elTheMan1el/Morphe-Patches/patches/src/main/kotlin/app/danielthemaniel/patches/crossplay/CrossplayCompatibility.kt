package app.danielthemaniel.patches.crossplay

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * The New York Times "Crossplay" — the unified NYT Games app (Wordle, The Crossword,
 * Connections, Spelling Bee, Strands, …).
 *
 * Package: com.nytimes.wordgame
 * Analyzed on 2.39.0 (versionCode 6826), APKS = base + arm64_v8a + en + xxxhdpi splits.
 *
 * Protection / stack notes (2.39.0):
 *  - PairIP, license-check variant ONLY: com.pairip.licensecheck.* + the
 *    com.pairip.application.Application shim. NO libpairipcore.so, NO VMRunner, NO
 *    native VM / code virtualization. So the bypass is just neutralizing the Play
 *    license check — none of the Poke Genie VM-kill / string-table-restore machinery
 *    is needed here.
 *  - UI is Jetpack Compose with NYT's own design-system palette (no MaterialTheme
 *    dynamic-color builders are referenced), so Android resource colors reach only the
 *    window chrome / system bars / splash / View-layer dialogs — not the puzzle
 *    surfaces. The Material You patch is scoped accordingly (see its header).
 *  - Ads = NYT's own interstitial layer (com.nytimes.android.ads.interstitial.*) over
 *    Google AdManager; the manager class is kept unobfuscated.
 */
internal val COMPATIBILITY_CROSSPLAY = Compatibility(
    name = "Crossplay - NYT Games",
    packageName = "com.nytimes.wordgame",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x326891,
    targets = listOf(
        AppTarget(version = "2.39.0", versionCode = 6826),
    ),
)

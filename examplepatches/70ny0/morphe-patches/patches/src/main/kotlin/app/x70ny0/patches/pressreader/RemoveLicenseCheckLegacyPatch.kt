package app.x70ny0.patches.pressreader

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch

// Jornal de Notícias and O Jogo (7.3 line) ship with Google's Play Integrity licence check
// (PairIP) wrapped around them: A content provider runs the check at process start and opens a
// "Something went wrong" dialog when the installed APK is not the store build. Removing that
// provider is enough for the app to start normally; nothing else in the app uses it.
private val pairipProviderOff = manifestPatch(
    remove = setOf(
        "com.pairip.licensecheck.LicenseContentProvider",
    ),
)

@Suppress("unused")
val removeLicenseCheckLegacyPatch = patch(
    name = "Remove license check",
    description = "Removes the Play Integrity licence check that blocks the app from opening " +
        "when it is not installed from Google Play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JN, COMPATIBILITY_OJOGO)

    dependsOn(pairipProviderOff)

    execute {}
}

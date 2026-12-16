// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/update/DisablePlayStoreUpdatesPatch.kt
// Kotlin / Morphe Patcher (JVM 21, Android API 26) / Opt-in Play Store auto-update blocker with in-app versionCode spoofing
//
// Upstream concept & attribution (GPL-3.0):
// - MorpheApp/morphe-patches (manifest Int.MAX_VALUE versionCode + PackageInfo spoofing concept)
package me.toidicakhia.patches.w3schools.misc.update

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.PlayStoreUpdatesSession
import me.toidicakhia.patches.shared.applyDisablePlayStoreUpdatesBytecode
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_SYSTEM
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.W3S_PACKAGE_NAME

internal object DisablePlayStoreUpdatesSession {
    internal val session = PlayStoreUpdatesSession()

    var originalVersionCode: Int
        get() = session.originalVersionCode
        set(value) {
            session.originalVersionCode = value
        }

    var bytecodeSucceeded: Boolean
        get() = session.bytecodeSucceeded
        set(value) {
            session.bytecodeSucceeded = value
        }

    fun reset() = session.reset()
}

private val disablePlayStoreUpdatesResourcePatch =
    disablePlayStoreUpdatesResourcePatch(DisablePlayStoreUpdatesSession.session)

/**
 * Attachment: `AndroidManifest.xml` (`android:versionCode`), synthetic static helpers
 * `akiraSpoofVersionCode(Landroid/content/pm/PackageInfo;)I` and
 * `akiraSpoofVersionCodeLong(Landroid/content/pm/PackageInfo;)J` on `Lcom/w3schools/app/MainActivity;`,
 * and all DEX reads of `PackageInfo.versionCode` and `PackageInfo.getLongVersionCode()`.
 * Mechanism: Raises `android:versionCode` to `2147483647` (`Int.MAX_VALUE`) so Google Play Store
 * never auto-updates over the patched APK, while spoofing all in-app `PackageInfo` version-code
 * lookups for `com.w3schools.app.prod` back to the genuine stock version code.
 * Constraint: Build-time opt-in (`default = false`); excludes the injected helper methods from
 * DEX rewriting to prevent infinite recursion.
 */
@Suppress("unused")
val disablePlayStoreUpdatesPatch = bytecodePatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched W3Schools, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_SYSTEM)

    dependsOn(pairipLicenseBypassPatch, disablePlayStoreUpdatesResourcePatch)

    execute {
        applyDisablePlayStoreUpdatesBytecode(
            session = DisablePlayStoreUpdatesSession.session,
            packageName = W3S_PACKAGE_NAME,
            mainActivityType = "Lcom/w3schools/app/MainActivity;",
            helperMethodPrefix = "akira",
        )
    }
}

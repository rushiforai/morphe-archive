package app.mrcool.patches.wallpaperstudio.pro

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Locates the license repository by the two DataStore keys it creates for the
 * lifetime and subscription licenses.
 */
internal object LicenseRepositoryCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    strings = listOf("ws_lifetime_license", "ws_subscription_license")
)

/** The no-argument boolean that reports whether any paid license is owned. */
internal object HasProAccessFingerprint : Fingerprint(
    classFingerprint = LicenseRepositoryCtorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    returnType = "Z"
)

/** The license status data class, located by the prefix of its generated toString. */
internal object LicenseStatusFingerprint : Fingerprint(
    strings = listOf("LicenseStatus(hasProAccess=")
)

/** The status constructor that stores the Pro and subscription flags. */
internal object LicenseStatusCtorFingerprint : Fingerprint(
    classFingerprint = LicenseStatusFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("Z", "Z"),
    returnType = "V"
)

/** The shared-preferences store used by the license keys, including direct reads. */
internal object LicensePreferencesFingerprint : Fingerprint(
    strings = listOf(" is not a boolean", " cannot be parsed, returning default")
)

/** The typed getter for a stored preference value. */
internal object LicensePreferencesGetFingerprint : Fingerprint(
    classFingerprint = LicensePreferencesFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/Object;"
)

/** The paywall screen, located by the intent extras it reads in onCreate. */
internal object PaywallOnCreateFingerprint : Fingerprint(
    strings = listOf("wallpaper_studio.paywall.feature"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V"
)

/** The Firebase-backed event logger, located by its failure log message. */
internal object AnalyticsLoggerFingerprint : Fingerprint(
    strings = listOf("Unable to log analytics event: ")
)

/** The collection switch the application calls once at startup. */
internal object SetAnalyticsCollectionFingerprint : Fingerprint(
    classFingerprint = AnalyticsLoggerFingerprint,
    name = "e",
    parameters = listOf("Z"),
    returnType = "V"
)

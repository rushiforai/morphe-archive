package app.aj.cubes.patches.beakynews.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Locates the Beaky News license repository by the two DataStore/preference
 * license keys it initializes in its constructor.
 */
internal object LicenseRepositoryCtorFingerprint : Fingerprint(
    filters = listOf(
        string("bky_lifetime_license"),
        string("bky_subscription_license")
    )
)

/**
 * The synchronous boolean check on the license repository (h90.c) that returns
 * whether premium access is currently active.
 */
internal object CheckPremiumAccessFingerprint : Fingerprint(
    classFingerprint = LicenseRepositoryCtorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    returnType = "Z"
)

/**
 * The LicenseStatus data class (d90), located by its generated toString prefix.
 */
internal object LicenseStatusFingerprint : Fingerprint(
    filters = listOf(string("LicenseStatus(hasPremiumAccess="))
)

/**
 * The three-boolean constructor for LicenseStatus:
 * (hasPremiumAccess, hasActiveSubscription, hasSmartLauncherPro).
 */
internal object LicenseStatusCtorFingerprint : Fingerprint(
    classFingerprint = LicenseStatusFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("Z", "Z", "Z"),
    returnType = "V"
)

/**
 * PaywallActivity.onCreate, located by the intent extra key it reads at startup.
 */
internal object PaywallOnCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(string("paywall_launch_details"))
)

package app.aawireless.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Locates AAWireless's Android Auto installation check:
 *
 *   defpackage.f34.n(Context): q
 *
 * It calls PackageManager.getPackageInfo("com.google.android.projection.gearhead", 0)
 * and returns the NOT_INSTALLED / STUB_INSTALLED / INSTALLED enum value.
 */
object AndroidAutoInstallCheckFingerprint : Fingerprint(
    definingClass = "Lf34;",
    name = "n",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Lq;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("com.google.android.projection.gearhead"),
        string("stub")
    )
)

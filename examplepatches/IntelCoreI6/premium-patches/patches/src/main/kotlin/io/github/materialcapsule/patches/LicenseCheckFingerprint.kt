package io.github.materialcapsule.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * PairIP's license check entry point, called from the Application and from a
 * ContentProvider in every process. Match it by its signature and diagnostic
 * messages instead of the library's class name so future obfuscation changes
 * do not silently break the patch.
 */
object LicenseCheckFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("LicenseClient"),
        string("Cannot check license with null context."),
        string("Skipping license check in isolated process."),
    ),
)

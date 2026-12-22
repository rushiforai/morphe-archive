/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.gms

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import dev.hyzor.patches.imdb.shared.Constants.IMDB_APPLICATION

/**
 * `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)I` — checks that
 * Play services is installed and signed by Google; MicroG-RE has its own signature. The
 * class and method names are Play services internals (GMS is minified in the app), so the
 * anchor is the method's signature plus its unique resource-missing log string instead of
 * the obfuscated name.
 */
internal object GooglePlayServicesAvailableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        "The Google Play services resources were not found. Check your project configuration to ensure that the resources are included.",
    ),
)

/** `IMDbApplication.onCreate()V` — the place to tell the user when MicroG-RE is missing. */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = IMDB_APPLICATION,
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches), GPLv3.
 */

package dev.hyzor.patches.shared.gms

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)I` — checks that
 * Play services is installed and signed by Google; Morphe MicroG has its own signature. The
 * class and method names are Play services internals (GMS is minified in the app), so the
 * anchor is the method's signature plus its unique invalid-signature log string instead of
 * the obfuscated name. It has no access flags: R8 inlines the static method into the instance
 * method `GoogleApiAvailabilityLight` calls it from in some apps (Duolingo, SnoreLab).
 */
internal object GooglePlayServicesAvailableFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        " requires Google Play services, but their signature is invalid.",
    ),
)

/**
 * androidx.credentials' `CredentialProviderFactory.getBestAvailableProvider(factory, request)`:
 * picks Android's own credential manager on Android 14 and newer, and Play services otherwise.
 * The class is minified in the apps, so the anchor is the signature and the request type string.
 */
internal object CredentialProviderFactoryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL"),
    custom = { method, classDef ->
        method.parameterTypes.map { it.toString() } == listOf(classDef.type, "Ljava/lang/Object;")
    },
)

/**
 * androidx.credentials' `CredentialProviderPlayServicesImpl.isAvailableOnDevice(int)Z`: whether
 * Play services is at least the given version. The app's manifest names the class, so it keeps
 * its name; the no-argument overload is excluded by the parameters.
 */
internal object CredentialProviderVersionCheckFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    returnType = "Z",
    parameters = listOf("I"),
)

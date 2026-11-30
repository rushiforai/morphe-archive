package app.template.patches.runna.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches expo-updates' enabled check, R8-renamed to
 * `expo.modules.updates.d$b.l(Context, Map): Boolean` in Runna 8.63.0.
 *
 * The method honours an override map entry named `enabled`, then reads the
 * `expo.modules.updates.ENABLED` meta-data value with
 * `PackageManager.getApplicationInfo(...).metaData`, and falls back to `true`.
 * Both literals are Kotlin constants and survive R8, and the exact
 * (Context, Map) -> Boolean descriptor pins the one overload.
 *
 * Re-verify the renamed class on every app update: the string literals are the
 * stable part, the class/method names are not.
 */
internal object ExpoUpdatesEnabledFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/Map;"),
    strings = listOf("enabled", "expo.modules.updates.ENABLED"),
)

/**
 * Switches Expo OTA updates off, the same state the app runs in with
 * `expo.modules.updates.ENABLED=false`.
 *
 * Runna's `app.config` ships `"updates": {"enabled": true, "url":
 * "https://u.expo.dev/f465c800-..."}` and expo-updates checks that endpoint on
 * launch. The downloaded update is a production JS bundle; on a later launch
 * expo-updates serves it instead of `assets/index.android.bundle`, which would
 * silently undo any bundle-side patching AND cost a network round trip on every
 * cold start (part of the reported slowness).
 *
 * `UpdatesController.initializeWithoutStarting` builds its configuration only
 * when `getUpdatesConfigurationValidationResult` reports `VALID`, and that
 * method returns `INVALID_NOT_ENABLED` as soon as the enabled check is false.
 * With no configuration the controller stays inactive and the React host keeps
 * loading the embedded asset, so forcing this getter to `false` stops the
 * download and the swap in one place.
 *
 * The manifest flag itself is not edited: a raw resource patch only
 * materialises the APK entries it asks ARSCLib for, and `AndroidManifest.xml`
 * is filtered out of the on-request set, so the binary manifest is not
 * available to that patch type.
 */
@Suppress("unused")
internal val disableExpoUpdatesPatch = bytecodePatch(
    name = "Disable Expo OTA updates",
    description = "Stops the app from downloading a production JavaScript bundle over the " +
        "embedded one on every launch. Required by bundle patches so a later Expo update " +
        "cannot replace the patched JavaScript, and removes a network round trip from " +
        "each cold start.",
    default = true,
) {
    category("Performance")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        ExpoUpdatesEnabledFingerprint.method.returnEarly(false)
    }
}

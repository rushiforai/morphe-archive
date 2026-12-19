package app.template.patches.runna.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.template.patches.runna.RunnaKeys
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.runna.settings.RUNNA_HOOKS
import app.template.patches.runna.settings.markRunnaStatus
import app.template.patches.runna.settings.runnaSettingsPatch
import app.template.patches.runna.settings.wrapWithGate
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches expo-updates' enabled check, R8-renamed to
 * `expo.modules.updates.d$b.l(Context, Map): Boolean` in Runna 8.63.0 and 9.0.0.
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
 * `expo.modules.updates.ENABLED=false`, behind a runtime switch.
 *
 * Runna's `app.config` ships `"updates": {"enabled": true, "url":
 * "https://u.expo.dev/f465c800-..."}` and expo-updates checks that endpoint on
 * launch. The downloaded update is a production JS bundle; on a later launch
 * expo-updates serves it instead of `assets/index.android.bundle`, which would
 * silently undo any bundle-side patching AND cost a network round trip on every
 * cold start.
 *
 * `UpdatesController.initializeWithoutStarting` builds its configuration only
 * when `getUpdatesConfigurationValidationResult` reports `VALID`, and that
 * method returns `INVALID_NOT_ENABLED` as soon as the enabled check is false.
 * With no configuration the controller stays inactive and the React host keeps
 * loading the embedded asset.
 */
@Suppress("unused")
internal val disableExpoUpdatesPatch = bytecodePatch(
    name = "Disable Expo OTA updates",
    description = "Stops the app from downloading a production JavaScript bundle over the " +
        "patched one on every launch. Required by bundle patches so a later Expo update " +
        "cannot replace the patched JavaScript, and removes a network round trip from " +
        "each cold start. On by default. Turn it off in Morphe settings > Performance.",
    default = true,
) {
    category("Performance")
    compatibleWith(COMPATIBILITY_RUNNA)
    dependsOn(runnaSettingsPatch)

    execute {
        val updatesClass = mutableClassDefBy("Lexpo/modules/updates/d\$b;")
        updatesClass.wrapWithGate(
            "l",
            listOf("Landroid/content/Context;", "Ljava/util/Map;"),
            "$RUNNA_HOOKS->disableExpoOta()Z",
            // Gate on: report updates as disabled.
            """
            const/4 v1, 0x0
            return v1
            """.trimIndent(),
        )
        markRunnaStatus(RunnaKeys.EXPO_OTA)
    }
}

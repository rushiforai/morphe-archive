// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/AppChatLockPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget biometric & device-credential App & Chat Lock patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureUsesPermission
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

internal const val USE_BIOMETRIC_PERMISSION = "android.permission.USE_BIOMETRIC"
internal val VALID_APP_LOCK_SCOPES = setOf("both", "app", "chat")
internal const val MIN_APP_LOCK_TIMEOUT_SEC = 0
internal const val MAX_APP_LOCK_TIMEOUT_SEC = 3600

/**
 * Attachment:
 * - Manifest: `<uses-permission android:name="android.permission.USE_BIOMETRIC" />`.
 * - Extension (`LocketLifecycle` + `LocketAppLock`): app launch/resume/pause shield + `FLAG_SECURE`
 *   with API 30+/29/28 `BiometricPrompt` and API 26–27 `KeyguardManager` credential fallback.
 * - HBC (`HomeTabs` `fn#49659` + `focus` `fn#49661`): emits `locket:lock:chat` on entering
 *   `ConversationStack` or deep-linked chat threads; cancelling a Chat-only prompt navigates back
 *   to `Home` via `LocketJsChannel` / `CommandChannel`.
 * Constraint: In-app toggle defaults to OFF so users opt in deliberately; bypassed safely if the
 * device has no lock-screen credential enrolled (`!KeyguardManager.isDeviceSecure()`).
 */
@Suppress("unused")
val appChatLockPatch = patch(
    name = "App & chat biometric lock",
    description = "Locks Locket launch/resume and/or Chat behind fingerprint, face, or device PIN with a recents privacy shield. Starts OFF in Settings until you enable it. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultScope by stringOption(
        key = "defaultScope",
        default = "both",
        values = mapOf(
            "App & Chat (Default)" to "both",
            "App only" to "app",
            "Chat only" to "chat",
        ),
        title = "Default lock scope",
        description = "Initial lock scope once App & chat biometric lock is turned on in Akira Patches settings.",
        required = true,
    ) { value -> value in VALID_APP_LOCK_SCOPES }

    val defaultTimeoutSec by intOption(
        key = "defaultTimeoutSec",
        default = 60,
        values = mapOf(
            "Immediately (0 s)" to 0,
            "30 seconds" to 30,
            "1 minute (Default)" to 60,
            "5 minutes (300 s)" to 300,
            "15 minutes (900 s)" to 900,
        ),
        title = "Default re-lock timeout (seconds)",
        description = "Grace period before requiring authentication again (0–3600 s).",
        required = false,
    ) { value -> value == null || value in MIN_APP_LOCK_TIMEOUT_SEC..MAX_APP_LOCK_TIMEOUT_SEC }

    execute {
        val resolvedScope = defaultScope ?: "both"
        if (resolvedScope !in VALID_APP_LOCK_SCOPES) {
            throw PatchException("defaultScope must be one of $VALID_APP_LOCK_SCOPES (got '$resolvedScope').")
        }
        val resolvedTimeout = defaultTimeoutSec ?: 60
        if (resolvedTimeout !in MIN_APP_LOCK_TIMEOUT_SEC..MAX_APP_LOCK_TIMEOUT_SEC) {
            throw PatchException(
                "defaultTimeoutSec must be in $MIN_APP_LOCK_TIMEOUT_SEC..$MAX_APP_LOCK_TIMEOUT_SEC (got $resolvedTimeout).",
            )
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.APP_CHAT_LOCK)
        applyPatchDefaultInMainApplication(PatchOptionId.APP_LOCK_SCOPE, resolvedScope)
        applyPatchDefaultInMainApplication(PatchOptionId.APP_LOCK_TIMEOUT_SEC, resolvedTimeout.toString())

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.elements("manifest").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain a <manifest> root element.")
            root.ensureUsesPermission(USE_BIOMETRIC_PERMISSION)
        }

        queueBundleMutations(
            "App & chat biometric lock",
            HermesMutation.AppChatLock,
        )
    }
}

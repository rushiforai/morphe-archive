/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/AppChatLockPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget biometric & device-credential App & Chat Lock patch

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureUsesPermission
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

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

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val defaultScope by stringOption(
        key = "defaultScope",
        default = "both",
        values = mapOf(
            "App & Chat (Default)" to "both",
            "App only" to "app",
            "Chat only" to "chat",
        ),
        title = "Default lock scope",
        description = "Initial lock scope once App & chat biometric lock is turned on in Locket Patches settings.",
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

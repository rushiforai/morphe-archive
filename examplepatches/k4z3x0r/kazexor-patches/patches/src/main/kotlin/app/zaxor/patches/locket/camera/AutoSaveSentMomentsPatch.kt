/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/AutoSaveSentMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Automatically save sent photo & video Moments to DCIM/Locket

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_AUTO_SAVE_SENT_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.AccessFlags

private val ALLOWED_SCOPES = setOf("all", "photos", "videos")

private val autoSaveStoragePutFileFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/storage/ReactNativeFirebaseStorageModule;",
    name = "putFile",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "I",
        "Lcom/facebook/react/bridge/Promise;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Hooks `ReactNativeFirebaseStorageModule.putFile(...)` to automatically back up every photo and/or
 * video Moment you actually send to `DCIM/Locket` via `MediaStore` on a background thread.
 * Discarded camera retakes and profile/group avatars are skipped automatically.
 */
@Suppress("unused")
val autoSaveSentMomentsPatch = patch(
    name = "Auto-save sent moments",
    description = "Automatically saves a clean copy of every photo and/or video Moment you send directly into DCIM/Locket without saving discarded retakes or avatars. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val autoSaveScope by stringOption(
        key = "autoSaveScope",
        default = "all",
        values = mapOf(
            "Photos & Videos (Default)" to "all",
            "Photos only" to "photos",
            "Videos only" to "videos",
        ),
        title = "Auto-save media scope",
        description = "Choose which sent Moment media types are saved automatically to DCIM/Locket.",
        required = false,
    ) { value -> value in ALLOWED_SCOPES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.AUTO_SAVE_SENT_MOMENTS)

        val resolvedScope = (autoSaveScope ?: "all").takeIf { it in ALLOWED_SCOPES } ?: "all"
        applyPatchDefaultInMainApplication(PatchOptionId.AUTO_SAVE_SENT_SCOPE, resolvedScope)

        autoSaveStoragePutFileFingerprint.method.addInstruction(
            0,
            "invoke-static {p1, p2, p3}, $LOCKET_AUTO_SAVE_SENT_CLASS->onPutFile(" +
                "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
        )
    }
}

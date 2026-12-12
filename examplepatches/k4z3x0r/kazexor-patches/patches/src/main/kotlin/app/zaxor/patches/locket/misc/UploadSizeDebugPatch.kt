/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/UploadSizeDebugPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Opt-in Firebase Storage upload size diagnostic hook

package app.zaxor.patches.locket.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_UPLOAD_DEBUG_CLASS
import app.zaxor.patches.locket.shared.LocketSharedDexAnchors
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.LocketPolicyKernel

/**
 * Hooks `ReactNativeFirebaseStorageModule.putFile(...)` to show a toast and logcat entry reporting
 * the exact photo/video upload byte size before sending. Included in Recommended (`default = true`)
 * and defaults OFF inside Locket X0R Settings (live-toggleable without re-patching).
 */
internal val uploadSizeDebugPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.UPLOAD_SIZE_DEBUG)

        LocketSharedDexAnchors.firebaseStoragePutFileFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p1 .. p3 }, $LOCKET_UPLOAD_DEBUG_CLASS->onPutFile(" +
                "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
        )
    }
}

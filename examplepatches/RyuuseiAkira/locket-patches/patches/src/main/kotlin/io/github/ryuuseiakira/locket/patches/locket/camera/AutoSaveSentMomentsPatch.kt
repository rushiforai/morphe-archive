// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/AutoSaveSentMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Automatically save sent photo & video Moments to DCIM/Locket
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (ReactNativeFirebaseStorageModule.putFile auto-save hook concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_AUTO_SAVE_SENT_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

internal val ALLOWED_AUTO_SAVE_SENT_SCOPES = setOf("all", "photos", "videos")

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
 * Attachment: `ReactNativeFirebaseStorageModule.putFile(String, String, String, ReadableMap, int, Promise)`.
 * Mechanism: Invokes `LocketAutoSaveSent.onPutFile(String, String, String)` at method entry to
 * copy every sent photo and/or video Moment to `DCIM/Locket` via `MediaStore` on a background
 * thread while skipping discarded retakes and profile/group avatars.
 * Constraint: Uses `invoke-static/range {p1 .. p3}` for register-width safety; live toggleable and
 * scope-configurable in Locket Patches Settings (default OFF, scope `"all"`).
 */
@Suppress("unused")
val autoSaveSentMomentsPatch = patch(
    name = "Auto-save sent moments",
    description = "Automatically saves a clean copy of every photo and/or video Moment you send directly into DCIM/Locket without saving discarded retakes or avatars. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
    ) { value -> value == null || value in ALLOWED_AUTO_SAVE_SENT_SCOPES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.AUTO_SAVE_SENT_MOMENTS)

        val resolvedScope = (autoSaveScope ?: "all")
            .takeIf { it in ALLOWED_AUTO_SAVE_SENT_SCOPES } ?: "all"
        applyPatchDefaultInMainApplication(PatchOptionId.AUTO_SAVE_SENT_SCOPE, resolvedScope)

        autoSaveStoragePutFileFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p3}, $LOCKET_AUTO_SAVE_SENT_CLASS->onPutFile(" +
                "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
        )
    }
}

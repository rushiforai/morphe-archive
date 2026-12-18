package io.github.supsugam.patches.basel.export

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object StripPendingMediaAudioFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/basel/export/util/ExportHelperUtil;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            fieldRef?.type == "Lcom/instagram/music/common/model/MusicOverlayStickerModelIntf;"
        } == true
    },
)

internal object LicensedAudioBundleArgsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("ARGS_CONTAINS_LICENSED_MUSIC", "ARGS_SHARE_TO_IG_WITHOUT_AUDIO"),
)

internal object ExportWorkerAudioArgsFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/basel/export/repository/ExportWorkerHelper;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf("save_to_camera_roll_without_audio", "share_to_ig_without_audio"),
)

internal object PostcaptureAudioCheckFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/basel/postcapture/viewmodel/BaselPostcaptureViewModel;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I", "Z"),
    filters = listOf(
        literal(1800000L),
        literal(60000L),
    ),
)

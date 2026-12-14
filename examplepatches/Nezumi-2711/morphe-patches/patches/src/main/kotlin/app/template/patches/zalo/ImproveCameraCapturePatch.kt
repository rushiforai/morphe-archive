package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CAMERA_USE_LEGACY_APPROACH = "platform@camera@use_legacy_approach"
private const val CAMERA_ENABLE_CAMERA_X = "platform@camera@enable_camera_x"
private const val CAMERA_X_CAPTURE_MODE = "camerax.core.imageCapture.captureMode"

private const val USE_LEGACY_APPROACH = "$IMPROVE_CAMERA_CAPTURE->useLegacyApproach(Z)Z"
private const val CAPTURE_MODE = "$IMPROVE_CAMERA_CAPTURE->captureMode(I)I"

// Camera API selection (26.12.01: eay.a(Context, f9e)V). Reads both remote flags, stores the legacy
// one into a static the capture code reads later (true = snapshot the GL preview instead of
// takePicture) and picks CAMERA_1 / CAMERA_X from them.
private object CameraApiSelectionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L"),
    filters = listOf(string(CAMERA_ENABLE_CAMERA_X), string(CAMERA_USE_LEGACY_APPROACH)),
)

// The "ZCameraX" engine (26.12.01: zxt). Only used to locate the class; the use-case builder is below.
private object CameraXEngineFingerprint : Fingerprint(
    filters = listOf(string("Camera provider not ready, will start preview when ready")),
)

// ImageCaptureConfig static initialiser (26.12.01: i1d.<clinit>): creates the captureMode option key
// and stores it into a static field of its own class.
private object CaptureModeKeyFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string(CAMERA_X_CAPTURE_MODE)),
)

// ZCameraX use-case builder (26.12.01: zxt.n(Size, l1v, Z)V): builds the preview and ImageCapture configs.
private object CameraXUseCasesFingerprint : Fingerprint(
    classFingerprint = CameraXEngineFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/util/Size;", "L", "Z"),
)

@Suppress("unused")
val improveCameraCapturePatch = patch(
    name = "Improve camera capture quality",
    description = "Fixes overexposed or blurry photos taken with Zalo's in-app camera: takes a real " +
        "full-resolution photo instead of a snapshot of the preview, and makes CameraX prioritise " +
        "quality over shutter speed. Both can be switched off in Nezumi Settings.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.IMPROVE_CAMERA_CAPTURE_QUALITY)
        check(CameraApiSelectionFingerprint.matchAll(1..1).size == 1)
        check(CaptureModeKeyFingerprint.matchAll(1..1).size == 1)
        check(CameraXEngineFingerprint.matchAll(1..1).size == 1)
        check(CameraXUseCasesFingerprint.matchAll(1..1).size == 1)

        // --- Hook 1: real photo capture. ---
        // const-string v1, "...use_legacy_approach" ... (both branches merge into v1) ... sput-boolean v1, <static>.
        val selection = CameraApiSelectionFingerprint.method
        val selectionCode = selection.implementation!!.instructions.toList()
        val flagStringIndex = CameraApiSelectionFingerprint.instructionMatches[1].index
        val flagRegister = (selectionCode[flagStringIndex] as OneRegisterInstruction).registerA
        val storeIndex = (flagStringIndex + 1 until selectionCode.size).first { selectionCode[it].opcode == Opcode.SPUT_BOOLEAN }
        check(storeIndex - flagStringIndex <= 16) { "Improve camera capture quality: legacy flag store moved" }
        check((selectionCode[storeIndex] as OneRegisterInstruction).registerA == flagRegister) {
            "Improve camera capture quality: legacy flag is not stored from its own register"
        }
        // The store must be the only SPUT_BOOLEAN of the method, so no other flag is touched.
        check(selectionCode.count { it.opcode == Opcode.SPUT_BOOLEAN } == 1)
        selection.addInstructions(storeIndex, """
            invoke-static {v$flagRegister}, $USE_LEGACY_APPROACH
            move-result v$flagRegister
        """.trimIndent())

        // --- Hook 2: maximum quality capture. ---
        val keyClinit = CaptureModeKeyFingerprint.method
        val keyCode = keyClinit.implementation!!.instructions.toList()
        val keyStringIndex = CaptureModeKeyFingerprint.instructionMatches[0].index
        val keyStoreIndex = (keyStringIndex + 1 until keyCode.size).first { keyCode[it].opcode == Opcode.SPUT_OBJECT }
        val keyField = (keyCode[keyStoreIndex] as ReferenceInstruction).reference as FieldReference
        check(keyField.definingClass == keyClinit.definingClass) { "Improve camera capture quality: captureMode key is not a static of its class" }
        check(keyStoreIndex - keyStringIndex <= 6)

        val useCases = CameraXUseCasesFingerprint.method
        val useCasesCode = useCases.implementation!!.instructions.toList()
        val keyReads = useCasesCode.indices.filter {
            useCasesCode[it].opcode == Opcode.SGET_OBJECT &&
                (useCasesCode[it] as ReferenceInstruction).reference.toString() == keyField.toString()
        }
        check(keyReads.size == 1) { "Improve camera capture quality: expected one captureMode key read, found ${keyReads.size}" }
        // sget-object <key>; const (value already in a register) ...; Integer.valueOf(I); move-result-object; insert(key, value)
        val boxIndex = (keyReads[0] + 1..keyReads[0] + 4).first {
            val instruction = useCasesCode[it]
            instruction.opcode == Opcode.INVOKE_STATIC &&
                (instruction as ReferenceInstruction).reference.let { ref ->
                    ref is MethodReference && ref.definingClass == "Ljava/lang/Integer;" && ref.name == "valueOf" &&
                        ref.parameterTypes.map { type -> type.toString() } == listOf("I")
                }
        }
        val boxInstruction = useCasesCode[boxIndex] as FiveRegisterInstruction
        check(boxInstruction.registerCount == 1)
        val valueRegister = boxInstruction.registerC
        check(useCasesCode[boxIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val insertCall = useCasesCode[boxIndex + 2]
        check(insertCall.opcode == Opcode.INVOKE_VIRTUAL && (insertCall as ReferenceInstruction).reference.let {
            it is MethodReference && it.parameterTypes.size == 2 && it.returnType == "V"
        }) { "Improve camera capture quality: captureMode is not passed to an option insert call" }
        useCases.addInstructions(boxIndex, """
            invoke-static {v$valueRegister}, $CAPTURE_MODE
            move-result v$valueRegister
        """.trimIndent())

        registerHooks(PatchId.IMPROVE_CAMERA_CAPTURE_QUALITY, selection, useCases)
        attachNezumiSettings("attachCameraCapture")
    }
}

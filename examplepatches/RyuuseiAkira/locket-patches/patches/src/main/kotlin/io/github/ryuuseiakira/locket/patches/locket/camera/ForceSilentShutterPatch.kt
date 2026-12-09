// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/ForceSilentShutterPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Force-silent camera shutter patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.guardBooleanReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

private const val CAPTURE_PHOTO_SETTINGS_TYPE = "Lcom/margelo/nitro/camera/CapturePhotoSettings;"
private const val MEDIA_ACTION_SOUND_CLASS = "Landroid/media/MediaActionSound;"

private val shouldPlayShutterSoundFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf(CAPTURE_PHOTO_SETTINGS_TYPE),
    strings = listOf("on", "off"),
)

/**
 * Attachment: Nitro Camera `HybridCameraPhotoOutputSpec` subclass (`LNf/o;->F(CapturePhotoSettings)Z`)
 * and its two `capturePhoto` / `capturePhotoToFile` coroutine callback lambdas (`LNf/o$c;->r`,
 * `LNf/o$d;->r`) in `classes4.dex`, all resolved dynamically with zero hardcoded R8 names.
 * Mechanism: Returns `false` from the shutter-sound policy method AND zeroes the boolean `playSound`
 * parameter at entry of both `MediaActionSound.play(0)` callback methods so `onWillBeginCapture`
 * and `onWillCapturePhoto` lifecycle callbacks always execute cleanly while no shutter click plays.
 * Constraint: Stock Locket is already silent except under the RC `shutterSound="on"` override or
 * `jp`/`kr` regional default; `HomeFauxFlash` is untouched; 100% live toggleable.
 */
@Suppress("unused")
val forceSilentShutterPatch = patch(
    name = "Force-silent shutter",
    description = "Forces the camera shutter completely silent even when Remote Config sets shutterSound=\"on\" or on JP/KR regional defaults, without affecting capture callbacks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FORCE_SILENT_SHUTTER)

        // 1. Primary policy gate: LNf/o->F(CapturePhotoSettings)Z -> false when active.
        val policyMethod = shouldPlayShutterSoundFingerprint.method
        policyMethod.guardBooleanReturnEarly(PatchFeatureId.FORCE_SILENT_SHUTTER, returnValue = false)

        // 2. Belt-and-suspenders: resolve capturePhoto / capturePhotoToFile coroutine inner classes
        //    and zero the `playSound: Boolean` argument before `MediaActionSound.play(0)` while
        //    keeping `onWillBeginCapture` and `onWillCapturePhoto` callbacks completely intact.
        val photoOutputClass = mutableClassDefBy(shouldPlayShutterSoundFingerprint.classDef.type)
        val innerPrefix = photoOutputClass.type.removeSuffix(";") + "$"
        val innerClassTypes = linkedSetOf<String>()
        for (method in photoOutputClass.methods) {
            if (method.name != "capturePhoto" && method.name != "capturePhotoToFile") continue
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    val typeRef = (insn as? ReferenceInstruction)?.reference as? TypeReference
                    val typeName = typeRef?.type
                    if (typeName != null && typeName.startsWith(innerPrefix)) {
                        innerClassTypes.add(typeName)
                    }
                }
            }
        }
        if (innerClassTypes.isEmpty()) {
            throw PatchException(
                "Could not locate capturePhoto/capturePhotoToFile coroutine inner classes on ${photoOutputClass.type}.",
            )
        }

        var guardedPlaySites = 0
        for (innerType in innerClassTypes) {
            val innerClass = mutableClassDefBy(innerType)
            for (method in innerClass.methods) {
                if (method.implementation == null) continue
                val callsMediaActionSoundPlay = method.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == MEDIA_ACTION_SOUND_CLASS && ref.name == "play"
                }
                if (!callsMediaActionSoundPlay) continue

                var wordOffset = 0
                val boolParamWordOffsets = mutableListOf<Int>()
                for (param in method.parameterTypes) {
                    val desc = param.toString()
                    if (desc == "Z") {
                        boolParamWordOffsets.add(wordOffset)
                    }
                    wordOffset += if (desc == "J" || desc == "D") 2 else 1
                }
                if (boolParamWordOffsets.size != 1) {
                    throw PatchException(
                        "Expected 1 boolean playSound parameter on $innerType->${method.name}, found ${boolParamWordOffsets.size}.",
                    )
                }
                val boolParamWordOffset = boolParamWordOffsets.single()
                val locals = method.localRegisterCount()
                if (locals < 1) {
                    throw PatchException("MediaActionSound.play site $innerType->${method.name} needs >= 1 local register.")
                }
                val thisOffset = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
                val boolParamRawReg = locals + thisOffset + boolParamWordOffset
                if (boolParamRawReg > 255) {
                    throw PatchException("MediaActionSound.play site $innerType->${method.name} boolean parameter register $boolParamRawReg exceeds 8-bit const/16 limit.")
                }
                val boolParamReg = "p${thisOffset + boolParamWordOffset}"
                method.addInstructions(
                    0,
                    """
                        const-string v0, "${PatchFeatureId.FORCE_SILENT_SHUTTER}"
                        invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :cond_shutter_sound_stock
                        const/16 $boolParamReg, 0x0
                        :cond_shutter_sound_stock
                    """.trimIndent(),
                )
                guardedPlaySites++
            }
        }
        if (guardedPlaySites < 2) {
            throw PatchException(
                "Expected >= 2 MediaActionSound.play callback sites across $innerClassTypes, found $guardedPlaySites.",
            )
        }
    }
}

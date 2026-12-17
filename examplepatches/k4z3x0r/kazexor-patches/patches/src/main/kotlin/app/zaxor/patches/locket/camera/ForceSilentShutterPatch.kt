/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/ForceSilentShutterPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor LocketPolicyKernel silent shutter guard

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_RUNTIME_CLASS
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardBooleanReturnEarly
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.smaliRegisterName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CAPTURE_PHOTO_SETTINGS_TYPE = "Lcom/margelo/nitro/camera/CapturePhotoSettings;"
private const val MEDIA_ACTION_SOUND_CLASS = "Landroid/media/MediaActionSound;"

private val shouldPlayShutterSoundFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf(CAPTURE_PHOTO_SETTINGS_TYPE),
    strings = listOf("on", "off"),
)

internal val forceSilentShutterPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FORCE_SILENT_SHUTTER)

        // 1. Primary policy gate on Nitro Camera HybridCameraPhotoOutputSpec subclass (when present).
        val shouldPlayMethod = shouldPlayShutterSoundFingerprint.methodOrNull
        if (shouldPlayMethod == null) {
            // Native 2.5.0+ fallback: structurally locate every caller of MediaActionSound.play(int)
            // and gate SHUTTER_CLICK (0) live via LocketPatchesRuntime.playMediaActionSoundIfAllowed.
            val candidateTypes = linkedSetOf<String>()
            classDefForEach { cd ->
                val type = cd.type
                if (type.startsWith("Lapp/zaxor/") ||
                    type.startsWith("Landroid/") ||
                    type.startsWith("Landroidx/") ||
                    type.startsWith("Ljava/") ||
                    type.startsWith("Lkotlin/")
                ) {
                    return@classDefForEach
                }
                val hasPlayCall = cd.methods.any { m ->
                    m.implementation?.instructions?.any { insn ->
                        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == MEDIA_ACTION_SOUND_CLASS &&
                                    ref.name == "play" &&
                                    ref.returnType == "V" &&
                                    ref.parameterTypes.size == 1 &&
                                    ref.parameterTypes[0].toString() == "I"
                            } == true
                    } == true
                }
                if (hasPlayCall) {
                    candidateTypes.add(type)
                }
            }
            for (type in candidateTypes) {
                val mutClass = mutableClassDefBy(type)
                for (method in mutClass.methods) {
                    if (method.implementation == null) continue
                    val playSites = method.instructions.withIndex().filter { (_, insn) ->
                        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == MEDIA_ACTION_SOUND_CLASS &&
                                    ref.name == "play" &&
                                    ref.returnType == "V" &&
                                    ref.parameterTypes.size == 1 &&
                                    ref.parameterTypes[0].toString() == "I"
                            } == true
                    }.asReversed()
                    for ((idx, insn) in playSites) {
                        if (insn is FiveRegisterInstruction && insn.registerCount == 2) {
                            val rSound = method.smaliRegisterName(insn.registerC)
                            val rId = method.smaliRegisterName(insn.registerD)
                            method.replaceInstruction(
                                idx,
                                "invoke-static {$rSound, $rId}, $LOCKET_PATCHES_RUNTIME_CLASS->playMediaActionSoundIfAllowed(${MEDIA_ACTION_SOUND_CLASS}I)V",
                            )
                        } else if (insn is RegisterRangeInstruction && insn.registerCount == 2) {
                            val rStart = method.smaliRegisterName(insn.startRegister)
                            val rEnd = method.smaliRegisterName(insn.startRegister + 1)
                            method.replaceInstruction(
                                idx,
                                "invoke-static/range {$rStart .. $rEnd}, $LOCKET_PATCHES_RUNTIME_CLASS->playMediaActionSoundIfAllowed(${MEDIA_ACTION_SOUND_CLASS}I)V",
                            )
                        }
                    }
                }
            }
            return@execute
        }
        shouldPlayMethod.guardBooleanReturnEarly(
            PatchFeatureId.FORCE_SILENT_SHUTTER,
            returnValue = false,
        )

        // 2. Coroutine inner-class playSound guards via LocketPolicyKernel.
        val photoOutputClass = mutableClassDefBy(shouldPlayShutterSoundFingerprint.classDef.type)
        val innerPrefix = photoOutputClass.type.removeSuffix(";") + "$"
        val innerClassTypes = linkedSetOf<String>()
        for (method in photoOutputClass.methods) {
            if (method.name != "capturePhoto" && method.name != "capturePhotoToFile") continue
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    val typeName = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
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

                LocketPolicyKernel.bindZeroedBooleanParameterGuard(
                    method = method,
                    featureId = PatchFeatureId.FORCE_SILENT_SHUTTER,
                    skipLabel = "cond_shutter_sound_stock",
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

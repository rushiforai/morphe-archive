/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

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
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val STARTUP_PASSIVE_LOC_KEY = "platform.location.allow_startup_passive_location"
private const val MEMORY_TRACKER_KEY = "platform.memory_tracker.enable"
private const val GALLERY_LOC_KEY = "platform.location.enable_gallery_submit_device_location"
private const val CPU_TRACKER_KEY = "platform.cpu_tracker.enable"
private const val SOCIAL_DATA_SHARING_KEY = "social@data_sharing@enabled"

private object StartupPassiveLocationFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(STARTUP_PASSIVE_LOC_KEY)),
)

private object MemoryAndGalleryLocationFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string(MEMORY_TRACKER_KEY),
        string(GALLERY_LOC_KEY),
    ),
)

private object CpuTrackerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(CPU_TRACKER_KEY)),
)

private object SocialDataSharingFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(string(SOCIAL_DATA_SHARING_KEY)),
)

@Suppress("unused")
val blockBackgroundTrackersPatch = patch(
    name = "Block background trackers",
    description = "Opt-in toggle in Zaxor Settings to disable startup/gallery passive GPS location, CPU/RAM telemetry trackers, and social data sharing.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.BLOCK_BACKGROUND_TRACKERS, selfReportedHook = true)
        check(StartupPassiveLocationFingerprint.matchAll(1..1).size == 1)
        check(MemoryAndGalleryLocationFingerprint.matchAll(1..1).size == 1)
        check(CpuTrackerFingerprint.matchAll(1..1).size == 1)
        check(SocialDataSharingFingerprint.matchAll(1..1).size == 1)

        fun patchIntKeys(
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            keys: List<String>,
        ) {
            val insns = method.implementation!!.instructions.toList()
            val sites = keys.map { key ->
                val keyIdx = insns.indices.single { idx ->
                    ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == key
                }
                val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
                val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 16, insns.size - 1)).first { idx ->
                    val ins = insns[idx]
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                        ?: (ins as? RegisterRangeInstruction)?.startRegister
                    ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                        ref != null &&
                        ref.returnType == "I" &&
                        ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
                        firstArg == keyReg &&
                        insns[idx + 1].opcode == Opcode.MOVE_RESULT
                }
                val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
                (invokeIdx + 2) to reg
            }.sortedByDescending { it.first }

            sites.forEach { (insertAt, reg) ->
                method.addInstructions(
                    insertAt,
                    """
                        invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterBackgroundTrackerFlag(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        }

        val m1 = StartupPassiveLocationFingerprint.method
        val m2 = MemoryAndGalleryLocationFingerprint.method
        val m3 = CpuTrackerFingerprint.method
        val m4 = SocialDataSharingFingerprint.method

        patchIntKeys(m1, listOf(STARTUP_PASSIVE_LOC_KEY))
        patchIntKeys(m2, listOf(MEMORY_TRACKER_KEY, GALLERY_LOC_KEY))
        patchIntKeys(m3, listOf(CPU_TRACKER_KEY))
        patchIntKeys(m4, listOf(SOCIAL_DATA_SHARING_KEY))

        registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, m1)
        registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, m2)
        registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, m3)
        registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, m4)
        attachZaxorSettings("attachBlockBackgroundTrackers")
    }
}

/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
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
private const val VOIP_NATIVE_CALL_LOG_KEY = "features@voip@log_for_native_call"
private const val SYNC_DAILY_LOG_KEY = "features@sync_messages@logging@enable_daily_log"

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

private object VoipNativeCallLogFingerprint : Fingerprint(
    filters = listOf(string(VOIP_NATIVE_CALL_LOG_KEY)),
)

private object SyncDailyLogFingerprint : Fingerprint(
    filters = listOf(string(SYNC_DAILY_LOG_KEY)),
)

internal val blockBackgroundTrackersPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, zaloRemoteConfigPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.BLOCK_BACKGROUND_TRACKERS, selfReportedHook = true)
        registerRemoteConfigCapability(RemoteConfigCap.TRACKERS)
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

        VoipNativeCallLogFingerprint.matchAll(1..4).forEach { match ->
            patchIntKeys(match.method, listOf(VOIP_NATIVE_CALL_LOG_KEY))
            registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, match.method)
        }
        SyncDailyLogFingerprint.matchAll(1..4).forEach { match ->
            patchIntKeys(match.method, listOf(SYNC_DAILY_LOG_KEY))
            registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, match.method)
        }
        RootDetectionFingerprint.matchAll(0..2).forEach { match ->
            val m = match.method
            val firstInsn = m.implementation!!.instructions.first()
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $ZAXOR_EXTRAS->isRootDetectionDisabled()Z
                    move-result v0
                    if-eqz v0, :zaxor_root_orig
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_root_orig", firstInsn),
            )
            registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, m)
        }
        attachZaxorSettings("attachBlockBackgroundTrackers")
    }
}

private object RootDetectionFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        string("test-keys"),
        string("/system/app/Superuser.apk"),
        string("/system/xbin/which"),
    ),
)

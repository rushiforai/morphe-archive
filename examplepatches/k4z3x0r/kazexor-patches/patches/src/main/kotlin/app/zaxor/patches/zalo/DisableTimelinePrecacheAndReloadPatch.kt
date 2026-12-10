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

private const val TIMELINE_PRECACHE_VIDEO_KEY = "social@timeline@precache_video@enable"
private const val TIMELINE_AUTO_RELOAD_KEY = "social@timeline@auto_reload_feed@enable"

private object TimelinePrecacheVideoFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string(TIMELINE_PRECACHE_VIDEO_KEY)),
)

private object TimelineAutoReloadFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string(TIMELINE_AUTO_RELOAD_KEY)),
)

@Suppress("unused")
val disableTimelinePrecacheAndReloadPatch = patch(
    name = "Disable Timeline precache and reload",
    description = "Opt-in toggle in Zaxor Settings to disable Timeline background video precaching and stop Timeline from auto-reloading to the top.",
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
        registerApplied(PatchId.DISABLE_TIMELINE_PRECACHE_AND_RELOAD, selfReportedHook = true)
        check(TimelinePrecacheVideoFingerprint.matchAll(1..1).size == 1)
        check(TimelineAutoReloadFingerprint.matchAll(1..1).size == 1)

        fun patchKey(
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            key: String,
        ) {
            val insns = method.implementation!!.instructions.toList()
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
            method.addInstructions(
                invokeIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterTimelinePrecacheFlag(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        val precacheMethod = TimelinePrecacheVideoFingerprint.method
        val reloadMethod = TimelineAutoReloadFingerprint.method

        patchKey(precacheMethod, TIMELINE_PRECACHE_VIDEO_KEY)
        patchKey(reloadMethod, TIMELINE_AUTO_RELOAD_KEY)

        registerTouched(PatchId.DISABLE_TIMELINE_PRECACHE_AND_RELOAD, precacheMethod)
        registerTouched(PatchId.DISABLE_TIMELINE_PRECACHE_AND_RELOAD, reloadMethod)
        attachZaxorSettings("attachDisableTimelinePrecacheReload")
    }
}

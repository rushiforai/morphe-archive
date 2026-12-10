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

private const val COVER_SHARE_KEY = "social@profile@cover_default_share_feed"
private const val AVATAR_SHARE_KEY = "social@profile@avatar_default_share_feed"
private const val BIO_SHARE_KEY = "social@profile@bio_default_share_feed"

private object AvatarCoverShareFeedFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string(COVER_SHARE_KEY),
        string(AVATAR_SHARE_KEY),
    ),
)

private object BioShareFeedFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string(BIO_SHARE_KEY)),
)

@Suppress("unused")
val disableAutoShareProfilePatch = patch(
    name = "Disable auto-share profile updates",
    description = "Opt-in toggle in Zaxor Settings to uncheck auto-sharing avatar, cover photo, and bio edits to Timeline by default.",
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
        registerApplied(PatchId.DISABLE_AUTO_SHARE_PROFILE_UPDATES, selfReportedHook = true)
        check(AvatarCoverShareFeedFingerprint.matchAll(1..1).size == 1)
        check(BioShareFeedFingerprint.matchAll(1..1).size == 1)

        fun patchShareKeys(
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
                        invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterAutoShareProfileFlag(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        }

        val avatarCoverMethod = AvatarCoverShareFeedFingerprint.method
        val bioMethod = BioShareFeedFingerprint.method

        patchShareKeys(avatarCoverMethod, listOf(COVER_SHARE_KEY, AVATAR_SHARE_KEY))
        patchShareKeys(bioMethod, listOf(BIO_SHARE_KEY))

        registerTouched(PatchId.DISABLE_AUTO_SHARE_PROFILE_UPDATES, avatarCoverMethod)
        registerTouched(PatchId.DISABLE_AUTO_SHARE_PROFILE_UPDATES, bioMethod)
        attachZaxorSettings("attachDisableAutoShareProfile")
    }
}

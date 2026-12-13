/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/CloneCompatPatch.kt
package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.CLONE_COMPAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val cloneCompatPatch = bytecodePatch(
    name = "Clone package authority & IPC shim",
    description = "Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CLONE_COMPAT)
        var patched = 0

        // 1) Encrypted backup prefs: keep packageName normalized to "com.facebook.orca"
        val backupTargets = mutableListOf<Pair<String, String>>()
        // 2) TAM attachment authority: rewrite "com.facebook.orca.tam-attachment" to runtime package authority
        val tamTargets = mutableListOf<Pair<String, String>>()
        // 3) ClientMessagePushDedupInfoProvider: rewrite authority & content URIs to runtime package
        val dedupTargets = mutableListOf<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                val strs = m.stringConstants()
                if (m.name == "<init>" && m.parameterTypes.isEmpty() &&
                    "autobackupprefs" in strs && "fbautobackupprefs" in strs
                ) {
                    backupTargets.add(cls.type to m.hookId())
                }
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                    "com.facebook.orca.tam-attachment" in strs &&
                    ".tam-attachment" in strs
                ) {
                    tamTargets.add(cls.type to m.hookId())
                }
                if ("com.facebook.orca.ClientMessagePushDedupInfoProvider" in strs ||
                    "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/mutestatus" in strs ||
                    "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/userfriendship" in strs
                ) {
                    dedupTargets.add(cls.type to m.hookId())
                }
            }
        }

        for ((clsType, methodId) in backupTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val pkgIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.name == "getPackageName" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
                } == true
            }
            if (pkgIdx >= 0 && code.getOrNull(pkgIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                val reg = (code[pkgIdx + 1] as OneRegisterInstruction).registerA
                m.addInstruction(pkgIdx + 2, "const-string/jumbo v$reg, \"com.facebook.orca\"")
                patched++
            }
        }

        for ((clsType, methodId) in tamTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (idx in code.indices.reversed()) {
                val ins = code[idx]
                if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                val str = ((ins as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                if (str == "com.facebook.orca.tam-attachment") {
                    val reg = (ins as OneRegisterInstruction).registerA
                    m.replaceInstruction(
                        idx,
                        "sget-object v$reg, $CLONE_COMPAT_CLASS->TAM_ATTACHMENT_AUTHORITY:Ljava/lang/String;",
                    )
                    patched++
                }
            }
        }

        val replacements = mapOf(
            "com.facebook.orca.ClientMessagePushDedupInfoProvider" to
                "$CLONE_COMPAT_CLASS->PUSH_DEDUP_AUTHORITY:Ljava/lang/String;",
            "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/mutestatus" to
                "$CLONE_COMPAT_CLASS->PUSH_DEDUP_MUTE_URI:Ljava/lang/String;",
            "content://com.facebook.orca.ClientMessagePushDedupInfoProvider/userfriendship" to
                "$CLONE_COMPAT_CLASS->PUSH_DEDUP_FRIENDSHIP_URI:Ljava/lang/String;",
        )
        for ((clsType, methodId) in dedupTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (idx in code.indices.reversed()) {
                val ins = code[idx]
                if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                val str = ((ins as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                val field = replacements[str] ?: continue
                val reg = (ins as OneRegisterInstruction).registerA
                m.replaceInstruction(idx, "sget-object v$reg, $field")
                patched++
            }
        }

        if (patched < 3) {
            throw PatchException("Messenger cloneCompat: Expected >= 3 runtime compat patches, applied $patched")
        }
    }
}

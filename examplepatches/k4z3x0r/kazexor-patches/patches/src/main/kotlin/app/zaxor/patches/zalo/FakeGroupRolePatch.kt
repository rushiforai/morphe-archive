/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object GroupAdminRoleCheckFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    filters = listOf(string("isGroupAdmin")),
)

internal val fakeGroupRolePatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.FAKE_GROUP_ROLE, selfReportedHook = true)
        GroupAdminRoleCheckFingerprint.matchAll(0..1).forEach { match ->
            val method = match.method
            val insns = method.implementation?.instructions?.toList().orEmpty()
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN }
            if (retIdx >= 0) {
                val reg = (insns[retIdx] as OneRegisterInstruction).registerA
                method.addInstructions(
                    retIdx,
                    """
                        invoke-static/range {v$reg .. v$reg}, $FAKE_GROUP_ROLE_CONTROLLER->filterIsAdmin(Z)Z
                        move-result v$reg
                    """.trimIndent(),
                )
                registerHooks(PatchId.FAKE_GROUP_ROLE, method)
            }
        }
        attachZaxorSettings("attachFakeGroupRole")
    }
}

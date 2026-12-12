/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ProtectedChatFreedomPatch.kt
// Kotlin / Morphe Patcher 2.x / Clean-room opt-in capture, screenshot, copy & forward freedom in protected chats

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/** Chat-privacy block-sharing enforcement flag (`"chat.chat_privacy.block_sharing_enable"`). */
private object ChatPrivacyBlockSharingFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("chat.chat_privacy.block_sharing_enable"),
    ),
)

/** Chat-privacy master gate (`"chat.chat_privacy.enable"`). */
private object ChatPrivacyMasterEnableFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("chat.chat_privacy.enable"),
    ),
)

internal val protectedChatFreedomPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.PROTECTED_CHAT_FREEDOM)

        // 1. Install Activity lifecycle FLAG_SECURE clearer (strictly opt-in default=false, preserves passcode/vault screens).
        val attach = mainApplicationAttachBaseContext()
        val installRef = "$PROTECTED_CHAT_FREEDOM->install(Landroid/content/Context;)V"
        if (attach.implementation!!.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == installRef
            }) {
            var insertIndex = attachBaseContextSuperIndex(attach) + 1
            if ((attach.implementation!!.instructions.getOrNull(insertIndex) as? ReferenceInstruction)
                    ?.reference?.toString() == "$ZAXOR_LOG->install(Landroid/content/Context;)V") {
                insertIndex++
            }
            attach.addInstructions(insertIndex, "invoke-static/range {p0 .. p0}, $installRef")
        }

        // 2. Hook chat-privacy sharing/protection enforcement getters so opt-in mode unlocks copy/forward/save cleanly.
        check(ChatPrivacyBlockSharingFingerprint.matchAll(1..1).size == 1)
        check(ChatPrivacyMasterEnableFingerprint.matchAll(1..1).size == 1)
        val blockSharing = ChatPrivacyBlockSharingFingerprint.method
        val masterEnable = ChatPrivacyMasterEnableFingerprint.method

        for (target in listOf(blockSharing, masterEnable)) {
            check(target.implementation!!.registerCount >= 2) {
                "ProtectedChatFreedom: ${target.definingClass}->${target.name} needs v0"
            }
            val origStart = target.implementation!!.instructions.first()
            target.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PROTECTED_CHAT_FREEDOM->shouldRelaxProtection()Z
                    move-result v0
                    if-eqz v0, :zaxor_keep_chat_protection
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_keep_chat_protection", origStart),
            )
        }

        registerTouched(PatchId.PROTECTED_CHAT_FREEDOM, attach)
        registerHooks(PatchId.PROTECTED_CHAT_FREEDOM, blockSharing, masterEnable)
        attachZaxorSettings("attachProtectedChatFreedom")
    }
}

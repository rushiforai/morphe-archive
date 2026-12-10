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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.literal
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

// 26.12.01 unified both direct/group text typing (ann.b == 0) and voice recording (ann.b == 2)
// into SendTypingUseCase (bnn.a(ann, boolean)).
private object SendTypingUseCaseFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Z"),
    filters = listOf(
        literal(10000),
        string("MessageRepository"),
        literal(3000),
        literal(3600001),
        string("SendTypingUseCase"),
    ),
)

@Suppress("unused")
val hideTextTypingPatch = patch(
    name = "Hide text typing",
    description = "Hide outgoing text typing and voice recording indicators in direct and group chats when enabled in Zaxor Settings.",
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
        registerApplied(PatchId.HIDE_TEXT_TYPING)
        check(SendTypingUseCaseFingerprint.matchAll(1..1).size == 1)
        val method = SendTypingUseCaseFingerprint.method
        val paramType = method.parameterTypes[0].toString()
        val typeField = classDefBy(paramType).fields.single {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I"
        }
        val impl = method.implementation!!
        check(impl.registerCount - 3 >= 2) { "SendTypingUseCase has fewer than 2 free local registers" }
        val first = impl.instructions.first()
        method.addInstructionsWithLabels(0, """
            move-object/from16 v0, p1
            if-eqz v0, :zaxor_send_typing
            iget v1, v0, $paramType->${typeField.name}:I
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0, v1}, $CHAT_OPTIONS->shouldHideTypingEvent(Landroid/content/Context;I)Z
            move-result v0
            if-eqz v0, :zaxor_send_typing
            return-void
        """.trimIndent(), ExternalLabel("zaxor_send_typing", first))
        registerHooks(PatchId.HIDE_TEXT_TYPING, method)
        attachZaxorSettings("attachTyping")
    }
}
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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object MessagesListFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        string("LatestMention"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
        literal(45),
    ),
)

// Chat-notification entry (q44.f(ContactProfile, vv3, Z, Z)V). Runs before the canEnterNotificationFlow
// gate, whose server forceNotify check returns true ahead of the native mute test.
private object ChatNotificationEntryFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Lcom/zing/zalo/control/ContactProfile;", "L", "Z", "Z"),
    filters = listOf(
        string("checkShowNotificationInternal ignore noti: "),
        string("Skip noti for msg ("),
    ),
)

@Suppress("unused")
val hideOfficialAccountsPatch = patch(
    name = "Hide OA accounts in Messages",
    description = "Hide OA accounts in Messages and/or mute their notifications. Both options are configurable in Zaxor Settings.",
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
        registerApplied(PatchId.HIDE_OA_ACCOUNTS_IN_MESSAGES)
        check(MessagesListFingerprint.matchAll(1..1).size == 1)
        val method = MessagesListFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        check(returns.size in 2..3)
        returns.reversed().forEach { index ->
            val register = (instructions[index] as OneRegisterInstruction).registerA
            check(register < 16)
            method.replaceInstruction(index,
                "invoke-static {v$register}, $OFFICIAL_ACCOUNTS->filterOfficialAccounts(Ljava/util/List;)Ljava/util/List;")
            method.addInstructions(index + 1, "move-result-object v$register\nreturn-object v$register")
        }

        check(ChatNotificationEntryFingerprint.matchAll(1..1).size == 1)
        val notification = ChatNotificationEntryFingerprint.method
        val notificationImpl = notification.implementation!!
        // Five parameter registers (this, profile, message, Z, Z) sit above v0, which is free at entry
        // (the first instruction overwrites it).
        check(notificationImpl.registerCount >= 6)
        val originalStart = notificationImpl.instructions.first()
        notification.addInstructionsWithLabels(0, """
            invoke-static {p1, p2}, $OFFICIAL_ACCOUNTS->shouldSuppressNotification(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zaxor_original_notification
            return-void
        """.trimIndent(), ExternalLabel("zaxor_original_notification", originalStart))

        registerHooks(PatchId.HIDE_OA_ACCOUNTS_IN_MESSAGES, method, notification)

        // Resolve ContactProfile's true isOfficialAccount()Z method dynamically (e.g. F2 in 26.12.01:
        // (this.t1 & 1) == 1, invoked right before JSONObject.has("menu") in ContactProfile.<init>(JSONObject))
        // and bake its name into OfficialAccounts so obfuscation shifts can never invert OA detection.
        val profileClass = classDefBy("Lcom/zing/zalo/control/ContactProfile;")
        val jsonCtor = profileClass.methods.single {
            it.name == "<init>" && it.parameterTypes.map { t -> t.toString() } == listOf("Lorg/json/JSONObject;")
        }
        val ctorIns = jsonCtor.implementation!!.instructions.toList()
        val menuIdx = ctorIns.indices.single { idx ->
            ((ctorIns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == "menu" &&
                idx >= 3 && ctorIns[idx - 3].opcode == Opcode.INVOKE_VIRTUAL
        }
        val officialCall = (ctorIns[menuIdx - 3] as ReferenceInstruction).reference as MethodReference
        check(officialCall.definingClass == "Lcom/zing/zalo/control/ContactProfile;" &&
            officialCall.parameterTypes.isEmpty() && officialCall.returnType == "Z") {
            "Unexpected ContactProfile isOfficialAccount call before \"menu\": $officialCall"
        }
        val officialMethod = profileClass.methods.single {
            it.name == officialCall.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val officialCode = officialMethod.implementation!!.instructions.toList()
        check(officialCode.any {
            it.opcode == Opcode.IGET &&
                ((it as ReferenceInstruction).reference as? FieldReference)?.type == "I"
        } && officialCode.any {
            it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 1
        } && officialCode.any { it.opcode == Opcode.AND_INT_2ADDR || it.opcode == Opcode.AND_INT_LIT8 }) {
            "ContactProfile.${officialCall.name}()Z does not match (type & 1) bitmask shape"
        }
        val oaExtension = mutableClassDefBy(OFFICIAL_ACCOUNTS)
        val flagStub = oaExtension.methods.single { it.name == "officialFlagMethodName" && it.parameterTypes.isEmpty() }
        repeat(flagStub.implementation!!.instructions.size) { flagStub.implementation!!.removeInstruction(0) }
        flagStub.addInstructions(0, "const-string v0, \"${officialCall.name}\"\nreturn-object v0")

        attachZaxorSettings("attachOAMessages")
    }
}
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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ChatRowCurrentTimeTextFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;",
    name = "getCurrentTimeText",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

private object TimeFormat12Or24Fingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("J", "Z"),
    filters = listOf(
        string("H:mm"),
        string("h:mm aa"),
    ),
)

@Suppress("unused")
val exactTimestampsPatch = patch(
    name = "Exact message timestamps",
    description = "Opt-in toggle in Zaxor Settings to show exact seconds (HH:mm:ss) on chat message timestamps.",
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
        registerApplied(PatchId.EXACT_MESSAGE_TIMESTAMPS)
        check(ChatRowCurrentTimeTextFingerprint.matchAll(1..1).size == 1)
        check(TimeFormat12Or24Fingerprint.matchAll(1..1).size == 1)

        val getTimeText = ChatRowCurrentTimeTextFingerprint.method
        val formatterRef = getTimeText.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single { it.parameterTypes == listOf("J") && it.returnType == "Ljava/lang/String;" }

        val format24 = mutableClassDefBy(formatterRef.definingClass).methods.single {
            it.name == formatterRef.name && it.parameterTypes == formatterRef.parameterTypes &&
                it.returnType == formatterRef.returnType
        }
        val impl24 = format24.implementation!!
        check(impl24.registerCount - 2 >= 1) { "24h timestamp formatter has no free local register" }
        val first24 = impl24.instructions.first()
        format24.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $EXACT_TIMESTAMPS->format24Hour(J)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :zaxor_original_24h
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_original_24h", first24),
        )

        val format12Or24 = TimeFormat12Or24Fingerprint.method
        val impl12 = format12Or24.implementation!!
        check(impl12.registerCount - 3 >= 1) { "12/24h timestamp formatter has no free local register" }
        val first12 = impl12.instructions.first()
        format12Or24.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $EXACT_TIMESTAMPS->format12Or24Hour(JZ)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :zaxor_original_12_24
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_original_12_24", first12),
        )

        registerHooks(PatchId.EXACT_MESSAGE_TIMESTAMPS, format24, format12Or24)
        attachZaxorSettings("attachExactTimestamps")
    }
}

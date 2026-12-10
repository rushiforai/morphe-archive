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
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTRACT_MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"
private const val EXTRACT_STRING = "Ljava/lang/String;"

private object ExtractMessageGateFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        string("rtf"),
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "equals"),
        opcode(Opcode.INSTANCE_OF),
        opcode(Opcode.CHECK_CAST),
        methodCall(name = "isEmpty", parameters = emptyList(), returnType = "Z"),
    ),
)

private object ExtractSendTextFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(EXTRACT_STRING, EXTRACT_STRING, "L", "L", "L", "Z", "Z", "L", "L"),
    filters = listOf(
        methodCall(definingClass = EXTRACT_STRING, name = "trim"),
        string("ENABLE_REMINDER_FROM_MESSAGE"),
        string("SRC_DETECT_TIME_REMINDER_FROM_MESSAGE"),
        string("1000403"),
    ),
)

@Suppress("unused")
val chatEntityExtractorPatch = patch(
    name = "Chat entity extractor",
    description = "100% offline extractor in Chat Info and Conversation menu that scans local messages to collect and 1-tap copy Vietnamese bank accounts (STK), phone numbers, links (with phishing alerts), and courier tracking codes.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(version = "26.12.01", minSdk = 32),
            AppTarget(version = null, minSdk = 26, isExperimental = true),
        ),
    ))

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CHAT_ENTITY_EXTRACTOR, selfReportedHook = true)
        check(ExtractMessageGateFingerprint.matchAll(1..1).size == 1)
        check(ExtractSendTextFingerprint.matchAll(1..1).size == 1)
        val messageType = ExtractMessageGateFingerprint.originalMethod.definingClass

        val loaderFp = object : Fingerprint(
            returnType = messageType,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            parameters = listOf(EXTRACT_MESSAGE_ID),
            filters = listOf(
                methodCall(parameters = listOf(EXTRACT_MESSAGE_ID), returnType = messageType),
                methodCall(parameters = listOf(EXTRACT_MESSAGE_ID), returnType = messageType),
            ),
        ) {}
        check(loaderFp.matchAll(1..1).size == 1)
        val loaderOwner = loaderFp.originalMethod.definingClass

        val loaderGetterFp = object : Fingerprint(
            returnType = loaderOwner,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            parameters = emptyList(),
            filters = listOf(
                opcode(Opcode.SGET_OBJECT),
                methodCall(name = "getValue", returnType = "Ljava/lang/Object;", location = MatchAfterImmediately()),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                checkCast(loaderOwner, location = MatchAfterImmediately()),
            ),
        ) {}
        val getterMatches = loaderGetterFp.matchAll(1..4)
        val getterMethod = getterMatches.minBy { it.originalMethod.implementation!!.instructions.count() }.originalMethod
        val loaderCls = classDefBy(loaderOwner)
        val listMethod = loaderCls.methods.single {
            it.parameterTypes.map(CharSequence::toString) == listOf("I", EXTRACT_STRING) &&
                it.returnType == "Ljava/util/List;"
        }

        val sendOriginal = ExtractSendTextFingerprint.originalMethod
        val sendCode = sendOriginal.implementation!!.instructions.toList()
        val buildIndex = sendCode.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.returnType == messageType && ref.parameterTypes.isEmpty()
                } == true
        }
        check(buildIndex >= 0) { "ChatEntityExtractor: message builder call not found" }
        val textParam = sendOriginal.implementation!!.registerCount - 9
        val buildCall = (sendCode[buildIndex] as ReferenceInstruction).reference as MethodReference
        val builderText = sendCode.take(buildIndex).mapNotNull { insn ->
            if (insn.opcode != Opcode.IPUT_OBJECT || (insn as TwoRegisterInstruction).registerA != textParam) {
                return@mapNotNull null
            }
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                ?.takeIf { it.definingClass == buildCall.definingClass && it.type == EXTRACT_STRING }
        }.single().let { "${it.definingClass}->${it.name}:${it.type}" }
        val builderMethod = classDefBy(buildCall.definingClass).methods.single {
            it.name == buildCall.name && it.parameterTypes.isEmpty() && it.returnType == messageType
        }
        val builderCode = builderMethod.implementation!!.instructions.toList()
        val textField = builderCode.indices.mapNotNull { idx ->
            val read = builderCode[idx]
            val write = builderCode.getOrNull(idx + 1) ?: return@mapNotNull null
            if (read.opcode != Opcode.IGET_OBJECT || write.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
            val src = (read as ReferenceInstruction).reference as FieldReference
            if ("${src.definingClass}->${src.name}:${src.type}" != builderText) return@mapNotNull null
            if ((write as TwoRegisterInstruction).registerA != (read as TwoRegisterInstruction).registerA) return@mapNotNull null
            ((write as ReferenceInstruction).reference as FieldReference)
                .takeIf { it.definingClass == messageType && it.type == EXTRACT_STRING }?.name
        }.single()

        bakeStringStub(
            CHAT_ENTITY_EXTRACTOR,
            "bakedStoreGetterClass",
            getterMethod.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.'),
        )
        bakeStringStub(CHAT_ENTITY_EXTRACTOR, "bakedStoreGetterMethod", getterMethod.name)
        bakeStringStub(CHAT_ENTITY_EXTRACTOR, "bakedListMessagesMethod", listMethod.name)
        bakeStringStub(CHAT_ENTITY_EXTRACTOR, "bakedMessageTextField", textField)

        installSharedConversationMenuHook(PatchId.CHAT_ENTITY_EXTRACTOR)
        enableConversationMenuContributor("isChatEntityExtractorPatchApplied")
        registerChatInfoRowFeature(PatchId.CHAT_ENTITY_EXTRACTOR, CHAT_ENTITY_EXTRACTOR)
        attachZaxorSettings("attachChatEntityExtractor")
    }
}

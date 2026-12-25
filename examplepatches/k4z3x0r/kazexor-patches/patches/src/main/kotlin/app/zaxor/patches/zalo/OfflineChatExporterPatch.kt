/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXPORT_MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"
private const val EXPORT_STRING = "Ljava/lang/String;"

private object ExportMessageGateFingerprint : Fingerprint(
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

private object ExportSendTextFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(EXPORT_STRING, EXPORT_STRING, "L", "L", "L", "Z", "Z", "L", "L"),
    filters = listOf(
        methodCall(definingClass = EXPORT_STRING, name = "trim"),
        string("ENABLE_REMINDER_FROM_MESSAGE"),
        string("SRC_DETECT_TIME_REMINDER_FROM_MESSAGE"),
        string("1000403"),
    ),
)

internal val offlineChatExporterPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.OFFLINE_CHAT_EXPORTER, selfReportedHook = true)
        check(ExportMessageGateFingerprint.matchAll(1..1).size == 1)
        check(ExportSendTextFingerprint.matchAll(1..1).size == 1)
        val messageType = ExportMessageGateFingerprint.originalMethod.definingClass

        // Structurally resolve Lxng (message store singleton) + its static getter + its (I, String)List loader.
        val loaderFp = object : Fingerprint(
            returnType = messageType,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            parameters = listOf(EXPORT_MESSAGE_ID),
            filters = listOf(
                methodCall(parameters = listOf(EXPORT_MESSAGE_ID), returnType = messageType),
                methodCall(parameters = listOf(EXPORT_MESSAGE_ID), returnType = messageType),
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
            it.parameterTypes.map(CharSequence::toString) == listOf("I", EXPORT_STRING) &&
                it.returnType == "Ljava/util/List;"
        }

        // Resolve text field on messageType structurally.
        val sendOriginal = ExportSendTextFingerprint.originalMethod
        val sendCode = sendOriginal.implementation!!.instructions.toList()
        val buildIndex = sendCode.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.returnType == messageType && ref.parameterTypes.isEmpty()
                } == true
        }
        check(buildIndex >= 0) { "ChatExporter: message builder call not found" }
        val textParam = sendOriginal.implementation!!.registerCount - 9
        val buildCall = (sendCode[buildIndex] as ReferenceInstruction).reference as MethodReference
        val builderText = sendCode.take(buildIndex).mapNotNull { insn ->
            if (insn.opcode != Opcode.IPUT_OBJECT || (insn as TwoRegisterInstruction).registerA != textParam) {
                return@mapNotNull null
            }
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                ?.takeIf { it.definingClass == buildCall.definingClass && it.type == EXPORT_STRING }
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
                .takeIf { it.definingClass == messageType && it.type == EXPORT_STRING }?.name
        }.single()

        bakeStringStub(
            CHAT_EXPORTER,
            "bakedStoreGetterClass",
            getterMethod.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.'),
        )
        bakeStringStub(CHAT_EXPORTER, "bakedStoreGetterMethod", getterMethod.name)
        bakeStringStub(CHAT_EXPORTER, "bakedListMessagesMethod", listMethod.name)
        bakeStringStub(CHAT_EXPORTER, "bakedMessageTextField", textField)

        // Optional calendar navigation. Derive both handlers from the same ChatView call site.
        // A missing or ambiguous route must leave the existing offline reader usable.
        val idField = classDefBy(messageType).fields.singleOrNull { it.type == EXPORT_MESSAGE_ID }
        val route = resolveCalendarRoute()
        if (idField != null && route != null) {
            bakeStringStub(CHAT_EXPORTER, "bakedCalendarIdField", idField.name)
            bakeStringStub(CHAT_EXPORTER, "bakedCalendarRoute", route)
        }

        installSharedConversationMenuHook(PatchId.OFFLINE_CHAT_EXPORTER)
        enableConversationMenuContributor("isChatExporterPatchApplied")
        registerChatInfoRowFeature(PatchId.OFFLINE_CHAT_EXPORTER, CHAT_EXPORTER)
        attachZaxorSettings("attachOfflineChatExporter")
    }
}

private const val OPEN_PARAM = "Lcom/zing/zalo/ui/chat/transfer/ChatOpenParam;"

private fun resolveCalendarRoute(): String? {
    val pair = classDefBy(ZALO_CHAT_VIEW).methods.mapNotNull { method ->
        val code = method.implementation?.instructions?.toList() ?: return@mapNotNull null
        val routes = code.indices.mapNotNull route@{ i ->
            if (i == 0 || code[i].opcode != Opcode.INVOKE_STATIC || code[i - 1].opcode != Opcode.IGET_OBJECT) {
                return@route null
            }
            val call = (code[i] as ReferenceInstruction).reference as? MethodReference ?: return@route null
            val field = (code[i - 1] as ReferenceInstruction).reference as? FieldReference ?: return@route null
            if (call.returnType != "V" || call.parameterTypes.map(CharSequence::toString) !=
                listOf(EXPORT_STRING, field.type, OPEN_PARAM)) return@route null
            field to call
        }
        routes.takeIf { it.size == 2 && it[0].first == it[1].first &&
            it[0].second.definingClass == it[1].second.definingClass && it[0].second.name != it[1].second.name }
    }.singleOrNull() ?: return null
    val host = pair.first().first
    val owner = pair.first().second.definingClass
    val methods = classDefBy(owner).methods.filter { method -> pair.any { it.second == method } }
    if (methods.size != 2) return null
    fun com.android.tools.smali.dexlib2.iface.Method.hasText(value: String) =
        implementation?.instructions?.any { ins ->
            ((ins as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                ?.string == value
        } == true
    val key = "STR_EXTRA_JUMP_TO_MESSAGE_ID"
    val direct = methods.singleOrNull { it.hasText(key) } ?: return null
    val group = methods.single { it != direct }
    val delegate = group.implementation?.instructions?.mapNotNull {
        (it as? ReferenceInstruction)?.reference as? MethodReference
    }?.singleOrNull { it.definingClass == owner && it.parameterTypes.lastOrNull()?.toString() == OPEN_PARAM }
        ?: return null
    if (classDefBy(owner).methods.none { it == delegate && it.hasText(key) && it.hasText("group_") }) return null
    fun binary(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')
    return listOf(binary(host.definingClass), host.name, binary(host.type), binary(owner), direct.name, group.name)
        .joinToString("|")
}

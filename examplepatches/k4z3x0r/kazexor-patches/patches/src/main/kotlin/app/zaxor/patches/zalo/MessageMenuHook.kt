/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MSG_MENU_VIEW = "Lcom/zing/zalo/ui/chat/contextmenu/MessageContextMenuView;"
private const val MSG_STRING = "Ljava/lang/String;"

private object SharedMsgMenuBuildFingerprint : Fingerprint(
    definingClass = MSG_MENU_VIEW,
    returnType = "Ljava/util/List;",
    parameters = listOf("L", "L", "Z"),
    filters = listOf(
        string("mChatView"),
        string("csc_msgmenu"),
        string("message_to_audio"),
    ),
)

private object SharedMsgMenuClickFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        checkCast(MSG_MENU_VIEW),
        fieldAccess(opcode = Opcode.SGET, name = "default_cm_reply"),
        fieldAccess(opcode = Opcode.SGET, name = "default_cm_copy"),
        fieldAccess(opcode = Opcode.SGET, name = "default_cm_delete"),
        string("csc_msgmenu"),
    ),
)

private object SharedMsgMenuDispatchFingerprint : Fingerprint(
    definingClass = MSG_MENU_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "L", MSG_STRING),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "default_cm_reply"),
        fieldAccess(opcode = Opcode.SGET, name = "default_cm_copy"),
        fieldAccess(opcode = Opcode.SGET, name = "default_cm_delete"),
        string("csc_msgmenu"),
    ),
)

private object SharedMsgTextGateFingerprint : Fingerprint(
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

private object SharedMsgSendTextFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(MSG_STRING, MSG_STRING, "L", "L", "L", "Z", "Z", "L", "L"),
    filters = listOf(
        methodCall(definingClass = MSG_STRING, name = "trim"),
        string("ENABLE_REMINDER_FROM_MESSAGE"),
        string("SRC_DETECT_TIME_REMINDER_FROM_MESSAGE"),
        string("1000403"),
    ),
)

private object SharedMsgLocalPathFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Z"),
    filters = listOf(
        string("chat_forward"),
        string("csc_message"),
        methodCall(parameters = listOf("Ljava/lang/Boolean;"), returnType = MSG_STRING),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "ROLLED"),
        string("Check storage limit: Avail="),
        literal(2510077),
    ),
)

private const val MSG_MENU_APPEND_REF =
    "$MESSAGE_MENU_REGISTRY->appendAll(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;"
private const val MSG_MENU_CLICK_REF =
    "$MESSAGE_MENU_REGISTRY->onMenuTap(Ljava/lang/Object;ILjava/lang/Object;)Z"

/**
 * Idempotently installs the single shared message long-press menu hook into
 * the menu builder and the native item callback and bakes the structurally resolved message text field
 * and local media path getter into {@code MessageMenuRegistry}.
 */
internal fun installSharedMessageMenuHook(patchId: String) {
    check(SharedMsgMenuBuildFingerprint.matchAll(1..1).size == 1)
    val legacyClick = SharedMsgMenuClickFingerprint.matchAll(0..1).singleOrNull()

    val menuBuild = SharedMsgMenuBuildFingerprint.method
    val buildCode = checkNotNull(menuBuild.implementation).instructions.toList()
    if (buildCode.none { (it as? ReferenceInstruction)?.reference?.toString() == MSG_MENU_APPEND_REF }) {
        // Resolve the menu item class from y6(Lulg)List or check-cast inside x6 (Lhb6; in 26.12.01).
        val itemClassDescriptor = buildCode.mapNotNull { ins ->
            if (ins.opcode != Opcode.CHECK_CAST) return@mapNotNull null
            val ref = (ins as ReferenceInstruction).reference.toString()
            if (!ref.startsWith("L") || ref.startsWith("Ljava/") || ref.startsWith("Landroid/") || ref.startsWith("Lcom/zing/")) {
                return@mapNotNull null
            }
            val cls = classDefByOrNull(ref) ?: return@mapNotNull null
            val hasThreeArgCtor = cls.methods.any { m ->
                m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf("I", MSG_STRING, "I")
            }
            if (hasThreeArgCtor) ref else null
        }.first()
        val itemClassName = itemClassDescriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
        bakeStringStub(MESSAGE_MENU_REGISTRY, "bakedItemClass", itemClassName)

        // Structurally resolve Lh04 text field and local path getter (zero hardcoded obfuscated names).
        check(SharedMsgTextGateFingerprint.matchAll(1..1).size == 1)
        check(SharedMsgSendTextFingerprint.matchAll(1..1).size == 1)
        val messageType = SharedMsgTextGateFingerprint.originalMethod.definingClass
        val sendOriginal = SharedMsgSendTextFingerprint.originalMethod
        val sendCode = sendOriginal.implementation!!.instructions.toList()
        val buildIndex = sendCode.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.returnType == messageType && ref.parameterTypes.isEmpty()
                } == true
        }
        check(buildIndex >= 0) { "MessageMenuHook: message builder call not found" }
        val textParam = sendOriginal.implementation!!.registerCount - 9
        val buildCall = (sendCode[buildIndex] as ReferenceInstruction).reference as MethodReference
        val builderText = sendCode.take(buildIndex).mapNotNull { insn ->
            if (insn.opcode != Opcode.IPUT_OBJECT || (insn as TwoRegisterInstruction).registerA != textParam) {
                return@mapNotNull null
            }
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                ?.takeIf { it.definingClass == buildCall.definingClass && it.type == MSG_STRING }
        }.single().let { "${it.definingClass}->${it.name}:${it.type}" }
        val builderMethod = classDefBy(buildCall.definingClass).methods.single {
            it.name == buildCall.name && it.parameterTypes.isEmpty() && it.returnType == messageType
        }
        val builderCode = builderMethod.implementation!!.instructions.toList()
        val textFieldName = builderCode.indices.mapNotNull { idx ->
            val read = builderCode[idx]
            val write = builderCode.getOrNull(idx + 1) ?: return@mapNotNull null
            if (read.opcode != Opcode.IGET_OBJECT || write.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
            val src = (read as ReferenceInstruction).reference as FieldReference
            if ("${src.definingClass}->${src.name}:${src.type}" != builderText) return@mapNotNull null
            if ((write as TwoRegisterInstruction).registerA != (read as TwoRegisterInstruction).registerA) return@mapNotNull null
            ((write as ReferenceInstruction).reference as FieldReference)
                .takeIf { it.definingClass == messageType && it.type == MSG_STRING }?.name
        }.single()
        bakeStringStub(MESSAGE_MENU_REGISTRY, "bakedTextField", textFieldName)

        check(SharedMsgLocalPathFingerprint.matchAll(1..1).size == 1)
        val localPathCall = (SharedMsgLocalPathFingerprint.instructionMatches[2].instruction as ReferenceInstruction)
            .reference as MethodReference
        bakeStringStub(MESSAGE_MENU_REGISTRY, "bakedLocalPathMethod", localPathCall.name)

        // Hook every return-object of x6 in-place (descending index order) so branches jumping
        // directly to return-object never bypass appendAll, and assert p0..p2 are never overwritten
        // and no return-object sits inside a try block.
        val menuImpl = menuBuild.implementation!!
        val totalRegs = menuImpl.registerCount
        val localCount = totalRegs - 4
        check(localCount >= 4) { "MessageContextMenuView.x6 lacks 4 local registers: $localCount" }
        val p0Reg = totalRegs - 4
        val p1Reg = totalRegs - 3
        val p2Reg = totalRegs - 2
        assertRegistersNotWritten(buildCode, intArrayOf(p0Reg, p1Reg, p2Reg), "MessageContextMenuView.x6")

        val codeUnitOffsets = IntArray(buildCode.size)
        var off = 0
        for (i in buildCode.indices) {
            codeUnitOffsets[i] = off
            off += buildCode[i].codeUnits
        }
        val returnIndices = buildCode.indices.filter { buildCode[it].opcode == Opcode.RETURN_OBJECT }
        check(returnIndices.isNotEmpty()) { "MessageContextMenuView.x6 has no return-object" }
        for (retIdx in returnIndices.sortedDescending()) {
            val retOff = codeUnitOffsets[retIdx]
            val inTry = menuImpl.tryBlocks.any { tb ->
                retOff >= tb.startCodeAddress && retOff < tb.startCodeAddress + tb.codeUnitCount
            }
            check(!inTry) { "MessageContextMenuView.x6 return-object at $retIdx is inside a try block" }
            val retReg = (buildCode[retIdx] as OneRegisterInstruction).registerA
            val temps = (0 until minOf(localCount, 16)).filter { it != retReg }.take(3)
            check(temps.size == 3) { "Unable to pick 3 scratch registers for return v$retReg" }
            val (t0, t1, t2) = temps
            if (retReg < 16) {
                menuBuild.replaceInstruction(retIdx, "move-object/from16 v$t0, p0")
                menuBuild.addInstructions(
                    retIdx + 1,
                    """
                        move-object/from16 v$t1, p1
                        move-object/from16 v$t2, p2
                        invoke-static {v$retReg, v$t0, v$t1, v$t2}, $MSG_MENU_APPEND_REF
                        move-result-object v$retReg
                        return-object v$retReg
                    """.trimIndent(),
                )
            } else {
                val (r0, r1, r2, r3) = listOf(0, 1, 2, 3)
                menuBuild.replaceInstruction(retIdx, "move-object/from16 v$r0, v$retReg")
                menuBuild.addInstructions(
                    retIdx + 1,
                    """
                        move-object/from16 v$r1, p0
                        move-object/from16 v$r2, p1
                        move-object/from16 v$r3, p2
                        invoke-static {v$r0, v$r1, v$r2, v$r3}, $MSG_MENU_APPEND_REF
                        move-result-object v$r0
                        move-object/from16 v$retReg, v$r0
                        return-object v$retReg
                    """.trimIndent(),
                )
            }
        }
    }

    if (legacyClick == null) {
        // The preview build dispatches the selected action in a separate instance
        // method. Its caller still owns the native dismiss/keep-open decision.
        check(SharedMsgMenuDispatchFingerprint.matchAll(1..1).size == 1)
        val dispatch = SharedMsgMenuDispatchFingerprint.method
        val messageType = menuBuild.parameterTypes[0].toString()
        val sessionType = menuBuild.parameterTypes[1].toString()
        check(!AccessFlags.STATIC.isSet(dispatch.accessFlags))
        check(dispatch.parameterTypes.map(CharSequence::toString) == listOf("I", messageType, MSG_STRING))
        val session = classDefBy(MSG_MENU_VIEW).instanceFields.single { it.type == sessionType }
        bakeStringStub(MESSAGE_MENU_REGISTRY, "bakedSessionField", session.name)
        enableMessageMenuContributor("isScopedDispatcherApplied")
        val implementation = checkNotNull(dispatch.implementation)
        val paramStart = implementation.registerCount - 4
        check(paramStart > 0 && paramStart + 2 <= 255)
        val code = implementation.instructions.toList()
        if (code.none { (it as? ReferenceInstruction)?.reference?.toString() == MSG_MENU_CLICK_REF }) {
            val first = code.first()
            check(first.opcode == Opcode.MOVE_OBJECT_FROM16 &&
                first is TwoRegisterInstruction && first.registerA == 0 && first.registerB == paramStart) {
                "Message menu dispatcher entry no longer overwrites v0 with the menu receiver"
            }
            dispatch.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p2}, $MSG_MENU_CLICK_REF
                    move-result v0
                    if-eqz v0, :native_message_action
                    return-void
                """.trimIndent(),
                ExternalLabel("native_message_action", first),
            )
        }
        registerHooks(patchId, menuBuild, dispatch)
        return
    }

    val menuClick = legacyClick.method
    val clickCode = checkNotNull(menuClick.implementation).instructions.toList()
    if (clickCode.none { (it as? ReferenceInstruction)?.reference?.toString() == MSG_MENU_CLICK_REF }) {
        // The four-argument helper is called while constructing the menu. The actual tap
        // callback reads the selected item id and current message before branching to actions.
        val messageType = menuBuild.parameterTypes[0].toString()
        val sessionType = menuBuild.parameterTypes[1].toString()
        val session = classDefBy(MSG_MENU_VIEW).instanceFields.single { it.type == sessionType }
        bakeStringStub(MESSAGE_MENU_REGISTRY, "bakedSessionField", session.name)
        val guard = clickCode.indexOfFirst { it.opcode == Opcode.IF_NEZ }
        check(guard >= 3 && guard + 2 < clickCode.size)
        fun fieldAt(index: Int, op: Opcode, owner: String, type: String): TwoRegisterInstruction {
            val ins = clickCode[index]
            val field = (ins as ReferenceInstruction).reference as FieldReference
            check(ins.opcode == op && field.definingClass == owner && field.type == type)
            return ins as TwoRegisterInstruction
        }
        val msg = fieldAt(guard - 1, Opcode.IGET_OBJECT, MSG_MENU_VIEW, messageType)
        val label = fieldAt(guard - 2, Opcode.IGET_OBJECT, MSG_MENU_VIEW, MSG_STRING)
        val itemType = (clickCode.take(guard).last { it.opcode == Opcode.CHECK_CAST } as ReferenceInstruction)
            .reference.toString()
        check(buildCode.any { it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == itemType })
        val id = fieldAt(guard - 3, Opcode.IGET, itemType, "I")
        val branch = clickCode[guard] as BuilderOffsetInstruction
        val exit = clickCode[guard + 1] as BuilderOffsetInstruction
        check(exit.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32))
        check(branch.target.location.index == guard + 2 && (branch as OneRegisterInstruction).registerA == msg.registerA)
        val next = clickCode[guard + 2]
        val cleanup = checkNotNull(exit.target.location.instruction)
        check(next.opcode == Opcode.IGET_OBJECT && cleanup.opcode == Opcode.IGET_BOOLEAN)
        next as TwoRegisterInstruction
        cleanup as TwoRegisterInstruction
        check(next.registerB == msg.registerA && cleanup.registerB == msg.registerB && label.registerB == msg.registerB)
        val scratch = next.registerA
        checkMessageTapRegisters(msg.registerB, id.registerA, msg.registerA, label.registerA, scratch, cleanup.registerA)
        // Both successors overwrite scratch before reading it. Consumed taps follow the
        // existing dismissal path, including its keep-open flag and Kotlin Unit return.
        menuClick.addInstructionsWithLabels(
            guard,
            """
                if-eqz v${msg.registerA}, :native_exit
                invoke-static {v${msg.registerB}, v${id.registerA}, v${msg.registerA}}, $MSG_MENU_CLICK_REF
                move-result v$scratch
                if-nez v$scratch, :native_exit
            """.trimIndent(),
            ExternalLabel("native_exit", exit),
        )
    }

    registerHooks(patchId, menuBuild, menuClick)
}

/** Bakes a boolean feature-applied flag on {@code MessageMenuRegistry} to {@code true}. */
internal fun enableMessageMenuContributor(flagMethodName: String) {
    val registryCls = mutableClassDefBy(MESSAGE_MENU_REGISTRY)
    val flagMethod = registryCls.methods.single {
        it.name == flagMethodName && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    flagMethod.replaceInstruction(0, "const/4 v0, 0x1")
}

internal fun checkMessageTapRegisters(menu: Int, id: Int, message: Int, label: Int, scratch: Int, cleanup: Int) {
    val registers = listOf(menu, id, message, label, scratch)
    check(registers.all { it in 0..15 } && registers.distinct().size == registers.size && scratch == cleanup) {
        "Unsafe message menu dispatch registers"
    }
}

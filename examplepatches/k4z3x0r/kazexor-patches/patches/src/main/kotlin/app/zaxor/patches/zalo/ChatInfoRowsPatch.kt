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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Shared ChatInfo ("Options" / right menu) rows: one hook adds feature rows to the list Zalo is about to
// show, one hook routes clicks on them by row id. Every ChatInfo variant goes through both: the legacy
// builders (user, group, OA, My Documents, disbanded group) and the v2 ones (user, group, OA) all
// subclass the same abstract list builder (fc1), whose B() has a single caller (cy0.run, background
// executor), and every row click goes through l14.f -> fc1.M(a04).
// Evidence: analysis/zalo/notes/chat-file-keeper-conversation-toggle.md (Zalo 26.12.01).

private const val CHAT_INFO_VIEW = "Lcom/zing/zalo/ui/chat/rightmenu/ChatInfoView;"
private const val CONVERSATION = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
private const val INSTALL_FEATURES = "installFeatures"

/** `ChatInfoView.Q6()`: the current option list builder (abstract fc1), with its "chatInfoPresenter" check. */
private object ChatInfoPresenterFingerprint : Fingerprint(
    definingClass = CHAT_INFO_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string("chatInfoPresenter")),
)

/** `l14.f(RecyclerView, I, View)`: resolves the clicked row and calls `fc1.M(a04)`. */
internal object ChatInfoClickFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView;", "I", "Landroid/view/View;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = CHAT_INFO_VIEW),
        methodCall(parameters = listOf("I", "Ljava/util/List;"), returnType = "Ljava/lang/Object;"),
    ),
)

/** `ChatInfoView.c7(xt3, Z)I`: ChatInfo type; starts with `chat.h` (Conversation) then `Conversation.b` (uid). */
private object ChatInfoTypeFingerprint : Fingerprint(
    definingClass = CHAT_INFO_VIEW,
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "Z"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = CONVERSATION),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = CONVERSATION, type = "Ljava/lang/String;",
            location = MatchAfterImmediately()),
        literal(6),
        literal(2),
        literal(4),
        literal(3),
    ),
)

/**
 * `Conversation.c()`: display name. Groups read the group (`f(Z)` -> `jrb.c`), users go through the
 * alias-aware name formatter.
 */
internal object ConversationNameFingerprint : Fingerprint(
    definingClass = CONVERSATION,
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = CONVERSATION, parameters = listOf("Z")),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "Ljava/lang/String;",
            parameters = listOf("I", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Z")),
    ),
)

private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldRef get() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun FieldReference.smali() = "$definingClass->$name:$type"
private fun Method.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * Replaces the body of the extension placeholder [className]`.`[name] with [body], using [locals] local
 * registers on top of the parameters.
 */
private fun rewriteExtensionStub(className: String, name: String, locals: Int, body: String) {
    val stub = mutableClassDefBy(className).methods.single { it.name == name }
    val implementation = stub.implementation as MutableMethodImplementation
    check(implementation.tryBlocks.isEmpty()) { "$className.$name has try blocks" }
    val parameters = (if (AccessFlags.STATIC.isSet(stub.accessFlags)) 0 else 1) +
        stub.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2.toInt() else 1.toInt() }
    val registerCount = MutableMethodImplementation::class.java.getDeclaredField("registerCount")
    registerCount.isAccessible = true
    registerCount.setInt(implementation, locals + parameters)
    repeat(implementation.instructions.size) { implementation.removeInstruction(0) }
    stub.addInstructionsWithLabels(0, body.trimIndent())
}

/**
 * Hidden dependency of every patch with a ChatInfo row. Patches depending on it call
 * [registerChatInfoRowFeature] from their execute block.
 */
internal val chatInfoRowsPatch = patch {
    extendWith("extensions/zalo.mpe")

    execute {
        // ---------- resolve Zalo's members ----------
        check(ChatInfoPresenterFingerprint.matchAll(1..1).size == 1)
        val presenter = ChatInfoPresenterFingerprint.originalMethod.returnType
        val presenterClass = classDefBy(presenter)
        check(AccessFlags.ABSTRACT.isSet(presenterClass.accessFlags)) { "ChatInfo presenter $presenter is not abstract" }
        val buildList = presenterClass.methods.single {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "Ljava/util/ArrayList;" && it.parameterTypes.isEmpty()
        }

        // fc1.C(): `iget-object fc1.f (xt3)`, null check, "mCurrentChat" exception.
        val currentChatGetter = presenterClass.methods.single { method ->
            val code = method.implementation?.instructions?.toList() ?: return@single false
            method.parameterTypes.isEmpty() && code.firstOrNull()?.opcode == Opcode.IGET_OBJECT &&
                code.first().fieldRef?.definingClass == presenter && code.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "mCurrentChat"
                }
        }
        val currentChatField = currentChatGetter.implementation!!.instructions.first().fieldRef!!
        check(currentChatField.type == currentChatGetter.returnType)

        check(ChatInfoTypeFingerprint.matchAll(1..1).size == 1)
        val conversationField = ChatInfoTypeFingerprint.instructionMatches[0].instruction.fieldRef!!
        val conversationUid = ChatInfoTypeFingerprint.instructionMatches[1].instruction.fieldRef!!
        check(conversationField.definingClass == currentChatField.type) { "Conversation field is not on the chat type" }

        check(ConversationNameFingerprint.matchAll(1..1).size == 1)
        val conversationName = ConversationNameFingerprint.originalMethod

        // ChatInfoView.U6(I): stores the type (first instruction) and later the builder it picked.
        val chatTypeSetter = object : Fingerprint(
            definingClass = CHAT_INFO_VIEW,
            returnType = "V",
            parameters = listOf("I"),
            filters = listOf(
                fieldAccess(opcode = Opcode.IPUT, definingClass = CHAT_INFO_VIEW, type = "I"),
                fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = CHAT_INFO_VIEW, type = presenter),
            ),
        ) {}
        check(chatTypeSetter.matchAll(1..1).size == 1)
        check(chatTypeSetter.instructionMatches[0].index == 0) { "ChatInfo type is not stored first" }
        val chatTypeField = chatTypeSetter.instructionMatches[0].instruction.fieldRef!!

        // fc1.Q(): `iget-object jj1.a`, `check-cast ChatInfoView`, `invoke-virtual ChatInfoView.F1()`, return.
        val refresh = presenterClass.methods.single { method ->
            val code = method.implementation?.instructions?.toList() ?: return@single false
            method.returnType == "V" && method.parameterTypes.isEmpty() && code.size == 4 &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                code[0].opcode == Opcode.IGET_OBJECT &&
                code[1].opcode == Opcode.CHECK_CAST && (code[1] as ReferenceInstruction).reference.toString() == CHAT_INFO_VIEW &&
                code[2].opcode == Opcode.INVOKE_VIRTUAL && code[2].methodRef?.definingClass == CHAT_INFO_VIEW &&
                code[2].methodRef?.parameterTypes?.isEmpty() == true && code[3].opcode == Opcode.RETURN_VOID
        }
        val refreshCode = refresh.implementation!!.instructions.toList()
        val viewField = refreshCode[0].fieldRef!!
        val rebuild = refreshCode[2].methodRef!!

        // Click dispatch: the last call of l14.f is fc1.M(a04).
        check(ChatInfoClickFingerprint.matchAll(1..1).size == 1)
        val click = ChatInfoClickFingerprint.method
        val clickImpl = click.implementation!!
        check(clickImpl.registerCount == 4) { "ChatInfo click frame changed" }
        val dispatchIndex = clickImpl.instructions.indexOfLast { it.opcode == Opcode.INVOKE_VIRTUAL }
        val dispatch = clickImpl.instructions.elementAt(dispatchIndex) as FiveRegisterInstruction
        val dispatchRef = (dispatch as Instruction).methodRef!!
        check(dispatch.registerCount == 2 && dispatchRef.definingClass == presenter && dispatchRef.returnType == "V" &&
            dispatchRef.parameterTypes.size == 1) { "ChatInfo click no longer ends with fc1.M(a04): $dispatchRef" }
        val itemType = dispatchRef.parameterTypes.single().toString()
        val clickReturn = clickImpl.instructions.elementAt(dispatchIndex + 1)
        check(clickReturn.opcode == Opcode.RETURN_VOID)

        // Option row e04: fc1.A(ZZ) returns it; its only final int field is the id.
        val rowType = presenterClass.methods.single {
            it.parameterTypes.map { type -> type.toString() } == listOf("Z", "Z") && it.returnType.startsWith("L")
        }.returnType
        val rowClass = classDefBy(rowType)
        check(rowClass.superclass == itemType) { "$rowType does not extend $itemType" }
        val rowId = rowClass.fields.single {
            it.type == "I" && AccessFlags.FINAL.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val rowInit = rowClass.methods.single {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == listOf("I", "I", "Z", "Ljava/lang/String;")
        }
        val rowIcon = rowInit.implementation!!.instructions.filter { it.opcode == Opcode.IPUT }.map { it.fieldRef!! }.single()
        val rowSubtitle = rowClass.methods.single {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;")
        }

        // hc1.B (v2 list mapper): switch fields, tint attribute, action strip type and scroll index.
        val mapperFingerprint = object : Fingerprint(
            returnType = "Ljava/util/ArrayList;",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            parameters = emptyList(),
            filters = listOf(
                methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
                opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
                fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = rowType, location = MatchAfterImmediately()),
                fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = rowType, location = MatchAfterImmediately()),
            ),
        ) {}
        val mapperMatches = mapperFingerprint.matchAll(1..8).filter {
            classDefBy(it.originalMethod.definingClass).superclass == presenter
        }
        check(mapperMatches.size == 1) { "Expected one v2 ChatInfo list mapper, found ${mapperMatches.size}" }
        val mapper = mapperMatches.single()
        val checkedValue = (mapper.instructionMatches[1].instruction as OneRegisterInstruction).registerA
        val switchShown = mapper.instructionMatches[2].instruction
        val switchChecked = mapper.instructionMatches[3].instruction
        check((switchChecked as TwoRegisterInstruction).registerA == checkedValue &&
            (switchShown as TwoRegisterInstruction).registerA != checkedValue) { "v2 switch fields changed" }
        val mapperCode = mapper.originalMethod.implementation!!.instructions.toList()
        val iconWrites = mapperCode.indices.filter {
            mapperCode[it].opcode == Opcode.IPUT && mapperCode[it].fieldRef?.smali() == rowIcon.smali()
        }
        check(iconWrites.size == 1) { "Expected one icon write in the v2 mapper" }
        val tintWrite = mapperCode[iconWrites.single() + 2]
        val rowTint = tintWrite.fieldRef
        check(tintWrite.opcode == Opcode.IPUT && rowTint != null && rowTint.definingClass == rowType && rowTint.type == "I" &&
            rowTint.smali() != rowIcon.smali()) { "v2 icon tint write moved" }
        val stripType = mapperCode.mapNotNull { it.methodRef }.single {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/util/ArrayList;", "Z")
        }.definingClass
        check(classDefBy(stripType).superclass == itemType) { "$stripType does not extend $itemType" }
        val scrollField = mapperCode.filter {
            it.opcode == Opcode.IPUT && it.fieldRef?.definingClass == presenter && it.fieldRef?.type == "I"
        }.map { it.fieldRef!! }.single()

        // ---------- bridge ----------
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "conversation", 1, """
            check-cast p0, $presenter
            iget-object v0, p0, ${currentChatField.smali()}
            if-eqz v0, :none
            iget-object v0, v0, ${conversationField.smali()}
            :none
            return-object v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "conversationId", 1, """
            check-cast p0, $CONVERSATION
            iget-object v0, p0, ${conversationUid.smali()}
            return-object v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "conversationName", 1, """
            check-cast p0, $CONVERSATION
            invoke-virtual {p0}, ${conversationName.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "chatType", 2, """
            check-cast p0, $presenter
            iget-object v0, p0, ${viewField.smali()}
            instance-of v1, v0, $CHAT_INFO_VIEW
            if-eqz v1, :unknown
            check-cast v0, $CHAT_INFO_VIEW
            iget v0, v0, ${chatTypeField.smali()}
            return v0
            :unknown
            const/4 v0, -0x1
            return v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "optionId", 1, """
            instance-of v0, p0, $rowType
            if-eqz v0, :other
            check-cast p0, $rowType
            iget v0, p0, $rowType->${rowId.name}:I
            return v0
            :other
            const/4 v0, -0x1
            return v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "isStrip", 1, """
            instance-of v0, p0, $stripType
            return v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "newRow", 2, """
            new-instance v0, $rowType
            const/4 v1, 0x1
            invoke-direct {v0, p0, p1, v1, p3}, ${rowInit.smali()}
            invoke-virtual {v0, p4}, ${rowSubtitle.smali()}
            iput p2, v0, ${rowTint.smali()}
            iput-boolean p5, v0, ${switchShown.fieldRef!!.smali()}
            iput-boolean p6, v0, ${switchChecked.fieldRef!!.smali()}
            return-object v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "scrollIndex", 1, """
            check-cast p0, $presenter
            iget v0, p0, ${scrollField.smali()}
            return v0
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "setScrollIndex", 0, """
            check-cast p0, $presenter
            iput p1, p0, ${scrollField.smali()}
            return-void
        """)
        rewriteExtensionStub(CHAT_INFO_BRIDGE, "refresh", 1, """
            check-cast p0, $presenter
            iget-object v0, p0, ${viewField.smali()}
            check-cast v0, $CHAT_INFO_VIEW
            invoke-virtual {v0}, ${rebuild.smali()}
            return-void
        """)

        // ---------- hooks ----------
        // Rows: cy0.run, right after `list.addAll(builder.B())`. The next instruction overwrites the
        // B() result register, so it is free; builder and list stay live for the following code.
        val rowsFingerprint = object : Fingerprint(
            name = "run",
            returnType = "V",
            parameters = emptyList(),
            filters = listOf(
                methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = presenter, name = buildList.name,
                    returnType = "Ljava/util/ArrayList;", parameters = emptyList()),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                methodCall(definingClass = "Ljava/util/ArrayList;", name = "addAll", location = MatchAfterImmediately()),
            ),
        ) {}
        check(rowsFingerprint.matchAll(1..1).size == 1)
        val rows = rowsFingerprint.method
        val rowsMatches = rowsFingerprint.instructionMatches
        val builderRegister = (rowsMatches[0].instruction as FiveRegisterInstruction).registerC
        val resultRegister = (rowsMatches[1].instruction as OneRegisterInstruction).registerA
        val commit = rowsMatches[2].instruction as FiveRegisterInstruction
        check(commit.registerCount == 2 && commit.registerD == resultRegister) { "ChatInfo list commit changed" }
        val listRegister = commit.registerC
        val rowsInsert = rowsMatches[2].index + 1
        val rowsResume = rows.implementation!!.instructions.elementAt(rowsInsert)
        check(rowsResume.opcode == Opcode.IGET_OBJECT && (rowsResume as OneRegisterInstruction).registerA == resultRegister) {
            "ChatInfo list commit is no longer followed by a write of the B() result register"
        }
        val rowRegisters = listOf(builderRegister, listRegister, resultRegister)
        check(rowRegisters.toSet().size == 3 && rowRegisters.all { it < 16 })
        rows.addInstructionsWithLabels(rowsInsert, """
            iget-object v$resultRegister, v$builderRegister, ${currentChatField.smali()}
            if-eqz v$resultRegister, :zaxor_chat_info_rows_done
            iget-object v$resultRegister, v$resultRegister, ${conversationField.smali()}
            if-eqz v$resultRegister, :zaxor_chat_info_rows_done
            iget-object v$resultRegister, v$resultRegister, ${conversationUid.smali()}
            invoke-static {v$builderRegister, v$listRegister, v$resultRegister}, $CHAT_INFO_ROWS->addRows(Ljava/lang/Object;Ljava/util/ArrayList;Ljava/lang/String;)V
        """.trimIndent(), ExternalLabel("zaxor_chat_info_rows_done", rowsResume))

        // Clicks: l14.f, in place of `fc1.M(a04)`; the original call runs when no feature owns the row.
        val receiver = dispatch.registerC
        val item = dispatch.registerD
        // A parameter register that is neither operand; dead after the dispatch call.
        val scratch = (1 until 4).first { it != receiver && it != item }
        click.replaceInstruction(dispatchIndex,
            "invoke-static {v$receiver, v$item}, $CHAT_INFO_ROWS->handleClick(Ljava/lang/Object;Ljava/lang/Object;)Z")
        click.addInstructionsWithLabels(dispatchIndex + 1, """
            move-result v$scratch
            if-nez v$scratch, :zaxor_chat_info_handled
            invoke-virtual {v$receiver, v$item}, ${dispatchRef.smali()}
        """.trimIndent(), ExternalLabel("zaxor_chat_info_handled", clickReturn))

        // Shared by every patch with a ChatInfo row, so attributed to shared code rather than one patch.
        registerTouched(PatchId.CORE, rows)
        registerTouched(PatchId.CORE, click)
    }
}

/**
 * Registers the extension class [featureClass] (a descriptor) as a ChatInfo row feature of [patchId]:
 * its static `registerChatInfoRows()V` runs the first time a ChatInfo list is built. Call from the
 * execute block of a patch that depends on [chatInfoRowsPatch].
 */
internal fun registerChatInfoRowFeature(patchId: String, featureClass: String) {
    val install = mutableClassDefBy(CHAT_INFO_ROWS).methods.single { it.name == INSTALL_FEATURES && it.parameterTypes.isEmpty() }
    val call = "$featureClass->registerChatInfoRows()V"
    if (install.implementation!!.instructions.none { it.methodRef?.smali() == call }) {
        install.addInstructions(0, "invoke-static {}, $call")
    }
    registerHooks(patchId, ChatInfoClickFingerprint.method)
}

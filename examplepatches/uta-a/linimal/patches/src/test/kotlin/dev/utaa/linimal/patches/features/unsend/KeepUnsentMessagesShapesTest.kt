package dev.utaa.linimal.patches.features.unsend

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutablePackedSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSwitchElement
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private const val STRING = "Ljava/lang/String;"
private const val OP_TYPE = "Ljm8/ee;"
private const val MAIN_MSG_TYPE = "Lne8/b;"
private const val MAIN_MSG_KIND = "Lne8/c;"
private const val SQUARE_MSG_TYPE = "Lrc6/d;"
private const val SQUARE_DEPS_TYPE = "Lu76/r5;"
private const val SQUARE_CHAT_ID = "Lzb6/c;"
private const val SQUARE_CHAT_BASE = "Lzb6/c\$a;"
private const val SQUARE_CHAT_THREAD = "Lzb6/c\$b;"
private const val SQUARE_LAMBDA = "Lu76/p5;"

class KeepUnsentMessagesShapesTest {
    @Test
    fun `main destroy handler shape resolves registers and success constructor`() {
        val shape = assertNotNull(
            mainDestroyHandlerShape(
                isStatic = false,
                parameterTypes = listOf("Ljk8/u0;", OP_TYPE, "Lkotlin/coroutines/Continuation;"),
                registerCount = 11,
                instructions = mainDestroyBody(),
            ),
        )
        assertEquals(7, shape.firstParamRegister)
        assertEquals(9, shape.lastParamRegister)
        assertEquals(0, shape.scratchRegister)
        assertEquals("Ljk8/a\$a\$c;", shape.successResultType)
    }

    @Test
    fun `main destroy handler rejects diverted entry and live v0`() {
        assertNull(
            mainDestroyHandlerShape(
                isStatic = false,
                parameterTypes = listOf("Ljk8/u0;", OP_TYPE, "Lkotlin/coroutines/Continuation;"),
                registerCount = 11,
                instructions = mainDestroyBody(),
                handlerAddresses = setOf(0),
            ),
        )
        val readsV0First = listOf<Instruction>(
            ImmutableInstruction21t(Opcode.IF_EQZ, 0, 2),
        ) + mainDestroyBody()
        assertNull(
            mainDestroyHandlerShape(
                isStatic = false,
                parameterTypes = listOf("Ljk8/u0;", OP_TYPE, "Lkotlin/coroutines/Continuation;"),
                registerCount = 11,
                instructions = readsV0First,
            ),
        )
    }

    @Test
    fun `operation param fields are extracted from append helper`() {
        val instructions = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(OPERATION_PARAM1_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 1, ImmutableFieldReference(OP_TYPE, "g", STRING)),
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(OPERATION_PARAM2_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 1, ImmutableFieldReference(OP_TYPE, "h", STRING)),
        )
        val params = assertNotNull(operationParamFieldsFromAppend(OP_TYPE, instructions))
        assertEquals("g", params.chatIdField.name)
        assertEquals("h", params.serverMessageIdField.name)
    }

    @Test
    fun `main chat message fields are resolved from toString`() {
        val instructions = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(CHAT_HISTORY_MESSAGE_DATA_MARKER)),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_SERVER_ID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_WIDE, 2, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "a", "J")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_CHAT_ID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_WIDE, 2, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "b", "J")),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 4, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "c", STRING)),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_SENDER_MID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "e", STRING)),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_TYPE_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "g", MAIN_MSG_KIND)),
        )
        val fields = assertNotNull(mainChatMessageFieldsFromToString(MAIN_MSG_TYPE, instructions))
        assertEquals("a", fields.localMessageId.name)
        assertEquals("b", fields.serverMessageId.name)
        assertEquals("c", fields.chatId.name)
        assertEquals("e", fields.senderMid.name)
        assertEquals("g", fields.messageType.name)
    }

    @Test
    fun `main sync update shape resolves skip constructor and rejects diverted entry`() {
        val instructions = listOf<Instruction>(
            ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 0, 17),
            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference("Lke8/h2\$a\$a;")),
            ImmutableInstruction35c(
                Opcode.INVOKE_DIRECT, 3, 1, 2, 3, 0, 0,
                ImmutableMethodReference("Lke8/h2\$a\$a;", "<init>", listOf("J"), "V"),
            ),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
        )
        val shape = assertNotNull(
            mainSyncUpdateShape(
                isStatic = false,
                parameterTypes = listOf("Leh8/a;", MAIN_MSG_TYPE),
                registerCount = 19,
                instructions = instructions,
                skipTypePredicate = { it == "Lke8/h2\$a\$a;" },
            ),
        )
        assertEquals(17, shape.incomingParamRegister)
        assertEquals(18, shape.existingParamRegister)
        assertEquals(0, shape.scratchRegister)
        assertEquals("Lke8/h2\$a\$a;", shape.skipResultType)

        assertNull(
            mainSyncUpdateShape(
                isStatic = false,
                parameterTypes = listOf("Leh8/a;", MAIN_MSG_TYPE),
                registerCount = 19,
                instructions = instructions,
                skipTypePredicate = { it == "Lke8/h2\$a\$a;" },
                handlerAddresses = setOf(0),
            ),
        )
    }

    @Test
    fun `square message fields and task shape resolve cleanly`() {
        val toStringInsns = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(CHAT_HISTORY_MESSAGE_DATA_MARKER)),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_SERVER_ID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_WIDE, 2, 5, ImmutableFieldReference(SQUARE_MSG_TYPE, "a", "J")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_CHAT_ID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_WIDE, 2, 5, ImmutableFieldReference(SQUARE_MSG_TYPE, "b", "J")),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 4, 5, ImmutableFieldReference(SQUARE_MSG_TYPE, "c", STRING)),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(", fileContentObsFileName=")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference(SQUARE_MSG_SENDER_ID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 3, 5, ImmutableFieldReference(SQUARE_MSG_TYPE, "f", STRING)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 4, 5, ImmutableFieldReference(SQUARE_MSG_TYPE, "g", STRING)),
            ImmutableInstruction35c(
                Opcode.INVOKE_STATIC, 5, 0, 1, 3, 2, 4,
                ImmutableMethodReference(
                    "Lz1/o3;", "a",
                    listOf("Ljava/lang/StringBuilder;", STRING, STRING, STRING, STRING), "V",
                ),
            ),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(SQUARE_MSG_IS_NORMAL_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 5, 5, ImmutableFieldReference(SQUARE_MSG_TYPE, "h", "Z")),
        )
        val msgFields = assertNotNull(squareChatMessageFieldsFromToString(SQUARE_MSG_TYPE, toStringInsns))
        assertEquals("b", msgFields.serverMessageId.name)
        assertEquals("c", msgFields.chatId.name)
        assertEquals("g", msgFields.senderId.name)
        assertEquals("h", msgFields.isNormalMessage.name)

        val taskInsns = squareTaskBody()
        val taskShape = assertNotNull(squareUnsentTaskShape(taskInsns, SQUARE_MSG_TYPE))
        assertEquals(2, taskShape.injectionIndex)
        assertEquals(3, taskShape.taskDepsRegister)
        assertEquals(4, taskShape.chatIdWrapperRegister)
        assertEquals(7, taskShape.messageDataRegister)
        assertEquals(6, taskShape.scratchRegister)
        assertEquals("Llm8/j0;", taskShape.unitInstanceField.definingClass)

        // flagReg (v6) が後続で読まれている場合は拒否する
        val readsFlagAfter = taskInsns + ImmutableInstruction21t(Opcode.IF_EQZ, 6, 1)
        assertNull(squareUnsentTaskShape(readsFlagAfter, SQUARE_MSG_TYPE))
    }

    @Test
    fun `main destroy handler allows forward short branch before v0 initialization`() {
        // 実 APK (kk8.a1.b) の冒頭と同様に、v0 の初期化前に短い前方 if-nez 分岐があるケース。
        val bodyWithPrefixBranch = listOf<Instruction>(
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 8, 9, ImmutableFieldReference(OP_TYPE, "h", STRING)),
            ImmutableInstruction21t(Opcode.IF_NEZ, 8, 4), // +4 code units -> index 3 (const/4 v0, 0)
            ImmutableInstruction21c(Opcode.CONST_STRING, 8, ImmutableStringReference("")),
        ) + mainDestroyBody() + listOf(
            // 後続で v0 を読む命令がある（初期化後なので安全）
            ImmutableInstruction21t(Opcode.IF_EQZ, 0, 1),
        )
        val shape = assertNotNull(
            mainDestroyHandlerShape(
                isStatic = false,
                parameterTypes = listOf("Ljk8/u0;", OP_TYPE, "Lkotlin/coroutines/Continuation;"),
                registerCount = 11,
                instructions = bodyWithPrefixBranch,
            ),
        )
        assertEquals(0, shape.scratchRegister)
    }

    @Test
    fun `square myMemberId lookup shape picks the nearest base and thread fields before repo lookup`() {
        // 実 APK (u76.p5.invoke) と同様に、repo lookup の前に別の zb6.c 分岐（eVar.r 用）があるケース。
        val lambdaInsns = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.CHECK_CAST, 5, ImmutableTypeReference(SQUARE_CHAT_BASE)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 5, 5, ImmutableFieldReference(SQUARE_CHAT_BASE, "a", STRING)),
            ImmutableInstruction21c(Opcode.CHECK_CAST, 5, ImmutableTypeReference(SQUARE_CHAT_THREAD)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 5, 5, ImmutableFieldReference(SQUARE_CHAT_THREAD, "a", STRING)),
            // ここから repo lookup 直前の baseChatId 抽出
            ImmutableInstruction21c(Opcode.CHECK_CAST, 5, ImmutableTypeReference(SQUARE_CHAT_BASE)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 5, 5, ImmutableFieldReference(SQUARE_CHAT_BASE, "a", STRING)),
            ImmutableInstruction10t(Opcode.GOTO, 5),
            ImmutableInstruction21c(Opcode.CHECK_CAST, 5, ImmutableTypeReference(SQUARE_CHAT_THREAD)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 5, 5, ImmutableFieldReference(SQUARE_CHAT_THREAD, "b", STRING)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 0, ImmutableFieldReference(SQUARE_DEPS_TYPE, "c", "Loa6/b;")),
            ImmutableInstruction35c(
                Opcode.INVOKE_INTERFACE, 2, 0, 5, 0, 0, 0,
                ImmutableMethodReference("Loa6/b;", "a", listOf(STRING), "Lyb6/a;"),
            ),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction21t(Opcode.IF_EQZ, 0, 3),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 0, ImmutableFieldReference("Lyb6/a;", "z", STRING)),
        )
        val lookup = assertNotNull(squareMyMemberIdLookupShape(lambdaInsns, SQUARE_DEPS_TYPE, SQUARE_CHAT_ID))
        assertEquals("a", lookup.baseChatIdField.name)
        assertEquals("b", lookup.threadBaseChatIdField.name)
    }

    @Test
    fun `registerReadBeforeWrite rejects 2addr, wide upper-half, switch, and later exception handler reads`() {
        // 2addr は registerA を読んで書くため読み取りありと判定する。
        val twoAddr = listOf<Instruction>(
            ImmutableInstruction12x(Opcode.ADD_INT_2ADDR, 0, 1),
            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
        )
        assertEquals(true, registerReadBeforeWrite(twoAddr, 0, 0))

        // wide 入力の上位半分（v5..v6 の v6）を読む cmp-long を検出する。
        val wideUpper = listOf<Instruction>(
            ImmutableInstruction23x(Opcode.CMP_LONG, 2, 5, 7),
            ImmutableInstruction11n(Opcode.CONST_4, 6, 0),
        )
        assertEquals(true, registerReadBeforeWrite(wideUpper, 0, 6))

        // switch case が書き込み（const/4 v0）を飛び越す場合は拒否する。
        val switchSkip = listOf<Instruction>(
            ImmutableInstruction31t(Opcode.PACKED_SWITCH, 1, 5), // codeUnits=3 -> addr 0, payload at addr 5
            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),     // addr 3
            ImmutableInstruction11x(Opcode.RETURN, 0),         // addr 4
            ImmutablePackedSwitchPayload(listOf(ImmutableSwitchElement(0, 4))), // case 0 -> addr 4 (skips addr 3)
        )
        assertEquals(true, registerReadBeforeWrite(switchSkip, 0, 0))

        // 例外ハンドラが書き込みを飛び越して v0 を読む場合は拒否する。
        val handlerRead = listOf<Instruction>(
            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),     // addr 0
            ImmutableInstruction11x(Opcode.RETURN, 0),         // addr 1 (handler target)
        )
        assertEquals(true, registerReadBeforeWrite(handlerRead, 0, 0, handlerAddresses = setOf(1)))
    }

    @Test
    fun `main chat message fields handle inline serverMessageId before chatId marker`() {
        // serverMessageId が serverMarkerIndex と chatMarkerIndex の間にある（非アウトライン）形。
        val inlineInsns = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(CHAT_HISTORY_MESSAGE_DATA_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_WIDE, 2, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "a", "J")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_SERVER_ID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_WIDE, 2, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "b", "J")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_CHAT_ID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 4, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "c", STRING)),
            ImmutableInstruction22c(Opcode.IGET_WIDE, 2, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "h", "J")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_SENDER_MID_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "e", STRING)),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(MAIN_MSG_TYPE_MARKER)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 5, ImmutableFieldReference(MAIN_MSG_TYPE, "g", MAIN_MSG_KIND)),
        )
        val fields = assertNotNull(mainChatMessageFieldsFromToString(MAIN_MSG_TYPE, inlineInsns))
        assertEquals("a", fields.localMessageId.name)
        assertEquals("b", fields.serverMessageId.name)
        assertEquals("c", fields.chatId.name)
    }

    @Test
    fun `messageHolderTypeFromReadCountBind extracts holder independently of setVisibility edits`() {
        val insns = listOf<Instruction>(
            ImmutableInstruction35c(
                Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0,
                ImmutableMethodReference("Lbg1/h;", "d", emptyList(), "Lbg1/w;"),
            ),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 8),
            ImmutableInstruction35c(
                Opcode.INVOKE_VIRTUAL, 1, 8, 0, 0, 0, 0,
                ImmutableMethodReference("Lbg1/w;", "isReadCountRequired", emptyList(), "Z"),
            ),
        )
        assertEquals("Lbg1/h;", messageHolderTypeFromReadCountBind(insns))
    }

    @Test
    fun `square myMemberId lookup shape extracts base and thread fields`() {
        val lambdaInsns = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.CHECK_CAST, 5, ImmutableTypeReference(SQUARE_CHAT_BASE)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 5, 5, ImmutableFieldReference(SQUARE_CHAT_BASE, "a", STRING)),
            ImmutableInstruction10t(Opcode.GOTO, 5),
            ImmutableInstruction21c(Opcode.CHECK_CAST, 5, ImmutableTypeReference(SQUARE_CHAT_THREAD)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 5, 5, ImmutableFieldReference(SQUARE_CHAT_THREAD, "b", STRING)),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 0, ImmutableFieldReference(SQUARE_DEPS_TYPE, "c", "Loa6/b;")),
            ImmutableInstruction35c(
                Opcode.INVOKE_INTERFACE, 2, 0, 5, 0, 0, 0,
                ImmutableMethodReference("Loa6/b;", "a", listOf(STRING), "Lyb6/a;"),
            ),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction21t(Opcode.IF_EQZ, 0, 3),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 0, ImmutableFieldReference("Lyb6/a;", "z", STRING)),
        )
        val lookup = assertNotNull(squareMyMemberIdLookupShape(lambdaInsns, SQUARE_DEPS_TYPE, SQUARE_CHAT_ID))
        assertEquals(SQUARE_CHAT_BASE, lookup.baseChatWrapperType)
        assertEquals("a", lookup.baseChatIdField.name)
        assertEquals(SQUARE_CHAT_THREAD, lookup.threadChatWrapperType)
        assertEquals("b", lookup.threadBaseChatIdField.name)
        assertEquals("c", lookup.chatDataRepoField.name)
        assertEquals("z", lookup.myMemberIdField.name)
    }

    private fun mainDestroyBody(): List<Instruction> = listOf(
        ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
        ImmutableInstruction21c(Opcode.SGET_OBJECT, 1, ImmutableFieldReference("Lne8/n;", UNSENT_MODE_SILENT, "Lne8/n;")),
        ImmutableInstruction21c(Opcode.SGET_OBJECT, 1, ImmutableFieldReference("Lne8/n;", UNSENT_MODE_NO_MARK, "Lne8/n;")),
        ImmutableInstruction21c(Opcode.SGET_OBJECT, 1, ImmutableFieldReference("Lne8/n;", UNSENT_MODE_NORMAL, "Lne8/n;")),
        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 7, ImmutableTypeReference("Ljk8/a\$a\$c;")),
        ImmutableInstruction35c(
            Opcode.INVOKE_DIRECT, 2, 7, 0, 0, 0, 0,
            ImmutableMethodReference("Ljk8/a\$a\$c;", "<init>", listOf("Z"), "V"),
        ),
        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 7),
    )

    private fun squareTaskBody(): List<Instruction> = listOf(
        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 2, ImmutableTypeReference(SQUARE_LAMBDA)),
        ImmutableInstruction3rc(
            Opcode.INVOKE_DIRECT_RANGE, 2, 9,
            ImmutableMethodReference(
                SQUARE_LAMBDA, "<init>",
                listOf(SQUARE_DEPS_TYPE, SQUARE_CHAT_ID, STRING, "Z", SQUARE_MSG_TYPE, STRING, "J"),
                "V",
            ),
        ),
        ImmutableInstruction35c(
            Opcode.INVOKE_INTERFACE, 2, 1, 2, 0, 0, 0,
            ImmutableMethodReference("Lla6/b;", "a", listOf("Lcn8/a;"), "Ljava/lang/Object;"),
        ),
        ImmutableInstruction21c(Opcode.SGET_OBJECT, 11, ImmutableFieldReference("Llm8/j0;", "a", "Llm8/j0;")),
        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 11),
    )
}

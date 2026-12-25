package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*

private const val SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"

class ControlsTest {
    private fun method(registers: Int = 2, body: String = "const/4 v0, 0x1\nreturn v0", returnType: String = "Z") = MutableMethod(
        ImmutableMethod("Lfixture/Gate;", "gate", emptyList(), returnType, AccessFlags.PUBLIC.value,
            null, null, ImmutableMethodImplementation(registers, emptyList(), null, null)),
    ).apply { addInstructionsWithLabels(0, body) }

    @Test fun optOutBranchesToTheUnmodifiedOriginalFirstInstruction() {
        val gate = method()
        val original = gate.implementation!!.instructions.toList()
        gate.injectSwitch("$SETTINGS->hideStories()Z", "0x0")
        val code = gate.implementation!!.instructions
        assertEquals(Opcode.IF_EQZ, code[2].opcode)
        val targetAddress = code.take(2).sumOf { it.codeUnits } + (code[2] as OffsetInstruction).codeOffset
        assertEquals(code.take(5).sumOf { it.codeUnits }, targetAddress)
        assertEquals(original, code.drop(5))
    }

    @Test fun methodsWithNoScratchLocalFailBeforeChangingParameters() {
        val gate = method(registers = 1, body = "const/4 v0, 0x0\nreturn v0")
        val original = gate.implementation!!.instructions.toList()
        assertFailsWith<PatchException> { gate.injectSwitch("$SETTINGS->hideStories()Z", "0x0") }
        assertEquals(original, gate.implementation!!.instructions.toList())
    }

    /** A bare name would reach the patcher DEX apart from its class, where the catalog check can't match it. */
    @Test fun aSwitchNamesItsWholeSettingsGetter() {
        for (getter in listOf("hideStories", "$SETTINGS->hideStories", "Lapp/hushmessenger/extension/Other;->hideStories()Z")) {
            val gate = method()
            val original = gate.implementation!!.instructions.toList()
            assertFailsWith<PatchException>(getter) { gate.injectSwitch(getter, "0x0") }
            assertEquals(original, gate.implementation!!.instructions.toList())
        }
    }

    @Test fun typingHookRetainsTheOriginalRunnableAndReturnsOnlyWhenEnabled() {
        val runnable = method(body = "return-void", returnType = "V")
        runnable.injectSwitch("$SETTINGS->suppressTyping()Z", "0x0")
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.RETURN_VOID),
            runnable.implementation!!.instructions.map { it.opcode })
    }

    @Test fun missingOrAmbiguousAnchorsRejectTheApk() {
        assertFailsWith<PatchException> { validateControls(emptyMap()) }
        assertFailsWith<PatchException> { validateControls(syntheticHooks.keys.associateWith { listOf(method(), method()) }) }
    }

    @Test fun changedSubtabAndBrowserBodiesFail() {
        assertFailsWith<PatchException> { method().injectSubtabs() }
        assertFailsWith<PatchException> { method().injectBrowserPreference() }
    }

    @Test fun subtabFlagMustBeTheValuePassedToItsSetter() {
        val supplier = "Lcom/facebook/messaging/inboxsubtabs/plugins/subtabs/itemsupplier/InboxSubtabsItemSupplierImplementation;"
        fun subtabs(value: String) = method(registers = 3, returnType = "V", body = """
            iget-object v0, p0, LX/2UL;->A00:$supplier
            iget-object v0, v0, $supplier->A07:LX/21D;
            iget-object v1, v0, LX/21D;->A00:Ljava/util/concurrent/atomic/AtomicBoolean;
            const/4 v0, 0x1
            invoke-virtual {v1, $value}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V
            return-void
        """.trimIndent())
        val original = subtabs("v0")
        original.injectSubtabs()
        assertEquals(8, original.implementation!!.instructions.size)
        val changed = subtabs("v2")
        assertFailsWith<PatchException> { changed.injectSubtabs() }
        assertEquals(6, changed.implementation!!.instructions.size)
    }

    @Test fun theInboxTabsHookRefusesEveryChangedBody() {
        // The hook's check reads the supplier field, and CompatTool records the supplier only through that check.
        val supplier = "Lcom/facebook/messaging/inboxsubtabs/plugins/subtabs/itemsupplier/InboxSubtabsItemSupplierImplementation;"
        val body = """
            iget-object v0, p0, LX/2UL;->A00:$supplier
            iget-object v0, v0, $supplier->A07:LX/21D;
            iget-object v1, v0, LX/21D;->A00:Ljava/util/concurrent/atomic/AtomicBoolean;
            const/4 v0, 0x1
            invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V
            return-void
        """.trimIndent()
        fun takenBy(text: String, registers: Int = 3): Boolean {
            val run = method(registers = registers, returnType = "V", body = text)
            return runCatching { run.validateSubtabs() }.isSuccess
        }
        assertTrue(takenBy(body))
        for ((name, taken) in listOf(
            "the setter's value" to takenBy(body.replace("{v1, v0}", "{v1, v2}")),
            "the value" to takenBy(body.replace("v0, 0x1", "v0, 0x0")),
            "the holder field" to takenBy(body.replace("->A07:", "->A08:")),
            "the flag field" to takenBy(body.replace("LX/21D;->A00:", "LX/21D;->A01:")),
            "the flag's owner" to takenBy(body.replace("LX/21D;->A00:", "LX/21E;->A00:")),
            "the setter" to takenBy(body.replace("->set(Z)V", "->lazySet(Z)V")),
            "the register count" to takenBy(body, registers = 4),
        )) assertFalse(taken, name)
    }

    @Test fun unsentLabelHookReadsTheRowFromTheWrapperListOrItsOwnHelper() = withCqlRowNames {
        messageWrapperFixture().methods.single { it.name == "BWo" }.validateUnsentIndicator()
        // 589 (LX/Xna;->DVs on 347826075) fetches the row through the wrapper's own static (wrapper, int) helper again.
        fun helper(call: String = "invoke-static {p0, p1}, Lfixture/MessageWrapper;->A00(Lfixture/MessageWrapper;I)Lfixture/KKn;",
                   registers: Int = 3) = fixtureMethod("Lfixture/MessageWrapper;->BWo(I)Ljava/lang/String;", """
            $call
            move-result-object v0
            invoke-interface {v0}, Lfixture/KKn;->BWn()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(), registers = registers)
        assertFalse(helper().validateUnsentIndicator())
        val hooked = helper()
        hooked.injectUnsentIndicator()
        val code = hooked.implementation!!.instructions.toList()
        // The id is read with p0 and p1 as the getter got them, after the helper's call.
        assertEquals("Lfixture/MessageWrapper;->B9d(I)Ljava/lang/String;", (code[4] as ReferenceInstruction).reference.toString())
        assertEquals(listOf(1, 2), (code[4] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
        assertEquals(Opcode.RETURN_OBJECT, code.last().opcode)
        // Another class's helper, a helper handed anything but {p0, p1}, or a getter with room for more isn't that row read.
        for ((name, method) in listOf(
            "another class's helper" to helper("invoke-static {p0, p1}, Lfixture/Other;->A00(Lfixture/MessageWrapper;I)Lfixture/KKn;"),
            "another parameter list" to helper("invoke-static {p0, p1}, Lfixture/MessageWrapper;->A00(Ljava/lang/Object;I)Lfixture/KKn;"),
            "the index first" to helper("invoke-static {p1, p0}, Lfixture/MessageWrapper;->A01(ILfixture/MessageWrapper;)Lfixture/KKn;"),
            "a fourth register" to helper("invoke-static {p0, p1}, Lfixture/MessageWrapper;->A00(Lfixture/MessageWrapper;I)Lfixture/KKn;", registers = 4),
        )) assertFailsWith<PatchException>(name) { method.validateUnsentIndicator() }
        val otherRegister = fixtureMethod("Lfixture/MessageWrapper;->BWo(I)Ljava/lang/String;", """
            iget-object v0, p0, Lfixture/MessageWrapper;->A00:Ljava/util/List;
            invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Lfixture/KKn;
            invoke-interface {v0}, Lfixture/KKn;->BWn()Ljava/lang/String;
            move-result-object p1
            return-object p1
        """.trimIndent(), registers = 3)
        assertFailsWith<PatchException> { otherRegister.validateUnsentIndicator() }
    }

    @Test fun unsentFlagHookMustAnswerFromV0OfAnInstanceMethod() {
        messageWrapperFixture().methods.single { it.name == "Btd" }.validateDeltaUnsent()
        fun flag(body: String, registers: Int = 3, flags: Int = AccessFlags.PUBLIC.value) =
            fixtureMethod("Lfixture/MessageWrapper;->Btd(I)Z", body.trimIndent(), registers, flags)
        val stock = """
            invoke-static {p0, p1}, Lfixture/MessageWrapper;->A00(Lfixture/MessageWrapper;I)Lfixture/KKn;
            move-result-object v0
            invoke-interface {v0}, Lfixture/KKn;->Btc()Z
            move-result v0
            return v0
        """
        flag(stock).validateDeltaUnsent()
        val otherRegister = stock.replace("move-result v0", "move-result p1").replace("return v0", "return p1")
        assertFailsWith<PatchException> { flag(otherRegister).validateDeltaUnsent() }
        assertFailsWith<PatchException> { flag(stock, registers = 4).validateDeltaUnsent() }
        val static = stock.replace("{p0, p1}", "{p0, v1}")
        assertFailsWith<PatchException> { flag(static, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value).validateDeltaUnsent() }
    }

    /** 590's newer encrypted chat rows (LX/jp6; and two more) ask a static helper of their CQL base for the flag. */
    @Test fun aRowThatAsksItsBaseForTheFlagIsHookedAfterTheAnswer() = withCqlRowNames {
        fun flag(body: String, registers: Int = 3, flags: Int = AccessFlags.PUBLIC.value) =
            fixtureMethod("Lfixture/CqlRow;->Btd(I)Z", body.trimIndent(), registers, flags)
        val stock = """
            invoke-static {p0, p1}, Lfixture/CqlBase;->A1Q(Lfixture/CqlBase;I)Z
            move-result v0
            return v0
        """
        flag(stock).validateDeltaUnsent()
        for ((name, body) in listOf(
            "the answer in v1" to stock.replace("move-result v0", "move-result v1").replace("return v0", "return v1"),
            "the row and index swapped" to stock.replace("{p0, p1}", "{p1, p0}"),
            "a helper without the index" to stock.replace("{p0, p1}", "{p0}").replace("(Lfixture/CqlBase;I)Z", "(Lfixture/CqlBase;)Z"),
            "a helper taking a number first" to stock.replace("(Lfixture/CqlBase;I)Z", "(II)Z"),
        )) assertFailsWith<PatchException>(name) { flag(body).validateDeltaUnsent() }
        assertFailsWith<PatchException>("a fourth register") { flag(stock, registers = 4).validateDeltaUnsent() }
        assertFailsWith<PatchException>("a static getter") {
            flag(stock.replace("{p0, p1}", "{v1, p0}"), flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value).validateDeltaUnsent()
        }
        // The row's id is read after the answer is in v0, and both go to the extension before the stock return.
        val hooked = flag(stock)
        hooked.injectDeltaUnsent()
        val code = hooked.implementation!!.instructions.toList()
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
            Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN), code.map { it.opcode })
        assertEquals("Lfixture/CqlRow;->B9d(I)Ljava/lang/String;", ((code[2] as ReferenceInstruction).reference as MethodReference).toString())
        assertEquals("$SETTINGS->suppressUnsent(ZLjava/lang/String;)Z", ((code[4] as ReferenceInstruction).reference as MethodReference).toString())
        assertEquals(0, (code[6] as OneRegisterInstruction).registerA)
    }

    /** Runs [block] with the row getter names 587's 5hn-shaped fixture rows serve, putting the found ones back after. */
    private fun withCqlRowNames(block: () -> Unit) {
        val saved = listOf(messageOtidGetterName, messageIdGetterName, messageTimestampGetterName, messageSenderGetterName, messageContentTypeGetterName,
            messageContentSubtypeGetterName)
        try {
            messageOtidGetterName = "CA3"
            messageIdGetterName = "B9d"
            messageTimestampGetterName = "CsI"
            messageSenderGetterName = "Cca"
            messageContentTypeGetterName = "BxR"
            messageContentSubtypeGetterName = "BxP"
            block()
        } finally {
            messageOtidGetterName = saved[0]
            messageIdGetterName = saved[1]
            messageTimestampGetterName = saved[2]
            messageSenderGetterName = saved[3]
            messageContentTypeGetterName = saved[4]
            messageContentSubtypeGetterName = saved[5]
        }
    }

    /** #172: encrypted chats read their rows from a CQL result set, one column per getter. */
    @Test fun encryptedChatRowsTakeBothUnsentHooksStraightFromTheirResultSet() = withCqlRowNames {
        run {
            val row = cqlRowFixture()
            assertTrue(row.methods.single { it.name == "BWo" }.validateUnsentIndicator())
            row.methods.single { it.name == "Btd" }.validateDeltaUnsent()
            assertFalse(messageWrapperFixture().methods.single { it.name == "BWo" }.validateUnsentIndicator())

            fun getter(body: String, registers: Int = 4, returns: String = "Ljava/lang/String;") =
                fixtureMethod("Lfixture/CqlRow;->BWo(I)$returns", body, registers)
            val text = cqlGetterBody("Lfixture/CqlRow;", "0x46")
            val flag = cqlGetterBody("Lfixture/CqlRow;", "0xe", "getBoolean(II)Z")
            getter(flag, returns = "Z").validateDeltaUnsent()
            for ((name, body) in listOf(
                "the index overwritten" to text.replace("iget-object v1", "iget-object p1").replace("{v1, p1, v0}", "{p1, p1, v0}"),
                "the column in v1" to text.replace("const/16 v0", "const/16 v1").replace("{v1, p1, v0}", "{v1, p1, v1}"),
                "the answer in v1" to text.replace("move-result-object v0", "move-result-object v1").replace("return-object v0", "return-object v1"),
                "another reader" to text.replace("Lcom/facebook/msys/mci/CQLResultSet;->getString", "Lfixture/Cursor;->getString"),
                "another column type" to text.replace("getString(II)", "getNullableString(II)"),
            )) assertFailsWith<PatchException>(name) { getter(body).validateUnsentIndicator() }
            assertFailsWith<PatchException>("a fifth register") { getter(text, registers = 5).validateUnsentIndicator() }
            assertFailsWith<PatchException>("the flag's fifth register") { getter(flag, registers = 5, returns = "Z").validateDeltaUnsent() }
            assertFailsWith<PatchException>("the flag in v1") {
                getter(flag.replace("move-result v0", "move-result v1").replace("return v0", "return v1"), returns = "Z").validateDeltaUnsent()
            }
            // The text hook asks the row for its threading id, time, sender, type and subtype, so a build without one is refused.
            for (missing in listOf("otid", "time", "sender", "type", "subtype")) {
                val saved = listOf(messageOtidGetterName, messageTimestampGetterName, messageSenderGetterName, messageContentTypeGetterName,
                    messageContentSubtypeGetterName)
                when (missing) {
                    "otid" -> messageOtidGetterName = ""
                    "time" -> messageTimestampGetterName = ""
                    "sender" -> messageSenderGetterName = ""
                    "type" -> messageContentTypeGetterName = ""
                    else -> messageContentSubtypeGetterName = ""
                }
                assertFailsWith<PatchException>(missing) { row.methods.single { it.name == "BWo" }.validateUnsentIndicator() }
                messageOtidGetterName = saved[0]
                messageTimestampGetterName = saved[1]
                messageSenderGetterName = saved[2]
                messageContentTypeGetterName = saved[3]
                messageContentSubtypeGetterName = saved[4]
            }
        }
    }

    @Test fun encryptedChatTextHookHandsTheRowToItsHelperOnlyWhileKeepUnsentIsWatching() = withCqlRowNames {
        val text = cqlRowFixture().methods.single { it.name == "BWo" }
        val stock = text.implementation!!.instructions.toList()
        text.injectUnsentIndicator()
        val code = text.implementation!!.instructions.toList()
        assertEquals(stock.dropLast(1), code.take(4))
        assertEquals(stock.last(), code.last())
        fun called(i: Int) = ((code[i] as ReferenceInstruction).reference as MethodReference).toString()
        fun registers(i: Int) = (code[i] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE).take(it.registerCount) }
        assertEquals("$SETTINGS->watchesUnsentRows()Z", called(4))
        assertEquals(Opcode.IF_EQZ, code[6].opcode)
        assertEquals(1, (code[6] as OneRegisterInstruction).registerA)
        val skipTo = code.take(6).sumOf { it.codeUnits } + (code[6] as OffsetInstruction).codeOffset
        assertEquals(code.dropLast(1).sumOf { it.codeUnits }, skipTo, "Keep unsent off goes straight to the stock return")
        assertEquals("Lfixture/CqlRow;->$UNSENT_ROW_HELPER(Lfixture/CqlRow;Ljava/lang/String;I)Ljava/lang/String;", called(7))
        // The row, its text and its index.
        assertEquals(listOf(2, 0, 3), registers(7))
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[8].opcode)
        assertEquals(0, (code[8] as OneRegisterInstruction).registerA)
        assertEquals(10, code.size)
    }

    /**
     * #196: Hide messages with your words reads a chat row's text through the same getter Keep unsent messages uses, so
     * it can show [hidden] in the row's place. The block runs both controls' gates, so the second control through finds
     * the route already there, validates against that rather than a stock body, and changes nothing.
     */
    @Test fun aSecondControlOnTheRowTextGetterLeavesTheBlockAsItIs() = withCqlRowNames {
        val secret = cqlRowFixture().methods.single { it.name == "BWo" }
        assertNull(secret.unsentIndicatorRouted())
        secret.injectUnsentIndicator()
        val routed = secret.implementation!!.instructions.toList()
        assertEquals(true, secret.unsentIndicatorRouted(), "an encrypted chat's row goes through the class's helper")
        assertTrue(secret.validateUnsentIndicator())
        secret.injectUnsentIndicator()
        assertEquals(routed, secret.implementation!!.instructions.toList())

        // An ordinary chat's row takes the other route, straight to the extension, and that one is just as final.
        val wrapper = messageWrapperFixture().methods.single { it.name == "BWo" }
        assertNull(wrapper.unsentIndicatorRouted())
        wrapper.injectUnsentIndicator()
        val plain = wrapper.implementation!!.instructions.toList()
        assertEquals(false, wrapper.unsentIndicatorRouted())
        assertFalse(wrapper.validateUnsentIndicator())
        wrapper.injectUnsentIndicator()
        assertEquals(plain, wrapper.implementation!!.instructions.toList())
    }

    /** #172 on 587: the helper reads the row's ids, time, sender, type and subtype and hands them to the extension in order. */
    @Test fun theUnsentRowHelperReadsEveryColumnTheExtensionNeeds() = withCqlRowNames {
        val row = cqlRowFixture()
        val helper = unsentRowHelper(row.type)
        assertEquals("Lfixture/CqlRow;->$UNSENT_ROW_HELPER(Lfixture/CqlRow;Ljava/lang/String;I)Ljava/lang/String;", helper.hookId())
        assertTrue(AccessFlags.STATIC.isSet(helper.accessFlags))
        val code = helper.implementation!!.instructions.toList()
        val calls = code.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() }
        assertEquals(listOf("B9d(I)Ljava/lang/String;", "CA3(I)Ljava/lang/String;", "CsI(I)J", "Cca(I)J", "BxR(I)I", "BxP(I)I")
            .map { "Lfixture/CqlRow;->$it" } +
            "$SETTINGS->labelKeptUnsentRow(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJII)Ljava/lang/String;", calls)
        // Each getter is called on the row (p0, v9) with its index (p2, v11).
        for (read in code.filter { it.opcode == Opcode.INVOKE_VIRTUAL }) assertEquals(listOf(9, 11),
            (read as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
        val handoff = code.single { it.opcode == Opcode.INVOKE_STATIC_RANGE } as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        assertEquals(0 to 9, handoff.startRegister to handoff.registerCount)
        assertEquals(listOf(Opcode.MOVE_OBJECT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_WIDE,
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT), code.filter { it.opcode != Opcode.INVOKE_VIRTUAL }.take(7).map { it.opcode })
        assertEquals(listOf(0, 1, 2, 3, 5, 7, 8), code.filter { it.opcode != Opcode.INVOKE_VIRTUAL }.take(7).map { (it as OneRegisterInstruction).registerA })
        assertEquals(Opcode.RETURN_OBJECT, code.last().opcode)

        row.addUnsentRowHelper(helper)
        assertTrue(row.methods.any { it.hookId() == helper.hookId() })
        assertFailsWith<PatchException>("a second helper") { row.addUnsentRowHelper(unsentRowHelper(row.type)) }
        // A row class without the time getter can't take it, and is refused before anything is added.
        val noStamp = cqlRowFixture(stampGetters = false)
        assertFailsWith<PatchException> { noStamp.checkUnsentRowHelper() }
        assertTrue(noStamp.methods.none { it.name == UNSENT_ROW_HELPER })
    }

    /** 582's three-parameter instance handler and 583's static four-parameter one are refused. */
    @Test fun anOlderRevokeHandlerIsRefused() {
        val static = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        val map = "${SESSION}Ljava/lang/String;Ljava/util/Map;"
        fun revoke(registers: Int, flags: Int = AccessFlags.PUBLIC.value, types: String = "${SESSION}Ljava/lang/String;") = fixtureMethod(
            "Lfixture/Revoke;->A00(Landroid/content/Intent;$types)V", "return-void", registers, flags)
        assertFailsWith<PatchException> { revoke(5).validateKeepUnsent() }
        assertFailsWith<PatchException> { revoke(5, static).validateKeepUnsent() }
        assertFailsWith<PatchException> { revoke(11, static, map).validateKeepUnsent() }
        for (types in listOf("Ljava/lang/String;Ljava/lang/Object;", "Ljava/lang/String;$SESSION"))
            assertFailsWith<PatchException>(types) { revoke(5, types = types).validateKeepUnsent() }
    }

    @Test fun discoveryFindsOnlyTheInstanceRevokeHandler() {
        val static = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        val revoke = "const-string v0, \"com.facebook.stella.ipc.messenger.ACTION_REVOKE_MESSAGE\"\nreturn-void"
        fun found(types: String, flags: Int) = findControls(listOf(fixtureClass("Lfixture/Revoke;", listOf(
            fixtureMethod("Lfixture/Revoke;->A00(Landroid/content/Intent;$types)V", revoke, 11, flags))))).getValue("keep_unsent").size
        assertEquals(1, found("${SESSION}Ljava/lang/String;Ljava/util/Map;", AccessFlags.PUBLIC.value))
        assertEquals(0, found("${SESSION}Ljava/lang/String;", AccessFlags.PUBLIC.value))
        assertEquals(0, found("${SESSION}Ljava/lang/String;", static))
        assertEquals(0, found("${SESSION}Ljava/lang/String;Ljava/util/Map;", static))
        assertEquals(0, found("Ljava/lang/String;Ljava/lang/Object;", AccessFlags.PUBLIC.value))
    }

    /** 584 handles the revoke in an instance (Intent, session, String, Map) method, so its Intent is p1. */
    @Test fun theInstanceRevokeHandlerReadsItsIntentFromP1() {
        val map = "${SESSION}Ljava/lang/String;Ljava/util/Map;"
        fun handler(types: String, registers: Int = 11) =
            fixtureMethod("Lfixture/Revoke;->A00(Landroid/content/Intent;$types)V", "return-void", registers, AccessFlags.PUBLIC.value)
        assertEquals(1, handler(map).validateKeepUnsent())
        assertFailsWith<PatchException> { handler("${SESSION}Ljava/lang/String;Ljava/lang/Object;").validateKeepUnsent() }
        assertFailsWith<PatchException> { handler("Ljava/lang/Object;Ljava/lang/String;Ljava/util/Map;").validateKeepUnsent() }
        // p1 lands on v15 with 19 registers and on v16 with 20, where a plain invoke can't reach it.
        handler(map, 19).validateKeepUnsent()
        assertFailsWith<PatchException> { handler(map, 20).validateKeepUnsent() }
        val method = handler(map)
        method.injectKeepUnsent()
        val read = method.implementation!!.instructions.single {
            (it as? ReferenceInstruction)?.reference?.toString() == "Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;"
        } as FiveRegisterInstruction
        assertEquals(method.parameterRegister(1), read.registerC)
    }

    @Test fun settingsHaveALauncherEntryAndAPrivateProviderWithoutChangingHostPermissions() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ByteArrayInputStream(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application><activity android:name="stock.Activity" android:permission="stock.permission" /></application></manifest>""".toByteArray(),
        ))
        document.addSettingsEntry()
        val provider = document.getElementsByTagName("provider").item(0) as org.w3c.dom.Element
        assertEquals("false", provider.getAttribute("android:exported"))
        val activities = document.getElementsByTagName("activity")
        assertEquals("stock.permission", (activities.item(0) as org.w3c.dom.Element).getAttribute("android:permission"))
        val settings = activities.item(1) as org.w3c.dom.Element
        // A string resource and the APK's own icon: a realme launcher showed plain text and Android's gear as Messenger's (#141).
        assertEquals("@string/$SETTINGS_LABEL", settings.getAttribute("android:label"))
        assertEquals("@drawable/$SETTINGS_ICON", settings.getAttribute("android:icon"))
        // Only the alias carries the launcher filter, so hiding it leaves the activity reachable.
        assertEquals(0, settings.getElementsByTagName("intent-filter").length)
        // Its sheets open from extras only Messenger may set, so other apps go through the alias or the trimming entry.
        assertEquals("app.hushmessenger.extension.SettingsActivity", settings.getAttribute("android:name"))
        assertEquals("false", settings.getAttribute("android:exported"))
        val entry = activities.item(2) as org.w3c.dom.Element
        assertEquals("app.hushmessenger.extension.SettingsEntry", entry.getAttribute("android:name"))
        assertEquals("true", entry.getAttribute("android:exported"))
        assertEquals(0, entry.getElementsByTagName("intent-filter").length)
        // In the settings task, so an adb start that clears its task never clears Messenger's.
        assertEquals(settings.getAttribute("android:taskAffinity"), entry.getAttribute("android:taskAffinity"))
        assertEquals("true", entry.getAttribute("android:noHistory"))
        val alias = document.getElementsByTagName("activity-alias").item(0) as org.w3c.dom.Element
        assertEquals("app.hushmessenger.extension.SettingsLauncher", alias.getAttribute("android:name"))
        assertEquals("app.hushmessenger.extension.SettingsActivity", alias.getAttribute("android:targetActivity"))
        assertEquals("@string/$SETTINGS_LABEL", alias.getAttribute("android:label"))
        assertEquals("@drawable/$SETTINGS_ICON", alias.getAttribute("android:icon"))
        assertEquals("android.intent.category.LAUNCHER", (alias.getElementsByTagName("category").item(0) as org.w3c.dom.Element).getAttribute("android:name"))
        // A launcher match for the package has to reach Messenger itself, not this alias (#75).
        assertEquals("-1", (alias.getElementsByTagName("intent-filter").item(0) as org.w3c.dom.Element).getAttribute("android:priority"))
        assertFailsWith<PatchException> { document.addSettingsEntry() }
    }

    @Test fun notificationsSuggestionsJoinTheStockPreferenceAndSkipTheServerOverride() {
        val serverBranch = 20
        val reader = peopleJewelMethod()
        val original = reader.implementation!!.instructions.toList()
        assertEquals(Opcode.IF_NEZ, original[serverBranch].opcode)
        reader.injectPeopleSection()
        val code = reader.implementation!!.instructions.toList()
        fun assertSwitch(index: Int, method: String) {
            assertEquals("$SETTINGS->$method(Z)Z", (code[index] as ReferenceInstruction).reference.toString())
            assertEquals(listOf(1, 0), (code[index] as FiveRegisterInstruction).let { listOf(it.registerCount, it.registerC) })
            assertEquals(Opcode.MOVE_RESULT, code[index + 1].opcode)
            assertEquals(0, (code[index + 1] as OneRegisterInstruction).registerA)
        }
        assertEquals(original.take(12), code.take(12))
        assertSwitch(12, "hidePeopleSection")
        assertEquals(original.subList(12, serverBranch), code.subList(14, serverBranch + 2))
        assertSwitch(serverBranch + 2, "keepPeopleSection")
        assertEquals(original.drop(serverBranch), code.drop(serverBranch + 4))
        // Both stock branches still skip to the original "not hidden" return.
        assertEquals(code.lastIndex, code.branchTarget(14))
        assertEquals(code.lastIndex, code.branchTarget(serverBranch + 4))
    }

    /**
     * 584 and most 584.1 builds keep false in v5 of ten registers, and some 584.1 arm64 builds in v3 of eight. Either
     * works while the default stays a local nothing overwrites before the server branch. 583's reader is refused.
     */
    @Test fun theNotificationsReaderTakesEitherFalseRegisterAndRefuses583s() {
        for (reader in listOf(peopleJewelMethod(), peopleJewelMethod(default = "v3", registers = 8, logger = "v4"))) {
            reader.injectPeopleSection()
            val code = reader.implementation!!.instructions.toList()
            assertEquals("$SETTINGS->hidePeopleSection(Z)Z", (code[12] as ReferenceInstruction).reference.toString())
            assertEquals("$SETTINGS->keepPeopleSection(Z)Z", (code[22] as ReferenceInstruction).reference.toString())
            assertEquals(code.lastIndex, code.branchTarget(14))
        }
        val flag583 = "72344188615735036L"
        for (changed in listOf(
            // v1 holds the preferences, v8 is a parameter, and v2 takes the logger's result before the server branch.
            peopleJewelMethod(default = "v1"),
            peopleJewelMethod(default = "v8"),
            peopleJewelMethod(default = "v2"),
            // 583's reader: its own flag, false in v3 of eight registers.
            peopleJewelMethod(serverFlag = flag583, default = "v3", registers = 8, logger = "v4"),
            peopleJewelMethod(serverFlag = flag583),
        )) {
            val before = changed.implementation!!.instructions.toList()
            assertFailsWith<PatchException> { changed.injectPeopleSection() }
            assertEquals(before, changed.implementation!!.instructions.toList())
        }
    }

    @Test fun changedNotificationsSuggestionsReaderFailsBeforeEditing() {
        for (changed in listOf(
            peopleJewelMethod(resultRegister = "v3"),
            peopleJewelMethod(key = "LX/JTx;->A00:LX/1BL;"),
            peopleJewelMethod(flags = AccessFlags.PUBLIC.value),
            peopleJewelMethod(serverFlag = "0x1L"),
            peopleJewelMethod(serverTarget = ":hidden"),
            // A second load of the flag makes the server branch ambiguous.
            peopleJewelMethod(extraFlag = true),
            // Older readers: one call for the list reset moves the flag to 16, and one without the logger.
            peopleJewelMethod(inlinedReset = true),
            peopleJewelMethod(logged = false),
        )) {
            val before = changed.implementation!!.instructions.toList()
            assertFailsWith<PatchException> { changed.injectPeopleSection() }
            assertEquals(before, changed.implementation!!.instructions.toList())
        }
    }

    @Test fun peopleTabFlowGetsEmptySuggestionsOnlyWhileTheSwitchIsOn() {
        val publish = peopleTabMethod()
        val original = publish.implementation!!.instructions.toList()
        publish.injectPeopleTab()
        val code = publish.implementation!!.instructions.toList()
        fun ref(index: Int) = (code[index] as ReferenceInstruction).reference.toString()
        fun args(index: Int) = (code[index] as FiveRegisterInstruction).let { listOf(it.registerCount, it.registerC, it.registerD) }
        assertEquals("$SETTINGS->enabled(Ljava/lang/String;)Z", ref(1))
        assertEquals(Opcode.IF_EQZ, code[3].opcode)
        assertEquals(14, code.branchTarget(3))
        assertEquals(original, code.drop(14))
        assertEquals("LX/JZ6;->A08:LX/QIc;", ref(4))
        assertEquals(listOf(1, 3), (code[4] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        assertEquals("LX/QIc;->A0C:LX/Bwq;", ref(5))
        assertEquals(listOf(1, 1), (code[5] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        assertEquals("$IMMUTABLE_LIST->of()$IMMUTABLE_LIST", ref(6))
        assertEquals("Ljava/util/Collections;->emptyMap()Ljava/util/Map;", ref(8))
        assertEquals("LX/030;->A00(Ljava/lang/Object;Ljava/lang/Object;)LX/030;", ref(10))
        assertEquals(listOf(2, 2, 0), args(10))
        assertEquals("LX/BiH;->A1X(Ljava/lang/Object;Ljava/lang/Object;)V", ref(12))
        assertEquals(listOf(2, 1, 0), args(12))
        assertEquals(Opcode.RETURN_VOID, code[13].opcode)
    }

    @Test fun searchSuggestionsSourceReturnsNoSectionsOnlyWhileTheSwitchIsOn() {
        val source = peopleSearchMethod()
        val original = source.implementation!!.instructions.toList()
        val at = original.indexOfFirst { it.opcode == Opcode.SGET_OBJECT }
        source.injectPeopleSearch()
        val code = source.implementation!!.instructions.toList()
        assertEquals(original.take(at), code.take(at))
        assertEquals("$SETTINGS->enabled(Ljava/lang/String;)Z", (code[at + 1] as ReferenceInstruction).reference.toString())
        // The check borrows the status register, which the untouched status load overwrites next.
        assertEquals(0, (code[at + 2] as OneRegisterInstruction).registerA)
        assertEquals(at + 6, code.branchTarget(at + 3))
        assertEquals("$IMMUTABLE_LIST->of()$IMMUTABLE_LIST", (code[at + 4] as ReferenceInstruction).reference.toString())
        assertEquals(1, (code[at + 5] as OneRegisterInstruction).registerA)
        assertEquals(original.drop(at), code.drop(at + 6))
    }

    @Test fun changedSearchSuggestionsSourceFailsBeforeEditing() {
        for (changed in listOf(
            peopleSearchMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            peopleSearchMethod(status = "LX/0R2;->A0N:Ljava/lang/Long;"),
            peopleSearchMethod(wrap = "LX/CW4;->A0m(${IMMUTABLE_LIST}Ljava/lang/Object;)LX/EBu;"),
            peopleSearchMethod(wrap = "LX/CW4;->A0m(${IMMUTABLE_LIST}Ljava/lang/Integer;)LX/EBv;"),
            peopleSearchMethod(statusRegister = "v2"),
            // A path that joins at the status load would skip the check.
            peopleSearchMethod(jumpToStatus = true),
        )) {
            val before = changed.implementation!!.instructions.toList()
            assertFailsWith<PatchException> { changed.injectPeopleSearch() }
            assertEquals(before, changed.implementation!!.instructions.toList())
        }
    }

    @Test fun theStoryQueryIsFoundThroughARedexStringTableLookup() {
        val lookup = "LX/Tbl;->A00(I)Ljava/lang/String;"
        val tables = mapOf(lookup to mapOf(7 to STORY_SUGGESTIONS_QUERY, 6 to "SomethingElse"))
        fun caller(key: String, call: String = "invoke-static {v1}, $lookup") = fixtureMethod(PEOPLE_STORY_HOOK,
            "$key\n$call\nmove-result-object v0\nreturn-void", registers = 4,
            flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        assertEquals(setOf(STORY_SUGGESTIONS_QUERY), caller("const/4 v1, 0x7").tableStrings(tables))
        assertEquals(1, caller("const/4 v1, 0x7").implementation!!.instructions.toList().indexOfAnchor(STORY_SUGGESTIONS_QUERY, tables))
        assertEquals(setOf("SomethingElse"), caller("const/4 v1, 0x6").tableStrings(tables))
        // A key loaded into another register, a key that is not in the table, or another table gives no anchor.
        assertEquals(emptySet(), caller("const/4 v2, 0x7").tableStrings(tables))
        assertEquals(emptySet(), caller("const/4 v1, 0x5").tableStrings(tables))
        assertEquals(emptySet(), caller("const/4 v1, 0x7", "invoke-static {v1}, LX/Other;->A00(I)Ljava/lang/String;").tableStrings(tables))
        assertEquals(-1, caller("const/4 v1, 0x5").implementation!!.instructions.toList().indexOfAnchor(STORY_SUGGESTIONS_QUERY, tables))
    }

    @Test fun storyViewerSkipsItsSuggestionsRequestOnlyWhileTheSwitchIsOn() {
        val viewer = peopleStoryMethod()
        val original = viewer.implementation!!.instructions.toList()
        viewer.injectPeopleStory()
        val code = viewer.implementation!!.instructions.toList()
        assertEquals(original.take(4), code.take(4))
        assertEquals("people", (code[4] as ReferenceInstruction).reference.toString())
        assertEquals("$SETTINGS->enabled(Ljava/lang/String;)Z", (code[5] as ReferenceInstruction).reference.toString())
        // The check reuses the flag register, so both ways out leave it as the stock check would.
        assertEquals(0, (code[6] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_NEZ, code[7].opcode)
        assertEquals(0, (code[7] as OneRegisterInstruction).registerA)
        assertEquals(code.branchTarget(3), code.branchTarget(7))
        assertEquals(Opcode.RETURN_VOID, code[code.branchTarget(7)].opcode)
        assertEquals(original.drop(4), code.drop(8))
    }

    @Test fun changedStoryViewerRequestFailsBeforeEditing() {
        for (changed in listOf(
            peopleStoryMethod(flags = AccessFlags.PUBLIC.value),
            peopleStoryMethod(checkedFlag = "A0w"),
            peopleStoryMethod(skip = "if-eqz"),
            // A path that joins right after the check would skip it.
            peopleStoryMethod(jumpPastCheck = true),
        )) {
            val before = changed.implementation!!.instructions.toList()
            assertFailsWith<PatchException> { changed.injectPeopleStory() }
            assertEquals(before, changed.implementation!!.instructions.toList())
        }
    }

    /**
     * The list the handler publishes has to still be the one it loaded. Here a long written to v2 takes v3, where the list
     * sits, as its high half, and a check that only compared the first register of each write took the load as the last.
     */
    @Test fun aPeopleTabListOverwrittenByAWideWriteFailsBeforeEditing() {
        fun body(clobber: String) = fixtureMethod(PEOPLE_TAB_HOOK, """
            iget-object v1, v4, LX/JZ6;->A08:LX/QIc;
            iget-object v3, v4, LX/JZ6;->A09:$IMMUTABLE_LIST
            iget-object v0, v4, LX/JZ6;->A0C:Ljava/util/concurrent/ConcurrentHashMap;
            invoke-static {v0}, LX/4Vm;->A0E(Ljava/util/Map;)Ljava/util/Map;
            move-result-object v0
            invoke-static {v3}, LX/ZGV;->A10(Ljava/lang/Object;)V
            invoke-static {v0}, LX/ZGV;->A11(Ljava/lang/Object;)V
            iget-object v1, v1, LX/QIc;->A0C:LX/Bwq;
            $clobber
            invoke-static {v3, v0}, LX/030;->A00(Ljava/lang/Object;Ljava/lang/Object;)LX/030;
            move-result-object v0
            invoke-static {v1, v0}, LX/BiH;->A1X(Ljava/lang/Object;Ljava/lang/Object;)V
            return-void
        """.trimIndent(), registers = 5, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        // The same body with a narrow write next to the list still passes, so the refusal below is the wide write's.
        body("const/4 v2, 0x0").validatePeopleTab()
        val changed = body("const-wide/16 v2, 0x0")
        val before = changed.implementation!!.instructions.toList()
        assertFailsWith<PatchException> { changed.injectPeopleTab() }
        assertEquals(before, changed.implementation!!.instructions.toList())
    }

    @Test fun changedPeopleTabPublishFailsBeforeEditing() {
        for (changed in listOf(
            peopleTabMethod(flags = AccessFlags.PUBLIC.value),
            peopleTabMethod(setRegister = "v2"),
            peopleTabMethod(state = "LX/JZ6;->A08:Landroid/content/Context;"),
            peopleTabMethod(list = "LX/JZ6;->A09:Ljava/util/List;"),
            peopleTabMethod(pair = "LX/030;->A00(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
        )) {
            val before = changed.implementation!!.instructions.toList()
            assertFailsWith<PatchException> { changed.injectPeopleTab() }
            assertEquals(before, changed.implementation!!.instructions.toList())
        }
    }

    /** The launcher's preference check, read at 60 as in every supported build, with false in [default]. */
    private fun browserCheck(registers: Int = 8, default: Int = 2, branch: String = "if-nez", flags: Int = AccessFlags.PUBLIC.value) =
        MutableMethod(ImmutableMethod(
            MESSENGER_BROWSER_LAUNCHER, "A0L",
            listOf("Landroid/net/Uri;", SESSION).map { ImmutableMethodParameter(it, null, null) },
            "Z", flags, null, null, ImmutableMethodImplementation(registers, emptyList(), null, null),
        )).apply {
            addInstructionsWithLabels(0, "nop\n".repeat(60) + """
                sget-object v0, LX/1D1;->A1U:LX/1BK;
                invoke-interface {v1, v0, v$default}, $PREFERENCE_GETTER
                move-result v0
                $branch v0, :stock
                return v0
                :stock
                return v0
            """.trimIndent())
        }

    @Test fun browserInjectionRejectsStaticMethodsBeforeUsingTheWrongUriParameter() {
        val browser = browserCheck(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        val before = browser.implementation!!.instructions.toList()
        assertFailsWith<PatchException> { browser.injectBrowserPreference() }
        assertEquals(before, browser.implementation!!.instructions.toList())
    }

    /** The check keeps false in v2 of eight registers and returns when the answer is on. */
    @Test fun theBrowserCheckTakesTheAnswerBeforeItsBranch() {
        val check = browserCheck()
        assertEquals(63, check.validateBrowserPreference())
        check.injectBrowserPreference()
        val code = check.implementation!!.instructions.toList()
        assertEquals("$SETTINGS->preferExternalBrowser(ZLandroid/net/Uri;)Z", (code[63] as ReferenceInstruction).reference.toString())
        assertEquals(listOf(0, check.parameterRegister(1)), (code[63] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
        assertEquals(Opcode.MOVE_RESULT, code[64].opcode)
        assertEquals(0, (code[64] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_NEZ, code[65].opcode)
        // 584.1 arm64 gives the same check nine registers, still with false in v2.
        assertEquals(63, browserCheck(registers = 9).validateBrowserPreference())
        // 582's shape (false in v3 of nine registers, skipping ahead when the answer is off) and any mix of the two are
        // refused before anything changes.
        for ((registers, default, branch) in listOf(
            Triple(9, 3, "if-eqz"), Triple(9, 3, "if-nez"), Triple(8, 2, "if-eqz"), Triple(8, 3, "if-nez"), Triple(9, 2, "if-eqz"),
            Triple(10, 3, "if-eqz"), Triple(10, 2, "if-nez"),
        )) {
            val changed = browserCheck(registers, default, branch)
            val before = changed.implementation!!.instructions.toList()
            assertFailsWith<PatchException>("$registers $default $branch") { changed.injectBrowserPreference() }
            assertEquals(before, changed.implementation!!.instructions.toList())
        }
    }

    @Test fun theLauncherCheckIsTheBrowserHookAnd582sSkipReasonLoggerIsNot() {
        val check = "$MESSENGER_BROWSER_LAUNCHER->A0L(Landroid/net/Uri;$SESSION)Z"
        val launcher = fixtureClass(MESSENGER_BROWSER_LAUNCHER, listOf(
            fixtureMethod(check, "const/4 v0, 0x0\nreturn v0"),
            // A static method with the same parameters isn't the check.
            fixtureMethod("$MESSENGER_BROWSER_LAUNCHER->A0M(Landroid/net/Uri;$SESSION)Z", "const/4 v0, 0x0\nreturn v0",
                flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
        ))
        // 582 logged the skip reason in a method of its own, and that method was the hook. No 583 build logs it.
        val logger = fixtureClass("LX/1Iab;", listOf(fixtureMethod("LX/1Iab;->A00(Landroid/net/Uri;)Z", """
            const-string v0, "iab_skipped_reason"
            const-string v0, "user_prefers_external"
            const/4 v0, 0x0
            return v0
        """.trimIndent())))
        assertEquals(listOf(check), findControls(listOf(launcher)).getValue("browser").map { it.hookId() })
        assertEquals(listOf(check), findControls(listOf(launcher, logger)).getValue("browser").map { it.hookId() })
        assertTrue(findControls(listOf(logger)).getValue("browser").isEmpty())
    }

    /** 591's A08 cut down: the capability check, the exempt list, Messenger's own preference and the two reasons. */
    private fun browserReason(answer: Int = 0, checked: Int = answer) = fixtureMethod(
        "$MESSENGER_BROWSER_LAUNCHER->A08(Landroid/net/Uri;${SESSION}LX/5lq;)Ljava/lang/String;", """
        iget-object v0, p0, $MESSENGER_BROWSER_LAUNCHER->A02:LX/13Y;
        invoke-interface {v0}, LX/13X;->DrS()Ljava/lang/Object;
        move-result-object v1
        check-cast v1, LX/1tA;
        const/16 v0, 0x2c
        invoke-virtual {v1, p2, v0}, LX/1tA;->A03(${SESSION}I)Z
        move-result v0
        if-nez v0, :listed
        const-string v0, "$BROWSER_NO_CAPABILITY"
        return-object v0
        :listed
        sget-object v0, $MESSENGER_BROWSER_LAUNCHER->A0L:Ljava/util/List;
        invoke-interface {v0, p3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z
        move-result v0
        xor-int/lit8 v0, v0, 0x1
        if-eqz v0, :none
        new-instance v0, LX/RGl;
        invoke-direct {v0}, LX/RGl;-><init>()V
        invoke-virtual {v0, p2}, LX/RGl;->A00($SESSION)Z
        move-result v$answer
        if-eqz v$checked, :none
        const-string v0, "$USER_PREFERS_EXTERNAL"
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent(), registers = 6, flags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value)

    // #358: a shared link's card takes the launcher's coroutine route, which asks this reason check and never A0L.
    @Test fun aCardsLinkAsksTheSameExternalBrowserAnswer() {
        val reason = browserReason()
        val stock = reason.implementation!!.instructions.toList()
        assertEquals(listOf(reason.hookId()), findControls(listOf(fixtureClass(MESSENGER_BROWSER_LAUNCHER, listOf(reason))))
            .getValue(BROWSER_REASON).map { it.hookId() })
        assertEquals(18, reason.browserReasonAnswer())
        reason.injectBrowserReason()
        val code = reason.implementation!!.instructions.toList()
        assertEquals("$SETTINGS->preferExternalBrowser(ZLandroid/net/Uri;)Z", (code[19] as ReferenceInstruction).reference.toString())
        assertEquals(listOf(0, reason.parameterRegister(1)), (code[19] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
        assertEquals(Opcode.MOVE_RESULT, code[20].opcode)
        assertEquals(Opcode.IF_EQZ, code[21].opcode)
        // The exempt list's branch and the preference's still land on the null answer, past the hook.
        assertEquals(listOf(24, 24), listOf(14, 21).map { code.branchTarget(it) })
        assertStockKept(stock, code.filterIndexed { i, _ -> i != 19 && i != 20 }, "reason check")
        // An answer read into one register and checked in another isn't the tested shape, and nothing changes.
        val changed = browserReason(answer = 1, checked = 0)
        val before = changed.implementation!!.instructions.toList()
        assertFailsWith<PatchException> { changed.injectBrowserReason() }
        assertEquals(before, changed.implementation!!.instructions.toList())
    }

    /**
     * 591's chat link opener cut down to its two Facebook app routes: the video handler, which asks the launcher and
     * jumps to its launch on a yes, and the generic one, which falls through to its launch and jumps past it on a no.
     */
    private fun facebookRoutes(second: String = "A03", answer: Int = 0, branch: String = "if-eqz", padding: Int = 0) = fixtureMethod(
        "LX/8ad;->A0F(Landroid/content/Context;Landroid/net/Uri;LX/hQk;LX/RVV;)V", """
        invoke-virtual {p2, p3}, LX/hQk;->A03(LX/RVV;)Z
        move-result v3
        if-nez v3, :video
        return-void
        :video
        new-instance v4, LX/hBe;
        invoke-direct {v4}, LX/hBe;-><init>()V
        const-string v1, "FacebookVideosLinkHandler#createPlatformParams:1"
        invoke-virtual {p2, p3}, LX/hQk;->$second(LX/RVV;)Z
        move-result v$answer
        $branch v0, :browser
        ${"nop\n".repeat(padding)}new-instance v4, LX/hBe;
        invoke-direct {v4}, LX/hBe;-><init>()V
        const-string v1, "LinkHandlingHelper#launchFacebookApp:1"
        return-void
        :browser
        return-void
    """.trimIndent(), registers = 9, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

    // #415: both routes' yes goes through the extension before Messenger acts on it, and nothing else moves.
    @Test fun eachFacebookAppRouteAsksTheExtensionFirst() {
        val routes = facebookRoutes()
        val stock = routes.implementation!!.instructions.toList()
        assertEquals(listOf(routes.hookId()), findControls(listOf(fixtureClass("LX/8ad;", listOf(routes))))
            .getValue(FACEBOOK_APP).map { it.hookId() })
        assertEquals(listOf(8, 1), routes.facebookAppAnswers())
        routes.injectFacebookApp()
        val code = routes.implementation!!.instructions.toList()
        for ((at, register) in listOf(2 to 3, 11 to 0)) {
            assertEquals("$SETTINGS->facebookAppTakes(Z)Z", (code[at] as ReferenceInstruction).reference.toString())
            assertEquals(register, (code[at] as FiveRegisterInstruction).registerC)
            assertEquals(Opcode.MOVE_RESULT, code[at + 1].opcode)
            assertEquals(register, (code[at + 1] as OneRegisterInstruction).registerA)
        }
        assertEquals(listOf(Opcode.IF_NEZ, Opcode.IF_EQZ), listOf(code[4].opcode, code[13].opcode))
        // The video yes still lands on its launch, the generic no still skips its own.
        assertEquals(listOf(6, 18), listOf(code.branchTarget(4), code.branchTarget(13)))
        assertStockKept(stock, code.filterIndexed { i, _ -> i !in setOf(2, 3, 11, 12) }, "Facebook routes")
        // Another launcher call, a branch on another register, a no side that reaches the launch and an ask too far
        // from its launch are all refused before anything changes.
        for (changed in listOf(facebookRoutes(second = "A04"), facebookRoutes(answer = 2), facebookRoutes(branch = "if-nez"),
            facebookRoutes(padding = 40))) {
            val before = changed.implementation!!.instructions.toList()
            assertTrue(findControls(listOf(fixtureClass("LX/8ad;", listOf(changed)))).getValue(FACEBOOK_APP).isEmpty())
            assertFailsWith<PatchException> { changed.injectFacebookApp() }
            assertEquals(before, changed.implementation!!.instructions.toList())
        }
    }
}

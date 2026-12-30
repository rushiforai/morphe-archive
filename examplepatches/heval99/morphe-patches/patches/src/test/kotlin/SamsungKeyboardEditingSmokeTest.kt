import app.template.patches.samsungkeyboard.features.TEXT_EDITING
import app.template.patches.samsungkeyboard.features.TEXT_EDITING_PAGE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile

private const val EDITING_PKG = "com.samsung.android.honeyboard"
private const val EDITING_CONTROLS = "Lapp/template/extension/samsungkeyboard/controls/"
private const val EDITING_SETTINGS = "Lapp/template/extension/hevalcontrols/HevalSettings;"
private const val EDITING_SERVICE = "Lcom/samsung/android/honeyboard/service/HoneyBoardService;"
private const val EDITING_BEE = "${EDITING_CONTROLS}TextEditingBee;"
private const val EDITING_CONTEXT = "Landroid/content/Context;"
private const val EDITING_LANGUAGE = "Lcom/samsung/android/honeyboard/base/languagepack/language/Language;"
private const val EDITING_VIEW_MODEL = "Lcom/samsung/android/honeyboard/icecone/clipboard/viewmodel/ClipboardViewModel;"

/** Volume keys move the cursor, More pinned clips and Text editing buttons. */
class SamsungKeyboardEditingSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.refText() = (this as? ReferenceInstruction)?.reference?.toString()
    private fun Instruction.reg() = (this as OneRegisterInstruction).registerA
    private fun Method.shape() = "$name(${params().joinToString("")})$returnType"
    private fun Method.key() = "$definingClass->${shape()}"

    private fun Instruction.registers(): List<Int> = buildList {
        if (this@registers is OneRegisterInstruction) add(registerA)
        if (this@registers is TwoRegisterInstruction) add(registerB)
        if (this@registers is ThreeRegisterInstruction) add(registerC)
        if (this@registers is FiveRegisterInstruction) addAll(listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount))
        if (this@registers is RegisterRangeInstruction) addAll(startRegister until startRegister + registerCount)
    }

    /** Opcode, registers, reference and literal: equal for the same instruction in the stock and the patched method. */
    private fun Instruction.signature() =
        "${opcode.name} ${registers()} ${refText()} ${(this as? NarrowLiteralInstruction)?.narrowLiteral}"

    /** The patched method without the [inserted] instruction indexes is the stock method, with as many registers. */
    private fun assertStockBesides(patched: Method, stock: Method, inserted: Set<Int>, label: String) {
        assertEquals(
            stock.instructions().map { it.signature() },
            patched.instructions().filterIndexed { i, _ -> i !in inserted }.map { it.signature() },
            "$label: stock code changed",
        )
        assertEquals(stock.implementation!!.registerCount, patched.implementation!!.registerCount, "$label: register count")
    }

    /** The index an `if` at [at] jumps to. */
    private fun jump(code: List<Instruction>, at: Int): Int {
        val target = code.take(at).sumOf { it.codeUnits } + (code[at] as OffsetInstruction).codeOffset
        var offset = 0
        code.forEachIndexed { i, insn ->
            if (offset == target) return i
            offset += insn.codeUnits
        }
        return -1
    }

    /** The Java side asks its switch. */
    private fun assertAsks(method: Method, id: String) {
        val code = method.instructions()
        assertTrue(code.any { it.stringRef() == id }, "${method.key()} does not name $id")
        assertTrue(code.any { it.methodRef()?.let { r -> r.definingClass == EDITING_SETTINGS && r.name == "isEnabled" } == true }, "${method.key()} does not ask its switch")
    }

    @Test
    fun `Samsung Keyboard editing patches emit their hooks`() {
        val root = repoRoot()
        val apk = File(root, "apks/samsungkeyboard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = EDITING_PKG,
            version = "5.9.50.48",
            versionCode = 595048400,
            patchNames = setOf("Patch settings", "Volume keys move the cursor", "More pinned clips", "Text editing buttons"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        val stockByType = patchedApkClasses(apk).associateBy { it.type }
        val app = classes.filter { it.type in stockByType }
        fun stockOf(m: Method) = stockByType.getValue(m.definingClass).methods.single { it.shape() == m.shape() }
        fun java(name: String, method: String) = byType.getValue("$EDITING_CONTROLS$name;").methods.single { it.name == method }

        // --- 1. Volume keys: both key handlers ask the extension first, and only a true answer returns early ---
        val service = byType.getValue(EDITING_SERVICE)
        for ((handler, target) in listOf("onKeyDown" to "down", "onKeyUp" to "up")) {
            val method = service.methods.single { it.shape() == "$handler(ILandroid/view/KeyEvent;)Z" }
            val code = method.instructions()
            assertEquals(Opcode.INVOKE_STATIC_RANGE, code[0].opcode, "$handler: call shape")
            assertEquals(
                "${EDITING_CONTROLS}VolumeCursor;->$target(Landroid/inputmethodservice/InputMethodService;ILandroid/view/KeyEvent;)Z",
                code[0].refText(), "$handler: wrong call",
            )
            val self = method.implementation!!.registerCount - 3
            assertTrue(self >= 1, "$handler: v0 is a parameter")
            assertEquals(listOf(self, self + 1, self + 2), code[0].registers(), "$handler: not the service, the key and the event")
            assertEquals(Opcode.MOVE_RESULT, code[1].opcode)
            assertEquals(Opcode.IF_EQZ, code[2].opcode, "$handler: a false answer does not go on")
            assertEquals(Opcode.CONST_4, code[3].opcode)
            assertEquals(1, (code[3] as NarrowLiteralInstruction).narrowLiteral, "$handler: the key is not reported as handled")
            assertEquals(Opcode.RETURN, code[4].opcode)
            assertEquals(listOf(0, 0, 0, 0), (1..4).map { code[it].reg() }, "$handler: registers of the hook")
            assertEquals(5, jump(code, 2), "$handler: a false answer does not reach the stock code")
            assertStockBesides(method, stockOf(method), (0..4).toSet(), handler)
        }
        assertAsks(java("VolumeCursor", "down"), "samsungkeyboard.volume_cursor")

        // --- 2. Pinned clips: every place that compares with the stock 20 asks the limit helper ---
        fun Method.loads20() = instructions().indices.filter {
            val insn = instructions()[it]
            (insn.opcode == Opcode.CONST_16 || insn.opcode == Opcode.CONST) && (insn as NarrowLiteralInstruction).narrowLiteral == 20
        }
        fun pins(m: Method) = m.instructions().any { it.methodRef()?.let { r -> r.definingClass == EDITING_VIEW_MODEL && r.name in setOf("updatePinnedByItemSelection", "updatePinnedByPinSelection") } == true }
        // The whole app: a comparison with 20 in code that handles clips.
        val compares = setOf(Opcode.IF_LE, Opcode.IF_LT, Opcode.IF_GT, Opcode.IF_GE)
        val limitSites = stockByType.values.flatMap { it.methods }.filter { m ->
            val code = m.instructions()
            code.any { it.refText()?.contains("/icecone/clipboard/") == true } && m.loads20().any { at ->
                code.drop(at + 1).take(3).any { it.opcode in compares && code[at].reg() in it.registers() }
            }
        }.map { it.key() }.toSet()
        assertEquals(3, limitSites.size, "stock pin limit sites: $limitSites")
        val limited = app.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.name == "morpheHevalPinLimit" } && m.name != "morpheHevalPinLimit" }
        assertEquals(limitSites, limited.map { it.key() }.toSet(), "not every pin limit asks the helper")
        assertEquals(2, limited.count(::pins), "pin actions of the clipboard panel")
        assertEquals(1, limited.count { m -> m.instructions().any { it.stringRef() == "restoreClipList" } }, "clipboard restore")
        for (method in limited) {
            val code = method.instructions()
            val label = method.key()
            val at = method.loads20().single()
            val r = code[at].reg()
            val helper = code[at + 1].methodRef()!!
            assertEquals("morpheHevalPinLimit", helper.name, "$label: the helper does not follow the 20")
            assertEquals(Opcode.INVOKE_STATIC_RANGE, code[at + 1].opcode)
            assertEquals(listOf(r), code[at + 1].registers(), "$label: the helper takes another register")
            assertEquals(Opcode.MOVE_RESULT, code[at + 2].opcode)
            assertEquals(r, code[at + 2].reg(), "$label: the limit goes to another register")
            assertTrue(code.drop(at + 3).take(2).any { it.opcode == Opcode.IF_LE && (it as TwoRegisterInstruction).registerB == r }, "$label: the comparison does not use the limit")
            val inserted = mutableSetOf(at + 1, at + 2)
            if (pins(method)) {
                val message = code.indices.single { code[it].methodRef()?.name == "morpheHevalPinMessage" }
                assertEquals("format", code[message - 2].methodRef()?.name, "$label: the message helper does not follow String.format")
                assertEquals(Opcode.MOVE_RESULT_OBJECT, code[message - 1].opcode)
                val text = code[message - 1].reg()
                assertEquals(Opcode.INVOKE_STATIC_RANGE, code[message].opcode)
                assertEquals(listOf(text), code[message].registers(), "$label: the message helper takes another register")
                assertEquals(Opcode.MOVE_RESULT_OBJECT, code[message + 1].opcode)
                assertEquals(text, code[message + 1].reg(), "$label: the message goes to another register")
                val toast = code.drop(message).first { it.methodRef()?.name == "makeText" }
                assertEquals(text, toast.registers()[1], "$label: the toast shows another text")
                inserted += setOf(message, message + 1)
            }
            assertStockBesides(method, stockOf(method), inserted, label)
        }
        // The helpers sit in the class with the clipboard history's size, which the restore's class reads as well.
        val holder = byType.getValue(limited.map { m -> m.instructions().first { it.methodRef()?.name == "morpheHevalPinLimit" }.methodRef()!!.definingClass }.toSet().single())
        val cap = holder.methods.single { it.name == "<clinit>" }.instructions().single { it.opcode == Opcode.SPUT }.refText()
        for ((name, shape) in listOf("morpheHevalPinLimit" to "limit(II)I", "morpheHevalPinMessage" to "message(Ljava/lang/String;I)Ljava/lang/String;")) {
            val helper = holder.methods.single { it.name == name }
            assertTrue(AccessFlags.PUBLIC.isSet(helper.accessFlags) && AccessFlags.STATIC.isSet(helper.accessFlags), "$name is not public static")
            val code = helper.instructions()
            assertEquals(4, code.size, "$name: size")
            assertEquals(Opcode.SGET, code[0].opcode)
            assertEquals(cap, code[0].refText(), "$name: not the size of the clipboard history")
            assertEquals("${EDITING_CONTROLS}PinnedClips;->$shape", code[1].refText())
            assertEquals(listOf(1, 0), code[1].registers(), "$name: arguments")
            assertEquals(listOf(0, 0), listOf(code[2].reg(), code[3].reg()), "$name: result")
        }
        // The clean-up of a full history survives one with only pinned clips.
        val enforcers = app.flatMap { it.methods }.filter { m ->
            m.returnType == "V" && m.params().size == 2 && m.params()[1].endsWith("/clipboard/data/entity/Clip;") &&
                m.instructions().any { it.refText() == "Ljava/util/ArrayList;->isEmpty()Z" } &&
                stockOf(m).instructions().none { it.refText() == "Ljava/util/ArrayList;->isEmpty()Z" }
        }
        assertEquals(1, enforcers.size, "guarded clean-ups: ${enforcers.map { it.key() }}")
        enforcers.single().let { m ->
            val at = m.instructions().indexOfFirst { it.refText() == "Ljava/util/ArrayList;->isEmpty()Z" }
            assertEquals("Ljava/util/ArrayList;->get(I)Ljava/lang/Object;", m.instructions()[at + 3].refText())
            assertEquals(Opcode.RETURN_VOID, m.instructions()[jump(m.instructions(), at + 2)].opcode, "an empty list does not end the clean-up")
            // Before that it compares with the history's size, or with 20 more than the pinned clips when that is more.
            val code = m.instructions()
            val room = code.indices.single { code[it].methodRef()?.name == "room" }
            assertEquals("${EDITING_CONTROLS}PinnedClips;->room(ILjava/util/List;)I", code[room].refText())
            assertEquals(Opcode.SGET, code[room - 1].opcode)
            assertEquals(cap, code[room - 1].refText(), "clean-up: not the size of the clipboard history")
            assertEquals("Ljava/util/List;->size()I", code[room - 3].refText())
            val size = code[room - 1].reg()
            assertEquals(listOf(size) + code[room - 3].registers(), code[room].registers(), "room(size, clips)")
            assertEquals(Opcode.MOVE_RESULT, code[room + 1].opcode)
            assertEquals(size, code[room + 1].reg())
            assertEquals(Opcode.IF_LT, code[room + 2].opcode)
            assertEquals(listOf(code[room - 2].reg(), size), code[room + 2].registers(), "clean-up: the comparison does not use the answer")
            assertStockBesides(m, stockOf(m), setOf(room, room + 1, at, at + 1, at + 2), "clean-up")
            val entity = m.params()[1]
            assertEquals(listOf(entity, "$entity->getPinned()Z", null, null), java("PinnedClips", "pinned").instructions().map { it.refText() })
        }

        // --- 3. Text editing: our toolbar item is a complete item of the keyboard ---
        val bee = byType.getValue(EDITING_BEE)
        val model = app.flatMap { it.methods }.single { m -> m.name == "getBeeId" && m.instructions().any { it.stringRef() == "kbd_adjust_size" } }
            .let { byType.getValue(it.definingClass) }
        assertEquals(model.superclass, bee.superclass, "our item has another base class")
        val info = model.methods.single { it.name == "getBeeInfo" }.returnType
        val abstract = mutableSetOf<String>()
        val concrete = mutableSetOf<String>()
        val queue = ArrayDeque(listOf(EDITING_BEE))
        val seen = mutableSetOf<String>()
        while (queue.isNotEmpty()) {
            val c = queue.removeFirst().takeIf(seen::add)?.let { byType[it] } ?: continue
            c.virtualMethods.forEach { (if (AccessFlags.ABSTRACT.isSet(it.accessFlags)) abstract else concrete) += it.shape() }
            c.superclass?.let(queue::add)
            queue.addAll(c.interfaces)
        }
        assertTrue("getBeeId()Ljava/lang/String;" in abstract, "the item interface was not reached: $seen")
        assertEquals(emptySet<String>(), abstract - concrete, "our item leaves methods open")
        assertEquals("text_editing", bee.methods.single { it.name == "getBeeId" }.instructions()[0].stringRef())
        assertEquals("${EDITING_CONTROLS}TextEditing;->toggle()V", bee.methods.single { it.name == "execute" }.instructions()[0].refText())
        assertEquals(1, bee.methods.count { it.name == "<init>" }, "constructors of our item")
        val init = bee.methods.single { it.name == "<init>" }
        assertEquals(listOf(EDITING_CONTEXT, "I", "I"), init.params())
        val modelCalls = model.methods.single { it.name == "<init>" }.instructions().mapNotNull { it.methodRef() }
        init.instructions().let { code ->
            // v0 = builder, v1 = this, v2 = context, v3 = icon, v4 = name.
            assertEquals("${bee.superclass}-><init>($EDITING_CONTEXT)V", code[0].refText())
            assertEquals(listOf(1, 2), code[0].registers())
            assertEquals(Opcode.NEW_INSTANCE, code[1].opcode)
            assertEquals(listOf(0, 2, 3, 4), code[2].registers(), "builder(context, icon, name)")
            val calls = code.mapNotNull { it.methodRef() }
            assertEquals(modelCalls.take(calls.size).map { it.toString() }, calls.map { it.toString() }, "our item is not made like the model")
            assertEquals(info, calls.last().returnType)
            val put = code.single { it.opcode == Opcode.IPUT_OBJECT }
            assertEquals(listOf(0, 1), put.registers())
            assertEquals("$EDITING_BEE->info:$info", put.refText())
            assertEquals(Opcode.RETURN_VOID, code.last().opcode)
        }
        bee.methods.single { it.name == "getBeeInfo" }.instructions().let { code ->
            assertEquals("$EDITING_BEE->info:$info", code[0].refText())
            assertEquals(Opcode.RETURN_OBJECT, code[1].opcode)
        }
        bee.methods.single { it.name == "create" }.instructions().let { code ->
            assertEquals(Opcode.NEW_INSTANCE, code[0].opcode)
            assertEquals(EDITING_BEE, code[0].refText())
            assertEquals("$EDITING_BEE-><init>(${EDITING_CONTEXT}II)V", code[1].refText())
            assertEquals(listOf(0, 1, 2, 3), code[1].registers())
            assertEquals(Opcode.RETURN_OBJECT, code[2].opcode)
        }

        // The toolbar's constructor hands its own list over right after the model item is registered.
        fun assertHook(name: String): Triple<Method, Int, List<Instruction>> {
            val calls = app.flatMap { it.methods }.flatMap { m -> m.instructions().indices.filter { m.instructions()[it].methodRef()?.let { r -> r.definingClass == EDITING_BEE && r.name == name } == true }.map { m to it } }
            assertEquals(1, calls.size, "calls of $name: ${calls.map { it.first.key() }}")
            return calls.single().let { (m, at) -> Triple(m, at, m.instructions()) }
        }
        assertHook("add").let { (toolbar, at, code) ->
            val self = toolbar.implementation!!.registerCount - toolbar.params().size - 1
            assertEquals("<init>", toolbar.name)
            assertEquals(EDITING_CONTEXT, toolbar.params()[0])
            val list = (code[at - 1] as ReferenceInstruction).reference as FieldReference
            val scratch = code[at - 1].reg()
            assertEquals(Opcode.IGET_OBJECT, code[at - 1].opcode)
            assertEquals(self, code[at - 1].registers()[1], "the list is not read from the toolbar")
            assertEquals(listOf(self + 1, scratch), code[at].registers(), "add(context, list)")
            assertTrue(code[at - 2].registers().contains(scratch) && code[at - 2].methodRef()?.definingClass == toolbar.definingClass, "the model item is not registered right before")
            assertTrue(code[at + 1].opcode == Opcode.NEW_INSTANCE && code[at + 1].reg() == scratch, "the scratch register is still used")
            // The same list the stock registration adds a shown item to.
            val registration = app.flatMap { it.methods }.single { m -> m.params().size == 1 && m.instructions().any { it.stringRef() == "addBee : " } }.instructions()
            val add = registration.indices.first { it > registration.indexOfFirst { i -> i.stringRef() == "addBee : " } && registration[it].refText() == "Ljava/util/List;->add(Ljava/lang/Object;)Z" }
            assertEquals(registration[add - 1].refText(), list.toString(), "not the toolbar's list")
            assertStockBesides(toolbar, stockOf(toolbar), setOf(at - 1, at), "toolbar constructor")
        }
        assertHook("accepted").let { (layout, at, code) ->
            assertEquals(Opcode.INSTANCE_OF, code[at - 1].opcode)
            assertEquals(code[at - 1].registers(), code[at].registers(), "accepted(answer, item)")
            val answer = code[at - 1].reg()
            assertEquals(Opcode.MOVE_RESULT, code[at + 1].opcode)
            assertEquals(answer, code[at + 1].reg())
            assertEquals(Opcode.IF_EQZ, code[at + 2].opcode)
            assertEquals(answer, code[at + 2].reg())
            assertTrue(code.drop(at + 3).takeWhile { it.opcode != Opcode.INSTANCE_OF }.any { it.stringRef()?.contains("is a short cut bee") == true }, "not the shortcut item's test")
            assertStockBesides(layout, stockOf(layout), setOf(at, at + 1), "toolbar layout")
        }
        assertAsks(bee.methods.single { it.name == "add" }, "samsungkeyboard.text_editing")
        assertAsks(bee.methods.single { it.name == "accepted" }, "samsungkeyboard.text_editing")
        assertAsks(java("TextEditing", "toggle"), "samsungkeyboard.text_editing")

        // Undo and Redo hand the keyboard's own action to its one gesture executor.
        val action = "Lcom/samsung/android/honeyboard/plugins/keyscafe/oreoshake/constants/OreoShakeAction;"
        val executor = app.flatMap { it.methods }.single { m -> m.instructions().any { it.stringRef() == "GestureAction execute: " } }
        val single = byType.getValue(executor.definingClass).staticFields.single { it.type == executor.definingClass }
        java("TextEditing", "gesture").let { gesture ->
            val code = gesture.instructions()
            assertEquals("gesture(Ljava/lang/String;)V", gesture.shape())
            assertEquals(5, code.size, "gesture: size")
            assertEquals(listOf("$action->valueOf(Ljava/lang/String;)$action", null, single.toString(), executor.key(), null), code.map { it.refText() })
            // v0 = the executor, v1 = the parameter: first the name, then the action.
            assertEquals(listOf(listOf(1), listOf(1), listOf(0), listOf(0, 1), emptyList()), code.map { it.registers() }, "gesture: registers")
        }
        val press = java("TextEditing", "press").instructions()
        for (name in listOf("UNDO", "REDO")) {
            val at = press.indexOfFirst { it.stringRef() == name }
            assertTrue(at >= 0 && press[at + 1].refText() == "${EDITING_CONTROLS}TextEditing;->gesture(Ljava/lang/String;)V", "$name is not handed to the keyboard")
            assertTrue(stockByType.getValue(action).staticFields.any { it.name == name }, "the keyboard has no action $name")
        }

        // Volume keys select while the row's Select is on, and Change case follows the keyboard's language.
        assertTrue(java("VolumeCursor", "down").instructions().zipWithNext().any { (a, b) -> a.refText() == "${EDITING_CONTROLS}TextEditing;->isSelecting()Z" && b.opcode == Opcode.MOVE_RESULT }, "volume keys never select")
        java("TextEditing", "language").let { language ->
            val code = language.instructions()
            val config = service.methods.single { it.name == "getBoardConfig" }.returnType
            val holder = stockByType.getValue(EDITING_SERVICE).methods.single { it.name == "getBoardConfig" }.instructions().first { it.opcode == Opcode.IGET_OBJECT }.refText()
            val getter = code[5].methodRef()!!
            assertEquals(
                listOf(EDITING_SERVICE, holder, "Lkotlin/Lazy;->getValue()Ljava/lang/Object;", null, config, getter.toString(), null, "$EDITING_LANGUAGE->getLanguageCode()Ljava/lang/String;", null, null),
                code.map { it.refText() },
            )
            assertTrue(code.all { it.registers().all { r -> r == 0 } }, "language: registers")
            assertEquals(listOf(config, EDITING_LANGUAGE), listOf(getter.definingClass, getter.returnType))
            // The property behind the getter is the third of the class, the one Kotlin calls currentLang.
            val names = stockByType.getValue(config).methods.single { it.name == "<clinit>" }.instructions().mapNotNull { it.stringRef() }.filter { "()" in it }
            val index = stockByType.getValue(config).methods.single { it.name == getter.name && it.params().isEmpty() }.instructions().filterIsInstance<NarrowLiteralInstruction>().single().narrowLiteral
            assertEquals("getCurrentLang()$EDITING_LANGUAGE", names[index], "another property of the keyboard's settings")
            val field = service.fields.single { it.name == holder!!.substringAfter("->").substringBefore(":") }
            assertTrue(AccessFlags.PUBLIC.isSet(field.accessFlags) && !AccessFlags.PRIVATE.isSet(field.accessFlags), "the settings holder is not public")
        }
        val changeCase = java("TextEditing", "changeCase").instructions().mapNotNull { it.methodRef()?.name }
        assertEquals(listOf("getSelectedText", "next", "beginBatchEdit", "finishComposingText", "commitText", "setSelection"), changeCase.filter { it in setOf("getSelectedText", "next", "beginBatchEdit", "finishComposingText", "commitText", "setSelection") })
        assertTrue(java("TextEditing", "paste").instructions().any { it.refText()?.startsWith("${EDITING_CONTROLS}PlainPaste;->forButton(") == true }, "the row's Paste does not ask the plain text switch")
        assertAsks(java("PlainPaste", "forButton"), "samsungkeyboard.paste_plain")

        // The buttons close with the keyboard, and the extension knows the running keyboard.
        for ((name, call) in listOf(
            "onWindowHidden" to "${EDITING_CONTROLS}TextEditing;->hide()V",
            "onCreate" to "${EDITING_CONTROLS}KeyboardService;->set(Landroid/inputmethodservice/InputMethodService;)V",
        )) {
            val method = service.methods.single { it.shape() == "$name()V" }
            assertEquals(call, method.instructions()[0].refText(), "$name: hook")
            assertStockBesides(method, stockOf(method), setOf(0), name)
        }

        // The icon, names and colours our code looks up by name are in the app.
        val resources = ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).readBytes() }.toString(Charsets.ISO_8859_1)
        for (name in listOf(
            "textinput_qwerty_ic_select_all", "text_editing", "accessibility_description_close",
            "accessibility_description_text_edit_panel_cursor_left", "accessibility_description_text_edit_panel_cursor_right",
            "accessibility_description_text_edit_panel_move_cursor_to_start", "accessibility_description_text_edit_panel_move_cursor_to_end",
            "control_popup_select", "control_popup_selectall", "control_popup_copy", "control_popup_paste",
            "text_edit_panel_background_color_dark", "text_edit_panel_background_color_light", "text_edit_panel_text_dark", "text_edit_panel_text_light",
        )) assertTrue("$name\u0000" in resources, "the app has no resource named $name")

        // --- Patch settings lists the switches ---
        val registry = byType.getValue("Lapp/template/extension/hevalcontrols/Registry;").methods.single { it.name == "encoded" }.instructions()[0].stringRef()!!
        for (id in listOf("samsungkeyboard.volume_cursor", "samsungkeyboard.pinned_clips_50", "samsungkeyboard.pinned_clips_100", "samsungkeyboard.text_editing")) {
            assertTrue(id in registry, "$id is not registered in Patch settings")
        }

        // The buttons' row takes the toolbar's own colour from Frosted glass, which makes the toolbar see-through.
        assertTrue(
            byType.getValue("${EDITING_CONTROLS}TextEditing;").methods.flatMap { it.instructions() }.any { it.refText()?.contains("/look/Glass;->ownColor(") == true },
            "TextEditing does not ask Glass for the toolbar's colour",
        )

        // --- The page with the buttons and their order ---
        assertEquals(listOf(TEXT_EDITING), TEXT_EDITING_PAGE.dependencies)
        assertTrue(encodeRegistry(listOf(TEXT_EDITING_PAGE)).lines().last { it.isNotEmpty() } in registry.lines(), "the page row is not registered: $registry")
        // Found by reflection (HevalControlsActivity.buildPage): the class and its factory keep their names.
        val page = byType["L" + TEXT_EDITING_PAGE.page.replace('.', '/') + ";"] ?: error("${TEXT_EDITING_PAGE.page} is missing")
        assertTrue(AccessFlags.PUBLIC.isSet(page.accessFlags), "the page class is not public")
        val factory = page.methods.single { it.name == "create" }
        assertEquals("create(Landroid/app/Activity;Ljava/lang/Runnable;Ljava/lang/Runnable;[I)Landroid/view/View;", factory.shape())
        assertTrue(AccessFlags.PUBLIC.isSet(factory.accessFlags) && AccessFlags.STATIC.isSet(factory.accessFlags), "the page's factory is not public static")
        // The row and the page read the same saved order.
        for (method in listOf(java("TextEditing", "open"), page.methods.single { it.name == "build" })) {
            assertTrue(method.instructions().any { it.refText()?.startsWith("${EDITING_CONTROLS}EditOrder;->read(") == true }, "${method.key()} does not read the saved order")
        }
    }
}

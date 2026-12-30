import app.template.patches.samsungkeyboard.features.CLIP_EXPIRY_HOURS
import app.template.patches.samsungkeyboard.features.GESTURE_ACTIONS
import app.template.patches.samsungkeyboard.features.SWIPE_GESTURES
import app.template.patches.samsungkeyboard.features.SWIPE_GESTURES_PAGE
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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val CLIPS_CONTROLS = "Lapp/template/extension/samsungkeyboard/controls/"
private const val CLIPS_STRIP = "Lcom/samsung/android/honeyboard/textboard/smartcandidate/viewmodel/SmartCandidateViewModel;"
private const val CLIPS_GESTURES = "Lcom/samsung/android/honeyboard/plugins/keyscafe/oreoshake/"
private const val CLIPS_SET_TEXT = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"

/** Paste as plain text, Hide clipboard previews, Delete unpinned clips and Own swipe gestures. */
class SamsungKeyboardClipboardSmokeTest {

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

    /** The field with the text the card of a formatted clip commits. */
    private fun commitText(card: com.android.tools.smali.dexlib2.iface.ClassDef) =
        card.methods.flatMap { it.instructions().zipWithNext() }.single { it.second.methodRef()?.name == "commitText" }.first.refText()

    @Test
    fun `Samsung Keyboard clipboard and gesture patches emit their hooks`() {
        val root = repoRoot()
        val apk = File(root, "apks/samsungkeyboard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val patches = setOf("Paste as plain text", "Hide clipboard previews", "Delete unpinned clips", "Own swipe gestures", "Clipboard filters", "Paste several clips")
        val all = loadAllPatches(newestPatchBundle(root))
        for (name in patches) assertEquals(true, all.single { it.name == name }.default, "$name is not selected in Manager")
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.samsung.android.honeyboard",
            version = "5.9.50.48",
            versionCode = 595048400,
            patchNames = patches + "Patch settings",
            allPatches = all,
        )
        val byType = classes.associateBy { it.type }
        val stockByType = patchedApkClasses(apk).associateBy { it.type }
        val app = classes.filter { it.type in stockByType }
        fun stockOf(m: Method) = stockByType.getValue(m.definingClass).methods.single { it.shape() == m.shape() }
        fun java(name: String, method: String) = byType.getValue("$CLIPS_CONTROLS$name;").methods.single { it.name == method }
        /** Every call of our [name] in the app's own code. */
        fun calls(name: String) = app.flatMap { it.methods }.flatMap { m ->
            m.instructions().withIndex().filter { it.value.refText()?.startsWith("$CLIPS_CONTROLS$name(") == true }.map { m to it.index }
        }

        // --- 1. Paste as plain text: the card's own choice between formatted and plain passes our helper ---
        val (paste, asked) = calls("PlainPaste;->mode").single()
        paste.instructions().let { code ->
            val clip = paste.params()[0]
            val mode = paste.implementation!!.registerCount - 1
            val locals = paste.implementation!!.registerCount - 3
            val scratch = code[asked - 1].reg()
            assertEquals(listOf(clip, "I"), paste.params())
            assertEquals(Opcode.IGET_OBJECT, code[asked - 1].opcode)
            assertEquals(listOf(scratch, mode - 1), code[asked - 1].registers(), "the text is not read from the clip")
            assertTrue(scratch < locals, "the text overwrites a parameter")
            assertEquals(listOf(mode, scratch), code[asked].registers(), "mode(stock, text)")
            assertEquals(Opcode.MOVE_RESULT, code[asked + 1].opcode)
            assertEquals(mode, code[asked + 1].reg())
            assertEquals(Opcode.IF_EQZ, code[asked + 2].opcode)
            assertEquals(mode, code[asked + 2].reg(), "the answer is not what the card tests")
            // Both ways write the borrowed register before they read it.
            val plain = jump(code, asked + 2)
            for (start in listOf(asked + 3, plain)) {
                val next = code.drop(start).firstOrNull { scratch in it.registers() }
                assertTrue(next == null || next.opcode.setsRegister() && next.reg() == scratch && next.registers().count { it == scratch } == 1, "v$scratch is still used after $start")
            }
            // 0 goes to the way the keyboard takes outside the main text field: it commits the clip's text.
            val main = code.indexOfFirst { it.methodRef()?.name == "isMainInputConnection" }
            assertEquals(jump(code, main + 2), plain, "0 does not lead to the plain way")
            val commit = byType.getValue(paste.definingClass).methods.flatMap { it.instructions().zipWithNext() }.single { it.second.methodRef()?.name == "commitText" }
            assertEquals(commit.first.refText(), code[asked - 1].refText(), "another text is checked than the one that is pasted")
            assertStockBesides(paste, stockOf(paste), (asked - 1..asked + 1).toSet(), "paste")
        }

        // --- 2. Hidden previews: every text and picture a clipboard card shows ---
        val base = byType.getValue(paste.definingClass).superclass!!
        val cards = app.filter { it.superclass == base }
        assertTrue(cards.size >= 4, "kinds of clipboard cards: ${cards.map { it.type }}")
        val loader = byType.getValue(base).methods.single { it.params() == listOf("Landroid/net/Uri;") && it.returnType == "V" }
        var texts = 0
        var pictures = 0
        for (method in cards.flatMap { it.methods }) {
            val code = method.instructions()
            val item = method.implementation?.let { it.registerCount - method.params().size }
            val inserted = mutableSetOf<Int>()
            code.forEachIndexed { i, insn ->
                if (insn.refText() == CLIPS_SET_TEXT) {
                    val shown = insn.registers()[1]
                    assertEquals("${CLIPS_CONTROLS}ClipPreviews;->text(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;", code[i - 2].refText(), "${method.key()} shows a text at $i")
                    assertEquals(listOf(shown, item), code[i - 2].registers(), "${method.key()}: text(shown, clip)")
                    assertEquals(Opcode.MOVE_RESULT_OBJECT, code[i - 1].opcode)
                    assertEquals(shown, code[i - 1].reg())
                    assertTrue(insn.registers()[0] != shown)
                    // The content description is made from the same register afterwards.
                    val described = code.withIndex().first { it.index > i && it.value.methodRef()?.name == "append" && it.value.registers()[1] == shown }.index
                    assertTrue(code.subList(i, described).none { it.opcode.setsRegister() && it.reg() == shown }, "${method.key()}: the description says another text")
                    assertTrue(code.drop(described).any { it.methodRef()?.name == "setContentDescription" })
                    inserted += setOf(i - 2, i - 1)
                    texts++
                }
                assertTrue(insn.refText()?.endsWith("->${loader.shape()}") != true, "${method.key()} still loads a picture itself")
                if (insn.refText()?.startsWith("${CLIPS_CONTROLS}ClipPreviews;->image(") == true) pictures++
            }
            if (code.none { it.refText()?.startsWith("${CLIPS_CONTROLS}ClipPreviews;") == true }) continue
            // The picture calls replace the card's own one for one: the card and the picture stay the first two.
            val stock = stockOf(method)
            val rest = code.filterIndexed { i, _ -> i !in inserted }
            assertEquals(stock.instructions().size, rest.size, "${method.key()}: size")
            stock.instructions().zip(rest).forEach { (was, now) ->
                if (now.refText()?.startsWith("${CLIPS_CONTROLS}ClipPreviews;->image(") == true) {
                    assertTrue(was.refText()!!.endsWith("->${loader.shape()}"), "${method.key()}: replaced ${was.refText()}")
                    assertEquals(was.registers() + item, now.registers(), "${method.key()}: image(card, picture, clip)")
                } else {
                    assertEquals(was.signature(), now.signature(), "${method.key()}: stock code changed")
                }
            }
            assertTrue(code.none { it.opcode.setsRegister() && it.reg() == item }, "${method.key()} overwrites the clip")
            assertEquals(stock.implementation!!.registerCount, method.implementation!!.registerCount)
        }
        assertEquals(3, texts, "texts shown on cards")
        assertEquals(3, pictures, "pictures shown on cards")

        // The bridges to the keyboard's classes.
        val clip = paste.params()[0]
        java("ClipPreviews", "copied").instructions().let { code ->
            val init = stockByType.getValue(clip).methods.single { it.name == "<init>" }.instructions()
            val time = init[init.indexOfFirst { it.methodRef()?.name == "getTimestamp" } + 1].reg()
            assertEquals(listOf(clip, init.first { it.opcode == Opcode.IPUT_WIDE && it.reg() == time }.refText(), null), code.map { it.refText() })
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.IGET_WIDE, Opcode.RETURN_WIDE), code.map { it.opcode })
            assertEquals(listOf(listOf(2), listOf(0, 2), listOf(0)), code.map { it.registers() })
        }
        java("ClipPreviews", "load").instructions().let { code ->
            assertEquals(listOf(base, loader.key(), null), code.map { it.refText() })
            assertEquals(listOf(0, 1), code[1].registers())
        }
        for ((bridge, view) in listOf("textOf" to "getTextView()Landroid/widget/TextView;", "pictureOf" to "getImageView()Landroid/widget/ImageView;")) {
            assertEquals(listOf(base, "$base->$view", null, null), java("ClipPreviews", bridge).instructions().map { it.refText() }, bridge)
        }
        // A hidden picture never reaches the loader: the only call sits in the branch for a switch that is off.
        assertEquals(1, java("ClipPreviews", "image").instructions().count { it.methodRef()?.name == "load" })

        // The suggestion strip: the copied text (which is also its content description) and the copied picture.
        val strip = byType.getValue(CLIPS_STRIP)
        val kinds = stockByType.getValue(CLIPS_STRIP).methods.single { it.name == "getContentDescription" }.instructions().filter { it.opcode == Opcode.INSTANCE_OF }.map { it.refText() }
        java("ClipPreviews", "isCopiedText").instructions().let { code ->
            assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.INSTANCE_OF, Opcode.OR_INT_2ADDR, Opcode.RETURN), code.map { it.opcode })
            assertEquals(kinds.take(2), code.take(2).map { it.refText() })
            assertEquals(listOf(listOf(0, 1), listOf(1, 1), listOf(0, 1), listOf(0)), code.map { it.registers() })
            for (kind in kinds.take(2)) assertTrue(stockByType.getValue(kind!!).fields.any { it.type == "Ljava/lang/String;" })
        }
        strip.methods.single { it.shape() == "getTextCandidate()Ljava/lang/String;" }.let { method ->
            val code = method.instructions()
            val self = method.implementation!!.registerCount - 1
            assertTrue(self >= 1, "v0 is the view model")
            assertEquals(Opcode.IGET_OBJECT, code[0].opcode)
            assertEquals(listOf(0, self), code[0].registers())
            assertEquals("${CLIPS_CONTROLS}ClipPreviews;->strip(Ljava/lang/Object;)Ljava/lang/String;", code[1].refText())
            assertEquals(listOf(0), code[1].registers())
            assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.RETURN_OBJECT), (2..4).map { code[it].opcode })
            assertEquals(listOf(0, 0, 0), (2..4).map { code[it].reg() })
            assertEquals(5, jump(code, 3), "no label of ours does not reach the stock code")
            assertStockBesides(method, stockOf(method), (0..4).toSet(), "strip text")
        }
        strip.methods.single { it.shape() == "getImageCandidateUri()Landroid/net/Uri;" }.let { method ->
            val code = method.instructions()
            val at = code.indexOfFirst { it.refText() == "${CLIPS_CONTROLS}ClipPreviews;->stripImage(Landroid/net/Uri;)Landroid/net/Uri;" }
            assertEquals(Opcode.RETURN_OBJECT, code[at + 2].opcode)
            assertEquals(List(3) { listOf(code[at + 2].reg()) }, code.subList(at, at + 3).map { it.registers() })
            assertStockBesides(method, stockOf(method), setOf(at, at + 1), "strip picture")
        }

        // --- 3. Old clips: the keyboard's window only starts the check, which uses the keyboard's own provider ---
        val shown = byType.getValue("Lcom/samsung/android/honeyboard/service/HoneyBoardService;").methods.single { it.shape() == "onWindowShown()V" }
        // Behind the keyboard's own return for a running restore, and reached by the jump over it.
        val behind = stockOf(shown).instructions().indexOfFirst { it.opcode == Opcode.RETURN_VOID } + 1
        assertTrue(behind > 1, "onWindowShown has no early return")
        assertEquals(behind, jump(shown.instructions(), behind - 2), "the check is jumped over")
        assertEquals("${CLIPS_CONTROLS}ClipExpiry;->opened(Landroid/content/Context;)V", shown.instructions()[behind].refText())
        assertEquals(listOf(shown.implementation!!.registerCount - 1), shown.instructions()[behind].registers())
        assertStockBesides(shown, stockOf(shown), setOf(behind), "onWindowShown")
        assertTrue(java("ClipExpiry", "opened").instructions().none { it.methodRef()?.definingClass == "Landroid/content/ContentResolver;" }, "the check runs on the main thread")
        assertTrue(java("ClipExpiry", "opened").instructions().any { it.methodRef()?.let { r -> r.definingClass == "Ljava/lang/Thread;" && r.name == "start" } == true })
        val expired = java("ClipExpiry", "expired").instructions()
        val table = stockByType.values.flatMap { it.methods }.flatMap { it.instructions() }.mapNotNull { it.stringRef() }.first { it.startsWith("CREATE TABLE IF NOT EXISTS `clip_table`") }
        for (column in listOf("id", "time_stamp", "locked")) {
            assertTrue(expired.any { it.stringRef() == column }, "$column is not read")
            assertTrue("`$column` INTEGER NOT NULL" in table, "the clip table has no $column")
        }
        val provider = app.single { it.type.endsWith("/RichcontentProvider;") }
        assertTrue(provider.methods.single { it.name == "delete" }.instructions().any { it.stringRef() == "clip_id" }, "the provider no longer deletes by clip_id")
        assertTrue(java("ClipExpiry", "clean").instructions().any { it.stringRef() == "clip_id" })

        // --- 4. Swipe gestures: the list the keyboard makes passes our helper, and ours is made again when read ---
        val (make, listed) = calls("SwipeGestures;->list").single()
        make.instructions().let { code ->
            assertTrue(code.any { it.stringRef() == "createGestureDetectInfoList by custom gesture" })
            val self = make.implementation!!.registerCount - 2
            assertTrue(self >= 1, "v0 is a parameter")
            assertEquals(2, listed)
            assertEquals(listOf(self), code[0].registers())
            // The same question the keyboard asks before it adds its own two gestures.
            val stock = stockOf(make).instructions()
            val own = stock.indexOfFirst { it.stringRef() == "createGestureDetectInfoList by default gesture" }
            assertEquals(stock.take(own).last { it.methodRef()?.returnType == "Z" }.refText(), code[0].refText())
            assertEquals(listOf(listOf(0), listOf(self + 1, 0), listOf(self + 1)), (1..3).map { code[it].registers() }, "list(given, own allowed)")
            assertEquals(Opcode.MOVE_RESULT_OBJECT, code[3].opcode)
            assertStockBesides(make, stockOf(make), (0..3).toSet(), "gesture list")
        }
        val (read, kept) = calls("SwipeGestures;->keep").single()
        read.instructions().let { code ->
            assertEquals(make.definingClass, read.definingClass)
            assertEquals(Opcode.SGET_BOOLEAN, code[kept - 1].opcode)
            assertEquals(make.instructions().single { it.opcode == Opcode.SPUT_BOOLEAN }.refText(), code[kept - 1].refText(), "not the flag of a given list")
            assertEquals(List(3) { listOf(code[kept - 1].reg()) }, (kept - 1..kept + 1).map { code[it].registers() })
            assertEquals(Opcode.IF_NEZ, code.drop(kept + 2).first { code[kept].registers()[0] in it.registers() }.opcode)
            assertStockBesides(read, stockOf(read), setOf(kept, kept + 1), "gestures handed out")
        }
        java("SwipeGestures", "info").instructions().let { code ->
            val (type, direction, action) = listOf("Type", "Direction", "Action").map { "${CLIPS_GESTURES}constants/OreoShake$it;" }
            val info = "${CLIPS_GESTURES}OreoShakeInfo;"
            assertEquals(
                listOf("$type->valueOf(Ljava/lang/String;)$type", null, "$direction->valueOf(Ljava/lang/String;)$direction", null,
                    "$action->valueOf(Ljava/lang/String;)$action", null, info, "$info-><init>($type$direction$action)V", null),
                code.map { it.refText() },
            )
            assertEquals(listOf(listOf(1), listOf(1), listOf(2), listOf(2), listOf(3), listOf(3), listOf(0), listOf(0, 1, 2, 3), listOf(0)), code.map { it.registers() })
            // The page's actions, one for one, and each is one the keyboard's executor knows.
            val offered = byType.getValue("${CLIPS_CONTROLS}SwipeGestures;").methods.single { it.name == "<clinit>" }.instructions().mapNotNull { it.stringRef() }
            val known = stockByType.getValue(action).staticFields.map { it.name }.toSet()
            assertEquals(GESTURE_ACTIONS.toSet(), offered.filter { it in known }.toSet(), "the patch checks other actions than the page offers")
            assertTrue(known.containsAll(GESTURE_ACTIONS))
        }

        // --- 5. Filters: the keyboard's one question passes our helper, and only the panel follows it ---
        val (flag, flagged) = calls("ClipFilters;->on").single()
        assertEquals(listOf(Opcode.SGET_BOOLEAN, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN), flag.instructions().map { it.opcode })
        assertEquals(List(4) { listOf(flag.instructions()[0].reg()) }, flag.instructions().map { it.registers() })
        assertStockBesides(flag, stockOf(flag), setOf(flagged, flagged + 1), "filters: the question")
        val own = flag.instructions()[0].refText()
        fun asks(c: Collection<com.android.tools.smali.dexlib2.iface.ClassDef>) = c.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == flag.definingClass && r.name == flag.name && r.params().isEmpty() } == true } }
        assertEquals(asks(stockByType.values).map { it.key() }.toSet(), asks(app).map { it.key() }.toSet())
        // Every place that asks is the clipboard's; a new one has to be read before the next version ships.
        assertEquals(11, asks(app).size, "places that ask for the filters: ${asks(app).map { it.key() }}")

        val (sort, sorted) = calls("ClipFilters;->sort").single()
        sort.instructions().let { code ->
            val self = sort.implementation!!.registerCount - 2
            assertEquals(clip, sort.definingClass)
            assertEquals(1, sorted)
            assertTrue(self >= 1, "v0 is the clip")
            assertEquals(listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_LTZ, Opcode.IPUT, Opcode.RETURN_VOID), code.take(6).map { it.opcode })
            assertEquals(listOf(listOf(0, self), listOf(0), listOf(0), listOf(0), listOf(0, self), emptyList()), code.take(6).map { it.registers() })
            assertEquals(commitText(byType.getValue(paste.definingClass)), code[0].refText(), "another text is sorted than the one that is pasted")
            assertEquals(setOf(code[4].refText()), stockOf(sort).instructions().filter { it.opcode == Opcode.IPUT }.map { it.refText() }.toSet(), "not the clip's kinds")
            assertEquals(6, jump(code, 3), "-1 does not reach the stock code")
            assertStockBesides(sort, stockOf(sort), (0..5).toSet(), "filters: kinds")
            // Our bits are the ones the keyboard gives the same kinds.
            val stock = stockOf(sort).instructions()
            for ((kind, bit) in mapOf("map_address" to 2, "phone_number" to 4, "url" to 8, "email_address" to 16)) {
                val or = stock.drop(stock.indexOfFirst { it.stringRef() == kind }).first { it.opcode == Opcode.OR_INT_LIT8 }
                assertEquals(bit, (or as NarrowLiteralInstruction).narrowLiteral, kind)
            }
        }
        // Samsung's sorter and the size of the history still go by the keyboard's own answer.
        fun assertOwnAnswer(method: Method, more: Set<Int>, label: String) {
            val code = method.instructions()
            val asked = code.indices.single { code[it].methodRef()?.let { r -> r.definingClass == flag.definingClass && r.name == flag.name } == true }
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.SGET_BOOLEAN, Opcode.IF_EQZ), (asked + 1..asked + 3).map { code[it].opcode }, label)
            assertEquals(own, code[asked + 2].refText(), "$label: not Samsung's own answer")
            assertEquals(1, (asked + 1..asked + 3).map { code[it].reg() }.toSet().size, "$label: registers")
            assertStockBesides(method, stockOf(method), more + (asked + 2), label)
        }
        val writer = asks(app).single { it.params().singleOrNull()?.endsWith("/data/entity/Clip;") == true && it.name != "<init>" }
        assertTrue(writer.instructions().any { it.methodRef()?.name == "setExtraStr3" })
        assertOwnAnswer(writer, emptySet(), "filters: Samsung's sorter")
        val chips = calls("ClipFilters;->chips")
        assertEquals(2, chips.size)
        val holder = chips.map { it.first }.distinctBy { it.key() }.single()
        holder.instructions().let { code ->
            assertEquals("<clinit>", holder.name)
            for ((_, at) in chips) {
                assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.SPUT_OBJECT), (at - 1..at + 2).map { code[it].opcode })
                assertEquals(1, (at - 1..at + 2).map { code[it].registers() }.toSet().size, "chips: registers")
                val array = code.take(at).last { it.methodRef()?.name == "listOf" }.let { code[code.indexOf(it) - 2] }
                assertEquals(6, array.registers().size, "the keyboard has another number of chips")
            }
            val numbers = code.take(chips.minOf { it.second }).filter { it.methodRef()?.name == "valueOf" }.size
            assertEquals(6, numbers)
            val bits = code.subList(code.indexOfFirst { it.methodRef()?.name == "valueOf" } - 1, chips.minOf { it.second }).filterIsInstance<NarrowLiteralInstruction>().map { it.narrowLiteral }
            assertEquals(listOf(0, 2, 4, 8, 16, 32), bits, "the chips are in another order")
            assertOwnAnswer(holder, chips.flatMap { listOf(it.second, it.second + 1) }.toSet(), "filters: chips and history size")
        }
        // The panel still counts pinned clips apart from the size of the history.
        assertEquals(1, calls("PinnedClips;->room").size)

        // --- 6. Paste several clips: the bar over the clipboard tells our button about every change ---
        val updates = calls("ClipPaste;->update")
        assertEquals(2, updates.size, "hooks: ${updates.map { it.first.key() }}")
        val bar = updates.map { it.first.definingClass }.toSet().single()
        for ((method, at) in updates) {
            assertEquals(0, at)
            assertEquals("V", method.returnType)
            assertEquals(listOf(method.implementation!!.registerCount - 1), method.instructions()[0].registers(), "update(bar)")
            assertStockBesides(method, stockOf(method), setOf(0), "bar over the clipboard")
        }
        val (count, show) = updates.map { it.first }.partition { m -> m.instructions().any { it.stringRef() == "%d" } }.let { it.first.single() to it.second.single() }
        assertTrue(show.instructions().any { it.stringRef() == "this selection is not exist: " })
        assertTrue(show.instructions().any { it.refText() == count.key() }, "opening the selection does not count")
        val model = "Lcom/samsung/android/honeyboard/icecone/clipboard/viewmodel/ClipboardViewModel;"
        val modelField = byType.getValue(bar).fields.single { it.type == model }.toString()
        for ((bridge, method) in listOf("mode" to "getSelectionMode()I", "checked" to "getCheckedItems()Ljava/util/List;", "clips" to "getClipItems()Ljava/util/List;")) {
            assertEquals(listOf(bar, modelField, "$model->$method", null, null), java("ClipPaste", bridge).instructions().map { it.refText() }, bridge)
        }
        assertEquals(listOf(bar, count.instructions()[1].refText(), null), java("ClipPaste", "counter").instructions().map { it.refText() })
        assertTrue(count.instructions()[1].refText()!!.endsWith(":Landroid/widget/TextView;"))
        assertEquals(listOf(clip, commitText(byType.getValue(paste.definingClass)), null), java("ClipPaste", "text").instructions().map { it.refText() })
        // The end of the selection: the same steps as the keyboard's own unpin and pin buttons.
        val endings = byType.getValue(bar).methods.filter { m -> m.instructions().any { it.refText() == "$model->updateSelectionMode(I)V" } && m.instructions().any { it.opcode == Opcode.IPUT_BOOLEAN } }
        assertTrue(endings.isNotEmpty())
        java("ClipPaste", "leave").instructions().let { code ->
            assertEquals(listOf(bar, modelField, null, "$model->updateSelectionMode(I)V"), code.take(4).map { it.refText() })
            assertEquals(0, (code[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(listOf(0, 1), code[3].registers())
            for (ending in endings) assertEquals(ending.instructions().takeLast(4).map { it.refText() }, code.takeLast(4).map { it.refText() }, ending.key())
            assertEquals(List(3) { 2 }, code.takeLast(4).take(3).map { it.registers().last() })
        }
        java("ClipPaste", "untick").instructions().let { code ->
            assertEquals(listOf(clip, null, endings.flatMap { it.instructions() }.filter { it.opcode == Opcode.IPUT_BOOLEAN }.map { it.refText() }.distinct().single(), null), code.map { it.refText() })
            assertEquals(0, (code[1] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(listOf(0, 1), code[2].registers())
        }
        java("ClipPaste", "commit").instructions().let { code ->
            assertEquals(listOf("playTouchFeedback", "commitText"), code.mapNotNull { it.methodRef()?.name })
            assertEquals(listOf(0, 1), code[3].registers())
        }

        // --- Each switch is read and registered, and all are off at first ---
        val registry = byType.getValue("Lapp/template/extension/hevalcontrols/Registry;").methods.single { it.name == "encoded" }.instructions()[0].stringRef()!!
        fun row(id: String) = registry.lines().single { it.startsWith("$id\t") }.split("\t")
        for ((id, type) in listOf(
            "samsungkeyboard.paste_plain" to "PlainPaste", "samsungkeyboard.hide_clip_previews" to "ClipPreviews", SWIPE_GESTURES to "SwipeGestures",
            "samsungkeyboard.clip_filters" to "ClipFilters", "samsungkeyboard.paste_several" to "ClipPaste",
        )) {
            assertEquals("0", row(id)[4], "$id is on at first")
            val code = byType.getValue("$CLIPS_CONTROLS$type;").methods.flatMap { it.instructions() }
            assertTrue(code.any { it.stringRef() == id }, "$type does not read $id")
        }
        val prefixes = byType.getValue("${CLIPS_CONTROLS}ClipExpiry;").methods.single { it.name == "<clinit>" }.instructions()
        assertTrue(prefixes.any { it.stringRef() == "samsungkeyboard.clip_expiry_" })
        for (hours in CLIP_EXPIRY_HOURS.keys) {
            assertEquals("0", row("samsungkeyboard.clip_expiry_$hours")[4], "clips are deleted after $hours hours at first")
        }
        assertEquals("1", row(SWIPE_GESTURES)[5], "the gestures need a restart")
        assertEquals("1", row("samsungkeyboard.clip_filters")[5], "the filters need a restart")

        // The page row, found by reflection.
        assertEquals(listOf(SWIPE_GESTURES), SWIPE_GESTURES_PAGE.dependencies)
        assertTrue(encodeRegistry(listOf(SWIPE_GESTURES_PAGE)).lines().last { it.isNotEmpty() } in registry.lines(), "the page row is not registered")
        val page = byType.getValue("L" + SWIPE_GESTURES_PAGE.page.replace('.', '/') + ";")
        val factory = page.methods.single { it.name == "create" }
        assertEquals("create(Landroid/app/Activity;Ljava/lang/Runnable;Ljava/lang/Runnable;[I)Landroid/view/View;", factory.shape())
        assertTrue(AccessFlags.PUBLIC.isSet(page.accessFlags) && AccessFlags.PUBLIC.isSet(factory.accessFlags) && AccessFlags.STATIC.isSet(factory.accessFlags))
    }
}

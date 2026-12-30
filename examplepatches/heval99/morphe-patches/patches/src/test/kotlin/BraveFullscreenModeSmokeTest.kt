import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile

private const val FULLSCREEN = "Lapp/template/extension/brave/FullscreenMode;"
private const val CONTROLS = "Lapp/template/extension/brave/BrowserControls;"
private const val MONKEY = "Lapp/template/extension/bravemonkey/BraveMonkey;"
private const val HOLDER = "Lorg/chromium/chrome/browser/compositor/CompositorViewHolder;"
private const val TAB = "Lorg/chromium/chrome/browser/tab/Tab;"

/**
 * "Fullscreen mode" applied together with "Keep toolbar visible" and "Userscripts": the three share the
 * constraints hook, the app-start hook and the page menu, so this also proves they compose.
 */
class BraveFullscreenModeSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.refString() = ReferenceUtil.getReferenceString((this as ReferenceInstruction).reference)
    private fun Instruction.hasString(value: String) =
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    private fun Instruction.newsType(type: String) =
        opcode == Opcode.NEW_INSTANCE && ((this as ReferenceInstruction).reference as TypeReference).type == type
    private fun Method.key() = "$definingClass->$name(${params().joinToString("")})$returnType"

    /** Opcode, registers, literal and reference (no branch offsets): equal lists mean the same code. */
    private fun Instruction.sig(): String {
        val insn = this
        return buildString {
            append(insn.opcode)
            if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
            if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
            if (insn is ThreeRegisterInstruction) append(" c=").append(insn.registerC)
            if (insn is FiveRegisterInstruction) append(" r=").append(regsOf(insn))
            if (insn is RegisterRangeInstruction) append(" r=").append(regsOf(insn))
            if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
            if (insn is WideLiteralInstruction) append(" w=").append(insn.wideLiteral)
            if (insn is ReferenceInstruction) append(" ref=").append(ReferenceUtil.getReferenceString(insn.reference))
        }
    }

    private fun regsOf(insn: Instruction): List<Int> = when (insn) {
        is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
        is FiveRegisterInstruction ->
            listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)
        is TwoRegisterInstruction -> listOf(insn.registerA, insn.registerB)
        is OneRegisterInstruction -> listOf(insn.registerA)
        else -> emptyList()
    }

    private fun stockOf(method: Method): Method = StockMethods.find(method) ?: error("stock ${method.key()} not found")

    @Test
    fun `Fullscreen mode hooks the constraints, the controls refresh, the touches, the app start and the menu`() {
        val root = repoRoot()
        // MORPHE_BRAVE_APK: run against another 1.101.66 build too (the Play/Mono build is a separate R8 run).
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        var patchedApk: File? = null
        val classes: List<ClassDef> = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.68",
            patchNames = setOf("Fullscreen mode", "Keep toolbar visible", "Userscripts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patchedApk = File(workDir, "kept.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
        )
        val byType = classes.associateBy { it.type }
        val host = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }

        // 1. Constraints getter (found the way the patch finds it): exactly one mapping per stock return, on the
        //    returned register, although two patches depend on the hook.
        val helper = host.single { c ->
            c.methods.any { m ->
                val insns = m.instructions()
                m.returnType == "V" && m.params() == listOf("I", "Z") &&
                    insns.any { it.newsType("Lorg/chromium/cc/input/OffsetTag;") } &&
                    insns.any { it.newsType("Lorg/chromium/cc/input/BrowserControlsOffsetTagModifications;") } &&
                    insns.any { it.methodRef()?.let { r -> r.definingClass == "LJ/N;" && r.name == "VIIOOZ" } == true }
            }
        }
        val getter = helper.methods.single { it.returnType == "I" && it.parameterTypes.isEmpty() }
        val stockGetter = stockOf(getter)
        assertEquals(stockGetter.implementation!!.registerCount, getter.implementation!!.registerCount, "getter frame unchanged")
        val stockReturns = stockGetter.instructions().filter { it.opcode == Opcode.RETURN }
        val getterInsns = getter.instructions()
        assertEquals(stockGetter.instructions().size + 2 * stockReturns.size, getterInsns.size, "one mapping per return")
        assertEquals(stockGetter.instructions().map { it.sig() },
            getterInsns.filterIndexed { i, insn ->
                !(insn.methodRef()?.definingClass == CONTROLS) && !(i > 0 && getterInsns[i - 1].methodRef()?.definingClass == CONTROLS)
            }.map { it.sig() },
            "the getter is stock apart from the mapping")
        getterInsns.indices.filter { getterInsns[it].opcode == Opcode.RETURN }.forEach { r ->
            val value = (getterInsns[r] as OneRegisterInstruction).registerA
            val call = getterInsns[r - 2]
            assertEquals("$CONTROLS->mapConstraints(I)I", call.refString(), "return at $r is mapped")
            assertEquals(listOf(value), regsOf(call), "the mapping reads the returned register")
            assertEquals(Opcode.MOVE_RESULT, getterInsns[r - 1].opcode)
            assertEquals(value, (getterInsns[r - 1] as OneRegisterInstruction).registerA, "the mapping writes only v$value")
        }

        // 2. App start: the three switches/installs come first, each an invoke-static that writes no register, with
        //    the Application (p0) where one is passed; the rest of onCreate is stock.
        val onCreate = byType.getValue("Lorg/chromium/chrome/browser/base/SplitChromeApplication;").method("onCreate", emptyList())
        val p0 = onCreate.implementation!!.registerCount - 1
        val starts = onCreate.instructions().take(3)
        assertTrue(starts.all { it.opcode == Opcode.INVOKE_STATIC }, "onCreate starts with three static calls")
        assertEquals(
            setOf("$FULLSCREEN->install(Landroid/app/Application;)V", "$CONTROLS->enableKeepToolbarVisible()V",
                "$MONKEY->install(Landroid/app/Application;)V"),
            starts.map { it.refString() }.toSet(),
        )
        starts.forEach { assertEquals(if (it.methodRef()!!.parameterTypes.isEmpty()) emptyList() else listOf(p0), regsOf(it)) }
        assertEquals(stockOf(onCreate).instructions().map { it.sig() }, onCreate.instructions().drop(3).map { it.sig() },
            "the rest of onCreate is stock")

        // 3. The refresh stub: the holder's BrowserControlsManager (the field whose class has the restore shape),
        //    its Tab (read by that restore method) and the helper's static update(I, Tab, Z) - all in the stub's
        //    three parameter registers (p0 holder, p1 current, p2 animate = v0, v1, v2).
        val holder = byType.getValue(HOLDER)
        val get = helper.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == helper.type && it.params() == listOf(TAB)
        }
        val update = helper.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.params() == listOf("I", TAB, "Z")
        }
        val managerFields = holder.fields.filter { field ->
            byType[field.type]?.methods?.any { m ->
                m.returnType == "V" && m.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.instructions().any { it.methodRef()?.let { r -> r.definingClass == helper.type && r.name == get.name && r.returnType == helper.type } == true } &&
                    m.instructions().any { it.methodRef()?.let { r -> r.definingClass == helper.type && r.returnType == "V" && r.parameterTypes.isEmpty() } == true }
            } == true
        }
        assertEquals(1, managerFields.size, "one BrowserControlsManager field on the holder")
        val manager = managerFields.single()
        val fullscreen = byType.getValue(FULLSCREEN)
        val stub = fullscreen.method("updateControls", listOf("Ljava/lang/Object;", "I", "Z"))
        assertEquals(3, stub.implementation!!.registerCount, "the stub has only its parameter registers")
        val stubInsns = stub.instructions()
        assertEquals(
            listOf(Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
                Opcode.INVOKE_STATIC, Opcode.RETURN_VOID),
            stubInsns.take(8).map { it.opcode },
        )
        assertEquals(HOLDER, ((stubInsns[1] as ReferenceInstruction).reference as TypeReference).type)
        assertEquals(listOf(0, 0), regsOf(stubInsns[2]))
        assertEquals("$HOLDER->${manager.name}:${manager.type}", stubInsns[2].refString(), "the manager field")
        val tabField = stubInsns[4].fieldRef()!!
        assertEquals(manager.type, tabField.definingClass)
        assertEquals(TAB, tabField.type)
        assertEquals(listOf(0, 0), regsOf(stubInsns[4]))
        assertEquals("${helper.type}->${update.name}(I${TAB}Z)V", stubInsns[6].refString(), "the static update")
        assertEquals(listOf(1, 0, 2), regsOf(stubInsns[6]), "update(current, tab, animate)")
        // The restore method reads exactly that Tab field.
        assertTrue(byType.getValue(manager.type).methods.any { m ->
            m.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.let { f -> f.name == tabField.name && f.type == TAB } == true }
        })
        // The extension calls the stub (not inlined away by the extension build).
        assertTrue(fullscreen.methods.any { m -> m.name != "updateControls" && m.instructions().any { it.methodRef()?.name == "updateControls" } },
            "nothing calls FullscreenMode.updateControls")

        // 4. Touch hook: first in dispatchTouchEvent, an invoke-static/range over p0 .. p1 that writes nothing.
        val touch = holder.method("dispatchTouchEvent", listOf("Landroid/view/MotionEvent;"))
        val stockTouch = stockOf(touch)
        assertEquals(stockTouch.implementation!!.registerCount, touch.implementation!!.registerCount, "touch frame unchanged")
        val touchRegs = touch.implementation!!.registerCount
        val hook = touch.instructions().first()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
        assertEquals("$FULLSCREEN->onTouch(Ljava/lang/Object;Landroid/view/MotionEvent;)V", hook.refString())
        assertEquals(listOf(touchRegs - 2, touchRegs - 1), regsOf(hook), "onTouch(this, event)")
        assertEquals(stockTouch.instructions().map { it.sig() }, touch.instructions().drop(1).map { it.sig() }, "the rest is stock")

        // 4a. Android 15 and later: both ways to hand the touches to the graphics process ask first, and refuse with an
        //     answer the stock method gives itself; the rest is stock.
        val transfer = byType.getValue("Lorg/chromium/content_public/browser/InputTransferHandler;")
        for ((name, refused) in mapOf("maybeTransferInputToViz" to 6, "transferInputToViz" to 8)) {
            val method = transfer.method(name, listOf("I"))
            val stock = stockOf(method)
            assertTrue(stock.instructions().any { it is NarrowLiteralInstruction && it.narrowLiteral == refused }, "$name never answers $refused itself")
            assertEquals(stock.implementation!!.registerCount, method.implementation!!.registerCount, "$name: frame unchanged")
            val insns = method.instructions()
            assertEquals("$FULLSCREEN->keepsTouches()Z", insns[0].refString())
            assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_16, Opcode.RETURN), insns.take(5).map { it.opcode })
            assertEquals(listOf(0, 0, 0, 0), insns.subList(1, 5).map { (it as OneRegisterInstruction).registerA })
            assertEquals(refused, (insns[3] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(5, branchTargetOf(insns, 2), "$name: with the mode off the stock code runs")
            assertEquals(stock.instructions().map { it.sig() }, insns.drop(5).map { it.sig() }, "$name: the rest is stock")
        }

        // 4b. A focused text box (#316): the one read of the (editable, password) method's first value goes through
        //     pinsForTextBox in the same register; the other reasons to pin the toolbars are stock.
        val reasons = host.flatMap { it.methods }.single { m -> m.instructions().any { it.hasString("Android.BrowserControls.LockedByTabState") } }
        val keeper = byType.getValue(reasons.definingClass).methods.single { it.returnType == "V" && it.params() == listOf("Z", "Z") }
        val editable = keeper.instructions().single { it.opcode == Opcode.IPUT_BOOLEAN }
        assertEquals(keeper.implementation!!.registerCount - 2, (editable as OneRegisterInstruction).registerA, "the first parameter is kept")
        val reasonInsns = reasons.instructions()
        val asked = reasonInsns.indexOfFirst { it.methodRef()?.name == "pinsForTextBox" }
        assertTrue(asked > 0, "nothing calls pinsForTextBox")
        assertEquals("$CONTROLS->pinsForTextBox(Z)Z", reasonInsns[asked].refString())
        assertEquals(Opcode.IGET_BOOLEAN, reasonInsns[asked - 1].opcode)
        assertEquals(editable.refString(), reasonInsns[asked - 1].refString(), "the text box state is what is asked about")
        val focused = (reasonInsns[asked - 1] as OneRegisterInstruction).registerA
        assertEquals(listOf(focused), regsOf(reasonInsns[asked]))
        assertEquals(Opcode.MOVE_RESULT to focused, reasonInsns[asked + 1].opcode to (reasonInsns[asked + 1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ to focused, reasonInsns[asked + 2].opcode to (reasonInsns[asked + 2] as OneRegisterInstruction).registerA)
        assertEquals(stockOf(reasons).instructions().map { it.sig() },
            reasonInsns.filterIndexed { i, _ -> i != asked && i != asked + 1 }.map { it.sig() }, "the other reasons are stock")

        // 5. Menu click: two stacked id checks at the head, each returning true; the rest is stock.
        val action = host.flatMap { it.methods }.single { m ->
            m.returnType == "Z" && m.params().let { it.size == 4 && it[0] == "I" && it[1] == "Z" && it[2] == "Landroid/os/Bundle;" } &&
                m.instructions().any { it.hasString("org.chromium.chrome.browser.vpn.timer.TimerDialogFragment") }
        }
        val actionInsns = action.instructions()
        val blocks = actionInsns.take(12).chunked(6)
        val handlers = blocks.associate { block ->
            assertEquals(listOf(Opcode.CONST, Opcode.IF_NE, Opcode.INVOKE_STATIC, Opcode.CONST_4, Opcode.RETURN, Opcode.NOP),
                block.map { it.opcode })
            assertEquals(0, (block[0] as OneRegisterInstruction).registerA, "the id goes into the free v0")
            assertEquals(1, (block[3] as NarrowLiteralInstruction).narrowLiteral, "the click returns true")
            (block[0] as NarrowLiteralInstruction).narrowLiteral to block[2].refString()
        }
        assertEquals(
            mapOf(0x0b3a1002 to "$FULLSCREEN->toggle(Landroid/app/Activity;)V", 0x0b3a1001 to "$MONKEY->openManager(Landroid/app/Activity;)V"),
            handlers,
        )
        assertEquals(stockOf(action).instructions().map { it.sig() }, actionInsns.drop(12).map { it.sig() }, "the rest is stock")

        // 6. Menu rows: two clones of the stock Exit row before it, one per id, each with its own title lookup;
        //    the Exit row itself unchanged.
        val builder = host.flatMap { it.methods }.single { m ->
            m.returnType.startsWith("L") && m.parameterTypes.isEmpty() &&
                m.instructions().any { it.hasString("add_to_playlist_button") } &&
                m.instructions().any { it.hasString("customizable_brave_menu_item_id_") }
        }
        val insns = builder.instructions()
        val stockInsns = stockOf(builder).instructions()
        val factory = stockInsns.last { it.opcode == Opcode.INVOKE_STATIC_RANGE }.methodRef()!!
        fun List<Instruction>.factoryCalls() = filter {
            it.opcode == Opcode.INVOKE_STATIC_RANGE && it.methodRef()?.let { r -> r.definingClass == factory.definingClass && r.name == factory.name } == true
        }
        assertEquals(stockInsns.factoryCalls().size + 2, insns.factoryCalls().size, "two extra rows")
        fun block(list: List<Instruction>, call: Instruction): List<Instruction> {
            val at = list.indexOf(call)
            val start = (0 until at).last { list[it].opcode == Opcode.NEW_INSTANCE }
            val end = (at until list.size).first { list[it].opcode == Opcode.INVOKE_VIRTUAL }
            return list.subList(start, end + 1)
        }
        val constOps = setOf(Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16)
        fun shape(insn: Instruction) =
            "${if (insn.opcode in constOps) "CONST*" else insn.opcode} ${regsOf(insn)} ${(insn as? ReferenceInstruction)?.reference}"
        val stockExit = block(stockInsns, stockInsns.factoryCalls().last())
        val calls = insns.factoryCalls()
        assertEquals(stockExit.map { it.sig() }, block(insns, calls.last()).map { it.sig() }, "the Exit row itself changed")
        val base = (calls.last() as RegisterRangeInstruction).startRegister
        val titles = mutableMapOf<Int, String>()
        for (clone in listOf(calls[calls.size - 3], calls[calls.size - 2]).map { block(insns, it) }) {
            val title = clone.indexOfFirst { it.methodRef()?.name == "titleId" }
            assertTrue(title >= 0, "a cloned row has no title lookup")
            assertEquals(listOf(base), regsOf(clone[title]), "titleId gets the row's Context")
            assertEquals(Opcode.MOVE_RESULT, clone[title + 1].opcode)
            assertEquals(base + 3, (clone[title + 1] as OneRegisterInstruction).registerA, "the title argument")
            val id = clone.single { it.opcode in constOps && (it as OneRegisterInstruction).registerA == base + 2 }
            titles[(id as NarrowLiteralInstruction).narrowLiteral] = clone[title].methodRef()!!.definingClass
            assertEquals(0, (clone.single { it.opcode in constOps && (it as OneRegisterInstruction).registerA == base + 4 } as NarrowLiteralInstruction).narrowLiteral, "no icon")
            assertEquals(
                stockExit.filterNot { it.opcode in constOps && (it as OneRegisterInstruction).registerA == base + 3 }.map(::shape),
                clone.filterIndexed { i, _ -> i != title && i != title + 1 }.map(::shape),
                "a clone differs from the stock Exit row",
            )
        }
        assertEquals(mapOf(0x0b3a1001 to MONKEY, 0x0b3a1002 to FULLSCREEN), titles, "row ids and their title lookups")
        assertEquals(stockInsns.size + 2 * (stockExit.size + 1), insns.size, "nothing else in the menu builder changed")

        // 7. The row titles are in the patched resources.
        ZipFile(patchedApk ?: error("onPatchedApk was not called")).use { zip ->
            val arsc = zip.getInputStream(zip.getEntry("resources.arsc")).readBytes()
            val latin = String(arsc, Charsets.ISO_8859_1)
            listOf("heval_fullscreen_mode", "heval_fullscreen_mode_exit", "Fullscreen mode", "Exit fullscreen mode").forEach { text ->
                assertTrue(latin.contains(String(text.toByteArray(Charsets.UTF_8), Charsets.ISO_8859_1)) ||
                    latin.contains(String(text.toByteArray(Charsets.UTF_16LE), Charsets.ISO_8859_1)), "resources.arsc lacks \"$text\"")
            }
        }

        // 8. Nothing else in the app changed (the Userscripts page-load hook and its screens' host aside).
        val changed = host.flatMap { c ->
            c.methods.filter { m ->
                val s = StockMethods.find(m)
                s == null || s.implementation?.registerCount != m.implementation?.registerCount ||
                    s.instructions().map { it.sig() } != m.instructions().map { it.sig() }
            }
        }
        val transfers = listOf("maybeTransferInputToViz", "transferInputToViz").map { transfer.method(it, listOf("I")) }
        val expected = (listOf(getter, onCreate, touch, action, builder, reasons) + transfers).map { it.key() }.toSet()
        val others = changed.map { it.key() }.filterNot { it in expected }
        assertEquals(expected, changed.map { it.key() }.toSet() intersect expected, "a hooked method is unchanged")
        val (screens, pageLoad) = others.partition { ";->instantiateActivity(" in it }
        assertEquals(1 to 1, screens.size to pageLoad.size, "unexpected changes: $others")
        assertTrue(pageLoad.single().contains("(Lorg/chromium/content_public/browser/Page;"), "only the page-load hook besides: $others")
    }
}

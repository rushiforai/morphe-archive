import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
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
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val ACCESSIBILITY_STATE = "Lorg/chromium/ui/accessibility/AccessibilityState;"
private const val ACCESSIBILITY_MANAGER = "Landroid/view/accessibility/AccessibilityManager;"
private const val BROWSER_CONTROLS_EXT = "Lapp/template/extension/brave/BrowserControls;"
private const val WINDOW = "Landroid/view/Window;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val LAYOUT_PARAMS = "Landroid/view/WindowManager\$LayoutParams;"

class BraveToolbarScreenshotSmokeTest {

    @TempDir
    lateinit var workDir: File

    /** Opcode, registers, literal, reference and branch offset: equal text = equal instruction. */
    private fun Instruction.text(): String = buildString {
        val insn = this@text
        // Enum name (INVOKE_STATIC); Opcode.name is the smali name.
        append((opcode as Enum<*>).name)
        if (insn is FiveRegisterInstruction) {
            append(" {")
            append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount).joinToString())
            append("}")
        }
        if (insn is RegisterRangeInstruction) append(" {${insn.startRegister}+${insn.registerCount}}")
        if (insn is OneRegisterInstruction) append(" a=${insn.registerA}")
        if (insn is TwoRegisterInstruction) append(" b=${insn.registerB}")
        if (insn is ThreeRegisterInstruction) append(" c=${insn.registerC}")
        if (insn is WideLiteralInstruction) append(" #${insn.wideLiteral}")
        if (insn is ReferenceInstruction) append(" ${ReferenceUtil.getReferenceString(insn.reference)}")
        if (insn is OffsetInstruction) append(" @${insn.codeOffset}")
    }

    private fun Method.calls(owner: String, name: String) = instructions().any { it.methodRef()?.let { r -> r.definingClass == owner && r.name == name } == true }
    private fun Method.sig() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    /** Patched vs stock: same registers and length, and only [changed] indexes differ. Returns the patched texts. */
    private fun assertOnlyChanged(method: Method, stock: Method, changed: Set<Int>, label: String): List<String> {
        assertEquals(stock.implementation!!.registerCount, method.implementation!!.registerCount, "$label register count changed")
        val have = method.instructions().map { it.text() }
        val want = stock.instructions().map { it.text() }
        assertEquals(want.size, have.size, "$label instruction count changed")
        val diff = have.indices.filter { have[it] != want[it] }.toSet()
        assertEquals(changed, diff, "$label: unexpected changed instructions ${diff.map { "$it: ${want[it]} -> ${have[it]}" }}")
        return have
    }

    /** Index of each jump and of the instruction it lands on. */
    private fun jumps(code: List<Instruction>): List<Pair<Int, Int>> {
        val offsets = code.runningFold(0) { at, insn -> at + insn.codeUnits }
        return code.withIndex().filter { it.value is OffsetInstruction }.map { (i, insn) ->
            i to offsets.indexOf(offsets[i] + (insn as OffsetInstruction).codeOffset)
        }
    }

    @Test
    fun `accessibility auto-hide and incognito screenshots rewrite only their checks`() {
        val root = repoRoot()
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        // Applied together with the two toolbar patches that share the constraints hook, to prove they compose.
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.68",
            patchNames = setOf(
                "Auto-hide toolbar with accessibility services",
                "Allow incognito screenshots",
                "Keep toolbar visible",
                "Fullscreen mode",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType: Map<String, ClassDef> = classes.associateBy { it.type }
        val allMethods = classes.flatMap { it.methods }
        fun stockOf(method: Method) = StockMethods.find(method) ?: error("stock ${method.sig()} not found")

        // ── 1. Auto-hide toolbar with accessibility services ─────────────────────────────────────────
        val state = byType.getValue(ACCESSIBILITY_STATE)
        val touch = state.methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.calls(ACCESSIBILITY_MANAGER, "isTouchExplorationEnabled")
        }
        val delegate = allMethods.single { m ->
            m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Android.BrowserControls.LockedByTabState" }
        }
        val delegateStock = stockOf(delegate)
        val stockCalls = delegateStock.instructions().withIndex().filter {
            it.value.opcode == Opcode.INVOKE_STATIC && it.value.methodRef()?.definingClass == ACCESSIBILITY_STATE
        }
        val (callIndex, stockCall) = stockCalls.single()
        val folded = state.methods.single { it.name == stockCall.methodRef()!!.name && it.parameterTypes.isEmpty() }
        // The stock helper is touch() || gestures(); the touch-exploration check is one half of it.
        assertTrue(folded.instructions().any { it.methodRef()?.name == touch.name }, "${folded.name}()Z does not call ${touch.name}()Z")
        // Fullscreen mode asks about a focused text box with two instructions of its own here (BraveFullscreenModeSmokeTest
        // checks them). Without those two, only the accessibility call may differ, and every jump lands where stock's does.
        val delegateInsns = delegate.instructions()
        val asked = delegateInsns.indexOfFirst { it.methodRef()?.name == "pinsForTextBox" }
        assertTrue(asked > 0 && delegateInsns[asked + 1].opcode == Opcode.MOVE_RESULT, "Fullscreen mode's question about the text box is missing")
        val own = setOf(asked, asked + 1)
        val delegateText = delegateInsns.filterIndexed { i, _ -> i !in own }.map { it.text().substringBefore(" @") }
        val stockText = delegateStock.instructions().map { it.text().substringBefore(" @") }
        assertEquals(delegateStock.implementation!!.registerCount, delegate.implementation!!.registerCount, "the delegate's register count changed")
        assertEquals(stockText.size, delegateText.size, "the delegate has more than Fullscreen mode's two instructions")
        assertEquals(setOf(callIndex), stockText.indices.filter { stockText[it] != delegateText[it] }.toSet(), "the delegate's changed instructions")
        fun stockIndex(i: Int) = if (i > asked) i - own.size else i
        val delegateJumps = jumps(delegateInsns)
        assertTrue(delegateJumps.none { it.second in own }, "a jump skips the text box state")
        assertEquals(jumps(delegateStock.instructions()), delegateJumps.map { stockIndex(it.first) to stockIndex(it.second) }, "the delegate's jumps")
        assertEquals(
            "INVOKE_STATIC {} $ACCESSIBILITY_STATE->${touch.name}()Z", delegateText[callIndex],
            "the delegate's accessibility pin must read the touch-exploration check alone",
        )
        // The stock move-result (same register) still consumes it.
        assertTrue(delegateText[callIndex + 1].startsWith("MOVE_RESULT "), "the accessibility answer is not read")

        // Composition: the shared constraints hook sits in TabBrowserControlsConstraintsHelper, not in the delegate.
        assertTrue(!delegate.calls(BROWSER_CONTROLS_EXT, "mapConstraints"), "the delegate must not carry the constraints hook")
        val hooked = allMethods.filter { it.returnType == "I" && it.parameterTypes.isEmpty() && it.calls(BROWSER_CONTROLS_EXT, "mapConstraints") }
        assertEquals(1, hooked.size, "expected the constraints getter hooked once, found ${hooked.map { it.sig() }}")
        assertTrue(hooked.single().definingClass != delegate.definingClass, "constraints hook and accessibility edit landed in one class")
        assertTrue(allMethods.any { it.calls(BROWSER_CONTROLS_EXT, "enableKeepToolbarVisible") }, "Keep toolbar visible was not wired")

        // ── 2. Allow incognito screenshots ──────────────────────────────────────────────────────────
        val featureInit = allMethods.single { m ->
            m.name == "<clinit>" && m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "IncognitoScreenshot" }
        }
        val initInsns = featureInit.instructions()
        val nameAt = initInsns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "IncognitoScreenshot" }
        val feature = initInsns.drop(nameAt + 1).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!
        val controllers = allMethods.filter { m ->
            m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.let { f -> f.definingClass == feature.definingClass && f.name == feature.name } == true } &&
                m.instructions().any { it.opcode == Opcode.IGET && it.fieldRef()?.let { f -> f.definingClass == LAYOUT_PARAMS && f.name == "flags" } == true }
        }
        assertEquals(3, controllers.size, "incognito controllers: ${controllers.map { it.sig() }}")
        controllers.forEach { controller ->
            val stock = stockOf(controller)
            val addAt = stock.instructions().withIndex().single { it.value.methodRef()?.let { r -> r.definingClass == WINDOW && r.name == "addFlags" } == true }
            val stockAdd = addAt.value as FiveRegisterInstruction
            // The flag register holds FLAG_SECURE in stock: its last write before the call is const 0x2000.
            val lastWrite = stock.instructions().subList(0, addAt.index).last {
                it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == stockAdd.registerD
            }
            assertEquals(0x2000, (lastWrite as NarrowLiteralInstruction).narrowLiteral, "${controller.sig()}: addFlags is not FLAG_SECURE")
            val text = assertOnlyChanged(controller, stock, setOf(addAt.index), controller.sig())
            assertEquals(
                "INVOKE_VIRTUAL {${stockAdd.registerC}, ${stockAdd.registerD}} $WINDOW->clearFlags(I)V", text[addAt.index],
                "${controller.sig()}: FLAG_SECURE must be cleared with the stock registers",
            )
            assertTrue(!controller.calls(WINDOW, "addFlags"), "${controller.sig()} still adds a window flag")
        }

        val wrapper = allMethods.single { it.calls(ACTIVITY, "setRecentsScreenshotEnabled") }
        val wrapperStock = stockOf(wrapper)
        val wrapperInsns = wrapper.instructions()
        val forced = wrapperInsns.first()
        assertEquals(Opcode.CONST_4, forced.opcode, "recents wrapper must start with const/4 p1, 0x1")
        // p1 (the boolean) is the last register of the (Activity, Z) static frame.
        assertEquals(wrapper.implementation!!.registerCount - 1, (forced as OneRegisterInstruction).registerA)
        assertEquals(1, (forced as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(wrapperStock.instructions().map { it.text() }, wrapperInsns.drop(1).map { it.text() }, "recents wrapper lost its stock body")
        val wrapperCallers = allMethods.filter { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == wrapper.definingClass && r.name == wrapper.name && r.parameterTypes.map(CharSequence::toString) == listOf(ACTIVITY, "Z") } == true } }
        assertEquals(controllers.map { it.sig() }.toSet(), wrapperCallers.map { it.sig() }.toSet(), "the recents wrapper has callers beyond the incognito controllers")

        // FLAG_SECURE that is not about incognito (sync code screens, wallet, password entry) stays.
        val syncScreens = byType.getValue("Lorg/chromium/chrome/browser/settings/BraveSyncScreensPreference;")
        val syncAdds = syncScreens.methods.count { it.calls(WINDOW, "addFlags") }
        assertEquals(syncScreens.methods.count { stockOf(it).calls(WINDOW, "addFlags") }, syncAdds)
        assertTrue(syncAdds >= 2, "sync code screens lost FLAG_SECURE")
        val wallet = byType.getValue("Lorg/chromium/chrome/browser/crypto_wallet/activities/BraveWalletActivity;")
        assertTrue(wallet.methods.any { it.calls(WINDOW, "setFlags") }, "wallet lost FLAG_SECURE")
    }

    @Test
    fun `incognito screenshots compose with the universal screenshot patch`() {
        val root = repoRoot()
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        // Whichever runs first, both must apply: the universal patch redirects every Window.addFlags, so the
        // incognito patch must accept a controller that already carries the redirect.
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.68",
            patchNames = setOf("Allow incognito screenshots", "Remove screenshot restriction"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            filterByCompatibility = false,
        )
        val allMethods = classes.flatMap { it.methods }
        val universal = "Lapp/template/extension/screenshot/RemoveScreenshotRestrictionPatch;"
        val featureInit = allMethods.single { m ->
            m.name == "<clinit>" && m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "IncognitoScreenshot" }
        }
        val initInsns = featureInit.instructions()
        val nameAt = initInsns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "IncognitoScreenshot" }
        val feature = initInsns.drop(nameAt + 1).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!
        val controllers = allMethods.filter { m ->
            !m.definingClass.startsWith("Lapp/template/extension/") &&
                m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.let { f -> f.definingClass == feature.definingClass && f.name == feature.name } == true } &&
                m.instructions().any { it.opcode == Opcode.IGET && it.fieldRef()?.let { f -> f.definingClass == LAYOUT_PARAMS && f.name == "flags" } == true }
        }
        assertEquals(3, controllers.size, "incognito controllers: ${controllers.map { it.sig() }}")
        controllers.forEach { controller ->
            // FLAG_SECURE is never added raw: either cleared by the incognito patch or routed through the universal helper.
            assertTrue(!controller.calls(WINDOW, "addFlags"), "${controller.sig()} still calls Window.addFlags directly")
            fun Method.clears() = instructions().count { it.methodRef()?.let { r -> r.definingClass == WINDOW && r.name == "clearFlags" } == true }
            val routed = controller.instructions().count { it.methodRef()?.let { r -> r.definingClass == universal && r.name == "addFlags" } == true }
            val stockClears = stockOf(controller).clears()
            if (routed == 1) {
                // Universal ran first: the incognito patch left the controller to it.
                assertEquals(stockClears, controller.clears(), "${controller.sig()}: unexpected clearFlags change")
            } else {
                // Incognito ran first: its clearFlags replaced the addFlags, the universal helper then had nothing to route.
                assertEquals(0, routed, "${controller.sig()}: routed $routed addFlags calls")
                assertEquals(stockClears + 1, controller.clears(), "${controller.sig()}: FLAG_SECURE add was not turned into clearFlags")
            }
        }
        val wrapper = allMethods.single { it.calls(ACTIVITY, "setRecentsScreenshotEnabled") && !it.definingClass.startsWith("Lapp/template/extension/") }
        val forced = wrapper.instructions().first()
        assertEquals(Opcode.CONST_4, forced.opcode, "recents wrapper must still be forced on")
        assertEquals(1, (forced as NarrowLiteralInstruction).narrowLiteral)
    }

    private fun stockOf(method: Method) = StockMethods.find(method) ?: error("stock ${method.sig()} not found")
}

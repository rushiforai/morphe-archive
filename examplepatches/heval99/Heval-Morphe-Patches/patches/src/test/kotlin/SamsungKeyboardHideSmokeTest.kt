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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val HIDE_PKG = "com.samsung.android.honeyboard"
private const val HIDE = "Lapp/template/extension/samsungkeyboard/hide/Hide;"
private const val HEVAL_SETTINGS = "Lapp/template/extension/hevalcontrols/HevalSettings;"
private const val H_STRING = "Ljava/lang/String;"
private const val H_CONTEXT = "Landroid/content/Context;"
private const val H_BUNDLE = "Landroid/os/Bundle;"
private const val PREFS_GET_STRING = "Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
private const val FLOATING_GET_BOOLEAN = "Lcom/samsung/android/feature/SemFloatingFeature;->getBoolean(Ljava/lang/String;)Z"

private val HIDE_PATCHES = setOf(
    "Patch settings",
    "Hide Galaxy AI",
    "Hide Translate",
    "Hide Samsung Pass",
    "Hide store links",
    "Hide Bitmoji",
    "Hide predictive text download prompt",
    "Hide tips",
    "Hide new badges",
    "No contacts access",
    "Hide space bar label",
)

private val HIDE_IDS = listOf(
    "samsungkeyboard.hide_galaxy_ai", "samsungkeyboard.hide_translate", "samsungkeyboard.hide_samsung_pass",
    "samsungkeyboard.hide_store_links", "samsungkeyboard.hide_bitmoji", "samsungkeyboard.hide_predictive_prompt",
    "samsungkeyboard.hide_tips", "samsungkeyboard.hide_new_badges", "samsungkeyboard.no_contacts_access",
    "samsungkeyboard.hide_space_label",
)

class SamsungKeyboardHideSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun MethodReference.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    private fun Instruction.call() = methodRef()?.key()
    private fun Instruction.reg() = (this as OneRegisterInstruction).registerA
    private fun Method.key() = "$definingClass->$name(${params().joinToString("")})$returnType"

    /** Opcode, registers, reference and literal: equal for the same instruction in the stock and the patched method. */
    private fun Instruction.signature(): String {
        val regs = buildList {
            if (this@signature is OneRegisterInstruction) add(registerA)
            if (this@signature is TwoRegisterInstruction) add(registerB)
            if (this@signature is ThreeRegisterInstruction) add(registerC)
            if (this@signature is FiveRegisterInstruction) addAll(listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount))
            if (this@signature is RegisterRangeInstruction) addAll(startRegister until startRegister + registerCount)
        }
        val literal = (this as? NarrowLiteralInstruction)?.narrowLiteral
        return "${opcode.name} $regs ${(this as? ReferenceInstruction)?.reference} $literal"
    }

    /** The register of the first [type] parameter of [method]. */
    private fun paramRegister(method: Method, type: String): Int {
        val sizes = method.params().map { if (it == "J" || it == "D") 2 else 1 }
        val first = method.implementation!!.registerCount - sizes.sum() - (if (method.isStatic()) 0 else 1)
        val index = method.params().indexOf(type)
        return first + (if (method.isStatic()) 0 else 1) + sizes.take(index).sum()
    }

    /** The patched code from [from] on equals the stock code from [stockFrom] on (so no stock register was clobbered). */
    private fun assertStockTail(patched: Method, from: Int, stock: Method, stockFrom: Int, label: String) {
        val p = patched.instructions().drop(from).map { it.signature() }
        val s = stock.instructions().drop(stockFrom).map { it.signature() }
        assertEquals(s, p, "$label: the stock code after the hook changed")
    }

    private fun assertGate(code: List<Instruction>, at: Int, id: String, label: String) {
        assertEquals(id, code[at].stringRef(), "$label: wrong gate id")
        assertTrue(code[at + 1].methodRef()?.let { it.definingClass == HEVAL_SETTINGS && it.name == "isEnabled" } == true, "$label: no isEnabled call")
        assertEquals(Opcode.MOVE_RESULT, code[at + 2].opcode, "$label: gate answer not kept")
        assertEquals(Opcode.IF_EQZ, code[at + 3].opcode, "$label: gate branch")
    }

    /** `invoke-static/range {vR .. vR}, Hide.<name>` at [at], its move-result into vR. */
    private fun assertFilter(code: List<Instruction>, at: Int, owner: String, name: String, register: Int, objectResult: Boolean, label: String) {
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[at].opcode, "$label: no static range call at $at")
        val ref = code[at].methodRef()!!
        assertEquals(owner to name, ref.definingClass to ref.name, "$label: wrong call ${ref.key()}")
        assertEquals(register, (code[at] as RegisterRangeInstruction).startRegister, "$label: the filter takes another register")
        assertEquals(1, (code[at] as RegisterRangeInstruction).registerCount, "$label: the filter takes more than one register")
        assertEquals(if (objectResult) Opcode.MOVE_RESULT_OBJECT else Opcode.MOVE_RESULT, code[at + 1].opcode, "$label: result not kept")
        assertEquals(register, code[at + 1].reg(), "$label: the result goes to another register")
    }

    /** A `(Z)Z` Patch settings helper: gate on [id], `const/4 1`, return, then `return p0` as the stock path. */
    private fun assertTrueHelper(owner: ClassDef, name: String, id: String, label: String) {
        val helper = owner.methods.single { it.name == name && it.returnType == "Z" && it.params() == listOf("Z") }
        val code = helper.instructions()
        assertGate(code, 0, id, label)
        assertEquals(1, (code[4] as NarrowLiteralInstruction).narrowLiteral, "$label helper does not answer true")
        assertEquals(Opcode.RETURN, code[5].opcode)
        assertEquals(Opcode.RETURN, code[6].opcode, "$label helper has no stock path")
        assertEquals(helper.implementation!!.registerCount - 1, code[6].reg(), "$label helper stock path is not p0")
    }

    @Test
    fun `Samsung Keyboard hide patches emit their hooks, layouts and manifest`() {
        val root = repoRoot()
        val apk = File(root, "apks/samsungkeyboard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = HIDE_PKG,
            version = "5.9.50.48",
            versionCode = 595048400,
            patchNames = HIDE_PATCHES,
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        val stockClasses = patchedApkClasses(apk)
        val stockByType = stockClasses.associateBy { it.type }
        val app = classes.filter { it.type in stockByType }
        fun methodsWhere(predicate: (Method) -> Boolean) = app.methodsWithCodeWhere(predicate)
        fun stockOf(m: Method) = stockByType.getValue(m.definingClass).methods.single { it.name == m.name && it.params() == m.params() && it.returnType == m.returnType }

        assertTrue(HIDE in byType, "the Hide extension class is not merged")

        // --- Settings rows: both row visibility checks ask Hide.settingsRow first and return false for a hidden row ---
        fun dispatchers(parameters: List<String>, markers: List<String>): List<Method> {
            val parts = methodsWhere { it.params() == parameters && it.returnType == "Ljava/lang/Boolean;" && it.strings().containsAll(markers) }
                .map { it.key() }.toSet()
            assertTrue(parts.isNotEmpty(), "no visibility part ${parameters} names $markers")
            return methodsWhere { m -> m.returnType == "Z" && m.params() == parameters && m.instructions().any { it.call() in parts } }
        }
        val rowChecks = dispatchers(listOf(H_STRING, H_CONTEXT, H_BUNDLE), listOf("landscape_view_type", "split_keyboard_land")) +
            dispatchers(listOf(H_STRING, H_CONTEXT), listOf("split_keyboard_land"))
        assertEquals(2, rowChecks.size, "expected the settings and the search row checks: ${rowChecks.map { it.key() }}")
        for (check in rowChecks) {
            val code = check.instructions()
            val label = "row check ${check.key()}"
            assertFilterStart(code, label)
            assertEquals(paramRegister(check, H_STRING), (code[0] as RegisterRangeInstruction).startRegister, "$label: Hide.settingsRow does not get the key")
            assertEquals("${HIDE}->settingsRow(Ljava/lang/String;)Z", code[0].call(), label)
            assertEquals(Opcode.MOVE_RESULT, code[1].opcode)
            assertEquals(Opcode.IF_EQZ, code[2].opcode)
            assertEquals(code[1].reg(), code[2].reg(), "$label: branch on another register")
            assertEquals(0, (code[3] as NarrowLiteralInstruction).narrowLiteral, "$label: a hidden row does not answer false")
            assertEquals(Opcode.RETURN, code[4].opcode)
            assertEquals(code[3].reg(), code[4].reg())
            assertTrue(code[1].reg() < check.implementation!!.registerCount - check.params().size - 1, "$label: the scratch register is a parameter")
            assertStockTail(check, 5, stockOf(check), 0, label)
        }

        // --- Toolbar: the button registration drops (and destroys) the buttons Hide.toolbarButton names ---
        val registration = methodsWhere { it.returnType == "V" && it.parameterTypes.size == 1 && "addBee : " in it.strings() }.single()
        run {
            val code = registration.instructions()
            val button = paramRegister(registration, registration.params()[0])
            assertEquals("getBeeId", code[0].methodRef()?.name, "the registration does not read the button id first")
            assertEquals(button, (code[0] as RegisterRangeInstruction).startRegister, "getBeeId is not called on the button")
            assertEquals(Opcode.MOVE_RESULT_OBJECT, code[1].opcode)
            assertFilter(code, 2, HIDE, "toolbarButton", code[1].reg(), objectResult = false, label = "toolbar")
            assertEquals(Opcode.IF_EQZ, code[4].opcode)
            assertEquals("onDestroy", code[5].methodRef()?.name, "a dropped button is not destroyed")
            assertEquals(button, (code[5] as RegisterRangeInstruction).startRegister)
            assertEquals(Opcode.RETURN_VOID, code[6].opcode)
            assertTrue(code[1].reg() < registration.implementation!!.registerCount - 2, "toolbar: the scratch register is a parameter")
            assertStockTail(registration, 7, stockOf(registration), 0, "toolbar registration")
        }

        // --- Hide Galaxy AI: every read of the native-AI-off switch passes through a true helper; the policy check says yes ---
        val aiReaders = methodsWhere { "SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI" in it.strings() }
        assertTrue(aiReaders.size >= 2, "expected the features table and the object capture SDK to read the AI switch: ${aiReaders.map { it.key() }}")
        for (reader in aiReaders) {
            val code = reader.instructions()
            val stock = stockOf(reader).instructions()
            val read = code.indices.single { code[it].call() == FLOATING_GET_BOOLEAN && code[it - 1].stringRef() == "SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI" }
            val stockRead = stock.indices.single { stock[it].call() == FLOATING_GET_BOOLEAN && stock[it - 1].stringRef() == "SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI" }
            val register = code[read + 1].reg()
            assertFilter(code, read + 2, reader.definingClass, "morpheHevalHideGalaxyAi", register, objectResult = false, label = "AI switch in ${reader.key()}")
            assertEquals(stock[stockRead + 2].signature(), code[read + 4].signature(), "AI switch in ${reader.key()}: the stock use of the answer changed")
            assertTrueHelper(byType.getValue(reader.definingClass), "morpheHevalHideGalaxyAi", "samsungkeyboard.hide_galaxy_ai", "AI switch")
        }
        val policyClasses = methodsWhere { "Galaxy Ai restriction is null" in it.strings() }.map { it.definingClass }.toSet()
        val policyReaders = methodsWhere { "Galaxy Ai restriction is null" in it.strings() }.map { it.key() }.toSet()
        val policyChecks = methodsWhere { m ->
            m.definingClass in policyClasses && m.returnType == "Z" && m.params() == listOf(H_STRING) && m.instructions().any { it.call() in policyReaders }
        }
        assertEquals(1, policyChecks.size, "Galaxy AI policy checks: ${policyChecks.map { it.key() }}")
        policyChecks.single().instructions().let { code ->
            assertGate(code, 0, "samsungkeyboard.hide_galaxy_ai", "Galaxy AI policy")
            assertEquals(1, (code[4] as NarrowLiteralInstruction).narrowLiteral, "the Galaxy AI policy does not answer true")
            assertEquals(Opcode.RETURN, code[5].opcode)
            assertStockTail(policyChecks.single(), 6, stockOf(policyChecks.single()), 0, "Galaxy AI policy")
        }

        // --- Hide store links: the sticker bar's hide test reads true through the helper, right before its if-nez ---
        val storeButtons = methodsWhere { "getStoreName failed" in it.strings() }
        assertEquals(1, storeButtons.size)
        for (method in storeButtons) {
            val code = method.instructions()
            val show = code.indices.first { i ->
                code[i].call() == "Landroid/view/View;->setVisibility(I)V" && (code[i - 1] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
                    code[i - 2].opcode == Opcode.IF_NEZ
            }
            val register = code[show - 2].reg()
            assertFilter(code, show - 4, method.definingClass, "morpheHevalHideStoreButton", register, objectResult = false, label = "store button")
            assertEquals(Opcode.MOVE_RESULT, code[show - 5].opcode, "store button: the helper does not follow the test's result")
            assertEquals(register, code[show - 5].reg())
            assertTrue(code[show - 6].methodRef()?.let { it.returnType == "Z" && it.parameterTypes.isEmpty() } == true, "store button: no ()Z test")
            assertTrueHelper(byType.getValue(method.definingClass), "morpheHevalHideStoreButton", "samsungkeyboard.hide_store_links", "store button")
        }

        // --- Hide Bitmoji: every read of the toolbar app list passes through Hide.toolbarAppList ---
        val listReaders = methodsWhere { "CscFeature_Sip_DisableToolbarAppList" in it.strings() }
        var listReads = 0
        for (reader in listReaders) {
            val code = reader.instructions()
            for (i in code.indices.filter { code[it].methodRef()?.let { r -> r.definingClass == "Lcom/samsung/android/feature/SemCscFeature;" && r.name == "getString" } == true }) {
                if ((i - 3 until i).none { code.getOrNull(it)?.stringRef() == "CscFeature_Sip_DisableToolbarAppList" }) continue
                assertEquals(Opcode.MOVE_RESULT_OBJECT, code[i + 1].opcode)
                assertFilter(code, i + 2, HIDE, "toolbarAppList", code[i + 1].reg(), objectResult = true, label = "toolbar app list in ${reader.key()}")
                listReads++
            }
        }
        assertEquals(3, listReads, "toolbar app list reads (features table, the dump, the Bitmoji check)")

        // --- Hide predictive text download prompt: the waiting-list methods read preferences through Hide.waiting ---
        val waitingMethods = methodsWhere { "NEED_TO_DOWNLOAD_SELECTED_LANGUAGES" in it.strings() }
        var waitingReads = 0
        for (method in waitingMethods) {
            val code = method.instructions()
            val stock = stockOf(method).instructions()
            assertTrue(code.none { it.call() == PREFS_GET_STRING }, "${method.key()} still reads SharedPreferences.getString directly")
            assertEquals(stock.size, code.size, "${method.key()}: the read is not replaced in place")
            for (i in stock.indices.filter { stock[it].call() == PREFS_GET_STRING }) {
                assertEquals("${HIDE}->waiting(Landroid/content/SharedPreferences;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", code[i].call())
                val stockRegs = stock[i].signature().substringAfter(' ').substringBefore(']')
                val regs = code[i].signature().substringAfter(' ').substringBefore(']')
                assertEquals(stockRegs, regs, "${method.key()}: Hide.waiting gets other registers than the stock getString")
                waitingReads++
            }
        }
        assertTrue(waitingReads >= 3, "only $waitingReads waiting-list reads replaced")

        // --- Hide tips: the tip pop-up's show method returns at once while the switch is on ---
        val tipShows = methodsWhere { m ->
            m.returnType == "V" && m.params().take(7) == listOf(H_CONTEXT, "Landroid/view/View;", H_STRING, "I", "I", "I", "Z") &&
                byType.getValue(m.definingClass).methods.any { it.returnType == "Lcom/samsung/android/honeyboard/base/databinding/SmartTipLayoutBinding;" }
        }
        assertEquals(1, tipShows.size, "tip pop-ups: ${tipShows.map { it.key() }}")
        tipShows.single().instructions().let { code ->
            assertGate(code, 0, "samsungkeyboard.hide_tips", "tips")
            assertEquals(Opcode.RETURN_VOID, code[4].opcode, "tips: no early return")
            assertStockTail(tipShows.single(), 5, stockOf(tipShows.single()), 0, "tips")
        }

        // --- Hide new badges: the three badge views have no size ---
        val badges = mapOf("bee_item" to "bee_item_badge", "bee_expand_item" to "toolbar_expand_badge", "expression_item" to "expression_item_badge")
        for ((layout, id) in badges) {
            val text = workDir.walkTopDown().firstOrNull { it.isFile && it.name == "$layout.xml" && it.parentFile.name == "layout" }?.readText()
                ?: error("no decoded res/layout/$layout.xml under $workDir")
            val view = Regex("""<[^>]*android:id="@id/$id"[^>]*>""").find(text)?.value ?: error("$layout.xml has no @id/$id")
            assertTrue("android:layout_width=\"0dp\"" in view && "android:layout_height=\"0dp\"" in view, "$layout.xml: $id keeps its size: $view")
        }

        // --- No contacts access: READ_CONTACTS is gone, the rest of the manifest's permissions stay ---
        val manifest = workDir.walkTopDown().filter { it.isFile && it.name == "AndroidManifest.xml" }
            .map { it.readText() }.firstOrNull { it.contains("package=\"$HIDE_PKG\"") } ?: error("no decoded AndroidManifest.xml under $workDir")
        assertTrue("android.permission.READ_CONTACTS" !in manifest, "READ_CONTACTS is still declared")
        assertTrue("android.permission.VIBRATE" in manifest || "uses-permission" in manifest, "the manifest lost its other permissions")

        // --- Hide space bar label: the label's visibility answers INVISIBLE (4) while the switch is on ---
        run {
            val type = "Lcom/samsung/android/honeyboard/textboard/keyboard/presenter/viewmodel/keylabel/SpaceKeyMainKeyLabelViewModel;"
            val visible = byType.getValue(type).methods.single { it.name == "getVisible" && it.params().isEmpty() && it.returnType == "I" }
            val code = visible.instructions()
            val label = "space bar label"
            assertGate(code, 0, "samsungkeyboard.hide_space_label", label)
            assertEquals(4, (code[4] as NarrowLiteralInstruction).narrowLiteral, "$label: the label does not answer INVISIBLE")
            assertEquals(Opcode.RETURN, code[5].opcode, "$label: no early return")
            assertEquals(code[4].reg(), code[5].reg(), "$label: returns another register")
            assertStockTail(visible, 6, stockOf(visible), 0, label)
            // Stock: the base label's answer, with GONE (8) turned into INVISIBLE (4).
            val stock = stockOf(visible).instructions()
            assertTrue(stock.any { it.opcode == Opcode.INVOKE_SUPER && it.methodRef()?.name == "getVisible" }, "$label: stock no longer asks the base label")
        }

        // --- Patch settings lists every hide switch ---
        val registry = byType.getValue("Lapp/template/extension/hevalcontrols/Registry;").methods.single { it.name == "encoded" }.instructions()[0].stringRef()!!
        for (id in HIDE_IDS) assertTrue(id in registry, "$id is not registered in Patch settings")
        // The section each of these is found under; the toolbar and sticker switches share one list.
        val sections = registry.lines().filter { it.startsWith("samsungkeyboard.") }.map { it.split("\t") }.associate { it[0] to it[3] }
        for ((id, section) in mapOf(
            "hide_predictive_prompt" to "Pop-ups and banners", "hide_tips" to "Pop-ups and banners", "hide_space_label" to "Appearance",
        )) assertEquals(section, sections["samsungkeyboard.$id"], id)
        assertEquals(5, registry.lines().count { "\tHide buttons and links\t" in it }, "the list Hide buttons and links")
    }

    private fun assertFilterStart(code: List<Instruction>, label: String) {
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[0].opcode, "$label: no static range call first")
        assertEquals(1, (code[0] as RegisterRangeInstruction).registerCount, "$label: more than the key passed")
    }
}

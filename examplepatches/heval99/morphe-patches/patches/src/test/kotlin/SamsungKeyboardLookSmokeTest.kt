import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val LOOK_PKG = "com.samsung.android.honeyboard"
private const val LOOK_EXT = "Lapp/template/extension/samsungkeyboard/look/"
private const val LOOK_SERVICE = "Lcom/samsung/android/honeyboard/service/HoneyBoardService;"
private const val LOOK_INSETS = "Landroid/inputmethodservice/InputMethodService\$Insets;"
private const val LOOK_IME = "Landroid/inputmethodservice/InputMethodService;"
private const val LOOK_DURATION_KEY = "SEC_FLOATING_FEATURE_SIP_CONFIG_CANDIDATE_DURATION_TYPE"
private val LOOK_DARK = listOf("keyboard_background_dark", "keyboard_background_dark_solid", "rp_toolbar_background_color_dark")

private val LOOK_PATCHES = setOf(
    "Change package name",
    "Enable non-One UI ROM support",
    "Patch settings",
    "Frosted glass",
    "Faster backspace",
    "Bigger size range",
    "Faster suggestion animations",
    "Voice input without navigation bar button",
    "Pure black theme",
    "Key vibration length",
)

private val LOOK_SWITCHES = listOf(
    "samsungkeyboard.frosted_glass", "samsungkeyboard.faster_backspace", "samsungkeyboard.bigger_size_range",
    "samsungkeyboard.faster_suggestions", "samsungkeyboard.voice_without_nav_button",
)

class SamsungKeyboardLookSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.str() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
    private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.reg() = (this as OneRegisterInstruction).registerA
    private fun MethodReference.desc() = "(${parameterTypes.joinToString("")})$returnType"
    private fun Method.params() = parameterTypes.map(CharSequence::toString)
    private fun List<ClassDef>.methodsWhere(predicate: (Method) -> Boolean) =
        flatMap { c -> c.methods.filter { it.implementation != null && predicate(it) } }

    private fun assertLookCall(code: List<Instruction>, at: Int, name: String, desc: String, label: String, objectResult: Boolean = false): Int {
        val call = code[at].call()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[at].opcode, "$label: not invoke-static/range")
        assertTrue(call != null && call.definingClass == "${LOOK_EXT}Look;" && call.name == name && call.desc() == desc, "$label: wrong call $call")
        val register = (code[at] as RegisterRangeInstruction).startRegister
        assertEquals(1, (code[at] as RegisterRangeInstruction).registerCount, "$label: passes more than one register")
        assertEquals(if (objectResult) Opcode.MOVE_RESULT_OBJECT else Opcode.MOVE_RESULT, code[at + 1].opcode, "$label: result not kept")
        assertEquals(register, code[at + 1].reg(), "$label: result goes to another register")
        return register
    }

    private fun aapt2(): File {
        val sdk = listOfNotNull(System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT")).map(::File)
        return sdk.flatMap { it.resolve("build-tools").listFiles().orEmpty().sortedByDescending { d -> d.name } }
            .map { it.resolve(if (System.getProperty("os.name").startsWith("Windows")) "aapt2.exe" else "aapt2") }
            .firstOrNull { it.exists() } ?: error("aapt2 not found under ANDROID_HOME/build-tools")
    }

    private fun run(vararg args: String): List<String> {
        val process = ProcessBuilder(*args).redirectErrorStream(true).start()
        val lines = process.inputStream.bufferedReader().readLines()
        process.waitFor()
        return lines
    }

    /** "type/name" to the default-config value lines of an aapt2 resource dump. */
    private fun values(dump: List<String>): Map<String, String> {
        val out = HashMap<String, String>()
        var current: String? = null
        for (line in dump) {
            val entry = Regex("^\\s*resource 0x[0-9a-f]{8} (\\S+)").find(line)
            if (entry != null) { current = entry.groupValues[1]; continue }
            val value = Regex("^\\s*\\(\\) (.*)$").find(line)
            if (value != null && current != null && current !in out) out[current] = value.groupValues[1].trim()
        }
        return out
    }

    @Test
    fun `Samsung Keyboard look patches emit their hooks and resources`() {
        val root = repoRoot()
        val apk = File(root, "apks/samsungkeyboard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        var patchedApk: File? = null
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = LOOK_PKG,
            version = "5.9.50.48",
            versionCode = 595048400,
            patchNames = LOOK_PATCHES,
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { file -> patchedApk = file.copyTo(workDir.resolve("look-patched.apk"), overwrite = true) },
        )
        val byType = classes.associateBy { it.type }
        val stockClasses = patchedApkClasses(apk)
        val stockByType = stockClasses.associateBy { it.type }
        for (name in listOf("Look", "Glass")) assertTrue("$LOOK_EXT$name;" in byType, "extension class $name is missing")

        // Every switch is in the Patch settings registry.
        val registry = byType["Lapp/template/extension/hevalcontrols/Registry;"] ?: error("Patch settings registry missing")
        val registryText = registry.methods.flatMap { it.instructions() }.mapNotNull { it.str() }.joinToString("\n")
        for (id in LOOK_SWITCHES) assertTrue(id in registryText, "switch $id is not in the Patch settings registry")

        val aapt2 = aapt2()
        val stockDump = run(aapt2.path, "dump", "resources", apk.path)
        val stockIds = stockDump.mapNotNull { Regex("^\\s*resource 0x([0-9a-f]{8}) (\\S+)$").find(it)?.let { m -> m.groupValues[2] to m.groupValues[1].toLong(16) } }.toMap()

        // ── Frosted glass ────────────────────────────────────────────────
        val background = stockIds["id/layout_background"] ?: error("id/layout_background not in the stock table")
        val backgroundId = byType.getValue("${LOOK_EXT}Glass;").methods.single { it.name == "backgroundId" }.instructions()
        assertTrue(backgroundId[0].opcode == Opcode.CONST && (backgroundId[0] as NarrowLiteralInstruction).narrowLiteral.toLong() == background,
            "Glass.backgroundId does not answer id/layout_background (0x${background.toString(16)}): ${backgroundId[0]}")
        assertEquals(Opcode.RETURN, backgroundId[1].opcode, "Glass.backgroundId does not return the id")
        assertEquals(backgroundId[0].reg(), backgroundId[1].reg(), "Glass.backgroundId returns another register")

        val service = byType.getValue(LOOK_SERVICE)
        val onCreate = service.methods.single { it.name == "onCreate" && it.params().isEmpty() && it.returnType == "V" }
        val onInsets = service.methods.single { it.name == "onComputeInsets" && it.params() == listOf(LOOK_INSETS) }
        for ((method, hook, thisRegister) in listOf(
            Triple(onCreate, "theme", onCreate.implementation!!.registerCount - 1),
            Triple(onInsets, "shown", onInsets.implementation!!.registerCount - 2),
        )) {
            val first = method.instructions().first { it.call()?.definingClass == "${LOOK_EXT}Glass;" }
            val index = method.instructions().indexOf(first)
            assertEquals(Opcode.INVOKE_STATIC_RANGE, first.opcode, "Glass.$hook is not called with a range invoke")
            assertTrue(first.call()!!.name == hook && first.call()!!.desc() == "($LOOK_IME)V", "${method.name} calls Glass.${first.call()!!.name}")
            assertEquals(thisRegister, (first as RegisterRangeInstruction).startRegister, "Glass.$hook is not given the service (p0)")
            // Only other patches' entry hooks may come before it, never the stock code (whose first instruction is not ours).
            val stockFirst = stockByType.getValue(LOOK_SERVICE).methods.single { it.name == method.name && it.params() == method.params() }.instructions().first()
            val stockStart = method.instructions().indexOfFirst { it.opcode == stockFirst.opcode && it.call() == stockFirst.call() && it.call()?.definingClass?.startsWith("Lapp/template/") != true }
            assertTrue(stockStart < 0 || index < stockStart, "Glass.$hook does not run before the stock code of ${method.name} ($index vs $stockStart)")
        }

        // ── Faster backspace ─────────────────────────────────────────────
        fun backspace(cs: List<ClassDef>) = cs.methodsWhere { m ->
            m.returnType == "I" && m.parameterTypes.isEmpty() && m.instructions().any { it.str() == "getRepeatIntervalTime : " }
        }.single()
        val stockBackspace = backspace(stockClasses).instructions()
        val backspaceCode = backspace(classes).instructions()
        val backspaceReturns = backspaceCode.indices.filter { backspaceCode[it].opcode == Opcode.RETURN }
        assertEquals(stockBackspace.count { it.opcode == Opcode.RETURN }, backspaceReturns.size, "backspace interval: return count changed")
        for (r in backspaceReturns) {
            val register = assertLookCall(backspaceCode, r - 2, "backspaceInterval", "(I)I", "backspace interval")
            assertEquals(backspaceCode[r].reg(), register, "backspace interval: filters another register than the one returned")
        }

        // ── Bigger size range ────────────────────────────────────────────
        fun sizeGetter(cs: List<ClassDef>): Method {
            val owner = cs.methodsWhere { m -> m.name == "<init>" && m.instructions().any { it.str() == "NORMAL_HEIGHT" } }.single().definingClass
            return cs.first { it.type == owner }.methods.single { m ->
                m.implementation != null && m.returnType == "[F" && m.params() == listOf("I") && (m.accessFlags and 0x8) == 0
            }
        }
        val stockGetter = sizeGetter(stockClasses).instructions()
        val getter = sizeGetter(classes)
        val getterCode = getter.instructions()
        val p1 = getter.implementation!!.registerCount - 1
        val allReturns = getterCode.indices.filter { getterCode[it].opcode == Opcode.RETURN_OBJECT }
        assertEquals(stockGetter.count { it.opcode == Opcode.RETURN_OBJECT }, allReturns.size, "size tables: return count changed")
        // The named tables (a ()[F getter of the class, then its result) are filtered; the in-place fallback is not.
        val tableReturns = allReturns.filter { r -> getterCode[r - 1].opcode == Opcode.MOVE_RESULT_OBJECT }
        val stockNamed = stockGetter.indices.count { i ->
            stockGetter[i].opcode == Opcode.RETURN_OBJECT && stockGetter[i - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                stockGetter[i - 2].call()?.let { it.returnType == "[F" && it.parameterTypes.isEmpty() } == true
        }
        assertEquals(stockNamed, tableReturns.size, "size tables: not every named table is filtered")
        assertTrue(tableReturns.size >= 15, "size tables: only ${tableReturns.size} tables")
        for (r in tableReturns) {
            val call = getterCode[r - 2]
            val ref = call.call()
            assertTrue(call.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == "${LOOK_EXT}Look;" && ref.name == "sizeRange" && ref.desc() == "(I[F)[F",
                "size tables: no Look.sizeRange before return $r: $ref")
            val args = call as FiveRegisterInstruction
            assertEquals(2, args.registerCount, "size tables: Look.sizeRange arguments")
            assertEquals(p1, args.registerC, "size tables: the size type is not p1")
            assertEquals(getterCode[r].reg(), args.registerD, "size tables: filters another table than the one returned")
            assertEquals(Opcode.MOVE_RESULT_OBJECT, getterCode[r - 1].opcode, "size tables: result not kept")
            assertEquals(getterCode[r].reg(), getterCode[r - 1].reg(), "size tables: result goes to another register")
        }
        // p1 still holds the size type at every filtered return: a write to p1 only sits in straight code ending in an
        // unfiltered return (the fallback table).
        for (w in getterCode.indices.filter { getterCode[it].opcode.setsRegister() && (getterCode[it] as? OneRegisterInstruction)?.registerA == p1 }) {
            val end = (w + 1 until getterCode.size).first { getterCode[it].opcode == Opcode.RETURN_OBJECT || getterCode[it].opcode.name.startsWith("if-") ||
                getterCode[it].opcode.name.startsWith("goto") || getterCode[it].opcode.name.endsWith("switch") }
            assertEquals(Opcode.RETURN_OBJECT, getterCode[end].opcode, "size tables: p1 written at $w flows into a branch")
            assertTrue(end !in tableReturns, "size tables: p1 written at $w reaches a filtered table")
        }

        // ── Faster suggestion animations ─────────────────────────────────
        fun durationRead(cs: List<ClassDef>): Pair<List<Instruction>, Int> {
            val clinit = cs.methodsWhere { m -> m.name == "<clinit>" && m.instructions().any { it.str() == LOOK_DURATION_KEY } }.single().instructions()
            val key = clinit.indexOfFirst { it.str() == LOOK_DURATION_KEY }
            val result = (key + 1 until key + 6).first { clinit[it].opcode == Opcode.MOVE_RESULT_OBJECT }
            return clinit to result
        }
        val (stockClinit, stockResult) = durationRead(stockClasses)
        val (clinit, result) = durationRead(classes)
        val speedRegister = assertLookCall(clinit, result + 1, "suggestionSpeed", "(Ljava/lang/String;)Ljava/lang/String;", "suggestion speed", objectResult = true)
        assertEquals(clinit[result].reg(), speedRegister, "suggestion speed: filters another register than the read's result")
        val store = clinit[result + 3]
        val stockStore = stockClinit[stockResult + 1]
        assertEquals(Opcode.SPUT_OBJECT, stockStore.opcode, "suggestion speed: stock does not store the read")
        assertEquals(stockStore.opcode, store.opcode, "suggestion speed: the stock store does not follow the filter")
        assertEquals(((stockStore as ReferenceInstruction).reference as FieldReference).name, ((store as ReferenceInstruction).reference as FieldReference).name)
        assertEquals(speedRegister, store.reg(), "suggestion speed: the store does not read the filtered register")

        // ── Voice input without navigation bar button ────────────────────
        val voiceSites = classes.methodsWhere { m -> m.instructions().any { it.call()?.let { c -> c.definingClass == "${LOOK_EXT}Look;" && c.name == "navigationButtonOn" } == true } }
        assertTrue(voiceSites.isNotEmpty(), "voice input: no navigation bar button check goes through Look")
        var voiceChecks = 0
        for (m in voiceSites) {
            val code = m.instructions()
            for (i in code.indices.filter { code[it].call()?.name == "navigationButtonOn" && code[it].call()?.definingClass == "${LOOK_EXT}Look;" }) {
                val register = assertLookCall(code, i, "navigationButtonOn", "(Z)Z", "voice input check")
                assertEquals(Opcode.MOVE_RESULT, code[i - 1].opcode, "voice input: the filter does not follow a boolean result")
                assertEquals(register, code[i - 1].reg(), "voice input: filters another register than the check's result")
                val check = code[i - 2].call()
                assertTrue(check != null && check.parameterTypes.isEmpty() && check.returnType == "Z", "voice input: the filtered result is not a ()Z check: $check")
                assertTrue((i - 8 until i - 2).any { j -> j >= 0 && code[j].call()?.let { c -> c.definingClass == "Lkotlin/Lazy;" && c.name == "getValue" } == true },
                    "voice input: the check's receiver does not come from the guide's Lazy")
                voiceChecks++
            }
        }
        assertTrue(voiceChecks >= 1, "voice input: no checks")

        // ── Resources (Pure black theme, Frosted glass style, Key vibration length) ──
        val patched = patchedApk ?: error("no patched APK")
        val patchedDump = run(aapt2.path, "dump", "resources", patched.path)
        val stockValues = values(stockDump)
        val patchedValues = values(patchedDump)
        for (name in LOOK_DARK) assertEquals("#ff000000", patchedValues["color/$name"], "color/$name is not pure black")
        // Every other stock colour keeps its value.
        val changedColours = stockValues.filterKeys { it.startsWith("color/") && it.removePrefix("color/") !in LOOK_DARK }
            .filter { (k, v) -> patchedValues[k] != v }
        assertTrue(changedColours.isEmpty(), "other colours changed: ${changedColours.keys.take(10)}")
        assertTrue(patchedDump.any { Regex("^\\s*resource 0x[0-9a-f]{8} style/KeyboardGlassWindow$").containsMatchIn(it) }, "style/KeyboardGlassWindow missing")
        // Strings re-encoded by the resource table rewrite (rule 12): reported, never silent.
        val changedStrings = stockValues.filterKeys { it.startsWith("string/") }.filter { (k, v) -> patchedValues[k] != v }
        println("resource diff: ${changedStrings.size} stock strings differ after the table rewrite: ${changedStrings.keys.take(20)}")

        val feedbackFile = patchedDump.indices.firstOrNull { patchedDump[it].trim().endsWith("xml/settings_key_tap_feedback") }
            ?.let { i -> Regex("\\(file\\) (\\S+)").find(patchedDump[i + 1])?.groupValues?.get(1) } ?: error("xml/settings_key_tap_feedback has no file")
        val tree = run(aapt2.path, "dump", "xmltree", patched.path, "--file", feedbackFile)
        val vibrate = tree.indexOfFirst { it.contains("\"SETTINGS_DEFAULT_SUPPORT_KEY_VIBRATE\"") }
        val slider = tree.indexOfFirst { it.contains("E: androidx.preference.SeekBarPreference") }
        assertTrue(vibrate >= 0 && slider > vibrate, "the vibration length slider does not follow the vibration switch")
        val sliderBlock = tree.drop(slider + 1).takeWhile { !it.trimStart().startsWith("E:") }
        assertTrue(sliderBlock.any { it.contains("custom_vibrate_duration_setting") }, "the slider does not store custom_vibrate_duration_setting: $sliderBlock")
        assertTrue(sliderBlock.any { it.contains(":max(") && it.contains("=60") }, "the slider has no max of 60: $sliderBlock")
        assertTrue(sliderBlock.any { it.contains(":title(") && it.contains("Vibration length") }, "the slider has no title: $sliderBlock")
    }
}

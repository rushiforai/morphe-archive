import app.template.patches.flashscore.competitions.ADD_TO_CALENDAR
import app.template.patches.flashscore.competitions.COPY_MATCH
import app.template.patches.flashscore.competitions.COUNTRY_FEATURES
import app.template.patches.flashscore.competitions.HIDE_COMPETITION_NAMES
import app.template.patches.flashscore.competitions.HIDE_COMPETITION_TYPES
import app.template.patches.flashscore.competitions.HIDE_FINISHED
import app.template.patches.flashscore.competitions.START_TIMES
import app.template.patches.flashscore.lineup.HIDE_LINEUP_RATINGS
import app.template.patches.flashscore.misc.clock.FLASHSCORE_DATE_ORDER_FEATURES
import app.template.patches.flashscore.misc.clock.TIME_12_HOUR
import app.template.patches.flashscore.misc.news.HIDE_NEWS_WORDS
import app.template.patches.flashscore.misc.notifications.FLASHSCORE_QUIET_HOURS
import app.template.patches.flashscore.misc.notifications.SEPARATE_ALERT_TYPES
import app.template.patches.flashscore.shared.findEnumConstantField
import app.template.patches.flashscore.spoiler.CONFIG_TO_STRING
import app.template.patches.flashscore.spoiler.DUEL_HOLDER
import app.template.patches.flashscore.spoiler.EVENT_MODEL_TO_STRING
import app.template.patches.flashscore.spoiler.SPOILER_FREE
import com.android.tools.smali.dexlib2.AccessFlags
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.w3c.dom.Element

private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val HEVAL_SETTINGS = "Lapp/template/extension/hevalcontrols/HevalSettings;"

/**
 * One patched Flashscore for all its checks: what several of them look up, and helpers. The checks are extension functions, one
 * file per area: an update usually touches one of them.
 */
internal class FlashscoreRun(val apk: File, val workDir: File, val classes: List<ClassDef>) {

    val byType = classes.associateBy { it.type }
    val diagnostics = "emitted classes=${classes.size}"

    /** The stock classes by type. */
    val original = patchedApkClasses(apk).associateBy { it.type }
    val appClasses = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }
    val spoiler by lazy { klass(SPOILER_FREE) }

    fun klass(type: String) = byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")

    /** The one method that binds a match to a row of a list: (row, EventListDuelHolder)V. */
    val rowBinder: Method by lazy {
        val binders = appClasses.flatMap { c -> c.methods.map { c to it } }.filter { (_, m) ->
            m.returnType == "V" && m.implementation != null && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.params().size == 2 && m.params()[1] == DUEL_HOLDER && !m.params()[0].startsWith("Ljava/")
        }
        assertEquals(1, binders.size, "expected one (row, EventListDuelHolder)V binder, found ${binders.map { "${it.first.type}->${it.second.name}" }}")
        binders.single().second
    }

    fun classByToString(prefix: String) = appClasses.filter { c ->
        c.methods.any { it.name == "toString" && it.implementation != null && it.strings().any { s -> s.startsWith(prefix) } }
    }.also { assertEquals(1, it.size, "classes with toString \"$prefix\": ${it.map { c -> c.type }}") }.single()
    val eventModel by lazy { classByToString(EVENT_MODEL_TO_STRING) }
    val config by lazy { classByToString(CONFIG_TO_STRING) }

    /** The decoded night colours, as #rrggbb where they are opaque. */
    val nightValues: Map<String, String> by lazy {
        val nightColors = workDir.walkTopDown().singleOrNull { it.name == "colors.xml" && it.parentFile.name == "values-night" }
            ?: error("res/values-night/colors.xml was not decoded under $workDir")
        val nightDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(nightColors)
        nightDoc.getElementsByTagName("color").let { nodes ->
            (0 until nodes.length).associate { index ->
                val node = nodes.item(index) as Element
                node.getAttribute("name") to node.textContent.trim().lowercase()
                    .let { if (it.length == 9 && it.startsWith("#ff")) "#" + it.substring(3) else it }
            }
        }
    }

    fun Instruction.callsSpoiler(name: String) =
        ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let { it.definingClass == SPOILER_FREE && it.name == name } == true
    fun Instruction.calls(owner: String, name: String) = methodRef()?.let { it.definingClass == owner && it.name == name } == true

    /** The stock method of [method], by class, name and descriptor. */
    fun stockOf(method: Method) = original.getValue(method.definingClass).methods.single {
        it.name == method.name && it.params() == method.params() && it.returnType == method.returnType
    }
    /** [method] is stock but for [added] instructions inserted at [at] (branch offsets aside). */
    fun assertInserted(method: Method, at: Int, added: Int) {
        fun List<Instruction>.plain() = map { insn -> insn.shapeWithoutOffset() }
        val stock = stockOf(method)
        val insns = method.instructions()
        assertEquals(stock.implementation!!.registerCount, method.implementation!!.registerCount, "${method.definingClass}->${method.name}: register count")
        assertEquals(stock.instructions().plain(), (insns.take(at) + insns.drop(at + added)).plain(), "${method.definingClass}->${method.name}: the stock code changed")
    }

    fun Instruction.shapeWithoutOffset() = shape().replace(Regex(" off=-?\\d+"), "")

    // The fingerprints match concatenation pieces by prefix or with CONTAINS (patcher 2.0 compares
    // raw `strings` with the whole constant), so the test finds the methods the same way.
    fun Method.hasStringStartingWith(prefix: String): Boolean = strings().any { it.startsWith(prefix) }

    fun Method.hasStringContaining(part: String): Boolean = strings().any { part in it }

    fun Method.calls(definingClass: String, name: String): Boolean = instructions().any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == definingClass && ref.name == name
    }

    fun ClassDef.referencesString(value: String): Boolean = methods.any { value in it.strings() }

    /** The static field of enum constant [name]: the patch's own scan, run over the emitted `<clinit>`. */
    fun ClassDef.enumConstantField(name: String): FieldReference? {
        val insns = methods.singleOrNull { it.name == "<clinit>" }?.instructions() ?: return null
        return findEnumConstantField(type, insns, name)
    }

    /** What a helper answer block is: the forced value name and the Patch settings gate id, if any. */
    fun List<Instruction>.forcedAnswer(target: Int, stock: Int?): Pair<String, String?> {
        var at = target
        var gate: String? = null
        val first = (this[at] as? ReferenceInstruction)?.reference as? StringReference
        // A gate is: const-string v1, "<id>"; invoke-static/range isEnabled; move-result v1; if-eqz v1 -> stock.
        if (this[at].opcode == Opcode.CONST_STRING && first != null && first.string.isNotEmpty()) {
            gate = first.string
            val call = (this[at + 1] as? ReferenceInstruction)?.reference as? MethodReference
            assertTrue(
                this[at + 1].opcode == Opcode.INVOKE_STATIC_RANGE && call?.definingClass == HEVAL_SETTINGS &&
                    call.name == "isEnabled" && (this[at + 1] as RegisterRangeInstruction).registerCount == 1 &&
                    this[at + 2].opcode == Opcode.MOVE_RESULT && this[at + 3].opcode == Opcode.IF_EQZ,
                "the gate for \"$gate\" is not isEnabled + if-eqz",
            )
            assertEquals(
                stock, indexOfInstruction(branchTarget(at + 3)),
                "the gate for \"$gate\" does not fall back to the stock path",
            )
            at += 4
        }
        val answerRef = (this[at] as? ReferenceInstruction)?.reference
        val forced = when {
            answerRef is FieldReference && answerRef.definingClass == "Ljava/lang/Boolean;" -> answerRef.name
            answerRef is StringReference && answerRef.string.isEmpty() -> "EMPTY_STRING"
            answerRef is MethodReference && answerRef.definingClass == "Ljava/util/Collections;" &&
                answerRef.name == "emptyList" -> "EMPTY_LIST"
            else -> "${this[at].opcode} $answerRef"
        }
        return forced to gate
    }

    /** Opcode, registers, reference, literal and branch offset of an instruction: the stock-body comparison key. */
    fun Instruction.shape(): String = buildString {
        append(opcode)
        (this@shape as? OneRegisterInstruction)?.let { append(" A=${it.registerA}") }
        (this@shape as? TwoRegisterInstruction)?.let { append(" B=${it.registerB}") }
        (this@shape as? ThreeRegisterInstruction)?.let { append(" C=${it.registerC}") }
        if (this@shape is FiveRegisterInstruction || this@shape is RegisterRangeInstruction) append(" args=${argumentRegisters()}")
        (this@shape as? NarrowLiteralInstruction)?.let { append(" lit=${it.narrowLiteral}") }
        (this@shape as? OffsetInstruction)?.let { append(" off=${it.codeOffset}") }
        (this@shape as? ReferenceInstruction)?.let { append(" ref=${ReferenceUtil.getReferenceString(it.reference)}") }
    }

    fun List<Instruction>.indexOfInstruction(instruction: Instruction?): Int? =
        indexOfFirst { it === instruction }.takeIf { it >= 0 }

    /** The instruction an if-* at [index] jumps to. */
    fun List<Instruction>.branchTarget(index: Int): Instruction? {
        val addresses = runningFold(0) { address, insn -> address + insn.codeUnits }
        val target = addresses[index] + (this[index] as OffsetInstruction).codeOffset
        return getOrNull(addresses.indexOf(target))
    }

    /**
     * True when the constructor starts, for each of [registers], with `invoke-static/range {pN}` of
     * the class's `morpheHevalStrip(ArrayList)ArrayList` and `move-result-object pN`.
     */
    fun Method.startsWithStripHelper(registers: List<Int>): Boolean {
        val insns = instructions()
        return registers.withIndex().all { (i, register) ->
            val call = insns.getOrNull(2 * i)
            val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
            val result = insns.getOrNull(2 * i + 1)
            call?.opcode == Opcode.INVOKE_STATIC_RANGE && (call as RegisterRangeInstruction).startRegister == register &&
                call.registerCount == 1 && ref?.definingClass == definingClass && ref.name == "morpheHevalStrip" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf(ARRAY_LIST) && ref.returnType == ARRAY_LIST &&
                result?.opcode == Opcode.MOVE_RESULT_OBJECT && (result as OneRegisterInstruction).registerA == register
        }
    }

    /** morpheHevalStrip: gate on hide_betting; on = new empty ArrayList, off = the argument. */
    fun assertStripHelper(cls: ClassDef) {
        val helper = cls.methods.single { it.name == "morpheHevalStrip" }
        val insns = helper.instructions()
        val gate = (insns[0] as? ReferenceInstruction)?.reference as? StringReference
        assertTrue(
            helper.params() == listOf(ARRAY_LIST) && helper.returnType == ARRAY_LIST &&
                AccessFlags.STATIC.isSet(helper.accessFlags) && insns[0].opcode == Opcode.CONST_STRING &&
                gate?.string == "flashscore.hide_betting" && insns[3].opcode == Opcode.IF_EQZ &&
                insns[4].opcode == Opcode.NEW_INSTANCE &&
                ((insns[4] as ReferenceInstruction).reference as TypeReference).type == ARRAY_LIST &&
                insns[6].opcode == Opcode.RETURN_OBJECT && insns[7].opcode == Opcode.RETURN_OBJECT &&
                (insns[7] as OneRegisterInstruction).registerA == helper.implementation!!.registerCount - 1,
            "${cls.type}.morpheHevalStrip is not the hide_betting ArrayList helper: ${insns.map { it.opcode }}",
        )
    }

    /** The registers an invoke passes, in order (receiver first for non-static calls). */
    fun Instruction.argumentRegisters(): List<Int> = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        else -> emptyList()
    }

    /** The register of each declared parameter of the invoked [ref] (wide types take two registers). */
    fun Instruction.parameterRegisters(ref: MethodReference): List<Int> {
        val registers = argumentRegisters()
        var next = if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) 0 else 1
        return ref.parameterTypes.map { type ->
            val register = registers.getOrElse(next) { -1 }
            next += if (type.toString() == "J" || type.toString() == "D") 2 else 1
            register
        }
    }

    /** The index of the last instruction before [index] that writes [register], or -1 (straight-line scan). */
    fun List<Instruction>.lastWriteBefore(index: Int, register: Int): Int =
        (index - 1 downTo 0).firstOrNull { i ->
            val insn = this[i]
            insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == register
        } ?: -1

    /** The unpatched classes, read straight from the APK's dex files. */
}

/** Every Patch settings row added since 2026-12-24. */
internal val FLASHSCORE_OPT_IN_FEATURES = listOf(
    HIDE_FINISHED, START_TIMES, HIDE_COMPETITION_NAMES, FLASHSCORE_QUIET_HOURS, TIME_12_HOUR, COPY_MATCH, ADD_TO_CALENDAR, HIDE_LINEUP_RATINGS,
    SEPARATE_ALERT_TYPES, HIDE_NEWS_WORDS,
) + HIDE_COMPETITION_TYPES + COUNTRY_FEATURES + FLASHSCORE_DATE_ORDER_FEATURES

import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.truecaller.layout.CALL_LOG_TIME
import app.template.patches.truecaller.layout.CALL_LOG_TIME_HELPER
import app.template.patches.truecaller.layout.CALL_TO_STRING
import app.template.patches.truecaller.layout.GROUP_CALLS_FEATURES
import app.template.patches.truecaller.layout.GROUP_CALLS_HELPER
import app.template.patches.truecaller.layout.GROUP_CALLS_NONE
import app.template.patches.truecaller.layout.GROUP_CALLS_PERSON
import app.template.patches.truecaller.layout.GROUP_CALLS_PERSON_DAY
import app.template.patches.truecaller.layout.MERGED_INTO
import app.template.patches.truecaller.layout.MERGED_ROW_TO_STRING
import app.template.patches.truecaller.misc.blocking.BLOCKING_MODEL
import app.template.patches.truecaller.misc.blocking.BLOCK_PATTERNS
import app.template.patches.truecaller.misc.blocking.BLOCK_PATTERNS_HELPER
import app.template.patches.truecaller.misc.privacy.RECENTS_PREVIEW
import app.template.patches.truecaller.misc.privacy.TRUECALLER_APPLICATION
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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val STRING = "Ljava/lang/String;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val CONTEXT = "Landroid/content/Context;"

/**
 * Focused test of "Block number patterns" and "Show the time on older calls" on Truecaller 26.49.9. The number series step
 * of the blocking engine passes its result through a helper that only adds a match to an empty result, and both callers
 * still leave before that step when the caller is a contact. The call log row builder asks a helper for its time text, which
 * passes the stock text through the extension. "Group calls" picks the grouper where the app does and makes one row per
 * call in a helper, and "Hide in recent apps" starts with the application.
 */
class TruecallerCallsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.register(): Int = (this as OneRegisterInstruction).registerA

    private fun Instruction.arguments(): List<Int> = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        else -> error("$opcode is no call")
    }

    private fun Instruction.shape(): String = buildString {
        append(opcode.name.removeSuffix("/jumbo")) // a larger string table can need the wide form
        if (this@shape is ReferenceInstruction) append(' ').append(reference.toString())
        if (this@shape is NarrowLiteralInstruction) append(' ').append(narrowLiteral)
        if (this@shape is OneRegisterInstruction) append(" v").append(registerA)
        if (this@shape is TwoRegisterInstruction) append(" v").append(registerB)
        if (this@shape is FiveRegisterInstruction || this@shape is RegisterRangeInstruction) append(' ').append(arguments())
    }

    /** Index of the instruction the branch at [from] jumps to, from code-unit offsets. */
    private fun List<Instruction>.branchTarget(from: Int): Int {
        val starts = runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        return starts.indexOf(starts[from] + (this[from] as OffsetInstruction).codeOffset)
            .also { assertTrue(it >= 0, "the branch at $from lands inside an instruction") }
    }

    private fun List<Instruction>.branches(): List<Int> = indices.filter { this[it] is OffsetInstruction }

    @Test
    fun `Patterns block after contacts and older calls show their time`() {
        val root = repoRoot()
        val apk = File(root, "apks/truecaller/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.truecaller",
            version = "26.49.9",
            patchNames = setOf("Block number patterns", "Show the time on older calls", "Group calls", "Hide in recent apps"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        for (type in listOf(BLOCK_PATTERNS, CALL_LOG_TIME, RECENTS_PREVIEW, HEVAL_SETTINGS_CLASS)) {
            assertEquals(1, classes.count { it.type == type }, "$type in the patched APK")
        }
        assertBlockPatterns(classes)
        assertCallLogTime(classes)
        assertGroupCalls(classes)
        assertHideInRecents(classes)
    }

    private fun assertBlockPatterns(classes: List<ClassDef>) {
        // 1. The number series step, found the way the patch does.
        val series = classes.flatMap { it.methods }.single { m ->
            m.returnType == ARRAY_LIST && m.params() == listOf("I", STRING, STRING, "Ljava/util/List;") &&
                m.instructions().any { it.fieldRef()?.let { f -> f.definingClass == "$BLOCKING_MODEL/ActionSource;" && f.name == "BLACKLISTED_WILDCARD" } == true }
        }
        val engine = classes.single { it.type == series.definingClass }
        val stock = (StockMethods.find(series) ?: error("stock series step not found")).instructions()
        val patched = series.instructions()

        // 2. Three instructions before the one return; the rest is stock and both ways to the return run them.
        val end = stock.indices.single { stock[it].opcode == Opcode.RETURN_OBJECT }
        val result = stock[end].register()
        assertEquals(stock.size + 3, patched.size, "three instructions inserted")
        assertEquals(stock.map { it.shape() }, (patched.take(end) + patched.drop(end + 3)).map { it.shape() }, "the stock step changed")
        val self = series.implementation!!.registerCount - 5 // this, int, String, String, List
        assertEquals(Opcode.MOVE_OBJECT_FROM16, patched[end].opcode, "matches are not copied")
        assertEquals(self + 4, patched[end].register(), "matches do not go to the last parameter")
        assertEquals(result, (patched[end] as TwoRegisterInstruction).registerB, "another register is copied")
        assertEquals(Opcode.INVOKE_STATIC_RANGE, patched[end + 1].opcode, "helper call")
        assertEquals((self..self + 4).toList(), patched[end + 1].arguments(), "helper arguments")
        val helperCall = patched[end + 1].methodRef()!!
        assertEquals("${engine.type}->$BLOCK_PATTERNS_HELPER(${engine.type}I$STRING$STRING$ARRAY_LIST)$ARRAY_LIST", helperCall.toString(), "helper")
        assertEquals(Opcode.MOVE_RESULT_OBJECT, patched[end + 2].opcode, "helper result")
        assertEquals(result, patched[end + 2].register(), "helper result register")
        val toReturn = stock.branches().filter { stock.branchTarget(it) == end }
        assertTrue(toReturn.isNotEmpty(), "the rule loop no longer branches to the return")
        toReturn.forEach { assertEquals(end, patched.branchTarget(it), "the branch at $it skips the helper") }

        // 3. The helper: a stock match or no pattern match returns the list untouched, else one FilterMatch is added.
        val helper = engine.methods.single { it.name == BLOCK_PATTERNS_HELPER }
        val h = helper.instructions()
        val p0 = helper.implementation!!.registerCount - 5
        val last = h.lastIndex
        assertTrue(h[last].opcode == Opcode.RETURN_OBJECT && h[last].register() == p0 + 4, "the helper does not return its list")
        assertEquals(1, h.count { it.opcode == Opcode.RETURN_OBJECT }, "helper returns")
        assertEquals("$ARRAY_LIST->isEmpty()Z", h[0].methodRef().toString(), "the helper does not look at the stock matches first")
        assertEquals(listOf(p0 + 4), h[0].arguments(), "isEmpty argument")
        assertTrue(h[2].opcode == Opcode.IF_EQZ && h[2].register() == h[1].register(), "no branch on the stock matches")
        val ask = h.indices.single { h[it].methodRef()?.definingClass == BLOCK_PATTERNS }
        assertEquals("$BLOCK_PATTERNS->blocks(Ljava/lang/Object;$STRING$STRING)Z", h[ask].methodRef().toString(), "extension call")
        val (util, number, other) = h[ask].arguments()
        val source = h.subList(0, ask)
        val utilField = source.single { it.opcode == Opcode.IGET_OBJECT }
        assertEquals("Lcom/google/i18n/phonenumbers/PhoneNumberUtil;", utilField.fieldRef()!!.type, "first argument")
        assertEquals(util to p0, (utilField as TwoRegisterInstruction).let { it.registerA to it.registerB }, "PhoneNumberUtil registers")
        assertEquals(listOf(number to p0 + 2, other to p0 + 3), source.filter { it.opcode == Opcode.MOVE_OBJECT_FROM16 }
            .map { (it as TwoRegisterInstruction).registerA to it.registerB }, "number registers")
        assertTrue(h[ask + 2].opcode == Opcode.IF_EQZ && h[ask + 2].register() == h[ask + 1].register(), "no branch on the answer")
        assertEquals(listOf(2, ask + 2), h.branches(), "helper branches")
        h.branches().forEach { assertEquals(last, h.branchTarget(it), "the branch at $it does not leave the list as it is") }
        val init = h.indices.single { h[it].methodRef()?.name == "<init>" }
        assertEquals("$BLOCKING_MODEL/FilterMatch;", h[init].methodRef()!!.definingClass, "match type")
        assertEquals((0..13).toList(), h[init].arguments(), "match arguments")
        assertEquals(
            listOf(3 to "FILTER_BLACKLISTED", 4 to "BLACKLISTED_WILDCARD", 5 to "PRIVATE", 7 to "NONE_NEEDED", 9 to "CONTAIN"),
            h.filter { it.opcode == Opcode.SGET_OBJECT }.map { it.register() to it.fieldRef()!!.name }, "match constants",
        )
        assertEquals(-1L, (h.single { it.opcode == Opcode.CONST_WIDE_16 } as WideLiteralInstruction).wideLiteral, "match id")
        assertEquals(listOf(6, 8, 10, 11, 12, 13), h.filter { it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 0 }
            .map { it.register() }, "match without a label, count, category, time or flags")
        val add = h.indices.single { h[it].methodRef()?.name == "add" }
        assertEquals(listOf(1, 0), h[add].arguments(), "add arguments")
        assertTrue(add > init && (h[add - 1] as TwoRegisterInstruction).let { it.registerA == 1 && it.registerB == p0 + 4 }, "the match goes to another list")

        // 4. Both callers ask the lazy contact check before the series step, and a contact returns without reaching it.
        val callers = engine.methods.filter { m -> m.instructions().any { it.methodRef()?.let { c -> c.name == series.name && c.parameterTypes == series.parameterTypes && c.definingClass == engine.type } == true } }
        assertEquals(2, callers.size, "callers of the series step: ${callers.map { it.name }}")
        for (caller in callers) {
            val c = caller.instructions()
            val step = c.indexOfFirst { it.methodRef()?.let { r -> r.name == series.name && r.parameterTypes == series.parameterTypes && r.definingClass == engine.type } == true }
            val contact = c.indexOfFirst { it.methodRef()?.toString() == "Lkotlin/Lazy;->getValue()Ljava/lang/Object;" }
            assertTrue(contact in 0 until step, "${caller.name}: no contact check before the series step")
            val branch = (contact until step).first { c[it] is OffsetInstruction }
            assertTrue(branch - contact <= 5 && c.subList(contact, branch).any { it.methodRef()?.name == "booleanValue" }, "${caller.name}: contact branch")
            var at = when (c[branch].opcode) {
                Opcode.IF_EQZ -> branch + 1
                Opcode.IF_NEZ -> c.branchTarget(branch)
                else -> error("${caller.name}: contact check followed by ${c[branch].opcode}")
            }
            while (c[at].opcode != Opcode.RETURN_OBJECT) {
                assertTrue(c[at].opcode == Opcode.SGET_OBJECT, "${caller.name}: a contact runs ${c[at].shape()} before the return")
                at++
            }
        }
    }

    private fun assertCallLogTime(classes: List<ClassDef>) {
        val row = classes.single { cls ->
            cls.methods.any { m -> m.name == "toString" && m.instructions().any { it.stringRef()?.startsWith("CallLogHistoryEntryData(primaryHistoryEventId=") == true } }
        }.type
        val builder = classes.flatMap { it.methods }.single { m ->
            m.returnType == row && m.instructions().any { it.methodRef()?.name == CALL_LOG_TIME_HELPER }
        }
        val stock = (StockMethods.find(builder) ?: error("stock row builder not found")).instructions()
        val patched = builder.instructions()

        // 1. Only the target of the one time call changed, with the stock registers.
        val at = stock.indices.single {
            stock[it].opcode == Opcode.INVOKE_STATIC && stock[it].methodRef()!!.let { c -> c.returnType == STRING && c.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, "J") }
        }
        val stockCall = stock[at].methodRef()!!
        assertEquals(stock.size, patched.size, "row builder size")
        for (i in stock.indices) if (i != at) assertEquals(stock[i].shape(), patched[i].shape(), "row builder instruction $i")
        assertEquals(Opcode.INVOKE_STATIC, patched[at].opcode, "time call")
        assertEquals("${builder.definingClass}->$CALL_LOG_TIME_HELPER(${CONTEXT}J)$STRING", patched[at].methodRef().toString(), "time call target")
        assertEquals(stock[at].arguments(), patched[at].arguments(), "time call registers")

        // 2. The helper: stock text, then the extension with the same context and time plus that text.
        val helper = classes.single { it.type == builder.definingClass }.methods.single { it.name == CALL_LOG_TIME_HELPER }
        val h = helper.instructions()
        assertEquals(4, helper.implementation!!.registerCount, "helper registers")
        assertEquals(
            listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
            h.map { it.opcode }, "helper",
        )
        assertEquals(stockCall.toString(), h[0].methodRef().toString(), "the helper does not ask the stock method")
        assertEquals(listOf(1, 2, 3), h[0].arguments(), "stock call arguments")
        assertEquals("$CALL_LOG_TIME->withTime(${CONTEXT}J$STRING)$STRING", h[2].methodRef().toString(), "extension call")
        assertEquals(listOf(1, 2, 3, 0), h[2].arguments(), "extension arguments")
        assertEquals(listOf(0, 0, 0), listOf(h[1], h[3], h[4]).map { it.register() }, "helper result")

        // 3. The stock formatter's other caller is untouched.
        val others = classes.flatMap { it.methods }.filter { m -> m.name != CALL_LOG_TIME_HELPER && m.instructions().any { it.methodRef()?.toString() == stockCall.toString() } }
        assertEquals(1, others.size, "other callers of the stock time text: ${others.map { "${it.definingClass}->${it.name}" }}")
    }

    private fun assertGroupCalls(classes: List<ClassDef>) {
        // 1. One choice in Patch settings, all off.
        assertEquals(listOf(GROUP_CALLS_PERSON, GROUP_CALLS_PERSON_DAY, GROUP_CALLS_NONE), GROUP_CALLS_FEATURES.map { it.id }, "choices")
        assertTrue(GROUP_CALLS_FEATURES.all { !it.default && it.choice == "Group calls" }, "a choice is on by default")

        // 2. The loader asks the helper instead of the grouper, with the same registers. The rest is stock.
        fun printing(prefix: String) = classes.single { cls ->
            cls.methods.any { m -> m.name == "toString" && m.instructions().any { it.stringRef()?.startsWith(prefix) == true } }
        }.type
        val call = printing(CALL_TO_STRING)
        val row = printing(MERGED_ROW_TO_STRING)
        val loader = classes.flatMap { it.methods }.single { m -> m.instructions().any { it.stringRef() == MERGED_INTO } }
        val stock = (StockMethods.find(loader) ?: error("stock call log loader not found")).instructions()
        val patched = loader.instructions()
        assertEquals(stock.size, patched.size, "loader size")
        val at = stock.indices.single { stock[it].shape() != patched[it].shape() }
        val group = stock[at].methodRef()!!
        val grouper = group.definingClass
        assertEquals(Opcode.INVOKE_INTERFACE, stock[at].opcode, "grouper call")
        assertEquals(Opcode.INVOKE_STATIC, patched[at].opcode, "helper call")
        assertEquals(stock[at].arguments(), patched[at].arguments(), "helper arguments")
        assertEquals(
            "${loader.definingClass}->$GROUP_CALLS_HELPER($grouper${group.parameterTypes.joinToString("")})Ljava/lang/Object;",
            patched[at].methodRef().toString(), "helper",
        )

        // 3. The factory: two choices in front of its test, each jumping to a stock return.
        val factory = classes.flatMap { it.methods }.single { it.returnType == grouper && it.parameterTypes.isEmpty() && it.implementation != null }
        val before = (StockMethods.find(factory) ?: error("stock grouper factory not found")).instructions()
        val after = factory.instructions()
        val test = before.lastIndex - 2
        assertEquals(before.size + 8, after.size, "factory size")
        assertEquals(before.map { it.shape() }, (after.take(test) + after.drop(test + 8)).map { it.shape() }, "the stock factory changed")
        val free = after[test].register()
        val used = (test..before.lastIndex).flatMap { listOfNotNull(before[it].register(), (before[it] as? TwoRegisterInstruction)?.registerB) }
        assertTrue(free !in used, "v$free is read after the choices")
        fun created(index: Int): ClassDef {
            val register = before[index].register()
            val type = before.take(test).last { it.opcode == Opcode.NEW_INSTANCE && it.register() == register }.typeRef()
            return classes.single { it.type == type }
        }
        fun converters(cls: ClassDef): List<Method> = cls.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == row && it.params() == listOf(call)
        }
        for ((offset, id) in listOf(0 to GROUP_CALLS_PERSON, 4 to GROUP_CALLS_PERSON_DAY)) {
            val start = test + offset
            assertEquals(id, after[start].stringRef(), "choice")
            assertEquals("$HEVAL_SETTINGS_CLASS->isEnabled($STRING)Z", after[start + 1].methodRef().toString(), "$id check")
            assertEquals(listOf(free), after[start + 1].arguments(), "$id argument")
            assertEquals(listOf(Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ), after.subList(start, start + 4).map { it.opcode }
                .map { if (it == Opcode.CONST_STRING_JUMBO) Opcode.CONST_STRING else it }, id)
            assertEquals(listOf(free, free, free), listOf(0, 2, 3).map { after[start + it].register() }, "$id registers")
            val target = after.branchTarget(start + 3)
            assertEquals(Opcode.RETURN_OBJECT, after[target].opcode, "$id target")
            assertEquals(if (id == GROUP_CALLS_PERSON_DAY) 1 else 0, converters(created(target - 8)).size, "$id returns the wrong grouper")
        }

        // 4. The helper: the stock grouper while "no grouping" is off, else one stock-made row for each different call.
        val helper = classes.single { it.type == loader.definingClass }.methods.single { it.name == GROUP_CALLS_HELPER }
        val h = helper.instructions()
        assertEquals(9, helper.implementation!!.registerCount, "helper registers")
        assertEquals(GROUP_CALLS_NONE, h[0].stringRef(), "helper choice")
        assertEquals("$HEVAL_SETTINGS_CLASS->isEnabled($STRING)Z", h[1].methodRef().toString(), "helper check")
        assertEquals(Opcode.IF_NEZ, h[3].opcode, "helper branch")
        assertEquals(group.toString(), h[4].methodRef().toString(), "the helper does not ask the stock grouper")
        assertEquals(Opcode.INVOKE_INTERFACE to listOf(6, 7, 8), h[4].opcode to h[4].arguments(), "grouper arguments")
        assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), h.subList(5, 7).map { it.opcode }, "the stock answer")
        assertEquals(h[5].register(), h[6].register(), "the stock answer")
        assertEquals(7, h.branchTarget(3), "no grouping")
        assertEquals(listOf(7), h.single { it.methodRef()?.name == "iterator" }.arguments(), "the loaded calls")
        val id = h.indices.single { h[it].opcode == Opcode.IGET_WIDE }
        assertEquals(call to "J", h[id].fieldRef()!!.let { it.definingClass to it.type }, "call id")
        val seen = h.indices.single { h[it].methodRef()?.toString() == "Ljava/util/HashSet;->add(Ljava/lang/Object;)Z" }
        val next = h.indices.single { h[it].methodRef()?.name == "hasNext" }
        assertTrue(h[seen + 2].opcode == Opcode.IF_EQZ && h.branchTarget(seen + 2) == next, "a call seen before is not left out")
        val convert = h.indices.single { h[it].methodRef()?.returnType == row }
        val toRow = h[convert].methodRef()!!
        assertTrue(convert > seen + 2, "the row is made before the check")
        assertEquals(1, converters(classes.single { it.type == toRow.definingClass }).count { it.name == toRow.name }, "row method")
        val add = h.indices.single { h[it].methodRef()?.toString() == "$ARRAY_LIST->add(Ljava/lang/Object;)Z" }
        assertEquals(listOf(h.last().register(), h[convert + 1].register()), h[add].arguments(), "the row goes to another list")
        assertEquals(next, h.branchTarget(add + 1), "the loop does not go on")
        assertEquals(h.lastIndex, h.branchTarget(next + 2), "the end of the loop")
        assertEquals(Opcode.RETURN_OBJECT, h.last().opcode, "the helper returns no list")
    }

    private fun assertHideInRecents(classes: List<ClassDef>) {
        val onCreate = classes.single { it.type == TRUECALLER_APPLICATION }.methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        val stock = (StockMethods.find(onCreate) ?: error("stock TruecallerApp.onCreate not found")).instructions()
        val patched = onCreate.instructions()
        assertEquals(stock.map { it.shape() }, patched.drop(1).map { it.shape() }, "the stock onCreate changed")
        assertEquals("$RECENTS_PREVIEW->install(Landroid/app/Application;)V", patched[0].methodRef().toString(), "extension call")
        assertEquals(listOf(onCreate.implementation!!.registerCount - 1), patched[0].arguments(), "the application is not passed")
        // D8 moves the API 33 call into a method of its own ("...ApiModelOutline..."), which only our class calls.
        val makers = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.name == "setRecentsScreenshotEnabled" } }
        val (outlines, direct) = makers.partition { "ApiModelOutline" in it.definingClass }
        val moved = outlines.map { it.toString() }.toSet()
        val told = (direct + classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.toString() in moved } })
            .map { it.definingClass }.distinct()
        assertEquals(listOf(RECENTS_PREVIEW), told, "Android is told somewhere else")
    }
}

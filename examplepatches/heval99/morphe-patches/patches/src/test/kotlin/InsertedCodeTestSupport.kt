import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.reandroid.arsc.chunk.TableBlock
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.w3c.dom.Element
import java.io.File
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

internal fun Instruction.registerOf() = (this as OneRegisterInstruction).registerA

/** The one method with code that matches [predicate]. */
internal fun List<ClassDef>.theMethod(label: String, predicate: (Method) -> Boolean): Method =
    flatMap { it.methods }.filter { it.implementation != null && predicate(it) }.let {
        assertEquals(1, it.size, "$label: ${it.map { m -> "${m.definingClass}->${m.name}" }}")
        it.single()
    }

internal fun stockOf(method: Method): Method =
    StockMethods.find(method) ?: error("no stock method for ${method.definingClass}->${method.name}")

/**
 * [patched] is its stock method plus [inserted] (stock index to the new lines in front of it), registers included.
 * With [takesJumps] a jump to that stock instruction now runs the new lines first; without, none may exist.
 */
internal fun assertInserted(label: String, patched: Method, inserted: Map<Int, List<String>>, takesJumps: Boolean = true) {
    val stock = stockOf(patched)
    val expected = stock.code().flatMapIndexed { i, line -> inserted[i].orEmpty() + line }
    assertEquals(expected, patched.code(), "$label: more or less than the expected lines changed")
    var shift = 0
    for ((index, lines) in inserted.toSortedMap()) {
        val before = branchesTo(stock.instructions(), index).size
        val insns = patched.instructions()
        val own = index + shift until index + shift + lines.size // the new lines may skip the rest of themselves
        assertEquals(0, branchesTo(insns, index + shift + lines.size).count { it !in own }, "$label: a jump skips the lines in front of stock instruction $index")
        assertEquals(if (takesJumps) before else 0, branchesTo(insns, index + shift).size, "$label: jumps to stock instruction $index")
        shift += lines.size
    }
}

/** [patched] is its stock method without the instructions at [removed] (stock indices). */
internal fun assertRemoved(label: String, patched: Method, removed: Set<Int>) = assertEquals(
    stockOf(patched).code().filterIndexed { i, _ -> i !in removed }, patched.code(), "$label: more or less than the expected lines went",
)

/** [method] answers false (or 0) before any stock code runs, and the stock code is all still there. */
internal fun assertAnswersFalse(label: String, method: Method) {
    assertForcedBoolean(method, false, label)
    assertEquals(stockOf(method).code(), method.code().drop(2), "$label: the stock code changed")
}

/** The elements of one decoded resource file, in document order. */
internal fun decodedViews(workDir: File, folder: String, name: String): List<Element> {
    val file = workDir.walkTopDown().singleOrNull { it.name == name && it.parentFile.name == folder } ?: error("res/$folder/$name was not decoded once under $workDir")
    val all = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getElementsByTagName("*")
    return (0 until all.length).map { all.item(it) as Element }
}

internal fun Element.idName(): String = getAttribute("android:id").substringAfter('/')

/** A bottom bar menu still holds every tab in stock order, and exactly the [hidden] ones are invisible. */
internal fun assertHiddenMenuItems(workDir: File, menu: String, tabs: List<String>, hidden: Set<String>) {
    val items = decodedViews(workDir, "menu", menu).filter { it.tagName == "item" }
    assertEquals(tabs, items.map { it.idName() }, "$menu: the tabs")
    assertEquals(hidden, items.filter { it.getAttribute("android:visible") == "false" }.map { it.idName() }.toSet(), "$menu: the hidden tabs")
}

/** [apk]'s resource table. */
internal fun resourceTable(apk: File): TableBlock =
    ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }

/** The raw data of [type]/[name], one per configuration. */
internal fun TableBlock.rawValues(type: String, name: String): List<Int> =
    (getLocalResource(type, name) ?: error("$type/$name is not in resources.arsc")).mapNotNull { it?.resValue?.data }

/** The strings of array/[name] (literal items), of the one configuration it exists in. */
internal fun TableBlock.arrayItems(name: String): List<String> {
    val entry = (getLocalResource("array", name) ?: error("array/$name is not in resources.arsc")).mapNotNull { it }.single()
    return entry.resValueMapArray.iterator().asSequence().map { it.dataAsPoolString.get() }.toList()
}

/**
 * The player's check of the remote player_keep_screen_on value (Castbox and Podcast Republic, one code base): the field
 * that keeps "enable" is false by the time it is tested, and nothing else changed.
 */
internal fun assertKeepScreenOnOff(label: String, method: Method) {
    val stock = stockOf(method).instructions()
    val key = stock.indices.single { stock[it].stringRef() == "player_keep_screen_on" }
    val enable = (key until stock.size).first { stock[it].stringRef() == "enable" }
    val field = stock[(enable until stock.size).first { stock[it].opcode == Opcode.IPUT_BOOLEAN }].fieldRef()!!
    val read = stock.indices.single { stock[it].opcode == Opcode.IGET_BOOLEAN && stock[it].fieldRef() == field }
    assertEquals(Opcode.IF_EQZ, stock[read + 1].opcode, "$label: the test of ${field.name}")
    // Off jumps past the flag and the receiver.
    val flag = (read until stock.size).first { stock[it].code().endsWith("Landroid/view/Window;->addFlags(I)V") }
    val receiver = (read until stock.size).first { "->registerReceiver(" in stock[it].code() }
    assertTrue(branchTargetOf(stock, read + 1) > maxOf(flag, receiver), "$label: off does not skip the flag and the receiver")
    val (value, self) = (stock[read] as TwoRegisterInstruction).let { it.registerA to it.registerB }
    assertInserted(label, method, mapOf(read to listOf("const/4 v$value #0", "iput-boolean v$value v$self $field")))
}

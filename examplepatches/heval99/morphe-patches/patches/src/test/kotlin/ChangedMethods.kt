import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import org.junit.jupiter.api.Assertions.assertTrue

/** A method of the app that differs from the stock app; [stock] is null when a patch added it. */
internal class ChangedMethod(val method: Method, val stock: Method?) {
    val name = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

    /** The instructions no stock instruction stands for, as runs of indices into the patched method. */
    val inserted: List<IntRange> by lazy {
        val own = lines(method)
        val old = stock?.let(::lines).orEmpty().map { it.second }
        val kept = commonLines(old, own.map { it.second })
        val new = own.indices.filterNot { it in kept }.map { own[it].first }
        new.fold(mutableListOf<IntRange>()) { runs, i ->
            if (runs.lastOrNull()?.last == i - 1) runs[runs.lastIndex] = runs.last().first..i else runs += i..i
            runs
        }
    }
}

/** (index, text) of every instruction but the alignment nops in front of payloads. */
private fun lines(method: Method): List<Pair<Int, String>> {
    val insns = method.instructions()
    return insns.indices.filter { insns[it].opcode != Opcode.NOP || insns.getOrNull(it + 1)?.opcode?.name?.endsWith("-payload") != true }
        .map { it to insns[it].code() }
}

/** The positions in [new] of a longest common subsequence with [old]. */
private fun commonLines(old: List<String>, new: List<String>): Set<Int> {
    var start = 0
    while (start < old.size && start < new.size && old[start] == new[start]) start++
    var end = 0
    while (end < old.size - start && end < new.size - start && old[old.size - 1 - end] == new[new.size - 1 - end]) end++
    val numbers = HashMap<String, Int>()
    fun numbered(lines: List<String>) = IntArray(lines.size) { numbers.getOrPut(lines[it]) { numbers.size } }
    val kept = ((0 until start) + (new.size - end until new.size)).toMutableSet()
    commonNumbers(numbered(old.subList(start, old.size - end)), numbered(new.subList(start, new.size - end)), start, kept)
    return kept
}

/** Adds [at] + each position in [b] of a longest common subsequence with [a] to [kept]. */
private fun commonNumbers(a: IntArray, b: IntArray, at: Int, kept: MutableSet<Int>) {
    if (a.isEmpty() || b.isEmpty()) return
    if (a.size > 1 && a.size.toLong() * b.size > LARGEST_TABLE) {
        // Two halves of [a], each with its best part of [b] (Hirschberg): the table of a method of 30,000 instructions needs 3.6 GB.
        val half = a.size / 2
        val before = commonLengths(a.copyOfRange(0, half), b)
        val after = commonLengths(a.copyOfRange(half, a.size).reversedArray(), b.reversedArray())
        val cut = (0..b.size).maxBy { before[it] + after[b.size - it] }
        commonNumbers(a.copyOfRange(0, half), b.copyOfRange(0, cut), at, kept)
        commonNumbers(a.copyOfRange(half, a.size), b.copyOfRange(cut, b.size), at + cut, kept)
        return
    }
    val length = Array(a.size + 1) { IntArray(b.size + 1) }
    for (i in a.indices.reversed()) for (j in b.indices.reversed()) {
        length[i][j] = if (a[i] == b[j]) length[i + 1][j + 1] + 1 else maxOf(length[i + 1][j], length[i][j + 1])
    }
    var i = 0
    var j = 0
    while (i < a.size && j < b.size) when {
        a[i] == b[j] -> { kept += at + j; i++; j++ }
        length[i + 1][j] >= length[i][j + 1] -> i++
        else -> j++
    }
}

private const val LARGEST_TABLE = 4_000_000L

/** For every n, the length of the longest common subsequence of [a] and the first n of [b]. */
private fun commonLengths(a: IntArray, b: IntArray): IntArray {
    var row = IntArray(b.size + 1)
    var next = IntArray(b.size + 1)
    for (x in a) {
        for (j in b.indices) next[j + 1] = if (x == b[j]) row[j] + 1 else maxOf(row[j + 1], next[j])
        row = next.also { next = row }
    }
    return row
}

/**
 * Every method of the app itself whose code a patch run changed or added; our extensions have their own tests. The patcher
 * writes the classes it changed to dex files of their own, behind the stock ones, so only those are compared. That ends
 * when it writes every dex file ([allDexesWritten]): a stock one that lost all its classes is gone then, and a new one has
 * its name. A dex file with the bytes of a stock one is never compared.
 */
internal fun changedMethods(stock: List<ClassDef>, patched: List<ClassDef>, allDexesWritten: Boolean = false): List<ChangedMethod> {
    fun changedIn(isCompared: (SmokeDexFile) -> Boolean): List<ChangedMethod> {
        val answers = java.util.IdentityHashMap<SmokeDexFile, Boolean>()
        return changedMethodsOf(stock, patched.filter { ((it as? DexBackedClassDef)?.dexFile as? SmokeDexFile)?.let { dex -> answers.getOrPut(dex) { isCompared(dex) } } ?: true })
    }
    fun isNew(dex: SmokeDexFile) = StockApk.same(dex.bytes) == null
    if (allDexesWritten) return changedIn(::isNew)
    val changed = changedIn { !StockApk.hasDex(it.name) }
    // Nothing at all: either true, or the names say nothing and every check on the changed code would pass in silence.
    if (changed.isEmpty()) changedIn(::isNew).let { unseen ->
        assertTrue(unseen.isEmpty(), "${unseen.size} changed methods are in dex files with a stock name, e.g. ${unseen.take(3).map { it.name }}")
    }
    return changed
}

private fun changedMethodsOf(stock: List<ClassDef>, compared: List<ClassDef>): List<ChangedMethod> {
    val stockByType = stock.associateBy { it.type }
    return compared
        .filterNot { it.type.startsWith("Lapp/template/extension/") }
        .parallelStream().map { cls ->
            val before = stockByType[cls.type]?.methods?.associateBy { it.key() }.orEmpty()
            cls.methods.filter { it.implementation != null }.map { ChangedMethod(it, before[it.key()]) }
                .filter { it.stock == null || it.stock.code() != it.method.code() }
                .onEach { it.inserted }
        }.toList().flatten()
}

private fun Method.key() = name + parameterTypes.joinToString("", "(", ")") + returnType

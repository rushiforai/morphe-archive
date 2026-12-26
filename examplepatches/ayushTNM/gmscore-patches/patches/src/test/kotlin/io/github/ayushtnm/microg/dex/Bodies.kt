package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import io.github.ayushtnm.microg.dex.CodeSites as Release

/**
 * Expected output token streams, derived in the tests from the decoded input tokens and the contract maps
 * alone (never from production edits or patched output). A body is the parsed token listing of [methodTokens]:
 * header lines, instructions with symbolic targets, try ranges and debug events by instruction index.
 */
internal class Body(
    val header: List<String>,
    val registers: Int,
    val ins: Int,
    val lines: List<Pair<String, Int?>>,
    val tries: List<Triple<Int, Int, List<Pair<String, Int>>>>,
    val debug: List<Pair<Int, String>>,
) {
    companion object {
        private val INSTRUCTION = Regex("^(\\d+) (.*?)(?: ->(\\d+))?$")
        private val TRY = Regex("^try \\[(\\d+),(\\d+)\\)(.*)$")

        fun of(method: Method): Body = parse(methodTokens(method))

        fun parse(tokens: List<String>): Body {
            val header = tokens.takeWhile { !it.startsWith("registers ") }
            val shape = tokens[header.size].split(" ")
            val lines = ArrayList<Pair<String, Int?>>()
            val tries = ArrayList<Triple<Int, Int, List<Pair<String, Int>>>>()
            val debug = ArrayList<Pair<Int, String>>()
            tokens.drop(header.size + 1).forEach { token ->
                when {
                    token.startsWith("try ") -> {
                        val match = TRY.matchEntire(token)!!
                        val handlers =
                            match.groupValues[3].trim().split(" ").filter { it.isNotEmpty() }.map {
                                it.substringBeforeLast("->") to it.substringAfterLast("->").toInt()
                            }
                        tries += Triple(match.groupValues[1].toInt(), match.groupValues[2].toInt(), handlers)
                    }
                    token.startsWith("debug ") -> debug += token.split(" ")[1].toInt() to token.substringAfter(" ").substringAfter(" ")
                    else -> {
                        val match = INSTRUCTION.matchEntire(token)!!
                        check(match.groupValues[1].toInt() == lines.size)
                        lines += match.groupValues[2] to match.groupValues[3].takeIf { it.isNotEmpty() }?.toInt()
                    }
                }
            }
            return Body(header, shape[1].toInt(), shape[3].toInt(), lines, tries, debug)
        }
    }
}

/** A reference to an input instruction (by input index, the end included) or to a new slot. */
internal sealed interface Ref {
    data class In(val index: Int) : Ref

    class New : Ref
}

/**
 * Composes the expected output of a map from an input [Body]. Replacements keep the debug events of their slot
 * unless [keepDebug] is false; deletions drop them; insertions go before the original instruction, whose
 * labels and debug events stay with it.
 */
internal class Composer(
    private val input: Body,
) {
    private class Slot(
        val origin: Int?,
        var text: String,
        var target: Ref?,
        var keepDebug: Boolean,
        val self: Ref,
    )

    private val slots: MutableList<Slot> =
        input.lines.mapIndexed { index, (text, target) -> Slot(index, text, target?.let { Ref.In(it) }, true, Ref.In(index)) }
            .toMutableList()
    private val tries: MutableList<Triple<Ref, Ref, List<Pair<String, Ref>>>> =
        input.tries.map { (start, end, handlers) -> Triple<Ref, Ref, List<Pair<String, Ref>>>(Ref.In(start), Ref.In(end), handlers.map { it.first to Ref.In(it.second) }) }
            .toMutableList()

    private fun position(index: Int) = slots.indexOfFirst { it.origin == index }

    fun replace(
        index: Int,
        text: String,
        target: Ref? = null,
        keepDebug: Boolean = true,
    ) = apply {
        val slot = slots[position(index)]
        slot.text = text
        slot.target = target
        slot.keepDebug = keepDebug
    }

    fun nop(vararg indexes: Int) = apply { indexes.forEach { replace(it, "nop") } }

    fun nops(range: IntRange) = apply { range.forEach { replace(it, "nop") } }

    /** Inserts new slots before original [index] and returns their references. */
    fun insertBefore(
        index: Int,
        vararg lines: Pair<String, Ref?>,
    ): List<Ref> {
        val at = if (index == input.lines.size) slots.size else position(index)
        val refs = lines.map { Ref.New() }
        lines.forEachIndexed { offset, (text, target) -> slots.add(at + offset, Slot(null, text, target, false, refs[offset])) }
        return refs
    }

    /** Points the new slot [ref] at [target]. */
    fun retarget(
        ref: Ref,
        target: Ref,
    ) = apply { slots.single { it.self == ref }.target = target }

    fun delete(range: IntRange) = apply { range.forEach { index -> slots.removeAt(position(index)) } }

    fun append(vararg lines: Pair<String, Ref?>) = insertBefore(input.lines.size, *lines)

    fun addTry(
        start: Ref,
        end: Ref,
        type: String,
        handler: Ref,
    ) = apply { tries += Triple(start, end, listOf(type to handler)) }

    fun clearDebug() = apply { slots.forEach { it.keepDebug = false } }

    /** The output index of [ref]; the input end maps to the output end. */
    fun indexOf(ref: Ref): Int = when {
        ref is Ref.In && ref.index == input.lines.size -> slots.size
        else -> slots.indexOfFirst { it.self == ref || (ref is Ref.In && it.origin == ref.index) }.also { check(it >= 0) { "Unmapped $ref" } }
    }

    /** The expected canonical tokens, with [header] replacing the input header lines if given. */
    fun tokens(
        header: List<String> = input.header,
        registers: Int = input.registers,
        ins: Int = input.ins,
    ): List<String> {
        val tokens = ArrayList(header)
        tokens += "registers $registers ins $ins instructions ${slots.size}"
        slots.forEachIndexed { index, slot ->
            tokens += "$index ${slot.text}" + (slot.target?.let { " ->${indexOf(it)}" } ?: "")
        }
        tries.forEach { (start, end, handlers) ->
            tokens += "try [${indexOf(start)},${indexOf(end)})" + handlers.joinToString("") { " ${it.first}->${indexOf(it.second)}" }
        }
        input.debug.forEach { (index, text) ->
            if (index == input.lines.size) {
                tokens += "debug ${slots.size} $text"
            } else {
                val slot = slots.firstOrNull { it.origin == index }
                if (slot != null && slot.keepDebug) tokens += "debug ${slots.indexOf(slot)} $text"
            }
        }
        return tokens
    }
}

/** The site rows of a member that the ledger renames, as (input index, after) for loads. */
internal fun renames(
    type: String,
    member: String,
) = Release.SITES.filter { it.type == type && it.member == member && it.rename && it.kind == "const-string" && it !in Release.ERASED_SITES }
    .map { instructionIndex(it.locator) to it.after }

/** Applies the ledger renames of a member to its composer: the load keeps opcode and register, the value changes. */
internal fun Composer.renamed(
    body: Body,
    type: String,
    member: String,
) = apply {
    renames(type, member).forEach { (index, after) ->
        val text = body.lines[index].first
        replace(index, text.substringBefore(" \"") + " \"" + after + "\"")
    }
}

/** An annotation with its visibility, type and every element (name and value), compared element by element. */
internal fun annotationTokens(annotation: Annotation): String = "${annotation.visibility} ${annotation.type}" +
    annotation.elements.sortedBy { it.name }.joinToString(",", "(", ")") { it.name + "=" + valueText(it.value) }

/**
 * Class-level tokens (header, class annotations, fields with their annotations element by element) and the tokens of
 * every method that is not in [mapped]: [tokens] for classes with renamed sites, the plain tokens otherwise.
 */
internal fun classTokens(
    classDef: ClassDef,
    mapped: Set<Pair<String, String>>,
    tokens: (Method) -> List<String>,
): String {
    val lines = ArrayList<String>()
    lines += "class ${classDef.type} 0x${Integer.toHexString(classDef.accessFlags)} ${classDef.superclass} ${classDef.interfaces} ${classDef.sourceFile}"
    classDef.annotations.map(::annotationTokens).sorted().forEach { lines += it }
    classDef.fields.map { f -> "field ${f.name}:${f.type} 0x${Integer.toHexString(f.accessFlags)} ${f.initialValue?.let(::valueText)} " + f.annotations.map(::annotationTokens).sorted() }
        .sorted().forEach { lines += it }
    val renamed = Release.SITES.any { it.type == classDef.type && it.rename && it.kind != "constructed" }
    classDef.methods.sortedBy { memberKey(it) }.forEach { method ->
        val key = classDef.type to memberKey(method)
        if (key in mapped) return@forEach
        lines += "member ${memberKey(method)}"
        lines += if (renamed) tokens(method) else methodTokens(method)
    }
    return lines.joinToString("\n")
}

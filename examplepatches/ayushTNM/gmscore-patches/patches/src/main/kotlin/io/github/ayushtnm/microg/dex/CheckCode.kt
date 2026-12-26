package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import io.github.ayushtnm.microg.core.Namespace
import io.github.ayushtnm.microg.core.failure
import io.github.ayushtnm.microg.dex.CodeSites as Release

private const val STAGE = "dex"

/**
 * Checks every precondition of the DEX stage on [view] before anything is written, in contract order.
 * Counts come before values: the AuthManager tree-base load first, then the route classes and members,
 * the History unit, the Page parse region, the Page, View, Filters and Sharing units, the login-off
 * block, the W block, the GCM block, then every remaining site multiplicity and the logical source DEX
 * counts. Only then the full input fingerprints in order, the positional site values and split
 * admissibility, and last the consistency of the frozen tables with Namespace.
 *
 * @throws app.morphe.patcher.patch.PatchException `dex/site-count` with the expected and observed cardinality,
 * `dex/site-value` 1/0 or `dex/inventory` 1/0 for the first failed check.
 */
internal fun checkCode(view: CodeObservation) {
    checkCounts(view)
    checkFingerprints(view)
    checkValues(view)
    checkInventory()
}

private fun checkCounts(view: CodeObservation) {
    count(1, loads(view.methods(Release.AUTH_MANAGER, Release.AUTH_MANAGER_MEMBER), Release.TREE_BASE))

    // Route classes and members: History, the shared client once, Sharing.
    for ((type, member) in ROUTES) {
        count(1, view.classCount(type))
        count(1, view.methods(type, member).size)
    }
    count(1, windows(view.method(Release.HISTORY, Release.HISTORY_MEMBER)!!, Release.HISTORY_UNIT).size)
    val client = view.method(Release.CLIENT, Release.CLIENT_MEMBER)!!
    val regions = pageRegions(client)
    count(1, regions.size)
    val region = regions.single()
    count(1, windows(client, Release.PAGE_UNIT).count { it >= region.first && it + Release.PAGE_UNIT.size <= region.last + 1 })
    count(1, windows(client, Release.VIEW_UNIT).size)
    count(1, windows(client, Release.FILTERS_UNIT).size)
    count(1, windows(view.method(Release.SHARING, Release.SHARING_MEMBER)!!, Release.SHARING_UNIT).size)

    // Login-off: classes in producer then Activity order, members P1, P2, A1–A7, absent A8 and the added members, then units.
    listOf(Release.AUTHENTICATOR, Release.LOGIN).forEach { count(1, view.classCount(it)) }
    Release.LOGIN_OFF.forEach { (type, member, _) -> count(1, view.methods(type, member).size) }
    count(0, view.methods(Release.LOGIN, Release.A8).size)
    Release.LOGIN_ENTRY.forEach { count(0, view.methods(Release.LOGIN, it).size) }
    Release.LOGIN_OFF.forEach { (type, member, unit) -> count(1, windows(view.method(type, member)!!, listOf(unit)).size) }

    // W.
    count(1, view.classCount(Release.PAYMENT))
    count(1, view.methods(Release.PAYMENT, Release.W).size)
    count(1, windows(view.method(Release.PAYMENT, Release.W)!!, listOf(Release.W_UNIT)).size)

    // GCM: S and K, members A, R, C, K1, S1, absent G, then units.
    listOf(Release.SERVICE, Release.LOOKUP).forEach { count(1, view.classCount(it)) }
    Release.GCM.forEach { (type, member, _) -> count(1, view.methods(type, member).size) }
    count(0, view.methods(Release.SERVICE, Release.GCM_G).size)
    Release.GCM.forEach { (type, member, unit) -> count(1, windows(view.method(type, member)!!, listOf(unit)).size) }

    // Every remaining site: class, member and the multiplicity of its kind and value in that member.
    Release.SITES.groupBy { listOf(it.dex, it.type, it.member, it.kind, it.before) }.forEach { (_, rows) ->
        val site = rows.first()
        count(1, view.classCount(site.type))
        when {
            site.member == "<class>" -> Unit
            site.kind == "static-value" -> count(1, view.fields(site.type, site.member).size)
            else -> count(1, view.methods(site.type, site.member).size)
        }
        when (site.kind) {
            "const-string" -> count(rows.size, loads(view.methods(site.type, site.member), site.before))
            "static-value" -> count(rows.size, staticValues(view, site))
            "annotation" -> count(rows.size, classAnnotationValues(view, site.type).count { it == site.before })
            "constructed", "split" -> count(rows.size, rows.distinctBy { it.locator }.size)
            else -> throw failure(STAGE, "inventory", 1, 0)
        }
    }
    // The existing callGetService ledger row already requires exactly one broker class.
    count(1, view.methods(Release.BROKER, Release.GET_SERVICE).size)
    count(1, view.classCount(Release.ABOUT))
    count(1, view.methods(Release.ABOUT, Release.SELF_VERSION).size)
    count(1, view.classCount(Release.LOGIN_CALLBACK))
    count(1, view.methods(Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE).size)
    count(1, windows(view.method(Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE)!!, Release.GROUP_UNIT).size)
    Release.AUTOMATIC_VISIBILITY.forEach { (type, member, _) ->
        count(1, view.classCount(type))
        count(1, view.methods(type, member).size)
    }
    Release.CLIENT_TRUST.forEach { count(0, view.methods(Release.AUTH_MANAGER, it).size) }
    Release.PUSH.forEach { (type, member, _) ->
        count(1, view.classCount(type))
        count(1, view.methods(type, member).size)
    }
    Release.PUSH_ADDED.forEach { (type, member) -> count(0, view.methods(type, member).size) }
    checkLogicalCounts(view)
}

/** Physical uses of the domain by logical source DEX, kind and value, against the frozen baseline including zeros. */
private fun checkLogicalCounts(view: CodeObservation) {
    val observed = HashMap<String, Int>()
    view.classes.forEach { classDef ->
        physicalUses(classDef).filter { (_, value) -> value in Release.DOMAIN }.forEach { (kind, value) ->
            // A class outside the frozen partition that holds a domain value counts under an unknown source.
            val dex = Release.CLASS_DEX[classDef.type] ?: "?"
            observed.merge(countKey(dex, kind, value), 1, Int::plus)
        }
    }
    val keys = sortedSetOf<String>()
    Release.DEXES.forEach { dex -> Release.PHYSICAL_KINDS.forEach { kind -> Release.DOMAIN.forEach { keys += countKey(dex, kind, it) } } }
    keys += observed.keys
    keys.forEach { key -> count(Release.BEFORE_COUNTS[key] ?: 0, observed[key] ?: 0) }
}

private fun checkFingerprints(view: CodeObservation) {
    value(fingerprint(view.method(Release.BROKER, Release.GET_SERVICE)!!) == Release.GET_SERVICE_HASH)
    value(fingerprint(view.method(Release.ABOUT, Release.SELF_VERSION)!!) == Release.SELF_VERSION_HASH)
    value(fingerprint(view.method(Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE)!!) == Release.LOGIN_RESPONSE_HASH)
    // The permission site already requires a unique class, member and load. Pin both paths and the entire tail.
    value(fingerprint(view.method(Release.LOGIN, Release.LOGIN_SUCCESS)!!) == Release.LOGIN_SUCCESS_HASH)
    value(fingerprint(view.method(Release.LOGIN_CLIENT, Release.CLIENT_MEMBER)!!) == Release.LOGIN_CLIENT_HASH)
    Release.AUTOMATIC_VISIBILITY.forEach { (type, member, expected) -> value(fingerprint(view.method(type, member)!!) == expected) }
    Release.PUSH.forEach { (type, member, expected) -> value(fingerprint(view.method(type, member)!!) == expected) }
    Release.FINGERPRINTS.forEach { (type, member, expected) -> value(fingerprint(view.method(type, member)!!) == expected) }
}

private fun checkValues(view: CodeObservation) {
    Release.SITES.forEach { site ->
        when (site.kind) {
            "const-string" -> {
                val method = view.method(site.type, site.member)!!
                val loads = instructions(method).withIndex().filter { loadedString(it.value, Opcode.CONST_STRING) == site.before }.map { it.index }
                value(loads.getOrNull(site.ordinal) == instructionIndex(site.locator))
            }
            "static-value" -> value(staticValues(view, site) == 1)
            "annotation" -> {
                val (owner, type, name) = annotationPath(site.locator)
                value(owner == "class")
                val annotation = view.classDef(site.type)!!.annotations.singleOrNull { it.type == type }
                val element = annotation?.elements?.singleOrNull { it.name == name }?.value
                value(element is StringEncodedValue && element.value == site.before)
            }
            "constructed" -> {
                val method = view.method(site.type, site.member)!!
                value(instructions(method).getOrNull(instructionIndex(site.locator))?.let(::instructionText) == Release.SINKS[site.type])
            }
            "split" -> checkSplit(view.method(site.type, site.member)!!, site)
        }
    }
}

/**
 * The split row is admissible: M loads the literal into its register, nothing else writes that register,
 * N is no branch, payload or handler target and no try range starts or ends there, and the register is
 * read exactly by the keep consumers before N and the rename consumers from N on.
 */
private fun checkSplit(
    method: Method,
    site: Site,
) {
    val parts = site.locator.split("/")
    value(parts.size == 4 && parts[0] == "insn" && parts[2] == "from")
    val at = parts[1].toInt()
    val from = parts[3].toInt()
    val instructions = instructions(method)
    val source = instructions.getOrNull(from)
    value(from < at && at < instructions.size && source != null && loadedString(source, Opcode.CONST_STRING) == site.before)
    val register = (source as OneRegisterInstruction).registerA
    instructions.forEachIndexed { index, instruction ->
        if (index != from) value(!writes(instruction, register))
    }
    value(at !in targets(method))
    val readers = instructions.indices.filter { it != from && register in registers(instructions[it]) }
    value(readers == Release.SPLIT_KEEP_READERS + Release.SPLIT_RENAME_READERS)
    value(Release.SPLIT_KEEP_READERS.all { it < at } && Release.SPLIT_RENAME_READERS.all { it >= at } && Release.SPLIT_RENAME_READERS.first() == at)
}

private fun checkInventory() {
    inventory(Release.SITES.containsAll(Release.ERASED_SITES))
    Release.SITES.forEach { site ->
        inventory(Release.CLASS_DEX[site.type] == site.dex && site.before in Release.DOMAIN && site.after in Release.DOMAIN)
        when {
            !site.rename -> inventory(site.before == site.after)
            site.kind == "constructed" -> inventory(site.before != site.after)
            else -> inventory(Namespace.dexTargets[site.before] == site.after)
        }
    }
}

/** The route classes and members, in precedence order. */
private val ROUTES =
    listOf(
        Release.HISTORY to Release.HISTORY_MEMBER,
        Release.CLIENT to Release.CLIENT_MEMBER,
        Release.SHARING to Release.SHARING_MEMBER,
    )

/** How many instructions of [methods] load [value] with `const-string`. */
private fun loads(
    methods: List<Method>,
    value: String,
): Int = methods.sumOf { method -> instructions(method).count { loadedString(it, Opcode.CONST_STRING) == value } }

private fun staticValues(
    view: CodeObservation,
    site: Site,
): Int = view.fields(site.type, site.member).count { field ->
    val initial = field.initialValue
    field.accessFlags and 0x8 != 0 && initial is StringEncodedValue && initial.value == site.before
}

private fun classAnnotationValues(
    view: CodeObservation,
    type: String,
): List<String> = view.classDef(type)?.annotations.orEmpty().flatMap { annotation ->
    annotation.elements.mapNotNull { (it.value as? StringEncodedValue)?.value }
}

/** The start index of every contiguous occurrence of [unit] in [method], member-wide. */
internal fun windows(
    method: Method,
    unit: List<String>,
): List<Int> {
    val texts = instructions(method).map(::instructionText)
    return (0..texts.size - unit.size).filter { start -> unit.indices.all { texts[start + it] == unit[it] } }
}

/**
 * The logical protected regions of [method] (half-open instruction index ranges, as first..last index)
 * that have a sole typed `Ljava/lang/Exception;` handler and contain the Page parse. Adjacent try ranges
 * with identical ordered catch lists are coalesced; separated ranges are not.
 */
internal fun pageRegions(method: Method): List<IntRange> {
    val implementation = method.implementation ?: return emptyList()
    val instructions = implementation.instructions.toList()
    val indexAt = addressIndexes(instructions)
    val spans =
        implementation.tryBlocks.map { tryBlock ->
            Triple(
                indexAt.getValue(tryBlock.startCodeAddress),
                indexAt.getValue(tryBlock.startCodeAddress + tryBlock.codeUnitCount),
                tryBlock.exceptionHandlers.map { it.exceptionType to indexAt.getValue(it.handlerCodeAddress) },
            )
        }.sortedBy { it.first }
    val regions = ArrayList<Triple<Int, Int, List<Pair<String?, Int>>>>()
    spans.forEach { span ->
        val last = regions.lastOrNull()
        if (last != null && last.second == span.first && last.third == span.third) {
            regions[regions.size - 1] = Triple(last.first, span.second, last.third)
        } else {
            regions += span
        }
    }
    val parses = instructions.indices.filter { instructionText(instructions[it]) == Release.PAGE_PARSE }
    return regions.filter { (start, end, handlers) ->
        handlers.size == 1 && handlers.single().first == "Ljava/lang/Exception;" && parses.any { it in start until end }
    }.map { (start, end, _) -> start until end }
}

/** The instruction index of every code address of [instructions], including the end. */
internal fun addressIndexes(instructions: List<Instruction>): Map<Int, Int> {
    val indexAt = HashMap<Int, Int>()
    var address = 0
    instructions.forEachIndexed { index, instruction ->
        indexAt[address] = index
        address += instruction.codeUnits
    }
    indexAt[address] = instructions.size
    return indexAt
}

/** Every branch, switch and handler target of [method] and every try range start and end, as instruction indexes. */
internal fun targets(method: Method): Set<Int> {
    val implementation = method.implementation ?: return emptySet()
    val instructions = implementation.instructions.toList()
    val indexAt = addressIndexes(instructions)
    val addresses = indexAt.entries.associate { (address, index) -> index to address }
    val targets = HashSet<Int>()
    instructions.forEachIndexed { index, instruction ->
        if (instruction is OffsetInstruction) {
            val target = addresses.getValue(index) + instruction.codeOffset
            targets += indexAt.getValue(target)
            if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
                (instructions[indexAt.getValue(target)] as SwitchPayload).switchElements.forEach {
                    targets += indexAt.getValue(addresses.getValue(index) + it.offset)
                }
            }
        }
    }
    implementation.tryBlocks.forEach { tryBlock ->
        targets += indexAt.getValue(tryBlock.startCodeAddress)
        targets += indexAt.getValue(tryBlock.startCodeAddress + tryBlock.codeUnitCount)
        tryBlock.exceptionHandlers.forEach { targets += indexAt.getValue(it.handlerCodeAddress) }
    }
    return targets
}

/** The register operands of [instruction], including every register of a range. */
internal fun registers(instruction: Instruction): List<Int> = when (instruction) {
    is FiveRegisterInstruction ->
        listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG)
            .take(instruction.registerCount)
    is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
    else ->
        listOfNotNull(
            (instruction as? OneRegisterInstruction)?.registerA,
            (instruction as? TwoRegisterInstruction)?.registerB,
            (instruction as? ThreeRegisterInstruction)?.registerC,
        )
}

/** Whether [instruction] writes [register], including the high half of a wide write. */
private fun writes(
    instruction: Instruction,
    register: Int,
): Boolean {
    if (instruction !is OneRegisterInstruction) return false
    val opcode = instruction.opcode
    return (opcode.setsRegister() && instruction.registerA == register) ||
        (opcode.setsWideRegister() && (instruction.registerA == register || instruction.registerA + 1 == register))
}

/** The decoded index N of a locator `insn/N`. */
internal fun instructionIndex(locator: String): Int {
    val parts = locator.split("/")
    if (parts.size != 2 || parts[0] != "insn") throw failure(STAGE, "inventory", 1, 0)
    return parts[1].toInt()
}

/** The owner, annotation type and element name of an annotation locator, unescaping JSON Pointer components. */
private fun annotationPath(locator: String): Triple<String, String, String> {
    val parts = locator.split("/").map { it.replace("~1", "/").replace("~0", "~") }
    if (parts.size != 4 || parts[0] != "annotation") throw failure(STAGE, "inventory", 1, 0)
    return Triple(parts[1], parts[2], parts[3])
}

private fun count(
    expected: Int,
    observed: Int,
) {
    if (observed != expected) throw failure(STAGE, "site-count", expected, observed)
}

private fun value(passed: Boolean) {
    if (!passed) throw failure(STAGE, "site-value", 1, 0)
}

private fun inventory(passed: Boolean) {
    if (!passed) throw failure(STAGE, "inventory", 1, 0)
}

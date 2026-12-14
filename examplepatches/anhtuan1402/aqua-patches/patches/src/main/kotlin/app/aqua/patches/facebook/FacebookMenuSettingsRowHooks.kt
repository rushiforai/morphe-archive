package app.aqua.patches.facebook

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.util.BitSet
import java.util.Collections
import java.util.WeakHashMap

private const val ROW_PATCH = "Aqua Settings in Menu"
private const val NATIVE_SECTION_KEY = "upsell_bookmarks_key"
private const val ROW_TAP_TRACE = "bookmarks_menu"
private const val ROW_FACTORY = "aquaRow"
private const val ROW_ID_READER = "aquaRowId"

private const val VIEW = "Landroid/view/View;"
private const val USER_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val IMMUTABLE_LIST = "Lcom/google/common/collect/ImmutableList;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val STRING = "Ljava/lang/String;"
private const val BOOLEAN = "Ljava/lang/Boolean;"

private const val WITH_ROW = "$FB_MENU_SETTINGS_ROW->withRow(Ljava/util/List;)Ljava/util/List;"
private const val ON_TAP = "$FB_MENU_SETTINGS_ROW->onTap(${VIEW}J)Z"
private const val IS_ROW = "$FB_MENU_SETTINGS_ROW->isRow(J)Z"
private const val COPY_OF = "$IMMUTABLE_LIST->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST"

private val VIRTUAL_INVOKES = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val PLAIN_MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
private val FIELD_WRITES = setOf(
    Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_BYTE, Opcode.IPUT_CHAR,
    Opcode.IPUT_SHORT, Opcode.SPUT, Opcode.SPUT_WIDE, Opcode.SPUT_OBJECT, Opcode.SPUT_BOOLEAN, Opcode.SPUT_BYTE,
    Opcode.SPUT_CHAR, Opcode.SPUT_SHORT,
)

private val patchedHosts = Collections.synchronizedSet(
    Collections.newSetFromMap(WeakHashMap<ClassDef, Boolean>()),
)

/**
 * Ports HushFacebook's native `SettingsRowPatch` (supporting Facebook 577–590+) to inject
 * "Aqua Settings" / "Cài đặt Aqua" at the end of Facebook Menu's "Settings & privacy" group.
 */
internal fun applyFacebookMenuSettingsRowHooks() {
    val hostMarker = classDefByOrNull("Lcom/facebook/base/activity/FbFragmentActivity;")
    if (hostMarker != null && !patchedHosts.add(hostMarker)) return

    val natives = classDefByStrings(NATIVE_SECTION_KEY, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(FB_EXT) }
        .flatMap { classDef -> classDef.methods.filter(::isNativeSectionChildren) }
    val native = natives.singleOrNull()
        ?: throw PatchException("$ROW_PATCH: expected one native Menu group section, found ${natives.size}")

    val site = rowListSite(native) { classDefByOrNull(it) }
    val builds = rowListBuilds(site)
    val kept = if (builds.isEmpty()) keptRowLists(site)?.settings else null
    if (kept == null && builds.size != 1) {
        throw PatchException(
            "$ROW_PATCH: expected ${site.definingClass}->${site.name} to build one row list or keep one itself, " +
                "found ${builds.size} builds",
        )
    }

    val decodedTables = HashMap<String, Map<Int, String>>()
    val resolve: (MethodReference) -> Method? = { call ->
        classDefByOrNull(call.definingClass)?.let { resolveStatic(it, call) }
    }
    val tableString: (List<Instruction>, Int) -> String? = { code, at ->
        tableStringAt(code, at, resolve, decodedTables)
    }

    val taps = methodsNaming(ROW_TAP_TRACE, tableString, ::isRowTapShape)
        .ifEmpty { rowTapsHandingOver(tableString) }
    val isRowItem: (String) -> Boolean = { type ->
        classDefByOrNull(type)?.let { fullConstructor(it) != null && idField(it) != null } == true
    }
    val inlined = if (taps.isNotEmpty()) {
        emptyList()
    } else {
        methodsNaming(ROW_TAP_TRACE, tableString, ::isLambdaInvoke)
            .mapNotNull { inlinedRowTap(it, tableString, isRowItem) }
    }
    val tap = taps.singleOrNull()
    if (tap == null && inlined.size != 1) {
        throw PatchException(
            "$ROW_PATCH: expected one Menu row tap handler naming \"$ROW_TAP_TRACE\" or one inlined lambda, " +
                "found ${taps.size} and ${inlined.size}",
        )
    }

    val item = tap?.let(::rowItemType) ?: inlined.single().itemType
    val itemClass = classDefByOrNull(item)
        ?: throw PatchException("$ROW_PATCH: row item $item isn't in this build")
    val constructor = fullConstructor(itemClass)
        ?: throw PatchException("$ROW_PATCH: $item has no full row constructor")
    val fields = constructorFields(constructor)
        ?: throw PatchException("$ROW_PATCH: $item's full constructor doesn't store each argument in a field")
    val id = idField(itemClass)
        ?: throw PatchException("$ROW_PATCH: $item has no single id field")
    if (fields.last().name != id.name) {
        throw PatchException("$ROW_PATCH: $item's constructor stores its id in ${fields.last().name}, not ${id.name}")
    }

    // Already wired in an earlier pass/pre-patched input? Leave cleanly as-is.
    if (itemClass.methods.any { it.name == ROW_FACTORY || it.name == ROW_ID_READER }) return

    if (kept != null) {
        if (!constructs(site, item)) {
            throw PatchException("$ROW_PATCH: ${site.definingClass}->${site.name} builds no $item")
        }
        mutableClassDefBy(site.definingClass).methods
            .single { MethodUtil.methodSignaturesMatch(it, site) }
            .passKeptListThroughRow(kept)
    } else {
        val build = builds.single()
        val builder = mutableClassDefBy(build.definingClass).methods.single {
            it.name == build.name && it.parameterTypes.map(Any::toString) == build.parameterTypes.map(Any::toString)
        }
        if (!constructs(builder, item)) {
            throw PatchException("$ROW_PATCH: ${build.definingClass}->${build.name} builds no $item")
        }
        builder.passListThroughRow()
    }

    addRowHelpers(item, constructor, fields, id)

    if (tap == null) {
        val targetLambda = inlined.single().method
        val lambda = mutableClassDefBy(targetLambda.definingClass).methods
            .single { MethodUtil.methodSignaturesMatch(it, targetLambda) }
        val found = inlinedRowTap(lambda, tableString, isRowItem)
            ?: throw PatchException("$ROW_PATCH: ${lambda.definingClass}->invoke changed before hook")
        lambda.skipInlinedRow(found)
        return
    }

    val owner = mutableClassDefBy(tap.definingClass)
    val loggers = rowLoggers(owner, tap, item)
    val tapMethod = owner.methods.single { MethodUtil.methodSignaturesMatch(it, tap) }
    tapMethod.skipRow(tapMethod.parameterTypes.indexOfFirst { it.toString() == item }, id, tapToo = true)
    loggers.forEach { logger ->
        val mutable = owner.methods.single { MethodUtil.methodSignaturesMatch(it, logger) }
        mutable.skipRow(mutable.parameterTypes.indexOfFirst { it.toString() == item }, id, tapToo = false)
    }
    if (loggers.isEmpty()) {
        skipRowInLogCalls(owner, id)
    }
}

private fun Method.parameters(): List<String> = parameterTypes.map { it.toString() }
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)
private fun Method.isInstanceWithBody(): Boolean =
    implementation != null && !isStatic() && !AccessFlags.ABSTRACT.isSet(accessFlags)

private fun holdsString(method: Method, value: String): Boolean =
    method.implementation?.instructions?.any { insn ->
        insn.opcode.name.startsWith("const-string") &&
            ((insn as ReferenceInstruction).reference as? StringReference)?.string == value
    } == true

private fun isNativeSectionChildren(method: Method): Boolean =
    method.isInstanceWithBody() && method.parameterTypes.firstOrNull()?.startsWith("L") == true &&
        method.returnType.startsWith("L") && holdsString(method, NATIVE_SECTION_KEY)

private fun isRowListBuild(call: MethodReference): Boolean {
    val parameters = call.parameterTypes.map { it.toString() }
    return call.returnType == IMMUTABLE_LIST && parameters.size in 3..4 &&
        parameters.take(2) == listOf(USER_SESSION, "Ljava/util/List;") && parameters.drop(2).all { it == "Z" }
}

private fun rowListBuilds(method: Method): List<MethodReference> =
    method.implementation?.instructions?.toList().orEmpty()
        .filter { it.opcode in VIRTUAL_INVOKES }
        .mapNotNull { insn -> ((insn as ReferenceInstruction).reference as? MethodReference)?.takeIf(::isRowListBuild) }
        .distinctBy { "${it.definingClass}->${it.name}" }

/**
 * Finds the method that builds/keeps the Settings & privacy row list:
 * - Directly in [native] (577–584),
 * - In a static helper on `native.definingClass` returning ImmutableList (586), or
 * - In a static helper on another class returning ImmutableList (590+: `LX/0CaM;->A00`).
 */
private fun rowListSite(native: Method, classDef: (String) -> ClassDef?): Method {
    if (rowListBuilds(native).isNotEmpty()) return native
    val called = native.implementation?.instructions?.toList().orEmpty()
        .filter { it.opcode in STATIC_INVOKES }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
        .filter { it.returnType == IMMUTABLE_LIST }

    val sameClassHelper = called.filter { it.definingClass == native.definingClass }
        .mapNotNull { ref -> resolveStatic(classDef(ref.definingClass), ref) }
        .filter { rowListBuilds(it).isNotEmpty() || keptRowLists(it) != null }
        .distinctBy { "${it.definingClass}->${it.name}(${it.parameters().joinToString("")})" }
        .singleOrNull()
    if (sameClassHelper != null) return sameClassHelper

    val crossClassHelper = called
        .mapNotNull { ref -> resolveStatic(classDef(ref.definingClass), ref) }
        .filter { rowListBuilds(it).isNotEmpty() || keptRowLists(it) != null }
        .distinctBy { "${it.definingClass}->${it.name}(${it.parameters().joinToString("")})" }
        .singleOrNull()
    return crossClassHelper ?: native
}

private fun resolveStatic(owner: ClassDef?, ref: MethodReference): Method? {
    if (owner == null) return null
    val params = ref.parameterTypes.map { it.toString() }
    return owner.methods.singleOrNull {
        it.isStatic() && it.implementation != null && it.name == ref.name &&
            it.returnType == ref.returnType && it.parameters() == params
    }
}

private fun isRowTapShape(method: Method): Boolean {
    val parameters = method.parameters()
    return method.implementation != null && method.isStatic() && method.returnType == "V" &&
        parameters.size == 6 && parameters[0] == VIEW && parameters[1] == USER_SESSION &&
        parameters[3].startsWith("L")
}

private fun isRowHandOverShape(method: MethodReference): Boolean =
    method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(VIEW, USER_SESSION)

private fun rowHandOvers(method: Method): List<MethodReference> {
    if (!isRowTapShape(method)) return emptyList()
    val parameters = method.parameters()
    return method.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.definingClass in parameters && isRowHandOverShape(it) }
}

private fun isLambdaInvoke(method: Method): Boolean =
    method.implementation != null && !method.isStatic() && method.name == "invoke" &&
        method.returnType == "Ljava/lang/Object;" && method.parameters() == listOf("Ljava/lang/Object;")

private fun methodsNaming(
    value: String,
    tableString: (List<Instruction>, Int) -> String?,
    predicate: (Method) -> Boolean,
): List<Method> {
    val directClasses = classDefByStrings(value, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(FB_EXT) }
    val direct = directClasses.flatMap { cls ->
        cls.methods.filter { predicate(it) && holdsString(it, value) }
    }
    if (direct.isNotEmpty()) return direct

    val tableClasses = directClasses.filter { cls ->
        cls.methods.any { m ->
            m.isStatic() && m.implementation != null && m.returnType == STRING &&
                m.parameters() == listOf("I") && holdsString(m, value)
        }
    }
    if (tableClasses.isEmpty()) return emptyList()

    val tableTypes = tableClasses.map { it.type }.toSet()
    val found = mutableListOf<Method>()
    classDefForEach { cls ->
        if (cls.type.startsWith(FB_EXT)) return@classDefForEach
        for (m in cls.methods) {
            if (!predicate(m)) continue
            val code = m.implementation?.instructions?.toList() ?: continue
            val hits = code.indices.any { at ->
                val ref = (code[at] as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass in tableTypes &&
                    ref.returnType == STRING && ref.parameterTypes.map(Any::toString) == listOf("I") &&
                    tableString(code, at) == value
            }
            if (hits) found += m
        }
    }
    return found
}

private fun rowTapsHandingOver(
    tableString: (List<Instruction>, Int) -> String?,
): List<Method> {
    val namers = methodsNaming(ROW_TAP_TRACE, tableString) { m ->
        m.implementation != null && m.returnType == "V" && m.parameters() == listOf(VIEW, USER_SESSION)
    }.mapTo(HashSet()) { ImmutableMethodReference.of(it) }
    if (namers.isEmpty()) return emptyList()
    val namerClasses = namers.map { it.definingClass }.toSet()
    val found = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(FB_EXT)) return@classDefForEach
        owner.methods.filterTo(found) { method ->
            rowHandOvers(method).any { ref ->
                ref.definingClass in namerClasses && ImmutableMethodReference.of(ref) in namers
            }
        }
    }
    return found
}

private fun tableStringAt(
    code: List<Instruction>,
    at: Int,
    resolve: (MethodReference) -> Method?,
    cache: MutableMap<String, Map<Int, String>>,
): String? {
    val insn = code.getOrNull(at) ?: return null
    if (insn.opcode !in STATIC_INVOKES) return null
    val call = (insn as ReferenceInstruction).reference as? MethodReference ?: return null
    if (call.returnType != STRING || call.parameterTypes.map(Any::toString) != listOf("I")) return null

    val argReg = when (insn) {
        is FiveRegisterInstruction -> if (insn.registerCount == 1) insn.registerC else return null
        is RegisterRangeInstruction -> if (insn.registerCount == 1) insn.startRegister else return null
        else -> return null
    }
    val key = literalIntReaching(code, at, argReg) ?: return null
    val tableKey = "${call.definingClass}->${call.name}(I)$STRING"
    val map = cache.getOrPut(tableKey) {
        val target = resolve(call) ?: return@getOrPut emptyMap()
        decodeStringTable(target)
    }
    return map[key]
}

private fun literalIntReaching(code: List<Instruction>, before: Int, register: Int): Int? {
    var reg = register
    for (i in before - 1 downTo maxOf(0, before - 12)) {
        val insn = code[i]
        if (insn.opcode in PLAIN_MOVES && (insn as OneRegisterInstruction).registerA == reg) {
            reg = (insn as TwoRegisterInstruction).registerB
            continue
        }
        if (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == reg) {
            return (insn as? NarrowLiteralInstruction)?.narrowLiteral
        }
    }
    return null
}

private fun decodeStringTable(table: Method): Map<Int, String> {
    val insns = table.implementation?.instructions?.toList() ?: return emptyMap()
    val addr = IntArray(insns.size + 1)
    val indexAt = HashMap<Int, Int>(insns.size * 2)
    for (i in insns.indices) {
        indexAt[addr[i]] = i
        addr[i + 1] = addr[i] + insns[i].codeUnits
    }
    val result = HashMap<Int, String>(256)
    for (i in insns.indices) {
        val op = insns[i].opcode
        if (op != Opcode.PACKED_SWITCH && op != Opcode.SPARSE_SWITCH) continue
        val payloadIdx = indexAt[addr[i] + (insns[i] as OffsetInstruction).codeOffset] ?: continue
        val payload = insns.getOrNull(payloadIdx) as? SwitchPayload ?: continue
        for (el in payload.switchElements) {
            val targetIdx = indexAt[addr[i] + el.offset] ?: continue
            for (k in targetIdx..minOf(insns.lastIndex, targetIdx + 2)) {
                val cand = insns[k]
                if (cand.opcode.name.startsWith("const-string")) {
                    val s = ((cand as ReferenceInstruction).reference as? StringReference)?.string
                    if (s != null) result[el.key] = s
                    break
                }
                if (!cand.opcode.canContinue()) break
            }
        }
    }
    return result
}

private fun rowItemType(tap: Method): String = tap.parameterTypes[3].toString()

private fun rowLoggers(owner: ClassDef, tap: Method, item: String): List<Method> = owner.methods.filter {
    it !== tap && it.name != tap.name && it.implementation != null && it.isStatic() && it.returnType == "V" &&
        item in it.parameters()
}

private fun rowComponentCreations(owner: ClassDef): Set<String> = owner.methods.filter { !it.isStatic() }.flatMap { method ->
    method.implementation?.instructions?.toList().orEmpty()
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }
}.toSet()

private fun rowLogCalls(lambda: Method, id: FieldReference): List<MethodReference> {
    val code = lambda.implementation?.instructions?.toList().orEmpty()
    return code.indices.filter { at ->
        val field = (code[at] as? ReferenceInstruction)?.reference as? FieldReference
        code[at].opcode == Opcode.IGET_WIDE && field != null && field.definingClass == id.definingClass && field.name == id.name
    }.mapNotNull { read ->
        val register = (code[read] as TwoRegisterInstruction).registerA
        (read + 1 until code.size).asSequence().map { code[it] }
            .takeWhile {
                it.opcode.canContinue() && it !is OffsetInstruction &&
                    !writesRegister(it, register) && !writesRegister(it, register + 1)
            }
            .firstNotNullOfOrNull { call ->
                val target = (call as? ReferenceInstruction)?.reference as? MethodReference
                val count = when (call) {
                    is FiveRegisterInstruction -> call.registerCount
                    is RegisterRangeInstruction -> call.registerCount
                    else -> 0
                }
                target?.takeIf {
                    call.opcode in VIRTUAL_INVOKES && it.returnType == "V" &&
                        it.parameterTypes.lastOrNull()?.toString() == "J" && count >= 3 &&
                        argumentRegister(call, count - 2) == register && argumentRegister(call, count - 1) == register + 1
                }
            }
    }
}

private fun argumentRegister(insn: Instruction, position: Int): Int? = when (insn) {
    is FiveRegisterInstruction -> when (position) {
        0 -> insn.registerC
        1 -> insn.registerD
        2 -> insn.registerE
        3 -> insn.registerF
        4 -> insn.registerG
        else -> null
    }
    is RegisterRangeInstruction -> if (position in 0 until insn.registerCount) insn.startRegister + position else null
    else -> null
}

private class InlinedRowTap(val method: Method, val hook: Int, val view: Int, val item: Int, val itemType: String)

private fun inlinedRowTap(
    method: Method,
    tableString: (List<Instruction>, Int) -> String?,
    isRowItem: (String) -> Boolean,
): InlinedRowTap? {
    if (!isLambdaInvoke(method)) return null
    val code = method.implementation!!.instructions.toList()
    val trace = code.indices.firstOrNull { at ->
        ((code[at] as? ReferenceInstruction)?.reference as? StringReference)?.string == ROW_TAP_TRACE ||
            tableString(code, at) == ROW_TAP_TRACE
    } ?: return null
    val viewCall = (trace - 1 downTo 0).firstOrNull { at ->
        val call = (code[at] as? ReferenceInstruction)?.reference as? MethodReference
        code[at].opcode in VIRTUAL_INVOKES && call != null && call.returnType == VIEW && call.parameterTypes.isEmpty() &&
            code.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    } ?: return null
    val view = (code[viewCall + 1] as OneRegisterInstruction).registerA
    val itemRead = (viewCall - 1 downTo 0).firstOrNull { at ->
        val field = (code[at] as? ReferenceInstruction)?.reference as? FieldReference
        code[at].opcode == Opcode.IGET_OBJECT && field != null && isRowItem(field.type)
    } ?: return null
    val item = (code[itemRead] as OneRegisterInstruction).registerA
    val hook = viewCall + 2
    if (view == item || hook >= code.size) return null
    val flow = Cfg.of(method)
    val into = Array(code.size) { mutableListOf<Int>() }
    for (from in code.indices) {
        flow.normal[from].forEach { into[it] += from }
        flow.exceptional[from].forEach { into[it] += from }
    }
    if ((viewCall + 1..hook).any { at -> into[at] != listOf(at - 1) }) return null
    if ((itemRead + 1..viewCall).any { at -> into[at] != listOf(at - 1) || writesRegister(code[at], item) }) {
        return null
    }
    val itemType = ((code[itemRead] as ReferenceInstruction).reference as FieldReference).type
    return InlinedRowTap(method, hook, view, item, itemType)
}

private fun fullConstructor(item: ClassDef): Method? = item.methods.filter { method ->
    val parameters = method.parameters()
    method.name == "<init>" && method.implementation != null && parameters.size >= 5 &&
        parameters[0] == CHAR_SEQUENCE && parameters[1] == STRING && parameters[2] == STRING &&
        parameters.last() == "J" && parameters.subList(3, parameters.size - 1).all { it == "I" }
}.singleOrNull()

private fun idField(item: ClassDef): FieldReference? =
    item.fields.filter { it.type == "J" && !AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull()

private fun CharSequence.typeWidth() = if (toString() == "J" || toString() == "D") 2 else 1

private fun constructorFields(constructor: Method): List<FieldReference>? {
    val implementation = constructor.implementation ?: return null
    val types = constructor.parameterTypes
    val self = implementation.registerCount - 1 - types.sumOf { it.typeWidth() }
    val registers = types.indices.map { index -> self + 1 + types.take(index).sumOf { it.typeWidth() } }
    val stores = implementation.instructions
        .filter { it.opcode.name.startsWith("iput") }
        .mapNotNull { insn ->
            val field = (insn as ReferenceInstruction).reference as FieldReference
            val store = insn as TwoRegisterInstruction
            if (store.registerB == self && field.definingClass == constructor.definingClass) {
                (insn as OneRegisterInstruction).registerA to field
            } else {
                null
            }
        }
    val fields = registers.map { register -> stores.filter { it.first == register }.map { it.second }.singleOrNull() }
    if (fields.any { it == null }) return null
    return fields.map { it!! }.takeIf { mapped -> mapped.map { it.name }.toSet().size == mapped.size }
}

private fun rowFactoryLocals(constructor: Method): Int = 1 + constructor.parameterTypes.sumOf { it.typeWidth() }

private fun rowFactorySmali(item: String, constructor: Method, fields: List<FieldReference>): String {
    val types = constructor.parameterTypes.map { it.toString() }
    val lines = mutableListOf("check-cast p0, $item", "new-instance v0, $item")
    var register = 1
    types.forEachIndexed { index, type ->
        lines += when {
            index == 0 -> "move-object/from16 v$register, p1"
            index == 1 -> "const/4 v$register, 0x0"
            index == 2 -> "iget-object v$register, p0, ${reference(fields[index])}"
            type == "I" -> "iget v$register, p0, ${reference(fields[index])}"
            else -> "move-wide/from16 v$register, p2"
        }
        register += if (type == "J") 2 else 1
    }
    lines += "invoke-direct/range { v0 .. v${register - 1} }, $item-><init>(${types.joinToString("")})V"
    lines += "return-object v0"
    return lines.joinToString("\n")
}

private fun reference(field: FieldReference) = "${field.definingClass}->${field.name}:${field.type}"

private fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun FieldReference.key() = "$definingClass->$name:$type"

private data class KeptRowLists(val settings: FieldReference, val help: FieldReference)
private data class RowListRead(val index: Int, val register: Int)

private fun keptRowLists(native: Method): KeptRowLists? {
    val code = native.implementation?.instructions?.toList() ?: return null
    fun accesses(opcode: Opcode) = code.indices
        .filter { at -> code[at].opcode == opcode && code[at].fieldRef()?.type == IMMUTABLE_LIST }
        .groupBy { at -> code[at].fieldRef()!!.key() }
    val reads = accesses(Opcode.IGET_OBJECT)
    val writes = accesses(Opcode.IPUT_OBJECT)
    val settings = writes.filterValues { at ->
        at.all { write ->
            val straight = (write + 1 until code.size).takeWhile { code[it - 1].opcode.canContinue() }
            val next = straight.firstOrNull { code[it].fieldRef() != null && code[it].opcode in FIELD_WRITES }
            val flag = next?.let { code[it].fieldRef() }
            next != null && code[next].opcode == Opcode.IPUT_OBJECT && flag?.type == BOOLEAN &&
                flag.definingClass == code[write].fieldRef()!!.definingClass &&
                (code[next] as TwoRegisterInstruction).registerB == (code[write] as TwoRegisterInstruction).registerB
        }
    }.keys.singleOrNull() ?: return null
    val help = reads.filterValues { at ->
        at.all { read ->
            read > 0 && code[read - 1].opcode == Opcode.MONITOR_ENTER &&
                (code[read - 1] as OneRegisterInstruction).registerA == (code[read] as TwoRegisterInstruction).registerB
        }
    }.keys.singleOrNull() ?: return null
    if (settings == help || listOf(settings, help).any { reads[it]?.size != 1 || writes[it]?.size != 1 }) return null
    val settingsField = code[writes.getValue(settings).single()].fieldRef()!!
    val helpField = code[reads.getValue(help).single()].fieldRef()!!
    if (settingsField.definingClass != helpField.definingClass) return null
    return KeptRowLists(settingsField, helpField)
}

private fun keptListReads(method: Method, field: FieldReference): List<RowListRead>? {
    val code = method.implementation?.instructions?.toList() ?: return null
    val sites = code.indices.filter { at ->
        (code[at].opcode == Opcode.IGET_OBJECT || code[at].opcode == Opcode.IPUT_OBJECT) &&
            code[at].fieldRef()?.key() == field.key()
    }
    val flow = Cfg.of(method)
    val into = Array(code.size) { mutableListOf<Int>() }
    for (from in code.indices) {
        flow.normal[from].forEach { into[it] += from }
        flow.exceptional[from].forEach { into[it] += from }
    }
    if (sites.any { at -> at + 1 >= code.size || into[at + 1] != listOf(at) }) return null
    return sites.map { at -> RowListRead(at, (code[at] as OneRegisterInstruction).registerA) }
}

private fun constructs(method: Method, type: String): Boolean =
    method.implementation?.instructions?.any { insn ->
        insn.opcode == Opcode.NEW_INSTANCE &&
            ((insn as ReferenceInstruction).reference as TypeReference).type == type
    } == true

private fun MutableMethod.passListThroughRow() {
    val returns = implementation!!.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
    if (returns.isEmpty()) throw PatchException("$ROW_PATCH: $definingClass->$name returns no list")
    returns.asReversed().forEach { index ->
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        addInstructions(
            index + 1,
            """
                invoke-static/range { v$register .. v$register }, $WITH_ROW
                move-result-object v$register
                invoke-static/range { v$register .. v$register }, $COPY_OF
                move-result-object v$register
                return-object v$register
            """.trimIndent(),
        )
        removeInstruction(index)
    }
}

private fun MutableMethod.passKeptListThroughRow(field: FieldReference) {
    val reads = keptListReads(this, field) ?: throw PatchException(
        "$ROW_PATCH: $definingClass->$name has another way into the code after it reads or writes ${reference(field)}",
    )
    if (reads.size != 2) {
        throw PatchException(
            "$ROW_PATCH: expected $definingClass->$name to read ${reference(field)} once and write it once, found ${reads.size}",
        )
    }
    reads.asReversed().forEach { read ->
        addInstructions(
            read.index + 1,
            """
                invoke-static/range { v${read.register} .. v${read.register} }, $WITH_ROW
                move-result-object v${read.register}
                invoke-static/range { v${read.register} .. v${read.register} }, $COPY_OF
                move-result-object v${read.register}
            """.trimIndent(),
        )
    }
}

private fun addRowHelpers(
    item: String,
    constructor: Method,
    fields: List<FieldReference>,
    id: FieldReference,
) {
    val classDef = mutableClassDefBy(item)
    val locals = rowFactoryLocals(constructor)
    if (locals > 15) {
        throw PatchException("$ROW_PATCH: $item's constructor needs $locals registers")
    }
    classDef.methods.add(
        staticMethod(
            item,
            ROW_FACTORY,
            listOf("Ljava/lang/Object;", CHAR_SEQUENCE, "J"),
            "Ljava/lang/Object;",
            locals + 4,
            rowFactorySmali(item, constructor, fields),
        ),
    )
    classDef.methods.add(
        staticMethod(
            item,
            ROW_ID_READER,
            listOf("Ljava/lang/Object;"),
            "J",
            3,
            "check-cast p0, $item\niget-wide v0, p0, ${reference(id)}\nreturn-wide v0",
        ),
    )
}

private fun staticMethod(
    owner: String,
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    smali: String,
) = ImmutableMethod(
    owner,
    name,
    parameters.map { ImmutableMethodParameter(it, null, null) },
    returnType,
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    null,
    null,
    MutableMethodImplementation(registers),
).toMutable().apply { addInstructions(0, smali) }

private fun Method.localCount(): Int {
    val total = implementation?.registerCount
        ?: throw PatchException("$ROW_PATCH: $definingClass->$name has no body")
    val paramWords = parameterTypes.sumOf { it.typeWidth() } + if (isStatic()) 0 else 1
    return total - paramWords
}

private fun Method.requireLocals(needed: Int) {
    if (localCount() < needed) {
        throw PatchException("$ROW_PATCH: $definingClass->$name needs $needed local registers, has ${localCount()}")
    }
}

private fun Method.paramRegNumber(index: Int): Int =
    localCount() + (if (isStatic()) 0 else 1) + parameterTypes.take(index).sumOf { it.typeWidth() }

private fun Method.paramReg(index: Int): String = "p${index + parameterTypes.take(index).count { it.toString() == "J" || it.toString() == "D" }}"

private fun MutableMethod.skipRow(itemIndex: Int, id: FieldReference, tapToo: Boolean) {
    if (itemIndex < 0) throw PatchException("$ROW_PATCH: $definingClass->$name doesn't take the row item")
    if (returnType != "V") throw PatchException("$ROW_PATCH: $definingClass->$name returns a value")
    requireLocals(3)
    val ask = if (tapToo) {
        """
            move-object/from16 v0, ${paramReg(0)}
            invoke-static { v0, v1, v2 }, $ON_TAP
        """.trimIndent()
    } else {
        "invoke-static { v1, v2 }, $IS_ROW"
    }
    addInstructions(
        0,
        """
            move-object/from16 v0, ${paramReg(itemIndex)}
            iget-wide v1, v0, ${reference(id)}
            $ask
            move-result v0
            if-eqz v0, :facebook
            return-void
        """.trimIndent(),
        ExternalLabel("facebook", getInstruction(0)),
    )
}

private fun skipRowInLogCalls(owner: ClassDef, id: FieldReference) {
    rowComponentCreations(owner)
        .flatMap { type -> classDefByOrNull(type)?.methods?.filter(::isLambdaInvoke).orEmpty() }
        .flatMap { rowLogCalls(it, id) }
        .distinctBy { ImmutableMethodReference.of(it) }
        .forEach { call ->
            val parameters = call.parameterTypes.map { it.toString() }
            val logger = mutableClassDefBy(call.definingClass).methods.firstOrNull {
                it.name == call.name && it.parameterTypes.map(Any::toString) == parameters
            } ?: throw PatchException("$ROW_PATCH: ${call.definingClass} has no ${call.name}")
            logger.skipRowLog()
        }
}

private fun MutableMethod.skipRowLog() {
    if (returnType != "V" || parameterTypes.lastOrNull()?.toString() != "J") {
        throw PatchException("$ROW_PATCH: $definingClass->$name doesn't return nothing and end in row id")
    }
    requireLocals(1)
    val id = paramRegNumber(parameterTypes.lastIndex)
    addInstructions(
        0,
        """
            invoke-static/range { v$id .. v${id + 1} }, $IS_ROW
            move-result v0
            if-eqz v0, :facebook
            return-void
        """.trimIndent(),
        ExternalLabel("facebook", getInstruction(0)),
    )
}

private fun MutableMethod.skipInlinedRow(tap: InlinedRowTap) {
    val live = liveInto(tap.hook)
    val borrowed = (0..minOf(localCount(), 256) - 3).firstOrNull { first ->
        (first..first + 2).none { it in live || it == tap.view || it == tap.item }
    } ?: throw PatchException("$ROW_PATCH: $definingClass->$name has no three free locals at its row tap")
    val code = implementation!!.instructions.toList()
    val units = code.indices.filter { at ->
        val field = (code[at] as? ReferenceInstruction)?.reference as? FieldReference
        code[at].opcode == Opcode.SGET_OBJECT && field != null && field.type == field.definingClass &&
            code.getOrNull(at + 1)?.opcode == Opcode.RETURN_OBJECT &&
            (code[at + 1] as OneRegisterInstruction).registerA == (code[at] as OneRegisterInstruction).registerA
    }
    val unit = units.singleOrNull()
        ?: throw PatchException("$ROW_PATCH: $definingClass->$name has no single return of its Unit")
    addInstructions(
        tap.hook,
        """
            move-object/from16 v$borrowed, v${tap.view}
            invoke-static/range { v${tap.item} .. v${tap.item} }, ${tap.itemType}->$ROW_ID_READER(Ljava/lang/Object;)J
            move-result-wide v${borrowed + 1}
            invoke-static/range { v$borrowed .. v${borrowed + 2} }, $ON_TAP
            move-result v$borrowed
            if-nez v$borrowed, :unit
        """.trimIndent(),
        ExternalLabel("unit", getInstruction(unit)),
    )
}

private fun writesRegister(instruction: Instruction, register: Int): Boolean {
    if (!instruction.opcode.setsRegister()) return false
    val target = (instruction as? OneRegisterInstruction)?.registerA ?: return false
    return target == register || (instruction.opcode.setsWideRegister() && target + 1 == register)
}

private fun Method.liveInto(index: Int): Set<Int> {
    val flow = Cfg.of(this)
    val insns = flow.instructions
    val count = insns.size
    val use = Array(count) { BitSet() }
    val def = Array(count) { BitSet() }
    for (i in 0 until count) {
        val insn = insns[i]
        val opcode = insn.opcode
        val name = opcode.name.lowercase()
        val wide = "wide" in name || "long" in name || "double" in name
        val twoAddress = name.endsWith("/2addr") || name.endsWith("_2addr")
        val plainWrite = opcode.setsRegister() && !twoAddress && opcode != Opcode.CHECK_CAST
        val regs = when (insn) {
            is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)
            is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
            is ThreeRegisterInstruction -> listOf(insn.registerA, insn.registerB, insn.registerC)
            is TwoRegisterInstruction -> listOf(insn.registerA, insn.registerB)
            is OneRegisterInstruction -> listOf(insn.registerA)
            else -> emptyList()
        }
        regs.forEachIndexed { pos, r ->
            if (pos == 0 && opcode.setsRegister()) {
                def[i].set(r)
                if (opcode.setsWideRegister()) def[i].set(r + 1)
                if (plainWrite) return@forEachIndexed
            }
            use[i].set(r)
            if (wide) use[i].set(r + 1)
        }
    }
    val liveIn = Array(count) { BitSet() }
    var changed = true
    while (changed) {
        changed = false
        for (i in count - 1 downTo 0) {
            val live = BitSet()
            flow.normal[i].forEach { live.or(liveIn[it]) }
            live.andNot(def[i])
            flow.exceptional[i].forEach { live.or(liveIn[it]) }
            live.or(use[i])
            if (live != liveIn[i]) {
                liveIn[i] = live
                changed = true
            }
        }
    }
    val bits = liveIn[index]
    val result = mutableSetOf<Int>()
    var r = bits.nextSetBit(0)
    while (r >= 0) {
        result += r
        r = bits.nextSetBit(r + 1)
    }
    return result
}

private class Cfg(
    val instructions: List<Instruction>,
    val normal: Array<List<Int>>,
    val exceptional: Array<List<Int>>,
) {
    companion object {
        private val payloadOpcodes = setOf(
            Opcode.PACKED_SWITCH_PAYLOAD,
            Opcode.SPARSE_SWITCH_PAYLOAD,
            Opcode.ARRAY_PAYLOAD,
        )
        private val switchOpcodes = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)

        fun of(method: Method): Cfg {
            val impl = requireNotNull(method.implementation) { "Method has no implementation: $method" }
            val instructions = impl.instructions.toList()
            val count = instructions.size
            val address = IntArray(count + 1)
            val indexAt = HashMap<Int, Int>(count * 2)
            for (index in 0 until count) {
                indexAt[address[index]] = index
                address[index + 1] = address[index] + instructions[index].codeUnits
            }
            fun target(from: Int, offset: Int): Int = indexAt[address[from] + offset]
                ?: throw PatchException("A branch at instruction $from of $method lands between instructions.")

            val normal = Array(count) { mutableListOf<Int>() }
            for (index in 0 until count) {
                val insn = instructions[index]
                val opcode = insn.opcode
                val out = normal[index]
                when {
                    opcode in payloadOpcodes -> {}
                    opcode in switchOpcodes -> {
                        val payload = instructions[target(index, (insn as OffsetInstruction).codeOffset)]
                            as SwitchPayload
                        payload.switchElements.forEach { out += target(index, it.offset) }
                        if (index + 1 < count) out += index + 1
                    }
                    opcode == Opcode.FILL_ARRAY_DATA -> if (index + 1 < count) out += index + 1
                    insn is OffsetInstruction -> {
                        out += target(index, insn.codeOffset)
                        if (opcode.canContinue() && index + 1 < count) out += index + 1
                    }
                    opcode.canContinue() -> if (index + 1 < count) out += index + 1
                }
            }
            val exceptional = Array(count) { mutableListOf<Int>() }
            impl.tryBlocks.forEach { tryBlock ->
                val start = tryBlock.startCodeAddress
                val end = start + tryBlock.codeUnitCount
                val handlers = tryBlock.exceptionHandlers.map { handler ->
                    indexAt[handler.handlerCodeAddress]
                        ?: throw PatchException("A handler of $method starts between instructions.")
                }
                for (index in 0 until count) {
                    if (address[index] >= start && address[index] < end) exceptional[index] += handlers
                }
            }
            return Cfg(instructions, Array(count) { normal[it] }, Array(count) { exceptional[it] })
        }
    }
}

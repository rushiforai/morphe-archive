/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.metaai

import app.crimera.patches.instagram.utils.bytecode.ControlFlow
import app.crimera.patches.instagram.utils.bytecode.classesHolding
import app.crimera.patches.instagram.utils.bytecode.classesLoading
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FOLLOW_UP_BAR = "$HIDE_META_AI_CLASS->followUpBar(${VIEW})$VIEW"
private const val FOLLOW_UP_STUB = "$HIDE_META_AI_CLASS->followUpStub(${VIEW})$VIEW"
private const val SUMMARY_CARD = "$HIDE_META_AI_CLASS->summaryCard(${VIEW})$VIEW"
private const val HOME_BUTTON = "$HIDE_META_AI_CLASS->homeButton($STRING)$STRING"
internal const val META_AI_FEED_FILTER = "$HIDE_META_AI_CLASS->filterFeedItem($OBJECT)$OBJECT"

internal val META_AI_FEED_UNITS = listOf("VIBES_IN_FEED_UNIT", "HATCH_IMMERSIVE_IN_FEED_UNIT", "MEMU_IN_FEED_UNIT")
private val SUMMARY_LAYOUT_NAMES = listOf("layout_high_confidence_module", "meta_ai_hcm_search_plugin_layout_v3")
private val FOLLOW_UP_SETUP = listOf("keyboardHeightChangeDetector", "bottomSearchSuggestionPillsHelper")
private val HOME_BAR_SETUP = listOf("MainFeedActionBarDelegate:configureActionBar")
private val HOME_BUTTON_NAMES = listOf("meta_ai", "hatch")

private const val FIND_VIEW = "Landroid/view/View;->findViewById(I)Landroid/view/View;"
private const val REQUIRE_VIEW = "Landroid/view/View;->requireViewById(I)Landroid/view/View;"
private const val INFLATE = "Landroid/view/ViewStub;->inflate()Landroid/view/View;"
private const val VIEW_STUB = "Landroid/view/ViewStub;"
private const val INFLATER = "Landroid/view/LayoutInflater;"
private const val GROUP = "Landroid/view/ViewGroup;"
private const val HOLDER_INIT = "<init>(Landroid/view/View;)V"
private const val CHECK_WITHIN = 6
private const val VIEW_SET_WITHIN = 16
private const val INFLATE_WITHIN = 4
private const val ITERATOR_NEXT = "Ljava/util/Iterator;->next()Ljava/lang/Object;"
private const val STRING_LENGTH = "Ljava/lang/String;->length()I"
private const val STRING_EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"
private const val STRING_HASH = "Ljava/lang/String;->hashCode()I"

internal fun BytecodePatchContext.findSummaryRows(): List<HookSite> {
    val summaryLayouts = SUMMARY_LAYOUT_NAMES.map { name -> resourceId(ResourceType.LAYOUT, name).toInt() }
    return summaryLayouts.map { layout ->
        val hex = "0x${layout.toString(16)}"
        val makers = classesLoading(layout.toLong()).flatMap { owner ->
            owner.methods.filter { method ->
                method.parameterTypes.map(CharSequence::toString) == listOf(INFLATER, GROUP) &&
                    method.returnType.startsWith("L") &&
                    method.returnType != VIEW &&
                    method.code().any { it.narrowLiteralOrNull() == layout }
            }.map { owner to it }
        }
        val (owner, method) = makers.singleOrNull()
            ?: refuseMetaAi("${makers.size} search results row makers inflate layout $hex, not one")
        val where = "${owner.type}->${method.name}"
        val code = method.code()
        val load = code.indices.filter { code[it].narrowLiteralOrNull() == layout }.singleOrNull()
            ?: refuseMetaAi("$where loads layout $hex multiple or zero times")
        val layoutRegister = (code[load] as OneRegisterInstruction).registerA
        val inflate = (load + 1..code.lastIndex).firstOrNull { code[it].methodRef() != null }
        val inflated = inflate?.let { code[it].methodRef() }
        if (inflate == null || inflated?.returnType != VIEW || layoutRegister !in code[inflate].arguments() ||
            (load + 1 until inflate).any { code[it].writesRegister(layoutRegister) }
        ) {
            refuseMetaAi("$where doesn't inflate layout $hex with the call after it")
        }
        val result = inflate + 1
        if (code.getOrNull(result)?.opcode != Opcode.MOVE_RESULT_OBJECT) refuseMetaAi("$where drops the row it inflates")
        val row = (code[result] as OneRegisterInstruction).registerA
        val handedOn = (result + 1..code.lastIndex).firstOrNull { at ->
            code[at].opcode == Opcode.INVOKE_DIRECT &&
                code[at].methodRef()?.let { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" } == HOLDER_INIT &&
                code[at].arguments().getOrNull(1) == row
        }
        if (handedOn == null || (result + 1 until handedOn).any { code[it].writesRegister(row) }) {
            refuseMetaAi("$where doesn't hand the row it inflates to a holder")
        }
        val flow = ControlFlow.of(method)
        if (code.indices.any { from -> (flow.normal[from].filter { it != from + 1 } + flow.exceptional[from]).contains(result + 1) }) {
            refuseMetaAi("$where jumps past the row it inflates")
        }
        HookSite(owner.type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType, result, row)
    }
}

internal fun BytecodePatchContext.foldSummaryRows(rows: List<HookSite>) = rows.forEach { passThrough(it, SUMMARY_CARD) }

internal fun BytecodePatchContext.findFollowUpBarCheck(): HookSite? {
    val (classDef, method) = followUpSetup()
    val where = "${classDef.type}->${method.name}"
    val code = method.code()
    fun inflatedAfter(ready: Int): Boolean {
        val stub = (code[ready] as OneRegisterInstruction).registerA
        return (ready + 1..minOf(code.lastIndex, ready + CHECK_WITHIN)).any {
            code[it].methodRef()?.toString() == INFLATE && code[it].arguments() == listOf(stub)
        }
    }
    fun staticLookup(index: Int): Boolean {
        val call = code[index].methodRef() ?: return false
        return code[index].opcode == Opcode.INVOKE_STATIC && call.returnType == VIEW_STUB &&
            call.parameterTypes.map(CharSequence::toString) == listOf(VIEW, "I")
    }
    fun searchesAField(index: Int): Boolean {
        val view = code[index].arguments().first()
        val set = (index - 1 downTo 0).firstOrNull {
            code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == view
        } ?: return false
        return code[set].opcode == Opcode.IGET_OBJECT
    }
    val statics = code.indices.filter { index ->
        staticLookup(index) && code.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT && inflatedAfter(index + 1)
    }
    val inlined = code.indices.filter { index ->
        val result = code.getOrNull(index + 1)
        val cast = code.getOrNull(index + 2)
        code[index].methodRef()?.toString() == FIND_VIEW && result?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            cast?.opcode == Opcode.CHECK_CAST && (cast as ReferenceInstruction).reference.toString() == VIEW_STUB &&
            (cast as OneRegisterInstruction).registerA == (result as OneRegisterInstruction).registerA &&
            inflatedAfter(index + 2) && searchesAField(index)
    }
    val hasStatic = code.indices.any(::staticLookup)
    val lookups = if (hasStatic) statics else inlined
    fun afterInflate(index: Int): Opcode? {
        val ready = if (hasStatic) index + 1 else index + 2
        val stub = (code[ready] as OneRegisterInstruction).registerA
        val inflate = (ready + 1..minOf(code.lastIndex, ready + CHECK_WITHIN)).firstOrNull {
            code[it].methodRef()?.toString() == INFLATE && code[it].arguments() == listOf(stub)
        } ?: return null
        val result = code.getOrNull(inflate + 1) ?: return null
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) return null
        val view = (result as OneRegisterInstruction).registerA
        var next = inflate + 2
        val message = code.getOrNull(next)
        if (message?.opcode == Opcode.CONST_STRING && (message as OneRegisterInstruction).registerA != view) {
            val check = code.getOrNull(next + 1)
            val call = check?.methodRef()
            if (check?.opcode == Opcode.INVOKE_STATIC && call?.returnType == "V" &&
                check.arguments() == listOf(view, message.registerA)
            ) {
                next += 2
            }
        }
        return code.getOrNull(next)?.opcode
    }
    val plain = lookups.filter { afterInflate(it) == Opcode.IPUT_OBJECT }
    if (plain.isEmpty() && lookups.size > 1 && lookups.all { afterInflate(it) == Opcode.CHECK_CAST }) return null
    val bars = plain.ifEmpty { lookups }
    val lookup = bars.singleOrNull() ?: refuseMetaAi("$where looks up a stub to inflate ${bars.size} times, not once")
    val site = (lookup - 1 downTo maxOf(0, lookup - CHECK_WITHIN))
        .firstOrNull { code[it].methodRef()?.toString() == FIND_VIEW }
        ?.let { find -> stubCheck(where, code, find, lookup) }
        ?: pageViewCheck(where, method, code, lookup)
    return HookSite(
        classDef.type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType,
        site.first, site.second,
    )
}

private fun stubCheck(where: String, code: List<Instruction>, find: Int, lookup: Int): Pair<Int, Int> {
    if (code[find].arguments() != code[lookup].arguments()) refuseMetaAi("$where checks one view and inflates another")
    val result = code[find + 1]
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) refuseMetaAi("$where drops the check's answer")
    val register = (result as OneRegisterInstruction).registerA
    val test = code[find + 2]
    if (test.opcode != Opcode.IF_EQZ || (test as OneRegisterInstruction).registerA != register) {
        refuseMetaAi("$where doesn't test the stub for null")
    }
    return find + 1 to register
}

private fun pageViewCheck(where: String, method: Method, code: List<Instruction>, lookup: Int): Pair<Int, Int> {
    val view = code[lookup].arguments().first()
    val test = (lookup - 1 downTo maxOf(0, lookup - CHECK_WITHIN)).firstOrNull {
        code[it].opcode == Opcode.IF_EQZ && (code[it] as OneRegisterInstruction).registerA == view
    } ?: refuseMetaAi("$where inflates its stub without checking it's there")
    if ((test + 1 until lookup).any { code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == view }) {
        refuseMetaAi("$where checks one view and searches another")
    }
    val set = (test - 1 downTo maxOf(0, test - VIEW_SET_WITHIN)).firstOrNull {
        code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == view
    } ?: refuseMetaAi("$where tests a view it doesn't set nearby")
    if (code[set].opcode != Opcode.IGET_OBJECT && code[set].opcode != Opcode.MOVE_RESULT_OBJECT) {
        refuseMetaAi("$where sets the view it searches with ${code[set].opcode}")
    }
    val flow = ControlFlow.of(method)
    val entered = code.indices.flatMap { from ->
        flow.normal[from].filter { it != from + 1 } + flow.exceptional[from]
    }.toSet()
    if ((set + 1..lookup).any { it in entered }) refuseMetaAi("$where jumps in between setting the view and searching it")
    return set to view
}

internal fun BytecodePatchContext.dropFollowUpBar(check: HookSite) = passThrough(check, FOLLOW_UP_BAR)

private fun BytecodePatchContext.followUpSetup(): Pair<ClassDef, Method> {
    val setups = mutableListOf<Pair<ClassDef, Method>>()
    val (first, second) = FOLLOW_UP_SETUP
    classesHolding(first).forEach { classDef ->
        classDef.methods.forEach { method ->
            val strings = method.constStrings()
            if (first !in strings) return@forEach
            val getter = method.code().mapNotNull { it.methodRef() }.distinct().any { call ->
                call.parameterTypes.isEmpty() && classDefByOrNull(call.definingClass)?.methods?.any {
                    it.name == call.name && it.parameterTypes.isEmpty() && it.returnType == call.returnType &&
                        (it.implementation?.instructions?.count() ?: 99) <= 12 && second in it.constStrings()
                } == true
            }
            if (second in strings || getter) setups += classDef to method
        }
    }
    return setups.singleOrNull()
        ?: refuseMetaAi("${setups.size} methods hold ${FOLLOW_UP_SETUP.joinToString(" and ")}, not one")
}

internal fun BytecodePatchContext.findFollowUpBarStub(): HookSite {
    val (classDef, method) = followUpSetup()
    val where = "${classDef.type}->${method.name}"
    val code = method.code()
    fun inflates(index: Int): Boolean {
        val call = code[index].methodRef() ?: return false
        val isStaticHelper = (code[index].opcode == Opcode.INVOKE_STATIC || code[index].opcode == Opcode.INVOKE_STATIC_RANGE) &&
            (call.returnType == VIEW || call.returnType == VIEW_STUB) &&
            call.parameterTypes.map(CharSequence::toString) == listOf(VIEW, "I")
        val isRequireAndInflate = (code[index].opcode == Opcode.INVOKE_VIRTUAL || code[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            call.toString() == REQUIRE_VIEW &&
            code.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            code.getOrNull(index + 2)?.opcode == Opcode.CHECK_CAST &&
            code.getOrNull(index + 3)?.methodRef()?.toString() == INFLATE
        return isStaticHelper || isRequireAndInflate
    }
    fun inflateAt(find: Int): Int? {
        val result = code.getOrNull(find + 1)
        val test = code.getOrNull(find + 2)
        val searched = code[find].arguments()
        if (code[find].methodRef()?.toString() != FIND_VIEW || searched.size != 2) return null
        if (result?.opcode != Opcode.MOVE_RESULT_OBJECT || test?.opcode != Opcode.IF_EQZ) return null
        if ((test as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA) return null
        val inflate = (find + 3..minOf(code.lastIndex, find + 2 + INFLATE_WITHIN)).firstOrNull { inflates(it) } ?: return null
        if (code[inflate].arguments() != searched || (find + 3 until inflate).any { at -> searched.any { code[at].writesRegister(it) } }) {
            return null
        }
        return inflate
    }
    val finds = code.indices.filter { inflateAt(it) != null }
    val plain = finds.filter { find ->
        val inflate = inflateAt(find) ?: return@filter false
        val inflatedAt = if (code[inflate].methodRef()?.toString() == REQUIRE_VIEW) inflate + 3 else inflate
        code.getOrNull(inflatedAt + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT && code.getOrNull(inflatedAt + 2)?.opcode == Opcode.IPUT_OBJECT
    }
    val candidates = plain.ifEmpty { finds }
    val find = candidates.singleOrNull() ?: refuseMetaAi("$where finds and inflates a stub of its page ${candidates.size} times, not once")
    val flow = ControlFlow.of(method)
    val jumpedTo = code.indices.any { from ->
        (flow.normal[from].filter { it != from + 1 } + flow.exceptional[from]).contains(find + 2)
    }
    if (jumpedTo) refuseMetaAi("$where jumps to the test of the bar's stub")
    return HookSite(
        classDef.type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType,
        find + 1, (code[find + 1] as OneRegisterInstruction).registerA,
    )
}

internal fun BytecodePatchContext.dropFollowUpBarStub(stub: HookSite) {
    val code = mutableMethodOf(stub.type, stub.name, stub.parameters, stub.returnType).code()
    val result = code.getOrNull(stub.moveResult)
    val find = code.getOrNull(stub.moveResult - 1)
    if (result?.opcode != Opcode.MOVE_RESULT_OBJECT || (result as OneRegisterInstruction).registerA != stub.register ||
        find?.methodRef()?.toString() != FIND_VIEW
    ) {
        refuseMetaAi("${stub.type}->${stub.name} moved the bar's stub before it was hooked")
    }
    passThrough(stub, FOLLOW_UP_STUB)
}

internal fun BytecodePatchContext.findHomeButtonNames(): HookSite? {
    val setups = mutableListOf<Pair<ClassDef, Method>>()
    classesHolding(*HOME_BAR_SETUP.toTypedArray()).forEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.constStrings().containsAll(HOME_BAR_SETUP)) setups += classDef to method
        }
    }
    val (classDef, method) = setups.singleOrNull()
        ?: refuseMetaAi("${setups.size} methods hold ${HOME_BAR_SETUP.joinToString(" and ")}, not one")
    val where = "${classDef.type}->${method.name}"
    val code = method.code()
    val casts = code.indices.filter { index ->
        if (index < 1) return@filter false
        val register = (code[index] as? OneRegisterInstruction)?.registerA ?: return@filter false
        val read = when (code[index].opcode) {
            Opcode.CHECK_CAST -> index >= 2 && code[index - 2].methodRef()?.toString() == ITERATOR_NEXT &&
                code[index - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (code[index - 1] as OneRegisterInstruction).registerA == register &&
                (code[index] as ReferenceInstruction).reference.toString() == STRING
            Opcode.MOVE_RESULT_OBJECT -> {
                val prev = code[index - 1]
                (prev.opcode == Opcode.INVOKE_STATIC || prev.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    prev.methodRef()?.let { call ->
                        call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Iterator;") &&
                            call.returnType == STRING
                    } == true
            }
            else -> false
        }
        val test = code.getOrNull(index + 1)
        read && test?.opcode == Opcode.IF_EQZ && (test as OneRegisterInstruction).registerA == register &&
            code.getOrNull(index + 2)?.methodRef()?.toString() == STRING_LENGTH &&
            code[index + 2].arguments() == listOf(register)
    }
    val cast = casts.singleOrNull() ?: refuseMetaAi("$where takes ${casts.size} button names from a list, not one")
    val register = (code[cast] as OneRegisterInstruction).registerA
    val comparedToMetaAi = code.indices.any { index ->
        code[index].stringValue() in HOME_BUTTON_NAMES &&
            code.getOrNull(index + 1)?.methodRef()?.toString() == STRING_EQUALS &&
            code[index + 1].arguments() == listOf(register, (code[index] as OneRegisterInstruction).registerA)
    }
    val hashes = HOME_BUTTON_NAMES.map(String::hashCode).toSet()
    val switchedToMetaAi = code.indices.any { index ->
        code[index].methodRef()?.toString() == STRING_HASH && code[index].arguments() == listOf(register)
    } && code.any { payload -> payload is SwitchPayload && payload.switchElements.any { it.key in hashes } }
    if (!comparedToMetaAi && !switchedToMetaAi) {
        val comparesName = code.indices.any { index ->
            code[index].stringValue() in HOME_BUTTON_NAMES &&
                code.getOrNull(index + 1)?.methodRef()?.toString() == STRING_EQUALS
        }
        if (comparesName) refuseMetaAi("$where never compares the name it takes with ${HOME_BUTTON_NAMES.joinToString(" or ")}")
        return null
    }
    return HookSite(
        classDef.type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType,
        cast, register,
    )
}

internal fun BytecodePatchContext.dropHomeButton(names: HookSite) = passThrough(names, HOME_BUTTON)

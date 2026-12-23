/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.metaai

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.composeNote
import app.morphe.patches.threads.misc.extension.traceCallAt
import app.morphe.util.RegisterLiveness
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide Meta AI on each declared build. Every hook is found here apart from the patch:
 *
 * - the four composables by the Compose keys read off them by hand, not through the note table,
 *   each checked against the note the table gives that key and, where it has any, its own strings;
 * - the search suggestions' loop by the use case's method the contract names, and the key it asks
 *   about by the getter of the item class that builds the "MetaAiSuggestion-" keys;
 * - the post menu's gates by the row the menu draws the AskMetaAINewBadge for, the type the drawer
 *   casts to right before it, and the one method that makes that type.
 *
 * A second holder of a composable's note is refused before anything changes.
 */
class HideMetaAiFixtureTest {
    @Test
    fun `each declared build hides every Meta AI entry point where Threads draws or builds it`() {
        val hooks = ExtensionDex.classDef(META_AI).methods.groupBy { it.name }
        for ((name, shape) in mapOf("hides" to "Ljava/lang/String;", "hidesSuggestion" to "Ljava/lang/String;", "menuRow" to "I")) {
            val hook = hooks.getValue(name).single()
            assertTrue(name, AccessFlags.STATIC.isSet(hook.accessFlags) && AccessFlags.PUBLIC.isSet(hook.accessFlags))
            assertEquals(name, shape, hook.parameterTypes.joinToString("") { it.toString() })
            assertEquals(name, "Z", hook.returnType)
        }
        assertEquals(META_AI_SURFACES.map { it.label }.toSet(), KEYS.keys)

        val builds = Fixtures.declaredBuilds()
        assertTrue(builds.isNotEmpty())
        for (build in builds) {
            val where = build.name
            val stock = fixture(build)
            val composables = stock.composables(where)
            val loop = stock.suggestionLoop(where)
            val gates = stock.menuGates(where)

            val context = context(build)
            assertEquals(where, 0, status(context))
            hideMetaAiPatch.execute(context)

            for ((label, method) in composables) checkComposable("$where $label", method, patched(context, method), label)
            checkSuggestionLoop(where, stock, loop, patched(context, loop))
            checkMenu(where, gates, patched(context, gates.builder))
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a second function holding a composable's note is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val inbox = META_AI_SURFACES.single { it.label == "empty inbox" }
            val found = metaAiComposable(inbox)
            context.mutableClassDefBy(found.definingClass).methods.add(
                ImmutableMethod(
                    found.definingClass, "hushThreadsOther", found.parameters, found.returnType,
                    found.accessFlags, found.annotations, found.hiddenApiRestrictions, found.implementation,
                ).toMutable(),
            )
            val error = assertThrows(build.name, PatchException::class.java) { hideMetaAiPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the empty inbox") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertEquals(build.name, 0, status(context))
            for (type in fixture(build).classes.map { it.type }.toSet()) {
                assertFalse("${build.name} $type", context.mutableClassDefBy(type).methods.any { method ->
                    method.implementation?.instructions?.any { it.getReference<MethodReference>()?.definingClass == META_AI } == true
                })
            }
        }
    }

    /** The composable asks first thing, returns on a yes, and is Threads' own from its first instruction on. */
    private fun checkComposable(where: String, stock: Method, patched: List<Instruction>, label: String) {
        assertEquals(where, Opcode.CONST_STRING, patched[0].opcode)
        assertEquals(where, 0, (patched[0] as OneRegisterInstruction).registerA)
        assertEquals(where, label, patched[0].getReference<StringReference>()?.string)
        assertEquals(where, Opcode.INVOKE_STATIC, patched[1].opcode)
        assertEquals(where, HIDES, patched[1].getReference<MethodReference>().toString())
        assertEquals(where, listOf(0), patched[1].registers())
        assertEquals(where, Opcode.MOVE_RESULT, patched[2].opcode)
        assertEquals(where, 0, (patched[2] as OneRegisterInstruction).registerA)
        assertEquals(where, Opcode.IF_EQZ, patched[3].opcode)
        assertEquals(where, 0, (patched[3] as OneRegisterInstruction).registerA)
        // Over itself (two code units) and the return-void (one), onto Threads' first instruction.
        assertEquals(where, 3, (patched[3] as OffsetInstruction).codeOffset)
        assertEquals(where, Opcode.RETURN_VOID, patched[4].opcode)
        assertEquals(where, stock.body().code(), patched.drop(5).code())
        // v0, borrowed before anything runs, is a local.
        assertTrue(where, stock.implementation!!.registerCount > stock.parameterWords())
    }

    /**
     * The loop asks about the key of the item in hand right before adding it, the key the item's own
     * getter answered, and goes back to the iterator's hasNext on a yes; the answer, and a copy of
     * the key when it sits above v15, go in locals nothing reads from the add or the loop's head on.
     * The rest of the loop is Threads' own.
     */
    private fun checkSuggestionLoop(where: String, stock: Fixture, loop: Method, patched: List<Instruction>) {
        val original = loop.body()
        val calls = patched.indices.filter { patched[it].getReference<MethodReference>()?.toString() == HIDES_SUGGESTION }
        assertEquals(where, 1, calls.size)
        val at = calls.single()
        val (key, first) = hookArgument(where, patched, at, Opcode.MOVE_OBJECT_FROM16)
        // Nothing went in above the hook, so the stock add sits at [first].
        assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patched[first - 1].opcode)
        assertEquals(where, key, (patched[first - 1] as OneRegisterInstruction).registerA)
        assertEquals(where, Opcode.INVOKE_INTERFACE, patched[first - 2].opcode)
        val getter = patched[first - 2].getReference<MethodReference>()!!
        assertTrue("$where ${getter.name}", getter.name in stock.suggestionKeyGetters)
        assertEquals(where, "()Ljava/lang/String;", "(${getter.parameterTypes.joinToString("")})${getter.returnType}")

        assertEquals(where, Opcode.MOVE_RESULT, patched[at + 1].opcode)
        val answer = (patched[at + 1] as OneRegisterInstruction).registerA
        assertEquals(where, Opcode.IF_NEZ, patched[at + 2].opcode)
        assertEquals(where, answer, (patched[at + 2] as OneRegisterInstruction).registerA)
        val head = targetOf(patched, at + 2)
        assertTrue(where, head < first)
        assertEquals(where, "Ljava/util/Iterator;->hasNext()Z", patched[head].getReference<MethodReference>().toString())
        val add = patched[at + 3]
        assertEquals(where, "add", add.getReference<MethodReference>()?.name)
        assertEquals(where, key, add.registers().last())

        val liveness = RegisterLiveness.of(loop)
        val borrowed = listOfNotNull(answer, patched[at].registers().single().takeIf { first < at })
        for (register in borrowed) {
            assertFalse("$where v$register", register in liveness.liveInto(first))
            assertFalse("$where v$register", register in liveness.liveInto(head))
            assertTrue("$where v$register", register < loop.implementation!!.registerCount - loop.parameterWords())
        }
        assertEquals(where, original.code(), (patched.take(first) + patched.drop(at + 3)).code())
    }

    /**
     * Each gate of the Ask Meta AI row hands the switch it read to the extension and puts the answer
     * back in the register the branch to the row's null reads; every gate is asked, and the rest of the
     * builder is Threads' own.
     */
    private fun checkMenu(where: String, gates: MenuGates, patched: List<Instruction>) {
        val calls = patched.indices.filter { patched[it].getReference<MethodReference>()?.toString() == MENU_ROW }
        assertEquals(where, gates.reads.size, calls.size)
        val hooks = mutableListOf<IntRange>()
        for (at in calls) {
            val (register, first) = hookArgument(where, patched, at, Opcode.MOVE_FROM16)
            hooks += first..at + 1
            val read = patched[first - 1]
            assertEquals(where, Opcode.IGET_BOOLEAN, read.opcode)
            assertEquals(where, gates.switch, read.getReference<FieldReference>().toString())
            assertEquals(where, register, (read as TwoRegisterInstruction).registerA)
            assertEquals(where, Opcode.MOVE_RESULT, patched[at + 1].opcode)
            assertEquals(where, register, (patched[at + 1] as OneRegisterInstruction).registerA)
            assertEquals(where, Opcode.IF_EQZ, patched[at + 2].opcode)
            assertEquals(where, register, (patched[at + 2] as OneRegisterInstruction).registerA)
            val landing = patched[targetOf(patched, at + 2)]
            assertEquals(where, Opcode.CONST_4, landing.opcode)
            assertEquals(where, 0, (landing as NarrowLiteralInstruction).narrowLiteral)
            val made = (first - 2 downTo maxOf(0, first - 10)).first { patched[it].opcode == Opcode.NEW_INSTANCE }
            assertEquals(where, gates.row, patched[made].getReference<TypeReference>()?.type)
            assertEquals(where, (landing as OneRegisterInstruction).registerA, (patched[made] as OneRegisterInstruction).registerA)
        }
        val withoutHooks = patched.filterIndexed { index, _ -> hooks.none { index in it } }
        assertEquals(where, gates.builder.body().code(), withoutHooks.code())
    }

    private class Fixture(val classes: List<ClassDef>) {
        val methods get() = classes.flatMap { it.methods }

        /** Each surface's composable, by the key read off it by hand. */
        fun composables(where: String): Map<String, Method> = KEYS.mapValues { (label, key) ->
            val holding = methods.filter { it.loadsKey(key) }
            assertEquals("$where $label", 1, holding.size)
            val method = holding.single()
            assertTrue("$where $label", AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V")
            val surface = META_AI_SURFACES.single { it.label == label }
            assertTrue("$where $label: ${composeNote(key)}", composeNote(key)?.startsWith(surface.note) == true)
            STRINGS[label]?.let { assertTrue("$where $label", method.strings().containsAll(it)) }
            method
        }

        /** The item class building "MetaAiSuggestion-" keys. */
        private val suggestionItem: ClassDef by lazy {
            classes.single { classDef -> classDef.methods.any { it.name == "<init>" && SUGGESTION_KEY in it.strings() } }
        }

        /** The names of the item's getters answering the field its constructor puts the built key in. */
        val suggestionKeyGetters: Set<String> by lazy {
            val init = suggestionItem.methods.single { it.name == "<init>" && SUGGESTION_KEY in it.strings() }.body()
            val built = init.indices.first { init[it].getReference<MethodReference>()?.name == "toString" }
            val field = init.drop(built).first { it.opcode == Opcode.IPUT_OBJECT }.getReference<FieldReference>().toString()
            suggestionItem.methods.filter { method ->
                method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
                    method.body().firstOrNull()?.let { it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>().toString() == field } == true
            }.map { it.name }.toSet().also { assertTrue(it.isNotEmpty()) }
        }

        /** The use case's one instance method holding "bootstrap" with the shape the contract names. */
        fun suggestionLoop(where: String): Method = methods.filter {
            it.definingClass == TYPEAHEAD_SEARCH && !AccessFlags.STATIC.isSet(it.accessFlags) && "bootstrap" in it.strings() &&
                it.parameterTypes.joinToString("") { type -> type.toString() } == "Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/util/Set;"
        }.also { assertEquals(where, 1, it.size) }.single()

        /** The builder making the row the drawer casts to before the AskMetaAINewBadge key, and its gates. */
        fun menuGates(where: String): MenuGates {
            val row = badgeRow(methods)
            val builders = methods.filter { method -> method.body().any { it.makes(row) } }
            assertEquals("$where $row", 1, builders.size)
            val builder = builders.single()
            val body = builder.body()
            val reads = body.indices.filter { body[it].makes(row) }.map { made ->
                val register = (body[made] as OneRegisterInstruction).registerA
                (made + 1 until minOf(body.size - 1, made + 10)).firstOrNull { at ->
                    body[at].opcode == Opcode.IGET_BOOLEAN && body[at + 1].opcode == Opcode.IF_EQZ &&
                        (body[at + 1] as OneRegisterInstruction).registerA == (body[at] as TwoRegisterInstruction).registerA &&
                        body[targetOf(body, at + 1)].let { it.opcode == Opcode.CONST_4 && (it as OneRegisterInstruction).registerA == register }
                } ?: throw AssertionError("$where: no gate after the $row made at $made")
            }
            assertTrue(where, reads.isNotEmpty())
            val switches = reads.map { body[it].getReference<FieldReference>().toString() }.distinct()
            assertEquals(where, 1, switches.size)
            return MenuGates(builder, row, switches.single(), reads)
        }
    }

    private class MenuGates(val builder: Method, val row: String, val switch: String, val reads: List<Int>)

    /** The classes holding the keys, the use case and the suggestion item, then the one making the menu's row, read once per build. */
    private fun fixture(build: File): Fixture = fixtures.getOrPut(build) {
        val keys = KEYS.values.toSet() + NEW_BADGE
        val first = FixtureDex.classesWhere(build, { true }) { method ->
            method.definingClass == TYPEAHEAD_SEARCH || SUGGESTION_KEY in method.strings() ||
                method.body().let { body -> body.indices.any { at -> body.traceCallAt(at)?.key?.let { it in keys } == true } }
        }
        val row = badgeRow(first.flatMap { it.methods })
        val builders = FixtureDex.classesWhere(build, { true }) { method -> method.body().any { it.makes(row) } }
        Fixture((first + builders).distinctBy { it.type })
    }

    private fun context(build: File) = PatchContexts.of((ExtensionDex.classes() + fixture(build).classes).distinctBy { it.type })

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideMetaAi" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun patched(context: BytecodePatchContext, stock: Method): List<Instruction> =
        context.mutableClassDefBy(stock.definingClass).methods.single {
            it.name == stock.name && it.returnType == stock.returnType &&
                it.parameterTypes.map { type -> type.toString() } == stock.parameterTypes.map { type -> type.toString() }
        }.body()

    private companion object {
        /**
         * The key each composable hands Compose's trace call, read off by hand on 458 and again on
         * 459 and on 460's 513008701, the same on all three. Three are 455's keys, unchanged; the
         * search results' row moved in 458.
         */
        val KEYS = mapOf(
            "search results" to 0x2193bf74,
            "empty inbox" to 0x870ead5a.toInt(),
            "post page offer" to 0x464c201e,
            "post page tip" to 0x4300d94d,
        )

        /** Strings a composable loads besides its key, where it loads any. */
        val STRINGS = mapOf(
            "search results" to listOf("ask_meta_ai_icon", "serp_trend_summary_ask_meta_ai"),
            "post page tip" to listOf("@meta.ai"),
        )

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Fixture>()
    }
}

/** AskMetaAINewBadge (PostActionMenuSheet.kt), drawn in the menu right after it casts to its Ask Meta AI row. */
private val NEW_BADGE = 0xd5c668b2.toInt()

private const val SUGGESTION_KEY = "MetaAiSuggestion-"

/** The type the one drawer of the AskMetaAINewBadge casts to last before the badge's key. */
private fun badgeRow(methods: List<Method>): String {
    val drawers = methods.filter { it.loadsKey(NEW_BADGE) }
    assertEquals(1, drawers.size)
    val drawer = drawers.single().body()
    val badge = drawer.indices.first { drawer.traceCallAt(it)?.key == NEW_BADGE }
    val cast = (badge downTo 0).first { drawer[it].opcode == Opcode.CHECK_CAST }
    return drawer[cast].getReference<TypeReference>()!!.type
}

private fun Instruction.makes(type: String) = opcode == Opcode.NEW_INSTANCE && getReference<TypeReference>()?.type == type

private fun Method.loadsKey(key: Int): Boolean = body().let { body -> body.indices.any { body.traceCallAt(it)?.key == key } }

/**
 * The register the hook call at [at] reads from the app's code and the index its hook starts at:
 * the register it names, or, when that sits above v15, the one [copy] put in front of it moves from.
 */
private fun hookArgument(where: String, patched: List<Instruction>, at: Int, copy: Opcode): Pair<Int, Int> {
    val passed = patched[at].registers().single()
    val before = patched[at - 1]
    if (before.opcode == copy && (before as TwoRegisterInstruction).registerA == passed) {
        assertTrue(where, before.registerB > 15)
        return before.registerB to at - 1
    }
    return passed to at
}

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun Method.strings(): Set<String> = body().mapNotNull { it.getReference<StringReference>()?.string }.toSet()

private fun Method.parameterWords() = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }.toInt() +
    if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/**
 * The opcodes, with every goto the same (an insert can widen one past its reach) and no nops (the
 * ones aligning a payload move with an insert).
 */
private fun List<Instruction>.code(): List<Opcode> = filter { it.opcode != Opcode.NOP }.map {
    when (it.opcode) {
        Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
        else -> it.opcode
    }
}

/** The index the branch at [from] lands on. */
private fun targetOf(body: List<Instruction>, from: Int): Int {
    var address = 0
    val addresses = IntArray(body.size)
    body.forEachIndexed { index, instruction ->
        addresses[index] = address
        address += instruction.codeUnits
    }
    val wanted = addresses[from] + (body[from] as OffsetInstruction).codeOffset
    return addresses.indexOfFirst { it == wanted }.also { assertTrue("no instruction at $wanted", it >= 0) }
}

/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.threads.comments.COMMENTS
import app.morphe.patches.threads.comments.FILTER_COMMENTS_TYPES
import app.morphe.patches.threads.comments.PERMALINK_SCREEN
import app.morphe.patches.threads.comments.REPLIES_RESPONSE
import app.morphe.patches.threads.comments.RepliesParseFingerprint
import app.morphe.patches.threads.comments.THREAD
import app.morphe.patches.threads.comments.filterCommentsClasses
import app.morphe.patches.threads.comments.filterCommentsPatch
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The suggested threads switch of Hide suggested users on each declared build: the opened post's
 * parse hands the page's related threads to the extension right after reading them, into the
 * register it walks, the collector of the ones Threads fetches on their own does the same, and
 * Filter comments' hook on the replies beside them lands too, in either
 * order. A second related list, or a branch onto where the hook goes, is refused before anything
 * changes.
 */
class RelatedThreadsFixtureTest {
    @Test
    fun `each declared build hands an opened post's suggested threads to the extension`() {
        val call = ExtensionDex.classDef(SUGGESTED_THREADS).methods.single { it.name == "relatedThreads" }
        assertTrue(AccessFlags.STATIC.isSet(call.accessFlags) && AccessFlags.PUBLIC.isSet(call.accessFlags))
        assertEquals(RELATED_THREADS_CALL, "$SUGGESTED_THREADS->${call.name}(${call.parameterTypes.joinToString("")})${call.returnType}")

        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val where = build.name
            val stock = stockParse(build)
            val stockBody = stock.body()
            // Read apart from the patch: the answer's one list whose entries the parse reads as related threads.
            val read = stockBody.answerLists().single { stockBody.castsEntriesTo(it + 1) == RELATED_THREAD }
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, stockBody[read + 1].opcode)
            val list = (stockBody[read + 1] as OneRegisterInstruction).registerA

            val context = context(build)
            val found = context.relatedThreadsRead()
            assertEquals(where, read, found.read)
            assertEquals(where, list, found.list)
            hookRelatedThreads(found)

            val patched = context.mutable(stock).body()
            assertEquals(where, stockBody.size + 2, patched.size)
            // The range form, which reaches a list held above v15.
            val hook = patched[read + 2] as RegisterRangeInstruction
            assertEquals(where, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(where, RELATED_THREADS_CALL, hook.getReference<MethodReference>().toString())
            assertEquals(where, 1, hook.registerCount)
            assertEquals(where, list, hook.startRegister)
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patched[read + 3].opcode)
            assertEquals(where, list, (patched[read + 3] as OneRegisterInstruction).registerA)
            assertEquals(where, stockBody.take(read + 2).map { it.kind() }, patched.take(read + 2).map { it.kind() })
            assertEquals(where, stockBody.drop(read + 2).map { it.kind() }, patched.drop(read + 4).map { it.kind() })
            // What the parse walks and casts is now the list the extension handed back.
            assertEquals(where, RELATED_THREAD, patched.castsEntriesTo(read + 3))
        }
    }

    @Test
    fun `filter comments and the suggested threads hook both land, in either order`() {
        for (build in Fixtures.declaredBuilds()) {
            for (filterFirst in listOf(true, false)) {
                RepliesParseFingerprint.clearMatch()
                val where = "${build.name}, filter comments ${if (filterFirst) "first" else "second"}"
                val stock = stockParse(build)
                val context = context(build)
                if (filterFirst) filterCommentsPatch.execute(context)
                hookRelatedThreads(context.relatedThreadsRead())
                if (!filterFirst) filterCommentsPatch.execute(context)

                val patched = context.mutable(stock).body()
                // Only copies of high parameters may precede the entry capture. Each list then
                // gets one call and one move-result, regardless of which patch ran first.
                val capture = patched.indices.single { patched[it].calls(CAPTURE) }
                assertTrue(where, capture in 0..2 && patched.take(capture).all { it.opcode == Opcode.MOVE_OBJECT_FROM16 })
                assertEquals(where, stock.body().size + capture + 5, patched.size)
                val related = patched.indices.single { patched[it].calls(RELATED_THREADS_CALL) }
                val filter = patched.indices.single { patched[it].calls(FILTER) }
                // Each hook sits right after its own list's read, and each list is still walked as before.
                assertEquals(where, RELATED_THREAD, patched.castsEntriesTo(related + 1))
                assertEquals(where, THREAD, patched.castsEntriesTo(filter + 1))
                assertTrue(where, patched[related - 2].isAnswerList() && patched.castsEntriesTo(related - 1) == RELATED_THREAD)
                assertTrue(where, patched[filter - 2].isAnswerList() && patched.castsEntriesTo(filter - 1) == THREAD)
            }
        }
    }

    @Test
    fun `a second suggested threads list in the parse is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val parse = context.mutable(stockParse(build))
            parse.addInstructions(
                0,
                """
                    invoke-interface/range { v0 .. v0 }, $REPLIES_RESPONSE->hushThreadsOther()$LIST
                    move-result-object v0
                    invoke-interface { v0 }, $LIST->iterator()Ljava/util/Iterator;
                    move-result-object v1
                    invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object v2
                    check-cast v2, $RELATED_THREAD
                """,
            )
            val error = assertThrows(build.name, PatchException::class.java) { context.relatedThreadsRead() }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("suggested threads") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertFalse(build.name, parse.body().any { it.calls(RELATED_THREADS_CALL) })
        }
    }

    @Test
    fun `a branch landing where the hook goes is refused`() {
        // The hook goes in front of the instruction after the related list's move-result-object. A
        // jump straight to that instruction would skip it, and that path would draw every card.
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val parse = context.mutable(stockParse(build))
            val body = parse.body()
            val read = body.answerLists().single { body.castsEntriesTo(it + 1) == RELATED_THREAD }
            parse.addInstructionsWithLabels(0, "goto/32 :after", ExternalLabel("after", parse.getInstruction(read + 2)))
            val error = assertThrows(build.name, PatchException::class.java) { context.relatedThreadsRead() }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("lands right after the suggested threads"))
            assertFalse(build.name, parse.body().any { it.calls(RELATED_THREADS_CALL) })
        }
    }

    @Test
    fun `each declared build hands the suggested threads Threads fetches on their own to the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val where = build.name
            // Read apart from the patch: the one emit logging the query's failure builds the answer,
            // the one type it constructs with a List last, and one emit casts what it's handed to it.
            val methods = RelatedThreadsFetchFixture.classes(build).flatMap { it.methods }
            val query = methods.single { it.isEmit() && it.logsFetchFailure() }
            val answer = query.body().mapNotNull { it.getReference<MethodReference>() }
                .filter { it.name == "<init>" && it.parameterTypes.lastOrNull()?.toString() == LIST }
                .map { it.definingClass }.distinct().single()
            val stock = methods.single { method ->
                method.isEmit() && method.body().any { it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()?.type == answer }
            }
            val stockBody = stock.body()
            val read = stockBody.indices.single {
                val field = stockBody[it].getReference<FieldReference>()
                stockBody[it].opcode == Opcode.IGET_OBJECT && field != null && field.definingClass == answer && field.type == LIST
            }
            val list = (stockBody[read] as OneRegisterInstruction).registerA

            val context = context(build)
            val found = context.relatedThreadsFetch()
            assertEquals(where, stock.toString(), found.method.toString())
            assertEquals(where, read, found.read)
            assertEquals(where, list, found.list)
            hookRelatedThreadsFetch(found)

            val patched = context.mutable(stock).body()
            assertEquals(where, stockBody.size + 2, patched.size)
            val hook = patched[read + 1] as RegisterRangeInstruction
            assertEquals(where, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(where, RELATED_THREADS_CALL, hook.getReference<MethodReference>().toString())
            assertEquals(where, 1, hook.registerCount)
            assertEquals(where, list, hook.startRegister)
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, patched[read + 2].opcode)
            assertEquals(where, list, (patched[read + 2] as OneRegisterInstruction).registerA)
            assertEquals(where, stockBody.take(read + 1).map { it.kind() }, patched.take(read + 1).map { it.kind() })
            assertEquals(where, stockBody.drop(read + 1).map { it.kind() }, patched.drop(read + 3).map { it.kind() })
            // What the collector checks for none, and otherwise keeps, is now the list the extension handed back.
            assertTrue(where, patched[read + 3].calls("$LIST->isEmpty()Z"))
            assertEquals(where, list, patched[read + 3].receiver())
        }
    }

    @Test
    fun `a second collector building suggested thread rows is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val type = context(build).relatedThreadsFetch().method.definingClass
            val stock = RelatedThreadsFetchFixture.classes(build).single { it.type == type }
            val copy = "Lapp/morphe/hushthreads/test/SecondCollector;"
            val second = ImmutableClassDef(
                copy, stock.accessFlags, stock.superclass, stock.interfaces, stock.sourceFile, stock.annotations,
                stock.fields.map { ImmutableField(copy, it.name, it.type, it.accessFlags, null, null, null) },
                stock.methods.map {
                    ImmutableMethod(copy, it.name, it.parameters, it.returnType, it.accessFlags, it.annotations,
                        it.hiddenApiRestrictions, it.implementation)
                },
            )
            RepliesParseFingerprint.clearMatch()
            val doubled = PatchContexts.of(
                (ExtensionDex.classes() + classes(build).values + RelatedThreadsFetchFixture.classes(build) + second).distinctBy { it.type },
            )
            val error = assertThrows(build.name, PatchException::class.java) { doubled.relatedThreadsFetch() }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("fetched suggested threads") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
        }
    }

    @Test
    fun `a branch landing where the fetch hook goes is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val found = context.relatedThreadsFetch()
            val collector = found.method
            collector.addInstructionsWithLabels(0, "goto/32 :after", ExternalLabel("after", collector.getInstruction(found.read + 1)))
            RepliesParseFingerprint.clearMatch()
            val error = assertThrows(build.name, PatchException::class.java) { context.relatedThreadsFetch() }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("lands right after the fetched suggested threads"))
            assertFalse(build.name, collector.body().any { it.calls(RELATED_THREADS_CALL) })
        }
    }

    @Test
    fun `a collector doing something else with the fetched threads first is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val found = context.relatedThreadsFetch()
            val collector = found.method
            // Asked for its size where the collector asked whether it's empty.
            collector.replaceInstruction(found.read + 1, "invoke-interface/range { v${found.list} .. v${found.list} }, $LIST->size()I")
            RepliesParseFingerprint.clearMatch()
            val error = assertThrows(build.name, PatchException::class.java) { context.relatedThreadsFetch() }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("doesn't ask whether the fetched suggested threads are empty"))
            assertFalse(build.name, collector.body().any { it.calls(RELATED_THREADS_CALL) })
        }
    }

    @Test
    fun `a collector never keeping the fetched threads is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            RepliesParseFingerprint.clearMatch()
            val context = context(build)
            val found = context.relatedThreadsFetch()
            val collector = found.method
            val body = collector.body()
            // The post's state built from the list becomes a static call taking the same registers.
            val made = body.indices.single { at ->
                val call = body[at].getReference<MethodReference>()
                call != null && call.name == "<init>" && call.parameterTypes.any { it.toString() == LIST } &&
                    found.list in body[at].registers()
            }
            val call = body[made].getReference<MethodReference>()!!
            val registers = body[made].registers()
            val params = (listOf("Ljava/lang/Object;") + call.parameterTypes.map { it.toString() }).joinToString("")
            val passed = if (body[made] is RegisterRangeInstruction) {
                "invoke-static/range { v${registers.first()} .. v${registers.last()} }"
            } else {
                "invoke-static { ${registers.joinToString { "v$it" }} }"
            }
            collector.replaceInstruction(made, "$passed, Lapp/morphe/hushthreads/test/State;->keep($params)V")
            RepliesParseFingerprint.clearMatch()
            val error = assertThrows(build.name, PatchException::class.java) { context.relatedThreadsFetch() }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("never hands the fetched suggested threads to a constructor"))
            assertFalse(build.name, collector.body().any { it.calls(RELATED_THREADS_CALL) })
        }
    }

    /** The answer's no-argument calls answering a List. */
    private fun List<Instruction>.answerLists() = indices.filter { this[it].isAnswerList() }

    private fun Instruction.isAnswerList() = getReference<MethodReference>()?.let {
        it.definingClass == REPLIES_RESPONSE && it.parameterTypes.isEmpty() && it.returnType == LIST
    } == true

    /**
     * What the list the `move-result-object` at [result] holds is read as, found the long way: the
     * iterator made from that register within the next twenty instructions, and the first type its
     * next entry is cast to within twenty more.
     */
    private fun List<Instruction>.castsEntriesTo(result: Int): String? {
        val list = (getOrNull(result) as? OneRegisterInstruction)?.registerA ?: return null
        val iterator = (result + 1 until minOf(size, result + 20)).firstOrNull {
            this[it].calls("$LIST->iterator()Ljava/util/Iterator;") && this[it].receiver() == list
        } ?: return null
        val iteratorRegister = (getOrNull(iterator + 1) as? OneRegisterInstruction)?.registerA ?: return null
        val next = (iterator + 1 until minOf(size, iterator + 20)).firstOrNull {
            this[it].calls("Ljava/util/Iterator;->next()Ljava/lang/Object;") && this[it].receiver() == iteratorRegister
        } ?: return null
        val entry = (getOrNull(next + 1) as? OneRegisterInstruction)?.registerA ?: return null
        val cast = (next + 1 until minOf(size, next + 20)).firstOrNull {
            this[it].opcode == Opcode.CHECK_CAST && (this[it] as OneRegisterInstruction).registerA == entry
        } ?: return null
        return this[cast].getReference<TypeReference>()?.type
    }

    private fun Instruction.calls(signature: String) = getReference<MethodReference>()?.toString() == signature

    /** The register an invoke is made on, in its five-register or its range form. */
    private fun Instruction.receiver(): Int? = when (this) {
        is FiveRegisterInstruction -> registerC
        is RegisterRangeInstruction -> startRegister
        else -> null
    }

    /** The registers an invoke passes, in its five-register or its range form. */
    private fun Instruction.registers(): List<Int> = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        else -> emptyList()
    }

    private fun stockParse(build: File): Method = classes(build).getValue(PERMALINK_SCREEN).methods.single { it.isParse() }

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    /** The opcode, with a goto of any width read as one: the inserted instructions can widen a goto. */
    private fun Instruction.kind() = when (opcode) {
        Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
        else -> opcode
    }

    private fun BytecodePatchContext.mutable(method: Method) = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)

    private fun context(build: File) = PatchContexts.of(
        (ExtensionDex.classes() + classes(build).values + RelatedThreadsFetchFixture.classes(build)).distinctBy { it.type },
    )

    private fun classes(build: File): Map<String, ClassDef> = fixtures.getOrPut(build) { filterCommentsClasses(build, TYPES) }

    private companion object {
        const val LIST = "Ljava/util/List;"
        const val FILTER = "$COMMENTS->filter($LIST)$LIST"
        const val CAPTURE = "$COMMENTS->captureResponse(Ljava/lang/Object;Ljava/lang/Object;)V"

        /** Filter comments' types too, so both patches run on one copy. */
        val TYPES = FILTER_COMMENTS_TYPES

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Map<String, ClassDef>>()
    }
}

/**
 * A method taking the answer, the coordinator, two objects and two flags, in whatever order Redex
 * gives them (458 puts the two objects ahead of the coordinator), and answering an object.
 */
private fun Method.isParse(): Boolean {
    val types = parameterTypes.map { it.toString() }
    return returnType.startsWith("L") && types.size == 6 && types.count { it == REPLIES_RESPONSE } == 1 &&
        types.count { it == PERMALINK_SCREEN } == 1 && types.count { it == "Z" } == 2 &&
        types.count { it.startsWith("L") } == 4
}

/**
 * Where the patch looks for the collector of the suggested threads Threads fetches on their own:
 * every class of a build with an `emit` logging the query's failure, and every class with an `emit`
 * whose first cast names a type that query builds, so a test context carries every candidate the
 * patch weighs.
 */
internal object RelatedThreadsFetchFixture {
    private val loaded = PerBuild<List<ClassDef>>()

    fun classes(build: File): List<ClassDef> = loaded.getOrPut(build) {
        val queries = FixtureDex.classesWhere(build, { true }) { it.isEmit() && it.logsFetchFailure() }
        val built = queries.flatMap { it.methods }.filter { it.isEmit() }.flatMap { method ->
            (method.implementation?.instructions?.toList() ?: emptyList())
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { it.getReference<TypeReference>()?.type }
        }.toSet()
        val collectors = FixtureDex.classesWhere(build, { true }) { method ->
            method.isEmit() && method.implementation?.instructions?.firstOrNull { it.opcode == Opcode.CHECK_CAST }
                ?.getReference<TypeReference>()?.type?.let { it in built } == true
        }
        (queries + collectors).distinctBy { it.type }
    }
}

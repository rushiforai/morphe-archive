/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.notifications

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.screenshot.holdsString
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide Activity suggestions on each declared build: every list the use case reads off the server's
 * answer goes to the extension before anything else sees it, and the extension reads an entry's kind
 * off the field the answer's own parser puts "notif_name" in. The parser is a source the patch
 * doesn't use, so a wrong field shows here. A build whose lists or names can't be told is refused
 * before anything changes.
 */
class HideActivitySuggestionsFixtureTest {
    @Test
    fun `each declared build hands every Activity list to the extension`() {
        val hook = ExtensionDex.classDef(ACTIVITY_SUGGESTIONS).methods.single { it.name == "entries" }
        assertTrue(AccessFlags.STATIC.isSet(hook.accessFlags) && AccessFlags.PUBLIC.isSet(hook.accessFlags))
        assertEquals(listOf(LIST), hook.parameterTypes.map { it.toString() })
        assertEquals(LIST, hook.returnType)

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val name = parsedName(build)
            val context = context(build)
            assertEquals(where, 0, status(context))
            val lists = activityLists()
            val stock = lists.method
            // The class whose entries the use case sorts by day is the one the parser fills.
            assertTrue("$where: ${stock.name} casts to ${name.definingClass}", stock.body().any {
                it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()?.type == name.definingClass
            })
            assertEquals(where, name.toString(), activityEntryName(stock).toString())
            // Read by hand on 460: priority, earlier, then the new ones once on each side of the split by day.
            assertEquals(where, 4, lists.reads.size)
            val before = stock.body()

            hideActivitySuggestionsPatch.execute(context)

            val method = context.mutableClassDefBy(ACTIVITY_USE_CASE).findMutableMethodOf(stock)
            val after = method.body()
            assertEquals(where, stock.implementation!!.registerCount, method.implementation!!.registerCount)
            val reads = after.indices.filter { after[it].readsAList(stock) }
            assertEquals(where, 4, reads.size)
            for (read in reads) {
                val list = (after[read] as OneRegisterInstruction).registerA
                assertEquals(where, ACTIVITY_ENTRIES, after[read + 1].getReference<MethodReference>()?.toString())
                assertEquals(where, 1 to list, (after[read + 1] as FiveRegisterInstruction).run { registerCount to registerC })
                assertEquals(where, Opcode.MOVE_RESULT_OBJECT, after[read + 2].opcode)
                assertEquals(where, list, (after[read + 2] as OneRegisterInstruction).registerA)
            }
            val added = reads.flatMap { listOf(it + 1, it + 2) }.toSet()
            assertEquals(where, before.codeKinds(), after.filterIndexed { at, _ -> at !in added }.codeKinds())

            val stub = context.mutableClassDefBy(ACTIVITY_SUGGESTIONS).methods.single { it.name == "entryName" }.body()
            assertEquals(where, Opcode.INSTANCE_OF, stub.first().opcode)
            assertEquals(where, name.definingClass, stub.first().getReference<TypeReference>()?.type)
            assertEquals(where, listOf(name.toString()),
                stub.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.getReference<FieldReference>().toString() })
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a coroutine that no longer looks for the pending replies is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val drawer = context.mutableClassDefBy(drawer(build).type).methods.single { it.holdsString(PENDING_REPLY_ENTRY) }
            val at = drawer.body().indexOfFirst { it.getReference<StringReference>()?.string == PENDING_REPLY_ENTRY }
            drawer.replaceInstruction(at, "const-string v${(drawer.body()[at] as OneRegisterInstruction).registerA}, \"another_entry\"")
            assertRefused(build, context, "the coroutine drawing Activity")
        }
    }

    @Test
    fun `an answer read for another number of lists is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val lists = activityLists()
            val method = context.mutableClassDefBy(ACTIVITY_USE_CASE).findMutableMethodOf(lists.method)
            // The first read is the priority list's only one.
            val at = lists.reads.first()
            method.replaceInstruction(at, "const/4 v${(method.body()[at] as OneRegisterInstruction).registerA}, 0x0")
            assertRefused(build, context, "read for 2 lists, not 3")
        }
    }

    private fun assertRefused(build: File, context: BytecodePatchContext, reason: String) {
        val error = assertThrows(build.name, PatchException::class.java) { hideActivitySuggestionsPatch.execute(context) }
        assertTrue("${build.name}: ${error.message}", error.message.orEmpty().contains(reason))
        assertEquals(build.name, 0, status(context))
        val asked = context.mutableClassDefBy(ACTIVITY_USE_CASE).methods.filter { method ->
            method.body().any { it.getReference<MethodReference>()?.toString() == ACTIVITY_ENTRIES }
        }
        assertEquals(build.name, emptyList<String>(), asked.map { it.name })
    }

    /**
     * The field Threads' parser of an entry fills from "notif_name": the register the value read
     * after that key lands in, then the entry's String field that register is stored to.
     */
    private fun parsedName(build: File): FieldReference {
        val body = classes(build).flatMap { it.methods }
            .single { it.name == "unsafeParseFromJson" && it.holdsString("notif_name") }.body()
        val key = body.indexOfFirst { it.getReference<StringReference>()?.string == "notif_name" }
        val value = body.drop(key).first { it.opcode == Opcode.MOVE_RESULT_OBJECT } as OneRegisterInstruction
        return body.filter { it.opcode == Opcode.IPUT_OBJECT && (it as OneRegisterInstruction).registerA == value.registerA }
            .mapNotNull { it.getReference<FieldReference>() }.single { it.type == "Ljava/lang/String;" }
    }

    /** The class drawing Activity: the only one looking for [PENDING_REPLY_ENTRY]. */
    private fun drawer(build: File): ClassDef =
        classes(build).single { classDef -> classDef.methods.any { it.holdsString(PENDING_REPLY_ENTRY) } }

    /** A read of a list off the answer [stock] is handed. */
    private fun Instruction.readsAList(stock: Method): Boolean = opcode == Opcode.IGET_OBJECT &&
        getReference<FieldReference>().let { it?.definingClass == stock.parameterTypes[1].toString() && it.type == LIST }

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

    /** Opcodes without the alignment nops a payload carries, and a widened goto read as a goto. */
    private fun List<Instruction>.codeKinds(): List<Opcode> = filter { it.opcode != Opcode.NOP }.map {
        when (it.opcode) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> it.opcode
        }
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + classes(build))

    /** The use case, the coroutine that draws the list, the entry's parser and the entry itself. */
    private fun classes(build: File): List<ClassDef> = fixtures.getOrPut(build) {
        val found = FixtureDex.classesWhere(build, { true }) { method ->
            method.definingClass == ACTIVITY_USE_CASE || method.holdsString(PENDING_REPLY_ENTRY) ||
                method.name == "unsafeParseFromJson" && method.holdsString("notif_name")
        }
        val parser = found.flatMap { it.methods }.single { it.name == "unsafeParseFromJson" && it.holdsString("notif_name") }
        val entries = parser.body().filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { it.getReference<TypeReference>()?.type }.toSet() - found.map { it.type }.toSet()
        found + FixtureDex.classes(build, entries).values
    }

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideActivitySuggestions" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        const val LIST = "Ljava/util/List;"

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<List<ClassDef>>()
    }
}

/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.share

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
 * Hide suggested people when sharing on each declared build: the merged list goes to the extension
 * right before the method copies and returns it, and the extension takes for a person exactly the
 * class Threads' own disk cache writes out as "threads_user". The cache is a source the patch
 * doesn't use, so a wrong class shows here. A build whose list or person can't be told is refused
 * before anything changes.
 */
class HideShareSuggestionsFixtureTest {
    @Test
    fun `each declared build hands the share sheet's list to the extension`() {
        val hook = ExtensionDex.classDef(SHARE_SUGGESTIONS).methods.single { it.name == "people" }
        assertTrue(AccessFlags.STATIC.isSet(hook.accessFlags) && AccessFlags.PUBLIC.isSet(hook.accessFlags))
        assertEquals(listOf(ITERABLE), hook.parameterTypes.map { it.toString() })
        assertEquals(ITERABLE, hook.returnType)

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            assertEquals(where, 0, status(context))
            val person = cachedAs(build, "threads_user")
            assertEquals(where, person, sharePersonEntry())
            val merged = mergedShareList()
            val stock = merged.method
            val before = stock.body()
            // The list is what the merging left on its last step, read right before the copy.
            assertEquals(where, LIST, before[merged.copy - 1].getReference<FieldReference>()?.type)
            assertEquals(where, merged.list, (before[merged.copy - 1] as OneRegisterInstruction).registerA)

            hideShareSuggestionsPatch.execute(context)

            val method = context.mutableClassDefBy(SHARE_REPOSITORY).findMutableMethodOf(stock)
            val after = method.body()
            assertEquals(where, stock.implementation!!.registerCount, method.implementation!!.registerCount)
            val asked = after.indices.filter { after[it].calls() == SHARE_PEOPLE }
            assertEquals(where, listOf(merged.copy), asked)
            val ask = asked.single()
            assertEquals(where, 1 to merged.list, (after[ask] as FiveRegisterInstruction).run { registerCount to registerC })
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, after[ask + 1].opcode)
            assertEquals(where, merged.list, (after[ask + 1] as OneRegisterInstruction).registerA)
            assertEquals(where, before[merged.copy].calls(), after[ask + 2].calls())
            assertEquals(where, before.codeKinds(), after.filterIndexed { at, _ -> at != ask && at != ask + 1 }.codeKinds())

            val stub = context.mutableClassDefBy(SHARE_SUGGESTIONS).methods.single { it.name == "isPerson" }.body()
            assertEquals(where, listOf(Opcode.INSTANCE_OF, Opcode.RETURN), stub.map { it.opcode })
            assertEquals(where, person, stub.first().getReference<TypeReference>()?.type)
            assertEquals(where, 1, status(context))
        }
    }

    /** A one-on-one chat is a chat to Threads as well, so none of the account's chats is taken for a person. */
    @Test
    fun `a chat is another class than a person`() {
        for (build in Fixtures.declaredBuilds()) {
            val person = cachedAs(build, "threads_user")
            val chat = cachedAs(build, "slide_thread")
            val kinds = FixtureDex.classes(build, setOf(person, chat))
            assertEquals(build.name, 2, kinds.size)
            assertEquals(build.name, kinds.getValue(person).superclass, kinds.getValue(chat).superclass)
            assertTrue(build.name, AccessFlags.FINAL.isSet(kinds.getValue(person).accessFlags))
        }
    }

    @Test
    fun `a merged list that is returned another way is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val merged = mergedShareList()
            context.mutableClassDefBy(SHARE_REPOSITORY).findMutableMethodOf(merged.method)
                .replaceInstruction(merged.copy + 1, "const/4 v${merged.list}, 0x0")
            assertRefused(build, context, "the copy of the merged list")
        }
    }

    @Test
    fun `a build that no longer loads both kinds together is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            for (method in context.mutableClassDefBy(SHARE_REPOSITORY).methods) {
                val body = method.body()
                for (at in body.indices.filter { body[it].getReference<StringReference>()?.string == SHARE_PERSON_KIND }) {
                    method.replaceInstruction(at, "const-string v${(body[at] as OneRegisterInstruction).registerA}, \"SlidePerson\"")
                }
            }
            assertRefused(build, context, "that reads the server's suggestions")
        }
    }

    private fun assertRefused(build: File, context: BytecodePatchContext, reason: String) {
        val error = assertThrows(build.name, PatchException::class.java) { hideShareSuggestionsPatch.execute(context) }
        assertTrue("${build.name}: ${error.message}", error.message.orEmpty().contains(reason))
        assertEquals(build.name, 0, status(context))
        val asked = context.mutableClassDefBy(SHARE_REPOSITORY).methods.filter { method -> method.body().any { it.calls() == SHARE_PEOPLE } }
        assertEquals(build.name, emptyList<String>(), asked.map { it.name })
    }

    /**
     * The class Threads' disk cache writes out as [kind]: in the method that puts the kind's name in
     * a JSON object, the class the entry is cast to right after.
     */
    private fun cachedAs(build: File, kind: String): String {
        val writer = classes(build).single { it.type == DISK_CACHE }.methods.single { method ->
            method.holdsString(kind) && method.body().any { it.opcode == Opcode.CHECK_CAST } &&
                method.parameterTypes.firstOrNull()?.toString() == LIST
        }.body()
        val named = writer.indexOfFirst { it.getReference<StringReference>()?.string == kind }
        return writer.drop(named).first { it.opcode == Opcode.CHECK_CAST }.getReference<TypeReference>()!!.type
    }

    private fun Instruction.calls(): String? = getReference<MethodReference>()?.toString()

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

    /** Opcodes without the alignment nops a payload carries, and a widened goto read as a goto. */
    private fun List<Instruction>.codeKinds(): List<Opcode> = filter { it.opcode != Opcode.NOP }.map {
        when (it.opcode) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> it.opcode
        }
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + classes(build))

    /**
     * The repository, the disk cache, and every class the repository's code builds or has built with
     * its superclass, so a class that isn't an entry is told apart as it is on the whole APK.
     */
    private fun classes(build: File): List<ClassDef> = fixtures.getOrPut(build) {
        val named = FixtureDex.classes(build, setOf(SHARE_REPOSITORY, DISK_CACHE))
        val built = named.getValue(SHARE_REPOSITORY).methods.flatMap { method ->
            listOf(method.returnType) + method.body().filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { it.getReference<TypeReference>()?.type }
        }.filter { it.startsWith("L") }.toSet() - named.keys
        val entries = FixtureDex.classes(build, built)
        val parents = entries.values.mapNotNull { it.superclass }.toSet() - built - named.keys
        named.values + entries.values + FixtureDex.classes(build, parents).values
    }

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideShareSuggestions" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        const val LIST = "Ljava/util/List;"
        const val ITERABLE = "Ljava/lang/Iterable;"
        const val DISK_CACHE = "Lcom/instagram/barcelona/share/data/messaging/ShareSheetNullStateDiskCache;"

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<List<ClassDef>>()
    }
}

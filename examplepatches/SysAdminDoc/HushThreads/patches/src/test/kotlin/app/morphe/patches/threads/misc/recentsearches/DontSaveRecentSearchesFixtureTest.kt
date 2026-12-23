/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.recentsearches

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.screenshot.holdsString
import app.morphe.util.RegisterLiveness
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Don't save recent searches on each declared build: the call that tells Meta's servers about a
 * search, the recent searches cache's add and the messages search's add, each found the way the
 * patch finds them, and each asking the extension first with everything else left as Threads
 * wrote it. 460's job that sends the phone's searches to the servers and then takes their list asks a
 * question of its own the same way, and the lambda that does its sending is left alone. A wrong or
 * missing anchor is refused before anything changes.
 */
class DontSaveRecentSearchesFixtureTest {
    @Test
    fun `each declared build asks the extension first wherever a search is saved`() {
        for (question in listOf(KEEP, ALLOW_SYNC)) {
            val asked = ExtensionDex.classDef(RECENT_SEARCHES).methods.single { it.name == question.substringAfter("->").substringBefore("(") }
            assertTrue(AccessFlags.STATIC.isSet(asked.accessFlags) && AccessFlags.PUBLIC.isSet(asked.accessFlags))
            assertEquals("", asked.parameterTypes.joinToString(""))
            assertEquals("Z", asked.returnType)
        }

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val classes = classes(build)
            val methods = classes.flatMap { it.methods }
            // Read apart from the patch: two methods send the endpoint. One takes the session, the
            // result's id and name and its type, and the other is a lambda. One class logs both of
            // the cache's lines, and one of its methods puts a new entry at the top of its list. The
            // messages search's one add does the same to its own list.
            val (uploads, registers) = methods.filter { it.holdsString(REGISTER_RECENT) }.partition { it.name == "invoke" }
            assertEquals("$where: methods sending $REGISTER_RECENT", 1, registers.size)
            assertEquals("$where: lambdas sending $REGISTER_RECENT", 1, uploads.size)
            val register = registers.single()
            assertEquals(where, "V", register.returnType)
            assertEquals(where, REGISTER_PARAMETERS, register.parameterTypes.take(REGISTER_PARAMETERS.size).map { it.toString() })
            val caches = classes.filter { cache ->
                cache.methods.any { it.holdsString(RECENT_CACHE) } && cache.methods.any { it.holdsString(RECENT_CACHE_FAILED) }
            }
            assertEquals("$where: recent searches caches", 1, caches.size)
            val adds = caches.single().methods.filter { it.isCacheAdd() }
            assertEquals("$where: the cache's adds", 1, adds.size)
            val messageAdds = classes.single { it.type == MESSAGES_SEARCH }.methods.filter { it.isMessagesAdd() }
            assertEquals("$where: the messages search's adds", 1, messageAdds.size)
            val writes = listOf(register, adds.single(), messageAdds.single())
            // The job is the one class made from the session that Threads tells about coming to the
            // front and that makes the lambda's owner. Its start was read by hand off each dump.
            val sync = classes.filter { job -> job.methods.any { it.name == "onAppForegrounded" } }
                .flatMap { it.methods }.single { it.signature() == BY_HAND_SYNC.getValue(code(build)) }
            // It reads when the list was last synced, sends the phone's searches if that's never, and
            // otherwise goes on to the sync, so leaving first thing holds back both.
            assertEquals(where, "V", sync.returnType)
            assertTrue(where, AccessFlags.STATIC.isSet(sync.accessFlags))

            val context = context(build)
            assertEquals(where, 0, status(context))
            assertEquals(
                where,
                writes.map { it.signature() },
                listOf(registerRecentSearch(), recentSearchAdd(), messagesRecentSearchAdd()).map { it.signature() },
            )
            dontSaveRecentSearchesPatch.execute(context)

            for ((stock, question) in writes.map { it to KEEP } + (sync to ALLOW_SYNC)) {
                val label = "$where ${stock.signature()}"
                // v0, which the check borrows, holds nothing Threads reads at the method's start.
                assertFalse(label, 0 in RegisterLiveness.of(stock).liveInto(0))
                val patched = context.mutable(stock)
                val body = patched.implementation!!.instructions.toList()
                assertEquals(label, stock.implementation!!.registerCount, patched.implementation!!.registerCount)
                assertEquals(label, Opcode.INVOKE_STATIC, body[0].opcode)
                assertEquals(label, question, body[0].getReference<MethodReference>().toString())
                assertEquals(label, Opcode.MOVE_RESULT, body[1].opcode)
                assertEquals(label, 0, (body[1] as OneRegisterInstruction).registerA)
                // A yes goes on to Threads' own first instruction; a no returns before it.
                assertEquals(label, Opcode.IF_NEZ, body[2].opcode)
                assertEquals(label, 0, (body[2] as OneRegisterInstruction).registerA)
                assertSame(label, body[4], (body[2] as BuilderOffsetInstruction).target.location.instruction)
                assertEquals(label, Opcode.RETURN_VOID, body[3].opcode)
                assertEquals(label, stock.body().codeKinds(), body.drop(4).codeKinds())
            }
            assertEquals(where, uploads.single().body().codeKinds(), context.mutable(uploads.single()).body().codeKinds())
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a job that no longer starts from the front is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val job = context.mutableClassDefBy(BY_HAND_SYNC.getValue(code(build)).substringBefore("->"))
            job.methods.remove(job.methods.single { it.name == "onAppForegrounded" })
            assertRefused(build, context, "found 0")
        }
    }

    @Test
    fun `a job with a second start is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sync = BY_HAND_SYNC.getValue(code(build))
            val job = context.mutableClassDefBy(sync.substringBefore("->"))
            val start = job.methods.single { it.signature() == sync }
            job.methods.add(
                ImmutableMethod(job.type, "again", start.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) },
                    "V", start.accessFlags, null, null, start.implementation).toMutable(),
            )
            assertRefused(build, context, "found 2")
        }
    }

    @Test
    fun `a lambda that no longer names the endpoint is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val lambda = context.mutable(classes(build).flatMap { it.methods }.single { it.name == "invoke" && it.holdsString(REGISTER_RECENT) })
            val at = lambda.body().indexOfFirst { it.getReference<StringReference>()?.string == REGISTER_RECENT }
            lambda.replaceInstruction(at, "const-string v${(lambda.body()[at] as OneRegisterInstruction).registerA}, \"fbsearch/other/\"")
            assertRefused(build, context, "for the searches saved on the phone, found 0")
        }
    }

    private fun assertRefused(build: File, context: BytecodePatchContext, because: String) {
        val error = assertThrows(build.name, PatchException::class.java) { dontSaveRecentSearchesPatch.execute(context) }
        assertTrue(error.message.orEmpty(), error.message.orEmpty().contains(because))
        assertNothingChanged(build.name, context)
    }

    @Test
    fun `a sender that no longer names the endpoint is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val register = context.mutable(registerRecentSearch())
            val at = register.body().indexOfFirst { it.getReference<StringReference>()?.string == REGISTER_RECENT }
            assertTrue(build.name, at >= 0)
            val kept = (register.body()[at] as OneRegisterInstruction).registerA
            register.replaceInstruction(at, "const-string v$kept, \"fbsearch/other/\"")
            val error = assertThrows(build.name, PatchException::class.java) { dontSaveRecentSearchesPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("expected one method sending"))
            assertNothingChanged(build.name, context)
        }
    }

    @Test
    fun `a cache with no add of its own is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val add = context.mutable(recentSearchAdd())
            val at = add.implementation!!.instructions.indexOfFirst { it.getReference<MethodReference>()?.toString() == LIST_ADD_AT }
            assertTrue(build.name, at >= 0)
            add.removeInstruction(at)
            val error = assertThrows(build.name, PatchException::class.java) { dontSaveRecentSearchesPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("expected one add"))
            assertNothingChanged(build.name, context)
        }
    }

    @Test
    fun `a messages search with a second add is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val remove = context.mutableClassDefBy(MESSAGES_SEARCH).methods.first {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && !it.isMessagesAdd() && it.implementation != null
            }
            remove.addInstructions(0, "invoke-virtual { v0, v0, v0 }, $ABSTRACT_LIST_ADD_AT")
            val error = assertThrows(build.name, PatchException::class.java) { dontSaveRecentSearchesPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("expected one add"))
            assertNothingChanged(build.name, context)
        }
    }

    /** Nothing asks the extension and the status stays off. */
    private fun assertNothingChanged(where: String, context: BytecodePatchContext) {
        assertEquals(where, 0, status(context))
        val asked = context.classDefsForTests().flatMap { it.methods }.filter { method ->
            method.implementation?.instructions?.any { it.getReference<MethodReference>()?.definingClass == RECENT_SEARCHES } == true
        }
        assertEquals(where, emptyList<String>(), asked.map { it.signature() })
    }

    private fun BytecodePatchContext.classDefsForTests(): List<ClassDef> =
        fixtureTypes.map { mutableClassDefBy(it) }

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    /** Opcodes without the alignment nops a payload carries, and a widened goto read as a goto. */
    private fun List<Instruction>.codeKinds(): List<Opcode> = filter { it.opcode != Opcode.NOP }.map {
        when (it.opcode) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> it.opcode
        }
    }

    private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun BytecodePatchContext.mutable(method: Method) = mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + classes(build)).also {
        fixtureTypes = classes(build).map { classDef -> classDef.type }
    }

    private var fixtureTypes: List<String> = emptyList()

    private fun classes(build: File): List<ClassDef> = fixtures.getOrPut(build) {
        val named = FixtureDex.classesWhere(build, { true }) { method ->
            method.definingClass == MESSAGES_SEARCH || method.holdsString(REGISTER_RECENT) ||
                method.holdsString(RECENT_CACHE) || method.holdsString(RECENT_CACHE_FAILED)
        }
        val lambda = named.single { owner -> owner.methods.any { it.name == "invoke" && it.holdsString(REGISTER_RECENT) } }.type
        // Whatever is made from the session and makes the lambda, then whatever makes that.
        val uploaders = FixtureDex.classesWhere(build, { true }) { it.isSessionConstructor() && it.makes(setOf(lambda)) }
        val owners = uploaders.map { it.type }.toSet()
        val jobs = FixtureDex.classesWhere(build, { true }) { it.isSessionConstructor() && it.makes(owners) }
        (named + uploaders + jobs).distinctBy { it.type }
    }

    private fun Method.isSessionConstructor() =
        name == "<init>" && parameterTypes.map { it.toString() } == listOf("Lcom/instagram/common/session/UserSession;")

    private fun Method.makes(types: Set<String>) = implementation?.instructions?.any {
        it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type in types
    } == true

    /** The build's version code, as its fixture's name ends. */
    private fun code(build: File) = build.nameWithoutExtension.substringAfterLast('-')

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "dontSaveRecentSearches" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        const val ALLOW_SYNC = "$RECENT_SEARCHES->allowSync()Z"

        /** Where the job starts, read by hand off each build's dump. */
        val BY_HAND_SYNC = mapOf(
            "513008701" to "LX/17j;->A02(LX/17j;)V",
            "513008705" to "LX/016k;->A02(LX/016k;)V",
            "513008725" to "LX/017e;->A02(LX/017e;)V",
            "513008726" to "LX/17j;->A02(LX/17j;)V",
        )

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<List<ClassDef>>()
    }
}

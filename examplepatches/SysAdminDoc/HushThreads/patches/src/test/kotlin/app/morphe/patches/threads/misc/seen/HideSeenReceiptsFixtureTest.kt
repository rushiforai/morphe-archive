/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.seen

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.screenshot.holdsString
import app.morphe.util.RegisterLiveness
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide that you've seen messages on each declared build: the one method that sends a chat's seen
 * receipt is the one the mark-read task runs, and it asks the extension first, everything after
 * that as Threads wrote it. Threads takes the null it answers on a yes for a receipt that went out.
 * A missing or second sender is refused before anything changes.
 */
class HideSeenReceiptsFixtureTest {
    @Test
    fun `each declared build asks the extension before it sends a seen receipt`() {
        val hold = ExtensionDex.classDef(SEEN_RECEIPTS).methods.single { it.name == "hold" }
        assertTrue(AccessFlags.STATIC.isSet(hold.accessFlags) && AccessFlags.PUBLIC.isSet(hold.accessFlags))
        assertEquals("", hold.parameterTypes.joinToString(""))
        assertEquals("Z", hold.returnType)

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            assertEquals(where, 0, status(context))
            val sender = seenSender()
            assertEquals(where, THREAD_ACTIONS, sender.definingClass)
            val stock = classes(build).flatMap { it.methods }.single { it.signature() == sender.signature() }
            // Read apart from the patch: the task that marks a chat read calls the sender, and Threads
            // keeps the name that task reports its failures under.
            val asked = task(build).body().count { it.getReference<MethodReference>()?.toString() == stock.signature() }
            assertEquals("$where: the mark-read task's calls of the sender", 1, asked)
            // v0, which the question borrows, holds nothing Threads reads at the method's start.
            assertFalse(where, 0 in RegisterLiveness.of(stock).liveInto(0))

            hideSeenReceiptsPatch.execute(context)

            val body = sender.body()
            assertEquals(where, stock.implementation!!.registerCount, sender.implementation!!.registerCount)
            assertEquals(where, Opcode.INVOKE_STATIC, body[0].opcode)
            assertEquals(where, HOLD_SEEN, body[0].getReference<MethodReference>().toString())
            assertEquals(where, Opcode.MOVE_RESULT, body[1].opcode)
            assertEquals(where, 0, (body[1] as OneRegisterInstruction).registerA)
            // A no goes on to Threads' own first instruction; a yes answers null before it.
            assertEquals(where, Opcode.IF_EQZ, body[2].opcode)
            assertEquals(where, 0, (body[2] as OneRegisterInstruction).registerA)
            assertSame(where, body[5], (body[2] as BuilderOffsetInstruction).target.location.instruction)
            assertEquals(where, Opcode.CONST_4, body[3].opcode)
            assertEquals(where, 0 to 0, (body[3] as OneRegisterInstruction).registerA to (body[3] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(where, Opcode.RETURN_OBJECT, body[4].opcode)
            assertEquals(where, 0, (body[4] as OneRegisterInstruction).registerA)
            assertEquals(where, stock.body().codeKinds(), body.drop(5).codeKinds())
            assertEquals(where, 1, status(context))
        }
    }

    /**
     * What the null relies on: the task hands the sender's answer to one method, which reads an
     * answer only when there is one. So a null finishes the task instead of failing it, and Threads
     * neither retries the receipt nor turns the chat unread.
     */
    @Test
    fun `each declared build takes a null answer for a receipt that went out`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val called = task(build).body().mapNotNull { it.getReference<MethodReference>() }
                .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString).takesAnswer() }
                .map { it.toString() }.distinct()
            assertEquals("$where: what the mark-read task hands its answer to: $called", 1, called.size)
            val type = called.single().substringBefore("->")
            val handler = FixtureDex.classes(build, setOf(type)).getValue(type).methods
                .single { it.signature() == called.single() }
            val answer = handler.parameterRegisterNumber(ANSWER)
            val body = handler.body()
            val read = body.indices.single { body[it].getReference<MethodReference>()?.toString() == READ_ANSWER }
            assertEquals("$where: what's read is the answer", answer, (body[read] as FiveRegisterInstruction).registerD)
            assertEquals("$where: before reading it", Opcode.IF_EQZ, body[read - 1].opcode)
            assertEquals("$where: before reading it", answer, (body[read - 1] as OneRegisterInstruction).registerA)
        }
    }

    @Test
    fun `a sender that no longer names the mutation is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sender = seenSender()
            val at = sender.body().indexOfFirst { it.getReference<StringReference>()?.string == SEEN_MUTATION }
            val kept = (sender.body()[at] as OneRegisterInstruction).registerA
            sender.replaceInstruction(at, "const-string v$kept, \"BcnOtherMutation\"")
            val error = assertThrows(build.name, PatchException::class.java) { hideSeenReceiptsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().endsWith("found 0"))
            assertNothingChanged(build, context)
        }
    }

    @Test
    fun `a second sender is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val stock = classes(build).single { classDef -> classDef.methods.any { it.sendsSeen() } }
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build) + copy(stock, "Lapp/morphe/test/SecondSender;"))
            val error = assertThrows(build.name, PatchException::class.java) { hideSeenReceiptsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().endsWith("found 2"))
            assertNothingChanged(build, context)
        }
    }

    /** The coroutine that marks a chat read. */
    private fun task(build: File): Method = classes(build).flatMap { it.methods }.single { it.holdsString(SEEN_TASK) }

    /** Whether these are the parameters of the method an answer is handed to, the answer being the fourth. */
    private fun List<String>.takesAnswer() = size == 6 && first() == "Lcom/instagram/common/session/UserSession;" &&
        drop(ANSWER) == listOf("Ljava/lang/Object;", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function1;")

    /** [stock]'s methods in a class of another name. */
    private fun copy(stock: ClassDef, type: String): ClassDef = ImmutableClassDef(
        type, stock.accessFlags, stock.superclass, stock.interfaces, stock.sourceFile, stock.annotations,
        emptyList<Field>(),
        stock.methods.map {
            ImmutableMethod(type, it.name, it.parameters, it.returnType, it.accessFlags, it.annotations,
                it.hiddenApiRestrictions, it.implementation)
        },
    )

    /** Nothing asks the extension and the status stays off. */
    private fun assertNothingChanged(build: File, context: BytecodePatchContext) {
        assertEquals(build.name, 0, status(context))
        val asked = classes(build).map { context.mutableClassDefBy(it.type) }.flatMap { it.methods }.filter { method ->
            method.implementation?.instructions?.any { it.getReference<MethodReference>()?.toString() == HOLD_SEEN } == true
        }
        assertEquals(build.name, emptyList<String>(), asked.map { it.signature() })
    }

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

    /** Opcodes without the alignment nops a payload carries, and a widened goto read as a goto. */
    private fun List<Instruction>.codeKinds(): List<Opcode> = filter { it.opcode != Opcode.NOP }.map {
        when (it.opcode) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> it.opcode
        }
    }

    private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + classes(build))

    private fun classes(build: File): List<ClassDef> = fixtures.getOrPut(build) {
        FixtureDex.classesWhere(build, { true }) { method ->
            method.holdsString(SEEN_TASK) || method.holdsString(SEEN_MUTATION)
        }
    }

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideSeen" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        /** The class of everything Threads sends about a chat, whose name it keeps. */
        const val THREAD_ACTIONS = "Lcom/instagram/barcelona/messaging/slidesend/api/BcnThreadActionSender;"

        /** The name the task that marks a chat read reports its failures under. */
        const val SEEN_TASK = "BcnMarkThreadReadMutationProcessor"
        const val READ_ANSWER = "Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;"
        const val ANSWER = 3

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<List<ClassDef>>()
    }
}

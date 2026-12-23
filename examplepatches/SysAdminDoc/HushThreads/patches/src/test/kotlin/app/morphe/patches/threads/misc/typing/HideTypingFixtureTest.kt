/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.typing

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
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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
 * Hide that you're typing on each declared build: the one method that tells a chat you're typing is
 * the one the chat's own repository calls, and it asks the extension first with its typing flag,
 * everything after that as Threads wrote it. A missing or second sender is refused before anything
 * changes.
 */
class HideTypingFixtureTest {
    @Test
    fun `each declared build asks the extension before it tells a chat you're typing`() {
        val hold = ExtensionDex.classDef(TYPING_STATUS).methods.single { it.name == "hold" }
        assertTrue(AccessFlags.STATIC.isSet(hold.accessFlags) && AccessFlags.PUBLIC.isSet(hold.accessFlags))
        assertEquals("I", hold.parameterTypes.joinToString(""))
        assertEquals("Z", hold.returnType)

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            // Read apart from the patch: Threads keeps the chat repository's name, and its one method
            // taking a wait, a chat and a flag hands them to the sender.
            val called = classes(build).single { it.type == CHAT_REPOSITORY }.methods
                .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == TYPING_PARAMETERS }
                .flatMap { it.body() }
                .mapNotNull { it.getReference<MethodReference>() }
                .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == TYPING_PARAMETERS }
                .map { it.toString() }
            assertEquals("$where: senders the repository calls: $called", 1, called.size)

            val context = context(build)
            assertEquals(where, 0, status(context))
            val stock = classes(build).flatMap { it.methods }.single { it.signature() == called.single() }
            val sender = typingSender()
            assertEquals(where, stock.signature(), sender.signature())
            val flag = stock.parameterRegisterNumber(2)
            assertSendsFlag(where, stock, flag)
            // v0, which the question borrows, holds nothing Threads reads at the method's start.
            assertFalse(where, 0 in RegisterLiveness.of(stock).liveInto(0))

            hideTypingPatch.execute(context)

            val body = sender.body()
            assertEquals(where, stock.implementation!!.registerCount, sender.implementation!!.registerCount)
            assertEquals(where, Opcode.INVOKE_STATIC_RANGE, body[0].opcode)
            assertEquals(where, HOLD_TYPING, body[0].getReference<MethodReference>().toString())
            assertEquals(where, flag to 1, (body[0] as RegisterRangeInstruction).run { startRegister to registerCount })
            assertEquals(where, Opcode.MOVE_RESULT, body[1].opcode)
            assertEquals(where, 0, (body[1] as OneRegisterInstruction).registerA)
            // A no goes on to Threads' own first instruction; a yes returns before it.
            assertEquals(where, Opcode.IF_EQZ, body[2].opcode)
            assertEquals(where, 0, (body[2] as OneRegisterInstruction).registerA)
            assertSame(where, body[4], (body[2] as BuilderOffsetInstruction).target.location.instruction)
            assertEquals(where, Opcode.RETURN_VOID, body[3].opcode)
            assertEquals(where, stock.body().codeKinds(), body.drop(4).codeKinds())
            assertEquals(where, 1, status(context))
        }
    }

    /** The flag the question reads is what goes out as the mutation's [TYPING_FIELD]. */
    private fun assertSendsFlag(where: String, stock: Method, flag: Int) {
        val body = stock.body()
        val field = body.indexOfFirst { it.getReference<StringReference>()?.string == TYPING_FIELD }
        val boxed = body.take(field).last { it.getReference<MethodReference>()?.toString() == BOX_INT }
        val handed = if (boxed is RegisterRangeInstruction) boxed.startRegister
        else (boxed as FiveRegisterInstruction).registerC
        assertEquals("$where: $TYPING_FIELD is read from", flag, handed)
    }

    @Test
    fun `a sender that no longer names the mutation is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sender = typingSender()
            val at = sender.body().indexOfFirst { it.getReference<StringReference>()?.string == TYPING_MUTATION }
            val kept = (sender.body()[at] as OneRegisterInstruction).registerA
            sender.replaceInstruction(at, "const-string v$kept, \"BcnOtherMutation\"")
            val error = assertThrows(build.name, PatchException::class.java) { hideTypingPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().endsWith("found 0"))
            assertNothingChanged(build, context)
        }
    }

    @Test
    fun `a second sender is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val stock = classes(build).single { classDef -> classDef.methods.any { it.sendsTyping() } }
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build) + copy(stock, "Lapp/morphe/test/SecondSender;"))
            val error = assertThrows(build.name, PatchException::class.java) { hideTypingPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().endsWith("found 2"))
            assertNothingChanged(build, context)
        }
    }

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
            method.implementation?.instructions?.any { it.getReference<MethodReference>()?.toString() == HOLD_TYPING } == true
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
            method.definingClass == CHAT_REPOSITORY || method.holdsString(TYPING_MUTATION)
        }
    }

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideTyping" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        const val CHAT_REPOSITORY = "Lcom/instagram/barcelona/messaging/chat/data/ChatRepository;"
        const val BOX_INT = "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;"

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<List<ClassDef>>()
    }
}

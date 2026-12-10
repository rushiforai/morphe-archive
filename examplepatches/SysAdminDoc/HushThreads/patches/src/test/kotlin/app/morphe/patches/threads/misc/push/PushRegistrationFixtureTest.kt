/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.push

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fix notification setup crash on each declared build: the one method that aims an Intent at
 * Google's placeholder package wraps it in a broadcast PendingIntent with no mutability flag, which
 * Android 12 and later refuse for an app that targets them. After the patch that call asks the
 * extension instead, on the same registers, and nothing else in the method moves.
 */
class PushRegistrationFixtureTest {
    @Test
    fun `each declared build's push sign-up asks the extension for its broadcast`() {
        val extension = ExtensionDex.classDef(PUSH_REGISTRATION).methods.single { it.name == "immutableBroadcast" }
        assertTrue(AccessFlags.STATIC.isSet(extension.accessFlags) && AccessFlags.PUBLIC.isSet(extension.accessFlags))
        assertEquals(IMMUTABLE_BROADCAST, extension.signature())

        val builds = Fixtures.declaredBuilds()
        assertEquals("one build of each declared version and ABI", AppCompatibilities.THREADS_TARGET_VERSION_CODES.size, builds.size)
        for (build in builds) {
            val where = build.name
            val classes = FixtureDex.classesWhere(build, { true }) { it.loads(INVALID_PACKAGE) }
            // Read apart from the patch: one method holds the placeholder package, and it makes
            // one getBroadcast call.
            val methods = classes.flatMap { it.methods }.filter { it.loads(INVALID_PACKAGE) }
            assertEquals("$where: methods holding $INVALID_PACKAGE", 1, methods.size)
            val stock = methods.single()
            val stockBody = stock.body()
            val calls = stockBody.indices.filter { stockBody[it].calls(GET_BROADCAST) }
            assertEquals("$where: getBroadcast calls", 1, calls.size)
            val call = calls.single()
            val arguments = stockBody[call].arguments()
            // Threads passes no mutability flag: every value its flags can hold there is a 0.
            val flags = stock.reaching(call, setOf(arguments[3]))
            assertFalse(where, flags.fromEntry)
            assertTrue("$where: the flags Threads passes", flags.writes.isNotEmpty() &&
                flags.writes.all { (stockBody[it] as? NarrowLiteralInstruction)?.narrowLiteral == 0 })
            // The intent it wraps is the one it aimed at the placeholder package.
            val aims = (0 until call).filter { stockBody[it].calls(SET_PACKAGE) && stockBody[it].arguments().first() == arguments[2] }
            assertEquals("$where: setPackage on the wrapped intent", 1, aims.size)

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            assertEquals(where, 0, status(context))
            assertEquals(where, call, context.pushSignUpBroadcast().call)
            fixPushRegistrationPatch.execute(context)

            val patched = context.mutableClassDefBy(stock.definingClass).methods.single { it.signature() == stock.signature() }
            val body = patched.body()
            assertEquals(where, stock.implementation!!.registerCount, patched.implementation!!.registerCount)
            assertEquals(where, stockBody.size, body.size)
            val form = if (stockBody[call].opcode == Opcode.INVOKE_STATIC_RANGE) Opcode.INVOKE_STATIC_RANGE else Opcode.INVOKE_STATIC
            assertEquals(where, form, body[call].opcode)
            assertEquals(where, IMMUTABLE_BROADCAST, body[call].getReference<MethodReference>().toString())
            assertEquals("$where: the same registers in the same order", arguments, body[call].arguments())
            // Everything else, the intent and its target included, is as Threads wrote it.
            assertEquals(where, stockBody.map { it.opcode }.filterIndexed { i, _ -> i != call }, body.map { it.opcode }.filterIndexed { i, _ -> i != call })
            assertEquals(where, 1, status(context))
        }
    }

    private fun Method.loads(value: String): Boolean =
        implementation?.instructions?.any { it.getReference<StringReference>()?.string == value } == true

    private fun Instruction.calls(signature: String): Boolean =
        (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE || opcode == Opcode.INVOKE_VIRTUAL ||
            opcode == Opcode.INVOKE_VIRTUAL_RANGE) && getReference<MethodReference>()?.toString() == signature

    private fun Instruction.arguments(): List<Int> = when (this) {
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> emptyList()
    }

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    private fun MethodReference.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "fixPushRegistration" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral
}

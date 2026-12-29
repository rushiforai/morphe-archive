package me.toidicakhia.patches.locket.reply

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.writer.io.FileDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import com.android.tools.smali.smali.Smali
import com.android.tools.smali.smali.SmaliOptions
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketReplyActivityResultPatchTest {
    @Test fun originalParametersArePreservedAndNativeClassAssembles() {
        val root = File("/tmp/bloomcode/locket262")
        val dir = File.createTempFile("locket-reply-result", "dex").apply { delete() }
        val options = SmaliOptions().apply { apiLevel = 32; outputDexFile = dir.absolutePath }
        assertTrue(Smali.assemble(options, File(root, "smali/classes/p93.smali").absolutePath))
        val classDef = DexFileFactory.loadDexFile(dir, Opcodes.forApi(32)).classes.single()
        val original = classDef.methods.single {
            it.name == "onActivityResult" && it.parameterTypes == listOf("I", "I", "Landroid/content/Intent;")
        }
        val mutableClass = classDef.toMutable()
        val method = mutableClass.methods.single {
            it.name == "onActivityResult" && it.parameterTypes == listOf("I", "I", "Landroid/content/Intent;")
        }
        val before = original.implementation!!.instructions.toList()
        assertEquals(1, method.implementation!!.registerCount - 4)
        installReplyActivityResultGuard(method)
        val after = method.instructions.toList()
        assertEquals(before.size + 7, after.size)
        assertEquals(before.map(::instructionShape), after.drop(7).map(::instructionShape))
        val call = after.take(7).filterIsInstance<FiveRegisterInstruction>().single()
        val owned = after.take(7).filterIsInstance<RegisterRangeInstruction>().single()
        val stockCall = before.single {
            (it as? ReferenceInstruction)?.reference?.toString() ==
                "Landroid/app/Activity;->onActivityResult(IILandroid/content/Intent;)V"
        } as FiveRegisterInstruction
        assertEquals(stockCall.registerD, owned.startRegister)
        assertEquals(1, owned.registerCount)
        assertEquals(listOf(stockCall.registerD, stockCall.registerE, stockCall.registerF),
            listOf(call.registerC, call.registerD, call.registerE))
        assertEquals(3, call.registerCount)
        assertEquals("Lme/toidicakhia/extension/locket/reply/LocketReplyToLocketBridge;->isOwnedRequest(I)Z",
            (owned as ReferenceInstruction).reference.toString())
        assertEquals("Lme/toidicakhia/extension/locket/reply/LocketReplyToLocketBridge;->handleActivityResult(IILandroid/content/Intent;)Z",
            (call as ReferenceInstruction).reference.toString())
        val pool = DexPool(Opcodes.forApi(32))
        pool.internClass(mutableClass)
        val output = File.createTempFile("locket-reply-result-octets", ".dex")
        pool.writeTo(FileDataStore(output))
        assertTrue(output.length() > 100)
        output.delete()
        dir.delete()
    }

    private fun instructionShape(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): List<Any?> = listOf(
        instruction.opcode.name,
        instruction.codeUnits,
        when (instruction) {
            is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD,
                instruction.registerE, instruction.registerF, instruction.registerG, instruction.registerCount)
            is RegisterRangeInstruction -> listOf(instruction.startRegister, instruction.registerCount)
            is TwoRegisterInstruction -> listOf(instruction.registerA, instruction.registerB)
            is OneRegisterInstruction -> listOf(instruction.registerA)
            else -> null
        },
        (instruction as? ReferenceInstruction)?.reference?.toString(),
        (instruction as? WideLiteralInstruction)?.wideLiteral,
        (instruction as? NarrowLiteralInstruction)?.narrowLiteral,
    )
}

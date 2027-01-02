package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LocketPostCaptureTimeDisplayPatchTest {
    @Test fun nativeCaptureAccessorAndPatchedFormatterAssemble() {
        val model = nativeModel()
        val history = nativeHistory()
        validateNativeCaptureModel(model)
        patchHistoryByline(history.methods.single())

        val opcodes = Opcodes.forApi(27)
        val store = MemoryDataStore()
        DexPool(opcodes).apply {
            internClass(model)
            internClass(history)
            writeTo(store)
        }
        val classes = DexBackedDexFile.fromInputStream(opcodes, store.readAt(0)).classes
        val modelCode = classes.single { it.type == "Lhm7;" }.methods.single().implementation!!.instructions.toList()
        assertEquals("Lhm7;->e:J", (modelCode[2] as ReferenceInstruction).reference.toString())
        assertEquals(Opcode.IGET_WIDE, modelCode[2].opcode)
        assertInvoke(modelCode[3], Opcode.INVOKE_STATIC,
            "Ljava/time/Instant;->ofEpochSecond(JJ)Ljava/time/Instant;", 2, 3, 0, 1)

        val implementation = classes.single { it.type == "Lel7;" }.methods.single().implementation!!
        assertEquals(30, implementation.registerCount)
        val code = implementation.instructions.toList()
        val formatter = code.indices.single {
            (code[it] as? ReferenceInstruction)?.reference?.toString() == NATIVE_FORMATTER
        }
        assertInvoke(code[formatter - 5], Opcode.INVOKE_VIRTUAL, "Lhm7;->e()Ljava/time/Instant;", 12)
        assertEquals(4, moveResultRegister(code[formatter - 4]))
        assertInvoke(code[formatter - 3], Opcode.INVOKE_VIRTUAL, "Ljava/lang/Object;->getClass()Ljava/lang/Class;", 4)
        assertInvoke(code[formatter - 2], Opcode.INVOKE_STATIC,
            "Lme/toidicakhia/extension/locket/displaytime/PostCaptureTimeBridge;" +
                "->captureTimeWithRevision(Ljava/lang/Object;Ljava/lang/Object;)Ljava/time/Instant;", 9, 4)
        assertEquals(4, moveResultRegister(code[formatter - 1]))
        assertInvoke(code[formatter], Opcode.INVOKE_STATIC, NATIVE_FORMATTER, 4, 7, 9)
        assertEquals(4, moveResultRegister(code[formatter + 1]))
    }

    @Test fun detailedTimestampComposesWithCaptureEditorInEitherOrder() {
        for (detailedFirst in listOf(true, false)) {
            val history = nativeHistory()
            val method = history.methods.single()
            fun addDetailed() {
                method.addInstruction(historyFormatterIndex(method) + 1,
                    "invoke-static {v4}, $DETAILED_HISTORY_FORMATTER")
            }
            if (detailedFirst) addDetailed()
            patchHistoryByline(method)
            if (!detailedFirst) addDetailed()
            val store = MemoryDataStore()
            val opcodes = Opcodes.forApi(27)
            DexPool(opcodes).apply {
                internClass(history)
                writeTo(store)
            }
            val code = DexBackedDexFile.fromInputStream(opcodes, store.readAt(0))
                .classes.single().methods.single().implementation!!.instructions.toList()
            val native = code.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() == NATIVE_FORMATTER
            }
            assertInvoke(code[native + 1], Opcode.INVOKE_STATIC, DETAILED_HISTORY_FORMATTER, 4)
            assertEquals(4, moveResultRegister(code[native + 2]))
        }
    }

    @Test fun accessorThatDoesNotConstructFromAnEpochIsRejected() {
        val model = nativeModel("""
            iget-wide v2, p0, Lhm7;->e:J
            invoke-static {}, Ljava/time/Instant;->now()Ljava/time/Instant;
            move-result-object v4
            return-object v4
        """.trimIndent())
        assertFailsWith<PatchException> { validateNativeCaptureModel(model) }
    }

    @Test fun accessorThatIgnoresThePersistedEpochIsRejected() {
        val model = nativeModel("""
            const-wide/16 v2, 0
            invoke-static {v2, v3}, Ljava/time/Instant;->ofEpochSecond(J)Ljava/time/Instant;
            move-result-object v4
            return-object v4
        """.trimIndent())
        assertFailsWith<PatchException> { validateNativeCaptureModel(model) }
    }

    @Test fun singleLongEpochFactoryIsAlsoAccepted() {
        validateNativeCaptureModel(nativeModel("""
            iget-wide v2, p0, Lhm7;->e:J
            invoke-static {v2, v3}, Ljava/time/Instant;->ofEpochSecond(J)Ljava/time/Instant;
            move-result-object v4
            return-object v4
        """.trimIndent()))
    }

    @Test fun mutableEpochFieldIsRejected() {
        assertFailsWith<PatchException> { validateNativeCaptureModel(nativeModel(epochIsFinal = false)) }
    }

    @Test fun formatterWithSwappedTimestampArgumentsIsRejected() {
        val history = nativeHistory(formatterRegisters = "v7, v4, v9")
        assertFailsWith<PatchException> { patchHistoryByline(history.methods.single()) }
    }

    private fun nativeModel(
        accessor: String = """
            iget v0, p0, Lhm7;->f:I
            int-to-long v0, v0
            iget-wide v2, p0, Lhm7;->e:J
            invoke-static {v2, v3, v0, v1}, Ljava/time/Instant;->ofEpochSecond(JJ)Ljava/time/Instant;
            move-result-object v4
            return-object v4
        """.trimIndent(),
        epochIsFinal: Boolean = true,
    ) = dexClass(
        "Lhm7;", "e", emptyList(), "Ljava/time/Instant;", 5, accessor,
        listOf(
            ImmutableField("Lhm7;", "e", "J", if (epochIsFinal) PUBLIC_FINAL else PUBLIC, null, null, null),
            ImmutableField("Lhm7;", "f", "I", PUBLIC_FINAL, null, null, null),
        ),
    )

    private fun nativeHistory(formatterRegisters: String = "v4, v7, v9") = dexClass(
        "Lel7;", "invoke", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;", 30,
        """
            move-object/from16 v12, p1
            check-cast v12, Lhm7;
            move-object/from16 v9, p2
            check-cast v9, Lso6;
            invoke-static {}, Ljava/time/Instant;->now()Ljava/time/Instant;
            move-result-object v7
            invoke-virtual {v12}, Lhm7;->e()Ljava/time/Instant;
            move-result-object v4
            invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            invoke-static {$formatterRegisters}, $NATIVE_FORMATTER
            move-result-object v4
            return-object v4
        """.trimIndent(),
    )

    private fun dexClass(
        type: String, name: String, parameters: List<String>, returnType: String,
        registers: Int, body: String, fields: List<Field> = emptyList(),
    ) = ImmutableClassDef(
        type, PUBLIC, "Ljava/lang/Object;", emptyList(), null, emptySet(), fields,
        listOf(ImmutableMethod(type, name, parameters.map { ImmutableMethodParameter(it, null, null) },
            returnType, PUBLIC_FINAL, null, null, MutableMethodImplementation(registers))),
    ).toMutable().apply { methods.single().addInstructions(0, body) }

    private fun assertInvoke(insn: Instruction, opcode: Opcode, descriptor: String, vararg registers: Int) {
        assertEquals(opcode, insn.opcode)
        assertEquals(descriptor, (insn as ReferenceInstruction).reference.toString())
        val call = insn as FiveRegisterInstruction
        assertEquals(registers.toList(),
            listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount))
    }

    private fun moveResultRegister(insn: Instruction): Int {
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insn.opcode)
        return (insn as OneRegisterInstruction).registerA
    }

    private companion object {
        val PUBLIC = AccessFlags.PUBLIC.value
        val PUBLIC_FINAL = PUBLIC or AccessFlags.FINAL.value
        const val NATIVE_FORMATTER = "Lsfa;->J(Ljava/time/Instant;Ljava/time/Instant;Lso6;)Ljava/lang/String;"
    }
}

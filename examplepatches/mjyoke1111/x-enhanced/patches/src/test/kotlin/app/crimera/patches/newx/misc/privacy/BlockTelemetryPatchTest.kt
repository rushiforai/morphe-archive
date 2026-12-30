package app.crimera.patches.newx.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BlockTelemetryPatchTest {
    private val blockerDescriptor =
        "Lapp/morphe/extension/newx/misc/ScribesTelemetryBlocker;->shouldBlockTelemetry()Z"

    @Test
    fun `resolves WorkManager Result success method from ScribesWorker doWork and hooks entry`() {
        val doWork =
            MutableMethod(
                ImmutableMethod(
                    "Lcom/x/scribing/workmanager/ScribesWorker;",
                    "doWork",
                    listOf(ImmutableMethodParameter("Lkotlin/coroutines/Continuation;", emptySet(), null)),
                    "Ljava/lang/Object;",
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    MethodImplementationBuilder(16).apply {
                        addInstruction("instance-of v0, v15, Lcom/x/scribing/workmanager/n;".toInstruction())
                        addInstruction("move-exception v0".toInstruction())
                        addInstruction("invoke-static {}, Landroidx/work/w;->a()Landroidx/work/v;".toInstruction())
                        addInstruction("move-result-object v14".toInstruction())
                        addInstruction("return-object v14".toInstruction())
                        addInstruction("new-instance v14, Landroidx/work/u;".toInstruction())
                        addInstruction("invoke-direct {v14}, Landroidx/work/u;-><init>()V".toInstruction())
                        addInstruction("return-object v14".toInstruction())
                    }.methodImplementation,
                ),
            )

        val resultSuccess = resolveWorkResultSuccessMethod(doWork)
        assertEquals("Landroidx/work/w;->a()Landroidx/work/v;", resultSuccess.toString())

        injectScribesWorkerBlockHook(doWork, resultSuccess)
        val insns = doWork.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC, insns[0].opcode)
        assertEquals(blockerDescriptor, insns[0].getReference<MethodReference>().toString())
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        val branch = insns[2] as BuilderOffsetInstruction
        assertEquals(6, branch.target.location.index)
        assertEquals(Opcode.INVOKE_STATIC, insns[3].opcode)
        assertEquals("Landroidx/work/w;->a()Landroidx/work/v;", insns[3].getReference<MethodReference>().toString())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[4].opcode)
        assertEquals(Opcode.RETURN_OBJECT, insns[5].opcode)
        assertEquals(
            (insns[4] as OneRegisterInstruction).registerA,
            (insns[5] as OneRegisterInstruction).registerA,
        )
        assertEquals(Opcode.INSTANCE_OF, insns[6].opcode)
    }

    @Test
    fun `fails closed if doWork has no WorkManager Result success static call`() {
        val doWork =
            ImmutableMethod(
                "Lcom/x/scribing/workmanager/ScribesWorker;",
                "doWork",
                listOf(ImmutableMethodParameter("Lkotlin/coroutines/Continuation;", emptySet(), null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                MethodImplementationBuilder(4).apply {
                    addInstruction("new-instance v0, Landroidx/work/u;".toInstruction())
                    addInstruction("invoke-direct {v0}, Landroidx/work/u;-><init>()V".toInstruction())
                    addInstruction("return-object v0".toInstruction())
                }.methodImplementation,
            )

        assertFailsWith<PatchException> {
            resolveWorkResultSuccessMethod(doWork)
        }
    }

    @Test
    fun `hooks periodic flush starter at entry with early return-void gate`() {
        val flushStarter =
            MutableMethod(
                ImmutableMethod(
                    "Lcom/x/scribing/y;",
                    "a",
                    emptyList(),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    MethodImplementationBuilder(8).apply {
                        addInstruction("const-string v5, \"Starting periodic flush jobs: memoryToDb=\"".toInstruction())
                        addInstruction("return-void".toInstruction())
                    }.methodImplementation,
                ),
            )

        injectPeriodicFlushBlockHook(flushStarter)
        val insns = flushStarter.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC, insns[0].opcode)
        assertEquals(blockerDescriptor, insns[0].getReference<MethodReference>().toString())
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals(4, (insns[2] as BuilderOffsetInstruction).target.location.index)
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)
        assertEquals(Opcode.CONST_STRING, insns[4].opcode)
    }
}

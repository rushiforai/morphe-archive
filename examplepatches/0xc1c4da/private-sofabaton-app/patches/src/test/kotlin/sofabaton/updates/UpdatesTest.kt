package sofabaton.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatesTest {
    private fun fixture(code: String) = ImmutableMethod(
        "LSynthetic;", "action", emptyList(), "V", 0, emptySet(), emptySet(),
        MutableMethodImplementation(10),
    ).toMutable().apply { addInstructions(0, code) }

    private fun request(receiver: String = "v6") = """
        sget-object v3, $URLS->RELEASE:Ljava/lang/String;
        invoke-static {v3}, Lcom/lzy/okgo/OkGo;->post(Ljava/lang/String;)Lcom/lzy/okgo/request/PostRequest;
        move-result-object v4
        invoke-virtual {v4, p0}, $REQUEST->tag(Ljava/lang/Object;)$REQUEST
        move-result-object v6
        new-instance v2, LResult;
        invoke-direct {v2}, LResult;-><init>()V
        invoke-virtual {$receiver, v2}, $EXECUTE
        return-void
    """

    @Test fun requiresOneTypedRequestWithTheOriginalReceiver() {
        val valid = fixture(request())
        assertEquals(valid.instructions.lastIndex - 1, valid.post("RELEASE", "LResult;"))
        for ((code, count) in listOf("return-void" to 0, request() + request() to 2)) {
            val error = assertThrows(PatchException::class.java) { fixture(code).post("RELEASE", "LResult;") }
            assertTrue(error.message.orEmpty().contains("LSynthetic;->action()V"))
            assertTrue(error.message.orEmpty().contains("found $count"))
        }
        assertThrows(PatchException::class.java) { fixture(request("v7")).post("RELEASE", "LResult;") }
    }

    @Test fun insertingPolicyLeavesTheSiblingTargetOnItsOriginalInstruction() {
        val method = fixture("""
            invoke-virtual {v1}, $GET_ID
            move-result v5
            sget v3, $ID->online:I
            const/4 v2, 0x0
            if-ne v5, v3, :sibling
            invoke-static {}, LSynthetic;->online()V
            return-void
            :sibling
            invoke-static {}, LSynthetic;->local()V
            return-void
        """)
        method.apply {
            gate(clickArm("online").first, "app", context = true)
            val arm = clickArm("online")
            assertEquals(call(Opcode.INVOKE_STATIC, "LSynthetic;->local()V"), arm.last + 1)
            val decision = arm.single { instructions[it].opcode == Opcode.IF_NEZ }
            assertEquals(Opcode.RETURN_VOID, instructions[decision + 1].opcode)
            assertEquals(call(Opcode.INVOKE_STATIC, "LSynthetic;->online()V"), target(decision))
        }
    }

    @Test fun rejectsIncomingBranchThatWouldSkipAGate() {
        val method = fixture("""
            if-eqz v1, :operation
            nop
            :operation
            invoke-static {}, LSynthetic;->run()V
            return-void
        """)
        assertThrows(PatchException::class.java) { method.gate(method.target(0)) }
    }
}

package sofabaton.catalogues

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.*
import org.junit.Test

class CatalogueDexTest {
    private fun fixture(body: String) = MutableClass(
        ImmutableClassDef("LPicker;", 1, OBJ, emptyList(), null, null, null, null)
    ).addMethod("pick", parameters = listOf("I"), smali = body)

    @Test fun branchToPickerCannotSkipGate() {
        val method = fixture("""
            if-eqz p1, :online
            return-void
            :online
            invoke-static {p0}, $NAV
            move-result-object v2
            const-class v1, $BT_DEVICE
            iput-object v1, v2, Ls00;->OooO0OO:Ljava/lang/Class;
            return-void
        """)
        method.guardNavigation(BT_DEVICE, "bt")
        val branch = method.code.first() as BuilderOffsetInstruction
        assertEquals(Opcode.CONST_STRING, branch.target.location.instruction?.opcode)
        val policy = method.site("$POLICY->allow($CTX$STRING)Z")
        val allowed = method.code[policy + 2] as BuilderOffsetInstruction
        assertEquals(method.site(NAV), allowed.target.location.index)
        assertEquals(Opcode.RETURN_VOID, method.code[policy + 3].opcode)
        assertEquals(Opcode.RETURN_VOID, method.code[1].opcode)
    }

    @Test fun rejectMissingDecoyAndDuplicateEndpoints() {
        val field = "sget-object v3, Lwww/thl/mvp/base/Urls;->GETBT:$STRING"
        fun request(source: String) = fixture("""
            $source
            invoke-static {v3}, $GO->post($STRING)Lcom/lzy/okgo/request/PostRequest;
            move-result-object v2
            invoke-virtual {v2, v1}, $EXECUTE
            return-void
        """)
        assertEquals(listOf(3), request(field).dispatches("GETBT"))
        for (input in listOf("", field.replace("/Urls;", "/Other;"), "$field\n$field")) {
            assertThrows(PatchException::class.java) { request(input).dispatches("GETBT") }
        }
        assertThrows(IllegalStateException::class.java) { request(field.replace("v3", "v0")).dispatches("GETBT") }
    }

    @Test fun distinguishSdkListenerArmsWithoutRegisterAssumptions() {
        val method = fixture("""
            check-cast v1, Lu/IrTestTipActivity;
            invoke-static {v1, v3, v4, v5}, $IDS
            return-void
            check-cast v6, $TIP_SCREEN
            invoke-static {v5, v4, v3, v2}, $IDS
            return-void
        """)
        assertEquals(listOf(5, 4, 3, 2), method.code[method.matchCall(TIP_SCREEN)].args)
        assertEquals(listOf(1, 3, 4, 5), method.code[method.matchCall("Lu/IrTestTipActivity;")].args)
    }
}

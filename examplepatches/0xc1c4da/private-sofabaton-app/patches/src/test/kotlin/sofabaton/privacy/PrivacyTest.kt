package sofabaton.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.*
import org.junit.Test

class PrivacyTest {
    private val end = ImmutableInstruction10x(Opcode.RETURN_VOID)
    private val url = ImmutableInstruction21c(Opcode.SGET_OBJECT, 5, ImmutableFieldReference(URLS, "ADDLOG", STRING))

    private fun fixture(instructions: List<Instruction>) = ImmutableMethod(
        "LFixture;", "report", emptyList(), "V", 0, emptySet(), emptySet(),
        ImmutableMethodImplementation(8, instructions, emptyList(), emptyList())
    ).toMutable()

    private fun request(receiver: Int = 4) = listOf(
        url,
        ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 5, 0, 0, 0, 0,
            ImmutableMethodReference("Lcom/lzy/okgo/OkGo;", "post", listOf(STRING), "Lcom/lzy/okgo/request/PostRequest;")),
        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 4),
        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, receiver, 2, 0, 0, 0,
            ImmutableMethodReference("Lcom/lzy/okgo/request/base/Request;", "execute",
                listOf("Lcom/lzy/okgo/callback/Callback;"), "V"))
    )

    @Test fun rejectsMissingAndDuplicatedAnchorsAndUnrelatedDispatch() {
        for (instructions in listOf(listOf(end), request() + request() + end, request(receiver = 3) + end)) {
            val error = assertThrows(PatchException::class.java) { Body(fixture(instructions)).request("ADDLOG") }
            assertTrue(error.message.orEmpty().contains("LFixture;->report()V"))
        }
    }

    @Test fun preservesIncomingBranchAndBothReturnSites() {
        // The true arm jumps over a sibling return to a removable request.
        val method = fixture(listOf(ImmutableInstruction21t(Opcode.IF_EQZ, 1, 3), end) + request() + end)
        Body(method).apply { remove(request("ADDLOG")); commit() }
        val output = Body(method)
        assertEquals(listOf(Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.RETURN_VOID), output.code.map { it.opcode })
        assertEquals(2, output.branch(0))
    }

    @Test fun rejectsBranchIntoMiddleOfReport() {
        val method = fixture(listOf(ImmutableInstruction21t(Opcode.IF_EQZ, 1, 4)) + request() + end)
        val body = Body(method)
        assertThrows(PatchException::class.java) { body.remove(body.request("ADDLOG")) }
    }

    @Test fun duplicateComponentFailsBeforeRemovingAnything() {
        val manifest = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
              <uses-permission android:name="android.permission.INTERNET"/>
              <application android:name="www.romateck.com.u1.SofabatonApp">
                <activity android:name="www.romateck.com.u1.WelcomeActivity">
                  <intent-filter><category android:name="android.intent.category.LAUNCHER"/></intent-filter>
                </activity>
                <service android:name="www.romateck.com.u1.ble.BleService3"/>
                <provider android:name="com.just.agentweb.AgentWebFileProvider"/>
                <service android:name="www.romateck.com.u1.MyFirebaseMessagingService"/>
                <service android:name="www.romateck.com.u1.MyFirebaseMessagingService"/>
              </application>
            </manifest>
        """.trimIndent()
        readXml(manifest.byteInputStream()).use { xml ->
            val error = assertThrows(PatchException::class.java) { stripComponents(xml.root) }
            assertTrue(error.message.orEmpty().contains("MyFirebaseMessagingService expected 1 match, found 2"))
            assertEquals(3, xml.elements("service").count())
        }
    }
}

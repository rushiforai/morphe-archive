package app.template.patches.grok

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class GrokSettingsTargetsTest {
    @Test
    fun `compatibility supports all Grok release targets`() {
        assertEquals("ai.x.grok", GROK_COMPATIBILITY.packageName)
        assertEquals(3, GROK_COMPATIBILITY.targets.size)
        assertTrue(GROK_COMPATIBILITY.supports("1.2.67-release.01", 11267201L))
        assertTrue(GROK_COMPATIBILITY.supports("1.2.66-release.00", 11266200L))
        assertTrue(GROK_COMPATIBILITY.supports("1.2.60-release.01", 11260201L))
    }

    @Test
    fun `status methods become true without changing their descriptor`() {
        val method = ImmutableMethod(
            "Lapp/template/extension/phaseai/grok/GrokSettingsStatus;",
            "settings",
            emptyList(),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
        ).toMutable()

        method.markStatusTrue()

        assertEquals("Z", method.returnType)
        assertEquals(Opcode.RETURN, method.implementation!!.instructions.last().opcode)
    }

    @Test
    fun `settings manifest adds activity without launcher icon`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="ai.x.grok">
                <application>
                    <activity-alias android:name="phase.ai.settings"
                        android:targetActivity="ai.x.grok.main.GrokActivity" />
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyGrokSettingsManifest(document)

        val activities = document.getElementsByTagName("activity")
        val activity = (0 until activities.length).map { activities.item(it) as Element }
            .single { it.getAttribute("android:name") == GROK_SETTINGS_ACTIVITY }
        assertEquals("false", activity.getAttribute("android:exported"))
        // The old launcher icon alias is removed: the entry is the long-press shortcut.
        val aliases = document.getElementsByTagName("activity-alias")
        assertEquals(0, aliases.length)
    }

    @Test
    fun `main activity requests MicroG account permissions at entry`() {
        val method = ImmutableMethod(
            "Lai/x/grok/main/GrokActivity;",
            "onCreate",
            listOf(ImmutableMethodParameter("Landroid/os/Bundle;", emptySet(), null)),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                20,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        ).toMutable()

        method.instrumentGrokMainActivity()

        val first = method.implementation!!.instructions.first() as ReferenceInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, first.opcode)
        val call = first.reference as MethodReference
        assertEquals(
            "Lapp/template/extension/phaseai/PhaseAiMicrogPermissions;",
            call.definingClass,
        )
        assertEquals("onCreate", call.name)
        assertEquals("Landroid/app/Activity;", call.parameterTypes.single().toString())
        assertEquals(Opcode.RETURN_VOID, method.implementation!!.instructions.last().opcode)
    }

    @Test
    fun `application startup calls runtime before every return`() {
        val method = ImmutableMethod(
            "Lai/x/grok/GrokApplication;",
            "onCreate",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                2,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        ).toMutable()

        method.instrumentGrokApplication()

        val instructions = method.implementation!!.instructions.toList()
        val calls = instructions.mapNotNull { it as? ReferenceInstruction }
            .mapNotNull { it.reference as? MethodReference }
        assertEquals(1, calls.size)
        assertEquals(
            "Lapp/template/extension/phaseai/grok/GrokHooks;",
            calls.single().definingClass,
        )
        assertEquals("onApplicationCreate", calls.single().name)
        assertTrue("Startup must run before p0 can be overwritten",
            instructions.first() is ReferenceInstruction)
        assertEquals(Opcode.NOP, instructions[1].opcode)
        assertEquals(Opcode.RETURN_VOID, instructions.last().opcode)
    }
}

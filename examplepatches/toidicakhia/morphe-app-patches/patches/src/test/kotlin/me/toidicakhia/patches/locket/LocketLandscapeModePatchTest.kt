package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import me.toidicakhia.patches.locket.fixes.applyMultiWindowToManifest
import me.toidicakhia.patches.locket.fixes.hookHistoryRoute
import me.toidicakhia.patches.locket.fixes.keepMainActivityOnRotation
import org.w3c.dom.Element

class LocketLandscapeModePatchTest {
    @Test
    fun `preserves manifest orientation and other activities while handling rotation in place`() {
        val manifest = manifest("""
            <activity android:name="com.locket.app.MainActivity" android:screenOrientation="portrait"
                android:configChanges="uiMode|screenSize"/>
            <activity android:name="com.example.MainActivity" android:screenOrientation="portrait"/>
        """)
        keepMainActivityOnRotation(manifest)
        keepMainActivityOnRotation(manifest)
        val activities = manifest.getElementsByTagName("activity")
        val main = activities.item(0) as Element
        val other = activities.item(1) as Element
        assertEquals("portrait", main.getAttribute("android:screenOrientation"))
        assertEquals("uiMode|screenSize|orientation|screenLayout|smallestScreenSize",
            main.getAttribute("android:configChanges"))
        assertEquals(2, other.attributes.length)
    }

    @Test
    fun `composes with the multi-window orientation in either order`() {
        for (multiWindowFirst in listOf(false, true)) {
            val manifest = manifest("""<activity android:name="com.locket.app.MainActivity"/>""")
            if (multiWindowFirst) applyMultiWindowToManifest(manifest, "sensorPortrait")
            keepMainActivityOnRotation(manifest)
            if (!multiWindowFirst) applyMultiWindowToManifest(manifest, "sensorPortrait")

            val main = manifest.getElementsByTagName("activity").item(0) as Element
            assertEquals("sensorPortrait", main.getAttribute("android:screenOrientation"))
            assertTrue(main.getAttribute("android:configChanges").split('|')
                .containsAll(listOf("orientation", "screenSize", "screenLayout", "smallestScreenSize", "density")))
        }
    }

    @Test
    fun `reports a missing activity or route hook`() {
        assertFailsWith<PatchException> { keepMainActivityOnRotation(manifest("")) }
        assertFailsWith<PatchException> { hookHistoryRoute(routeMethod("return-object v0")) }
    }

    @Test
    fun `passes the resolved route register to the extension`() {
        val method = routeMethod("""
            invoke-virtual {v0}, Lnk;->c()Le7;
            move-result-object v1
            invoke-virtual {v0}, Lnk;->c()Le7;
            move-result-object v24
            iget-object v2, v0, Lnk;->a:Ljava/util/ArrayList;
            return-object v24
        """)
        hookHistoryRoute(method)
        val instructions = method.instructions.toList()
        assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL,
            Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC_RANGE, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT),
            instructions.map { it.opcode })
        val hook = instructions[4] as RegisterRangeInstruction
        assertEquals(24, hook.startRegister)
        assertEquals(1, hook.registerCount)
        assertTrue((hook as ReferenceInstruction).reference.toString().endsWith("->onHomeRoute(Ljava/lang/Object;)V"))
    }

    private fun manifest(activities: String) = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
        """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
            <application>$activities</application>
        </manifest>""".byteInputStream(),
    )

    private fun routeMethod(smali: String) = ImmutableMethod(
        "Lcg;", "invoke", emptyList(), "Ljava/lang/Object;", AccessFlags.PUBLIC.value,
        null, null, MutableMethodImplementation(26),
    ).toMutable().apply { addInstructions(0, smali.trimIndent()) }
}

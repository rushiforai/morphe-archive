package app.template.patches.shared

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class PhaseAiMenuPatchTest {
    private val xml = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="com.example.phaseai">
            <application android:label="Example" />
        </manifest>
    """.trimIndent()

    private fun document() = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(ByteArrayInputStream(xml.toByteArray()))

    @Test
    fun `runtime provider is registered once with private authority and high init order`() {
        val document = document()
        installPhaseAiRuntimeProvider(document)
        installPhaseAiRuntimeProvider(document)

        val providers = document.getElementsByTagName("provider")
        assertEquals(1, providers.length)
        val provider = providers.item(0) as Element
        assertEquals(PHASE_AI_INIT_PROVIDER, provider.getAttribute("android:name"))
        assertEquals("com.example.phaseai.morphe.phaseai.init", provider.getAttribute("android:authorities"))
        assertEquals("false", provider.getAttribute("android:exported"))
        assertEquals("99", provider.getAttribute("android:initOrder"))
        assertFalse(provider.getAttribute("android:name").startsWith("Lapp/template/extension/shared"))
    }

    @Test
    fun `manifest without package fails closed`() {
        val broken = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application />
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(broken.toByteArray()))
        val error = runCatching { installPhaseAiRuntimeProvider(document) }.exceptionOrNull()
        assertTrue(error is app.morphe.patcher.patch.PatchException)
    }
}

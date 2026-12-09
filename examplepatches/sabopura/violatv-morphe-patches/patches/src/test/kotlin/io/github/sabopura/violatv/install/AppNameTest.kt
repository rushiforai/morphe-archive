package io.github.sabopura.violatv.install

import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** The icon's layers come with the patches file, each a 108-unit vector drawable that aapt can read. */
class AppNameTest {
    @Test
    fun everyLayerOfTheIconIsInThePatchesFile() {
        for (layer in listOf("foreground", "background", "monochrome")) {
            val xml = iconLayer(layer)
            val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream()).documentElement
            assertEquals("vector", root.tagName, layer)
            assertEquals("108", root.getAttribute("android:viewportWidth"), layer)
            assertEquals("108", root.getAttribute("android:viewportHeight"), layer)
            assertTrue(root.getElementsByTagName("path").length > 0, layer)
        }
        // Themed icons tint the monochrome layer: it is one colour, with no gradient.
        assertTrue("aapt:attr" !in iconLayer("monochrome"))
        assertFailsWith<IllegalStateException> { iconLayer("missing") }
        // Android's VectorDrawable throws "no path defined" on a pathless <vector>; clearing the wordmark uses a shape.
        val empty = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(EMPTY_DRAWABLE.byteInputStream()).documentElement
        assertEquals("shape", empty.tagName)
    }
}

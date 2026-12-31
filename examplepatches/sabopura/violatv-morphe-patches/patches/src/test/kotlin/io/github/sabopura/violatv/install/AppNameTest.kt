package io.github.sabopura.violatv.install

import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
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

    private fun xml(text: String) =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(text.byteInputStream()).documentElement

    @Test
    fun splashUsesTheSameMarkOnBothSurfaces() {
        val theme = """<resources>
            <style name="Other"><item name="windowSplashScreenBackground">original</item></style>
            <style name="Theme.Twitch.Splash">
                <item name="windowSplashScreenAnimatedIcon">@drawable/animated</item>
                <item name="windowSplashScreenBackground">@color/twitch_purple</item>
            </style></resources>"""
        val styles = xml(theme)
        val paths = listOf("res/values-v31/styles.xml", "res/values/styles.xml")
        val seen = mutableListOf<String>()
        assertEquals(paths.sorted(), splashStyles(paths + listOf("res/values/colors.xml", "res/raw/styles.xml")) {
            seen += it
            splashTheme(styles)
        })
        assertEquals(paths, seen)
        assertFailsWith<IllegalStateException> { splashStyles(paths) { false } }
        val items = styles.getElementsByTagName("item")
        assertEquals("original", items.item(0).textContent)
        assertEquals("@drawable/violatv_splash", items.item(1).textContent)
        assertEquals("#FF0C0B11", items.item(2).textContent)
        assertFalse(splashTheme(xml("<resources/>")))
        assertFailsWith<IllegalStateException> { splashTheme(xml(theme.replace("AnimatedIcon", "Missing"))) }

        val layout = """<root><FrameLayout android:id="@id/splash_overlay">
            <tv.twitch.android.feature.viewer.landing.SplashGradientView/>
            <ImageView android:id="@+id/splash_glitch" android:src="@drawable/old"/>
        </FrameLayout></root>"""
        val landing = xml(layout)
        splashOverlay(landing)
        fun element(tag: String) = landing.getElementsByTagName(tag).item(0) as Element
        assertEquals("#FF0C0B11", element("FrameLayout").getAttribute("android:background"))
        assertEquals("gone", element("tv.twitch.android.feature.viewer.landing.SplashGradientView").getAttribute("android:visibility"))
        assertEquals("@drawable/violatv_splash_mark", element("ImageView").getAttribute("android:src"))
        assertFailsWith<IllegalStateException> { splashOverlay(xml(layout.replace("splash_glitch", "missing"))) }
        val layers = listOf(SPLASH, SPLASH_MARK).map { xml(it).getElementsByTagName("item").item(0) as Element }
        for (layer in layers) assertEquals("@drawable/violatv_launcher_foreground", layer.getAttribute("android:drawable"))
        assertEquals("fill", layers.first().getAttribute("android:gravity"))
        assertEquals("center", layers.last().getAttribute("android:gravity"))
        for (axis in listOf("width", "height")) assertEquals("288dp", layers.last().getAttribute("android:$axis"))
    }
}

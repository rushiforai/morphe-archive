package app.bensonheimer.patches.threecx.amoled

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.xml.ResourceXml
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// Shaped like res/values/styles.xml of 3CX 20.8.0, shortened.
private fun styles(darkItems: String = "") = readXml(
    """
    <resources>
        <style name="BaseThemeDark" parent="@style/Theme.MaterialComponents.NoActionBar">
            <item name="android:textColorPrimary">@color/white</item>
            <item name="android:windowBackground">@color/black</item>
            <item name="chatBackground">@color/chat_background</item>
            <item name="chatColorTheirs">@color/chat_message_bg_other_default</item>
            <item name="chatInputBackground">@color/chat_input_background</item>
            <item name="colorAccent">@color/blue3cx</item>
            <item name="colorCallBackground">@color/call_item_background_dark</item>
            <item name="dialogBackgroundColor">@color/dialog_dark_grey</item>
            <item name="floatingButtonBackground">@color/medium_dark_grey</item>
            <item name="secondaryPanelBackground">@color/secondary_panel_background</item>
            <item name="tabBackgroundUnselected">@color/nav_bar_background</item>
            $darkItems
        </style>
        <style name="BaseThemeLight" parent="@style/Theme.MaterialComponents.Light.NoActionBar">
            <item name="chatBackground">@color/chat_background_white</item>
            <item name="tabBackgroundUnselected">@color/top_bar_background_white</item>
        </style>
    </resources>
    """.trimIndent().byteInputStream(),
)

private fun ResourceXml.items(style: String) =
    resource(style).children("item").map { it.attribute("name").orEmpty() to it.text }

// What stays: text, accent, chat bubble, button and window background, which is already black.
private val KEPT = listOf(
    "android:textColorPrimary" to "@color/white",
    "android:windowBackground" to "@color/black",
    "chatColorTheirs" to "@color/chat_message_bg_other_default",
    "colorAccent" to "@color/blue3cx",
    "floatingButtonBackground" to "@color/medium_dark_grey",
)

class AmoledBlackThemeTest {
    @Test
    fun blackensBackgroundsAndDarkensSurfaces() {
        val styles = styles()
        val light = styles.items("BaseThemeLight")
        blackenDarkTheme(styles, blackSurfaces = false)

        assertEquals(
            (KEPT + listOf(
                "android:colorBackground" to "#ff000000",
                "chatBackground" to "#ff000000",
                "tabBackgroundUnselected" to "#ff000000",
                "chatInputBackground" to "#ff121212",
                "colorCallBackground" to "#ff121212",
                "dialogBackgroundColor" to "#ff121212",
                "secondaryPanelBackground" to "#ff121212",
            )).toMap(),
            styles.items("BaseThemeDark").toMap(),
        )
        assertEquals(light, styles.items("BaseThemeLight"))
    }

    @Test
    fun blackensSurfacesWithTheOption() {
        // An inherited item the theme sets itself is replaced, not added twice.
        val styles = styles("""<item name="colorSurface">@color/design_dark_default_color_surface</item>""")
        blackenDarkTheme(styles, blackSurfaces = true)

        val items = styles.items("BaseThemeDark").toMap()
        listOf("chatInputBackground", "colorCallBackground", "dialogBackgroundColor", "secondaryPanelBackground",
            "colorSurface").forEach { assertEquals("#ff000000", items[it], it) }
        assertEquals("false", items["elevationOverlayEnabled"])
        assertEquals(1, styles.items("BaseThemeDark").count { it.first == "colorSurface" })
    }

    @Test
    fun failsWithoutAnExpectedItem() {
        val styles = styles()
        styles.resource("BaseThemeDark").children("item").first { it.attribute("name") == "chatBackground" }.remove()
        assertEquals(
            "The style BaseThemeDark has no item chatBackground",
            assertFailsWith<PatchException> { blackenDarkTheme(styles, blackSurfaces = false) }.message,
        )
        assertEquals(
            "Could not find the resource BaseThemeDark",
            assertFailsWith<PatchException> {
                blackenDarkTheme(readXml("<resources/>".byteInputStream()), blackSurfaces = false)
            }.message,
        )
    }
}

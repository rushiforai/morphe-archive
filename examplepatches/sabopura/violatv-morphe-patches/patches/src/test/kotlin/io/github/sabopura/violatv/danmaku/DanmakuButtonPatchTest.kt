package io.github.sabopura.violatv.danmaku

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import io.github.sabopura.violatv.hooks.applyFeature
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.xml.sax.InputSource

/** The danmaku button goes into the row of player buttons just before the gear, in both of Twitch's control layouts. */
class DanmakuButtonPatchTest {
    private val head = """<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto" android:id="@id/player_overlay"
    android:layout_width="match_parent" android:layout_height="match_parent">"""

    /** The stream screen's controls (32.2.0): clip, cast, share and gear, each starting at the end of the one before. */
    private val widget = """$head
    <androidx.mediarouter.app.MediaRouteButton android:id="@id/media_route_button" android:layout_width="@dimen/player_overlay_button_size"
        android:layout_height="@dimen/player_overlay_button_size" app:layout_constraintEnd_toStartOf="@id/share_button"
        app:layout_constraintTop_toTopOf="parent"/>
    <ImageView android:id="@id/share_button" android:layout_width="@dimen/player_overlay_button_size"
        android:layout_height="@dimen/player_overlay_button_size" app:layout_constraintEnd_toStartOf="@id/settings_button"
        app:layout_constraintStart_toEndOf="@id/media_route_button" app:layout_constraintTop_toTopOf="parent"/>
    <ImageView android:id="@id/settings_button" android:layout_width="@dimen/player_overlay_button_size"
        android:layout_height="@dimen/player_overlay_button_size" app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@id/share_button" app:layout_constraintTop_toTopOf="parent"/>
</androidx.constraintlayout.widget.ConstraintLayout>"""

    /** The other players' controls: the buttons hang from the right only, the gear left of the fullscreen button. */
    private val overlay = """$head
    <ImageView android:id="@id/share_button" android:layout_width="@dimen/player_overlay_button_size"
        android:layout_height="@dimen/player_overlay_button_size" android:visibility="gone"
        app:layout_constraintEnd_toStartOf="@id/settings_button" app:layout_constraintTop_toTopOf="parent"/>
    <ImageView android:id="@id/settings_button" android:layout_width="@dimen/player_overlay_button_size"
        android:layout_height="@dimen/player_overlay_button_size" android:visibility="gone"
        app:layout_constraintEnd_toStartOf="@id/fullscreen_button" app:layout_constraintTop_toTopOf="parent"/>
    <ImageView android:id="@id/fullscreen_button" android:layout_width="@dimen/player_overlay_button_size"
        android:layout_height="@dimen/player_overlay_button_size" app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"/>
</androidx.constraintlayout.widget.ConstraintLayout>"""

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(InputSource(StringReader(xml)))

    private fun Document.byId(id: String): Element {
        val nodes = getElementsByTagName("*")
        return (0 until nodes.length).map { nodes.item(it) as Element }.single { it.getAttribute("android:id").endsWith("/$id") }
    }

    private fun Document.order(): List<String> {
        val children = documentElement.childNodes
        return (0 until children.length).mapNotNull { (children.item(it) as? Element)?.getAttribute("android:id")?.substringAfter('/') }
    }

    @Test
    fun theButtonTakesTheGearsPlaceInTheStreamScreensChain() {
        val document = parse(widget)
        assertTrue(placeDanmakuButton(document))
        val button = document.byId(DANMAKU_BUTTON_ID)
        assertEquals(DANMAKU_BUTTON_VIEW, button.tagName)
        assertEquals("@+id/$DANMAKU_BUTTON_ID", button.getAttribute("android:id"))
        assertEquals("@dimen/player_overlay_button_size", button.getAttribute("android:layout_width"))
        assertEquals("@dimen/player_overlay_button_size", button.getAttribute("android:layout_height"))
        assertEquals("gone", button.getAttribute("android:visibility"))
        assertEquals("parent", button.getAttribute("app:layout_constraintTop_toTopOf"))
        assertEquals("@id/share_button", button.getAttribute("app:layout_constraintStart_toEndOf"))
        assertEquals("@id/settings_button", button.getAttribute("app:layout_constraintEnd_toStartOf"))
        assertEquals("@id/$DANMAKU_BUTTON_ID", document.byId("share_button").getAttribute("app:layout_constraintEnd_toStartOf"))
        assertEquals("@id/$DANMAKU_BUTTON_ID", document.byId("settings_button").getAttribute("app:layout_constraintStart_toEndOf"))
        assertEquals("parent", document.byId("settings_button").getAttribute("app:layout_constraintEnd_toEndOf"))
        assertEquals(listOf("media_route_button", "share_button", DANMAKU_BUTTON_ID, "settings_button"), document.order())
        // A second run (the same document patched again) adds nothing.
        assertTrue(placeDanmakuButton(document))
        assertEquals(4, document.order().size)
    }

    @Test
    fun inTheOtherPlayersControlsItHangsLeftOfTheGear() {
        val document = parse(overlay)
        assertTrue(placeDanmakuButton(document))
        val button = document.byId(DANMAKU_BUTTON_ID)
        assertEquals("@id/settings_button", button.getAttribute("app:layout_constraintEnd_toStartOf"))
        assertFalse(button.hasAttribute("app:layout_constraintStart_toEndOf"))
        assertEquals("@id/$DANMAKU_BUTTON_ID", document.byId("share_button").getAttribute("app:layout_constraintEnd_toStartOf"))
        assertEquals("@id/fullscreen_button", document.byId("settings_button").getAttribute("app:layout_constraintEnd_toStartOf"))
        assertEquals(listOf("share_button", DANMAKU_BUTTON_ID, "settings_button", "fullscreen_button"), document.order())
    }

    @Test
    fun withoutAGearNothingChanges() {
        val document = parse(widget.replace("@id/settings_button\" android:layout_width", "@id/other_button\" android:layout_width"))
        assertFalse(placeDanmakuButton(document))
        assertEquals(listOf("media_route_button", "share_button", "other_button"), document.order())
        // Another prefix for the app's attributes is kept.
        val renamed = parse(widget.replace("app:", "res:").replace("xmlns:app=", "xmlns:res="))
        assertTrue(placeDanmakuButton(renamed))
        assertEquals("@id/settings_button", renamed.byId(DANMAKU_BUTTON_ID).getAttribute("res:layout_constraintEnd_toStartOf"))
    }

    @Test
    fun theControlLayoutsAreTwitchsTwo() {
        assertEquals(listOf("res/layout/player_control_overlay_widget.xml", "res/layout/player_control_overlay.xml"), PLAYER_CONTROLS)
    }

    /** The button counts as in only while danmaku.chat is: it showed as working where danmaku was left out (Q4-3). */
    @Test
    fun `the button is left out while danmaku is`() {
        val host = io.github.sabopura.violatv.hooks.TestHost()
        io.github.sabopura.violatv.hooks.Ledger.reset()
        host.applyFeature(io.github.sabopura.violatv.registry.Registry.danmakuButton) { danmakuButton(listOf("controls: +button")) }
        assertTrue(io.github.sabopura.violatv.hooks.Ledger.skippedFeatures.getValue("danmaku.button").contains("danmaku.chat"))
        io.github.sabopura.violatv.hooks.Ledger.reset()
        io.github.sabopura.violatv.hooks.Ledger.record(io.github.sabopura.violatv.hooks.Injection("danmaku.chat", "SkipIf", "LApp;->run()V"))
        host.applyFeature(io.github.sabopura.violatv.registry.Registry.danmakuButton) { danmakuButton(emptyList()) }
        assertTrue(io.github.sabopura.violatv.hooks.Ledger.skippedFeatures.getValue("danmaku.button").contains("no player controls"))
        io.github.sabopura.violatv.hooks.Ledger.reset()
        io.github.sabopura.violatv.hooks.Ledger.record(io.github.sabopura.violatv.hooks.Injection("danmaku.chat", "SkipIf", "LApp;->run()V"))
        host.applyFeature(io.github.sabopura.violatv.registry.Registry.danmakuButton) { danmakuButton(listOf("controls: +button")) }
        assertEquals(
            listOf("UsesSharedHooks danmaku.chat", "Resource controls: +button"),
            io.github.sabopura.violatv.hooks.Ledger.recorded.filter { it.feature == "danmaku.button" }.map { "${it.kind} ${it.place}" },
        )
        io.github.sabopura.violatv.hooks.Ledger.reset()
    }
}

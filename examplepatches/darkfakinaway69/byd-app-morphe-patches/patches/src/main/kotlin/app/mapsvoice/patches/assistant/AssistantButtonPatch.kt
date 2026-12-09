package app.mapsvoice.patches.assistant

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

// "Assistant button": a round Gemini button on Maps' map, just above the zoom buttons (+ / -), that opens the
// BYD Destroyer Assistant ("BYD Gemini Destroyer", com.overlay.byd.destroyer.assistant) on its assistant screen.
// - A starter (AssistantButton, a content provider Android creates when Maps starts) adds the button to the screen
//   with Maps' zoom buttons, found by their ids (map_buttons_view_zoom_in / _zoom_out).
// - It is the same circle as Maps' settings, speaker and compass buttons: size, shadow and spacing from Maps'
//   settings button (map_buttons_view_settings_button) and the speaker button under it, and its colour read from
//   the settings button as it draws, so it follows Maps' day and night look.
// - It shows only while the assistant app is installed (checked each time Maps comes back), with the app's own spark
//   image (ic_gemini_spark), and opens its assistant screen (ACTION_ASSIST), or the app if that fails.

private const val EXTENSION = "app.mapsvoice.extension.assistant"
private const val ASSISTANT_APP = "com.overlay.byd.destroyer.assistant"

@Suppress("unused")
val assistantButtonPatch = patch(
    name = "Assistant button",
    description = "Adds a round Gemini button above Maps' zoom buttons that opens the BYD Destroyer Assistant " +
        "(BYD Gemini Destroyer). It looks like Maps' other round buttons, in day and night, and shows only while " +
        "that app is installed.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: ""
            val application = manifest.elements("application").first()
            application.appendChild("provider") {
                setAttribute("android:name", "$EXTENSION.AssistantButton")
                setAttribute("android:authorities", "$packageName.mapsvoice.assistantbutton")
                setAttribute("android:exported", "false")
            }
            // Android 11+ shows an app only the packages it declares: Maps must see the assistant app.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            val declared = queries.elements("package").any { it.attribute("android:name") == ASSISTANT_APP }
            if (!declared) {
                queries.appendChild("package") { setAttribute("android:name", ASSISTANT_APP) }
            }
        }
    }
}

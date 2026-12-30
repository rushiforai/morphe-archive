package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private object ApplicationOnCreate : Fingerprint(
    definingClass = "Lorg/mozilla/fenix/FenixApplication;",
    name = "onCreate",
    parameters = listOf(),
)

@Suppress("unused")
val freshStartPatch = patch(
    name = "Start with a new tab",
    description = "Adds an opening screen option that closes all previous tabs when Firefox starts.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    dependsOn(pillAndWallpaperPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Runs before Firefox reads the saved tabs.
        ApplicationOnCreate.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, " +
                "Lapp/template/extension/FreshStart;->clear(Landroid/app/Application;)V",
        )

        document("res/xml/home_preferences.xml").use { xml ->
            val all = xml.documentElement.getElementsByTagName("*")
            val last = (0 until all.length).map { all.item(it) as Element }.firstOrNull {
                it.getAttribute("android:key").endsWith("/pref_key_start_on_home_after_four_hours")
            } ?: throw PatchException("Opening screen options not found.")
            // Same kind of row as the other three, so it gets the same radio button.
            val row = xml.createElement(last.tagName)
            row.setAttribute("android:key", "fxmods_fresh_start")
            row.setAttribute("android:title", "Fresh start")
            row.setAttribute("android:defaultValue", "false")
            row.setAppAttribute("iconSpaceReserved", "true")
            last.parentNode.appendChild(row)
        }
    }
}

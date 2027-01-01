package app.template.patches.firefox

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY

private val privateModeRowPatch = resourcePatch {
    execute {
        document("res/xml/private_browsing_preferences.xml").use { xml ->
            val row = xml.createElement("androidx.preference.SwitchPreferenceCompat")
            row.setAttribute("android:key", "fxmods_reopen_private")
            row.setAttribute("android:defaultValue", "true")
            row.setAttribute("android:title", "Reopen in private mode")
            row.setAttribute(
                "android:summary",
                "If you close Firefox while browsing privately, open there again",
            )
            row.setAttributeNS("http://schemas.android.com/apk/res-auto", "app:iconSpaceReserved", "false")
            xml.documentElement.appendChild(row)
        }

        // "Add shortcut" is too long for its place on the home page.
        document("res/values/strings.xml").use { xml ->
            val all = xml.getElementsByTagName("string")
            for (i in 0 until all.length) {
                val text = all.item(i) as org.w3c.dom.Element
                if (text.getAttribute("name") == "homepage_shortcuts_add_shortcut") text.textContent = "Add"
            }
        }
    }
}

@Suppress("unused")
val privateModePatch = patch(
    name = "Private mode on reopen",
    description = "Choose whether Firefox reopens in private mode. Also shortens Add shortcut.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)
    dependsOn(privateModeRowPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val create = mutableClassDefBy("Lorg/mozilla/fenix/HomeActivity;").methods
            .firstOrNull { it.name == "onCreate" && it.parameterTypes.size == 1 }
            ?: throw PatchException("HomeActivity.onCreate not found.")
        create.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "Lapp/template/extension/Privacy;->start(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}

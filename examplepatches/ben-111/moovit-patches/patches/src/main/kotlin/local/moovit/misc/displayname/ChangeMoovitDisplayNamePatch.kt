package local.moovit.misc.displayname

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import local.moovit.MOOVIT_COMPATIBILITY
import local.moovit.MOOVIT_DEFAULT_PATCHED_APP_NAME
import local.moovit.asSequence
import org.w3c.dom.Element

@Suppress("unused")
val changeMoovitDisplayNamePatch = patch(
    name = "Change Moovit display name",
    description = "Changes the display name of the patched Moovit app.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    val appName by stringOption(
        key = "appName",
        title = "App name",
        description = "The app name to show in the launcher.",
        default = MOOVIT_DEFAULT_PATCHED_APP_NAME,
        required = true,
    ) { it?.isNotBlank() == true }

    execute {
        val displayName = appName!!.trim()

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Could not find application tag")

            application.setAttribute("android:label", displayName)

            document.getElementsByTagName("*").asSequence()
                .map { it as Element }
                .forEach { element ->
                    listOf("android:label", "android:value").forEach { attribute ->
                        if (element.getAttribute(attribute) == "@string/app_name") {
                            element.setAttribute(attribute, displayName)
                        }
                    }
                }
        }
    }
}

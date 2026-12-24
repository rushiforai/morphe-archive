package at.libmatti.morphe.patches.tiny_apps

import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_TINYAPPS

fun replaceAppAssetsPatch(replacementPng: String = "/libmatti/assets/tinyapps/dev.png",) = patch(
    name = "Replace app resources",
    description = "Changes some resource files",
    default = true
) {
    compatibleWith(COMPATIBILITY_TINYAPPS)
    execute {
        val replacementBytes = requireNotNull(
            object {}.javaClass.classLoader.getResourceAsStream(replacementPng),
        ) {
            "Missing bundled resource: $replacementPng"
        }.use { it.readBytes() }

        val matches = decode("res/**/dev.png")
        require(matches.isNotEmpty()) {
            "No res/**/dev.png found"
        }

        for (path in matches) {
            resourceFile(path).writeBytes(replacementBytes)
        }

        val stringsFile = resourceFile("res/values/strings.xml")
        val stringsFileDe = resourceFile("res/values-de/strings.xml")
        val text = stringsFile.readText()
        val textDe = stringsFileDe.readText()

        text.replace("<string name=\"settings_summary_rate\">rate this app at Google Play</string>", "<string name=\"settings_summary_rate\">rate this app at Github</string>")
        textDe.replace("<string name=\"settings_summary_rate\">diese App auf Google Play bewerten</string>", "<string name=\"settings_summary_rate\">diese App auf Github bewerten</string>")
        text.replace("<string name=\"settings_summary_developer\">developed by: Carsten Drösser</string>", "<string name=\"settings_summary_developer\">developed by: Matthias Plösch</string>")
        text.replace("Carsten Drösser", "Matthias Plösch")
        text.replace("Germany", "Austria")
        text.replace("Student", "LibMatti Inc.")

        textDe.replace("<string name=\"settings_summary_developer\">entwickelt von Carsten Drösser</string>", "<string name=\"settings_summary_developer\">entwickelt von Matthias Plösch</string>")
        textDe.replace("Carsten Drösser", "Matthias Plösch")
        textDe.replace("Deutschland", "Österreich")
        textDe.replace("Student", "LibMatti Inc.")

        stringsFile.writeText(text)
        stringsFileDe.writeText(textDe)

        // deleteResource("res/drawable/unused_banner.png")
    }
}

package app.template.patches.runna

import app.template.patches.runna.settings.applySettingsManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class RunnaSettingsPatchTest {
    private fun manifest(): Document {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        val root = doc.createElement("manifest")
        doc.appendChild(root)
        root.appendChild(doc.createElement("application"))
        return doc
    }

    @Test
    fun settingsActivityIsExportedForTheLauncherShortcutWithoutALauncherAlias() {
        val doc = manifest()
        applySettingsManifest(doc)
        val activities = doc.getElementsByTagName("activity")
        var found = false
        for (i in 0 until activities.length) {
            val activity = activities.item(i) as Element
            if (activity.getAttribute("android:name") == "app.template.extension.runna.RunnaSettingsActivity") {
                found = true
                assertEquals("true", activity.getAttribute("android:exported"))
                assertEquals(0, activity.getElementsByTagName("intent-filter").length)
            }
        }
        assertTrue("RunnaSettingsActivity must be declared", found)
    }
}

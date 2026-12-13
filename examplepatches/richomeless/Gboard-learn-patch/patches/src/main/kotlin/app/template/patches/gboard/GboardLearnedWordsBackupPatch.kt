package app.template.patches.gboard

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ACTIVITY_CLASS = "app.template.extension.learnwords.LearnedWordsBackupActivity"
private const val LIST_ACTIVITY_CLASS = "app.template.extension.learnwords.LearnedWordsListActivity"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/**
 * Add-on of "Learn typed words": adds the screens to export the learned words to a file,
 * import them back, and view them. They are opened from the "LW patch" entry in Gboard's settings
 * (see lwHubResourcePatch), which this patch depends on.
 *
 * It is selected by default: without it the "Learned words" screen is not in the app, and the
 * "LW patch" screen can only show a hint instead of the words.
 *
 * Only resources are edited (the manifest activities), so nothing here depends on Gboard's
 * obfuscated code.
 */
@Suppress("unused")
val learnedWordsBackupPatch = resourcePatch(
    name = "Learned words backup",
    description = "Adds a \"Learned words\" screen (under \"LW patch\" in Gboard settings) to export " +
        "the words learned by \"Learn typed words\" to a file, import them back (merged, " +
        "nothing is lost) and view them.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(learnTypedWordsPatch)
    dependsOn(lwHubResourcePatch)

    finalize {
        document("AndroidManifest.xml").use { addBackupActivity(it) }
    }
}

private fun addBackupActivity(document: Document) {
    val application = document.documentElement.elementChildren("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    // The backup screen, and the plain list of learned words that it opens.
    for (className in listOf(ACTIVITY_CLASS, LIST_ACTIVITY_CLASS)) {
        val activity = application.elementChildren("activity").firstOrNull {
            it.androidAttribute("name") == className
        } ?: document.createElement("activity").also(application::appendChild)

        activity.setAttributeNS(ANDROID_NS, "android:name", className)
        // Only the LW patch screen / the backup screen open them, through explicit intents.
        activity.setAttributeNS(ANDROID_NS, "android:exported", "false")
    }
}

private fun Element.androidAttribute(localName: String): String? {
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.elementChildren(tagName: String? = null): List<Element> {
    val result = ArrayList<Element>()
    for (i in 0 until childNodes.length) {
        val node = childNodes.item(i)
        if (node is Element && (tagName == null || node.tagName == tagName)) {
            result.add(node)
        }
    }
    return result
}

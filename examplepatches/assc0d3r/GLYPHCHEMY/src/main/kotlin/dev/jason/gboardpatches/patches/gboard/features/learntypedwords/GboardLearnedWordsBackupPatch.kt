package dev.jason.gboardpatches.patches.gboard.features.learntypedwords

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8And18_8_3
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal const val LEARNED_WORDS_BACKUP_MARKER =
    "dev.jason.gboardpatches.feature.learned_words_backup"

internal const val LEARNED_WORDS_BACKUP_ACTIVITY =
    "app.template.extension.learnwords.LearnedWordsBackupActivity"

/** The list screen the backup screen opens with "View learned words". */
internal const val LEARNED_WORDS_LIST_ACTIVITY =
    "app.template.extension.learnwords.LearnedWordsListActivity"

/**
 * The backup and list screens have no bytecode of their own: the activities are already part of the
 * shared extension. They only need manifest entries, plus a marker so the settings page can hide
 * itself when this patch was not selected.
 */
@Suppress("unused")
val gboardLearnedWordsBackupPatch = resourcePatch(
    name = "Learned words backup",
    description = "Adds the Learned words backup settings screen.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8And18_8_3())

    finalize {
        applyFeatureMarker(LEARNED_WORDS_BACKUP_MARKER)

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.childElements("application").firstOrNull()
                ?: error("Could not find application element in AndroidManifest.xml")

            for (className in listOf(LEARNED_WORDS_BACKUP_ACTIVITY, LEARNED_WORDS_LIST_ACTIVITY)) {
                val activity = application.childElements("activity").firstOrNull {
                    it.androidAttribute("name") == className
                } ?: document.createElement("activity").also { createdActivity ->
                    application.appendChild(createdActivity)
                }

                activity.setAndroidAttribute("name", className)
                activity.setAndroidAttribute("exported", "false")
            }
        }
    }
}

private fun Element.androidAttribute(localName: String): String? {
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.setAndroidAttribute(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}

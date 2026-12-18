package app.markpaul099.patches.gboard.settings

import app.markpaul099.patches.shared.Constants.ANDROID_NAMESPACE
import app.markpaul099.patches.shared.Constants.COMPATIBILITY_GBOARD
import app.markpaul099.patches.shared.extensionPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val SETTINGS_ACTIVITY = "app.markpaul099.extension.gifsextended.GifsExtendedSettingsActivity"
private const val SETTINGS_TITLE = "GIFs Extended"
private const val SETTINGS_SUMMARY = "Google Images GIF search and SafeSearch"

// Gboard's main settings list, and the variant used on older Android versions.
private val SETTINGS_SCREENS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

// The new entry goes right after "Emojis, stickers & GIFs".
private const val EXPRESSION_SETTINGS_FRAGMENT =
    "com.google.android.apps.inputmethod.latin.preference.ExpressionSettingsFragment"

@Suppress("unused")
val gifsExtendedSettingsPatch = resourcePatch(
    name = "GIFs Extended settings",
    description = "Adds a GIFs Extended entry to Gboard's settings with the GIF search switches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(extensionPatch)

    // Runs after every patch has executed, so a renamed package is already in place.
    finalize {
        var updatedGifSearchLabel = false
        listOf("res/values/strings.xml", "res/values-en-rGB/strings.xml").forEach { path ->
            try {
                document(path).use { document ->
                    val strings = document.getElementsByTagName("string")
                    for (index in 0 until strings.length) {
                        val string = strings.item(index) as Element
                        if (string.textContent.trim() == "Search Tenor") {
                            string.textContent = "Search Google Images"
                            updatedGifSearchLabel = true
                        }
                    }
                }
            } catch (failure: PatchException) {
                if (path == "res/values/strings.xml") {
                    throw failure
                }
            }
        }
        check(updatedGifSearchLabel) {
            "Tenor GIF search label not found in res/values/strings.xml"
        }

        val packageName = document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val activity = document.createElement("activity").apply {
                setAttributeNS(ANDROID_NAMESPACE, "android:name", SETTINGS_ACTIVITY)
                setAttributeNS(ANDROID_NAMESPACE, "android:label", SETTINGS_TITLE)
                setAttributeNS(ANDROID_NAMESPACE, "android:exported", "false")
            }
            application.appendChild(activity)
            document.documentElement.getAttribute("package")
        }

        var modifiedAnyScreen = false
        SETTINGS_SCREENS.forEach { path ->
            try {
                document(path).use { document ->
                    val elements = document.getElementsByTagName("*")
                    val expression = (0 until elements.length)
                        .map { elements.item(it) as Element }
                        .firstOrNull { element ->
                            element.getAttributeNS(ANDROID_NAMESPACE, "fragment") == EXPRESSION_SETTINGS_FRAGMENT
                        } ?: return@forEach

                    // Same kind of entry and icon as its neighbour, so it looks native.
                    val entry = document.createElement(expression.tagName).apply {
                        setAttributeNS(ANDROID_NAMESPACE, "android:key", "gifs_extended")
                        setAttributeNS(ANDROID_NAMESPACE, "android:title", SETTINGS_TITLE)
                        setAttributeNS(ANDROID_NAMESPACE, "android:summary", SETTINGS_SUMMARY)
                        setAttributeNS(ANDROID_NAMESPACE, "android:persistent", "false")
                        expression.getAttributeNS(ANDROID_NAMESPACE, "icon").takeIf { it.isNotEmpty() }?.let {
                            setAttributeNS(ANDROID_NAMESPACE, "android:icon", it)
                        }
                        appendChild(
                            document.createElement("intent").apply {
                                setAttributeNS(ANDROID_NAMESPACE, "android:targetPackage", packageName)
                                setAttributeNS(ANDROID_NAMESPACE, "android:targetClass", SETTINGS_ACTIVITY)
                            }
                        )
                    }
                    expression.parentNode.insertBefore(entry, expression.nextSibling)
                    modifiedAnyScreen = true
                }
            } catch (_: PatchException) {
                // Some Gboard builds only contain one of the settings resources.
            }
        }

        check(modifiedAnyScreen) {
            "Emojis, stickers & GIFs entry not found in Gboard settings resources"
        }
    }
}

package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Pure DOM helpers (unit-tested) used by the resource patch. All operations are idempotent. */
internal object ResourceInjection {
    val ENGLISH_STRINGS = listOf(
        STRING_CATEGORY_TITLE to "Custom endpoint",
        STRING_ENTRY_TITLE to "Rambler Custom Endpoint",
        STRING_ENTRY_SUMMARY to
            "Google Rambler or your own self-hosted STT + LLM / Voxtral gateway",
    )

    fun registerSettingsActivity(manifest: Document) {
        val application = manifest.documentElement.childElements("application").firstOrNull()
            ?: throw PatchException("AndroidManifest.xml is missing <application>")
        val activity = application.childElements("activity").firstOrNull {
            it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS
        } ?: manifest.createElement("activity").also(application::appendChild)
        activity.setAndroidAttr("name", SETTINGS_ACTIVITY_CLASS)
        activity.setAndroidAttr("exported", "false")
        activity.setAndroidAttr("theme", "@android:style/Theme.DeviceDefault.Settings")
        activity.setAndroidAttr("label", "@string/$STRING_ENTRY_TITLE")
        activity.setAndroidAttr("windowSoftInputMode", "adjustResize")
        val filter = activity.childElements("intent-filter").firstOrNull { f ->
            f.childElements("action").any { it.androidAttr("name") == OPEN_SETTINGS_ACTION }
        } ?: manifest.createElement("intent-filter").also(activity::appendChild)
        if (filter.childElements("action").none { it.androidAttr("name") == OPEN_SETTINGS_ACTION }) {
            filter.appendChild(manifest.createElement("action").apply { setAndroidAttr("name", OPEN_SETTINGS_ACTION) })
        }
        if (filter.childElements("category").none { it.androidAttr("name") == "android.intent.category.DEFAULT" }) {
            filter.appendChild(
                manifest.createElement("category").apply {
                    setAndroidAttr("name", "android.intent.category.DEFAULT")
                },
            )
        }
    }

    fun ensureStrings(strings: Document, pairs: List<Pair<String, String>> = ENGLISH_STRINGS) {
        val root = strings.documentElement
        for ((name, value) in pairs) {
            if (root.childElements("string").any { it.getAttribute("name") == name }) continue
            root.appendChild(
                strings.createElement("string").apply {
                    setAttribute("name", name)
                    textContent = value
                },
            )
        }
    }

    /**
     * Explicit trailing order so our "Custom endpoint" PreferenceCategory always renders at the
     * very bottom of the screen — below stock categories and below Rambler Enhancements even when
     * Morphe executes Rambler Enhancements' patches alphabetically after ours.
     */
    const val CATEGORY_TRAILING_ORDER = "10000"

    /**
     * Rambler voice typing screen: one separate "Custom endpoint" category appended at the very
     * bottom after all stock and Rambler Enhancements sections.
     */
    fun injectJetsonVoiceEntry(screen: Document) {
        if (screen.hasKey(PREF_KEY_ENTRY)) return
        appendCategory(screen, PREF_KEY_CATEGORY, PREF_KEY_ENTRY)
    }

    /**
     * Voice typing screens: one separate "Custom endpoint" category appended at the very bottom
     * after all stock and Rambler Enhancements sections.
     */
    fun injectVoiceEntry(screen: Document) {
        if (screen.hasKey(PREF_KEY_VOICE_ENTRY)) return
        appendCategory(screen, PREF_KEY_VOICE_CATEGORY, PREF_KEY_VOICE_ENTRY)
    }

    private fun appendCategory(screen: Document, categoryKey: String, entryKey: String) {
        val root = screen.documentElement
        val category = screen.createElement(root.categoryTag()).apply {
            setAndroidAttr("key", categoryKey)
            setAndroidAttr("title", "@string/$STRING_CATEGORY_TITLE")
            setAndroidAttr("order", CATEGORY_TRAILING_ORDER)
        }
        category.appendChild(entryPreference(screen, entryKey))
        root.appendChild(category)
    }

    private fun entryPreference(doc: Document, key: String): Element =
        doc.createElement("Preference").apply {
            setAndroidAttr("key", key)
            setAndroidAttr("persistent", "false")
            setAndroidAttr("title", "@string/$STRING_ENTRY_TITLE")
            setAndroidAttr("summary", "@string/$STRING_ENTRY_SUMMARY")
            appendChild(doc.createElement("intent").apply { setAndroidAttr("action", OPEN_SETTINGS_ACTION) })
        }

    private fun Element.categoryTag(): String =
        childElements().firstOrNull { it.tagName.endsWith("PreferenceCategory") }?.tagName
            ?: "androidx.preference.PreferenceCategory"
}

internal fun Document.hasKey(key: String): Boolean {
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        if ((all.item(i) as? Element)?.androidAttr("key") == key) return true
    }
    return false
}

internal fun Element.childElements(tagName: String? = null): List<Element> {
    val out = mutableListOf<Element>()
    for (i in 0 until childNodes.length) {
        val child = childNodes.item(i) as? Element ?: continue
        if (tagName == null || child.tagName == tagName) out.add(child)
    }
    return out
}

internal fun Element.androidAttr(localName: String): String? {
    val ns = getAttributeNS(ANDROID_NS, localName)
    if (!ns.isNullOrBlank()) return ns
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

internal fun Element.setAndroidAttr(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}

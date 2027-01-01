package dev.mozkey.panta.patches.settings

import com.akshaykadam.pixelboard.patches.gboard.shared.ANDROID_NS
import com.akshaykadam.pixelboard.patches.gboard.shared.GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS
import com.akshaykadam.pixelboard.patches.gboard.shared.GBOARD_SETTINGS_XML_PATHS
import com.akshaykadam.pixelboard.patches.gboard.shared.childElements
import com.akshaykadam.pixelboard.patches.gboard.shared.setAndroidAttribute
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Constants.PANTA_FULL_RELEASES
import com.akshaykadam.pixelboard.patches.shared.ResourcePatchContext
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val MOZKEY_SETTINGS_ACTIVITY_CLASS = "dev.mozkey.bridge.SettingsActivity"
internal const val MOZKEY_TUTORIAL_ACTIVITY_CLASS = "dev.mozkey.bridge.TutorialActivity"
private const val MOZKEY_TUTORIAL_TITLE = "使い方"
internal const val FIT_ACTIVITY_CLASS = "dev.mozkey.bridge.FitActivity"
internal const val GLASS_ACTIVITY_CLASS = "dev.mozkey.bridge.GlassActivity"
private const val GLASS_TITLE = "液体ガラス"
internal const val FIT_FRAGMENT_CLASS = "dev.mozkey.bridge.FitSettingsFragment"
internal const val FIT_ENTRY_KEY = "panta_fit"
private const val FIT_PAGE_PATH = "res/xml/setting_panta_fit.xml"
private const val FIT_TITLE = "12キーの形"
internal const val MOZKEY_SETTINGS_ENTRY_KEY = "mozkey_settings"
private const val MOZKEY_SETTINGS_TITLE = "日本語入力"
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val SLIDER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.preferencewidgets.slider.EntryListSliderPreference"
private const val TYPO_KEY = "panta_typo_correction"
private const val TYPO_TITLE = "打ち間違いを自動で直す（実験的機能）"
private const val TYPO_SUMMARY =
    "入力の手が止まると、打ち間違いを自動で直します。正しい文字が変わることもあります。" +
        "メモリの使用量が約130MB増えます（「Gboardの候補も出す」の分も含みます）"
private const val TYPO_DELAY_KEY = "panta_typo_correction_delay"
private const val TYPO_DELAY_ENTRIES = "panta_typo_delay_entries"
private const val TYPO_DELAY_VALUES = "panta_typo_delay_values"
private val TYPO_DELAYS = listOf(
    "0" to "即時", "100" to "0.1秒", "200" to "0.2秒", "300" to "0.3秒",
    "500" to "0.5秒", "700" to "0.7秒", "1000" to "1秒", "1500" to "1.5秒",
)
private const val ICON_RESOURCE_PATH = "panta/drawable/mozkey_settings_icon.xml"

internal val mozkeySettingsResourcePatch = resourcePatch(
    description = "Register dev.mozkey.bridge.SettingsActivity and add Mozkey Settings entry.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        // FitSettingsFragment is made for these versions' (renamed) settings pages. Without its page the
        // 12-key keyboard's shape cannot be turned on.
        val fits = packageMetadata.versionName in PANTA_FULL_RELEASES
        addTypoSettings()
        if (fits) addFitPage()
        installSettingsIcon()
        document("AndroidManifest.xml").use { manifestDocument ->
            document(GBOARD_SETTINGS_XML_PATHS[0]).use { settingsDocument ->
                document(GBOARD_SETTINGS_XML_PATHS[1]).use { legacySettingsDocument ->
                    val settingsDocuments = listOf(settingsDocument, legacySettingsDocument)
                    applyMozkeySettings(manifestDocument, settingsDocuments)
                    if (fits) applyFitSettings(manifestDocument, settingsDocuments)
                    if (fits) applyGlassSettings(manifestDocument)
                }
            }
        }
    }
}

/**
 * Gboard's auto-correction screen gets a Japanese part: a switch, off at first and
 * apart from Gboard's own (which is for its other languages), and a slider for how long after
 * the last key a typo is corrected. StockEngine reads both. Between them, whether Gboard has
 * downloaded the model (TypoStatusPreference).
 */
context(context: ResourcePatchContext)
private fun addTypoSettings() = with(context) {
    document("res/values/arrays.xml").use { doc ->
        fun add(name: String, items: List<String>) {
            val array = doc.createElement("string-array")
            array.setAttribute("name", name)
            items.forEach { text ->
                array.appendChild(doc.createElement("item").also { it.textContent = text })
            }
            doc.documentElement.appendChild(array)
        }
        add(TYPO_DELAY_ENTRIES, TYPO_DELAYS.map { it.second })
        add(TYPO_DELAY_VALUES, TYPO_DELAYS.map { it.first })
    }
    document("res/xml/setting_auto_correction.xml").use { doc ->
        val root = doc.documentElement
        val category = root.childElements("androidx.preference.PreferenceCategory").firstOrNull()
            ?: error("Could not find the category in setting_auto_correction.xml")
        val japanese = doc.createElement("androidx.preference.PreferenceCategory")
        japanese.setAndroidAttribute("title", "日本語")
        japanese.setAndroidAttribute("key", "panta_typo_category")
        val switch = doc.createElement("SwitchPreferenceCompat")
        switch.setAndroidAttribute("persistent", "true")
        switch.setAndroidAttribute("key", TYPO_KEY)
        switch.setAndroidAttribute("title", TYPO_TITLE)
        switch.setAndroidAttribute("summary", TYPO_SUMMARY)
        switch.setAndroidAttribute("defaultValue", "false")
        japanese.appendChild(switch)
        val status = doc.createElement("dev.mozkey.bridge.TypoStatusPreference")
        status.setAndroidAttribute("persistent", "false")
        status.setAndroidAttribute("selectable", "false")
        status.setAndroidAttribute("title", "必要なモデル")
        status.setAndroidAttribute("summary", "確認できませんでした")  // replaced by the class
        japanese.appendChild(status)
        val slider = doc.createElement(SLIDER_PREFERENCE_TAG)
        slider.setAndroidAttribute("persistent", "true")
        slider.setAndroidAttribute("key", TYPO_DELAY_KEY)
        slider.setAndroidAttribute("title", "打ち間違いを直すまでの時間")
        slider.setAndroidAttribute("entries", "@array/$TYPO_DELAY_ENTRIES")
        slider.setAndroidAttribute("entryValues", "@array/$TYPO_DELAY_VALUES")
        slider.setAndroidAttribute("dependency", TYPO_KEY)
        japanese.appendChild(slider)
        root.insertBefore(japanese, category.nextSibling)
    }
}

context(context: ResourcePatchContext)
private fun installSettingsIcon() = with(context) {
    val iconStream = object {}.javaClass.classLoader.getResourceAsStream(ICON_RESOURCE_PATH)
        ?: error("Missing bundled settings icon resource: $ICON_RESOURCE_PATH")
    val target = get("res/drawable/mozkey_settings_icon.xml", false)
    target.parentFile?.mkdirs()
    iconStream.use { input ->
        target.outputStream().use { output ->
            input.copyTo(output)
        }
    }
}

internal fun applyMozkeySettings(
    manifestDocument: Document,
    settingsDocuments: List<Document>,
) {
    val manifest = manifestDocument.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: error("Could not find <application> in AndroidManifest.xml")
    val packageName = manifest.getAttribute("package")
        .takeIf { it.isNotBlank() }
        ?: error("AndroidManifest.xml is missing package attribute")

    registerActivity(manifestDocument, application, MOZKEY_SETTINGS_ACTIVITY_CLASS, MOZKEY_SETTINGS_TITLE)
    registerActivity(manifestDocument, application, MOZKEY_TUTORIAL_ACTIVITY_CLASS, MOZKEY_TUTORIAL_TITLE)

    settingsDocuments.forEach { doc ->
        insertMozkeySettingsEntry(doc, packageName)
    }
}

/** The screen of the 「液体ガラス」 themes: opened from Gboard's theme list, no entry of its own. */
internal fun applyGlassSettings(manifestDocument: Document) {
    val application = manifestDocument.documentElement.childElements("application").firstOrNull()
        ?: error("Could not find <application> in AndroidManifest.xml")
    registerActivity(manifestDocument, application, GLASS_ACTIVITY_CLASS, GLASS_TITLE)
        .setAndroidAttribute("windowSoftInputMode", "stateVisible|adjustResize")
}

/**
 * 「12キーの形」, right on the settings' first screen under Theme: a page of Gboard's own kind
 * (FitSettingsFragment) with the 12-key keyboard's shapes, and the screen that makes one.
 */
internal fun applyFitSettings(manifestDocument: Document, settingsDocuments: List<Document>) {
    val application = manifestDocument.documentElement.childElements("application").firstOrNull()
        ?: error("Could not find <application> in AndroidManifest.xml")
    registerActivity(manifestDocument, application, FIT_ACTIVITY_CLASS, FIT_TITLE)
        .setAndroidAttribute("windowSoftInputMode", "stateVisible|adjustResize")
    settingsDocuments.forEach { doc ->
        val entries = doc.getElementsByTagName(HEADER_PREFERENCE_TAG)
        // Languages, preferences, theme: the first three on both versions of the screen.
        val theme = entries.item(minOf(2, entries.length - 1)) ?: return@forEach
        val entry = doc.createElement(HEADER_PREFERENCE_TAG)
        entry.setAndroidAttribute("persistent", "false")
        entry.setAndroidAttribute("title", FIT_TITLE)
        entry.setAndroidAttribute("selectable", "true")
        entry.setAndroidAttribute("key", FIT_ENTRY_KEY)
        entry.setAndroidAttribute("icon", "@drawable/mozkey_settings_icon")
        entry.setAndroidAttribute("fragment", FIT_FRAGMENT_CLASS)
        theme.parentNode.insertBefore(entry, theme.nextSibling)
    }
}

/** The page's rows; FitSettings adds the shapes to choose from to its two lists. */
context(context: ResourcePatchContext)
private fun addFitPage() = with(context) {
    val file = get(FIT_PAGE_PATH, false)
    file.parentFile?.mkdirs()
    file.writeText(
        """<?xml version="1.0" encoding="utf-8"?>
<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android"
    android:title="$FIT_TITLE">
    <!-- What Gboard's own pages show in place of their ColoredBackgroundSwitchPreference. -->
    <com.android.settingslib.widget.MainSwitchPreference
        android:defaultValue="false"
        android:key="panta_fit_12key"
        android:persistent="true"
        android:title="12キーの形を指に合わせる" />
    <androidx.preference.PreferenceCategory android:key="panta_fit_mine" android:title="自分の形">
        <Preference
            android:key="panta_fit_measure"
            android:persistent="false"
            android:summary="キーボードの上で、59回のタップとフリックをします"
            android:title="自分の指で測る" />
        <Preference
            android:key="panta_fit_measure_taps"
            android:persistent="false"
            android:summary="12回のタップだけ。フリックの向きは、キーの並びから決めます"
            android:title="タップだけで測る" />
    </androidx.preference.PreferenceCategory>
    <!-- Gboard takes away a category without rows: this one is there before the samples. -->
    <androidx.preference.PreferenceCategory android:key="panta_fit_samples" android:title="見本">
        <Preference
            android:key="panta_fit_samples_note"
            android:persistent="false"
            android:selectable="false"
            android:summary="右の丸で選びます。名前を押すと、キーを動かして調整できます" />
    </androidx.preference.PreferenceCategory>
</PreferenceScreen>
""",
    )
}

private fun registerActivity(
    manifestDocument: Document,
    application: Element,
    name: String,
    title: String,
): Element {
    val existingActivity = application.childElements("activity").firstOrNull {
        it.getAttributeNS(ANDROID_NS, "name") == name || it.getAttribute("android:name") == name
    }
    val activity = existingActivity ?: manifestDocument.createElement("activity").also {
        application.appendChild(it)
    }
    activity.setAndroidAttribute("name", name)
    activity.setAndroidAttribute("exported", "false")
    activity.setAndroidAttribute("label", title)
    return activity
}

private fun insertMozkeySettingsEntry(doc: Document, packageName: String) {
    val root = doc.documentElement
    val allEntries = root.childElements().flatMap { parent ->
        if (parent.tagName == "androidx.preference.PreferenceCategory") {
            parent.childElements()
        } else {
            sequenceOf(parent)
        }
    }.toList()

    val existing = allEntries.firstOrNull { entry ->
        entry.getAttributeNS(ANDROID_NS, "key") == MOZKEY_SETTINGS_ENTRY_KEY ||
            entry.getAttribute("android:key") == MOZKEY_SETTINGS_ENTRY_KEY
    }
    val entry = existing ?: doc.createElement(HEADER_PREFERENCE_TAG)

    entry.setAndroidAttribute("persistent", "false")
    entry.setAndroidAttribute("title", MOZKEY_SETTINGS_TITLE)
    entry.setAndroidAttribute("selectable", "true")
    entry.setAndroidAttribute("key", MOZKEY_SETTINGS_ENTRY_KEY)
    entry.setAndroidAttribute("icon", "@drawable/mozkey_settings_icon")

    val intent = entry.childElements("intent").firstOrNull()
        ?: doc.createElement("intent").also { entry.appendChild(it) }
    intent.setAndroidAttribute("action", "android.intent.action.MAIN")
    intent.setAndroidAttribute("targetPackage", packageName)
    intent.setAndroidAttribute("targetClass", MOZKEY_SETTINGS_ACTIVITY_CLASS)

    // Place right after PixelBoard's Advanced Settings entry if present, otherwise in the last category.
    val advancedEntry = allEntries.firstOrNull { candidate ->
        candidate.childElements("intent").any { child ->
            val cls = child.getAttributeNS(ANDROID_NS, "targetClass").ifBlank {
                child.getAttribute("android:targetClass")
            }
            cls == GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS || cls.endsWith("GboardPatchesSettingsActivity")
        }
    }

    if (advancedEntry != null && advancedEntry.parentNode != null) {
        val parent = advancedEntry.parentNode
        if (entry.parentNode != parent || advancedEntry.nextSibling != entry) {
            parent.insertBefore(entry, advancedEntry.nextSibling)
        }
        return
    }

    val targetCategory = root.childElements("androidx.preference.PreferenceCategory").lastOrNull()
    val footerPreference = root.childElements().firstOrNull {
        it.tagName == "com.android.settingslib.widget.FooterPreference"
    }
    val parent = targetCategory ?: root
    if (entry.parentNode != parent) {
        parent.insertBefore(entry, if (targetCategory == null) footerPreference else null)
    }
}

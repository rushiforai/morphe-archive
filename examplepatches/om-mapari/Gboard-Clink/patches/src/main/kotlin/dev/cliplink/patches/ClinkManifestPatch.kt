package dev.cliplink.patches

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private val SETTINGS_XML_PATHS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

/**
 * Adds our Activity and our entry in the Gboard settings.
 *
 * Coexistence rules for this patch:
 * - Add new items only. Never change or remove an item that belongs to another patch.
 * - Use names with our own prefix.
 * - Running the patch twice gives the same result.
 */
internal val clinkManifestPatch = resourcePatch(
    description = "Adds the Clink settings screen and the Gboard settings entry.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    finalize {
        val packageName = document("AndroidManifest.xml").use {
            applyClinkManifest(it)
            it.documentElement.getAttribute("package")
        }
        document(SETTINGS_XML_PATHS[0]).use { settings ->
            document(SETTINGS_XML_PATHS[1]).use { legacy ->
                applyClinkSettingsEntry(listOf(settings, legacy), packageName)
            }
        }
    }
}

internal fun applyClinkManifest(document: Document) {
    val manifest = document.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    val activity = ensureComponent(document, application, "activity", Constants.SETTINGS_ACTIVITY_CLASS)
    activity.setAndroidAttribute("exported", "false")
    activity.setAndroidAttribute("label", Constants.SETTINGS_ENTRY_TITLE)
    activity.setAndroidAttribute("theme", "@android:style/Theme.DeviceDefault.Light.NoActionBar")
    ensureIntentFilter(document, activity, listOf(Constants.SETTINGS_ACTION), listOf(CATEGORY_DEFAULT))

    Constants.PERMISSIONS.forEach { ensureUsesPermission(document, manifest, it) }
    ensureOptionalUsesFeature(document, manifest, Constants.CAMERA_FEATURE)

    val scanActivity = ensureComponent(document, application, "activity", Constants.QR_SCAN_ACTIVITY_CLASS)
    scanActivity.setAndroidAttribute("exported", "false")
    scanActivity.setAndroidAttribute("label", "Scan QR code")
    scanActivity.setAndroidAttribute("theme", "@android:style/Theme.DeviceDefault.NoActionBar")

    // The pairing screen opens from a clink://pair link (QR code). It must be exported so the
    // camera app can start it. It always asks the user to confirm before it pairs.
    val pairActivity = ensureComponent(document, application, "activity", Constants.PAIR_ACTIVITY_CLASS)
    pairActivity.setAndroidAttribute("exported", "true")
    pairActivity.setAndroidAttribute("label", Constants.APP_NAME)
    // The screen shows its own dialogs on top of a see-through window.
    pairActivity.setAndroidAttribute("theme", "@android:style/Theme.Translucent.NoTitleBar")
    pairActivity.setAndroidAttribute("excludeFromRecents", "true")
    ensureIntentFilter(
        document,
        pairActivity,
        listOf("android.intent.action.VIEW"),
        listOf(CATEGORY_DEFAULT, "android.intent.category.BROWSABLE"),
        dataScheme = Constants.PAIR_LINK_SCHEME,
        dataHost = Constants.PAIR_LINK_HOST,
    )

    val service = ensureComponent(document, application, "service", Constants.SERVICE_CLASS)
    service.setAndroidAttribute("exported", "false")
    service.setAndroidAttribute("foregroundServiceType", "connectedDevice")

    // Shares received images with the apps that read the clipboard. Not exported. Access is by
    // temporary URI grants only.
    val provider = ensureComponent(document, application, "provider", Constants.MEDIA_PROVIDER_CLASS)
    provider.setAndroidAttribute("authorities", Constants.MEDIA_AUTHORITY)
    provider.setAndroidAttribute("exported", "false")
    provider.setAndroidAttribute("grantUriPermissions", "true")

    val receiver = ensureComponent(document, application, "receiver", Constants.BOOT_RECEIVER_CLASS)
    receiver.setAndroidAttribute("exported", "false")
    ensureIntentFilter(
        document,
        receiver,
        listOf("android.intent.action.BOOT_COMPLETED", "android.intent.action.MY_PACKAGE_REPLACED"),
        emptyList(),
    )

    val marker = application.childElements("meta-data").firstOrNull {
        it.androidAttribute("name") == Constants.FEATURE_MARKER_NAME
    } ?: document.createElement("meta-data").also { application.appendChild(it) }
    marker.setAndroidAttribute("name", Constants.FEATURE_MARKER_NAME)
    marker.setAndroidAttribute("value", "true")
}

private fun ensureComponent(
    document: Document,
    application: Element,
    tag: String,
    className: String,
): Element {
    val existing = application.childElements(tag).firstOrNull { it.androidAttribute("name") == className }
    val component = existing ?: document.createElement(tag).also { application.appendChild(it) }
    component.setAndroidAttribute("name", className)
    return component
}

/** Adds a uses-permission element only when no uses-permission or uses-permission-sdk-23 element with this name exists yet. */
private fun ensureUsesPermission(document: Document, manifest: Element, name: String) {
    val exists = (manifest.childElements("uses-permission") + manifest.childElements("uses-permission-sdk-23"))
        .any { it.androidAttribute("name") == name }
    if (exists) return
    val element = document.createElement("uses-permission")
    element.setAndroidAttribute("name", name)
    manifest.insertBefore(element, manifest.firstChild)
}

/** Ensures a hardware feature is declared optional (`android:required="false"`) without duplicating it. */
private fun ensureOptionalUsesFeature(document: Document, manifest: Element, name: String) {
    val existing = manifest.childElements("uses-feature").firstOrNull { it.androidAttribute("name") == name }
    if (existing != null) {
        if (existing.androidAttribute("required") != "false") {
            existing.setAndroidAttribute("required", "false")
        }
        return
    }
    val element = document.createElement("uses-feature")
    element.setAndroidAttribute("name", name)
    element.setAndroidAttribute("required", "false")
    manifest.insertBefore(element, manifest.firstChild)
}

/**
 * Adds one intent filter with the given actions, categories, and an optional data scheme and host.
 * Does nothing when a filter with all the same actions and the same data scheme exists.
 */
private fun ensureIntentFilter(
    document: Document,
    component: Element,
    actions: List<String>,
    categories: List<String>,
    dataScheme: String? = null,
    dataHost: String? = null,
) {
    val exists = component.childElements("intent-filter").any { filter ->
        val names = filter.childElements("action").mapNotNull { it.androidAttribute("name") }
        val scheme = filter.childElements("data").firstOrNull()?.androidAttribute("scheme")
        names.containsAll(actions) && scheme == dataScheme
    }
    if (exists) return
    val filter = document.createElement("intent-filter")
    actions.forEach { name ->
        filter.appendChild(document.createElement("action").also { it.setAndroidAttribute("name", name) })
    }
    categories.forEach { name ->
        filter.appendChild(document.createElement("category").also { it.setAndroidAttribute("name", name) })
    }
    if (dataScheme != null) {
        val data = document.createElement("data")
        data.setAndroidAttribute("scheme", dataScheme)
        if (dataHost != null) data.setAndroidAttribute("host", dataHost)
        filter.appendChild(data)
    }
    component.appendChild(filter)
}

private const val CATEGORY_DEFAULT = "android.intent.category.DEFAULT"

/**
 * Adds the Gboard Clink Patches entry to each Gboard settings document.
 *
 * Put new entries at the end of the last preference category. Use an explicit component because
 * Android restricts implicit intents to exported activities for apps targeting Android 14+.
 */
internal fun applyClinkSettingsEntry(settingsDocuments: List<Document>, packageName: String) {
    require(packageName.isNotBlank()) { "The Gboard manifest must declare a package name" }
    settingsDocuments.forEach { document ->
        val root = document.documentElement
        val all = root.descendantElements()
        val existing = all.firstOrNull { it.androidAttribute("key") == Constants.SETTINGS_ENTRY_KEY }
        val rateUs = all.firstOrNull { it.tagName == RATE_US_PREFERENCE_TAG }
        val footer = root.childElements().firstOrNull { it.tagName == FOOTER_PREFERENCE_TAG }
        val lastCategory = root.childElements(CATEGORY_TAG).lastOrNull()

        val entry = existing?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
            ?: document.createElement(HEADER_PREFERENCE_TAG).also { created ->
                if (existing != null) existing.parentNode.replaceChild(created, existing)
            }

        entry.setAndroidAttribute("key", Constants.SETTINGS_ENTRY_KEY)
        entry.setAndroidAttribute("title", Constants.SETTINGS_ENTRY_TITLE)
        entry.setAndroidAttribute("persistent", "false")
        entry.setAndroidAttribute("selectable", "true")
        rateUs?.androidAttribute("icon")?.let { entry.setAndroidAttribute("icon", it) }

        val intent = entry.childElements("intent").firstOrNull()
            ?: document.createElement("intent").also { entry.appendChild(it) }
        intent.setAndroidAttribute("action", Constants.SETTINGS_ACTION)
        intent.setAndroidAttribute("targetPackage", packageName)
        intent.setAndroidAttribute("targetClass", Constants.SETTINGS_ACTIVITY_CLASS)

        when {
            entry.parentNode != null -> Unit // Keep an existing place.
            lastCategory != null -> lastCategory.appendChild(entry)
            footer != null -> root.insertBefore(entry, footer)
            else -> root.appendChild(entry)
        }
    }
}

private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val CATEGORY_TAG = "androidx.preference.PreferenceCategory"
private const val FOOTER_PREFERENCE_TAG = "com.android.settingslib.widget.FooterPreference"
private const val RATE_US_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.rateus.RateUsPreference"

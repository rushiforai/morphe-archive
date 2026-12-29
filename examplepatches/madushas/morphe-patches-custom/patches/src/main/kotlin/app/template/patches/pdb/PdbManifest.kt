package app.template.patches.pdb

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node

/**
 * Pure DOM helpers for Pdb's manifest/layout edits. Kept outside the patch
 * builders so they can be unit-tested without an APK fixture.
 */
internal fun pdbElementName(element: Element): String {
    val direct = element.getAttribute("android:name")
    if (direct.isNotBlank()) return direct
    return element.attributes?.getNamedItem("android:name")?.nodeValue ?: ""
}

internal fun pdbSetElementEnabled(element: Element, enabled: Boolean) {
    element.setAttribute("android:enabled", enabled.toString())
}

internal fun pdbElements(document: Document): List<Element> {
    val nodes = document.getElementsByTagName("*")
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

internal fun pdbChildElements(parent: Element): List<Element> {
    val children = parent.childNodes
    return (0 until children.length).mapNotNull { children.item(it) as? Element }
}

/** Removes base-APK split requirements so a single rebuilt APK can install. */
internal fun applyPdbStandaloneSplitRemoval(document: Document): List<String> {
    val removed = mutableListOf<String>()
    val roots = mutableListOf<Element>()
    (document.documentElement as? Element)?.let(roots::add)
    val applications = document.getElementsByTagName("application")
    for (i in 0 until applications.length) {
        (applications.item(i) as? Element)?.let(roots::add)
    }
    for (element in roots) {
        val attributes = element.attributes ?: continue
        val toRemove = mutableListOf<String>()
        for (j in 0 until attributes.length) {
            val attr = attributes.item(j) ?: continue
            val name = attr.nodeName ?: continue
            if (name.endsWith("requiredSplitTypes") || name.endsWith("isSplitRequired")) {
                toRemove += name
            }
        }
        for (name in toRemove) {
            element.removeAttribute(name)
            removed += name
        }
    }
    return removed
}

/** Disables ad-SDK auto-initialisation providers/services and Unity's startup entry. */
internal fun applyPdbAdDisables(document: Document): List<String> {
    val handled = mutableListOf<String>()
    val initProviders = PdbAnchors.AD_INIT_PROVIDERS.toSet()
    val elements = pdbElements(document).toMutableList()
    val iterator = elements.iterator()
    while (iterator.hasNext()) {
        val element = iterator.next()
        val name = pdbElementName(element)
        when {
            name in initProviders -> {
                pdbSetElementEnabled(element, false)
                if (element.tagName == "provider") {
                    element.setAttribute("android:exported", "false")
                }
                handled += name
            }
            name == PdbAnchors.ADS_SERVICE -> {
                pdbSetElementEnabled(element, false)
                handled += name
            }
            element.tagName == "meta-data" && name == PdbAnchors.UNITY_ADS_STARTUP -> {
                element.parentNode?.removeChild(element)
                handled += name
            }
            element.tagName == "meta-data" && name == "com.google.android.gms.ads.AD_MANAGER_APP" -> {
                element.setAttribute("android:value", "false")
                handled += name
            }
        }
    }
    return handled
}

private val PFDB_TRACKER_OPT_OUTS = linkedMapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_performance_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_in_app_messaging_auto_init_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "analytics_collection_enabled" to "false",
)

/**
 * Disables third-party telemetry components, applies the SDKs' own collection
 * opt-out meta-data (Crashlytics/Firebase Analytics keep loading but stop
 * collecting), and removes ad-identifier/attribution permissions.
 */
internal fun applyPdbTrackerDisables(document: Document): List<String> {
    val handled = mutableListOf<String>()
    val trackerComponents = PdbAnchors.TRACKER_COMPONENTS.toSet()

    for (element in pdbElements(document)) {
        val name = pdbElementName(element)
        if (name in trackerComponents) {
            pdbSetElementEnabled(element, false)
            if (element.tagName == "provider") {
                element.setAttribute("android:exported", "false")
            }
            handled += name
        }
    }

    val application = document.getElementsByTagName("application").item(0) as? Element
    if (application != null) {
        val metas = document.getElementsByTagName("meta-data")
        val seen = mutableSetOf<String>()
        for (i in 0 until metas.length) {
            val el = metas.item(i) as? Element ?: continue
            val name = pdbElementName(el)
            val value = PFDB_TRACKER_OPT_OUTS[name] ?: continue
            el.setAttribute("android:value", value)
            seen += name
            handled += name
        }
        for ((name, value) in PFDB_TRACKER_OPT_OUTS) {
            if (name in seen) continue
            val meta = document.createElement("meta-data")
            meta.setAttribute("android:name", name)
            meta.setAttribute("android:value", value)
            application.appendChild(meta)
            handled += name
        }
    }

    val permissions = PdbAnchors.AD_IDENTIFIER_PERMISSIONS.toSet()
    val uses = document.getElementsByTagName("uses-permission")
    for (i in uses.length - 1 downTo 0) {
        val el = uses.item(i) as? Element ?: continue
        val name = pdbElementName(el)
        if (name in permissions) {
            el.parentNode?.removeChild(el)
            handled += name
        }
    }
    return handled
}

private fun ensureActivity(document: Document, application: Element, className: String, label: String? = null) {
    val activities = document.getElementsByTagName("activity")
    for (i in 0 until activities.length) {
        val el = activities.item(i) as? Element ?: continue
        if (pdbElementName(el) == className) return
    }
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", className)
    if (label != null) activity.setAttribute("android:label", label)
    activity.setAttribute("android:exported", "false")
    application.appendChild(activity)
}

private fun ensureProvider(document: Document, application: Element, className: String, authority: String) {
    val providers = document.getElementsByTagName("provider")
    for (i in 0 until providers.length) {
        val el = providers.item(i) as? Element ?: continue
        if (pdbElementName(el) == className) return
    }
    val provider = document.createElement("provider")
    provider.setAttribute("android:name", className)
    provider.setAttribute("android:authorities", authority)
    provider.setAttribute("android:exported", "false")
    provider.setAttribute("android:initOrder", "100")
    application.appendChild(provider)
}

/**
 * Registers only the extension's own settings/history activities and the
 * startup provider. It deliberately does not register the shared FAB menu
 * controller/provider: Pdb's entry points are the native settings row and the
 * launcher long-press shortcut.
 */
internal fun installPdbSettingsManifest(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: error("Manifest has no <application> element")
    ensureActivity(document, application, PdbAnchors.SETTINGS_ACTIVITY, PdbAnchors.SETTINGS_ENTRY_LABEL)
    ensureActivity(document, application, PdbAnchors.SOUL_HISTORY_ACTIVITY)
    ensureProvider(
        document,
        application,
        PdbAnchors.INIT_PROVIDER,
        "${PdbAnchors.PACKAGE}.morphe.init",
    )
}

private fun Element.pdbFirstChildElement(): Element? {
    var child: Node? = firstChild
    while (child != null) {
        if (child is Element) return child
        child = child.nextSibling
    }
    return null
}

/**
 * Injects a native PBDTextView section label + card with an ActionCell row at
 * the top of Pdb's Settings screen layout. The row id is wired by
 * `SettingsEntryHook`; the label/row text is also set here so the layout is
 * complete even before the hook runs.
 */
internal fun addPdbSettingsSection(document: Document): Boolean {
    val content = pdbElements(document).firstOrNull { element ->
        val id = element.getAttribute("android:id")
        id == "@id/contentLayout" || id == "@+id/contentLayout"
    } ?: return false
    if (pdbElements(document).any {
            it.getAttribute("android:id") == "@+id/${PdbAnchors.SETTINGS_ENTRY_ID}" ||
                it.getAttribute("android:id") == "@id/${PdbAnchors.SETTINGS_ENTRY_ID}"
        }
    ) {
        return true
    }

    fun element(tag: String, attributes: List<Pair<String, String>>): Element =
        document.createElement(tag).apply {
            for ((key, value) in attributes) setAttribute(key, value)
        }

    val label = element(
        "pdb.app.base.wigets.PBDTextView",
        listOf(
            "android:textSize" to "14.0sp",
            "android:textColor" to "@color/gray_04",
            "android:layout_width" to "wrap_content",
            "android:layout_height" to "wrap_content",
            "android:layout_marginTop" to "24.0dip",
            "android:layout_marginStart" to "24.0dip",
            "android:text" to "Morphe",
        ),
    )
    val card = element(
        "LinearLayout",
        listOf(
            "android:orientation" to "vertical",
            "android:background" to "@drawable/content_bg_r8",
            "android:layout_width" to "fill_parent",
            "android:layout_height" to "wrap_content",
            "android:layout_marginTop" to "8.0dip",
            "android:layout_marginStart" to "12.0dip",
            "android:layout_marginEnd" to "12.0dip",
        ),
    )
    val entry = element(
        "pdb.app.base.wigets.ActionCell",
        listOf(
            "android:id" to "@+id/${PdbAnchors.SETTINGS_ENTRY_ID}",
            "android:layout_width" to "fill_parent",
            "android:layout_height" to "wrap_content",
            "app:ac_show_arrow" to "true",
            "app:ac_show_divider" to "false",
            "app:ac_text" to PdbAnchors.SETTINGS_ENTRY_LABEL,
        ),
    )
    card.appendChild(entry)
    val first = content.pdbFirstChildElement()
    if (first != null) {
        content.insertBefore(label, first)
        content.insertBefore(card, label.nextSibling)
    } else {
        content.appendChild(label)
        content.appendChild(card)
    }
    return true
}

package app.template.patches.thetransit

import org.w3c.dom.Document
import org.w3c.dom.Element

private const val android = "http://schemas.android.com/apk/res/android"
private val names = setOf("com.google.android.geo.API_KEY", "com.google.android.maps.v2.API_KEY")

internal fun configureMaps(manifest: Document, key: String) {
    require(Regex("AIza[A-Za-z0-9_-]{35}").matches(key)) { "Invalid Maps key format" }
    val apps = manifest.getElementsByTagName("application")
    require(apps.length == 1) { "Expected a single application" }
    val app = apps.item(0) as Element
    val entries = app.getElementsByTagName("meta-data")
    fun Element.attr(name: String) = getAttributeNodeNS(android, name) ?: getAttributeNode("android:$name")
    val entry = (0 until entries.length).map { entries.item(it) as Element }
        .filter { it.parentNode == app && it.attr("name")?.value in names }
        .singleOrNull() ?: error("Expected one application-level Maps key")
    require(entry.attr("resource") == null) { "Unexpected Maps resource metadata" }
    val value = entry.attr("value") ?: error("Missing Maps value")
    value.value = key
    check(value.value == key) { "Maps manifest update failed" }
}

internal fun transitMapsKey(override: String?): String =
    override.orEmpty().trim().ifEmpty { bundledTransitMapsKey }

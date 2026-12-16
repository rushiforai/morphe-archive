package dev.vtsal.blinkitlit.patches

import org.w3c.dom.Document
import org.w3c.dom.Element

/** Record actual patch selection in the patched manifest, not guesses from the UI. */
internal fun markInstalled(manifest: Document, key: String) {
    val ns = "http://schemas.android.com/apk/res/android"
    val apps = manifest.getElementsByTagName("application")
    check(apps.length == 1)
    val app = apps.item(0) as Element
    val name = "dev.vtsal.blinkitlit.patch.$key"
    val metadata = app.getElementsByTagName("meta-data")
    if ((0 until metadata.length).any { (metadata.item(it) as Element).getAttributeNS(ns, "name") == name }) return
    val marker = manifest.createElement("meta-data")
    marker.setAttributeNS(ns, "android:name", name)
    marker.setAttributeNS(ns, "android:value", "true")
    app.appendChild(marker)
}

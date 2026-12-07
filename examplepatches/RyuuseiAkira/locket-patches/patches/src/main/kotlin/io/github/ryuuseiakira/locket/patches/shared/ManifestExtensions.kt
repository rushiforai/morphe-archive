// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/ManifestExtensions.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Shared AndroidManifest XML helpers

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.xml.XmlElement

/** Sets `android:value` on an existing `<meta-data android:name="[name]">` child or appends one. */
internal fun XmlElement.setOrAppendMetaData(name: String, value: String) {
    val existing = children("meta-data").firstOrNull { it.attribute("android:name") == name }
    if (existing != null) {
        existing.setAttribute("android:value", value)
        return
    }
    appendChild("meta-data") {
        setAttribute("android:name", name)
        setAttribute("android:value", value)
    }
}

/** Ensures `<uses-permission android:name="[permissionName]" />` exists under `<manifest>` (idempotent). */
internal fun XmlElement.ensureUsesPermission(permissionName: String) {
    val existing = children("uses-permission").firstOrNull { it.attribute("android:name") == permissionName }
    if (existing != null) {
        return
    }
    appendChild("uses-permission") {
        setAttribute("android:name", permissionName)
    }
}

/** Ensures `<activity android:name="[activityName]" ... />` exists under `<application>` (idempotent). */
internal fun XmlElement.ensureActivity(activityName: String, attributes: Map<String, String>) {
    val existing = children("activity").firstOrNull { it.attribute("android:name") == activityName }
    if (existing != null) {
        for ((key, value) in attributes) {
            existing.setAttribute(key, value)
        }
        return
    }
    appendChild("activity") {
        setAttribute("android:name", activityName)
        for ((key, value) in attributes) {
            setAttribute(key, value)
        }
    }
}

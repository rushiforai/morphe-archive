// patches/src/main/kotlin/app/zaxor/patches/locket/shared/ManifestExtensions.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Shared AndroidManifest XML helpers

package app.zaxor.patches.locket.shared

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

/** Ensures a non-root Quick Settings `TileService` entry exists under `<application>` (idempotent). */
internal fun XmlElement.ensureQuickSettingsTileService(
    serviceName: String,
    label: String,
    iconRes: String,
) {
    val existing = children("service").firstOrNull { it.attribute("android:name") == serviceName }
    if (existing != null) {
        existing.setAttribute("android:label", label)
        existing.setAttribute("android:icon", iconRes)
        existing.setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
        existing.setAttribute("android:exported", "true")
        return
    }
    appendChild("service") {
        setAttribute("android:name", serviceName)
        setAttribute("android:label", label)
        setAttribute("android:icon", iconRes)
        setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
        setAttribute("android:exported", "true")
        appendChild("intent-filter") {
            appendChild("action") {
                setAttribute("android:name", "android.service.quicksettings.action.QS_TILE")
            }
        }
    }
}

/** Ensures `<receiver android:name="[receiverName]" android:exported="[exported]" />` exists under `<application>` (idempotent). */
internal fun XmlElement.ensureReceiver(receiverName: String, exported: Boolean = false) {
    val existing = children("receiver").firstOrNull { it.attribute("android:name") == receiverName }
    if (existing != null) {
        existing.setAttribute("android:exported", exported.toString())
        return
    }
    appendChild("receiver") {
        setAttribute("android:name", receiverName)
        setAttribute("android:exported", exported.toString())
    }
}

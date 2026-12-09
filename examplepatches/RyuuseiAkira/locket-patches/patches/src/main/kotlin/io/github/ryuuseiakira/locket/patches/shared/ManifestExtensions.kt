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

private fun XmlElement.ensureIntentFilterAction(actionName: String) {
    val hasAction = children("intent-filter").any { filter ->
        filter.children("action").any { it.attribute("android:name") == actionName }
    }
    if (!hasAction) {
        appendChild("intent-filter") {
            appendChild("action") {
                setAttribute("android:name", actionName)
            }
        }
    }
}

/** Ensures a Quick Settings `TileService` `<service>` entry exists under `<application>` (idempotent). */
internal fun XmlElement.ensureQuickSettingsTileService(
    serviceName: String,
    label: String,
    iconRes: String,
) {
    val qsTileAction = "android.service.quicksettings.action.QS_TILE"
    val existing = children("service").firstOrNull { it.attribute("android:name") == serviceName }
    if (existing != null) {
        existing.setAttribute("android:label", label)
        existing.setAttribute("android:icon", iconRes)
        existing.setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
        existing.setAttribute("android:exported", "true")
        existing.ensureIntentFilterAction(qsTileAction)
        return
    }
    appendChild("service") {
        setAttribute("android:name", serviceName)
        setAttribute("android:label", label)
        setAttribute("android:icon", iconRes)
        setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
        setAttribute("android:exported", "true")
        ensureIntentFilterAction(qsTileAction)
    }
}

/** Ensures a non-root `NotificationListenerService` `<service>` entry exists under `<application>` (idempotent). */
internal fun XmlElement.ensureNotificationListenerService(
    serviceName: String,
    label: String,
) {
    val listenerAction = "android.service.notification.NotificationListenerService"
    val existing = children("service").firstOrNull { it.attribute("android:name") == serviceName }
    if (existing != null) {
        existing.setAttribute("android:label", label)
        existing.setAttribute("android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
        existing.setAttribute("android:exported", "true")
        existing.ensureIntentFilterAction(listenerAction)
        return
    }
    appendChild("service") {
        setAttribute("android:name", serviceName)
        setAttribute("android:label", label)
        setAttribute("android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
        setAttribute("android:exported", "true")
        ensureIntentFilterAction(listenerAction)
    }
}

// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/ManifestExtensions.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Shared AndroidManifest XML helpers

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

@PublishedApi
internal inline fun withManifestElement(tag: String, block: XmlElement.() -> Unit) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val element = manifest.elements(tag).firstOrNull()
            ?: throw PatchException("AndroidManifest.xml does not contain a <$tag> element.")
        element.block()
    }
}

internal inline fun withManifestApplication(block: XmlElement.() -> Unit) =
    withManifestElement("application", block)

internal inline fun withManifestRoot(block: XmlElement.() -> Unit) =
    withManifestElement("manifest", block)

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

/**
 * Ensures Locket's main launcher `<activity>` (`.MainActivity` / `com.locket.Locket.MainActivity`,
 * falling back to the `<activity>` declaring `MAIN` + `LAUNCHER`) includes an `ACTION_SEND`
 * `<intent-filter>` accepting image and video MIME types (idempotent).
 */
internal fun XmlElement.ensureMainActivityShareIntentFilter() {
    val sendAction = "android.intent.action.SEND"
    val defaultCategory = "android.intent.category.DEFAULT"
    val mainAction = "android.intent.action.MAIN"
    val launcherCategory = "android.intent.category.LAUNCHER"

    val activities = children("activity")
    val mainActivity = activities.firstOrNull { activity ->
        val name = activity.attribute("android:name")
        name == "com.locket.Locket.MainActivity" || name == ".MainActivity"
    } ?: activities.firstOrNull { activity ->
        activity.children("intent-filter").any { filter ->
            filter.children("action").any { it.attribute("android:name") == mainAction } &&
                filter.children("category").any { it.attribute("android:name") == launcherCategory }
        }
    } ?: throw PatchException("AndroidManifest.xml does not contain MainActivity or a launcher <activity>.")

    val existingFilter = mainActivity.children("intent-filter").firstOrNull { filter ->
        filter.children("action").any { it.attribute("android:name") == sendAction }
    }
    if (existingFilter != null) {
        if (existingFilter.children("category").none { it.attribute("android:name") == defaultCategory }) {
            existingFilter.appendChild("category") {
                setAttribute("android:name", defaultCategory)
            }
        }
        if (existingFilter.children("data").none { it.attribute("android:mimeType") == "image/*" }) {
            existingFilter.appendChild("data") {
                setAttribute("android:mimeType", "image/*")
            }
        }
        if (existingFilter.children("data").none { it.attribute("android:mimeType") == "video/*" }) {
            existingFilter.appendChild("data") {
                setAttribute("android:mimeType", "video/*")
            }
        }
        return
    }

    mainActivity.appendChild("intent-filter") {
        appendChild("action") {
            setAttribute("android:name", sendAction)
        }
        appendChild("category") {
            setAttribute("android:name", defaultCategory)
        }
        appendChild("data") {
            setAttribute("android:mimeType", "image/*")
        }
        appendChild("data") {
            setAttribute("android:mimeType", "video/*")
        }
    }
}

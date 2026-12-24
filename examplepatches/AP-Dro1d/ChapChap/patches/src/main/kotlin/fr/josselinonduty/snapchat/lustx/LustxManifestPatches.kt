/*
 * Portions adapted from Lustx Patches (https://codeberg.org/10kx/lustx-patches,
 * originally by sqzass, GPLv3) for ChapChap / Snapchat. See LUSTX_PORT.md.
 */
package fr.josselinonduty.snapchat.lustx

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.stringOption
import fr.josselinonduty.snapchat.snapResourcePatch
import org.w3c.dom.Element
import org.w3c.dom.Node

private fun childrenOf(parent: Element, tag: String): List<Element> {
    val out = mutableListOf<Element>()
    var n: Node? = parent.firstChild
    while (n != null) {
        if (n is Element && n.tagName == tag) out.add(n)
        n = n.nextSibling
    }
    return out
}

private fun hasLauncherCategory(activity: Element): Boolean = childrenOf(activity, "intent-filter").any { filter ->
    childrenOf(filter, "category").any { it.getAttribute("android:name") == "android.intent.category.LAUNCHER" }
}

/** Lustx "Rename app label": sets a literal launcher name for Snapchat. */
val lustxRenameAppLabelPatch = snapResourcePatch(
    name = "Rename app label",
    description = "Safe: Lustx port: sets a literal launcher name for Snapchat instead of the default app label.",
    default = false,
) {
    val labelOption by stringOption(
        key = "appLabel",
        default = "Current",
        title = "App label",
        description = "New display name shown in the launcher, or 'Current' to keep it.",
        required = true,
    ) { v -> v == "Current" || !v.isNullOrBlank() }

    execute {
        val label = labelOption ?: return@execute
        if (label == "Current") return@execute

        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)

            childrenOf(app, "activity").filter { hasLauncherCategory(it) }.forEach {
                it.setAttribute("android:label", label)
            }
            childrenOf(app, "activity-alias").forEach { it.setAttribute("android:label", label) }
        }
        println("ChapChapLustx: Rename app label set to '$label'")
    }
}

/** Lustx "Hide app icon": removes LAUNCHER category from all activities/aliases. */
val lustxHideAppIconPatch = snapResourcePatch(
    name = "Hide app icon",
    description = "Safe: Lustx port: hides Snapchat from the launcher by replacing LAUNCHER categories with DEFAULT.",
    default = false,
) {
    execute {
        var changed = 0
        document("AndroidManifest.xml").use { doc ->
            val nl = doc.getElementsByTagName("category")
            (0 until nl.length).map { nl.item(it) as Element }.forEach { el ->
                if (el.getAttribute("android:name") == "android.intent.category.LAUNCHER") {
                    el.setAttribute("android:name", "android.intent.category.DEFAULT")
                    changed++
                }
            }
        }
        println("ChapChapLustx: Hide app icon rewrote $changed LAUNCHER categor(ies)")
    }
}

private fun permissionNames(vararg names: String): List<String> = names.map { "android.permission.$it" }

/** Lustx "Strip sensitive permissions": removes selected permission classes from AndroidManifest. */
val lustxStripSensitivePermissionsPatch = snapResourcePatch(
    name = "Strip sensitive permissions",
    description = "Safe: Lustx port: removes selected sensitive permissions from Snapchat's manifest (opt-in categories).",
    default = false,
) {
    val location by booleanOption("location", true, title = "Location")
    val contacts by booleanOption("contacts", true, title = "Contacts & accounts")
    val smsCallLog by booleanOption("smsCallLog", true, title = "SMS & call log")
    val phone by booleanOption("phone", true, title = "Phone")
    val cameraMic by booleanOption("cameraMic", false, title = "Camera & microphone")
    val storage by booleanOption("storage", false, title = "Storage / media")
    val sensors by booleanOption("sensors", true, title = "Sensors & activity")
    val calendar by booleanOption("calendar", true, title = "Calendar")
    val nearby by booleanOption("nearby", true, title = "Nearby devices")
    val notifications by booleanOption("notifications", false, title = "Notifications")

    execute {
        val remove = mutableSetOf<String>()
        if (location == true) remove += permissionNames(
            "ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION", "ACCESS_BACKGROUND_LOCATION", "ACCESS_MEDIA_LOCATION",
        )
        if (contacts == true) remove += permissionNames("READ_CONTACTS", "WRITE_CONTACTS", "GET_ACCOUNTS")
        if (smsCallLog == true) remove += permissionNames(
            "SEND_SMS", "RECEIVE_SMS", "READ_SMS", "RECEIVE_MMS", "RECEIVE_WAP_PUSH", "READ_CELL_BROADCASTS",
            "READ_CALL_LOG", "WRITE_CALL_LOG", "PROCESS_OUTGOING_CALLS",
        )
        if (phone == true) remove += permissionNames(
            "READ_PHONE_STATE", "READ_PHONE_NUMBERS", "CALL_PHONE", "ANSWER_PHONE_CALLS", "ADD_VOICEMAIL",
            "USE_SIP", "ACCEPT_HANDOVER",
        )
        if (cameraMic == true) remove += permissionNames("CAMERA", "RECORD_AUDIO")
        if (storage == true) remove += permissionNames(
            "READ_EXTERNAL_STORAGE", "WRITE_EXTERNAL_STORAGE", "READ_MEDIA_IMAGES", "READ_MEDIA_VIDEO",
            "READ_MEDIA_AUDIO", "MANAGE_EXTERNAL_STORAGE",
        )
        if (sensors == true) remove += permissionNames(
            "BODY_SENSORS", "BODY_SENSORS_BACKGROUND", "ACTIVITY_RECOGNITION", "HIGH_SAMPLING_RATE_SENSORS",
        )
        if (calendar == true) remove += permissionNames("READ_CALENDAR", "WRITE_CALENDAR")
        if (nearby == true) remove += permissionNames(
            "BLUETOOTH_SCAN", "BLUETOOTH_CONNECT", "BLUETOOTH_ADVERTISE", "NEARBY_WIFI_DEVICES", "UWB_RANGING",
        )
        if (notifications == true) remove += permissionNames("POST_NOTIFICATIONS")

        var removed = 0
        document("AndroidManifest.xml").use { doc ->
            listOf("uses-permission", "uses-permission-sdk-23").forEach { tag ->
                val nl = doc.getElementsByTagName(tag)
                (0 until nl.length).map { nl.item(it) as Element }
                    .filter { it.getAttribute("android:name") in remove }
                    .forEach {
                        it.parentNode.removeChild(it)
                        removed++
                    }
            }
        }
        println("ChapChapLustx: Strip sensitive permissions removed $removed permission entry(ies)")
    }
}

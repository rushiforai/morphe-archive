package app.template.patches.gboard

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val OTP_ACTIVITY = "app.template.extension.otp.OtpAutoCopyActivity"
private const val OTP_LISTENER = "app.template.extension.otp.OtpNotificationListener"

private const val OTP_ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val OTP_QUERY_ALL_PACKAGES = "android.permission.QUERY_ALL_PACKAGES"
private const val OTP_BIND_PERMISSION = "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
private const val OTP_LISTENER_ACTION = "android.service.notification.NotificationListenerService"

/**
 * Gboard copies the verification code of the notifications of the apps chosen in the new "OTP auto
 * copy" screen (under "LW patch" in Gboard's settings), so no third-party app is needed.
 *
 * Only resources are edited (the manifest): the screen, the notification listener service and the
 * permission to list the installed apps. The code itself is in the extension, so nothing here
 * depends on Gboard's obfuscated code and the patch is not tied to one Gboard build.
 *
 * Gboard needs notification access once (Settings > Notifications > Device & app notifications,
 * or the "Notification access" row at the top of the screen).
 */
@Suppress("unused")
val otpAutoCopyPatch = resourcePatch(
    name = "OTP auto copy",
    description = "Adds an \"OTP auto copy\" screen (under \"LW patch\" in Gboard settings): pick the " +
        "apps whose notifications Gboard watches, and it copies the verification code to the " +
        "clipboard as plain text, shown normally. Years, birth dates, addresses, order numbers " +
        "and amounts are not mistaken for codes. Gboard needs notification access.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(learnWordsExtensionPatch)
    dependsOn(lwHubResourcePatch)

    finalize {
        document("AndroidManifest.xml").use { addOtpManifest(it) }
    }
}

private fun addOtpManifest(document: Document) {
    val root = document.documentElement
    val application = root.otpChildren("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    if (root.otpChildren("uses-permission").none { it.otpAttr("name") == OTP_QUERY_ALL_PACKAGES }) {
        val permission = document.createElement("uses-permission")
        permission.setAttributeNS(OTP_ANDROID_NS, "android:name", OTP_QUERY_ALL_PACKAGES)
        root.appendChild(permission)
    }

    val activity = application.otpChildren("activity")
        .firstOrNull { it.otpAttr("name") == OTP_ACTIVITY }
        ?: document.createElement("activity").also(application::appendChild)
    activity.setAttributeNS(OTP_ANDROID_NS, "android:name", OTP_ACTIVITY)
    // Only the LW patch screen opens it, through an explicit intent.
    activity.setAttributeNS(OTP_ANDROID_NS, "android:exported", "false")
    activity.setAttributeNS(
        OTP_ANDROID_NS, "android:theme", "@android:style/Theme.DeviceDefault.DayNight"
    )

    val service = application.otpChildren("service")
        .firstOrNull { it.otpAttr("name") == OTP_LISTENER }
        ?: document.createElement("service").also(application::appendChild)
    service.setAttributeNS(OTP_ANDROID_NS, "android:name", OTP_LISTENER)
    service.setAttributeNS(OTP_ANDROID_NS, "android:label", "OTP auto copy")
    // Exported, but only the system can bind to it (it holds the bind permission).
    service.setAttributeNS(OTP_ANDROID_NS, "android:exported", "true")
    service.setAttributeNS(OTP_ANDROID_NS, "android:permission", OTP_BIND_PERMISSION)
    while (service.firstChild != null) {
        service.removeChild(service.firstChild)
    }
    val filter = document.createElement("intent-filter")
    val action = document.createElement("action")
    action.setAttributeNS(OTP_ANDROID_NS, "android:name", OTP_LISTENER_ACTION)
    filter.appendChild(action)
    service.appendChild(filter)
}

private fun Element.otpAttr(localName: String): String? {
    val namespaced = getAttributeNS(OTP_ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.otpChildren(tagName: String? = null): List<Element> {
    val result = ArrayList<Element>()
    for (i in 0 until childNodes.length) {
        val node = childNodes.item(i)
        if (node is Element && (tagName == null || node.tagName == tagName)) {
            result.add(node)
        }
    }
    return result
}

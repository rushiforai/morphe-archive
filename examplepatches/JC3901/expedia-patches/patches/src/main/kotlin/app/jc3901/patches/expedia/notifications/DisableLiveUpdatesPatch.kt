package app.jc3901.patches.expedia.notifications

import app.jc3901.patches.expedia.gms.gmsCoreSupportPatch
import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val KEY = "disable_live_updates"
private const val NOTIFIER = "Lcom/expedia/bookings/notification/liveupdate/CheckInLiveUpdateNotifier;"

/** Android 16's permission for "Live Updates" (promoted ongoing notifications). */
private const val PROMOTED_NOTIFICATIONS = "android.permission.POST_PROMOTED_NOTIFICATIONS"

private val disableLiveUpdatesResourcePatch = resourcePatch {
    dependsOn(gmsCoreSupportPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val permissions = document.getElementsByTagName("uses-permission")
            for (i in permissions.length - 1 downTo 0) {
                val permission = permissions.item(i) as Element
                if (permission.getAttribute("android:name") == PROMOTED_NOTIFICATIONS) {
                    permission.parentNode.removeChild(permission)
                }
            }
        }
    }
}

@Suppress("unused")
val disableLiveUpdatesPatch = bytecodePatch(
    name = "Disable Live Updates",
    description = "Stops the Live Updates notification (Android 16) that Expedia 2026.50 and later pin to your lock " +
            "screen and status bar before a hotel check-in, with a countdown, access code and directions. Your " +
            "booking details stay in Trips. Can be switched off in Patch settings; without the Live Updates " +
            "permission, which this patch removes, the notification then shows as an ordinary one.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch, disableLiveUpdatesResourcePatch)

    execute {
        addSetting(KEY)

        // Older versions (before 2026.50) have no Live Updates.
        val notifier = mutableClassDefByOrNull(NOTIFIER) ?: return@execute
        // Posting a new check-in update, showing it, and the worker's periodic refresh.
        notifier.methods
            .filter { it.name == "post" || it.name == "refresh" || it.name.startsWith("show") }
            .filter { it.returnType == "V" }
            .forEach { it.returnEarlyIfOn(KEY) }
    }
}

package app.frostedglass.patches.universal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly

private const val STARTUP_MANAGER_CLASS = "Lapp/frostedglass/extension/startup/StartupGuardManager;"
private const val STARTUP_PROVIDER_CLASS = "app.frostedglass.extension.startup.StartupGuardInitProvider"

private val BOOT_PERMISSIONS = setOf(
    "android.permission.RECEIVE_BOOT_COMPLETED",
    "android.permission.QUICKBOOT_POWERON",
    "com.htc.intent.action.QUICKBOOT_POWERON",
)

private val BOOT_ACTIONS = setOf(
    "android.intent.action.BOOT_COMPLETED",
    "android.intent.action.LOCKED_BOOT_COMPLETED",
    "android.intent.action.QUICKBOOT_POWERON",
    "com.htc.intent.action.QUICKBOOT_POWERON",
    "android.intent.action.MY_PACKAGE_REPLACED",
)

private val TRACKER_RECEIVER_KEYWORDS = listOf(
    "AppMeasurementReceiver",
    "CampaignTrackingReceiver",
    "InstallReferrerReceiver",
    "AnalyticsReceiver",
    "ReferrerReceiver",
    "AppsFlyer",
    "AdjustReferrer",
    "BranchReferral",
)

private val TRACKER_SERVICE_KEYWORDS = listOf(
    "AppMeasurementService",
    "AppMeasurementJobService",
    "AnalyticsService",
    "AnalyticsJobService",
    "CampaignTrackingService",
)

@Suppress("unused")
val universalDisableAutoStartPatch = patch(
    name = "Universal disable boot auto-start & trackers",
    description = "Strips boot auto-start permissions and disables boot & background analytics receivers/services in AndroidManifest.xml, with a Startup summary tab in-app.",
    default = false
) {
    extendWith("extensions/frosted-glass.mpe")

    execute {
        var removedPerms = 0
        var disabledReceivers = 0
        var disabledServices = 0

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml is missing an <application> element.")

            // 1. Remove boot auto-start permissions
            manifest.elements("uses-permission").toList().forEach { perm ->
                val name = perm.attribute("android:name").orEmpty()
                if (name in BOOT_PERMISSIONS) {
                    perm.remove()
                    removedPerms++
                }
            }

            // 2. Disable boot & analytics receivers
            manifest.elements("receiver").toList().forEach { receiver ->
                val name = receiver.attribute("android:name").orEmpty()
                val isTrackerReceiver = TRACKER_RECEIVER_KEYWORDS.any { name.contains(it, ignoreCase = true) }
                val hasBootAction = receiver.elements("action").any { action ->
                    action.attribute("android:name") in BOOT_ACTIONS
                }
                if (isTrackerReceiver || hasBootAction) {
                    receiver.setAttribute("android:enabled", "false")
                    disabledReceivers++
                }
            }

            // 3. Disable background analytics services
            manifest.elements("service").toList().forEach { service ->
                val name = service.attribute("android:name").orEmpty()
                if (TRACKER_SERVICE_KEYWORDS.any { name.contains(it, ignoreCase = true) }) {
                    service.setAttribute("android:enabled", "false")
                    disabledServices++
                }
            }

            // 4. Register StartupGuardInitProvider
            val alreadyRegistered = manifest.elements("provider").any {
                it.attribute("android:name") == STARTUP_PROVIDER_CLASS
            }
            if (!alreadyRegistered) {
                application.appendChild("provider") {
                    setAttribute("android:name", STARTUP_PROVIDER_CLASS)
                    setAttribute("android:authorities", "${packageMetadata.packageName}.startupguard.init")
                    setAttribute("android:exported", "false")
                    setAttribute("android:initOrder", "996")
                }
            }
        }

        // Bake stats into StartupGuardManager
        val managerClass = mutableClassDefBy(STARTUP_MANAGER_CLASS)
        managerClass.methods.forEach { method ->
            when (method.name) {
                "getBootPermissionsRemoved" -> method.returnEarly(removedPerms)
                "getReceiversDisabled" -> method.returnEarly(disabledReceivers)
                "getServicesDisabled" -> method.returnEarly(disabledServices)
            }
        }
    }
}

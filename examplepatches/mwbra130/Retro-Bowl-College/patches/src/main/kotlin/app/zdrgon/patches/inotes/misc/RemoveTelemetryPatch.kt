package app.zdrgon.patches.inotes.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.inotes.shared.Constants.COMPATIBILITY_INOTES
import org.w3c.dom.Element

@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Stops usage, advertising ID and install tracking and background measurement uploads. Notes, Drive sync, Web Companion and push notifications still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INOTES)

    execute {
        document("AndroidManifest.xml").use { document ->
            val androidNamespace = "http://schemas.android.com/apk/res/android"

            fun Element.androidName(): String? =
                getAttributeNS(androidNamespace, "name").ifEmpty { getAttribute("android:name") }
                    .ifEmpty { null }

            val applications = document.getElementsByTagName("application")
            if (applications.length != 1) {
                throw PatchException(
                    "Remove telemetry: expected exactly one <application> in the iNotes manifest, found ${applications.length}.",
                )
            }
            val application = applications.item(0) as Element

            val collectionFlags = listOf(
                "firebase_analytics_collection_enabled",
                "google_analytics_adid_collection_enabled",
                "app_data_collection_default_enabled",
            )
            val metaData = document.getElementsByTagName("meta-data")
            for (flag in collectionFlags) {
                var existing: Element? = null
                for (i in 0 until metaData.length) {
                    val element = metaData.item(i) as Element
                    if (element.androidName() == flag) {
                        if (existing != null) {
                            throw PatchException(
                                "Remove telemetry: duplicate $flag meta-data in the iNotes manifest.",
                            )
                        }
                        existing = element
                    }
                }
                val element = existing ?: document.createElement("meta-data").also {
                    application.appendChild(it)
                }
                element.setAttributeNS(androidNamespace, "android:name", flag)
                element.setAttributeNS(androidNamespace, "android:value", "false")
            }

            val componentsToDisable = setOf(
                "com.google.android.gms.measurement.AppMeasurementReceiver",
                "com.google.android.gms.measurement.AppMeasurementService",
                "com.google.android.gms.measurement.AppMeasurementJobService",
                "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            )
            val disabled = mutableSetOf<String>()
            for (tag in listOf("activity", "activity-alias", "service", "receiver", "provider")) {
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val element = nodes.item(i) as Element
                    val name = element.androidName() ?: continue
                    if (name in componentsToDisable) {
                        if (!disabled.add(name)) {
                            throw PatchException(
                                "Remove telemetry: duplicate component $name in the iNotes manifest.",
                            )
                        }
                        element.setAttributeNS(androidNamespace, "android:enabled", "false")
                    }
                }
            }
            if (disabled != componentsToDisable) {
                throw PatchException(
                    "Remove telemetry: expected to disable $componentsToDisable but found $disabled.",
                )
            }

            val permissionsToRemove = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
                "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            )
            val removedPermissions = mutableSetOf<String>()
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val nodes = document.getElementsByTagName(tag)
                val toRemove = mutableListOf<Element>()
                for (i in 0 until nodes.length) {
                    val element = nodes.item(i) as Element
                    val name = element.androidName() ?: continue
                    if (name in permissionsToRemove) {
                        if (!removedPermissions.add(name)) {
                            throw PatchException(
                                "Remove telemetry: duplicate permission $name in the iNotes manifest.",
                            )
                        }
                        toRemove += element
                    }
                }
                toRemove.forEach { it.parentNode.removeChild(it) }
            }
            if (removedPermissions != permissionsToRemove) {
                throw PatchException(
                    "Remove telemetry: expected to remove $permissionsToRemove but found $removedPermissions.",
                )
            }

            val properties = document.getElementsByTagName("property")
            val propertyMatches = mutableListOf<Element>()
            for (i in 0 until properties.length) {
                val element = properties.item(i) as Element
                if (element.androidName() == "android.adservices.AD_SERVICES_CONFIG") {
                    propertyMatches += element
                }
            }
            if (propertyMatches.size != 1) {
                throw PatchException(
                    "Remove telemetry: expected exactly one AD_SERVICES_CONFIG property, found ${propertyMatches.size}.",
                )
            }
            propertyMatches.single().parentNode.removeChild(propertyMatches.single())
        }
    }
}

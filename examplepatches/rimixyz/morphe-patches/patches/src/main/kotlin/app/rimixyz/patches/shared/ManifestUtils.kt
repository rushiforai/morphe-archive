package app.rimixyz.patches.shared

import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.ResourceXml

internal const val ANDROID_ATTR_NAME = "android:name"
internal const val ANDROID_ATTR_VALUE = "android:value"

internal const val FIREBASE_ANALYTICS_DEACTIVATED_KEY = "firebase_analytics_collection_deactivated"
internal const val FIREBASE_ANALYTICS_ENABLED_KEY = "firebase_analytics_collection_enabled"
internal const val FIREBASE_CRASHLYTICS_ENABLED_KEY = "firebase_crashlytics_collection_enabled"
internal const val FACEBOOK_AUTO_LOG_KEY = "com.facebook.sdk.AutoLogAppEventsEnabled"
internal const val FACEBOOK_ADVERTISER_ID_KEY = "com.facebook.sdk.AdvertiserIDCollectionEnabled"

internal const val PERM_GMS_AD_ID = "com.google.android.gms.permission.AD_ID"
internal const val PERM_ADSERVICES_AD_ID = "android.permission.ACCESS_ADSERVICES_AD_ID"
internal const val PERM_ADSERVICES_ATTRIBUTION = "android.permission.ACCESS_ADSERVICES_ATTRIBUTION"
internal const val PERM_ADSERVICES_CUSTOM_AUDIENCE = "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE"
internal const val PERM_ADSERVICES_TOPICS = "android.permission.ACCESS_ADSERVICES_TOPICS"
internal const val PERM_INSTALL_REFERRER =
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"

/**
 * Applies privacy hardening edits to `AndroidManifest.xml` in a single XML pass:
 * - upserts `<meta-data>` entries under `<application>` (e.g. Firebase Analytics/Crashlytics, Facebook SDK);
 * - strips matching `<uses-permission>` entries (e.g. Advertising ID / AdServices / Install Referrer);
 * - optionally removes matching `<provider>` and `<service>` components under `<application>`.
 */
internal fun hardenManifestPrivacy(
    patchLabel: String,
    metaData: Map<String, String> = emptyMap(),
    removePermissions: Set<String> = emptySet(),
    removeComponents: Set<String> = emptySet(),
    requireAllPermissionsPresent: Boolean = false,
    requireAnyPermissionPresent: Boolean = false,
    allowMultipleMetaData: Boolean = false,
) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        hardenManifestPrivacy(
            manifest = manifest,
            patchLabel = patchLabel,
            metaData = metaData,
            removePermissions = removePermissions,
            removeComponents = removeComponents,
            requireAllPermissionsPresent = requireAllPermissionsPresent,
            requireAnyPermissionPresent = requireAnyPermissionPresent,
            allowMultipleMetaData = allowMultipleMetaData,
        )
    }
}

internal fun hardenManifestPrivacy(
    manifest: ResourceXml,
    patchLabel: String,
    metaData: Map<String, String> = emptyMap(),
    removePermissions: Set<String> = emptySet(),
    removeComponents: Set<String> = emptySet(),
    requireAllPermissionsPresent: Boolean = false,
    requireAnyPermissionPresent: Boolean = false,
    allowMultipleMetaData: Boolean = false,
) {
    val applications = manifest.elements("application").toList()
    check(applications.size == 1) {
        "$patchLabel: esperado 1 elemento application, encontrado ${applications.size}"
    }
    val application = applications.single()

    for ((key, value) in metaData) {
        val existing = application.children("meta-data")
            .filter { it.attribute(ANDROID_ATTR_NAME) == key }
        if (!allowMultipleMetaData) {
            check(existing.size <= 1) {
                "$patchLabel: ${existing.size} metadados '$key' conflitantes"
            }
        }
        if (existing.isEmpty()) {
            application.appendChild("meta-data") {
                setAttribute(ANDROID_ATTR_NAME, key)
                setAttribute(ANDROID_ATTR_VALUE, value)
            }
        } else {
            existing.forEach { it.setAttribute(ANDROID_ATTR_VALUE, value) }
        }
    }

    if (removePermissions.isNotEmpty()) {
        val matched = manifest.root.children("uses-permission")
            .filter { it.attribute(ANDROID_ATTR_NAME) in removePermissions }
        if (requireAllPermissionsPresent) {
            check(matched.size == removePermissions.size) {
                "$patchLabel: esperadas ${removePermissions.size} permissões AD_ID, encontradas ${matched.size}"
            }
        } else if (requireAnyPermissionPresent) {
            check(matched.isNotEmpty()) {
                "$patchLabel: nenhuma permissão publicitária encontrada no manifesto"
            }
        }
        matched.forEach { it.remove() }

        val remaining = manifest.root.children("uses-permission")
            .filter { it.attribute(ANDROID_ATTR_NAME) in removePermissions }
        check(remaining.isEmpty()) {
            "$patchLabel: ainda restam ${remaining.size} permissões publicitárias"
        }
    }

    if (removeComponents.isNotEmpty()) {
        (application.children("provider") + application.children("service"))
            .filter { it.attribute(ANDROID_ATTR_NAME) in removeComponents }
            .forEach { it.remove() }
    }
}

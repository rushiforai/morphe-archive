package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanApkFilesPatch = patch(
    name = "Clean APK Files",
    description = "Removes selected auxiliary files from the APK root. May affect some features.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC, AppCompatibilities.WEIBO_INTL, AppCompatibilities.NEAT_READER, AppCompatibilities.BATTERY_GURU, AppCompatibilities.VOMIC, AppCompatibilities.PIXEL_STUDIO, AppCompatibilities.GEOMETRY_DASH_SUBZERO)
    category("Cleanup")

    finalize {
        val entries = listApkEntries().toSet()
        val retainedFiles = if (packageMetadata.packageName == "com.robtopx.geometrydashsubzero") {
            setOf("hsdp.properties", "stamp-cert-sha256")
        } else {
            emptySet()
        }
        listOf(
            "account.proto",
            "ads-mobile-sdk.properties",
            "agconnect-core.properties",
            "age-signals.properties",
            "androidsupportmultidexversion.txt",
            "billing-ktx.properties",
            "billing.properties",
            "client_analytics.proto",
            "core-common.properties",
            "cronet-api.properties",
            "cronet-common.properties",
            "cronet-fallback.properties",
            "cronet-shared.properties",
            "cronet.properties",
            "DebugProbesKt.bin",
            "firebase-analytics.properties",
            "firebase-encoders-json.properties",
            "firebase-encoders-proto.properties",
            "firebase-encoders.properties",
            "firebase-iid-interop.properties",
            "firebase-iid.properties",
            "firebase-measurement-connector.properties",
            "googleid.properties",
            "hsdp.properties",
            "httpengine-native-provider.properties",
            "kotlin-tooling-metadata.json",
            "messaging_event_extension.proto",
            "messaging_event.proto",
            "play-services-ads-api.properties",
            "play-services-ads-base.properties",
            "play-services-ads-identifier.properties",
            "play-services-ads-lite.properties",
            "play-services-ads.properties",
            "play-services-appset.properties",
            "play-services-auth-api-phone.properties",
            "play-services-auth-base.properties",
            "play-services-auth.properties",
            "play-services-base.properties",
            "play-services-basement.properties",
            "play-services-cloud-messaging.properties",
            "play-services-cronet.properties",
            "play-services-drive.properties",
            "play-services-fido.properties",
            "play-services-games.properties",
            "play-services-location.properties",
            "play-services-measurement-api.properties",
            "play-services-measurement-base.properties",
            "play-services-measurement-impl.properties",
            "play-services-measurement-sdk-api.properties",
            "play-services-measurement-sdk.properties",
            "play-services-measurement.properties",
            "play-services-nearby.properties",
            "play-services-places-placereport.properties",
            "play-services-stats.properties",
            "play-services-tasks.properties",
            "play-services-wearable.properties",
            "review-ktx.properties",
            "review.properties",
            "stamp-cert-sha256",
            "user-messaging-platform.properties",
        ).filter { it in entries && it !in retainedFiles }.forEach { deleteResource(it) }
    }
}

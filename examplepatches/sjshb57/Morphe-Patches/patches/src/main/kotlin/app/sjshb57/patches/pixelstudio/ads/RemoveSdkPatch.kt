package app.sjshb57.patches.pixelstudio.ads

import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.sjshb57.patches.pixelstudio.disablesdk.disableAppCenterPatch
import app.sjshb57.patches.pixelstudio.disablesdk.disableIronSourcePatch
import app.sjshb57.patches.pixelstudio.disablesdk.disableMetricaPatch
import app.sjshb57.patches.pixelstudio.disablesdk.disableUnityAdsPatch
import app.sjshb57.patches.shared.cleanup.cleanPixelStudioManifestPatch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import util.SmaliExtension

private val sdkPrefixes = setOf(
    "Lcom/google/ads/",
    "Lcom/google/android/ads/",
    "Lcom/google/android/datatransport/",
    "Lcom/google/android/gms/ads/",
    "Lcom/google/android/gms/ads_base/",
    "Lcom/google/android/gms/ads_identifier/",
    "Lcom/google/android/gms/dynamite/descriptors/com/google/android/gms/ads/",
    "Lcom/google/android/gms/dynamite/descriptors/com/google/android/gms/cronet/",
    "Lcom/google/android/gms/dynamite/descriptors/com/google/android/gms/measurement/",
    "Lcom/google/android/gms/internal/ads/",
    "Lcom/google/android/gms/internal/ads_identifier/",
    "Lcom/google/android/gms/internal/measurement/",
    "Lcom/google/android/gms/measurement/",
    "Lcom/google/android/gms/measurement_base/",
    "Lcom/google/firebase/",
    "Lcom/google/unity/ads/",
    "Lcom/iab/omid/",
    "Lcom/ironsource/",
    "Lcom/microsoft/appcenter/",
    "Lcom/monetization/ads/",
    "Lcom/unity3d/ads/",
    "Lcom/unity3d/scar/",
    "Lcom/unity3d/services/",
    "Lcom/yandex/",
    "Lgatewayprotocol/v1/",
    "Lio/appmetrica/analytics/",
)
private val sdkClasses = setOf(
    "Landroidx/recyclerview/widget/DivLinearLayoutManager;",
    "Landroidx/recyclerview/widget/DivLinearLayoutManager\$DivRecyclerViewLayoutParams;",
)
private val sdkFiles = setOf(
    "assets/ad-viewer/omid-session-client-v1.js",
    "assets/ad-viewer/omsdk-v1.js",
    "lib/arm64-v8a/libFirebaseCppAnalytics.so",
    "lib/arm64-v8a/libFirebaseCppApp-13_5_0.so",
    "lib/arm64-v8a/libFirebaseCppMessaging.so",
)

@Suppress("unused")
val removeSdkPatch = patch(
    name = "Remove Unused SDKs",
    description = "Removes advertising, Firebase and selected analytics SDKs after repairing shared DEX dependencies. May affect related integrations.",
    default = true,
) {
    compatibleWith(AppCompatibilities.PIXEL_STUDIO)
    category("Ads")
    dependsOn(cleanPixelStudioManifestPatch, disableIronSourcePatch, disableAppCenterPatch, disableMetricaPatch, disableUnityAdsPatch)
    extendWith {
        SmaliExtension.compile("extensions/pixelstudio/UnsafeAtomicHelper.smali")
    }

    execute {
        val types = mutableSetOf<String>()
        classDefForEach { classDef ->
            val type = classDef.type
            if (type in sdkClasses || sdkPrefixes.any { type.startsWith(it) }) {
                types += type
            }
        }
        check(types.isNotEmpty()) { "No Pixel Studio SDK classes found" }
        rewriteForwarders(types)
        removeTransportLogging()
        check(removeClasses(types) == types.size)
    }

    finalize {
        val entries = listApkEntries().toSet()
        sdkFiles.filter { it in entries }.forEach { deleteResource(it) }
    }
}

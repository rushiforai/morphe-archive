package app.hagiahaya.patches.pepper.tracking

import app.hagiahaya.patches.pepper.api.RealCallConstructorFingerprint
import app.hagiahaya.patches.pepper.api.RealCallExecuteFingerprint
import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/BlockTrackingPatch;"

/**
 * Workers that send the analytics events and the tracking pixels of deals and banners.
 * Their names are kept, as WorkManager creates them by name.
 */
private val TRACKING_WORKERS = listOf(
    "Lcom/pepper/analytics/backgroundjob/AnalyticsEventTransmissionWorker;",
    "Lcom/pepper/analytics/backgroundjob/ExternalTrackingPixelTransmissionWorker;",
)

/**
 * Content providers that start SDKs of ads and attribution when the app starts.
 */
private val SDK_PROVIDERS = listOf(
    "Lcom/facebook/ads/AudienceNetworkContentProvider;",
    "Lcom/vungle/ads/VungleProvider;",
    "Lcom/adjust/sdk/SystemLifecycleContentProvider;",
    "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
)

private val blockTrackingResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            mapOf(
                // Unlike firebase_analytics_collection_enabled, which the app turns on after consent,
                // this cannot be undone while the app runs.
                "firebase_analytics_collection_deactivated" to "true",
                "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
                "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
            ).forEach { (name, value) ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            }
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = patch(
    name = "Block tracking",
    description = "Blocks the analytics of Pepper, such as reports of the deals visited and shared and " +
        "tracking pixels, Firebase Analytics, Facebook app events, Adjust, Iterable and the start of the SDKs " +
        "of ads. Adds a setting to send a random device ID instead of one derived from the Android ID.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch, blockTrackingResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "onCallStarted", "getDeviceId")

        addPatchedFeature("blockTracking")

        // Cancel the calls of OkHttp to the analytics of Pepper when they start, so they fail without
        // connecting. Both execute() and enqueue() first check "Already Executed".
        RealCallExecuteFingerprint.classDef.let { realCallClass ->
            val constructorMatch = RealCallConstructorFingerprint.match(realCallClass)
            val requestType = constructorMatch.method.parameterTypes[1].toString()
            val requestField = constructorMatch.instructionMatches[1].fieldReference

            RealCallStartFingerprint.matchAll(realCallClass, 2..2).forEach { match ->
                val register = match.method.findFreeRegister(0)
                match.method.addInstructions(
                    0,
                    """
                        iget-object v$register, p0, ${realCallClass.type}->${requestField.name}:$requestType
                        invoke-static { p0, v$register }, $EXTENSION_CLASS->onCallStarted(Ljava/lang/Object;Ljava/lang/Object;)V
                    """
                )
            }
        }

        // Report the workers of analytics as done without sending anything.
        val successType = WorkerResultSuccessToStringFingerprint.classDef.type
        TRACKING_WORKERS.forEach { worker ->
            WorkerDoWorkFingerprint.clearMatch()
            val method = WorkerDoWorkFingerprint.match(classDefBy(worker)).method
            val register = method.findFreeRegister(0)
            method.addInstructions(
                0,
                """
                    new-instance v$register, $successType
                    invoke-direct { v$register }, $successType-><init>()V
                    return-object v$register
                """
            )
        }

        // Do not start Adjust and the SDKs of ads.
        AdjustInitSdkFingerprint.method.returnEarly()
        MobileAdsInitializeFingerprint.matchAll(classDefBy("Lcom/google/android/gms/ads/MobileAds;")).forEach {
            it.method.returnEarly()
        }
        SDK_PROVIDERS.forEach { provider ->
            ContentProviderOnCreateFingerprint.clearMatch()
            ContentProviderOnCreateFingerprint.match(classDefBy(provider)).method.returnEarly(false)
        }

        // Send nothing to Iterable.
        IterableApiUrlFingerprint.let {
            val index = it.instructionMatches.first().index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA
            it.method.replaceInstruction(index, "const-string v$register, \"https://127.0.0.1:1/api/\"")
        }

        // Optionally send a random device ID.
        DeviceIdFingerprint.method.let {
            val register = it.findFreeRegister(0)
            it.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->getDeviceId()Ljava/lang/String;
                    move-result-object v$register
                    if-eqz v$register, :original
                    return-object v$register
                    :original
                    nop
                """
            )
        }
    }
}

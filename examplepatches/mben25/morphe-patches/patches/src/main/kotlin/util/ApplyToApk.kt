/*
 * Local verification helper. Not part of the published patch bundle behaviour:
 * it only applies the patches in this project to an APK on disk and prints the result,
 * so fingerprint regressions are caught without going through Manager or the CLI.
 *
 * Usage: ./gradlew :patches:applyToApk --args "<apk> [outputDexDir] [--patches=mtcapsule|deviceinfo|stayfree|salaat|windy|speedtest|gcontacts|sigstick|strava|win|packagename|customicon]"
 */

package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.deviceinfo.patches.ads.removeAllAdsPatch
import app.gcontacts.patches.microg.microgSupportPatch as gcontactsMicrogSupportPatch
import app.gcontacts.patches.theme.amoledDarkThemePatch as gcontactsAmoledDarkThemePatch
import app.deviceinfo.patches.ads.removeFacebookAudienceNetworkInitPatch
import app.deviceinfo.patches.settings.hidePrivacyPolicyLinkPatch
import app.deviceinfo.patches.settings.hideRemoveAdsButtonPatch
import app.deviceinfo.patches.settings.hideSupportUsSectionPatch
import app.deviceinfo.patches.settings.removeDonateScreenPatch
import app.deviceinfo.patches.theme.amoledDarkThemePatch as deviceinfoAmoledDarkThemePatch
import app.deviceinfo.patches.telemetry.disableAllTelemetryPatch as deviceinfoDisableAllTelemetryPatch
import app.deviceinfo.patches.telemetry.removeAdServicesAttributionPatch
import app.deviceinfo.patches.telemetry.removeAdvertisingIdPatch as deviceinfoRemoveAdvertisingIdPatch
import app.deviceinfo.patches.telemetry.removeFirebaseComponentDiscoveryPatch
import app.universal.patches.licensecheck.disableLicenseCheckPatch
import app.mtcapsule.patches.mtisland.removeReviewPopupPatch
import app.mtcapsule.patches.mtisland.unlockProPatch
import app.salaat.patches.integrity.neutralizeSignatureCheckPatch
import app.salaat.patches.location.fixMicrogLocationPatch
import app.salaat.patches.rating.disableAppRatingPatch
import app.salaat.patches.remoteconfig.ignoreRemoteConfigOverridesPatch
import app.salaat.patches.telemetry.disableAllTelemetryPatch as salaatDisableAllTelemetryPatch
import app.salaat.patches.telemetry.deactivateFirebaseTelemetryPatch
import app.salaat.patches.telemetry.disablePartnerSdksPatch
import app.speedtest.patches.ads.unlockAdFreePatch
import app.speedtest.patches.telemetry.disableAllTelemetryPatch as speedtestDisableAllTelemetryPatch
import app.speedtest.patches.telemetry.noAnalyticsPatch
import app.stayfree.patches.backup.localDataBackupPatch
import app.universal.patches.branding.customIconPatch
import app.stayfree.patches.drawer.removeFollowUsPatch
import app.stayfree.patches.dashboard.removePairDevicesBannerPatch
import app.stayfree.patches.ui.removeDemographicPromptPatch
import app.stayfree.patches.ui.removeRatingPromptsPatch
import app.stayfree.patches.drawer.removeMyFriendsPatch
import app.stayfree.patches.inbox.removeInboxControlPatch
import app.stayfree.patches.login.hidePairedDevicesGoogleSignInPatch
import app.stayfree.patches.login.removeDrawerSignInPatch
import app.stayfree.patches.login.removeGoogleLoginRequestPatch
import app.stayfree.patches.premium.unlockAllFeaturesPatch
import app.stayfree.patches.settings.removeAppInfoContentsPatch
import app.stayfree.patches.settings.removeDataCollectionOptOutPatch
import app.stayfree.patches.settings.removeGetHelpPatch
import app.stayfree.patches.sync.assumeInternetConnectionPatch
import app.stayfree.patches.sync.inAppQrScannerPatch
import app.stayfree.patches.sync.localDeviceSyncPatch
import app.sigstick.patches.login.removeGoogleLoginPatch
import app.sigstick.patches.premium.unlockPremiumPatch as sigstickUnlockPremiumPatch
import app.sigstick.patches.settings.disableSendLogsPatch
import app.sigstick.patches.settings.removeSettingsLinksPatch
import app.sigstick.patches.telemetry.disableAllTelemetryPatch as sigstickDisableAllTelemetryPatch
import app.sigstick.patches.theme.amoledDarkThemePatch as sigstickAmoledDarkThemePatch
import app.stayfree.patches.sync.miuiBackgroundPopupCheckPatch
import app.stayfree.patches.sync.qrPairingProbePatch
import app.stayfree.patches.sync.refreshPairedDevicesPatch
import app.stayfree.patches.telemetry.disableAllTelemetryPatch as stayfreeDisableAllTelemetryPatch
import app.stayfree.patches.ui.hideTextsPatch
import app.windy.patches.premium.unlockPremiumPatch as windyUnlockPremiumPatch
import app.strava.patches.login.forcePasswordLoginPatch
import app.strava.patches.misc.customAppNamePatch
import app.strava.patches.misc.extractNativeLibsPatch
import app.strava.patches.premium.unlockPremiumPatch as stravaUnlockPremiumPatch
import app.strava.patches.premium.unlockShareDesignsPatch
import app.strava.patches.settings.extraSettingsPatch
import app.strava.patches.settings.superUserConsolePatch
import app.strava.patches.telemetry.disableAllTelemetryPatch as stravaDisableAllTelemetryPatch
import app.strava.patches.theme.amoledDarkThemePatch as stravaAmoledDarkThemePatch
import app.strava.patches.theme.customAccentColorPatch
import app.strava.patches.theme.customRouteColorPatch
import app.strava.patches.upsell.removeUpsellsPatch
import kotlinx.coroutines.flow.collect
import app.universal.patches.packagename.changePackageNamePatch
import app.win.patches.login.removeSocialLoginPatch
import app.win.patches.misc.hidePromotionsPatch
import app.win.patches.misc.hideRateAppPopupPatch
import app.win.patches.misc.skipUpdateAndMaintenancePatch
import app.win.patches.settings.mbenPatchesSettingsPatch
import app.win.patches.telemetry.disableAllTelemetryPatch as winDisableAllTelemetryPatch
import app.win.patches.telemetry.disableGoogleTelemetryPatch as winDisableGoogleTelemetryPatch
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val positional = args.filterNot { it.startsWith("--") }
    val patchSet = args.firstOrNull { it.startsWith("--patches=") }?.substringAfter('=') ?: "mtcapsule"

    val apk = File(positional.firstOrNull() ?: "../mtcapsule15.7.apk")
    require(apk.exists()) { "APK not found: ${apk.absolutePath}" }

    val temporaryFiles = File(positional.getOrNull(1) ?: "build/apply-to-apk")
    temporaryFiles.deleteRecursively()

    var failed = false

    Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = temporaryFiles)).use { patcher ->
        patcher += when (patchSet) {
            "deviceinfo" -> setOf(
                removeAllAdsPatch,
                removeFacebookAudienceNetworkInitPatch,
                hideSupportUsSectionPatch,
                hidePrivacyPolicyLinkPatch,
                hideRemoveAdsButtonPatch,
                removeDonateScreenPatch,
                deviceinfoAmoledDarkThemePatch,
                deviceinfoDisableAllTelemetryPatch,
                deviceinfoRemoveAdvertisingIdPatch,
                removeAdServicesAttributionPatch,
                removeFirebaseComponentDiscoveryPatch,
            )

            "stayfree" -> setOf(
                stayfreeDisableAllTelemetryPatch,
                removeGoogleLoginRequestPatch,
                hidePairedDevicesGoogleSignInPatch,
                removeDrawerSignInPatch,
                removeInboxControlPatch,
                unlockAllFeaturesPatch,
                localDeviceSyncPatch,
                assumeInternetConnectionPatch,
                refreshPairedDevicesPatch,
                inAppQrScannerPatch,
                miuiBackgroundPopupCheckPatch,
                hideTextsPatch,
                localDataBackupPatch,
                removeGetHelpPatch,
                removeAppInfoContentsPatch,
                removeDataCollectionOptOutPatch,
                removeFollowUsPatch,
                removeMyFriendsPatch,
                removePairDevicesBannerPatch,
                removeDemographicPromptPatch,
                removeRatingPromptsPatch,
                // Ships disabled; included here so its fingerprint is still verified.
                qrPairingProbePatch,
            ) + listOfNotNull(
                // Needs an icon folder, e.g. CUSTOM_ICON=../garnet/oneuicons/morphe_icons/StayFreeDark
                System.getenv("CUSTOM_ICON")?.let { customIconPatch.apply { options["customIcon"] = File(it).absolutePath } },
            )

            "salaat" -> setOf(
                neutralizeSignatureCheckPatch,
                salaatDisableAllTelemetryPatch,
                disablePartnerSdksPatch,
                deactivateFirebaseTelemetryPatch,
                disableAppRatingPatch,
                ignoreRemoteConfigOverridesPatch,
                fixMicrogLocationPatch,
            )


            // Universal; Manager prompts for the name. Override with --package-name=<name>.
            "packagename" -> {
                changePackageNamePatch.options["packageName"] = args
                    .firstOrNull { it.startsWith("--package-name=") }
                    ?.substringAfter('=')
                    ?: "com.example.renamed"
                setOf(changePackageNamePatch)
            }

            // Universal; needs CUSTOM_ICON=<icon folder>.
            "customicon" -> setOf(customIconPatch.apply { options["customIcon"] = File(System.getenv("CUSTOM_ICON")).absolutePath })

            "gcontacts" -> setOf(gcontactsMicrogSupportPatch, gcontactsAmoledDarkThemePatch)

            "windy" -> setOf(windyUnlockPremiumPatch)

            "win" -> setOf(
                winDisableAllTelemetryPatch,
                winDisableGoogleTelemetryPatch,
                removeSocialLoginPatch,
                skipUpdateAndMaintenancePatch,
                hidePromotionsPatch,
                hideRateAppPopupPatch,
                mbenPatchesSettingsPatch,
            )

            "sigstick" -> setOf(
                sigstickUnlockPremiumPatch,
                removeGoogleLoginPatch,
                disableSendLogsPatch,
                removeSettingsLinksPatch,
                sigstickAmoledDarkThemePatch,
                sigstickDisableAllTelemetryPatch,
                disableLicenseCheckPatch,
            )

            "speedtest" -> setOf(
                unlockAdFreePatch,
                noAnalyticsPatch,
                speedtestDisableAllTelemetryPatch,
            )


            // Disabled-by-default patches included so their targets are verified too.
            "strava" -> setOf(
                stravaUnlockPremiumPatch,
                unlockShareDesignsPatch,
                forcePasswordLoginPatch,
                stravaDisableAllTelemetryPatch,
                removeUpsellsPatch,
                extraSettingsPatch,
                superUserConsolePatch,
                stravaAmoledDarkThemePatch,
                customAccentColorPatch,
                customRouteColorPatch,
                customAppNamePatch,
                extractNativeLibsPatch,
            )

            else -> setOf(unlockProPatch, removeReviewPopupPatch, disableLicenseCheckPatch)
        }

        runBlocking {
            patcher().collect { result ->
                val exception = result.exception
                if (exception == null) {
                    println("OK   ${result.patch}")
                } else {
                    failed = true
                    println("FAIL ${result.patch}")
                    exception.printStackTrace()
                }
            }
        }

        // The dex is written out even when a patch failed, so a run where one fingerprint no
        // longer resolves can still be inspected for what the patches that did apply produced.
        // Disassembling that dex is the only way to catch a bad injection that the patcher
        // itself accepts, e.g. stale branch offsets that only surface as a VerifyError on device.
        val dexOutput = File(temporaryFiles, "patched-dex").apply { mkdirs() }
        patcher.get().dexFiles.forEach { dex ->
            File(dexOutput, dex.name).outputStream().use { dex.stream.copyTo(it) }
        }
        println("Patched dex files written to $dexOutput")
    }

    if (failed) exitProcess(1)
}

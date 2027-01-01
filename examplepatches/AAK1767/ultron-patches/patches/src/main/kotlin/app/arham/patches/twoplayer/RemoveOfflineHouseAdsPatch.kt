package app.arham.patches.twoplayer

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import java.util.logging.Logger

private const val METADATA = "assets/bin/Data/Managed/Metadata/global-metadata.dat"
private const val ARM64 = "lib/arm64-v8a/libil2cpp.so"
private const val INTERNET = "android.permission.INTERNET"
internal val arm64GameCompatibility = Compatibility(
    packageName = "com.JindoBlu.TwoPlayerGamesChallenge",
    name = "2 Player Games",
    apkFileType = ApkFileType.XAPK,
    targets = listOf(AppTarget(version = null, isExperimental = true,
        description = "ARM64 builds with matching Unity IL2CPP fingerprints only"))
)

internal fun applyNative(mode: NativeHouseAdPatcher.Mode) {
    try {
        val entries = listApkEntries()
        require(METADATA in entries && ARM64 in entries) {
            "Select a complete XAPK or merged APK containing Unity metadata and the arm64-v8a libil2cpp.so; not the base APK alone."
        }
        val otherAbis = entries.filter { it.startsWith("lib/") && it.endsWith("/libil2cpp.so") && it != ARM64 }
        if (otherAbis.isNotEmpty()) {
            Logger.getLogger("TwoPlayerGames").info("Patching ARM64 only; preserving other ABI libraries unchanged: " + otherAbis.joinToString())
        }
        val result = NativeHouseAdPatcher.apply(resourceFile(METADATA), resourceFile(ARM64), mode)
        Logger.getLogger("TwoPlayerGames").info("Resolved ${mode.name} for IL2CPP v${result.metadataVersion}: " +
            "${result.edits.size} ARM64 instructions")
    } catch (error: Exception) {
        throw PatchException("Two Player Games native patch refused: ${error.message}", error)
    }
}

@Suppress("unused")
val removeOfflineHouseAdsPatch = patch(
    name = "Remove offline house ads",
    description = "Skips the game's own cross-promotion on startup and between non-rewarded games/levels."
) {
    compatibleWith(arm64GameCompatibility)
    execute { applyNative(NativeHouseAdPatcher.Mode.HOUSE_ADS) }
}

@Suppress("unused")
val blockOnlineAdsPatch = patch(
    name = "Block online ads",
    description = "Stops normal interstitial and banner ad display. Rewarded ads are separate. For network-level blocking also enable Force offline."
) {
    compatibleWith(arm64GameCompatibility)
    execute { applyNative(NativeHouseAdPatcher.Mode.ONLINE_ADS) }
}

@Suppress("unused")
val forceOfflinePatch = patch(
    name = "Force offline",
    description = "Removes Android's INTERNET permission, preventing the app from opening Internet sockets. Wi-Fi and network-state permissions remain. Online multiplayer, purchases and online services will not work.",
    default = false
) {
    compatibleWith(arm64GameCompatibility)
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permissionTags = listOf("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m")
            val permissions = permissionTags.flatMap { tag ->
                manifest.elements(tag).filter { it.attribute("android:name") == INTERNET }.toList()
            }
            require(permissions.isNotEmpty()) { "INTERNET permission not found in this APK" }
            permissions.forEach { it.remove() }
            Logger.getLogger("TwoPlayerGames").info("Removed ${permissions.size} INTERNET permission declarations")
        }
    }
}

@Suppress("unused")
val pretendOnlinePatch = patch(
    name = "Report network as online",
    description = "Reports reachable Wi-Fi and not-airplane mode to the game's Unity status checks. Does not fake actual server responses. Optional; may make genuinely online features wait or fail.",
    default = false
) {
    compatibleWith(arm64GameCompatibility)
    execute { applyNative(NativeHouseAdPatcher.Mode.REPORT_REACHABLE) }
}

@Suppress("unused")
val skipRewardedAdsPatch = patch(
    name = "Skip rewarded ads and grant local rewards",
    description = "Optionally skip rewarded ads and invoke the game's local success callback so the game awards the normal local reward. No ad server event or billing receipt is fabricated.",
    default = false
) {
    compatibleWith(arm64GameCompatibility)
    execute { applyNative(NativeHouseAdPatcher.Mode.REWARDED_LOCAL) }
}

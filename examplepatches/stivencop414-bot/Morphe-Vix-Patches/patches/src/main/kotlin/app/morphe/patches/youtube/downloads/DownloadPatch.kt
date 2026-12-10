package app.morphe.patches.youtube.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.util.addInstructions
import app.morphe.util.requireLocalRegisters

private const val MAIN_OFFLINE_VIDEO_ACTIONS_CONTROLLER = "Lnyp;"
private const val DOWNLOADS_ENGINE_DESCRIPTOR = "Lapp/patchlab/youtube/downloads/DownloadsEngine;"
private const val PLAYER_CONTROLLER_DESCRIPTOR = "Lapp/patchlab/youtube/player/AdvancedPlayerController;"

/**
 * `MainOfflineVideoActionsController.r(String videoId, blwm offlineability, nqq, aohm interactionLogger, blrh)`
 * is the single entry point every "download this video" click reaches: the watch page
 * Download button (via OfflineVideoWithOfflineabilityCommand) and the playlist download
 * actions funnel into it with the video id as the first parameter.
 *
 * Verified with REA/JADX on YouTube 21.49.124 (classes4.dex): the method logs
 * "offlineability is not null; show upsell or other dialog" before showing the native
 * upsell/quality dialog, which is exactly what the PatchLab sheet replaces.
 */
internal object DownloadEntryFingerprint : Fingerprint(
    definingClass = MAIN_OFFLINE_VIDEO_ACTIONS_CONTROLLER,
    name = "r",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lblwm;", "Lnqq;", "Laohm;", "Lblrh;"),
)

@Suppress("unused")
val downloadPatch = patch(
    name = "Download videos & music",
    description = "Adds in-app downloads: the Download button opens a PatchLab quality sheet with every " +
        "stream YouTube offers for the video — video + audio (MP4), video only (VP9/AV1) and audio only " +
        "(M4A/Opus) — each with size and codec. Files are saved to Downloads/PatchLab with a live progress " +
        "notification. Includes a Wi-Fi-only gate and a default-quality preference in PatchLab settings.",
    default = true,
) {
    category("Downloads")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("downloads")

        // Redirect the native download click into the PatchLab quality sheet. When the
        // engine declines (patch disabled at runtime, no activity), the native flow runs.
        DownloadEntryFingerprint.method.apply {
            requireLocalRegisters(2)
            addInstructions(
                0,
                """
                    invoke-static {}, $PLAYER_CONTROLLER_DESCRIPTOR->getActiveActivity()Landroid/app/Activity;
                    move-result-object v0
                    # p0 = this (Lnyp;), p1 = videoId String
                    invoke-static { v0, p1 }, $DOWNLOADS_ENGINE_DESCRIPTOR->show(Landroid/app/Activity;Ljava/lang/String;)Z
                    move-result v1
                    if-eqz v1, :patchlab_native_download
                    return-void
                    :patchlab_native_download
                    nop
                """.trimIndent(),
            )
        }
    }
}

package app.aura.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch

private const val SPOTIFY_MAIN = "Lcom/spotify/music/SpotifyMainActivity;"

val auraLaunchPatch = bytecodePatch(
    name = "AURA launch motion",
    description = "Reveals Spotify with a warm reflection and a short mini-player entrance.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Spotify",
            packageName = "com.spotify.music",
            apkFileType = ApkFileType.APKM,
            targets = listOf(
                AppTarget(
                    version = "9.2.4.2644",
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 148916300),
                ),
            ),
        ),
    )
    extendWith("extensions/aura-launch.dex")

    execute {
        val onCreate = mutableClassDefBy(SPOTIFY_MAIN).methods.singleOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;") &&
                it.returnType == "V" && it.implementation != null
        } ?: throw PatchException("Spotify's launch screen has changed. Use the supported version.")
        onCreate.addInstructions(
            0, "invoke-static/range {p0 .. p0}, Lapp/aura/launch/LaunchMotion;->prepare(Landroid/app/Activity;)V",
        )
    }
}

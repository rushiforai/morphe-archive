package app.israel.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

/** The same Spotify build that the Spicetify patches for Android target. */
private val spotify = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    apkFileType = ApkFileType.APKM,
    targets = listOf(
        AppTarget(version = "9.2.4.2644", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 148916300)),
    ),
)

@Suppress("unused")
val israelCinemaPatch = bytecodePatch(
    name = "Israel Cinema",
    description = "The whole Israel theme in one patch: flag blue, Jerusalem gold or desert ivory colors, the turning " +
        "Star of David behind Spotify's pages, bass-synced cinematic effects and the Israel Hub. Requires Android 11 or later.",
    default = true,
) {
    compatibleWith(spotify)
    extendWith("extensions/israel-cinema.dex")

    execute {
        val onCreate = mutableClassDefBy("Lcom/spotify/music/SpotifyMainActivity;").methods.firstOrNull { method ->
            method.name == "onCreate" && method.implementation != null &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("SpotifyMainActivity.onCreate wasn't found. Use Spotify 9.2.4.2644.")

        onCreate.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/israel/cinema/IsraelCinema;->install(Landroid/app/Activity;)V",
        )
    }

    // After every other patch, so that Spicetify's own color patches find Spotify's code as they expect it.
    finalize {
        hookStartup()
        if (hookComposeColors()) {
            mutableClassDefBy(THEME_ENGINE).methods.single { it.name == "hooked" }.replaceInstruction(0, "const/4 v0, 0x1")
        }
    }
}

private const val THEME_ENGINE = "Lapp/israel/theme/ThemeEngine;"

/** Loads the colors as Spotify starts. Without this they load with its main screen, which is nearly as good. */
private fun BytecodePatchContext.hookStartup() {
    var type: String? = "Lcom/spotify/music/SpotifyApplication;"
    while (type != null && !type.startsWith("Landroid/")) {
        val onCreate = mutableClassDefByOrNull(type)?.methods?.firstOrNull { method ->
            method.name == "onCreate" && method.parameterTypes.isEmpty() && method.implementation != null
        }
        if (onCreate != null) {
            onCreate.addInstructions(0, "invoke-static/range { p0 .. p0 }, $THEME_ENGINE->start(Landroid/content/Context;)V")
            return
        }
        type = classDefByOrNull(type)?.superclass
    }
    Logger.getLogger("").warning("Israel Cinema: Spotify's startup wasn't found, so the colors load with its main screen")
}

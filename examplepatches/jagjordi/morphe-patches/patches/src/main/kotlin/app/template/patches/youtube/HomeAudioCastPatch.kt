package app.template.patches.youtube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.YOUTUBE_COMPATIBILITY

private const val HELPER = "Lapp/template/extension/extension/HomeAudioCast;"

// Extension switch that turns the home audio entries of the Cast button list on.
val HomeAudioCastEnabledFingerprint = Fingerprint(
    definingClass = HELPER,
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf(),
)

// Extension helper replaced with a constant when the serverUrl option is set.
val HomeAudioDefaultServerUrlFingerprint = Fingerprint(
    definingClass = HELPER,
    name = "getDefaultServerUrl",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

@Suppress("unused")
val homeAudioCastPatch = bytecodePatch(
    name = "Home audio Cast",
    description = "Adds a yt-fifo server to the Cast button. yt-fifo plays the audio of a " +
        "video on Snapcast speakers. With the URL of the server set, tapping the Cast button " +
        "while a video is open offers to play the video on home audio, or with a long press to " +
        "add it to the " +
        "queue, next to the usual Cast dialog. A long press on the Cast button asks for the URL.",
    default = false,
) {
    dependsOn(castButtonHookPatch)

    compatibleWith(YOUTUBE_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val serverUrl by stringOption(
        key = "serverUrl",
        default = "",
        title = "yt-fifo server URL",
        description = "Optional. URL of the yt-fifo server, for example " +
            "http://192.168.1.10:8888. Left empty, the URL is typed in the app with a long " +
            "press on the Cast button. A URL typed in the app takes the place of this one.",
        required = false,
    )

    execute {
        HomeAudioCastEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        serverUrl?.trim()?.takeIf { it.isNotEmpty() }?.let { url ->
            val escaped = url.replace("\\", "\\\\").replace("\"", "\\\"")
            HomeAudioDefaultServerUrlFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "$escaped"
                    return-object v0
                """,
            )
        }
    }
}

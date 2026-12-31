package app.chatreplay.patches.youtube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/chatreplay/extension/ChatReplayPatch;"

private val COMPATIBILITY_YOUTUBE = Compatibility(
    name = "YouTube",
    packageName = "com.google.android.youtube",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0033,
    targets = listOf(
        // No version: Manager treats the patch as compatible with every YouTube version.
        // Only the (not obfuscated) MainActivity is hooked, so it does not depend on the version.
        // Do not add specific versions here, Manager would then allow only those.
        AppTarget(version = null),
    ),
)

/**
 * MainActivity is not obfuscated, so this fingerprint does not change between YouTube versions.
 */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val chatReplayPatch = patch(
    name = "ChatReplay",
    description = "Adds a chat button to the player for videos supported by chatreplay.stream, " +
        "showing the Twitch chat replay with Twitch usernames and BTTV/FFZ/7TV emotes. " +
        "Requires the official Morphe YouTube patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/chatreplay.mpe")

    execute {
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onCreate(Landroid/app/Activity;)V",
        )
    }
}

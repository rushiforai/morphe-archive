package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.Opcode

/**
 * Shared YouTube Music compatibility target across all M3-Redesign YouTube Music patches.
 * Uses version = null so patches apply cleanly on Morphe's recommended v9.35.54 as well as
 * newer or older YouTube Music releases.
 */
internal val COMPATIBILITY_YOUTUBE_MUSIC_ANY = Compatibility(
    name = "YouTube Music",
    packageName = "com.google.android.apps.youtube.music",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0000,
    signatures = COMPATIBILITY_YOUTUBE_MUSIC.signatures,
    targets = listOf(
        AppTarget(
            version = null,
            minSdk = 26
        )
    )
)

/**
 * Shared player/miniplayer UI attachment point used by standalone YouTube Music patches.
 */
internal object MusicPlayerAttachFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "mini_player_play_pause_replay_button"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "findViewById",
            location = MatchAfterWithin(12)
        ),
        string("sharedToggleMenuItemMutations")
    )
)

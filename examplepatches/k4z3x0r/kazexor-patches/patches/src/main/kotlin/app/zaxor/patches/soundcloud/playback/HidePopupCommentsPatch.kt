// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/HidePopupCommentsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide timed floating comments over player artwork
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.stringConstants
import app.zaxor.patches.soundcloud.shared.wrapEveryReturn
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hidePopupCommentsPatch = patch(
    name = "Hide pop-up player comments",
    description = "Hides timed listener comment pop-ups floating over the full-screen player artwork while keeping the comments sheet intact.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_POPUP_COMMENTS)

        val settingsCls = mutableClassDefBy("${SC_ROOT}settings/player/PlayerSettings;")
        val popupMethod = settingsCls.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && "player_popup_comments" in m.stringConstants()
        } ?: throw PatchException("SoundCloud PlayerSettings player_popup_comments getter not found")

        popupMethod.wrapEveryReturn(
            Opcode.RETURN,
            "$RUNTIME_CLASS->showPopupComments(Z)Z",
        )
    }
}

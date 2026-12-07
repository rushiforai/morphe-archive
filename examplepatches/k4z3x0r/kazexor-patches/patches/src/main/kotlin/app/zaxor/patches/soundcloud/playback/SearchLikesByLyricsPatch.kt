// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/SearchLikesByLyricsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Search Liked Tracks by locally cached LRCLIB lyrics
// Portions derived from Allvoid/arsound LyricsSearchPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.LYRICS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val searchLikesByLyricsPatch = patch(
    name = "Search Liked Tracks by Lyrics",
    description = "Extends SoundCloud's 'Your likes' search query to also match songs whose locally cached LRCLIB lyrics contain the searched phrase.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch, syncedLyricsPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SEARCH_LIKES_BY_LYRICS)

        exactMethodOrNull(
            "${SC_ROOT}collections/data/likes/RoomLikesReadStorage;",
            name = "getLikedTracks",
        )?.let { method ->
            val insns = method.implementation?.instructions?.toList() ?: emptyList()
            val sqlIdx = insns.indexOfFirst { ins ->
                ins.opcode == Opcode.CONST_STRING &&
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)
                        ?.string?.contains("Tracks.title LIKE") == true
            }
            if (sqlIdx >= 0) {
                val joinIdx = (sqlIdx + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.INVOKE_STATIC }
                if (joinIdx != null && joinIdx + 1 < insns.size &&
                    insns[joinIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                ) {
                    val sqlReg = (insns[joinIdx + 1] as? OneRegisterInstruction)?.registerA
                    if (sqlReg != null && sqlReg <= 15) {
                        method.addInstructions(
                            joinIdx + 2,
                            """
                                invoke-static { v$sqlReg, p1 }, $LYRICS_CLASS->widenLikesSql(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                                move-result-object v$sqlReg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}

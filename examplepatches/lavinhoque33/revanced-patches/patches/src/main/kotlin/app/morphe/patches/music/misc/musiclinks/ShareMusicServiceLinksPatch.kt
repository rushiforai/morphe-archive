/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6548
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.misc.musiclinks

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/music/patches/musiclinks/ShareMusicServiceLinksPatch;"
private const val EXTENSION_ACTIVITY =
    "app.morphe.extension.music.patches.musiclinks.ShareMusicServiceLinkActivity"

/**
 * The activity of the extension has no layout, and only opens a dialog. The share sheet of the app opens it.
 */
private val shareMusicServiceLinkActivityPatch = resourcePatch {
    dependsOn(settingsPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)

            application.appendChild(manifest.createElement("activity").apply {
                setAttribute("android:name", EXTENSION_ACTIVITY)
                setAttribute("android:label", "@string/morphe_music_share_music_service_link_share_button")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:noHistory", "true")
                setAttribute("android:exported", "false")
            })
        }
    }
}

@Suppress("unused")
val shareMusicServiceLinksPatch = bytecodePatch(
    name = "Share links of other music services",
    description = "Adds a button to the system share sheet of songs that copies the Spotify, " +
        "Apple Music, Deezer or TIDAL link of the song. The title and artist are sent to Apple Music or Deezer " +
        "to find their link, and to ListenBrainz to find the Spotify link.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        shareMusicServiceLinkActivityPatch,
    )

    execute {
        val shareSheets = CreateChooserFingerprint.matchAll().sumOf { it.method.addShareButtons() }

        if (shareSheets == 0) {
            printWarn(
                "Share links of other music services: ${packageMetadata.versionName} opens no system " +
                    "share sheet that can get the button."
            )
        }
    }
}

/**
 * Adds the button to each system share sheet the method creates.
 *
 * @return The number of share sheets that got the button.
 */
private fun MutableMethod.addShareButtons(): Int {
    var shareSheets = 0

    // Highest index first, so the indices of the others stay the same.
    findInstructionIndicesReversed(createChooserCall).forEach { index ->
        val moveResult = getInstruction(index + 1)
        // A share sheet the app does not keep is not opened.
        if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEach

        val chooserRegister = (moveResult as OneRegisterInstruction).registerA
        addInstruction(
            index + 2,
            "invoke-static/range { v$chooserRegister .. v$chooserRegister }, " +
                "$EXTENSION_CLASS->addShareButton(Landroid/content/Intent;)V"
        )
        shareSheets++
    }

    return shareSheets
}

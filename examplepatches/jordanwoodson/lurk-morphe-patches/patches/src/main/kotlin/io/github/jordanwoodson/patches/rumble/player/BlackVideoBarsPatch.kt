package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_INTERFACE
import io.github.jordanwoodson.patches.rumble.shared.composableFingerprint
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "black_video_bars"
private const val VIDEO_PAGE = "com.rumble.battles.feed.presentation.videodetails"

/**
 * Black video bars (issue #163). Rumble paints its navy (#020D16) behind the video, which shows wherever the picture
 * doesn't fill the player: at the sides in full screen, above and below on a tall screen. The navy is one color of the
 * palette with many other users (buttons, badges, the player's controls), so the palette stays as it is and only the
 * composables that lay out the video get black: the player itself, the video page's container around it and the
 * page's picture-in-picture layout. Each reads the color through the palette's getter.
 */
@Suppress("unused")
val blackVideoBarsPatch = bytecodePatch(
    name = "Black video bars",
    description = "Makes the space around a video black instead of dark blue.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        val match = VideoNavyFingerprint.single("palette building the navy behind videos")
        val palette = match.classDef
        val field = (match.instructionMatches[2].instruction as ReferenceInstruction).reference.toString()
        val getter = palette.methods.singleOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == "J" &&
                method.implementation?.instructions?.toList().orEmpty().let { code ->
                    code.map { it.opcode } == listOf(Opcode.SGET_WIDE, Opcode.RETURN_WIDE) &&
                        (code[0] as ReferenceInstruction).reference.toString() == field
                }
        } ?: throw RUMBLE.error("the palette has no single getter of the navy behind videos")
        Locators.record("rumble.black_video_bars.navy", getter)

        listOf(
            "com.rumble.videoplayer.presentation.RumbleVideoView",
            "$VIDEO_PAGE.VideoPlayerView",
            "$VIDEO_PAGE.VideoDetailsScreen",
        ).forEach { name ->
            val method = composableFingerprint(name).single(name.substringAfterLast('.')).method
            val code = method.implementation!!.instructions.toList()
            val reads = code.indices.filter { index ->
                val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                code[index].opcode == Opcode.INVOKE_STATIC && call?.definingClass == getter.definingClass &&
                    call.name == getter.name && call.parameterTypes.isEmpty() && call.returnType == "J"
            }
            if (reads.isEmpty()) throw RUMBLE.error("$name no longer paints the navy behind videos")
            // From the last one, so the indexes before it stay right.
            reads.reversed().forEach { index ->
                val result = code[index + 1]
                if (result.opcode != Opcode.MOVE_RESULT_WIDE) throw RUMBLE.error("$name drops the navy it reads")
                val color = (result as OneRegisterInstruction).registerA
                method.requireNoBranchTo(index + 2, "the navy behind videos in $name")
                method.addInstructions(
                    index + 2,
                    """
                        invoke-static/range { v$color .. v${color + 1} }, $RUMBLE_INTERFACE->videoBars(J)J
                        move-result-wide v$color
                    """,
                )
            }
        }

        rumbleSettings.add(
            SwitchSetting(
                KEY,
                "Black video bars",
                "The space around a video that doesn't fill the player is black instead of dark blue. Applies to " +
                    "videos you open afterwards.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}

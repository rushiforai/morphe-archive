package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLAYER_ASPECT_RATIO_SCREEN_KEY = "morphe_yt_aspect_ratio_screen"
private const val ASPECT_RATIO_PLAYER_TYPE_CLASS =
    "Lapp/morphe/extension/youtube/shared/PlayerType;"

private object YtAspectRatioPlayerTypeSetCurrentFingerprint : Fingerprint(
    definingClass = ASPECT_RATIO_PLAYER_TYPE_CLASS,
    name = "setCurrent",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(ASPECT_RATIO_PLAYER_TYPE_CLASS)
)

@Suppress("unused")
val portraitPlayerAspectRatioPatch = patch(
    name = "Portrait player aspect ratio",
    description = "Restructures YouTube's inline player window aspect ratio in portrait (phones and tablets) to eliminate black letterbox bars above and below non-16:9 videos, with auto-matching or custom aspect ratio presets and configurable max height.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_aspect_ratio_mode_entries",
            entries = listOf(
                "Auto (match active video)",
                "18:9 (2.00:1 Univisium)",
                "19.5:9 (2.17:1 Tall Cinema)",
                "21:9 (2.33:1 Cinema Ultrawide)",
                "16:10 (1.60:1)",
                "4:3 (1.33:1)",
                "1:1 (Square)"
            ),
            valuesName = "morphe_yt_aspect_ratio_mode_values",
            values = listOf("AUTO", "18_9", "195_9", "21_9", "16_10", "4_3", "1_1")
        )
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_player_screen",
            screenKey = PLAYER_ASPECT_RATIO_SCREEN_KEY,
            title = "Portrait player aspect ratio",
            summary = "Restructure portrait video player bounds to remove black bars on phones & tablets"
        ) {
            appendCategory(
                key = "morphe_yt_aspect_ratio_main_cat",
                title = "Player window aspect ratio"
            ) {
                appendSwitch(
                    key = "morphe_yt_aspect_ratio_enabled",
                    title = "Restructure portrait player aspect ratio",
                    summary = "Resize the inline player window to match video aspect ratio and pull below-player info flush with zero black bars"
                )
                appendList(
                    key = "morphe_yt_aspect_ratio_mode",
                    title = "Target aspect ratio",
                    entriesArray = "morphe_yt_aspect_ratio_mode_entries",
                    entryValuesArray = "morphe_yt_aspect_ratio_mode_values"
                )
                appendSwitch(
                    key = "morphe_yt_aspect_ratio_allow_taller",
                    title = "Allow taller than 16:9 videos",
                    summary = "Expand the player vertically for 4:3, 1:1, or vertical videos up to the max height limit"
                )
                appendSeekBar(
                    key = "morphe_yt_aspect_ratio_max_height_pct",
                    title = "Maximum player height",
                    summary = "Cap restructured player height as a percentage of screen height (35% to 75%)"
                )
            }
            appendCategory(
                key = "morphe_yt_aspect_ratio_devices_cat",
                title = "Devices & orientation"
            ) {
                appendSwitch(
                    key = "morphe_yt_aspect_ratio_portrait_only",
                    title = "Portrait orientation only",
                    summary = "Apply in portrait mode only while keeping landscape / split views untouched"
                )
                appendSwitch(
                    key = "morphe_yt_aspect_ratio_tablets",
                    title = "Apply on tablets",
                    summary = "Restructure portrait player dimensions on tablets"
                )
                appendSwitch(
                    key = "morphe_yt_aspect_ratio_mobile",
                    title = "Apply on mobile phones",
                    summary = "Restructure portrait player dimensions on phones"
                )
            }
            appendCategory(
                key = "morphe_yt_aspect_ratio_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_aspect_ratio_reset",
                    title = "Reset portrait aspect ratio settings",
                    summary = "Restore portrait player aspect ratio settings to defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        // Optional native hook on Morphe's PlayerType.setCurrent(PlayerType) so we track exact
        // inline watch vs fullscreen vs miniplayer state immediately.
        YtAspectRatioPlayerTypeSetCurrentFingerprint.clearMatch()
        runCatching { YtAspectRatioPlayerTypeSetCurrentFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.apply {
                val impl = implementation ?: return@apply
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == PLAYER_ASPECT_RATIO_EXTENSION_CLASS
                        && ref.name == "onPlayerTypeChanged"
                }
                if (alreadyHooked) {
                    return@apply
                }
                val instrs = impl.instructions.toList()
                for (i in instrs.indices.reversed()) {
                    if (instrs[i].opcode == Opcode.RETURN_VOID) {
                        addInstruction(
                            i,
                            "invoke-static/range { p0 .. p0 }, " +
                                "$PLAYER_ASPECT_RATIO_EXTENSION_CLASS->onPlayerTypeChanged(Ljava/lang/Object;)V"
                        )
                    }
                }
            }

        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$PLAYER_ASPECT_RATIO_EXTENSION_CLASS->onPlayerAspectRatioEnabled(Landroid/app/Activity;)V"
            )
        }
    }
}

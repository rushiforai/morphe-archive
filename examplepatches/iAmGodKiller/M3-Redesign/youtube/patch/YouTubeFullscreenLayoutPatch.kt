package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FULLSCREEN_LAYOUT_SCREEN_KEY = "morphe_yt_fullscreen_layout_screen"

private const val HOOK_MAIN_ON_CREATE = 1
private const val HOOK_PLAYER_TYPE = 1 shl 1
private const val HOOK_CONTROLS_VISIBILITY = 1 shl 2
private const val HOOK_MORPHE_TOP_BUTTONS = 1 shl 3

private const val MORPHE_PLAYER_TYPE_CLASS =
    "Lapp/morphe/extension/youtube/shared/PlayerType;"
private const val MORPHE_CONTROLS_VISIBILITY_CLASS =
    "Lapp/morphe/extension/youtube/shared/PlayerControlsVisibility;"
private const val MORPHE_PLAYER_TOP_BUTTONS_CLASS =
    "Lapp/morphe/extension/youtube/videoplayer/PlayerTopButtons;"

private object YtFsLayoutPlayerTypeSetCurrentFingerprint : Fingerprint(
    definingClass = MORPHE_PLAYER_TYPE_CLASS,
    name = "setCurrent",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(MORPHE_PLAYER_TYPE_CLASS)
)

private object YtFsLayoutControlsVisibilitySetFingerprint : Fingerprint(
    definingClass = MORPHE_CONTROLS_VISIBILITY_CLASS,
    name = "setFromString",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

private object YtFsLayoutPlayerTopButtonsInitFingerprint : Fingerprint(
    definingClass = MORPHE_PLAYER_TOP_BUTTONS_CLASS,
    name = "initialize",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V"
)

@Suppress("unused")
val fullscreenPlayerLayoutPatch = patch(
    name = "Fullscreen player layout",
    description = "Interactive 7-zone visual designer allowing every fullscreen control (Title, Channel name, Play/Pause, Prev/Next, Action Bar, More Videos, Timestamp, Chapter, 4K/Top Addons, Cast, Autoplay, Captions, Settings, and Bottom Addons) to be moved, reordered, or hidden.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_player_screen",
            screenKey = FULLSCREEN_LAYOUT_SCREEN_KEY,
            title = "Fullscreen player layout",
            summary = "Freely move, reorder, and hide fullscreen buttons, title, action bar, and play/pause",
            afterKey = "morphe_overlay_buttons_screen"
        ) {
            appendCategory(
                key = "morphe_yt_fullscreen_layout_main_cat",
                title = "Fullscreen layout designer"
            ) {
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_enabled",
                    title = "Enable custom fullscreen layout",
                    summary = "Reposition, reorder, and hide native YouTube & Morphe fullscreen controls live across 7 zones"
                )
                appendChild(YOUTUBE_FULLSCREEN_LAYOUT_PREF_TAG) {
                    setAttribute("android:key", "morphe_yt_fullscreen_layout_data")
                    setAttribute("android:title", "Visual fullscreen layout designer")
                    setAttribute(
                        "android:summary",
                        "Tap to arrange fullscreen controls across 7 zones"
                    )
                }
            }
            appendCategory(
                key = "morphe_yt_fullscreen_layout_options_cat",
                title = "Layout behavior"
            ) {
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_hide_channel",
                    title = "Hide channel name in fullscreen",
                    summary = "Hide the channel subtitle shown below the video title in fullscreen"
                )
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_compact_bars",
                    title = "Compact moved Play/Prev/Next icons",
                    summary = "Automatically scale center Play/Pause and Prev/Next down cleanly when moved into top or bottom bars"
                )
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_fullscreen_only",
                    title = "Apply in fullscreen only",
                    summary = "Keep the portrait inline player untouched and rearrange controls only in fullscreen mode"
                )
                appendSeekBar(
                    key = "morphe_yt_fullscreen_layout_gap_dp",
                    title = "Control spacing",
                    summary = "Horizontal spacing between rearranged controls in the same zone (2 to 24 dp)"
                )
            }
            appendCategory(
                key = "morphe_yt_fullscreen_layout_diag_cat",
                title = "Diagnostics"
            ) {
                appendChild(YOUTUBE_FULLSCREEN_LAYOUT_DIAG_PREF_TAG) {
                    setAttribute("android:key", "morphe_yt_fullscreen_layout_diag_copy")
                    setAttribute("android:title", "Copy fullscreen diagnostics")
                    setAttribute(
                        "android:summary",
                        "Copy hook status, device info, view tree, and event log"
                    )
                }
                appendChild(YOUTUBE_FULLSCREEN_LAYOUT_DIAG_PREF_TAG) {
                    setAttribute("android:key", "morphe_yt_fullscreen_layout_diag_capture")
                    setAttribute("android:title", "Capture next fullscreen frame")
                    setAttribute(
                        "android:summary",
                        "Capture the exact overlay view hierarchy on the next fullscreen video"
                    )
                }
                appendChild(YOUTUBE_FULLSCREEN_LAYOUT_DIAG_PREF_TAG) {
                    setAttribute("android:key", "morphe_yt_fullscreen_layout_diag_clear")
                    setAttribute("android:title", "Clear diagnostic buffer")
                    setAttribute(
                        "android:summary",
                        "Clear captured fullscreen snapshot and buffered diagnostic events"
                    )
                }
            }
            appendCategory(
                key = "morphe_yt_fullscreen_layout_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_fullscreen_layout_reset",
                    title = "Reset fullscreen layout settings",
                    summary = "Restore fullscreen player layout and visibility back to YouTube defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        var hookFlags = HOOK_MAIN_ON_CREATE

        // 1. Optional native hook on Morphe's PlayerType.setCurrent(PlayerType) so fullscreen
        //    enter/exit triggers immediately without relying solely on window-size heuristics.
        YtFsLayoutPlayerTypeSetCurrentFingerprint.clearMatch()
        runCatching { YtFsLayoutPlayerTypeSetCurrentFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.apply {
                val impl = implementation ?: return@apply
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == FULLSCREEN_LAYOUT_EXTENSION_CLASS
                        && ref.name == "onPlayerTypeChanged"
                }
                if (alreadyHooked) {
                    hookFlags = hookFlags or HOOK_PLAYER_TYPE
                    return@apply
                }
                val instrs = impl.instructions.toList()
                var injected = false
                for (i in instrs.indices.reversed()) {
                    if (instrs[i].opcode == Opcode.RETURN_VOID) {
                        addInstruction(
                            i,
                            "invoke-static/range { p0 .. p0 }, " +
                                "$FULLSCREEN_LAYOUT_EXTENSION_CLASS->onPlayerTypeChanged(Ljava/lang/Object;)V"
                        )
                        injected = true
                    }
                }
                if (injected) {
                    hookFlags = hookFlags or HOOK_PLAYER_TYPE
                }
            }

        // 2. Optional native hook on Morphe's PlayerControlsVisibility.setFromString(String).
        YtFsLayoutControlsVisibilitySetFingerprint.clearMatch()
        runCatching { YtFsLayoutControlsVisibilitySetFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.apply {
                val impl = implementation ?: return@apply
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == FULLSCREEN_LAYOUT_EXTENSION_CLASS
                        && ref.name == "onMorpheControlsVisibilityChanged"
                }
                if (alreadyHooked) {
                    hookFlags = hookFlags or HOOK_CONTROLS_VISIBILITY
                    return@apply
                }
                val instrs = impl.instructions.toList()
                var injected = false
                for (i in instrs.indices.reversed()) {
                    if (instrs[i].opcode == Opcode.RETURN_VOID) {
                        addInstruction(
                            i,
                            "invoke-static {}, " +
                                "$FULLSCREEN_LAYOUT_EXTENSION_CLASS->onMorpheControlsVisibilityChanged()V"
                        )
                        injected = true
                    }
                }
                if (injected) {
                    hookFlags = hookFlags or HOOK_CONTROLS_VISIBILITY
                }
            }

        // 3. Optional native hook on Morphe's PlayerTopButtons.initialize(...) so custom top
        //    overlay rows (4K, PiP, Loop, etc.) trigger re-resolution immediately after attach.
        YtFsLayoutPlayerTopButtonsInitFingerprint.clearMatch()
        runCatching { YtFsLayoutPlayerTopButtonsInitFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.apply {
                val impl = implementation ?: return@apply
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == FULLSCREEN_LAYOUT_EXTENSION_CLASS
                        && ref.name == "onMorpheOverlayUpdated"
                }
                if (alreadyHooked) {
                    hookFlags = hookFlags or HOOK_MORPHE_TOP_BUTTONS
                    return@apply
                }
                val instrs = impl.instructions.toList()
                var injected = false
                for (i in instrs.indices.reversed()) {
                    if (instrs[i].opcode == Opcode.RETURN_VOID) {
                        addInstruction(
                            i,
                            "invoke-static {}, " +
                                "$FULLSCREEN_LAYOUT_EXTENSION_CLASS->onMorpheOverlayUpdated()V"
                        )
                        injected = true
                    }
                }
                if (injected) {
                    hookFlags = hookFlags or HOOK_MORPHE_TOP_BUTTONS
                }
            }

        // 4. Primary entry point on MainActivity.onCreate(Bundle) passing hook status bitmask.
        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.apply {
                val impl = implementation ?: return@apply
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == FULLSCREEN_LAYOUT_EXTENSION_CLASS
                        && ref.name == "onFullscreenLayoutEnabled"
                }
                if (alreadyHooked) {
                    return@apply
                }
                // MainActivity.onCreate(Bundle) uses 2 parameter registers (p0, p1), so
                // registerCount >= 5 guarantees v0 and v1 are free local registers.
                if (impl.registerCount >= 5) {
                    addInstructions(
                        0,
                        """
                            move-object/from16 v0, p0
                            const/16 v1, $hookFlags
                            invoke-static/range { v0 .. v1 }, $FULLSCREEN_LAYOUT_EXTENSION_CLASS->onFullscreenLayoutEnabled(Landroid/app/Activity;I)V
                        """
                    )
                } else {
                    addInstruction(
                        0,
                        "invoke-static/range { p0 .. p0 }, " +
                            "$FULLSCREEN_LAYOUT_EXTENSION_CLASS->onFullscreenLayoutEnabled(Landroid/app/Activity;)V"
                    )
                }
            }
        }
    }
}

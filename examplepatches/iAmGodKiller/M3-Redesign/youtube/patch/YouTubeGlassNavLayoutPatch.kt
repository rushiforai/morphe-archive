package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GLASS_NAV_LAYOUT_SCREEN_KEY = "morphe_yt_nav_layout_screen"

private object YtGlassNavBarLayoutGetButtonsLayoutFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/shared/ui/glass/GlassNavigationBarLayout;",
    name = "getButtonsLayout",
    returnType = "[I",
    parameters = listOf("I", "I", "I", "I", "I", "I", "I", "I", "I", "Z")
)

private object YtGlassNavBarCapsuleHostGetCapsuleFingerprint : Fingerprint(
    definingClass = $$"Lapp/morphe/extension/youtube/patches/YouTubeGlassNavigationBar$CapsuleHost;",
    name = "getCapsule",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Rect;", "Landroid/graphics/RectF;")
)

private object YtGlassNavBarGetCapsuleSpanFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/youtube/patches/YouTubeGlassNavigationBar;",
    name = "getCapsuleSpanInWindow",
    returnType = "Z",
    parameters = listOf("[I")
)

private object YtLiquidGlassCapsulePlaceSearchFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/youtube/patches/liquidglass/LiquidGlassCapsule;",
    name = "placeSearch",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Z", "F")
)

private object YtMinimalMiniplayerBarBoundsForFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/youtube/patches/MinimalMiniplayerPatch;",
    name = "barBoundsFor",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Rect;", "Z")
)

@Suppress("unused")
val glassNavBarSpacingAndMarginsPatch = patch(
    name = "Glass navigation bar spacing & margins",
    description = "Lets you lower glass navigation bar button spacing below 8 dp (down to 1 dp) and unlock tablet minimum button widths, set independent left and right margins (standard and liquid glass, including the detached search button), and dock the miniplayer alongside the bar on wide screens when the wider margin side has enough space.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_navigation_screen",
            screenKey = GLASS_NAV_LAYOUT_SCREEN_KEY,
            title = "Glass bar spacing & margins",
            summary = "Button spacing down to 1 dp, separate left/right margins, and side-by-side miniplayer docking",
            afterKey = "morphe_navigation_bar_glass_height"
        ) {
            appendCategory(
                key = "morphe_yt_nav_layout_main_cat",
                title = "Spacing & margins"
            ) {
                appendSwitch(
                    key = "morphe_yt_nav_layout_enabled",
                    title = "Enable custom spacing & margins",
                    summary = "Override glass navigation bar button spacing, left/right margins, and miniplayer docking"
                )
                appendSwitch(
                    key = "morphe_yt_nav_layout_override_spacing",
                    title = "Override button spacing",
                    summary = "Use the spacing slider below (1–96 dp) instead of Morphe's 8–96 dp slider and unlock tablet minimum button widths"
                )
                appendSeekBar(
                    key = "morphe_yt_nav_layout_button_spacing_dp",
                    title = "Button spacing",
                    summary = "Room between navigation bar button contents (1 to 96 dp)"
                )
                appendSeekBar(
                    key = "morphe_yt_nav_layout_left_margin_dp",
                    title = "Left margin",
                    summary = "Minimum space from the left edge (0 to 720 dp). Increase on wide screens to free the bottom-left for the miniplayer."
                )
                appendSeekBar(
                    key = "morphe_yt_nav_layout_right_margin_dp",
                    title = "Right margin",
                    summary = "Minimum space from the right edge (0 to 720 dp). Increase on wide screens to free the bottom-right for the miniplayer."
                )
            }
            appendCategory(
                key = "morphe_yt_nav_layout_miniplayer_cat",
                title = "Side-by-side miniplayer docking"
            ) {
                appendSwitch(
                    key = "morphe_yt_nav_layout_miniplayer_dock",
                    title = "Dock miniplayer beside navigation bar",
                    summary = "When the wider margin side has enough space, dock the minimal/glass miniplayer alongside the bar"
                )
                appendSeekBar(
                    key = "morphe_yt_nav_layout_miniplayer_gap_dp",
                    title = "Miniplayer-to-bar gap",
                    summary = "Minimum gap between the docked miniplayer and the glass navigation bar (0 to 32 dp)"
                )
                appendSeekBar(
                    key = "morphe_yt_nav_layout_miniplayer_min_width_dp",
                    title = "Minimum miniplayer width",
                    summary = "Minimum space required on a margin side to dock the miniplayer beside the bar (180 to 480 dp)"
                )
            }
            appendCategory(
                key = "morphe_yt_nav_layout_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_nav_layout_reset",
                    title = "Reset spacing & margin settings",
                    summary = "Restore glass navigation bar spacing, margin, and miniplayer docking defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->onGlassNavLayoutEnabled(Landroid/app/Activity;)V"
            )
        }

        // 1. Override GlassNavigationBarLayout.getButtonsLayout(...) for 1-96 dp spacing and L/R margins.
        YtGlassNavBarLayoutGetButtonsLayoutFingerprint.clearMatch()
        runCatching { YtGlassNavBarLayoutGetButtonsLayoutFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                val method = match.method
                val impl = method.implementation ?: return@let
                if (!AccessFlags.STATIC.isSet(method.accessFlags) || impl.registerCount <= 10) {
                    return@let
                }
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == EXTENSION_CLASS
                        && ref.name == "overrideGlassButtonsLayout"
                }
                if (!alreadyHooked) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p9 }, $EXTENSION_CLASS->overrideGlassButtonsLayout(IIIIIIIIIZ)[I
                            move-result-object v0
                            if-eqz v0, :use_native
                            return-object v0
                            :use_native
                            nop
                        """.trimIndent()
                    )
                }
            }

        // 2. Shift standard glass capsule and record vertical capsule bounds inside CapsuleHost.getCapsule(...).
        YtGlassNavBarCapsuleHostGetCapsuleFingerprint.clearMatch()
        runCatching { YtGlassNavBarCapsuleHostGetCapsuleFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                val method = match.method
                val impl = method.implementation ?: return@let
                if (AccessFlags.STATIC.isSet(method.accessFlags)) {
                    return@let
                }
                val instrs = impl.instructions.toList()
                val alreadyHooked = instrs.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == EXTENSION_CLASS
                        && ref.name == "onGlassCapsuleComputed"
                }
                if (!alreadyHooked) {
                    // Capture args at entry (p0..p2) and use a zero-arg call at return-void because
                    // D8/R8 can reuse p0 as a float before return-void, causing ART VerifyError.
                    for (i in instrs.indices.reversed()) {
                        if (instrs[i].opcode == Opcode.RETURN_VOID) {
                            method.addInstructionsAtControlFlowLabel(
                                i,
                                "invoke-static { }, " +
                                    "$EXTENSION_CLASS->onGlassCapsuleComputed()V"
                            )
                        }
                    }
                    method.addInstruction(
                        0,
                        "invoke-static/range { p0 .. p2 }, " +
                            "$EXTENSION_CLASS->recordGlassCapsuleArgs(" +
                            "Ljava/lang/Object;Landroid/graphics/Rect;Landroid/graphics/RectF;)V"
                    )
                }
            }

        // 3. Respect independent L/R margins inside LiquidGlassCapsule.placeSearch(...) when present.
        YtLiquidGlassCapsulePlaceSearchFingerprint.clearMatch()
        runCatching { YtLiquidGlassCapsulePlaceSearchFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                val method = match.method
                val impl = method.implementation ?: return@let
                if (AccessFlags.STATIC.isSet(method.accessFlags) || impl.registerCount <= 4) {
                    return@let
                }
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == EXTENSION_CLASS
                        && ref.name == "overrideLiquidGlassPlaceSearch"
                }
                if (!alreadyHooked) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p3 }, $EXTENSION_CLASS->overrideLiquidGlassPlaceSearch(Ljava/lang/Object;Landroid/view/View;ZF)Z
                            move-result v0
                            if-eqz v0, :use_native
                            return-void
                            :use_native
                            nop
                        """.trimIndent()
                    )
                }
            }

        // 4. Report exact shifted capsule span (including detached search button) to MinimalMiniplayerPatch.
        YtGlassNavBarGetCapsuleSpanFingerprint.clearMatch()
        runCatching { YtGlassNavBarGetCapsuleSpanFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                val method = match.method
                val impl = method.implementation ?: return@let
                if (!AccessFlags.STATIC.isSet(method.accessFlags) || impl.registerCount <= 1) {
                    return@let
                }
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == EXTENSION_CLASS
                        && ref.name == "overrideGlassCapsuleSpanInWindow"
                }
                if (!alreadyHooked) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { p0 }, $EXTENSION_CLASS->overrideGlassCapsuleSpanInWindow([I)Z
                            move-result v0
                            if-eqz v0, :use_native
                            return v0
                            :use_native
                            nop
                        """.trimIndent()
                    )
                }
            }

        // 5. Dock minimal/glass miniplayer alongside the navigation bar when a margin side has room.
        YtMinimalMiniplayerBarBoundsForFingerprint.clearMatch()
        runCatching { YtMinimalMiniplayerBarBoundsForFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                val method = match.method
                val impl = method.implementation ?: return@let
                if (!AccessFlags.STATIC.isSet(method.accessFlags)) {
                    return@let
                }
                val instrs = impl.instructions.toList()
                val alreadyHooked = instrs.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == EXTENSION_CLASS
                        && ref.name == "onMinimalMiniplayerBarBounds"
                }
                if (!alreadyHooked) {
                    // Record atTop at entry (p1) so the return-void hook is zero-arg and immune to register reuse.
                    for (i in instrs.indices.reversed()) {
                        if (instrs[i].opcode == Opcode.RETURN_VOID) {
                            method.addInstructionsAtControlFlowLabel(
                                i,
                                "invoke-static { }, " +
                                    "$EXTENSION_CLASS->onMinimalMiniplayerBarBounds()V"
                            )
                        }
                    }
                    method.addInstruction(
                        0,
                        "invoke-static { p1 }, " +
                            "$EXTENSION_CLASS->recordMinimalMiniplayerBarBoundsAtTop(Z)V"
                    )
                }
            }
    }
}

package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val UNIFIED_MENUS_SCREEN_KEY = "morphe_yt_unified_menus_screen"
private const val UNIFIED_MENUS_BEHAVIOR_INTERFACE =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeUnifiedMenusHelper\$PatchBottomSheetBehavior;"

private object YtUnifiedMenusBottomSheetSetStateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string(" should not be set externally.")
    )
)

private object YtUnifiedMenusBottomSheetSetPeekHeightFingerprint : Fingerprint(
    classFingerprint = YtUnifiedMenusBottomSheetSetStateFingerprint,
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        methodCall(smali = "Ljava/lang/Math;->max(II)I")
    )
)

private object YtUnifiedMenusBottomSheetShouldHideFingerprint : Fingerprint(
    classFingerprint = YtUnifiedMenusBottomSheetSetStateFingerprint,
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "F"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            type = "Z"
        ),
        methodCall(smali = "Ljava/lang/Math;->abs(F)F")
    )
)

private object YtUnifiedMenusBottomSheetDialogFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        parameters = listOf("Landroid/os/Bundle;"),
        filters = listOf(
            string("BaseBottomSheetDialogFragment.peekHeightEnabled"),
            string("BaseBottomSheetDialogFragment.largeFormWidthDp")
        )
    ),
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Landroid/app/Dialog;",
    parameters = listOf("Landroid/os/Bundle;")
)

private object YtUnifiedMenusBottomSheetCloseFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        parameters = listOf("Landroid/os/Bundle;"),
        filters = listOf(
            string("BaseBottomSheetDialogFragment.peekHeightEnabled"),
            string("BaseBottomSheetDialogFragment.largeFormWidthDp")
        )
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Landroid/view/ViewGroup;"
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/view/ViewGroup;->post(Ljava/lang/Runnable;)Z"
        )
    )
)

private object YtUnifiedMenusPopupWindowFlyoutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/widget/PopupWindow;->setOnDismissListener(Landroid/widget/PopupWindow\$OnDismissListener;)V"
        )
    )
)

private object YtUnifiedMenusElementsTapHandlerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "L", "Landroid/view/MotionEvent;"),
    filters = listOf(
        methodCall(smali = "Landroid/view/View;->getLocationInWindow([I)V"),
        methodCall(
            returnType = "Lcom/google/protos/youtube/elements/CommandOuterClass\$Command;",
            parameters = listOf()
        )
    )
)

private object YtUnifiedMenusElementsTapHandlerConstructorFingerprint : Fingerprint(
    classFingerprint = YtUnifiedMenusElementsTapHandlerFingerprint,
    name = "<init>"
)

private object YtUnifiedMenusCommandRouterFragmentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("com.google.android.apps.youtube.app.endpoint.routers.AccountScopeCommandRouterFragment")
)

private object YtUnifiedMenusCommandRouterExecuteFingerprint : Fingerprint(
    classFingerprint = YtUnifiedMenusCommandRouterFragmentFingerprint,
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Map;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            parameters = listOf("L", "Ljava/util/Map;"),
            returnType = "V"
        )
    )
)

private object YtUnifiedMenusAccountCommandRouterExecuteFingerprint : Fingerprint(
    definingClass = { YtUnifiedMenusCommandRouterFragmentFingerprint.originalMethod.returnType },
    returnType = { "V" },
    parameters = {
        listOf(
            YtUnifiedMenusCommandRouterExecuteFingerprint.originalMethod.parameterTypes.first(),
            "Ljava/util/Map;"
        )
    }
)

@Suppress("unused")
val unifiedMenusPatch = patch(
    name = "Unified menus",
    description = "Unifies YouTube's watch action-bar three-dot menu (Save, Report, etc.), player overlay settings (Quality, Playback speed, Captions, Lock screen, etc.), and the nested 'More' submenu (Loop video, Ambient mode, Stable volume, Sleep timer) into one clean menu under the three-dot button.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_unified_menus_section_order_entries",
            entries = listOf(
                "Below existing items (Save, Report, then Player settings)",
                "Above existing items (Player settings, then Save, Report)"
            ),
            valuesName = "morphe_yt_unified_menus_section_order_values",
            values = listOf("ACTIONS_FIRST", "PLAYER_FIRST")
        )
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_player_screen",
            screenKey = UNIFIED_MENUS_SCREEN_KEY,
            title = "Unified menus",
            summary = "Add player settings and More options directly into YouTube's existing three-dot menu"
        ) {
            appendCategory(
                key = "morphe_yt_unified_menus_main_cat",
                title = "Unified watch menu"
            ) {
                appendSwitch(
                    key = "morphe_yt_unified_menus_enabled",
                    title = "Enable Unified menus",
                    summary = "Append player settings and More options directly inside the preexisting three-dot menu"
                )
                appendSwitch(
                    key = "morphe_yt_unified_menus_include_player",
                    title = "Include player settings",
                    summary = "Append Quality, Playback speed, Captions, Lock screen, and Morphe queue to the three-dot menu"
                )
                appendSwitch(
                    key = "morphe_yt_unified_menus_flatten_more",
                    title = "Flatten More submenu",
                    summary = "Append Loop video, Ambient mode, Stable volume, and Sleep timer directly instead of behind More"
                )
                appendList(
                    key = "morphe_yt_unified_menus_section_order",
                    title = "Placement in three-dot menu",
                    entriesArray = "morphe_yt_unified_menus_section_order_entries",
                    entryValuesArray = "morphe_yt_unified_menus_section_order_values"
                )
            }
            appendCategory(
                key = "morphe_yt_unified_menus_gear_cat",
                title = "Player settings gear"
            ) {
                appendSwitch(
                    key = "morphe_yt_unified_menus_unify_player_gear",
                    title = "Also unify player settings gear",
                    summary = "Open the flattened unified menu when tapping the gear icon inside the video player"
                )
                appendSwitch(
                    key = "morphe_yt_unified_menus_hide_player_gear",
                    title = "Hide player gear in portrait",
                    summary = "Hide the duplicate settings gear on the portrait player overlay (kept visible in landscape fullscreen)"
                )
            }
            appendCategory(
                key = "morphe_yt_unified_menus_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_unified_menus_reset",
                    title = "Reset Unified menus settings",
                    summary = "Restore Unified menus defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        // 1. Initialize MainActivity lifecycle + touch-zone observer on onCreate.
        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$UNIFIED_MENUS_EXTENSION_CLASS->onUnifiedMenusPatchEnabled(Landroid/app/Activity;)V"
            )
        }

        // 2. Observe YouTube's BaseBottomSheetDialogFragment dialogs (action-bar overflow,
        //    player settings sheet, and nested 'More' submenu).
        YtUnifiedMenusBottomSheetDialogFingerprint.clearMatch()
        runCatching { YtUnifiedMenusBottomSheetDialogFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.apply {
                val instrs = implementation?.instructions?.toList() ?: return@apply
                val alreadyHooked = instrs.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == UNIFIED_MENUS_EXTENSION_CLASS
                        && ref.name == "onBottomSheetDialogCreated"
                }
                if (alreadyHooked) return@apply

                for (index in instrs.indices.reversed()) {
                    if (instrs[index].opcode == Opcode.RETURN_OBJECT) {
                        val register = getInstruction<OneRegisterInstruction>(index).registerA
                        addInstruction(
                            index,
                            "invoke-static/range { v$register .. v$register }, " +
                                "$UNIFIED_MENUS_EXTENSION_CLASS->onBottomSheetDialogCreated(Landroid/app/Dialog;)V"
                        )
                    }
                }
            }

        // 2b. Keep the unified bottom sheet open when inline toggles (Loop video, Ambient mode,
        //     Stable volume) are tapped instead of letting YouTube auto-collapse the sheet.
        YtUnifiedMenusBottomSheetCloseFingerprint.clearMatch()
        runCatching { YtUnifiedMenusBottomSheetCloseFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.apply {
                val impl = implementation ?: return@apply
                if (impl.registerCount < 2) return@apply
                val instrs = impl.instructions.toList()
                val alreadyHooked = instrs.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == UNIFIED_MENUS_EXTENSION_CLASS
                        && ref.name == "shouldAllowBottomSheetClose"
                }
                if (alreadyHooked) return@apply

                addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $UNIFIED_MENUS_EXTENSION_CLASS->shouldAllowBottomSheetClose(Ljava/lang/Object;)Z
                        move-result v0
                        if-nez v0, :allow_close
                        return-void
                        :allow_close
                        nop
                    """
                )
            }

        // 2c. Expose BottomSheetBehavior.setState(int), setPeekHeight(int, boolean), and
        //     skipCollapsed via a patch interface so portrait edge-to-edge positioning and
        //     single-swipe dismiss work reliably even under R8.
        YtUnifiedMenusBottomSheetSetStateFingerprint.clearMatch()
        YtUnifiedMenusBottomSheetSetPeekHeightFingerprint.clearMatch()
        YtUnifiedMenusBottomSheetShouldHideFingerprint.clearMatch()
        val bsStateMatch = runCatching { YtUnifiedMenusBottomSheetSetStateFingerprint.matchOrNull() }.getOrNull()
        val bsPeekMatch = if (bsStateMatch != null) {
            runCatching { YtUnifiedMenusBottomSheetSetPeekHeightFingerprint.matchOrNull() }.getOrNull()
        } else {
            null
        }
        val bsShouldHideMatch = if (bsStateMatch != null) {
            runCatching { YtUnifiedMenusBottomSheetShouldHideFingerprint.matchOrNull() }.getOrNull()
        } else {
            null
        }
        if (bsStateMatch != null) {
            bsStateMatch.classDef.apply {
                if (!interfaces.contains(UNIFIED_MENUS_BEHAVIOR_INTERFACE)) {
                    addPatchInterface(
                        UNIFIED_MENUS_BEHAVIOR_INTERFACE,
                        "patch_setState",
                        """
                            invoke-virtual { p0, p1 }, ${bsStateMatch.originalMethod}
                            return-void
                        """
                    )
                    val peekBody = if (bsPeekMatch != null) {
                        """
                            invoke-virtual { p0, p1, p2 }, ${bsPeekMatch.originalMethod}
                            return-void
                        """
                    } else {
                        "return-void"
                    }
                    addPatchInterface(
                        UNIFIED_MENUS_BEHAVIOR_INTERFACE,
                        "patch_setPeekHeight",
                        peekBody
                    )
                    val skipCollapsedField = bsShouldHideMatch
                        ?.instructionMatches
                        ?.firstOrNull()
                        ?.let { runCatching { it.fieldReference }.getOrNull() }
                    val skipCollapsedBody = if (skipCollapsedField != null) {
                        """
                            iput-boolean p1, p0, $skipCollapsedField
                            return-void
                        """
                    } else {
                        "return-void"
                    }
                    addPatchInterface(
                        UNIFIED_MENUS_BEHAVIOR_INTERFACE,
                        "patch_setSkipCollapsed",
                        skipCollapsedBody
                    )
                }
            }
        }

        // 3. Observe YouTube's PopupWindow flyouts (landscape / tablet player settings menus).
        YtUnifiedMenusPopupWindowFlyoutFingerprint.clearMatch()
        runCatching { YtUnifiedMenusPopupWindowFlyoutFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { match ->
                match.method.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@apply
                    val alreadyHooked = instrs.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == UNIFIED_MENUS_EXTENSION_CLASS
                            && ref.name == "onPopupWindowFlyoutCreated"
                    }
                    if (alreadyHooked) return@apply

                    val idx = match.instructionMatches.last().index
                    val insn = instrs.elementAtOrNull(idx)
                    val popupRegister = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> null
                    } ?: return@apply
                    addInstruction(
                        idx,
                        "invoke-static/range { v$popupRegister .. v$popupRegister }, " +
                            "$UNIFIED_MENUS_EXTENSION_CLASS->onPopupWindowFlyoutCreated(Landroid/widget/PopupWindow;)V"
                    )
                }
            }

        // 4. Capture ElementsTapHandler instances while harvesting menus so Litho rows
        //    (Save, Report, More/Additional settings, Sleep timer, Loop, Ambient, etc.)
        //    can be triggered directly with zero view guessing.
        YtUnifiedMenusElementsTapHandlerFingerprint.clearMatch()
        YtUnifiedMenusElementsTapHandlerConstructorFingerprint.clearMatch()
        runCatching { YtUnifiedMenusElementsTapHandlerConstructorFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { match ->
                match.method.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@apply
                    val alreadyHooked = instrs.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == UNIFIED_MENUS_EXTENSION_CLASS
                            && ref.name == "onElementsTapHandlerCreated"
                    }
                    if (alreadyHooked) return@apply

                    for (index in instrs.indices.reversed()) {
                        if (instrs[index].opcode == Opcode.RETURN_VOID) {
                            addInstruction(
                                index,
                                "invoke-static/range { p0 .. p0 }, " +
                                    "$UNIFIED_MENUS_EXTENSION_CLASS->onElementsTapHandlerCreated(Ljava/lang/Object;)V"
                            )
                        }
                    }
                }
            }

        // 5. Observe CommandRouter execution for reliable command-level replay fallback.
        YtUnifiedMenusCommandRouterFragmentFingerprint.clearMatch()
        YtUnifiedMenusCommandRouterExecuteFingerprint.clearMatch()
        val activityRouterMatch = runCatching {
            YtUnifiedMenusCommandRouterExecuteFingerprint.matchOrNull()
        }.getOrNull()
        activityRouterMatch?.method?.apply {
            val instrs = implementation?.instructions?.toList() ?: return@apply
            val alreadyHooked = instrs.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                ref != null
                    && ref.definingClass == UNIFIED_MENUS_EXTENSION_CLASS
                    && ref.name == "onCommandExecuted"
            }
            if (!alreadyHooked) {
                addInstruction(
                    0,
                    "invoke-static/range { p0 .. p2 }, " +
                        "$UNIFIED_MENUS_EXTENSION_CLASS->onCommandExecuted(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/Map;)V"
                )
            }
        }

        if (activityRouterMatch != null) {
            YtUnifiedMenusAccountCommandRouterExecuteFingerprint.clearMatch()
            runCatching { YtUnifiedMenusAccountCommandRouterExecuteFingerprint.matchOrNull() }
                .getOrNull()
                ?.method
                ?.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@apply
                    val alreadyHooked = instrs.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == UNIFIED_MENUS_EXTENSION_CLASS
                            && ref.name == "onCommandExecuted"
                    }
                    if (!alreadyHooked) {
                        addInstruction(
                            0,
                            "invoke-static/range { p0 .. p2 }, " +
                                "$UNIFIED_MENUS_EXTENSION_CLASS->onCommandExecuted(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/Map;)V"
                        )
                    }
                }
        }
    }
}

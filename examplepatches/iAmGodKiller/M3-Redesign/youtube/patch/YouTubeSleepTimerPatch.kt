package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val SLEEP_TIMER_DRAWABLE_PATH = "res/drawable/morphe_yt_sleep_timer_button.xml"

private val SLEEP_TIMER_ICON_VECTOR_XML = """
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12.54,5.57 A7.5,7.5 0 1,0 18.63,15.32 A6.2,6.2 0 0,1 12.54,5.57 Z"
        android:strokeWidth="1.9"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M15.0,4.2 H20.0 L15.0,9.5 H20.0"
        android:strokeWidth="1.85"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
""".trimIndent()

private object YtSleepTimerExploderParentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "time_bar_live_label")
    )
)

private object YtSleepTimerExploderFullscreenButtonFingerprint : Fingerprint(
    classFingerprint = YtSleepTimerExploderParentFingerprint,
    filters = listOf(
        resourceLiteral(ResourceType.ID, "fullscreen_button"),
        methodCall(smali = "Landroid/view/View;->findViewById(I)Landroid/view/View;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())
    )
)

private object YtSleepTimerBottomSheetDialogFingerprint : Fingerprint(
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

private object YtSleepTimerPopupWindowFlyoutFingerprint : Fingerprint(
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

private object YtSleepTimerElementsTapHandlerFingerprint : Fingerprint(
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

private object YtSleepTimerElementsTapHandlerConstructorFingerprint : Fingerprint(
    classFingerprint = YtSleepTimerElementsTapHandlerFingerprint,
    name = "<init>"
)

private object YtSleepTimerCommandRouterFragmentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("com.google.android.apps.youtube.app.endpoint.routers.AccountScopeCommandRouterFragment")
)

private object YtSleepTimerCommandRouterExecuteFingerprint : Fingerprint(
    classFingerprint = YtSleepTimerCommandRouterFragmentFingerprint,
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

private object YtSleepTimerAccountCommandRouterExecuteFingerprint : Fingerprint(
    definingClass = { YtSleepTimerCommandRouterFragmentFingerprint.originalMethod.returnType },
    returnType = { "V" },
    parameters = {
        listOf(
            YtSleepTimerCommandRouterExecuteFingerprint.originalMethod.parameterTypes.first(),
            "Ljava/util/Map;"
        )
    }
)

private object YtSleepTimerAddOnManagerFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/youtube/addon/AddOnManager;",
    name = "registerAddOns",
    returnType = "V",
    parameters = listOf()
)

@Suppress("unused")
val sleepTimerPlayerButtonPatch = patch(
    name = "Sleep timer player button",
    description = "Adds a quick-access Sleep timer button right onto YouTube's video player overlay so you can open YouTube's native Sleep timer in one tap instead of digging through the Settings menu.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_player_screen",
            screenKey = "morphe_yt_sleep_timer_screen",
            title = "Sleep timer player button",
            summary = "Add a direct Sleep timer shortcut button to the video player overlay"
        ) {
            appendCategory(
                key = "morphe_yt_sleep_timer_main_cat",
                title = "Sleep timer button"
            ) {
                appendSwitch(
                    key = "morphe_yt_sleep_timer_enabled",
                    title = "Show Sleep timer button",
                    summary = "Add a moon-and-clock shortcut button in the player top controls bar"
                )
                appendSwitch(
                    key = "morphe_yt_sleep_timer_show_fullscreen",
                    title = "Show in fullscreen player",
                    summary = "Display the Sleep timer button while watching in fullscreen"
                )
                appendSwitch(
                    key = "morphe_yt_sleep_timer_show_inline",
                    title = "Show in portrait player",
                    summary = "Display the Sleep timer button in the portrait / inline player overlay"
                )
                appendSwitch(
                    key = "morphe_yt_sleep_timer_haptic",
                    title = "Haptic feedback",
                    summary = "Trigger haptic feedback when tapping or long-pressing the Sleep timer button"
                )
            }
            appendCategory(
                key = "morphe_yt_sleep_timer_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_sleep_timer_reset",
                    title = "Reset Sleep timer settings",
                    summary = "Restore Sleep timer button defaults"
                )
            }
        }
        val iconFile = resourceFile(SLEEP_TIMER_DRAWABLE_PATH)
        iconFile.parentFile?.mkdirs()
        iconFile.writeText(SLEEP_TIMER_ICON_VECTOR_XML)
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        // 1. Initialize activity lifecycle tracking and localized string resolution on MainActivity.onCreate.
        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$SLEEP_TIMER_EXTENSION_CLASS->onSleepTimerPatchEnabled(Landroid/app/Activity;)V"
            )
        }

        // 2. If official Morphe's AddOnManager is present, also register through AddOnApi for
        //    both modern PlayerOverlayButton and legacy bottom player controls compatibility.
        YtSleepTimerAddOnManagerFingerprint.clearMatch()
        runCatching { YtSleepTimerAddOnManagerFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.addInstruction(
                0,
                "invoke-static { }, $SLEEP_TIMER_EXTENSION_CLASS->registerMorpheAddOn()V"
            )

        // 3. Directly hook Exploder UI's fullscreen_button lookup so the button works both with
        //    official Morphe's PlayerOverlayButton and completely standalone on stock YouTube.
        YtSleepTimerExploderParentFingerprint.clearMatch()
        YtSleepTimerExploderFullscreenButtonFingerprint.clearMatch()
        runCatching { YtSleepTimerExploderFullscreenButtonFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                match.method.apply {
                    val lastMatch = match.instructionMatches.last()
                    val register = lastMatch.getInstruction<OneRegisterInstruction>().registerA
                    var insertIndex = lastMatch.index + 1
                    val instructions = implementation?.instructions?.toList()
                    while (instructions != null && insertIndex < instructions.size) {
                        val op = instructions[insertIndex].opcode
                        if (op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE) {
                            insertIndex += 1
                        } else {
                            break
                        }
                    }
                    addInstruction(
                        insertIndex,
                        "invoke-static/range { v$register .. v$register }, " +
                            "$SLEEP_TIMER_EXTENSION_CLASS->onFullscreenButtonLoaded(Landroid/view/View;)V"
                    )
                }
            }

        // 4. Observe YouTube's BaseBottomSheetDialogFragment dialogs (portrait flyouts).
        YtSleepTimerBottomSheetDialogFingerprint.clearMatch()
        runCatching { YtSleepTimerBottomSheetDialogFingerprint.matchOrNull() }
            .getOrNull()
            ?.method
            ?.apply {
                val instrs = implementation?.instructions?.toList() ?: return@apply
                for (index in instrs.indices.reversed()) {
                    if (instrs[index].opcode == Opcode.RETURN_OBJECT) {
                        val register = getInstruction<OneRegisterInstruction>(index).registerA
                        addInstruction(
                            index,
                            "invoke-static/range { v$register .. v$register }, " +
                                "$SLEEP_TIMER_EXTENSION_CLASS->onBottomSheetDialogCreated(Landroid/app/Dialog;)V"
                        )
                    }
                }
            }

        // 5. Observe YouTube's PopupWindow flyouts (landscape / tablet player settings menus).
        YtSleepTimerPopupWindowFlyoutFingerprint.clearMatch()
        runCatching { YtSleepTimerPopupWindowFlyoutFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { match ->
                match.method.apply {
                    val idx = match.instructionMatches.last().index
                    val insn = implementation?.instructions?.elementAtOrNull(idx)
                    val popupRegister = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> null
                    } ?: return@apply
                    addInstruction(
                        idx,
                        "invoke-static/range { v$popupRegister .. v$popupRegister }, " +
                            "$SLEEP_TIMER_EXTENSION_CLASS->onPopupWindowFlyoutCreated(Landroid/widget/PopupWindow;)V"
                    )
                }
            }

        // 6. Hook Elements tap handler construction so YouTube's native sleep_timer_sheet_content
        //    (and Additional settings submenu) tap handlers can be invoked directly with zero view guessing.
        YtSleepTimerElementsTapHandlerFingerprint.clearMatch()
        YtSleepTimerElementsTapHandlerConstructorFingerprint.clearMatch()
        runCatching { YtSleepTimerElementsTapHandlerConstructorFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { match ->
                match.method.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@apply
                    for (index in instrs.indices.reversed()) {
                        if (instrs[index].opcode == Opcode.RETURN_VOID) {
                            addInstruction(
                                index,
                                "invoke-static/range { p0 .. p0 }, " +
                                    "$SLEEP_TIMER_EXTENSION_CLASS->onElementsTapHandlerCreated(Ljava/lang/Object;)V"
                            )
                        }
                    }
                }
            }

        // 7. Capture YouTube's native sleep_timer Command on CommandRouter as an additional instant-launch path.
        YtSleepTimerCommandRouterFragmentFingerprint.clearMatch()
        YtSleepTimerCommandRouterExecuteFingerprint.clearMatch()
        val activityRouterMatch = runCatching {
            YtSleepTimerCommandRouterExecuteFingerprint.matchOrNull()
        }.getOrNull()
        activityRouterMatch?.method?.addInstruction(
            0,
            "invoke-static/range { p0 .. p2 }, " +
                "$SLEEP_TIMER_EXTENSION_CLASS->onCommandExecuted(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/Map;)V"
        )

        if (activityRouterMatch != null) {
            YtSleepTimerAccountCommandRouterExecuteFingerprint.clearMatch()
            runCatching { YtSleepTimerAccountCommandRouterExecuteFingerprint.matchOrNull() }
                .getOrNull()
                ?.method
                ?.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p2 }, " +
                        "$SLEEP_TIMER_EXTENSION_CLASS->onCommandExecuted(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/Map;)V"
                )
        }
    }
}

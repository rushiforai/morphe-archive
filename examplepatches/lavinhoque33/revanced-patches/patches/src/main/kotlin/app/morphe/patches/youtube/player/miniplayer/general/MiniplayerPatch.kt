/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-04
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.player.miniplayer.general

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.checkCast
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.youtube.utils.playertype.PlayerTypeEnumFingerprint
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.playservice.is_21_30_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_41_or_greater
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.PLAYER_PATH
import app.morphe.patches.youtube.utils.patch.PatchList.MINIPLAYER
import app.morphe.patches.youtube.utils.playservice.is_19_15_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_17_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_23_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_25_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_26_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_29_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_34_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_36_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_43_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_03_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_05_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_31_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_37_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_04_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_17_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_29_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_32_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_39_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerClose
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerExpand
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerForwardButton
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerOverlayActionButton
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerRewindButton
import app.morphe.patches.youtube.utils.resourceid.scrimOverlay
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.resourceid.ytOutlinePictureInPictureWhite
import app.morphe.patches.youtube.utils.resourceid.ytOutlineXWhite
import app.morphe.patches.youtube.utils.seekbarFingerprint
import app.morphe.patches.youtube.utils.seekbarOnDrawFingerprint
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.ResourceUtils.getContext
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.fingerprint.injectLiteralInstructionBooleanCall
import app.morphe.util.fingerprint.matchOrNull
import app.morphe.util.insertLiteralOverride
import app.morphe.util.fingerprint.resolvable
import app.morphe.util.Utils.printWarn
import app.morphe.util.asSequence
import app.morphe.util.getWalkerMethod
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.util.MethodUtil
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$PLAYER_PATH/MiniplayerPatch;"

private const val MINIMAL_EXTENSION_CLASS_DESCRIPTOR =
    "$PLAYER_PATH/MinimalMiniplayerPatch;"

private const val MINIMAL_BOUNDS_INTERFACE_DESCRIPTOR =
    $$"$$PLAYER_PATH/MinimalMiniplayerPatch$MiniplayerBoundsController;"

private const val FLOATING_EXTENSION_CLASS_DESCRIPTOR =
    "$PLAYER_PATH/FloatingMiniplayerPatch;"

private const val CORNER_CONTROLLER_INTERFACE_DESCRIPTOR =
    $$"$$PLAYER_PATH/FloatingMiniplayerPatch$MiniplayerCornerController;"

private const val RECT_DESCRIPTOR = "Landroid/graphics/Rect;"

private const val LEGACY_OVERLAY_BUTTON =
    "app.morphe.extension.youtube.patches.player.LegacyMiniplayerOverlayButton"

private fun ResourcePatchContext.installLegacyOverlayButtons(): Boolean {
    val layout = "res/layout/floaty_bar_controls.xml"
    if (!get(layout).isFile) return false

    document(layout).use { bar ->
        val buttons = listOf("floaty_close_button", "floaty_play_pause_button").map { id ->
            bar.getElementsByTagName("ImageView").asSequence().filterIsInstance<Element>().singleOrNull {
                it.getAttribute("android:id").substringAfter('/') == id
            } ?: return false
        }

        for (button in buttons) {
            bar.renameNode(button, null, LEGACY_OVERLAY_BUTTON)
        }
    }

    return true
}

/**
 * The index of the call that sets the visibility of the minimal miniplayer container of the watch layout,
 * which is the static call taking the container view and whether it is shown. -1 in any other method.
 */
private fun Method.indexOfContainerVisibilityCall(containerField: FieldReference): Int {
    if (returnType != "V" || parameterTypes.isNotEmpty()) return -1

    val instructions = implementation?.instructions?.toList() ?: return -1
    val viewSetter = listOf("Landroid/view/View;", "Z")

    for (fieldIndex in 0 until instructions.size - 2) {
        if (instructions[fieldIndex].opcode != Opcode.IGET_OBJECT ||
            instructions[fieldIndex].getReference<FieldReference>() != containerField
        ) continue

        val view = instructions[fieldIndex + 1]
        if (view.opcode != Opcode.IGET_OBJECT ||
            view.getReference<FieldReference>()?.type != "Landroid/view/View;"
        ) continue

        val callRange = fieldIndex + 2..minOf(fieldIndex + 11, instructions.lastIndex)
        val callIndex = callRange.firstOrNull { index ->
            val call = instructions[index]
            call.opcode == Opcode.INVOKE_STATIC && call.getReference<MethodReference>()?.let {
                it.parameterTypes == viewSetter && it.returnType == "V"
            } == true
        }
        if (callIndex != null) return callIndex
    }

    return -1
}

context(_: BytecodePatchContext)
private fun installDefaultMiniplayerTouchObserver(): Boolean {
    val watchLayout = NextGenWatchLayoutOnInterceptTouchEventFingerprint.classDef
    val parent = watchLayout.superclass ?: return false
    val motionEvent = "Landroid/view/MotionEvent;"
    val dispatch = watchLayout.methods.firstOrNull {
        it.name == "dispatchTouchEvent" && it.parameterTypes == listOf(motionEvent) && it.returnType == "Z"
    }
    val observe = "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->" +
            "onDefaultMiniplayerTouch(Landroid/view/View;$motionEvent)V"

    if (dispatch != null) {
        dispatch.addInstruction(0, observe)
    } else {
        // Observe the complete stream even after the stock layout intercepts a touch sequence.
        watchLayout.methods.add(
            ImmutableMethod(
                watchLayout.type,
                "dispatchTouchEvent",
                listOf(ImmutableMethodParameter(motionEvent, null, "event")),
                "Z",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        $observe
                        invoke-super { p0, p1 }, $parent->dispatchTouchEvent($motionEvent)Z
                        move-result v0
                        return v0
                    """,
                )
            },
        )
    }

    return true
}

private fun MutableClass.addPatchMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    registerCount: Int,
    smali: String,
) {
    methods.add(
        ImmutableMethod(
            type,
            name,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(registerCount),
        ).toMutable().apply {
            addInstructions(0, smali)
        },
    )
}

/**
 * Lets the extension read the rect the floating miniplayer has now and the rect of each corner, by adding
 * the corner controller interface to the stock controller. The corner index is the ordinal of its corner enum.
 */
private fun Match.addCornerControllerInterface(currentRect: FieldReference) {
    val cornerRectMethod = instructionMatches.first().methodReference
    val cornerType = cornerRectMethod.parameterTypes.single()

    classDef.apply {
        interfaces.add(CORNER_CONTROLLER_INTERFACE_DESCRIPTOR)

        addPatchMethod(
            "patch_getMiniplayerRect",
            emptyList(),
            RECT_DESCRIPTOR,
            registerCount = 2,
            """
                iget-object v0, p0, $currentRect
                return-object v0
            """
        )

        addPatchMethod(
            "patch_getCornerRect",
            listOf("I"),
            RECT_DESCRIPTOR,
            registerCount = 3,
            """
                invoke-static { }, $cornerType->values()[$cornerType
                move-result-object v0
                aget-object v0, v0, p1
                invoke-virtual { p0, v0 }, $cornerRectMethod
                move-result-object v0
                return-object v0
            """
        )
    }
}

/**
 * Passes the rect a stock method of the floating miniplayer controller has just produced to the extension,
 * which may move it, together with the controller (p0 of the stock method).
 */
private fun MutableMethod.hookCornerControllerRect(index: Int, extensionMethod: String) {
    val rectRegister = getInstruction<OneRegisterInstruction>(index).registerA

    addInstruction(
        index + 1,
        "invoke-static { p0, v$rectRegister }, $FLOATING_EXTENSION_CLASS_DESCRIPTOR->" +
                "$extensionMethod($CORNER_CONTROLLER_INTERFACE_DESCRIPTOR$RECT_DESCRIPTOR)V"
    )
}

private fun Instruction.isCallTo(target: Method) = getReference<MethodReference>()?.let {
    it.definingClass == target.definingClass && MethodUtil.methodSignaturesMatch(it, target)
} == true

private fun Method.hasCallTo(target: Method) = indexOfFirstInstruction { isCallTo(target) } >= 0

/**
 * Finds where the stock controller moves the miniplayer to the corner it was dropped at.
 *
 * One method of the controller calls the snap method, to move to the corner chosen by the controller.
 * The TalkBack action that names a corner also reaches it, from another class. Inside the controller
 * only the method that runs after a drop calls it, so a call from there is a drop and not that action.
 *
 * @return The method that runs after a drop and the index of its call, or null if there is not exactly one.
 */
private fun Match.findDropMove(): Pair<MutableMethod, Int>? {
    val moveToCorner = classDef.methods.singleOrNull { it.hasCallTo(method) } ?: return null
    val drop = classDef.methods.singleOrNull { it.hasCallTo(moveToCorner) } ?: return null
    val callIndex = drop.indexOfFirstInstruction { isCallTo(moveToCorner) }

    return drop to callIndex
}

/**
 * Snaps the floating miniplayer to the nearest side instead of the nearest corner, and keeps its position
 * while the navigation bar hides or shows. Both only change the corner rect the stock controller is moving
 * the miniplayer to, so dragging, offscreen peeking, resizing and rotation stay with the stock code.
 * The snap applies to a drop and a fling, and not to the TalkBack action that names a corner.
 *
 * Every seam of a feature is found before anything is changed, so a version that lacks one keeps the stock
 * behavior of that feature and the preference is not shown.
 *
 * @return The preferences of the features that were applied.
 */
context(_: BytecodePatchContext)
private fun installFloatingMiniplayerMotion(): List<String> {
    val currentRect = MiniplayerOffscreenHandlerFingerprint.matchOrNull()
        ?.instructionMatches?.first()?.fieldReference
    val snapToCorner = MiniplayerSnapToCornerFingerprint.matchOrNull()
        ?: MiniplayerSnapToCornerModernFingerprint.matchOrNull()

    if (currentRect == null || snapToCorner == null) {
        printWarn(
            "\"Snap to nearest side\" and \"Stop auto-move on scroll\" are unavailable: " +
                    "the controller of the floating miniplayer was not found."
        )
        return emptyList()
    }

    val fling = MiniplayerFlingFingerprint.matchOrNull()
    val dropMove = snapToCorner.findDropMove()
    val layout = MiniplayerLayoutFingerprint.matchOrNull()
    val bottomBar = MiniplayerBottomBarChangeFingerprint.matchOrNull()

    val snapAvailable = fling != null && dropMove != null
    val scrollAvailable = layout != null && bottomBar != null

    if (!snapAvailable) {
        printWarn("\"Snap to nearest side\" is unavailable: the drop or fling of the miniplayer was not found.")
    }
    if (!scrollAvailable) {
        printWarn("\"Stop auto-move on scroll\" is unavailable: the layout of the miniplayer was not found.")
    }
    if (!snapAvailable && !scrollAvailable) return emptyList()

    snapToCorner.addCornerControllerInterface(currentRect)

    val preferences = mutableListOf<String>()

    if (fling != null && dropMove != null) {
        // The rect of the corner the miniplayer is about to move to, after a drop or a fling.
        snapToCorner.method.hookCornerControllerRect(snapToCorner.instructionMatches[1].index, "snapToSide")

        // Tells the extension the corner is being chosen by a drop, and not by an action that names the corner.
        val (drop, moveToCornerIndex) = dropMove
        drop.addInstructionsAtControlFlowLabel(
            moveToCornerIndex,
            "invoke-static { }, $FLOATING_EXTENSION_CLASS_DESCRIPTOR->startDrop()V"
        )

        // The horizontal velocity of the fling is the second to last parameter, and is dropped when
        // no snap follows. The vertical velocity is the last one, which is not used as the height is kept.
        fling.method.apply {
            findInstructionIndicesReversedOrThrow {
                opcode == Opcode.RETURN || opcode == Opcode.RETURN_VOID
            }.forEach { index ->
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static { }, $FLOATING_EXTENSION_CLASS_DESCRIPTOR->clearFlingVelocity()V"
                )
            }

            val velocityXParameter = parameterTypes.size - 1
            addInstruction(
                0,
                "invoke-static/range { p$velocityXParameter .. p$velocityXParameter }, " +
                        "$FLOATING_EXTENSION_CLASS_DESCRIPTOR->setFlingVelocity(F)V"
            )
        }

        preferences += "SETTINGS: MINIPLAYER_SNAP_TO_SIDES"
    }

    if (layout != null && bottomBar != null) {
        layout.method.hookCornerControllerRect(layout.instructionMatches[1].index, "keepPositionOnLayout")

        // The stock method has a path for each state of a feature flag, and each one ends with the corner rect.
        bottomBar.method.apply {
            findInstructionIndicesReversedOrThrow(checkCast(RECT_DESCRIPTOR)).forEach { index ->
                hookCornerControllerRect(index, "keepPositionOnBottomBarChange")
            }
        }

        preferences += "SETTINGS: MINIPLAYER_STOP_AUTO_MOVE_ON_SCROLL"
    }

    return preferences
}

// YT uses "Miniplayer" without a space between 'mini' and 'player: https://support.google.com/youtube/answer/9162927.
@Suppress("unused", "DEPRECATION")
val miniplayerPatch = bytecodePatch(
    MINIPLAYER.title,
    MINIPLAYER.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedResourceIdPatch,
        settingsPatch,
        playerTypeHookPatch,
        versionCheckPatch,
    )

    execute {

        var settingArray = arrayOf(
            "PREFERENCE_SCREEN: PLAYER",
            "SETTINGS: MINIPLAYER_COMPONENTS"
        )

        fun Method.findReturnIndicesReversed() =
            findInstructionIndicesReversedOrThrow(Opcode.RETURN)

        fun MutableMethod.insertBooleanOverride(index: Int, methodName: String) {
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            addInstructions(
                index,
                """
                invoke-static {v$register}, $EXTENSION_CLASS_DESCRIPTOR->$methodName(Z)Z
                move-result v$register
                """
            )
        }

        /**
         * Adds an override to force legacy tablet miniplayer to be used or not used.
         */
        fun MutableMethod.insertLegacyTabletMiniplayerOverride(index: Int) {
            insertBooleanOverride(index, "getLegacyTabletMiniplayerOverride")
        }

        /**
         * Adds an override to force modern miniplayer to be used or not used.
         */
        fun MutableMethod.insertModernMiniplayerOverride(index: Int) {
            insertBooleanOverride(index, "getModernMiniplayerOverride")
        }

        /**
         * Adds an override to specify which modern miniplayer is used.
         */
        fun MutableMethod.insertModernMiniplayerTypeOverride(iPutIndex: Int) {
            val register = getInstruction<TwoRegisterInstruction>(iPutIndex).registerA

            addInstructionsAtControlFlowLabel(
                iPutIndex,
                """
                    invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->getModernMiniplayerOverrideType(I)I
                    move-result v$register
                """,
            )
        }

        /** Preserves the inlined and removed feature-flag fallback for newer targets. */
        fun Fingerprint.insertMiniplayerFeatureFlagOverride(literal: Long, descriptor: String) =
            ("Miniplayer feature flag $literal" to this).injectLiteralInstructionBooleanCall(literal, descriptor)

        // Modern mini player is only present and functional in 19.15+.
        // Resource is not present in older versions. Using it to determine, if patching an old version.
        val isPatchingOldVersion = !is_19_15_or_greater

        // From 19.15 to 19.16 using mixed up drawables for tablet modern.
        val shouldFixMixedUpDrawables = ytOutlineXWhite > 0 && ytOutlinePictureInPictureWhite > 0

        // From 19.15 to 19.34 swipe to dismiss miniplayer is not working.
        val shouldFixSwipeToDismiss = is_19_15_or_greater && !is_19_34_or_greater

        // region Enable tablet miniplayer

        // Parts of the YT code is removed in 20.37+ and the legacy player no longer works.
        if (!is_20_37_or_greater) {
            miniplayerOverrideNoContextFingerprint.method.apply {
                findReturnIndicesReversed().forEach { index ->
                    insertLegacyTabletMiniplayerOverride(
                        index
                    )
                }
            }

            // endregion

            // region Legacy tablet Miniplayer hooks

            miniplayerOverrideFingerprint.match().let {
                it.method.apply {
                    val stringIndex = it.instructionMatches.first().index
                    val walkerIndex = indexOfFirstInstructionOrThrow(stringIndex) {
                        val reference = getReference<MethodReference>()
                        reference?.returnType == "Z" &&
                                reference.parameterTypes.size == 1 &&
                                reference.parameterTypes.firstOrNull() == "Landroid/content/Context;"
                    }
                    val walkerMethod = getWalkerMethod(walkerIndex)

                    walkerMethod.apply {
                        findReturnIndicesReversed().forEach { index ->
                            insertLegacyTabletMiniplayerOverride(
                                index
                            )
                        }
                    }
                }
            }

            miniplayerResponseModelSizeCheckFingerprint.match().let {
                it.method.insertLegacyTabletMiniplayerOverride(it.instructionMatches.last().index)
            }
        }

        if (isPatchingOldVersion) {
            settingArray += "SETTINGS: MINIPLAYER_TYPE_19_14"
            addPreference(settingArray, MINIPLAYER)

            // Return here, as patch below is only intended for new versions of the app.
            return@execute
        }

        // endregion

        // region Enable modern miniplayer

        // 21.39: the modern miniplayer is always on and its config constructor (literal 45623000) with all the
        // miniplayer feature flags was removed, so the flag/type overrides have nothing to hook.
        // The settings that depended on the config class are hooked elsewhere below (or not shown) on 21.39.
        val hasModernConstructor = miniplayerModernConstructorFingerprint.methodOrNull != null

        if (hasModernConstructor) miniplayerModernConstructorFingerprint.classDef.methods.forEach {
            it.apply {
                if (AccessFlags.CONSTRUCTOR.isSet(accessFlags)) {
                    val iPutIndex = indexOfFirstInstructionOrThrow {
                        this.opcode == Opcode.IPUT &&
                                this.getReference<FieldReference>()?.type == "I"
                    }

                    insertModernMiniplayerTypeOverride(iPutIndex)
                } else {
                    findReturnIndicesReversed().forEach { index ->
                        insertModernMiniplayerOverride(
                            index
                        )
                    }
                }
            }
        }

        if (is_19_23_or_greater && hasModernConstructor) {
            miniplayerModernConstructorFingerprint.insertMiniplayerFeatureFlagOverride(
                MINIPLAYER_DRAG_DROP_FEATURE_KEY,
                "$EXTENSION_CLASS_DESCRIPTOR->getMiniplayerDragAndDrop(Z)Z"
            )
            settingArray += "SETTINGS: MINIPLAYER_DRAG_AND_DROP"
        } else if (is_19_23_or_greater) {
            // 21.39: the drag and drop flag is gone, the drag recogniser is always registered.
            // Disable it by consuming no touch events at the start of its touch handler.
            val dragMatch = runCatching { MiniplayerDragRecognizerFingerprint.match() }.getOrNull()
            if (dragMatch == null) {
                printWarn("\"Enable drag and drop\" is not supported in this version. Use YouTube versions up to 21.39.")
            } else {
                dragMatch.method.addInstructionsWithLabels(
                    0,
                    """
                        const/4 v0, 0x1
                        invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->getMiniplayerDragAndDrop(Z)Z
                        move-result v0
                        if-nez v0, :miniplayer_drag_enabled
                        const/4 v0, 0x0
                        return v0
                        :miniplayer_drag_enabled
                        nop
                    """
                )
                settingArray += "SETTINGS: MINIPLAYER_DRAG_AND_DROP"
            }
        }

        if (is_19_25_or_greater) {
            if (hasModernConstructor) {
                miniplayerModernConstructorFingerprint.insertMiniplayerFeatureFlagOverride(
                    MINIPLAYER_MODERN_FEATURE_LEGACY_KEY,
                    "$EXTENSION_CLASS_DESCRIPTOR->getModernMiniplayerOverride(Z)Z"
                )

                miniplayerModernConstructorFingerprint.insertMiniplayerFeatureFlagOverride(
                    MINIPLAYER_MODERN_FEATURE_KEY,
                    "$EXTENSION_CLASS_DESCRIPTOR->getModernFeatureFlagsActiveOverride(Z)Z"
                )

                miniplayerModernConstructorFingerprint.insertMiniplayerFeatureFlagOverride(
                    MINIPLAYER_DOUBLE_TAP_FEATURE_KEY,
                    "$EXTENSION_CLASS_DESCRIPTOR->getMiniplayerDoubleTapAction(Z)Z"
                )
            }

            if (!is_19_29_or_greater) {
                settingArray += "SETTINGS: MINIPLAYER_DOUBLE_TAP_ACTION"
            }
        }

        if (is_19_26_or_greater) {
            if (!is_21_32_or_greater) {
                miniplayerModernConstructorFingerprint.method.apply {
                    val literalIndex = indexOfFirstLiteralInstructionOrThrow(
                        MINIPLAYER_INITIAL_SIZE_FEATURE_KEY,
                    )
                    val targetIndex = indexOfFirstInstructionOrThrow(literalIndex, Opcode.LONG_TO_INT)
                    val register = getInstruction<OneRegisterInstruction>(targetIndex).registerA

                    addInstructions(
                        targetIndex + 1,
                        """
                            invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->getMiniplayerDefaultSize(I)I
                            move-result v$register
                            """,
                    )
                }

                // Override a minimum size constant.
                if (is_21_04_or_greater) {
                    ModernMiniplayerMinimumSizeFingerprint.method.apply {
                        val index = ModernMiniplayerMinimumSizeFingerprint.instructionMatches[1].index
                        val register = getInstruction<OneRegisterInstruction>(index).registerA

                        // Smaller sizes can be used, but the miniplayer will always start in size 170 if set any smaller.
                        // The 170 initial limit probably could be patched to allow even smaller initial sizes,
                        // but 170 is already half the horizontal space and smaller does not seem useful.
                        replaceInstruction(index, "const/16 v$register, 170")
                    }
                } else miniplayerMinimumSizeFingerprint.method.apply {
                    val index = indexOfFirstInstructionOrThrow {
                        opcode == Opcode.CONST_16 &&
                                (this as NarrowLiteralInstruction).narrowLiteral == 192
                    }
                    val register = getInstruction<OneRegisterInstruction>(index).registerA

                    // Smaller sizes can be used, but the miniplayer will always start in size 170 if set any smaller.
                    // The 170 initial limit probably could be patched to allow even smaller initial sizes,
                    // but 170 is already half the horizontal space and smaller does not seem useful.
                    replaceInstruction(index, "const/16 v$register, 170")
                }

                settingArray += "SETTINGS: MINIPLAYER_WIDTH_DIP"
            } else if (!hasModernConstructor) {
                // 21.39: the miniplayer config class holding the initial size flag is gone, so the default
                // size is hooked in the bounds controller constructor. The same const register is reused for the
                // minimum size (first DisplayMetrics call) and the initial width (second DisplayMetrics call),
                // so the minimum is lowered to 170 and 192 is reloaded for the initial width, which is then overridden.
                val sizeMatch = runCatching { ModernMiniplayerMinimumSizeFingerprint.match() }.getOrNull()
                if (sizeMatch == null) {
                    printWarn("\"Initial size\" is not supported in this version. Use YouTube versions up to 21.39.")
                } else sizeMatch.method.apply {
                    val minimumIndex = sizeMatch.instructionMatches[1].index
                    val register = getInstruction<OneRegisterInstruction>(minimumIndex).registerA
                    val minimumCallIndex = indexOfFirstInstruction(minimumIndex + 1, Opcode.INVOKE_STATIC)

                    if (minimumCallIndex >= 0) {
                        val initialCallIndex = indexOfFirstInstructionOrThrow(
                            minimumCallIndex + 1, Opcode.INVOKE_STATIC
                        )

                        replaceInstruction(minimumIndex, "const/16 v$register, 170")

                        addInstructions(
                            initialCallIndex,
                            """
                                const/16 v$register, 192
                                invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->getMiniplayerDefaultSize(I)I
                                move-result v$register
                            """
                        )
                    } else {
                        // 21.45+ inlines both dp conversions and shares the float width constant.
                        val minimumMultiplyIndex = indexOfFirstInstructionOrThrow(
                            minimumIndex + 1, Opcode.MUL_FLOAT_2ADDR
                        )
                        val initialMultiplyIndex = indexOfFirstInstructionOrThrow(
                            minimumMultiplyIndex + 1, Opcode.MUL_FLOAT_2ADDR
                        )

                        replaceInstruction(minimumIndex, "const v$register, ${170.0f.toRawBits()}")

                        addInstructions(
                            initialMultiplyIndex,
                            """
                                const/16 v$register, 192
                                invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->getMiniplayerDefaultSize(I)I
                                move-result v$register
                                int-to-float v$register, v$register
                            """
                        )
                    }

                    settingArray += "SETTINGS: MINIPLAYER_WIDTH_DIP"
                }
            }

            settingArray += "SETTINGS: MINIPLAYER_OVERLAY_BUTTONS_19_26"
        } else {
            settingArray += "SETTINGS: MINIPLAYER_OVERLAY_BUTTONS_19_25"
            settingArray += "SETTINGS: MINIPLAYER_REWIND_FORWARD"
        }

        if (is_19_36_or_greater && hasModernConstructor) {
            miniplayerModernConstructorFingerprint.insertMiniplayerFeatureFlagOverride(
                MINIPLAYER_ROUNDED_CORNERS_FEATURE_KEY,
                "$EXTENSION_CLASS_DESCRIPTOR->getRoundedCorners(Z)Z"
            )

            settingArray += "SETTINGS: MINIPLAYER_ROUNDED_CORNERS"
        } else if (is_19_36_or_greater) {
            // 21.39: the rounded corners flag is gone. The outline provider is chosen in a method of the
            // corner applier class, so the non-rounded provider is used when the setting is off.
            val roundedMatch = if (is_21_41_or_greater) {
                MiniplayerRoundedCornersModernFingerprint.matchOrNull()
            } else {
                MiniplayerRoundedCornersFingerprint.matchOrNull()
            }
            if (roundedMatch == null) {
                printWarn("\"Enable rounded corners\" is not supported in this version. Use YouTube versions up to 21.39.")
            } else {
                val outlineIndex = roundedMatch.instructionMatches[1].index
                // The static non-rounded provider (view background outline) field has an obfuscated name.
                val defaultOutlineField = roundedMatch.method.let { method ->
                    method.getInstruction(
                        method.indexOfFirstInstructionOrThrow {
                            opcode == Opcode.SGET_OBJECT &&
                                    getReference<FieldReference>()?.type == "Landroid/view/ViewOutlineProvider;"
                        }
                    ).getReference<FieldReference>()!!
                }
                roundedMatch.method.addInstructionsAtControlFlowLabel(
                    outlineIndex,
                    """
                        const/4 v0, 0x1
                        invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->getRoundedCorners(Z)Z
                        move-result v0
                        if-nez v0, :miniplayer_rounded_corners
                        const/4 v0, 0x0
                        invoke-virtual { p1, v0 }, Landroid/view/View;->setClipToOutline(Z)V
                        sget-object p0, $defaultOutlineField
                        :miniplayer_rounded_corners
                        nop
                    """
                )
                settingArray += "SETTINGS: MINIPLAYER_ROUNDED_CORNERS"
            }
        }

        // The search results page uses its own flag, so going back to it shows the miniplayer.
        if (is_20_05_or_greater) SearchMiniplayerOnCloseHandlerFingerprint.matchAllOrNull()?.forEach {
            it.method.insertLiteralOverride(
                MINIPLAYER_DISABLED_SEARCH_FEATURE_KEY,
                "$EXTENSION_CLASS_DESCRIPTOR->getMiniplayerOnCloseHandler(Z)Z"
            )
        }

        if (is_20_05_or_greater) {
            miniplayerOnCloseHandlerFingerprint.insertMiniplayerFeatureFlagOverride(
                MINIPLAYER_DISABLED_FEATURE_KEY,
                "$EXTENSION_CLASS_DESCRIPTOR->getMiniplayerOnCloseHandler(Z)Z"
            )

            if (hasModernConstructor) {
                miniplayerModernConstructorFingerprint.insertMiniplayerFeatureFlagOverride(
                    MINIPLAYER_HORIZONTAL_DRAG_FEATURE_KEY,
                    "$EXTENSION_CLASS_DESCRIPTOR->getHorizontalDrag(Z)Z"
                )
            }

            val horizontalDragPlaybackCallbackClass = MiniplayerHorizontalDragPlaybackFingerprint
                .instructionMatches[2].instruction.getReference<MethodReference>()!!.definingClass

            Fingerprint(
                definingClass = horizontalDragPlaybackCallbackClass,
                name = "onAnimationEnd",
            ).method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->pausePlaybackWithHorizontalDrag()Z
                    move-result v0
                    if-eqz v0, :pause_playback_with_horizontal_drag
                    return-void
                    :pause_playback_with_horizontal_drag
                    nop
                """
            )

            MiniplayerHorizontalRepositionFingerprint.method.apply {
                val previousRectParamFieldAccess = MiniplayerRectDragFieldsNameFingerprint
                    .instructionMatches[1].fieldReference

                addInstructions(
                    0,
                    """
                    iget-object v0, p0, $previousRectParamFieldAccess
                    invoke-static { p1, v0 }, $EXTENSION_CLASS_DESCRIPTOR->blockOffscreenMiniplayerHorizontalReposition(Landroid/graphics/Rect;Landroid/graphics/Rect;)Landroid/graphics/Rect;
                    move-result-object p1
                    """
                )
            }

            // the horizontal drag flag is gone in 21.39 and YouTube's
            // built-in behaviour is on, so this hook is the only switch, and is always applied.
            MiniplayerOffscreenHandlerFingerprint.let {
                it.method.apply {
                    val index = it.instructionMatches.last().index
                    val register = findFreeRegister(index + 1)

                    addInstructionsWithLabels(
                        index + 1,
                        """
                            invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->getHorizontalDrag()Z
                            move-result v$register
                            if-eqz v$register, :disable_offscreen_handler
                            return-void
                            :disable_offscreen_handler
                            nop
                        """
                    )
                }
            }

            val layout = Fingerprint(
                definingClass = "Lcom/google/android/apps/youtube/app/watch/nextgenwatch/ui/NextGenWatchLayout;",
                name = "onLayout",
                parameters = listOf("Z", "I", "I", "I", "I"),
                returnType = "V",
            ).methodOrNull
            if (layout != null && hasResourceId(ResourceType.ID, "miniplayer_chevron_container")) {
                layout.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, " +
                        "Lapp/morphe/extension/youtube/patches/MiniplayerTabGlassPatch;->" +
                        "onWatchLayout(Landroid/view/ViewGroup;)V"
                )
                settingArray += "PREFERENCE_SCREEN: GENERAL"
                settingArray += "SETTINGS: MINIPLAYER_TAB_GLASS"
            } else {
                printWarn("Glass hidden miniplayer tab: the layout or chevron was not found; keeping the stock tab.")
            }
            NextGenWatchLayoutOnInterceptTouchEventFingerprint.method.addInstruction(
                0,
                "invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->" +
                        "enableOffScreenMiniplayerButtonPressed(Landroid/view/MotionEvent;)V"
            )

            // 21.39 has no miniplayer config constructor, so the
            // maximize animation flag is gone, but horizontal drag is controlled by the offscreen handler hook above.
            if (hasModernConstructor) {
                miniplayerModernConstructorFingerprint.insertMiniplayerFeatureFlagOverride(
                    MINIPLAYER_ANIMATED_EXPAND_FEATURE_KEY,
                    "$EXTENSION_CLASS_DESCRIPTOR->getMaximizeAnimation(Z)Z"
                )
            }

            // 21.30+ has no miniplayer config constructor, so the maximize animation is forced on
            // in the method that starts it. It is only on with horizontal drag.
            if (!hasModernConstructor && is_21_30_or_greater) {
                try {
                    MiniplayerAnimatedExpandFingerprint.let {
                        it.method.apply {
                            val insertIndex = it.instructionMatches.first().index
                            val labelIndex = it.instructionMatches.last().index
                            val free = findFreeRegister(insertIndex)

                            addInstructionsAtControlFlowLabel(
                                insertIndex,
                                """
                                    invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->getMaximizeAnimation()Z
                                    move-result v$free
                                    if-eqz v$free, :get_maximize_animation
                                """,
                                ExternalLabel("get_maximize_animation", getInstruction(labelIndex))
                            )
                        }
                    }
                } catch (_: Exception) {
                    printWarn("Maximize animation of the miniplayer not found, it is left unchanged.")
                }
            }

            // while the player is maximized, the home is laid out below the
            // status bar instead of behind it. The home is laid out again when the minimize animation ends, and
            // the feed is black until it is drawn again. Keep the layout of the minimized player instead.
            if (is_21_30_or_greater) {
                try {
                    getTopBarBehindStatusBarFingerprint(PlayerTypeEnumFingerprint.originalClassDef.type).let {
                        it.method.apply {
                            listOf(it.instructionMatches[1].index, it.instructionMatches[3].index)
                                .sortedDescending().forEach { index ->
                                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                                    addInstruction(index + 1, "const/16 v$register, 0x0")
                                }
                        }
                    }
                } catch (_: Exception) {
                    printWarn("Top bar layout of the minimize animation not found, it is left unchanged.")
                }
            }

            settingArray += "SETTINGS: MINIPLAYER_HORIZONTAL_DRAG"
            settingArray += "SETTINGS: MINIPLAYER_DISABLE_HORIZONTAL_DRAG_PLAYBACK"
            settingArray += "SETTINGS: MINIPLAYER_DISABLE_HORIZONTAL_REPOSITION"
        }

        // region Snap to sides and stop auto-move on scroll.

        // Must run before the minimal miniplayer region, which adds a method to the same controller class.
        settingArray += installFloatingMiniplayerMotion()

        // endregion

        settingArray += if (is_21_29_or_greater) {
            "SETTINGS: MINIPLAYER_TYPE_21_29"
        } else if (is_20_37_or_greater) {
            "SETTINGS: MINIPLAYER_TYPE_20_37"
        } else if (is_20_03_or_greater) {
            "SETTINGS: MINIPLAYER_TYPE_20_03"
        } else if (is_19_43_or_greater) {
            "SETTINGS: MINIPLAYER_TYPE_19_43"
        } else {
            "SETTINGS: MINIPLAYER_TYPE_19_16"
        }

        // endregion

        // region Fix 19.16 using mixed up drawables for tablet modern
        // YT fixed this mistake in 19.17.
        // Fix this, by swapping the drawable resource values with each other.
        if (shouldFixMixedUpDrawables) {
            miniplayerModernExpandCloseDrawablesFingerprint.method.apply {
                listOf(
                    ytOutlinePictureInPictureWhite to ytOutlineXWhite,
                    ytOutlineXWhite to ytOutlinePictureInPictureWhite,
                ).forEach { (originalResource, replacementResource) ->
                    val imageResourceIndex =
                        indexOfFirstLiteralInstructionOrThrow(originalResource)
                    val register =
                        getInstruction<OneRegisterInstruction>(imageResourceIndex).registerA

                    replaceInstruction(imageResourceIndex, "const v$register, $replacementResource")
                }
            }
        }

        // endregion

        // region Fix 19.16 swiping down miniplayer does not dismiss

        if (shouldFixSwipeToDismiss) {
            miniplayerModernSwipeToDismissFingerprint.insertMiniplayerFeatureFlagOverride(
                MINIPLAYER_SWIPE_TO_DISMISS_FEATURE_KEY,
                "0x0"
            )
        }

        // endregion

        // region Add hooks to hide modern miniplayer buttons.

        val fingerprints = mutableListOf(
            MiniplayerModernExpandButtonFingerprint to "hideMiniplayerExpandButton",
            MiniplayerModernCloseButtonFingerprint to "hideMiniplayerCloseButton",
            MiniplayerModernActionButtonFingerprint to "hideMiniplayerActionButton",
        )
        if (!is_21_29_or_greater) {
            fingerprints += MiniplayerModernOverlayViewFingerprint to "adjustMiniplayerOpacity"
        }
        fingerprints.forEach { (fingerprint, methodName) ->
            fingerprint.method.apply {
                val index = fingerprint.instructionMatches.last().index
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                addInstruction(
                    index + 1,
                    "invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->$methodName(Landroid/view/View;)V",
                )
            }
        }

        // The stock controller before 21.29 can select bar buttons instead of the modern overlay.
        val hasDefaultOverlayHooks = is_21_29_or_greater ||
                (is_20_05_or_greater && getContext().installLegacyOverlayButtons())
        if (hasDefaultOverlayHooks && installDefaultMiniplayerTouchObserver()) {
            Fingerprint(
                definingClass = EXTENSION_CLASS_DESCRIPTOR,
                name = "supportsDefaultOverlayButtons",
                returnType = "Z",
                parameters = emptyList(),
            ).method.returnEarly(true)
        } else if (is_20_05_or_greater) {
            printWarn("\"Hide overlay buttons\" for Default is unavailable: missing native miniplayer controls.")
        }

        // 21.39: the lazily created miniplayer views are wrapped by the controls class, and the (View)V
        // listener that received every view is gone. Only the old listener is hooked if it still exists,
        // otherwise the subtitle TextView is hooked where it is looked up.
        val addViewListenerMethod = miniplayerModernAddViewListenerFingerprint.methodOrNull
            ?.takeIf { it.name != "onViewAttachedToWindow" && it.name != "onViewDetachedFromWindow" }

        if (addViewListenerMethod != null) {
            addViewListenerMethod.addInstruction(
                0,
                "invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->" +
                        "hideMiniplayerSubTexts(Landroid/view/View;)V",
            )
        } else {
            val subtitleMatch = runCatching { MiniplayerModernSubtitleTextFingerprint.match() }.getOrNull()
            if (subtitleMatch != null) {
                val index = subtitleMatch.instructionMatches.last().index
                val register = subtitleMatch.method.getInstruction<OneRegisterInstruction>(index).registerA

                subtitleMatch.method.addInstruction(
                    index + 1,
                    "invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->" +
                            "hideMiniplayerSubTexts(Landroid/view/View;)V",
                )
            } else {
                printWarn("\"Hide subtexts\" is not supported in this version. Use YouTube versions up to 21.39.")
            }
        }

        // Modern 2 has a broken overlay subtitle view that is always present.
        // Modern 2 uses the same overlay controls as the regular video player,
        // and the overlay views are added at runtime.
        // Add a hook to the overlay class, and pass the added views to extension.
        // Problem is fixed in 19.21+
        //
        // NOTE: Modern 2 uses the same video UI as the regular player except resized to smaller.
        // This patch code could be used to hide other player overlays that do not use Litho.
        if (!is_19_17_or_greater) {
            youTubePlayerOverlaysLayoutFingerprint.match().let {
                it.method.apply {
                    it.classDef.methods.add(
                        ImmutableMethod(
                            YOUTUBE_PLAYER_OVERLAYS_LAYOUT_CLASS_NAME,
                            "addView",
                            listOf(
                                ImmutableMethodParameter("Landroid/view/View;", annotations, null),
                                ImmutableMethodParameter("I", annotations, null),
                                ImmutableMethodParameter(
                                    $$"Landroid/view/ViewGroup$LayoutParams;",
                                    annotations,
                                    null
                                ),
                            ),
                            "V",
                            AccessFlags.PUBLIC.value,
                            annotations,
                            null,
                            MutableMethodImplementation(4),
                        ).toMutable().apply {
                            this.addInstructions(
                                0,
                                $$"""
                                    invoke-super { p0, p1, p2, p3 }, Landroid/view/ViewGroup;->addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V
                                    invoke-static { p1 }, $$EXTENSION_CLASS_DESCRIPTOR->playerOverlayGroupCreated(Landroid/view/View;)V
                                    return-void
                                    """,
                            )
                        }
                    )
                }
            }
        }

        // endregion

        // region Fix minimal miniplayer using the wrong pause/play bold icons

        if (is_20_31_or_greater && !is_21_29_or_greater) {
            if (is_21_17_or_greater) {
                // 21.17+ removed the code to set the non-bold miniplayer pause/play icon,
                // and removed the non bold yt_fill_pause_white_36 icons.
                MiniplayerSetIconsFingerprint.let {
                    it.method.apply {
                        val setImageDrawableIndex = it.instructionMatches.first().index

                        addInstruction(
                            setImageDrawableIndex + 1,
                            "invoke-static { p0, p2 }, $EXTENSION_CLASS_DESCRIPTOR->" +
                                    "overrideMiniplayerActionButtonDrawable(Landroid/widget/ImageView;I)V",
                        )
                    }
                }
            } else {
                // Fix bold icons always shown for 20.31 to 21.16
                MiniplayerSetIconsLegacyFingerprint.method.apply {
                    findInstructionIndicesReversedOrThrow {
                        opcode == Opcode.INVOKE_INTERFACE &&
                                getReference<MethodReference>()?.let { ref ->
                                    ref.returnType == "Z" && ref.parameterTypes.isEmpty()
                                } == true
                    }.forEach { index ->
                        val register = getInstruction<OneRegisterInstruction>(index + 1).registerA

                        addInstructions(
                            index + 2,
                            """
                                invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->allowBoldIcons(Z)Z
                                move-result v$register
                            """
                        )
                    }
                }
            }
        }

        // endregion

        // region Minimal miniplayer.

        val videoRectCall = methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("F", "Landroid/graphics/Rect;", "Landroid/graphics/Rect;"),
            returnType = "V"
        )
        val seekbarDraw = seekbarOnDrawFingerprint.matchOrNull(seekbarFingerprint)?.method
        // Earlier versions use the stock Minimal bar. They can also draw the patched bar
        // when glass is enabled, provided the same controls, geometry and playback hooks exist.
        val canBuildGlassOnLegacy = !is_20_37_or_greater && is_20_05_or_greater && seekbarDraw != null &&
                MiniplayerLegacyControlsVisibilityFingerprint.matchOrNull() != null &&
                MiniplayerSetIconsFingerprint.matchOrNull() != null &&
                MiniplayerOffscreenHandlerFingerprint.matchOrNull() != null &&
                MiniplayerHorizontalRepositionFingerprint.matchOrNull()?.method
                    ?.findInstructionIndicesReversed(videoRectCall)?.isNotEmpty() == true

        if (is_20_37_or_greater || canBuildGlassOnLegacy) {
            MiniplayerLegacyControlsFingerprint.let {
                it.method.apply {
                    val index = it.instructionMatches.last().index
                    val register = getInstruction<OneRegisterInstruction>(index).registerA

                    addInstruction(
                        index + 1,
                        "invoke-static { v$register }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->" +
                                "setLegacyControls(Landroid/view/ViewGroup;)V"
                    )
                }
            }

            MiniplayerLegacyControlsVisibilityFingerprint.let {
                it.method.apply {
                    val index = it.instructionMatches[1].index
                    val register = getInstruction<OneRegisterInstruction>(index).registerA

                    addInstructions(
                        index + 1,
                        """
                            invoke-static { v$register }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->getLegacyControlsVisibility(I)I
                            move-result v$register
                        """
                    )
                }
            }

            // The glass and the contents of the bar are drawn in the bar container while the player slides, which
            // 21.39+ hides once it has faded it out. Earlier versions only fade it, nothing is hooked there.
            // Without this hook the extension leaves the slide as it was, see isBarContainerVisibilityHooked().
            if (is_21_39_or_greater) {
                try {
                    val containerField = MiniplayerContainerMeasureFingerprint.instructionMatches[7].fieldReference
                    val visibilityMethods = MiniplayerContainerMeasureFingerprint.classDef.methods.filter {
                        it.indexOfContainerVisibilityCall(containerField) >= 0
                    }
                    if (visibilityMethods.size != 1) {
                        throw IllegalStateException("Expected one visibility method, found ${visibilityMethods.size}")
                    }

                    visibilityMethods.first().apply {
                        val index = indexOfContainerVisibilityCall(containerField)
                        val call = getInstruction<FiveRegisterInstruction>(index)

                        addInstructionsAtControlFlowLabel(
                            index,
                            """
                                invoke-static { v${call.registerC}, v${call.registerD} }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->showBarContainer(Landroid/view/View;Z)Z
                                move-result v${call.registerD}
                            """
                        )
                    }

                    Fingerprint(
                        definingClass = "$PLAYER_PATH/MinimalMiniplayerPatch;",
                        name = "isBarContainerVisibilityHooked",
                        returnType = "Z",
                        parameters = emptyList(),
                    ).method.returnEarly(true)
                } catch (_: Exception) {
                    printWarn(
                        "Visibility of the minimal miniplayer container not found, " +
                                "the contents of the minimal bar are not shown while the player slides."
                    )
                }
            }

            // Exposed so the bar shape can be applied on demand. Only this setter runs the
            // pass that lays the player out, the plain one records the rect and nothing redraws.
            MiniplayerHorizontalRepositionFingerprint.let { fingerprint ->
                fingerprint.classDef.apply {
                    interfaces.add(MINIMAL_BOUNDS_INTERFACE_DESCRIPTOR)

                    val setBounds = ImmutableMethod(
                        type,
                        "patch_setBounds",
                        listOf(ImmutableMethodParameter("Landroid/graphics/Rect;", null, "bounds")),
                        "V",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(2)
                    ).toMutable()

                    setBounds.addInstructions(
                        0,
                        """
                            invoke-virtual { p0, p1 }, ${fingerprint.method}
                            return-void
                        """
                    )

                    methods.add(setBounds)
                }

                fingerprint.method.addInstruction(
                    0,
                    "invoke-static { p0 }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->" +
                            "setBoundsController($MINIMAL_BOUNDS_INTERFACE_DESCRIPTOR)V"
                )
            }

            // YouTube sets the action button icon together with its content description, which
            // is the exact playback state at the moment it changes.
            MiniplayerSetIconsFingerprint.let {
                it.method.addInstruction(
                    it.instructionMatches.first().index + 1,
                    "invoke-static { p2 }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->setPlaybackIcon(I)V"
                )
            }

            // Only this method recalculates the rect the video is laid out with. Insert after
            // the early return, so the unchanged rect is what gets compared.
            MiniplayerHorizontalRepositionFingerprint.let {
                it.method.apply {
                    addInstructionsAtControlFlowLabel(
                        it.instructionMatches.first().index,
                        """
                            invoke-static { p1 }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->getMinimalBarBounds(Landroid/graphics/Rect;)Landroid/graphics/Rect;
                            move-result-object p1
                        """
                    )
                }
            }

            // Written on the rect itself rather than through its getter, because the field is
            // also read directly, including while animating.
            MiniplayerHorizontalRepositionFingerprint.method.apply {
                findInstructionIndicesReversedOrThrow(videoRectCall).forEach { index ->
                    val videoRect = getInstruction<FiveRegisterInstruction>(index).registerE

                    addInstruction(
                        index + 1,
                        "invoke-static { v$videoRect }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->" +
                                "applyVideoRect(Landroid/graphics/Rect;)V"
                    )
                }
            }

            // Must run after the offscreen handler hook above, which patches the same method
            // and uses instruction indexes that inserting here would shift.
            MiniplayerOffscreenHandlerFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p1, p2, p3, p4 }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->getMiniplayerBounds(IIII)Landroid/graphics/Rect;
                    move-result-object v0
                    iget p1, v0, Landroid/graphics/Rect;->left:I
                    iget p2, v0, Landroid/graphics/Rect;->top:I
                    iget p3, v0, Landroid/graphics/Rect;->right:I
                    iget p4, v0, Landroid/graphics/Rect;->bottom:I
                """
            )
        }

        if (seekbarDraw != null && (is_20_37_or_greater || canBuildGlassOnLegacy)) {
            seekbarDraw.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $MINIMAL_EXTENSION_CLASS_DESCRIPTOR->" +
                        "clipSeekbar(Landroid/view/View;Landroid/graphics/Canvas;)V"
            )
            Fingerprint(
                definingClass = "$PLAYER_PATH/GlassMinimalMiniplayer;",
                name = "isSupported",
                returnType = "Z",
                parameters = emptyList(),
            ).method.returnEarly(true)
            settingArray += "SETTINGS: MINIPLAYER_GLASS"
        } else {
            printWarn("Glass miniplayer is unavailable: this version is missing its bar or progress drawing hooks.")
        }

        // endregion

        if (!is_21_29_or_greater) {
            settingArray += "SETTINGS: MINIPLAYER_TYPE_MODERN"
        }

        if (is_20_37_or_greater) {
            settingArray += "SETTINGS: MINIPLAYER_HIDE_TITLE"
        }

        // region add settings

        addPreference(settingArray, MINIPLAYER)

        // endregion

    }
}

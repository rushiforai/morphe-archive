/*
 * Portions of this file are adapted from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavin33, 2026-12-04
 */

/*
 * Copyright (C) 2024-2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - Francesco Marastoni (https://github.com/Francesco146)
 * - inotia00 (https://github.com/inotia00)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 * Modified by lavinhoque33, 2026-12-10.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.patches.youtube.shorts.components

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.shared.mapping.getResourceId
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.patches.youtube.utils.playservice.is_20_51_or_greater
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.matchAllMethodIndicesForEach
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnLate
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.litho.addLithoFilter
import app.morphe.patches.shared.litho.lithoFilterPatch
import app.morphe.patches.shared.mainactivity.injectOnCreateMethodCall
import app.morphe.patches.shared.textcomponent.hookSpannableString
import app.morphe.patches.shared.textcomponent.textComponentPatch
import app.morphe.patches.youtube.general.downloads.videoFlyoutMenuHookPatch
import app.morphe.patches.youtube.player.fullscreen.openVideosFullscreenHookPatch
import app.morphe.patches.youtube.player.overlaybuttons.geminiButton
import app.morphe.patches.youtube.utils.bottomSheetMenuItemBuilderFingerprint
import app.morphe.patches.youtube.utils.commandrouter.commandRouterHookPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.engagement.engagementPanelHookPatch
import app.morphe.patches.youtube.utils.extension.Constants.COMPONENTS_PATH
import app.morphe.patches.youtube.utils.extension.Constants.EXTENSION_PATH
import app.morphe.patches.youtube.utils.extension.Constants.SHORTS_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.extension.Constants.SHORTS_PATH
import app.morphe.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.youtube.utils.fix.litho.lithoLayoutPatch
import app.morphe.patches.youtube.utils.indexOfSpannedCharSequenceInstruction
import app.morphe.patches.youtube.utils.lottie.LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.lottie.lottieAnimationViewHookPatch
import app.morphe.patches.youtube.utils.mainactivity.mainActivityResolvePatch
import app.morphe.patches.youtube.utils.navigation.addBottomBarContainerHook
import app.morphe.patches.youtube.utils.navigation.navigationBarHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.HIDE_FEED_FLYOUT_MENU
import app.morphe.patches.youtube.utils.patch.PatchList.SHORTS_COMPONENTS
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.playservice.is_18_31_or_greater
import app.morphe.patches.youtube.utils.playservice.is_18_34_or_greater
import app.morphe.patches.youtube.utils.playservice.is_18_49_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_02_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_11_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_25_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_34_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_07_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_09_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_16_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_18_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_40_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_04_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_05_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_07_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_10_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_17_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_25_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_39_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.proto.elementProtoParserHookPatch
import app.morphe.patches.youtube.utils.proto.hookElement
import app.morphe.patches.youtube.utils.resourceid.bottomBarContainer
import app.morphe.patches.youtube.utils.resourceid.likeTapFeedbackCairo
import app.morphe.patches.youtube.utils.resourceid.reelDynRemix
import app.morphe.patches.youtube.utils.resourceid.reelDynShare
import app.morphe.patches.youtube.utils.resourceid.reelFeedbackLike
import app.morphe.patches.youtube.utils.resourceid.reelFeedbackPause
import app.morphe.patches.youtube.utils.resourceid.reelFeedbackPlay
import app.morphe.patches.youtube.utils.resourceid.reelForcedMuteButton
import app.morphe.patches.youtube.utils.resourceid.reelPlayerFooter
import app.morphe.patches.youtube.utils.resourceid.reelPlayerRightPivotV2Size
import app.morphe.patches.youtube.utils.resourceid.reelRightLikeIcon
import app.morphe.patches.youtube.utils.resourceid.rightComment
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.ResourceUtils.getContext
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.toolbar.hookToolBar
import app.morphe.patches.youtube.utils.toolbar.toolBarHookPatch
import app.morphe.patches.youtube.utils.videoIdFingerprintShorts
import app.morphe.patches.youtube.video.information.hookShortsVideoInformation
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.patches.youtube.video.playbackstart.ModernShortsPlaybackStartIntentFingerprint
import app.morphe.patches.youtube.video.playbackstart.PLAYBACK_START_DESCRIPTOR_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.video.playbackstart.playbackStartDescriptorPatch
import app.morphe.patches.youtube.video.playbackstart.playbackStartVideoIdReference
import app.morphe.patches.youtube.video.playbackstart.shortsPlaybackStartIntentFingerprint
import app.morphe.patches.youtube.video.playbackstart.shortsPlaybackStartIntentLegacyFingerprint
import app.morphe.patches.youtube.video.videoid.hookPlayerResponseVideoId
import app.morphe.patches.youtube.video.videoid.videoIdPatch
import app.morphe.util.REGISTER_TEMPLATE_REPLACEMENT
import app.morphe.util.ResourceGroup
import app.morphe.util.cloneMutable
import app.morphe.util.containsLiteralInstruction
import app.morphe.util.containsStringInstruction
import app.morphe.util.copyResources
import app.morphe.util.doRecursively
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.findMethodOrThrow
import app.morphe.util.findMutableMethodOf
import app.morphe.util.fingerprint.injectLiteralInstructionBooleanCall
import app.morphe.util.fingerprint.matchOrNull
import app.morphe.util.fingerprint.matchOrThrow
import app.morphe.util.fingerprint.methodOrNull
import app.morphe.util.fingerprint.methodOrThrow
import app.morphe.util.fingerprint.resolvable
import app.morphe.util.getWalkerMethod
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.indexOfFirstLiteralInstruction
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.inputStreamFromBundledResourceOrThrow
import app.morphe.util.or
import app.morphe.util.replaceLiteralInstructionCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.util.MethodUtil
import org.w3c.dom.Element

private const val EXTENSION_ANIMATION_FEEDBACK_CLASS_DESCRIPTOR =
    "$SHORTS_PATH/AnimationFeedbackPatch;"
private const val EXTENSION_VOT_CLASS_DESCRIPTOR =
    "$EXTENSION_PATH/patches/voiceovertranslation/VoiceOverTranslationPatch;"

context(_: BytecodePatchContext)
private fun hookShortsSpeedEducation(): Boolean {
    val stubId = getResourceId(ResourceType.ID, "reel_speedmaster_edu_stub") ?: return false
    val stubType = "Landroid/view/ViewStub;"
    val binding = Fingerprint(
        name = "<init>",
        filters = listOf(
            literal(stubId),
            methodCall(
                opcode = Opcode.INVOKE_VIRTUAL,
                name = "findViewById",
                parameters = listOf("I"),
                returnType = "Landroid/view/View;",
                location = MatchAfterImmediately(),
            ),
            opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
            opcode(Opcode.CHECK_CAST, location = MatchAfterImmediately()),
            fieldAccess(opcode = Opcode.IPUT_OBJECT, type = stubType, location = MatchAfterImmediately()),
        ),
    ).matchOrNull() ?: return false

    val instructions = binding.instructionMatches
    val resourceRegister = instructions[0].getInstruction<OneRegisterInstruction>().registerA
    val findView = instructions[1].getInstruction<FiveRegisterInstruction>()
    val stubRegister = instructions[2].getInstruction<OneRegisterInstruction>().registerA
    val cast = instructions[3].getInstruction<OneRegisterInstruction>()
    val store = instructions.last().getInstruction<TwoRegisterInstruction>()
    val field = instructions.last().fieldReference
    val castType = instructions[3].instruction.getReference<TypeReference>()?.type
    if (findView.registerD != resourceRegister || cast.registerA != stubRegister || store.registerA != stubRegister
        || castType != stubType || field.definingClass != binding.method.definingClass
    ) return false

    // Verify the UI accepts an absent stub. Both layout implementations go through this binding.
    val consumer = Fingerprint(
        returnType = "V",
        parameters = listOf("Z"),
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, reference = field),
            opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
            methodCall(
                smali = "$stubType->inflate()Landroid/view/View;",
                location = MatchAfterImmediately(),
            ),
        ),
    ).matchOrNull(binding.originalClassDef) ?: return false

    val guard = consumer.instructionMatches
    val readRegister = guard[0].getInstruction<TwoRegisterInstruction>().registerA
    if (guard[1].getInstruction<OneRegisterInstruction>().registerA != readRegister
        || guard[2].getInstruction<FiveRegisterInstruction>().registerC != readRegister
    ) return false

    val filterStub = "$SHORTS_CLASS_DESCRIPTOR->getShortsSpeedEducationStub($stubType)$stubType"
    binding.method.addInstructions(
        instructions.last().index,
        """
            invoke-static/range { v$stubRegister .. v$stubRegister }, $filterStub
            move-result-object v$stubRegister
        """,
    )
    return true
}

private const val EXTENSION_SHORTS_MENU_ITEM_CLASS_DESCRIPTOR =
    "$SHORTS_PATH/ShortsMenuItemPatch;"
private const val EXTENSION_SHORTS_MENU_ICON_INTERFACE =
    "$SHORTS_PATH/ShortsMenuItemPatch\$MenuIcon;"

/**
 * Lets the extension hide rows of the Shorts three-dot menu.
 *
 * The menu rows come from the bottom sheet menu item builder. It reads the icon of a row and then its title,
 * and returns an absent row if the title is null. The extension is given the title and the icon type of the row.
 *
 * Nothing is changed and false is returned if the builder does not have the expected shape.
 */
context(context: BytecodePatchContext)
private fun hookShortsMenuItemFilter(): Boolean {
    val builder = bottomSheetMenuItemBuilderFingerprint.methodOrNull() ?: return false
    val titleIndex = indexOfSpannedCharSequenceInstruction(builder)
    // The icon is read by the call just before the title call: invoke-static, move-result-object.
    if (titleIndex < 2 || builder.getInstruction(titleIndex - 2).opcode != Opcode.INVOKE_STATIC ||
        builder.getInstruction(titleIndex - 1).opcode != Opcode.MOVE_RESULT_OBJECT ||
        builder.getInstruction(titleIndex + 1).opcode != Opcode.MOVE_RESULT_OBJECT
    ) {
        return false
    }

    val iconType = builder.getInstruction<ReferenceInstruction>(titleIndex - 2)
        .getReference<MethodReference>()?.returnType ?: return false
    val iconRegister = builder.getInstruction<OneRegisterInstruction>(titleIndex - 1).registerA
    val titleRegister = builder.getInstruction<OneRegisterInstruction>(titleIndex + 1).registerA
    if (iconRegister == titleRegister || iconRegister > 15 || titleRegister > 15) {
        return false
    }

    // The icon type number is the field that is read right before the icon type enum lookup.
    val iconTypeFieldIndex = builder.indexOfFirstInstruction {
        opcode == Opcode.IGET && getReference<FieldReference>()?.let {
            it.definingClass == iconType && it.type == "I"
        } == true
    }
    if (iconTypeFieldIndex < 0 || builder.getInstruction(iconTypeFieldIndex + 1).opcode != Opcode.INVOKE_STATIC) {
        return false
    }
    val iconTypeField = builder.getInstruction<ReferenceInstruction>(iconTypeFieldIndex).reference

    context.mutableClassDefBy(iconType).apply {
        interfaces.add(EXTENSION_SHORTS_MENU_ICON_INTERFACE)
        methods.add(
            ImmutableMethod(
                type,
                "patch_getIconType",
                listOf(),
                "I",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        iget v0, p0, $iconTypeField
                        return v0
                    """
                )
            }
        )
    }

    builder.addInstructions(
        titleIndex + 2,
        """
            invoke-static { v$iconRegister, v$titleRegister }, $EXTENSION_SHORTS_MENU_ITEM_CLASS_DESCRIPTOR->hideMenuItem(Ljava/lang/Object;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object v$titleRegister
        """
    )

    return true
}

private fun MutableMethod.findFeedbackViewFieldReference(literal: Long): FieldReference {
    val literalIndex = indexOfFirstLiteralInstructionOrThrow(literal)
    val fieldIndex = indexOfFirstInstructionOrThrow(literalIndex) {
        opcode == Opcode.IPUT_OBJECT &&
                getReference<FieldReference>()?.definingClass == definingClass
    }

    return getInstruction<ReferenceInstruction>(fieldIndex).reference as FieldReference
}

private fun Method.containsLottieAnimationViewReference() =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference ?: return@any false

        reference.toString() == LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR ||
                (reference as? MethodReference)?.parameterTypes?.any {
                    it == LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR
                } == true
    } == true

private fun MutableClass.injectShortsPlaybackStateHook(
    feedbackViewFields: Set<String>,
    feedbackViewField: FieldReference,
    methodName: String
) {
    val feedbackViewFieldString = feedbackViewField.toString()
    val targetMethod = methods.firstOrNull { method ->
        method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.indexOfFirstInstruction {
                    opcode == Opcode.IGET_OBJECT &&
                            getReference<FieldReference>()?.toString() == feedbackViewFieldString
                } >= 0 &&
                method.implementation?.instructions?.count { instruction ->
                    val reference = instruction.getReference<FieldReference>()?.toString()

                    instruction.opcode == Opcode.IGET_OBJECT &&
                            reference != null &&
                            feedbackViewFields.contains(reference)
                } == 1 &&
                method.containsLottieAnimationViewReference()
    } ?: throw PatchException("Could not find Shorts feedback method for $feedbackViewField")

    targetMethod.addInstruction(
        0,
        "invoke-static {}, $EXTENSION_VOT_CLASS_DESCRIPTOR->$methodName()V"
    )
}

/**
 * Whether the Shorts play and pause feedback views are hooked, so their background can be changed.
 */
private var isPlayPauseFeedbackHooked = false

/**
 * Calls the extension with every Shorts feedback view that this class binds from the resource [literal].
 * Newer versions bind the views again after inflating a stub, so more than one method can bind them.
 *
 * @return Whether at least one binding was hooked.
 */
private fun MutableClass.hookFeedbackViewBindings(literal: Long, methodName: String): Boolean {
    var hookCount = 0

    methods.forEach { method ->
        // In reverse order to keep the indices of the other bindings of this method valid.
        method.findInstructionIndicesReversed {
            (this as? WideLiteralInstruction)?.wideLiteral == literal
        }.forEach literalLoop@{ literalIndex ->
            // The binding is: const, findViewById, move-result-object, check-cast LottieAnimationView.
            val findViewIndex = method.indexOfFirstInstruction(literalIndex) {
                getReference<MethodReference>()?.name == "findViewById"
            }
            val castIndex = findViewIndex + 2
            if (findViewIndex < 0 || findViewIndex - literalIndex > FEEDBACK_BINDING_MAX_DISTANCE ||
                method.getInstruction(castIndex).opcode != Opcode.CHECK_CAST ||
                method.getInstruction<ReferenceInstruction>(castIndex).reference.toString() !=
                LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR
            ) {
                return@literalLoop
            }

            val viewRegister = method.getInstruction<OneRegisterInstruction>(castIndex).registerA
            method.addInstruction(
                castIndex + 1,
                "invoke-static {v$viewRegister}, " +
                        "$EXTENSION_ANIMATION_FEEDBACK_CLASS_DESCRIPTOR->$methodName" +
                        "($LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR)V"
            )
            hookCount++
        }
    }

    return hookCount > 0
}

private const val FEEDBACK_BINDING_MAX_DISTANCE = 4

private const val FEEDBACK_RESOURCE_DIRECTORY = "youtube/shorts/feedback"

/**
 * Must match PlayPauseFeedbackBackground.STOCK_OPACITY and OPACITY_STEP.
 */
private const val FEEDBACK_STOCK_BACKGROUND_OPACITY = 60
private const val FEEDBACK_OPACITY_STEP = 5

/**
 * Adds a copy of the stock Shorts play and pause feedback animation for each background opacity
 * that can be selected, except for the stock opacity.
 * The names must match PlayPauseFeedbackBackground.getRawName().
 */
private fun ResourcePatchContext.addPlayPauseFeedbackOpacityVariants() {
    val rawDirectory = get("res/raw").apply { mkdirs() }

    listOf("pause_tap_feedback", "play_tap_feedback").forEach { feedback ->
        val template = inputStreamFromBundledResourceOrThrow(
            FEEDBACK_RESOURCE_DIRECTORY,
            "template/$feedback.json.tpl"
        ).bufferedReader().use { it.readText() }

        for (opacity in 0..100 step FEEDBACK_OPACITY_STEP) {
            if (opacity == FEEDBACK_STOCK_BACKGROUND_OPACITY) continue

            val name = "${feedback}_opacity_${opacity.toString().padStart(3, '0')}.json"
            rawDirectory.resolve(name).writeText(template.replace("BACKGROUND_OPACITY", opacity.toString()))
        }
    }
}

private val shortsAnimationPatch = bytecodePatch(
    description = "shortsAnimationPatch"
) {
    dependsOn(
        lottieAnimationViewHookPatch,
        settingsPatch,
        versionCheckPatch
    )

    execute {
        isPlayPauseFeedbackHooked = false

        reelFeedbackFingerprint.methodOrThrow().apply {
            val likeLiteralIndex = indexOfFirstLiteralInstructionOrThrow(reelFeedbackLike)
            val likeViewIndex = indexOfFirstInstructionOrThrow(likeLiteralIndex) {
                opcode == Opcode.CHECK_CAST &&
                        (this as? ReferenceInstruction)?.reference?.toString() == LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR
            }
            val likeViewRegister = getInstruction<OneRegisterInstruction>(likeViewIndex).registerA

            addInstruction(
                likeViewIndex + 1,
                "invoke-static {v$likeViewRegister}, " +
                        "$EXTENSION_ANIMATION_FEEDBACK_CLASS_DESCRIPTOR->setShortsLikeFeedback" +
                        "($LOTTIE_ANIMATION_VIEW_CLASS_DESCRIPTOR)V"
            )

            val playFeedbackViewField = findFeedbackViewFieldReference(reelFeedbackPlay)
            val pauseFeedbackViewField = findFeedbackViewFieldReference(reelFeedbackPause)
            val feedbackViewFields = setOf(
                playFeedbackViewField,
                pauseFeedbackViewField,
                findFeedbackViewFieldReference(reelFeedbackLike),
            ).map { it.toString() }.toSet()

            mutableClassDefBy(definingClass).apply {
                injectShortsPlaybackStateHook(
                    feedbackViewFields,
                    playFeedbackViewField,
                    "onShortsPlaybackStarted"
                )
                injectShortsPlaybackStateHook(
                    feedbackViewFields,
                    pauseFeedbackViewField,
                    "onShortsPlaybackPaused"
                )

                // Both are always tried, even if one of them fails.
                val isPauseHooked = hookFeedbackViewBindings(reelFeedbackPause, "setShortsPauseFeedback")
                val isPlayHooked = hookFeedbackViewBindings(reelFeedbackPlay, "setShortsPlayFeedback")
                isPlayPauseFeedbackHooked = isPauseHooked && isPlayHooked
            }

            if (!isPlayPauseFeedbackHooked) {
                printWarn("Changing the Shorts Play & Pause button background is not supported on this YouTube version.")
            }

            if (likeTapFeedbackCairo != -1L) {
                val literalIndex = indexOfFirstLiteralInstruction(likeTapFeedbackCairo)
                if (literalIndex > -1) {
                    val literalRegister =
                        getInstruction<OneRegisterInstruction>(literalIndex).registerA

                    addInstructions(
                        literalIndex + 1, """
                            invoke-static { v$literalRegister }, $EXTENSION_ANIMATION_FEEDBACK_CLASS_DESCRIPTOR->getShortsLikeFeedbackId(I)I
                            move-result v$literalRegister
                            """
                    )
                }
            }
        }

        getContext().copyResources(
            "youtube/shorts/feedback",
            ResourceGroup(
                "raw",
                "like_tap_feedback_cairo.json",
                "like_tap_feedback_heart.json",
                "like_tap_feedback_heart_tint.json",
                "like_tap_feedback_hidden.json"
            )
        )

        getContext().addPlayPauseFeedbackOpacityVariants()
    }
}

private const val SHORTS_PLAYER_FLYOUT_MENU_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/ShortsCustomActionsFilter;"
private const val EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR =
    "$SHORTS_PATH/CustomActionsPatch;"

private val shortsCustomActionsResourcesPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(geminiButton)

    execute {
        copyResources(
            "youtube/overlaybuttons/rounded",
            ResourceGroup(
                "drawable",
                "revanced_vot_bold_button_icon.xml",
                "revanced_vot_button_icon.xml",
            )
        )
    }
}

/** Bind the fragment to the actual menu sender, before either branch shows it. */
context(context: BytecodePatchContext)
private fun hookShortsSheetOrigin(sheetType: String): Boolean {
    val mapType = "Ljava/util/Map;"
    val controller = Fingerprint(
        returnType = "V",
        filters = listOf(methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, returnType = sheetType)),
        custom = { method, _ ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.count { it == mapType } == 1
        },
    ).matchOrNull()?.method ?: return false

    val mapParameter = controller.parameterTypes.indexOf(mapType)
    val factoryCalls = controller.findInstructionIndicesReversed {
        opcode == Opcode.INVOKE_STATIC_RANGE && getReference<MethodReference>()?.returnType == sheetType
    }
    val bindings = factoryCalls.map { index ->
        val resultIndex = index + 1
        if (controller.getInstruction(resultIndex).opcode != Opcode.MOVE_RESULT_OBJECT) {
            return false
        }

        val sheet = controller.getInstruction<OneRegisterInstruction>(resultIndex).registerA
        if (sheet > 15) {
            return false
        }
        val insertIndex = resultIndex + 1
        val highRegisters = (16 until controller.implementation!!.registerCount).toList()
        val scratch = runCatching {
            controller.findFreeRegister(insertIndex, highRegisters + sheet)
        }.getOrNull() ?: return false

        Triple(insertIndex, sheet, scratch)
    }

    val bind = "$EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR->bindBottomSheetMenu"
    bindings.forEach { (index, sheet, scratch) ->
        controller.addInstructions(
            index,
            """
                move-object/from16 v$scratch, p$mapParameter
                invoke-static {v$sheet, v$scratch}, $bind(Ljava/lang/Object;Ljava/util/Map;)V
            """,
        )
    }
    return bindings.isNotEmpty()
}

private val shortsCustomActionsPatch = bytecodePatch(
    description = "shortsCustomActionsPatch"
) {
    dependsOn(
        lithoFilterPatch,
        lithoLayoutPatch,
        playerTypeHookPatch,
        toolBarHookPatch,
        videoIdPatch,
        videoInformationPatch,
        versionCheckPatch,
        videoFlyoutMenuHookPatch,
    )

    execute {
        if (!is_18_34_or_greater) {
            return@execute
        }

        // region hook toolbar more button

        hookToolBar("$EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR->setToolbarMenu")

        // toolbar in Shorts livestream
        // YouTube 21.39 inlined this into LiveHeaderController.t(Z)V; fall back to that fingerprint.
        (liveHeaderElementsContainerFingerprint.methodOrNull()
            ?: liveHeaderElementsContainerFingerprint2139.methodOrThrow()).apply {
            val addViewIndex = indexOfAddLiveHeaderElementsContainerInstruction(this)
            val viewRegister = getInstruction<FiveRegisterInstruction>(addViewIndex).registerD

            addInstruction(
                addViewIndex + 1,
                "invoke-static {v$viewRegister}, " +
                        "$EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR->onLiveHeaderElementsContainerCreate(Landroid/view/View;)V"
            )
        }

        // endregion

        // region add litho filter

        hookPlayerResponseVideoId("$SHORTS_PLAYER_FLYOUT_MENU_FILTER_CLASS_DESCRIPTOR->newPlayerResponseVideoId(Ljava/lang/String;Z)V")
        hookShortsVideoInformation("$SHORTS_PLAYER_FLYOUT_MENU_FILTER_CLASS_DESCRIPTOR->newShortsVideoStarted(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JZ)V")

        addLithoFilter(SHORTS_PLAYER_FLYOUT_MENU_FILTER_CLASS_DESCRIPTOR)

        // endregion

        shortsDownloadTargetBound = is_21_04_or_greater && hookShortsDownloadTarget()
        if (is_21_04_or_greater && !shortsDownloadTargetBound) {
            printWarn("Could not bind the active Shorts reel for downloads on this YouTube version.")
        }

        if (!is_19_02_or_greater) {
            return@execute
        }

        // region hook flyout menu

        bottomSheetMenuListBuilderFingerprint.matchOrThrow().let {
            it.method.apply {
                if (!hookShortsSheetOrigin(definingClass)) {
                    printWarn("Could not identify the sender of Shorts custom-action sheets on this YouTube version.")
                    return@execute
                }

                val addListIndex = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                            getReference<MethodReference>()?.name == "add"
                }
                val addListReference = getInstruction<ReferenceInstruction>(addListIndex).reference

                val getObjectIndex = indexOfFirstInstructionReversedOrThrow(addListIndex) {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                            getReference<MethodReference>()?.returnType == "Ljava/lang/Object;"
                }
                val getObjectReference =
                    getInstruction<ReferenceInstruction>(getObjectIndex).reference as MethodReference

                val bottomSheetMenuInitializeIndex = indexOfFirstInstructionOrThrow {
                    val reference = getReference<MethodReference>()
                    opcode == Opcode.INVOKE_STATIC_RANGE &&
                            reference?.returnType == "V" &&
                            reference.parameterTypes[1] == "Ljava/lang/Object;"
                }
                val bottomSheetMenuObjectRegister =
                    getInstruction<RegisterRangeInstruction>(bottomSheetMenuInitializeIndex).startRegister
                val bottomSheetMenuObject =
                    (getInstruction<ReferenceInstruction>(bottomSheetMenuInitializeIndex).reference as MethodReference).parameterTypes[0]!!

                // The modern renderer takes a separate path for menu items with this flag.
                // Pass the flag along so the extension can retain a normal item as its template.
                // YouTube 21.39: the `and-int/lit16 0x1000` flag test became `if-ne vX, const` + `or-int/2addr`;
                // the boolean flag is the second register of the nearest preceding `or-int/2addr`.
                val elementTransformerFlagIndexLegacy = runCatching {
                    indexOfFirstInstructionReversedOrThrow(bottomSheetMenuInitializeIndex) {
                        opcode == Opcode.AND_INT_LIT16 &&
                                (this as WideLiteralInstruction).wideLiteral == 0x1000L
                    }
                }.getOrNull()
                val elementTransformerFlagIndex = elementTransformerFlagIndexLegacy
                    ?: indexOfFirstInstructionReversedOrThrow(addListIndex) {
                        opcode == Opcode.OR_INT_2ADDR
                    }

                // YouTube 21.39 added an earlier `iget-object, invoke-virtual, move-result, if-eqz` block
                // (VIDEO_QUALITY_DETAIL_TEXT), so the first opcode match is no longer the menu list.
                // Take the list field from the `iget-object` feeding the `add` receiver instead, and the
                // hook point from its read right before the "menu is empty" check.
                val addListReceiverRegister = getInstruction<FiveRegisterInstruction>(addListIndex).registerC
                val bottomSheetMenuListField = getInstruction<ReferenceInstruction>(
                    indexOfFirstInstructionReversedOrThrow(addListIndex) {
                        opcode == Opcode.IGET_OBJECT &&
                                (this as TwoRegisterInstruction).registerA == addListReceiverRegister
                    }
                ).reference as FieldReference
                val bottomSheetMenuListIndex = indexOfFirstInstructionReversedOrThrow(
                    indexOfFirstStringInstructionOrThrow("Bottom Sheet Menu is empty. No menu items were supported.")
                ) {
                    opcode == Opcode.IGET_OBJECT &&
                            getReference<FieldReference>()?.toString() == bottomSheetMenuListField.toString()
                }

                val setFlyoutMenuObjectIndex = indexOfFirstInstructionReversedOrThrow(addListIndex) {
                    opcode == Opcode.IGET_OBJECT &&
                            getReference<FieldReference>()?.toString() == bottomSheetMenuListField.toString()
                }
                val elementTransformerFlagRegister = getInstruction<TwoRegisterInstruction>(elementTransformerFlagIndex)
                    .let { if (elementTransformerFlagIndexLegacy != null) it.registerA else it.registerB }

                val bottomSheetMenuClass = bottomSheetMenuListField.definingClass
                val bottomSheetMenuList = bottomSheetMenuListField.type

                val bottomSheetMenuClassRegister =
                    getInstruction<TwoRegisterInstruction>(bottomSheetMenuListIndex).registerB
                val bottomSheetMenuListRegister =
                    getInstruction<TwoRegisterInstruction>(bottomSheetMenuListIndex).registerA
                val templateOwnerRegister = getInstruction<TwoRegisterInstruction>(setFlyoutMenuObjectIndex).registerB

                if (is_19_11_or_greater) {
                    val recyclerViewType = "Landroid/support/v7/widget/RecyclerView;"
                    val constructorIndex = indexOfFirstInstructionOrThrow(bottomSheetMenuListIndex) {
                        val reference = getReference<MethodReference>()
                        reference?.definingClass == recyclerViewType && reference.name == "<init>"
                    }
                    val viewRegister = getInstruction<FiveRegisterInstruction>(constructorIndex).registerC
                    val onCreated = "$EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR->onFlyoutMenuCreate"
                    addInstruction(
                        constructorIndex + 1,
                        "invoke-static {p0, v$viewRegister}, $onCreated(Ljava/lang/Object;$recyclerViewType)V",
                    )
                }

                addInstruction(
                    bottomSheetMenuListIndex + 1,
                    "invoke-static {v$bottomSheetMenuClassRegister, v$bottomSheetMenuListRegister}, " +
                            "$EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR->addFlyoutMenu(Ljava/lang/Object;Ljava/lang/Object;)V"
                )

                addInstruction(
                    setFlyoutMenuObjectIndex,
                    "invoke-static {v$templateOwnerRegister, v$bottomSheetMenuObjectRegister, " +
                        "v$elementTransformerFlagRegister}, $EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR->" +
                        "setFlyoutMenuObject(Ljava/lang/Object;Ljava/lang/Object;Z)V",
                )

                val addFlyoutMenuMethod =
                    findMethodOrThrow(EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR) {
                        name == "addFlyoutMenu" &&
                                accessFlags == AccessFlags.PRIVATE or AccessFlags.STATIC
                    }

                val customActionClass = with(addFlyoutMenuMethod) {
                    val thirdParameter = parameters[2]

                    val builder = "$bottomSheetMenuClass->buildFlyoutMenu($bottomSheetMenuObject$thirdParameter)" +
                        getObjectReference.definingClass
                    removeInstructions(0, implementation!!.instructions.size)
                    addInstructions(
                        0,
                        """
                            check-cast p0, $bottomSheetMenuClass
                            check-cast p3, $bottomSheetMenuObject
                            invoke-virtual {p0, p3, p2}, $builder
                            move-result-object p3
                            invoke-virtual {p3}, $getObjectReference
                            move-result-object p3
                            check-cast p1, $bottomSheetMenuList
                            invoke-virtual {p1, p3}, $addListReference
                            return-void
                        """,
                    )

                    thirdParameter
                }

                val bottomSheetMenuItemBuilderMethod = bottomSheetMenuItemBuilderFingerprint
                    .methodOrThrow()

                if (is_21_07_or_greater) {
                    val clickActionIndex = bottomSheetMenuItemBuilderMethod.indexOfFirstInstructionOrThrow {
                        opcode == Opcode.IPUT_OBJECT &&
                                getReference<FieldReference>()?.type == "Ljava/lang/Runnable;"
                    }
                    val runnableField =
                        bottomSheetMenuItemBuilderMethod.getInstruction<ReferenceInstruction>(clickActionIndex).reference as FieldReference

                    val iconIndex = bottomSheetMenuItemBuilderMethod.indexOfFirstInstructionOrThrow {
                        opcode == Opcode.IPUT_OBJECT &&
                                getReference<FieldReference>()?.type == "Landroid/graphics/drawable/Drawable;"
                    }
                    val iconField =
                        bottomSheetMenuItemBuilderMethod.getInstruction<ReferenceInstruction>(iconIndex).reference as FieldReference

                    val titleField = this@execute.classDefBy(iconField.definingClass).fields.first {
                        it.type == "Ljava/lang/String;"
                    }

                    val itemBuilderIndex = indexOfFirstInstructionOrThrow {
                        val ref = getReference<MethodReference>()
                        opcode == Opcode.INVOKE_VIRTUAL &&
                                ref?.parameterTypes?.size == 1 &&
                                ref.parameterTypes[0] == bottomSheetMenuObject &&
                                ref.returnType == getObjectReference.definingClass
                    }
                    val itemBuilderReference =
                        getInstruction<ReferenceInstruction>(itemBuilderIndex).reference as MethodReference

                    it.classDef.methods.add(
                        ImmutableMethod(
                            it.classDef.type,
                            "buildFlyoutMenu",
                            listOf(
                                ImmutableMethodParameter(bottomSheetMenuObject.toString(), null, "menuItem"),
                                ImmutableMethodParameter(customActionClass.type, null, "customAction")
                            ),
                            getObjectReference.definingClass,
                            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                            null,
                            null,
                            MutableMethodImplementation(6)
                        ).toMutable().apply {
                            addInstructionsWithLabels(
                                0,
                                """
                                    invoke-virtual {p0, p1}, $bottomSheetMenuClass->${itemBuilderReference.name}(${bottomSheetMenuObject})${getObjectReference.definingClass}
                                    move-result-object v0
                                    invoke-virtual {v0}, ${getObjectReference.definingClass}->isPresent()Z
                                    move-result v1
                                    if-eqz v1, :done
                                    invoke-virtual {v0}, ${getObjectReference.definingClass}->get()Ljava/lang/Object;
                                    move-result-object v1
                                    check-cast v1, ${runnableField.definingClass}
                                    invoke-virtual {p2}, $customActionClass->getLabel()Ljava/lang/String;
                                    move-result-object v2
                                    iput-object v2, v1, ${titleField.definingClass}->${titleField.name}:${titleField.type}
                                    invoke-virtual {p2}, $customActionClass->getDrawable()Landroid/graphics/drawable/Drawable;
                                    move-result-object v2
                                    iput-object v2, v1, $iconField
                                    invoke-virtual {p2}, $customActionClass->getOnClickActionWithFlyoutMenuDismiss()Ljava/lang/Runnable;
                                    move-result-object v2
                                    iput-object v2, v1, $runnableField
                                    :done
                                    return-object v0
                                """
                            )
                        }
                    )
                } else {
                    val newParameter =
                        bottomSheetMenuItemBuilderMethod.parameters + listOf(customActionClass)

                    it.classDef.methods.add(
                        bottomSheetMenuItemBuilderMethod
                            .cloneMutable(
                                accessFlags = AccessFlags.PUBLIC or AccessFlags.FINAL,
                                name = "buildFlyoutMenu",
                                definingClass = it.classDef.type,
                                registerCount = bottomSheetMenuItemBuilderMethod.implementation!!.registerCount + 1,
                                parameters = newParameter,
                            ).apply {
                                val drawableIndex = indexOfFirstInstructionOrThrow {
                                    opcode == Opcode.INVOKE_DIRECT &&
                                            getReference<MethodReference>()?.returnType == "Landroid/graphics/drawable/Drawable;"
                                }
                                val drawableRegister =
                                    getInstruction<OneRegisterInstruction>(drawableIndex + 1).registerA

                                addInstructions(
                                    drawableIndex + 2, """
                                        invoke-virtual {p2}, $customActionClass->getDrawable()Landroid/graphics/drawable/Drawable;
                                        move-result-object v$drawableRegister
                                        """
                                )

                                val charSequenceIndex = indexOfSpannedCharSequenceInstruction(this)
                                val charSequenceRegister =
                                    getInstruction<OneRegisterInstruction>(charSequenceIndex + 1).registerA

                                val insertIndex = charSequenceIndex + 2

                                if (HIDE_FEED_FLYOUT_MENU.included == true)
                                    removeInstructions(insertIndex, 2)

                                addInstructions(
                                    insertIndex, """
                                        invoke-virtual {p2}, $customActionClass->getLabel()Ljava/lang/String;
                                        move-result-object v$charSequenceRegister
                                        """
                                )

                                val clickActionIndex = indexOfFirstInstructionOrThrow {
                                    opcode == Opcode.IPUT_OBJECT &&
                                            getReference<FieldReference>()?.let { fieldReference ->
                                                fieldReference.name == "j" &&
                                                        fieldReference.type == "Ljava/lang/Runnable;"
                                            } == true
                                }
                                val clickActionInstruction =
                                    getInstruction<TwoRegisterInstruction>(clickActionIndex)
                                val clickActionRegister = clickActionInstruction.registerA
                                val flyoutMenuItemRegister = clickActionInstruction.registerB
                                val clickActionReference =
                                    getInstruction<ReferenceInstruction>(clickActionIndex).reference

                                addInstructions(
                                    clickActionIndex + 1, """
                                        invoke-virtual {p2}, $customActionClass->getOnClickActionWithFlyoutMenuDismiss()Ljava/lang/Runnable;
                                        move-result-object v$clickActionRegister
                                        iput-object v$clickActionRegister, v$flyoutMenuItemRegister, $clickActionReference
                                        """
                                )
                            }
                    )
                }
            }
        }

        if (!is_19_11_or_greater) {
            // The type of the Shorts flyout menu is ListView.
            val dismissReference = with(
                bottomSheetMenuDismissFingerprint.methodOrThrow(
                    bottomSheetMenuListBuilderFingerprint
                )
            ) {
                val dismissIndex = indexOfDismissInstruction(this)
                getInstruction<ReferenceInstruction>(dismissIndex).reference
            }

            val legacyItemClick = "$EXTENSION_CUSTOM_ACTIONS_CLASS_DESCRIPTOR->onBottomSheetMenuItemClick" +
                "(Ljava/lang/Object;Ljava/lang/Object;Landroid/view/View;)Z"
            bottomSheetMenuItemClickFingerprint
                .methodOrThrow(bottomSheetMenuListBuilderFingerprint)
                .addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {p0 .. p2}, $legacyItemClick
                        move-result v0
                        if-eqz v0, :ignore
                        invoke-virtual {p0}, $dismissReference
                        return-void
                        :ignore
                        nop
                        """,
                )
        }

        // endregion

    }
}

/** The height of the bottom bar container is read here, by a method without parameters in 21.49 and later. */
private fun readsBottomBarContainerHeight(method: Method) =
    method.returnType == "I" &&
            method.parameters.isEmpty() &&
            method.containsLiteralInstruction(bottomBarContainer) &&
            method.indexOfFirstInstruction {
                getReference<MethodReference>()?.name == "getHeight"
            } >= 0

/** Replaces the height that [moveResultIndex], the move-result of reading the height, holds. */
private fun MutableMethod.hookNavigationBarHeight(moveResultIndex: Int) {
    val heightRegister = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

    addInstructions(
        moveResultIndex + 1, """
            invoke-static {v$heightRegister}, $SHORTS_CLASS_DESCRIPTOR->setNavigationBarHeight(I)I
            move-result v$heightRegister
            """
    )
}

private val shortsNavigationBarPatch = bytecodePatch(
    description = "shortsNavigationBarPatch"
) {
    dependsOn(
        navigationBarHookPatch,
        playerTypeHookPatch,
    )

    execute {
        var count = 0
        classDefForEach { classDef ->
            classDef.methods.filter { method ->
                method.returnType == "V" &&
                        method.accessFlags == AccessFlags.PUBLIC or AccessFlags.FINAL &&
                        method.parameters == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                        method.containsStringInstruction("r_pfvc") &&
                        method.containsLiteralInstruction(bottomBarContainer)
            }.forEach { method ->
                val mutableClass = mutableClassDefBy(classDef)
                mutableClass.findMutableMethodOf(method).apply {
                    val constIndex = indexOfFirstLiteralInstruction(bottomBarContainer)
                    val heightIndex = indexOfFirstInstruction(constIndex) {
                        getReference<MethodReference>()?.name == "getHeight"
                    }

                    if (heightIndex >= 0) {
                        hookNavigationBarHeight(heightIndex + 1)
                        count++
                    } else {
                        // 21.49+ reads the height of the bottom bar container in a separate method.
                        classDef.methods.filter(::readsBottomBarContainerHeight).forEach { getter ->
                            mutableClass.findMutableMethodOf(getter).apply {
                                hookNavigationBarHeight(
                                    indexOfFirstInstructionOrThrow(
                                        indexOfFirstLiteralInstructionOrThrow(bottomBarContainer)
                                    ) {
                                        getReference<MethodReference>()?.name == "getHeight"
                                    } + 1
                                )
                            }
                            count++
                        }
                    }
                }
            }
        }

        if (count == 0) throw PatchException("shortsNavigationBarPatch failed")

        addBottomBarContainerHook("$SHORTS_CLASS_DESCRIPTOR->setNavigationBar(Landroid/view/View;)V")
    }
}

private const val EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR =
    "$SHORTS_PATH/ShortsRepeatStatePatch;"

val shortsAutoplayPatch = bytecodePatch(
    description = "shortsAutoplayPatch",
) {
    dependsOn(
        engagementPanelHookPatch,
        settingsPatch,
        versionCheckPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        if (!is_20_16_or_greater) return@execute

        // Main activity is used to check if app is in pip mode.
        YouTubeActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR->" +
                    "setMainActivity(Landroid/app/Activity;)V",
        )

        var reelEnumClass : String

        ReelEnumConstructorFingerprint.let {
            reelEnumClass = it.originalClassDef.type

            it.method.addInstructions(
                it.instructionMatches.last().index,
                """
                    # Pass the first enum value to extension.
                    # Any enum value of this type will work.
                    sget-object v0, $reelEnumClass->a:$reelEnumClass
                    invoke-static { v0 }, $EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR->setYTShortsRepeatEnum(Ljava/lang/Enum;)V
                """
            )
        }

        val repeatFingerprint = reelPlaybackRepeatFingerprint()
        repeatFingerprint.method.apply {
            // The behavior enums are looked up from an ordinal value to an enum type.
            findInstructionIndicesReversedOrThrow(
                if (is_21_25_or_greater) {
                    methodCall(
                        returnType = reelEnumClass,
                        parameters = listOf("L", "L")
                    )
                } else if (is_21_10_or_greater) {
                    methodCall(
                        returnType = reelEnumClass,
                        parameters = listOf("L")
                    )
                } else {
                    methodCall(
                        definingClass = reelEnumClass,
                        returnType = reelEnumClass,
                        parameters = listOf("I")
                    )
                }
            ).forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index + 1).registerA

                addInstructions(
                    index + 2,
                    """
                        invoke-static {v$register}, $EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR->changeShortsRepeatBehavior(Ljava/lang/Enum;)Ljava/lang/Enum;
                        move-result-object v$register
                    """
                )
            }
        }

        if (is_21_17_or_greater) return@execute

        // As of YouTube 20.09, Google has removed the code for 'Autoplay' and 'Pause' from this method.
        // Manually restore the removed 'Autoplay' code.
        // Variable names are only a rough guess of what these methods do.
        val userActionMethodReference = ReelPlaybackFingerprint.instructionMatches[1]
            .methodReference
        val reelSequenceControllerMethodReference = ReelPlaybackFingerprint.instructionMatches[2]
            .methodReference

        repeatFingerprint.method.apply {
            // Find the first call modified by extension code above.
            val extensionReturnResultIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_STATIC &&
                        getReference<MethodReference>()?.definingClass == EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR
            } + 1
            val enumRegister = getInstruction<OneRegisterInstruction>(extensionReturnResultIndex).registerA
            val getReelSequenceControllerIndex = indexOfFirstInstructionOrThrow {
                val reference = getReference<FieldReference>()
                opcode == Opcode.IGET_OBJECT &&
                        reference?.definingClass == definingClass &&
                        reference.type == reelSequenceControllerMethodReference.definingClass
            }
            val getReelSequenceControllerReference = getInstruction<ReferenceInstruction>(
                getReelSequenceControllerIndex).reference

            // Add a helper method to avoid finding multiple free registers.
            // If enum is autoplay then method performs autoplay and returns null,
            // otherwise returns the same enum.
            val helperClass = definingClass
            val helperName = "patch_handleAutoPlay"
            val helperReturnType = "Ljava/lang/Enum;"
            val helperMethod = ImmutableMethod(
                helperClass,
                helperName,
                listOf(ImmutableMethodParameter("Ljava/lang/Enum;", null, null)),
                helperReturnType,
                AccessFlags.PRIVATE.value,
                null,
                null,
                MutableMethodImplementation(7),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p1 }, $EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR->isAutoPlay(Ljava/lang/Enum;)Z
                        move-result v0
                        if-eqz v0, :ignore
                        new-instance v0, ${userActionMethodReference.definingClass}
                        const/4 v1, 0x3
                        const/4 v2, 0x0
                        invoke-direct { v0, v1, v2, v2 }, $userActionMethodReference
                        iget-object v3, p0, $getReelSequenceControllerReference
                        invoke-virtual { v3, v0 }, $reelSequenceControllerMethodReference
                        const/4 v4, 0x0
                        return-object v4
                        :ignore
                        return-object p1
                    """
                )
            }
            repeatFingerprint.classDef.methods.add(helperMethod)

            addInstructionsWithLabels(
                extensionReturnResultIndex + 1,
                """
                    invoke-direct { p0, v$enumRegister }, $helperClass->$helperName(Ljava/lang/Enum;)$helperReturnType
                    move-result-object v$enumRegister
                    if-nez v$enumRegister, :ignore
                    return-void     # Autoplay was performed.
                    :ignore
                    nop
                """
            )
        }
    }
}

private val shortsRepeatPatch = bytecodePatch(
    description = "shortsRepeatPatch"
) {
    execute {
        dependsOn(
            mainActivityResolvePatch,
            versionCheckPatch,
        )

        if (is_20_16_or_greater) return@execute

        injectOnCreateMethodCall(
            EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR,
            "setMainActivity"
        )

        val endScreenReference = with(reelEnumConstructorFingerprint.methodOrThrow()) {
            val endScreenStringIndex =
                indexOfFirstStringInstructionOrThrow("REEL_LOOP_BEHAVIOR_END_SCREEN")
            val endScreenReferenceIndex =
                indexOfFirstInstructionOrThrow(endScreenStringIndex, Opcode.SPUT_OBJECT)

            getInstruction<ReferenceInstruction>(endScreenReferenceIndex).reference.toString()
        }

        lateinit var insertMethod: MutableMethod
        lateinit var insertClassDef: MutableClass
        var insertMethodFound = false

        if (is_20_16_or_greater) {
            reelPlaybackRepeatFingerprint2016.matchOrThrow().let {
                insertMethod = it.method
                insertClassDef = it.classDef
            }
        } else if (is_18_49_or_greater) {
            reelPlaybackRepeatFingerprint.matchOrThrow().let {
                insertMethod = it.method
                insertClassDef = it.classDef
            }
        } else {
            val isInsertMethod: Method.() -> Boolean = {
                parameters.size == 1 &&
                        parameterTypes.first().startsWith("L") &&
                        returnType == "V" &&
                        indexOfFirstInstruction {
                            getReference<FieldReference>()?.toString() == endScreenReference
                        } >= 0
            }

            classDefForEach { classDef ->
                if (!insertMethodFound) {
                    classDef.methods.forEach { method ->
                        if (method.isInsertMethod()) {
                            insertMethodFound = true
                            insertClassDef = mutableClassDefBy(classDef)
                            insertMethod = insertClassDef.findMutableMethodOf(method)
                        }
                    }
                }
            }
        }

        val enumMethod =
            reelEnumStaticFingerprint.methodOrThrow(reelEnumConstructorFingerprint)

        reelEnumConstructorFingerprint.methodOrThrow().apply {
            implementation!!.instructions
                .withIndex()
                .filter { (_, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    instruction.opcode == Opcode.SPUT_OBJECT &&
                            reference is FieldReference &&
                            reference.type == enumMethod.definingClass
                }
                .map { (index, instruction) ->
                    index to (instruction as ReferenceInstruction).reference
                }
                .reversed()
                .forEach { (index, reference) ->
                    addInstructions(
                        index + 1,
                        """
                            sget-object v0, $reference
                            invoke-static {v0}, $EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR->setYTShortsRepeatEnumLegacy(Ljava/lang/Enum;)V
                            """
                    )
                }
        }

        insertMethod.apply {
            implementation!!.instructions
                .withIndex()
                .filter { (_, instruction) ->
                    val reference =
                        (instruction as? ReferenceInstruction)?.reference
                    reference is MethodReference &&
                            MethodUtil.methodSignaturesMatch(enumMethod, reference)
                }
                .map { (index, _) -> index }
                .reversed()
                .forEach { index ->
                    val register =
                        getInstruction<OneRegisterInstruction>(index + 1).registerA

                    addInstructions(
                        index + 2, """
                            invoke-static {v$register}, $EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR->changeShortsRepeatBehavior(Ljava/lang/Enum;)Ljava/lang/Enum;
                            move-result-object v$register
                            """
                    )
                }
        }

        // As of YouTube 20.09, Google has removed the code for 'Autoplay' and 'Pause' from this method.
        // Manually restore the removed 'Autoplay' code.
        if (is_20_09_or_greater) {
            val (directReference, virtualReference) = with(
                reelPlaybackFingerprint.methodOrThrow(
                    videoIdFingerprintShorts
                )
            ) {
                val directIndex = indexOfInitializationInstruction(this)
                val virtualIndex = indexOfFirstInstructionOrThrow(directIndex) {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                            getReference<MethodReference>()?.parameterTypes?.size == 1
                }

                Pair(
                    getInstruction<ReferenceInstruction>(directIndex).reference as MethodReference,
                    getInstruction<ReferenceInstruction>(virtualIndex).reference as MethodReference
                )
            }

            insertMethod.apply {
                val extensionReturnResultIndex = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_STATIC &&
                            getReference<MethodReference>()?.definingClass == EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR
                } + 1
                val enumRegister =
                    getInstruction<OneRegisterInstruction>(extensionReturnResultIndex).registerA
                val getIndex = indexOfFirstInstructionOrThrow {
                    val reference = getReference<FieldReference>()
                    opcode == Opcode.IGET_OBJECT &&
                            reference?.definingClass == definingClass &&
                            reference.type == virtualReference.definingClass
                }
                val getReference = getInstruction<ReferenceInstruction>(getIndex).reference
                val helperClass = definingClass
                val helperName = "patch_handleAutoPlay"
                val helperReturnType = "Ljava/lang/Enum;"
                val helperMethod = ImmutableMethod(
                    helperClass,
                    helperName,
                    listOf(ImmutableMethodParameter("Ljava/lang/Enum;", null, null)),
                    helperReturnType,
                    AccessFlags.PRIVATE.value,
                    null,
                    null,
                    MutableMethodImplementation(7),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0, """
                            invoke-static {p1}, $EXTENSION_REPEAT_STATE_CLASS_DESCRIPTOR->isAutoPlay(Ljava/lang/Enum;)Z
                            move-result v0
                            if-eqz v0, :ignore
                            new-instance v0, ${directReference.definingClass}
                            const/4 v1, 0x3
                            const/4 v2, 0x0
                            invoke-direct {v0, v1, v2, v2}, $directReference
                            iget-object v3, p0, $getReference
                            invoke-virtual {v3, v0}, $virtualReference
                            const/4 v4, 0x0
                            return-object v4
                            :ignore
                            return-object p1
                            """
                    )
                }
                insertClassDef.methods.add(helperMethod)

                addInstructionsWithLabels(
                    extensionReturnResultIndex + 1, """
                        invoke-direct {p0, v$enumRegister}, $helperClass->$helperName(Ljava/lang/Enum;)$helperReturnType
                        move-result-object v$enumRegister
                        if-nez v$enumRegister, :ignore
                        return-void
                        :ignore
                        nop
                        """
                )
            }
        }

        if (is_19_34_or_greater) {
            shortsHUDFeatureFingerprint.injectLiteralInstructionBooleanCall(
                SHORTS_HUD_FEATURE_FLAG,
                "0x0"
            )
        }
    }
}

private val shortsTimeStampPatch = bytecodePatch(
    description = "shortsTimeStampPatch"
) {
    dependsOn(versionCheckPatch)

    execute {

        if (!is_19_34_or_greater || is_20_18_or_greater) {
            return@execute
        }

        // region patch for enable time stamp

        listOf(
            Triple(
                shortsTimeStampPrimarySecondaryFingerprint,
                TIME_STAMP_PRIMARY_FEATURE_FLAG,
                "enableShortsTimeStamp"
            ),
            Triple(
                shortsTimeStampPrimarySecondaryFingerprint,
                TIME_STAMP_SECONDARY_FEATURE_FLAG,
                "enableShortsTimeStamp"
            ),
            Triple(
                shortsTimeStampTertiaryFingerprint,
                TIME_STAMP_TERTIARY_FEATURE_FLAG,
                "enableShortsTimeStamp"
            ),
            Triple(
                shortsTimeStampQuaternaryFingerprint,
                TIME_STAMP_QUATERNARY_FEATURE_FLAG,
                "enableShortsTimeStamp"
            ),
            Triple(
                shortsTimeStampClearDisplayFingerprint,
                TIME_STAMP_CLEAR_DISPLAY_FEATURE_FLAG,
                "enableShortsTimeStampReverse"
            ),
            Triple(
                shortsClearModeFingerprint,
                CLEAR_MODE_FEATURE_FLAG,
                "enableShortsClearMode"
            ),
        ).forEach { (fingerprint, literalValue, methodName) ->
            fingerprint.injectLiteralInstructionBooleanCall(
                literalValue,
                "$SHORTS_CLASS_DESCRIPTOR->$methodName(Z)Z"
            )
        }

        shortsTimeStampPrimarySecondaryFingerprint.methodOrThrow().apply {
            val literalIndex =
                indexOfFirstLiteralInstructionOrThrow(TIME_STAMP_RELATIVE_INDEX_LITERAL)
            val literalRegister = getInstruction<OneRegisterInstruction>(literalIndex).registerA

            addInstructions(
                literalIndex + 1, """
                    invoke-static {v$literalRegister}, $SHORTS_CLASS_DESCRIPTOR->enableShortsTimeStamp(I)I
                    move-result v$literalRegister
                    """
            )
        }

        // endregion

        // Google hasn't finalized this feature, so the layout of the Shorts title and the Shorts timestamp overlap.
        // To fix the layout overlap issue, place the Shorts timestamp below the Shorts title.

        getContext().document("res/layout/consumption_feed_player_overlay.xml").use { document ->
            document.doRecursively loop@{ node ->
                if (node !is Element) return@loop

                node.getAttributeNode("android:id")?.let { attribute ->
                    if (attribute.textContent == "@id/reel_player_footer_container") {
                        // apktool and arsclib serialize the same effective namespace to different names
                        // we normalize it here by removing the yt: prefixed attribute if it exists, to
                        // avoid attribute collision
                        node.removeAttribute("yt:layout_constraintBottom_toTopOf")
                        node.setAttribute(
                            "app:layout_constraintBottom_toTopOf",
                            "@id/reel_vod_timestamps_container"
                        )
                    }
                }
            }
        }
    }
}

private val shortsToolBarPatch = bytecodePatch(
    description = "shortsToolBarPatch"
) {
    execute {
        if (!is_20_40_or_greater) {
            shortsToolBarFingerprint.matchOrThrow().let {
                it.method.apply {
                    val insertIndex = it.instructionMatches.first().index
                    val insertRegister = getInstruction<TwoRegisterInstruction>(insertIndex).registerA

                    addInstructions(
                        insertIndex, """
                            invoke-static {v$insertRegister}, $SHORTS_CLASS_DESCRIPTOR->hideShortsToolBar(Z)Z
                            move-result v$insertRegister
                            """
                    )
                }
            }
        }
    }
}

private const val EXTENSION_RETURN_YOUTUBE_CHANNEL_NAME_CLASS_DESCRIPTOR =
    "$UTILS_PATH/ReturnYouTubeChannelNamePatch;"

private const val BUTTON_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/ShortsButtonFilter;"
private const val SHELF_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/ShortsShelfFilter;"
private const val RETURN_YOUTUBE_CHANNEL_NAME_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/ReturnYouTubeChannelNameFilterPatch;"

@Suppress("unused")
val shortsComponentPatch = bytecodePatch(
    SHORTS_COMPONENTS.title,
    SHORTS_COMPONENTS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        settingsPatch,
        fixProtoLibraryPatch,

        shortsCustomActionsResourcesPatch,
        shortsRailButtonsResourcePatch,

        shortsAnimationPatch,
        shortsAutoplayPatch,
        shortsCustomActionsPatch,
        shortsNavigationBarPatch,
        shortsRepeatPatch,
        shortsTimeStampPatch,
        shortsToolBarPatch,

        commandRouterHookPatch,
        elementProtoParserHookPatch,
        engagementPanelHookPatch,
        lithoFilterPatch,
        lithoLayoutPatch,
        navigationBarHookPatch,
        openVideosFullscreenHookPatch,
        playbackStartDescriptorPatch,
        playerTypeHookPatch,
        sharedResourceIdPatch,
        textComponentPatch,
        versionCheckPatch,
        videoInformationPatch,
    )

    execute {
        fun MutableMethod.hideButtons(
            insertIndex: Int,
            descriptor: String
        ) {
            val insertRegister = getInstruction<OneRegisterInstruction>(insertIndex).registerA

            addInstructions(
                insertIndex + 1, """
                    invoke-static {v$insertRegister}, $SHORTS_CLASS_DESCRIPTOR->$descriptor
                    move-result-object v$insertRegister
                    """
            )
        }

        fun Pair<String, Fingerprint>.hideButton(
            id: Long,
            descriptor: String,
            reversed: Boolean
        ) {
            // Check the version before resolving the fingerprint: shortsButtonFingerprint is not
            // guaranteed to resolve on 21.39 and nothing is injected for 20.18+ anyway.
            if (is_20_18_or_greater) return
            methodOrThrow().apply {
                val constIndex = indexOfFirstLiteralInstructionOrThrow(id)
                val insertIndex = if (reversed)
                    indexOfFirstInstructionReversedOrThrow(constIndex, Opcode.CHECK_CAST)
                else
                    indexOfFirstInstructionOrThrow(constIndex, Opcode.CHECK_CAST)
                val insertRegister = getInstruction<OneRegisterInstruction>(insertIndex).registerA

                addInstruction(
                    insertIndex,
                    "invoke-static {v$insertRegister}, $SHORTS_CLASS_DESCRIPTOR->$descriptor(Landroid/view/View;)V"
                )
            }
        }

        fun Pair<String, Fingerprint>.hideButtons(
            id: Long,
            descriptor: String
        ) =
            methodOrThrow().apply {
                val constIndex = indexOfFirstLiteralInstructionOrThrow(id)
                val insertIndex = indexOfFirstInstructionOrThrow(constIndex, Opcode.CHECK_CAST)

                hideButtons(insertIndex, descriptor)
            }

        var settingArray = arrayOf(
            "PREFERENCE_SCREEN: SHORTS",
            "SETTINGS: SHORTS_COMPONENTS"
        )

        if (is_18_34_or_greater) {
            settingArray += "SETTINGS: SHORTS_CUSTOM_ACTIONS_SHARED"
            settingArray += "SETTINGS: SHORTS_CUSTOM_ACTIONS_TOOLBAR"
        }

        if (is_19_02_or_greater) {
            settingArray += "SETTINGS: SHORTS_CUSTOM_ACTIONS_FLYOUT_MENU"
        }

        if (is_19_34_or_greater) {
            settingArray += "SETTINGS: SHORTS_REPEAT_STATE_BACKGROUND"
        }

        if (is_19_34_or_greater && !is_20_18_or_greater) {
            settingArray += "SETTINGS: SHORTS_TIME_STAMP"
        }

        if (isPlayPauseFeedbackHooked) {
            settingArray += "SETTINGS: SHORTS_PLAY_PAUSE_BUTTON_BACKGROUND"
        }

        if (!is_20_40_or_greater) settingArray += "SETTINGS: SHORTS_HIDE_TOOLBAR"

        if (is_21_39_or_greater && hookShortsSpeedEducation()) {
            settingArray += "SETTINGS: HIDE_SHORTS_SPEED_EDUCATION"
        } else {
            printWarn("Hiding the Shorts 2× tutorial is not supported on this YouTube version.")
        }

        if (hookShortsMenuItemFilter()) {
            settingArray += "SETTINGS: SHORTS_MENU_ITEMS"
        } else {
            printWarn("Hiding Shorts menu items is not supported on this YouTube version.")
        }

        val railButtons = hookShortsRailButtons()
        if (railButtons.clearScreen) settingArray += "SETTINGS: SHORTS_CLEAR_SCREEN_BUTTON"
        if (railButtons.download) settingArray += "SETTINGS: SHORTS_DOWNLOAD_BUTTON"
        if (railButtons.description) settingArray += "SETTINGS: SHORTS_DESCRIPTION_BUTTON"
        if (railButtons.quality) settingArray += "SETTINGS: SHORTS_QUALITY_BUTTON"
        if (railButtons.viewCount) settingArray += "SETTINGS: SHORTS_VIEW_COUNT"

        // region patch for hide comments button (non-litho)

        shortsButtonFingerprint.hideButton(rightComment, "hideShortsCommentsButton", false)

        // endregion

        // region patch for hide like button (non-litho)

        // Resolve the fingerprint only when it is actually used (not on 20.18+, e.g. 21.39).
        if (!is_20_18_or_greater) shortsButtonFingerprint.methodOrThrow().apply {
            val insertIndex = indexOfFirstLiteralInstructionOrThrow(reelRightLikeIcon)
            val insertRegister = getInstruction<OneRegisterInstruction>(insertIndex).registerA
            val jumpIndex = indexOfFirstInstructionOrThrow(insertIndex, Opcode.CONST_CLASS) + 2

            addInstructionsWithLabels(
                insertIndex + 1, """
                    invoke-static {}, $SHORTS_CLASS_DESCRIPTOR->hideShortsLikeButton()Z
                    move-result v$insertRegister
                    if-nez v$insertRegister, :hide
                    const v$insertRegister, $reelRightLikeIcon
                    """, ExternalLabel("hide", getInstruction(jumpIndex))
            )
        }

        // endregion

        // region patch for hide sound button

        if (shortsPivotLegacyFingerprint.resolvable()) {
            // Legacy method.
            shortsPivotLegacyFingerprint.methodOrThrow().apply {
                val targetIndex =
                    indexOfFirstLiteralInstructionOrThrow(reelForcedMuteButton)
                val targetRegister = getInstruction<OneRegisterInstruction>(targetIndex).registerA

                val insertIndex = indexOfFirstInstructionReversedOrThrow(targetIndex, Opcode.IF_EQZ)
                val jumpIndex = indexOfFirstInstructionOrThrow(targetIndex, Opcode.GOTO)

                addInstructionsWithLabels(
                    insertIndex, """
                        invoke-static {}, $SHORTS_CLASS_DESCRIPTOR->hideShortsSoundButton()Z
                        move-result v$targetRegister
                        if-nez v$targetRegister, :hide
                        """, ExternalLabel("hide", getInstruction(jumpIndex))
                )
            }
        } else if (is_21_05_or_greater) {
            // YouTube 21.05+ no longer exposes the legacy sound-button dimension resource.
        } else if (reelPlayerRightPivotV2Size != -1L) {
            // Invoke Sound button dimen into extension.
            val smaliInstruction = """
                invoke-static {v$REGISTER_TEMPLATE_REPLACEMENT}, $SHORTS_CLASS_DESCRIPTOR->getShortsSoundButtonDimenId(I)I
                move-result v$REGISTER_TEMPLATE_REPLACEMENT
                """

            replaceLiteralInstructionCall(
                reelPlayerRightPivotV2Size,
                smaliInstruction
            )
        } else {
            throw PatchException("ReelPlayerRightPivotV2Size is not found")
        }

        // endregion

        // region patch for hide remix button (non-litho)

        shortsButtonFingerprint.hideButton(reelDynRemix, "hideShortsRemixButton", true)

        // endregion

        // region patch for hide share button (non-litho)

        shortsButtonFingerprint.hideButton(reelDynShare, "hideShortsShareButton", true)

        // endregion

        // region patch for hide subscribe button (non-litho)

        // This method is deprecated since YouTube v18.31.xx.
        if (!is_18_31_or_greater) {
            val subscriptionFieldReference =
                with(shortsSubscriptionsTabletParentFingerprint.methodOrThrow()) {
                    val targetIndex =
                        indexOfFirstLiteralInstructionOrThrow(reelPlayerFooter) - 1
                    (getInstruction<ReferenceInstruction>(targetIndex)).reference as FieldReference
                }
            shortsSubscriptionsTabletFingerprint.methodOrThrow(
                shortsSubscriptionsTabletParentFingerprint
            ).apply {
                implementation!!.instructions.filter { instruction ->
                    val fieldReference =
                        (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    instruction.opcode == Opcode.IGET &&
                            fieldReference == subscriptionFieldReference
                }.forEach { instruction ->
                    val insertIndex = implementation!!.instructions.indexOf(instruction) + 1
                    val register = (instruction as TwoRegisterInstruction).registerA

                    addInstructions(
                        insertIndex, """
                            invoke-static {v$register}, $SHORTS_CLASS_DESCRIPTOR->hideShortsSubscribeButton(I)I
                            move-result v$register
                            """
                    )
                }
            }
        }

        // endregion

        // region patch for hide paused header

        shortsPausedHeaderFingerprint.matchOrThrow().let {
            it.method.apply {
                val targetIndex = it.instructionMatches.last().index + 1
                val targetInstruction = getInstruction(targetIndex)
                val targetReference =
                    (targetInstruction as? ReferenceInstruction)?.reference as? MethodReference
                val useMethodWalker = targetInstruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        targetReference?.returnType == "V" &&
                        targetReference.parameterTypes.firstOrNull() == "Landroid/view/View;"

                if (useMethodWalker) {
                    // YouTube 18.29.38 ~ YouTube 19.28.42
                    getWalkerMethod(targetIndex).apply {
                        addInstructionsWithLabels(
                            0, """
                                invoke-static {}, $SHORTS_CLASS_DESCRIPTOR->hideShortsPausedHeader()Z
                                move-result v0
                                if-eqz v0, :show
                                return-void
                                """, ExternalLabel("show", getInstruction(0))
                        )
                    }
                } else {
                    // YouTube 19.29.42 ~
                    val insertIndex = it.instructionMatches.first().index
                    val insertRegister =
                        getInstruction<OneRegisterInstruction>(insertIndex).registerA

                    addInstructions(
                        insertIndex, """
                            invoke-static {v$insertRegister}, $SHORTS_CLASS_DESCRIPTOR->hideShortsPausedHeader(Z)Z
                            move-result v$insertRegister
                            """
                    )
                }
            }
        }

        // endregion

        // region patch for return shorts channel name

        hookSpannableString(
            EXTENSION_RETURN_YOUTUBE_CHANNEL_NAME_CLASS_DESCRIPTOR,
            "onCharSequenceLoaded"
        )

        hookShortsVideoInformation("$EXTENSION_RETURN_YOUTUBE_CHANNEL_NAME_CLASS_DESCRIPTOR->newShortsVideoStarted(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JZ)V")

        // endregion

        // region patch for restore shorts old player layout

        if (!is_19_25_or_greater) {
            shortsFullscreenFeatureFingerprint.injectLiteralInstructionBooleanCall(
                FULLSCREEN_FEATURE_FLAG,
                "$SHORTS_CLASS_DESCRIPTOR->restoreShortsOldPlayerLayout()Z"
            )
            settingArray += "SETTINGS: RESTORE_SHORTS_OLD_PLAYER_LAYOUT"
        }

        // endregion

        // region patch for open Shorts in regular player

        fun extensionInstructions(playbackStartRegister: Int, freeRegister: Int) =
            """
                invoke-virtual { v$playbackStartRegister }, $playbackStartVideoIdReference
                move-result-object v$freeRegister
                invoke-static { v$freeRegister }, $SHORTS_CLASS_DESCRIPTOR->openShortInRegularPlayer(Ljava/lang/String;)Z
                move-result v$freeRegister
                if-eqz v$freeRegister, :disabled
                return-void
                :disabled
                nop
            """

        if (is_21_04_or_greater) {
            ModernShortsPlaybackStartIntentFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p1
                    ${extensionInstructions(0, 1)}
                    """
            )
        } else if (is_19_25_or_greater) {
            shortsPlaybackStartIntentFingerprint.methodOrThrow().addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p1
                    ${extensionInstructions(0, 1)}
                    """
            )
        } else {
            shortsPlaybackStartIntentLegacyFingerprint.methodOrThrow().apply {
                val index = indexOfFirstInstructionOrThrow {
                    getReference<MethodReference>()?.returnType == PLAYBACK_START_DESCRIPTOR_CLASS_DESCRIPTOR
                }
                val freeRegister = getInstruction<FiveRegisterInstruction>(index).registerC
                val playbackStartRegister =
                    getInstruction<OneRegisterInstruction>(index + 1).registerA

                addInstructionsWithLabels(
                    index + 2,
                    extensionInstructions(playbackStartRegister, freeRegister)
                )
            }
        }

        // endregion

        // region Shorts overlay renderer

        // 21.49 uses native CSS templates. Leave both player flags under YouTube's control and
        // filter the overlay model itself. Earlier versions still use the Litho filters.
        if (is_21_49_or_greater) {
            hookElement("$BUTTON_FILTER_CLASS_DESCRIPTOR->hidePlayerOverlayComponents([B)[B")
        } else if (is_20_07_or_greater) {
            // Experimental Shorts player uses Android native buttons and not Litho,
            // and the layout is provided by the server.
            //
            // Since the buttons are native components and not Litho, it should be possible to
            // fix the RYD Shorts loading delay by asynchronously loading RYD and updating
            // the button text after RYD has loaded.
            shortsExperimentalPlayerFeatureFlagFingerprint.method.returnLate(false)

            // Experimental UI renderer must also be disabled since it requires the
            // experimental Shorts player.  If this is enabled but Shorts player
            // is disabled then the app crashes when the Shorts player is opened.
            renderNextUIFeatureFlagFingerprint.method.returnLate(false)
        }

        // endregion Shorts overlay renderer

        addLithoFilter(BUTTON_FILTER_CLASS_DESCRIPTOR)

        if (is_20_07_or_greater) {
            val layoutName = if (is_21_49_or_greater) "reel_watch_fragment_linear" else "reel_watch_fragment"
            shortsNavigationBarModeFingerprint(layoutName).match().let {
                val navigationBarField = it.instructionMatches.first().fieldReference
                val navigationBarModeField = it.instructionMatches[3].fieldReference

                // Both the Shorts pager and the individual page read this mode.
                Fingerprint(
                    filters = listOf(
                        fieldAccess(opcode = Opcode.IGET_OBJECT, reference = navigationBarField),
                        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
                        opcode(Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
                        fieldAccess(
                            opcode = Opcode.IGET,
                            reference = navigationBarModeField,
                            location = MatchAfterImmediately()
                        )
                    )
                ).matchAll().forEach { match ->
                    match.method.apply {
                        val modeIndex = match.instructionMatches.last().index
                        val modeRegister = getInstruction<TwoRegisterInstruction>(modeIndex).registerA
                        val modeHook = "$BUTTON_FILTER_CLASS_DESCRIPTOR->getNavigationBarMode(I)I"
                        addInstructions(
                            modeIndex + 1,
                            """
                                invoke-static { v$modeRegister }, $modeHook
                                move-result v$modeRegister
                            """
                        )

                        val configIndex = match.instructionMatches.first().index
                        val configRegister = getInstruction<TwoRegisterInstruction>(configIndex).registerB
                        addInstructionsAtControlFlowLabel(
                            configIndex,
                            "invoke-static { v$configRegister }, " +
                                    "$BUTTON_FILTER_CLASS_DESCRIPTOR->setReelWatchConfig" +
                                    "(Lcom/google/protobuf/MessageLite;)V"
                        )
                    }
                }
            }
        } else {
            printWarn("Restoring navigation below hidden Shorts preview comments requires YouTube 20.07 or newer.")
        }

        if (is_20_51_or_greater) {
            Fingerprint(
                filters = listOf(resourceLiteral(ResourceType.ID, "reel_bottom_action_bar_container"))
            ).matchAllMethodIndicesForEach { literalInstructionIndex ->
                val viewIndex = indexOfFirstInstruction(literalInstructionIndex) {
                    getReference<MethodReference>()?.name == "findViewById"
                } + 1
                if (viewIndex <= 0 || getInstruction(viewIndex).opcode != Opcode.MOVE_RESULT_OBJECT) {
                    return@matchAllMethodIndicesForEach
                }
                val viewRegister = getInstruction<OneRegisterInstruction>(viewIndex).registerA
                addInstruction(
                    viewIndex + 1,
                    "invoke-static { v$viewRegister }, " +
                            "$BUTTON_FILTER_CLASS_DESCRIPTOR->hideEmptyBottomActionBar(Landroid/view/View;)V"
                )
            }
        } else {
            printWarn("Collapsing the empty Shorts bottom action bar requires YouTube 20.51 or newer.")
        }

        addLithoFilter(SHELF_FILTER_CLASS_DESCRIPTOR)
        addLithoFilter(RETURN_YOUTUBE_CHANNEL_NAME_FILTER_CLASS_DESCRIPTOR)

        // region add settings

        addPreference(settingArray, SHORTS_COMPONENTS)

        // endregion

    }
}

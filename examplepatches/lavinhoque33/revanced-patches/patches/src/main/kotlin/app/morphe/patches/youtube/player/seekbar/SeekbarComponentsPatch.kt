/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-11-20, 2026-12-01, 2026-12-04 and 2026-12-11.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.player.seekbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.numberOfParameterRegistersLogical
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.drawable.addDrawableColorHook
import app.morphe.patches.shared.drawable.drawableColorHookPatch
import app.morphe.patches.shared.mapping.resourceMappingPatch
import app.morphe.patches.youtube.misc.chapters.chaptersHookPatch
import app.morphe.patches.youtube.misc.chapters.getTimelineMarkersArrayFingerprint
import app.morphe.patches.youtube.misc.chapters.TimelineMarkerFingerprint
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.PLAYER_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.extension.Constants.PLAYER_PATH
import app.morphe.patches.youtube.utils.flyoutmenu.flyoutMenuHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.SEEKBAR_COMPONENTS
import app.morphe.patches.youtube.utils.playerButtonsResourcesFingerprint
import app.morphe.patches.youtube.utils.playerButtonsVisibilityFingerprint
import app.morphe.patches.youtube.utils.playerSeekbarColorFingerprint
import app.morphe.patches.youtube.utils.playercontrols.playerControlsPatch
import app.morphe.patches.youtube.utils.playservice.is_19_25_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_34_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_49_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_28_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_37_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_04_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_02_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_12_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_21_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.resourceid.inlineTimeBarColorizedBarPlayedColorDark
import app.morphe.patches.youtube.utils.resourceid.inlineTimeBarPlayedNotHighlightedColor
import app.morphe.patches.youtube.utils.resourceid.reelTimeBarPlayedColor
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.resourceid.ytStaticBrandRed
import app.morphe.patches.youtube.utils.seekbar.shortsSeekbarPatch
import app.morphe.patches.youtube.utils.seekbarFingerprint
import app.morphe.patches.youtube.utils.seekbarOnDrawFingerprint
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.totalTimeFingerprint
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.cloneMutableAndPreserveParameters
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.findMutableMethodOf
import app.morphe.util.findMethodsOrThrow
import app.morphe.util.fingerprint.matchOrThrow
import app.morphe.util.fingerprint.methodOrThrow
import app.morphe.util.getWalkerMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.insertLiteralOverride
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter


private const val EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR =
    "$PLAYER_PATH/SeekbarColorPatch;"

@Suppress("unused")
val seekbarComponentsPatch = bytecodePatch(
    SEEKBAR_COMPONENTS.title,
    SEEKBAR_COMPONENTS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        drawableColorHookPatch,
        flyoutMenuHookPatch,
        sharedResourceIdPatch,
        settingsPatch,
        videoInformationPatch,
        versionCheckPatch,
        resourceMappingPatch,
        chaptersHookPatch,
        playerControlsPatch,
        shortsSeekbarPatch,
    )

    execute {
        installBufferedSeekbar()

        var settingArray = arrayOf(
            "PREFERENCE_SCREEN: PLAYER",
            "SETTINGS: SEEKBAR_COMPONENTS"
        )

        if (installPreciseSeekGestureSwitch()) {
            settingArray += "SETTINGS: DISABLE_PRECISE_SEEKING_GESTURE"
        } else {
            printWarn("\"Disable swipe-up precise seeking\" is not supported: native gesture or guide hook not found.")
        }

        val timeBarEntryPointButtons = installTimeBarEntryPointButtons()

        if (timeBarEntryPointButtons.chapters) {
            settingArray += "SETTINGS: HIDE_CHAPTERS_BUTTON"
        } else {
            printWarn(
                "\"Hide Chapters button\" is not supported: the chapter title visibility of the time bar was not found."
            )
        }

        if (timeBarEntryPointButtons.inThisVideo) {
            settingArray += "SETTINGS: HIDE_IN_THIS_VIDEO_BUTTON"
        } else {
            printWarn(
                "\"Hide 'In this video' button\" is not supported: " +
                    "the \"In this video\" visibility of the time bar was not found."
            )
        }

        if (installSmoothSeekbar()) {
            settingArray += "SETTINGS: SMOOTH_SEEKBAR"
        }

        // region patch for enable seekbar tapping patch

        if (is_21_04_or_greater) {
            val tapToSeekMethods = ModernOnTouchEventHandlerFingerprint.let {
                fun getReference(index: Int) = it.method.getInstruction<ReferenceInstruction>(index)
                    .reference as MethodReference

                listOf(
                    getReference(it.instructionMatches.first().index),
                    getReference(it.instructionMatches.last().index),
                )
            }

            ModernTapToSeekFingerprint.let {
                val insertIndex = it.instructionMatches.last().index + 1

                it.method.apply {
                    val thisInstanceRegister = getInstruction<FiveRegisterInstruction>(
                        insertIndex - 1
                    ).registerC
                    val xAxisRegister = getInstruction<FiveRegisterInstruction>(
                        it.instructionMatches[2].index
                    ).registerD
                    val freeRegister = findFreeRegister(
                        insertIndex, thisInstanceRegister, xAxisRegister
                    )
                    val oMethod = tapToSeekMethods[0]
                    val nMethod = tapToSeekMethods[1]

                    addInstructionsWithLabels(
                        insertIndex,
                        """
                            invoke-static { }, $PLAYER_CLASS_DESCRIPTOR->enableSeekbarTapping()Z
                            move-result v$freeRegister
                            if-eqz v$freeRegister, :disabled
                            invoke-virtual { v$thisInstanceRegister, v$xAxisRegister }, $oMethod
                            invoke-virtual { v$thisInstanceRegister, v$xAxisRegister }, $nMethod
                        """,
                        ExternalLabel("disabled", getInstruction(insertIndex)),
                    )
                }
            }

            // Disabled time bars ignore the event that ends a tap-opened scrub.
            // Complete it through the same methods used when the player controls are hidden.
            TimeBarCompleteHiddenScrubFingerprint.match().let {
                val isScrubbingMethod = it.instructionMatches.first().methodReference
                val completeScrubMethod = it.instructionMatches[3].methodReference
                val completeScrubHook = "$PLAYER_CLASS_DESCRIPTOR->" +
                        "shouldCompleteScrub(Landroid/view/View;Landroid/view/MotionEvent;)Z"

                it.method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p0, p1 }, $completeScrubHook
                        move-result v0
                        if-eqz v0, :ignore
                        invoke-virtual { p0 }, $isScrubbingMethod
                        move-result v0
                        if-eqz v0, :ignore
                        invoke-virtual { p0 }, $completeScrubMethod
                        :ignore
                        nop
                    """
                )
            }
        } else {
            printWarn("Disabled-timebar scrub completion requires YouTube 21.04+; keeping legacy tap-to-seek.")
            SeekbarTappingFingerprint.method.apply {
                val pointIndex = indexOfPointInstruction(this)
                val pointInstruction = getInstruction<FiveRegisterInstruction>(pointIndex)
                val freeRegister = pointInstruction.registerE
                val xAxisRegister = pointInstruction.registerD

                val tapSeekIndex = indexOfFirstInstructionOrThrow(pointIndex) {
                    val reference = getReference<MethodReference>()
                    opcode == Opcode.INVOKE_VIRTUAL &&
                            reference?.returnType == "V" &&
                            reference.parameterTypes.isEmpty()
                }
                val thisInstanceRegister =
                    getInstruction<FiveRegisterInstruction>(tapSeekIndex).registerC

                val tapSeekClass = getInstruction(tapSeekIndex)
                    .getReference<MethodReference>()!!
                    .definingClass

                val tapSeekMethods = findMethodsOrThrow(tapSeekClass)
                var pMethodCall = ""
                var oMethodCall = ""

                for (method in tapSeekMethods) {
                    if (method.implementation == null)
                        continue

                    val instructions = method.implementation!!.instructions
                    // here we make sure we actually find the method because it has more than 7 instructions
                    if (instructions.count() != 10)
                        continue

                    // we know that the 7th instruction has the opcode CONST_4
                    val instruction = instructions.elementAt(6)
                    if (instruction.opcode != Opcode.CONST_4)
                        continue

                    // the literal for this instruction has to be either 1 or 2
                    val literal = (instruction as NarrowLiteralInstruction).narrowLiteral

                    // method founds
                    if (literal == 1)
                        pMethodCall = "${method.definingClass}->${method.name}(I)V"
                    else if (literal == 2)
                        oMethodCall = "${method.definingClass}->${method.name}(I)V"
                }

                if (pMethodCall.isEmpty()) {
                    throw PatchException("pMethod not found")
                }
                if (oMethodCall.isEmpty()) {
                    throw PatchException("oMethod not found")
                }

                val insertIndex = tapSeekIndex + 1

                addInstructionsWithLabels(
                    insertIndex, """
                        invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->enableSeekbarTapping()Z
                        move-result v$freeRegister
                        if-eqz v$freeRegister, :disabled
                        invoke-virtual { v$thisInstanceRegister, v$xAxisRegister }, $pMethodCall
                        invoke-virtual { v$thisInstanceRegister, v$xAxisRegister }, $oMethodCall
                        """, ExternalLabel("disabled", getInstruction(insertIndex))
                )
            }
        }

        // endregion

        // region patch for append time stamps information

        // The native timestamp listener is assigned by callers of the time counter.
        // Wrap their listeners, only the timestamp container enables the menu behavior.
        val timeCounterClass = totalTimeFingerprint.methodOrThrow().definingClass
        var timestampListenerCount = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList()
                    ?: return@forEach

                if (instructions.none { instruction ->
                        instruction.getReference<FieldReference>()?.definingClass == timeCounterClass
                    }) return@forEach

                val listenerIndices = instructions.withIndex().filter { (_, instruction) ->
                    instruction.getReference<MethodReference>()?.let {
                        it.name == "setOnClickListener" &&
                            it.parameterTypes == listOf($$"Landroid/view/View$OnClickListener;")
                    } == true
                }

                if (listenerIndices.isEmpty()) return@forEach
                val mutableMethod = mutableClassDefBy(classDef).findMutableMethodOf(method)

                listenerIndices.forEach { (index, instruction) ->
                    timestampListenerCount++
                    val call = $$"$$PLAYER_CLASS_DESCRIPTOR->setTimestampClickListener(Landroid/view/View;Landroid/view/View$OnClickListener;)V"

                    val replacement = if (instruction is RegisterRangeInstruction) {
                        "invoke-static/range {v${instruction.startRegister} .. v${instruction.startRegister + 1}}, $call"
                    } else {
                        val registers = instruction as FiveRegisterInstruction
                        "invoke-static {v${registers.registerC}, v${registers.registerD}}, $call"
                    }

                    mutableMethod.replaceInstruction(index, replacement)
                }
            }
        }

        if (timestampListenerCount == 0) {
            throw PatchException("Timestamp click listener not found")
        }

        totalTimeFingerprint.methodOrThrow().apply {
            val charSequenceIndex = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.name == "getString"
            } + 1
            val charSequenceRegister =
                getInstruction<OneRegisterInstruction>(charSequenceIndex).registerA
            val textViewIndex = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.name == "getText"
            }
            val textViewRegister =
                getInstruction<FiveRegisterInstruction>(textViewIndex).registerC
            val appendTimestamp = "$PLAYER_CLASS_DESCRIPTOR->appendTimeStampInformation(" +
                "Ljava/lang/String;Landroid/view/View;)Ljava/lang/String;"

            addInstructions(
                textViewIndex, """
                    invoke-static {v$textViewRegister}, $PLAYER_CLASS_DESCRIPTOR->setContainerClickListener(Landroid/view/View;)V
                    invoke-static {v$charSequenceRegister, v$textViewRegister}, $appendTimestamp
                    move-result-object v$charSequenceRegister
                    """
            )
        }

        // endregion

        // region patch for seekbar color

        fun MutableMethod.addColorChangeInstructions(
            literal: Long,
            methodName: String = "getVideoPlayerSeekbarColor"
        ) {
            val index = indexOfFirstLiteralInstructionOrThrow(literal) + 2
            val insertIndex = indexOfFirstInstructionOrThrow(index, Opcode.MOVE_RESULT)
            val register = getInstruction<OneRegisterInstruction>(insertIndex).registerA

            addInstructions(
                insertIndex + 1, """
                    invoke-static {v$register}, $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->$methodName(I)I
                    move-result v$register
                    """
            )
        }

        playerSeekbarColorFingerprint.methodOrThrow().apply {
            addColorChangeInstructions(inlineTimeBarColorizedBarPlayedColorDark)
            addColorChangeInstructions(inlineTimeBarPlayedNotHighlightedColor)
        }

        ShortsSeekbarColorFingerprint.method.apply {
            addColorChangeInstructions(reelTimeBarPlayedColor)
        }

        ControlsOverlayStyleFingerprint.match().let {
            val walkerMethod =
                it.getWalkerMethod(it.instructionMatches.first().index + 1)
            walkerMethod.apply {
                val colorRegister = getInstruction<TwoRegisterInstruction>(0).registerA

                addInstructions(
                    0, """
                        invoke-static {v$colorRegister}, $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->getVideoPlayerSeekbarClickedColor(I)I
                        move-result v$colorRegister
                        """
                )
            }
        }

        addDrawableColorHook("$EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->getLithoColor(I)I")

        if (is_19_25_or_greater) {
            PlayerSeekbarGradientConfigFingerprint.method.insertLiteralOverride(
                PLAYER_SEEKBAR_GRADIENT_FEATURE_FLAG,
                "$EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->playerSeekbarGradientEnabled(Z)Z"
            )

            (if (is_20_37_or_greater) {
                arrayOf(PlayerSeekbarHandleColorSecondaryFingerprint)
            } else {
                arrayOf(
                    PlayerSeekbarHandleColorPrimaryFingerprint,
                    PlayerSeekbarHandleColorSecondaryFingerprint
                )
            }).forEach {
                it.method.addColorChangeInstructions(
                    ytStaticBrandRed,
                    "getVideoPlayerSeekbarColorAccent"
                )
            }
            // If hiding feed seekbar thumbnails, then turn off the Cairo gradient
            // of the watch history menu items as they use the same gradient as the
            // player and there is no easy way to distinguish which to use a transparent color.
            if (is_19_34_or_greater) {
                WatchHistoryMenuUseProgressDrawableFingerprint.method.apply {
                    val progressIndex = indexOfFirstInstructionOrThrow {
                        val reference = getReference<MethodReference>()
                        reference?.definingClass == "Landroid/widget/ProgressBar;" &&
                                reference.name == "setMax"
                    }
                    val index = indexOfFirstInstructionOrThrow(progressIndex, Opcode.MOVE_RESULT)
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    addInstructions(
                        index + 1,
                        """
                            invoke-static { v$register }, $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->showWatchHistoryProgressDrawable(Z)Z
                            move-result v$register
                            """
                    )
                }
            }

            LithoLinearGradientFingerprint.method.addInstructions(
                0,
                """
                    invoke-static/range { p4 .. p5 },  $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->getLithoLinearGradient([I[F)[I
                    move-result-object p4
                    """
            )

            val playerFingerprint: Fingerprint
            val checkGradientCoordinates: Boolean
            if (is_19_49_or_greater) {
                playerFingerprint = PlayerLinearGradientFingerprint
                checkGradientCoordinates = true
            } else {
                playerFingerprint = PlayerLinearGradientLegacyFingerprint
                checkGradientCoordinates = false
            }

            playerFingerprint.match().let {
                it.method.apply {
                    val index = it.instructionMatches.last().index
                    val register = getInstruction<OneRegisterInstruction>(index).registerA

                    addInstructions(
                        index + 1,
                        if (checkGradientCoordinates) {
                            """
                                invoke-static { v$register, p0, p1 }, $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->getPlayerLinearGradient([III)[I
                                move-result-object v$register
                                """
                        } else {
                            """
                                invoke-static { v$register }, $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->getPlayerLinearGradient([I)[I
                                move-result-object v$register
                                """
                        }
                    )
                }
            }

            // Adjust gradient seekbar bounds / positions
            val boundsFingerprint =
                if (is_19_49_or_greater) {
                    PlayerLinearGradientFingerprint
                } else {
                    SetBoundsFingerprint
                }

            boundsFingerprint.method.apply {
                val fillArrayDataIndices = findInstructionIndicesReversedOrThrow(Opcode.FILL_ARRAY_DATA)

                if (fillArrayDataIndices.isEmpty()) {
                    throw PatchException("No FILL_ARRAY_DATA instructions found in method: ${this.name}")
                }

                for (fillArrayIndex in fillArrayDataIndices) {
                    val newArrayIndex = indexOfFirstInstructionReversedOrThrow(fillArrayIndex, Opcode.NEW_ARRAY)

                    val arrayRegister = getInstruction<OneRegisterInstruction>(newArrayIndex).registerA

                    val smaliInstruction = """
                        invoke-static/range { v$arrayRegister }, $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->setSeekbarGradientPositions([F)V
                    """.trimIndent()

                    addInstruction(fillArrayIndex + 1, smaliInstruction)
                }
            }

            // Set seekbar thumb color
            SeekbarThumbFingerprint.method.apply {
                val instructions = implementation!!.instructions.toList()

                val lastMoveResultIndex = instructions.indexOfLast { it.opcode == Opcode.MOVE_RESULT }

                if (lastMoveResultIndex == -1) {
                    throw PatchException("Could not find the last move-result instruction")
                }

                val resultRegister = (instructions[lastMoveResultIndex] as? OneRegisterInstruction)?.registerA
                    ?: throw PatchException("Could not get the register used in the last move-result instruction")

                val smaliInstruction = """
                    invoke-static {}, $EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->setSeekbarThumbColor()I
                    move-result v$resultRegister
                """.trimIndent()

                addInstructions(lastMoveResultIndex + 1, smaliInstruction)
            }

            settingArray += "SETTINGS: CUSTOM_SEEKBAR_COLOR_ACCENT"

            // region apply seekbar custom color to splash screen animation.

            // Hook every splash initializer, including the activity delegate on 21.44+.
            val setAnimationIntMethod = LottieAnimationViewSetAnimationIntFingerprint.originalMethod
            val splashAnimationHook = "$EXTENSION_SEEKBAR_COLOR_CLASS_DESCRIPTOR->" +
                "setSplashAnimationLottie(${LOTTIE_ANIMATION_VIEW_CLASS_TYPE}I)V"

            LottieSplashAnimationInitializerFingerprint.matchAll()
                .distinctBy { it.originalMethod }
                .forEach { match ->
                    match.method.apply {
                        findInstructionIndicesReversedOrThrow {
                            getReference<MethodReference>() == setAnimationIntMethod
                        }.forEach { index ->
                            val instruction = getInstruction(index)
                            val replacement = if (instruction is RegisterRangeInstruction) {
                                val firstRegister = instruction.startRegister
                                "invoke-static/range { v$firstRegister .. v${firstRegister + 1} }, $splashAnimationHook"
                            } else {
                                val registers = instruction as FiveRegisterInstruction
                                "invoke-static { v${registers.registerC}, v${registers.registerD} }, $splashAnimationHook"
                            }

                            replaceInstruction(index, replacement)
                        }
                    }
                }

            // Add non obfuscated method aliases for `setAnimation(int)`
            // and `setAnimation(InputStream, String)` so extension code can call them.
            LottieAnimationViewSetAnimationIntFingerprint.classDef.methods.apply {
                val addedMethodName = "patch_setAnimation"
                val setAnimationIntName = LottieAnimationViewSetAnimationIntFingerprint
                    .originalMethod.name

                add(
                    ImmutableMethod(
                        LOTTIE_ANIMATION_VIEW_CLASS_TYPE,
                        addedMethodName,
                        listOf(ImmutableMethodParameter("I", null, null)),
                        "V",
                        AccessFlags.PUBLIC.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                invoke-virtual { p0, p1 }, Lcom/airbnb/lottie/LottieAnimationView;->$setAnimationIntName(I)V
                                return-void
                            """
                        )
                    }
                )

                val factoryStreamClass: String
                val factoryStreamName: String
                val factoryStreamReturnType: String
                LottieCompositionFactoryFromJsonInputStreamFingerprint.originalMethod.apply {
                    factoryStreamClass = definingClass
                    factoryStreamName = name
                    factoryStreamReturnType = returnType
                }
                val setAnimationStreamName = Fingerprint(
                    classFingerprint = LottieAnimationViewSetAnimationIntFingerprint,
                    returnType = "V",
                    parameters = listOf(factoryStreamReturnType)
                ).method.name

                add(
                    ImmutableMethod(
                        LOTTIE_ANIMATION_VIEW_CLASS_TYPE,
                        addedMethodName,
                        listOf(
                            ImmutableMethodParameter("Ljava/io/InputStream;", null, null),
                            ImmutableMethodParameter("Ljava/lang/String;", null, null)
                        ),
                        "V",
                        AccessFlags.PUBLIC.value,
                        null,
                        null,
                        MutableMethodImplementation(4)
                    ).toMutable().apply {
                        // 21.02+ method is private. Cannot easily change the access flags to public
                        // because that breaks unrelated opcode that uses invoke-direct and not invoke-virtual.
                        val methodOpcode = if (is_21_02_or_greater) "invoke-direct" else "invoke-virtual"

                        addInstructions(
                            0,
                            """
                                invoke-static { p1, p2 }, $factoryStreamClass->$factoryStreamName(Ljava/io/InputStream;Ljava/lang/String;)$factoryStreamReturnType
                                move-result-object v0
                                $methodOpcode { p0, v0}, Lcom/airbnb/lottie/LottieAnimationView;->$setAnimationStreamName($factoryStreamReturnType)V
                                return-void
                            """
                        )
                    }
                )
            }

            // endregion
        }


        // region patch for hide chapter

        if (is_21_04_or_greater) {
            val timelineMarkerClassType = TimelineMarkerFingerprint.classDef.type
            getTimelineMarkersArrayFingerprint(timelineMarkerClassType).let { match ->
                val method = match.method.cloneMutableAndPreserveParameters(match.classDef)
                val featureFlagRegister = method.implementation!!.registerCount - method.numberOfParameterRegisters
                val insertIndex = method.numberOfParameterRegistersLogical

                method.addInstructionsWithLabels(
                    insertIndex, """
                        invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->disableSeekbarChapters()Z
                        move-result v$featureFlagRegister
                        if-eqz v$featureFlagRegister, :show
                        const/4 v$featureFlagRegister, 0x0
                        new-array v$featureFlagRegister, v$featureFlagRegister, [$timelineMarkerClassType
                        return-object v$featureFlagRegister
                        """, ExternalLabel("show", method.getInstruction(insertIndex))
                )
            }
        } else {
            TimelineMarkerArrayFingerprint.method.apply {
                addInstructionsWithLabels(
                    0, """
                        invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->disableSeekbarChapters()Z
                        move-result v0
                        if-eqz v0, :show
                        const/4 v0, 0x0
                        new-array v0, v0, [Lcom/google/android/libraries/youtube/player/features/overlay/timebar/TimelineMarker;
                        return-object v0
                        """, ExternalLabel("show", getInstruction(0))
                )
            }
        }

        playerButtonsVisibilityFingerprint.methodOrThrow(playerButtonsResourcesFingerprint).apply {
            val freeRegister = implementation!!.registerCount - parameters.size - 2
            val viewIndex = indexOfFirstInstructionOrThrow(Opcode.INVOKE_INTERFACE)
            val viewRegister = getInstruction<FiveRegisterInstruction>(viewIndex).registerD

            addInstructionsWithLabels(
                viewIndex, """
                    invoke-static {v$viewRegister}, $PLAYER_CLASS_DESCRIPTOR->hideSeekbarChapterLabel(Landroid/view/View;)Z
                    move-result v$freeRegister
                    if-eqz v$freeRegister, :ignore
                    return-void
                    """, ExternalLabel("ignore", getInstruction(viewIndex))
            )
        }

        // endregion

        // region patch for hide seekbar

        seekbarOnDrawFingerprint.methodOrThrow(seekbarFingerprint).apply {
            addInstructionsWithLabels(
                0, """
                    invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->hideSeekbar()Z
                    move-result v0
                    if-eqz v0, :show
                    return-void
                    """, ExternalLabel("show", getInstruction(0))
            )
        }

        // endregion

        // region patch for fullscreen large seekbar

        if (is_20_28_or_greater) {
            // 21.39: the feature flag (45691569) no longer exists in the app (the behavior was
            // removed/hardcoded), so there is nothing to hook. Skip instead of failing the patch.
            val largeSeekbarMatches = runCatching {
                FullscreenLargeSeekbarFeatureFlagFingerprint.matchAll()
            }.getOrNull().orEmpty()

            if (largeSeekbarMatches.isEmpty()) {
                // 21.39: flag removed; the large style is a boolean field on the seekbar state class
                // (Larco;->B), written by FullscreenLargeSeekbarStateWriterFingerprint. It is true only in
                // fullscreen, so every reader keeps it only when the setting is on.
                val stateWriter = runCatching {
                    FullscreenLargeSeekbarStateWriterFingerprint.matchAll()
                }.getOrNull().orEmpty().singleOrNull()

                if (stateWriter == null) {
                    printWarn("\"Enable fullscreen large seekbar\" is not supported in this version. Use YouTube versions up to 21.39.")
                } else {
                    val stateFieldReference = stateWriter.method.getInstruction<ReferenceInstruction>(
                        stateWriter.instructionMatches[9].index
                    ).reference.toString()

                    val readers = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.ClassDef, com.android.tools.smali.dexlib2.iface.Method>>()
                    classDefForEach { classDef ->
                        classDef.methods.forEach { method ->
                            if (method.implementation?.instructions?.any {
                                    it.opcode == Opcode.IGET_BOOLEAN &&
                                            it.getReference<FieldReference>()?.toString() == stateFieldReference
                                } == true
                            ) {
                                readers += classDef to method
                            }
                        }
                    }

                    if (readers.isEmpty()) {
                        printWarn("\"Enable fullscreen large seekbar\" is not supported in this version. Use YouTube versions up to 21.39.")
                    }

                    readers.forEach { (classDef, method) ->
                        mutableClassDefBy(classDef).findMutableMethodOf(method).apply {
                            val readerIndices = implementation!!.instructions.withIndex().filter { (_, instruction) ->
                                instruction.opcode == Opcode.IGET_BOOLEAN &&
                                        instruction.getReference<FieldReference>()?.toString() == stateFieldReference
                            }.map { it.index }

                            // Reverse order so earlier indices stay valid.
                            readerIndices.asReversed().forEach { index ->
                                val register = getInstruction<TwoRegisterInstruction>(index).registerA
                                addInstructions(
                                    index + 1,
                                    """
                                        invoke-static/range { v$register .. v$register }, $PLAYER_CLASS_DESCRIPTOR->useFullscreenLargeSeekbarState(Z)Z
                                        move-result v$register
                                    """
                                )
                            }
                        }
                    }
                }
            }

            largeSeekbarMatches.forEach {
                it.method.insertLiteralOverride(
                    it.instructionMatches.first().index,
                    "$PLAYER_CLASS_DESCRIPTOR->useFullscreenLargeSeekbar(Z)Z"
                )
            }
        }

        // endregion

        // region patch for hide time stamp

        TimeCounterFingerprint.match(playerSeekbarColorFingerprint.matchOrThrow().classDef).method.apply {
            addInstructionsWithLabels(
                0, """
                    invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->hideTimeStamp()Z
                    move-result v0
                    if-eqz v0, :show
                    return-void
                    """, ExternalLabel("show", getInstruction(0))
            )
        }

        // endregion


        // region patch for livestream dvr

        VideoStreamingDataAllowSeekingFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN).forEach { returnIndex ->
                val returnRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA

                addInstructionsAtControlFlowLabel(
                    returnIndex,
                    """
                        invoke-static { v$returnRegister }, Lapp/morphe/extension/youtube/patches/LivestreamDVRPatch;->enableLivestreamDVR(Z)Z
                        move-result v$returnRegister
                    """
                )
            }
        }

        FormatStreamModelMaxDVRDurationFingerprint.method.apply {
            val index = FormatStreamModelMaxDVRDurationFingerprint.instructionMatches.last().index
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstructions(
                index,
                """
                    invoke-static { v$register, v${register + 1} }, Lapp/morphe/extension/youtube/patches/LivestreamDVRPatch;->overrideMaxDVRDurationSeconds(D)D
                    move-result-wide v$register
                """
            )
        }

        settingArray += "SETTINGS: LIVESTREAM_DVR"

        // endregion

        // region patch for seekbar thumbnail preview

        val updatePointMethodRef = SeekbarUpdatePointFingerprint.instructionMatches[1]
            .getInstruction<ReferenceInstruction>().getReference<MethodReference>()!!
        val previewPatch = "Lapp/morphe/extension/youtube/patches/SeekbarThumbnailPreviewPatch;"
        val preparePreview = "$previewPatch->prepareThumbnailPreview" +
                "(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/graphics/Point;"
        val updatePreview = "$previewPatch->updateThumbnailPreview(Landroid/view/View;Landroid/graphics/Point;)V"

        val seekbarTouchMethod = SeekbarHandlerOnTouchFingerprint.method
        val pointWriter = mutableClassDefBy(seekbarTouchMethod.definingClass).methods.singleOrNull {
            it.name == updatePointMethodRef.name &&
                    it.parameterTypes == updatePointMethodRef.parameterTypes &&
                    it.returnType == updatePointMethodRef.returnType &&
                    it.implementation != null
        }
        if (pointWriter == null) {
            printWarn("Seekbar thumbnails: no concrete seekbar point writer; keeping native previews.")
        } else {
            pointWriter.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, " +
                        "$previewPatch->bindThumbnailCoordinates(Landroid/view/View;Landroid/graphics/Point;)V"
            )

            seekbarTouchMethod.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p0, p1 }, $preparePreview
                        move-result-object v0
                        if-eqz v0, :skip_thumbnail_preview
                        invoke-interface { p0, v0 }, $updatePointMethodRef
                        invoke-static { p0, v0 }, $updatePreview
                    """,
                    ExternalLabel("skip_thumbnail_preview", getInstruction(0))
                )
            }

            // The slide path must resolve the actual timebar only after the same eligibility check.
            SlideSeekbarHandlerOnTouchFingerprint.method.apply {
                fun getSeekbarReference(index: Int) = SlideSeekbarGetViewControllerFingerprint
                    .instructionMatches[index].getInstruction<ReferenceInstruction>().getReference<FieldReference>()!!

                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p1, p2 }, $preparePreview
                        move-result-object v1
                        if-eqz v1, :skip_thumbnail_preview
                        iget-object v0, p0, ${getSeekbarReference(0)}
                        iget-object v0, v0, ${getSeekbarReference(1)}
                        iget-object v0, v0, ${getSeekbarReference(3)}
                        invoke-interface { v0, v1 }, $updatePointMethodRef
                        invoke-static { p1, v1 }, $updatePreview
                    """,
                    ExternalLabel("skip_thumbnail_preview", getInstruction(0))
                )
            }

            SeekbarFineScrubbingBitmapFingerprint.method.addInstruction(
                1,
                "invoke-static { p1 }, $previewPatch->setFineScrubbingPreviewBitmap(Landroid/graphics/Bitmap;)V"
            )
        }

        StoryboardFrameRegionFingerprint.matchOrNull()?.let {
            val rectIndex = it.instructionMatches[1].index
            val rectRegister = it.instructionMatches[1].getInstruction<OneRegisterInstruction>().registerA
            val decoderRegister = it.instructionMatches[2].getInstruction<FiveRegisterInstruction>().registerC

            it.method.addInstruction(
                rectIndex + 1,
                "invoke-static { v$rectRegister, v$decoderRegister }, " +
                    "Lapp/morphe/extension/youtube/patches/SeekbarThumbnailPreviewPatch;->" +
                    "fixStoryboardFrameRect(Landroid/graphics/Rect;Landroid/graphics/BitmapRegionDecoder;)V"
            )
        } ?: printWarn("Storyboard rectangle correction is not supported in this version.")

        if (pointWriter != null) {
            val bigBoardsUpdate = if (is_21_12_or_greater) {
                SeekbarBigBoardsUpdateFingerprint
            } else {
                SeekbarBigBoardsUpdateLegacyFingerprint
            }
            bigBoardsUpdate.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $previewPatch->disableBigBoardUpdate()Z
                    move-result v0
                    if-eqz v0, :allow_big_board_update
                    const/4 v0, 0x0
                    return v0
                    :allow_big_board_update
                    nop
                """
            )
        }

        // Match the video size instead of fitting a zoomed video inside the preview.
        (if (is_21_49_or_greater) {
            SeekbarBigBoardsScrubFingerprint
        } else {
            SeekbarBigBoardsScrubLegacyFingerprint
        }).let {
            val previewField = it.classDef.fields.single { field ->
                field.type == "Landroid/widget/ImageView;"
            }
            val seekMethod = it.instructionMatches.first().getInstruction<ReferenceInstruction>().reference

            it.method.apply {
                val index = indexOfFirstInstructionReversedOrThrow {
                    opcode == Opcode.INVOKE_DIRECT && getReference<MethodReference>() == seekMethod
                }
                val register = findFreeRegister(index)

                addInstructions(
                    index,
                    """
                        iget-object v$register, p0, $previewField
                        invoke-static { v$register }, Lapp/morphe/extension/youtube/patches/SeekbarThumbnailPreviewPatch;->setBigBoardScale(Landroid/widget/ImageView;)V
                    """
                )
            }
        }

        if (pointWriter != null && is_21_21_or_greater) {
            ShortsDisableSeekbarThumbnailsFeatureFlagFingerprint.matchAll().forEach {
                it.method.insertLiteralOverride(
                    it.instructionMatches.first().index,
                    "Lapp/morphe/extension/youtube/patches/SeekbarThumbnailPreviewPatch;->disableShortsSeekbarThumbnails(Z)Z"
                )
            }
        }

        // The scrub preview of Shorts is the one of the app, not the RVX popup. It has its own border.
        val shortsPreviewBorderHook = "Lapp/morphe/extension/youtube/patches/SeekbarThumbnailPreviewPatch;->" +
                "updateShortsPreviewBorder(Landroid/view/View;)V"
        val shortsPreviewTime = ShortsScrubbedPreviewTimeFingerprint.matchOrNull()
        val shortsPreviewTimeModern = ShortsScrubbedPreviewTimeModernFingerprint.matchOrNull()
        if (shortsPreviewTime != null) {
            shortsPreviewTime.method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $shortsPreviewBorderHook")
        } else if (shortsPreviewTimeModern != null) {
            // The only subclass of this controller is the one of the Shorts player.
            val viewIndex = shortsPreviewTimeModern.instructionMatches[1].index
            val viewRegister = shortsPreviewTimeModern.method
                .getInstruction<OneRegisterInstruction>(viewIndex).registerA
            shortsPreviewTimeModern.method.addInstruction(
                viewIndex + 1,
                "invoke-static { v$viewRegister }, $shortsPreviewBorderHook"
            )
        } else {
            printWarn("Shorts seekbar thumbnail border: the Shorts scrub preview was not found.")
        }

        // endregion

        // Replace the circle last, preserving the color, preview and SponsorBlock hook anchors.
        CustomSeekbarThumbOnDrawFingerprint.clearMatch()
        CustomSeekbarThumbOnDrawFingerprint.let {
            it.method.apply {
                val drawCircleIndex = it.instructionMatches.last().index
                val drawCircle = getInstruction<FiveRegisterInstruction>(drawCircleIndex)

                replaceInstruction(
                    drawCircleIndex,
                    "invoke-static { v${drawCircle.registerC}, v${drawCircle.registerD}, " +
                        "v${drawCircle.registerE}, v${drawCircle.registerF}, v${drawCircle.registerG} }, " +
                        "Lapp/morphe/extension/youtube/patches/CustomSeekbarThumbPatch;->" +
                        "drawCircle(Landroid/graphics/Canvas;FFFLandroid/graphics/Paint;)V"
                )
                addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, " +
                        "Lapp/morphe/extension/youtube/patches/CustomSeekbarThumbPatch;->" +
                        "setSeekbarView(Landroid/view/View;)V"
                )
            }
        }

        // region add settings

        addPreference(settingArray, SEEKBAR_COMPONENTS)

        // endregion

    }
}

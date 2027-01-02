/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavinhoque33, 2026-11-14.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.misc.backgroundplayback

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

import app.morphe.util.matchAllMethodIndicesForEach
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.mapping.resourceMappingPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.MISC_PATH
import app.morphe.patches.youtube.utils.extension.Constants.SHARED_PATH
import app.morphe.patches.youtube.utils.fix.mediasession.installBackgroundNotificationHooks
import app.morphe.patches.youtube.utils.patch.PatchList.REMOVE_BACKGROUND_PLAYBACK_RESTRICTIONS
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.playservice.is_19_34_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_49_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_51_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_15_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_30_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_41_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_46_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.video.information.onCreateHook
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.getWalkerMethod
import app.morphe.util.insertLiteralOverride
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$MISC_PATH/BackgroundPlaybackPatch;"

private const val EXTENSION_BACKGROUND_PLAYBACK_SETTING_INTERFACE =
    "$MISC_PATH/BackgroundPlaybackPatch\$BackgroundPlaybackSetting;"

private fun BytecodePatchContext.disableCairoFragmentRegistration() {
    val closeCallback = BackgroundPlaybackManagerCairoFragmentParentFingerprint.match()
    val managerField = closeCallback.instructionMatches.first {
        it.instruction.opcode == Opcode.IGET_OBJECT
    }.instruction.getReference<FieldReference>()!!
    val activeFragmentField = closeCallback.instructionMatches.first {
        it.instruction.opcode == Opcode.IPUT_OBJECT
    }.instruction.getReference<FieldReference>()!!

    BackgroundPlaybackManagerCairoFragmentLifecycleFingerprint(managerField, activeFragmentField)
        .matchAll(closeCallback.originalClassDef, 2..2)
        .forEach { lifecycle ->
            // Keep super calls and subscription cleanup. Only undo the now-unconditional manager wiring,
            // which is the same block that the disabled Cairo flag skipped on older versions.
            lifecycle.method.removeInstruction(lifecycle.instructionMatches.last().index)
            lifecycle.method.removeInstruction(lifecycle.instructionMatches[1].index)
        }
}

@Suppress("unused", "DEPRECATION")
val backgroundPlaybackPatch = bytecodePatch(
    REMOVE_BACKGROUND_PLAYBACK_RESTRICTIONS.title,
    REMOVE_BACKGROUND_PLAYBACK_RESTRICTIONS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        playerTypeHookPatch,
        videoInformationPatch,
        settingsPatch,
        resourceMappingPatch,
        versionCheckPatch,
    )

    execute {

        arrayOf(
            BackgroundPlaybackManagerFingerprint to "isBackgroundPlaybackAllowed",
            BackgroundPlaybackManagerShortsFingerprint to "isBackgroundShortsPlaybackAllowed",
        ).forEach { (fingerprint, extensionsMethod) ->
            fingerprint.matchSingle().method.apply {
                findInstructionIndicesReversedOrThrow(Opcode.RETURN).forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA

                    addInstructionsAtControlFlowLabel(
                        index,
                        """
                            invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->$extensionsMethod(Z)Z
                            move-result v$register 
                        """,
                    )
                }
            }
        }

        // Enable background playback option in YouTube settings
        val settingsBooleanMethod = BackgroundPlaybackSettingsFingerprint.matchOrNull()?.let { match ->
            val booleanCalls = match.originalMethod.instructions.withIndex().filter {
                it.value.getReference<MethodReference>()?.returnType == "Z"
            }

            match.method.getWalkerMethod(booleanCalls.elementAt(1).index)
        } ?: BackgroundPlaybackSettingsModernFingerprint.let {
            it.method.getWalkerMethod(it.instructionMatches.first().index)
        }

        settingsBooleanMethod.returnEarly(true)

        // Force allowing background play for Shorts.
        ShortsBackgroundPlaybackFeatureFlagFingerprint.matchSingle().method.insertLiteralOverride(
            SHORTS_BACKGROUND_PLAYBACK_FEATURE_FLAG,
            "$EXTENSION_CLASS_DESCRIPTOR->isBackgroundShortsPlaybackAllowed(Z)Z"
        )

        // Fix PiP mode issue.
        if (is_19_34_or_greater) {
            // 21.39 inlines the flag getter; 21.41 removes its lifecycle checks altogether.
            val inlinedFlagMatches = BackgroundPlaybackManagerCairoFragmentInlinedFlagFingerprint
                .matchAllOrNull(BackgroundPlaybackManagerCairoFragmentParentFingerprint.originalClassDef)
                .orEmpty()

            if (is_21_41_or_greater) {
                disableCairoFragmentRegistration()
            } else if (inlinedFlagMatches.isNotEmpty()) {
                inlinedFlagMatches.forEach {
                    it.method.insertLiteralOverride(
                        it.instructionMatches.last().index,
                        false
                    )
                }
            } else {
                arrayOf(
                    BackgroundPlaybackManagerCairoFragmentPrimaryFingerprint,
                    BackgroundPlaybackManagerCairoFragmentSecondaryFingerprint,
                ).forEach { fingerprint ->
                    fingerprint.match(BackgroundPlaybackManagerCairoFragmentParentFingerprint.originalClassDef)
                        .let {
                            it.method.apply {
                                val insertIndex = it.instructionMatches.first().index + 4
                                val insertRegister =
                                    getInstruction<OneRegisterInstruction>(insertIndex).registerA

                                addInstruction(
                                    insertIndex,
                                    "const/4 v$insertRegister, 0x0"
                                )
                            }
                        }
                }
            }

            // 21.39: pip_input_consumer feature flag was removed; skip when absent.
            // There is nothing to override as the flag no longer exists there.
            runCatching {
                PipInputConsumerFeatureFlagFingerprint.matchSingle().method
            }.getOrNull()?.insertLiteralOverride(
                PIP_INPUT_CONSUMER_FEATURE_FLAG,
                false,
            )
        }

        // Prevents playback from resuming if it was interrupted from the notification
        // and the app was subsequently brought to the foreground.
        if (is_21_15_or_greater) {
            // The same flag resumes the video when a Short opened over it is closed, so it is only
            // overridden where the main activity goes to the background and returns to the foreground
            // (https://github.com/MorpheApp/morphe-patches/issues/2506).
            //
            // If the background playback setting of YouTube does not allow background playback,
            // the app pauses the video when it goes to the background, and the flag keeps the value
            // of the account so the video resumes when the app returns to the foreground
            // (https://github.com/MorpheApp/morphe-patches/issues/4639).
            // The extension reads the setting with a method added to the setting class.
            backgroundPlaybackSettingConstructorFingerprint(
                settingClassType = backgroundPlaybackSettingFingerprint().originalClassDef.type,
                settingStoreType = backgroundPlaybackSettingFingerprint().instructionMatches.first()
                    .methodReference.definingClass,
                audioManagerType = BackgroundPlaybackSettingAllowedFingerprint.originalMethod
                    .parameterTypes[1].toString()
            ).let {
                // After the super constructor call, before the register of 'this' can be reused.
                it.method.addInstruction(
                    it.instructionMatches.first().index + 1,
                    "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->" +
                            "setBackgroundPlaybackSetting($EXTENSION_BACKGROUND_PLAYBACK_SETTING_INTERFACE)V"
                )
            }

            backgroundPlaybackSettingFingerprint().classDef.apply {
                interfaces.add(EXTENSION_BACKGROUND_PLAYBACK_SETTING_INTERFACE)
                methods.add(
                    ImmutableMethod(
                        type,
                        "patch_isBackgroundPlaybackAllowed",
                        listOf(),
                        "Z",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                invoke-virtual { p0 }, ${backgroundPlaybackSettingFingerprint().method}
                                move-result v0
                                return v0
                            """
                        )
                    }
                )
            }

            val override = "$EXTENSION_CLASS_DESCRIPTOR->isAutomaticForegroundPlaybackAllowed(Z)Z"
            val backgroundedClasses = PlayingWhenBackgroundedFingerprint.matchAll()
                .map { it.classDef }
                .distinctBy { it.type }

            if (is_21_30_or_greater) {
                backgroundedClasses.forEach { classDef ->
                    AutomaticForegroundPlaybackResumeFeatureFlagFingerprint.matchAll(classDef).forEach { match ->
                        match.method.insertLiteralOverride(match.instructionMatches.first().index, override)
                    }
                }
            } else {
                // 21.29 and older read the flag with a single accessor method.
                backgroundedClasses.forEach { classDef ->
                    automaticForegroundPlaybackResumeFlagAccessorCallFingerprint(classDef.type)
                        .matchAllMethodIndicesForEach { index ->
                            val register = getInstruction<OneRegisterInstruction>(index + 1).registerA

                            addInstructions(
                                index + 2,
                                """
                                    invoke-static { v$register }, $override
                                    move-result v$register
                                """
                            )
                        }
                }
            }
        }

        // Prevents playback from pausing when the overlay video settings is invoked.
        if (is_20_49_or_greater) {
            AutomaticPlaybackPausedInFlyoutFeatureFlagFingerprint.matchAll().forEach {
                it.method.insertLiteralOverride(
                    it.instructionMatches.first().index,
                    "$EXTENSION_CLASS_DESCRIPTOR->isAutomaticPlaybackPauseInFlyout(Z)Z"
                )
            }
        }

        // Publish media-session state even if the notification artwork could not be loaded.
        if (is_20_51_or_greater) {
            MediaSessionArtworkStateFingerprint.let {
                it.method.apply {
                    val noChangeIndex = it.instructionMatches.first { match ->
                        match.instruction.opcode == Opcode.CONST_4
                    }.index
                    val register = getInstruction<OneRegisterInstruction>(noChangeIndex).registerA
                    val change = getInstruction<NarrowLiteralInstruction>(
                        it.instructionMatches.last().index
                    ).narrowLiteral
                    replaceInstruction(noChangeIndex, "const v$register, $change")
                }
            }
        } else {
            printWarn("Background notification artwork fix requires YouTube 20.51 or newer; skipped.")
        }

        // Force allowing background play for videos labeled for kids.
        if (is_21_46_or_greater) {
            KidsBackgroundPlaybackPolicyControllerFingerprint
        } else {
            KidsBackgroundPlaybackPolicyControllerLegacyFingerprint
        }.method.returnEarly()

        onCreateHook(EXTENSION_CLASS_DESCRIPTOR, "initialize")

        // region add settings

        if (installBackgroundNotificationHooks()) {
            addPreference(arrayOf("SETTINGS: MEDIA_NOTIFICATION_ONLY_IN_BACKGROUND"))
        } else {
            printWarn("Media notification only in background unavailable: missing playback or media session hooks.")
        }

        // VideoInformation marks the controller bridge as supported only after installing native pause.
        val pauseSupport = mutableClassDefBy("$SHARED_PATH/VideoInformation;").methods
            .single { it.name == "isPauseVideoSupported" }
            .implementation?.instructions?.firstOrNull() as? NarrowLiteralInstruction
        if (pauseSupport?.narrowLiteral == 1) {
            addPreference(arrayOf("SETTINGS: AUTO_PAUSE_ON_SCREEN_LOCK"))
        } else {
            printWarn("Auto pause on screen lock unavailable: YouTube's pause controller was not found.")
        }

        addPreference(
            arrayOf("PREFERENCE_SCREEN: SHORTS", "SETTINGS: DISABLE_SHORTS_BACKGROUND_PLAYBACK"),
            REMOVE_BACKGROUND_PLAYBACK_RESTRICTIONS
        )

        // endregion

    }
}

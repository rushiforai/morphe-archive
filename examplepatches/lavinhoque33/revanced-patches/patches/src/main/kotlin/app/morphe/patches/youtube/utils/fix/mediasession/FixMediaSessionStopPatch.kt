/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.utils.fix.mediasession

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.playservice.is_21_42_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.indexOfFirstInstructionReversed
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/FixMediaSessionStopPatch;"
private const val BACKGROUND_PLAYBACK_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/FixMediaSessionStopPatch$BackgroundPlayback;"

/**
 * Fixes https://github.com/MorpheApp/morphe-patches/issues/4762.
 *
 * All players share one media session and one background playback. A player that did not start
 * the session can stop them, for example the player of the comment replies panel when the panel is closed.
 * The media notification goes away, and the background player service is stopped. When the app goes
 * to the background, the service is started again from the background, and Android mutes the audio
 * of a service started from the background (seen on Android 17), while the video keeps playing.
 *
 * The player that starts the session is its owner, and a session stop or a background playback stop
 * from another player is ignored. 21.42+ has an A/B flag that does the same for the session stop only.
 */
internal val fixMediaSessionStopPatch = bytecodePatch {
    dependsOn(
        sharedExtensionPatch,
        versionCheckPatch,
    )

    execute {
        val sessionClass = MediaSessionStartFingerprint.originalClassDef.type
        val startMethodName = MediaSessionStartFingerprint.originalMethod.name
        val playerClass = playerMediaSessionStartFingerprint(sessionClass, startMethodName)
            .originalClassDef.type

        /**
         * Calls the extension method with the player that calls the method,
         * right before the player reads the object of the method from its field (the register
         * of the player can be reused for the object). Calls that are not made by a player are not changed.
         */
        fun hookPlayerCalls(
            definingClass: String,
            methodName: String,
            parameters: List<String>,
            extensionMethod: String
        ) {
            val call = methodCall(
                definingClass = definingClass,
                name = methodName,
                parameters = parameters,
                returnType = "V"
            )
            val playerField = fieldAccess(
                opcode = Opcode.IGET_OBJECT,
                definingClass = playerClass,
                type = definingClass
            )

            methodCallFingerprint(definingClass, methodName, parameters).matchAll().forEach { match ->
                match.method.apply {
                    // Several calls can use the object read once.
                    findInstructionIndicesReversedOrThrow(call).map { callIndex ->
                        indexOfFirstInstructionReversed(callIndex) {
                            playerField.matches(match.method, this)
                        }
                    }.filter { it >= 0 }.distinct().sortedDescending().forEach { fieldIndex ->
                        val playerRegister = getInstruction<TwoRegisterInstruction>(fieldIndex).registerB

                        // The field read can be a jump target.
                        addInstructionsAtControlFlowLabel(
                            fieldIndex,
                            "invoke-static/range { v$playerRegister .. v$playerRegister }, " +
                                "$EXTENSION_CLASS->$extensionMethod(Ljava/lang/Object;)V"
                        )
                    }
                }
            }
        }

        hookPlayerCalls(sessionClass, startMethodName, listOf(), "setMediaSessionOwner")

        if (!installAndroid17Handoff()) {
            printWarn("Android 17 background playback handoff unavailable on this YouTube version.")
        }

        BackgroundPlaybackStopFingerprint.let {
            hookPlayerCalls(
                it.originalClassDef.type,
                it.originalMethod.name,
                listOf(),
                "setBackgroundPlaybackStoppingPlayer"
            )

            it.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->isBackgroundPlaybackStopAllowed()Z
                    move-result v0
                    if-nez v0, :stop
                    return-void
                    :stop
                    nop
                """
            )
        }

        if (is_21_42_or_greater) {
            MediaSessionOwnerFeatureFlagFingerprint.method.insertLiteralOverride(
                MEDIA_SESSION_OWNER_FEATURE_FLAG,
                true
            )
            return@execute
        }

        hookPlayerCalls(
            sessionClass,
            MediaSessionStopFingerprint.originalMethod.name,
            listOf("Z"),
            "setMediaSessionStoppingPlayer"
        )

        MediaSessionStopFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->isMediaSessionStopAllowed(Z)Z
                move-result v0
                if-nez v0, :stop
                return-void
                :stop
                nop
            """
        )
    }
}

/**
 * Promotes the background service on pause, while Android still considers the activity visible.
 * Resolve all hooks before editing so unsupported APKs retain the media-session ownership fix.
 */
context(context: BytecodePatchContext)
private fun installAndroid17Handoff(): Boolean {
    val stop = BackgroundPlaybackStopFingerprint.matchOrNull() ?: return false
    val controller = stop.originalClassDef
    val state = BackgroundTransitionStateFingerprint.matchOrNull(stop.originalMethod) ?: return false
    val foreground = BackgroundPlaybackToForegroundFingerprint.matchOrNull(controller) ?: return false

    val eligibilityCheck = foreground.instructionMatches[1].getInstruction<ReferenceInstruction>()
    val eligibility = eligibilityCheck.reference as MethodReference
    val prepare = backgroundPlaybackPrepareFingerprint(eligibility, foreground.originalMethod)
        .matchOrNull(controller) ?: return false
    val transitionState = state.instructionMatches.first().getInstruction<ReferenceInstruction>()
        .reference as FieldReference
    val constructor = backgroundPlaybackConstructorFingerprint(transitionState).matchOrNull(controller) ?: return false
    val pause = MainActivityOnPauseFingerprint.methodOrNull ?: return false
    val onStop = MainActivityOnStopFingerprint.methodOrNull ?: return false

    val constructorReturns = constructor.method.findInstructionIndicesReversed(Opcode.RETURN_VOID)
    val stopReturns = onStop.findInstructionIndicesReversed(Opcode.RETURN_VOID)
    if (constructorReturns.isEmpty() || stopReturns.isEmpty()) return false

    val idle = constructor.instructionMatches.first().getInstruction<NarrowLiteralInstruction>().narrowLiteral
    val playing = foreground.instructionMatches[4].getInstruction<ReferenceInstruction>().reference
    val visibilityRead = foreground.instructionMatches[7]
    val visibilityRegister = visibilityRead.getInstruction<TwoRegisterInstruction>().registerA

    stop.classDef.apply {
        interfaces.add(BACKGROUND_PLAYBACK_INTERFACE)

        fun addDelegate(name: String, target: Method) {
            val invoke = if (AccessFlags.PRIVATE.isSet(target.accessFlags)) "invoke-direct" else "invoke-virtual"

            addBridge(name, emptyList(), "V", 1, "$invoke { p0 }, $target\nreturn-void")
        }

        addDelegate("patch_stop", stop.originalMethod)
        addDelegate("patch_prepare", prepare.originalMethod)
        addDelegate("patch_moveToForeground", foreground.originalMethod)

        val invokeEligibility = if (eligibilityCheck.opcode == Opcode.INVOKE_DIRECT) {
            "invoke-direct"
        } else {
            "invoke-virtual"
        }
        addBridge(
            "patch_canPlayInBackground", emptyList(), "Z", 2,
            """
                $invokeEligibility { p0 }, $eligibility
                move-result v0
                return v0
            """
        )
        addBridge(
            "patch_isPlaying", emptyList(), "Z", 2,
            """
                iget-boolean v0, p0, $playing
                return v0
            """
        )
        addBridge(
            "patch_isIdle", emptyList(), "Z", 3,
            """
                iget v0, p0, $transitionState
                const/4 v1, $idle
                if-ne v0, v1, :not_idle
                const/4 v0, 0x1
                return v0
                :not_idle
                const/4 v0, 0x0
                return v0
            """
        )
    }

    constructorReturns.forEach { index ->
        constructor.method.addInstructionsAtControlFlowLabel(
            index,
            "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->setBackgroundPlayback($BACKGROUND_PLAYBACK_INTERFACE)V"
        )
    }

    val visibilityOverride = "$EXTENSION_CLASS->isAppInBackground(Z)Z"
    foreground.method.addInstructions(
        visibilityRead.index + 1,
        """
            invoke-static/range { v$visibilityRegister .. v$visibilityRegister }, $visibilityOverride
            move-result v$visibilityRegister
        """
    )

    pause.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onMainActivityPaused(Landroid/app/Activity;)V"
    )
    stopReturns.forEach { index ->
        onStop.addInstructionsAtControlFlowLabel(
            index,
            "invoke-static { }, $EXTENSION_CLASS->onMainActivityStopped()V"
        )
    }
    return true
}

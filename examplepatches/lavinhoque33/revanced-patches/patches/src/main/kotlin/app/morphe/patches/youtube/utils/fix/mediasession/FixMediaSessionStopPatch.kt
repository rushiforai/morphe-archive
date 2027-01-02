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
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/FixMediaSessionStopPatch;"
private const val NOTIFICATION_PLAYBACK_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/FixMediaSessionStopPatch$NotificationPlayback;"
private const val MEDIA_SESSION_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/FixMediaSessionStopPatch$MediaSession;"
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

/** Only the background playback patch opts into notification suppression, even with imported preferences. */
context(context: BytecodePatchContext)
internal fun installBackgroundNotificationHooks(): Boolean {
    val stop = BackgroundPlaybackStopFingerprint
    if (BACKGROUND_PLAYBACK_INTERFACE !in stop.classDef.interfaces) return false

    val controller = stop.originalClassDef
    val foreground = BackgroundPlaybackToForegroundFingerprint.matchOrNull(controller) ?: return false
    val eligibility = foreground.instructionMatches[1].getInstruction<ReferenceInstruction>().reference as MethodReference
    val prepare = backgroundPlaybackPrepareFingerprint(eligibility, foreground.originalMethod)
        .matchOrNull(controller)?.method ?: return false
    if ((prepare.implementation?.registerCount ?: 0) < 2) return false

    val resume = MainActivityOnResumeFingerprint.methodOrNull ?: return false
    val onStop = MainActivityOnStopFingerprint.methodOrNull ?: return false
    val pipCallbacks = listOf(
        listOf("Z"),
        listOf("Z", "Landroid/content/res/Configuration;")
    ).mapNotNull { pictureInPictureChangedFingerprint(it).methodOrNull }
    if (pipCallbacks.isEmpty()) return false

    val cleanup = BackgroundServiceCleanupFingerprint.matchOrNull(stop.originalMethod) ?: return false
    val hide = cleanup.instructionMatches[1].getInstruction<ReferenceInstruction>().reference as MethodReference
    val unbind = cleanup.instructionMatches[2].getInstruction<ReferenceInstruction>().reference as MethodReference
    unbindServiceFingerprint(unbind.name).matchOrNull(controller) ?: return false
    val hideCall = when (hide.parameterTypes.map { it.toString() }) {
        emptyList<String>() -> "invoke-direct { p0 }, $hide"
        listOf("Z") -> "const/4 v0, 0x1\ninvoke-direct { p0, v0 }, $hide"
        else -> return false
    }

    val start = MediaSessionStartFingerprint
    val check = MediaSessionActiveCheckFingerprint.matchOrNull(start.originalMethod) ?: return false
    val session = check.instructionMatches[0].getInstruction<ReferenceInstruction>().reference as FieldReference
    val active = check.instructionMatches[1].getInstruction<ReferenceInstruction>()
    if (active.opcode != Opcode.INVOKE_VIRTUAL) return false
    val constructor = MediaSessionConstructorFingerprint.matchOrNull(start.originalClassDef) ?: return false

    // A watch player taking over an inline video can inherit its inactive session. A previous owner
    // would prevent the current player from stopping a session started by the pause hook.
    val clearOwner = if (is_21_42_or_greater) {
        val change = MediaSessionOwnerChangedFingerprint.matchOrNull() ?: return false
        val owner = change.instructionMatches.last().getInstruction<ReferenceInstruction>().reference as FieldReference
        if (owner.definingClass != start.originalClassDef.type) return false
        "const/4 v0, 0x0\niput-object v0, p0, $owner"
    } else {
        ""
    }

    val state = BackgroundTransitionStateFingerprint.matchOrNull(stop.originalMethod) ?: return false
    val transition = state.instructionMatches.first().getInstruction<ReferenceInstruction>().reference as FieldReference
    val visibility = foreground.instructionMatches[7].getInstruction<ReferenceInstruction>().reference as FieldReference
    val connected = backgroundServiceConnectedFingerprint(visibility).matchOrNull() ?: return false
    val visibilityRead = fieldAccess(opcode = Opcode.IGET_BOOLEAN, reference = visibility)
    val callbackReads = connected.method.findInstructionIndicesReversed(visibilityRead)
    if (callbackReads.size !in 1..2) return false

    // Newer builds have two ServiceConnection branches. The alternate one also checks the native
    // pending state before consulting app visibility, both on synchronous rebind and asynchronous connect.
    val alternate = alternatePromotionFingerprint(transition, visibility, eligibility).matchOrNull(controller)
    if ((callbackReads.size == 2) != (alternate != null)) return false
    if (alternate != null) {
        val pending = alternate.instructionMatches[1].getInstruction<NarrowLiteralInstruction>().narrowLiteral
        val constructorMatch = backgroundPlaybackConstructorFingerprint(transition).matchOrNull(controller)
            ?: return false
        val idle = constructorMatch.instructionMatches.first().getInstruction<NarrowLiteralInstruction>().narrowLiteral
        if (idle != 1 || pending != 2) return false
    }

    // On 21.13 the separate service manager promotes directly from the connection callback, without
    // reading visibility. Do not start this branch in-app or publish from a late callback.
    val managerStart = serviceActionFingerprint("START_SERVICE").matchOrNull(foreground.originalMethod)
    val managerPromote = serviceActionFingerprint("PROMOTE_TO_FOREGROUND").matchOrNull(connected.originalMethod)
    if ((managerStart == null) != (managerPromote == null)) return false

    managerStart?.let { it.method.guardServiceAction(it.instructionMatches.first().index) }
    managerPromote?.let { it.method.guardServiceAction(it.instructionMatches.first().index) }
    callbackReads.forEach {
        connected.method.overridePromotionRead(it, "isPublicationRequested(Z)Z")
    }
    alternate?.let {
        // The prepare path also checks visibility in reverse before its foreground-only fallback.
        prepare.findInstructionIndicesReversed(visibilityRead).forEach { index ->
            prepare.overridePromotionRead(index, "isPublicationRequested(Z)Z")
        }
        it.method.overridePromotionRead(it.instructionMatches[3].index, "isPublicationRequested(Z)Z")
        it.method.overridePromotionRead(it.instructionMatches.first().index, "promotionTransition(I)I")
    }

    // The transition can finish after all foreground lifecycle callbacks. Observe every state write,
    // including non-literal writes in the asynchronous transition path, and recheck on the main looper.
    val writeState = fieldAccess(opcode = Opcode.IPUT, reference = transition)
    stop.classDef.methods.forEach { method ->
        if (method.name != "<init>") {
            method.findInstructionIndicesReversed(writeState).forEach { index ->
                method.addInstruction(index + 1, "invoke-static { }, $EXTENSION_CLASS->onTransitionChanged()V")
            }
        }
    }

    start.classDef.apply {
        interfaces.add(MEDIA_SESSION_INTERFACE)
        addBridge(
            "patch_start", emptyList(), "V", 2,
            """
                $clearOwner
                invoke-virtual { p0 }, ${start.originalMethod}
                return-void
            """
        )
        addBridge(
            "patch_isActive", emptyList(), "Z", 2,
            """
                iget-object v0, p0, $session
                if-eqz v0, :inactive
                invoke-virtual { v0 }, ${active.reference}
                move-result v0
                return v0
                :inactive
                const/4 v0, 0x0
                return v0
            """
        )
    }

    constructor.method.addInstruction(
        constructor.instructionMatches.first().index + 1,
        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->setMediaSession($MEDIA_SESSION_INTERFACE)V"
    )
    stop.classDef.apply {
        interfaces.add(NOTIFICATION_PLAYBACK_INTERFACE)
        addBridge(
            "patch_dismissNotification", emptyList(), "V", 2,
            """
                $hideCall
                invoke-virtual { p0 }, $unbind
                return-void
            """
        )
    }
    resume.addInstruction(
        0, "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onMainActivityResumed(Landroid/app/Activity;)V"
    )
    onStop.addInstruction(
        0, "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onMainActivityStopping(Landroid/app/Activity;)V"
    )
    pipCallbacks.forEach {
        it.addInstruction(0, "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onPictureInPictureChanged(Z)V")
    }
    prepare.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $EXTENSION_CLASS->isBackgroundPlaybackPrepareAllowed()Z
            move-result v0
            if-nez v0, :prepare
            return-void
            :prepare
            nop
        """
    )
    return true
}

private fun MutableMethod.overridePromotionRead(index: Int, hook: String) {
    val register = getInstruction<TwoRegisterInstruction>(index).registerA
    addInstructions(
        index + 1,
        """
            invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->$hook
            move-result v$register
        """
    )
}

private fun MutableMethod.guardServiceAction(index: Int) {
    // The native const-string immediately overwrites this register.
    val register = getInstruction<OneRegisterInstruction>(index).registerA
    addInstructionsWithLabels(
        index,
        """
            invoke-static { }, $EXTENSION_CLASS->isBackgroundPlaybackPrepareAllowed()Z
            move-result v$register
            if-nez v$register, :allowed
            return-void
        """,
        ExternalLabel("allowed", getInstruction(index))
    )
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

    foreground.method.overridePromotionRead(visibilityRead.index, "isAppInBackground(Z)Z")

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

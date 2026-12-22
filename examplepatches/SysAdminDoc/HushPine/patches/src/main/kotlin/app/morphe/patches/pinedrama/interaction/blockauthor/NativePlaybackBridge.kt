/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.blockauthor

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.shared.OnRenderFirstFrameFingerprint
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.cloneMutable
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HOLD = "Lapp/morphe/extension/pinedrama/wellbeing/SessionPlaybackHold;"
internal const val PLAYER_CONTROLLER = "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;"
internal const val FEED_RECOMMEND_FRAGMENT = "Lcom/ss/android/ugc/aweme/feed/ui/FeedRecommendFragment;"
private const val KEY_EVENT = "Landroid/view/KeyEvent;"
internal const val RESUME_LOG = "resumePlay aid:"

/** One call as PineDrama makes it: the member and whether it goes through an interface. */
internal class NativeCall(val reference: MethodReference, val throughInterface: Boolean) {
    val invoke get() = if (throughInterface) "invoke-interface" else "invoke-virtual"
}

/**
 * The session hold's view of PineDrama's player: the video a PlayerController has on screen, the
 * controller's player manager, and that manager's pause and resume.
 *
 * <p>Every one of them is renamed by each build, the manager's getter included: TikTok keeps
 * `getPlayerManager()`, and PineDrama 48.2.3 calls it `LJIILJJIL()`. What stays put is where
 * PineDrama uses them itself:
 * - `PlayerController.pauseVideo()` asks itself for the current Aweme (its one no-argument call
 *   on itself returning one), fetches the manager (its one no-argument call on itself whose
 *   result type it then pauses on), and pauses (the one no-argument void call on that type);
 * - `FeedRecommendFragment.onDispatchKeyEvent(KeyEvent)`, the feed's space key, toggles with
 *   that same pause and the resume, the other no-argument void call on the manager's type;
 * - the resume in the manager's implementation, the class the toggle fetches the manager from,
 *   logs "resumePlay aid:", which is checked so a reshuffled toggle can't hand over some other call.
 */
internal class NativePlaybackMembers(
    val awemeGetter: NativeCall,
    val managerGetter: NativeCall,
    val manager: String,
    val pause: NativeCall,
    val resume: NativeCall,
    /** The manager's implementation, whose resume logs "resumePlay aid:". */
    val implementation: String,
)

private fun Method.calls(): List<Pair<Opcode, MethodReference>> =
    implementation?.instructions?.mapNotNull { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.let { instruction.opcode to it }
    } ?: emptyList()

private fun Method.hasString(value: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true

private fun Opcode.throughInterface() = this == Opcode.INVOKE_INTERFACE || this == Opcode.INVOKE_INTERFACE_RANGE

private fun List<Pair<Opcode, MethodReference>>.distinctCalls() = distinctBy { it.second.toString() }

/**
 * Reads the members off PineDrama's own two users of them. [methodsOf] gives a class's methods,
 * or null when the class isn't there; the patch reads the app with it, and the fixture test the
 * APKs, so both run this very code.
 */
internal fun resolveNativePlaybackMembers(
    pauseVideo: Method,
    keyToggle: Method,
    methodsOf: (String) -> Iterable<Method>?,
): NativePlaybackMembers {
    val pauseCalls = pauseVideo.calls()
    val getter = pauseCalls.filter { (_, it) ->
        it.definingClass == PLAYER_CONTROLLER && it.parameterTypes.isEmpty() && it.returnType == PLAYED_AWEME
    }.distinctCalls().singleOrPatchException("Session hold: pauseVideo's current-video getter")
    fun isCommandOn(type: String, reference: MethodReference) =
        reference.definingClass == type && reference.parameterTypes.isEmpty() && reference.returnType == "V"
    val managerGetter = pauseCalls.filter { (_, it) ->
        it.definingClass == PLAYER_CONTROLLER && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") &&
            pauseCalls.any { (_, call) -> isCommandOn(it.returnType, call) }
    }.distinctCalls().singleOrPatchException("Session hold: pauseVideo's player manager getter")
    val manager = managerGetter.second.returnType
    fun managerCommands(calls: List<Pair<Opcode, MethodReference>>) =
        calls.filter { (_, it) -> isCommandOn(manager, it) }.distinctCalls()
    val pause = managerCommands(pauseCalls).singleOrPatchException("Session hold: pauseVideo's pause on $manager")
    val toggleCalls = keyToggle.calls()
    val toggle = managerCommands(toggleCalls)
    if (toggle.none { it.second.toString() == pause.second.toString() }) {
        throw PatchException(
            "Session hold: the feed's space-key toggle doesn't call pauseVideo's pause " +
                "${pause.second}, so it can't name the resume beside it.",
        )
    }
    val resume = toggle.filter { it.second.toString() != pause.second.toString() }
        .singleOrPatchException("Session hold: the space-key toggle's resume on $manager")
    val implementation = toggleCalls.map { it.second }.filter {
        it.parameterTypes.isEmpty() && it.returnType == manager && it.definingClass != manager
    }.map { it.definingClass }.distinct()
        .singleOrPatchException("Session hold: the class the space-key toggle takes its player manager from")
    val implementationMethods = methodsOf(implementation)
        ?: throw PatchException("Session hold: $implementation, the player manager, isn't in this build.")
    if (implementationMethods.none {
            it.name == resume.second.name && it.parameterTypes.isEmpty() && it.returnType == "V" && it.hasString(RESUME_LOG)
        }
    ) {
        throw PatchException(
            "Session hold: $implementation.${resume.second.name}() doesn't log \"$RESUME_LOG\", so it " +
                "isn't the resume the hold would call.",
        )
    }
    return NativePlaybackMembers(
        awemeGetter = NativeCall(getter.second, getter.first.throughInterface()),
        managerGetter = NativeCall(managerGetter.second, managerGetter.first.throughInterface()),
        manager = manager,
        pause = NativeCall(pause.second, pause.first.throughInterface()),
        resume = NativeCall(resume.second, resume.first.throughInterface()),
        implementation = implementation,
    )
}

/** The implementation's own resume: the method the check above found logging the line. */
internal fun <M : Method> Iterable<M>.implementationResume(members: NativePlaybackMembers): M =
    filter {
        it.name == members.resume.reference.name && it.parameterTypes.isEmpty() && it.returnType == "V" &&
            it.hasString(RESUME_LOG)
    }.singleOrPatchException("Session hold: ${members.implementation}'s resume")

internal fun resolveNativePlayback(): NativePlaybackMembers {
    fun method(type: String, name: String, parameters: List<String>): Method =
        (classDefByOrNull(type) ?: throw PatchException("Session hold: $type isn't in this build."))
            .methods.filter { it.name == name && it.parameterTypes.map { p -> p.toString() } == parameters }
            .singleOrPatchException("Session hold: $type->$name")
    return resolveNativePlaybackMembers(
        pauseVideo = method(PLAYER_CONTROLLER, "pauseVideo", emptyList()),
        keyToggle = method(FEED_RECOMMEND_FRAGMENT, "onDispatchKeyEvent", listOf(KEY_EVENT)),
    ) { classDefByOrNull(it)?.methods }
}

/**
 * The p-register of the play method's one Aweme parameter: past `this` in p0 when the method has
 * one, and past every parameter before it, wide ones twice.
 */
internal fun Method.awemeParameterRegister(): Int {
    val parameters = parameterTypes.map(CharSequence::toString)
    val index = parameters.indexOf(PLAYED_AWEME)
    if (index < 0) throw PatchException("Session hold: the play method takes no Aweme.")
    val receiver = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return receiver + parameters.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }
}

/**
 * Puts the hold's question in front of PineDrama's own plays of a video the app lock has paused.
 * On a cold start the first video starts again a moment after the first-frame pause, and pausing
 * it after that start let it play for a moment, so the start itself is asked about:
 * PlayerController's play method, which the feed panel's resume, a new surface and a network
 * change all reach, and the manager implementation's resume, which PineDrama's feed events and
 * closing sheets call without it. The hold's own resume goes through.
 */
internal fun installSwitchPlayGuards(members: NativePlaybackMembers) {
    PlayerPlayFingerprint.method.apply {
        // The controller and its Aweme passed as one range, so the Aweme has to come right after.
        val aweme = awemeParameterRegister()
        if (aweme != 1) throw PatchException("Session hold: the play method's Aweme is p$aweme, not p1.")
        // A refused play answers the way the method's own casting check does: an empty string.
        guardAtEntry(
            "Session hold",
            "invoke-static/range { p0 .. p1 }, $HOLD->refusePlay(Ljava/lang/Object;Ljava/lang/Object;)Z",
            "const-string v0, \"\"\nreturn-object v0",
        )
    }
    mutableClassDefBy(members.implementation).methods.implementationResume(members).guardAtEntry(
        "Session hold",
        "invoke-static/range { p0 .. p0 }, $HOLD->refuseResume(Ljava/lang/Object;)Z",
        "return-void",
    )
}

/** Writes the members into the hold's four bridge methods, whose own bodies serve the tests. */
internal fun installNativePlayback(members: NativePlaybackMembers) {
    val hold = mutableClassDefBy(HOLD)
    fun rewrite(name: String, body: String) {
        val original = hold.methods.filter { it.name == name }
            .singleOrPatchException("Session hold: the hold's $name bridge")
        val bridge = original.cloneMutable(additionalRegisters = 1)
        hold.methods.remove(original)
        hold.methods.add(bridge)
        bridge.addInstructions(0, body)
    }
    rewrite("currentAweme", """
        check-cast p0, $PLAYER_CONTROLLER
        ${members.awemeGetter.invoke}/range {p0 .. p0}, ${members.awemeGetter.reference}
        move-result-object v0
        return-object v0
    """)
    rewrite("playerManager", """
        check-cast p0, $PLAYER_CONTROLLER
        ${members.managerGetter.invoke}/range {p0 .. p0}, ${members.managerGetter.reference}
        move-result-object v0
        return-object v0
    """)
    rewrite("pauseNative", """
        check-cast p0, ${members.manager}
        ${members.pause.invoke}/range {p0 .. p0}, ${members.pause.reference}
        const/4 v0, 0x1
        return v0
    """)
    rewrite("resumeNative", """
        check-cast p0, ${members.manager}
        ${members.resume.invoke}/range {p0 .. p0}, ${members.resume.reference}
        const/4 v0, 0x1
        return v0
    """)
}

/**
 * PineDrama's player as the session hold sees it: the video a PlayerController actually has on
 * screen, and that player's own pause and resume. The app lock stops the video through it, which
 * otherwise plays on with its sound under the lock's cover.
 */
internal val sessionPlaybackBridgePatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        // Everything is found before the first write, so a build that moved a member fails
        // before anything is half hooked.
        val nativePlayback = resolveNativePlayback()

        // A bind is not "this video is on screen": the feed binds the items either side of the
        // current one before the user reaches them. The player names the video that is actually
        // playing. p1 is that id, and p0 lets the hold pause the owning player without keeping
        // a player alive.
        PlayerProgressAidFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $HOLD->onPlayerProgress(Ljava/lang/Object;Ljava/lang/String;)V",
        )
        // A start's first video plays from its first frame, a second or two before its first
        // progress report, so the lock hears about the player here too.
        OnRenderFirstFrameFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $HOLD->onFirstFrame(Ljava/lang/Object;)V",
        )

        // The hold's pause and resume, the manager and the video it checks it is pausing. Their
        // names change with every build, so they are read off PineDrama's own pauseVideo and the
        // feed's space-key toggle and written into the hold's four bridge methods.
        installNativePlayback(nativePlayback)
        // And PineDrama's own plays of a video the lock paused are turned down until it hands
        // the video back, so a cold start's second play of the first video never starts it.
        installSwitchPlayGuards(nativePlayback)
    }
}

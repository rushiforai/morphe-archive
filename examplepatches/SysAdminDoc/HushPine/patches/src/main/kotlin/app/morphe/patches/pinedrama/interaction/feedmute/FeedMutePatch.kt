/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.feedmute

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.interaction.blockauthor.blockAuthorPatch
import app.morphe.patches.pinedrama.misc.extension.MainActivityOnCreateFingerprint
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.cloneMutable
import app.morphe.util.findMutableMethodOf
import app.morphe.util.singleOrPatchException
import app.morphe.util.writeRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Mute feed videos"
private const val FEED_MUTE = "Lapp/morphe/extension/pinedrama/playback/FeedMute;"
private const val HANDLER_THREAD = "Landroid/os/HandlerThread;"
private const val LOOPER = "Landroid/os/Looper;"
private const val HANDLER = "Landroid/os/Handler;"
private const val MESSAGE = "Landroid/os/Message;"

/**
 * PineDrama's members the extension's bridges call, all renamed by each build and read here off
 * PineDrama's own code:
 * - the feed engine's player field and the player type that declares `getSourceId()`, from the
 *   first thing the engine's play() reads off itself and casts;
 * - TTVideoEngine's public setIsMute forwarder, the `(Z)V` that calls the impl logging it;
 * - the player session's focus request, the `()V` beside its give-up that calls the manager's
 *   request, and the session's own give-up.
 */
internal class FeedMuteMembers(
    val engine: String,
    val playerField: FieldReference,
    val player: String,
    val setMute: MethodReference,
    val session: String,
    val sessionAbandon: String,
    val sessionRequest: String,
)

/**
 * The session's give-up as SimAudioFocusManager's checkStart callback sees it. The block reads
 * the session's on-switch (a static boolean) and its busy flag, then its manager, listener and
 * Handler, makes the manager's checkStart Handler if it has none, posts message 2 with a record of
 * the four, and clears the session's held flag and both volumes to -1f. Read whole so a build that
 * reshaped it is refused rather than called.
 */
internal class SessionAbandonBlock(
    val session: String,
    val direct: Boolean,
)

internal fun readSessionAbandon(method: Method): SessionAbandonBlock {
    fun fail(why: String): Nothing =
        throw PatchException("$PATCH: the session give-up in ${method.definingClass}->${method.name}: $why")
    val body = method.implementation ?: fail("no body")
    val code = body.instructions.toList()
    fun field(index: Int) = (code[index] as ReferenceInstruction).reference as FieldReference
    fun call(index: Int) = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
    fun writer(register: Int, before: Int) = (before - 1 downTo 0).firstOrNull { code[it].writeRegister == register }
    fun literal(register: Int, before: Int): Int? =
        writer(register, before)?.let { (code[it] as? NarrowLiteralInstruction)?.narrowLiteral }

    val start = code.indices.filter {
        code[it].opcode == Opcode.NEW_INSTANCE &&
            ((code[it] as ReferenceInstruction).reference as TypeReference).type == SIM_AUDIO_CHECK_START
    }.singleOrNull() ?: fail("no single checkStart callback")
    val checkRead = (start - 1 downTo 0).firstOrNull {
        code[it].opcode == Opcode.IGET_OBJECT && field(it).type == SIM_AUDIO_CHECK_START
    } ?: fail("the manager's checkStart field isn't read before the callback")
    val check = field(checkRead)
    val managerRead = writer((code[checkRead] as TwoRegisterInstruction).registerB, checkRead)
        ?.takeIf { code[it].opcode == Opcode.IGET_OBJECT && field(it).type == check.definingClass }
        ?: fail("the manager ${check.definingClass} doesn't come off the session")
    val session = field(managerRead).definingClass
    val sessionRegister = (code[managerRead] as TwoRegisterInstruction).registerB
    fun readsSession(index: Int, opcode: Opcode) = code[index].opcode == opcode &&
        (code[index] as TwoRegisterInstruction).registerB == sessionRegister && field(index).definingClass == session

    val guardRead = (managerRead - 1 downTo 0).firstOrNull { readsSession(it, Opcode.IGET_BOOLEAN) }
        ?.takeIf { code.getOrNull(it + 1)?.opcode == Opcode.IF_NEZ }
        ?: fail("no busy flag tested before the manager")
    val flagRead = (guardRead - 1 downTo 0).firstOrNull {
        code[it].opcode == Opcode.SGET_BOOLEAN && field(it).definingClass == session
    } ?: fail("no on-switch tested before the busy flag")
    val flagRegister = (code[flagRead] as OneRegisterInstruction).registerA
    if ((flagRead + 1 until guardRead).none {
            code[it].opcode == Opcode.IF_EQZ && (code[it] as OneRegisterInstruction).registerA == flagRegister
        }
    ) fail("the on-switch isn't tested")

    if ((start - 1 downTo checkRead).none { index ->
            call(index)?.let {
                code[index].opcode == Opcode.INVOKE_STATIC && it.returnType == LOOPER &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(HANDLER_THREAD)
            } == true
        }
    ) fail("no Looper taken off the HandlerThread")
    val made = "$SIM_AUDIO_CHECK_START-><init>(${check.definingClass}$LOOPER)V"
    if (code.drop(start).none { it.opcode == Opcode.INVOKE_DIRECT && (it as ReferenceInstruction).reference.toString() == made }) {
        fail("the callback isn't made as $made")
    }
    val recordAt = (start + 1 until code.size).firstOrNull { index ->
        call(index)?.let {
            code[index].opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" &&
                it.parameterTypes.map(CharSequence::toString).let { types ->
                    types.size == 4 && types[0] == "I" && types[1] == "Ljava/lang/Object;" && types[3] == HANDLER
                }
        } == true
    } ?: fail("no (what, key, listener, Handler) record")
    val args = code[recordAt] as FiveRegisterInstruction
    if (args.registerCount != 5 || args.registerE != sessionRegister) fail("the record isn't keyed by the session")
    if (literal(args.registerD, recordAt) != 2) fail("the record isn't message 2")
    val sendAt = (recordAt + 1 until code.size).firstOrNull { index ->
        call(index)?.let {
            code[index].opcode == Opcode.INVOKE_STATIC && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(HANDLER, MESSAGE)
        } == true
    } ?: fail("the message isn't sent")
    val heldAt = (sendAt + 1 until code.size).firstOrNull { readsSession(it, Opcode.IPUT_BOOLEAN) }
        ?.takeIf { literal((code[it] as TwoRegisterInstruction).registerA, it) == 0 }
        ?: fail("the held flag isn't cleared after the send")
    val volumes = (heldAt + 1 until code.size).filter { readsSession(it, Opcode.IPUT) && field(it).type == "F" }.take(2)
    if (volumes.size != 2 || volumes.any { literal((code[it] as TwoRegisterInstruction).registerA, it) != (-1f).toRawBits() }) {
        fail("the two volumes aren't put back to -1f")
    }
    return SessionAbandonBlock(
        session = session,
        direct = method.definingClass == session && method.parameterTypes.isEmpty() && method.returnType == "V" &&
            sessionRegister == body.registerCount - 1 && AccessFlags.PUBLIC.isSet(method.accessFlags),
    )
}

/** Whether this calls [target], on its own class or on one of [owners] by the same name. */
private fun Method.invokes(target: Method, owners: Set<String> = emptySet()): Boolean =
    implementation?.instructions?.any { instruction ->
        val called = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        called != null && (called.definingClass == target.definingClass || called.definingClass in owners) &&
            called.name == target.name &&
            called.parameterTypes.map(CharSequence::toString) == target.parameterTypes.map(CharSequence::toString)
    } == true

private fun isInstance(method: Method) = !AccessFlags.STATIC.isSet(method.accessFlags)

private fun requirePublic(what: String, flags: Int) {
    if (!AccessFlags.PUBLIC.isSet(flags)) {
        throw PatchException("$PATCH: $what isn't public in this build, and the extension calls it from outside.")
    }
}

/**
 * Reads the members off the four fingerprinted methods. [classOf] gives a class or null; the
 * patch reads the app with it and the fixture test the APKs, so both run this code.
 */
internal fun resolveFeedMuteMembers(
    enginePlay: Method,
    setIsMuteImpl: Method,
    sessionAbandon: Method,
    focusRequest: Method,
    classOf: (String) -> ClassDef?,
): FeedMuteMembers {
    val body = enginePlay.implementation ?: throw PatchException("$PATCH: the engine's play() has no body.")
    val instructions = body.instructions.toList()
    val self = body.registerCount - 1
    val read = instructions.indexOfFirst {
        it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerB == self
    }
    if (read < 0) throw PatchException("$PATCH: ${enginePlay.definingClass}.play() reads no field of its own.")
    val field = (instructions[read] as ReferenceInstruction).reference as FieldReference
    val into = (instructions[read] as TwoRegisterInstruction).registerA
    val player = instructions.drop(read + 1).firstOrNull {
        it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == into
    }?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
        ?: throw PatchException("$PATCH: ${enginePlay.definingClass}.play() doesn't cast its ${field.name}.")
    val playerClass = classOf(player) ?: throw PatchException("$PATCH: $player isn't in this build.")
    val sourceId = playerClass.methods.singleOrNull {
        it.name == "getSourceId" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("$PATCH: $player, the engine's player, declares no getSourceId().")

    val engineBase = classOf(TT_VIDEO_ENGINE) ?: throw PatchException("$PATCH: $TT_VIDEO_ENGINE isn't in this build.")
    // The forwarder calls the impl's class, or the engine interface TTVideoEngine itself
    // implements, on the inner engine it holds, whose method is the impl.
    val engineInterfaces = engineBase.interfaces.map(CharSequence::toString).toSet()
    val forwarder = engineBase.methods.filter {
        isInstance(it) && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.invokes(setIsMuteImpl, engineInterfaces)
    }.singleOrPatchException("$PATCH: TTVideoEngine's forwarder to ${setIsMuteImpl.definingClass}->${setIsMuteImpl.name}")
    val isMute = engineBase.methods.singleOrNull {
        it.name == "isMute" && it.parameterTypes.isEmpty() && it.returnType == "Z" && isInstance(it)
    } ?: throw PatchException("$PATCH: TTVideoEngine has no isMute().")

    val abandon = readSessionAbandon(sessionAbandon)
    // Hushfeed copies the give-up onto the session for builds where R8 inlined it into the
    // player's release(). PineDrama's declared builds keep it on the session, so a build that
    // inlines it is refused here rather than given an untested copy.
    if (!abandon.direct) {
        throw PatchException("$PATCH: the session's give-up is inlined into ${sessionAbandon.definingClass}->" +
            "${sessionAbandon.name} on this build. Read it again before patching.")
    }
    val session = classOf(abandon.session)
        ?: throw PatchException("$PATCH: ${abandon.session} isn't in this build.")
    val request = session.methods.filter {
        isInstance(it) && it.returnType == "V" && it.parameterTypes.isEmpty() && it.invokes(focusRequest)
    }.singleOrPatchException("$PATCH: the player session's focus request in ${session.type}")

    val engine = classOf(enginePlay.definingClass)!!
    requirePublic("the engine ${engine.type}", engine.accessFlags)
    requirePublic("the player ${playerClass.type}", playerClass.accessFlags)
    requirePublic("${playerClass.type}->getSourceId()", sourceId.accessFlags)
    requirePublic("TTVideoEngine", engineBase.accessFlags)
    requirePublic("TTVideoEngine->${forwarder.name}(Z)", forwarder.accessFlags)
    requirePublic("TTVideoEngine->isMute()", isMute.accessFlags)
    requirePublic("the player session ${session.type}", session.accessFlags)
    requirePublic("${session.type}->${request.name}()", request.accessFlags)
    requirePublic("${session.type}->${sessionAbandon.name}()", sessionAbandon.accessFlags)
    val declared = generateSequence(engine) { classOf(it.superclass ?: return@generateSequence null) }
        .firstNotNullOfOrNull { owner -> owner.fields.singleOrNull { it.name == field.name && it.type == field.type } }
        ?: throw PatchException("$PATCH: nothing above ${engine.type} declares ${field.name}.")
    requirePublic("${field.definingClass}->${field.name}", declared.accessFlags)

    return FeedMuteMembers(
        engine = engine.type,
        playerField = field,
        player = player,
        setMute = forwarder,
        session = session.type,
        sessionAbandon = sessionAbandon.name,
        sessionRequest = request.name,
    )
}

/**
 * The page focus helper PineDrama asks for a transient focus with on each page resume, found by
 * what it is: one class holding exactly one `AudioManager` and one focus listener, built from a
 * Context, with one instance `(Context)V` that abandons focus and one that requests it (48.2.3
 * `LX/0eR1;`, request `LIZIZ(Context)`, give-up `LIZ(Context)`).
 */
internal class PageFocus(val helper: String, val request: Method, val abandon: Method)

internal fun resolvePageFocus(candidates: Collection<ClassDef>, classOf: (String) -> ClassDef?): PageFocus {
    fun implementsAudioListener(type: String, seen: MutableSet<String> = mutableSetOf()): Boolean {
        if (type == AUDIO_LISTENER) return true
        if (!seen.add(type)) return false
        val classDef = classOf(type) ?: return false
        if (classDef.interfaces.any { implementsAudioListener(it, seen) }) return true
        return classDef.superclass?.let { implementsAudioListener(it, seen) } == true
    }
    fun Method.calls(predicate: (MethodReference) -> Boolean) = implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(predicate) == true
    } == true
    fun MethodReference.types() = parameterTypes.map(CharSequence::toString)
    val requests: (MethodReference) -> Boolean = {
        it.name == "requestAudioFocus" ||
            (it.returnType == "I" && it.types() == listOf(AUDIO_MANAGER, AUDIO_LISTENER, "I", "I"))
    }
    val abandons: (MethodReference) -> Boolean = {
        it.name == "abandonAudioFocus" ||
            (it.returnType == "I" && it.types() == listOf(AUDIO_MANAGER, AUDIO_LISTENER))
    }

    val found = candidates.distinctBy { it.type }.mapNotNull { classDef ->
        val fields = classDef.fields.toList()
        if (fields.count { it.type == AUDIO_MANAGER } != 1) return@mapNotNull null
        if (fields.count { it.type != AUDIO_MANAGER && implementsAudioListener(it.type) } != 1) return@mapNotNull null
        if (classDef.methods.none { it.name == "<init>" && it.types() == listOf(FOCUS_CONTEXT) }) return@mapNotNull null
        val contextMethods = classDef.methods.filter {
            it.name != "<init>" && it.returnType == "V" && it.types() == listOf(FOCUS_CONTEXT) && isInstance(it)
        }
        val abandon = contextMethods.singleOrNull { it.calls(abandons) } ?: return@mapNotNull null
        val request = contextMethods.singleOrNull { it.calls(requests) } ?: return@mapNotNull null
        if (abandon == request) null else PageFocus(classDef.type, request, abandon)
    }
    if (found.size != 1) {
        throw PatchException(
            "$PATCH: expected one page audio focus helper holding one AudioManager and one focus " +
                "listener, with a (Context)V that abandons focus and one that requests it; found ${found.size}.",
        )
    }
    val page = found.single()
    requirePublic("the page focus helper ${page.helper}", classOf(page.helper)!!.accessFlags)
    requirePublic("${page.helper}->${page.request.name}(Context)", page.request.accessFlags)
    requirePublic("${page.helper}->${page.abandon.name}(Context)", page.abandon.accessFlags)
    return page
}

@Suppress("unused")
val feedMutePatch = bytecodePatch(
    name = "Mute feed videos",
    description = "Mutes feed videos without changing your phone's volume, so music from " +
        "another app keeps playing. You can also add a mute button on videos. Starts off. Turn " +
        "it on in HushPine settings > Playback.",
) {
    category("Playback")
    // The mute button is one of Block author button's controls, and its creator tracking is what
    // tells the extension which video is the feed's.
    dependsOn(settingsPatch, sharedExtensionPatch, blockAuthorPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Everything is read before anything is written, so a build that moved any of it gets a
        // patch error and an untouched app.
        val controllerPlay = PlayerPlayFingerprint.method
        val aweme = controllerPlay.awemeParameterRegister()
        if (aweme != 1) throw PatchException("$PATCH: the play method's Aweme is p$aweme, not p1.")
        val members = resolveFeedMuteMembers(
            FeedEnginePlayFingerprint.method,
            EngineSetIsMuteFingerprint.method,
            SimAudioSessionAbandonFingerprint.method,
            SimAudioFocusRequestFingerprint.method,
        ) { classDefByOrNull(it) }
        val page = resolvePageFocus(
            AbandonAudioFocusFingerprint.matchAllOrNull().orEmpty().map { it.originalClassDef },
        ) { classDefByOrNull(it) }

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableFeedMute()V",
        )
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $FEED_MUTE->install(Landroid/app/Activity;)V",
        )

        // Which video a PlayerController asks for, before the engine for it plays.
        controllerPlay.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $FEED_MUTE->onControllerPlay(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // Every start of a feed video goes through the engine's play(); start() is hooked as
        // well, since it costs one line.
        mutableClassDefBy(members.engine).methods.filter {
            (it.name == "play" || it.name == "start") && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.also { if (it.none { method -> method.name == "play" }) throw PatchException("$PATCH: the engine lost play().") }
            .forEach {
                it.addInstruction(0, "invoke-static/range { p0 .. p0 }, $FEED_MUTE->onEnginePlay(Ljava/lang/Object;)V")
            }

        // The player session's lasting grant and the page helper's transient one, turned down
        // while muted with a feed video in front.
        mutableClassDefBy(members.session).methods
            .single { it.name == members.sessionRequest && it.parameterTypes.isEmpty() }
            .guardAtEntry(PATCH, "invoke-static/range { p0 .. p0 }, $FEED_MUTE->holdSessionFocus(Ljava/lang/Object;)Z", "return-void")
        mutableClassDefBy(page.helper).findMutableMethodOf(page.request)
            .guardAtEntry(PATCH, "invoke-static/range { p0 .. p0 }, $FEED_MUTE->holdPageFocus(Ljava/lang/Object;)Z", "return-void")

        installFeedMuteBridges(members, page)
    }
}

/** Writes PineDrama's members into FeedMute's bridge methods, whose own bodies serve the tests. */
private fun installFeedMuteBridges(members: FeedMuteMembers, page: PageFocus) {
    val feedMute = mutableClassDefBy(FEED_MUTE)
    fun rewrite(name: String, locals: Int, body: String) {
        val original = feedMute.methods.filter { it.name == name }
            .singleOrPatchException("$PATCH: FeedMute's $name bridge")
        val bridge = original.cloneMutable(additionalRegisters = locals)
        feedMute.methods.remove(original)
        feedMute.methods.add(bridge)
        bridge.addInstructions(0, body)
    }
    val field = members.playerField
    rewrite("engineSourceId", 2, """
        check-cast p0, ${members.engine}
        iget-object v0, p0, ${field.definingClass}->${field.name}:${field.type}
        instance-of v1, v0, ${members.player}
        if-eqz v1, :none
        check-cast v0, ${members.player}
        invoke-virtual { v0 }, ${members.player}->getSourceId()Ljava/lang/String;
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """)
    rewrite("engineIsMute", 1, """
        check-cast p0, $TT_VIDEO_ENGINE
        invoke-virtual { p0 }, $TT_VIDEO_ENGINE->isMute()Z
        move-result v0
        return v0
    """)
    rewrite("setEngineMute", 1, """
        check-cast p0, $TT_VIDEO_ENGINE
        invoke-virtual { p0, p1 }, $TT_VIDEO_ENGINE->${members.setMute.name}(Z)V
        return-void
    """)
    for ((name, member) in listOf("abandonSessionFocus" to members.sessionAbandon, "requestSessionFocus" to members.sessionRequest)) {
        rewrite(name, 1, """
            check-cast p0, ${members.session}
            invoke-virtual { p0 }, ${members.session}->$member()V
            return-void
        """)
    }
    for ((name, member) in listOf("abandonPageFocus" to page.abandon.name, "requestPageFocus" to page.request.name)) {
        rewrite(name, 1, """
            check-cast p0, ${page.helper}
            invoke-virtual { p0, p1 }, ${page.helper}->$member($FOCUS_CONTEXT)V
            return-void
        """)
    }
}

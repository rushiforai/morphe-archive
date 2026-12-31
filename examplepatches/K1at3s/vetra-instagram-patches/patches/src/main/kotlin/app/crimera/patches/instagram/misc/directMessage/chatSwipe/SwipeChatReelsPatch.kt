/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.directMessage.chatSwipe

import app.crimera.patches.instagram.entity.decoder.decoderEntity
import app.crimera.patches.instagram.misc.reels.origin.mediaIdGetter
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.bytecode.ControlFlow
import app.crimera.patches.instagram.utils.bytecode.FlagLoad
import app.crimera.patches.instagram.utils.bytecode.answerFlagLoads
import app.crimera.patches.instagram.utils.bytecode.classesAccessing
import app.crimera.patches.instagram.utils.bytecode.classesCalling
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.findFlagLoads
import app.crimera.patches.instagram.utils.bytecode.freeLocalsAt
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.localRegisterCount
import app.crimera.patches.instagram.utils.bytecode.methodsCalling
import app.crimera.patches.instagram.utils.bytecode.parameterRegisterNumber
import app.crimera.patches.instagram.utils.bytecode.poolAsks
import app.crimera.patches.instagram.utils.bytecode.pooledString
import app.crimera.patches.instagram.utils.bytecode.requireParameterIntact
import app.crimera.patches.instagram.utils.bytecode.requireThisIntact
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Swipe through a chat's reels"

internal const val CHAIN = "$CHAT_REELS->chain(I)Z"
internal const val STOP = "$CHAT_REELS->stop()Z"
internal const val RECEIVED = "$CHAT_REELS->received(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"
internal const val REBUILT = "$CHAT_REELS->rebuilt(I)I"
internal const val IN_CHAIN = "$CHAT_REELS->inChain(Ljava/lang/Object;Ljava/lang/Object;)I"
internal const val CHAIN_LOOKED = "$CHAT_REELS->chainLooked(Ljava/util/List;Ljava/util/List;)V"
internal const val VIEWER_ASKED = "$CHAT_REELS->viewerAsked(Ljava/util/List;)V"
internal const val LEAVE_OUT_SENT = "$CHAT_REELS->leaveOutSent(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;"
internal const val INSERTS_REEL = "$CHAT_REELS->insertsReel(Ljava/lang/Object;Ljava/lang/Object;)I"
internal const val STOP_CACHED = "$CHAT_REELS->stopCached(Ljava/lang/Object;)Z"
internal const val PLACEHOLDER = "$CHAT_REELS->placeholder(Ljava/lang/Object;I)Z"
internal const val OPEN = "$CHAT_REELS->open(Ljava/lang/Object;Landroid/view/View;)Z"
internal const val REFRESH = "$CHAT_REELS->refresh(Ljava/lang/Object;)Z"
internal const val COLLECTED = "$CHAT_REELS->collected(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val REPLY_TO = "$CHAT_REELS->replyTo(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)Ljava/lang/Object;"
internal const val REPLY_INFO = "$CHAT_REELS->replyInfo(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val OWN_MESSAGE = "$CHAT_REELS->ownMessage(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val CARRIES_MESSAGE = "$CHAT_REELS->carriesMessage(Ljava/lang/Object;)I"

internal const val VIEWER = "$CHAT_REELS_EXIT->viewer(Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val NOTICE_PAGE = "$CHAT_REELS_NOTICE->page(Ljava/lang/Object;I)V"

// 459.1.0.56.68 (386514750) reads the chat reels flag as 0x811410000072c9 (classes4.dex). The 458
// ids are kept so older builds still resolve.
internal val CHAT_REELS_FLAGS = listOf(0x811410000072c9L, 0x811446000072c3L, 0x81148600007260L)

internal const val VIEWER_SYNC = "ClipsViewerFragmentController.syncWithSourceMedia"
internal const val DISAPPEARING_LABEL = ", isCutoverOrDm="
internal const val DUAL_PAGING = "AbstractPaginatingClipsItemsFetcher.makeDualPaginationRequest"
internal const val CHAT_REELS_PATH = "clips/direct_thread_clips/"
internal const val MORE_REELS = "active_section_on_start"
internal const val CACHED_REEL = "ClipsViewerFlashMediaController.insertItemToAdapter"
internal const val ADD_REELS = "ClipsViewerAdapter.addClipsItems"
internal const val REFRESH_NOT_ALLOWED = "refresh_not_allowed"
internal const val REPLY_INFO_MISSING = "ClipsReshareInfo was null"

private const val CHAIN_REELS_LIST = "Lcom/google/common/collect/ImmutableList;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val POSITION = "Ljava/lang/Integer;"
private const val VIEW = "Landroid/view/View;"
private const val TEXT_APPEND = "Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;"
private const val FLAG_APPEND = "Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;"
private const val BUILD_WINDOW = 40

private val BRANCHES = setOf(
    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
)
private val INTERFACE_CALLS = setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)
private val INFO_TESTS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)
private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

@Suppress("unused")
val swipeChatReelsPatch = bytecodePatch(
    name = PATCH,
    description = "Swiping up on a reel opened from a chat goes through other reels shared in that chat " +
        "with working replies, can stop before suggested reels, skip your sent reels, point out messages " +
        "sent after a reel, or block opening reels from chats. Starts off; enable in Vetra Settings > Messages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch, decoderEntity, viewerChatPatch)

    execute {
        val read = runCatching { findChatReels() }.getOrNull() ?: run {
            // 459+: chat-reels MC flag anchor not found; skip hook, keep setting visible.
            enableSettings("chatReels")
            return@execute
        }
        val end = findChatReelsEnd()
        val blend = findBlendAfterChat(end.chat)
        val more = findMoreReels(end)
        val cached = findCachedReels()
        val placeholders = findPlaceholders()
        val singles = findSingleReelInserts(placeholders)
        val tap = findChatMediaTap(read)
        val refreshes = findRefreshReads()
        val viewers = findChatViewers()
        val collector = findReelCollector(read)
        val replies = findReplyBar(collector)
        val page = findReplyPage(collector, replies)
        val carried = findReelMessageOrWarn(collector, replies)
        val opener = findChatReelOpener(read, collector)
        val rebuild = findChainRebuild(opener)
        val chainFilter = findChainFilter(rebuild.definingClass, collector)
        val lookup = findChainLookupOrWarn(chainFilter, collector)
        val asks = lookup?.let { findViewerChainAsksOrWarn(it) }
        val disappearing = findDisappearingChatOrWarn()
        checkAddTakesReels(placeholders, collector)
        chainChatReels(read)
        skipSentReels(collector)
        giveSwipedReelsTheirReplies(collector, replies)
        carried?.let { buildRepliesFromReels(it) }
        pointOutMessagesAfterReels(collector, replies, page)
        leaveOutSentReels(placeholders)
        leaveOutSingleReels(placeholders, singles)
        stopAfterChatReels(end)
        keepChatReelsBeforeBlend(blend)
        stopMoreReels(more)
        stopCachedReels(cached)
        skipPlaceholders(placeholders)
        guardChatMediaTaps(tap)
        keepChatReelsShut(opener)
        rebuildChainForSentTaps(opener, rebuild)
        keepSentReelsOutOfTheChain(chainFilter)
        lookup?.let { readChainLookups(it) }
        asks?.let { tellViewerChainAsks(it) }
        disappearing?.let { readDisappearingChats(it) }
        watchChatViewers(viewers)
        refreshFromChats(refreshes)
        enableSettings("chatReels")
    }
}

internal fun BytecodePatchContext.chainChatReels(read: FlagLoad = findChatReels()) {
    answerFlagLoads(listOf(read to CHAIN))
}

private fun refuse(detail: String): Nothing = throw PatchException("$PATCH: $detail")

internal fun BytecodePatchContext.findChatReels(): FlagLoad {
    val reads = CHAT_REELS_FLAGS.flatMap { flag -> findFlagLoads(PATCH, flag, "Z") }
    val matching = reads.filter { read ->
        !read.shared && read.parameters == listOf(USER_SESSION) && read.returnType == "Z" && openersOf(read).isNotEmpty()
    }
    return matching.singleOrNull()
        ?: refuse("expected one read of the chat reels flag ${CHAT_REELS_FLAGS.joinToString { it.toString(16) }}, found ${matching.size} valid (${reads.size} raw)")
}

private fun BytecodePatchContext.openersOf(read: FlagLoad) = methodsCalling(read.type, read.name).filter { caller ->
    val takes = caller.parameterTypes.map(CharSequence::toString)
    THREAD_KEY in takes && MESSAGE_ID in takes
}

internal class ReelCollector(
    val collect: MutableMethod,
    val message: FieldReference,
    val fields: MessageFields,
    val reel: MethodReference,
    val media: FieldReference,
    val session: FieldReference,
)

private fun fieldsTouched(method: Method, opcode: Opcode, owner: String): Set<String> =
    method.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
        if (instruction.opcode != opcode) return@mapNotNull null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        if (field.definingClass == owner) field.name else null
    }.toSet()

internal fun BytecodePatchContext.findReelCollector(
    read: FlagLoad = findChatReels(),
    fields: MessageFields = findMessageFields(PATCH),
): ReelCollector {
    val gates = methodsCalling(read.type, read.name).map { it.definingClass }.distinct().flatMap { owner ->
        classDefBy(owner).methods.filter { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == USER_SESSION }
    }
    val collectors = gates.map { it.definingClass }.distinct().flatMap { owner ->
        val flags = gates.filter { it.definingClass == owner }.flatMap { fieldsTouched(it, Opcode.IPUT_BOOLEAN, owner) }.toSet()
        classDefBy(owner).methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.name != "<init>" && method.returnType == "V" &&
                method.parameterTypes.size == 1 && fieldsTouched(method, Opcode.IGET_BOOLEAN, owner).any { it in flags }
        }
    }
    val collector = collectors.singleOrNull() ?: refuse("expected one method registering a chat's messages for the chain, found ${collectors.size}")
    val where = "${collector.definingClass}->${collector.name}"
    if (collector.localRegisterCount() < 3) refuse("$where has fewer than three locals for the hook")
    if (0 in collector.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")

    val wrapper = collector.parameterTypes.single().toString()
    val wrapperClass = classDefByOrNull(wrapper) ?: refuse("$wrapper isn't in this build")
    val held = wrapperClass.fields.filter { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) &&
            generateSequence(field.type) { classDefByOrNull(it)?.superclass }.take(4).any { it == fields.owner }
    }
    val message = held.singleOrNull() ?: refuse("$wrapper holds ${held.size} ${fields.owner} messages, not one")
    val sessions = wrapperClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == USER_SESSION }
    val session = sessions.singleOrNull() ?: refuse("$wrapper holds ${sessions.size} accounts, not one")
    if (!AccessFlags.PUBLIC.isSet(session.accessFlags)) refuse("$wrapper's account ${session.name} isn't public")
    val account = classDefByOrNull(USER_SESSION) ?: refuse("there's no $USER_SESSION")
    if (account.fields.none { !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "userId" && it.type == STRING }) {
        refuse("$USER_SESSION has no userId")
    }

    val reels = collector.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
        val call = (instruction as ReferenceInstruction).reference as MethodReference
        if (call.definingClass != wrapper || call.parameterTypes.isNotEmpty() || !call.returnType.startsWith("L")) return@mapNotNull null
        mediaOf(call.returnType)?.let { call to it }
    }.distinctBy { "${it.first}" }
    val (reel, media) = reels.singleOrNull() ?: refuse("$where asks $wrapper for ${reels.size} reel items holding a $MEDIA, not one")

    val takes = collector.parameterTypes.map(CharSequence::toString)
    val mutable = mutableClassDefBy(collector.definingClass).methods.single { method ->
        method.name == collector.name && method.parameterTypes.map(CharSequence::toString) == takes
    }
    return ReelCollector(mutable, message, fields, reel, media, session)
}

private fun BytecodePatchContext.mediaOf(type: String): FieldReference? =
    classDefByOrNull(type)?.fields?.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == MEDIA }?.singleOrNull()

internal fun checkAddTakesReels(placeholders: Placeholders, collector: ReelCollector) {
    val item = collector.media.definingClass
    val add = placeholders.add
    val casts = add.implementation?.instructions?.any { instruction ->
        instruction.opcode == Opcode.CHECK_CAST && "${(instruction as ReferenceInstruction).reference}" == item
    } == true
    if (!casts) refuse("${add.definingClass}->${add.name} doesn't take $item, the reel items a chat's messages hold")
}

internal fun BytecodePatchContext.skipSentReels(found: ReelCollector = findReelCollector()) {
    val collect = found.collect
    collect.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v1, p1
            iget-object v0, v1, ${found.message.definingClass}->${found.message.name}:${found.message.type}
            move-object/from16 v2, p0
            invoke-static { v0, v1, v2 }, $RECEIVED
            move-result v0
            if-nez v0, :instagram
            return-void
        """,
        ExternalLabel("instagram", collect.getInstruction(0)),
    )
    val stubs = mutableClassDefBy(CHAT_REELS).methods
    fun bridge(name: String, returns: String) = stubs.singleOrNull {
        it.name == name && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") && it.returnType == returns &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuse("the extension has no public static $name bridge")
    val fields = found.fields
    bridge("sentByViewer", "Z").addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${fields.owner}
            iget-boolean p0, p0, ${fields.sent.definingClass}->${fields.sent.name}:Z
            return p0
        """.trimIndent(),
    )
    bridge("senderId", STRING).addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${fields.owner}
            iget-object p0, p0, ${fields.sender.definingClass}->${fields.sender.name}:${fields.sender.type}
            return-object p0
        """.trimIndent(),
    )
    val session = found.session
    bridge("viewerId", STRING).addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${session.definingClass}
            iget-object p0, p0, ${session.definingClass}->${session.name}:${session.type}
            if-nez p0, :account
            const/4 p0, 0x0
            return-object p0
            :account
            iget-object p0, p0, $USER_ID
            return-object p0
        """.trimIndent(),
    )
    bridge("itemId", STRING).addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${fields.owner}
            iget-object p0, p0, ${fields.id.definingClass}->${fields.id.name}:${fields.id.type}
            return-object p0
        """.trimIndent(),
    )
    fields.shared?.let { shared ->
        bridge("sharedMediaId", STRING).addInstructionsWithLabels(
            0,
            """
                check-cast p0, ${fields.owner}
                iget-object p0, p0, ${shared.definingClass}->${shared.name}:${shared.type}
                return-object p0
            """.trimIndent(),
        )
    }
    bridge("reel", "Ljava/lang/Object;").addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${found.reel.definingClass}
            invoke-virtual { p0 }, ${found.reel}
            move-result-object p0
            return-object p0
        """.trimIndent(),
    )
    bridge("mediaId", STRING).addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${found.media.definingClass}
            iget-object p0, p0, ${found.media}
            if-nez p0, :read
            const/4 p0, 0x0
            return-object p0
            :read
            ${mediaIdRead("p0")}
            move-result-object p0
            return-object p0
        """.trimIndent(),
    )
}

private fun Instruction.onlyArgument(): Int? = when (this) {
    is FiveRegisterInstruction -> if (registerCount == 1) registerC else null
    is RegisterRangeInstruction -> if (registerCount == 1) startRegister else null
    else -> null
}

/** An opener's read of its chain's rebuilt flag at [read] and the `if-nez` that tests it at [test]. */
private class ChainRebuildRead(val read: Int, val test: Int)

/** The tests a 459 opener puts between its read of the flag and its test of it, none reading the flag. */
private const val CHAIN_TESTS_BETWEEN = 2

/**
 * Where in [code] the opener reads whether its chat's chain was already rebuilt for a tap: an
 * `iget-boolean` of a chain's flag tested by an `if-nez`, where a few instructions on a static call
 * handed only that chain resets it and the opener sets the same flag on it (LX/07Go;->A0F on 457's
 * 386314341, read before the "DirectInitialReshareChain.notificationControl" trace). Up to 458 the
 * test comes right after the read. 459 hoists the read above its test of whether the chain is this
 * screen's (LX/0IBl;->A01 on 386513489 reads LX/03CL;->A0A, then `if-eqz` on that answer, then the
 * flag's `if-nez`), and its other branch, which rebuilds the chat's collector when the flag is set,
 * tests the same read. So up to [CHAIN_TESTS_BETWEEN] conditional branches on other registers may sit
 * between the read and its `if-nez`.
 */
private fun chainRebuildReads(code: List<Instruction>): List<ChainRebuildRead> = code.indices.mapNotNull { at ->
    val read = code[at]
    val flag = (read as? ReferenceInstruction)?.reference as? FieldReference
    if (read.opcode != Opcode.IGET_BOOLEAN || flag == null || flag.type != "Z") return@mapNotNull null
    val answer = (read as TwoRegisterInstruction).registerA
    val chain = read.registerB
    val test = (at + 1..minOf(code.size - 1, at + 1 + CHAIN_TESTS_BETWEEN)).firstOrNull { index ->
        val next = code[index]
        next.opcode == Opcode.IF_NEZ && (next as OneRegisterInstruction).registerA == answer
    } ?: return@mapNotNull null
    val between = code.subList(at + 1, test).all { it.isTestOfOthers(answer) }
    if (!between) return@mapNotNull null
    val resets = (test + 1 until minOf(code.size - 1, test + 13)).any { reset ->
        val call = code[reset]
        val method = (call as? ReferenceInstruction)?.reference as? MethodReference
        val set = code[reset + 1]
        (call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_STATIC_RANGE) && method != null &&
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(flag.definingClass) &&
            call.onlyArgument() == chain && set.opcode == Opcode.IPUT_BOOLEAN &&
            "${(set as ReferenceInstruction).reference}" == "$flag" && (set as TwoRegisterInstruction).registerB == chain
    }
    if (resets) ChainRebuildRead(at, test) else null
}

/** Whether this is a conditional branch that reads neither [register] nor writes anything. */
private fun Instruction.isTestOfOthers(register: Int): Boolean = when (this) {
    is TwoRegisterInstruction -> opcode in TWO_REGISTER_TESTS && registerA != register && registerB != register
    is OneRegisterInstruction -> opcode in ONE_REGISTER_TESTS && registerA != register
    else -> false
}

private val TWO_REGISTER_TESTS = setOf(Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE)
private val ONE_REGISTER_TESTS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ)

/**
 * Finds the chat opener's read of whether its chain was already rebuilt for a tap, before anything
 * changes ([chainRebuildReads]). Fails when the opener has none or more than one.
 */
internal fun findChainRebuild(opener: ChatReelOpener): FieldReference {
    val code = opener.opener.implementation?.instructions?.toList().orEmpty()
    val where = "${opener.opener.definingClass}->${opener.opener.name}"
    val reads = chainRebuildReads(code)
    val found = reads.singleOrNull() ?: refuse("expected one read in $where of whether the chat's chain was rebuilt for a tap, found ${reads.size}")
    if (found.test in opener.opener.jumpTargets()) refuse("something in $where jumps to the test of whether the chat's chain was rebuilt")
    return (code[found.read] as ReferenceInstruction).reference as FieldReference
}

/**
 * Has the opener hand its read of [flag], whether the chat's chain was already rebuilt for a tap, to
 * [REBUILT] before it tests it, so a tap on a reel you sent, left out of the chain while Only received
 * reels is on, rebuilds the chain as Instagram does at a chat's first tap and the viewer opens on that
 * reel, not the chain's first (#979). On 457 the opener reads it only when it opens a reel from a
 * notification; a tap in the chat finds its reel through the chain's filter ([keepSentReelsOutOfTheChain]).
 * The hook goes right before the flag's `if-nez`, so on 459 the branch that rebuilds the collector
 * when the chain belongs to another screen still tests Instagram's own read.
 */
internal fun rebuildChainForSentTaps(opener: ChatReelOpener, flag: FieldReference) {
    val method = opener.opener
    val code = method.implementation!!.instructions.toList()
    val found = chainRebuildReads(code).singleOrNull { "${(code[it.read] as ReferenceInstruction).reference}" == "$flag" }
        ?: refuse("the read of $flag moved before the hook went in")
    val answer = (code[found.read] as TwoRegisterInstruction).registerA
    method.addInstructions(
        found.test,
        """
            invoke-static/range { v$answer .. v$answer }, $REBUILT
            move-result v$answer
        """,
    )
}

internal class ChainFilter(val filter: MutableMethod, val chain: String, val session: FieldReference)

internal fun BytecodePatchContext.findChainFilter(chain: String, collector: ReelCollector): ChainFilter {
    val takes = listOf(collector.message.type, chain, POSITION, STRING, "Z")
    val filters = classDefBy(chain).methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
            method.parameterTypes.map(CharSequence::toString) == takes &&
            method.implementation?.instructions?.any { "${(it as? ReferenceInstruction)?.reference}" == USER_ID } == true
    }
    val filter = filters.singleOrNull() ?: refuse("expected one filter of $chain's messages reading the account's id, found ${filters.size}")
    val where = "$chain->${filter.name}"
    if (filter.localRegisterCount() < 1) refuse("$where has no local for the hook")
    if (0 in filter.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")
    val chainRegister = filter.parameterRegisterNumber(1)
    if (filter.parameterRegisterNumber(0) > 15 || chainRegister > 15) refuse("$where's message and chain sit past v15")
    val sessions = filter.implementation!!.instructions.mapNotNull { instruction ->
        fieldOf(instruction, Opcode.IGET_OBJECT, chain, USER_SESSION)?.takeIf { (instruction as TwoRegisterInstruction).registerB == chainRegister }
    }.distinctBy { "$it" }
    val session = sessions.singleOrNull() ?: refuse("$where reads ${sessions.size} accounts of the chain it's handed, not one")
    val mutable = mutableClassDefBy(chain).methods.single { method ->
        method.name == filter.name && AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.map(CharSequence::toString) == takes
    }
    return ChainFilter(mutable, chain, session)
}

private fun BytecodePatchContext.chatReelsBridge(name: String, returns: String): MutableMethod =
    mutableClassDefBy(CHAT_REELS).methods.singleOrNull {
        it.name == name && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") && it.returnType == returns &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuse("the extension has no public static $name bridge")

internal fun BytecodePatchContext.keepSentReelsOutOfTheChain(found: ChainFilter) {
    val viewer = chatReelsBridge("chainViewerId", STRING)
    val filter = found.filter
    filter.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0, p1 }, $IN_CHAIN
            move-result v0
            if-nez v0, :instagram
            const/4 v0, 0x0
            return v0
        """,
        ExternalLabel("instagram", filter.getInstruction(0)),
    )
    viewer.addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${found.chain}
            iget-object p0, p0, ${found.session}
            if-nez p0, :account
            const/4 p0, 0x0
            return-object p0
            :account
            iget-object p0, p0, $USER_ID
            return-object p0
        """.trimIndent(),
    )
}

/** The loads of a small constant a method may start with ahead of its first read. */
private val LOOKUP_CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

internal class ChainLookup(val lookup: MutableMethod, val entries: FieldReference, val list: Int, val message: FieldReference)

internal fun BytecodePatchContext.findChainLookup(found: ChainFilter, collector: ReelCollector): ChainLookup {
    val chain = found.chain
    val filter = found.filter.let { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
    val takes = listOf(POSITION, "Z")
    val lookups = classDefBy(chain).methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == CHAIN_REELS_LIST &&
            method.parameterTypes.map(CharSequence::toString) == takes &&
            method.implementation?.instructions?.any {
                it.opcode == Opcode.INVOKE_STATIC && "${(it as ReferenceInstruction).reference}" == filter
            } == true
    }
    val lookup = lookups.singleOrNull() ?: refuse("expected one lookup of $chain's reels asking its filter, found ${lookups.size}")
    val where = "$chain->${lookup.name}"
    val code = lookup.implementation!!.instructions.toList()
    // 459's lookup loads a constant ahead of the read, which changes nothing the read or the hook sees.
    val firstAt = code.indexOfFirst { it.opcode !in LOOKUP_CONSTANTS }
    val first = code.getOrNull(firstAt)
    val entries = (first as? ReferenceInstruction)?.reference as? FieldReference
    if (first?.opcode != Opcode.IGET_OBJECT || entries == null || entries.definingClass != chain || entries.type != LIST ||
        (first as TwoRegisterInstruction).registerB != lookup.localRegisterCount()
    ) {
        refuse("$where doesn't read the chain's list of messages first")
    }
    val list = (first as TwoRegisterInstruction).registerA
    if (code.indices.any { it != firstAt && code[it].writes(list) }) refuse("$where writes over its read of the chain's list")
    val message = code.indices.firstNotNullOfOrNull { at ->
        val read = code[at]
        val field = (read as? ReferenceInstruction)?.reference as? FieldReference
        val cast = code.getOrNull(at + 1)
        if (read.opcode != Opcode.IGET_OBJECT || field == null || field.type != "Ljava/lang/Object;" || cast?.opcode != Opcode.CHECK_CAST) {
            return@firstNotNullOfOrNull null
        }
        field.takeIf {
            (cast as OneRegisterInstruction).registerA == (read as TwoRegisterInstruction).registerA &&
                "${(cast as ReferenceInstruction).reference}" == collector.message.type
        }
    } ?: refuse("$where reads no entry's message as a ${collector.message.type}")
    val item = collector.media.definingClass
    if (code.none { it.opcode == Opcode.CHECK_CAST && "${(it as ReferenceInstruction).reference}" == item }) {
        refuse("$where doesn't hand out $item, the reel items a chat's messages hold")
    }
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) refuse("$where never returns its reels")
    if (returns.any { (code[it] as OneRegisterInstruction).registerA > 15 }) refuse("$where returns its reels from past v15")
    val flow = ControlFlow.of(lookup)
    if (returns.any { flow.exceptional[it].isNotEmpty() }) refuse("a try block covers a return of $where")
    val mutable = mutableClassDefBy(chain).methods.single { method ->
        method.name == lookup.name && !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.map(CharSequence::toString) == takes &&
            method.returnType == CHAIN_REELS_LIST
    }
    return ChainLookup(mutable, entries, list, message)
}

internal fun BytecodePatchContext.findChainLookupOrWarn(found: ChainFilter, collector: ReelCollector): ChainLookup? = try {
    findChainLookup(found, collector)
} catch (refusal: PatchException) {
    chatSwipeLog.warning("${refusal.message}. $PATCH goes in without debug chain lookup logging.")
    null
}

internal fun BytecodePatchContext.readChainLookups(found: ChainLookup) {
    val bridge = chatReelsBridge("chainMessage", "Ljava/lang/Object;")
    val lookup = found.lookup
    val code = lookup.implementation!!.instructions.toList()
    for (at in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.asReversed()) {
        val answer = (code[at] as OneRegisterInstruction).registerA
        lookup.addInstructionsAtControlFlowLabel(at, "invoke-static { v$answer, v${found.list} }, $CHAIN_LOOKED")
    }
    bridge.addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${found.message.definingClass}
            iget-object p0, p0, ${found.message}
            return-object p0
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.findViewerChainAsks(found: ChainLookup): List<MutableMethod> {
    val lookup = found.lookup
    fun named(method: MethodReference) = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
    fun Method.calls() = implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(::named) }
        ?: emptyList()
    val looks = named(lookup)
    val chain = classDefByOrNull(lookup.definingClass) ?: refuse("${lookup.definingClass} isn't in this build")
    val reaching = chain.methods.filter { looks in it.calls() }.map(::named).toSet() + looks
    fun takes(method: MethodReference) = method.parameterTypes.map(CharSequence::toString)
    fun asksOf(sync: Method) = sync.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.returnType == CHAIN_REELS_LIST }.distinctBy(::named)
        .mapNotNull { call ->
            classDefByOrNull(call.definingClass)?.methods?.firstOrNull { method ->
                method.name == call.name && method.returnType == call.returnType && takes(method) == takes(call)
            }
        }.filter { method -> method.calls().any { it in reaching } }
    val syncs = classesLoadingString(VIEWER_SYNC).flatMap { it.methods }.filter { it.implementation != null && loadsString(it, VIEWER_SYNC) }
    if (syncs.isEmpty()) refuse("found no Reels viewer sync loading \"$VIEWER_SYNC\"")
    val asking = syncs.map(::asksOf).filter { it.isNotEmpty() }
    if (asking.isEmpty()) refuse("no method loading \"$VIEWER_SYNC\" calls a method asking ${lookup.definingClass}->${lookup.name} for the chat's chain")
    val asks = asking.singleOrNull()
        ?: refuse("expected one Reels viewer sync loading \"$VIEWER_SYNC\" that asks for the chat's chain, found ${asking.size}")
    return asks.map { ask ->
        val where = "${ask.definingClass}->${ask.name}"
        val code = ask.implementation!!.instructions.toList()
        val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
        if (returns.isEmpty()) refuse("$where never returns the chain's reels")
        if (returns.any { (code[it] as OneRegisterInstruction).registerA > 15 }) refuse("$where returns the chain's reels from past v15")
        val flow = ControlFlow.of(ask)
        if (returns.any { flow.exceptional[it].isNotEmpty() }) refuse("a try block covers a return of $where")
        mutableClassDefBy(ask.definingClass).methods.single { method ->
            method.name == ask.name && method.returnType == ask.returnType && takes(method) == takes(ask)
        }
    }
}

internal fun BytecodePatchContext.findViewerChainAsksOrWarn(found: ChainLookup): List<MutableMethod>? = try {
    findViewerChainAsks(found)
} catch (refusal: PatchException) {
    chatSwipeLog.warning("${refusal.message}. $PATCH goes in without viewer chain ask logging.")
    null
}

internal fun tellViewerChainAsks(asks: List<MutableMethod>) {
    for (ask in asks) {
        val code = ask.implementation!!.instructions.toList()
        for (at in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.asReversed()) {
            val answer = (code[at] as OneRegisterInstruction).registerA
            ask.addInstructionsAtControlFlowLabel(at, "invoke-static { v$answer }, $VIEWER_ASKED")
        }
    }
}

internal class DisappearingChat(val direct: String, val flag: String)

internal fun BytecodePatchContext.findDisappearingChat(): DisappearingChat {
    val config = classDefByOrNull(VIEWER_CONFIG) ?: refuse("$VIEWER_CONFIG isn't in this build")
    val directs = config.fields.filter { it.type == DIRECT_DATA && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val direct = directs.singleOrNull() ?: refuse("$VIEWER_CONFIG holds ${directs.size} $DIRECT_DATA fields, not one")
    val data = classDefByOrNull(DIRECT_DATA) ?: refuse("$DIRECT_DATA isn't in this build")
    val texts = data.methods.filter {
        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == STRING && it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val text = texts.singleOrNull() ?: refuse("$DIRECT_DATA has ${texts.size} toString methods, not one")
    val code = text.implementation!!.instructions.toList()
    val where = "$DIRECT_DATA->toString"
    val pooled = poolAsks(code).filter { (at, number) ->
        pooledString((code[at] as ReferenceInstruction).reference as MethodReference, number) == DISAPPEARING_LABEL
    }.mapNotNull { (at, _) -> (at + 1).takeIf { code.getOrNull(it)?.opcode == Opcode.MOVE_RESULT_OBJECT } }
    val labels = code.indices.filter { ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == DISAPPEARING_LABEL } + pooled
    val label = labels.singleOrNull() ?: refuse("$where names \"$DISAPPEARING_LABEL\" ${labels.size} times, not once")
    val appends = (label + 1 until code.size).filter { at ->
        code[at].opcode == Opcode.INVOKE_VIRTUAL && ((code[at] as ReferenceInstruction).reference as? MethodReference)?.name == "append"
    }
    val labelRegister = (code[label] as OneRegisterInstruction).registerA
    appends.getOrNull(0)?.takeIf { at ->
        "${(code[at] as ReferenceInstruction).reference}" == TEXT_APPEND && (code[at] as? FiveRegisterInstruction)?.registerD == labelRegister &&
            (label + 1 until at).none { code[it].writes(labelRegister) }
    } ?: refuse("$where doesn't append \"$DISAPPEARING_LABEL\" right after loading it")
    val flagAppend = appends.getOrNull(1)?.takeIf { "${(code[it] as ReferenceInstruction).reference}" == FLAG_APPEND && code[it] is FiveRegisterInstruction }
        ?: refuse("$where doesn't append a boolean right after \"$DISAPPEARING_LABEL\"")
    val (read, flag) = flagRead(code, flagAppend, (code[flagAppend] as FiveRegisterInstruction).registerD)
        ?: refuse("$where appends a boolean after \"$DISAPPEARING_LABEL\" that isn't one of its own fields")
    val jumps = text.jumpTargets()
    if ((read + 1..flagAppend).any { it in jumps }) refuse("$where branches between reading the chat's disappearing messages and appending them")
    if (flag.definingClass != DIRECT_DATA || flag.type != "Z") {
        refuse("$where appends $flag after \"$DISAPPEARING_LABEL\", not a boolean field of its own")
    }
    return DisappearingChat("${direct.definingClass}->${direct.name}:${direct.type}", "$flag")
}

private fun flagRead(code: List<Instruction>, at: Int, register: Int): Pair<Int, FieldReference>? {
    var held = register
    for (index in at - 1 downTo 0) {
        val instruction = code[index]
        if (!instruction.writes(held)) continue
        when (instruction.opcode) {
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> held = (instruction as TwoRegisterInstruction).registerB
            Opcode.IGET_BOOLEAN -> return ((instruction as ReferenceInstruction).reference as? FieldReference)?.let { index to it }
            else -> return null
        }
    }
    return null
}

internal fun BytecodePatchContext.findDisappearingChatOrWarn(): DisappearingChat? = try {
    findDisappearingChat()
} catch (refusal: PatchException) {
    chatSwipeLog.warning("${refusal.message}. $PATCH goes in without disappearing chat tracking.")
    null
}

internal fun BytecodePatchContext.readDisappearingChats(found: DisappearingChat) {
    chatReelsBridge("disappearingChat", "Z").addInstructionsWithLabels(
        0,
        """
            check-cast p0, $VIEWER_CONFIG
            iget-object p0, p0, ${found.direct}
            if-nez p0, :read
            const/4 p0, 0x0
            return p0
            :read
            iget-boolean p0, p0, ${found.flag}
            return p0
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.leaveOutSentReels(found: Placeholders = findPlaceholders()) {
    for (way in listOf(found.add, found.update, found.insert)) {
        way.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${found.config}
                if-eqz v0, :instagram
                move-object/from16 v1, p1
                invoke-static { v1, v0 }, $LEAVE_OUT_SENT
                move-result-object v1
                move-object/from16 p1, v1
            """,
            ExternalLabel("instagram", way.getInstruction(0)),
        )
    }
}

internal fun BytecodePatchContext.findSingleReelInserts(found: Placeholders = findPlaceholders()): List<MutableMethod> =
    REELS_SINGLE_INSERT_TRACES.map { trace ->
        val traced = classesLoadingString(trace).flatMap { holder -> holder.methods.filter { loadsString(it, trace) } }
        val insert = traced.singleOrNull() ?: refuse("expected one method loading \"$trace\", found ${traced.size}")
        val takes = insert.parameterTypes.map(CharSequence::toString)
        val where = "${insert.definingClass}->${insert.name}"
        if (insert.definingClass != found.add.definingClass) refuse("$where isn't in the adapter ${found.add.definingClass}")
        if (AccessFlags.STATIC.isSet(insert.accessFlags) || insert.returnType != "Z" || takes.size != 2 ||
            !takes[0].startsWith("L") || takes[1] != "I"
        ) {
            refuse("$where(${takes.joinToString("")})${insert.returnType} isn't an instance insert handed a reel and a position")
        }
        if (insert.localRegisterCount() < 2) refuse("$where has fewer than two locals for the hook")
        if (0 in insert.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")
        mutableClassDefBy(insert.definingClass).methods.single { method ->
            method.name == insert.name && method.parameterTypes.map(CharSequence::toString) == takes
        }
    }

internal fun BytecodePatchContext.leaveOutSingleReels(
    found: Placeholders = findPlaceholders(),
    inserts: List<MutableMethod> = findSingleReelInserts(found),
) {
    for (insert in inserts) {
        insert.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${found.config}
                if-eqz v0, :instagram
                move-object/from16 v1, p1
                invoke-static { v1, v0 }, $INSERTS_REEL
                move-result v1
                if-nez v1, :instagram
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("instagram", insert.getInstruction(0)),
        )
    }
}

internal class ChatMediaTap(val tap: MutableMethod, val view: Int, val message: Int)

internal fun BytecodePatchContext.findChatMediaTap(read: FlagLoad = findChatReels()): ChatMediaTap {
    val owners = openersOf(read).map { it.definingClass }.distinct()
    val taps = owners.flatMap { owner ->
        classDefBy(owner).methods.filter { method ->
            val takes = method.parameterTypes.map(CharSequence::toString)
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && VIEW in takes && MESSAGE_ID in takes
        }
    }
    val tap = taps.singleOrNull()
        ?: refuse("expected one tap in ${owners.joinToString()} handed a view and a message, found ${taps.size}")
    val takes = tap.parameterTypes.map(CharSequence::toString)
    val where = "${tap.definingClass}->${tap.name}"
    if (takes.count { it == VIEW } != 1 || takes.count { it == MESSAGE_ID } != 1) {
        refuse("$where(${takes.joinToString("")})V is handed more than one view or message")
    }
    if (tap.localRegisterCount() < 2) refuse("$where has fewer than two locals for the hook")
    if (0 in tap.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")
    fun register(type: String) = 1 + takes.take(takes.indexOf(type)).sumOf { if (it == "J" || it == "D") 2 else 1 }

    val mutable = mutableClassDefBy(tap.definingClass).methods.single { method ->
        method.name == tap.name && method.parameterTypes.map(CharSequence::toString) == takes
    }
    return ChatMediaTap(mutable, register(VIEW), register(MESSAGE_ID))
}

internal fun BytecodePatchContext.guardChatMediaTaps(found: ChatMediaTap = findChatMediaTap()) {
    val tap = found.tap
    tap.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p${found.message}
            move-object/from16 v1, p${found.view}
            invoke-static { v0, v1 }, $OPEN
            move-result v0
            if-nez v0, :instagram
            return-void
        """,
        ExternalLabel("instagram", tap.getInstruction(0)),
    )
}

internal class ChatReelsEnd(
    val paging: MutableMethod,
    val chat: String,
    val blendChat: String? = null,
    val blendThread: String? = null,
)

internal fun BytecodePatchContext.findChatReelsEnd(): ChatReelsEnd {
    val pagings = classesLoadingString(DUAL_PAGING).flatMap { holder -> holder.methods.filter { loadsString(it, DUAL_PAGING) } }
    val paging = pagings.singleOrNull() ?: refuse("expected one method loading \"$DUAL_PAGING\", found ${pagings.size}")
    val takes = paging.parameterTypes.map(CharSequence::toString)
    val where = "${paging.definingClass}->${paging.name}"
    if (AccessFlags.STATIC.isSet(paging.accessFlags) || paging.returnType != "V" ||
        takes.size !in 4..5 || !takes[0].startsWith("L") || takes.takeLast(3) != listOf("Z", "Z", "Z")
    ) {
        refuse("$where(${takes.joinToString("")})${paging.returnType} isn't an instance request taking a source and three flags")
    }
    if (paging.localRegisterCount() < 1) refuse("$where has no local for the answer")
    if (0 in paging.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")
    val source = takes[0]

    val asks = classesLoadingString(CHAT_REELS_PATH).flatMap { holder ->
        holder.methods.filter { method ->
            !(method.parameterTypes.map(Any::toString) == listOf("I") && method.returnType == STRING) &&
                loadsString(method, CHAT_REELS_PATH)
        }
    }
    val ask = asks.singleOrNull() ?: refuse("expected one method asking for $CHAT_REELS_PATH, found ${asks.size}")
    val allPages = if (AccessFlags.STATIC.isSet(ask.accessFlags)) chatReelsPages(ask, source) else listOf(ask)
    val (blendPages, chatPages) = allPages.partition { method ->
        classDefByOrNull(method.definingClass)?.methods?.any { it.name == "<init>" && loadsString(it, BLEND_FEED) } == true
    }
    val page = chatPages.singleOrNull()
        ?: refuse("expected one $source asking ${ask.definingClass}->${ask.name} for $CHAT_REELS_PATH, found ${chatPages.size}")
    val chat = page.definingClass
    if (source !in classDefBy(chat).interfaces) refuse("$chat asks for $CHAT_REELS_PATH but isn't a $source, what $where pages")

    val blendPage = blendPages.singleOrNull()
    val blendThread = blendPage?.let { method ->
        val askRef = "${ask.definingClass}->${ask.name}"
        val insns = method.code()
        val askAt = insns.indexOfFirst { it.call()?.let { c -> "${c.definingClass}->${c.name}" } == askRef }
        if (askAt < 0) refuse("${method.definingClass}->${method.name} doesn't call $askRef")
        val threadField = (0 until askAt).reversed().firstNotNullOfOrNull { idx ->
            val field = insns[idx].field()
            if (insns[idx].opcode == Opcode.IGET_OBJECT && field != null && field.definingClass == method.definingClass && field.type == STRING) {
                "$field"
            } else {
                null
            }
        } ?: refuse("${method.definingClass}->${method.name} reads no chat thread field before calling $askRef")
        threadField
    }

    val code = paging.implementation!!.instructions.toList()
    val address = IntArray(code.size + 1)
    code.forEachIndexed { index, instruction -> address[index + 1] = address[index] + instruction.codeUnits }
    val last = paging.implementation!!.registerCount - 1
    val branch = code.indexOfFirst { it.opcode in BRANCHES }
    val target = if (branch < 0) -1 else address.indexOf(address[branch] + (code[branch] as OffsetInstruction).codeOffset)
    fun sideAt(from: Int): MethodReference? = (from until code.size).firstNotNullOfOrNull { at ->
        if (code[at].opcode in INTERFACE_CALLS) (code[at] as ReferenceInstruction).reference as MethodReference else null
    }
    val chatSide = if (target < 0) null else sideAt(target)
    val stockSide = if (branch < 0) null else sideAt(branch + 1)
    if (branch < 0 || code[branch].opcode != Opcode.IF_EQZ || (code[branch] as OneRegisterInstruction).registerA != last ||
        chatSide?.definingClass != source || chatSide.name != page.name || stockSide == null || stockSide.name == page.name
    ) {
        refuse("the first branch in $where isn't the last flag picking $source->${page.name}, the chat's own reels")
    }

    val mutable = mutableClassDefBy(paging.definingClass).methods.single { method ->
        method.name == paging.name && method.parameterTypes.map(CharSequence::toString) == takes
    }
    return ChatReelsEnd(mutable, chat, blendPage?.definingClass, blendThread)
}

private fun BytecodePatchContext.chatReelsPages(builder: Method, source: String): List<Method> {
    val takes = builder.parameterTypes.map(Any::toString)
    fun requestAt(instruction: Instruction): MethodReference? {
        if (instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE) return null
        return ((instruction as ReferenceInstruction).reference as? MethodReference)?.takeIf { it.returnType == builder.returnType }
    }
    val pages = classesCalling(builder.definingClass, builder.name, takes, builder.returnType)
        .filter { source in it.interfaces }
        .flatMap { it.methods }
        .filter { method ->
            val requests = method.implementation?.instructions?.mapNotNull(::requestAt).orEmpty()
            requests.isNotEmpty() && requests.all { request ->
                request.definingClass == builder.definingClass && request.name == builder.name &&
                    request.parameterTypes.map(Any::toString) == takes
            }
        }
    return pages
}

internal fun BytecodePatchContext.stopAfterChatReels(found: ChatReelsEnd = findChatReelsEnd()) {
    val paging = found.paging
    paging.addInstructionsWithLabels(
        0,
        if (found.blendChat != null && found.blendThread != null) {
            """
                if-eqz p${paging.parameterTypes.size}, :instagram
                move-object/from16 v0, p1
                instance-of v0, v0, ${found.chat}
                if-nez v0, :stop_check
                move-object/from16 v0, p1
                instance-of v0, v0, ${found.blendChat}
                if-eqz v0, :instagram
                move-object/from16 v0, p1
                check-cast v0, ${found.blendChat}
                iget-object v0, v0, ${found.blendThread}
                if-nez v0, :stop_check
                goto :instagram
                :stop_check
                invoke-static { }, $STOP
                move-result v0
                if-eqz v0, :instagram
                return-void
            """
        } else {
            """
                if-eqz p${paging.parameterTypes.size}, :instagram
                move-object/from16 v0, p1
                instance-of v0, v0, ${found.chat}
                if-eqz v0, :instagram
                invoke-static { }, $STOP
                move-result v0
                if-eqz v0, :instagram
                return-void
            """
        },
        ExternalLabel("instagram", paging.getInstruction(0)),
    )
}

internal class MoreReels(
    val request: MutableMethod,
    val config: String,
    val direct: String,
    val fetcher: String,
    val source: String,
    val chat: String,
    val blendChat: String? = null,
    val blendThread: String? = null,
)

internal fun BytecodePatchContext.findMoreReels(end: ChatReelsEnd = findChatReelsEnd()): MoreReels {
    val requests = classesLoadingString(MORE_REELS).flatMap { holder -> holder.methods.filter { loadsString(it, MORE_REELS) } }
    val request = requests.singleOrNull() ?: refuse("expected one method loading \"$MORE_REELS\", found ${requests.size}")
    val where = "${request.definingClass}->${request.name}"
    if (AccessFlags.STATIC.isSet(request.accessFlags) || request.returnType != "V") {
        refuse("$where(${request.parameterTypes.joinToString("")})${request.returnType} isn't an instance request returning nothing")
    }
    if (request.localRegisterCount() < 1) refuse("$where has no local for the answer")
    if (0 in request.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")

    val configs = request.implementation!!.instructions.mapNotNull { instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        if (field.definingClass == request.definingClass && field.type == VIEWER_CONFIG) "$field" else null
    }.distinct()
    val config = configs.singleOrNull() ?: refuse("$where reads ${configs.size} $VIEWER_CONFIG fields of its viewer, not one")
    val directs = classDefBy(VIEWER_CONFIG).fields.filter { it.type == DIRECT_DATA && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val direct = directs.singleOrNull() ?: refuse("$VIEWER_CONFIG holds ${directs.size} $DIRECT_DATA fields, not one")

    val pagingClass = end.paging.definingClass
    val code = request.implementation!!.instructions.toList()
    val fetchers = code.indices.mapNotNull { at ->
        val call = (code[at] as? ReferenceInstruction)?.reference as? MethodReference
        if (call?.definingClass != pagingClass) return@mapNotNull null
        val receiver = when (val invoke = code[at]) {
            is RegisterRangeInstruction -> invoke.startRegister
            is FiveRegisterInstruction -> invoke.registerC
            else -> return@mapNotNull null
        }
        fetcherRead(code, at, receiver, request.definingClass)
    }.distinct()
    val fetcher = fetchers.singleOrNull()
        ?: refuse("$where asks $pagingClass through ${fetchers.size} fields of its viewer, not one")
    val sourceType = end.paging.parameterTypes.first().toString()
    val sourceTypes = setOf(sourceType) + classDefByOrNull(sourceType)?.interfaces.orEmpty()
    val sources = classDefBy(pagingClass).fields.filter { it.type in sourceTypes && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val source = sources.singleOrNull() ?: refuse("$pagingClass holds ${sources.size} fields for the source it pages, not one")

    val takes = request.parameterTypes.map(CharSequence::toString)
    val mutable = mutableClassDefBy(request.definingClass).methods.single { method ->
        method.name == request.name && method.parameterTypes.map(CharSequence::toString) == takes
    }
    return MoreReels(
        mutable, config, "$VIEWER_CONFIG->${direct.name}:$DIRECT_DATA", fetcher,
        "$pagingClass->${source.name}:${source.type}", end.chat, end.blendChat, end.blendThread,
    )
}

private fun fetcherRead(code: List<Instruction>, at: Int, receiver: Int, owner: String): String? {
    for (index in at - 1 downTo 0) {
        val instruction = code[index] as? OneRegisterInstruction ?: continue
        if (instruction.registerA != receiver) continue
        if (instruction.opcode != Opcode.IGET_OBJECT) return null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        return if (field.definingClass == owner) "$field" else null
    }
    return null
}

internal fun BytecodePatchContext.stopMoreReels(found: MoreReels = findMoreReels()) {
    val request = found.request
    val instructions = if (found.blendChat != null && found.blendThread != null) {
        """
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.fetcher}
            if-eqz v0, :ask
            iget-object v0, v0, ${found.source}
            instance-of v0, v0, ${found.chat}
            if-nez v0, :instagram
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.fetcher}
            iget-object v0, v0, ${found.source}
            instance-of v0, v0, ${found.blendChat}
            if-eqz v0, :ask
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.fetcher}
            iget-object v0, v0, ${found.source}
            check-cast v0, ${found.blendChat}
            iget-object v0, v0, ${found.blendThread}
            if-nez v0, :instagram
            :ask
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.config}
            if-eqz v0, :instagram
            iget-object v0, v0, ${found.direct}
            if-eqz v0, :instagram
            invoke-static { }, $STOP
            move-result v0
            if-eqz v0, :instagram
            return-void
        """
    } else {
        """
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.fetcher}
            if-eqz v0, :ask
            iget-object v0, v0, ${found.source}
            instance-of v0, v0, ${found.chat}
            if-nez v0, :instagram
            :ask
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.config}
            if-eqz v0, :instagram
            iget-object v0, v0, ${found.direct}
            if-eqz v0, :instagram
            invoke-static { }, $STOP
            move-result v0
            if-eqz v0, :instagram
            return-void
        """
    }
    request.addInstructionsWithLabels(
        0,
        instructions,
        ExternalLabel("instagram", request.getInstruction(0)),
    )
}

internal class CachedReels(val insert: MutableMethod, val controller: Int, val config: List<String>)

internal fun BytecodePatchContext.findCachedReels(): CachedReels {
    val inserts = classesLoadingString(CACHED_REEL).flatMap { holder -> holder.methods.filter { loadsString(it, CACHED_REEL) } }
    val insert = inserts.singleOrNull() ?: refuse("expected one method loading \"$CACHED_REEL\", found ${inserts.size}")
    val takes = insert.parameterTypes.map(CharSequence::toString)
    val where = "${insert.definingClass}->${insert.name}"
    if (!AccessFlags.STATIC.isSet(insert.accessFlags) || insert.returnType != "V" || takes.count { it == insert.definingClass } != 1) {
        refuse("$where(${takes.joinToString("")})${insert.returnType} isn't a static insert handed its controller")
    }
    if (insert.localRegisterCount() < 1) refuse("$where has no local for the answer")
    if (0 in insert.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")

    val reads = insert.implementation!!.instructions.filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == insert.definingClass }.distinctBy { "$it" }
    val configs = reads.mapNotNull { configThrough(listOf(it)) }.distinct()
    val config = configs.singleOrNull()
        ?: refuse("$where reads ${configs.size} fields of its controller leading to a $VIEWER_CONFIG, not one")
    val controller = takes.take(takes.indexOf(insert.definingClass)).sumOf { if (it == "J" || it == "D") 2 else 1 }

    val mutable = mutableClassDefBy(insert.definingClass).methods.single { method ->
        method.name == insert.name && method.parameterTypes.map(CharSequence::toString) == takes
    }
    return CachedReels(mutable, controller, config)
}

internal fun BytecodePatchContext.stopCachedReels(found: CachedReels = findCachedReels()) {
    val insert = found.insert
    insert.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p${found.controller}
            ${configWalk("v0", found.config, "instagram")}
            invoke-static { v0 }, $STOP_CACHED
            move-result v0
            if-eqz v0, :instagram
            return-void
        """,
        ExternalLabel("instagram", insert.getInstruction(0)),
    )
}

internal class Placeholders(
    val add: MutableMethod,
    val shimmer: MutableMethod,
    val config: String,
    val update: MutableMethod,
    val insert: MutableMethod,
)

internal fun BytecodePatchContext.findPlaceholders(): Placeholders {
    val adds = classesLoadingString(ADD_REELS).flatMap { holder -> holder.methods.filter { loadsString(it, ADD_REELS) } }
    val add = adds.singleOrNull() ?: refuse("expected one method loading \"$ADD_REELS\", found ${adds.size}")
    val takes = add.parameterTypes.map(CharSequence::toString)
    val where = "${add.definingClass}->${add.name}"
    if (AccessFlags.STATIC.isSet(add.accessFlags) || add.returnType != "V" || takes != listOf(LIST, "Z")) {
        refuse("$where(${takes.joinToString("")})${add.returnType} isn't an instance add handed reels and a flag")
    }
    if (add.localRegisterCount() < 2) refuse("$where has fewer than two locals for the answer")
    if (0 in add.jumpTargets()) refuse("a jump or exception handler enters $where at its first instruction")

    fun reads(owner: String, type: String) = add.implementation!!.instructions.mapNotNull { instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        if (field.definingClass == owner && field.type == type) "$field" else null
    }.distinct()
    val configs = reads(add.definingClass, VIEWER_CONFIG)
    val config = configs.singleOrNull() ?: refuse("$where reads ${configs.size} $VIEWER_CONFIG fields of its adapter, not one")

    val shimmers = classDefBy(add.definingClass).methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(POSITION) &&
            method.implementation?.instructions?.any { instruction ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                call != null && call.definingClass == add.definingClass && call.name == add.name &&
                    call.parameterTypes.map(CharSequence::toString) == takes
            } == true
    }
    val shimmer = shimmers.singleOrNull()
        ?: refuse("expected one method of ${add.definingClass} handed a position that calls ${add.name}, found ${shimmers.size}")
    val at = "${shimmer.definingClass}->${shimmer.name}"
    if (shimmer.localRegisterCount() < 1) refuse("$at has no local for the answer")
    if (0 in shimmer.jumpTargets()) refuse("a jump or exception handler enters $at at its first instruction")

    fun wayIn(what: String, wanted: List<String>, extra: (Method) -> Boolean): Method {
        val found = classDefBy(add.definingClass).methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && method.name != add.name &&
                method.parameterTypes.map(CharSequence::toString) == wanted && extra(method)
        }
        val way = found.singleOrNull()
            ?: refuse("expected one $what of ${add.definingClass} handed ${wanted.joinToString("")}, found ${found.size}")
        val there = "${way.definingClass}->${way.name}"
        if (way.localRegisterCount() < 2) refuse("$there has fewer than two locals for the hook")
        if (0 in way.jumpTargets()) refuse("a jump or exception handler enters $there at its first instruction")
        return way
    }
    val update = wayIn("update calling ${add.name}", takes) { method ->
        method.implementation?.instructions?.any { instruction ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            call != null && call.definingClass == add.definingClass && call.name == add.name &&
                call.parameterTypes.map(CharSequence::toString) == takes
        } == true
    }
    val code = update.implementation!!.instructions.toList()
    val reels = update.implementation!!.registerCount - 2
    val fields = code.withIndex().mapNotNull { (index, instruction) ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        if (field.definingClass != add.definingClass) return@mapNotNull null
        val into = (instruction as TwoRegisterInstruction).registerA
        val call = code.drop(index + 1).firstOrNull { later ->
            later is FiveRegisterInstruction && later.registerCount > 1 && later.registerC == into &&
                (later as ReferenceInstruction).reference is MethodReference
        } as FiveRegisterInstruction? ?: return@mapNotNull null
        val handed = listOf(call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount - 1)
        if (reels in handed) "$field" else null
    }.distinct()
    val items = fields.singleOrNull()
        ?: refuse("${update.definingClass}->${update.name} hands its reels to ${fields.size} fields of its adapter, not one")
    val insert = wayIn("insert at a position reading $items", listOf(LIST, "I")) { method ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.IGET_OBJECT && "${(instruction as ReferenceInstruction).reference}" == items
        } == true
    }

    val methods = mutableClassDefBy(add.definingClass).methods
    fun mutable(method: Method) = methods.single { m ->
        m.name == method.name && m.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }
    return Placeholders(mutable(add), mutable(shimmer), config, mutable(update), mutable(insert))
}

internal fun BytecodePatchContext.skipPlaceholders(found: Placeholders = findPlaceholders()) {
    val add = found.add
    add.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.config}
            if-eqz v0, :instagram
            move/from16 v1, p2
            invoke-static { v0, v1 }, $PLACEHOLDER
            move-result v1
            move/from16 p2, v1
        """,
        ExternalLabel("instagram", add.getInstruction(0)),
    )
    val shimmer = found.shimmer
    shimmer.addInstructionsWithLabels(
        0,
        """
            if-eqz p1, :instagram
            move-object/from16 v0, p0
            iget-object v0, v0, ${found.config}
            if-eqz v0, :instagram
            invoke-static { v0 }, $STOP_CACHED
            move-result v0
            if-eqz v0, :instagram
            return-void
        """,
        ExternalLabel("instagram", shimmer.getInstruction(0)),
    )
}

private fun BytecodePatchContext.configThrough(ways: List<FieldReference>): List<String>? {
    for ((at, way) in ways.withIndex()) {
        val configs = classDefByOrNull(way.type)?.fields?.filter { field ->
            field.type == VIEWER_CONFIG && !AccessFlags.STATIC.isSet(field.accessFlags) && AccessFlags.PUBLIC.isSet(field.accessFlags)
        } ?: continue
        val config = configs.singleOrNull() ?: continue
        return ways.take(at + 1).map { "$it" } + "${way.type}->${config.name}:$VIEWER_CONFIG"
    }
    return null
}

private fun configWalk(register: String, path: List<String>, label: String? = null): String =
    path.withIndex().joinToString("\n") { (at, field) ->
        "iget-object $register, $register, $field" + if (label != null && at < path.lastIndex) "\nif-eqz $register, :$label" else ""
    }

internal class RefreshReads(val flag: String, val readers: List<MutableMethod>)

private fun readsFlag(instruction: Instruction, flag: String): Boolean {
    if (instruction.opcode != Opcode.IGET_BOOLEAN) return false
    val read = instruction as TwoRegisterInstruction
    return "${(instruction as ReferenceInstruction).reference}" == flag && read.registerA != read.registerB &&
        read.registerA <= 15 && read.registerB <= 15
}

internal fun BytecodePatchContext.findRefreshReads(): RefreshReads {
    val refreshes = classesLoadingString(REFRESH_NOT_ALLOWED).flatMap { holder -> holder.methods.filter { loadsString(it, REFRESH_NOT_ALLOWED) } }
    val refresh = refreshes.singleOrNull() ?: refuse("expected one method loading \"$REFRESH_NOT_ALLOWED\", found ${refreshes.size}")
    val where = "${refresh.definingClass}->${refresh.name}"
    val code = refresh.implementation!!.instructions.toList()
    val read = code.indexOfFirst { instruction ->
        instruction.opcode == Opcode.IGET_BOOLEAN &&
            ((instruction as ReferenceInstruction).reference as FieldReference).definingClass == VIEWER_CONFIG
    }
    val test = code.getOrNull(read + 1)
    if (read < 0 || test?.opcode != Opcode.IF_EQZ ||
        (test as OneRegisterInstruction).registerA != (code[read] as OneRegisterInstruction).registerA
    ) {
        refuse("$where doesn't test a $VIEWER_CONFIG boolean first, its permission to refresh")
    }
    val field = (code[read] as ReferenceInstruction).reference as FieldReference
    val flag = "$field"
    if (!readsFlag(code[read], flag)) refuse("$where reads $flag into the config's own register")

    val readers = classesAccessing(VIEWER_CONFIG, field.name, Opcode.IGET_BOOLEAN).filter { it.type != VIEWER_CONFIG }.flatMap { holder ->
        mutableClassDefBy(holder.type).methods.filter { method ->
            method.implementation?.instructions?.any { readsFlag(it, flag) } == true
        }
    }
    return RefreshReads(flag, readers)
}

internal fun BytecodePatchContext.refreshFromChats(found: RefreshReads = findRefreshReads()) {
    found.readers.forEach { method ->
        val code = method.implementation!!.instructions.toList()
        code.indices.filter { readsFlag(code[it], found.flag) }.sortedDescending().forEach { at ->
            val read = code[at] as TwoRegisterInstruction
            method.addInstructionsWithLabels(
                at + 1,
                """
                    if-eqz v${read.registerA}, :done
                    invoke-static { v${read.registerB} }, $REFRESH
                    move-result v${read.registerA}
                """,
                ExternalLabel("done", method.getInstruction(at + 1)),
            )
        }
    }
}

internal class ChatViewers(
    val setup: MutableMethod,
    val field: String,
    val config: String,
    val pager: Int,
    val holder: Int,
    val free: Int,
)

internal fun BytecodePatchContext.findChatViewers(): ChatViewers {
    val setup = reelsPagerSetup(reelsPager(::refuse), ::refuse)
    val where = "${setup.definingClass}->${setup.name}"
    val code = setup.implementation!!.instructions.toList()
    val stores = code.indices.filter { at ->
        code[at].opcode == Opcode.IPUT_OBJECT && ((code[at] as ReferenceInstruction).reference as FieldReference).type == VIEW_PAGER
    }
    val store = stores.singleOrNull() ?: refuse("expected $where to store one $VIEW_PAGER, found ${stores.size}")
    if (store in setup.jumpTargets()) refuse("something in $where jumps to its store of the pager")
    val field = (code[store] as ReferenceInstruction).reference as FieldReference
    val configs = classDefBy(field.definingClass).fields.filter { it.type == VIEWER_CONFIG && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val config = configs.singleOrNull() ?: refuse("${field.definingClass} holds ${configs.size} $VIEWER_CONFIG fields, not one")
    val stored = code[store] as TwoRegisterInstruction
    val free = setup.freeLocalsAt(PATCH, store, 1, except = listOf(stored.registerA, stored.registerB)).single()

    val takes = setup.parameterTypes.map(CharSequence::toString)
    val mutable = mutableClassDefBy(setup.definingClass).methods.single { method ->
        method.name == setup.name && method.parameterTypes.map(CharSequence::toString) == takes
    }
    return ChatViewers(
        mutable, "$field", "${field.definingClass}->${config.name}:$VIEWER_CONFIG",
        stored.registerA, stored.registerB, free,
    )
}

internal fun BytecodePatchContext.watchChatViewers(found: ChatViewers = findChatViewers()) {
    val setup = found.setup
    val store = setup.implementation!!.instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.IPUT_OBJECT && "${(instruction as ReferenceInstruction).reference}" == found.field
    }
    if (store < 0) refuse("${setup.definingClass}->${setup.name} no longer stores ${found.field}")
    setup.addInstructionsWithLabels(
        store,
        """
            iget-object v${found.free}, v${found.holder}, ${found.config}
            if-eqz v${found.free}, :done
            invoke-static { v${found.pager}, v${found.free} }, $VIEWER
        """,
        ExternalLabel("done", setup.getInstruction(store)),
    )
}

internal class ReplyBar(
    val hint: MutableMethod,
    val hintAsks: MutableMethod,
    val hintInfo: Int,
    val hintFree: List<Int>,
    val current: MutableMethod,
    val currentInfo: Int,
    val currentFree: List<Int>,
    val currentItem: String,
    val info: String,
    val init: String,
    val message: FieldReference,
    val adapter: List<FieldReference>,
    val count: MethodReference,
    val item: MethodReference,
    val config: List<String>,
    val built: Int,
    val wrapper: Int,
    val chat: Int,
)

private fun replyCall(method: Method) =
    "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

private fun replyJoin(method: Method, info: String): Int? {
    if (method.implementation == null) return null
    val flow = ControlFlow.of(method)
    val code = flow.instructions
    val ways = Array(code.size) { mutableListOf<Int>() }
    code.indices.forEach { from -> flow.normal[from].forEach { ways[it] += from } }
    fun leavesInfo(at: Int, register: Int): Boolean {
        val instruction = code.getOrNull(at) ?: return false
        if ((instruction as? OneRegisterInstruction)?.registerA != register) return false
        return when (instruction.opcode) {
            Opcode.CHECK_CAST -> "${(instruction as ReferenceInstruction).reference}" == info
            Opcode.MOVE_RESULT_OBJECT -> ((code.getOrNull(at - 1) as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == info
            else -> false
        }
    }
    val targets = method.jumpTargets()
    return code.indices.filter { at ->
        val test = code[at]
        if (test.opcode !in INFO_TESTS || at !in targets) return@filter false
        val register = (test as OneRegisterInstruction).registerA
        register <= 15 && ways[at].any { way ->
            val last = if (code[way].opcode in GOTOS && ways[way] == listOf(way - 1)) way - 1 else way
            leavesInfo(last, register)
        }
    }.singleOrNull()
}

private fun replyRegister(method: Method, at: Int) =
    (method.implementation!!.instructions.elementAt(at) as OneRegisterInstruction).registerA

private fun BytecodePatchContext.hintAsks(hint: Method, info: String): Pair<Method, List<Int>>? {
    val code = hint.implementation?.instructions?.toList() ?: return null
    val self = hint.localRegisterCount()
    val page = hint.parameterRegisterNumber(0)
    val handed = code.indices.mapNotNull { at ->
        val call = code[at]
        val reference = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (call.opcode != Opcode.INVOKE_VIRTUAL || reference == null || reference.definingClass != hint.definingClass ||
            reference.parameterTypes.map(CharSequence::toString) != listOf("I")
        ) return@mapNotNull null
        val registers = call as FiveRegisterInstruction
        if (registers.registerCount != 2 || registers.registerC != self || registers.registerD != page) null else reference to at
    }
    val asked = handed.groupBy { (reference, _) -> "$reference" }.mapNotNull { (_, calls) ->
        val reference = calls.first().first
        val method = classDefBy(hint.definingClass).methods.singleOrNull { method ->
            method.name == reference.name && method.returnType == reference.returnType && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map(CharSequence::toString) == listOf("I")
        }
        if (method == null || replyJoin(method, info) == null) null else method to calls.map { it.second }
    }
    return asked.singleOrNull()
}

private fun fieldsTo(code: List<Instruction>, at: Int, register: Int, start: Int): List<FieldReference>? {
    fun writes(index: Int, register: Int): Boolean {
        val instruction = code[index]
        val destination = (instruction as? OneRegisterInstruction)?.registerA ?: return false
        return instruction.opcode.setsRegister() &&
            (destination == register || (instruction.opcode.setsWideRegister() && destination + 1 == register))
    }
    val path = ArrayDeque<FieldReference>()
    var wanted = register
    var index = at - 1
    while (wanted != start) {
        val write = (index downTo 0).firstOrNull { writes(it, wanted) } ?: return null
        if (code[write].opcode != Opcode.IGET_OBJECT) return null
        path.addFirst((code[write] as ReferenceInstruction).reference as FieldReference)
        wanted = (code[write] as TwoRegisterInstruction).registerB
        index = write - 1
    }
    return if (path.isEmpty() || (0..index).any { writes(it, start) }) null else path.toList()
}

private fun virtualCalls(code: List<Instruction>) = code.mapNotNull { instruction ->
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL) null else (instruction as ReferenceInstruction).reference as MethodReference
}.distinctBy { "$it" }

internal fun BytecodePatchContext.findReplyBar(collector: ReelCollector = findReelCollector()): ReplyBar {
    fun names(types: List<CharSequence>) = types.map(CharSequence::toString)
    fun takes(method: Method) = names(method.parameterTypes)
    fun isStatic(method: Method) = AccessFlags.STATIC.isSet(method.accessFlags)
    val loaders = classesLoadingString(REPLY_INFO_MISSING).flatMap { it.methods }.filter { method ->
        !(isStatic(method) && takes(method) == listOf("I") && method.returnType == STRING) && loadsString(method, REPLY_INFO_MISSING)
    }
    val current = loaders.singleOrNull()
        ?: refuse("expected one method loading \"$REPLY_INFO_MISSING\", the reply bar's reply info, found ${loaders.size}")
    val controller = current.definingClass
    if (!isStatic(current) || takes(current) != listOf(controller) || !current.returnType.startsWith("L")) {
        refuse("$controller->${current.name} isn't a static method taking $controller and answering an object")
    }
    val methods = classDefBy(controller).methods
    val hints = methods.filter { !isStatic(it) && takes(it) == listOf("I") && it.returnType == "V" && it.implementation != null }
    val hint = hints.singleOrNull() ?: refuse("expected $controller to have one instance (I)V method, its hint update, found ${hints.size}")
    val itemType = collector.media.definingClass
    val currentItems = methods.filter { isStatic(it) && takes(it) == listOf(controller) && it.returnType == itemType }
    val currentItem = currentItems.singleOrNull()
        ?: refuse("expected $controller to have one static method taking it and answering a $itemType, its reel on screen, found ${currentItems.size}")

    val itemCode = currentItem.implementation?.instructions?.toList().orEmpty()
    val items = virtualCalls(itemCode).filter { names(it.parameterTypes) == listOf("I") && it.returnType == itemType }
    val item = items.singleOrNull() ?: refuse("$controller->${currentItem.name} asks for ${items.size} reel items at a position, not one")
    val counts = virtualCalls(itemCode).filter { it.definingClass == item.definingClass && it.parameterTypes.isEmpty() && it.returnType == "I" }
    val count = counts.singleOrNull() ?: refuse("$controller->${currentItem.name} asks ${item.definingClass} for ${counts.size} counts, not one")
    val asked = itemCode.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL && "${(it as ReferenceInstruction).reference}" == "$item" }
    val adapter = (itemCode[asked] as? FiveRegisterInstruction)?.let { call ->
        fieldsTo(itemCode, asked, call.registerC, currentItem.parameterRegisterNumber(0))
    } ?: refuse("$controller->${currentItem.name} doesn't reach its ${item.definingClass} through fields of $controller")
    for (field in adapter) {
        val declared = classDefByOrNull(field.definingClass)?.fields?.singleOrNull { it.name == field.name && it.type == field.type }
        if (declared == null || !AccessFlags.PUBLIC.isSet(declared.accessFlags) || AccessFlags.STATIC.isSet(declared.accessFlags)) {
            refuse("$field, on the way to the reply bar's adapter, isn't a public instance field the extension can read")
        }
    }
    val config = configThrough(adapter) ?: refuse("nothing on $controller's way to its adapter holds the viewer's $VIEWER_CONFIG")

    val info = current.returnType
    val inits = (classDefByOrNull(info) ?: refuse("$info isn't in this build")).methods.filter { it.name == "<init>" }
    val init = inits.singleOrNull() ?: refuse("$info has ${inits.size} constructors, not one")
    val params = takes(init)
    val first = params.indexOf(STRING)
    if (first < 0) refuse("$info's constructor takes no String message")
    fun width(type: String) = if (type == "J" || type == "D") 2 else 1
    val self = init.implementation!!.registerCount - 1 - params.sumOf { width(it) }
    val handed = self + 1 + params.take(first).sumOf { width(it) }
    val messages = init.implementation!!.instructions.mapNotNull { instruction ->
        if (instruction.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
        val stored = instruction as TwoRegisterInstruction
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        if (stored.registerA == handed && stored.registerB == self && field.definingClass == info) field else null
    }.distinctBy { "$it" }
    val message = messages.singleOrNull() ?: refuse("$info's constructor stores its message in ${messages.size} fields, not one")

    val collect = collector.collect
    val where = "${collect.definingClass}->${collect.name}"
    val initCall = replyCall(init)
    val collectCode = collect.implementation!!.instructions.toList()
    val builds = collectCode.indices.filter { at ->
        collectCode[at].opcode == Opcode.INVOKE_DIRECT && "${(collectCode[at] as ReferenceInstruction).reference}" == initCall
    }
    val built = builds.singleOrNull() ?: refuse("$where builds ${builds.size} $info, not one")
    val flow = ControlFlow.of(collect)
    val enters = flow.instructions.indices.filter { from -> from != built && built + 1 in flow.normal[from] }
    if (built + 1 >= collectCode.size || enters.any { it > built } || flow.exceptional.any { built + 1 in it }) {
        refuse("something in $where jumps to just after it builds a $info")
    }
    val infoRegister = (collectCode[built] as FiveRegisterInstruction).registerC
    val (wrapper, chat) = collect.freeLocalsAt(PATCH, built + 1, 2, except = listOf(infoRegister))

    val (asks, handing) = if (replyJoin(hint, info) != null) hint to emptyList() else {
        hintAsks(hint, info) ?: refuse("$controller->${hint.name} has no one place its ways to a $info meet")
    }
    val hintJoin = replyJoin(asks, info)!!
    val hintInfo = replyRegister(asks, hintJoin)
    val hintFree = asks.freeLocalsAt(PATCH, hintJoin, 3, except = listOf(hintInfo))
    val currentJoin = replyJoin(current, info) ?: refuse("$controller->${current.name} has no one place its ways to a $info meet")
    val currentInfo = replyRegister(current, currentJoin)
    val currentFree = current.freeLocalsAt(PATCH, currentJoin, 2, except = listOf(currentInfo))
    collect.requireParameterIntact(PATCH, 0, listOf(built + 1))
    collect.requireThisIntact(PATCH, listOf(built + 1))
    asks.requireThisIntact(PATCH, listOf(hintJoin))
    asks.requireParameterIntact(PATCH, 0, listOf(hintJoin))
    if (handing.isNotEmpty()) {
        hint.requireThisIntact(PATCH, handing)
        hint.requireParameterIntact(PATCH, 0, handing)
    }
    current.requireParameterIntact(PATCH, 0, listOf(currentJoin))

    val mutable = mutableClassDefBy(controller).methods
    fun mutableOf(method: Method) = mutable.single { it.name == method.name && takes(it) == takes(method) }
    return ReplyBar(
        mutableOf(hint), mutableOf(asks), hintInfo, hintFree, mutableOf(current), currentInfo, currentFree, replyCall(currentItem),
        info, initCall, message, adapter, count, item, config, infoRegister, wrapper, chat,
    )
}

internal fun BytecodePatchContext.giveSwipedReelsTheirReplies(collector: ReelCollector, found: ReplyBar = findReplyBar(collector)) {
    val collect = collector.collect
    val built = collect.implementation!!.instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_DIRECT && "${(instruction as ReferenceInstruction).reference}" == found.init
    }
    if (built < 0) refuse("${collect.definingClass}->${collect.name} no longer builds a ${found.info}")
    collect.addInstructions(
        built + 1,
        """
            move-object/from16 v${found.wrapper}, p1
            move-object/from16 v${found.chat}, p0
            invoke-static { v${found.built}, v${found.wrapper}, v${found.chat} }, $COLLECTED
        """,
    )

    val hint = found.hintAsks
    val hintJoin = replyJoin(hint, found.info) ?: refuse("${hint.definingClass}->${hint.name} no longer tests a ${found.info}")
    val (page, adapter, config) = found.hintFree
    hint.addInstructionsAtControlFlowLabel(
        hintJoin,
        """
            move-object/from16 v$config, p0
            iget-object v$adapter, v$config, ${found.adapter.first()}
            ${found.adapter.drop(1).joinToString("\n") { "iget-object v$adapter, v$adapter, $it" }}
            ${configWalk("v$config", found.config)}
            move/from16 v$page, p1
            invoke-static { v${found.hintInfo}, v$config, v$adapter, v$page }, $REPLY_TO
            move-result-object v${found.hintInfo}
            check-cast v${found.hintInfo}, ${found.info}
        """,
    )

    val current = found.current
    val currentJoin = replyJoin(current, found.info) ?: refuse("${current.definingClass}->${current.name} no longer tests a ${found.info}")
    val (viewer, item) = found.currentFree
    current.addInstructionsAtControlFlowLabel(
        currentJoin,
        """
            move-object/from16 v$viewer, p0
            invoke-static { v$viewer }, ${found.currentItem}
            move-result-object v$item
            ${configWalk("v$viewer", found.config)}
            invoke-static { v${found.currentInfo}, v$viewer, v$item }, $REPLY_INFO
            move-result-object v${found.currentInfo}
            check-cast v${found.currentInfo}, ${found.info}
        """,
    )

    val stubs = mutableClassDefBy(CHAT_REELS).methods
    fun bridge(name: String, takes: List<String>, returns: String) = stubs.singleOrNull {
        it.name == name && it.parameterTypes.map(Any::toString) == takes && it.returnType == returns &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuse("the extension has no public static $name bridge")
    bridge("messageOf", listOf("Ljava/lang/Object;"), STRING).addInstructions(
        0,
        """
            check-cast p0, ${found.info}
            iget-object p0, p0, ${found.message}
            return-object p0
        """,
    )
    bridge("count", listOf("Ljava/lang/Object;"), "I").addInstructions(
        0,
        """
            check-cast p0, ${found.count.definingClass}
            invoke-virtual { p0 }, ${found.count}
            move-result p0
            return p0
        """,
    )
    bridge("item", listOf("Ljava/lang/Object;", "I"), "Ljava/lang/Object;").addInstructions(
        0,
        """
            check-cast p0, ${found.item.definingClass}
            invoke-virtual { p0, p1 }, ${found.item}
            move-result-object p0
            return-object p0
        """,
    )
}

internal class ReelMessage(
    val builder: String,
    val item: String,
    val message: FieldReference,
    val senders: FieldReference,
    val sent: FieldReference,
    val sender: String,
    val senderInit: MethodReference,
    val userType: String,
    val user: FieldReference?,
    val time: FieldReference?,
    val info: String,
    val init: String,
)

private fun callRegisters(instruction: Instruction): List<Int> = when (instruction) {
    is FiveRegisterInstruction -> listOf(
        instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG,
    ).take(instruction.registerCount)
    is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
    else -> emptyList()
}

private fun fieldOf(instruction: Instruction, opcode: Opcode, owner: String, type: String? = null): FieldReference? {
    if (instruction.opcode != opcode) return null
    val field = (instruction as ReferenceInstruction).reference as? FieldReference ?: return null
    return if (field.definingClass == owner && (type == null || field.type == type)) field else null
}

private fun readReelMessage(method: Method, item: String, info: String, init: String, senderType: String): ReelMessage? {
    val code = method.implementation?.instructions?.toList() ?: return null
    val calls = code.indices.filter { at ->
        (code[at].opcode == Opcode.INVOKE_DIRECT || code[at].opcode == Opcode.INVOKE_DIRECT_RANGE) &&
            "${(code[at] as ReferenceInstruction).reference}" == init
    }
    val call = calls.singleOrNull() ?: return null
    val handed = callRegisters(code[call])
    if (handed.size != 5) return null
    val (senderRegister, messageRegister) = handed[1] to handed[2]
    val window = (call - BUILD_WINDOW).coerceAtLeast(0) until call
    val messages = window.mapNotNull { at ->
        val read = fieldOf(code[at], Opcode.IGET_OBJECT, item, STRING) ?: return@mapNotNull null
        if ((code[at] as TwoRegisterInstruction).registerA == messageRegister) read else null
    }.distinctBy { "$it" }
    val message = messages.singleOrNull() ?: return null
    val made = window.lastOrNull { at ->
        code[at].opcode == Opcode.NEW_INSTANCE && (code[at] as OneRegisterInstruction).registerA == senderRegister &&
            "${(code[at] as ReferenceInstruction).reference}" == senderType
    } ?: return null
    val construct = code.getOrNull(made + 1)?.takeIf { it.opcode == Opcode.INVOKE_DIRECT } ?: return null
    val senderInit = (construct as ReferenceInstruction).reference as? MethodReference ?: return null
    val constructed = callRegisters(construct)
    if (senderInit.name != "<init>" || constructed.firstOrNull() != senderRegister) return null
    val takes = senderInit.parameterTypes.map { it.toString() }
    var user: FieldReference? = null
    var time: FieldReference? = null
    val userType: String
    if (takes.isEmpty()) {
        if (constructed.size != 1) return null
        val users = (made + 2 until call).mapNotNull { at ->
            fieldOf(code[at], Opcode.IPUT_OBJECT, senderType)?.takeIf { (code[at] as TwoRegisterInstruction).registerB == senderRegister }
        }.distinctBy { "$it" }
        val times = (made + 2 until call).mapNotNull { at ->
            fieldOf(code[at], Opcode.IPUT_WIDE, senderType, "J")?.takeIf { (code[at] as TwoRegisterInstruction).registerB == senderRegister }
        }.distinctBy { "$it" }
        user = users.singleOrNull() ?: return null
        time = times.singleOrNull() ?: return null
        userType = user.type
    } else {
        if (senderInit.definingClass != senderType || takes.size != 2 || !takes[0].startsWith("L") || takes[1] != "J") return null
        if (constructed.size != 4) return null
        val userRegister = constructed[1]
        val cast = (made downTo 0).firstOrNull { at ->
            code[at].opcode == Opcode.CHECK_CAST && (code[at] as OneRegisterInstruction).registerA == userRegister || code[at].writes(userRegister)
        } ?: return null
        if (code[cast].opcode != Opcode.CHECK_CAST || "${(code[cast] as ReferenceInstruction).reference}" != takes[0]) return null
        userType = takes[0]
    }
    val before = (made - BUILD_WINDOW).coerceAtLeast(0) until call
    val senders = before.mapNotNull { fieldOf(code[it], Opcode.IGET_OBJECT, item, LIST) }.distinctBy { "$it" }
    val sent = before.mapNotNull { fieldOf(code[it], Opcode.IGET_OBJECT, item, "Ljava/lang/Long;") }.distinctBy { "$it" }
    if (senders.size != 1 || sent.size != 1) return null
    return ReelMessage(
        "${method.definingClass}->${method.name}", item, message, senders.single(), sent.single(),
        senderType, senderInit, userType, user, time, info, init,
    )
}

internal fun BytecodePatchContext.findReelMessage(collector: ReelCollector, replies: ReplyBar): ReelMessage {
    val item = collector.media.definingClass
    val types = classDefBy(replies.info).methods.single { it.name == "<init>" }.parameterTypes.map { it.toString() }
    if (types.size != 4 || types[1] != STRING || types[2] != STRING || types[3] != LIST) {
        refuse("${replies.info}'s constructor takes (${types.joinToString("")}), not a sender, two Strings and a list")
    }
    val senderType = types[0]
    val builders = classesCalling(replies.info, "<init>").flatMap { it.methods }
        .mapNotNull { readReelMessage(it, item, replies.info, replies.init, senderType) }
    val ways = builders.distinctBy { listOf(it.message, it.senders, it.sent, it.user, it.time, it.senderInit, it.userType).joinToString(" ") }
    val found = ways.singleOrNull()
        ?: refuse("expected one way to build a ${replies.info} from a $item's own message, found ${ways.size}")
    fun declared(field: FieldReference) = classDefByOrNull(field.definingClass)?.fields
        ?.singleOrNull { it.name == field.name && it.type == field.type }
    for (field in listOf(found.message, found.senders, found.sent)) {
        val flags = declared(field)?.accessFlags
        if (flags == null || !AccessFlags.PUBLIC.isSet(flags) || AccessFlags.STATIC.isSet(flags)) {
            refuse("$field, a reel's own message, isn't a public instance field the extension can read")
        }
    }
    for (field in listOfNotNull(found.user, found.time)) {
        val flags = declared(field)?.accessFlags
        if (flags == null || !AccessFlags.PUBLIC.isSet(flags) || AccessFlags.STATIC.isSet(flags) || AccessFlags.FINAL.isSet(flags)) {
            refuse("$field, the sender of a reel's message, isn't a public field the extension can set")
        }
    }
    if (found.user == null) {
        val takes = found.senderInit.parameterTypes.map { it.toString() }
        val made = classDefByOrNull(found.sender)?.methods?.singleOrNull { it.name == "<init>" && it.parameterTypes.map(Any::toString) == takes }
        if (made == null || !AccessFlags.PUBLIC.isSet(made.accessFlags)) {
            refuse("${found.senderInit}, the sender of a reel's message, isn't a public constructor the extension can call")
        }
    }
    return found
}

internal fun BytecodePatchContext.findReelMessageOrWarn(collector: ReelCollector, replies: ReplyBar): ReelMessage? = try {
    findReelMessage(collector, replies)
} catch (refusal: PatchException) {
    chatSwipeLog.warning("${refusal.message}. $PATCH goes in without carried reel reply building.")
    null
}

internal fun BytecodePatchContext.buildRepliesFromReels(found: ReelMessage) {
    val sender = if (found.user != null && found.time != null) {
        """
            invoke-direct { v4 }, ${found.senderInit}
            iput-object v1, v4, ${found.user}
            iput-wide v2, v4, ${found.time}
        """
    } else {
        "invoke-direct { v4, v1, v2, v3 }, ${found.senderInit}"
    }
    fillStub(
        CHAT_REELS, "ownMessage", "Ljava/lang/Object;", 9,
        """
            check-cast p0, ${found.item}
            iget-object v0, p0, ${found.message}
            if-eqz v0, :none
            invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :none
            iget-object v1, p0, ${found.senders}
            if-eqz v1, :none
            invoke-interface { v1 }, Ljava/util/List;->isEmpty()Z
            move-result v2
            if-nez v2, :none
            const/4 v2, 0x0
            invoke-interface { v1, v2 }, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v1
            instance-of v2, v1, ${found.userType}
            if-eqz v2, :none
            check-cast v1, ${found.userType}
            iget-object v2, p0, ${found.sent}
            if-eqz v2, :none
            invoke-virtual { v2 }, Ljava/lang/Long;->longValue()J
            move-result-wide v2
            new-instance v4, ${found.sender}
            $sender
            new-instance v5, ${found.info}
            const-string v6, ""
            invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v7
            invoke-direct { v5, v4, v0, v6, v7 }, ${found.init}
            return-object v5
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
    fillStub(
        CHAT_REELS, "carriesMessage", "I", 2,
        """
            instance-of v0, p0, ${found.item}
            if-eqz v0, :none
            check-cast p0, ${found.item}
            iget-object v0, p0, ${found.message}
            if-eqz v0, :none
            invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z
            move-result v0
            if-nez v0, :none
            const/4 v0, 0x1
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """,
    )
}

internal class ReplyPage(val select: MutableMethod, val at: Int, val controller: Int, val page: Int, val range: Boolean)

internal fun BytecodePatchContext.findReplyPage(collector: ReelCollector, replies: ReplyBar): ReplyPage {
    val controller = replies.hint.definingClass
    val hint = replyCall(replies.hint)
    fun callsHint(method: Method) = method.implementation?.instructions?.any { "${(it as? ReferenceInstruction)?.reference}" == hint } == true
    val chain = generateSequence(classDefByOrNull(controller)) { type -> type.superclass?.let { classDefByOrNull(it) } }.toList()
    val selects = chain.flatMap { it.methods }.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.firstOrNull()?.toString() == "I" &&
            method.returnType == "V" && callsHint(method)
    }
    val select = selects.singleOrNull()
        ?: refuse("expected one instance method of $controller or a class it extends taking a page first and returning nothing to call $hint, its page select, found ${selects.size}")
    val where = "${select.definingClass}->${select.name}"
    val takes = select.parameterTypes.map(CharSequence::toString)
    val code = select.implementation?.instructions?.toList() ?: refuse("$where has no code")
    val calls = code.indices.filter { "${(code[it] as? ReferenceInstruction)?.reference}" == hint }
    val call = calls.singleOrNull() ?: refuse("expected $where to call $hint once, found ${calls.size}")
    val page = select.parameterRegisterNumber(0)
    val (held, handed, range) = when (val instruction = code[call]) {
        is FiveRegisterInstruction -> Triple(instruction.registerC, instruction.registerD, false)
        is RegisterRangeInstruction -> Triple(instruction.startRegister, instruction.startRegister + 1, true)
        else -> refuse("$where calls $hint in a form it can't read")
    }
    if (handed != page) refuse("$where doesn't hand its page to $hint")
    select.requireParameterIntact("$where hands $hint its page", 0, listOf(call))
    val at = call + 1
    if (at >= code.size || at in select.jumpTargets()) refuse("a jump or exception handler enters $where right after it calls $hint")
    val time = collector.fields.time
    if (time.type != STRING) refuse("the message keeps its time as ${time.type}, not as text")
    val mutable = mutableClassDefBy(select.definingClass).methods.single { it.name == select.name && it.parameterTypes.map(CharSequence::toString) == takes }
    return ReplyPage(mutable, at, held, page, range)
}

internal fun BytecodePatchContext.pointOutMessagesAfterReels(collector: ReelCollector, replies: ReplyBar, found: ReplyPage) {
    val hook = if (found.range) "invoke-static/range { v${found.controller} .. v${found.page} }" else "invoke-static { v${found.controller}, v${found.page} }"
    found.select.addInstructions(found.at, "$hook, $NOTICE_PAGE")

    val stubs = mutableClassDefBy(CHAT_REELS_NOTICE).methods
    fun bridge(name: String, returns: String) = stubs.singleOrNull {
        it.name == name && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") && it.returnType == returns &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuse("the extension has no public static $name bridge for messages after a reel")
    val fields = collector.fields
    val controller = replies.hint.definingClass
    bridge("timeOf", STRING).addInstructions(
        0,
        """
            check-cast p0, ${fields.owner}
            iget-object p0, p0, ${fields.time.definingClass}->${fields.time.name}:${fields.time.type}
            return-object p0
        """,
    )
    bridge("isMessage", "Z").addInstructions(
        0,
        """
            instance-of p0, p0, ${fields.owner}
            return p0
        """,
    )
    bridge("configOf", "Ljava/lang/Object;").addInstructions(
        0,
        """
            check-cast p0, $controller
            ${configWalk("p0", replies.config)}
            return-object p0
        """,
    )
    bridge("adapterOf", "Ljava/lang/Object;").addInstructions(
        0,
        """
            check-cast p0, $controller
            ${replies.adapter.joinToString("\n") { "iget-object p0, p0, $it" }}
            return-object p0
        """,
    )
}

/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.downloadspeed

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.localcontrols.CONFIG_BOOLEAN_VALUE
import app.morphe.patches.telegram.misc.localcontrols.configBoolean
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.definitionReaches
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origName
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefByOrNull

internal const val DOWNLOAD_SPEED = "$EXTENSION_PACKAGE/misc/DownloadSpeed;"
internal const val LOAD_OPERATION = "Lorg/telegram/messenger/FileLoadOperation;"
/** The server's big-piece flag, which 13.4 keeps in AppGlobalConfig. */
internal val EXPERIMENTAL_PARAMS = configBoolean("getfileExperimentalParams")
internal const val FORCE_SMALL_CHUNK = "$LOAD_OPERATION->forceSmallChunk:Z"
internal const val CHUNK_SIZE = "$LOAD_OPERATION->downloadChunkSizeBig:I"
internal const val MAX_REQUESTS = "$LOAD_OPERATION->maxDownloadRequests:I"
internal const val MAX_REQUESTS_BIG = "$LOAD_OPERATION->maxDownloadRequestsBig:I"
internal const val BIG_PIECE = 0x80000L
internal const val SMALL_PIECE = 0x20000L

@Suppress("unused")
val fasterDownloadsPatch = bytecodePatch(
    name = "Faster downloads",
    description = "Downloads files in 512 KB pieces, 8 at a time, the way Telegram already does for accounts its servers " +
        "pick, instead of 128 KB pieces 4 at a time. If a big piece fails, Telegram still drops back to small ones. " +
        "A second switch, Hold automatic downloads on Data Saver, keeps Telegram from downloading media on its own " +
        "while Android's Data Saver is on and the network is metered. A third, Faster uploads, keeps four times as many " +
        "upload pieces in flight. A fourth, Download manager, runs downloads one at a time in the order you asked and " +
        "adds a Downloads row to the side menu. A fifth, Send photos and videos in the best quality, sends photos in HD " +
        "and videos at their own size unless you lower one first. A sixth, Watch stories in the best quality, keeps " +
        "Telegram from dropping to a smaller copy of a story on a slow or roaming connection. A seventh, Post stories in " +
        "the best quality, sends your stories at the highest settings Telegram already uses. An eighth, Ultra lite mode, " +
        "keeps pictures and automatic downloads waiting for a tap, with channel updates and notifications only from the " +
        "chats you pick as essential. There's also a download speed limit, one for Wi-Fi and one for mobile data. All of " +
        "it starts off. Turn it on in HushTelegram settings > Playback.",
    default = true,
) {
    category("Playback")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        val plan = resolveFasterDownloads()
        requireDataSaverRuntime()
        val saver = resolveDataSaverDownloads()
        requireStatusMethod("ultraLite")
        // The mode holds automatic downloads where the Data Saver hold does, so it needs those places too.
        val lite = if (saver.missing == null) resolveUltraLite() else UltraLitePlan.missing(saver.missing)
        // Uploads come second: a build without them keeps faster downloads.
        requireStatusMethod("fasterUploads")
        val uploads = try {
            resolveFasterUploads().also { it.rehearse() }
        } catch (unfit: PatchException) {
            patchLog.warning("Faster downloads: ${unfit.message}. Uploads are left as they are.")
            null
        }
        requireStatusMethod("bestQualityMedia")
        val quality = try {
            resolveBestQuality().also { it.rehearse() }
        } catch (unfit: PatchException) {
            patchLog.warning("Faster downloads: ${unfit.message}. Photos and videos keep Telegram's quality.")
            null
        }
        requireStatusMethod("bestQualityStories")
        val stories = try {
            resolveStoryCopies().also { it.rehearse() }
        } catch (unfit: PatchException) {
            patchLog.warning("Faster downloads: ${unfit.message}. Stories keep the copy Telegram picks.")
            null
        }
        requireStatusMethod("bestQualityStoryPosts")
        val storyPosts = try {
            resolveStoryPosts().also { it.rehearse() }
        } catch (unfit: PatchException) {
            patchLog.warning("Faster downloads: ${unfit.message}. Stories you post keep Telegram's quality.")
            null
        }
        requireStatusMethod("speedLimit")
        val limit = try {
            resolveSpeedLimit().also { it.rehearse(this) }
        } catch (unfit: PatchException) {
            patchLog.warning("Faster downloads: ${unfit.message}. Downloads get no speed limit.")
            null
        }
        requireDownloadManagerRuntime()
        val manager = resolveDownloadManager()
        // Assembled on copies first, so a refusal leaves the app untouched.
        insertDownloadSpeedGate(MutableMethod(ImmutableMethod.of(plan.method)), plan)
        if (saver.missing == null) saver.rehearse()
        if (manager.missing == null) manager.rehearse()
        insertDownloadSpeedGate(plan.method, plan)
        if (saver.missing == null) {
            saver.apply()
            writeCheckAgain()
            enableCapability("dataSaverDownloads")
        } else {
            patchLog.warning("Faster downloads: ${saver.missing}. The patch goes on without holding automatic downloads on Data Saver.")
        }
        if (lite.missing == null) {
            lite.apply()
            enableCapability("ultraLite")
        } else {
            patchLog.warning("Faster downloads: ${lite.missing}. The patch goes on without Ultra lite mode.")
        }
        uploads?.let {
            it.insert()
            enableCapability("fasterUploads")
        }
        quality?.let {
            it.insert()
            enableCapability("bestQualityMedia")
        }
        stories?.let {
            it.insert()
            enableCapability("bestQualityStories")
        }
        storyPosts?.let {
            it.insert()
            enableCapability("bestQualityStoryPosts")
        }
        limit?.let {
            it.apply(this)
            enableCapability("speedLimit")
        }
        if (manager.missing == null) {
            manager.apply()
            enableCapability("downloadManager")
        } else {
            patchLog.warning("Faster downloads: ${manager.missing}. The patch goes on without the download manager.")
        }
        enableStatus("fasterDownloads")
    }
}

/** Where updateParams reads the server's big-piece flag, and the register it reads into. */
internal class FasterDownloadsPlan(val method: MutableMethod, val read: Int, val register: Int)

/** The flag goes through the extension, and its answer is what Telegram picks the piece size with. */
internal fun insertDownloadSpeedGate(target: MutableMethod, plan: FasterDownloadsPlan) {
    target.addInstructionsAtControlFlowLabel(plan.read + 1, """
        invoke-static/range {v${plan.register} .. v${plan.register}}, $DOWNLOAD_SPEED->fast(Z)Z
        move-result v${plan.register}
    """)
}

/**
 * FileLoadOperation.updateParams reads getfileExperimentalParams, which 13.4 keeps in an
 * AppGlobalConfig holder whose value R8 reads in place of get(), and an if-eqz on it jumps to the
 * 128 KB, 4-request tier. Otherwise it reads forceSmallChunk, whose if-nez jumps to the same tier,
 * and falls through to the 512 KB, 8-request one. The one read of the flag is the only thing that
 * changes, so forceSmallChunk keeps the last word. Plus Messenger asks its own speed setting first
 * and where a no lands, and 13.4 Plus turns forceSmallChunk's test around: an if-eqz jumps to the
 * 512 KB tier its setting shares, and a forced small piece falls into the no.
 */
internal fun BytecodePatchContext.resolveFasterDownloads(): FasterDownloadsPlan {
    requireStatusMethod("fasterDownloads")
    controlHook(DOWNLOAD_SPEED, "fast", listOf("Z"), "Z")
    val owner = tgMutableClassDefByOrNull(LOAD_OPERATION)
    controlShape(owner != null, "Telegram's file downloader is missing")
    val method = owner!!.methods.filter { it.origName == "updateParams" && it.parameterTypes.isEmpty() && it.origReturnType == "V" && it.implementation != null }
        .controlSingle("the download piece size choice")
    val body = method.controlBody()
    val holder = body.indices.filter { body[it].opcode == Opcode.IGET_OBJECT && body[it].controlRef() == EXPERIMENTAL_PARAMS }
        .controlSingle("the server's big-piece flag")
    val read = holder + 1
    controlShape(body.getOrNull(read)?.let { it.opcode == Opcode.IGET_BOOLEAN && it.controlRef() == CONFIG_BOOLEAN_VALUE &&
        (it as TwoRegisterInstruction).registerB == (body[holder] as TwoRegisterInstruction).registerA } == true,
        "the server's flag is no longer read from its holder")
    val register = (body[read] as TwoRegisterInstruction).registerA
    val flow = ControlFlow.of(method)
    val branch = body.getOrNull(read + 1)
    val no = flow.normal.getOrNull(read + 1).orEmpty().filter { it != read + 2 }.singleOrNull()
    controlShape(branch?.opcode == Opcode.IF_EQZ && branch.namedRegisters() == listOf(register) && no != null &&
        flow.normal[read + 1].toSet() == setOf(read + 2, no), "the server's flag no longer picks the piece size")
    controlShape(smallTierFrom(body, flow, no!!) != null, "the small-piece tier is missing or ambiguous")
    controlShape(flow.normal.indices.none { it != read && (read + 1) in flow.normal[it] },
        "something else jumps to the server's flag check")
    val big = bigFrom(body, flow, read + 3, no)
    controlShape(body.getOrNull(read + 2)?.let { it.opcode == Opcode.IGET_BOOLEAN && it.controlRef() == FORCE_SMALL_CHUNK } == true &&
        big != null, "Telegram's small-piece fallback no longer follows the server's flag")
    controlShape(bigTier(body, flow, big!!) != null, "the big-piece tier no longer sets 512 KB pieces and its request counts")
    return FasterDownloadsPlan(method, read, register)
}

/**
 * Where forceSmallChunk's test at [at] sends an unforced piece, when a forced one goes to the flag's
 * [no]: Telegram's if-nez jumps to the no and falls into the big tier, 13.4 Plus's if-eqz jumps to
 * the big tier and falls into the no.
 */
internal fun bigFrom(body: List<Instruction>, flow: ControlFlow, at: Int, no: Int): Int? {
    val ways = flow.normal.getOrNull(at)?.toSet() ?: return null
    return when (body.getOrNull(at)?.opcode) {
        Opcode.IF_NEZ -> (at + 1).takeIf { ways == setOf(at + 1, no) }
        Opcode.IF_EQZ -> if (no == at + 1 && ways.size == 2 && no in ways) ways.single { it != no } else null
        else -> null
    }
}

private fun Instruction.piece(size: Long) = (this as? WideLiteralInstruction)?.wideLiteral == size

/** Whether [at] stores [size] as the piece size, from a register that holds it on every path into the store. */
private fun storesPiece(body: List<Instruction>, flow: ControlFlow, at: Int, size: Long): Boolean {
    val store = body[at] as? TwoRegisterInstruction ?: return false
    if (store.opcode != Opcode.IPUT || store.controlRef() != CHUNK_SIZE) return false
    return body.indices.any { load ->
        body[load].piece(size) && !body[load].opcode.setsWideRegister() &&
            body[load].namedRegisters().firstOrNull() == store.registerA && flow.definitionReaches(load, at, store.registerA)
    }
}

/**
 * The tier the flag's no goes to starts by storing 128 KB as the piece size: loaded right there, or
 * (13.2's R8 hoists it) from a register that holds that size on every path into the store. 13.2
 * writes the register again further on, with a wide conversion of the size, after the store.
 */
internal fun smallTier(body: List<Instruction>, flow: ControlFlow, at: Int): Boolean =
    body[at].piece(SMALL_PIECE) && body.getOrNull(at + 1)?.controlRef() == CHUNK_SIZE || storesPiece(body, flow, at, SMALL_PIECE)

/**
 * The small-piece tier a no reaches first, walking on from [from] and stopping at any other piece
 * size: Telegram's no lands on it, and Plus Messenger's passes its own speed setting on the way.
 */
internal fun smallTierFrom(body: List<Instruction>, flow: ControlFlow, from: Int): Int? {
    val seen = mutableSetOf(from)
    val queue = ArrayDeque(listOf(from))
    while (queue.isNotEmpty()) {
        val at = queue.removeFirst()
        if (smallTier(body, flow, at)) return at
        if (body[at].controlRef() == CHUNK_SIZE) continue
        for (next in flow.normal[at]) if (seen.add(next)) queue.addLast(next)
    }
    return null
}

/**
 * The 512 KB tier at [from], or where a goto there lands (Plus Messenger's, which its speed setting
 * shares): the piece size stored first, then both request counts before the tier ends.
 */
internal fun bigTier(body: List<Instruction>, flow: ControlFlow, from: Int): Int? {
    val at = if (body.getOrNull(from)?.opcode in GOTOS) flow.normal[from].singleOrNull() ?: return null else from
    val store = when {
        body[at].piece(BIG_PIECE) && body.getOrNull(at + 1)?.controlRef() == CHUNK_SIZE -> at + 1
        storesPiece(body, flow, at, BIG_PIECE) -> at
        else -> return null
    }
    val tier = generateSequence(store) { i -> (i + 1).takeIf { flow.normal[i] == listOf(i + 1) } }.toList()
    return at.takeIf { tier.any { body[it].setsCount(MAX_REQUESTS) } && tier.any { body[it].setsCount(MAX_REQUESTS_BIG) } }
}

/** Whether this stores the request [count]: 13.4's R8 narrows both counts to bytes, since every value fits one. */
internal fun Instruction.setsCount(count: String) = controlRef().let { it == count || it == count.removeSuffix(":I") + ":B" }

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

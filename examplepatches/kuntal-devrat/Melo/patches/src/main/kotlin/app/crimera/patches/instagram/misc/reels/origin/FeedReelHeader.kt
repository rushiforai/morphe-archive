/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported via crimera/piko#2476 (PrathxmOp) and adapted for Melo.
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.reels.origin

import app.crimera.patches.instagram.entity.decoder.MEDIA_CLASS_NAME
import app.crimera.patches.instagram.entity.decoder.USER_MODEL_CLASS_NAME
import app.crimera.patches.instagram.utils.bytecode.classesCalling
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.parameterRegisterNumber
import app.crimera.patches.instagram.utils.bytecode.reachingWrites
import app.crimera.patches.instagram.utils.bytecode.requireParameterIntact
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val FEED_OPENING = "$REEL_ORIGIN->openingFromFeed(Ljava/lang/Object;)V"

internal const val FEED_HEADER = "media_username"
internal const val AUTHOR_LOOKUPS = "Lcom/instagram/feed/media/MediaExtKt;"
internal const val FEED_PROFILE_OPEN = "DefaultMediaHeaderViewBinderDelegateImpl.gotoUserProfile"

internal class FeedHeaderTap(val type: String, val name: String, val parameters: List<String>, val read: Int, val register: Int)
internal class FeedProfileOpen(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val media: Int,
    val before: String? = null,
    val nth: Int = 0,
)

private fun refuseTap(why: String): Nothing = throw PatchException("$REEL_ORIGIN_PATCH: $why")

internal fun BytecodePatchContext.findFeedHeaderTaps(): List<FeedHeaderTap> {
    val mediaType = MEDIA_CLASS_NAME
    val authorType = USER_MODEL_CLASS_NAME
    val methods = classesLoadingString(FEED_HEADER).flatMap { it.methods }.filter { loadsString(it, FEED_HEADER) }
    val taps = methods.mapNotNull { method ->
        val code = method.implementation?.instructions?.toList() ?: return@mapNotNull null
        val reads = headerReads(code, mediaType, authorType)
        if (reads.isEmpty()) return@mapNotNull null
        val where = "${method.definingClass}->${method.name}"
        val (read, register) = reads.singleOrNull() ?: refuseTap("$where reads a post's media for its header ${reads.size} times, not once")
        if (read + 1 !in code.indices) refuseTap("$where ends on its read of the post's media")
        if (read + 1 in method.jumpTargets()) refuseTap("something in $where jumps to just past its read of the post's media")
        FeedHeaderTap(method.definingClass, method.name, method.parameterTypes.map(Any::toString), read, register)
    }
    if (taps.isEmpty()) refuseTap("no method loading $FEED_HEADER reads a post's $mediaType it looks its $authorType up by")
    requireFeedOpening()
    return taps
}

private fun BytecodePatchContext.requireFeedOpening() {
    classDefByOrNull(REEL_ORIGIN)?.methods?.singleOrNull {
        it.name == "openingFromFeed" && it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuseTap("extension has no public static openingFromFeed(Ljava/lang/Object;)V")
}

internal fun BytecodePatchContext.findFeedHeaderTapsOrWarn(): List<FeedHeaderTap> = try {
    findFeedHeaderTaps()
} catch (unknown: PatchException) {
    patchLog.warning("${unknown.message}. $REEL_ORIGIN_PATCH goes in for reels opened from Reels alone.")
    emptyList()
}

internal fun BytecodePatchContext.hookFeedHeaderTap(tap: FeedHeaderTap) {
    val mediaType = MEDIA_CLASS_NAME
    val authorType = USER_MODEL_CLASS_NAME
    val method = mutableClassDefBy(tap.type).methods.single {
        it.name == tap.name && it.parameterTypes.map(Any::toString) == tap.parameters
    }
    val code = method.implementation?.instructions?.toList() ?: refuseTap("${tap.type}->${tap.name} has no body")
    val (read, register) = headerReads(code, mediaType, authorType).singleOrNull()
        ?: refuseTap("${tap.type}->${tap.name} no longer reads the post's media once")
    if (read + 1 in method.jumpTargets()) refuseTap("something in ${tap.type}->${tap.name} jumps to just past its read of the post's media")
    method.addInstructions(read + 1, "invoke-static/range { v$register .. v$register }, $FEED_OPENING")
}

internal fun BytecodePatchContext.findFeedProfileOpens(): List<FeedProfileOpen> {
    val mediaType = MEDIA_CLASS_NAME
    val methods = classesLoadingString(FEED_PROFILE_OPEN).flatMap { it.methods }.filter { loadsString(it, FEED_PROFILE_OPEN) }
    if (methods.isEmpty()) refuseTap("no method loads $FEED_PROFILE_OPEN")
    val opens = methods.flatMap { method ->
        val where = "${method.definingClass}->${method.name}"
        val types = method.parameterTypes.map(Any::toString)
        val media = types.withIndex().filter { it.value == mediaType }
        if (media.isEmpty()) return@flatMap mediaHandedTo(method, mediaType)
        val at = media.singleOrNull()?.index ?: refuseTap("$where takes ${media.size} of $mediaType, not one")
        val first = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
        val register = first + types.take(at).sumOf { if (it == "J" || it == "D") 2 else 1 }
        listOf(FeedProfileOpen(method.definingClass, method.name, types, register))
    }
    requireFeedOpening()
    return opens
}

private fun BytecodePatchContext.mediaHandedTo(open: Method, mediaType: String): List<FeedProfileOpen> {
    val where = "${open.definingClass}->${open.name}"
    val target = open.methodDescriptor()
    val callers = classesCalling(open.definingClass, open.name, open.parameterTypes.map(Any::toString), open.returnType)
        .flatMap { it.methods }.filter { method -> method.originCode().any { it.calledDescriptor() == target } }
    if (callers.isEmpty()) refuseTap("$where takes no $mediaType, and nothing calls it")
    return callers.flatMap { caller ->
        val code = caller.originCode()
        code.indices.filter { code[it].calledDescriptor() == target }.mapIndexed { nth, at ->
            val register = heldMedia(caller, code, at, mediaType)
                ?: refuseTap("${caller.definingClass}->${caller.name} calls $where holding no one $mediaType")
            FeedProfileOpen(caller.definingClass, caller.name, caller.parameterTypes.map(Any::toString), register, target, nth)
        }
    }
}

private fun BytecodePatchContext.heldMedia(caller: Method, code: List<Instruction>, at: Int, mediaType: String): Int? {
    val parameters = caller.parameterTypes.map(Any::toString).withIndex().filter { it.value == mediaType }.map { it.index }
    if (parameters.size == 1) {
        val intact = try {
            caller.requireParameterIntact(REEL_ORIGIN_PATCH, parameters.single(), listOf(at))
            true
        } catch (_: PatchException) {
            false
        }
        if (intact) return caller.parameterRegisterNumber(parameters.single())
    }
    fun readsMedia(index: Int) = code[index].opcode == Opcode.IGET_OBJECT &&
        ((code[index] as ReferenceInstruction).reference as FieldReference).type == mediaType
    val read = code.indices.filter(::readsMedia).map { (code[it] as TwoRegisterInstruction).registerA }.distinct()
    return read.filter { register -> reachingWrites(caller, code, register, at).let { it.isNotEmpty() && it.all(::readsMedia) } }.singleOrNull()
}

internal fun BytecodePatchContext.findFeedProfileOpensOrWarn(): List<FeedProfileOpen> = try {
    findFeedProfileOpens()
} catch (unknown: PatchException) {
    patchLog.warning("${unknown.message}. $REEL_ORIGIN_PATCH goes in without the feed's name taps.")
    emptyList()
}

internal fun BytecodePatchContext.hookFeedProfileOpen(open: FeedProfileOpen) {
    val method = mutableClassDefBy(open.type).methods.single {
        it.name == open.name && it.parameterTypes.map(Any::toString) == open.parameters
    }
    val before = open.before
    if (before == null) {
        method.addInstructions(0, "invoke-static/range { p${open.media} .. p${open.media} }, $FEED_OPENING")
        return
    }
    val code = method.originCode()
    val at = code.indices.filter { code[it].calledDescriptor() == before }.getOrNull(open.nth)
        ?: refuseTap("${open.type}->${open.name} no longer calls $before ${open.nth + 1} time(s)")
    method.addInstructionsAtControlFlowLabel(at, "invoke-static/range { v${open.media} .. v${open.media} }, $FEED_OPENING")
}

private fun Method.originCode(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

private fun Method.methodDescriptor(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun MethodReference.methodDescriptor(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Instruction.calledDescriptor(): String? = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.methodDescriptor()

private fun headerReads(code: List<Instruction>, mediaType: String, authorType: String): List<Pair<Int, Int>> {
    val fromKnownLookups = code.indices.mapNotNull { at ->
        val call = code[at].staticLookup(authorType, AUTHOR_LOOKUPS) ?: return@mapNotNull null
        mediaArgument(code[at], call, mediaType)?.let { mediaSource(code, at, it, mediaType, AUTHOR_LOOKUPS) }
    }.distinct()
    if (fromKnownLookups.isNotEmpty()) return fromKnownLookups
    // IG 458+ Redex-renames MediaExtKt while keeping static (..., Media) -> User lookups.
    return code.indices.mapNotNull { at ->
        val call = code[at].staticAuthorLookup(authorType) ?: return@mapNotNull null
        mediaArgument(code[at], call, mediaType)?.let { mediaSource(code, at, it, mediaType, call.definingClass) }
    }.distinct()
}

private tailrec fun mediaSource(
    code: List<Instruction>,
    at: Int,
    register: Int,
    mediaType: String,
    lookupClass: String,
): Pair<Int, Int>? {
    val writer = (at - 1 downTo 0).firstOrNull { code[it].opcode.setsRegister() && code[it].namedRegisters().firstOrNull() == register }
        ?: return null
    val written = code[writer]
    if (written.opcode == Opcode.IGET_OBJECT) {
        return if (((written as ReferenceInstruction).reference as FieldReference).type == mediaType) writer to register else null
    }
    if (written.opcode != Opcode.MOVE_RESULT_OBJECT || writer == 0) return null
    val step = code[writer - 1].staticLookup(mediaType, lookupClass) ?: return null
    val handed = mediaArgument(code[writer - 1], step, mediaType) ?: return null
    return mediaSource(code, writer - 1, handed, mediaType, lookupClass)
}

private fun Instruction.staticLookup(returnType: String, definingClass: String): MethodReference? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    return ((this as ReferenceInstruction).reference as? MethodReference)?.takeIf {
        it.definingClass == definingClass && it.returnType == returnType
    }
}

private fun Instruction.staticAuthorLookup(authorType: String): MethodReference? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    return ((this as ReferenceInstruction).reference as? MethodReference)?.takeIf { it.returnType == authorType }
}

private fun mediaArgument(instruction: Instruction, call: MethodReference, mediaType: String): Int? {
    val types = call.parameterTypes.map(Any::toString)
    val at = types.indexOf(mediaType).takeIf { it >= 0 && types.lastIndexOf(mediaType) == it } ?: return null
    return instruction.namedRegisters().getOrNull(types.take(at).sumOf { if (it == "J" || it == "D") 2 else 1 })
}

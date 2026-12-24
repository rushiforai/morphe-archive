/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported, fixed for IG 458+ dynamic MobileConfig resolution & adapted for Melo.
 * See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.reels.seekbar

import app.crimera.patches.instagram.entity.decoder.MEDIA_CLASS_NAME
import app.crimera.patches.instagram.entity.decoder.decoderEntity
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.Constants.USER_SESSION_CLASS
import app.crimera.patches.instagram.utils.bytecode.ControlFlow
import app.crimera.patches.instagram.utils.bytecode.FlagLoad
import app.crimera.patches.instagram.utils.bytecode.answerFlagLoads
import app.crimera.patches.instagram.utils.bytecode.classesCalling
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.findFlagLoads
import app.crimera.patches.instagram.utils.bytecode.freeLocalsAt
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.localRegisterCount
import app.crimera.patches.instagram.utils.bytecode.parameterRegisterNumber
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.bytecode.requireParameterIntact
import app.crimera.patches.instagram.utils.bytecode.stringLoadedAt
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_ROOT = "Lapp/morphe/extension/"
private const val PATCH = "Keep a seek bar on Reels"
private const val REEL_SEEK_BAR = "$PATCHES_DESCRIPTOR/reels/ReelSeekBar;"
private const val MIN_SECONDS = "$REEL_SEEK_BAR->minSeconds(J)J"
private const val LAZY = "$REEL_SEEK_BAR->lazy(I)Z"
private const val PROGRESS = "$REEL_SEEK_BAR->progress(Landroid/widget/SeekBar;I)V"
private const val BIND = "$REEL_SEEK_BAR->bind(Ljava/lang/Object;I)V"
private const val BIND_REEL = "$REEL_SEEK_BAR->bindReel(Ljava/lang/Object;Ljava/lang/Object;)V"

private const val REEL_ITEM_READER = "$PATCHES_DESCRIPTOR/reels/ReelItemReader;"
private const val REEL_ITEM_ID = "$REEL_ITEM_READER->id(Ljava/lang/Object;)Ljava/lang/String;"
private const val LISTEN = "$PATCHES_DESCRIPTOR/reels/ReelSeekTouch;->listen(Landroid/view/View;Landroid/view/View\$OnTouchListener;)V"

// MobileConfig parameter indices inside ig_android_iv_video_scrubber (config table index shifts every IG build):
// 82799::41 (long)  = min_organic_scrubber_duration_sec
// 82799::16 (bool)  = enable_organic_lazy_scrubber
private const val PARAM_MIN_ORGANIC_SEC = 41L
private const val PARAM_ORGANIC_LAZY = 16L
private const val TAG_LONG = 0x82L
private const val TAG_BOOL = 0x81L

private val ATTACHED_PARAMETERS = listOf(USER_SESSION_CLASS, "J", "Z", "Z")
private const val VIEWER_CONFIG = "Lcom/instagram/clips/intf/ClipsViewerConfig;"
private const val PROGRESS_CONTROLLER_ERROR = "ClipsScrubberExpandedTouchViewError"
private const val PREVIEW_END = "preview_end"
private const val SET_ON_TOUCH = "Landroid/view/View;->setOnTouchListener(Landroid/view/View\$OnTouchListener;)V"
private const val SEEK_BAR = "Lcom/instagram/ui/mediaactions/VideoScrubberSeekBar;"
private const val PROGRESS_CHANGED = "onProgressChanged"
private const val ANDROID_SEEK_BAR = "Landroid/widget/SeekBar;"
private val PROGRESS_CHANGED_PARAMETERS = listOf(ANDROID_SEEK_BAR, "I", "Z")
private const val SCRUBBER_TAG = "clips_scrubber_"
private const val SET_TAG = "Landroid/view/View;->setTag(Ljava/lang/Object;)V"

private const val PHOTO_BAR_ON = "$REEL_SEEK_BAR->photoBarOn()Z"
private const val PHOTO_REEL = "$REEL_SEEK_BAR->photoReel(ILjava/lang/Object;Ljava/lang/String;)Z"
private const val PHOTO_ROW = "$REEL_SEEK_BAR->photoRow(Ljava/lang/Object;Ljava/lang/String;)V"
private const val PHOTO_PROGRESS = "$REEL_SEEK_BAR->photoProgress(Ljava/lang/String;II)V"
private const val PHOTO_TOUCH_ONLY = "$REEL_SEEK_BAR->photoTouchOnly(ILjava/lang/Object;Ljava/lang/String;)Z"
private const val PHOTO_STRIP = "$REEL_SEEK_BAR->photoStrip(Ljava/lang/Object;Ljava/lang/String;)Z"

private const val KIND_OF_REPORT = "MixedMediaTypeExt.toMixedMediaType unsupported carousel type"
private const val STRING = "Ljava/lang/String;"

@Suppress("unused")
val reelSeekBarPatch = bytecodePatch(
    name = PATCH,
    description = "Keeps a seek bar visible under all Reels (including short reels and photo-with-music reels), adds a time label, and keeps button taps working cleanly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch, decoderEntity)

    execute {
        val sites = findReelSeekBarSites()
        val seekTarget = findSeekTargetSite()
        applyReelSeekBar(sites)
        applySeekTarget(seekTarget)
        enableSettings("reelSeekBar")
    }
}

private fun refuse(detail: String): Nothing = throw PatchException("$PATCH: $detail")

private class ScrubberFlagDiscovery(
    val lengths: List<FlagLoad>,
    val lazy: FlagLoad,
    val attached: Method,
    val row: Method,
)

private class ReelSeekBarSites(
    val lengths: List<FlagLoad>,
    val lazy: FlagLoad,
    val progress: Method,
    val binds: List<BindSite>,
    val touch: TouchSite,
    val photo: PhotoSites,
)

private class PhotoSites(
    val media: String,
    val id: String,
    val kindOf: String,
    val answer: Method,
    val answerAt: Int,
    val answerRegister: Int,
    val item: Int,
    val scratch: Pair<Int, Int>,
    val row: Method,
    val player: Method,
    val touchOnly: TouchOnlySite,
    val strip: StripSite,
)

private class StripSite(
    val method: Method,
    val at: Int,
    val item: Int,
    val scratch: Pair<Int, Int>,
)

private class TouchOnlySite(
    val method: Method,
    val at: Int,
    val answer: Int,
    val current: String,
    val controller: Int,
    val scratch: List<Int>,
)

private class TouchSite(
    val method: Method,
    val at: Int,
    val view: Int,
    val listener: Int,
)

private class BindSite(
    val method: Method,
    val readAt: Int,
    val flag: Int,
    val view: Int,
    val item: Int,
)

private fun paramIdOf(specifier: Long): Long {
    val shifted = specifier ushr 16
    val wide = ((specifier ushr 62) and 1L) == 1L
    return if (wide) shifted and 0xffffL else shifted and 0xfffL
}

private fun configKeyOf(specifier: Long): Long = (specifier ushr 32) and 0xffffL

private fun typeTagOf(specifier: Long): Long = (specifier ushr 48) and 0xffL

/**
 * Resolves `ig_android_iv_video_scrubber` flags dynamically across Instagram versions (450-458+)
 * without pinning per-build packed MobileConfig specifiers.
 */
private fun BytecodePatchContext.discoverScrubberFlags(): ScrubberFlagDiscovery {
    val attachedMatches = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) == ATTACHED_PARAMETERS
            ) {
                attachedMatches += method
            }
        }
    }

    val candidates = attachedMatches.flatMap { attachedMethod ->
        val longFlags = attachedMethod.readOnly().implementation?.instructions
            ?.filter { it.opcode == Opcode.CONST_WIDE }
            ?.map { (it as WideLiteralInstruction).wideLiteral }
            ?.filter { typeTagOf(it) == TAG_LONG && paramIdOf(it) == PARAM_MIN_ORGANIC_SEC }
            ?.distinct()
            .orEmpty()
        longFlags.mapNotNull { minSecFlag ->
            val lengths = findFlagLoads(PATCH, minSecFlag, "J")
            if (lengths.isEmpty()) return@mapNotNull null
            val configKey = configKeyOf(minSecFlag)
            val lengthSignatures = lengths.mapTo(HashSet()) { it.signature() }
            val callerMethods = mutableListOf<Method>()
            classDefForEach { classDef ->
                if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
                classDef.methods.forEach { caller ->
                    if (caller.parameterTypes.firstOrNull()?.toString() == VIEWER_CONFIG &&
                        caller.calledSignatures().any { it in lengthSignatures }
                    ) {
                        callerMethods += caller
                    }
                }
            }
            val lazyFlags = callerMethods.flatMap { caller ->
                caller.readOnly().implementation?.instructions
                    ?.filter { it.opcode == Opcode.CONST_WIDE }
                    ?.map { (it as WideLiteralInstruction).wideLiteral }
                    ?.filter {
                        typeTagOf(it) == TAG_BOOL &&
                            configKeyOf(it) == configKey &&
                            paramIdOf(it) == PARAM_ORGANIC_LAZY
                    }
                    .orEmpty()
            }.distinct()
            if (lazyFlags.size != 1) return@mapNotNull null
            val lazyLoads = findFlagLoads(PATCH, lazyFlags.single(), "Z")
            val lazyLoad = lazyLoads.singleOrNull() ?: return@mapNotNull null
            val rowMethod = methodOf(lazyLoad)
            if (rowMethod.parameterTypes.firstOrNull()?.toString() != VIEWER_CONFIG) return@mapNotNull null
            if (lengths.none { it.signature() in rowMethod.calledSignatures() }) return@mapNotNull null
            ScrubberFlagDiscovery(lengths, lazyLoad, attachedMethod, rowMethod)
        }
    }

    return candidates.singleOrNull() ?: refuse(
        "could not uniquely resolve ig_android_iv_video_scrubber flags dynamically across static (${ATTACHED_PARAMETERS.joinToString("")})Z candidates (${candidates.size} matched)",
    )
}

private fun BytecodePatchContext.findReelSeekBarSites(): ReelSeekBarSites {
    val discovery = discoverScrubberFlags()
    val lengths = discovery.lengths
    val lazy = discovery.lazy
    val attached = discovery.attached
    val row = discovery.row

    val itemType = row.parameterTypes.getOrNull(1)?.toString() ?: refuse("${row.signature()} takes no reel item")
    val calculates = classesCalling(attached.definingClass, attached.name, ATTACHED_PARAMETERS, "Z")
        .flatMap { it.methods }
        .filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString).take(2) == listOf(VIEWER_CONFIG, itemType) &&
                attached.signature() in method.calledSignatures()
        }
    val calculate = calculates.singleOrNull() ?: refuse(
        "expected one static check taking a $VIEWER_CONFIG and a $itemType to ask ${attached.signature()}, found ${calculates.size}",
    )

    val controllers = classesLoadingString(PROGRESS_CONTROLLER_ERROR).filter { classDef ->
        !classDef.type.startsWith(EXTENSION_ROOT) && classDef.methods.any { loadsString(it, PROGRESS_CONTROLLER_ERROR) }
    }
    val controller = controllers.singleOrNull()
        ?: refuse("expected one class reporting \"$PROGRESS_CONTROLLER_ERROR\", found ${controllers.size}")

    fun controllerMethod(what: String, test: (Method) -> Boolean): Method {
        val found = controller.methods.filter(test)
        return found.singleOrNull()
            ?: refuse("expected ${controller.type} to have one $what, found ${found.size}")
    }

    val touchStrip = controllerMethod("method setting a touch listener") { SET_ON_TOUCH in it.calledSignatures() }
    val touchOnly = controllerMethod("static check of itself") { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == "Z" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(controller.type)
    }
    val expanded = controllerMethod("instance check of a $itemType") { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == "Z" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(itemType)
    }
    val players = classesLoadingString(PREVIEW_END)
        .filter { !it.type.startsWith(EXTENSION_ROOT) }
        .flatMap { it.methods }
        .filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map(CharSequence::toString).take(3) == listOf(itemType, "I", "I") &&
                loadsString(method, PREVIEW_END)
        }
    val player = players.singleOrNull()
        ?: refuse("expected one instance method taking ($itemType, I, I) loading \"$PREVIEW_END\", found ${players.size}")

    classDefByOrNull(REEL_ITEM_READER)?.methods
        ?.singleOrNull { it.signature() == REEL_ITEM_ID && AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: refuse("the extension has no static $REEL_ITEM_ID")

    return ReelSeekBarSites(
        lengths,
        lazy,
        findProgressChanged(),
        findBindSites(row, lazy),
        findTouchSite(touchStrip),
        findPhotoSites(calculate, attached, row, player, touchOnly, expanded),
    )
}

private fun BytecodePatchContext.methodOf(load: FlagLoad): Method =
    classDefByOrNull(load.type)?.methods?.singleOrNull { it.signature() == load.signature() }
        ?: refuse("this Instagram build has no ${load.signature()}")

private fun BytecodePatchContext.findPhotoSites(
    calculate: Method,
    attached: Method,
    row: Method,
    player: Method,
    touchOnly: Method,
    strip: Method,
): PhotoSites {
    val itemType = row.parameterTypes.getOrNull(1)?.toString() ?: refuse("${row.signature()} takes no reel item")
    val mediaType = MEDIA_CLASS_NAME
    val itemClass = classDefByOrNull(itemType) ?: refuse("this Instagram build has no $itemType")
    val mediaFields = itemClass.fields.filter { it.type == mediaType }
    val media = mediaFields.singleOrNull() ?: refuse("expected $itemType to hold one $mediaType, found ${mediaFields.size}")
    val getId = itemClass.methods.singleOrNull { it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == STRING }
        ?: refuse("$itemType has no getId")
    if (!AccessFlags.PUBLIC.isSet(itemClass.accessFlags) || !AccessFlags.PUBLIC.isSet(getId.accessFlags)) {
        refuse("$itemType or its getId isn't public")
    }
    val kinds = classesLoadingString(KIND_OF_REPORT).flatMap { it.methods }.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.map(CharSequence::toString) == listOf(mediaType) &&
            method.returnType.startsWith("L") &&
            loadsString(method, KIND_OF_REPORT)
    }
    val kindOf = kinds.singleOrNull() ?: refuse("expected one static ($mediaType) method reporting \"$KIND_OF_REPORT\", found ${kinds.size}")

    val where = calculate.signature()
    if (calculate.parameterTypes.getOrNull(1)?.toString() != itemType) refuse("$where doesn't take $itemType second")
    val code = calculate.implementation?.instructions?.toList() ?: refuse("$where has no body")
    val calls = code.indices.filter { code[it].methodSignature() == attached.signature() }
    val call = calls.singleOrNull() ?: refuse("expected $where to ask ${attached.signature()} once, found ${calls.size}")
    val moved = code.getOrNull(call + 1)
    val returned = code.getOrNull(call + 2)
    if (moved?.opcode != Opcode.MOVE_RESULT ||
        returned?.opcode != Opcode.RETURN ||
        (moved as OneRegisterInstruction).registerA != (returned as OneRegisterInstruction).registerA
    ) {
        refuse("$where doesn't return what ${attached.signature()} answers")
    }
    val answerAt = call + 2
    if (answerAt in calculate.jumpTargets()) refuse("$where jumps to its return of the answer")
    val answer = (returned as OneRegisterInstruction).registerA
    val item = calculate.parameterRegisterNumber(1)
    if (item > 15 || answer > 15) refuse("$where keeps the item or the answer past v15")
    if (code.any { it.writes(item) }) refuse("$where writes over the reel item")
    val free = (0 until minOf(calculate.localRegisterCount(), 16)).filter { it != answer }
    if (free.size < 2) refuse("$where has no two registers free at its return")

    if (row.implementation == null || row.localRegisterCount() < 2 || 0 in row.jumpTargets()) {
        refuse("${row.signature()} has no room for the photo hook at its start")
    }
    val playerParameters = player.parameterTypes.map(CharSequence::toString)
    if (AccessFlags.STATIC.isSet(player.accessFlags) ||
        playerParameters.take(3) != listOf(itemType, "I", "I") ||
        player.localRegisterCount() < 3 ||
        0 in player.jumpTargets()
    ) {
        refuse("${player.signature()} lacks expected player callback signature")
    }
    return PhotoSites(
        media = "$itemType->${media.name}:$mediaType",
        id = "$itemType->getId()$STRING",
        kindOf = kindOf.signature(),
        answer = calculate,
        answerAt = answerAt,
        answerRegister = answer,
        item = item,
        scratch = free[0] to free[1],
        row = row,
        player = player,
        touchOnly = findTouchOnlySite(touchOnly, itemType),
        strip = findStripSite(strip, itemType),
    )
}

private fun findStripSite(method: Method, itemType: String): StripSite {
    val where = method.signature()
    val controller = method.definingClass
    if (AccessFlags.STATIC.isSet(method.accessFlags) ||
        method.parameterTypes.map(CharSequence::toString) != listOf(itemType) ||
        method.returnType != "Z"
    ) {
        refuse("$where isn't an instance check of a $itemType")
    }
    val code = method.implementation?.instructions?.toList() ?: refuse("$where has no body")
    val reads = code.indices.filter { at ->
        val called = (code[at] as? ReferenceInstruction)?.reference as? MethodReference
        code[at].opcode == Opcode.INVOKE_STATIC &&
            called != null &&
            called.definingClass == controller &&
            called.returnType == "J" &&
            called.parameterTypes.map(CharSequence::toString) == listOf(controller)
    }
    val read = reads.singleOrNull() ?: refuse("expected $where to ask its controller for the reel's length once, found ${reads.size}")
    val moved = code.getOrNull(read + 1)
    if (moved?.opcode != Opcode.MOVE_RESULT_WIDE) refuse("$where doesn't keep the reel's length from ${code[read].methodSignature()}")
    val length = (moved as OneRegisterInstruction).registerA
    val flow = ControlFlow.of(method)
    val targets = method.jumpTargets()
    var at = read + 1
    while (true) {
        if (flow.normal[at] != listOf(at + 1)) refuse("$where branches before comparing the reel's length")
        at++
        if (at in targets) refuse("$where jumps between reading and comparing the reel's length")
        val next = code[at]
        if (next.opcode == Opcode.CMP_LONG && length in (next as ThreeRegisterInstruction).let { listOf(it.registerB, it.registerC) }) break
        if (next.writes(length) || next.writes(length + 1)) refuse("$where overwrites the reel's length before comparing it")
    }
    val item = method.parameterRegisterNumber(0)
    if (item > 15) refuse("$where keeps the reel in a register past v15")
    method.requireParameterIntact("$PATCH: $where", 0, listOf(at))
    val (kind, id) = method.freeLocalsAt("$PATCH: $where", at, 2, listOf(at))
    return StripSite(method, at, item, kind to id)
}

private fun findTouchOnlySite(method: Method, itemType: String): TouchOnlySite {
    val where = method.signature()
    val controller = method.definingClass
    if (!AccessFlags.STATIC.isSet(method.accessFlags) ||
        method.parameterTypes.map(CharSequence::toString) != listOf(controller) ||
        method.returnType != "Z"
    ) {
        refuse("$where isn't a static check of its controller")
    }
    val code = method.implementation?.instructions?.toList() ?: refuse("$where has no body")
    val getters = code.filter { it.opcode == Opcode.INVOKE_STATIC }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
        .filter {
            it.definingClass == controller &&
                it.returnType == itemType &&
                it.parameterTypes.map(CharSequence::toString) == listOf(controller)
        }
        .map { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
        .distinct()
    val current = getters.singleOrNull() ?: refuse("expected $where to ask its controller for one $itemType, found ${getters.size}")
    val answers = code.indices.filter { at ->
        val moved = code.getOrNull(at - 1)
        code[at].opcode == Opcode.RETURN &&
            moved?.opcode == Opcode.MOVE_RESULT &&
            (moved as OneRegisterInstruction).registerA == (code[at] as OneRegisterInstruction).registerA
    }
    val at = answers.singleOrNull() ?: refuse("expected $where to return one call's answer, found ${answers.size}")
    if (at in method.jumpTargets()) refuse("$where jumps to its return of the answer")
    val answer = (code[at] as OneRegisterInstruction).registerA
    val self = method.parameterRegisterNumber(0)
    if (self > 15 || answer > 15) refuse("$where keeps controller or answer past v15")
    if (code.any { it.writes(self) }) refuse("$where writes over its controller")
    val free = (0 until minOf(method.localRegisterCount(), 16)).filter { it != answer }
    if (free.size < 3) refuse("$where has no three free registers at its return")
    return TouchOnlySite(method, at, answer, current, self, free.take(3))
}

private fun findTouchSite(method: Method): TouchSite {
    val where = method.signature()
    val code = method.implementation?.instructions?.toList() ?: refuse("$where has no body")
    val calls = code.indices.filter { code[it].methodSignature() == SET_ON_TOUCH }
    val at = calls.singleOrNull() ?: refuse("expected $where to set one touch listener, found ${calls.size}")
    val call = code[at]
    val registers = call.arguments()
    if (call.opcode != Opcode.INVOKE_VIRTUAL || registers.size != 2 || registers.any { it > 15 }) {
        refuse("$where sets touch listener in unexpected form (${call.opcode}, $registers)")
    }
    return TouchSite(method, at, registers[0], registers[1])
}

private fun BytecodePatchContext.findBindSites(row: Method, lazy: FlagLoad): List<BindSite> {
    val field = adField(row, lazy)
    val holders = classesLoadingString(SCRUBBER_TAG)
    val builders = holders.flatMap { it.methods }.filter { buildsTag(it) }
    val built = builders.mapTo(HashSet()) { it.signature() }
    fun tagLoadedAt(code: List<Instruction>, at: Int) =
        stringLoadedAt(code, at) == SCRUBBER_TAG || code[at].methodSignature() in built
    val tagging = mutableListOf<Method>()
    val loading = (holders + builders.flatMap {
        classesCalling(it.definingClass, it.name, it.parameterTypes.map(CharSequence::toString), it.returnType)
    }).mapTo(HashSet()) { it.type }
    classDefForEach { classDef ->
        if (classDef.type !in loading || classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.readOnly().implementation?.instructions?.toList() ?: return@forEach
            if (code.any { it.methodSignature() == SET_TAG } && code.indices.any { tagLoadedAt(code, it) }) {
                tagging += method
            }
        }
    }
    if (tagging.isEmpty()) refuse("no method tags a view $SCRUBBER_TAG")
    val taggings = tagging.flatMap { method ->
        val code = method.implementation!!.instructions.toList()
        code.indices.filter { code[it].methodSignature() == SET_TAG }.mapNotNull { call ->
            val load = (call - 1 downTo maxOf(0, call - 6)).firstOrNull { tagLoadedAt(code, it) } ?: return@mapNotNull null
            val view = code[call].arguments().first()
            fun castsView(at: Int) = code[at].opcode == Opcode.CHECK_CAST && (code[at] as OneRegisterInstruction).registerA == view
            val start = (call downTo 0).firstOrNull(::castsView) ?: 0
            val end = (call + 1 until code.size).firstOrNull(::castsView) ?: code.size
            val makesBar = (load - 1 downTo maxOf(0, load - 10)).any { at ->
                val reference = (code[at] as? ReferenceInstruction)?.reference
                (code[at].opcode == Opcode.IGET_OBJECT && makesSeekBar(code[at].fieldReference()!!.type)) ||
                    (code[at].opcode == Opcode.CHECK_CAST && reference != null && makesSeekBar(reference.toString()))
            }
            val readsAd = (start until end).any { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].fieldReference()?.text() == field }
            if (makesBar || readsAd) Triple(method, call, Triple(view, start, end)) else null
        }
    }
    if (taggings.isEmpty()) refuse("expected at least one method tagging $SCRUBBER_TAG, found 0")
    return taggings.map { (binder, tagAt, span) ->
        val (view, start, end) = span
        val where = binder.signature()
        val code = binder.implementation!!.instructions.toList()
        if (view < binder.localRegisterCount()) {
            val dispatch = (0 until start).firstOrNull { code[it].opcode == Opcode.PACKED_SWITCH || code[it].opcode == Opcode.SPARSE_SWITCH }
            val copy = (0 until (dispatch ?: 0)).filter { code[it].writes(view) }.singleOrNull()
            val fromParameter = copy != null &&
                code[copy].opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
                (code[copy] as TwoRegisterInstruction).registerB >= binder.localRegisterCount()
            val flow = ControlFlow.of(binder)
            val entries = code.indices.filter { start in flow.normal[it] || start in flow.exceptional[it] }
            if (dispatch == null || !fromParameter || entries.any { it != dispatch }) {
                refuse("$where tags a view of its own instead of the passed container")
            }
        }
        val reads = (start until end).filter { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].fieldReference()?.text() == field }
        val readAt = reads.singleOrNull() ?: refuse("expected $where to read $field once, found ${reads.size}")
        val flag = (code[readAt] as OneRegisterInstruction).registerA
        val item = (code[readAt] as TwoRegisterInstruction).registerB
        val overwrites = (start until end).filter { code[it].writes(view) && code[it].opcode != Opcode.CHECK_CAST }
        if (overwrites.isNotEmpty()) refuse("$where writes over the tagged view at ${overwrites.joinToString()}")
        if (readAt == code.lastIndex || readAt + 1 in binder.jumpTargets()) {
            refuse("$where jumps to just after its read of $field")
        }
        if (readAt in binder.jumpTargets()) refuse("$where jumps to its read of $field")
        if (flag > 15 || view > 15 || item > 15) refuse("$where keeps registers past v15")
        BindSite(binder, readAt, flag, view, item)
    }
}

private fun adField(row: Method, lazy: FlagLoad): String {
    val where = row.signature()
    val item = row.parameterTypes.getOrNull(1)?.toString() ?: refuse("$where takes no reel item")
    val code = row.implementation!!.instructions.toList()
    val reads = code.indices.filter { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].fieldReference()!!.definingClass == item }
    val readAt = reads.singleOrNull() ?: refuse("expected $where to read one boolean of $item, found ${reads.size}")
    val field = code[readAt].fieldReference()!!.text()
    val register = (code[readAt] as OneRegisterInstruction).registerA
    val flow = ControlFlow.of(row)
    val predecessors = Array(code.size) { mutableSetOf<Int>() }
    code.indices.forEach { from -> (flow.normal[from] + flow.exceptional[from]).forEach { predecessors[it] += from } }
    val test = predecessors[lazy.loadAt].singleOrNull()
        ?: refuse("$where reaches ordinary lazy flag from ${predecessors[lazy.loadAt].size} places")
    val branch = code[test]
    if (branch.opcode != Opcode.IF_EQZ ||
        (branch as OneRegisterInstruction).registerA != register ||
        flow.normal[test].first() != lazy.loadAt ||
        test + 1 == lazy.loadAt
    ) {
        refuse("$where doesn't guard ordinary lazy flag with IF_EQZ on $field")
    }
    fun reach(from: Collection<Int>, next: (Int) -> Collection<Int>, stopAt: Int, avoid: Int): Set<Int> {
        val seen = mutableSetOf<Int>()
        val pending = ArrayDeque(from.filter { it != avoid })
        while (pending.isNotEmpty()) {
            val at = pending.removeFirst()
            if (!seen.add(at) || at == stopAt) continue
            next(at).filter { it != avoid }.forEach(pending::addLast)
        }
        return seen
    }
    val successors = { at: Int -> flow.normal[at] + flow.exceptional[at] }
    if (test in reach(listOf(0), successors, test, readAt)) {
        refuse("$where can test its register before reading $field")
    }
    val after = reach(successors(readAt), successors, test, readAt)
    if (test !in after) refuse("$where never tests $field after reading it")
    val before = reach(listOf(test), { predecessors[it] }, readAt, readAt)
    val overwrites = (after intersect before).filter { it != test && code[it].writes(register) }.sorted()
    if (overwrites.isNotEmpty()) refuse("$where overwrites $field before testing it at ${overwrites.joinToString()}")
    return field
}

private fun BytecodePatchContext.buildsTag(method: Method): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) ||
        method.returnType != STRING ||
        method.parameterTypes.map(CharSequence::toString) == listOf("I")
    ) {
        return false
    }
    val code = method.implementation?.instructions?.toList() ?: return false
    return code.none { it.methodSignature() == SET_TAG } && code.indices.any { stringLoadedAt(code, it) == SCRUBBER_TAG }
}

private fun BytecodePatchContext.makesSeekBar(type: String): Boolean =
    classDefByOrNull(type)?.methods?.any { it.returnType == SEEK_BAR } == true

private fun BytecodePatchContext.findProgressChanged(): Method {
    val bar = classDefByOrNull(SEEK_BAR) ?: refuse("this Instagram build has no $SEEK_BAR")
    var parent: String? = bar.superclass
    val seen = mutableSetOf<String>()
    while (parent != ANDROID_SEEK_BAR) {
        if (parent == null || !seen.add(parent)) refuse("$SEEK_BAR isn't a $ANDROID_SEEK_BAR")
        parent = classDefByOrNull(parent)?.superclass ?: refuse("$SEEK_BAR extends $parent, which isn't a $ANDROID_SEEK_BAR")
    }
    val named = bar.methods.filter { it.name == PROGRESS_CHANGED }
    val method = named.singleOrNull() ?: refuse("expected one $PROGRESS_CHANGED in $SEEK_BAR, found ${named.size}")
    if (method.parameterTypes.map(CharSequence::toString) != PROGRESS_CHANGED_PARAMETERS ||
        method.returnType != "V" ||
        AccessFlags.STATIC.isSet(method.accessFlags) ||
        method.implementation == null
    ) {
        refuse("$SEEK_BAR's $PROGRESS_CHANGED isn't an instance (SeekBar, int, boolean)void")
    }
    if (method.parameterRegisterNumber(1) > 15) {
        refuse("$SEEK_BAR's $PROGRESS_CHANGED keeps position past v15")
    }
    return method
}

private fun BytecodePatchContext.applyReelSeekBar(sites: ReelSeekBarSites) {
    answerFlagLoads(sites.lengths.map { it to MIN_SECONDS } + (sites.lazy to LAZY))
    val progress = sites.progress
    mutableClassDefBy(progress.definingClass).methods.single {
        it.name == progress.name && it.parameterTypes.map(CharSequence::toString) == PROGRESS_CHANGED_PARAMETERS
    }.addInstructions(0, "invoke-static { p0, p2 }, $PROGRESS")

    sites.binds.groupBy { it.method.signature() }.values.forEach { group ->
        val first = group.first().method
        val target = mutableClassDefBy(first.definingClass).methods.single {
            it.name == first.name &&
                it.returnType == first.returnType &&
                it.parameterTypes.map(CharSequence::toString) == first.parameterTypes.map(CharSequence::toString)
        }
        group.sortedByDescending { it.readAt }.forEach { bind ->
            target.addInstructions(bind.readAt + 1, "invoke-static { v${bind.view}, v${bind.flag} }, $BIND")
            target.addInstructions(bind.readAt, "invoke-static { v${bind.view}, v${bind.item} }, $BIND_REEL")
        }
    }

    val itemType = sites.photo.id.substringBefore("->")
    mutableClassDefBy(REEL_ITEM_READER).methods.single { it.name == "id" && it.parameterTypes.size == 1 }.addInstructions(
        0,
        """
            check-cast p0, $itemType
            invoke-virtual { p0 }, ${sites.photo.id}
            move-result-object p0
            return-object p0
        """,
    )

    val touch = sites.touch
    mutableClassDefBy(touch.method.definingClass).methods.single {
        it.name == touch.method.name &&
            it.returnType == touch.method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == touch.method.parameterTypes.map(CharSequence::toString)
    }.replaceInstruction(touch.at, "invoke-static { v${touch.view}, v${touch.listener} }, $LISTEN")

    applyPhotoHooks(sites.photo)
}

private fun BytecodePatchContext.applyPhotoHooks(sites: PhotoSites) {
    fun mutable(method: Method) = mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name &&
            it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }

    fun kindAndId(item: Int, kind: Int, id: Int) = """
        if-eqz v$item, :instagram
        iget-object v$kind, v$item, ${sites.media}
        if-eqz v$kind, :photo_kind
        invoke-static { v$kind }, ${sites.kindOf}
        move-result-object v$kind
        :photo_kind
        invoke-virtual { v$item }, ${sites.id}
        move-result-object v$id
    """

    val answer = mutable(sites.answer)
    val (kind, id) = sites.scratch
    answer.addInstructions(
        sites.answerAt,
        """
            invoke-static {}, $PHOTO_BAR_ON
            move-result v$kind
            if-eqz v$kind, :instagram
            ${kindAndId(sites.item, kind, id)}
            invoke-static { v${sites.answerRegister}, v$kind, v$id }, $PHOTO_REEL
            move-result v${sites.answerRegister}
        """,
        ExternalLabel("instagram", answer.getInstruction(sites.answerAt)),
    )

    val onTouch = sites.touchOnly
    val touchOnly = mutable(onTouch.method)
    val (flag, onScreen, touchId) = onTouch.scratch
    touchOnly.addInstructions(
        onTouch.at,
        """
            invoke-static {}, $PHOTO_BAR_ON
            move-result v$flag
            if-eqz v$flag, :instagram
            invoke-static { v${onTouch.controller} }, ${onTouch.current}
            move-result-object v$onScreen
            ${kindAndId(onScreen, flag, touchId)}
            invoke-static { v${onTouch.answer}, v$flag, v$touchId }, $PHOTO_TOUCH_ONLY
            move-result v${onTouch.answer}
        """,
        ExternalLabel("instagram", touchOnly.getInstruction(onTouch.at)),
    )

    val onStrip = sites.strip
    val strip = mutable(onStrip.method)
    val (photo, stripId) = onStrip.scratch
    strip.addInstructions(
        onStrip.at,
        """
            invoke-static {}, $PHOTO_BAR_ON
            move-result v$photo
            if-eqz v$photo, :instagram
            ${kindAndId(onStrip.item, photo, stripId)}
            invoke-static { v$photo, v$stripId }, $PHOTO_STRIP
            move-result v$photo
            if-eqz v$photo, :instagram
            return v$photo
        """,
        ExternalLabel("instagram", strip.getInstruction(onStrip.at)),
    )

    val row = mutable(sites.row)
    row.addInstructions(
        0,
        """
            invoke-static {}, $PHOTO_BAR_ON
            move-result v0
            if-eqz v0, :instagram
            move-object/from16 v0, v${row.parameterRegisterNumber(1)}
            ${kindAndId(0, 1, 0)}
            invoke-static { v1, v0 }, $PHOTO_ROW
        """,
        ExternalLabel("instagram", row.getInstruction(0)),
    )

    val player = mutable(sites.player)
    player.addInstructions(
        0,
        """
            invoke-static {}, $PHOTO_BAR_ON
            move-result v0
            if-eqz v0, :instagram
            move-object/from16 v0, v${player.parameterRegisterNumber(0)}
            if-eqz v0, :instagram
            invoke-virtual { v0 }, ${sites.id}
            move-result-object v0
            move/from16 v1, v${player.parameterRegisterNumber(1)}
            move/from16 v2, v${player.parameterRegisterNumber(2)}
            invoke-static { v0, v1, v2 }, $PHOTO_PROGRESS
        """,
        ExternalLabel("instagram", player.getInstruction(0)),
    )
}

private fun FlagLoad.signature() = "$type->$name(${parameters.joinToString("")})$returnType"

private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.calledSignatures(): Set<String> = readOnly().implementation?.instructions
    ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    ?.map { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
    ?.toSet() ?: emptySet()

private fun Instruction.fieldReference(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun FieldReference.text() = "$definingClass->$name:$type"

private fun Instruction.methodSignature(): String? = ((this as? ReferenceInstruction)?.reference as? MethodReference)
    ?.let { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }

private fun Instruction.arguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val destination = (this as? OneRegisterInstruction)?.registerA ?: return false
    return destination == register || (opcode.setsWideRegister() && destination + 1 == register)
}

// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Shared structural hook engine & Redex pool resolver

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.shared.InstagramConstants.APP_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPONENT_FACTORY_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.LIVE_TREE_JNI
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.PRIVACY_DM_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.RUNTIME_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.SETTINGS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.TIGON_SERVICE_LAYER
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_DM_PROFILE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_FEED_COMMENTS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_PLAYBACK_STORIES_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_SYSTEM_INNOVATIONS_CLASS
import app.zaxor.patches.threads.util.ControlFlow
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.util.WeakHashMap

internal class InstagramRunState {
    var lifecycleHooked = false
    var factoryHooked = false
    var tigonHooked = false
    var feedItemParserHooked = false
    var mediaParserHooked = false
    var quickPromotionHooked = false
    var pandoBoolHooked = false
    var shareLinksHooked = false
    var tabListHooked = false
    var reelPagerHooked = false
    var storySwipeUpHooked = false
    var dmSeenHooked = false
    var screenshotDetectorsHooked = false
    var secureWindowHooked = false
    var bitmapCompressHooked = false
    var keepInChatHooked = false
    var directSaveMenuHooked = false
    var mediaBridgesHooked = false
    var userBridgesHooked = false
    var storyItemMediaHooked = false
    var parsedFeedItemHooked = false
    var reelsPageHooked = false
    var paidAndAiBridgesHooked = false
    var storiesTrayHooked = false
    var touchDispatchHooked = false
    var waveOPlayerHooked = false
    var waveODirectThreadHooked = false
    var waveOAbrQualityHooked = false
    var waveOFullResPhotoHooked = false
    var waveOUniversalMcHooked = false
    var waveOMediaExtraBridgesHooked = false
    var waveOStoryLikeHooked = false
    var waveOBackPressHooked = false
    var waveONotificationHooked = false
    var inboxSectionsHooked = false
    var reelsFollowButtonFlagHooked = false
    var waveTIgdsBannerHooked = false
    var waveTUrlHandlerHooked = false
    var waveTShareHandlerHooked = false
    var waveTSavedCollectionHooked = false
    var appOnCreateMethod: MutableMethod? = null
    val markedFeatures = LinkedHashSet<String>()
    val appliedDefaults = LinkedHashSet<String>()
    val pooledStringCache = HashMap<String, Map<Int, String>>()
}

private val igRunStates = WeakHashMap<Any, InstagramRunState>()

internal fun igRunState(): InstagramRunState =
    synchronized(igRunStates) {
        igRunStates.getOrPut(packageMetadata) { InstagramRunState() }
    }

internal fun Method.igParamWordCount(): Int =
    parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

internal fun Method.igLocalCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - igParamWordCount()).coerceAtLeast(0)
}

internal fun Method.igParamPReg(paramIndexZeroBased: Int): Int =
    (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.take(paramIndexZeroBased).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

internal fun Method.igParamVReg(paramIndexZeroBased: Int): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - igParamWordCount()) + igParamPReg(paramIndexZeroBased)
}

internal fun ClassDef.igRedexOriginalName(): String? {
    val f = fields.firstOrNull { it.name == "__redex_internal_original_name" } ?: return null
    return (f.initialValue as? StringEncodedValue)?.value
}

internal fun Method.igDirectStrings(): Set<String> {
    val impl = implementation ?: return emptySet()
    val out = LinkedHashSet<String>()
    for (ins in impl.instructions) {
        if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
            val ref = (ins as? ReferenceInstruction)?.reference as? StringReference
            if (ref != null) out.add(ref.string)
        }
    }
    return out
}

internal fun Method.igJumpTargets(): Set<Int> {
    val code = implementation?.instructions?.toList() ?: return emptySet()
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val indexAt = HashMap<Int, Int>(code.size * 2)
    for (i in code.indices) indexAt[addresses[i]] = i
    val targets = LinkedHashSet<Int>()
    for (i in code.indices) {
        val ins = code[i]
        if (ins is OffsetInstruction && ins.opcode != Opcode.FILL_ARRAY_DATA) {
            val landing = indexAt[addresses[i] + ins.codeOffset]
            if (landing != null) {
                if (ins.opcode == Opcode.PACKED_SWITCH || ins.opcode == Opcode.SPARSE_SWITCH) {
                    val payload = code[landing] as? SwitchPayload
                    payload?.switchElements?.forEach { el ->
                        indexAt[addresses[i] + el.offset]?.let(targets::add)
                    }
                } else {
                    targets.add(landing)
                }
            }
        }
    }
    return targets
}

internal fun Method.igBranchesToEntry(): Boolean = 0 in igJumpTargets()

internal fun Instruction.igMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.igFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.igStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.igArgRegs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

internal fun List<Instruction>.igBranchTarget(index: Int): Int {
    val ins = getOrNull(index) as? OffsetInstruction ?: return -1
    val addresses = IntArray(size + 1)
    for (i in indices) addresses[i + 1] = addresses[i] + this[i].codeUnits
    return addresses.indexOf(addresses[index] + ins.codeOffset)
}

internal fun MutableMethod.igAddInstructionsAtControlFlowLabel(
    insertIndex: Int,
    instructions: String,
    vararg externalLabels: ExternalLabel,
) {
    addInstruction(insertIndex + 1, getInstruction(insertIndex))
    addInstructionsWithLabels(insertIndex + 1, instructions, *externalLabels)
    removeInstruction(insertIndex)
}

internal fun igMakeClassPublic(typeDesc: String) {
    if (!typeDesc.startsWith("L") || typeDesc.startsWith("Ljava/") || typeDesc.startsWith("Landroid/")) return
    val cls = classDefByOrNull(typeDesc) ?: return
    if (AccessFlags.PUBLIC.isSet(cls.accessFlags)) return
    val mut = mutableClassDefBy(cls)
    mut.accessFlags = (mut.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or AccessFlags.PUBLIC.value
}

internal fun igMakeFieldPublic(ref: FieldReference, clearFinal: Boolean = false) {
    igMakeClassPublic(ref.definingClass)
    val cls = classDefByOrNull(ref.definingClass) ?: return
    val f = cls.fields.firstOrNull { it.name == ref.name && it.type == ref.type } ?: return
    val needsPub = !AccessFlags.PUBLIC.isSet(f.accessFlags)
    val needsUnfinal = clearFinal && AccessFlags.FINAL.isSet(f.accessFlags)
    if (!needsPub && !needsUnfinal) return
    val mut = mutableClassDefBy(cls).fields.firstOrNull { it.name == ref.name && it.type == ref.type } ?: return
    var flags = (mut.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or AccessFlags.PUBLIC.value
    if (clearFinal) flags = flags and AccessFlags.FINAL.value.inv()
    mut.accessFlags = flags
}

internal fun igMakeFieldPublic(definingClass: String, fieldName: String, clearFinal: Boolean = false) {
    igMakeClassPublic(definingClass)
    val cls = classDefByOrNull(definingClass) ?: return
    val f = cls.fields.firstOrNull { it.name == fieldName } ?: return
    val needsPub = !AccessFlags.PUBLIC.isSet(f.accessFlags)
    val needsUnfinal = clearFinal && AccessFlags.FINAL.isSet(f.accessFlags)
    if (!needsPub && !needsUnfinal) return
    val mut = mutableClassDefBy(cls).fields.firstOrNull { it.name == fieldName } ?: return
    var flags = (mut.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or AccessFlags.PUBLIC.value
    if (clearFinal) flags = flags and AccessFlags.FINAL.value.inv()
    mut.accessFlags = flags
}

/**
 * Widens package-private/protected methods (and PRIVATE STATIC or <init> constructors, which are always
 * invoked via invoke-static / invoke-direct and never suffer virtual-dispatch collisions) to PUBLIC so
 * cross-package extension stubs can safely call them. Returns false for PRIVATE instance methods.
 */
internal fun igMakeMethodPublic(ref: MethodReference): Boolean {
    igMakeClassPublic(ref.definingClass)
    val cls = classDefByOrNull(ref.definingClass) ?: return false
    val params = ref.parameterTypes.map(Any::toString)
    val m = cls.methods.firstOrNull {
        it.name == ref.name && it.returnType == ref.returnType && it.parameterTypes.map(Any::toString) == params
    } ?: return false
    val isPrivate = AccessFlags.PRIVATE.isSet(m.accessFlags)
    if (isPrivate && !AccessFlags.STATIC.isSet(m.accessFlags) && m.name != "<init>") return false
    if (!AccessFlags.PUBLIC.isSet(m.accessFlags)) {
        val mut = mutableClassDefBy(cls).methods.firstOrNull {
            it.name == ref.name && it.returnType == ref.returnType && it.parameterTypes.map(Any::toString) == params
        }
        if (mut != null) {
            mut.accessFlags = (mut.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or
                AccessFlags.PUBLIC.value
        }
    }
    return true
}

internal fun igMakeMethodPublic(
    definingClass: String,
    name: String,
    params: List<String>,
    returnType: String,
): Boolean {
    igMakeClassPublic(definingClass)
    val cls = classDefByOrNull(definingClass) ?: return false
    val m = cls.methods.firstOrNull {
        it.name == name && it.returnType == returnType && it.parameterTypes.map(Any::toString) == params
    } ?: return false
    val isPrivate = AccessFlags.PRIVATE.isSet(m.accessFlags)
    if (isPrivate && !AccessFlags.STATIC.isSet(m.accessFlags) && m.name != "<init>") return false
    if (!AccessFlags.PUBLIC.isSet(m.accessFlags)) {
        val mut = mutableClassDefBy(cls).methods.firstOrNull {
            it.name == name && it.returnType == returnType && it.parameterTypes.map(Any::toString) == params
        }
        if (mut != null) {
            mut.accessFlags = (mut.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or
                AccessFlags.PUBLIC.value
        }
    }
    return true
}

internal fun Method.igIndexInTryBlock(index: Int): Boolean {
    val impl = implementation ?: return false
    if (impl.tryBlocks.isEmpty()) return false
    val code = impl.instructions.toList()
    if (index !in code.indices) return false
    var addr = 0
    for (i in 0 until index) addr += code[i].codeUnits
    return impl.tryBlocks.any { tb -> addr >= tb.startCodeAddress && addr < tb.startCodeAddress + tb.codeUnitCount }
}

internal fun Instruction.igWrittenRegs(): List<Int> {
    if (!opcode.setsRegister() && !opcode.setsWideRegister()) return emptyList()
    val a = (this as? OneRegisterInstruction)?.registerA ?: return emptyList()
    return if (opcode.setsWideRegister()) listOf(a, a + 1) else listOf(a)
}

internal fun Instruction.igReadRegs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction -> listOf(registerB, registerC)
    is TwoRegisterInstruction -> {
        val opName = opcode.name
        if (opName.endsWith("_2ADDR") || !opcode.setsRegister()) listOf(registerA, registerB) else listOf(registerB)
    }
    is OneRegisterInstruction -> if (!opcode.setsRegister()) listOf(registerA) else emptyList()
    else -> emptyList()
}

/**
 * Returns true if [reg] at [idx] is provably NOT a coalesced literal constant (const/4 0/1 / kRegTypeZero):
 * either it is a parameter of [expectedType] (through moves) or its last write before [idx] is a typed read/call.
 */
internal fun List<Instruction>.igIsTypedNonConstAt(method: Method, idx: Int, reg: Int, expectedType: String): Boolean {
    var cur = reg
    val moveOps = setOf(
        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
    )
    val constOps = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)
    for (j in idx - 1 downTo 0) {
        val ins = this[j]
        if (cur !in ins.igWrittenRegs()) continue
        if (ins.opcode in constOps) return false
        if (ins.opcode in moveOps) {
            cur = (ins as TwoRegisterInstruction).registerB
            continue
        }
        return when (expectedType) {
            "Z" -> ins.opcode == Opcode.IGET_BOOLEAN || ins.opcode == Opcode.SGET_BOOLEAN ||
                (ins.opcode == Opcode.MOVE_RESULT && this.getOrNull(j - 1)?.igMethodRef()?.returnType == "Z")
            else -> ins.opcode == Opcode.CHECK_CAST ||
                (ins.opcode == Opcode.IGET_OBJECT && ins.igFieldRef()?.type == expectedType) ||
                (ins.opcode == Opcode.SGET_OBJECT && ins.igFieldRef()?.type == expectedType) ||
                (ins.opcode == Opcode.MOVE_RESULT_OBJECT && this.getOrNull(j - 1)?.igMethodRef()?.returnType == expectedType)
        }
    }
    return method.parameterTypes.indices.any {
        method.parameterTypes[it].toString() == expectedType && method.igParamVReg(it) == cur
    }
}

internal fun Instruction.igRegisterList(): String = when (this) {
    is RegisterRangeInstruction -> "v$startRegister .. v${startRegister + registerCount - 1}"
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).joinToString { "v$it" }
    else -> throw PatchException("Unexpected invoke register format: $opcode")
}

// ── Redex (I)String Pool Resolver (450–457+ merged-switch goto safe) ──────────

internal fun igDecodeStringPool(poolRef: MethodReference): Map<Int, String> {
    val state = igRunState()
    val key = "${poolRef.definingClass}->${poolRef.name}"
    state.pooledStringCache[key]?.let { return it }

    val cls = classDefByOrNull(poolRef.definingClass)
    val method = cls?.methods?.singleOrNull {
        it.name == poolRef.name && it.parameterTypes.map(Any::toString) == listOf("I") && it.returnType == "Ljava/lang/String;"
    }
    val map = HashMap<Int, String>()
    if (method != null) {
        val code = method.implementation?.instructions?.toList().orEmpty()
        val addr = IntArray(code.size + 1)
        for (i in code.indices) addr[i + 1] = addr[i] + code[i].codeUnits
        val idxAt = HashMap<Int, Int>(code.size * 2)
        for (i in code.indices) idxAt[addr[i]] = i
        for (i in code.indices) {
            if (code[i].opcode == Opcode.PACKED_SWITCH || code[i].opcode == Opcode.SPARSE_SWITCH) {
                val payloadIdx = idxAt[addr[i] + (code[i] as OffsetInstruction).codeOffset] ?: continue
                val payload = code[payloadIdx] as? SwitchPayload ?: continue
                for (el in payload.switchElements) {
                    val loadIdx = idxAt[addr[i] + el.offset] ?: continue
                    val load = code[loadIdx]
                    if (load.opcode == Opcode.CONST_STRING || load.opcode == Opcode.CONST_STRING_JUMBO) {
                        load.igStringRef()?.let { map[el.key] = it }
                    }
                }
            }
        }
    }
    state.pooledStringCache[key] = map
    return map
}

internal fun Method.igLoadsString(target: String): Boolean {
    if (target in igDirectStrings()) return true
    val code = implementation?.instructions?.toList() ?: return false
    val calls = code.indices.filter { at ->
        val ref = code[at].igMethodRef()
        code[at].opcode == Opcode.INVOKE_STATIC && ref != null &&
            ref.returnType == "Ljava/lang/String;" && ref.parameterTypes.map(Any::toString) == listOf("I")
    }
    if (calls.isEmpty()) return false
    fun argFor(loadIdx: Int, callIdx: Int): Int? {
        val lit = code.getOrNull(loadIdx) as? NarrowLiteralInstruction ?: return null
        val regA = (lit as? OneRegisterInstruction)?.registerA ?: return null
        val callRegC = (code[callIdx] as? Instruction35c)?.registerC ?: return null
        return if (regA == callRegC) lit.narrowLiteral else null
    }
    for (at in calls) {
        val num = argFor(at - 1, at) ?: continue
        val ref = code[at].igMethodRef() ?: continue
        if (igDecodeStringPool(ref)[num] == target) return true
    }
    // 457+ merged switch goto sharing
    val gotos = code.indices.filter {
        code[it].opcode == Opcode.GOTO || code[it].opcode == Opcode.GOTO_16 || code[it].opcode == Opcode.GOTO_32
    }
    if (gotos.isNotEmpty()) {
        val addr = IntArray(code.size + 1)
        for (i in code.indices) addr[i + 1] = addr[i] + code[i].codeUnits
        val callAtAddr = calls.associateBy { addr[it] }
        for (g in gotos) {
            val targetCall = callAtAddr[addr[g] + (code[g] as OffsetInstruction).codeOffset] ?: continue
            val num = argFor(g - 1, targetCall) ?: continue
            val ref = code[targetCall].igMethodRef() ?: continue
            if (igDecodeStringPool(ref)[num] == target) return true
        }
    }
    return false
}

internal fun igStringLoadedAt(code: List<Instruction>, at: Int): String? {
    val ins = code.getOrNull(at) ?: return null
    if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
        return ins.igStringRef()
    }
    if (ins.opcode == Opcode.INVOKE_STATIC) {
        val ref = ins.igMethodRef() ?: return null
        if (ref.returnType == "Ljava/lang/String;" && ref.parameterTypes.map(Any::toString) == listOf("I")) {
            val prev = code.getOrNull(at - 1) as? NarrowLiteralInstruction ?: return null
            val regA = (prev as? OneRegisterInstruction)?.registerA ?: return null
            val callRegC = (ins as? Instruction35c)?.registerC ?: return null
            if (regA == callRegC) return igDecodeStringPool(ref)[prev.narrowLiteral]
        }
    }
    return null
}

/**
 * Replaces the body of an existing static stub method on an extension helper class cleanly
 * with enough registers to avoid VerifyErrors.
 */
internal fun igRewriteStaticStub(
    classDesc: String,
    methodName: String,
    paramTypes: List<String>,
    returnType: String,
    localRegisters: Int,
    smaliBody: String,
): Boolean {
    val mutCls = mutableClassDefByOrNull(classDesc) ?: return false
    val stub = mutCls.methods.singleOrNull {
        it.name == methodName && it.returnType == returnType && it.parameterTypes.map(Any::toString) == paramTypes
    } ?: return false
    val paramWords = paramTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        stub.parameters,
        stub.returnType,
        stub.accessFlags,
        stub.annotations,
        stub.hiddenApiRestrictions,
        MutableMethodImplementation(localRegisters + paramWords),
    ).toMutable()
    replacement.addInstructionsWithLabels(0, smaliBody.trimIndent())
    mutCls.methods.remove(stub)
    mutCls.methods.add(replacement)
    return true
}

// ── Pando HashCode Getter & Register Liveness Helpers (Zero LX/* Pins) ───────

internal const val IG_VIDEO_VERSION_INTF = "Lcom/instagram/api/schemas/VideoVersionIntf;"
internal const val IG_PANDO_VIDEO_VERSION = "Lcom/instagram/api/schemas/ImmutablePandoVideoVersion;"
internal const val IG_IMAGE_INFO = "Lcom/instagram/model/mediasize/ImageInfo;"
internal const val IG_PANDO_IMAGE_INFO = "Lcom/instagram/model/mediasize/ImmutablePandoImageInfo;"
internal const val IG_IMAGE_URL = "Lcom/instagram/common/typedurl/ImageUrl;"
internal const val IG_PROFILE_PIC_INFO = "Lcom/instagram/api/schemas/ProfilePicUrlInfo;"
internal const val IG_REEL_ITEM = "Lcom/instagram/model/reels/ReelItem;"
internal const val IG_MEDIA_EXT = "Lcom/instagram/feed/media/MediaExtKt;"

internal fun Instruction.igLoadsLiteral(value: Int): Boolean =
    (opcode == Opcode.CONST || opcode == Opcode.CONST_16 || opcode == Opcode.CONST_HIGH16 || opcode == Opcode.CONST_4) &&
        (this as? NarrowLiteralInstruction)?.narrowLiteral == value

internal fun Method.igLoadsLiteral(value: Int): Boolean =
    implementation?.instructions?.any { it.igLoadsLiteral(value) } == true

internal fun igPandoGetter(type: String, field: String, returns: String): Method? {
    val cls = classDefByOrNull(type) ?: return null
    val key = field.hashCode()
    return cls.methods.filter { m ->
        m.parameterTypes.isEmpty() && m.returnType == returns && !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.implementation?.instructions?.any { it.igLoadsLiteral(key) } == true
    }.singleOrNull()
}

internal fun igThroughInterface(ifaceType: String, pandoType: String, field: String, returns: String): String? {
    val iface = classDefByOrNull(ifaceType) ?: return null
    if (!AccessFlags.INTERFACE.isSet(iface.accessFlags)) return null
    val getter = igPandoGetter(pandoType, field, returns) ?: return null
    if (iface.methods.none { it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == returns }) {
        return null
    }
    return "invoke-interface { p0 }, $ifaceType->${getter.name}()$returns"
}

internal fun igKeptInterfaceCall(ifaceType: String, name: String, returns: String): String? {
    val iface = classDefByOrNull(ifaceType) ?: return null
    if (!AccessFlags.INTERFACE.isSet(iface.accessFlags)) return null
    if (iface.methods.none { it.name == name && it.parameterTypes.isEmpty() && it.returnType == returns }) {
        return null
    }
    return "invoke-interface { p0 }, $ifaceType->$name()$returns"
}

internal fun igFindFreeLocalsAt(
    method: Method,
    index: Int,
    count: Int,
    except: Collection<Int> = emptyList(),
    highest: Int = 15,
): List<Int>? {
    if (method.implementation == null) return null
    val limit = minOf(highest, method.igLocalCount() - 1)
    if (limit < 0) return null
    val live = try {
        RegisterLiveness.of(method).liveInto(index)
    } catch (_: Throwable) {
        return null
    }
    val free = (0..limit).filter { it !in live && it !in except }
    return if (free.size >= count) free.take(count) else null
}

internal fun igRewriteCheckedObjectBridge(
    helperClass: String,
    stubName: String,
    returnType: String,
    receiverType: String,
    callInsn: String,
): Boolean {
    igMakeClassPublic(receiverType)
    return igRewriteStaticStub(
        helperClass,
        stubName,
        listOf("Ljava/lang/Object;"),
        returnType,
        1,
        """
            instance-of v0, p0, $receiverType
            if-eqz v0, :null_ret
            check-cast p0, $receiverType
            $callInsn
            move-result-object v0
            return-object v0
            :null_ret
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

internal fun igRewriteCheckedIntBridge(
    helperClass: String,
    stubName: String,
    receiverType: String,
    callInsn: String,
): Boolean {
    igMakeClassPublic(receiverType)
    return igRewriteStaticStub(
        helperClass,
        stubName,
        listOf("Ljava/lang/Object;"),
        "I",
        1,
        """
            instance-of v0, p0, $receiverType
            if-eqz v0, :zero_ret
            check-cast p0, $receiverType
            $callInsn
            move-result v0
            return v0
            :zero_ret
            const/4 v0, 0x0
            return v0
        """,
    )
}

internal fun ensureMediaBridges() {
    val state = igRunState()
    if (state.mediaBridgesHooked) return
    state.mediaBridgesHooked = true

    igPandoGetter(MEDIA_CLASS_IG, "video_versions", "Ljava/util/List;")?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "mediaVideoVersions", "Ljava/util/List;", MEDIA_CLASS_IG,
                "invoke-virtual { p0 }, $MEDIA_CLASS_IG->${g.name}()Ljava/util/List;",
            )
        }
    }
    igThroughInterface(IG_VIDEO_VERSION_INTF, IG_PANDO_VIDEO_VERSION, "url", "Ljava/lang/String;")?.let { call ->
        igRewriteCheckedObjectBridge(MEDIA_CLASS, "videoVersionUrl", "Ljava/lang/String;", IG_VIDEO_VERSION_INTF, call)
    }
    igThroughInterface(IG_VIDEO_VERSION_INTF, IG_PANDO_VIDEO_VERSION, "width", "Ljava/lang/Integer;")?.let { call ->
        igRewriteCheckedObjectBridge(MEDIA_CLASS, "videoVersionWidth", "Ljava/lang/Integer;", IG_VIDEO_VERSION_INTF, call)
    }
    igPandoGetter(MEDIA_CLASS_IG, "image_versions2", IG_IMAGE_INFO)?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "mediaImageInfo", "Ljava/lang/Object;", MEDIA_CLASS_IG,
                "invoke-virtual { p0 }, $MEDIA_CLASS_IG->${g.name}()$IG_IMAGE_INFO",
            )
        }
    }
    igThroughInterface(IG_IMAGE_INFO, IG_PANDO_IMAGE_INFO, "candidates", "Ljava/util/List;")?.let { call ->
        igRewriteCheckedObjectBridge(MEDIA_CLASS, "imageCandidates", "Ljava/util/List;", IG_IMAGE_INFO, call)
    }
    igKeptInterfaceCall(IG_IMAGE_URL, "getUrl", "Ljava/lang/String;")?.let { call ->
        igRewriteCheckedObjectBridge(MEDIA_CLASS, "imageUrlString", "Ljava/lang/String;", IG_IMAGE_URL, call)
    }
    igKeptInterfaceCall(IG_IMAGE_URL, "getWidth", "I")?.let { call ->
        igRewriteCheckedIntBridge(MEDIA_CLASS, "imageUrlWidth", IG_IMAGE_URL, call)
    }
    igPandoGetter(MEDIA_CLASS_IG, "carousel_media", "Ljava/util/List;")?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "mediaCarouselList", "Ljava/util/List;", MEDIA_CLASS_IG,
                "invoke-virtual { p0 }, $MEDIA_CLASS_IG->${g.name}()Ljava/util/List;",
            )
        }
    }
}

internal fun ensureUserBridges() {
    val state = igRunState()
    if (state.userBridgesHooked) return
    state.userBridgesHooked = true

    igPandoGetter(USER_CLASS_IG, "profile_pic_url", IG_IMAGE_URL)?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "userProfilePic", "Ljava/lang/Object;", USER_CLASS_IG,
                "invoke-virtual { p0 }, $USER_CLASS_IG->${g.name}()$IG_IMAGE_URL",
            )
        }
    }
    igPandoGetter(USER_CLASS_IG, "hd_profile_pic_url_info", IG_PROFILE_PIC_INFO)?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "userHdProfilePic", "Ljava/lang/Object;", USER_CLASS_IG,
                "invoke-virtual { p0 }, $USER_CLASS_IG->${g.name}()$IG_PROFILE_PIC_INFO",
            )
        }
    }
    igKeptInterfaceCall(IG_PROFILE_PIC_INFO, "getUrl", "Ljava/lang/String;")?.let { call ->
        igRewriteCheckedObjectBridge(MEDIA_CLASS, "profilePicInfoUrl", "Ljava/lang/String;", IG_PROFILE_PIC_INFO, call)
    }
    igKeptInterfaceCall(IG_IMAGE_URL, "getUrl", "Ljava/lang/String;")?.let { call ->
        igRewriteCheckedObjectBridge(MEDIA_CLASS, "imageUrlString", "Ljava/lang/String;", IG_IMAGE_URL, call)
    }
    igPandoGetter(USER_CLASS_IG, "username", "Ljava/lang/String;")?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "userUsername", "Ljava/lang/String;", USER_CLASS_IG,
                "invoke-virtual { p0 }, $USER_CLASS_IG->${g.name}()Ljava/lang/String;",
            )
        }
    }
    igPandoGetter(USER_CLASS_IG, "full_name", "Ljava/lang/String;")?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "userFullName", "Ljava/lang/String;", USER_CLASS_IG,
                "invoke-virtual { p0 }, $USER_CLASS_IG->${g.name}()Ljava/lang/String;",
            )
        }
    }
}

internal fun igFindReelItemMediaField(): FieldReference? {
    var storyCls: ClassDef? = null
    classDefForEach { cls ->
        if (storyCls == null && cls.igRedexOriginalName() == "ReelOptionsOverflowHelper") {
            storyCls = cls
        }
    }
    val fromBuilders = storyCls?.methods
        ?.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "[Ljava/lang/CharSequence;" }
        ?.flatMap { m ->
            m.implementation?.instructions?.mapNotNull { ins ->
                if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                ins.igFieldRef()?.takeIf { it.definingClass == IG_REEL_ITEM && it.type == MEDIA_CLASS_IG }
            }.orEmpty()
        }
        ?.distinctBy { it.toString() }
        ?.singleOrNull()
    if (fromBuilders != null) return fromBuilders
    val reelItemCls = classDefByOrNull(IG_REEL_ITEM) ?: return null
    return reelItemCls.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == MEDIA_CLASS_IG }
}

internal fun ensureStoryItemMediaBridge(): FieldReference? {
    val field = igFindReelItemMediaField() ?: return null
    val state = igRunState()
    if (!state.storyItemMediaHooked) {
        state.storyItemMediaHooked = true
        igMakeClassPublic(IG_REEL_ITEM)
        igMakeFieldPublic(field)
        igRewriteStaticStub(
            MEDIA_CLASS,
            "storyItemMedia",
            listOf("Ljava/lang/Object;"),
            "Ljava/lang/Object;",
            1,
            """
                instance-of v0, p0, $IG_REEL_ITEM
                if-eqz v0, :null_ret
                check-cast p0, $IG_REEL_ITEM
                iget-object v0, p0, $field
                return-object v0
                :null_ret
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
    return field
}

// ── Shared Batch B Hook Installers (Feed Items, Reels Pages, Paid/AI, Stories Tray) ─

internal const val IG_CLIPS_NETEGO = "Lcom/instagram/api/schemas/ClipsNetego;"
internal const val IG_REEL_RESPONSE_ITEM_INTF = "Lcom/instagram/model/reels/ReelResponseItemIntf;"
internal const val IG_REEL_RESPONSE_ITEM = "Lcom/instagram/model/reels/ReelResponseItem;"
internal const val IG_REEL_RESPONSE_CACHE = "Lcom/instagram/reels/store/responsecache/ReelResponseCache;"

internal fun ensurePaidPartnershipAndAiBridges() {
    val state = igRunState()
    if (state.paidAndAiBridgesHooked) return
    state.paidAndAiBridgesHooked = true

    igPandoGetter(MEDIA_CLASS_IG, "is_paid_partnership", "Ljava/lang/Boolean;")?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                NETWORK_FEED_CLASS, "mediaIsPaidPartnership", "Ljava/lang/Boolean;", MEDIA_CLASS_IG,
                "invoke-virtual { p0 }, $MEDIA_CLASS_IG->${g.name}()Ljava/lang/Boolean;",
            )
        }
    }
    igPandoGetter(MEDIA_CLASS_IG, "boosted_status", "Ljava/lang/String;")?.let { g ->
        if (igMakeMethodPublic(g)) {
            igRewriteCheckedObjectBridge(
                NETWORK_FEED_CLASS, "mediaBoostedStatus", "Ljava/lang/String;", MEDIA_CLASS_IG,
                "invoke-virtual { p0 }, $MEDIA_CLASS_IG->${g.name}()Ljava/lang/String;",
            )
        }
    }
    // AI label info: Media -> ai_label_info (interface) -> XDTAILabelInfo tree-backed getters
    val aiKey = "ai_label_info".hashCode()
    val aiGetter = classDefByOrNull(MEDIA_CLASS_IG)?.methods?.filter { m ->
        m.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType.startsWith("L") &&
            m.implementation?.instructions?.any { it.igLoadsLiteral(aiKey) } == true
    }?.singleOrNull()
    if (aiGetter != null && igMakeMethodPublic(aiGetter)) {
        val labelIfaceType = aiGetter.returnType
        val labelIface = classDefByOrNull(labelIfaceType)
        if (labelIface != null && AccessFlags.INTERFACE.isSet(labelIface.accessFlags)) {
            igRewriteCheckedObjectBridge(
                NETWORK_FEED_CLASS, "mediaAiLabelInfo", "Ljava/lang/Object;", MEDIA_CLASS_IG,
                "invoke-virtual { p0 }, $MEDIA_CLASS_IG->${aiGetter.name}()$labelIfaceType",
            )
            var treeCls: ClassDef? = null
            val readsHash = "should_read_attribution_label".hashCode()
            classDefForEach { cls ->
                if (treeCls != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                if (labelIfaceType !in cls.interfaces) return@classDefForEach
                val hasName = cls.methods.any { it.igLoadsString("XDTAILabelInfo") }
                val hasReads = cls.methods.any { m ->
                    m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/Boolean;" &&
                        m.implementation?.instructions?.any { it.igLoadsLiteral(readsHash) } == true
                }
                if (hasName && hasReads) treeCls = cls
            }
            treeCls?.let { tc ->
                igThroughInterface(labelIfaceType, tc.type, "should_read_attribution_label", "Ljava/lang/Boolean;")?.let { call ->
                    igRewriteCheckedObjectBridge(NETWORK_FEED_CLASS, "aiLabelReads", "Ljava/lang/Boolean;", labelIfaceType, call)
                }
                igThroughInterface(labelIfaceType, tc.type, "attribution_label_text", "Ljava/lang/String;")?.let { call ->
                    igRewriteCheckedObjectBridge(NETWORK_FEED_CLASS, "aiLabelText", "Ljava/lang/String;", labelIfaceType, call)
                }
            }
        }
    }
}

internal fun ensureParsedFeedItemFilterHook() {
    val state = igRunState()
    if (state.parsedFeedItemHooked) return
    state.parsedFeedItemHooked = true

    val parser = Fingerprint(
        returnType = "Ljava/lang/Object;",
        parameters = listOf("L"),
        strings = listOf("media_or_ad", "clips_netego"),
    ).methodOrNull ?: return

    val itemType = parser.instructions
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type }
        .distinct()
        .filter { t -> classDefByOrNull(t)?.fields?.any { it.type == IG_CLIPS_NETEGO } == true }
        .singleOrNull() ?: return

    val itemCls = classDefByOrNull(itemType) ?: return
    val helper = mutableClassDefBy(itemType).methods.singleOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == itemType && m.parameterTypes.size == 1 &&
            m.implementation?.instructions?.any { it.igMethodRef()?.name == "parseFromJsonParser" } == true
    } ?: return

    // 1) Media getter/field on FeedItem (IG 457 has 3 Media fields + 1 canonical ()Media getter)
    val mediaGetter = itemCls.methods.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == MEDIA_CLASS_IG
    }
    if (mediaGetter != null && igMakeMethodPublic(mediaGetter)) {
        igRewriteCheckedObjectBridge(
            NETWORK_FEED_CLASS, "feedItemMedia", "Ljava/lang/Object;", itemType,
            "invoke-virtual { p0 }, $itemType->${mediaGetter.name}()$MEDIA_CLASS_IG",
        )
    } else {
        val mediaField = itemCls.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == MEDIA_CLASS_IG }
        if (mediaField != null) {
            igMakeClassPublic(itemType)
            igMakeFieldPublic(mediaField)
            igRewriteStaticStub(
                NETWORK_FEED_CLASS, "feedItemMedia", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
                """
                    instance-of v0, p0, $itemType
                    if-eqz v0, :null_ret
                    check-cast p0, $itemType
                    iget-object v0, p0, $mediaField
                    return-object v0
                    :null_ret
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }
    }

    // 2) Enum kind field on FeedItem (holds INTENT_AWARE_AD_PIVOT / VIBES_IN_FEED_UNIT)
    val kindMarkers = setOf("INTENT_AWARE_AD_PIVOT", "STAND_ALONE_MULTI_AD_PIVOT", "VIBES_IN_FEED_UNIT")
    val kindField = itemCls.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull { f ->
        val ec = classDefByOrNull(f.type) ?: return@singleOrNull false
        if (ec.superclass != "Ljava/lang/Enum;") return@singleOrNull false
        val names = ec.methods.filter { it.name == "<clinit>" }.flatMap { cm ->
            cm.implementation?.instructions?.mapNotNull { it.igStringRef() }.orEmpty()
        }.toSet()
        kindMarkers.all { it in names }
    }
    if (kindField != null) {
        igMakeClassPublic(itemType)
        igMakeFieldPublic(kindField)
        igRewriteStaticStub(
            NETWORK_FEED_CLASS, "feedItemKindName", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 1,
            """
                instance-of v0, p0, $itemType
                if-eqz v0, :null_ret
                check-cast p0, $itemType
                iget-object v0, p0, $kindField
                if-eqz v0, :null_ret
                invoke-virtual { v0 }, Ljava/lang/Enum;->name()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :null_ret
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }

    // 3) Media "injected" ad-details getter
    val injectedHash = "injected".hashCode()
    val adGetter = classDefByOrNull(MEDIA_CLASS_IG)?.methods?.filter { m ->
        m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && m.returnType != "Ljava/lang/String;" &&
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.implementation?.instructions?.any { it.igLoadsLiteral(injectedHash) } == true
    }?.singleOrNull()
    if (adGetter != null && igMakeMethodPublic(adGetter)) {
        igRewriteStaticStub(
            NETWORK_FEED_CLASS, "mediaHasAdDetails", listOf("Ljava/lang/Object;"), "Z", 1,
            """
                instance-of v0, p0, $MEDIA_CLASS_IG
                if-eqz v0, :no_ad
                check-cast p0, $MEDIA_CLASS_IG
                invoke-virtual { p0 }, $MEDIA_CLASS_IG->${adGetter.name}()${adGetter.returnType}
                move-result-object v0
                if-eqz v0, :no_ad
                const/4 v0, 0x1
                return v0
                :no_ad
                const/4 v0, 0x0
                return v0
            """,
        )
    }

    helper.igHookReturnedObject(
        "$NETWORK_FEED_CLASS->filterParsedFeedItem(Ljava/lang/Object;)Ljava/lang/Object;",
        itemType,
    )
}

internal fun ensureReelsPageFilterHook() {
    val state = igRunState()
    if (state.reelsPageHooked) return
    state.reelsPageHooked = true

    fun Method.isStringPool(): Boolean =
        AccessFlags.STATIC.isSet(accessFlags) && returnType == "Ljava/lang/String;" &&
            parameterTypes.map(Any::toString) == listOf("I")

    // 1) Find Reels item converter loading "live_preview_"
    var converter: Method? = null
    classDefForEach { cls ->
        if (converter != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (!m.isStringPool() && m.igLoadsString("live_preview_")) {
                converter = m
                break
            }
        }
    }
    val conv = converter ?: return
    val itemType = conv.returnType
    val itemCls = classDefByOrNull(itemType) ?: return
    val mediaField = itemCls.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == MEDIA_CLASS_IG } ?: return

    // 2) Trace callers of converter to find the Reels page interface (UserSession)List
    fun callersOf(target: Method): List<Method> {
        val params = target.parameterTypes.map(Any::toString)
        val out = ArrayList<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val calls = m.implementation?.instructions?.any { ins ->
                    val r = ins.igMethodRef()
                    r != null && r.definingClass == target.definingClass && r.name == target.name &&
                        r.returnType == target.returnType && r.parameterTypes.map(Any::toString) == params
                } == true
                if (calls) out += m
            }
        }
        return out
    }
    fun Method.isPageGetter(): Boolean =
        implementation != null && !AccessFlags.STATIC.isSet(accessFlags) && !AccessFlags.ABSTRACT.isSet(accessFlags) &&
            returnType == "Ljava/util/List;" && parameterTypes.map(Any::toString) == listOf(USER_SESSION)

    val pages = LinkedHashSet<Method>()
    fun collectPages(target: Method, wrapped: Boolean) {
        for (caller in callersOf(target)) {
            val isStatic = AccessFlags.STATIC.isSet(caller.accessFlags)
            when {
                caller.isPageGetter() -> pages += caller
                isStatic && caller.returnType == "V" -> callersOf(caller).filter { it.isPageGetter() }.forEach(pages::add)
                isStatic && !wrapped && caller.returnType == itemType -> collectPages(caller, true)
            }
        }
    }
    collectPages(conv, false)
    val pageName = pages.map { it.name }.distinct().singleOrNull() ?: return

    fun declaringInterfaces(m: Method): Set<String> {
        val found = LinkedHashSet<String>()
        val params = m.parameterTypes.map(Any::toString)
        val seen = HashSet<String>()
        fun visit(t: String) {
            if (!seen.add(t)) return
            val c = classDefByOrNull(t) ?: return
            if (c.methods.any { it.name == m.name && it.returnType == m.returnType && it.parameterTypes.map(Any::toString) == params }) {
                found += t
            }
            c.interfaces.forEach(::visit)
        }
        var cur = classDefByOrNull(m.definingClass)
        while (cur != null) {
            cur.interfaces.forEach(::visit)
            cur = cur.superclass?.let { classDefByOrNull(it) }
        }
        return found
    }
    val pageInterface = pages.map(::declaringInterfaces).distinct().singleOrNull()?.singleOrNull() ?: return

    // 3) Find Reels viewer network callback loading "clips_delivery_prefetch"
    var callbackMethod: Method? = null
    classDefForEach { cls ->
        if (callbackMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (!m.isStringPool() && !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                m.parameterTypes.map(Any::toString) == listOf(pageInterface) &&
                m.igLoadsString("clips_delivery_prefetch")
            ) {
                callbackMethod = m
                break
            }
        }
    }
    val cb = callbackMethod ?: return
    val cbMut = mutableClassDefBy(cb.definingClass).methods.single {
        it.name == cb.name && it.returnType == cb.returnType &&
            it.parameterTypes.map(Any::toString) == cb.parameterTypes.map(Any::toString)
    }
    val code = cbMut.instructions.toList()
    val ifaceCalls = code.indices.filter { at ->
        val r = code[at].igMethodRef()
        code[at].opcode == Opcode.INVOKE_INTERFACE && r != null && r.definingClass == pageInterface &&
            r.returnType == "Ljava/util/List;" && r.parameterTypes.map(Any::toString) == listOf(USER_SESSION)
    }
    if (ifaceCalls.size != 2 || code[ifaceCalls[0]].igMethodRef()?.name != pageName) return
    val (pageCall, fallbackCall) = ifaceCalls
    val listReg0 = (code.getOrNull(pageCall + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction)?.registerA ?: return
    val listReg1 = (code.getOrNull(fallbackCall + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction)?.registerA ?: return
    if (listReg0 != listReg1 || listReg0 > 15) return
    val joinIdx = fallbackCall + 2
    if (joinIdx >= code.size) return

    // 4) Resolve moduleName String field on callback class (via AbstractPaginatingClipsItemsFetcher.maybeFetchInternal)
    val cbCls = classDefByOrNull(cb.definingClass) ?: return
    var moduleFieldName: String? = null
    var fetchMethod: Method? = null
    classDefForEach { cls ->
        if (fetchMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (!m.isStringPool() && m.igLoadsString("AbstractPaginatingClipsItemsFetcher.maybeFetchInternal")) {
                fetchMethod = m
                break
            }
        }
    }
    fetchMethod?.let { fm ->
        val fCode = fm.implementation?.instructions?.toList().orEmpty()
        val fTargets = fm.igJumpTargets()
        fun answeredBy(at: Int, reg: Int): String? {
            for (i in at - 1 downTo 1) {
                if (reg in fCode[i].igWrittenRegs()) {
                    if (fCode[i].opcode != Opcode.MOVE_RESULT_OBJECT) return null
                    val r = fCode[i - 1].igMethodRef() ?: return null
                    return r.name.takeIf { r.parameterTypes.isEmpty() && r.returnType == "Ljava/lang/String;" }
                }
                if (i in fTargets) return null
            }
            return null
        }
        fun namedSlots(at: Int): List<Int> {
            val r = fCode[at].igMethodRef() ?: return emptyList()
            val regs = fCode[at].igArgRegs()
            val pt = r.parameterTypes.map(Any::toString)
            val first = if (fCode[at].opcode == Opcode.INVOKE_STATIC || fCode[at].opcode == Opcode.INVOKE_STATIC_RANGE) 0 else 1
            return pt.indices.filter { idx ->
                val wordOff = first + pt.take(idx).sumOf { if (it == "J" || it == "D") 2 else 1 }
                pt[idx] == "Ljava/lang/String;" && regs.getOrNull(wordOff)?.let { answeredBy(at, it) } == "getModuleName"
            }
        }
        val directMade = fCode.indices.filter { at ->
            val r = fCode[at].igMethodRef()
            (fCode[at].opcode == Opcode.INVOKE_DIRECT || fCode[at].opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                r != null && r.definingClass == cb.definingClass && r.name == "<init>"
        }
        val providerCalls = fCode.indices.filter { at ->
            val r = fCode[at].igMethodRef()
            r != null && r.returnType == cb.definingClass && r.name != "<init>"
        }
        val ctorSlots = ArrayList<Pair<List<String>, Int>>()
        for (at in directMade) {
            val s = namedSlots(at).singleOrNull() ?: continue
            ctorSlots += fCode[at].igMethodRef()!!.parameterTypes.map(Any::toString) to s
        }
        for (at in providerCalls) {
            val provRef = fCode[at].igMethodRef()!!
            val s = namedSlots(at).singleOrNull() ?: continue
            val provM = classDefByOrNull(provRef.definingClass)?.methods?.singleOrNull { m ->
                m.name == provRef.name && m.returnType == provRef.returnType &&
                    m.parameterTypes.map(Any::toString) == provRef.parameterTypes.map(Any::toString)
            } ?: continue
            val held = provM.igParamVReg(s)
            val pCode = provM.implementation?.instructions?.toList() ?: continue
            val pTargets = provM.igJumpTargets()
            fun movedFrom(pos: Int, reg: Int): Int? {
                var cur = reg
                for (j in pos - 1 downTo 0) {
                    val ins = pCode[j]
                    if (cur in ins.igWrittenRegs()) {
                        if (ins.opcode != Opcode.MOVE_OBJECT && ins.opcode != Opcode.MOVE_OBJECT_FROM16 && ins.opcode != Opcode.MOVE_OBJECT_16) {
                            return null
                        }
                        cur = (ins as TwoRegisterInstruction).registerB
                    }
                    if (j in pTargets) return null
                }
                return cur
            }
            for (pAt in pCode.indices) {
                val r = pCode[pAt].igMethodRef() ?: continue
                if ((pCode[pAt].opcode == Opcode.INVOKE_DIRECT || pCode[pAt].opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    r.definingClass == cb.definingClass && r.name == "<init>"
                ) {
                    val pt = r.parameterTypes.map(Any::toString)
                    val regs = pCode[pAt].igArgRegs()
                    val fed = pt.indices.filter { idx ->
                        val off = 1 + pt.take(idx).sumOf { if (it == "J" || it == "D") 2 else 1 }
                        pt[idx] == "Ljava/lang/String;" && regs.getOrNull(off)?.let { movedFrom(pAt, it) } == held
                    }.singleOrNull() ?: continue
                    ctorSlots += pt to fed
                }
            }
        }
        val slotPair = ctorSlots.distinct().singleOrNull()
        if (slotPair != null) {
            val ctor = cbCls.methods.singleOrNull {
                it.name == "<init>" && it.parameterTypes.map(Any::toString) == slotPair.first
            }
            if (ctor != null) {
                val heldReg = ctor.igParamVReg(slotPair.second)
                val cBody = ctor.implementation?.instructions?.toList().orEmpty()
                moduleFieldName = cBody.mapNotNull { ins ->
                    if (ins.opcode == Opcode.IPUT_OBJECT && (ins as TwoRegisterInstruction).registerA == heldReg) {
                        ins.igFieldRef()?.takeIf { it.definingClass == cb.definingClass && it.type == "Ljava/lang/String;" }?.name
                    } else null
                }.distinct().singleOrNull()
            }
        }
    }

    // 5) Populate reelsItemMedia(Object) stub and hook Reels page join
    igMakeClassPublic(itemType)
    igMakeFieldPublic(mediaField)
    igRewriteStaticStub(
        NETWORK_FEED_CLASS, "reelsItemMedia", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
        """
            instance-of v0, p0, $itemType
            if-eqz v0, :null_ret
            check-cast p0, $itemType
            iget-object v0, p0, $mediaField
            return-object v0
            :null_ret
            const/4 v0, 0x0
            return-object v0
        """,
    )

    val selfReg = cbMut.igLocalCount()
    val pageJoinVerified = code.getOrNull(pageCall + 2)?.let { ins ->
        ins is OffsetInstruction && code.igBranchTarget(pageCall + 2) == joinIdx
    } == true

    // Verify selfReg (p0) is never clobbered on any CFG path reaching siteIdx
    fun isRegReachableClobber(siteIdx: Int, reg: Int): Boolean = try {
        val flow = ControlFlow.of(cbMut)
        val reached = BooleanArray(code.size)
        val q = ArrayDeque<Int>()
        code.indices.filter { reg in code[it].igWrittenRegs() }.forEach {
            q += flow.normal[it] + flow.exceptional[it]
        }
        while (q.isNotEmpty()) {
            val next = q.removeFirst()
            if (next in reached.indices && !reached[next]) {
                reached[next] = true
                q += flow.normal[next] + flow.exceptional[next]
            }
        }
        siteIdx !in reached.indices || reached[siteIdx]
    } catch (_: Throwable) {
        true
    }

    fun buildFilterSmali(siteIdx: Int, listReg: Int): String? {
        val scratch = igFindFreeLocalsAt(cbMut, siteIdx, 1, except = listOf(listReg, selfReg))?.singleOrNull() ?: return null
        val loadModule = if (moduleFieldName != null && !isRegReachableClobber(siteIdx, selfReg)) {
            """
                move-object/from16 v$scratch, v$selfReg
                iget-object v$scratch, v$scratch, ${cb.definingClass}->$moduleFieldName:Ljava/lang/String;
            """.trimIndent()
        } else {
            "const/4 v$scratch, 0x0"
        }
        return """
            $loadModule
            invoke-static { v$listReg, v$scratch }, $NETWORK_FEED_CLASS->filterReelsPage(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;
            move-result-object v$listReg
        """.trimIndent()
    }

    if (pageJoinVerified) {
        val smali = buildFilterSmali(joinIdx, listReg0) ?: return
        cbMut.igAddInstructionsAtControlFlowLabel(joinIdx, smali)
    } else {
        // Fallback: hook both pageCall + 2 and fallbackCall + 2 independently (highest index first)
        val sites = listOf(pageCall + 2 to listReg0, fallbackCall + 2 to listReg1)
            .filter { (idx, _) -> idx < code.size }
            .sortedByDescending { it.first }
        for ((idx, lReg) in sites) {
            val smali = buildFilterSmali(idx, lReg) ?: continue
            cbMut.addInstructions(idx, smali)
        }
    }
}

internal fun ensureStoriesTrayCacheAndParserHook() {
    val state = igRunState()
    if (state.storiesTrayHooked) return
    state.storiesTrayHooked = true

    fun Method.isStringPool(): Boolean =
        AccessFlags.STATIC.isSet(accessFlags) && returnType == "Ljava/lang/String;" &&
            parameterTypes.map(Any::toString) == listOf("I")

    // 1) MainFeedStoryTrayBinderGroup.buildRowViewTypes -> early return-void when HIDE_STORIES_TRAY
    Fingerprint(
        returnType = "V",
        strings = listOf("MainFeedStoryTrayBinderGroup.buildRowViewTypes"),
    ).methodOrNull?.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldHideStoriesTray")

    // 2) Floating stories tray overlay ("floating_tray_overlay_container" + "show_tray_fail_reason")
    var floatingShow: Method? = null
    val floatParams = listOf("Landroid/view/View;", "Landroid/view/View;", "Ljava/lang/String;", "I")
    classDefForEach { cls ->
        if (floatingShow != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (!m.isStringPool() && !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                m.parameterTypes.map(Any::toString) == floatParams &&
                m.igLoadsString("floating_tray_overlay_container") && m.igLoadsString("show_tray_fail_reason")
            ) {
                floatingShow = m
                break
            }
        }
    }
    floatingShow?.let { fs ->
        mutableClassDefBy(fs.definingClass).methods.single {
            it.name == fs.name && it.returnType == fs.returnType &&
                it.parameterTypes.map(Any::toString) == fs.parameterTypes.map(Any::toString)
        }.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldHideStoriesTray")
    }

    // 3) Stories tray JSON parser ("tray", "story_ranking_token", "remaining_reel_ids_to_fetch")
    var trayParser: Method? = null
    classDefForEach { cls ->
        if (trayParser != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.name == "unsafeParseFromJson" && m.igLoadsString("tray") &&
                m.igLoadsString("story_ranking_token") && m.igLoadsString("remaining_reel_ids_to_fetch")
            ) {
                trayParser = m
                break
            }
        }
    }
    trayParser?.let { tp ->
        val mutTp = mutableClassDefBy(tp.definingClass).methods.single {
            it.name == tp.name && it.returnType == tp.returnType &&
                it.parameterTypes.map(Any::toString) == tp.parameterTypes.map(Any::toString)
        }
        val code = mutTp.instructions.toList()
        val trayKeyIdx = code.indices.firstOrNull { igStringLoadedAt(code, it) == "tray" } ?: -1
        val trayNextKey = if (trayKeyIdx >= 0) (trayKeyIdx + 1 until code.size).firstOrNull { igStringLoadedAt(code, it) != null } ?: code.size else -1
        val itemReadIdx = if (trayKeyIdx >= 0) {
            (trayKeyIdx + 1 until trayNextKey).singleOrNull { code[it].igMethodRef()?.name == "parseFromJsonParser" }
        } else null
        val itemResIdx = if (itemReadIdx != null && code.getOrNull(itemReadIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            code.getOrNull(itemReadIdx + 2)?.opcode == Opcode.IF_EQZ
        ) itemReadIdx + 1 else null
        val itemType = itemReadIdx?.let { code[it].igMethodRef()?.returnType }

        // Wire trayItemKindName(Object) from ReelResponseItem enum field naming SUGGESTED_USER_REEL
        val reelRespCls = classDefByOrNull(IG_REEL_RESPONSE_ITEM)
        val kindField = reelRespCls?.fields?.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }?.singleOrNull { f ->
            val ec = classDefByOrNull(f.type) ?: return@singleOrNull false
            if (ec.superclass != "Ljava/lang/Enum;") return@singleOrNull false
            val names = ec.methods.filter { it.name == "<clinit>" }.flatMap { cm ->
                cm.implementation?.instructions?.mapNotNull { it.igStringRef() }.orEmpty()
            }.toSet()
            "SUGGESTED_USER" in names && "SUGGESTED_USER_REEL" in names && "SUGGESTED_CREATOR_REEL" in names
        }
        if (kindField != null) {
            igMakeClassPublic(IG_REEL_RESPONSE_ITEM)
            igMakeFieldPublic(kindField)
            igRewriteStaticStub(
                NETWORK_FEED_CLASS, "trayItemKindName", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 1,
                """
                    instance-of v0, p0, $IG_REEL_RESPONSE_ITEM
                    if-eqz v0, :null_ret
                    check-cast p0, $IG_REEL_RESPONSE_ITEM
                    iget-object v0, p0, $kindField
                    if-eqz v0, :null_ret
                    invoke-virtual { v0 }, Ljava/lang/Enum;->name()Ljava/lang/String;
                    move-result-object v0
                    return-object v0
                    :null_ret
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }

        val remKeyIdx = code.indices.firstOrNull { igStringLoadedAt(code, it) == "remaining_reel_ids_to_fetch" } ?: -1
        val remNextKey = if (remKeyIdx >= 0) (remKeyIdx + 1 until code.size).firstOrNull { igStringLoadedAt(code, it) != null } ?: code.size else -1
        val remReadIdx = if (remKeyIdx >= 0) {
            (remKeyIdx + 1 until remNextKey).singleOrNull { code[it].igMethodRef()?.returnType == "Ljava/util/ArrayList;" }
        } else null
        val remResIdx = if (remReadIdx != null && code.getOrNull(remReadIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) remReadIdx + 1 else null

        val parserHooks = listOfNotNull(
            itemResIdx?.let { idx ->
                val reg = (code[idx] as OneRegisterInstruction).registerA
                if (reg >= 256) return@let null
                val castLine = if (itemType != null && itemType != "Ljava/lang/Object;") "\ncheck-cast v$reg, $itemType" else ""
                idx to """
                    invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->filterStoriesTrayItem(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg$castLine
                """.trimIndent()
            },
            remResIdx?.let { idx ->
                val reg = (code[idx] as OneRegisterInstruction).registerA
                if (reg >= 256) return@let null
                idx to """
                    invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->filterStoriesTrayRemaining(Ljava/util/ArrayList;)Ljava/util/ArrayList;
                    move-result-object v$reg
                """.trimIndent()
            },
        ).sortedByDescending { it.first }
        for ((idx, smali) in parserHooks) {
            mutTp.addInstructions(idx + 1, smali)
        }
    }

    // 4) ReelResponseCache.get (stored tray cache on cold start)
    val cacheCls = classDefByOrNull(IG_REEL_RESPONSE_CACHE)
    val cacheRead = cacheCls?.methods?.singleOrNull { it.igLoadsString("ReelResponseCache.get") }
    if (cacheCls != null && cacheRead != null) {
        val entryType = cacheCls.methods.flatMap { m ->
            m.implementation?.instructions?.mapNotNull { ins ->
                ins.igMethodRef()?.takeIf {
                    it.name == "<init>" && it.parameterTypes.map(Any::toString) == listOf(IG_REEL_RESPONSE_ITEM, "J")
                }?.definingClass
            }.orEmpty()
        }.distinct().singleOrNull()
        val entryItemField = entryType?.let { et ->
            classDefByOrNull(et)?.fields?.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == IG_REEL_RESPONSE_ITEM }
        }
        if (entryType != null && entryItemField != null) {
            igMakeClassPublic(entryType)
            igMakeFieldPublic(entryItemField)
            igRewriteStaticStub(
                NETWORK_FEED_CLASS, "trayCacheEntryItem", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
                """
                    instance-of v0, p0, $entryType
                    if-eqz v0, :null_ret
                    check-cast p0, $entryType
                    iget-object v0, p0, $entryItemField
                    return-object v0
                    :null_ret
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
            val mutRead = mutableClassDefBy(IG_REEL_RESPONSE_CACHE).methods.single {
                it.name == cacheRead.name && it.returnType == cacheRead.returnType &&
                    it.parameterTypes.map(Any::toString) == cacheRead.parameterTypes.map(Any::toString)
            }
            val rCode = mutRead.instructions.toList()
            val castIdx = rCode.indices.singleOrNull { at ->
                rCode[at].opcode == Opcode.CHECK_CAST &&
                    ((rCode[at] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type == "Ljava/util/List;"
            }
            if (castIdx != null && (castIdx + 1) !in mutRead.igJumpTargets()) {
                val listReg = (rCode[castIdx] as OneRegisterInstruction).registerA
                mutRead.addInstructions(
                    castIdx + 1,
                    """
                        invoke-static/range { v$listReg .. v$listReg }, $NETWORK_FEED_CLASS->filterStoredStoriesTray(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$listReg
                    """.trimIndent(),
                )
            }
        }
    }
}

// ── Core Application Lifecycle & ComponentFactory Cold-Start Bypass ──────────

internal fun ensureComponentFactoryBypassed() {
    val state = igRunState()
    if (state.factoryHooked) return
    val cls = mutableClassDefByOrNull(COMPONENT_FACTORY_CLASS) ?: return
    val method = cls.methods.firstOrNull {
        it.name == "instantiateActivity" &&
            it.parameterTypes.map(Any::toString) == listOf(
                "Ljava/lang/ClassLoader;",
                "Ljava/lang/String;",
                "Landroid/content/Intent;",
            )
    } ?: return
    if (method.igLocalCount() < 1) {
        // Fallback: safe range check requires >= 1 local; Ig4aAppComponentFactory.instantiateActivity has ample locals.
        return
    }
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p1 .. p3 }, $RUNTIME_CLASS->tryInstantiateExtensionActivity(Ljava/lang/ClassLoader;Ljava/lang/String;Landroid/content/Intent;)Landroid/app/Activity;
            move-result-object v0
            if-eqz v0, :ig_orig_factory
            return-object v0
        """.trimIndent(),
        ExternalLabel("ig_orig_factory", method.getInstruction(0)),
    )
    state.factoryHooked = true
}

internal fun ensureInstagramLifecycleHooked(): MutableMethod {
    val state = igRunState()
    state.appOnCreateMethod?.let { return it }

    ensureComponentFactoryBypassed()

    val appClass = mutableClassDefByOrNull(APP_CLASS)
        ?: throw PatchException("Instagram: $APP_CLASS not found in APK DEX.")

    // Hook attachBaseContext(Context) BEFORE DexStore/mprotectExecCode runs so getAppContext() is non-null on cold start
    val attachBase = appClass.methods.firstOrNull {
        it.name == "attachBaseContext" &&
            it.parameterTypes.map(Any::toString) == listOf("Landroid/content/Context;") &&
            it.returnType == "V"
    }
    if (attachBase != null) {
        attachBase.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->onAttachBaseContext(Landroid/content/Context;)V",
        )
    } else {
        val superType = appClass.superclass ?: "Landroid/app/Application;"
        val synthAttach = ImmutableMethod(
            appClass.type,
            "attachBaseContext",
            listOf(com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Landroid/content/Context;", null, null)),
            "V",
            AccessFlags.PROTECTED.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        synthAttach.addInstructions(
            0,
            """
                invoke-static { p1 }, $RUNTIME_CLASS->onAttachBaseContext(Landroid/content/Context;)V
                invoke-super { p0, p1 }, $superType->attachBaseContext(Landroid/content/Context;)V
                return-void
            """.trimIndent(),
        )
        appClass.methods.add(synthAttach)
    }

    var onCreate = appClass.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    if (onCreate == null) {
        val superType = appClass.superclass ?: "Landroid/app/Application;"
        val synth = ImmutableMethod(
            appClass.type,
            "onCreate",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable()
        synth.addInstructions(
            0,
            """
                invoke-super { p0 }, $superType->onCreate()V
                invoke-static { p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V
                return-void
            """.trimIndent(),
        )
        appClass.methods.add(synth)
        onCreate = synth
    } else {
        val code = onCreate.instructions.toList()
        val superIdx = code.indexOfFirst {
            (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                it.igMethodRef()?.name == "onCreate"
        }
        val injectIdx = if (superIdx >= 0) superIdx + 1 else 0
        onCreate.addInstructions(
            injectIdx,
            "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )
    }

    state.lifecycleHooked = true
    state.appOnCreateMethod = onCreate
    return onCreate
}

internal fun markInstagramFeatureApplied(featureId: String) {
    val state = igRunState()
    if (!state.markedFeatures.add(featureId)) return
    val onCreate = ensureInstagramLifecycleHooked()
    val reg = if (onCreate.igLocalCount() >= 1) "v0" else throw PatchException("InstagramAppShell.onCreate lacks local v0")
    onCreate.addInstructions(
        0,
        """
            const-string $reg, "$featureId"
            invoke-static { $reg }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applyInstagramDefault(key: String, value: String) {
    val state = igRunState()
    val pair = "$key=$value"
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = ensureInstagramLifecycleHooked()
    if (onCreate.igLocalCount() < 1) {
        throw PatchException("InstagramAppShell.onCreate lacks local v0 for applyInstagramDefault")
    }
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$pair"
            invoke-static { v0 }, $SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// ── Reusable Register-Safe Bytecode Injection Primitives ─────────────────────

internal fun MutableMethod.igReturnVoidIf(helperClass: String, predicateMethod: String) {
    if (igLocalCount() < 1) return
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $helperClass->$predicateMethod()Z
            move-result v0
            if-eqz v0, :ig_continue
            return-void
        """.trimIndent(),
        ExternalLabel("ig_continue", getInstruction(0)),
    )
}

internal fun MutableMethod.igReturnFalseIf(helperClass: String, predicateMethod: String) {
    if (igLocalCount() < 1) return
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $helperClass->$predicateMethod()Z
            move-result v0
            if-eqz v0, :ig_continue
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("ig_continue", getInstruction(0)),
    )
}

internal fun MutableMethod.igReturnNullIf(helperClass: String, predicateMethod: String) {
    if (igLocalCount() < 1) return
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $helperClass->$predicateMethod()Z
            move-result v0
            if-eqz v0, :ig_continue
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("ig_continue", getInstruction(0)),
    )
}

internal fun MutableMethod.igReturnStringIf(helperClass: String, predicateMethod: String, value: String) {
    if (igLocalCount() < 1) return
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $helperClass->$predicateMethod()Z
            move-result v0
            if-eqz v0, :ig_continue
            const-string v0, "$value"
            return-object v0
        """.trimIndent(),
        ExternalLabel("ig_continue", getInstruction(0)),
    )
}

/**
 * Branch-safe return-object interception: replaces RETURN_OBJECT at index i so branches jumping
 * directly to i execute the hook before returning.
 */
internal fun MutableMethod.igHookReturnedObject(helperCall: String, castType: String? = null) {
    val code = instructions.toList()
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed()
    for (idx in returns) {
        val reg = (code[idx] as OneRegisterInstruction).registerA
        val cast = if (castType != null) "\ncheck-cast v$reg, $castType" else ""
        replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $helperCall")
        addInstructions(
            idx + 1,
            """
                move-result-object v$reg$cast
                return-object v$reg
            """.trimIndent(),
        )
    }
}

// ── Shared Idempotent Subsystem Hook Installers (Zero Double-Hooking!) ───────

internal fun ensureTigonNetworkBlockedHook() {
    val state = igRunState()
    if (state.tigonHooked) return
    val method = Fingerprint(
        definingClass = TIGON_SERVICE_LAYER,
        custom = { m, _ ->
            m.name.startsWith("startRequest") &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.IGET_OBJECT && it.igFieldRef()?.type == "Ljava/net/URI;"
                } == true
        },
    ).method
    val uriLoad = method.instructions.first {
        it.opcode == Opcode.IGET_OBJECT && it.igFieldRef()?.type == "Ljava/net/URI;"
    }
    val reg = (uriLoad as OneRegisterInstruction).registerA
    method.addInstructions(
        uriLoad.location.index + 1,
        "invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->throwIfBlocked(Ljava/net/URI;)V",
    )
    state.tigonHooked = true
}

internal fun ensureFeedItemJsonFilterHook() {
    val state = igRunState()
    if (state.feedItemParserHooked) return

    val feedMethod = Fingerprint(
        strings = listOf("media_or_ad", "clips_netego", "stories_netego", "ad4ad"),
        custom = { m, _ -> m.name.lowercase().contains("parsefromjson") },
    ).method

    val insns = feedMethod.instructions.toList()
    // Issue #15 fix: Locate the ACTUAL JSON field-name String register at the top of the parser loop.
    // Never blindly take the last MOVE_RESULT_OBJECT before "clips_netego" — on 457+ sparse-switch
    // parsers that lands on a non-String parseFromJsonParser() Object return and triggers ART VerifyError.
    var keyLoadIdx = -1
    var keyReg = -1

    // Path A: Modern sparse-switch / String.hashCode() JSON field-name loop (457+).
    val hashIdx = insns.indices.firstOrNull { i ->
        val r = insns[i].igMethodRef()
        (insns[i].opcode == Opcode.INVOKE_VIRTUAL || insns[i].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            r?.definingClass == "Ljava/lang/String;" && r.name == "hashCode" && r.parameterTypes.isEmpty()
    }
    if (hashIdx != null) {
        val hReg = insns[hashIdx].igArgRegs().firstOrNull() ?: -1
        if (hReg in 0..255) {
            val found = (hashIdx - 1 downTo 1).firstOrNull { j ->
                insns[j].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    (insns[j] as OneRegisterInstruction).registerA == hReg &&
                    insns[j - 1].igMethodRef()?.returnType == "Ljava/lang/String;"
            }
            if (found != null) {
                keyLoadIdx = found
                keyReg = hReg
            }
        }
    }

    // Path B: Legacy linear if-else String.equals(Object) chain without String.hashCode().
    if (keyLoadIdx < 0) {
        val firstKeyAnchor = insns.firstOrNull {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                it.igStringRef() in setOf("media_or_ad", "clips_netego", "stories_netego", "ad4ad")
        }?.location?.index
        if (firstKeyAnchor != null) {
            val constReg = (insns[firstKeyAnchor] as OneRegisterInstruction).registerA
            val eqIdx = (firstKeyAnchor + 1 until minOf(insns.size, firstKeyAnchor + 8)).firstOrNull { j ->
                val r = insns[j].igMethodRef()
                r?.definingClass == "Ljava/lang/String;" && r.name == "equals" && r.parameterTypes.size == 1
            }
            val eqArgs = eqIdx?.let { insns[it].igArgRegs() }.orEmpty()
            val candidateReg = eqArgs.firstOrNull { it != constReg } ?: -1
            if (candidateReg in 0..255) {
                val found = (firstKeyAnchor - 1 downTo 1).firstOrNull { j ->
                    insns[j].opcode == Opcode.MOVE_RESULT_OBJECT &&
                        (insns[j] as OneRegisterInstruction).registerA == candidateReg &&
                        insns[j - 1].igMethodRef()?.returnType == "Ljava/lang/String;"
                }
                if (found != null) {
                    keyLoadIdx = found
                    keyReg = candidateReg
                }
            }
        }
    }

    if (keyLoadIdx < 0 || keyReg !in 0..255) return

    feedMethod.addInstructions(
        keyLoadIdx + 1,
        """
            invoke-static/range { v$keyReg .. v$keyReg }, $NETWORK_FEED_CLASS->replaceFeedItemType(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$keyReg
        """.trimIndent(),
    )

    // Filter wrapped Media returns (walk backwards)
    val postInsns = feedMethod.instructions.toList()
    postInsns.indices
        .filter { i ->
            val ref = postInsns[i].igMethodRef()
            postInsns[i].opcode == Opcode.INVOKE_STATIC && ref?.returnType == MEDIA_CLASS_IG &&
                postInsns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }
        .reversed()
        .forEach { i ->
            val moveIdx = i + 1
            val reg = (postInsns[moveIdx] as OneRegisterInstruction).registerA
            feedMethod.addInstructions(
                moveIdx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->filterFeedMedia(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                    check-cast v$reg, $MEDIA_CLASS_IG
                """.trimIndent(),
            )
        }

    state.feedItemParserHooked = true
    ensureMediaFieldParserHook()
}

internal fun ensureMediaFieldParserHook() {
    val state = igRunState()
    if (state.mediaParserHooked) return

    fun Instruction.isStringHash(): Boolean {
        val ref = igMethodRef() ?: return false
        return (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            ref.definingClass == "Ljava/lang/String;" && ref.name == "hashCode"
    }

    fun Instruction.isMediaFieldDispatch(): Boolean {
        if (opcode != Opcode.INVOKE_STATIC) return false
        val ref = igMethodRef() ?: return false
        return ref.returnType == "V" && ref.parameterTypes.size == 3 &&
            ref.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            ref.parameterTypes[2].toString() == "Ljava/util/Map;"
    }

    fun Instruction.isMediaCodecCall(wrapper: Method): Boolean {
        if (opcode != Opcode.INVOKE_VIRTUAL) return false
        val ref = igMethodRef() ?: return false
        val p0 = wrapper.parameterTypes.firstOrNull()?.toString() ?: return false
        return ref.parameterTypes.map { it.toString() } == listOf(InstagramConstants.USER_SESSION, p0, "Z") &&
            ref.returnType.startsWith("L")
    }

    fun MutableMethod.hookHash() {
        val list = instructions.toList()
        val hash = list.firstOrNull { it.isStringHash() } ?: return
        val keyReg = when (hash) {
            is FiveRegisterInstruction -> hash.registerC
            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> hash.startRegister
            else -> return
        }
        val keyLoad = list.take(hash.location.index).lastOrNull {
            it.opcode == Opcode.MOVE_RESULT_OBJECT && (it as OneRegisterInstruction).registerA == keyReg
        } ?: return
        addInstructions(
            keyLoad.location.index + 1,
            "invoke-static/range { v$keyReg .. v$keyReg }, $NETWORK_FEED_CLASS->onMediaField(Ljava/lang/String;)V",
        )
    }

    val legacy = Fingerprint(
        returnType = MEDIA_CLASS_IG,
        strings = listOf("Media:null_pointer_exception", "Media:array_out_of_bounds_exception"),
        custom = { m, _ -> m.implementation?.instructions?.any { it.isMediaFieldDispatch() } == true },
    ).methodOrNull

    val wrapper = if (legacy == null) Fingerprint(
        returnType = MEDIA_CLASS_IG,
        strings = listOf("Media:null_pointer_exception", "Media:array_out_of_bounds_exception"),
        custom = { m, _ -> m.implementation?.instructions?.any { it.isMediaCodecCall(m) } == true },
    ).methodOrNull else null

    val inline = if (legacy == null && wrapper == null) Fingerprint(
        returnType = MEDIA_CLASS_IG,
        strings = listOf("Media:null_pointer_exception", "Media:array_out_of_bounds_exception"),
        custom = { m, _ ->
            m.parameterTypes.size == 2 && m.parameterTypes[1].toString() == "Z" &&
                m.implementation?.instructions?.any { it.isStringHash() } == true
        },
    ).methodOrNull else null

    when {
        legacy != null -> {
            val dispatch = legacy.instructions.first { it.isMediaFieldDispatch() }
            val reg = (dispatch as FiveRegisterInstruction).registerD
            legacy.addInstructions(
                dispatch.location.index,
                "invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->onMediaField(Ljava/lang/String;)V",
            )
            legacy.addInstructions(0, "invoke-static { }, $NETWORK_FEED_CLASS->onMediaParseStart()V")
            legacy.igHookReturnedObject(
                "$NETWORK_FEED_CLASS->onMediaParseEnd(Ljava/lang/Object;)Ljava/lang/Object;",
                MEDIA_CLASS_IG,
            )
        }
        wrapper != null -> {
            val ref = wrapper.instructions.first { it.isMediaCodecCall(wrapper) }.igMethodRef()!!
            Fingerprint(
                definingClass = ref.definingClass,
                name = ref.name,
                parameters = ref.parameterTypes.map { it.toString() },
                returnType = ref.returnType,
            ).method.hookHash()
            Fingerprint(
                definingClass = ref.definingClass,
                name = "unsafeParseFromJson",
            ).methodOrNull?.hookHash()
            wrapper.addInstructions(0, "invoke-static { }, $NETWORK_FEED_CLASS->onMediaParseStart()V")
            wrapper.igHookReturnedObject(
                "$NETWORK_FEED_CLASS->onMediaParseEnd(Ljava/lang/Object;)Ljava/lang/Object;",
                MEDIA_CLASS_IG,
            )
        }
        inline != null -> {
            inline.hookHash()
            inline.addInstructions(0, "invoke-static { }, $NETWORK_FEED_CLASS->onMediaParseStart()V")
            inline.igHookReturnedObject(
                "$NETWORK_FEED_CLASS->onMediaParseEnd(Ljava/lang/Object;)Ljava/lang/Object;",
                MEDIA_CLASS_IG,
            )
        }
    }
    state.mediaParserHooked = true
}

internal fun ensureQuickPromotionFilterHook() {
    val state = igRunState()
    if (state.quickPromotionHooked) return
    val qpMethod = Fingerprint(
        custom = { m, _ ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType.startsWith("L") &&
                m.parameterTypes.size == 2 &&
                listOf(
                    "fixed_banner_ig",
                    "social_context_condensed_megaphone_ig",
                    "inline_editing_standard_megaphone_ig",
                ).all { tok -> m.igDirectStrings().any { it.endsWith(tok) } }
        },
    ).methodOrNull
    if (qpMethod != null && qpMethod.igLocalCount() >= 1 && qpMethod.parameterTypes[1].toString().startsWith("L")) {
        val promoP = qpMethod.igParamPReg(1)
        qpMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p$promoP .. p$promoP }, $NETWORK_FEED_CLASS->shouldDropQuickPromotion(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :ig_build_qp
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("ig_build_qp", qpMethod.getInstruction(0)),
        )
    }
    state.quickPromotionHooked = true
}

internal fun ensurePandoBooleanHook() {
    val state = igRunState()
    if (state.pandoBoolHooked) return
    val cls = mutableClassDefByOrNull(LIVE_TREE_JNI)
    val method = cls?.methods?.firstOrNull {
        it.name == "getOptionalBooleanValueByHashCode" &&
            it.parameterTypes.map(Any::toString) == listOf("I") &&
            it.returnType == "Ljava/lang/Boolean;" &&
            it.implementation != null
    }
    if (method != null) {
        val code = method.instructions.toList()
        val p1Reg = method.igParamVReg(0)
        val p1Clobbered = code.any { ins ->
            ins.opcode.setsRegister() && ins is OneRegisterInstruction &&
                (ins.registerA == p1Reg || (ins.opcode.setsWideRegister() && ins.registerA + 1 == p1Reg))
        }
        if (!p1Clobbered && p1Reg < 16) {
            val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed()
            for (idx in returns) {
                val retReg = (code[idx] as OneRegisterInstruction).registerA
                if (retReg < 16 && retReg != p1Reg) {
                    method.replaceInstruction(
                        idx,
                        "invoke-static { v$p1Reg, v$retReg }, $NETWORK_FEED_CLASS->filterPandoBoolean(ILjava/lang/Boolean;)Ljava/lang/Boolean;",
                    )
                    method.addInstructions(
                        idx + 1,
                        """
                            move-result-object v$retReg
                            return-object v$retReg
                        """.trimIndent(),
                    )
                }
            }
        }
    }
    state.pandoBoolHooked = true
}

internal fun ensureShareLinksHook() {
    val state = igRunState()
    if (state.shareLinksHooked) return

    val clipboardRedirects = mapOf(
        "Landroid/content/ClipData;->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;"
            to "$PRIVACY_DM_CLASS->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;",
        "Landroid/text/ClipboardManager;->setText(Ljava/lang/CharSequence;)V"
            to "$PRIVACY_DM_CLASS->setClipboardText(Landroid/text/ClipboardManager;Ljava/lang/CharSequence;)V",
        "Landroid/content/ClipboardManager;->setText(Ljava/lang/CharSequence;)V"
            to "$PRIVACY_DM_CLASS->setClipboardTextCompat(Landroid/content/ClipboardManager;Ljava/lang/CharSequence;)V",
        "Landroid/content/ClipboardManager;->setPrimaryClip(Landroid/content/ClipData;)V"
            to "$PRIVACY_DM_CLASS->setPrimaryClip(Landroid/content/ClipboardManager;Landroid/content/ClipData;)V",
        "Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;"
            to "$PRIVACY_DM_CLASS->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;",
        "Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;Landroid/content/IntentSender;)Landroid/content/Intent;"
            to "$PRIVACY_DM_CLASS->createChooserWithSender(Landroid/content/Intent;Ljava/lang/CharSequence;Landroid/content/IntentSender;)Landroid/content/Intent;",
    )

    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hasTarget = classDef.methods.any { m ->
            m.implementation?.instructions?.any { it.igMethodRef()?.toString() in clipboardRedirects } == true
        }
        if (!hasTarget) return@classDefForEach
        mutableClassDefBy(classDef).methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            insns.forEachIndexed { idx, insn ->
                if (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) return@forEachIndexed
                val target = insn.igMethodRef()?.toString()?.let(clipboardRedirects::get) ?: return@forEachIndexed
                val isRange = insn.opcode.name.endsWith("_RANGE")
                method.replaceInstruction(
                    idx,
                    "invoke-static${if (isRange) "/range" else ""} { ${insn.igRegisterList()} }, $target",
                )
            }
        }
    }

    // ShareIntent Bundle hook
    Fingerprint(
        strings = listOf("android.intent.extra.EXCLUDE_COMPONENTS", "image/jpeg"),
        custom = { m, _ -> m.parameterTypes.any { it.toString() == "Landroid/os/Bundle;" } },
    ).methodOrNull?.apply {
        val p = igParamPReg(parameterTypes.indexOfFirst { it.toString() == "Landroid/os/Bundle;" })
        addInstructions(0, "invoke-static/range { p$p .. p$p }, $PRIVACY_DM_CLASS->cleanShareBundle(Landroid/os/Bundle;)V")
    }

    // ShareVideo Intent String hook
    Fingerprint(
        returnType = "V",
        strings = listOf("android.intent.extra.TEXT", "media_id", "ranking_token"),
    ).methodOrNull?.apply {
        val strParams = parameterTypes.indices.filter { parameterTypes[it].toString() == "Ljava/lang/String;" }
        if (strParams.size >= 2) {
            val p = igParamPReg(strParams[strParams.size - 2])
            addInstructions(
                0,
                """
                    invoke-static/range { p$p .. p$p }, $PRIVACY_DM_CLASS->cleanLinkText(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p$p
                """.trimIndent(),
            )
        }
    }

    // Permalink JSON response parser ("XDTPermalinkResponse" + "permalink")
    val permalinkParser = Fingerprint(
        name = "unsafeParseFromJson",
        returnType = "Ljava/lang/Object;",
        custom = { m, _ -> m.igLoadsString("XDTPermalinkResponse") && m.igLoadsString("permalink") },
    ).methodOrNull
    if (permalinkParser != null) {
        val code = permalinkParser.instructions.toList()
        val markerIdx = code.indices.firstOrNull { igStringLoadedAt(code, it) == "XDTPermalinkResponse" } ?: -1
        if (markerIdx >= 0) {
            val putIdx = (markerIdx + 1 until code.size).firstOrNull {
                code[it].opcode == Opcode.IPUT_OBJECT && code[it].igFieldRef()?.type == "Ljava/lang/String;"
            }
            if (putIdx != null) {
                val valReg = (code[putIdx] as TwoRegisterInstruction).registerA
                permalinkParser.addInstructions(
                    putIdx,
                    """
                        invoke-static/range { v$valReg .. v$valReg }, $PRIVACY_DM_CLASS->cleanPermalink(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$valReg
                    """.trimIndent(),
                )
            }
        }
    }

    state.shareLinksHooked = true
}

private const val BITMAP_COMPRESS_METHOD_SIG =
    "Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z"

internal fun ensureBitmapCompressBridge() {
    val state = igRunState()
    if (state.bitmapCompressHooked) return
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hits = cls.methods.any { m ->
            m.implementation?.instructions?.any { ins ->
                (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ins.igMethodRef()?.toString() == BITMAP_COMPRESS_METHOD_SIG
            } == true
        }
        if (!hits) return@classDefForEach
        mutableClassDefBy(cls).methods.forEach { m ->
            val code = m.implementation?.instructions?.toList() ?: return@forEach
            code.forEachIndexed { idx, ins ->
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                if (ins.igMethodRef()?.toString() != BITMAP_COMPRESS_METHOD_SIG) return@forEachIndexed
                val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                m.replaceInstruction(
                    idx,
                    "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $MEDIA_CLASS->compressBitmap(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
                )
            }
        }
    }
    state.bitmapCompressHooked = true
}

internal fun igFindPlayInternal(): Pair<ClassDef, MutableMethod>? {
    var foundCls: ClassDef? = null
    var foundMethod: Method? = null
    classDefForEach { cls ->
        if (foundMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
            val params = m.parameterTypes.map(Any::toString)
            if (params == listOf(cls.type, "Ljava/lang/String;", "Z", "Z") &&
                m.igLoadsString("IgVideoPlayerImpl.playInternal playAfterSeek: ")
            ) {
                foundCls = cls
                foundMethod = m
                break
            }
        }
    }
    val cls = foundCls ?: return null
    val meth = foundMethod ?: return null
    val mut = mutableClassDefBy(cls).methods.single {
        it.name == meth.name && it.parameterTypes == meth.parameterTypes && it.returnType == meth.returnType
    }
    return cls to mut
}

internal fun ensureKeepInChatHook() {
    val state = igRunState()
    if (state.keepInChatHooked) return
    state.keepInChatHooked = true

    // 1) VisualMediaParseFingerprint: rewrite view_mode ("once"/"replayable" -> "permanent") in RAM
    val visualParser = Fingerprint(
        returnType = "Ljava/lang/Object;",
        strings = listOf("view_mode", "seen_count", "url_expire_at_secs", "expiring_media_action_summary", "seen_user_ids"),
        custom = { m, _ -> m.parameterTypes.size == 1 },
    ).methodOrNull ?: return

    val vCode = visualParser.instructions.toList()
    val vmStrIdx = vCode.indices.firstOrNull { igStringLoadedAt(vCode, it) == "view_mode" } ?: return
    val putIdx = (vmStrIdx + 1 until vCode.size).firstOrNull { i ->
        vCode[i].opcode == Opcode.IPUT_OBJECT && vCode[i].igFieldRef()?.type == "Ljava/lang/String;"
    } ?: return
    val viewModeField = vCode[putIdx].igFieldRef()!!
    val mediaClass = viewModeField.definingClass
    val putInsn = vCode[putIdx] as TwoRegisterInstruction
    val valReg = putInsn.registerA
    val objReg = putInsn.registerB
    if (valReg < 16 && objReg < 16 && valReg != objReg) {
        visualParser.igAddInstructionsAtControlFlowLabel(
            putIdx,
            """
                invoke-static { v$valReg, v$objReg }, $PRIVACY_DM_CLASS->rewriteVisualMediaViewMode(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v$valReg
            """.trimIndent(),
        )
    }

    // 2) Cache serializer on same class: restore original view_mode on disk write so cache never corrupts
    val parserCls = mutableClassDefBy(visualParser.definingClass)
    val writer = parserCls.methods.firstOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
            m.parameterTypes.size == 2 && m.parameterTypes[1].toString() == mediaClass &&
            m.igLoadsString("view_mode") &&
            m.implementation?.instructions?.any {
                it.opcode == Opcode.IGET_OBJECT && it.igFieldRef()?.toString() == viewModeField.toString()
            } == true
    }
    if (writer != null) {
        val wCode = writer.instructions.toList()
        val getIdx = wCode.indices.singleOrNull {
            wCode[it].opcode == Opcode.IGET_OBJECT && wCode[it].igFieldRef()?.toString() == viewModeField.toString()
        }
        if (getIdx != null) {
            val gInsn = wCode[getIdx] as TwoRegisterInstruction
            val dstReg = gInsn.registerA
            val srcReg = gInsn.registerB
            if (dstReg < 16 && srcReg < 16 && dstReg != srcReg) {
                writer.addInstructions(
                    getIdx + 1,
                    """
                        invoke-static { v$dstReg, v$srcReg }, $PRIVACY_DM_CLASS->restoreStoredViewMode(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                        move-result-object v$dstReg
                    """.trimIndent(),
                )
            }
        }
    }

    // 3) Direct message parser: restore viewer's own outgoing disappearing media to original view_mode
    var msgMethod: Method? = null
    classDefForEach { cls ->
        if (msgMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            val p = m.parameterTypes.map(Any::toString)
            val is452Static = AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                p.size == 3 && p[2] == "Ljava/lang/String;"
            val isLegacyBuilder = m.returnType == "Ljava/lang/Object;" && p.size == 1
            if ((is452Static || isLegacyBuilder) &&
                m.igLoadsString("message_item_dict") &&
                m.igLoadsString("visual_media") &&
                m.igLoadsString("is_sent_by_viewer") &&
                m.igLoadsString("user_id") &&
                m.igLoadsString("raven_media")
            ) {
                msgMethod = m
                break
            }
        }
    }
    val foundMsg = msgMethod ?: return
    val mutMsg = mutableClassDefBy(foundMsg.definingClass).methods.single {
        it.name == foundMsg.name && it.parameterTypes == foundMsg.parameterTypes && it.returnType == foundMsg.returnType
    }
    val mCode = mutMsg.instructions.toList()
    fun findStoreAfter(key: String, op: Opcode, fieldType: String): Pair<Int, TwoRegisterInstruction>? {
        val kIdx = mCode.indices.firstOrNull { igStringLoadedAt(mCode, it) == key } ?: return null
        val sIdx = (kIdx + 1 until mCode.size).firstOrNull { i ->
            mCode[i].opcode == op && mCode[i].igFieldRef()?.type == fieldType
        } ?: return null
        return sIdx to (mCode[sIdx] as TwoRegisterInstruction)
    }
    val visualStore = findStoreAfter("visual_media", Opcode.IPUT_OBJECT, mediaClass) ?: return
    val itemStore = findStoreAfter("message_item_dict", Opcode.IPUT_OBJECT, mediaClass) ?: return
    val sentStore = findStoreAfter("is_sent_by_viewer", Opcode.IPUT_BOOLEAN, "Z") ?: return
    val senderStore = findStoreAfter("user_id", Opcode.IPUT_OBJECT, "Ljava/lang/String;") ?: return
    val visualField = mCode[visualStore.first].igFieldRef()!!
    val itemField = mCode[itemStore.first].igFieldRef()!!
    val sentField = mCode[sentStore.first].igFieldRef()!!
    val senderField = mCode[senderStore.first].igFieldRef()!!
    val is452 = AccessFlags.STATIC.isSet(mutMsg.accessFlags) && mutMsg.parameterTypes.size == 3
    val msgClass = if (is452) mutMsg.parameterTypes[0].toString() else visualField.definingClass
    val msgAncestors = generateSequence(msgClass) { classDefByOrNull(it)?.superclass }.toSet()
    if (visualField.definingClass !in msgAncestors || itemField.definingClass !in msgAncestors ||
        sentField.definingClass !in msgAncestors || senderField.definingClass !in msgAncestors
    ) return
    val readerReg = if (is452) mutMsg.igParamVReg(1) else mutMsg.igParamVReg(0)
    // Verify readerReg is never overwritten (except in-place CHECK_CAST on legacy builder)
    val readerOverwritten = mCode.any { ins ->
        readerReg in ins.igWrittenRegs() && (is452 || ins.opcode != Opcode.CHECK_CAST)
    }
    val readerType = if (is452) {
        mutMsg.parameterTypes[1].toString()
    } else {
        mCode.firstOrNull {
            it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == readerReg
        }?.let {
            ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type
        } ?: mutMsg.parameterTypes[0].toString()
    }

    // Locate UserSession field directly read off readerReg or declared on reader class hierarchy
    var sessionField: FieldReference? = mCode.firstOrNull { ins ->
        ins.opcode == Opcode.IGET_OBJECT &&
            (ins as TwoRegisterInstruction).registerB == readerReg &&
            ins.igFieldRef()?.type == USER_SESSION
    }?.igFieldRef()
    if (sessionField == null) {
        var curReaderType: String? = readerType
        var depth = 0
        while (curReaderType != null && curReaderType.startsWith("L") && depth++ < 8) {
            val rc = classDefByOrNull(curReaderType) ?: break
            val sf = rc.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == USER_SESSION }
            if (sf != null) {
                sessionField = sf
                break
            }
            curReaderType = rc.superclass
        }
    }
    val userIdField = classDefByOrNull(USER_SESSION)?.fields?.singleOrNull {
        it.name == "userId" && it.type == "Ljava/lang/String;"
    }
    val storeSites = listOf(visualStore, itemStore, sentStore, senderStore)
    val allRegsValid = !readerOverwritten && readerReg < 16 && storeSites.all { it.second.registerB < 16 }
    if (sessionField != null && userIdField != null && allRegsValid) {
        igMakeClassPublic(msgClass)
        igMakeClassPublic(mediaClass)
        igMakeFieldPublic(viewModeField, clearFinal = true)
        igMakeFieldPublic(visualField)
        igMakeFieldPublic(itemField)
        igMakeFieldPublic(sentField)
        igMakeFieldPublic(senderField)
        igMakeFieldPublic(sessionField)
        igMakeFieldPublic(userIdField)

        igRewriteStaticStub(
            PRIVACY_DM_CLASS, "sentByYou", listOf("Ljava/lang/Object;"), "Z", 1,
            """
                check-cast p0, $msgClass
                iget-boolean v0, p0, $sentField
                return v0
            """,
        )
        igRewriteStaticStub(
            PRIVACY_DM_CLASS, "senderId", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 1,
            """
                check-cast p0, $msgClass
                iget-object v0, p0, $senderField
                return-object v0
            """,
        )
        igRewriteStaticStub(
            PRIVACY_DM_CLASS, "viewerId", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 1,
            """
                instance-of v0, p0, ${sessionField.definingClass}
                if-eqz v0, :null_ret
                check-cast p0, ${sessionField.definingClass}
                iget-object v0, p0, $sessionField
                if-eqz v0, :null_ret
                iget-object v0, v0, $userIdField
                return-object v0
                :null_ret
                const/4 v0, 0x0
                return-object v0
            """,
        )
        igRewriteStaticStub(
            PRIVACY_DM_CLASS, "visualMedia", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
            """
                check-cast p0, $msgClass
                iget-object v0, p0, $visualField
                return-object v0
            """,
        )
        igRewriteStaticStub(
            PRIVACY_DM_CLASS, "itemMedia", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
            """
                check-cast p0, $msgClass
                iget-object v0, p0, $itemField
                return-object v0
            """,
        )
        igRewriteStaticStub(
            PRIVACY_DM_CLASS, "setViewMode", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "V", 0,
            """
                check-cast p0, $mediaClass
                iput-object p1, p0, $viewModeField
                return-void
            """,
        )
        for ((idx, storeIns) in storeSites.distinctBy { it.first }.sortedByDescending { it.first }) {
            val objRegAtStore = storeIns.registerB
            mutMsg.addInstructions(
                idx + 1,
                "invoke-static { v$objRegAtStore, v$readerReg }, $PRIVACY_DM_CLASS->onDirectMessageParsed(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
    }
}

internal fun ensureTabListHook() {
    val state = igRunState()
    if (state.tabListHooked) return

    val tabListFp = Fingerprint(
        returnType = "Ljava/util/List;",
        parameters = listOf(InstagramConstants.USER_SESSION, "Z"),
        custom = { m, _ ->
            val code = m.implementation?.instructions?.toList() ?: return@Fingerprint false
            var has5 = false
            var hasContains = false
            var hasAdd = false
            var hasSlot = false
            for (ins in code) {
                if ((ins as? NarrowLiteralInstruction)?.narrowLiteral == 5) has5 = true
                val ref = ins.igMethodRef() ?: continue
                if (ref.name == "contains") hasContains = true
                if (ref.name == "add") hasAdd = true
                if (ref.returnType == "Ljava/lang/String;" &&
                    ref.parameterTypes.map(Any::toString) == listOf(InstagramConstants.USER_SESSION, "I")
                ) hasSlot = true
            }
            has5 && hasContains && hasAdd && hasSlot
        },
    )
    tabListFp.methodOrNull?.let { m ->
        m.igHookReturnedObject("${InstagramConstants.APPEARANCE_CLASS}->filterTabs(Ljava/util/List;)Ljava/util/List;")
        val startTab = Fingerprint(
            classFingerprint = tabListFp,
            returnType = "L",
            custom = { sm, _ ->
                val types = sm.parameterTypes.map(Any::toString)
                types.firstOrNull() == InstagramConstants.USER_SESSION &&
                    types.lastOrNull() == "Ljava/util/List;" &&
                    types.count { it == "Ljava/lang/String;" } == 2 &&
                    types.size <= 5
            },
        ).methodOrNull
        startTab?.igHookReturnedObject(
            "${InstagramConstants.APPEARANCE_CLASS}->startTab(Ljava/lang/Object;)Ljava/lang/Object;",
            startTab.returnType,
        )
    }
    state.tabListHooked = true
}

internal fun ensureReelPagerHook() {
    val state = igRunState()
    if (state.reelPagerHooked) return

    val vp2 = "Landroidx/viewpager2/widget/ViewPager2;"
    Fingerprint(
        returnType = "V",
        custom = { m, _ ->
            val p = m.parameterTypes.map(Any::toString)
            AccessFlags.STATIC.isSet(m.accessFlags) && p.size >= 2 &&
                p[0] == "Landroid/os/BaseBundle;" && p[1] == "Landroid/view/View;" &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.IPUT_OBJECT && it.igFieldRef()?.type == vp2
                } == true
        },
    ).methodOrNull?.apply {
        val store = instructions.first { it.opcode == Opcode.IPUT_OBJECT && it.igFieldRef()?.type == vp2 }
        val reg = (store as TwoRegisterInstruction).registerA
        addInstructions(
            store.location.index + 1,
            "invoke-static/range { v$reg .. v$reg }, ${InstagramConstants.APPEARANCE_CLASS}->onReelPager(Ljava/lang/Object;)V",
        )
    }

    Fingerprint(
        returnType = "V",
        parameters = emptyList(),
        custom = { m, cls ->
            val own = m.definingClass
            val insns = m.implementation?.instructions?.toList().orEmpty()
            fun letsInput(mm: Method) = mm.implementation?.instructions?.any {
                it.igMethodRef()?.toString() == "$vp2->setUserInputEnabled(Z)V"
            } == true
            !AccessFlags.STATIC.isSet(m.accessFlags) && insns.zipWithNext().any { (a, b) ->
                a.opcode == Opcode.CONST_4 && (a as NarrowLiteralInstruction).narrowLiteral == 1 &&
                    b.opcode == Opcode.IPUT_BOOLEAN && b.igFieldRef()?.definingClass == own
            } && cls.methods.any { mm ->
                AccessFlags.STATIC.isSet(mm.accessFlags) && mm.returnType == "V" &&
                    mm.parameterTypes.map(Any::toString) == listOf(own) && letsInput(mm) &&
                    insns.any { it.opcode == Opcode.INVOKE_STATIC && it.igMethodRef()?.name == mm.name }
            }
        },
    ).methodOrNull?.igReturnVoidIf(InstagramConstants.APPEARANCE_CLASS, "isEndlessScrollBlocked")

    state.reelPagerHooked = true
}

internal fun ensureStorySwipeUpHook() {
    val state = igRunState()
    if (state.storySwipeUpHooked) return

    Fingerprint(
        returnType = "Z",
        parameters = listOf("Landroid/view/MotionEvent;", "Landroid/view/MotionEvent;", "Ljava/lang/Object;", "F", "F", "Z"),
        custom = { _, cls ->
            cls.fields.any { it.type == "Ljava/util/Set;" } &&
                cls.methods.any { m ->
                    AccessFlags.PRIVATE.isSet(m.accessFlags) && m.returnType == "Z" &&
                        m.parameterTypes.map(Any::toString) == listOf("Lkotlin/jvm/functions/Function1;")
                }
        },
    ).methodOrNull?.igReturnFalseIf(InstagramConstants.APPEARANCE_CLASS, "isStorySwipeUpBlocked")

    state.storySwipeUpHooked = true
}

internal fun ensureTouchDispatchHook() {
    val state = igRunState()
    if (state.touchDispatchHooked) return

    mutableClassDefByOrNull("Lcom/instagram/base/activity/IgFragmentActivity;")?.methods?.firstOrNull {
        it.name == "dispatchTouchEvent" && it.returnType == "Z" &&
            it.parameterTypes.map(Any::toString) == listOf("Landroid/view/MotionEvent;") &&
            it.implementation != null
    }?.addInstructions(
        0,
        "invoke-static/range { p1 .. p1 }, ${InstagramConstants.APPEARANCE_CLASS}->onTouchDispatch(Landroid/view/MotionEvent;)V",
    )
    state.touchDispatchHooked = true
}

/**
 * Skips a named ProfileHeaderBinderGroup row enum (e.g. ITEM_TYPE_REEL_TRAY or ITEM_TYPE_CHAINING)
 * structurally at client bind time when [keepHelperMethod] returns false. Zero hardcoded LX/ descriptors.
 */
internal fun igSkipProfileHeaderItemType(enumName: String, keepHelperMethod: String) {
    val headerBinderCls = Fingerprint(
        name = "bindView",
        strings = listOf("ProfileHeaderBinderGroup.bindView"),
        custom = { _, cls -> cls.methods.any { it.igLoadsString("ProfileHeaderBinderGroup.createView") } },
    ).classDefOrNull ?: return

    var itemEnumField: FieldReference? = null
    classDefForEach { cls ->
        if (itemEnumField != null || cls.superclass != "Ljava/lang/Enum;") return@classDefForEach
        val clinit = cls.methods.singleOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val code = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
        val strIdx = code.indexOfFirst { it.igStringRef() == enumName }
        if (strIdx >= 0) {
            val putIdx = (strIdx + 1 until minOf(strIdx + 12, code.size)).firstOrNull {
                code[it].opcode == Opcode.SPUT_OBJECT && code[it].igFieldRef()?.definingClass == cls.type
            }
            if (putIdx != null) itemEnumField = code[putIdx].igFieldRef()
        }
    }
    val enumField = itemEnumField ?: return

    for (m in mutableClassDefBy(headerBinderCls).methods) {
        val code = m.implementation?.instructions?.toList() ?: continue
        val itemIdx = code.indices.singleOrNull { i ->
            i + 2 < code.size &&
                code[i].opcode == Opcode.SGET_OBJECT &&
                code[i].igFieldRef()?.toString() == enumField.toString() &&
                code[i + 1].opcode == Opcode.IGET &&
                (code[i + 1] as TwoRegisterInstruction).registerB == (code[i] as OneRegisterInstruction).registerA &&
                (code[i + 1] as TwoRegisterInstruction).registerA in code[i + 2].igArgRegs() &&
                code[i + 2].igMethodRef()?.let { r ->
                    r.returnType == "V" && r.parameterTypes.map(Any::toString) == listOf("I")
                } == true
        } ?: continue
        val reg = (code[itemIdx] as OneRegisterInstruction).registerA
        val hasBackEdge = (itemIdx + 1 until code.size).any { i ->
            val off = (code[i] as? com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction)?.codeOffset ?: 0
            off < 0
        }
        val regDeadAfter = (itemIdx + 3 until code.size).none { reg in code[it].igReadRegs() } &&
            (!hasBackEdge || (0 until itemIdx).none { reg in code[it].igReadRegs() })
        val checkReg = if (reg < 16 && regDeadAfter) {
            reg
        } else {
            (0 until minOf(m.igLocalCount(), 16)).firstOrNull { r ->
                r != reg &&
                    (itemIdx + 1 until code.size).none { r in code[it].igReadRegs() } &&
                    (!hasBackEdge || (0 until itemIdx).none { r in code[it].igReadRegs() })
            } ?: -1
        }
        if (checkReg in 0..15 && itemIdx + 3 < code.size) {
            val skipLabel = "ig_skip_${enumName.lowercase()}"
            m.replaceInstruction(itemIdx, "invoke-static { }, $NETWORK_FEED_CLASS->$keepHelperMethod()Z")
            m.addInstructionsWithLabels(
                itemIdx + 1,
                """
                    move-result v$checkReg
                    if-eqz v$checkReg, :$skipLabel
                    sget-object v$reg, $enumField
                """.trimIndent(),
                ExternalLabel(skipLabel, m.getInstruction(itemIdx + 3)),
            )
            break
        }
    }
}

// ── Wave O Dynamic Resource Resolver & Idempotent Shared Hooks ───────────────

/**
 * Resolves an Instagram APK resource ID dynamically by [ResourceType] and entry [name]
 * without ever hardcoding resource hex literals. Returns null if absent in a build.
 */
internal fun igResourceIdOrNull(type: ResourceType, name: String): Int? =
    if (hasResourceId(type, name)) resourceId(type, name).toInt() else null

/**
 * Idempotent shared hook on IgVideoPlayerImpl pause/stop/play/started/completed/leaveHint
 * powering Background Play, Resume Long Videos, Screen Sleep on Pause, and Reels Gesture Studio.
 */
internal fun ensureWaveOPlayerHooks() {
    val state = igRunState()
    if (state.waveOPlayerHooked) return
    state.waveOPlayerHooked = true

    val playInternalPair = igFindPlayInternal()
    if (playInternalPair != null) {
        val (playerCls, mutPlayInternal) = playInternalPair
        val playerType = playerCls.type
        val mutPlayer = mutableClassDefBy(playerType)
        val instanceMethods = mutPlayer.methods.filterIsInstance<MutableMethod>().filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        }

        // 1. playInternal start notification
        mutPlayInternal.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYBACK_STORIES_CLASS->onPlayerStarted(Ljava/lang/Object;)V",
        )

        // 1b. Rewrite replayPlayer(Object)V stub to invoke playInternal(player, "user_replay", true, false) safely
        igMakeClassPublic(playerType)
        igMakeMethodPublic(playerType, mutPlayInternal.name, listOf(playerType, "Ljava/lang/String;", "Z", "Z"), "V")
        igRewriteStaticStub(
            WAVE_O_PLAYBACK_STORIES_CLASS, "replayPlayer", listOf("Ljava/lang/Object;"), "V", 4,
            """
                if-nez p0, :wavep_replay_chk
                return-void
                :wavep_replay_chk
                instance-of v0, p0, $playerType
                if-eqz v0, :wavep_replay_ret
                check-cast p0, $playerType
                const-string v1, "user_replay"
                const/4 v2, 0x1
                const/4 v3, 0x0
                invoke-static { p0, v1, v2, v3 }, $playerType->${mutPlayInternal.name}(${playerType}Ljava/lang/String;ZZ)V
                :wavep_replay_ret
                return-void
            """.trimIndent(),
        )

        // 2. pause(String)V loading "fragment_paused" and "single_tap_paused"
        val pauseMethod = instanceMethods.singleOrNull { m ->
            m.returnType == "V" && m.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;") &&
                m.igLoadsString("fragment_paused") && m.igLoadsString("single_tap_paused")
        }
        if (pauseMethod != null && pauseMethod.igLocalCount() >= 1 && 0 !in pauseMethod.igJumpTargets()) {
            val first = pauseMethod.getInstruction(0)
            pauseMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $WAVE_O_PLAYBACK_STORIES_CLASS->onPlayerPause(Ljava/lang/Object;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :waveo_pause_orig
                    return-void
                """.trimIndent(),
                ExternalLabel("waveo_pause_orig", first),
            )
        }

        // 3. stop(String, Z)V loading "This operation must be run on UI thread." and "fragment_paused"
        val stopMethod = instanceMethods.singleOrNull { m ->
            m.returnType == "V" && m.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;", "Z") &&
                m.igLoadsString("This operation must be run on UI thread.") && m.igLoadsString("fragment_paused")
        }
        if (stopMethod != null && stopMethod.igLocalCount() >= 1 && 0 !in stopMethod.igJumpTargets()) {
            val first = stopMethod.getInstruction(0)
            stopMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $WAVE_O_PLAYBACK_STORIES_CLASS->onPlayerStop(Ljava/lang/Object;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :waveo_stop_orig
                    return-void
                """.trimIndent(),
                ExternalLabel("waveo_stop_orig", first),
            )
        }

        // 4. Playback started/completed/looping callbacks for Resume Long Videos & Auto-Scroll
        instanceMethods.singleOrNull { m ->
            m.returnType == "V" && m.parameterTypes.map(Any::toString) == listOf("J", "J") &&
                m.igLoadsString("Playback started ")
        }?.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYBACK_STORIES_CLASS->onVideoPlaybackStarted(Ljava/lang/Object;)V",
        )
        instanceMethods.singleOrNull { m ->
            m.returnType == "V" && m.parameterTypes.size == 1 && m.igLoadsString("Playback completed ")
        }?.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYBACK_STORIES_CLASS->onVideoPlaybackEnded(Ljava/lang/Object;)V",
        )
        instanceMethods.singleOrNull { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() && m.igLoadsString("Playback looping ")
        }?.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYBACK_STORIES_CLASS->onVideoPlaybackEnded(Ljava/lang/Object;)V",
        )
    }

    // 5. IgFragmentActivity.onUserLeaveHint for Background Play & PiP
    mutableClassDefByOrNull("Lcom/instagram/base/activity/IgFragmentActivity;")?.methods?.singleOrNull {
        it.name == "onUserLeaveHint" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
    }?.addInstructions(
        0,
        "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYBACK_STORIES_CLASS->onActivityUserLeaveHint(Landroid/app/Activity;)V",
    )
}

/**
 * Idempotent shared hook on DirectThreadController.onResume / onPause powering
 * Per-Chat Biometric Lock, Chat History Tools, Glass Chat, and DM Quick Templates.
 */
internal fun ensureWaveODirectThreadHooks() {
    val state = igRunState()
    if (state.waveODirectThreadHooked) return
    state.waveODirectThreadHooked = true

    val resumeHits = mutableListOf<Method>()
    val pauseHits = mutableListOf<Method>()
    classDefForEach { cd ->
        if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in cd.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            if (m.returnType == "V" && m.parameterTypes.isEmpty()) {
                if (m.igLoadsString("DirectThreadController.onResume")) resumeHits += m
                if (m.igLoadsString("DirectThreadController.onPause")) pauseHits += m
            }
        }
    }
    resumeHits.firstOrNull()?.let { rm ->
        val mut = mutableClassDefBy(rm.definingClass).methods.single {
            it.name == rm.name && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        mut.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_DM_PROFILE_CLASS->onDirectThreadResumed(Ljava/lang/Object;)V",
        )
    }
    pauseHits.firstOrNull()?.let { pm ->
        val mut = mutableClassDefBy(pm.definingClass).methods.single {
            it.name == pm.name && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        mut.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_DM_PROFILE_CLASS->onDirectThreadPaused(Ljava/lang/Object;)V",
        )
    }
}

/**
 * Idempotent shared hook on HeroServicePlayer DASH ABR format evaluator powering
 * Default Playback Quality, Mobile Data Saver, and Thermal/Battery Media Guard.
 */
internal fun ensureWaveOAbrQualityHook() {
    val state = igRunState()
    if (state.waveOAbrQualityHooked) return
    state.waveOAbrQualityHooked = true

    val marker = "HeroServicePlayer.setCustomQualityInternal"
    val abrCfg = "Lcom/facebook/exoplayer/formatevaluator/configuration/AbrContextAwareConfiguration;"
    val holders = mutableListOf<Method>()
    classDefForEach { cd ->
        if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in cd.methods) {
            if (m.implementation != null && marker in m.igDirectStrings()) holders += m
        }
    }
    val hero = holders.singleOrNull() ?: return
    val calls = hero.implementation!!.instructions
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
        .mapNotNull { it.igMethodRef() }
        .filter { it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;") }
    val setterRef = calls.singleOrNull() ?: return
    val evalCls = classDefByOrNull(setterRef.definingClass) ?: return
    val hasAbrCtor = evalCls.methods.any { m ->
        m.name == "<init>" && m.parameterTypes.any { it.toString() == abrCfg }
    }
    if (!hasAbrCtor) return

    val setter = evalCls.methods.singleOrNull {
        it.name == setterRef.name && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;")
    } ?: return
    val formatsField = setter.implementation!!.instructions
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { it.igFieldRef() }
        .filter { it.definingClass == evalCls.type && it.type.startsWith("[L") }
        .distinctBy { it.toString() }
        .singleOrNull() ?: return
    val customTrackField = setter.implementation!!.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .mapNotNull { it.igFieldRef() }
        .filter { it.definingClass == evalCls.type && it.type == "Ljava/lang/String;" }
        .distinctBy { it.toString() }
        .singleOrNull() ?: return

    val writes = evalCls.methods.flatMap { m ->
        val c = m.implementation?.instructions?.toList().orEmpty()
        c.indices.filter { c[it].opcode == Opcode.IPUT_OBJECT && c[it].igFieldRef()?.toString() == formatsField.toString() }
            .map { m to it }
    }
    val (choiceMethod, writeIdx) = writes.singleOrNull() ?: return
    if (choiceMethod.name == "<init>" || AccessFlags.STATIC.isSet(choiceMethod.accessFlags)) return

    // Make evaluator, formats, customTrack, and setter public for safe runtime invocation
    igMakeClassPublic(evalCls.type)
    igMakeFieldPublic(evalCls.type, formatsField.name)
    igMakeFieldPublic(evalCls.type, customTrackField.name)
    igMakeMethodPublic(evalCls.type, setter.name, listOf("Ljava/lang/String;"), "V")

    val formatType = formatsField.type.removePrefix("[")
    val setterCode = setter.implementation!!.instructions.toList()
    val labelPair = setterCode.indices.mapNotNull { idx ->
        val call = setterCode[idx].igMethodRef()?.takeIf {
            setterCode[idx].opcode == Opcode.INVOKE_STATIC &&
                it.parameterTypes.map(Any::toString) == listOf(formatType) && it.returnType.startsWith("L")
        } ?: return@mapNotNull null
        val fld = setterCode.drop(idx + 1).take(3).firstOrNull { it.opcode == Opcode.IGET_OBJECT }?.igFieldRef()
            ?.takeIf { it.definingClass == call.returnType && it.type == "Ljava/lang/String;" } ?: return@mapNotNull null
        call to fld
    }.distinctBy { it.toString() }.singleOrNull()

    if (labelPair != null) {
        val (labelCall, labelField) = labelPair
        igMakeClassPublic(formatType)
        igMakeClassPublic(labelCall.definingClass)
        igMakeClassPublic(labelField.definingClass)
        igMakeFieldPublic(labelField.definingClass, labelField.name)
        igMakeMethodPublic(labelCall.definingClass, labelCall.name, listOf(formatType), labelCall.returnType)

        igRewriteStaticStub(
            WAVE_O_PLAYBACK_STORIES_CLASS, "abrFormatLabel", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 1,
            """
                check-cast p0, $formatType
                invoke-static { p0 }, $labelCall
                move-result-object p0
                if-nez p0, :waveo_lbl_ok
                const/4 p0, 0x0
                return-object p0
                :waveo_lbl_ok
                iget-object p0, p0, $labelField
                return-object p0
            """.trimIndent(),
        )
    }

    igRewriteStaticStub(
        WAVE_O_PLAYBACK_STORIES_CLASS, "abrTrackFormats", listOf("Ljava/lang/Object;"), "[Ljava/lang/Object;", 1,
        """
            check-cast p0, ${evalCls.type}
            iget-object p0, p0, $formatsField
            return-object p0
        """.trimIndent(),
    )
    igRewriteStaticStub(
        WAVE_O_PLAYBACK_STORIES_CLASS, "abrCustomTrack", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 1,
        """
            check-cast p0, ${evalCls.type}
            iget-object p0, p0, $customTrackField
            return-object p0
        """.trimIndent(),
    )
    igRewriteStaticStub(
        WAVE_O_PLAYBACK_STORIES_CLASS, "abrSetCustomQuality", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "V", 2,
        """
            check-cast p0, ${evalCls.type}
            invoke-virtual { p0, p1 }, ${evalCls.type}->${setter.name}(Ljava/lang/String;)V
            return-void
        """.trimIndent(),
    )

    if ((writeIdx + 1) in choiceMethod.igJumpTargets()) return
    val evalReg = (choiceMethod.implementation!!.instructions.elementAt(writeIdx) as TwoRegisterInstruction).registerB
    val mutChoice = mutableClassDefBy(evalCls.type).methods.single {
        it.name == choiceMethod.name && it.returnType == choiceMethod.returnType &&
            it.parameterTypes.map(Any::toString) == choiceMethod.parameterTypes.map(Any::toString)
    }
    mutChoice.addInstructions(
        writeIdx + 1,
        "invoke-static/range { v$evalReg .. v$evalReg }, $WAVE_O_PLAYBACK_STORIES_CLASS->onAbrFirstChoice(Ljava/lang/Object;)V",
    )
}

/**
 * Idempotent shared hook on FeedImageUseCase#getImageSource() powering
 * Full-Resolution Photo Loader and Mobile Data Saver photo downscaling.
 */
internal fun ensureWaveOFullResPhotoHook() {
    val state = igRunState()
    if (state.waveOFullResPhotoHooked) return
    state.waveOFullResPhotoHooked = true
    ensureMediaBridges()

    val mediaExt = "Lcom/instagram/feed/media/MediaExtKt;"
    val extImgUrl = "Lcom/instagram/model/mediasize/ExtendedImageUrl;"
    val markers = listOf(
        "instagram.features.feed.ui.rows.image.FeedImageUseCase#getImageSource() Could not generate imageUrl for mediaId= ",
        "instagram.features.feed.ui.rows.image.FeedImageUseCase#getImageSource() Could not generate imageUrl ",
    )
    val candidates = mutableListOf<Method>()
    classDefForEach { cd ->
        if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in cd.methods) {
            if (m.implementation == null || m.parameterTypes.size != 3) continue
            if (m.parameterTypes[0].toString() != "Landroid/content/Context;" ||
                m.parameterTypes[2].toString() != MEDIA_CLASS_IG
            ) continue
            if (markers.any { m.igLoadsString(it) }) candidates += m
        }
    }
    val target = candidates.distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes}" }.singleOrNull() ?: return
    val code = target.implementation!!.instructions.toList()
    val forCtx = code.indices.filter { at ->
        val r = code[at].igMethodRef()
        (code[at].opcode == Opcode.INVOKE_STATIC || code[at].opcode == Opcode.INVOKE_STATIC_RANGE) &&
            r != null && r.definingClass == mediaExt && r.returnType == extImgUrl &&
            r.parameterTypes.map(Any::toString) == listOf("Landroid/content/Context;", MEDIA_CLASS_IG)
    }
    val forWidth = code.indices.filter { at ->
        val r = code[at].igMethodRef()
        (code[at].opcode == Opcode.INVOKE_STATIC || code[at].opcode == Opcode.INVOKE_STATIC_RANGE) &&
            r != null && r.definingClass == mediaExt && r.returnType == extImgUrl &&
            r.parameterTypes.map(Any::toString) == listOf(MEDIA_CLASS_IG, "I")
    }
    val callIdx = forCtx.ifEmpty { forWidth }.singleOrNull() ?: return
    val moveRes = code.getOrNull(callIdx + 1) ?: return
    if (moveRes.opcode != Opcode.MOVE_RESULT_OBJECT) return
    val sizeReg = (moveRes as OneRegisterInstruction).registerA
    val mediaReg = code[callIdx].igArgRegs().getOrNull(if (forCtx.isEmpty()) 0 else 1) ?: return
    if (sizeReg == mediaReg || sizeReg > 15 || mediaReg > 15 || (callIdx + 2) in target.igJumpTargets()) return

    val mutTarget = mutableClassDefBy(target.definingClass).methods.single {
        it.name == target.name && it.returnType == target.returnType &&
            it.parameterTypes.map(Any::toString) == target.parameterTypes.map(Any::toString)
    }
    mutTarget.addInstructions(
        callIdx + 2,
        """
            invoke-static { v$mediaReg, v$sizeReg }, $WAVE_O_PLAYBACK_STORIES_CLASS->selectPhotoCandidate(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$sizeReg
            check-cast v$sizeReg, $extImgUrl
        """.trimIndent(),
    )
}

/**
 * Idempotent Pando extra field bridges on Media (taken_at, play_count, like_count, comment_count,
 * video_duration, accessibility_caption) powering Metric Filters, Exact Reel Times, and Alt-Text Reader.
 */
internal fun ensureWaveOMediaExtraBridges() {
    val state = igRunState()
    if (state.waveOMediaExtraBridgesHooked) return
    state.waveOMediaExtraBridgesHooked = true
    ensureMediaBridges()

    fun wireMediaGetter(field: String, retDesc: String, stubName: String) {
        val m = igPandoGetter(MEDIA_CLASS_IG, field, retDesc) ?: return
        igMakeMethodPublic(MEDIA_CLASS_IG, m.name, emptyList(), retDesc)
        igRewriteStaticStub(
            WAVE_O_PLAYBACK_STORIES_CLASS, stubName, listOf("Ljava/lang/Object;"), retDesc, 2,
            """
                instance-of v0, p0, $MEDIA_CLASS_IG
                if-eqz v0, :waveo_m_null
                check-cast p0, $MEDIA_CLASS_IG
                invoke-virtual { p0 }, $MEDIA_CLASS_IG->${m.name}()$retDesc
                move-result-object v0
                return-object v0
                :waveo_m_null
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )
    }

    wireMediaGetter("taken_at", "Ljava/lang/Long;", "mediaTakenAt")
    wireMediaGetter("play_count", "Ljava/lang/Integer;", "mediaPlayCount")
    wireMediaGetter("ig_play_count", "Ljava/lang/Integer;", "mediaIgPlayCount")
    wireMediaGetter("like_count", "Ljava/lang/Integer;", "mediaLikeCount")
    wireMediaGetter("comment_count", "Ljava/lang/Integer;", "mediaCommentCount")
    wireMediaGetter("video_duration", "Ljava/lang/Double;", "mediaVideoDuration")
    wireMediaGetter("accessibility_caption", "Ljava/lang/String;", "mediaAccessibilityCaption")
}

/**
 * Idempotent hook on Jellyfinsta's Universal MobileConfig ID resolver (J)I (0xffff + NEW_ARRAY)
 * enabling version-resilient curated MobileConfig preset packs.
 */
internal fun ensureWaveOUniversalMcHook() {
    val state = igRunState()
    if (state.waveOUniversalMcHooked) return
    state.waveOUniversalMcHooked = true

    var universalResolver: Method? = null
    classDefForEach { cd ->
        if (universalResolver != null || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) {
            return@classDefForEach
        }
        for (m in cd.methods) {
            if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || !AccessFlags.STATIC.isSet(m.accessFlags)) continue
            if (m.returnType != "I" || m.parameterTypes.map(Any::toString) != listOf("J")) continue
            val code = m.implementation?.instructions?.toList() ?: continue
            val hasMask = code.any { it is NarrowLiteralInstruction && it.narrowLiteral == 0xffff }
            val hasNewArr = code.any { it.opcode == Opcode.NEW_ARRAY }
            if (hasMask && hasNewArr) {
                universalResolver = m
                break
            }
        }
    }
    val resolver = universalResolver ?: return
    igMakeClassPublic(resolver.definingClass)
    igRewriteStaticStub(
        WAVE_O_SYSTEM_INNOVATIONS_CLASS,
        "resolveUniversalMcId",
        listOf("J"),
        "I",
        2,
        """
            invoke-static/range { p0 .. p1 }, ${resolver.definingClass}->${resolver.name}(J)I
            move-result v0
            return v0
        """.trimIndent(),
    )
}

/**
 * Idempotent shared hook on story_like_button_tapped click listener powering
 * Own Story Like History (zero-Redex) and Ghost Action Guard.
 */
internal fun ensureWaveOStoryLikeHook() {
    val state = igRunState()
    if (state.waveOStoryLikeHooked) return
    state.waveOStoryLikeHooked = true

    val targets = mutableListOf<Method>()
    classDefForEach { cd ->
        if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in cd.methods) {
            if (m.implementation == null || m.returnType != "V") continue
            if (m.igLoadsString("story_viewer_like_button") && m.igLoadsString("story_unlike_button_tapped") &&
                !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty()
            ) {
                targets += m
            }
        }
    }
    targets.singleOrNull()?.let { tm ->
        val mut = mutableClassDefBy(tm.definingClass).methods.single {
            it.name == tm.name && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        if (mut.igLocalCount() >= 1 && 0 !in mut.igJumpTargets()) {
            val first = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $WAVE_O_DM_PROFILE_CLASS->onStoryLikeAction(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :waveo_story_like_orig
                    return-void
                """.trimIndent(),
                ExternalLabel("waveo_story_like_orig", first),
            )
        }
    }
}

/**
 * Idempotent hook on IgFragmentActivity.onBackPressed powering Comment Photo Back-Closes-Photo
 * and Hidden Home / Focus navigation helpers.
 */
internal fun ensureWaveOBackPressHook() {
    val state = igRunState()
    if (state.waveOBackPressHooked) return
    state.waveOBackPressHooked = true

    mutableClassDefByOrNull("Lcom/instagram/base/activity/IgFragmentActivity;")?.methods?.singleOrNull {
        it.name == "onBackPressed" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
    }?.let { m ->
        if (m.igLocalCount() >= 1 && 0 !in m.igJumpTargets()) {
            val first = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $WAVE_O_FEED_COMMENTS_CLASS->onActivityBackPressed(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :waveo_back_orig
                    return-void
                """.trimIndent(),
                ExternalLabel("waveo_back_orig", first),
            )
        }
    }
}

/**
 * Shared branch-safe hook on Direct Inbox section enum-set construction
 * (InboxViewModelGenerator.calculateAndApplyDiffUpdate or its 452+ static factory).
 * Uses igAddInstructionsAtControlFlowLabel so every switch/branch jumping directly to the
 * section-set construction instruction passes through filterInboxSections (powering both
 * HIDE_NOTES_TRAY and HIDE_INBOX_SEARCH_AND_COMPOSE).
 */
internal fun ensureInboxSectionsFilterHooked() {
    val state = igRunState()
    if (state.inboxSectionsHooked) return
    state.inboxSectionsHooked = true

    val diffMethod = Fingerprint(
        strings = listOf("InboxViewModelGenerator.calculateAndApplyDiffUpdate"),
    ).methodOrNull ?: return

    fun tryHookSectionInit(m: MutableMethod): Boolean {
        val code = m.instructions.toList()
        val initIdx = code.indices.firstOrNull { i ->
            val ins = code[i]
            (ins.opcode == Opcode.INVOKE_DIRECT || ins.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                ins.igMethodRef()?.let { r ->
                    r.name == "<init>" && r.returnType == "V" && r.parameterTypes.size == 1 &&
                        r.parameterTypes[0].toString().startsWith("[L") &&
                        classDefByOrNull(r.parameterTypes[0].toString().removePrefix("["))?.let { ec ->
                            ec.superclass == "Ljava/lang/Enum;" &&
                                ec.methods.any { cm -> cm.name == "<clinit>" && cm.igLoadsString("TRAY") }
                        } == true
                } == true
        } ?: return false
        val initInsn = code[initIdx]
        val arrType = initInsn.igMethodRef()!!.parameterTypes[0].toString()
        val arrReg = when (initInsn) {
            is FiveRegisterInstruction -> if (initInsn.registerCount >= 2) initInsn.registerD else -1
            is RegisterRangeInstruction -> if (initInsn.registerCount >= 2) initInsn.startRegister + 1 else -1
            else -> -1
        }
        if (arrReg < 0) return false
        m.igAddInstructionsAtControlFlowLabel(
            initIdx,
            """
                invoke-static/range { v$arrReg .. v$arrReg }, $PRIVACY_DM_CLASS->filterInboxSections([Ljava/lang/Object;)[Ljava/lang/Object;
                move-result-object v$arrReg
                check-cast v$arrReg, $arrType
            """.trimIndent(),
        )
        return true
    }

    if (!tryHookSectionInit(diffMethod)) {
        val staticCalls = diffMethod.instructions.mapNotNull { ins ->
            if (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) ins.igMethodRef() else null
        }
        for (ref in staticCalls) {
            val helperCls = mutableClassDefByOrNull(ref.definingClass) ?: continue
            val helperM = helperCls.methods.firstOrNull {
                it.name == ref.name && it.parameterTypes.map(Any::toString) == ref.parameterTypes.map(Any::toString) &&
                    it.returnType == ref.returnType
            } ?: continue
            if (tryHookSectionInit(helperM)) break
        }
    }
}

private const val REELS_FOLLOW_BTN_FLAG_SHARED = 0x81126f00006726L

internal fun ensureReelsFollowButtonFlagHook() {
    val state = igRunState()
    if (state.reelsFollowButtonFlagHooked) return
    state.reelsFollowButtonFlagHooked = true
    val followLoads = igFindFlagLoads("Hide Reels Follow button", REELS_FOLLOW_BTN_FLAG_SHARED, setOf("Z"), strict = false)
    if (followLoads.isNotEmpty()) {
        igAnswerFlagLoads(followLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->hideReelFollowButtonFlag(I)Z" })
    }
}

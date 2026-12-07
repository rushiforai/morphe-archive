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
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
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

/**
 * Widens non-private package-private/protected methods to PUBLIC so cross-package stubs can invoke them.
 * Never widens PRIVATE methods (which callers invoke via invoke-direct) — returns false if PRIVATE.
 */
internal fun igMakeMethodPublic(ref: MethodReference): Boolean {
    igMakeClassPublic(ref.definingClass)
    val cls = classDefByOrNull(ref.definingClass) ?: return false
    val params = ref.parameterTypes.map(Any::toString)
    val m = cls.methods.firstOrNull {
        it.name == ref.name && it.returnType == ref.returnType && it.parameterTypes.map(Any::toString) == params
    } ?: return false
    if (AccessFlags.PRIVATE.isSet(m.accessFlags)) return false
    if (!AccessFlags.PUBLIC.isSet(m.accessFlags)) {
        val mut = mutableClassDefBy(cls).methods.firstOrNull {
            it.name == ref.name && it.returnType == ref.returnType && it.parameterTypes.map(Any::toString) == params
        }
        if (mut != null) {
            mut.accessFlags = (mut.accessFlags and AccessFlags.PROTECTED.value.inv()) or AccessFlags.PUBLIC.value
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
    val firstKeyAnchor = insns.firstOrNull {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            it.igStringRef() in setOf("media_or_ad", "clips_netego", "stories_netego", "ad4ad")
    }?.location?.index ?: return
    val keyLoad = insns.lastOrNull { it.opcode == Opcode.MOVE_RESULT_OBJECT && it.location.index < firstKeyAnchor } ?: return
    val keyReg = (keyLoad as OneRegisterInstruction).registerA

    feedMethod.addInstructions(
        keyLoad.location.index + 1,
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

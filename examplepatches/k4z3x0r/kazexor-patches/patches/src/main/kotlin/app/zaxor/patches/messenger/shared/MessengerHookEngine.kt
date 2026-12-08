// patches/src/main/kotlin/app/zaxor/patches/messenger/shared/MessengerHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Shared bytecode hook engine & Redex scanner

package app.zaxor.patches.messenger.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.shared.MessengerConstants.APP_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPONENT_FACTORY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.INBOX_CHAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_VIEW_FRAGMENT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_CONTACTS_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.SYSTEM_CALLS_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_SUMMARY_TYPE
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
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.WeakHashMap

internal class MessengerRunState {
    var lifecycleHooked = false
    var factoryHooked = false
    var mediaViewFragmentHooked = false
    var ephemeralMediaActionHooked = false
    var tabConfigHooked = false
    var callButtonsHooked = false
    var storyRingHooked = false
    var searchSectionsHooked = false
    var msysChatViewCreatedHooked = false
    var inboxThreadListFilterHooked = false
    var chatLongPressMenuHooked = false
    var callAudioPipelineHooked = false
    var quietCallHooksInstalled = false
    var titleBarButtonsHooked = false
    var externalMediaLauncherHooked = false
    var localReadAndBadgeHooked = false
    var inboxRefreshHooked = false
    var previewDialogHooked = false
    val markedFeatures = LinkedHashSet<String>()
    val appliedDefaults = LinkedHashSet<String>()
    var appOnCreateMethod: MutableMethod? = null
    var redexStringTables: Map<String, Map<Int, String>>? = null
    val hookedPluginGateMethods = LinkedHashSet<String>()
}

private val runStates = WeakHashMap<Any, MessengerRunState>()

internal fun messengerRunState(): MessengerRunState =
    synchronized(runStates) {
        runStates.getOrPut(packageMetadata) { MessengerRunState() }
    }

internal fun Method.hookId(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun Method.entrySignature(): String =
    "$name(${parameterTypes.joinToString("")})$returnType"

internal fun Method.parameterWordCount(): Int =
    parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

internal fun Method.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - parameterWordCount()).coerceAtLeast(0)
}

internal fun Method.parameterRegister(oneBasedParamIndex: Int): Int {
    val impl = implementation ?: return 0
    var reg = impl.registerCount - parameterWordCount()
    if (!AccessFlags.STATIC.isSet(accessFlags)) {
        if (oneBasedParamIndex == 0) return reg
        reg += 1
    }
    for (i in 0 until parameterTypes.size) {
        val paramNum = if (AccessFlags.STATIC.isSet(accessFlags)) i else i + 1
        if (paramNum == oneBasedParamIndex) return reg
        val t = parameterTypes[i].toString()
        reg += if (t == "J" || t == "D") 2 else 1
    }
    return reg
}

internal fun Method.stringConstants(): Set<String> {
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

internal fun ClassDef.redexOriginalName(): String? {
    val f = fields.firstOrNull { it.name == "__redex_internal_original_name" } ?: return null
    return (f.initialValue as? StringEncodedValue)?.value
}

internal fun Method.jumpTargets(): Set<Int> {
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

internal fun List<Instruction>.branchTarget(index: Int): Int {
    val addresses = IntArray(size + 1)
    for (i in indices) addresses[i + 1] = addresses[i] + this[i].codeUnits
    val ins = this[index] as? OffsetInstruction ?: return -1
    val targetAddr = addresses[index] + ins.codeOffset
    for (i in indices) {
        if (addresses[i] == targetAddr) return i
    }
    return -1
}

internal fun Instruction.invokeRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

internal fun Instruction.writesRegister(target: Int): Boolean {
    val regA = (this as? OneRegisterInstruction)?.registerA ?: return false
    return (opcode.setsRegister() && regA == target) ||
        (opcode.setsWideRegister() && (regA == target || regA + 1 == target))
}

internal fun Instruction.referencesAnyRegister(targets: Set<Int>): Boolean {
    if (this is FiveRegisterInstruction || this is RegisterRangeInstruction) {
        if (invokeRegisters().any { it in targets }) return true
    }
    return when (this) {
        is ThreeRegisterInstruction -> registerA in targets || registerB in targets || registerC in targets
        is TwoRegisterInstruction -> registerA in targets || registerB in targets
        is OneRegisterInstruction -> registerA in targets
        else -> false
    }
}

internal fun List<Instruction>.hasBackwardJumpFromTail(tailStart: Int, boundaryInclusive: Int): Boolean {
    if (tailStart >= size) return false
    val addresses = IntArray(size + 1)
    for (i in indices) addresses[i + 1] = addresses[i] + this[i].codeUnits
    val indexAt = HashMap<Int, Int>(size * 2)
    for (i in indices) indexAt[addresses[i]] = i
    for (i in tailStart until size) {
        val ins = this[i]
        if (ins !is OffsetInstruction || ins.opcode == Opcode.FILL_ARRAY_DATA) continue
        val landing = indexAt[addresses[i] + ins.codeOffset] ?: continue
        if (ins.opcode == Opcode.PACKED_SWITCH || ins.opcode == Opcode.SPARSE_SWITCH) {
            val payload = this.getOrNull(landing) as? SwitchPayload ?: continue
            if (payload.switchElements.any { el ->
                    val targetIdx = indexAt[addresses[i] + el.offset]
                    targetIdx != null && targetIdx in 0..boundaryInclusive
                }
            ) {
                return true
            }
        } else if (landing in 0..boundaryInclusive) {
            return true
        }
    }
    return false
}

internal fun MutableMethod.indexAfterSuperCall(methodName: String): Int {
    val insns = implementation?.instructions?.toList().orEmpty()
    if (methodName == "<init>") {
        val selfReg = parameterRegister(0)
        for (i in insns.indices) {
            val ins = insns[i]
            if (ins.opcode == Opcode.INVOKE_DIRECT || ins.opcode == Opcode.INVOKE_DIRECT_RANGE) {
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.name == "<init>" && ins.invokeRegisters().firstOrNull() == selfReg) {
                    return i + 1
                }
            }
        }
        return 0
    }
    for (i in insns.indices) {
        val ins = insns[i]
        if (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) {
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.name == methodName) return i + 1
        }
    }
    return 0
}

/**
 * Walks up the class hierarchy from [startClass] to find the first concrete implementation
 * of [methodName] with matching [paramTypes].
 */
internal fun declaredInHierarchy(
    startClass: String,
    methodName: String,
    vararg paramTypes: String,
): MutableMethod {
    val wanted = paramTypes.toList()
    var current: String? = startClass
    var depth = 0
    while (current != null && depth++ < 20) {
        val cls = classDefByOrNull(current) ?: break
        val match = cls.methods.firstOrNull { m ->
            m.name == methodName &&
                m.parameterTypes.map { it.toString() } == wanted &&
                m.implementation != null
        }
        if (match != null) {
            return mutableClassDefBy(cls).methods.first { it.hookId() == match.hookId() }
        }
        current = cls.superclass
    }
    throw PatchException("Messenger: Could not find $methodName(${wanted.joinToString("")}) in hierarchy of $startClass")
}

/**
 * Ensures MessengerApplication.onCreate (or its concrete Application superclass onCreate) invokes
 * MessengerRuntime.onApplicationCreate(Application) once, and ensures M4aAppComponentFactory
 * lets app.zaxor.extension.messenger.* activities launch even during cold start.
 */
internal fun ensureMessengerLifecycleHooked(): MutableMethod {
    val state = messengerRunState()
    ensureComponentFactoryBypassed()
    state.appOnCreateMethod?.let { return it }

    val appCls = mutableClassDefByOrNull(APP_CLASS)
        ?: throw PatchException("Messenger: Missing $APP_CLASS")

    val existingOnCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    }
    val targetMethod: MutableMethod = if (existingOnCreate != null) {
        existingOnCreate
    } else {
        // Synthesize MessengerApplication.onCreate() calling super.onCreate() with 2 registers (v0 + p0).
        val superType = appCls.superclass ?: "Landroid/app/Application;"
        val impl = MutableMethodImplementation(2)
        val synthesized = ImmutableMethod(
            APP_CLASS,
            "onCreate",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            impl,
        ).toMutable()
        synthesized.addInstructions(
            0,
            """
                invoke-super {p0}, $superType->onCreate()V
                return-void
            """.trimIndent(),
        )
        appCls.methods.add(synthesized)
        synthesized
    }

    if (!state.lifecycleHooked) {
        val insertIdx = targetMethod.indexAfterSuperCall("onCreate")
        targetMethod.addInstruction(
            insertIdx,
            "invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )
        state.lifecycleHooked = true
    }
    state.appOnCreateMethod = targetMethod
    return targetMethod
}

/**
 * Hooks M4aAppComponentFactory.instantiateActivity so launching MessengerSettingsActivity on a cold
 * process never gets hijacked into Meta's FbMainActivity splash screen.
 */
internal fun ensureComponentFactoryBypassed() {
    val state = messengerRunState()
    if (state.factoryHooked) return
    val factoryCls = mutableClassDefByOrNull(COMPONENT_FACTORY_CLASS) ?: return
    val instAct = factoryCls.methods.firstOrNull { m ->
        m.name == "instantiateActivity" &&
            m.parameterTypes.map { it.toString() } == listOf(
                "Ljava/lang/ClassLoader;",
                "Ljava/lang/String;",
                "Landroid/content/Intent;",
            ) &&
            m.returnType == "Landroid/app/Activity;" &&
            m.implementation != null
    } ?: return

    if (instAct.localRegisterCount() < 1) return
    val origFirst = instAct.getInstruction(0)
    instAct.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p1 .. p3}, $RUNTIME_CLASS->tryInstantiateExtensionActivity(Ljava/lang/ClassLoader;Ljava/lang/String;Landroid/content/Intent;)Landroid/app/Activity;
            move-result-object v0
            if-eqz v0, :stock_instantiate
            return-object v0
        """.trimIndent(),
        ExternalLabel("stock_instantiate", origFirst),
    )
    state.factoryHooked = true
}

internal fun markMessengerFeatureApplied(featureId: String) {
    val state = messengerRunState()
    if (!state.markedFeatures.add(featureId)) return
    val onCreate = ensureMessengerLifecycleHooked()
    if (onCreate.localRegisterCount() < 1) {
        throw PatchException("Messenger: Application.onCreate needs at least 1 local register")
    }
    // Insert at index 0 (before super.onCreate) so no post-super local register can ever be clobbered
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $RUNTIME_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applyMessengerDefault(key: String, value: String) {
    val pair = "$key=$value"
    val state = messengerRunState()
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = ensureMessengerLifecycleHooked()
    if (onCreate.localRegisterCount() < 1) {
        throw PatchException("Messenger: Application.onCreate needs at least 1 local register")
    }
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$pair"
            invoke-static {v0}, $RUNTIME_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Decodes Redex static `(I)String` switch tables once per patching run so plugin kill-switches stored
 * in Redex string pools are discovered identically to literal `const-string` loads.
 */
internal fun redexStringTables(): Map<String, Map<Int, String>> {
    val state = messengerRunState()
    state.redexStringTables?.let { return it }
    val tables = LinkedHashMap<String, Map<Int, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (method in cls.methods) {
            if (!AccessFlags.STATIC.isSet(method.accessFlags) ||
                method.returnType != "Ljava/lang/String;" ||
                method.parameterTypes.size != 1 ||
                method.parameterTypes[0].toString() != "I"
            ) continue
            val code = method.implementation?.instructions?.toList() ?: continue
            val first = code.firstOrNull() ?: continue
            if (first.opcode != Opcode.PACKED_SWITCH && first.opcode != Opcode.SPARSE_SWITCH) continue
            val switchIns = first as? OffsetInstruction ?: continue
            val addresses = IntArray(code.size + 1)
            for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
            val indexAt = HashMap<Int, Int>(code.size * 2)
            for (i in code.indices) indexAt[addresses[i]] = i
            val payload = indexAt[switchIns.codeOffset]?.let(code::get) as? SwitchPayload ?: continue
            val cases = HashMap<Int, String>(payload.switchElements.size * 2)
            for (el in payload.switchElements) {
                val at = indexAt[el.offset] ?: continue
                val load = code[at]
                val ret = code.getOrNull(at + 1) ?: continue
                if ((load.opcode == Opcode.CONST_STRING || load.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ret.opcode == Opcode.RETURN_OBJECT &&
                    (ret as OneRegisterInstruction).registerA == (load as OneRegisterInstruction).registerA
                ) {
                    val str = ((load as ReferenceInstruction).reference as? StringReference)?.string
                    if (str != null) cases[el.key] = str
                }
            }
            if (cases.isNotEmpty()) {
                tables[method.hookId()] = cases
            }
        }
    }
    state.redexStringTables = tables
    return tables
}

internal fun Method.allResolvedStrings(tables: Map<String, Map<Int, String>>): Set<String> {
    val code = implementation?.instructions?.toList() ?: return emptySet()
    val out = LinkedHashSet<String>()
    for (i in code.indices) {
        val ins = code[i]
        if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string?.let(out::add)
        } else if (ins.opcode == Opcode.INVOKE_STATIC && i > 0) {
            val call = ins as? FiveRegisterInstruction ?: continue
            if (call.registerCount != 1) continue
            val ref = ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ?: continue
            val table = tables[ref] ?: continue
            val prev = code[i - 1]
            if (prev.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
                (prev as? OneRegisterInstruction)?.registerA == call.registerC
            ) {
                val key = (prev as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                table[key]?.let(out::add)
            }
        }
    }
    return out
}

/**
 * Dynamically discovers and hooks Meta plugin composite kill-switch boolean gates matching [anchors]
 * (both direct string literals and Redex string-table lookups) WITHOUT hardcoding any obfuscated
 * sentinel class name! Reads the composite's own cached field & disabled sentinel directly from each
 * gate's validated bytecode structure.
 *
 * @return number of plugin gate methods hooked
 */
internal fun hookPluginGates(
    featureId: String,
    anchors: Set<String>,
    required: Boolean = true,
): Int {
    val tables = redexStringTables()
    val state = messengerRunState()
    val matches = mutableListOf<Pair<ClassDef, Method>>()

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (method in cls.methods) {
            val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
            val isPluginGateSig = method.returnType == "Z" &&
                method.implementation != null &&
                (method.parameterTypes.isEmpty() ||
                    (isStatic && method.parameterTypes.size == 1 && method.parameterTypes[0].toString() == cls.type))
            if (!isPluginGateSig) continue
            val strings = method.allResolvedStrings(tables)
            if (strings.any { it in anchors }) {
                matches.add(cls to method)
            }
        }
    }

    var hooked = 0
    for ((cls, method) in matches) {
        val id = method.hookId()
        if (!state.hookedPluginGateMethods.add("$featureId::$id")) continue
        val mutable = mutableClassDefBy(cls).methods.first { it.hookId() == id }
        if (mutable.injectDynamicPluginGate(featureId)) {
            hooked++
        }
    }

    if (required && hooked == 0) {
        throw PatchException("Messenger [$featureId]: No plugin gate matched anchors $anchors")
    }
    return hooked
}

/**
 * Validates the composite plugin cache gate shape (head IGET_OBJECT cache read + tail
 * IGET_OBJECT / SGET_OBJECT sentinel / IF_EQ / RETURN / RETURN) and injects a live toggle check.
 * Falls back cleanly to a simple boolean return guard for non-cached `()Z` kill-switch methods.
 */
internal fun MutableMethod.injectDynamicPluginGate(featureId: String): Boolean {
    if (localRegisterCount() < 1) return false
    val code = implementation?.instructions?.toList() ?: return false
    if (code.isEmpty()) return false

    val head = if (code.first().opcode == Opcode.MOVE_OBJECT_FROM16) 1 else 0
    val tail = if (code.size >= 5) code.takeLast(5) else emptyList()
    val hasSelf = !AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.size == 1
    val isCachedComposite = hasSelf && tail.size == 5 &&
        code.getOrNull(head)?.opcode == Opcode.IGET_OBJECT &&
        tail.map { it.opcode } == listOf(
            Opcode.IGET_OBJECT,
            Opcode.SGET_OBJECT,
            Opcode.IF_EQ,
            Opcode.RETURN,
            Opcode.RETURN,
        ) &&
        (tail[0] as? ReferenceInstruction)?.reference == (code[head] as? ReferenceInstruction)?.reference

    val self = implementation!!.registerCount - 1
    val requiredLocals = if (self < 16) 1 else 2
    if (isCachedComposite && localRegisterCount() >= requiredLocals) {
        val cacheField = (code[head] as ReferenceInstruction).reference
        val disabledSentinel = (tail[1] as ReferenceInstruction).reference
        val (readCache, writeCache) = if (self < 16) {
            "iget-object v0, v$self, $cacheField" to "iput-object v0, v$self, $cacheField"
        } else {
            "move-object/from16 v0, v$self\niget-object v0, v0, $cacheField" to
                "move-object/from16 v1, v$self\niput-object v0, v1, $cacheField"
        }
        addInstructionsWithLabels(
            0,
            """
                $readCache
                if-nez v0, :stock_gate
                const-string v0, "$featureId"
                invoke-static {v0}, $RUNTIME_CLASS->isFeatureEnabled(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :stock_gate
                sget-object v0, $disabledSentinel
                $writeCache
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("stock_gate", getInstruction(0)),
        )
        return true
    }

    // Standard non-cached boolean kill switch
    addInstructionsWithLabels(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $RUNTIME_CLASS->isFeatureEnabled(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :stock_gate
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("stock_gate", getInstruction(0)),
    )
    return true
}

/**
 * Prepends a live toggle guard at index 0 of a void, boolean, or object-returning method.
 */
internal fun MutableMethod.injectRuntimeGuard(
    runtimeBooleanMethod: String,
    earlyReturnSmali: String,
) {
    injectStaticGuard(RUNTIME_CLASS, runtimeBooleanMethod, earlyReturnSmali)
}

/**
 * Prepends a live toggle guard calling any 0-arg boolean static helper on [helperClass].
 */
internal fun MutableMethod.injectStaticGuard(
    helperClass: String,
    booleanMethodName: String,
    earlyReturnSmali: String,
) {
    if (localRegisterCount() < 1) {
        throw PatchException("Messenger: Method ${hookId()} has no scratch local register for guard")
    }
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $helperClass->$booleanMethodName()Z
            move-result v0
            if-eqz v0, :stock_behavior
            $earlyReturnSmali
        """.trimIndent(),
        ExternalLabel("stock_behavior", getInstruction(0)),
    )
}

/**
 * Hooks MediaViewFragment's View Once factory methods (containing "is_view_once_message" & "should_block_screenshots")
 * exactly once per patch run so both AllowScreenshotsPatch and SaveQuicksnapViewOncePatch can sanitize arguments cleanly.
 */
internal fun ensureMediaViewFragmentHooked(): Boolean {
    val state = messengerRunState()
    if (state.mediaViewFragmentHooked) return true
    val cls = mutableClassDefByOrNull(MEDIA_VIEW_FRAGMENT_CLASS) ?: return false
    var hooked = 0
    for (m in cls.methods) {
        if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
        if (m.returnType != MEDIA_VIEW_FRAGMENT_CLASS || m.implementation == null) continue
        val strings = m.stringConstants()
        if ("is_view_once_message" !in strings || "should_block_screenshots" !in strings) continue
        val code = m.implementation!!.instructions.toList()
        val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
        for (retIdx in retIndices.sortedDescending()) {
            val retReg = (code[retIdx] as OneRegisterInstruction).registerA
            m.replaceInstruction(
                retIdx,
                "invoke-static/range {v$retReg .. v$retReg}, $QUICKSNAP_CLASS->onMediaViewFragmentCreated(Ljava/lang/Object;)V",
            )
            m.addInstruction(retIdx + 1, "return-object v$retReg")
            hooked++
        }
    }
    if (hooked > 0) {
        state.mediaViewFragmentHooked = true
        return true
    }
    return false
}

/**
 * Hooks ExecuteEphemeralMediaAction GraphQL reporter (e.g. X.82M.A00(FbUserSession, 82M, String msgId, String actionType)V)
 * once per patch run so both QuicksnapViewOnceReplayPatch ("SEEN"/"REPLAY") and AllowScreenshotsPatch ("SCREENSHOT")
 * neutralize server notifications cleanly without duplicate hooks.
 */
internal fun ensureEphemeralMediaActionHooked(): Boolean {
    val state = messengerRunState()
    if (state.ephemeralMediaActionHooked) return true
    val targets = LinkedHashSet<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.returnType != "V" || m.implementation == null) continue
            if (m.localRegisterCount() < 1) continue
            val strings = m.stringConstants()
            if ("ExecuteEphemeralMediaAction" in strings && "action_type" in strings) {
                targets.add(cls.type to m.hookId())
            }
        }
    }
    var hooked = 0
    for ((clsType, methodId) in targets) {
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
        val lastStringPos = m.parameterTypes.indexOfLast { it.toString() == "Ljava/lang/String;" }
        if (lastStringPos < 0) continue
        val paramIndex = if (isStatic) lastStringPos else lastStringPos + 1
        val actionReg = m.parameterRegister(paramIndex)
        m.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, v$actionReg
                invoke-static {v0}, $QUICKSNAP_CLASS->shouldBlockEphemeralAction(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :stock_ephemeral_action
                return-void
            """.trimIndent(),
            ExternalLabel("stock_ephemeral_action", m.getInstruction(0)),
        )
        hooked++
    }
    if (hooked > 0) {
        state.ephemeralMediaActionHooked = true
        return true
    }
    return false
}

/**
 * Hooks MessengerTabConfigurationCreator.createTabConfiguration once per run so HideStoriesTab,
 * ShowHiddenTabs, HidePeopleTab, HideNotificationsTab, and RemoveMetaAi all filter/inject tabs cleanly.
 */
internal fun ensureTabConfigHooked(): Boolean {
    val state = messengerRunState()
    if (state.tabConfigHooked) return true
    var target: Pair<String, String>? = null
    classDefForEach { cls ->
        if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            if (m.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;", FB_USER_SESSION)) continue
            if ("MessengerTabConfigurationCreator.createTabConfiguration" in m.stringConstants()) {
                target = cls.type to m.hookId()
                break
            }
        }
    }
    val (clsType, methodId) = target ?: return false
    val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
    val code = m.implementation!!.instructions.toList()
    // Find trailing invoke-direct <Config>-><init>(Ljava/util/List;Ljava/util/List;)V
    val ctorIdx = code.indexOfLast { ins ->
        ins.opcode == Opcode.INVOKE_DIRECT &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.name == "<init>" && ref.parameterTypes.map { it.toString() } ==
                    listOf("Ljava/util/List;", "Ljava/util/List;")
            } == true
    }
    if (ctorIdx < 0) return false
    val regs = code[ctorIdx].invokeRegisters()
    if (regs.size < 3) return false
    val listReg = regs[1]
    // Find new-instance right before or preceding ctorIdx so we insert safely before it
    var insertAt = ctorIdx
    for (i in (ctorIdx - 1) downTo 0) {
        if (code[i].opcode == Opcode.NEW_INSTANCE &&
            (code[i] as OneRegisterInstruction).registerA == regs[0]
        ) {
            insertAt = i
            break
        }
    }
    m.addInstructions(
        insertAt,
        """
            invoke-static/range {v$listReg .. v$listReg}, $APPEARANCE_NAV_CLASS->filterAndInjectTabs(Ljava/util/List;)Ljava/util/List;
            move-result-object v$listReg
        """.trimIndent(),
    )
    state.tabConfigHooked = true
    return true
}

/**
 * Hooks the 2 call-button builders ("audio_call_button", "video_call_button") and all their list callers
 * once per run so HideCallButtonsPatch and ConfirmBeforeCallPatch coexist with zero duplicate hooks.
 */
internal fun ensureCallButtonsHooked(): Boolean {
    val state = messengerRunState()
    if (state.callButtonsHooked) return true
    var audioBuilder: Pair<String, String>? = null
    var videoBuilder: Pair<String, String>? = null
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.implementation == null || m.returnType == "V" || m.returnType.length <= 1) continue
            val params = m.parameterTypes.map { it.toString() }
            if (THREAD_KEY_TYPE !in params) continue
            val strs = m.stringConstants()
            if (audioBuilder == null && "audio_call_button" in strs && "video_call_button" !in strs) {
                audioBuilder = cls.type to m.hookId()
            } else if (videoBuilder == null && "video_call_button" in strs && "audio_call_button" !in strs) {
                videoBuilder = cls.type to m.hookId()
            }
        }
    }
    val audio = audioBuilder ?: return false
    val video = videoBuilder ?: return false
    val audioMethodId = audio.second
    val videoMethodId = video.second

    // 1) Hook both builders at return-object to wrap click listeners for ConfirmBeforeCall
    var hooked = 0
    for ((pair, isVideo) in listOf(audio to false, video to true)) {
        val m = mutableClassDefBy(pair.first).methods.first { it.hookId() == pair.second }
        if (m.localRegisterCount() < 1) continue
        val code = m.implementation!!.instructions.toList()
        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
        val vidFlag = if (isVideo) "0x1" else "0x0"
        val retType = m.returnType
        for (retIdx in rets.sortedDescending()) {
            val retReg = (code[retIdx] as OneRegisterInstruction).registerA
            if (retReg < 16) {
                val scratch = if (retReg != 0) 0 else if (m.localRegisterCount() >= 2) 1 else continue
                m.replaceInstruction(retIdx, "const/4 v$scratch, $vidFlag")
                m.addInstructions(
                    retIdx + 1,
                    """
                        invoke-static {v$retReg, v$scratch}, $PRIVACY_SAFETY_CLASS->wrapCallButtonConfirm(Ljava/lang/Object;Z)Ljava/lang/Object;
                        move-result-object v$retReg
                        check-cast v$retReg, $retType
                        return-object v$retReg
                    """.trimIndent(),
                )
                hooked++
            } else if (m.localRegisterCount() >= 2) {
                m.replaceInstruction(retIdx, "move-object/from16 v0, v$retReg")
                m.addInstructions(
                    retIdx + 1,
                    """
                        const/4 v1, $vidFlag
                        invoke-static {v0, v1}, $PRIVACY_SAFETY_CLASS->wrapCallButtonConfirm(Ljava/lang/Object;Z)Ljava/lang/Object;
                        move-result-object v0
                        check-cast v0, $retType
                        return-object v0
                    """.trimIndent(),
                )
                hooked++
            }
        }
    }

    // 2) Hook every caller of BOTH builders that returns a List / ImmutableList to filter call buttons
    val listCallers = LinkedHashSet<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.implementation == null) continue
            if (m.returnType != IMMUTABLE_LIST && m.returnType != "Ljava/util/List;") continue
            val called = m.implementation!!.instructions.mapNotNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
            }.toSet()
            if (audioMethodId in called && videoMethodId in called) {
                listCallers.add(cls.type to m.hookId())
            }
        }
    }
    for ((clsType, methodId) in listCallers) {
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val retType = m.returnType
        val code = m.implementation!!.instructions.toList()
        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
        for (retIdx in rets.sortedDescending()) {
            val retReg = (code[retIdx] as OneRegisterInstruction).registerA
            m.replaceInstruction(
                retIdx,
                "invoke-static/range {v$retReg .. v$retReg}, $PRIVACY_SAFETY_CLASS->filterCallButtonsFromList(Ljava/lang/Object;)Ljava/lang/Object;",
            )
            m.addInstructions(
                retIdx + 1,
                """
                    move-result-object v$retReg
                    check-cast v$retReg, $retType
                    return-object v$retReg
                """.trimIndent(),
            )
            hooked++
        }
    }
    if (hooked > 0) {
        state.callButtonsHooked = true
        return true
    }
    return false
}

/**
 * Hooks the 4-color story ring mount spec and its Drawable.draw(Canvas) drawArc call once per run.
 */
internal fun ensureStoryRingHooked(): Boolean {
    val state = messengerRunState()
    if (state.storyRingHooked) return true
    val ringColors = setOf("#0099FF", "#A033FF", "#FF5280", "#FF7061")
    var mountSpec: Pair<String, String>? = null
    var drawableType: String? = null
    classDefForEach { cls ->
        if (mountSpec != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val allStrs = cls.methods.flatMap { it.stringConstants() }.toSet()
        if (!ringColors.all { it in allStrs }) return@classDefForEach
        val create = cls.methods.firstOrNull {
            it.name == "onCreateMountContent" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
                it.implementation != null
        } ?: return@classDefForEach
        val newIns = create.implementation!!.instructions.firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
            ?: return@classDefForEach
        val dType = ((newIns as ReferenceInstruction).reference as? TypeReference)?.type ?: return@classDefForEach
        mountSpec = cls.type to create.hookId()
        drawableType = dType
    }
    val (specCls, specMethodId) = mountSpec ?: return false
    val dType = drawableType ?: return false
    val drawableCls = mutableClassDefByOrNull(dType) ?: return false
    val drawMethod = drawableCls.methods.firstOrNull {
        it.name == "draw" && it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/graphics/Canvas;") &&
            it.implementation != null
    } ?: return false

    // Hook mount spec return-object to register created drawable
    val createM = mutableClassDefBy(specCls).methods.first { it.hookId() == specMethodId }
    val createCode = createM.implementation!!.instructions.toList()
    val retIdx = createCode.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (retIdx < 0) return false
    val retReg = (createCode[retIdx] as OneRegisterInstruction).registerA
    createM.replaceInstruction(
        retIdx,
        "invoke-static/range {v$retReg .. v$retReg}, $APPEARANCE_NAV_CLASS->registerStoryRingDrawable(Ljava/lang/Object;)V",
    )
    createM.addInstruction(retIdx + 1, "return-object v$retReg")

    // Replace Canvas.drawArc range call inside Drawable.draw(Canvas) with 7-arg static wrapper
    val drawCode = drawMethod.implementation!!.instructions.toList()
    val arcIdx = drawCode.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
            "Landroid/graphics/Canvas;->drawArc(Landroid/graphics/RectF;FFZLandroid/graphics/Paint;)V"
    }
    if (arcIdx < 0) return false
    val range = drawCode[arcIdx] as RegisterRangeInstruction
    val selfReg = drawMethod.parameterRegister(0)
    if (range.startRegister + range.registerCount != selfReg) return false
    drawMethod.replaceInstruction(
        arcIdx,
        "invoke-static/range {v${range.startRegister} .. v$selfReg}, $APPEARANCE_NAV_CLASS->drawStoryRingArc(Landroid/graphics/Canvas;Landroid/graphics/RectF;FFZLandroid/graphics/Paint;Ljava/lang/Object;)V",
    )
    state.storyRingHooked = true
    return true
}

/**
 * Hooks Messenger's Search Section constructor (flexible 7/8-param for 588/589+) and PYMK result constructor once per run.
 */
internal fun ensureSearchSectionsHooked(): Boolean {
    val state = messengerRunState()
    if (state.searchSectionsHooked) return true
    var sectionEnumType: String? = null
    var pymkResultType: String? = null
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (sectionEnumType == null && cls.superclass == "Ljava/lang/Enum;") {
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" }
            val strs = clinit?.stringConstants().orEmpty()
            if ("NULL_STATE_AI_BOTS" in strs && "NULL_STATE_SUGGESTIONS" in strs) {
                sectionEnumType = cls.type
            }
        }
        if (pymkResultType == null) {
            for (m in cls.methods) {
                val strs = m.stringConstants()
                if ("PeopleYouMayKnowSectionDataSource" in strs && "Failed to load people you may know" in strs) {
                    val ret = m.returnType
                    if (ret.startsWith("L") && ret != "Ljava/lang/Object;") {
                        pymkResultType = ret
                    }
                }
            }
        }
    }
    var hooked = 0
    val enumType = sectionEnumType
    if (enumType != null) {
        val ctors = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "<init>" || m.implementation == null) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size >= 6 && pts[0] == enumType && pts[1] == IMMUTABLE_LIST) {
                    ctors.add(cls.type to m.hookId())
                }
            }
        }
        for ((clsType, methodId) in ctors) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val enumReg = m.parameterRegister(1)
            val listReg = m.parameterRegister(2)
            val afterSuper = m.indexAfterSuperCall("<init>")
            if (enumReg < 16 && listReg < 16) {
                m.addInstructions(
                    afterSuper,
                    """
                        invoke-static {v$enumReg, v$listReg}, $APPEARANCE_NAV_CLASS->filterSearchSectionItems(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$listReg
                        check-cast v$listReg, $IMMUTABLE_LIST
                    """.trimIndent(),
                )
                hooked++
            }
        }
    }
    val pymkType = pymkResultType
    if (pymkType != null) {
        val pymkCls = mutableClassDefByOrNull(pymkType)
        val ctor = pymkCls?.methods?.firstOrNull {
            it.name == "<init>" && it.implementation != null &&
                it.parameterTypes.firstOrNull()?.toString() == IMMUTABLE_LIST
        }
        if (ctor != null) {
            val listReg = ctor.parameterRegister(1)
            val afterSuper = ctor.indexAfterSuperCall("<init>")
            ctor.addInstructions(
                afterSuper,
                """
                    invoke-static/range {v$listReg .. v$listReg}, $APPEARANCE_NAV_CLASS->filterPymkSearchList(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$listReg
                    check-cast v$listReg, $IMMUTABLE_LIST
                """.trimIndent(),
            )
            hooked++
        }
    }
    if (hooked > 0) {
        state.searchSectionsHooked = true
        return true
    }
    return false
}

/**
 * Shared Wave 3 seam: hooks MsysThreadViewFragment.onViewCreated(View, Bundle)V once per patch run
 * to notify MessengerInboxAndChatHelpers.onMsysChatViewCreated(Object, View)V.
 */
internal fun ensureMsysChatViewCreatedHooked(): Boolean {
    val state = messengerRunState()
    if (state.msysChatViewCreatedHooked) return true
    var target: Pair<String, String>? = null
    classDefForEach { cls ->
        if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (cls.redexOriginalName() != "MsysThreadViewFragment") return@classDefForEach
        val m = cls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == "onViewCreated" &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                it.implementation != null
        }
        if (m != null) target = cls.type to m.hookId()
    }
    val (clsType, methodId) = target ?: return false
    val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
    val p0 = m.parameterRegister(0)
    val p1 = m.parameterRegister(1)
    val code = m.implementation!!.instructions.toList()
    val paramsWritten = code.any { ins ->
        ins.writesRegister(p0) || ins.writesRegister(p1)
    }
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
    if (!paramsWritten && returns.isNotEmpty() && p1 == p0 + 1) {
        // Hook at return-void so super.onViewCreated and fragment.threadKey are already initialized
        for (retIdx in returns.sortedDescending()) {
            m.replaceInstruction(
                retIdx,
                "invoke-static/range {v$p0 .. v$p1}, $INBOX_CHAT_CLASS->onMsysChatViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
            )
            m.addInstruction(retIdx + 1, "return-void")
        }
    } else {
        m.addInstruction(
            0,
            "invoke-static/range {p0 .. p1}, $INBOX_CHAT_CLASS->onMsysChatViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )
    }
    state.msysChatViewCreatedHooked = true
    return true
}

/**
 * Shared Wave 3 seam: hooks ThreadListItemSupplierImplementation's inbox item list once per run
 * for HideChosenChats, HideJoinedCommunityChats, and PinMoreChats.
 */
internal fun ensureInboxThreadListFilterHooked(): Boolean {
    val state = messengerRunState()
    if (state.inboxThreadListFilterHooked) return true
    val supplierType = "Lcom/facebook/messaging/msys/threadlist/plugins/core/itemsupplier/ThreadListItemSupplierImplementation;"
    val cls = classDefByOrNull(supplierType) ?: return false
    val getItems = cls.methods.firstOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.isEmpty() &&
            it.returnType == IMMUTABLE_LIST &&
            it.implementation != null &&
            "ThreadListItemSupplierImplementation.getInboxItems" in it.stringConstants()
    } ?: return false

    val m = mutableClassDefBy(cls).methods.first { it.hookId() == getItems.hookId() }
    val code = m.implementation!!.instructions.toList()
    // Prefer hooking immediately after ThreadListClientFilter returns the ImmutableList of ThreadSummary
    val filterIdx = code.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_INTERFACE &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.definingClass.endsWith("ThreadListClientFilter;") && ref.returnType == IMMUTABLE_LIST
            } == true
    }
    if (filterIdx >= 0 && code.getOrNull(filterIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
        val listReg = (code[filterIdx + 1] as OneRegisterInstruction).registerA
        m.addInstructions(
            filterIdx + 2,
            """
                invoke-static/range {v$listReg .. v$listReg}, $INBOX_CHAT_CLASS->filterInboxThreadSummaries(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$listReg
                check-cast v$listReg, $IMMUTABLE_LIST
            """.trimIndent(),
        )
        state.inboxThreadListFilterHooked = true
        return true
    }
    // Fallback: wrap return-object of getInboxItems
    val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
    if (rets.isEmpty()) return false
    for (retIdx in rets.sortedDescending()) {
        val listReg = (code[retIdx] as OneRegisterInstruction).registerA
        m.replaceInstruction(
            retIdx,
            "invoke-static/range {v$listReg .. v$listReg}, $INBOX_CHAT_CLASS->filterInboxThreadSummaries(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        m.addInstructions(
            retIdx + 1,
            """
                move-result-object v$listReg
                check-cast v$listReg, $IMMUTABLE_LIST
                return-object v$listReg
            """.trimIndent(),
        )
    }
    state.inboxThreadListFilterHooked = true
    return true
}

/**
 * Shared Wave 3 seam: hooks the chat-list long-press menu's ()ArrayList builder once per run.
 */
internal fun ensureChatLongPressMenuHooked(): Boolean {
    val state = messengerRunState()
    if (state.chatLongPressMenuHooked) return true
    var menuClassType: String? = null
    classDefForEach { cls ->
        if (menuClassType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            val code = m.implementation?.instructions?.toList() ?: continue
            for (i in code.indices) {
                val str = ((code[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
                if (str != "MenuItems") continue
                for (j in i + 1 until minOf(code.size, i + 10)) {
                    if (code[j].opcode != Opcode.NEW_INSTANCE) continue
                    val candType = ((code[j] as ReferenceInstruction).reference as? TypeReference)?.type ?: continue
                    val candCls = classDefByOrNull(candType) ?: continue
                    val listBuilders = candCls.methods.filter {
                        !AccessFlags.STATIC.isSet(it.accessFlags) &&
                            it.parameterTypes.isEmpty() &&
                            it.returnType == "Ljava/util/ArrayList;" &&
                            it.implementation != null
                    }
                    val tapHandlers = candCls.methods.filter {
                        !AccessFlags.STATIC.isSet(it.accessFlags) &&
                            it.parameterTypes.map { p -> p.toString() } == listOf("I") &&
                            it.returnType == "V" &&
                            it.implementation != null
                    }
                    if (listBuilders.size == 1 && tapHandlers.size == 1) {
                        menuClassType = candType
                        break
                    }
                }
                if (menuClassType != null) break
            }
            if (menuClassType != null) break
        }
    }
    val type = menuClassType ?: return false
    val mutCls = mutableClassDefBy(type)
    val builder = mutCls.methods.firstOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/util/ArrayList;" &&
            it.implementation != null
    } ?: return false
    val code = builder.implementation!!.instructions.toList()
    val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
    if (rets.isEmpty()) return false
    for (retIdx in rets.sortedDescending()) {
        val retReg = (code[retIdx] as OneRegisterInstruction).registerA
        builder.replaceInstruction(
            retIdx,
            "invoke-static/range {v$retReg .. v$retReg}, $MEDIA_MENUS_CLASS->filterChatLongPressRows(Ljava/util/ArrayList;)V",
        )
        builder.addInstruction(retIdx + 1, "return-object v$retReg")
    }
    state.chatLongPressMenuHooked = true
    return true
}

/**
 * Shared Wave 3 seam: installs all 5 non-obfuscated WebRTC/OverlayConfig Java audio hooks once per run
 * for RecordCallsPatch and LiveCaptionsOnCallsPatch.
 */
internal fun ensureCallAudioPipelineHooked(): Boolean {
    val state = messengerRunState()
    if (state.callAudioPipelineHooked) return true
    var holderOk = false
    var startOk = false
    var stopOk = false
    var farOk = false
    var nearOk = false

    // 1) OverlayConfigManagerHolder.<init>(ArrayList)V -> appendJavaAudioOverlayLayer(ArrayList)V
    val holderCls = mutableClassDefByOrNull("Lcom/facebook/rsys/overlayconfigmanager/OverlayConfigManagerHolder;")
    val holderCtor = holderCls?.methods?.firstOrNull {
        it.name == "<init>" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/util/ArrayList;") &&
            it.implementation != null
    }
    if (holderCtor != null) {
        val afterSuper = holderCtor.indexAfterSuperCall("<init>")
        holderCtor.addInstruction(
            afterSuper,
            "invoke-static/range {p1 .. p1}, $SYSTEM_CALLS_CLASS->appendJavaAudioOverlayLayer(Ljava/util/ArrayList;)V",
        )
        holderOk = true
    }

    // 2) WebRtcAudioTrack.startPlayout()Z & stopPlayout()Z
    val trackCls = mutableClassDefByOrNull("Lorg/webrtc/voiceengine/WebRtcAudioTrack;")
    val startPlayout = trackCls?.methods?.firstOrNull {
        it.name == "startPlayout" && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
    }
    if (startPlayout != null) {
        val code = startPlayout.implementation!!.instructions.toList()
        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN }
        for (retIdx in rets.sortedDescending()) {
            val retReg = (code[retIdx] as OneRegisterInstruction).registerA
            startPlayout.addInstructionsWithLabels(
                retIdx,
                """
                    if-eqz v$retReg, :zaxor_skip_playout_start
                    invoke-static {}, $SYSTEM_CALLS_CLASS->onCallPlayoutStarted()V
                """.trimIndent(),
                ExternalLabel("zaxor_skip_playout_start", startPlayout.getInstruction(retIdx)),
            )
            startOk = true
        }
    }
    val stopPlayout = trackCls?.methods?.firstOrNull {
        it.name == "stopPlayout" && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
    }
    if (stopPlayout != null) {
        stopPlayout.addInstruction(0, "invoke-static {}, $SYSTEM_CALLS_CLASS->onCallPlayoutStopped()V")
        stopOk = true
    }

    // 3) Far-end PCM (WebRtcAudioTrack thread calling nativeGetPlayoutData + AudioTrack.write(ByteBuffer, I, I)I)
    // 4) Near-end PCM (WebRtcAudioRecord thread calling AudioRecord.read(ByteBuffer, I)I + nativeDataIsRecorded)
    var farTarget: Pair<String, String>? = null
    var nearTarget: Pair<String, String>? = null
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (!cls.type.startsWith("Lorg/webrtc/voiceengine/")) return@classDefForEach
        for (m in cls.methods) {
            if (m.name != "run" || m.parameterTypes.isNotEmpty() || m.implementation == null) continue
            val refs = m.implementation!!.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)
            }
            if (farTarget == null &&
                refs.any { it.name.contains("nativeGetPlayoutData") } &&
                refs.any {
                    it.definingClass == "Landroid/media/AudioTrack;" &&
                        it.name == "write" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/nio/ByteBuffer;", "I", "I")
                }
            ) {
                farTarget = cls.type to m.hookId()
            }
            if (nearTarget == null &&
                refs.any { it.name.contains("nativeDataIsRecorded") } &&
                refs.any {
                    it.definingClass == "Landroid/media/AudioRecord;" &&
                        it.name == "read" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/nio/ByteBuffer;", "I")
                }
            ) {
                nearTarget = cls.type to m.hookId()
            }
        }
    }

    farTarget?.let { (clsType, methodId) ->
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val writeSites = code.indices.filter { idx ->
            val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == "Landroid/media/AudioTrack;" &&
                ref.name == "write" &&
                ref.parameterTypes.map { p -> p.toString() } == listOf("Ljava/nio/ByteBuffer;", "I", "I")
        }
        for (idx in writeSites.sortedDescending()) {
            val regs = code[idx].invokeRegisters()
            if (regs.size >= 3) {
                val bufReg = regs[1]
                val sizeReg = regs[2]
                if (bufReg < 16 && sizeReg < 16) {
                    m.addInstruction(
                        idx,
                        "invoke-static {v$bufReg, v$sizeReg}, $SYSTEM_CALLS_CLASS->onFarEndPcm(Ljava/nio/ByteBuffer;I)V",
                    )
                    farOk = true
                } else if (sizeReg == bufReg + 1) {
                    m.addInstruction(
                        idx,
                        "invoke-static/range {v$bufReg .. v$sizeReg}, $SYSTEM_CALLS_CLASS->onFarEndPcm(Ljava/nio/ByteBuffer;I)V",
                    )
                    farOk = true
                }
            }
        }
    }

    nearTarget?.let { (clsType, methodId) ->
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val readSites = code.indices.filter { idx ->
            val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == "Landroid/media/AudioRecord;" &&
                ref.name == "read" &&
                ref.parameterTypes.map { p -> p.toString() } == listOf("Ljava/nio/ByteBuffer;", "I") &&
                code.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT
        }
        for (idx in readSites.sortedDescending()) {
            val regs = code[idx].invokeRegisters()
            val bytesReg = (code[idx + 1] as OneRegisterInstruction).registerA
            val bufReg = regs.getOrNull(1) ?: continue
            if (bufReg < 16 && bytesReg < 16) {
                m.addInstruction(
                    idx + 2,
                    "invoke-static {v$bufReg, v$bytesReg}, $SYSTEM_CALLS_CLASS->onNearEndPcm(Ljava/nio/ByteBuffer;I)V",
                )
                nearOk = true
            } else if (bytesReg == bufReg + 1) {
                m.addInstruction(
                    idx + 2,
                    "invoke-static/range {v$bufReg .. v$bytesReg}, $SYSTEM_CALLS_CLASS->onNearEndPcm(Ljava/nio/ByteBuffer;I)V",
                )
                nearOk = true
            }
        }
    }

    if (holderOk && startOk && stopOk && farOk && nearOk) {
        state.callAudioPipelineHooked = true
        return true
    }
    return false
}

/**
 * Shared Wave 3 seam: installs incoming-call ring/vibrate/foreground silencing hooks once per run
 * for both QuietIncomingCallsPatch and QuietModePatch.
 */
internal fun ensureQuietCallHooksInstalled(): Boolean {
    val state = messengerRunState()
    if (state.quietCallHooksInstalled) return true
    var hooked = 0

    var ringTarget: Pair<String, String>? = null
    classDefForEach { cls ->
        if (ringTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.name != "run" || m.parameterTypes.isNotEmpty() || m.implementation == null) continue
            val strs = m.stringConstants()
            if ("Maybe start ringing" in strs && "ringtone_disabled" in strs && "notifications_blocked" in strs) {
                ringTarget = cls.type to m.hookId()
                break
            }
        }
    }
    ringTarget?.let { (clsType, methodId) ->
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val alertSites = mutableListOf<Pair<Int, Int>>()
        for (marker in listOf("Maybe start ringing", "Maybe start vibrate")) {
            val logIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == marker
            }
            if (logIdx <= 0) continue
            val branchIdx = (logIdx - 1 downTo maxOf(0, logIdx - 8)).firstOrNull { idx ->
                code[idx].opcode == Opcode.IF_EQZ && code.branchTarget(idx) > logIdx
            }
            if (branchIdx != null) {
                val flagReg = (code[branchIdx] as OneRegisterInstruction).registerA
                alertSites.add(branchIdx to flagReg)
            }
        }
        for ((branchIdx, flagReg) in alertSites.sortedByDescending { it.first }) {
            m.addInstructions(
                branchIdx,
                """
                    invoke-static/range {v$flagReg .. v$flagReg}, $PRIVACY_SAFETY_CLASS->filterAllowCallAlert(Z)Z
                    move-result v$flagReg
                """.trimIndent(),
            )
            hooked++
        }
    }

    val rtcCls = classDefByOrNull("Lcom/facebook/rtc/notification/RtcNotificationForegroundService;")
    val fgPoster = rtcCls?.methods?.firstOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.size >= 2 &&
            m.parameterTypes[0].toString() == "Landroid/app/Notification;" &&
            m.parameterTypes[1].toString() == "Landroid/content/Context;" &&
            m.implementation?.instructions?.any { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "startForeground"
            } == true
    }
    if (fgPoster != null && fgPoster.localRegisterCount() >= 2) {
        val m = mutableClassDefBy(rtcCls).methods.first { it.hookId() == fgPoster.hookId() }
        val notifReg = m.parameterRegister(0)
        val ctxReg = m.parameterRegister(1)
        m.addInstructions(
            0,
            """
                move-object/from16 v0, v$notifReg
                move-object/from16 v1, v$ctxReg
                invoke-static {v0, v1}, $PRIVACY_SAFETY_CLASS->quietCallNotification(Landroid/app/Notification;Landroid/content/Context;)Landroid/app/Notification;
                move-result-object v0
                move-object/from16 v$notifReg, v0
            """.trimIndent(),
        )
        hooked++
    }

    if (hooked > 0) {
        state.quietCallHooksInstalled = true
        return true
    }
    return false
}

/**
 * Shared Wave 3 seam: hooks both chat title-bar button builders (legacy plugin bar + newer factory)
 * once per run for HideAddFriendPatch and MarkReadButtonPatch.
 */
internal fun ensureTitleBarButtonsHooked(): Boolean {
    val state = messengerRunState()
    if (state.titleBarButtonsHooked) return true
    var hooked = 0

    // 1) Older bar: method loading QR scanner plugin key calling AbstractCollection.iterator()
    var olderBar: Pair<String, String>? = null
    val detailsBuilders = LinkedHashSet<String>()
    val migScheme = "Lcom/facebook/mig/scheme/interfaces/MigColorScheme;"

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.implementation == null) continue
            val strs = m.stringConstants()
            if (olderBar == null &&
                "messaging.payments.core.qrscannerbutton.ThreadViewTitleBarQRScannerButtonImplementation" in strs
            ) {
                olderBar = cls.type to m.hookId()
            }
            if ("settings_button" in strs &&
                m.returnType.startsWith("L") &&
                m.parameterTypes.lastOrNull()?.toString() == migScheme
            ) {
                detailsBuilders.add("${cls.type}->${m.hookId()}")
            }
        }
    }

    olderBar?.let { (clsType, methodId) ->
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val iterIdx = code.indexOfLast { ins ->
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.definingClass == "Ljava/util/AbstractCollection;" && ref.name == "iterator"
            } == true
        }
        if (iterIdx >= 0) {
            val listReg = code[iterIdx].invokeRegisters().firstOrNull()
            if (listReg != null) {
                m.addInstruction(
                    iterIdx,
                    "invoke-static/range {v$listReg .. v$listReg}, $PRIVACY_CONTACTS_CLASS->blankAddFriendSlots(Ljava/util/List;)V",
                )
                hooked++
            }
        }
    }

    // 2) Newer factory: caller of details builder returning List / ImmutableList / Collection / Iterable
    if (detailsBuilders.isNotEmpty()) {
        val factoryCallers = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (cls.type to m.hookId() == olderBar) continue
                if (m.returnType !in setOf(IMMUTABLE_LIST, "Ljava/util/List;", "Ljava/util/Collection;", "Ljava/lang/Iterable;")) continue
                val callsDetails = impl.instructions.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" in detailsBuilders
                }
                if (callsDetails) factoryCallers.add(cls.type to m.hookId())
            }
        }
        for ((clsType, methodId) in factoryCallers) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val retType = m.returnType
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.sortedDescending()) {
                val reg = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$reg .. v$reg}, $PRIVACY_CONTACTS_CLASS->filterTitleBarButtons(Ljava/lang/Object;)Ljava/lang/Object;",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result-object v$reg
                        check-cast v$reg, $retType
                        return-object v$reg
                    """.trimIndent(),
                )
                hooked++
            }
        }
    }

    if (hooked > 0) {
        state.titleBarButtonsHooked = true
        return true
    }
    return false
}

/**
 * Shared Wave 3 seam: hooks Messenger's "ActivityLauncher" fragment starter once per run
 * for OpenGalleryAppPatch and UsePhoneCameraAppPatch.
 */
internal fun ensureExternalMediaLauncherHooked(): Boolean {
    val state = messengerRunState()
    if (state.externalMediaLauncherHooked) return true
    val targets = LinkedHashSet<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            val pts = m.parameterTypes.map { it.toString() }
            if (pts.size == 2 && pts[0] == "Landroid/os/Bundle;" && m.returnType == "Z" &&
                "ActivityLauncher" in m.stringConstants()
            ) {
                targets.add(cls.type to m.hookId())
            }
        }
    }
    var hooked = 0
    for ((clsType, methodId) in targets) {
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val bundleReg = m.parameterRegister(1)
        val code = m.implementation!!.instructions.toList()
        val launchSites = code.indices.filter { idx ->
            val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            val pts = ref.parameterTypes.map { it.toString() }
            pts.size == 3 && pts[2] == "I" && (
                (pts[0] == "Landroid/content/Intent;" && pts[1].endsWith("Fragment;")) ||
                    (pts[0] == "Landroid/app/Activity;" && pts[1] == "Landroid/content/Intent;")
                )
        }
        for (idx in launchSites.sortedDescending()) {
            val ins = code[idx]
            val ref = (ins as ReferenceInstruction).reference as MethodReference
            val pts = ref.parameterTypes.map { it.toString() }
            val regs = ins.invokeRegisters()
            val isStatic = ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE
            val offset = if (isStatic) 0 else 1
            if (regs.size < offset + 3) continue
            val intentIdx = if (pts[0] == "Landroid/content/Intent;") offset else offset + 1
            val intentReg = regs[intentIdx]
            val codeReg = regs[offset + 2]
            if (intentReg < 16 && bundleReg < 16 && codeReg < 16) {
                m.addInstructions(
                    idx,
                    """
                        invoke-static {v$intentReg, v$bundleReg}, $MEDIA_MENUS_CLASS->maybeSwapExternalMediaIntent(Landroid/content/Intent;Landroid/os/Bundle;)Landroid/content/Intent;
                        move-result-object v$intentReg
                        invoke-static {v$intentReg, v$codeReg}, $MEDIA_MENUS_CLASS->maybeSwapMediaRequestCode(Landroid/content/Intent;I)I
                        move-result v$codeReg
                    """.trimIndent(),
                )
                hooked++
            }
        }
    }
    if (hooked > 0) {
        state.externalMediaLauncherHooked = true
        return true
    }
    return false
}

/**
 * Shared Wave 3 seam: installs unread-predicate, MarkThreadsParams interception, and unread-badge
 * subtraction once per run for LocalReadStatePatch and MarkChatsReadLocallyPatch.
 */
internal fun ensureLocalReadAndBadgeHooked(): Boolean {
    val state = messengerRunState()
    if (state.localReadAndBadgeHooked) return true
    var unreadHooked = false
    var markHooked = false

    // 1) Unread predicate: static (ThreadSummary)Z called by UnreadCountSnippetImpl
    var unreadPredRef: MethodReference? = null
    classDefForEach { cls ->
        if (unreadPredRef != null || !cls.type.endsWith("UnreadCountSnippetImpl;")) return@classDefForEach
        for (m in cls.methods) {
            if (THREAD_SUMMARY_TYPE !in m.parameterTypes.map { it.toString() } || m.implementation == null) continue
            for (ins in m.implementation!!.instructions) {
                if (ins.opcode != Opcode.INVOKE_STATIC) continue
                val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                if (ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == listOf(THREAD_SUMMARY_TYPE)) {
                    val defCls = classDefByOrNull(ref.definingClass)
                    val targetM = defCls?.methods?.firstOrNull {
                        it.name == ref.name && it.returnType == "Z" &&
                            it.parameterTypes.map { p -> p.toString() } == listOf(THREAD_SUMMARY_TYPE)
                    }
                    val cmps = targetM?.implementation?.instructions?.count { it.opcode == Opcode.CMP_LONG } ?: 0
                    if (cmps >= 2) {
                        unreadPredRef = ref
                        break
                    }
                }
            }
        }
    }
    unreadPredRef?.let { ref ->
        val cls = classDefByOrNull(ref.definingClass)
        val m = cls?.let { mutableClassDefBy(it) }?.methods?.firstOrNull {
            it.name == ref.name && it.returnType == "Z" &&
                it.parameterTypes.map { p -> p.toString() } == listOf(THREAD_SUMMARY_TYPE)
        }
        if (m != null) {
            val sumReg = m.parameterRegister(0)
            val code = m.implementation!!.instructions.toList()
            val tkField = code.asSequence()
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .firstOrNull { it.definingClass == THREAD_SUMMARY_TYPE && it.type == THREAD_KEY_TYPE }
                ?: classDefByOrNull(THREAD_SUMMARY_TYPE)?.instanceFields?.firstOrNull { it.type == THREAD_KEY_TYPE }

            // Structurally capture exact newest-message long fields (A0A, A0M, A0D) before Math.max(JJ)J
            val maxCallIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                    "Ljava/lang/Math;->max(JJ)J"
            }
            if (maxCallIdx >= 3) {
                val tsFieldNames = (0 until maxCallIdx).asSequence()
                    .filter { code[it].opcode == Opcode.IGET_WIDE }
                    .mapNotNull { (code[it] as? ReferenceInstruction)?.reference as? FieldReference }
                    .filter { it.definingClass == THREAD_SUMMARY_TYPE && it.type == "J" }
                    .map { it.name }
                    .toList()
                if (tsFieldNames.size >= 3) {
                    val last3 = tsFieldNames.takeLast(3)
                    val onCreate = ensureMessengerLifecycleHooked()
                    if (onCreate.localRegisterCount() >= 1) {
                        onCreate.addInstructions(
                            0,
                            """
                                const-string v0, "${last3[0]}|${last3[1]}|${last3[2]}"
                                invoke-static {v0}, $PRIVACY_SAFETY_CLASS->setSummaryTimestampFields(Ljava/lang/String;)V
                            """.trimIndent(),
                        )
                    }
                }
            }

            val sumWritten = code.any { it.writesRegister(sumReg) }
            val lastCmpIdx = code.indexOfLast { it.opcode == Opcode.CMP_LONG }
            val nextOp = code.getOrNull(lastCmpIdx + 1)?.opcode
            val cmpIns = code.getOrNull(lastCmpIdx) as? ThreeRegisterInstruction
            val clobberedPair = cmpIns?.let { setOf(it.registerB, it.registerB + 1) }.orEmpty()
            val canHookDirectCmp = !sumWritten &&
                lastCmpIdx >= 0 &&
                nextOp == Opcode.IF_GEZ &&
                cmpIns != null &&
                tkField != null &&
                sumReg < 16 &&
                cmpIns.registerA < 16 &&
                cmpIns.registerB < 16 &&
                (cmpIns.registerC + 1) < 16 &&
                cmpIns.registerB != sumReg &&
                (cmpIns.registerB + 1) != sumReg &&
                cmpIns.registerB != cmpIns.registerA &&
                (cmpIns.registerB + 1) != cmpIns.registerA &&
                cmpIns.registerB != cmpIns.registerC &&
                cmpIns.registerB != (cmpIns.registerC + 1) &&
                !code.hasBackwardJumpFromTail(lastCmpIdx + 1, lastCmpIdx) &&
                code.drop(lastCmpIdx + 1).none { ins -> ins.referencesAnyRegister(clobberedPair) }

            if (canHookDirectCmp) {
                val vA = cmpIns.registerA
                val vB = cmpIns.registerB
                val vC = cmpIns.registerC
                val edits = mutableListOf<Triple<Int, Boolean, String>>()
                edits.add(
                    Triple(
                        lastCmpIdx + 1,
                        false,
                        """
                            iget-object v$vB, v$sumReg, ${tkField.definingClass}->${tkField.name}:$THREAD_KEY_TYPE
                            invoke-static {v$vB, v$sumReg, v$vC, v${vC + 1}, v$vA}, $PRIVACY_SAFETY_CLASS->evaluateLocalReadComparison(Ljava/lang/Object;Ljava/lang/Object;JI)I
                            move-result v$vA
                        """.trimIndent(),
                    ),
                )
                // Also wrap any early community/special-folder return before lastCmpIdx
                for (retIdx in code.indices.filter { it < lastCmpIdx && code[it].opcode == Opcode.RETURN }) {
                    val retReg = (code[retIdx] as OneRegisterInstruction).registerA
                    if (retReg < 16 && retReg != sumReg) {
                        edits.add(
                            Triple(
                                retIdx,
                                true,
                                "invoke-static {v$retReg, v$sumReg}, $PRIVACY_SAFETY_CLASS->overrideCommunityThreadUnread(ZLjava/lang/Object;)Z\nmove-result v$retReg\nreturn v$retReg",
                            ),
                        )
                    }
                }
                for ((idx, isReplace, smali) in edits.sortedByDescending { it.first }) {
                    if (isReplace) {
                        val lines = smali.lines()
                        m.replaceInstruction(idx, lines.first())
                        m.addInstructions(idx + 1, lines.drop(1).joinToString("\n"))
                    } else {
                        m.addInstructions(idx, smali)
                    }
                }
                unreadHooked = true
            } else if (!sumWritten) {
                for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                    val retReg = (code[retIdx] as OneRegisterInstruction).registerA
                    if (retReg < 16 && sumReg < 16 && retReg != sumReg) {
                        m.replaceInstruction(
                            retIdx,
                            "invoke-static {v$retReg, v$sumReg}, $PRIVACY_SAFETY_CLASS->overrideThreadUnread(ZLjava/lang/Object;)Z",
                        )
                        m.addInstructions(
                            retIdx + 1,
                            """
                                move-result v$retReg
                                return v$retReg
                            """.trimIndent(),
                        )
                        unreadHooked = true
                    }
                }
            }
        }
    }

    // 2) MarkThreadsParams handler
    var markHandler: Pair<String, String>? = null
    classDefForEach { cls ->
        if (markHandler != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            if (!m.returnType.endsWith("OperationResult;")) continue
            val code = m.implementation!!.instructions.toList()
            val checksMarkParams = code.any { ins ->
                ins.opcode == Opcode.CHECK_CAST &&
                    ((ins as ReferenceInstruction).reference as? TypeReference)?.type
                        ?.endsWith("MarkThreadsParams;") == true
            }
            if (!checksMarkParams) continue
            val hasReadCall = code.any { ins ->
                ins.opcode == Opcode.INVOKE_INTERFACE &&
                    ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                        ref.returnType == "V" && ref.parameterTypes.size == 3 &&
                            ref.parameterTypes[0].toString() == THREAD_KEY_TYPE &&
                            ref.parameterTypes[1].toString() == "Ljava/lang/Long;"
                    } == true
            }
            if (hasReadCall) {
                markHandler = cls.type to m.hookId()
                break
            }
        }
    }
    markHandler?.let { (clsType, methodId) ->
        val mutCls = mutableClassDefBy(clsType)
        val m = mutCls.methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val readCallIdx = code.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_INTERFACE &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                    ref.returnType == "V" && ref.parameterTypes.size == 3 &&
                        ref.parameterTypes[0].toString() == THREAD_KEY_TYPE &&
                        ref.parameterTypes[1].toString() == "Ljava/lang/Long;"
                } == true
        }
        if (readCallIdx >= 0) {
            val origRef = (code[readCallIdx] as ReferenceInstruction).reference as MethodReference
            val unreadCallIdx = code.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_INTERFACE &&
                    ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                        ref.definingClass == origRef.definingClass &&
                            ref.returnType == "V" && ref.parameterTypes.size == 2 &&
                            ref.parameterTypes[0].toString() == THREAD_KEY_TYPE
                    } == true
            }
            val replacements = mutableListOf<Pair<Int, String>>()

            val regs = code[readCallIdx].invokeRegisters()
            if (regs.size == 4 && regs.all { it < 16 }) {
                val helperName = "zaxorInterceptMarkRead"
                val paramTypes = listOf(
                    origRef.definingClass,
                    origRef.parameterTypes[0].toString(),
                    origRef.parameterTypes[1].toString(),
                    origRef.parameterTypes[2].toString(),
                )
                if (mutCls.methods.none { it.name == helperName }) {
                    val impl = MutableMethodImplementation(8)
                    val helper = ImmutableMethod(
                        clsType,
                        helperName,
                        paramTypes.map { ImmutableMethodParameter(it, null, null) },
                        "V",
                        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                        null,
                        null,
                        impl,
                    ).toMutable()
                    helper.addInstructions(
                        0,
                        """
                            const-wide/16 v0, 0x0
                            if-eqz p2, :no_ts
                            invoke-virtual {p2}, Ljava/lang/Long;->longValue()J
                            move-result-wide v0
                            :no_ts
                            const/4 v2, 0x1
                            invoke-static {p1, v0, v1, v2}, $PRIVACY_SAFETY_CLASS->interceptMarkThreads(Ljava/lang/Object;JZ)Z
                            move-result v3
                            if-eqz v3, :forward_mark
                            return-void
                            :forward_mark
                            invoke-interface {p0, p1, p2, p3}, $origRef
                            return-void
                        """.trimIndent(),
                    )
                    mutCls.methods.add(helper)
                }
                replacements.add(
                    readCallIdx to
                        "invoke-static {v${regs[0]}, v${regs[1]}, v${regs[2]}, v${regs[3]}}, $clsType->$helperName(${paramTypes.joinToString("")})V",
                )
            }

            if (unreadCallIdx >= 0) {
                val unreadRef = (code[unreadCallIdx] as ReferenceInstruction).reference as MethodReference
                val uRegs = code[unreadCallIdx].invokeRegisters()
                if (uRegs.size == 3 && uRegs.all { it < 16 }) {
                    val unreadHelper = "zaxorInterceptMarkUnread"
                    val uParams = listOf(
                        unreadRef.definingClass,
                        unreadRef.parameterTypes[0].toString(),
                        unreadRef.parameterTypes[1].toString(),
                    )
                    if (mutCls.methods.none { it.name == unreadHelper }) {
                        val uImpl = MutableMethodImplementation(4)
                        val helper = ImmutableMethod(
                            clsType,
                            unreadHelper,
                            uParams.map { ImmutableMethodParameter(it, null, null) },
                            "V",
                            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                            null,
                            null,
                            uImpl,
                        ).toMutable()
                        helper.addInstructions(
                            0,
                            """
                                invoke-static/range {p1 .. p1}, $PRIVACY_SAFETY_CLASS->clearThreadLocallyRead(Ljava/lang/Object;)V
                                invoke-interface {p0, p1, p2}, $unreadRef
                                return-void
                            """.trimIndent(),
                        )
                        mutCls.methods.add(helper)
                    }
                    replacements.add(
                        unreadCallIdx to
                            "invoke-static {v${uRegs[0]}, v${uRegs[1]}, v${uRegs[2]}}, $clsType->$unreadHelper(${uParams.joinToString("")})V",
                    )
                }
            }

            for ((idx, smali) in replacements.sortedByDescending { it.first }) {
                m.replaceInstruction(idx, smali)
                markHooked = true
            }
        }
    }

    // 3) UnreadInboxItemsCalculator.updateBadgeUnreadCount
    var badgeTarget: Pair<String, String>? = null
    classDefForEach { cls ->
        if (badgeTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            if (m.parameterTypes.map { it.toString() } ==
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "I", "I", "I", "I", "I") &&
                "UnreadInboxItemsCalculator.updateBadgeUnreadCount" in m.stringConstants()
            ) {
                badgeTarget = cls.type to m.hookId()
                break
            }
        }
    }
    var badgeHooked = false
    badgeTarget?.let { (clsType, methodId) ->
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val firstReg = m.parameterRegister(0)
        val totalReg = m.parameterRegister(4)
        val lastReg = m.parameterRegister(7)
        if (lastReg - firstReg == 7) {
            m.addInstructions(
                0,
                """
                    invoke-static/range {v$firstReg .. v$lastReg}, $PRIVACY_SAFETY_CLASS->onUnreadBadgeUpdate(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;IIIII)I
                    move-result v$totalReg
                """.trimIndent(),
            )
        } else {
            m.addInstructions(
                0,
                """
                    invoke-static/range {v$totalReg .. v$totalReg}, $PRIVACY_SAFETY_CLASS->adjustUnreadBadgeCount(I)I
                    move-result v$totalReg
                """.trimIndent(),
            )
        }
        badgeHooked = true
    }

    // 4) Live inbox refresh capture (MSYS ThreadListItemSupplierImplementation + ModularSync + InboxLoaderCoordinator)
    ensureInboxRefreshHooked()

    if (unreadHooked && markHooked && badgeHooked) {
        state.localReadAndBadgeHooked = true
        return true
    }
    return false
}

/**
 * Captures live MSYS & ModularSync inbox item suppliers and InboxLoaderCoordinator callbacks so
 * local read transitions immediately redraw visible inbox rows via DiffUtil.
 */
internal fun ensureInboxRefreshHooked(): Boolean {
    val state = messengerRunState()
    if (state.inboxRefreshHooked) return true
    var hookedCount = 0

    // 1) MSYS ThreadListItemSupplierImplementation: capture live instances & register static subscribe/refresh method
    val msysSupplierType = "Lcom/facebook/messaging/msys/threadlist/plugins/core/itemsupplier/ThreadListItemSupplierImplementation;"
    classDefByOrNull(msysSupplierType)?.let { cls ->
        val mutCls = mutableClassDefBy(cls)
        val getItems = mutCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() &&
                it.returnType == IMMUTABLE_LIST &&
                it.implementation != null &&
                "ThreadListItemSupplierImplementation.getInboxItems" in it.stringConstants()
        }
        if (getItems != null) {
            val thisReg = getItems.parameterRegister(0)
            getItems.addInstruction(
                0,
                "invoke-static/range {v$thisReg .. v$thisReg}, $PRIVACY_SAFETY_CLASS->registerInboxSupplier(Ljava/lang/Object;)V",
            )
            hookedCount++
        }

        val subscribeMethod3 = mutCls.methods.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } ==
                listOf(msysSupplierType, "Lkotlin/jvm/functions/Function0;", "Z")
        }
        val subscribeMethod2 = if (subscribeMethod3 == null) {
            mutCls.methods.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(msysSupplierType, "Z")
            }
        } else null
        val subMethod = subscribeMethod3 ?: subscribeMethod2
        val arity = if (subscribeMethod3 != null) 3 else 2
        if (subMethod != null) {
            val onCreate = ensureMessengerLifecycleHooked()
            if (onCreate.localRegisterCount() >= 1) {
                val javaCls = msysSupplierType.removePrefix("L").removeSuffix(";").replace('/', '.')
                onCreate.addInstructions(
                    0,
                    """
                        const-string v0, "$javaCls|${subMethod.name}|$arity"
                        invoke-static {v0}, $PRIVACY_SAFETY_CLASS->setInboxRefreshMethodName(Ljava/lang/String;)V
                    """.trimIndent(),
                )
            }
        }
    }

    // 2) ModularSyncThreadListItemSupplierImplementation: capture live supplier instances
    val modularSupplierType = "Lcom/facebook/messaging/modularsync/plugins/inbox/itemsupplier/ModularSyncThreadListItemSupplierImplementation;"
    classDefByOrNull(modularSupplierType)?.let { cls ->
        val mutCls = mutableClassDefBy(cls)
        val getItems = mutCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() &&
                it.returnType == IMMUTABLE_LIST &&
                it.implementation != null
        }
        if (getItems != null) {
            val thisReg = getItems.parameterRegister(0)
            getItems.addInstruction(
                0,
                "invoke-static/range {v$thisReg .. v$thisReg}, $PRIVACY_SAFETY_CLASS->registerInboxSupplier(Ljava/lang/Object;)V",
            )
            hookedCount++
        }
    }

    // 3) InboxLoaderCoordinator.onItemsChanged callback (LX/28X;.A00)
    var coordTarget: Pair<String, String>? = null
    classDefForEach { cls ->
        if (coordTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            if (m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                "InboxLoaderCoordinator.onItemsChanged (finderKey=" in m.stringConstants()
            ) {
                coordTarget = cls.type to m.hookId()
                break
            }
        }
    }
    coordTarget?.let { (clsType, methodId) ->
        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val p0 = m.parameterRegister(0)
        val p1 = m.parameterRegister(1)
        if (p1 == p0 + 1) {
            m.addInstruction(
                0,
                "invoke-static/range {v$p0 .. v$p1}, $PRIVACY_SAFETY_CLASS->registerInboxCoordinator(Ljava/lang/Object;Ljava/lang/String;)V",
            )
            val onCreate = ensureMessengerLifecycleHooked()
            if (onCreate.localRegisterCount() >= 1) {
                val javaCls = clsType.removePrefix("L").removeSuffix(";").replace('/', '.')
                onCreate.addInstructions(
                    0,
                    """
                        const-string v0, "$javaCls|${m.name}"
                        invoke-static {v0}, $PRIVACY_SAFETY_CLASS->setInboxCoordinatorNotifyMethodName(Ljava/lang/String;)V
                    """.trimIndent(),
                )
            }
            hookedCount++
        }
    }

    if (hookedCount > 0) {
        state.inboxRefreshHooked = true
        return true
    }
    return false
}

/**
 * Shared Wave 3 seam: hooks InboxThreadPreviewDialogFragment.onCreateView once per run
 * for BiggerChatPreviewPatch and KeepTapsInChatPreviewPatch.
 */
internal fun ensurePreviewDialogHooked(): Boolean {
    val state = messengerRunState()
    if (state.previewDialogHooked) return true
    val previewDialog = "Lcom/facebook/messaging/threadlist/threaditemmenu/preview/InboxThreadPreviewDialogFragment;"
    val dlgCls = classDefByOrNull(previewDialog) ?: return false
    val onCreateView = dlgCls.methods.firstOrNull {
        it.name == "onCreateView" && it.implementation != null
    } ?: return false
    val m = mutableClassDefBy(dlgCls).methods.first { it.hookId() == onCreateView.hookId() }
    val code = m.implementation!!.instructions.toList()
    val edits = mutableListOf<Pair<Int, String>>()

    val tagIdx = code.indexOfFirst { ins ->
        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            "InboxThreadPreviewDialogFragment.preview_tap"
    }
    if (tagIdx >= 0) {
        val setTagIdx = (tagIdx + 1 until minOf(code.size, tagIdx + 6)).firstOrNull { j ->
            ((code[j] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setTag"
        }
        if (setTagIdx != null) {
            val viewReg = code[setTagIdx].invokeRegisters().firstOrNull()
            if (viewReg != null) {
                edits.add(
                    (setTagIdx + 1) to
                        "invoke-static/range {v$viewReg .. v$viewReg}, $APPEARANCE_NAV_CLASS->attachPreviewScrollForwarder(Landroid/view/View;)V",
                )
            }
        }
    }

    val minIdx = code.indexOfFirst { ins ->
        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
            "Ljava/lang/Math;->min(II)I"
    }
    if (minIdx >= 3) {
        val minRegs = code[minIdx].invokeRegisters()
        val hReg = minRegs.getOrNull(0)
        val leastReg = minRegs.getOrNull(1)
        val iputs = (maxOf(0, minIdx - 6) until minIdx).filter { code[it].opcode == Opcode.IPUT }
        val mostReg = iputs.firstOrNull()?.let { (code[it] as TwoRegisterInstruction).registerA }
        val insertBefore = iputs.firstOrNull() ?: minIdx
        if (hReg != null && leastReg != null && mostReg != null && hReg < 16 && leastReg < 16 && mostReg < 16) {
            edits.add(
                insertBefore to """
                    invoke-static {v$hReg, v$mostReg}, $APPEARANCE_NAV_CLASS->previewHeight(II)I
                    move-result v$hReg
                    invoke-static {v$leastReg, v$hReg}, $APPEARANCE_NAV_CLASS->previewLeast(II)I
                    move-result v$leastReg
                """.trimIndent(),
            )
        }
    }

    if (edits.isEmpty()) return false
    for ((at, smali) in edits.sortedByDescending { it.first }) {
        if ('\n' in smali) m.addInstructions(at, smali) else m.addInstruction(at, smali)
    }
    state.previewDialogHooked = true
    return true
}

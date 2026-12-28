/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/shared/NetflixHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Shared bytecode helpers for Netflix

package app.zaxor.patches.netflix.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.util.WeakHashMap

private class NetflixPatchState {
    var applicationDescriptor: String? = null
    var bootstrap: MutableMethod? = null
    var homeRowsHooked: Boolean = false
    var speedClampHooked: Boolean = false
    var orientationIntercepted: Boolean = false
    var playbackSessionSpeedTarget: Pair<String, String>? = null
    var speedClampOwnerMethod: Pair<String, String>? = null
    val markedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableMapOf<String, String>()
}

private val states = WeakHashMap<Any, NetflixPatchState>()

private fun currentState(): NetflixPatchState = synchronized(states) {
    states.getOrPut(packageMetadata) { NetflixPatchState() }
}

internal var resolvedApplicationDescriptor: String?
    get() = null
    set(_) {}

private object AppDescHolder {
    val map = WeakHashMap<Any, String>()
}

internal fun setNetflixApplicationClass(descriptor: String) {
    synchronized(AppDescHolder) {
        AppDescHolder.map[packageMetadata] = descriptor
    }
}

internal fun getNetflixApplicationClass(): String {
    val cached = synchronized(AppDescHolder) { AppDescHolder.map[packageMetadata] }
    if (cached != null) return cached
    throw PatchException("Netflix Application class not resolved yet; ensure BypassTamperProtection / BundleTamperBypass ran first.")
}

private const val BOOTSTRAP_NAME = "initializeNetflixAurora"
private const val CONTEXT_TYPE = "Landroid/content/Context;"

// Feature configuration uses v0..v2. Keep those registers private to the helper,
// since the host can have live locals across either super.onCreate() call.
internal fun createNetflixBootstrap(host: MutableMethod): MutableMethod {
    val calls = host.instructions.mapIndexedNotNull { index, insn ->
        if (insn.opcode != Opcode.INVOKE_SUPER && insn.opcode != Opcode.INVOKE_SUPER_RANGE) {
            return@mapIndexedNotNull null
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        index.takeIf { ref?.name == "onCreate" && ref.parameterTypes.isEmpty() && ref.returnType == "V" }
    }
    if (calls.isEmpty()) throw PatchException("Netflix Application missing super.onCreate()V")
    val helper = ImmutableMethod(
        host.definingClass, BOOTSTRAP_NAME, listOf(ImmutableMethodParameter(CONTEXT_TYPE, null, null)),
        "V", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(4),
    ).toMutable()
    helper.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->onApplicationCreate($CONTEXT_TYPE)V
            return-void
        """.trimIndent(),
    )
    for (index in calls.asReversed()) {
        host.addInstruction(
            index + 1,
            "invoke-static/range {p0 .. p0}, ${host.definingClass}->$BOOTSTRAP_NAME($CONTEXT_TYPE)V",
        )
    }
    return helper
}

internal fun ensureApplicationOnCreateHooked(): MutableMethod {
    val state = currentState()
    state.bootstrap?.let { return it }
    val appType = getNetflixApplicationClass()
    val cls = mutableClassDefByOrNull(appType)
        ?: throw PatchException("Netflix Application class $appType not found in DEX")
    if (cls.methods.any { it.name == BOOTSTRAP_NAME }) {
        throw PatchException("Netflix Application already declares $BOOTSTRAP_NAME")
    }
    val onCreate = cls.methods.singleOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: throw PatchException("Netflix Application $appType missing onCreate()")
    val helper = createNetflixBootstrap(onCreate)
    cls.methods.add(helper)
    state.bootstrap = helper
    return helper
}

internal fun markNetflixFeatureApplied(featureId: String) {
    val state = currentState()
    if (!state.markedFeatures.add(featureId)) return
    val onCreate = ensureApplicationOnCreateHooked()
    // Insert IMMEDIATELY BEFORE onApplicationCreate(p0) so APPLIED_FEATURES is populated
    // before registerDynamicShortcuts() and NetflixProxyRouter.applyFromSettings() run!
    val insertAt = onCreate.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_STATIC_RANGE &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
    }.let { if (it >= 0) it else 0 }
    onCreate.addInstructions(
        insertAt,
        """
            const-string v0, "${escapeSmali(featureId)}"
            invoke-static {v0}, $RUNTIME_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applyNetflixDefault(key: String, value: String) {
    val state = currentState()
    if (state.appliedDefaults[key] == value) return
    state.appliedDefaults[key] = value
    val onCreate = ensureApplicationOnCreateHooked()
    // Insert IMMEDIATELY BEFORE onApplicationCreate(p0) so patch defaults exist on first launch!
    val insertAt = onCreate.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_STATIC_RANGE &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
    }.let { if (it >= 0) it else 0 }
    onCreate.addInstructions(
        insertAt,
        """
            const-string v0, "${escapeSmali("$key=$value")}"
            invoke-static {v0}, $RUNTIME_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun Method.stringConstants(): Set<String> = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}?.toSet().orEmpty()

internal fun Instruction.stringConstantOrNull(): String? =
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) null
    else ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Method.paramTypeStrings(): List<String> = parameterTypes.map { it.toString() }

internal fun escapeSmali(raw: String): String = buildString(raw.length + 8) {
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

internal fun MutableMethod.replaceVirtualWithStatic(
    index: Int,
    instruction: Instruction,
    staticTarget: ImmutableMethodReference,
): Boolean {
    val replacement = when (instruction.opcode) {
        Opcode.INVOKE_VIRTUAL -> {
            val ins = instruction as FiveRegisterInstruction
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                ins.registerCount,
                ins.registerC,
                ins.registerD,
                ins.registerE,
                ins.registerF,
                ins.registerG,
                staticTarget,
            )
        }
        Opcode.INVOKE_VIRTUAL_RANGE -> {
            val ins = instruction as RegisterRangeInstruction
            BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE,
                ins.startRegister,
                ins.registerCount,
                staticTarget,
            )
        }
        else -> return false
    }
    replaceInstruction(index, replacement)
    return true
}

internal fun MutableMethod.replaceStaticWithStatic(
    index: Int,
    instruction: Instruction,
    staticTarget: ImmutableMethodReference,
): Boolean {
    val replacement = when (instruction.opcode) {
        Opcode.INVOKE_STATIC -> {
            val ins = instruction as FiveRegisterInstruction
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                ins.registerCount,
                ins.registerC,
                ins.registerD,
                ins.registerE,
                ins.registerF,
                ins.registerG,
                staticTarget,
            )
        }
        Opcode.INVOKE_STATIC_RANGE -> {
            val ins = instruction as RegisterRangeInstruction
            BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE,
                ins.startRegister,
                ins.registerCount,
                staticTarget,
            )
        }
        else -> return false
    }
    replaceInstruction(index, replacement)
    return true
}

/**
 * Wraps a `Z` (boolean) 0-arg instance method so its original return value is passed through
 * `NetflixRuntime.<runtimeMethod>(Z)Z`.
 */
internal fun MutableMethod.wrapBooleanReturn(runtimeMethod: String) {
    val insns = implementation?.instructions?.toList()
        ?: throw PatchException("Method $definingClass->$name has no implementation")
    for (i in insns.indices.reversed()) {
        val ins = insns[i]
        if (ins.opcode == Opcode.RETURN) {
            val reg = (ins as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            addInstructions(
                i,
                """
                    invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->$runtimeMethod(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }
    }
}

internal fun MutableMethod.indexAfterSuperCall(superName: String): Int {
    val idx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == superName
    }
    return if (idx >= 0) idx + 1 else 0
}

private const val GRAPHQL_LOMO_ON_DEPP =
    "Lcom/netflix/mediaclient/ui/home/impl/repository/graphql/transformers/depp/GraphQLLomoOnDepp;"
private const val HOME_EPOXY_CONTROLLER =
    "Lcom/netflix/mediaclient/ui/home/impl/HomeEpoxyController;"
private const val LOMO_INTERFACE =
    "Lcom/netflix/mediaclient/servicemgr/interface_/LoMo;"

private fun resolveLoMoLengthMethodName(): String? {
    val controller = mutableClassDefByOrNull(HOME_EPOXY_CONTROLLER) ?: return null
    for (buildModels in controller.methods) {
        if (buildModels.name != "buildModels" || buildModels.parameterTypes.size != 1 || buildModels.returnType != "V") {
            continue
        }
        val impl = buildModels.implementation ?: continue
        val insns = impl.instructions.toList()
        var lastLoMoCastIdx = -1
        for (i in insns.indices) {
            val ins = insns[i]
            if (ins.opcode == Opcode.CHECK_CAST) {
                val typeRef = (ins as? ReferenceInstruction)?.reference as? TypeReference
                if (typeRef?.type == LOMO_INTERFACE) {
                    lastLoMoCastIdx = i
                }
            } else if (lastLoMoCastIdx >= 0 && i - lastLoMoCastIdx <= 16 &&
                (ins.opcode == Opcode.INVOKE_INTERFACE || ins.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                i + 1 < insns.size && insns[i + 1].opcode == Opcode.MOVE_RESULT
            ) {
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.parameterTypes.isEmpty() && ref.returnType == "I") {
                    return ref.name
                }
            }
        }
    }
    return null
}

/**
 * Idempotently hooks Netflix's Home row rendering pipeline so Games & decluttered rows
 * (Billboard, Top 10, Coming Soon, Trending Clips) are cleanly collapsed without empty shimmers:
 * 1. Resolves the obfuscated LoMo length method (`k()I`) from {@code HomeEpoxyController.buildModels}
 *    and gates every {@code LoMo} implementation ({@code GraphQLLoMo}, {@code GraphQLLomoOnDepp})
 *    through {@code NetflixRuntime.shouldHideHomeRow(Object)Z} (returning 0 renders a 0px spacer).
 * 2. Wraps the Home state's {@code getHasBillboard()Z} through {@code NetflixRuntime.shouldShowBillboard(Z)Z}.
 * 3. Also filters {@code List} transformer returns creating {@code GraphQLLomoOnDepp} as a secondary layer.
 * Safe to invoke from both HideGamesRowsPatch and DeclutterHomeFeedPatch without double-hooking.
 */
internal fun ensureHomeRowsFiltered() {
    val state = currentState()
    if (state.homeRowsHooked) return

    val lomoLengthMethod = resolveLoMoLengthMethodName()
        ?: throw PatchException("Netflix HomeEpoxyController.buildModels LoMo length call not found")

    var lomoLengthHooked = 0
    var billboardHooked = 0
    var listTransformerHooked = 0
    var pinotSectionFilterHooked = 0

    // Resolve Pinot Compose base node class (superclass of PinotPageData)
    var pinotNodeBaseType: String? = null
    classDefForEach { classDef ->
        if (pinotNodeBaseType != null) return@classDefForEach
        val hasPinotPageData = classDef.methods.any { "PinotPageData" in it.stringConstants() }
        if (hasPinotPageData && !classDef.superclass.isNullOrEmpty() && classDef.superclass != "Ljava/lang/Object;") {
            pinotNodeBaseType = classDef.superclass
        }
    }

    classDefForEach { classDef ->
        // 0. Hook Netflix 9.95+ Compose Pinot section ignore predicate (Set.contains(node.j()) -> true to skip)
        if (pinotNodeBaseType != null && classDef.fields.any { it.type == "Ljava/util/Set;" }) {
            for (method in classDef.methods) {
                if (AccessFlags.STATIC.isSet(method.accessFlags)) continue
                if (method.returnType != "Z" || method.paramTypeStrings() != listOf(pinotNodeBaseType)) continue
                val impl = method.implementation ?: continue
                if (impl.registerCount <= 2) continue
                val callsSetContains = impl.instructions.any { ins ->
                    (ins.opcode == Opcode.INVOKE_INTERFACE || ins.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Ljava/util/Set;" && ref.name == "contains"
                        } == true
                }
                if (!callsSetContains) continue
                val mutableMethod = mutableClassDefBy(classDef).methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }
                mutableMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {p1 .. p1}, $RUNTIME_CLASS->shouldHidePinotSection(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :zaxor_pinot_orig
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_pinot_orig", mutableMethod.getInstruction(0)),
                )
                pinotSectionFilterHooked++
            }
        }

        if (classDef.interfaces.contains(LOMO_INTERFACE)) {
            val lenMethod = classDef.methods.firstOrNull {
                it.name == lomoLengthMethod &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "I" &&
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.implementation != null
            }
            if (lenMethod != null && lenMethod.implementation!!.registerCount > 1) {
                val mutableMethod = mutableClassDefBy(classDef).methods.first {
                    it.name == lenMethod.name && it.parameterTypes == lenMethod.parameterTypes && it.returnType == lenMethod.returnType
                }
                mutableMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->shouldHideHomeRow(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :zaxor_keep_row
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_keep_row", mutableMethod.getInstruction(0)),
                )
                lomoLengthHooked++
            }
        }

        val hasGetRows = classDef.methods.any { it.name == "getRows" && it.parameterTypes.isEmpty() }
        if (hasGetRows) {
            val hasBillboard = classDef.methods.firstOrNull {
                it.name == "getHasBillboard" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "Z" &&
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.implementation != null
            }
            if (hasBillboard != null) {
                val mutableMethod = mutableClassDefBy(classDef).methods.first {
                    it.name == hasBillboard.name && it.parameterTypes == hasBillboard.parameterTypes && it.returnType == hasBillboard.returnType
                }
                mutableMethod.wrapBooleanReturn("shouldShowBillboard")
                billboardHooked++
            }
        }

        for (method in classDef.methods) {
            if (method.returnType != "Ljava/util/List;") continue
            val impl = method.implementation ?: continue
            val createsLomoOnDepp = impl.instructions.any { ins ->
                if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) return@any false
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                ref.definingClass == GRAPHQL_LOMO_ON_DEPP && ref.name == "<init>"
            }
            if (!createsLomoOnDepp) continue

            val mutableMethod = mutableClassDefBy(classDef).methods.first {
                it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
            }
            val insns = mutableMethod.implementation!!.instructions.toList()
            for (i in insns.indices.reversed()) {
                val ins = insns[i]
                if (ins.opcode != Opcode.RETURN_OBJECT) continue
                val reg = (ins as OneRegisterInstruction).registerA
                mutableMethod.addInstructions(
                    i,
                    """
                        invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->filterHomeRows(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$reg
                    """.trimIndent(),
                )
                listTransformerHooked++
            }
        }
    }

    if (lomoLengthHooked == 0 && pinotSectionFilterHooked == 0) {
        throw PatchException("Netflix Home row hooks (LoMo/Pinot) not found")
    }
    if (pinotNodeBaseType != null && pinotSectionFilterHooked == 0) {
        throw PatchException("Netflix Compose Pinot section filter method not found for base $pinotNodeBaseType")
    }
    if (billboardHooked == 0 && listTransformerHooked == 0 && pinotSectionFilterHooked == 0) {
        throw PatchException("Netflix Home state getHasBillboard/transformer hooks not found")
    }
    state.homeRowsHooked = true
}

private const val SPEED_ZERO_POINT_FIVE_BITS = 0x3f000000L // 0.5f
private const val SPEED_TWO_POINT_ZERO_BITS = 0x40000000L // 2.0f

/**
 * Idempotently raises the upper playback speed clamp in PlayerFragment.a(float):
 * {@code clamp(f, 0.5f, 2.0f) -> clamp(f, 0.5f, getMaxPlaybackSpeedCap(2.0f))}.
 * Returns (sessionInterfaceDescriptor, setSpeedMethodName) resolved structurally from 0.5f/2.0f clamp constants, so
 * ExpandedPlaybackSpeedPatch can also resolve the ExoPlayer session without duplicating hooks.
 */
internal fun ensurePlaybackSpeedClampRaised(): Pair<String, String> {
    val state = currentState()
    if (state.speedClampHooked && state.playbackSessionSpeedTarget != null) {
        return state.playbackSessionSpeedTarget!!
    }
    var resolved: Pair<String, String>? = null
    classDefForEach { cls ->
        if (cls.type.startsWith(NetflixConstants.EXTENSION_PREFIX) || resolved != null) return@classDefForEach
        for (m in cls.methods) {
            if (m.returnType == "V" && m.paramTypeStrings() == listOf("F")) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val hasHalf = insns.any {
                    it.opcode == Opcode.CONST_HIGH16 &&
                        (it as com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction).wideLiteral == SPEED_ZERO_POINT_FIVE_BITS
                }
                val twoIdx = insns.indexOfFirst {
                    it.opcode == Opcode.CONST_HIGH16 &&
                        (it as com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction).wideLiteral == SPEED_TWO_POINT_ZERO_BITS
                }
                if (hasHalf && twoIdx >= 0) {
                    val invokeSession = insns.drop(twoIdx).firstOrNull { ins ->
                        (ins.opcode == Opcode.INVOKE_INTERFACE || ins.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.returnType == "V" && ref.parameterTypes.map { it.toString() } == listOf("F")
                            } == true
                    }?.let { (it as ReferenceInstruction).reference as MethodReference }
                    val mutMethod = mutableClassDefBy(cls.type).methods.first {
                        it.name == m.name && it.paramTypeStrings() == listOf("F")
                    }
                    val reg = (insns[twoIdx] as OneRegisterInstruction).registerA
                    mutMethod.addInstructions(
                        twoIdx + 1,
                        """
                            invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->getMaxPlaybackSpeedCap(F)F
                            move-result v$reg
                        """.trimIndent(),
                    )
                    resolved = (invokeSession?.definingClass ?: "") to (invokeSession?.name ?: "")
                    state.speedClampOwnerMethod = cls.type to m.name
                    break
                }
            }
        }
    }
    val target = resolved ?: throw PatchException("Netflix playback speed clamp method not found")
    state.speedClampHooked = true
    state.playbackSessionSpeedTarget = target
    return target
}

internal fun getPlaybackSpeedClampOwnerMethod(): Pair<String, String> {
    ensurePlaybackSpeedClampRaised()
    return currentState().speedClampOwnerMethod
        ?: throw PatchException("Netflix playback speed clamp owner method not cached")
}

private val SET_ORIENTATION_TARGET = ImmutableMethodReference(
    NetflixConstants.ROTATION_LOCK_CLASS,
    "setRequestedOrientation",
    listOf("Landroid/app/Activity;", "I"),
    "V",
)

private val GET_ORIENTATION_TARGET = ImmutableMethodReference(
    NetflixConstants.ROTATION_LOCK_CLASS,
    "getRequestedOrientation",
    listOf("Landroid/app/Activity;"),
    "I",
)

/**
 * Idempotently redirects all Activity.setRequestedOrientation / getRequestedOrientation calls
 * in Netflix DEX through {@code NetflixRotationLock} so both RespectRotationLockPatch and
 * PlayerOrientationPatch work seamlessly alone or together.
 */
internal fun ensureOrientationIntercepted() {
    val state = currentState()
    if (state.orientationIntercepted) return

    var setCount = 0
    var getCount = 0
    val targetClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(NetflixConstants.EXTENSION_PREFIX)) return@classDefForEach
        val hasOrientation = cls.methods.any { m ->
            m.implementation?.instructions?.any { ins ->
                (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/app/Activity;" &&
                            ((ref.name == "setRequestedOrientation" && ref.returnType == "V" && ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "I") ||
                                (ref.name == "getRequestedOrientation" && ref.returnType == "I" && ref.parameterTypes.isEmpty()))
                    } == true
            } == true
        }
        if (hasOrientation) targetClasses += cls.type
    }

    for (type in targetClasses) {
        mutableClassDefBy(type).methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            for (i in insns.indices.reversed()) {
                val ins = insns[i]
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/app/Activity;") continue
                if (ref.name == "setRequestedOrientation" && ref.returnType == "V" && ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "I") {
                    if (method.replaceVirtualWithStatic(i, ins, SET_ORIENTATION_TARGET)) setCount++
                } else if (ref.name == "getRequestedOrientation" && ref.returnType == "I" && ref.parameterTypes.isEmpty()) {
                    if (method.replaceVirtualWithStatic(i, ins, GET_ORIENTATION_TARGET)) getCount++
                }
            }
        }
    }

    if (setCount == 0) throw PatchException("No Activity.setRequestedOrientation calls found in Netflix DEX")
    if (getCount == 0) throw PatchException("No Activity.getRequestedOrientation calls found in Netflix DEX")
    state.orientationIntercepted = true
}

// patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hardened zero-Redex Facebook hook engine & shared lazy feed funnel

package app.zaxor.patches.facebook.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.shared.FacebookConstants.FACEBOOK_APPLICATION_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.FEED_STORY_CATEGORY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.FEED_UNIT_EDGE_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMUTABLE_LIST_BUILDER_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.MAIN_TAB_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.PACKAGE_NAME
import app.zaxor.patches.facebook.shared.FacebookConstants.RUNTIME_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.SETTINGS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.ZAXOR_EXTENSION_ROOT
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
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.security.MessageDigest
import java.util.WeakHashMap

internal class FacebookRunState {
    var lifecycleHooked = false
    var feedFunnelHooked = false
    var analyticsEventsHooked = false
    var jewelCountHooked = false
    var x86TranslatedStartHooked = false
    var browserLiteHooked = false
    var dispatchTouchHooked = false
    var grootPlayerHooked = false
    var videoPlayerParamsHooked = false
    var reelPagesHooked = false
    var searchResultsHooked = false
    var postMenuHooked = false
    var shareSheetHooked = false
    var tabBarFilterHooked = false
    var darkModeHooked = false
    var themeResolversHooked = false
    var originalVersionCode = 0
    var cloneTargetPkg = PACKAGE_NAME
    val appliedFeatures = linkedSetOf<String>()
    val appliedDefaults = linkedSetOf<String>()
    val neuteredMethods = linkedSetOf<String>()
    val hookedMethods = linkedSetOf<String>()
    val hookedPluginSockets = linkedSetOf<String>()
    val stockProviderAuthorities = linkedSetOf<String>()
}

private val facebookRunStates = WeakHashMap<Any, FacebookRunState>()

internal fun currentFacebookState(): FacebookRunState = synchronized(facebookRunStates) {
    facebookRunStates.getOrPut(packageMetadata) { FacebookRunState() }
}

internal fun Instruction.fbMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fbStringRef(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
    } else null

internal fun Method.fbLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun Method.fbParamRegisterName(paramIndex: Int): String {
    val isStatic = AccessFlags.STATIC.isSet(accessFlags)
    var slot = if (isStatic) 0 else 1
    for (i in 0 until paramIndex) {
        val desc = parameterTypes[i].toString()
        slot += if (desc == "J" || desc == "D") 2 else 1
    }
    return "p$slot"
}

internal fun Document.facebookEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun escapeFbSmali(value: String): String = buildString(value.length + 8) {
    for (ch in value) {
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

internal fun findMutableFbMethod(method: Method): MutableMethod {
    val sig = method.parameterTypes.map { it.toString() }
    return mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name &&
            it.returnType == method.returnType &&
            it.parameterTypes.map { p -> p.toString() } == sig
    }
}

internal fun ensureFacebookLifecycleHooked() {
    val state = currentFacebookState()
    if (state.lifecycleHooked) return

    if (classDefByOrNull(FACEBOOK_APPLICATION_DESC) == null) {
        throw PatchException("Facebook: FacebookApplication ($FACEBOOK_APPLICATION_DESC) not found.")
    }

    // Walk full superclass hierarchy for attachBaseContext(Context) so pre-ContentProvider bootstrap ALWAYS runs!
    val attachBase = findLifecycleMethodInHierarchy(
        FACEBOOK_APPLICATION_DESC,
        "attachBaseContext",
        listOf("Landroid/content/Context;"),
        "V",
    )
    if (attachBase != null) {
        val afterSuper = attachBase.instructions.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                insn.fbMethodRef()?.name == "attachBaseContext"
        }.let { idx -> if (idx >= 0) idx + 1 else 0 }
        attachBase.addInstruction(
            afterSuper,
            "invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->onAttachBaseContext(Landroid/content/Context;)V",
        )
    }

    // Hook onCreate()V on FacebookApplication (or superclass delegate)
    val onCreate = findLifecycleMethodInHierarchy(FACEBOOK_APPLICATION_DESC, "onCreate", emptyList(), "V")
        ?: throw PatchException("Facebook: FacebookApplication.onCreate()V not found in hierarchy.")
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    // Hook FbMainTabActivity.onNewIntent(Intent)V (runtime checks FbMainTabActivity exact class)
    val onNewIntent = findLifecycleMethodInHierarchy(
        MAIN_TAB_ACTIVITY_DESC,
        "onNewIntent",
        listOf("Landroid/content/Intent;"),
        "V",
    )
    if (onNewIntent != null) {
        onNewIntent.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )
    }

    state.lifecycleHooked = true
}

internal fun findLifecycleMethodInHierarchy(
    startDesc: String,
    name: String,
    params: List<String>,
    returnType: String,
): MutableMethod? {
    var cur: String? = startDesc
    val visited = hashSetOf<String>()
    while (cur != null && visited.add(cur)) {
        val cd = classDefByOrNull(cur) ?: break
        val m = cd.methods.firstOrNull {
            it.name == name &&
                it.returnType == returnType &&
                it.parameterTypes.map { p -> p.toString() } == params &&
                it.implementation != null
        }
        if (m != null) return findMutableFbMethod(m)
        cur = cd.superclass
    }
    return null
}

private fun facebookMetadataAnchorMethod(): MutableMethod =
    mutableClassDefBy(SETTINGS_CLASS).methods.firstOrNull {
        it.name == "registerBuildMetadata" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Facebook: Missing FacebookSettings.registerBuildMetadata()V anchor.")

internal fun markFacebookFeatureApplied(featureId: String) {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (!state.appliedFeatures.add(featureId)) return
    val safeId = escapeFbSmali(featureId)
    facebookMetadataAnchorMethod().addInstructions(
        0,
        """
            const-string v0, "$safeId"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun setFacebookBuildDefault(key: String, value: String) {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (!state.appliedDefaults.add("$key=$value")) return
    val safeKey = escapeFbSmali(key)
    val safeVal = escapeFbSmali(value)
    facebookMetadataAnchorMethod().addInstructions(
        0,
        """
            const-string v0, "$safeKey"
            const-string v1, "$safeVal"
            invoke-static { v0, v1 }, $SETTINGS_CLASS->setBuildDefault(Ljava/lang/String;Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Shared News Feed funnel guard at `FeedUnitCollectionManager.addNewEdgeToCollection` (or its
 * Redex-outlined static / private-instance delegate on 585–589+).
 *
 * Hardened: null-safe (`if-eqz p0`), excludes private methods, and evaluates `needsFeedUnitInspection()` +
 * `hideFeedCategory()` BEFORE lazily calling `inflateFeedUnit()` so zero work is wasted when paused or matched!
 */
internal fun ensureFacebookFeedFunnelHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.feedFunnelHooked) return

    val edgeClass = classDefByOrNull(FEED_UNIT_EDGE_DESC)
        ?: throw PatchException("Facebook Feed Funnel: $FEED_UNIT_EDGE_DESC not found.")

    val categoryGetter = edgeClass.methods.singleOrNull {
        it.returnType == FEED_STORY_CATEGORY_DESC &&
            it.parameterTypes.isEmpty() &&
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
            !AccessFlags.PRIVATE.isSet(it.accessFlags)
    } ?: throw PatchException("Facebook Feed Funnel: Non-private GraphQLFeedStoryCategory getter not found.")

    val feedUnitGetter = edgeClass.methods.firstOrNull { m ->
        m.parameterTypes.isEmpty() &&
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
            !AccessFlags.PRIVATE.isSet(m.accessFlags) &&
            m.returnType.startsWith("L") &&
            m.returnType != FEED_STORY_CATEGORY_DESC &&
            m.returnType != "Ljava/lang/String;" &&
            m.implementation?.instructions?.any { it.fbStringRef() == "inflateFeedUnit" } == true
    } ?: edgeClass.methods.firstOrNull { m ->
        m.parameterTypes.isEmpty() &&
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
            !AccessFlags.PRIVATE.isSet(m.accessFlags) &&
            m.returnType.contains("FeedUnit")
    } ?: throw PatchException("Facebook Feed Funnel: Non-private inflateFeedUnit getter not found.")

    val funnels = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.name == "addNewEdgeToCollection" &&
                m.returnType == "Z" &&
                m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == IMMUTABLE_LIST_BUILDER_DESC &&
                m.parameterTypes[1].toString() == FEED_UNIT_EDGE_DESC &&
                m.parameterTypes[2].toString().startsWith("L") &&
                m.implementation != null
            ) {
                funnels += m
            }
        }
    }
    val wrapper = funnels.singleOrNull()
        ?: throw PatchException("Facebook Feed Funnel: Expected 1 addNewEdgeToCollection, found ${funnels.size}.")

    val targetMethod = resolveOutlinedFeedBody(wrapper) ?: findMutableFbMethod(wrapper)
    val edgeIdx = targetMethod.parameterTypes.indexOfFirst { it.toString() == FEED_UNIT_EDGE_DESC }
    if (edgeIdx < 0) {
        throw PatchException("Facebook Feed Funnel: ${targetMethod.definingClass}->${targetMethod.name} lacks GraphQLFeedUnitEdge param.")
    }
    if (targetMethod.fbLocalRegisterCount() < 1) {
        throw PatchException("Facebook Feed Funnel: ${targetMethod.definingClass}->${targetMethod.name} lacks 1 local register.")
    }

    val helperName = "zaxorHidesEdge"
    val helperSig = "$FEED_UNIT_EDGE_DESC->$helperName($FEED_UNIT_EDGE_DESC)Z"
    val mutEdge = mutableClassDefBy(FEED_UNIT_EDGE_DESC)
    if (mutEdge.methods.none { it.name == helperName }) {
        val helper = ImmutableMethod(
            FEED_UNIT_EDGE_DESC,
            helperName,
            listOf(ImmutableMethodParameter(FEED_UNIT_EDGE_DESC, null, null)),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    if-nez p0, :zaxor_edge_false
                    invoke-static { }, $HOOKS_CLASS->needsFeedUnitInspection()Z
                    move-result v0
                    if-eqz v0, :zaxor_edge_false
                    invoke-virtual { p0 }, $FEED_UNIT_EDGE_DESC->${categoryGetter.name}()$FEED_STORY_CATEGORY_DESC
                    move-result-object v0
                    invoke-static { v0 }, $HOOKS_CLASS->hideFeedCategory(Ljava/lang/Object;)Z
                    move-result v1
                    if-nez v1, :zaxor_edge_true
                    invoke-virtual { p0 }, $FEED_UNIT_EDGE_DESC->${feedUnitGetter.name}()${feedUnitGetter.returnType}
                    move-result-object v1
                    invoke-static { v0, v1 }, $HOOKS_CLASS->hideFeedEdge(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    return v0
                    :zaxor_edge_true
                    const/4 v0, 0x1
                    return v0
                    :zaxor_edge_false
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        }
        mutEdge.methods.add(helper)
    }

    val edgeReg = targetMethod.fbParamRegisterName(edgeIdx)
    val origFirst = targetMethod.getInstruction(0)
    targetMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { $edgeReg .. $edgeReg }, $helperSig
            move-result v0
            if-eqz v0, :zaxor_keep_edge
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_keep_edge", origFirst),
    )

    state.feedFunnelHooked = true
}

private fun resolveOutlinedFeedBody(funnel: Method): MutableMethod? {
    val code = funnel.implementation?.instructions?.toList() ?: return null
    if (code.any { it is OffsetInstruction || it.opcode == Opcode.THROW }) return null
    val isInstance = !AccessFlags.STATIC.isSet(funnel.accessFlags)
    val delegates = code.withIndex().mapNotNull { (idx, insn) ->
        val call = insn.fbMethodRef() ?: return@mapNotNull null
        val isStaticCall = insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE
        val isDirectCall = isInstance && (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE)
        if ((isStaticCall || isDirectCall) &&
            call.definingClass == funnel.definingClass &&
            call.returnType == "Z" &&
            call.parameterTypes.any { it.toString() == FEED_UNIT_EDGE_DESC }
        ) idx to call else null
    }
    val (at, call) = delegates.singleOrNull() ?: return null
    val moveRes = code.getOrNull(at + 1)
    val ret = code.getOrNull(at + 2)
    if (moveRes?.opcode != Opcode.MOVE_RESULT ||
        ret?.opcode != Opcode.RETURN ||
        at + 2 != code.lastIndex ||
        (moveRes as OneRegisterInstruction).registerA != (ret as OneRegisterInstruction).registerA
    ) return null

    val sig = call.parameterTypes.map { it.toString() }
    return mutableClassDefBy(call.definingClass).methods.singleOrNull {
        it.name == call.name &&
            it.returnType == call.returnType &&
            it.parameterTypes.map { p -> p.toString() } == sig &&
            it.implementation != null
    }
}

/**
 * Safely gates non-constructor void methods on a kept `com.facebook.*` class with a runtime toggle on [HOOKS_CLASS].
 * Never silently falls through to unconditional `return-void` when `gateMethodName != null`, and deduplicates hooks.
 */
internal fun neuterFacebookClassVoidMethods(
    classDescriptor: String,
    gateMethodName: String,
): Int {
    val state = currentFacebookState()
    val cd = classDefByOrNull(classDescriptor) ?: return 0
    val mut = mutableClassDefBy(cd.type)
    var count = 0
    for (m in mut.methods) {
        if (m.name == "<init>" || m.name == "<clinit>" || m.name == "close" || m.name == "onDestroy") continue
        if (m.returnType != "V" || m.implementation == null) continue
        if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
        if (m.fbLocalRegisterCount() < 1) continue
        val key = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})V:$gateMethodName"
        if (!state.neuteredMethods.add(key)) continue
        val first = m.getInstruction(0)
        m.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $HOOKS_CLASS->$gateMethodName()Z
                move-result v0
                if-eqz v0, :zaxor_orig_void
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_orig_void", first),
        )
        count++
    }
    return count
}

internal fun formatStaticInvokeCall(insn: Instruction, targetMethodSig: String): String? = when (insn) {
    is RegisterRangeInstruction -> {
        val end = insn.startRegister + insn.registerCount - 1
        "invoke-static/range { v${insn.startRegister} .. v$end }, $targetMethodSig"
    }
    is FiveRegisterInstruction -> {
        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
            .joinToString(", ") { "v$it" }
        "invoke-static { $regs }, $targetMethodSig"
    }
    else -> null
}

internal fun methodContainsString(method: Method, needle: String): Boolean =
    method.implementation?.instructions?.any { it.fbStringRef() == needle } == true

internal fun isClassDefFromZaxor(cd: ClassDef): Boolean = cd.type.startsWith(ZAXOR_EXTENSION_ROOT)

internal fun fbTreeFieldKey(name: String): Int = name.hashCode()

internal fun fbTreeTypeTag(name: String): Int {
    val digest = MessageDigest.getInstance("MD5").digest(name.toByteArray(Charsets.UTF_8))
    return ((digest[0].toInt() and 0xff) shl 24) or
        ((digest[1].toInt() and 0xff) shl 16) or
        ((digest[2].toInt() and 0xff) shl 8) or
        (digest[3].toInt() and 0xff)
}

internal fun Method.fbDescriptor(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun MethodReference.fbDescriptor(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun fbRedexOriginalName(cd: ClassDef): String? =
    cd.staticFields
        .firstOrNull { it.name == "__redex_internal_original_name" }
        ?.let { (it.initialValue as? StringEncodedValue)?.value }

internal fun Instruction.fbCallRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

internal fun fbBranchTargets(code: List<Instruction>): Set<Int> {
    if (code.isEmpty()) return emptySet()
    val offsetToIdx = HashMap<Int, Int>(code.size * 2)
    var off = 0
    for ((idx, insn) in code.withIndex()) {
        offsetToIdx[off] = idx
        off += insn.codeUnits
    }
    val targets = hashSetOf<Int>()
    off = 0
    for (insn in code) {
        if (insn is OffsetInstruction) {
            offsetToIdx[off + insn.codeOffset]?.let { targets += it }
        }
        off += insn.codeUnits
    }
    return targets
}

internal fun fbEnumConstantRef(enumClass: ClassDef, constantName: String): FieldReference? {
    val clinit = enumClass.methods.firstOrNull { it.name == "<clinit>" } ?: return null
    val code = clinit.implementation?.instructions?.toList() ?: return null
    for (i in code.indices) {
        if (code[i].fbStringRef() != constantName) continue
        val reg = (code[i] as? OneRegisterInstruction)?.registerA ?: continue
        // Look ahead within 12 instructions for SPUT_OBJECT of enumClass.type
        for (j in i + 1 until minOf(code.size, i + 16)) {
            val insn = code[j]
            if (insn.opcode == Opcode.SPUT_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as? FieldReference
                if (ref != null && ref.definingClass == enumClass.type && ref.type == enumClass.type) {
                    return ref
                }
            }
            // Stop if register holding the string is overwritten before enum construction finishes
            if (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == reg) {
                // Only abort if we haven't seen invoke-direct <init> yet
                val sawInit = (i + 1 until j).any { code[it].fbMethodRef()?.name == "<init>" }
                if (!sawInit) break
            }
        }
    }
    return null
}

/**
 * Sound iterative backward register liveness scan returning a local register `r in 0..min(localCount-1, highest)`
 * that is NOT live at instruction index [at].
 */
internal fun Method.fbFindFreeLocalAt(at: Int, highest: Int = 15): Int? {
    val impl = implementation ?: return null
    val code = impl.instructions.toList()
    if (at !in code.indices) return null
    val locals = fbLocalRegisterCount()
    val maxReg = minOf(locals - 1, highest)
    if (maxReg < 0) return null

    val offsetToIdx = HashMap<Int, Int>(code.size * 2)
    val idxToOffset = IntArray(code.size)
    var off = 0
    for ((i, insn) in code.withIndex()) {
        offsetToIdx[off] = i
        idxToOffset[i] = off
        off += insn.codeUnits
    }

    val succ = Array(code.size) { mutableListOf<Int>() }
    for ((i, insn) in code.withIndex()) {
        val op = insn.opcode
        val fallsThrough = op != Opcode.GOTO && op != Opcode.GOTO_16 && op != Opcode.GOTO_32 &&
            op != Opcode.RETURN_VOID && op != Opcode.RETURN && op != Opcode.RETURN_WIDE &&
            op != Opcode.RETURN_OBJECT && op != Opcode.THROW
        if (fallsThrough && i + 1 < code.size) succ[i] += (i + 1)
        if (insn is OffsetInstruction && op != Opcode.FILL_ARRAY_DATA &&
            op != Opcode.PACKED_SWITCH && op != Opcode.SPARSE_SWITCH
        ) {
            offsetToIdx[idxToOffset[i] + insn.codeOffset]?.let { succ[i] += it }
        } else if (insn is OffsetInstruction && (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH)) {
            val payloadIdx = offsetToIdx[idxToOffset[i] + insn.codeOffset]
            val payload = payloadIdx?.let { code.getOrNull(it) } as? com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
            payload?.switchElements?.forEach { elem ->
                offsetToIdx[idxToOffset[i] + elem.offset]?.let { succ[i] += it }
            }
        }
    }
    for (tb in impl.tryBlocks) {
        val start = tb.startCodeAddress
        val end = start + tb.codeUnitCount
        val handlerIndices = tb.exceptionHandlers.mapNotNull { offsetToIdx[it.handlerCodeAddress] }
        for (i in code.indices) {
            if (idxToOffset[i] in start until end) succ[i].addAll(handlerIndices)
        }
    }

    val def = Array(code.size) { hashSetOf<Int>() }
    val use = Array(code.size) { hashSetOf<Int>() }
    for ((i, insn) in code.withIndex()) {
        val op = insn.opcode
        val sets = op.setsRegister()
        val setsWide = op.setsWideRegister()
        when (insn) {
            is ThreeRegisterInstruction -> {
                if (sets) {
                    def[i] += insn.registerA
                    if (setsWide) def[i] += insn.registerA + 1
                } else {
                    use[i] += insn.registerA
                }
                use[i] += insn.registerB
                use[i] += insn.registerC
                // Conservative wide-pair read protection for wide binops/aput-wide (dexlib2 Opcode.name is lowercase)
                if (op.name.contains("wide") || op.name.contains("long") || op.name.contains("double")) {
                    use[i] += insn.registerB + 1
                    use[i] += insn.registerC + 1
                    if (!sets) use[i] += insn.registerA + 1
                }
            }
            is TwoRegisterInstruction -> {
                val twoAddr = op.name.endsWith("/2addr")
                if (sets) {
                    def[i] += insn.registerA
                    if (setsWide) def[i] += insn.registerA + 1
                    if (twoAddr) {
                        use[i] += insn.registerA
                        if (setsWide) use[i] += insn.registerA + 1
                    }
                } else {
                    use[i] += insn.registerA
                    if (op.name.contains("wide") || op.name.contains("long") || op.name.contains("double")) {
                        use[i] += insn.registerA + 1
                    }
                }
                use[i] += insn.registerB
                if (op.name.contains("wide") || op.name.contains("long") || op.name.contains("double")) {
                    use[i] += insn.registerB + 1
                }
            }
            is OneRegisterInstruction -> {
                if (sets) {
                    def[i] += insn.registerA
                    if (setsWide) def[i] += insn.registerA + 1
                } else {
                    use[i] += insn.registerA
                    if (op.name.contains("wide")) use[i] += insn.registerA + 1
                }
            }
            is FiveRegisterInstruction, is RegisterRangeInstruction -> {
                use[i].addAll(insn.fbCallRegisters())
            }
        }
    }

    val liveIn = Array(code.size) { hashSetOf<Int>() }
    val liveOut = Array(code.size) { hashSetOf<Int>() }
    var changed = true
    var iter = 0
    while (changed && iter < 256) {
        changed = false
        iter++
        for (i in code.indices.reversed()) {
            val outSet = hashSetOf<Int>()
            for (s in succ[i]) outSet.addAll(liveIn[s])
            val inSet = hashSetOf<Int>()
            inSet.addAll(use[i])
            for (r in outSet) if (r !in def[i]) inSet += r
            if (outSet != liveOut[i] || inSet != liveIn[i]) {
                liveOut[i] = outSet
                liveIn[i] = inSet
                changed = true
            }
        }
    }
    if (changed) return null

    return (0..maxReg).firstOrNull { it !in liveIn[at] }
}

/**
 * Shared Falco analytics event factory gate (used by Don't Save Search History,
 * Don't Send Reel Watch History, and View Stories Anonymously).
 */
internal fun ensureFacebookAnalyticsEventsHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.analyticsEventsHooked) return

    val privacyContextDesc = "Lcom/facebook/logginginfra/falco/PrivacyContext;"
    val factories = mutableListOf<Pair<Method, FieldReference>>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || !AccessFlags.PRIVATE.isSet(m.accessFlags)) continue
            val params = m.parameterTypes.map { it.toString() }
            if (params.size != 2 || !params[0].startsWith("L") || params[1] != "Ljava/lang/String;" || !m.returnType.startsWith("L")) {
                continue
            }
            val code = m.implementation?.instructions?.toList() ?: continue
            val readsPrivacy = code.any {
                it.opcode == Opcode.IGET_OBJECT &&
                    ((it as ReferenceInstruction).reference as? FieldReference)?.type == privacyContextDesc
            }
            if (!readsPrivacy) continue
            val notLoggedFields = code.indices.mapNotNull { idx ->
                val load = code[idx]
                val ret = code.getOrNull(idx + 1)
                if (load.opcode != Opcode.SGET_OBJECT || ret?.opcode != Opcode.RETURN_OBJECT) return@mapNotNull null
                if ((load as OneRegisterInstruction).registerA != (ret as OneRegisterInstruction).registerA) return@mapNotNull null
                ((load as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == m.definingClass }
            }
            notLoggedFields.singleOrNull()?.let { factories += m to it }
        }
    }

    var hooked = 0
    for ((factory, notLogged) in factories) {
        val mut = findMutableFbMethod(factory)
        val regCount = mut.implementation?.registerCount ?: continue
        if (regCount < 4) continue
        val eventNameReg = regCount - 1
        val first = mut.getInstruction(0)
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { v$eventNameReg .. v$eventNameReg }, $SUPERSET_HOOKS_CLASS->shouldDropAnalyticsEvent(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_analytics_keep
                sget-object v0, $notLogged
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_analytics_keep", first),
        )
        hooked++
    }
    if (hooked == 0) {
        throw PatchException("Facebook Analytics Gate: Found ${factories.size} Falco factories but hooked 0.")
    }

    state.analyticsEventsHooked = true
}

/**
 * Shared FbMainTabActivityJewelController.getTrackedCountWithLogging hook
 * (used by Hide Reels Tab Dot and Hide Tab Badges).
 */
internal fun ensureFacebookJewelCountHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.jewelCountHooked) return

    val jewelMarker = "FbMainTabActivityJewelController.getTrackedCountWithLogging"
    val sessionDesc = "Lcom/facebook/auth/usersession/FbUserSession;"
    val tabTagDesc = "Lcom/facebook/navigation/tabbar/state/model/TabTag;"

    val counts = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            val params = m.parameterTypes.map { it.toString() }
            if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "I" &&
                params.size == 4 &&
                params[0] == sessionDesc &&
                params[1] == m.definingClass &&
                params[2] == tabTagDesc &&
                params[3] == "I" &&
                methodContainsString(m, jewelMarker)
            ) {
                counts += m
            }
        }
    }
    val countMethod = counts.singleOrNull()
        ?: throw PatchException("Facebook Tab Jewel Hook: Expected 1 getTrackedCountWithLogging method, found ${counts.size}.")

    val mut = findMutableFbMethod(countMethod)
    if (mut.fbLocalRegisterCount() < 1) {
        throw PatchException("Facebook Tab Jewel Hook: ${mut.fbDescriptor()} lacks 1 local register.")
    }
    val first = mut.getInstruction(0)
    mut.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p2 .. p2 }, $SUPERSET_HOOKS_CLASS->clearTabBadge(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zaxor_jewel_keep
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_jewel_keep", first),
    )

    state.jewelCountHooked = true
}

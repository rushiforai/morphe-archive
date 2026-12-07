package app.zaxor.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private const val SHORT_LINK_EXT = "Lapp/zaxor/extension/maps/MapsShortLinkExpander;"
private const val SHORT_LINK_TARGET = "Lapp/zaxor/extension/maps/MapsShortLinkExpander\$Target;"
private const val OPEN_BRIDGE = "zaxorOpenMapsLink"
private const val DYNAMIC_LINK_REGISTRAR =
    "Lcom/google/firebase/dynamiclinks/internal/FirebaseDynamicLinkRegistrar;"
private const val SHORT_LINK_PATTERN = "^https?://maps\\.app\\.goo\\.gl/.+"
private const val INTENT = "Landroid/content/Intent;"
private const val URI = "Landroid/net/Uri;"
private const val STRING = "Ljava/lang/String;"
private const val PATTERN = "Ljava/util/regex/Pattern;"

private fun Instruction.strVal(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.regA(): Int = (this as OneRegisterInstruction).registerA

private fun MethodReference.sigKey(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun FieldReference.sigKey(): String = "$definingClass->$name:$type"

private fun Instruction.memberKey(): String? = when (val ref = (this as? ReferenceInstruction)?.reference) {
    is MethodReference -> ref.sigKey()
    is FieldReference -> ref.sigKey()
    else -> null
}

/**
 * Expands https://maps.app.goo.gl/... short links directly via HTTPS redirect resolution so
 * shared Google Maps links work reliably on Ungoogled Maps and microG-RE without requiring
 * Play Services Firebase Dynamic Links. Adapted from fangkampanat's SendToCarLinks architecture
 * (GPL-3.0) with Zaxor's runtime toggle, Master Pause, and strict URI validation.
 */
@Suppress("unused")
val shortLinkExpanderPatch = bytecodePatch(
    name = "Expand short Maps links",
    description = "Expands https://maps.app.goo.gl/... short links directly over HTTPS so shared " +
        "Google Maps links open without Google Play Services or Firebase Dynamic Links. " +
        "Toggleable in Customization and respects Master Pause.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val log = Logger.getLogger("app.zaxor.patches.maps.misc.ShortLinkExpanderPatch")
        val getter = resolveDynamicLinkGetter()
        val patternField = resolveShortLinkPatternField()

        val sites = mutableListOf<Pair<Method, Int>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Z" || m.parameterTypes.map(CharSequence::toString) != listOf(INTENT, URI)) continue
                m.implementation?.instructions?.forEachIndexed { idx, insn ->
                    if (insn.memberKey() == getter.sigKey()) sites += m to idx
                }
            }
        }
        val (site, call) = sites.singleOrNull()
            ?: throw PatchException("Expected one Intent/Uri getDynamicLink site, found ${sites.size}")
        val processor = site.definingClass
        val mutable = mutableClassDefBy(processor).methods.single {
            it.name == site.name && it.returnType == site.returnType && it.parameterTypes == site.parameterTypes
        }
        val code = mutable.implementation!!.instructions
        val block = matchDynamicLinkBlock(code, call, getter, patternField, processor)
            ?: throw PatchException("Unexpected Dynamic Links block in $site @$call")
        val (openHandler, urlSource) = resolveContinuation(block.listener, processor)
        if (site.implementation!!.instructions.none { it.memberKey() == openHandler.sigKey() }) {
            throw PatchException("$site does not call Maps URL handler $openHandler")
        }
        if (!mutable.isDeadFrom(call + 8, setOf(block.task, block.listenerRegister, block.failureRegister))) {
            throw PatchException("Dynamic Links scratch registers remain live after block in $site")
        }

        addOpenMapsLinkBridge(processor, urlSource, openHandler)
        mutable.addInstructionsWithLabels(
            call,
            """
                invoke-static { v${block.processor}, v${block.intent}, v${block.referrer} }, $SHORT_LINK_EXT->expand(Ljava/lang/Object;$INTENT$URI)Z
                move-result v${block.listenerRegister}
                if-eqz v${block.listenerRegister}, :zaxor_dynamic_link
                const/4 v${block.listenerRegister}, 0x0
                goto/16 :zaxor_short_link_expanded
            """.trimIndent(),
            ExternalLabel("zaxor_dynamic_link", code[call]),
            ExternalLabel("zaxor_short_link_expanded", code[call + 8]),
        )
        markZaxorPatched("shortLinkExpandPatched")
        log.info("ShortLinkExpander: hooked $site @$call -> ${openHandler.sigKey()}")
    }
}

private fun BytecodePatchContext.resolveDynamicLinkGetter(): MethodReference {
    val registrar = classDefByOrNull(DYNAMIC_LINK_REGISTRAR)
        ?: throw PatchException("Missing $DYNAMIC_LINK_REGISTRAR")
    val created = registrar.methods.flatMap { m ->
        m.implementation?.instructions?.filter { it.opcode == Opcode.NEW_INSTANCE }
            ?.map { ((it as ReferenceInstruction).reference as TypeReference).type }.orEmpty()
    }.toSet()
    val getters = created.mapNotNull { type ->
        val base = classDefByOrNull(type)?.superclass?.let { classDefByOrNull(it) } ?: return@mapNotNull null
        if (!AccessFlags.ABSTRACT.isSet(base.accessFlags)) return@mapNotNull null
        if (base.methods.none {
                it.name == "getInstance" && it.parameterTypes.isEmpty() &&
                    it.returnType == base.type && AccessFlags.STATIC.isSet(it.accessFlags)
            }
        ) return@mapNotNull null
        base.methods.filter {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf(INTENT)
        }.singleOrNull()
    }.distinctBy { it.sigKey() }
    return getters.singleOrNull()
        ?: throw PatchException("Expected one FirebaseDynamicLinks.getDynamicLink, found ${getters.size}")
}

private fun BytecodePatchContext.resolveShortLinkPatternField(): FieldReference {
    val found = mutableListOf<FieldReference>()
    classDefForEach { cls ->
        if (ownExtensionClass(cls.type)) return@classDefForEach
        val code = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
            ?: return@classDefForEach
        code.forEachIndexed { idx, insn ->
            if (insn.strVal() != SHORT_LINK_PATTERN) return@forEachIndexed
            val store = (idx + 1 until minOf(code.size, idx + 6)).firstOrNull { code[it].opcode == Opcode.SPUT_OBJECT }
                ?: throw PatchException("Short-link pattern not stored in static field of ${cls.type}")
            val field = (code[store] as ReferenceInstruction).reference as FieldReference
            if (field.definingClass != cls.type || field.type != PATTERN) {
                throw PatchException("Unexpected short-link pattern field $field")
            }
            found += field
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one short-link pattern field, found ${found.size}")
}

private class DynamicLinkSite(
    val processor: Int,
    val intent: Int,
    val referrer: Int,
    val task: Int,
    val listener: String,
    val listenerRegister: Int,
    val failureRegister: Int,
)

private fun matchDynamicLinkBlock(
    code: List<BuilderInstruction>,
    call: Int,
    getter: MethodReference,
    pattern: FieldReference,
    processor: String,
): DynamicLinkSite? {
    if (call < 1 || call + 8 > code.lastIndex) return null
    if ((call..call + 7).any { code[it].location.labels.isNotEmpty() }) return null
    val lastPattern = (call - 1 downTo maxOf(0, call - 40)).firstOrNull {
        code[it].opcode == Opcode.SGET_OBJECT &&
            ((code[it] as ReferenceInstruction).reference as FieldReference).type == PATTERN
    } ?: return null
    if (code[lastPattern].memberKey() != pattern.sigKey()) return null

    val cast = code[call - 1]
    val dynamicLink = code[call] as? FiveRegisterInstruction ?: return null
    if (cast.opcode != Opcode.CHECK_CAST ||
        ((cast as ReferenceInstruction).reference as TypeReference).type != getter.definingClass
    ) return null
    if (dynamicLink.registerCount != 2 || cast.regA() != dynamicLink.registerC) return null
    val intent = dynamicLink.registerD

    val result = code[call + 1]
    val newListener = code[call + 2]
    val initListener = code[call + 3] as? FiveRegisterInstruction ?: return null
    val addSuccess = code[call + 4] as? FiveRegisterInstruction ?: return null
    val newFailure = code[call + 5]
    val initFailure = code[call + 6]
    val addFailure = code[call + 7] as? FiveRegisterInstruction ?: return null
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT || newListener.opcode != Opcode.NEW_INSTANCE ||
        initListener.opcode != Opcode.INVOKE_DIRECT || addSuccess.opcode != Opcode.INVOKE_VIRTUAL ||
        newFailure.opcode != Opcode.NEW_INSTANCE || initFailure.opcode != Opcode.INVOKE_DIRECT ||
        addFailure.opcode != Opcode.INVOKE_VIRTUAL
    ) return null

    val task = result.regA()
    val listener = ((newListener as ReferenceInstruction).reference as TypeReference).type
    val listenerInit = (initListener as ReferenceInstruction).reference as MethodReference
    val initParams = listenerInit.parameterTypes.map(CharSequence::toString)
    val matches3 = initParams == listOf(processor, INTENT, URI) && initListener.registerCount == 4
    val matches4 = initParams == listOf(processor, INTENT, URI, "I") && initListener.registerCount == 5
    if (listenerInit.definingClass != listener || listenerInit.name != "<init>" ||
        (!matches3 && !matches4) ||
        initListener.registerC != newListener.regA() ||
        initListener.registerE != intent
    ) return null

    for (add in listOf(addSuccess, addFailure)) {
        val ref = (add as ReferenceInstruction).reference as MethodReference
        if (ref.definingClass != getter.returnType || ref.parameterTypes.size != 1 ||
            add.registerCount != 2 || add.registerC != task
        ) return null
    }
    if (addSuccess.registerD != newListener.regA() || addFailure.registerD != newFailure.regA()) return null

    val site = DynamicLinkSite(
        processor = initListener.registerD,
        intent = intent,
        referrer = initListener.registerF,
        task = task,
        listener = listener,
        listenerRegister = newListener.regA(),
        failureRegister = newFailure.regA(),
    )
    if (listOf(site.processor, site.intent, site.referrer, site.listenerRegister).any { it > 15 }) return null
    return site
}

private fun BytecodePatchContext.resolveContinuation(
    listener: String,
    processor: String,
): Pair<MethodReference, MethodReference> {
    val listenerClass = classDefByOrNull(listener)
        ?: throw PatchException("Missing Dynamic Links listener $listener")
    val handlers = listenerClass.methods.flatMap { m ->
        m.implementation?.instructions?.mapNotNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            val params = ref.parameterTypes.map(CharSequence::toString)
            if (insn.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == processor &&
                ref.returnType == "V" && params.size == 4 && params.drop(1) == listOf(INTENT, URI, STRING)
            ) m to ref else null
        }.orEmpty()
    }
    val (method, open) = handlers.singleOrNull()
        ?: throw PatchException("Expected one Maps URL continuation in $listener, found ${handlers.size}")
    val sources = method.implementation!!.instructions.mapNotNull { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        ref.takeIf {
            insn.opcode == Opcode.INVOKE_STATIC &&
                it.parameterTypes.map(CharSequence::toString) == listOf(INTENT) &&
                it.returnType == open.parameterTypes.first().toString()
        }
    }.distinctBy { it.sigKey() }
    val urlSource = sources.singleOrNull()
        ?: throw PatchException("Expected one URL source helper in $method, found ${sources.size}")
    return open to urlSource
}

private fun BytecodePatchContext.addOpenMapsLinkBridge(
    processor: String,
    urlSource: MethodReference,
    openHandler: MethodReference,
) {
    val processorClass = mutableClassDefBy(processor)
    if (processorClass.methods.any { it.name == OPEN_BRIDGE }) {
        throw PatchException("$processor already defines $OPEN_BRIDGE")
    }
    if (SHORT_LINK_TARGET !in processorClass.interfaces) {
        processorClass.interfaces.add(SHORT_LINK_TARGET)
    }
    // 5 total registers: v0 (local source), p0=v1 (this), p1=v2 (Intent), p2=v3 (Uri), p3=v4 (String).
    processorClass.methods.add(
        ImmutableMethod(
            processor,
            OPEN_BRIDGE,
            listOf(INTENT, URI, STRING).map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, ${urlSource.sigKey()}
                    move-result-object v0
                    invoke-virtual { p0, v0, p1, p2, p3 }, ${openHandler.sigKey()}
                    return-void
                """.trimIndent(),
            )
        },
    )
}

/** Checks that every register in [registers] is dead along all control-flow paths from [start]. */
private fun MutableMethod.isDeadFrom(start: Int, registers: Set<Int>): Boolean {
    val impl = implementation ?: return false
    val code = impl.instructions
    val visited = mutableSetOf<Pair<Int, Set<Int>>>()
    val queue = ArrayDeque<Pair<Int, Set<Int>>>()
    queue.add(start to registers)
    while (queue.isNotEmpty()) {
        val (idx, live) = queue.removeFirst()
        if (idx !in code.indices || live.isEmpty()) continue
        if (!visited.add(idx to live)) continue
        val insn = code[idx]
        if (insn.readsRegisters().any { it in live }) return false
        val after = live - insn.writesRegisters()
        if (after.isEmpty()) continue
        if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) return false
        if (insn is BuilderOffsetInstruction) {
            queue.add(insn.target.location.index to after)
        }
        val op = insn.opcode
        if (op != Opcode.GOTO && op != Opcode.GOTO_16 && op != Opcode.GOTO_32 &&
            op != Opcode.RETURN && op != Opcode.RETURN_VOID && op != Opcode.RETURN_OBJECT &&
            op != Opcode.RETURN_WIDE && op != Opcode.THROW
        ) {
            queue.add(idx + 1 to after)
        }
    }
    return true
}

private fun Instruction.writesRegisters(): Set<Int> {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return emptySet()
    return if (opcode.setsWideRegister()) setOf(registerA, registerA + 1) else setOf(registerA)
}

private fun Instruction.readsRegisters(): Set<Int> {
    val out = mutableSetOf<Int>()
    when (this) {
        is FiveRegisterInstruction -> {
            val rs = listOf(registerC, registerD, registerE, registerF, registerG)
            for (i in 0 until registerCount) out += rs[i]
        }
        is RegisterRangeInstruction -> {
            for (r in startRegister until startRegister + registerCount) out += r
        }
        is ThreeRegisterInstruction -> {
            if (!opcode.setsRegister()) out += registerA
            out += registerB
            out += registerC
        }
        is TwoRegisterInstruction -> {
            if (!opcode.setsRegister()) out += registerA
            out += registerB
        }
        is OneRegisterInstruction -> {
            if (!opcode.setsRegister()) out += registerA
        }
    }
    return out
}

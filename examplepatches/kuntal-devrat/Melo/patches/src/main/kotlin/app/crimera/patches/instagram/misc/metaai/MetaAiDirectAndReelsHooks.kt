/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.metaai

import app.crimera.patches.instagram.utils.bytecode.classesCalling
import app.crimera.patches.instagram.utils.bytecode.classesHolding
import app.crimera.patches.instagram.utils.bytecode.classesLoading
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.parameterRegister
import app.crimera.patches.instagram.utils.bytecode.reachingWrites
import app.crimera.patches.instagram.utils.bytecode.requireLocals
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMPOSER_BUTTON = "$HIDE_META_AI_CLASS->composerButton(${OBJECT}I)Z"
private const val INBOX_ROW = "$HIDE_META_AI_CLASS->inboxRow($OBJECT)$OBJECT"
private const val ABOUT_THIS_REEL = "$HIDE_META_AI_CLASS->aboutThisReel($OBJECT)$OBJECT"
private const val ASK_META_AI_BOX = "$HIDE_META_AI_CLASS->askMetaAiBox(Landroid/view/ViewGroup;$VIEW)V"
private const val BLEND_BUTTON = "$HIDE_META_AI_CLASS->blendButton()Z"
private const val STORY_CREDIT = "$HIDE_META_AI_CLASS->storyCredit($OBJECT)Z"
private const val RESTYLE_BYLINE = "$HIDE_META_AI_CLASS->restyleByline($OBJECT)Z"
private const val RESTYLE_PILL = "$HIDE_META_AI_CLASS->restylePill()Z"

private val COMPOSER_BUTTON_NAMES = listOf("META_AI_DISCOVERY", "META_AI_INVOCATION", "META_AI_VOICE")
private val COMPOSER_BUTTON_RESOURCE_NAMES = listOf(
    "row_thread_composer_meta_ai_discover",
    "row_thread_composer_meta_ai_invocation",
    "row_thread_composer_meta_ai_voice",
)
private const val FIND_VIEW = "${VIEW}->findViewById(I)${VIEW}"

private const val INBOX_ROW_NAME = "HatchInboxRow"
private const val INBOX_SECTION_MARKER = "No section generator found for section type "

private const val REELS_MENU_NAME = "ClipsOrganicMediaItemViewMoreOptionsController"
private val FACTORY_PARAMETERS = listOf(USER_SESSION, STRING, "Z", "Z")
private val SUMMARY_ROW_STRINGS = listOf("overflow_open", "defer_eligibility_enabled")
private val COMPOSER_LAMBDA = Regex("Lcom/instagram/metaai/aidiscovery/AiDiscoveryMenuHelper\\\$createComposerView\\\$\\d+;")
private const val ADD_VIEW = "Landroid/view/ViewGroup;->addView(${VIEW})V"
private val MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

private const val BLEND_SURFACE = 0x45
private const val ATTRIBUTION_TYPE = "Lcom/instagram/model/reels/ReelHeaderAttributionType;"
private val STORY_CREDIT_PARAMETERS = listOf(
    "Landroid/content/Context;",
    USER_SESSION,
    ATTRIBUTION_TYPE,
    "Lcom/instagram/model/reels/ReelItem;",
)

private const val EDITS_GATE_PREFIX = "EDITS_"
private const val RESTYLE_GATE = "EDITS_AI_RESTYLE"
private val RESTYLE_GATE_PARAMETERS = listOf(USER_SESSION, STRING)
private const val RESTYLE_TOOL = "BASEL_MODIFY"
private const val RESTYLE_PILL_ATTRIBUTION = "BASEL_CREATIVE_TOOL_ATTRIBUTION"

internal class ComposerVisibilitySite(val type: String, val name: String, val parameters: List<String>)
internal class InboxRowSite(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val read: Int,
    val register: Int,
    val model: String,
)
internal class AboutSummary(val factory: String, val calls: List<HookSite>)
internal class AskBoxSite(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val addView: Int,
)
internal class BlendVisibilityCheck(val type: String, val name: String, val parameters: List<String>, val returnType: String)
internal class StoryCreditCheck(val type: String, val name: String, val parameters: List<String>)
internal class RestyleCreditCheck(val type: String, val name: String, val parameters: List<String>)

internal fun BytecodePatchContext.findComposerButtonVisibility(): ComposerVisibilitySite {
    val buttonEnum = classesHolding(*COMPOSER_BUTTON_NAMES.toTypedArray()).filter { candidate ->
        candidate.superclass == "Ljava/lang/Enum;" && candidate.methods.any { method ->
            method.name == "<clinit>" && method.constStrings().containsAll(COMPOSER_BUTTON_NAMES)
        }
    }.singleOrNull() ?: refuseMetaAi("expected 1 composer button enum")

    val ids = COMPOSER_BUTTON_RESOURCE_NAMES.map { resourceId(ResourceType.ID, it).toInt() }
    val loadingSets = ids.map { id -> classesLoading(id.toLong()).mapTo(HashSet()) { it.type } }
    val lookups = classesLoading(ids.first().toLong())
        .filter { candidate -> loadingSets.all { candidate.type in it } }
        .flatMap { candidate -> candidate.methods.map { candidate to it } }
        .filter { (_, method) ->
            method.parameterTypes.isEmpty() && method.returnType == OBJECT &&
                method.code().mapNotNull { it.narrowLiteralOrNull() }.containsAll(ids)
        }
    val (lookupClass, lookup) = lookups.singleOrNull()
        ?: refuseMetaAi("${lookups.size} optional composer lookup methods, not one")
    requireOptionalLookups(lookup, ids)

    val candidates = classesCalling(lookupClass.type, "<init>").filter { candidate ->
        candidate.methods.any { method ->
            method.name == "<init>" && method.code().any { instruction ->
                instruction.methodRef()?.let { it.definingClass == lookupClass.type && it.name == "<init>" } == true
            }
        }
    }.flatMap { candidate ->
        candidate.methods.filter { method -> isVisibilityDispatcher(candidate, method, buttonEnum.type) }
            .map { candidate to it }
    }
    val (controller, method) = candidates.singleOrNull()
        ?: refuseMetaAi("${candidates.size} native composer visibility dispatchers, not one")
    return ComposerVisibilitySite(controller.type, method.name, method.parameterTypes.map(CharSequence::toString))
}

internal fun BytecodePatchContext.holdComposerButtons(site: ComposerVisibilitySite) {
    val method = mutableMethodOf(site.type, site.name, site.parameters, "V")
    method.addInstructions(
        0,
        """
            invoke-static/range { p2 .. p3 }, $COMPOSER_BUTTON
            move-result p3
        """,
    )
}

private fun requireOptionalLookups(method: Method, ids: List<Int>) {
    val code = method.code()
    for (id in ids) {
        val loads = code.indices.filter { code[it].narrowLiteralOrNull() == id }
        val load = loads.singleOrNull() ?: refuseMetaAi("composer view 0x${id.toString(16)} is loaded ${loads.size} times, not once")
        val result = code.getOrNull(load + 2) as? OneRegisterInstruction
        val zero = code.getOrNull(load + 3) as? OneRegisterInstruction
        val test = code.getOrNull(load + 4) as? OneRegisterInstruction
        val target = code.branchTarget(load + 4)
        if (code.getOrNull(load + 1)?.methodRef()?.toString() != FIND_VIEW ||
            code[load + 1].arguments().lastOrNull() != (code[load] as OneRegisterInstruction).registerA ||
            code.getOrNull(load + 2)?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            (code.getOrNull(load + 3) as? NarrowLiteralInstruction)?.narrowLiteral != 0 ||
            code.getOrNull(load + 4)?.opcode != Opcode.IF_EQZ ||
            result == null || zero == null || test?.registerA != result.registerA ||
            target == null || code[target].opcode != Opcode.RETURN_OBJECT ||
            (code[target] as OneRegisterInstruction).registerA != zero.registerA
        ) {
            refuseMetaAi("composer view 0x${id.toString(16)} isn't an optional lookup returning null when absent")
        }
    }
}

private fun isVisibilityDispatcher(owner: ClassDef, method: Method, buttonEnum: String): Boolean {
    val parameters = method.parameterTypes.map(CharSequence::toString)
    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V" ||
        parameters.size != 3 || parameters[1] != buttonEnum || parameters[2] != "Z"
    ) {
        return false
    }
    val firstParameter = (method.implementation?.registerCount ?: return false) - 4
    val incoming = (firstParameter..firstParameter + 3).toList()
    val code = method.code()
    val call = code.firstOrNull()?.methodRef() ?: return false
    val callParameters = call.parameterTypes.map(CharSequence::toString)
    val getter = owner.methods.singleOrNull {
        it.name == call.name && it.parameterTypes.map(CharSequence::toString) == callParameters && it.returnType == VIEW
    } ?: return false
    val asksItsGetter = when (code[0].opcode) {
        Opcode.INVOKE_DIRECT -> callParameters == parameters && code[0].arguments() == incoming
        Opcode.INVOKE_STATIC -> AccessFlags.STATIC.isSet(getter.accessFlags) &&
            callParameters.size == parameters.size + 1 &&
            callParameters.indices.any { at ->
                callParameters[at] == owner.type &&
                    code[0].arguments().getOrNull(at) == incoming[0] &&
                    callParameters.filterIndexed { index, _ -> index != at } == parameters &&
                    code[0].arguments().filterIndexed { index, _ -> index != at } == incoming.drop(1)
            }
        else -> false
    }
    if (!asksItsGetter || call.definingClass != owner.type || call.returnType != VIEW ||
        getter.code().none {
            it.methodRef()?.let { ref -> ref.name == "getView" && ref.parameterTypes.isEmpty() && ref.returnType == VIEW } == true
        }
    ) {
        return false
    }
    val result = (code.getOrNull(1) as? OneRegisterInstruction)?.registerA ?: return false
    val skip = code.branchTarget(2) ?: return false
    val hide = code.branchTarget(3) ?: return false
    if (code.getOrNull(1)?.opcode != Opcode.MOVE_RESULT_OBJECT || code.getOrNull(2)?.opcode != Opcode.IF_EQZ ||
        (code[2] as OneRegisterInstruction).registerA != result || code[skip].opcode != Opcode.RETURN_VOID ||
        code.getOrNull(3)?.opcode != Opcode.IF_EQZ || (code[3] as OneRegisterInstruction).registerA != incoming[3]
    ) {
        return false
    }
    val setters = code.indices.filter { index ->
        val ref = code[index].methodRef()
        val args = code[index].arguments()
        args.firstOrNull() == result && ref?.returnType == "V" && (
            code[index].opcode == Opcode.INVOKE_STATIC && ref.parameterTypes.map(CharSequence::toString) == listOf(VIEW, "I", "I") ||
                code[index].opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == VIEW && ref.name == "setVisibility" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("I")
            )
    }
    val setter = setters.singleOrNull() ?: return false
    val visibility = code[setter].arguments()[1]
    if ((code[hide] as? NarrowLiteralInstruction)?.narrowLiteral != 8 || (code[hide] as? OneRegisterInstruction)?.registerA != visibility ||
        code.getOrNull(hide + 1)?.opcode !in listOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
    ) {
        return false
    }
    val join = code.branchTarget(hide + 1) ?: return false
    if (join < 1 || join > setter || (code[join - 1] as? NarrowLiteralInstruction)?.narrowLiteral != 0 ||
        (code[join - 1] as? OneRegisterInstruction)?.registerA != visibility ||
        (join until setter).any { code[it].writesRegister(visibility) || code[it] is OffsetInstruction || !code[it].opcode.canContinue() }
    ) {
        return false
    }
    return code.drop(setter + 1).count { instruction ->
        val ref = instruction.methodRef()
        ref?.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == parameters &&
            instruction.arguments().drop(1) == incoming.drop(1)
    } == 1
}

internal fun BytecodePatchContext.findOptionalInboxRow(): InboxRowSite {
    val renderers = classesLoadingString(INBOX_ROW_NAME).sortedBy { it.type }.flatMap { it.methods }.filter { method ->
        val parameters = method.parameterTypes.map(CharSequence::toString)
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && parameters.size == 6 &&
            parameters.take(4).all { it.startsWith("L") } && parameters.takeLast(2) == listOf("I", "I") &&
            loadsString(method, INBOX_ROW_NAME)
    }
    val renderer = renderers.singleOrNull() ?: refuseMetaAi("${renderers.size} Hatch row renderers, not one")
    val model = renderer.parameterTypes[3].toString()
    val callers = classesCalling(renderer.definingClass, renderer.name).sortedBy { it.type }.flatMap { it.methods }.filter { method ->
        method.code().any { it.methodRef()?.toString() == renderer.toString() }
    }
    val callbacks = callers.filter { method ->
        val code = method.code()
        code.filter { it.methodRef()?.toString() == renderer.toString() }.all { call ->
            call.arguments().getOrNull(3)?.let { code.castsToModel(it, model) } == true
        }
    }
    if (callers.isEmpty() || callbacks.size != callers.size) {
        refuseMetaAi("${callers.size} Hatch row item callbacks, ${callbacks.size} of them handing it the row model")
    }
    fun site(method: Method, read: Int) = InboxRowSite(
        method.definingClass, method.name, method.parameterTypes.map(CharSequence::toString),
        method.returnType, read, (method.code()[read] as OneRegisterInstruction).registerA, model,
    )
    val builders = classesHolding(INBOX_SECTION_MARKER).filter { owner ->
        owner.methods.any { method -> method.code().any { it.stringValue() == INBOX_SECTION_MARKER } }
    }.flatMap { owner ->
        owner.methods.mapNotNull { method -> (optionalInboxRead(method, model) ?: assignedInboxRead(method, model))?.let { site(method, it) } }
    }
    val members = Fingerprint(filters = listOf(fieldAccess(type = model, opcode = Opcode.IGET_OBJECT))).matchAllOrNull().orEmpty()
        .map { it.originalMethod }
        .filter { !it.definingClass.startsWith("Lapp/morphe/extension/") }
        .distinctBy { it.toString() }
        .mapNotNull { method -> memberInboxRead(method, model)?.let { site(method, it) } }
    val candidates = (builders + members).distinctBy { "${it.type}->${it.name}${it.parameters}" }
    return candidates.singleOrNull() ?: refuseMetaAi("${candidates.size} optional Hatch inbox row reads, not one")
}

internal fun BytecodePatchContext.holdOptionalInboxRow(site: InboxRowSite) {
    val method = mutableMethodOf(site.type, site.name, site.parameters, site.returnType)
    method.addInstructions(
        site.read + 1,
        """
            invoke-static/range { v${site.register} .. v${site.register} }, $INBOX_ROW
            move-result-object v${site.register}
            check-cast v${site.register}, ${site.model}
        """,
    )
}

private fun assignedInboxRead(method: Method, model: String): Int? {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z" ||
        method.parameterTypes.size != 4 || method.parameterTypes.any { !it.startsWith("L") }
    ) return null
    val code = method.code()
    val read = code.indices.singleOrNull { code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.type == model } ?: return null
    if (code.indices.any { index -> code.branchTarget(index)?.let { it in read + 1..read + 4 } == true }) return null
    val register = (code[read] as OneRegisterInstruction).registerA
    val skip = code.branchTarget(read + 1) ?: return null
    val eligibility = code.getOrNull(read + 2) as? TwoRegisterInstruction ?: return null
    if (code[read + 1].opcode != Opcode.IF_EQZ || (code[read + 1] as OneRegisterInstruction).registerA != register ||
        code[read + 2].opcode != Opcode.IGET_BOOLEAN || eligibility.registerB != register ||
        code[read + 2].fieldRef()?.let { it.definingClass != model || it.type != "Z" } != false ||
        code.getOrNull(read + 3)?.opcode != Opcode.IF_EQZ || (code[read + 3] as OneRegisterInstruction).registerA != eligibility.registerA ||
        code.branchTarget(read + 3) != skip
    ) return null
    val copy = (read + 4 until code.size).firstOrNull { index ->
        code[index].opcode in MOVES && (code[index] as TwoRegisterInstruction).registerB == register
    } ?: return null
    val row = (code[copy] as TwoRegisterInstruction).registerA
    if (row == register || code.getOrNull(copy + 1)?.opcode !in listOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) ||
        code.branchTarget(copy + 1) != skip
    ) return null
    for (index in read + 4 until copy) {
        val target = code.branchTarget(index)
        if ((target != null && target != skip && target != copy) ||
            code[index].writesRegister(register) || code[index].writesRegister(row)
        ) return null
    }
    val sources = reachingWrites(method, code, row, read)
    if (sources.isEmpty() || sources.any { (code.getOrNull(it) as? NarrowLiteralInstruction)?.narrowLiteral != 0 || code[it].opcode.setsWideRegister() }) {
        return null
    }
    val add = code.indices.singleOrNull { index ->
        code[index].opcode == Opcode.INVOKE_VIRTUAL &&
            code[index].methodRef()?.toString() == "Ljava/util/AbstractCollection;->add($OBJECT)Z" &&
            code[index].arguments().lastOrNull() == row
    } ?: return null
    val insertionGuards = code.indices.filter { index ->
        index !in read..copy + 1 && index < add && code[index].opcode == Opcode.IF_EQZ &&
            (code[index] as OneRegisterInstruction).registerA == row && code.branchTarget(index)?.let { it > add } == true
    }
    return read.takeIf { insertionGuards.size == 1 }
}

private fun optionalInboxRead(method: Method, model: String): Int? {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z" ||
        method.parameterTypes.size != 4 || method.parameterTypes.any { !it.startsWith("L") }
    ) return null
    val code = method.code()
    val read = code.indices.singleOrNull { code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.type == model } ?: return null
    if (code.indices.any { index -> code.branchTarget(index)?.let { it in read + 1..read + 4 } == true }) return null
    val register = (code[read] as OneRegisterInstruction).registerA
    val skip = code.branchTarget(read + 1) ?: return null
    val nullMove = code.getOrNull(skip) as? TwoRegisterInstruction ?: return null
    val eligibility = code.getOrNull(read + 2) as? TwoRegisterInstruction ?: return null
    if (code.getOrNull(read + 1)?.opcode != Opcode.IF_EQZ || (code[read + 1] as OneRegisterInstruction).registerA != register ||
        code.getOrNull(read + 2)?.opcode != Opcode.IGET_BOOLEAN || eligibility.registerB != register ||
        code[read + 2].fieldRef()?.let { it.definingClass != model || it.type != "Z" } != false ||
        code.getOrNull(read + 3)?.opcode != Opcode.IF_NEZ || (code[read + 3] as OneRegisterInstruction).registerA != eligibility.registerA ||
        code.branchTarget(read + 3) != skip + 1 || code.getOrNull(read + 4)?.opcode !in listOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) ||
        code.branchTarget(read + 4) != skip || code[skip].opcode !in MOVES || nullMove.registerA != register
    ) return null
    val sources = reachingWrites(method, code, nullMove.registerB, read)
    if (sources.isEmpty() || sources.any { (code.getOrNull(it) as? NarrowLiteralInstruction)?.narrowLiteral != 0 || code[it].opcode.setsWideRegister() }) {
        return null
    }
    val add = code.indices.singleOrNull { index ->
        code[index].opcode == Opcode.INVOKE_VIRTUAL &&
            code[index].methodRef()?.toString() == "Ljava/util/AbstractCollection;->add($OBJECT)Z" &&
            code[index].arguments().lastOrNull() == register
    } ?: return null
    val insertionGuards = code.indices.filter { index ->
        index > read + 4 && index < add && code[index].opcode == Opcode.IF_EQZ &&
            (code[index] as OneRegisterInstruction).registerA == register && code.branchTarget(index)?.let { it > add } == true
    }
    return read.takeIf { insertionGuards.size == 1 }
}

private fun memberInboxRead(method: Method, model: String): Int? {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return null
    val code = method.code()
    val read = code.indices.singleOrNull { code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.type == model } ?: return null
    if (code[read].fieldRef()?.definingClass != method.definingClass) return null
    if (code.indices.any { index -> code.branchTarget(index)?.let { it in read + 1..read + 3 } == true }) return null
    val register = (code[read] as OneRegisterInstruction).registerA
    val skip = code.branchTarget(read + 1) ?: return null
    val eligibility = code.getOrNull(read + 2) as? TwoRegisterInstruction ?: return null
    val clear = code.getOrNull(skip) as? TwoRegisterInstruction ?: return null
    if (code[read + 1].opcode != Opcode.IF_EQZ || (code[read + 1] as OneRegisterInstruction).registerA != register ||
        code[read + 2].opcode != Opcode.IGET_BOOLEAN || eligibility.registerB != register ||
        code[read + 2].fieldRef()?.let { it.definingClass != model || it.type != "Z" } != false ||
        code.getOrNull(read + 3)?.opcode != Opcode.IF_EQZ || (code[read + 3] as OneRegisterInstruction).registerA != eligibility.registerA ||
        code.branchTarget(read + 3) != skip || code[skip].opcode !in MOVES || clear.registerA != register
    ) return null
    val sources = reachingWrites(method, code, clear.registerB, skip)
    if (sources.isEmpty() || sources.any { (code.getOrNull(it) as? NarrowLiteralInstruction)?.narrowLiteral != 0 || code[it].opcode.setsWideRegister() }) {
        return null
    }
    val add = code.indices.singleOrNull { index ->
        code[index].opcode == Opcode.INVOKE_VIRTUAL &&
            code[index].methodRef()?.toString() == "Ljava/util/AbstractCollection;->add($OBJECT)Z" &&
            code[index].arguments().lastOrNull() == register
    } ?: return null
    val guards = code.indices.filter { index ->
        index !in read..read + 3 && index < add && code[index].opcode == Opcode.IF_EQZ &&
            (code[index] as OneRegisterInstruction).registerA == register && code.branchTarget(index)?.let { it > add } == true
    }
    return read.takeIf { guards.isNotEmpty() }
}

private fun List<Instruction>.castsToModel(register: Int, model: String): Boolean {
    fun cast(target: Int) = any {
        it.opcode == Opcode.CHECK_CAST && it.typeOrRefText() == model && (it as OneRegisterInstruction).registerA == target
    }
    return cast(register) || any { move ->
        move.opcode in MOVES && (move as TwoRegisterInstruction).registerA == register && cast(move.registerB)
    }
}

internal fun BytecodePatchContext.findAboutSummaryCalls(): AboutSummary {
    val reelsMenus = classesLoadingString(REELS_MENU_NAME)
    val factoryRefs = reelsMenus.flatMap { it.methods }.flatMap { method ->
        method.code().mapNotNull { instruction ->
            if (instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE) return@mapNotNull null
            val ref = instruction.methodRef() ?: return@mapNotNull null
            if (ref.returnType == ref.definingClass &&
                ref.parameterTypes.map(CharSequence::toString) == FACTORY_PARAMETERS
            ) {
                ref
            } else {
                null
            }
        }
    }.distinctBy { it.toString() }
    val factory = factoryRefs.singleOrNull()
        ?: refuseMetaAi("expected 1 About this reel summary factory called from $REELS_MENU_NAME, found ${factoryRefs.size}")
    val reference = factory.toString()
    val reelsMenuTypes = reelsMenus.map { it.type }.toSet()
    var reelsMenuAsks = false
    val calls = classesCalling(factory.definingClass, factory.name).flatMap { classDef ->
        classDef.methods.flatMap { method ->
            val code = method.code()
            code.indices.filter { code[it].methodRef()?.toString() == reference }.map { index ->
                val where = "${classDef.type}->${method.name}"
                if (code[index].opcode != Opcode.INVOKE_STATIC && code[index].opcode != Opcode.INVOKE_STATIC_RANGE) {
                    refuseMetaAi("$where calls the summary factory with ${code[index].opcode}")
                }
                val result = code.getOrNull(index + 1)
                if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) refuseMetaAi("$where drops the summary factory's answer")
                if (classDef.type in reelsMenuTypes) reelsMenuAsks = true
                HookSite(
                    classDef.type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType,
                    index + 1, (result as OneRegisterInstruction).registerA,
                )
            }
        }
    }
    if (!reelsMenuAsks) refuseMetaAi("the Reels More menu never asks the summary factory")
    return AboutSummary(factory.definingClass, calls)
}

internal fun BytecodePatchContext.dropAboutSummary(summary: AboutSummary) {
    summary.calls.groupBy { listOf(it.type, it.name, it.parameters, it.returnType) }.values.forEach { calls ->
        val first = calls.first()
        val method = mutableMethodOf(first.type, first.name, first.parameters, first.returnType)
        calls.sortedByDescending { it.moveResult }.forEach { call ->
            method.addInstructions(
                call.moveResult + 1,
                """
                    invoke-static/range { v${call.register} .. v${call.register} }, $ABOUT_THIS_REEL
                    move-result-object v${call.register}
                    check-cast v${call.register}, ${summary.factory}
                """,
            )
        }
    }
}

internal fun BytecodePatchContext.findAskMetaAiBox(): AskBoxSite {
    val binders = classesHolding(*SUMMARY_ROW_STRINGS.toTypedArray()).flatMap { classDef ->
        classDef.methods.filter { method ->
            val code = method.code()
            code.mapNotNull { it.stringValue() }.containsAll(SUMMARY_ROW_STRINGS) &&
                code.any { it.opcode == Opcode.NEW_INSTANCE && COMPOSER_LAMBDA.matches(it.typeOrRefText().orEmpty()) }
        }.map { classDef.type to it }
    }
    val (type, method) = binders.singleOrNull() ?: refuseMetaAi("${binders.size} About this reel summary rows, not one")
    val where = "$type->${method.name}"
    val code = method.code()
    val constructors = code.indices.filter { index ->
        val call = code[index].methodRef()
        call != null && call.name == "<init>" && COMPOSER_LAMBDA.matches(call.definingClass)
    }
    val constructor = constructors.singleOrNull() ?: refuseMetaAi("$where builds the composer lambda ${constructors.size} times, not once")
    val parameters = code[constructor].methodRef()!!.parameterTypes.map(CharSequence::toString)
    val viewAt = parameters.indexOf(VIEW)
    if (viewAt < 0) refuseMetaAi("$where hands the composer lambda no View")
    val slot = 1 + parameters.take(viewAt).sumOf { if (it == "J" || it == "D") 2 else 1 }
    val copies = copiesOf(code, constructor, code[constructor].arguments()[slot])
    val adds = code.indices.filter { code[it].methodRef()?.toString() == ADD_VIEW }.mapNotNull { add ->
        val added = code[add].arguments().getOrNull(1).takeIf { code[add].opcode == Opcode.INVOKE_VIRTUAL }
        copies.firstOrNull { it.first == added }?.let { add to it }
    }
    if (adds.isEmpty()) refuseMetaAi("$where adds some other view than the Ask Meta AI box")
    val (add, held) = adds.singleOrNull()
        ?: refuseMetaAi("$where adds ${adds.size} views from Ask Meta AI box registers, not one")
    val (box, copied) = held
    if ((minOf(copied, add) + 1 until maxOf(copied, add)).any { code[it].writesRegister(box) }) {
        refuseMetaAi("$where overwrites the Ask Meta AI box register before adding it")
    }
    return AskBoxSite(type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType, add)
}

private fun copiesOf(code: List<Instruction>, at: Int, register: Int): List<Pair<Int, Int>> {
    val write = (at - 1 downTo 0).firstOrNull { code[it].writesRegister(register) }
    val instruction = write?.let { code[it] }
    if (instruction == null || instruction.opcode !in MOVES) return listOf(register to at)
    return listOf(register to at) + copiesOf(code, write, (instruction as TwoRegisterInstruction).registerB)
}

internal fun BytecodePatchContext.holdAskMetaAiBox(site: AskBoxSite) {
    val method = mutableMethodOf(site.type, site.name, site.parameters, site.returnType)
    val (row, box) = method.code()[site.addView].arguments()
    method.replaceInstruction(site.addView, "invoke-static { v$row, v$box }, $ASK_META_AI_BOX")
}

internal fun BytecodePatchContext.findBlendVisibilityCheck(): BlendVisibilityCheck {
    val checks = classesLoading(BLEND_SURFACE.toLong()).flatMap { classDef ->
        classDef.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType.startsWith("L") &&
                method.parameterTypes.map(CharSequence::toString).let { params ->
                    params.size == 6 && params[0].startsWith("L") && params[1] == USER_SESSION &&
                        params[2] == STRING && params.drop(3).all { it == "Z" }
                } &&
                method.code().any { !it.opcode.setsWideRegister() && (it as? NarrowLiteralInstruction)?.narrowLiteral == BLEND_SURFACE }
        }.map { BlendVisibilityCheck(classDef.type, it.name, it.parameterTypes.map(CharSequence::toString), it.returnType) }
    }
    val check = checks.singleOrNull()
        ?: refuseMetaAi("${checks.size} methods decide the Blend invite button, not one")
    val answer = classDefByOrNull(check.returnType) ?: refuseMetaAi("Blend answer ${check.returnType} is missing")
    val ctor = answer.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z") }
        ?: refuseMetaAi("${check.returnType} has no constructor of two booleans")
    if (!AccessFlags.PUBLIC.isSet(ctor.accessFlags)) refuseMetaAi("${check.returnType}.<init>(ZZ) isn't public")
    return check
}

internal fun BytecodePatchContext.holdBlendButton(check: BlendVisibilityCheck) {
    val method = mutableMethodOf(check.type, check.name, check.parameters, check.returnType)
    method.requireLocals(HIDE_META_AI_PATCH_NAME, 2)
    if (0 in method.jumpTargets()) refuseMetaAi("something jumps back to the Blend check's first instruction")
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $BLEND_BUTTON
            move-result v0
            if-eqz v0, :build
            new-instance v0, ${check.returnType}
            const/4 v1, 0x0
            invoke-direct { v0, v1, v1 }, ${check.returnType}-><init>(ZZ)V
            return-object v0
        """,
        ExternalLabel("build", method.getInstruction(0)),
    )
}

internal fun BytecodePatchContext.findStoryCreditCheck(): StoryCreditCheck {
    val matches = Fingerprint(
        returnType = "Z",
        custom = { method, _ ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z") return@Fingerprint false
            val params = method.parameterTypes.map(CharSequence::toString)
            if (params.take(STORY_CREDIT_PARAMETERS.size) != STORY_CREDIT_PARAMETERS) return@Fingerprint false
            val code = method.code()
            val switches = code.any { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }
            val ordinal = code.any { instruction ->
                val called = instruction.methodRef()
                called != null && called.name == "ordinal" && called.returnType == "I" && called.parameterTypes.isEmpty()
            }
            switches && ordinal
        },
    ).matchAllOrNull().orEmpty().map { it.originalMethod }
    val check = matches.singleOrNull() ?: refuseMetaAi("${matches.size} methods decide a story header's lines, not one")
    return StoryCreditCheck(check.definingClass, check.name, check.parameterTypes.map(CharSequence::toString))
}

internal fun BytecodePatchContext.holdStoryCredit(check: StoryCreditCheck) {
    val method = mutableMethodOf(check.type, check.name, check.parameters, "Z")
    method.requireLocals(HIDE_META_AI_PATCH_NAME, 1)
    if (0 in method.jumpTargets()) refuseMetaAi("something jumps back to the story header check's first instruction")
    val kind = method.parameterRegister(STORY_CREDIT_PARAMETERS.indexOf(ATTRIBUTION_TYPE))
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { $kind .. $kind }, $STORY_CREDIT
            move-result v0
            if-eqz v0, :check
            const/4 v0, 0x0
            return v0
        """,
        ExternalLabel("check", method.getInstruction(0)),
    )
}

internal fun BytecodePatchContext.findRestyleBylineGate(): RestyleCreditCheck {
    val gates = classesLoadingString(EDITS_GATE_PREFIX).flatMap { it.methods }
        .filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) == RESTYLE_GATE_PARAMETERS &&
                method.code().any { instruction ->
                    instruction.methodRef()?.let { it.definingClass == STRING && it.name == "startsWith" } == true
                } &&
                loadsString(method, EDITS_GATE_PREFIX)
        }
        .associateBy { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
    val asked = classesLoadingString(RESTYLE_GATE).flatMap { it.methods }
        .filter { loadsString(it, RESTYLE_GATE) }
        .flatMap { asker -> asker.code().mapNotNull { it.methodRef()?.toString()?.let(gates::get) } }
        .distinctBy { "${it.definingClass}->${it.name}" }
    val gate = asked.singleOrNull()
        ?: refuseMetaAi("${asked.size} gates are asked with $RESTYLE_GATE, not one")
    return RestyleCreditCheck(gate.definingClass, gate.name, gate.parameterTypes.map(CharSequence::toString))
}

internal fun BytecodePatchContext.findRestylePillCheck(): RestyleCreditCheck {
    val restyle = classesLoadingString(RESTYLE_TOOL).filter { tool ->
        AccessFlags.ENUM.isSet(tool.accessFlags) && tool.methods.any { it.name == "<clinit>" && loadsString(it, RESTYLE_TOOL) }
    }.mapNotNull { tool ->
        tool.fields.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == tool.type }
            .singleOrNull { enumConstantName(tool, it) == RESTYLE_TOOL }?.let { tool.type to it.name }
    }.toMap()
    if (restyle.isNotEmpty()) {
        val matches = Fingerprint(
            returnType = "Z",
            custom = { method, _ ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z") return@Fingerprint false
                val params = method.parameterTypes.map(CharSequence::toString)
                if (params.size != 2 || params[1] != USER_SESSION) return@Fingerprint false
                val read = method.code().mapNotNull { instruction ->
                    if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
                    val field = instruction.fieldRef()
                    field?.takeIf { it.definingClass in restyle && it.type == it.definingClass }
                }
                read.isNotEmpty() && read.all { restyle[it.definingClass] == it.name }
            },
        ).matchAllOrNull().orEmpty().map { it.originalMethod }
        matches.singleOrNull()?.let { check ->
            return RestyleCreditCheck(check.definingClass, check.name, check.parameterTypes.map(CharSequence::toString))
        }
    }

    // IG 458+ delegates BASEL_CREATIVE_TOOL_ATTRIBUTION visibility to a static helper checked right before sget-object.
    val pillField = classesLoadingString(RESTYLE_PILL_ATTRIBUTION).filter { enumClass ->
        AccessFlags.ENUM.isSet(enumClass.accessFlags) &&
            enumClass.methods.any { it.name == "<clinit>" && loadsString(it, RESTYLE_PILL_ATTRIBUTION) }
    }.mapNotNull { enumClass ->
        enumClass.fields.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == enumClass.type }
            .singleOrNull { enumConstantName(enumClass, it) == RESTYLE_PILL_ATTRIBUTION }
            ?.let { enumClass.type to it.name }
    }.singleOrNull() ?: refuseMetaAi("no enum constant found for $RESTYLE_PILL_ATTRIBUTION")

    val gates = Fingerprint(
        filters = listOf(fieldAccess(definingClass = pillField.first, name = pillField.second, opcode = Opcode.SGET_OBJECT)),
    ).matchAllOrNull().orEmpty().flatMap { match ->
        val code = match.originalMethod.code()
        code.indices.filter { idx ->
            val field = code[idx].fieldRef()
            code[idx].opcode == Opcode.SGET_OBJECT &&
                field?.definingClass == pillField.first &&
                field.name == pillField.second &&
                idx >= 3
        }.mapNotNull { sgetIdx ->
            val branch = code[sgetIdx - 1]
            val moveResult = code[sgetIdx - 2]
            val call = code[sgetIdx - 3]
            val ref = call.methodRef()
            if ((call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                moveResult.opcode == Opcode.MOVE_RESULT &&
                (branch.opcode == Opcode.IF_EQZ || branch.opcode == Opcode.IF_NEZ) &&
                ref != null && ref.returnType == "Z" &&
                ref.parameterTypes.size == 2 &&
                ref.parameterTypes.first().toString() == USER_SESSION
            ) {
                ref
            } else {
                null
            }
        }
    }.distinctBy { it.toString() }

    val gateRef = gates.singleOrNull()
        ?: refuseMetaAi("${gates.size} static checks guard $RESTYLE_PILL_ATTRIBUTION, not one")
    val gateClass = classDefByOrNull(gateRef.definingClass)
        ?: refuseMetaAi("missing pill check class ${gateRef.definingClass}")
    val gateMethod = gateClass.methods.single {
        it.name == gateRef.name && it.returnType == "Z" &&
            it.parameterTypes.map(CharSequence::toString) == gateRef.parameterTypes.map(CharSequence::toString)
    }
    if (!AccessFlags.STATIC.isSet(gateMethod.accessFlags)) {
        refuseMetaAi("$RESTYLE_PILL_ATTRIBUTION guard ${gateRef.definingClass}->${gateRef.name} isn't static")
    }
    return RestyleCreditCheck(gateMethod.definingClass, gateMethod.name, gateMethod.parameterTypes.map(CharSequence::toString))
}

internal fun BytecodePatchContext.holdRestyleByline(gate: RestyleCreditCheck) {
    val method = mutableMethodOf(gate.type, gate.name, gate.parameters, "Z")
    method.requireLocals(HIDE_META_AI_PATCH_NAME, 1)
    if (0 in method.jumpTargets()) refuseMetaAi("something jumps back to ${gate.type}->${gate.name}")
    val name = method.parameterRegister(RESTYLE_GATE_PARAMETERS.indexOf(STRING))
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { $name .. $name }, $RESTYLE_BYLINE
            move-result v0
            if-eqz v0, :gate
            const/4 v0, 0x1
            return v0
        """,
        ExternalLabel("gate", method.getInstruction(0)),
    )
}

internal fun BytecodePatchContext.holdRestylePill(check: RestyleCreditCheck) {
    val method = mutableMethodOf(check.type, check.name, check.parameters, "Z")
    method.requireLocals(HIDE_META_AI_PATCH_NAME, 1)
    if (0 in method.jumpTargets()) refuseMetaAi("something jumps back to ${check.type}->${check.name}")
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $RESTYLE_PILL
            move-result v0
            if-eqz v0, :check
            const/4 v0, 0x0
            return v0
        """,
        ExternalLabel("check", method.getInstruction(0)),
    )
}

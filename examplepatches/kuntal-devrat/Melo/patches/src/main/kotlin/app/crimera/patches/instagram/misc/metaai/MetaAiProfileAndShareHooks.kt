/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.metaai

import app.crimera.patches.instagram.misc.actionBar.userProfileActionBarButton.ProfileActionBarBuilderFingerprint
import app.crimera.patches.instagram.utils.bytecode.classesHolding
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.freeLocalsAt
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.parameterRegisterNumber
import app.crimera.patches.instagram.utils.bytecode.requireLocals
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SHARE_TARGET = "$HIDE_META_AI_CLASS->shareTarget(I)Z"
private const val MUSE_RECIPIENT = "$HIDE_META_AI_CLASS->museRecipient($OBJECT)$OBJECT"
private const val MUSE_BANNER = "$HIDE_META_AI_CLASS->museBanner()Z"
private const val DROPS_PROMOTION = "$HIDE_META_AI_CLASS->dropsPromotion($OBJECT)Z"
private const val MUSE_BUTTON = "$HIDE_META_AI_CLASS->museButton()Z"

private const val HATCH_TARGET = "hatch"
private const val META_AI_TARGET = "meta_ai"
private val SHARE_ROW_NAMES = listOf(HATCH_TARGET, "whatsapp_status", "add_to_audio_note", "screenshot_preview")
private const val EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"

private const val MUSE_GRID = "ig_sharesheet_muse_recipient_grid"
private const val GRID_ADAPTER = "direct_share_sheet_new_group_pog_view"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"

private val MUSE_BANNER_EVENTS = listOf("impression_muse_banner", "tap_muse_banner")
private const val CONTEXT = "Landroid/content/Context;"

private val PROMOTION_TEMPLATES = listOf("fixed_banner_ig", "social_context_condensed_megaphone_ig", "inline_editing_standard_megaphone_ig")
private const val PROMOTION_SLOT_TYPE = "Lcom/instagram/quickpromotion/intf/QuickPromotionSlot;"
private const val PROMOTION_TEXT_TYPE = "Lcom/instagram/api/schemas/QPTextContainerImpl;"
private val PROMOTION_STUBS = listOf("promotionSlot", "promotionText1", "promotionText2", "promotionText3")

private const val MUSE_BUTTON_VIEW = "HatchUpsellVideoButton"
private const val LIST_ITERATOR = "Ljava/util/List;->iterator()Ljava/util/Iterator;"
private const val HAS_NEXT = "Ljava/util/Iterator;->hasNext()Z"
private const val NEXT = "Ljava/util/Iterator;->next()Ljava/lang/Object;"
private const val BAR_ITEMS_PARAM_INDEX = 6

internal class ShareTargetCase(val moveResult: Int, val register: Int)
internal class ShareTargetSite(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val moveResult: Int,
    val register: Int,
    val metaAi: ShareTargetCase? = null,
)
internal class MuseRecipientSite(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val muse: String,
    val register: Int,
)
internal class MuseBannerBuilder(val type: String, val name: String, val parameters: List<String>, val returnType: String)
internal class PromotionField(val owner: String, val name: String, val type: String) {
    val reference get() = "$owner->$name:$type"
}
internal class QuickPromotionBuilder(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val promotion: String,
    val slot: PromotionField,
    val creative: PromotionField,
    val texts: List<PromotionField>,
    val text: PromotionField,
)
internal class MuseButtonTest(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val item: String,
    val branch: Int,
    val loop: Int,
)

internal fun BytecodePatchContext.findShareTargetCheck(): ShareTargetSite {
    val builders = mutableListOf<Pair<ClassDef, Method>>()
    classesHolding(HATCH_TARGET).forEach { classDef ->
        classDef.methods.forEach { method ->
            val isPool = AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == STRING &&
                method.parameterTypes.map(CharSequence::toString) == listOf("I")
            if (!isPool && HATCH_TARGET in method.constStrings() && SHARE_ROW_NAMES.all { loadsString(method, it) }) {
                builders += classDef to method
            }
        }
    }
    val (classDef, method) = builders.singleOrNull()
        ?: refuseMetaAi("${builders.size} methods hold share sheet row names, not one")
    val where = "${classDef.type}->${method.name}"
    val code = method.code()
    val targets = method.jumpTargets()
    val hatch = code.casesOf(HATCH_TARGET)
    val case = hatch.singleOrNull() ?: refuseMetaAi("$where compares ${hatch.size} target names with \"$HATCH_TARGET\", not one")
    val metaAi = code.casesOf(META_AI_TARGET)
    if (metaAi.size > 1) refuseMetaAi("$where compares ${metaAi.size} target names with \"$META_AI_TARGET\", not one")
    for ((at, name) in listOf(case to HATCH_TARGET) + metaAi.map { it to META_AI_TARGET }) {
        if ((at + 1..at + 3).any { it in targets }) refuseMetaAi("a branch enters $where's \"$name\" case")
    }
    return ShareTargetSite(
        classDef.type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType,
        case + 2, (code[case + 2] as OneRegisterInstruction).registerA,
        metaAi.singleOrNull()?.let { ShareTargetCase(it + 2, (code[it + 2] as OneRegisterInstruction).registerA) },
    )
}

private fun List<Instruction>.casesOf(name: String): List<Int> = indices.filter { at ->
    if (this[at].stringValue() != name || at + 3 >= size) return@filter false
    val held = (this[at] as OneRegisterInstruction).registerA
    val compare = this[at + 1].arguments()
    val result = this[at + 2] as? OneRegisterInstruction
    val test = this[at + 3] as? OneRegisterInstruction
    this[at + 1].opcode == Opcode.INVOKE_VIRTUAL && this[at + 1].methodRef()?.toString() == EQUALS &&
        compare.size == 2 && compare[1] == held && compare[0] != held &&
        this[at + 2].opcode == Opcode.MOVE_RESULT && this[at + 3].opcode == Opcode.IF_EQZ &&
        result != null && test != null && test.registerA == result.registerA
}

internal fun BytecodePatchContext.holdShareTarget(site: ShareTargetSite) {
    val method = mutableMethodOf(site.type, site.name, site.parameters, site.returnType)
    val cases = (listOf(ShareTargetCase(site.moveResult, site.register)) + listOfNotNull(site.metaAi))
        .sortedByDescending { it.moveResult }
    for (case in cases) {
        method.addInstructions(
            case.moveResult + 1,
            """
                invoke-static/range { v${case.register} .. v${case.register} }, $SHARE_TARGET
                move-result v${case.register}
            """,
        )
    }
}

internal fun BytecodePatchContext.findMuseRecipientSetter(): MuseRecipientSite {
    val setters = mutableListOf<Pair<ClassDef, Method>>()
    classesLoadingString(GRID_ADAPTER).forEach { adapter ->
        adapter.methods.forEach { method ->
            val parameters = method.parameterTypes.map(CharSequence::toString)
            if (AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && parameters.size == 4 &&
                parameters[0] == adapter.type && parameters[2] == FUNCTION1 && parameters[3] == "Z" &&
                isMetaAiShareAction(parameters[1])
            ) {
                setters += adapter to method
            }
        }
    }
    val (adapter, setter) = setters.singleOrNull()
        ?: refuseMetaAi("${setters.size} share sheet grid setters take Meta AI's share action, not one")
    val where = "${adapter.type}->${setter.name}"
    val muse = setter.parameterTypes[1].toString()
    val code = setter.code()
    val register = (setter.implementation?.registerCount ?: 0) - 3
    val first = code.firstOrNull()
    if (first == null || (first.opcode != Opcode.IF_NEZ && first.opcode != Opcode.IF_EQZ) ||
        (first as OneRegisterInstruction).registerA != register
    ) {
        refuseMetaAi("$where doesn't test Meta AI's share action first")
    }
    val keeps = code.any { instruction ->
        val field = instruction.fieldRef()
        instruction.opcode == Opcode.IPUT_OBJECT && field != null && field.definingClass == adapter.type &&
            field.type == muse && (instruction as TwoRegisterInstruction).registerA == register
    }
    if (!keeps) refuseMetaAi("$where doesn't keep Meta AI's share action in the adapter")
    if (0 in setter.jumpTargets()) refuseMetaAi("a branch enters $where at its start")
    return MuseRecipientSite(adapter.type, setter.name, setter.parameterTypes.map(CharSequence::toString), muse, register)
}

private fun BytecodePatchContext.isMetaAiShareAction(type: String): Boolean {
    if (!type.startsWith("L")) return false
    val classDef = classDefByOrNull(type) ?: return false
    return classDef.methods.any { loadsString(it, MUSE_GRID) } && classDef.methods.any { loadsString(it, HATCH_TARGET) }
}

internal fun BytecodePatchContext.holdMuseRecipient(site: MuseRecipientSite) {
    val method = mutableMethodOf(site.type, site.name, site.parameters, "V")
    method.addInstructions(
        0,
        """
            invoke-static/range { v${site.register} .. v${site.register} }, $MUSE_RECIPIENT
            move-result-object v${site.register}
            check-cast v${site.register}, ${site.muse}
        """,
    )
}

internal fun BytecodePatchContext.findMuseBannerBuilder(): MuseBannerBuilder {
    val builders = classesLoadingString(MUSE_BANNER_EVENTS.first()).flatMap { classDef ->
        classDef.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType.startsWith("L") &&
                method.parameterTypes.size == 2 && method.parameterTypes[0].toString() == CONTEXT &&
                MUSE_BANNER_EVENTS.all { loadsString(method, it) }
        }.map { MuseBannerBuilder(classDef.type, it.name, it.parameterTypes.map(CharSequence::toString), it.returnType) }
    }
    return builders.singleOrNull()
        ?: refuseMetaAi("${builders.size} methods build the Muse banner, not one")
}

internal fun BytecodePatchContext.holdMuseBanner(builder: MuseBannerBuilder) {
    val method = mutableMethodOf(builder.type, builder.name, builder.parameters, builder.returnType)
    method.requireLocals(HIDE_META_AI_PATCH_NAME, 1)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $MUSE_BANNER
            move-result v0
            if-eqz v0, :build
            const/4 v0, 0x0
            return-object v0
        """,
        ExternalLabel("build", method.getInstruction(0)),
    )
}

internal fun BytecodePatchContext.findQuickPromotionBuilder(): QuickPromotionBuilder {
    val builders = classesLoadingString(PROMOTION_TEMPLATES.first()).flatMap { classDef ->
        classDef.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType.startsWith("L") &&
                method.parameterTypes.size == 2 && PROMOTION_TEMPLATES.all { loadsString(method, it) }
        }.map { classDef to it }
    }
    val (owner, builder) = builders.singleOrNull()
        ?: refuseMetaAi("${builders.size} methods turn a quick promotion into its card, not one")
    val lastParameter = (builder.implementation?.registerCount ?: 0) - 1
    val promotion = builder.implementation?.instructions
        ?.filter { it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == lastParameter }
        ?.map { ((it as ReferenceInstruction).reference as TypeReference).type }
        ?.firstOrNull { cast -> classDefByOrNull(cast)?.instanceFields()?.any { it.type == PROMOTION_SLOT_TYPE } == true }
        ?: refuseMetaAi("the quick promotion method casts its last parameter to no class holding a slot")
    val promotionClass = classDefBy(promotion)
    val slot = promotionClass.instanceFields().filter { it.type == PROMOTION_SLOT_TYPE }.singleOrNull()
        ?: refuseMetaAi("$promotion doesn't hold exactly one slot field")
    val creative = promotionClass.instanceFields().filter { field ->
        classDefByOrNull(field.type)?.instanceFields().orEmpty().count { it.type == PROMOTION_TEXT_TYPE } == 3
    }.singleOrNull() ?: refuseMetaAi("$promotion doesn't hold exactly one field with three text containers")
    val texts = classDefBy(creative.type).instanceFields().filter { it.type == PROMOTION_TEXT_TYPE }
    val container = classDefByOrNull(PROMOTION_TEXT_TYPE) ?: refuseMetaAi("$PROMOTION_TEXT_TYPE is missing")
    val text = container.instanceFields().filter { it.type == STRING }.singleOrNull()
        ?: refuseMetaAi("$PROMOTION_TEXT_TYPE doesn't hold one string field")
    for (type in listOf(promotion, creative.type, PROMOTION_TEXT_TYPE)) {
        if (!AccessFlags.PUBLIC.isSet(classDefBy(type).accessFlags)) refuseMetaAi("$type isn't public")
    }
    for (field in listOf(slot, creative) + texts + text) {
        if (!AccessFlags.PUBLIC.isSet(field.accessFlags)) refuseMetaAi("${field.definingClass}->${field.name} isn't public")
    }
    return QuickPromotionBuilder(
        owner.type, builder.name, builder.parameterTypes.map(CharSequence::toString), builder.returnType, promotion,
        slot.asPromotionField(), creative.asPromotionField(), texts.map { it.asPromotionField() }, text.asPromotionField(),
    )
}

private fun ClassDef.instanceFields(): List<Field> = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
private fun Field.asPromotionField() = PromotionField(definingClass, name, type)

internal fun BytecodePatchContext.holdQuickPromotion(builder: QuickPromotionBuilder) {
    val method = mutableMethodOf(builder.type, builder.name, builder.parameters, builder.returnType)
    method.requireLocals(HIDE_META_AI_PATCH_NAME, 1)
    val stubs = PROMOTION_STUBS.map { stub ->
        mutableClassDefBy(HIDE_META_AI_CLASS).methods.singleOrNull {
            it.name == stub && AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == STRING &&
                it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT)
        } ?: refuseMetaAi("$HIDE_META_AI_CLASS has no static $stub(Object)String")
    }
    stubs[0].addInstructions(
        0,
        """
            check-cast p0, ${builder.promotion}
            iget-object p0, p0, ${builder.slot.reference}
            invoke-virtual { p0 }, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """,
    )
    builder.texts.forEachIndexed { index, text ->
        stubs[index + 1].addInstructions(
            0,
            """
                check-cast p0, ${builder.promotion}
                iget-object p0, p0, ${builder.creative.reference}
                iget-object p0, p0, ${text.reference}
                iget-object p0, p0, ${builder.text.reference}
                return-object p0
            """,
        )
    }
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { p2 }, $DROPS_PROMOTION
            move-result v0
            if-eqz v0, :build
            const/4 v0, 0x0
            return-object v0
        """,
        ExternalLabel("build", method.getInstruction(0)),
    )
}

internal fun BytecodePatchContext.findMuseButtonTest(): MuseButtonTest {
    val match = ProfileActionBarBuilderFingerprint
    val filler = mutableMethodOf(
        match.originalMethod.definingClass,
        match.originalMethod.name,
        match.originalMethod.parameterTypes.map(CharSequence::toString),
        "V",
    )
    val where = "$HIDE_META_AI_PATCH_NAME: ${filler.definingClass}->${filler.name}"
    val code = filler.code()
    val tested = code.filter { it.opcode == Opcode.INSTANCE_OF }.mapTo(HashSet()) { it.typeOrRefText() }
    val museViews = classesLoadingString(MUSE_BUTTON_VIEW).mapTo(HashSet()) { it.type }
    val items = code.mapNotNull { it.staticCall() }
        .filter { it.returnType in museViews }
        .flatMap { builder -> builder.parameterTypes.map(CharSequence::toString).filter { it in tested } }
        .distinct()
    val item = items.singleOrNull()
        ?: refuseMetaAi("$where builds the Muse button for ${items.size} kinds of item, not one")
    val test = code.indices.filter { code[it].opcode == Opcode.INSTANCE_OF && code[it].typeOrRefText() == item }.singleOrNull()
        ?: refuseMetaAi("$where tests for the Muse button's item $item zero or multiple times")
    val answer = code[test] as TwoRegisterInstruction
    val branch = code.getOrNull(test + 1)
    if (branch?.opcode != Opcode.IF_EQZ || (branch as OneRegisterInstruction).registerA != answer.registerA) {
        refuseMetaAi("$where doesn't branch right on its test for the Muse button's item")
    }
    val list = filler.parameterRegisterNumber(BAR_ITEMS_PARAM_INDEX)
    val iterator = code.indices
        .filter { code[it].typeOrRefText() == LIST_ITERATOR && code[it].arguments().firstOrNull() == list }
        .singleOrNull()
        ?.let { idx ->
            (code.getOrNull(idx + 1) as? OneRegisterInstruction)
                ?.takeIf { code[idx + 1].opcode == Opcode.MOVE_RESULT_OBJECT }
                ?.registerA
        }
        ?: refuseMetaAi("$where takes its items' iterator zero or multiple times")
    val head = code.indices.filter { code[it].typeOrRefText() == HAS_NEXT && code[it].arguments().firstOrNull() == iterator }.singleOrNull()
        ?: refuseMetaAi("$where asks its items' iterator hasNext zero or multiple times")
    val next = code.indices.filter { code[it].typeOrRefText() == NEXT && code[it].arguments().firstOrNull() == iterator }.singleOrNull()
        ?: refuseMetaAi("$where asks its items' iterator next zero or multiple times")
    val nextReg = (code.getOrNull(next + 1) as? OneRegisterInstruction)?.takeIf { code[next + 1].opcode == Opcode.MOVE_RESULT_OBJECT }?.registerA
    if (nextReg != answer.registerB || head > next || next > test) {
        refuseMetaAi("$where tests something other than the item its walk took next for the Muse button")
    }
    if (test + 2 in filler.jumpTargets()) refuseMetaAi("$where has something jump into the Muse button's branch")
    return MuseButtonTest(filler.definingClass, filler.name, filler.parameterTypes.map(CharSequence::toString), item, test + 1, head)
}

internal fun BytecodePatchContext.holdMuseButton(test: MuseButtonTest) {
    val method = mutableMethodOf(test.type, test.name, test.parameters, "V")
    val code = method.code()
    val intact = code.getOrNull(test.branch - 1)?.let { it.opcode == Opcode.INSTANCE_OF && it.typeOrRefText() == test.item } == true &&
        code.getOrNull(test.branch)?.opcode == Opcode.IF_EQZ && code.getOrNull(test.loop)?.typeOrRefText() == HAS_NEXT
    if (!intact) refuseMetaAi("something moved ${test.type}->${test.name}'s Muse test before it was hooked")
    val start = test.branch + 1
    val answer = method.freeLocalsAt(HIDE_META_AI_PATCH_NAME, start, 1, targets = listOf(test.loop), highest = 255).single()
    method.addInstructionsWithLabels(
        start,
        """
            invoke-static { }, $MUSE_BUTTON
            move-result v$answer
            if-nez v$answer, :next
        """,
        ExternalLabel("next", method.getInstruction(test.loop)),
    )
}

private fun Instruction.staticCall(): MethodReference? =
    if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) methodRef() else null

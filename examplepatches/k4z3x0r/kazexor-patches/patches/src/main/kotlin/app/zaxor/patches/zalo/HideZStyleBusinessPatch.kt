/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CONVERSATION_TYPE = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
private const val TAB_ME_VIEW = "Lcom/zing/zalo/ui/maintab/me/TabMeView;"

private object OrdinaryConversationInsertionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(string("ProfileManager: getContactProfileOrPutDefault uid invalid")),
)

private object TabMeRowsFingerprint : Fingerprint(
    definingClass = TAB_ME_VIEW,
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(TAB_ME_VIEW),
    filters = listOf(
        string("tab_me_promote_ba"),
    ),
)

internal val hideZStyleBusinessPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    // The profile visit gate is filtered locally; no broad config override is required.
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_ZSTYLE_AND_ZBUSINESS)
        val profileVisit = installProfileVisitGate()

        // 1. Messages tab: skip inserting the promotional "zStyle – Phong cách Zalo" conversation.
        val convMatches = OrdinaryConversationInsertionFingerprint.matchAll(1..4)
            .filter { CONVERSATION_TYPE in it.method.parameterTypes.map { t -> t.toString() } }
        check(convMatches.size == 1) {
            "Expected one conversation insertion method with Conversation parameter, found ${convMatches.size}"
        }
        val chatMethod = convMatches.single().method
        val chatImpl = chatMethod.implementation!!
        val convParamIndex = chatMethod.parameterTypes.indexOfFirst { it.toString() == CONVERSATION_TYPE }
        check(convParamIndex >= 0)
        check(chatImpl.registerCount - chatMethod.parameterTypes.size - 1 >= 1) {
            "Conversation insertion method has no free local register"
        }
        val chatFirst = chatImpl.instructions.first()
        val pReg = convParamIndex + 1
        chatMethod.addInstructionsWithLabels(0, """
            invoke-static/range {p$pReg .. p$pReg}, $ZAXOR_EXTRAS->shouldHideZStyleConversation(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zaxor_show_zstyle_conv
            return-void
        """.trimIndent(), ExternalLabel("zaxor_show_zstyle_conv", chatFirst))

        // 2. Personal tab (TabMeView): filter out zBusiness (PROMOTE_BA) and zStyle promo cards.
        check(TabMeRowsFingerprint.matchAll(1..1).size == 1)
        val personalMethod = TabMeRowsFingerprint.method
        installPersonalRowsFilter(checkNotNull(personalMethod.implementation))

        registerHooks(PatchId.HIDE_ZSTYLE_AND_ZBUSINESS, chatMethod, personalMethod, profileVisit)
        attachZaxorSettings("attachZStyleBusiness")
    }
}

private const val VISIT_ENABLE_KEY = "social@profile@visit_profile_zstyle@enable"
private const val VISIT_ACTION_KEY = "social@profile@visit_profile_zstyle@action_name"
private const val VISIT_INTERVAL_KEY = "social@profile@visit_profile_zstyle@interval_seconds"

private object ZStyleVisitConfigFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string(VISIT_ENABLE_KEY), string(VISIT_ACTION_KEY), string(VISIT_INTERVAL_KEY)),
)

private object ZStyleVisitPromoFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("LAST_TIME_OPEN_BTS_VISIT_PROFILE_ZSTYLE_"),
        string("LAST_TIME_OPEN_STRANGER_ZSTYLE_BTS_"),
    ),
)

private object ZStyleVisitPromoReversedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("LAST_TIME_OPEN_STRANGER_ZSTYLE_BTS_"),
        string("LAST_TIME_OPEN_BTS_VISIT_PROFILE_ZSTYLE_"),
    ),
)

private fun installProfileVisitGate(): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod {
    val source = ZStyleVisitConfigFingerprint.matchAll(1..1).single().originalMethod
    val code = source.implementation!!.instructions.toList()
    fun indexOfKey(key: String) = code.indices.single {
        ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == key
    }
    val flag = code.subList(indexOfKey(VISIT_ENABLE_KEY), indexOfKey(VISIT_ACTION_KEY))
        .single { it.opcode == Opcode.SPUT_BOOLEAN }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    check(flag.definingClass == source.definingClass && flag.type == "Z")

    val primaryMatches = ZStyleVisitPromoFingerprint.matchAll(0..1)
    val consumer = when {
        primaryMatches.size == 1 -> primaryMatches.single().method
        primaryMatches.isEmpty() -> ZStyleVisitPromoReversedFingerprint.matchAll(1..1).single().method
        else -> error("Multiple ZStyleVisitPromoFingerprint matches")
    }
    val instructions = consumer.implementation!!.instructions.toList()
    val read = instructions.indices.single { index ->
        val ins = instructions[index]
        val branch = instructions.getOrNull(index + 1)
        ins.opcode == Opcode.SGET_BOOLEAN &&
            (ins as? ReferenceInstruction)?.reference?.toString() == flag.toString() &&
            ins is OneRegisterInstruction && branch?.opcode == Opcode.IF_EQZ &&
            branch is OneRegisterInstruction && branch.registerA == ins.registerA
    }
    val value = (instructions[read] as OneRegisterInstruction).registerA
    consumer.addInstructions(read + 1, """
        invoke-static/range {v$value .. v$value}, $ZAXOR_EXTRAS->filterZStyleVisitEnabled(Z)Z
        move-result v$value
    """.trimIndent())
    return consumer
}

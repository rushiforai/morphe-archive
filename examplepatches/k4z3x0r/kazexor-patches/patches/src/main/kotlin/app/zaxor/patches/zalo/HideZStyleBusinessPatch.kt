/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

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

@Suppress("unused")
val hideZStyleBusinessPatch = patch(
    name = "Hide zStyle and zBusiness",
    description = "Hides the promotional zStyle conversation in Messages and zBusiness/zStyle banners in the Personal tab, toggleable in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.HIDE_ZSTYLE_AND_ZBUSINESS)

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
        val personalInstructions = personalMethod.implementation!!.instructions.toList()
        val returnIndex = personalInstructions.indices.single { personalInstructions[it].opcode == Opcode.RETURN_OBJECT }
        val retReg = (personalInstructions[returnIndex] as OneRegisterInstruction).registerA
        personalMethod.addInstructions(returnIndex, """
            invoke-static/range {v$retReg .. v$retReg}, $ZAXOR_EXTRAS->filterPersonalPromotions(Ljava/util/ArrayList;)V
        """.trimIndent())

        registerHooks(PatchId.HIDE_ZSTYLE_AND_ZBUSINESS, chatMethod, personalMethod)
        attachZaxorSettings("attachZStyleBusiness")
    }
}

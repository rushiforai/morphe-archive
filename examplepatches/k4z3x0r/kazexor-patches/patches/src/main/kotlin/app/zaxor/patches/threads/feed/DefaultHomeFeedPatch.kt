/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Default home feed"
private const val DEFAULT_FEED_TAB = "$EXTENSION_PACKAGE/feed/DefaultFeedTab;"
private const val YOUR_FEEDS_REPO = "Lcom/instagram/barcelona/yourfeeds/data/YourFeedsRepository;"
private const val CUSTOM_DEFAULT_TAB_ID_KEY = "custom_default_feed_tab_id"

internal object YourFeedsRepoInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/instagram/common/session/UserSession;"),
    filters = listOf(
        string("barcelona_your_feeds"),
        string(CUSTOM_DEFAULT_TAB_ID_KEY),
        string("following_feed"),
        string("for_you_feed"),
    ),
    custom = { method, classDef ->
        classDef.type == YOUR_FEEDS_REPO && method.name == "<init>"
    },
)

@Suppress("unused")
val defaultHomeFeedPatch = bytecodePatch(
    name = PATCH,
    description = "Lets you launch Threads straight to the Following, For you, or Ghost posts feed by hooking " +
        "YourFeedsRepository default tab resolution. Starts off in Threads X0R settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("defaultHomeFeed")

        val init = YourFeedsRepoInitFingerprint.method
        val insns = init.implementation?.instructions?.toList()
            ?: throw PatchException("$PATCH: YourFeedsRepository.<init> has no implementation")

        val keyIdx = insns.indices.singleOrNull { i ->
            (insns[i].opcode == Opcode.CONST_STRING || insns[i].opcode == Opcode.CONST_STRING_JUMBO) &&
                insns[i].getReference<StringReference>()?.string == CUSTOM_DEFAULT_TAB_ID_KEY
        } ?: throw PatchException("$PATCH: could not locate \"$CUSTOM_DEFAULT_TAB_ID_KEY\" in $YOUR_FEEDS_REPO.<init>")

        // Verify exact pattern:
        //   keyIdx     : const-string vX, "custom_default_feed_tab_id"
        //   keyIdx + 1 : invoke-interface { ... }, ...->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
        //   keyIdx + 2 : move-result-object vTabId
        //   keyIdx + 3 : if-eqz vTabName, :exit
        //   keyIdx + 4 : if-eqz vTabId, :exit
        if (keyIdx + 4 >= insns.size) {
            throw PatchException("$PATCH: truncated default-tab sequence in $YOUR_FEEDS_REPO.<init>")
        }
        val getStrCall = insns[keyIdx + 1]
        val getStrRef = getStrCall.getReference<MethodReference>()
        val moveTabId = insns[keyIdx + 2]
        val checkTabName = insns[keyIdx + 3]
        val checkTabId = insns[keyIdx + 4]

        if (getStrCall.opcode != Opcode.INVOKE_INTERFACE || getStrRef?.name != "getString" ||
            moveTabId.opcode != Opcode.MOVE_RESULT_OBJECT ||
            checkTabName.opcode != Opcode.IF_EQZ ||
            checkTabId.opcode != Opcode.IF_EQZ
        ) {
            throw PatchException("$PATCH: unexpected instruction layout after \"$CUSTOM_DEFAULT_TAB_ID_KEY\"")
        }

        val tabIdReg = (moveTabId as OneRegisterInstruction).registerA
        val checkNameReg = (checkTabName as OneRegisterInstruction).registerA
        val checkIdReg = (checkTabId as OneRegisterInstruction).registerA
        if (checkIdReg != tabIdReg || checkNameReg == tabIdReg) {
            throw PatchException("$PATCH: tab-id register mismatch (v$tabIdReg vs if-eqz v$checkNameReg / v$checkIdReg)")
        }
        if (checkNameReg > 255 || tabIdReg > 255) {
            throw PatchException("$PATCH: tab registers (v$checkNameReg, v$tabIdReg) exceed 8-bit move-result-object bound")
        }

        init.addInstructions(
            keyIdx + 3,
            """
                invoke-static/range { v$checkNameReg .. v$checkNameReg }, $DEFAULT_FEED_TAB->overrideTabName(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$checkNameReg
                invoke-static/range { v$tabIdReg .. v$tabIdReg }, $DEFAULT_FEED_TAB->overrideTabId(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$tabIdReg
            """,
        )

        enableStatus("defaultHomeFeed")
    }
}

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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// Dedicated Messages-tab friend-suggestion injector (Lf5b;->b(Ljava/util/ArrayList;)V), called from Lgng;->c.
// Splices SplitList, LabelModule (suggestfriend_title), SuggestFriendItem, and SuggestFriendSeeMore rows into the list.
private object SuggestFriendInboxInjectFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        string("FLAG_COLLAPSE_CONVERSATION_FOR_SHOW_SUGGEST"),
        fieldAccess(opcode = Opcode.SGET, name = "suggestfriend_title"),
    ),
)

@Suppress("unused")
val hideFriendSuggestionsPatch = patch(
    name = "Hide friend suggestions in Messages",
    description = "Opt-in toggle in Zaxor Settings to hide \"People you may know\" friend suggestion cards from the Messages tab.",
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
        registerApplied(PatchId.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES)
        check(SuggestFriendInboxInjectFingerprint.matchAll(1..1).size == 1)
        val method = SuggestFriendInboxInjectFingerprint.method
        val impl = method.implementation!!
        check(impl.registerCount - 2 >= 1) { "SuggestFriend injector has no free local register" }
        val first = impl.instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0}, $MESSAGES_TAB->isFriendSuggestionsHidden(Landroid/content/Context;)Z
                move-result v0
                if-eqz v0, :zaxor_show_friend_suggestions
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_show_friend_suggestions", first),
        )
        registerHooks(PatchId.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES, method)
        attachZaxorSettings("attachFriendSuggestions")
    }
}

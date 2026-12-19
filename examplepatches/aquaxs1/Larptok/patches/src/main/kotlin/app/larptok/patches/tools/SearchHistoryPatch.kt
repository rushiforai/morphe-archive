package app.larptok.patches.tools

import app.larptok.patches.hub.larptokHubPatch
import app.larptok.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.larptok.patches.shared.larptokCorePatch
import app.larptok.patches.shared.requireLocals
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CLEANER = "Lapp/larptok/extension/tools/SearchHistoryCleaner;"
private const val SEARCH_HISTORY = "Lcom/ss/android/ugc/aweme/search/model/SearchHistory;"

private fun Method.hasStringStarting(prefix: String) = implementation?.instructions?.any {
    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
        it.getReference<StringReference>()?.string?.startsWith(prefix) == true
} == true

/**
 * TikTok's search history manager (one per history: the search page's own, shopping, ...). It
 * keeps each account's searches in memory and saves them on the phone under its key. Found by
 * its record method, the only one that logs "recordSearchHistory, repo:" (as in Metra's Stop
 * saving search history); the class name changes every build.
 */
private object SearchHistoryRecordFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(SEARCH_HISTORY, "Ljava/lang/String;"),
    custom = { method, _ ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.hasStringStarting("recordSearchHistory, repo:")
    },
)

/**
 * Old searches leave the manager's lists whenever TikTok reads them: every list getter first asks
 * the extension, which takes out what is older than the Hub's setting. It answers 1 when it took
 * some out (then the manager saves), 2 when nothing of the account is left (then the manager's own
 * clear runs, which also empties TikTok's typed-query log). Only the phone's copy changes; nothing
 * is sent to TikTok.
 */
@Suppress("unused")
val searchHistoryPatch = bytecodePatch(
    name = "Auto-clear search history",
    description = "Deletes your search history on the phone by itself, on every app start or " +
        "after a time you pick. Set it up in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch, larptokCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val manager = SearchHistoryRecordFingerprint.classDef
        val save = manager.methods.singleOrNull {
            it.returnType == "V" && it.parameterTypes.isEmpty() &&
                it.hasStringStarting("updateSearchHistoryInSp, history saved")
        } ?: throw PatchException("Auto-clear search history: the manager's save method is missing.")
        val clear = manager.methods.singleOrNull {
            it.returnType == "V" && it.parameterTypes.isEmpty() && it.hasStringStarting("clearSearchHistory, ")
        } ?: throw PatchException("Auto-clear search history: the manager's clear method is missing.")

        val getters = manager.methods.filter {
            it.returnType == "Ljava/util/List;" && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags)
        }
        if (getters.isEmpty()) throw PatchException("Auto-clear search history: the manager has no list getters.")

        getters.forEachIndexed { index, getter ->
            getter.requireLocals("Auto-clear search history", 1)
            getter.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p0}, $CLEANER->prune(Ljava/lang/Object;)I
                    move-result v0
                    if-eqz v0, :larptok_history_through_$index
                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :larptok_history_save_$index
                    invoke-virtual/range {p0 .. p0}, ${manager.type}->${clear.name}()V
                    goto :larptok_history_through_$index
                    :larptok_history_save_$index
                    invoke-virtual/range {p0 .. p0}, ${manager.type}->${save.name}()V
                    :larptok_history_through_$index
                    nop
                """,
            )
        }
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HideInboxAdsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Filter sponsored ad rows (AdContextData) in Messenger 589+ inbox

package app.zaxor.patches.messenger.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val THREAD_LIST_SUPPLIER =
    "Lcom/facebook/messaging/msys/threadlist/plugins/core/itemsupplier/ThreadListItemSupplierImplementation;"

/**
 * Restores inbox ad removal on Messenger 588/589+ (where Meta removed legacy InboxAdsItemSupplierImplementation)
 * by filtering returned rendered rows whose ThreadSummary carries a non-null AdContextData.
 */
@Suppress("unused")
val hideInboxAdsPatch = bytecodePatch(
    name = "Strip Messenger inbox sponsor units",
    description = "Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_INBOX_ADS)

        val supplier = mutableClassDefByOrNull(THREAD_LIST_SUPPLIER)
            ?: throw PatchException("Messenger hideInboxAds: Missing $THREAD_LIST_SUPPLIER")

        val itemBuilder = supplier.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                m.returnType == IMMUTABLE_LIST &&
                m.implementation != null
        } ?: throw PatchException("Messenger hideInboxAds: Ambiguous or missing ()ImmutableList item builder")

        val code = itemBuilder.implementation!!.instructions.toList()
        val returnIndices = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
        if (returnIndices.isEmpty()) {
            throw PatchException("Messenger hideInboxAds: No return-object in ${itemBuilder.name}")
        }

        for (retIdx in returnIndices.sortedDescending()) {
            val reg = (code[retIdx] as OneRegisterInstruction).registerA
            // replaceInstruction ensures branches targeting retIdx execute filterInboxItems before returning!
            itemBuilder.replaceInstruction(
                retIdx,
                "invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->filterInboxItems(Ljava/lang/Object;)Ljava/lang/Object;",
            )
            itemBuilder.addInstructions(
                retIdx + 1,
                """
                    move-result-object v$reg
                    check-cast v$reg, $IMMUTABLE_LIST
                    return-object v$reg
                """.trimIndent(),
            )
        }
    }
}

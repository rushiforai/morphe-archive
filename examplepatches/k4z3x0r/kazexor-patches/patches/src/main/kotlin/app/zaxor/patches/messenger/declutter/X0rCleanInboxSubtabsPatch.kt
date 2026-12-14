/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/X0rCleanInboxSubtabsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Inbox Subtabs Declutter & Anti-Spinner Footer Cleaner

package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE8_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

private const val INBOX_SUBTABS_SUPPLIER =
    "Lcom/facebook/messaging/inboxsubtabs/plugins/subtabs/itemsupplier/InboxSubtabsItemSupplierImplementation;"

@Suppress("unused")
val x0rCleanInboxSubtabsPatch = bytecodePatch(
    name = "Clean inbox subtabs & anti-spinner guard",
    description = "Hides cluttered All/Unread/Groups/Channels inbox subtabs and automatically removes Messenger's stuck 'Loading more chats' pagination spinner. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CLEAN_INBOX_SUBTABS)

        // Structurally short-circuit InboxSubtabsItemSupplierImplementation ()ImmutableList when active
        mutableClassDefByOrNull(INBOX_SUBTABS_SUPPLIER)?.methods?.filter { m ->
            !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                m.returnType == IMMUTABLE_LIST &&
                m.implementation != null
        }?.forEach { m ->
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $WAVE8_CLASS->shouldHideInboxSubtabs()Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_subtabs
                    invoke-static {}, $IMMUTABLE_LIST->of()$IMMUTABLE_LIST
                    move-result-object v0
                    return-object v0
                    :zaxor_allow_subtabs
                    nop
                """.trimIndent(),
            )
        }
    }
}

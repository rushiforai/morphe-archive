// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideInboxSubtabsPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.redexOriginalName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal object CreateInboxSubTabsFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.CONST_4,
        Opcode.INVOKE_VIRTUAL,
        Opcode.RETURN_VOID,
    ),
    custom = { _, classDef ->
        classDef.redexOriginalName() == "InboxSubtabsItemSupplierImplementation\$onSubscribe\$1"
    },
)

@Suppress("unused")
val hideInboxSubtabsPatch = bytecodePatch(
    name = "Hide inbox subtabs",
    description = "Hides the secondary inbox filter subtab bar (Chats / Channels / Unread). [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_INBOX_SUBTABS)
        val method = CreateInboxSubTabsFingerprint.methodOrNull
            ?: throw PatchException("Messenger hideInboxSubtabs: Could not match InboxSubtabsItemSupplierImplementation\$onSubscribe\$1")
        val constIdx = CreateInboxSubTabsFingerprint.instructionMatches.first().index
        val reg = method.getInstruction<OneRegisterInstruction>(constIdx).registerA
        method.addInstructions(
            constIdx + 1,
            """
                invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->inboxSubtabsEnabled(Z)Z
                move-result v$reg
            """.trimIndent(),
        )
    }
}

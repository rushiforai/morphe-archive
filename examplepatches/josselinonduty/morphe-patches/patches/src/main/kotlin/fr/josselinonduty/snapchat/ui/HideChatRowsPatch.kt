package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.core.spoofSignaturePatch
import fr.josselinonduty.shared.prepend
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val UI_CHAT = "Lfr/josselinonduty/snapchat/UiChatList;"

// Anchor: the static builder of the shortcut bar's items (Games, Near Me, My AI...), the only one
// that makes the "send to list" picker icon.
object ShortcutBarFingerprint : Fingerprint(
    custom = { method: Method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType != "Ljava/util/ArrayList;" &&
            method.parameterTypes.any { it == "Ljava/util/List;" } &&
            (method.implementation?.instructions?.toList() ?: emptyList()).any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as? TypeReference)?.type ==
                    "Lcom/snap/modules/send_to_lists/SendToListPickerIcon;"
            }
    },
)

// Shared hook (hidden dependency): drops the shortcuts a patch below hides.
val shortcutBarHookPatch = bytecodePatch {
    compatibleWith(SNAPCHAT)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/snapchat.mpe")

    execute {
        // The shortcut list parameter is swapped for the same list without the hidden shortcuts.
        val shortcuts = ShortcutBarFingerprint.method
        val list = "p${shortcuts.parameterTypes.indexOfFirst { it == "Ljava/util/List;" }}"
        shortcuts.addInstructions(
            0,
            """
                invoke-static {$list}, $UI_CHAT->filterShortcuts(Ljava/util/List;)Ljava/util/List;
                move-result-object $list
            """,
        )
    }
}

// Runs before the hook (prepended later => earlier in the method).
private fun enableShortcuts(mask: Int) = ShortcutBarFingerprint.method.prepend(
    """
        const/4 v0, 0x$mask
        invoke-static {v0}, $UI_CHAT->enable(I)V
    """,
)

val hideMyAiPatch = snapBytecodePatch(
    name = "Hide My AI",
    description = "Removes My AI from the Chat list and from the contacts (new chat, send to...).",
) {
    dependsOn(shortcutBarHookPatch, contactFilterHookPatch, featureFlagPatch("my_ai"))
    execute {
        enableShortcuts(1)
        removeContact(1)
    }
}

val hideTeamSnapchatPatch = snapBytecodePatch(
    name = "Hide Team Snapchat",
    description = "Removes Team Snapchat from the Chat list and from the contacts (new chat, send to...).",
) {
    dependsOn(shortcutBarHookPatch, contactFilterHookPatch, featureFlagPatch("team_snapchat"))
    execute {
        removeContact(2)
    }
}

val hideGamesPatch = snapBytecodePatch(
    name = "Hide Games",
    description = "Removes Games from the shortcut bar at the top of the Chat list.",
) {
    dependsOn(shortcutBarHookPatch, featureFlagPatch("hide_games"))
    execute { enableShortcuts(4) }
}

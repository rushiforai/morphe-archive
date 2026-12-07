// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/HideProfileMenuItemsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Filter sender-avatar popup menu items cleanly without shifting click indices

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MIG_SCHEME = "Lcom/facebook/mig/scheme/interfaces/MigColorScheme;"

@Suppress("unused")
val hideProfileMenuItemsPatch = bytecodePatch(
    name = "Hide profile menu items",
    description = "Hides chosen entries from the in-chat sender-avatar popup menu using MenuItem.setVisible(false) so click indices stay aligned. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_PROFILE_MENU_ITEMS)
        val targets = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (m.returnType != "V") continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size != 4 || pts[0] != "Landroid/view/View;" || pts[1] != MIG_SCHEME || pts[3] != IMMUTABLE_LIST) {
                    continue
                }
                val callsMenuAdd = impl.instructions.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.name == "add" &&
                            ref.returnType == "Landroid/view/MenuItem;" &&
                            ref.parameterTypes.map { it.toString() } == listOf("I", "I", "I", "Ljava/lang/CharSequence;")
                    } == true
                }
                if (callsMenuAdd) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Messenger hideProfileMenuItems: Could not locate sender-avatar popup menu builder")
        }

        var hooked = 0
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val addIdx = code.indexOfLast { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.name == "add" && ref.returnType == "Landroid/view/MenuItem;"
                } == true
            }
            if (addIdx < 0) continue
            // Resolve the actual popup object register (holding the Menu field) via the IGET_OBJECT feeding Menu.add
            val menuReg = code[addIdx].invokeRegisters().firstOrNull() ?: continue
            val menuLoadIdx = (addIdx - 1 downTo maxOf(0, addIdx - 6)).firstOrNull { idx ->
                code[idx].opcode == Opcode.IGET_OBJECT &&
                    (code[idx] as TwoRegisterInstruction).registerA == menuReg
            } ?: continue
            val popupReg = (code[menuLoadIdx] as TwoRegisterInstruction).registerB
            // Hook immediately after the listener is bound to popupReg (after Menu.add loop, before show())
            val putIdx = (addIdx + 1 until code.size).firstOrNull { idx ->
                code[idx].opcode == Opcode.IPUT_OBJECT &&
                    (code[idx] as TwoRegisterInstruction).registerB == popupReg
            }
            if (putIdx != null) {
                m.addInstruction(
                    putIdx + 1,
                    "invoke-static/range {v$popupReg .. v$popupReg}, $MEDIA_MENUS_CLASS->filterProfilePopupMenu(Ljava/lang/Object;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger hideProfileMenuItems: Could not locate popup register in profile menu builder")
        }
    }
}

// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/CustomizeMessageActionsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Reorder and filter message long-press action bar items

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val customizeMessageActionsPatch = bytecodePatch(
    name = "Customize message actions",
    description = "Lets you hide unwanted entries from the message long-press action bar (Reply, Forward, Copy, Delete, Bump, Pin) with live filtering. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CUSTOMIZE_MESSAGE_ACTIONS)
        val targets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size == 2 && pts[1] == "Ljava/util/EnumMap;" && "menuItems" in m.stringConstants()) {
                    val hasCopyOf = impl.instructions.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == IMMUTABLE_LIST && it.name == "copyOf"
                        } == true
                    }
                    if (hasCopyOf) targets.add(cls.type to m.hookId())
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Messenger customizeMessageActions: Could not locate message action-bar builder")
        }
        var hooked = 0
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val copyIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == IMMUTABLE_LIST && it.name == "copyOf"
                } == true
            }
            if (copyIdx >= 0 && code.getOrNull(copyIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                val listReg = (code[copyIdx + 1] as OneRegisterInstruction).registerA
                // Hook at the post-merge iterator() call on listReg so filtering runs even when reorder branch is skipped
                val iterIdx = (copyIdx + 2 until code.size).firstOrNull { idx ->
                    val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.name == "iterator" && ref.returnType == "Ljava/util/Iterator;" &&
                        code[idx].invokeRegisters().firstOrNull() == listReg
                }
                if (iterIdx != null) {
                    val iterIns = code[iterIdx]
                    val iterRef = (iterIns as ReferenceInstruction).reference as MethodReference
                    val iterOp = if (iterIns.opcode == Opcode.INVOKE_INTERFACE) {
                        "invoke-interface/range {v$listReg .. v$listReg}, $iterRef"
                    } else {
                        "invoke-virtual/range {v$listReg .. v$listReg}, $iterRef"
                    }
                    m.replaceInstruction(
                        iterIdx,
                        "invoke-static/range {v$listReg .. v$listReg}, $MEDIA_MENUS_CLASS->filterMessageActions(Ljava/lang/Object;)Ljava/lang/Object;",
                    )
                    m.addInstructions(
                        iterIdx + 1,
                        """
                            move-result-object v$listReg
                            check-cast v$listReg, $IMMUTABLE_LIST
                            $iterOp
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger customizeMessageActions: Failed to hook ImmutableList.copyOf result")
        }
    }
}

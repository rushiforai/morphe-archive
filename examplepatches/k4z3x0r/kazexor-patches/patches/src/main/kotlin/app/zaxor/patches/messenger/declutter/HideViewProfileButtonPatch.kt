// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideViewProfileButtonPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideViewProfileButtonPatch = bytecodePatch(
    name = "Hide View profile in empty chat",
    description = "Hides the View profile action button on the empty conversation header. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_VIEW_PROFILE_BUTTON)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasAnchor = cls.methods.any { m ->
                m.implementation != null && "ThreadHeaderMessageActionRowComponent" in m.stringConstants()
            }
            if (!hasAnchor) return@classDefForEach
            val renderMethod = cls.methods.firstOrNull { m ->
                m.parameterTypes.size == 1 && m.implementation != null &&
                    m.implementation!!.instructions.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                            "Ljava/util/List;->contains(Ljava/lang/Object;)Z"
                    }
            }
            if (renderMethod != null) {
                target = cls.type to renderMethod.hookId()
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger hideViewProfileButton: Missing ThreadHeaderMessageActionRowComponent")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        var hooked = false
        for (i in 0 until (code.size - 2).coerceAtLeast(0)) {
            if (code[i].opcode != Opcode.IGET_OBJECT) continue
            val listField = (code[i] as ReferenceInstruction).reference as? FieldReference ?: continue
            if (listField.definingClass != clsType || listField.type != "Ljava/util/List;") continue
            val reg = (code[i] as TwoRegisterInstruction).registerA
            val hasViewProfileContains = (i + 1 until code.size).any { j ->
                if (code[j].opcode != Opcode.SGET_OBJECT) return@any false
                val enumField = (code[j] as ReferenceInstruction).reference as? FieldReference ?: return@any false
                val enumCls = classDefByOrNull(enumField.definingClass) ?: return@any false
                val clinit = enumCls.methods.firstOrNull { it.name == "<clinit>" }
                "VIEW_PROFILE" in clinit?.stringConstants().orEmpty() &&
                    (j + 1 until minOf(code.size, j + 4)).any { k ->
                        ((code[k] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                            "Ljava/util/List;->contains(Ljava/lang/Object;)Z" &&
                            code[k].invokeRegisters().firstOrNull() == reg
                    }
            }
            if (hasViewProfileContains) {
                m.addInstructions(
                    i + 1,
                    """
                        invoke-static/range {v$reg .. v$reg}, $APPEARANCE_NAV_CLASS->filterViewProfileAction(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$reg
                    """.trimIndent(),
                )
                hooked = true
                break
            }
        }
        if (!hooked) {
            throw PatchException("Messenger hideViewProfileButton: Could not match List.contains(VIEW_PROFILE)")
        }
    }
}

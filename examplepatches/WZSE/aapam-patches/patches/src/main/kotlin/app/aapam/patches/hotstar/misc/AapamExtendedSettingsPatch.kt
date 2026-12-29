package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val HOTSTAR_APP_TYPE = "Lcom/hotstar/App;"
private const val HELP_SETTINGS_FRAGMENT_TYPE =
    "Lcom/hotstar/pages/help_settings_page/HelpAndSettingsPageFragment;"
private const val AAPAM_SETTINGS_TYPE = "Lapp/aapam/extension/hotstar/AapamSettings;"
private const val HOTSTAR_SETTINGS_DIALOG_TYPE = "Lapp/aapam/extension/hotstar/HotstarSettingsDialog;"

@Suppress("unused")
val helpSettingsMenuPatch = patch(
    name = "Aapam Extended Settings",
    description = "Adds an Aapam Settings menu inside Help & Settings to turn patches on or off.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
    extendWith("extensions/extension.mpe")

    execute {
        val appClass = mutableClassDefBy(HOTSTAR_APP_TYPE)
        val appOnCreate = appClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: error("onCreate() not found in $HOTSTAR_APP_TYPE")
        appOnCreate.addInstruction(
            0,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                appOnCreate.p0Register,
                0,
                0,
                0,
                0,
                ImmutableMethodReference(AAPAM_SETTINGS_TYPE, "init", listOf("Landroid/content/Context;"), "V"),
            ),
        )

        val fragmentClass = mutableClassDefBy(HELP_SETTINGS_FRAGMENT_TYPE)
        val onViewCreated = fragmentClass.methods.firstOrNull {
            it.returnType == "V" &&
                it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        } ?: error("onViewCreated(View, Bundle) not found in $HELP_SETTINGS_FRAGMENT_TYPE")

        // Insert at method entry because p1 is overwritten with Ld1/s later in u0().
        onViewCreated.addInstruction(
            0,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                onViewCreated.p0Register + 1,
                0,
                0,
                0,
                0,
                ImmutableMethodReference(
                    HOTSTAR_SETTINGS_DIALOG_TYPE,
                    "attachHelpSettingsButton",
                    listOf("Landroid/view/View;"),
                    "V",
                ),
            ),
        )

        // HelpAndSettingsPageFragment registers a global focus observer (Function1<Object, Unit>)
        // that snaps focus back to the last known native button for any unrecognized view ID.
        // Replace that requestFocus() call with our guarded helper so Aapam Settings keeps focus.
        val focusObserverClassRef = onViewCreated.instructions
            .mapNotNull { insn ->
                if (insn.opcode != Opcode.INVOKE_DIRECT) return@mapNotNull null
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                if (ref.name == "<init>" && ref.parameterTypes == listOf("Ljava/lang/Object;", "I")) {
                    ref.definingClass
                } else {
                    null
                }
            }
            .firstOrNull() ?: error("Focus observer lambda class not found in $HELP_SETTINGS_FRAGMENT_TYPE->${onViewCreated.name}")

        val observerClass = mutableClassDefBy(focusObserverClassRef)
        val invokeMethod = observerClass.methods.firstOrNull {
            it.name == "invoke" && it.parameterTypes == listOf("Ljava/lang/Object;")
        } ?: error("invoke(Object) not found in $focusObserverClassRef")

        val insns = invokeMethod.instructions
        val fragCastIndex = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.CHECK_CAST &&
                ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == HELP_SETTINGS_FRAGMENT_TYPE
        }
        check(fragCastIndex >= 0) { "HelpAndSettingsPageFragment cast not found in $focusObserverClassRef->invoke" }

        val reqFocusIndex = (fragCastIndex until insns.size).firstOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
            ref.definingClass == "Landroid/view/View;" && ref.name == "requestFocus" && ref.parameterTypes.isEmpty()
        } ?: error("requestFocus() guard site not found in $focusObserverClassRef->invoke")

        val hasFragmentField = (fragCastIndex..reqFocusIndex).any { idx ->
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? FieldReference
            ref?.definingClass == HELP_SETTINGS_FRAGMENT_TYPE
        }
        check(hasFragmentField) { "Expected HelpAndSettingsPageFragment field access before requestFocus()" }

        val targetReg = (insns[reqFocusIndex] as FiveRegisterInstruction).registerC
        val viewCastIndex = (fragCastIndex..reqFocusIndex).firstOrNull { idx ->
            insns[idx].opcode == Opcode.CHECK_CAST &&
                ((insns[idx] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Landroid/view/View;"
        } ?: error("View check-cast not found between fragment cast and requestFocus()")
        val viewReg = (insns[viewCastIndex] as OneRegisterInstruction).registerA

        invokeMethod.replaceInstruction(
            reqFocusIndex,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                2,
                targetReg,
                viewReg,
                0,
                0,
                0,
                ImmutableMethodReference(
                    HOTSTAR_SETTINGS_DIALOG_TYPE,
                    "requestFocusUnlessExtended",
                    listOf("Landroid/view/View;", "Ljava/lang/Object;"),
                    "V",
                ),
            ),
        )
    }
}

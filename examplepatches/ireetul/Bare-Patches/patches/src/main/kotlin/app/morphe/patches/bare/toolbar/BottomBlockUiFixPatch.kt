package app.morphe.patches.bare.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val surfaceColorProbeFingerprint = fingerprint {
    returns("I")
    parameters("Landroid/view/View;")
    custom { method, _ ->
        val insns = method.implementation?.instructions ?: return@custom false
        var hasControlContainer = false
        var hasBottomAppBar = false
        for (insn in insns) {
            if (insn.opcode == Opcode.CONST_STRING) {
                when (((insn as ReferenceInstruction).reference as StringReference).string) {
                    "control_container" -> hasControlContainer = true
                    "bottom_app_bar_container" -> hasBottomAppBar = true
                }
            }
        }
        hasControlContainer && hasBottomAppBar
    }
}

private val bareMenuShowFingerprint = fingerprint {
    returns("V")
    custom { method, _ ->
        method.parameterTypes.size >= 2 &&
            method.parameterTypes[0] == "Landroid/view/ContextThemeWrapper;" &&
            method.parameterTypes[1] == "Landroid/view/View;" &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as StringReference).string ==
                    "Bare.Appearance.MenuCard"
            } == true
    }
}

private val bareMenuDismissFingerprint = fingerprint {
    returns("V")
    parameters()
    custom { method, _ ->
        method.name == "onDismiss" &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as StringReference).string ==
                    "Mobile.AppMenu.TimeToTakeAction."
            } == true
    }
}

@Suppress("unused")
val bottomBlockUiFixPatch = bytecodePatch(
    name = "Fix Bare menu bottom bar backdrop",
    description = "Restores a solid backdrop behind the bottom address bar while the Bare menu is open.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        val probeMethod = surfaceColorProbeFingerprint.method
        val probeInsns = probeMethod.implementation?.instructions
            ?: throw PatchException("${probeMethod.definingClass}.${probeMethod.name} has no implementation.")

        val findViewByNameMethod = probeInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.INVOKE_STATIC) {
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                if (ref.parameterTypes == listOf("Landroid/view/View;", "Ljava/lang/String;") &&
                    ref.returnType == "Landroid/view/View;"
                ) {
                    ref
                } else {
                    null
                }
            } else {
                null
            }
        } ?: throw PatchException("findViewByName(View, String)View helper not found in ${probeMethod.definingClass}.")

        // Paint solid surface backdrop on `toolbar` while the Bare menu is open.
        val menuShowMethod = bareMenuShowFingerprint.method
        menuShowMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p2
                if-eqz v0, :morphe_menu_open_done
                invoke-virtual { v0 }, Landroid/view/View;->getRootView()Landroid/view/View;
                move-result-object v0
                if-eqz v0, :morphe_menu_open_done
                const-string v1, "toolbar"
                invoke-static { v0, v1 }, ${findViewByNameMethod.definingClass}->${findViewByNameMethod.name}(Landroid/view/View;Ljava/lang/String;)Landroid/view/View;
                move-result-object v1
                if-eqz v1, :morphe_menu_open_done
                invoke-static { v0 }, ${probeMethod.definingClass}->${probeMethod.name}(Landroid/view/View;)I
                move-result v0
                invoke-virtual { v1, v0 }, Landroid/view/View;->setBackgroundColor(I)V
                :morphe_menu_open_done
                nop
            """.trimIndent(),
        )

        // Clear the backdrop when the Bare menu dismisses.
        val menuDismissMethod = bareMenuDismissFingerprint.method
        val dismissClass = menuDismissMethod.definingClass
        val dismissInsns = menuDismissMethod.implementation?.instructions
            ?: throw PatchException("$dismissClass.${menuDismissMethod.name} has no implementation.")

        val anchorViewField = dismissInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == dismissClass && ref.type == "Landroid/view/View;") ref else null
            } else {
                null
            }
        } ?: throw PatchException("Anchor View field not found in $dismissClass.")

        menuDismissMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${anchorViewField.definingClass}->${anchorViewField.name}:${anchorViewField.type}
                if-eqz v0, :morphe_menu_close_done
                invoke-virtual { v0 }, Landroid/view/View;->getRootView()Landroid/view/View;
                move-result-object v0
                if-eqz v0, :morphe_menu_close_done
                const-string v1, "toolbar"
                invoke-static { v0, v1 }, ${findViewByNameMethod.definingClass}->${findViewByNameMethod.name}(Landroid/view/View;Ljava/lang/String;)Landroid/view/View;
                move-result-object v0
                if-eqz v0, :morphe_menu_close_done
                const/4 v1, 0x0
                invoke-virtual { v0, v1 }, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V
                :morphe_menu_close_done
                nop
            """.trimIndent(),
        )
    }
}

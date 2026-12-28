package app.morphe.patches.lightroom

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// ============================================================================
// SHOW INTERNAL OPTIONS (visivel ao usuario) — Lightroom Samsung Store
//
// O item "Internal Options" do painel so entra na lista quando
// Lbhg;->invoke le Llnh;->f (false por padrao). Forca esse gate para true,
// como a build mod 12.1.03 faz. A tela InternalPrefsActivity ja existe no APK.
// ============================================================================

@Suppress("unused")
val lightroomInternalOptionsPatch = bytecodePatch(
    name = "Show Internal Options menu (Samsung Store 12.1.03)",
    description = "Samsung Galaxy Store build ONLY (12.1.03). Shows the 'Internal Options' item in the side menu, with Adobe's internal feature toggles (CAI, AI Tools, Reels, BYOCR).\n\nTIP: log in with your Adobe account in the app for the premium features to show.",
    default = false,
) {
    dependsOn(
        lightroom1202PairipStripPatch,
        lightroom1202SamsungPrivacyManifestPatch,
        lightroom1202SamsungNativePrivacyPatch,
    )
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_1_02_SAMSUNG)

    execute {
        val drawer = this.mutableClassDefBy("Lbhg;")
            ?: throw RuntimeException("Lightroom Samsung: Lbhg nao encontrado")

        val menu = drawer.methods.firstOrNull { m ->
            m.implementation?.instructions?.any { insn ->
                insn is ReferenceInstruction && insn.reference.toString().contains("settings_internal_prefs")
            } == true
        } ?: throw RuntimeException("Lightroom Samsung: menu Internal Options nao encontrado")

        val impl = menu.implementation!!
        val gates = impl.instructions.withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.IGET_BOOLEAN &&
                insn is ReferenceInstruction &&
                insn.reference.toString() == "Llnh;->f:Z"
        }
        check(gates.size == 1) { "Lightroom Samsung: gate Llnh;->f encontrado ${gates.size}x (esperado 1)" }
        val (gateIndex, gateInsn) = gates.single()
        val dest = (gateInsn as TwoRegisterInstruction).registerA

        menu.replaceInstruction(gateIndex, "const/4 v$dest, 0x1")
    }
}

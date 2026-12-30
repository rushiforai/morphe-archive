package app.quetta.patches.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private val logger = Logger.getLogger("QuettaPatches")

// Quetta's real 3-dot menu is the Cloak bottom sheet (layout id 0x7f0e01cd) built by ld5.
// Its "Set Quetta As Default Browser" banner is the FrameLayout R.id.setAsDefaultBrowser
// (exposed as od5.f()), shown on web pages while the app is not the system default browser:
//   od5VarJ1.f().setVisibility((tab != null && o2q.k(tab.getUrl()) &&
//       a2l.a(context, z) == z1l.NOT_DEFAULT) ? 0 : 8);
// On the visible ("not default") path smali does `const/4 v4, 0x0; goto :setVisibility`,
// which skips anything merely inserted before setVisibility. Replacing that `const/4 v4, 0x0`
// with `const/16 v4, 0x8` makes both paths pass GONE (8) to setVisibility, while the divider
// above the banner is then shown as usual by the following getVisibility() check. The Settings
// row "Set Quetta As Default Browser" (R.id.defaultBrowser) is a separate view and stays.
private val CloakMenuDefaultBrowserPromoFingerprint = Fingerprint(
    definingClass = "Lld5;",
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(string("CloakMainActivity")),
)

// Chromium-style app menu (ibo.g()) adds a separate "Make Quetta default" row via ibo.N()
// when ibo.Z() is true. Z() is only called from those two menu-building branches, so making
// it return false hides that row (and its divider) as well. It does not affect Settings.
private val ChromiumMenuDefaultBrowserPromoFingerprint = Fingerprint(
    definingClass = "Libo;",
    name = "Z",
    parameters = emptyList(),
    returnType = "Z",
)

private fun hideCloakMenuDefaultBrowserBanner() {
    val method = CloakMenuDefaultBrowserPromoFingerprint.method
    val instructions = method.implementation!!.instructions.toList()

    // a2l.a(Context, boolean) is the default-browser state check used only by this condition.
    val checkIndex = instructions.indexOfFirst { instruction ->
        if (instruction.opcode != Opcode.INVOKE_STATIC) return@indexOfFirst false
        val reference = instruction.getReference<MethodReference>() ?: return@indexOfFirst false
        reference.definingClass == "La2l;" &&
            reference.name == "a" &&
            reference.parameterTypes == listOf("Landroid/content/Context;", "Z") &&
            reference.returnType == "Lz1l;"
    }
    check(checkIndex >= 0) {
        "Could not find default-browser state check (La2l;->a) in Lld5;->onViewCreated. " +
            "The app version changed - update the Remove default browser promo patch."
    }

    // The next setVisibility(int) call after the check is the banner's visibility setter.
    val visibilityIndex = (checkIndex + 1 until instructions.size).firstOrNull { index ->
        if (instructions[index].opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
        val reference = instructions[index].getReference<MethodReference>() ?: return@firstOrNull false
        reference.definingClass == "Landroid/view/View;" &&
            reference.name == "setVisibility" &&
            reference.parameterTypes == listOf("I") &&
            reference.returnType == "V"
    }
    check(visibilityIndex != null && visibilityIndex - checkIndex < 40) {
        "Could not find the default-browser banner setVisibility call after La2l;->a " +
            "(check at $checkIndex, next setVisibility at $visibilityIndex)."
    }

    val invoke = instructions[visibilityIndex!!] as FiveRegisterInstruction
    check(invoke.registerCount == 2) {
        "Unexpected setVisibility invoke shape in Lld5;->onViewCreated: registerCount=${invoke.registerCount}."
    }
    val visibilityRegister = invoke.registerD

    // The not-default branch loads VISIBLE with `const/4 vN, 0x0` before its goto. Replace that
    // constant with GONE (0x8); inserting before setVisibility is not enough because the goto
    // jumps over the inserted instruction straight to setVisibility.
    val visibleConstIndex = (checkIndex + 1 until visibilityIndex).firstOrNull { index ->
        val instruction = instructions[index]
        instruction.opcode == Opcode.CONST_4 &&
            (instruction as? OneRegisterInstruction)?.registerA == visibilityRegister &&
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0
    }
    check(visibleConstIndex != null) {
        "Could not find the visible-path `const/4 v$visibilityRegister, 0x0` for the default-browser " +
            "banner in Lld5;->onViewCreated (check at $checkIndex, setVisibility at $visibilityIndex)."
    }

    method.replaceInstruction(visibleConstIndex!!, "const/16 v$visibilityRegister, 0x8")
    logger.info(
        "Hid the Cloak 3-dot menu default-browser banner (Lld5;->onViewCreated: replaced " +
            "visible const/4 v$visibilityRegister, 0 at index $visibleConstIndex with GONE 0x8)."
    )
}

@Suppress("unused")
val removeDefaultBrowserMenuPromoPatch = patch(
    name = "Remove default browser promo from menu",
    description = "Removes the default-browser promo from the 3-dot menu: the 'Set Quetta As Default Browser' " +
        "banner in Quetta's bottom-sheet menu and the 'Make Quetta default' row in the Chromium-style app menu. " +
        "The 'Set Quetta As Default Browser' item in Settings is kept."
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    execute {
        hideCloakMenuDefaultBrowserBanner()
        ChromiumMenuDefaultBrowserPromoFingerprint.method.returnEarly(false)
        logger.info("Disabled default-browser promo in the Chromium app menu (ibo.Z()).")
    }
}

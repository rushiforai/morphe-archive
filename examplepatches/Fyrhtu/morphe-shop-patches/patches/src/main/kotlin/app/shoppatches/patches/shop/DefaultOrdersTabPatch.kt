package app.shoppatches.patches.shop

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.shoppatches.patches.shared.SHOP_COMPATIBILITY
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ORDERS_TAB = "Orders"

@Suppress("unused")
val defaultOrdersTabPatch = patch(
    name = "Default to Orders tab",
    description = "Opens Shop on the Orders tab instead of Home.",
    default = true,
) {
    compatibleWith(SHOP_COMPATIBILITY)

    execute {
        DefaultRootTabFingerprint.let { fingerprint ->
            val homeString = fingerprint.instructionMatches.first()
            val register = homeString.getInstruction<OneRegisterInstruction>().registerA
            fingerprint.method.replaceInstruction(
                homeString.index,
                "const-string v$register, \"$ORDERS_TAB\"",
            )
        }
    }
}

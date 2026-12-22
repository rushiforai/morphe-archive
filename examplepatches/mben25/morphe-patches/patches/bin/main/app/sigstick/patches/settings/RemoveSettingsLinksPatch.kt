package app.sigstick.patches.settings

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.sigstick.patches.shared.Constants.COMPATIBILITY_SIGSTICK
import app.sigstick.patches.shared.callAt
import app.sigstick.patches.shared.indexOfCall
import app.sigstick.patches.shared.indexOfString
import app.sigstick.patches.shared.nopCall
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val removeSettingsLinksPatch = bytecodePatch(
    name = "Remove Settings Links",
    description = "Removes Follow Us, Email Us, Terms of Service and Privacy Policy from " +
        "Settings. Community and Version stay.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGSTICK)

    execute {
        // Each removed call is a whole composable group or a plain List.add, so Compose
        // stays balanced and the list just gets shorter.
        AboutItemsFingerprint.method.apply {
            val terms = nopCall("add", indexOfString("Outlined.AccountBalance"))
            val privacy = nopCall("add", terms)
            check(privacy < indexOfString("Outlined.Adb")) { "Unexpected About section layout" }
        }

        // R8 names are short ("n", "j", "g") and reused by unrelated calls in the icon
        // builders, so every lookup starts from an anchor and the targets are cross-checked.
        ConnectItemsFingerprint.method.apply {
            // Follow Us: SectionListItem ("n") and the SectionDivider ("j") under it.
            val followUs = indexOfCall("n", indexOfString("Outlined.Favorite"))
            val followUsDivider = indexOfCall("j", followUs)
            // Community stays; the divider after it and EmailUsBtn (the very next call) go.
            val community = indexOfCall("n", indexOfString("Outlined.Diversity1"))
            val emailUsDivider = indexOfCall("j", community)
            val emailUs = (emailUsDivider + 1 until instructions.size).first {
                (instructions[it] as? ReferenceInstruction)?.reference is MethodReference
            }
            check(
                callAt(community) == callAt(followUs) &&
                    callAt(emailUsDivider) == callAt(followUsDivider),
            ) { "Unexpected Connect section layout" }

            listOf(followUs, followUsDivider, emailUsDivider, emailUs)
                .forEach { replaceInstruction(it, "nop") }
        }
    }
}

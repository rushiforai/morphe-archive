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

        // R8 names are short and reshuffle between versions (SectionListItem/SectionDivider
        // were "n"/"j" in 5.28.1, "s"/"n" in 5.33.1), so the calls are matched by signature,
        // every lookup starts from an anchor, and the targets are cross-checked.
        // SectionListItem(String title, icon, onClick, …, Composer, I, I)V
        val isItem = { m: MethodReference ->
            m.name != "<init>" && m.returnType == "V" && m.parameterTypes.size >= 6 &&
                m.parameterTypes.first().toString() == "Ljava/lang/String;"
        }
        // SectionDivider(I, Composer)V
        val isDivider = { m: MethodReference ->
            m.returnType == "V" && m.parameterTypes.size == 2 && m.parameterTypes.first().toString() == "I"
        }
        ConnectItemsFingerprint.method.apply {
            // Follow Us: its SectionListItem and the SectionDivider under it.
            val followUs = indexOfCall(indexOfString("Outlined.Favorite"), isItem)
            val followUsDivider = indexOfCall(followUs, isDivider)
            // Community stays; the divider after it and EmailUsBtn (the very next call) go.
            val community = indexOfCall(indexOfString("Outlined.Diversity1"), isItem)
            val emailUsDivider = indexOfCall(community, isDivider)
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

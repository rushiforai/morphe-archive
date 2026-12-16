package dev.syrup.tekelsilen.patches.vodafone.shortcuts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.FILTERS
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

internal object SetShortcutsFingerprint : Fingerprint(
    strings = listOf("shortcut1", "shortcut2", "shortcut3", "shortcut4"),
)

@Suppress("unused")
val cleanShortcutsPatch =
    bytecodePatch(
        name = "Remove promotional shortcuts",
        description = "Removes \"Eğlence\" and \"Bana ne var?\" from the menu shown when the app icon is long pressed.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("clean_shortcuts")

            SetShortcutsFingerprint.method.apply {
                val index = implementation!!.instructions.indexOfFirst {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setDynamicShortcuts"
                }
                val list = "v${getInstruction<FiveRegisterInstruction>(index).registerD}"
                addInstructions(
                    index,
                    """
                        invoke-static { $list }, $FILTERS->shortcuts(Ljava/util/List;)Ljava/util/List;
                        move-result-object $list
                    """,
                )
            }
        }
    }

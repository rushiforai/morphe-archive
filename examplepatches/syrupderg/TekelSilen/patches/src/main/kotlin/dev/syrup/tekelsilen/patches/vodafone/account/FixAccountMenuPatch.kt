package dev.syrup.tekelsilen.patches.vodafone.account

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.FILTERS
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf

/** Fills the account menu. */
private const val ACCOUNT_MENU = "Lvw/s3;"
private const val MENU_ITEM = "Lcom/vodafone/selfservis/core/model/squad/growth/profile/Item;"

/** The settings, the permissions and the security section. */
private const val SECTIONS = 3

@Suppress("unused")
val fixAccountMenuPatch =
    bytecodePatch(
        name = "Fix account menu",
        description = "Fixes the settings, privacy and security sections of the account menu, which never load if the " +
            "app was installed without its Turkish language file.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            // The app finds the entries of a section by comparing the name that the server sent with its own title.
            // Those differ if the app has to fall back to English titles.
            methodOf(ACCOUNT_MENU, "c").apply {
                val calls = instructions.map { (it as? ReferenceInstruction)?.reference as? MethodReference }
                val comparisons =
                    calls.indices.filter { calls[it]?.definingClass == MENU_ITEM && calls[it]?.name == "getAccountType" }
                        .map { item -> (item until calls.size).first { calls[it]?.name == "areEqual" } }
                if (comparisons.distinct().size != SECTIONS) throw PatchException("Unexpected sections in the account menu")
                comparisons.forEach { index ->
                    val (name, title) =
                        (instructions[index] as FiveRegisterInstruction).run { registerC to registerD }
                    replaceInstruction(
                        index,
                        "invoke-static { v$name, v$title }, " +
                            "$FILTERS->isMenuSection(Ljava/lang/Object;Ljava/lang/Object;)Z",
                    )
                }
            }
        }
    }

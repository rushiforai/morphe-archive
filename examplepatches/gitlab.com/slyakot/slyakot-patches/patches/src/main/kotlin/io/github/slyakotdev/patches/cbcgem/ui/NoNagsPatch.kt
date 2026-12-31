package io.github.slyakotdev.patches.cbcgem.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_FALSE
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.indexOf
import io.github.slyakotdev.patches.cbcgem.shared.isPrivate
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.strings

@Suppress("unused")
val noNagsPatch = patch(
    name = "No nags",
    description = "Stops CBC Gem's rating requests, tip bubbles and reminders about optional updates. An " +
        "update that CBC makes mandatory is still announced.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch)

    execute {
        methodFrom("AppReviewService.kt", "the rating request") { returnType == "Z" && !isPrivate }
            .prepend(RETURN_FALSE)
        methodFrom("TooltipDisplayManager.kt", "the tip bubbles") {
            // Its sibling, which counts a showing, takes the same arguments but also checks for suspension.
            returnType == "Ljava/lang/Object;" && args.take(2) == listOf("Ljava/lang/String;", "I") &&
                calls.count() == 1
        }.prepend(
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
        // The forced update is handled first, ends with a return, and jumps past it if it is not due.
        // Replacing the jump target (rather than inserting before it) keeps the jump pointing at the
        // new code.
        methodFrom("MandatoryUpdateChecker.kt", "the update prompt") {
            strings.toList().containsAll(listOf("Showing force update.", "Showing onboarding."))
        }.apply {
            val notForced = indexOf("the end of the forced update") { opcode == Opcode.RETURN } + 1
            check(notForced > indexOf("the forced update") { opcode == Opcode.CONST_STRING }) {
                "The update prompt has changed in this CBC Gem version"
            }
            replaceInstruction(notForced, "const/4 v0, 0x0")
            replaceInstruction(notForced + 1, "return v0")
        }
    }
}

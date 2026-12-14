package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Suppresses Locket's "viewed" receipt. The app still shows the Locket, but
 * the sender does not get a new view. In 2.4.1 the receipt is sent by a
 * merged coroutine lambda on behalf of the `markMomentAsViewed` callable;
 * Ghost mode returns before that callable is built. The switch defaults
 * to off.
 */
@Suppress("unused")
val locketPrivacyGhostLocketsPatch = bytecodePatch(
    name = "Ghost mode for Lockets",
    description = "Stops Locket from reporting that you viewed a friend's Locket. " +
        "The sender will not see a new view. Off by default; enable it in Locket Extra. " +
        "Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markGhostLocketsPatchApplied()V")
        }

        val method = LocketMarkMomentViewedFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val index = body.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "markMomentAsViewed"
        }
        if (index < 0) {
            throw PatchException("Could not locate the markMomentAsViewed callable load.")
        }
        // The const-string at the insertion point writes its destination
        // register next, so that register is dead there and safe as scratch.
        val scratch = (body[index] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Viewed-receipt lambda has no body.")
        method.addInstructions(
            index,
            """
                invoke-static {}, $SETTINGS->isGhostLocketsActive()Z
                move-result v$scratch
                if-eqz v$scratch, :send
                sget-object v$scratch, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v$scratch
                :send
                nop
            """.trimIndent()
        )
    }
}

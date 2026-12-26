package app.noam.patches.bump.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.callsCore
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.coreCaller
import app.noam.patches.bump.shared.coreCallWrapperAt
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.mergedCase
import app.noam.patches.bump.shared.mutable
import com.android.tools.smali.dexlib2.AccessFlags

private const val UNIT = "Lkotlin/Unit;"

/** The app's calls that tell a friend you looked at them, by module. Each one only reports; nothing loads through it. */
private val VIEW_CALLS = listOf(
    // Their "Profile viewers".
    "mobile_api_profile_view" to "CoreProfileViewInternal_record_view",
    // Their "Map viewers" ("see when friends check your location").
    "mobile_api_watcher" to "CoreWatcherInternal_focus_friend",
    "mobile_api_watcher" to "CoreWatcherInternal_unfocus",
)

@Suppress("unused")
val hideViewsPatch = bytecodePatch(
    name = "Hide that I looked",
    description = "Adds a switch in Noam's Patches. When it's on, friends don't see you in their profile viewers " +
        "or map viewers when you open the map or their profile, or check their spot. Their profile and location still load.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("hideViews")

        // Bump renamed kotlin.Unit.INSTANCE, so read its real name from the class.
        val unit = classDefBy(UNIT).fields.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == UNIT
        }?.let { "$UNIT->${it.name}:$UNIT" } ?: throw PatchException("No kotlin.Unit instance found")

        VIEW_CALLS.forEach { (module, native) ->
            // The suspend function that runs the call. On success the core's answer reads as kotlin.Unit, which
            // the function returns: so returning Unit at once is what a successful call looks like to Bump.
            // The function can share its method with unrelated jobs (unfocus does, with the ones that open the app),
            // so there only its own case is skipped.
            val (wrapper, launch) = coreCallWrapperAt(module, native)
            mutable(wrapper).apply {
                if (returnType != "Ljava/lang/Object;") throw PatchException("Unexpected wrapper for $native")
                val parameterRegisters = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
                    (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1)
                val free = implementation!!.registerCount - parameterRegisters
                if (free < 2) throw PatchException("No free registers in the wrapper for $native")
                val ownCase = code().mergedCase(definingClass, launch)?.let {
                    if (free > 15) throw PatchException("High register for the case of $native")
                    """
                        iget-byte v0, p0, ${it.field.definingClass}->${it.field.name}:B
                        const/16 v1, ${it.case}
                        if-ne v0, v1, :noam_report_view
                    """
                } ?: ""
                addInstructionsWithLabels(
                    0,
                    """
                        $ownCase
                        invoke-static { }, ${Constants.VIEWS}->skip()Z
                        move-result v0
                        if-eqz v0, :noam_report_view
                        sget-object v0, $unit
                        return-object v0
                    """,
                    ExternalLabel("noam_report_view", getInstruction(0)),
                )
            }
        }

        // And the look the core reports by itself: asked which friends the map shows first, it answers, and tells the
        // server you looked at all of them. The extension stops that second part inside the core, before each time.
        val viewport = "mobile_api_location_viewport" to "CoreLocationViewportInternal_viewport"
        mutable(coreCaller(viewport.first, viewport.second)).apply {
            addInstructions(
                code().indexOfFirst { it.callsCore(viewport.first, viewport.second) },
                "invoke-static { }, ${Constants.VIEWS}->choosingFriends()V",
            )
        }
    }
}

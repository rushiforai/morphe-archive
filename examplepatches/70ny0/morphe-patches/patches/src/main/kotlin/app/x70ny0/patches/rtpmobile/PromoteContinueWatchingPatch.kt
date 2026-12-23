package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// RTP's mobile home layout places the continue-watching row near the bottom (index 11 of ~38),
// while the TV layout keeps it near the top (index 2 of 33). This moves that one row to the top of
// the mobile home so a guest's resume list is immediately reachable. Only the row's position
// changes, not its data.
//
// The home fragment fetches the shelf list from the app config (b2.A(config, "shelfs")), parses
// each entry with Shelf.fromJson, and then loads each shelf by its position (x1.U for watched).
// Reordering the raw shelf array in place, right after it is fetched, makes the whole pipeline (the
// parse loop and the by-index data loads) use the new order. The three calls above are unique to
// this one method, so they anchor it without relying on the obfuscated fragment class name.
private const val HOME_LAYOUT = "Lapp/x70ny0/extension/rtp/HomeLayout;"

@Suppress("unused")
val promoteContinueWatchingPatch = patch(
    name = "Continue watching on top",
    description = "Moves the continue-watching row to the top of the home screen, matching the TV " +
        "layout.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    dependsOn(localGuestAccountPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val homeBuild = Fingerprint(
            returnType = "V",
            filters = listOf(
                methodCall(
                    definingClass = "Lpt/rtp/play/utils/b2;",
                    name = "A",
                    returnType = "Lorg/json/JSONArray;",
                ),
                methodCall(definingClass = "Lpt/rtp/play/models/Shelf;", name = "fromJson"),
                methodCall(definingClass = "Lpt/rtp/play/utils/x1;", name = "U"),
            ),
        )
        homeBuild.method.apply {
            // Anchor: the b2.A call that returns the shelfs array. Its move-result holds the array.
            val arrayCallIndex = homeBuild.instructionMatches.first().index
            val arrayRegister = getInstruction<OneRegisterInstruction>(arrayCallIndex + 1).registerA
            addInstructions(
                arrayCallIndex + 2,
                "invoke-static { v$arrayRegister }, " +
                    "$HOME_LAYOUT->reorderShelves(Lorg/json/JSONArray;)V",
            )
        }
    }
}

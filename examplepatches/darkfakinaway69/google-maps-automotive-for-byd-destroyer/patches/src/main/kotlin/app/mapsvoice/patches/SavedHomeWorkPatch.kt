package app.mapsvoice.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// "Navigate home" / "Navigate to work" from another app (google.navigation:place=home|work, as Google Assistant and
// the BYD Destroyer Assistant send it) should go to the user's saved Home / Work. Maps' intent handler (MapsActivity's
// navigation-intent handler, 26.10: hyl.b(Intent, Uri)) looks them up in a list of saved places it keeps in memory
// (hyl.j(ajfk.HOME / WORK)). When the request comes before that list is filled (Maps just started, or its account
// isn't ready yet), there is no Home and Maps searches for places called "Home" instead.
//
// This patch makes the handler first ask SavedPlaces.holdBack(...) with what it sees for Home and Work right now; a
// home / work request whose place isn't loaded yet is held back and handed to the handler again a moment later,
// until the place is there (up to 8 s; then Maps carries on as before).

private const val SAVED_PLACES_CLASS = "Lapp/mapsvoice/extension/SavedPlaces;"
private val savedPlacesLogger = Logger.getLogger("app.mapsvoice.patches.SavedHomeWorkPatch")

/** Maps' navigation-intent handler: (Intent, Uri) -> boolean, the one method that reads "dismiss_notifications". */
internal object MapsIntentHandlerFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Intent;", "Landroid/net/Uri;"),
    filters = listOf(
        string("dismiss_notifications"),
    ),
)

@Suppress("unused")
val savedHomeWorkPatch = patch(
    name = "Saved Home and Work",
    description = "\"Navigate home\" and \"Navigate to work\" from other apps, such as the BYD Destroyer Assistant, go " +
        "to your saved Home or Work, instead of searching for places called \"Home\" or \"Work\" when Maps hasn't " +
        "loaded your saved places yet.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        MapsIntentHandlerFingerprint.method.apply {
            val code = instructions.toList()
            // The saved-place lookups: `sget-object vX, <PlaceType>.HOME` then `invoke-direct {this, vX},
            // <this class>.lookup(PlaceType) -> SavedPlace`, once for Home and once for Work, in that order.
            val lookups = code.indices.filter { i ->
                val call = code[i].getReference<MethodReference>() ?: return@filter false
                val before = code.getOrNull(i - 1)
                code[i].opcode == Opcode.INVOKE_DIRECT && call.definingClass == definingClass &&
                    call.parameterTypes.size == 1 && call.returnType.startsWith("L") &&
                    before?.opcode == Opcode.SGET_OBJECT &&
                    before.getReference<FieldReference>()?.type == call.parameterTypes[0].toString()
            }
            // The pair: the same lookup twice, a few instructions apart.
            val first = lookups.zipWithNext().firstOrNull { (a, b) ->
                b - a <= 4 && code[a].getReference<MethodReference>() == code[b].getReference<MethodReference>()
            } ?: throw PatchException("Saved Home and Work: no saved Home / Work lookups in $this")
            val lookup = code[first.first].getReference<MethodReference>()!!
            val home = code[first.first - 1].getReference<FieldReference>()!!
            val work = code[first.second - 1].getReference<FieldReference>()!!
            if (home == work) throw PatchException("Saved Home and Work: Home and Work are the same place type")
            // v0-v4 are written before they are read at the start of this handler (its first instructions copy the
            // parameters into v0, v1, v3), so they are free here.
            if (implementation!!.registerCount < 8) throw PatchException("Saved Home and Work: unexpected frame size")

            addInstructionsAtControlFlowLabel(
                0,
                """
                    move-object/from16 v2, p0
                    move-object/from16 v3, p1
                    move-object/from16 v4, p2
                    sget-object v0, $home
                    invoke-direct { v2, v0 }, $lookup
                    move-result-object v0
                    sget-object v1, $work
                    invoke-direct { v2, v1 }, $lookup
                    move-result-object v1
                    invoke-static { v2, v3, v4, v0, v1 }, $SAVED_PLACES_CLASS->holdBack(Ljava/lang/Object;Landroid/content/Intent;Landroid/net/Uri;Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :handle
                    return v0
                """,
                ExternalLabel("handle", getInstruction(0)),
            )
            // Which method to give the request to again: its class can have another one that takes the same.
            val handler = this.name
            mutableClassDefBy(SAVED_PLACES_CLASS).methods.single { it.name == "handlerName" }
                .addInstructions(0, "const-string v0, \"$handler\"\nreturn-object v0")
            savedPlacesLogger.info("Saved Home and Work: hooked $this (lookup $lookup, $home, $work)")
        }
    }
}

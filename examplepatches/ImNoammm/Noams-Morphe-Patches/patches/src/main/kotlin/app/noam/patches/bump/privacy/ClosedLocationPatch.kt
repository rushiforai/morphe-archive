package app.noam.patches.bump.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.coreCaller
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.key
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.stringReference
import app.noam.patches.bump.shared.typeReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val HOLD = Constants.CLOSED_LOCATION
private const val LOCATION = "Landroid/location/Location;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"

@Suppress("unused")
val closedLocationPatch = bytecodePatch(
    name = "No location while closed",
    description = "Adds a switch in Noam's Patches. When it's on, Bump follows your location only while it's open, " +
        "and doesn't ask for the \"Allow all the time\" permission.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("closedLocation")

        /** Leaves a void method at once when [condition], a smali call that returns a boolean, holds. */
        fun MutableMethod.leaveWhen(condition: String) = addInstructionsWithLabels(
            0,
            """
                $condition
                move-result v0
                if-eqz v0, :noam_go_on
                return-void
            """,
            ExternalLabel("noam_go_on", getInstruction(0)),
        )

        // One object listens to the phone's location for the core: the method that starts its location service and
        // the one that stops the updates again.
        val starts = findMethods { classDef, method, code ->
            method.returnType == "V" && method.parameterTypes.isEmpty() && !classDef.type.startsWith("Lco/amo/") &&
                code.any { it.stringReference == "LocationService:start_time" }
        }.singleOrNull() ?: throw PatchException("No single start of the location updates")
        val stops = findMethods { classDef, method, code ->
            classDef.type == starts.type && method.returnType == "V" && method.parameterTypes.isEmpty() &&
                code.any { it.methodReference?.name == "removeLocationUpdates" }
        }.singleOrNull() ?: throw PatchException("No single stop of the location updates")
        mutable(starts).leaveWhen("invoke-static/range { p0 .. p0 }, $HOLD->start(Ljava/lang/Object;)Z")
        mutable(stops).addInstructions(0, "invoke-static { }, $HOLD->stop()V")
        mapOf("listen" to starts, "pause" to stops).forEach { (name, found) ->
            mutableClassDefBy(HOLD).methods.single { it.name == name }.addInstructions(
                0,
                """
                    check-cast p0, ${found.type}
                    invoke-virtual { p0 }, ${found.type}->${found.key}
                """,
            )
        }

        // Every location that reaches the core, and the two receivers Android wakes Bump with.
        val drop = "invoke-static { }, $HOLD->drop()Z"
        val toCore = coreCaller("mobile_binding_location", "on_location")
        mutable(toCore).leaveWhen(drop)
        listOf("geofence/GeofenceBroadcastReceiver", "passivelocation/PassiveLocationBroadcastReceiver").forEach { name ->
            mutableClassDefBy("Lco/amo/bindings/$name;").methods.single { it.name == "onReceive" }.leaveWhen(drop)
        }

        // The core may also ask for the last known location; its answer can be "none".
        val last = findMethods { _, method, code ->
            method.returnType == "V" && code.any { it.opcode == Opcode.CHECK_CAST && it.typeReference == starts.type } &&
                code.any { it.opcode == Opcode.CHECK_CAST && it.typeReference == LOCATION } &&
                code.none { it.methodReference?.definingClass == toCore.type }
        }.singleOrNull() ?: throw PatchException("No single answer with the last known location")
        mutable(last).apply {
            val at = code().indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.typeReference == LOCATION }
            val register = (code()[at] as OneRegisterInstruction).registerA
            addInstructions(
                at + 1,
                """
                    invoke-static/range { v$register .. v$register }, $HOLD->last($LOCATION)$LOCATION
                    move-result-object v$register
                """,
            )
        }

        // Bump reads the "all the time" permission in two places: for the core, and for its own screens.
        val reported = coreCaller("permission", "on_location_permission").type
        val forCore = findMethods { classDef, method, code ->
            classDef.type == reported && method.returnType == "I" &&
                code.any { it.stringReference == "android.permission.ACCESS_BACKGROUND_LOCATION" }
        }.singleOrNull() ?: throw PatchException("No location permission state for the core")
        val screens = findMethods { _, method, code -> method.name == "<init>" && code.any { it.stringReference == "no_share_location" } }
            .singleOrNull()?.type ?: throw PatchException("No single permission list")
        val forScreens = findMethods { classDef, method, _ ->
            classDef.type == screens && method.returnType == "Ljava/util/Set;" && method.parameterTypes.map { it.toString() } == listOf(CONTEXT)
        }.singleOrNull() ?: throw PatchException("No granted permissions in $screens")
        listOf(forCore, forScreens).forEach { found ->
            mutable(found).apply {
                val checks = code().withIndex().filter { (_, instruction) ->
                    instruction.opcode == Opcode.INVOKE_STATIC && instruction.methodReference?.let { ref ->
                        ref.returnType == "I" && ref.parameterTypes.map { it.toString() } == listOf(CONTEXT, STRING)
                    } == true
                }
                if (checks.isEmpty()) throw PatchException("No permission checks in ${found.type}")
                checks.reversed().forEach { (index, instruction) ->
                    val name = (instruction as FiveRegisterInstruction).registerD
                    // The answer has to replace the name, so no other name is left behind.
                    if ((code()[index + 1] as? OneRegisterInstruction)?.registerA != name) throw PatchException("A permission's name is used later")
                    addInstructions(
                        index,
                        """
                            invoke-static { v$name }, $HOLD->asked($STRING)$STRING
                            move-result-object v$name
                        """,
                    )
                }
            }
        }
    }
}

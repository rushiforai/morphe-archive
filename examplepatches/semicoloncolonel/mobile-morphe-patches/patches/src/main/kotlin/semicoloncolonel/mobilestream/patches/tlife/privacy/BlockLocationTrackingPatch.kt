package semicoloncolonel.mobilestream.patches.tlife.privacy

import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// T-Life 12.3.1 starts Radar after sign-in: a location update every 30
// seconds at high accuracy, every update synced to Radar's servers, tagged
// with the device ID, plus geofences and IP geolocation. Radar is never
// initialized, and every Radar call then returns at once or reports an
// error to its callback, which the app already handles.
//
// From 12.4.0 the Radar class is renamed and moved out of io.radar.sdk, so it
// is found by its public method names, which the build keeps. From 12.6.0
// those method names are obfuscated too, so the initializer is also found by
// the "Radar initialized" log line it writes, in the class that holds Radar's
// static "initialized" flag.

private val RADAR_METHODS = setOf("initialize", "autocomplete", "trackOnce")

private const val RADAR_INITIALIZED_LOG = "Radar initialized"

private fun Method.logsRadarInitialized() = implementation?.instructions?.any { instruction ->
    ((instruction as? ReferenceInstruction)?.reference as? StringReference)
        ?.string?.contains(RADAR_INITIALIZED_LOG) == true
} == true

// Part of blockAnalyticsPatch: runs only when its "locationTracking" option is on.
internal val blockLocationTrackingPatch = bytecodePatch {
    execute {
        if (!isOptionOn(blockAnalyticsPatch, "locationTracking")) return@execute
        // Radar classes that still carry their public method names (12.3.1 to 12.4.0).
        val namedRadarTypes = mutableSetOf<String>()
        val count = forEachMatchingMethod(
            { classDef ->
                val named = classDef.type == "Lio/radar/sdk/Radar;" ||
                    classDef.methods.map { it.name }.toSet().containsAll(RADAR_METHODS)
                if (named) namedRadarTypes += classDef.type
                named || classDef.staticFields.any {
                    it.name == "initialized" && it.type == "Z" && AccessFlags.STATIC.isSet(it.accessFlags)
                }
            },
            { method ->
                method.returnType == "V" && (
                    (method.name == "initialize" && method.definingClass in namedRadarTypes) ||
                        method.logsRadarInitialized()
                    )
            },
        ) { it.returnEarly("return-void") }
        if (count == 0) throw PatchException("Radar initialize not found")
    }
}

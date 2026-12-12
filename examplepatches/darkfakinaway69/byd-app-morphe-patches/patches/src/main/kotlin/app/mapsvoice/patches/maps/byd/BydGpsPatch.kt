package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.settings.addToBydSettings
import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

// BYD GPS stability. Based on fangkampanat's "BYD GPS interval" and "BYD location flicker fix"
// (github.com/fangkampanat/google-maps-automotive-patches, GPL-3.0); thanks to him for finding both problems.
//
// - GPS rate: Maps' location wrapper (the one method that calls LocationManager.requestLocationUpdates with a
//   provider, an interval, a listener and a looper) asks BydGps for the interval of every request, whichever part of
//   Maps makes it. BydGps asks at the rate the car's GPS really delivers (DiLink 3: 500 ms; other BYD head units:
//   measured), not Maps' 100 ms.
// - Location flicker: Maps' location lockout controller keeps PROVIDERS_CHANGED and MODE_CHANGED in a static set; its
//   receiver first asks BydGps, which holds a location-off broadcast back for up to 3 s.
// Anything not found fails the patch, so it never half-applies.

private const val BYD_GPS = "Lapp/mapsvoice/extension/maps/byd/BydGps;"
private const val REQUEST_UPDATES =
    "Landroid/location/LocationManager;->requestLocationUpdates(Ljava/lang/String;JFLandroid/location/LocationListener;Landroid/os/Looper;)V"
private val wrapperParameters =
    listOf("Ljava/lang/String;", "J", "Landroid/location/LocationListener;", "Landroid/os/Looper;")
private const val PROVIDERS_CHANGED = "android.location.PROVIDERS_CHANGED"
private const val MODE_CHANGED = "android.location.MODE_CHANGED"
private const val BROADCAST_RECEIVER = "Landroid/content/BroadcastReceiver;"
private val onReceiveParameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;")

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.BydGpsPatch")

@Suppress("unused")
val bydGpsPatch = patch(
    name = "BYD GPS stability",
    description = "Fixes two GPS problems of BYD head units in Google Maps Automotive: Maps asks for GPS at the rate " +
        "the car really gives it (every 500 ms on DiLink 3, measured on other BYDs) instead of every 100 ms, and " +
        "BYD's brief location off/on flips no longer flash Maps' \"Turn on location\" screen. Works with the BYD " +
        "Destroyer 05, Dolphin and Seal. Based on fangkampanat's BYD GPS interval and BYD location flicker fix.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        addToBydSettings(BYD_GPS)
        val wrapper = hookGpsRate()
        val (receiver, controller) = hookLocationFlicker()
        logger.info("BYD GPS stability: GPS rate in $wrapper; location flicker in $receiver (controller $controller)")
    }
}

// ---- GPS rate ----

private fun hookGpsRate(): String {
    val wrappers = mapsMethodsWhere { it.methodRef()?.key() == REQUEST_UPDATES }.filter { (_, m) ->
        m.returnType == "V" && !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.map(CharSequence::toString) == wrapperParameters &&
            m.implementation!!.instructions.count { it.methodRef()?.key() == REQUEST_UPDATES } == 1
    }
    val (classDef, method) = wrappers.singleOrNull()
        ?: throw PatchException("Expected one location request wrapper, found ${wrappers.map { it.first.type }}")
    // p0 this, p1 provider, p2-p3 interval.
    mutable(classDef, method).addInstructions(
        0,
        """
            invoke-static/range { p1 .. p3 }, $BYD_GPS->interval(Ljava/lang/String;J)J
            move-result-wide p2
        """,
    )
    return "${classDef.type}->${method.name}"
}

// ---- Location flicker ----

private fun hookLocationFlicker(): Pair<String, String> {
    val (controller, actions) = lockoutController()
    val receivers = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.superclass != BROADCAST_RECEIVER || !isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.filter {
            it.name == "onReceive" && it.returnType == "V" && it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == onReceiveParameters
        }.forEach { m ->
            val code = m.implementation!!.instructions
            val readsActions = code.any { i ->
                i.opcode == Opcode.SGET_OBJECT && i.fieldRef()?.let { it.definingClass == actions.definingClass && it.name == actions.name } == true
            }
            val recomputes = code.count { i ->
                i.opcode == Opcode.INVOKE_VIRTUAL && i.methodRef()?.let {
                    it.definingClass == controller && it.parameterTypes.isEmpty() && it.returnType == "V"
                } == true
            } == 1
            if (readsActions && recomputes) receivers += classDef to m
        }
    }
    val (classDef, method) = receivers.singleOrNull()
        ?: throw PatchException("Expected one location lockout receiver, found ${receivers.map { it.first.type }}")
    val first = method.implementation!!.instructions.first()
    // The receiver starts by loading the action set, writing a register it has not read: it holds the answer.
    if (first.opcode != Opcode.SGET_OBJECT) throw PatchException("${classDef.type}.onReceive starts unexpectedly")
    val answer = (first as OneRegisterInstruction).registerA
    val receiver = mutable(classDef, method)
    receiver.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0, p1, p2 }, $BYD_GPS->holdLocationOff($BROADCAST_RECEIVER${onReceiveParameters.joinToString("")})Z
            move-result v$answer
            if-eqz v$answer, :maps_handles_it
            return-void
        """,
        ExternalLabel("maps_handles_it", receiver.implementation!!.instructions[0]),
    )
    return classDef.type to controller
}

/** The class whose static initializer stores PROVIDERS_CHANGED and MODE_CHANGED (one after the other) in its field. */
private fun lockoutController(): Pair<String, FieldReference> {
    val found = mutableListOf<Pair<String, FieldReference>>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        val code = classDef.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
            ?: return@classDefForEach
        val providers = code.indexOfFirst { it.stringRef() == PROVIDERS_CHANGED }
        if (providers < 0 || code.getOrNull(providers + 1)?.stringRef() != MODE_CHANGED) return@classDefForEach
        val store = (providers + 2 until minOf(code.size, providers + 6)).firstOrNull { code[it].opcode == Opcode.SPUT_OBJECT }
            ?: return@classDefForEach
        val field = code[store].fieldRef() ?: return@classDefForEach
        if (field.definingClass == classDef.type) found += classDef.type to field
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one location lockout controller, found ${found.map { it.first }}")
}

package tw.maps

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.maps.ui.AppCompatAttachBaseContextFingerprint
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

private const val ALERTS = "Ltw/maps/SpeedCameraAlerts;"
private const val NAVIGATION_SERVICE = "Lcom/google/android/libraries/geo/navcore/service/base/NavigationService;"

/**
 * NavigationModeController.stopCurrentAndStartNewSession(mode, travelMode, options, flag): every session,
 * guided or not and whether begun on the phone or in the car, starts here. bmhn.e in 26.49.
 */
private object StartSessionFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("NavigationModeController.stopCurrentAndStartNewSession")),
)

private val speedCameraDataPatch = resourcePatch(
    description = "Adds the enforcement points for when Pamogug has not been asked yet, and where they are from.",
) {
    execute {
        for (path in listOf(
            "tw_points/official.points", "tw_points/community.points", "tw_speed_cameras/SOURCE.txt", "tw_tech_enforcement/SOURCE.txt",
            "tw_road_levels/levels.json",
        )) {
            val bytes = object {}.javaClass.getResourceAsStream("/$path")?.use { it.readBytes() }
                ?: throw PatchException("$path is missing from the patches")
            get("assets/$path", false).apply { parentFile.mkdirs() }.writeBytes(bytes)
        }
    }
}

/** Whether [type] is an enum with a constant of each of these names. */
private fun BytecodePatchContext.isEnumWith(type: String, vararg names: String): Boolean {
    val enum = classDefByOrNull(type) ?: return false
    val strings = enum.methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    } ?: return false
    return enum.superclass == "Ljava/lang/Enum;" && strings.containsAll(names.toList())
}

/**
 * Tones for Taiwan's fixed speed cameras and technology enforcement while Maps guides a car or a motorcycle: tw.maps.SpeedCameraAlerts.
 *
 * Google's own camera alerts depend on what its servers send with a route, which has none for Taiwan.
 */
@Suppress("unused")
val taiwanSpeedCamerasPatch = bytecodePatch(
    name = "Taiwan speed camera alerts",
    description = "Sounds a tone before fixed speed cameras, and another before technology enforcement such as " +
        "red light cameras, while navigating by car or motorcycle, also on Android Auto. " +
        "Each is off until turned on in Pamogug. " +
        "Data: police departments on data.gov.tw, Open Government Data License 1.0, and reports by users.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, managerSettingsAccessPatch, speedCameraDataPatch)
    execute {
        // Guidance: the start of a session, and the stop of one, which is the start's first call.
        val start = StartSessionFingerprint.method
        val types = start.parameterTypes.map(CharSequence::toString)
        if (types.size != 4 || types[3] != "Z" || !isEnumWith(types[0], "FREE_NAV", "GUIDED_NAV") ||
            !isEnumWith(types[1], "DRIVE", "TWO_WHEELER")
        ) throw PatchException("NavigationModeController starts sessions differently; Maps changed")
        fun stopIn(instruction: Any) = ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            it.definingClass == start.definingClass && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }
        val calls = start.implementation!!.instructions.withIndex().filter { stopIn(it.value) != null }
        val (stopAt, stopCall) = calls.singleOrNull()
            ?: throw PatchException("NavigationModeController no longer stops the session before; Maps changed")
        val stopName = stopIn(stopCall)!!.name
        val stop = mutableClassDefBy(start.definingClass).methods.single {
            it.name == stopName && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }
        // Up to there the method must not have reused the registers of its first two parameters.
        val first = start.implementation!!.registerCount - 5 + 1
        if (start.implementation!!.instructions.take(stopAt).any {
                it.opcode.setsRegister() && (it as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)
                    ?.registerA in first..first + 1
            }) throw PatchException("NavigationModeController overwrites its parameters; Maps changed")

        start.addInstruction(
            stopAt + 1,
            "invoke-static/range { p1 .. p2 }, $ALERTS->sessionStarted(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
        stop.addInstruction(0, "invoke-static { }, $ALERTS->sessionStopped()V")

        // Every screen of Maps, so that the points are read before the first route.
        AppCompatAttachBaseContextFingerprint.method.addInstruction(0, "invoke-static/range { p1 .. p1 }, $ALERTS->opened(Landroid/content/Context;)V")

        // The service that keeps Maps running while it navigates: a Context, and an end that cannot be missed.
        val service = mutableClassDefBy(NAVIGATION_SERVICE)
        for ((name, hook) in listOf("onCreate" to "serviceCreated", "onDestroy" to "serviceDestroyed")) {
            val method = service.methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() }
                ?: throw PatchException("NavigationService.$name not found; Maps changed")
            method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $ALERTS->$hook(Landroid/content/Context;)V")
        }
    }
}

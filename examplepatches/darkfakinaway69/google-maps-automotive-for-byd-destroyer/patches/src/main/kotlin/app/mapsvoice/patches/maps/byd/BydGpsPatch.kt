package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.arguments
import app.mapsvoice.patches.maps.callInstead
import app.mapsvoice.patches.maps.fillIn
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.mapsvoice.patches.maps.written
import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.util.logging.Logger

// BYD GPS stability: two questions Maps has for Android's LocationManager go to BydGps instead.
//
// - "Tell me the position every ... ms" (requestLocationUpdates): BydGps asks for it at the rate the car's GPS really
//   delivers (DiLink 3: 500 ms; other BYD head units: measured), not at Maps' 100 ms.
// - "Is location on?" (isLocationEnabled): BydGps does not say no before location has been off for 3 s. Maps asks it in
//   one place, the check that decides on its "Turn on location" screen, among other things that can keep Maps from working. That
//   check writes its findings into bug reports as "currentLockouts". It has no parameters, so BydGps can also run it again.
// Anything not found fails the patch, so it never half-applies.

private const val BYD_GPS = "Lapp/mapsvoice/extension/maps/byd/BydGps;"
private const val MANAGER = "Landroid/location/LocationManager;"
private const val HOW_OFTEN = "Ljava/lang/String;JFLandroid/location/LocationListener;Landroid/os/Looper;"
private const val REQUEST = "$MANAGER->requestLocationUpdates($HOW_OFTEN)V"
private const val IS_ON = "$MANAGER->isLocationEnabled()Z"
private const val FINDINGS = "  currentLockouts: "

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.BydGpsPatch")

@Suppress("unused")
val bydGpsPatch = patch(
    name = "BYD GPS stability",
    description = "Fixes two GPS problems of BYD head units in Google Maps Automotive: Maps asks for GPS at the rate " +
        "the car really gives it (every 500 ms on DiLink 3, measured on other BYDs) instead of every 100 ms, and " +
        "BYD's brief location off/on flips no longer flash Maps' \"Turn on location\" screen. Works with the BYD " +
        "Destroyer 05, Dolphin and Seal.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        addToBydSettings(BYD_GPS)
        logger.info("BYD GPS stability: positions asked in ${askAtCarsRate()}; location checked in ${bePatient()}")
    }
}

private fun askAtCarsRate(): String {
    val requests = mapsMethodsWhere { it.methodRef()?.key() == REQUEST }
    if (requests.isEmpty()) throw PatchException("Maps does not ask for positions")
    requests.forEach { (owner, method) ->
        val changed = mutable(owner, method)
        method.implementation!!.instructions.forEachIndexed { at, call ->
            if (call.methodRef()?.key() == REQUEST) {
                changed.replaceInstruction(at, callInstead(call, "$BYD_GPS->request($MANAGER$HOW_OFTEN)V"))
            }
        }
    }
    return requests.joinToString { "${it.second}" }
}

private fun bePatient(): String {
    val checker = mapsMethodsWhere { it.stringRef() == FINDINGS }.map { it.first }.singleOrNull()
        ?: throw PatchException("Maps' check for its \"Turn on location\" screen not found")
    val check = checker.methods.singleOrNull { method ->
        method.implementation?.instructions?.any { it.methodRef()?.key() == IS_ON } == true
    } ?: throw PatchException("${checker.type} does not ask in one place whether location is on")
    if (check.parameterTypes.isNotEmpty() || check.returnType != "V") throw PatchException("$check can't be run again")

    val code = check.implementation!!.instructions.toList()
    val at = code.indices.singleOrNull { code[it].methodRef()?.key() == IS_ON }
        ?: throw PatchException("$check asks more than once whether location is on")
    val manager = code[at].arguments.single()
    val self = check.implementation!!.registerCount - MethodUtil.getParameterRegisterCount(check)
    if (manager > 15 || self > 15 || code.take(at).any { it.written == self }) {
        throw PatchException("$check: unexpected registers where it asks whether location is on")
    }
    mutable(checker, check).replaceInstruction(
        at, "invoke-static { v$manager, v$self }, $BYD_GPS->locationOn(${MANAGER}Ljava/lang/Object;)Z",
    )
    fillIn(
        BYD_GPS, "lookAgain", locals = 0,
        """
            check-cast p0, ${checker.type}
            invoke-virtual { p0 }, $check
            return-void
        """,
    )
    return "$check"
}

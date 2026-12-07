package app.zaxor.patches.maps.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val LIVE_UPDATE_CTRL = "Lapp/zaxor/extension/maps/MapsLiveUpdateControl;"

private object RequestPromotedOngoingFingerprint : Fingerprint(
    strings = listOf("android.requestPromotedOngoing"),
)

/**
 * Adds a live Customization toggle to suppress Android 15/16 Live Update promoted navigation
 * notifications so Maps posts a normal ongoing notification instead.
 * Based on richomeless/x-swipe-patch (GPL-3.0), upgraded to a live runtime toggle.
 */
@Suppress("unused")
val noLiveUpdateNotificationPatch = bytecodePatch(
    name = "Disable Live Update notification",
    description = "Adds a live Customization toggle to stop Google Maps from requesting Android 15/16 promoted " +
        "Live Update notifications, keeping a standard ongoing navigation notification (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val method = RequestPromotedOngoingFingerprint.method
        val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
        val params = method.parameterTypes.map(CharSequence::toString)
        when {
            params == listOf("Z") -> {
                val argReg = if (isStatic) "p0" else "p1"
                // `setRequestPromotedOngoing(boolean requested)` — filter through our runtime switch.
                method.addInstructions(
                    0,
                    """
                        invoke-static/range { $argReg .. $argReg }, $LIVE_UPDATE_CTRL->filterPromotedOngoing(Z)Z
                        move-result $argReg
                    """,
                )
            }
            params.isEmpty() -> {
                val earlyReturn = when {
                    method.returnType == "V" -> "return-void"
                    method.returnType.startsWith("L") && !isStatic -> "return-object p0"
                    else -> throw PatchException("Unexpected return type ${method.returnType} (static=$isStatic) for requestPromotedOngoing")
                }
                val paramRegs = if (isStatic) 0 else 1
                if ((method.implementation?.registerCount ?: 0) <= paramRegs) {
                    throw PatchException("requestPromotedOngoing method has no local scratch register")
                }
                method.addInstructionsWithLabels(
                    0,
                    """
                        const/4 v0, 0x1
                        invoke-static { v0 }, $LIVE_UPDATE_CTRL->filterPromotedOngoing(Z)Z
                        move-result v0
                        if-nez v0, :proceed
                        $earlyReturn
                    """,
                    ExternalLabel("proceed", method.getInstruction(0)),
                )
            }
            else -> throw PatchException("Unexpected parameters $params on android.requestPromotedOngoing setter")
        }
        markZaxorPatched("noLiveUpdatePatched")
    }
}

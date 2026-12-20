package app.woyken.patches.dialer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Makes the built-in call recorder available regardless of the SIM/network country and
 * the server-side geofence list.
 *
 * Two independent checks gate recording on Phone by Google 250:
 *  - `CanRecord` decides whether the in-call Record button is usable. Its single no-arg
 *    boolean method logs "Call recording is disabled in the current country" when it
 *    rejects the device.
 *  - `FermatGeofence` decides whether the Call recording settings screen offers the
 *    feature. Its suspend method logs "Device sim country not among supported devices"
 *    when the current country is not in the server-supplied list. The settings state
 *    flow stores that result and shows "Call recording isn't available in your location".
 *
 * Both classes are R8-obfuscated, so they are found by stable log/string literals and
 * their methods by signature. If a future version changes either, the patch fails with
 * a descriptive error instead of silently doing nothing.
 *
 * The in-call half follows the approach of arandomhooman/hoomans-morphe-patches.
 */
@Suppress("unused")
val enableCallRecording = bytecodePatch(
    name = "Enable call recording",
    description = "Bypasses Phone by Google's country and location gates so the built-in " +
        "call recorder is offered and usable in any location. This does not upload " +
        "recordings anywhere; they stay on the device. Recording calls is regulated in " +
        "many places, so check what is allowed where you live before using it.",
    default = true,
) {
    compatibleWith(GOOGLE_PHONE)

    execute {
        enableInCallRecording()
        enableSettingsLocationGate()
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.enableInCallRecording() {
    val canRecordClass = classDefByStrings("Call recording is disabled in the current country")
        .singleOrNull()
        ?: throw PatchException(
            "Google Phone: CanRecord class not found or ambiguous. " +
                "The call-recording country check may have changed.",
        )
    val canRecord = mutableClassDefBy(canRecordClass)

    val availability = canRecord.methods.filter { method ->
        method.returnType == "Z" && method.parameterTypes.isEmpty()
    }
    if (availability.size != 1) {
        throw PatchException(
            "Google Phone: expected one no-arg boolean method on CanRecord, found " +
                "${availability.size}. Re-derive the fingerprint.",
        )
    }

    availability.single().addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )
}

private fun app.morphe.patcher.patch.BytecodePatchContext.enableSettingsLocationGate() {
    val geofenceClass = classDefByStrings(
        "Device sim country not among supported devices. Supported countries: %s",
    ).singleOrNull()
        ?: throw PatchException(
            "Google Phone: FermatGeofence class not found or ambiguous. " +
                "The call-recording location check may have changed.",
        )
    val geofence = mutableClassDefBy(geofenceClass)

    val check = geofence.methods.filter { method ->
        method.returnType == "Ljava/lang/Object;" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes.first() == "Ljava/util/List;"
    }
    if (check.size != 1) {
        throw PatchException(
            "Google Phone: expected one suspend geofence check method, found ${check.size}. " +
                "Re-derive the fingerprint.",
        )
    }

    check.single().addInstructions(
        0,
        """
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            return-object v0
        """,
    )
}

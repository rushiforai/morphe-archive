package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.captions.locketCaptionSheetShortcutsPatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// Receives the current location for the weather/location overlays.
private object CurrentLocationConsumerFingerprint : Fingerprint(
    definingClass = "Lix;",
    name = "accept",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
)

// The location fetch itself; falls back to the last known location.
private object LocationFetchFingerprint : Fingerprint(
    definingClass = "Lpd;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

private const val SPOOFS = "Lme/toidicakhia/extension/locket/spoof/LocketSpoofs;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketLocationSpoofPatch = patch(
    name = "Spoof location (weather)",
    description = "Reports custom coordinates to the weather/location overlays, so weather " +
        "and place names show for the spoofed location. Set coordinates in Locket Extra.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCaptionSheetShortcutsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markLocationSpoofPatchApplied()V")
        }

        CurrentLocationConsumerFingerprint.matchSingle().method.addInstruction(
            0, "invoke-static {p1}, $SPOOFS->spoofLocation(Ljava/lang/Object;)V",
        )

        LocationFetchFingerprint.matchSingle().method.apply {
            val body = implementation!!.instructions.toList()
            val lastKnown = body.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("LocationManager;->getLastKnownLocation(") == true
            }
            val register = (body.getOrNull(lastKnown + 1) as? OneRegisterInstruction)?.registerA
            if (lastKnown < 0 || register == null) {
                throw PatchException("Last known location lookup not found.")
            }
            addInstruction(
                lastKnown + 2,
                "invoke-static/range {v$register .. v$register}, $SPOOFS->spoofLocation(Ljava/lang/Object;)V",
            )
        }
    }
}

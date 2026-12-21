package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.captions.locketCaptionSheetShortcutsPatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// LocationManagerCompat.getCurrentLocation bridge used by the app's
// location fetch (weather/location overlays).
private object CurrentLocationFingerprint : Fingerprint(
    definingClass = "Lw4;",
    name = "s",
    parameters = listOf(
        "Landroid/location/LocationManager;",
        "Ljava/lang/String;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Lix;",
    ),
    returnType = "V",
)

private const val SPOOFS = "Lme/toidicakhia/extension/locket/spoof/LocketSpoofs;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketLocationSpoofPatch = bytecodePatch(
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

        CurrentLocationFingerprint.matchSingle().method.apply {
            if (!AccessFlags.STATIC.isSet(accessFlags)) {
                throw PatchException("CurrentLocation target method must be static.")
            }
            val consumerType = parameters[4].type
            addInstructions(
                0,
                """
                    invoke-static/range {p4 .. p4}, $SPOOFS->wrapLocationConsumer(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p4
                    check-cast p4, $consumerType
                """.trimIndent(),
            )
        }
    }
}

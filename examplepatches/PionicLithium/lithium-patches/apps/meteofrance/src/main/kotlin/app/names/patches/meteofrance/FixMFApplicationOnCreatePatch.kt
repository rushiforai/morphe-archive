package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

/**
 * Météo-France 8.8.0's MFApplication.onCreate() delegates Application.onCreate()
 * through a static reflective Method holder. After PairIP removal, that Method
 * field is null and Method.invoke() crashes during Application creation.
 *
 * The original reflective target is represented by a synthetic method in
 * MFApplication which only invokes the superclass implementation. Replace
 * the reflective delegation with that equivalent direct superclass call.
 */
private object MFApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/app/MFApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/google/android/material/materialswitch/GQe/LSvOLMyLQ;",
            name = "VTbjkBdbWoMCQOE",
            type = "Ljava/lang/reflect/Method;",
        ),
        methodCall(
            definingClass = "Ljava/lang/reflect/Method;",
            name = "invoke",
            parameters = listOf("Ljava/lang/Object;", "[Ljava/lang/Object;"),
            returnType = "Ljava/lang/Object;",
        ),
    ),
)

@Suppress("unused")
val fixMeteoFranceApplicationOnCreatePatch = patch(
    name = "Fix Météo-France application startup",
    description = "Replaces MFApplication's broken reflective superclass onCreate delegation after PairIP removal (8.8.0 only).",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Météo-France",
            packageName = "fr.meteo",
            targets = listOf(AppTarget(version = "8.8.0")),
        ),
    )
    execute {
        val match = MFApplicationOnCreateFingerprint.match()
        val method = match.method
        val instructionCount = method.implementation?.instructions?.size
            ?: error("MFApplication.onCreate() has no implementation")

        // Drop the array construction, null Method lookup and reflective invoke.
        // This method's original target only called Application.onCreate().
        method.removeInstructions(0, instructionCount)
        method.addInstructions(
            0,
            """
                invoke-super {p0}, Landroid/app/Application;->onCreate()V
                return-void
            """.trimIndent(),
        )
    }
}

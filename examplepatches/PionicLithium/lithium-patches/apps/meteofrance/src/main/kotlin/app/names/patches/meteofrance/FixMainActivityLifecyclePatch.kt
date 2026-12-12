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
 * Météo-France 8.8.0 routes MainActivity's superclass lifecycle calls through
 * reflective Method fields. After PairIP removal, those fields can be null.
 *
 * The class already contains synthetic bridge methods which perform the
 * corresponding invoke-super calls. Call those bridges directly instead of
 * dereferencing the reflective Method holders.
 */
private object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/app/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/google/android/gms/base/yEf/aihjHlQhen;",
            name = "dxLaUBYzZtOoXd",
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

private object MainActivityOnPauseFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/app/MainActivity;",
    name = "onPause",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/google/android/datatransport/wr/SxrLacYIznj;",
            name = "GMvTOsAYaVuH",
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

private object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/app/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Landroidx/core/app/dHrx/ceuXoupfBZ;",
            name = "gsgffO",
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

private fun replaceLifecycleBody(fingerprint: Fingerprint, replacement: String) {
    val method = fingerprint.match().method
    val instructionCount = method.implementation?.instructions?.size
        ?: error("Matched lifecycle method has no implementation")

    method.removeInstructions(0, instructionCount)
    method.addInstructions(0, replacement.trimIndent())
}

@Suppress("unused")
val fixMeteoFranceMainActivityLifecyclePatch = patch(
    name = "Fix Météo-France MainActivity lifecycle",
    description = "Replaces broken reflective superclass lifecycle calls with existing synthetic bridges (8.8.0 only).",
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
        replaceLifecycleBody(
            MainActivityOnCreateFingerprint,
            """
                invoke-static {p0, p1}, Lfr/meteo/app/MainActivity;->onCreate${'$'}lHmJETvg(Landroidx/fragment/app/t;Landroid/os/Bundle;)V
                return-void
            """,
        )

        replaceLifecycleBody(
            MainActivityOnPauseFingerprint,
            """
                invoke-static {p0}, Lfr/meteo/app/MainActivity;->onPause${'$'}5w9A5x8o(Landroidx/fragment/app/t;)V
                return-void
            """,
        )

        replaceLifecycleBody(
            MainActivityOnResumeFingerprint,
            """
                invoke-static {p0}, Lfr/meteo/app/MainActivity;->onResume${'$'}Gn40x0Vk(Landroidx/fragment/app/t;)V
                return-void
            """,
        )
    }
}

package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch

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
)

private object MainActivityOnPauseFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/app/MainActivity;",
    name = "onPause",
    returnType = "V",
    parameters = emptyList(),
)

private object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/app/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

private fun replaceLifecycleBody(fingerprint: Fingerprint, replacement: String) {
    val method = fingerprint.match().method
    method.checkLifecycleStub()
    val instructionCount = method.implementation?.instructions?.size
        ?: error("Matched lifecycle method has no implementation")

    method.removeInstructions(0, instructionCount)
    method.addInstructions(0, replacement.trimIndent())
}

@Suppress("unused")
val fixMeteoFranceMainActivityLifecyclePatch = patch(
    name = "Fix Météo-France MainActivity lifecycle",
    description = "Restores Compose startup and missing strings for consent, navigation, forecasts and browser links.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        restoreAppStrings()

        // jj3 case 1 invokes MainActivity.F, the outer composition. Case 0
        // is the nested content. Use a stable key for the root Compose lambda.
        replaceLifecycleBody(
            MainActivityOnCreateFingerprint,
            """
                invoke-static {p0, p1}, Lfr/meteo/app/MainActivity;->onCreate${'$'}lHmJETvg(Landroidx/fragment/app/t;Landroid/os/Bundle;)V
                invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
                move-result-object v0
                invoke-static {v0}, Lnc2;->T(Ljava/lang/Object;)Lwe4;
                move-result-object v0
                iput-object v0, p0, Lfr/meteo/app/MainActivity;->intentState:Lyv3;
                new-instance v0, Ljj3;
                const/4 v1, 0x1
                invoke-direct {v0, p0, p1, v1}, Ljj3;-><init>(Lfr/meteo/app/MainActivity;Landroid/os/Bundle;B)V
                new-instance v2, Ltj0;
                const v3, 0x4d464150
                invoke-direct {v2, v1, v3, v0}, Ltj0;-><init>(ZILjava/lang/Object;)V
                invoke-static {p0, v2}, Lti0;->a(Lsi0;Ltj0;)V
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

package app.whm.onboarding

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.whm.shared.Constants.COMPATIBILITY_WHM

/**
 * `nl.deckeron.apps.innerfire.WhmApplication.onCreate` ne fait qu'appeler `super`.
 * On y branche `WhmExtension.onAppCreate` pour écrire les préférences d'onboarding avant
 * l'initialisation de Flutter.
 */
object WhmApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lnl/deckeron/apps/innerfire/WhmApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList()
)

@Suppress("unused")
val skipOnboardingPatch = patch(
    name = "Skip onboarding",
    description = "Marque l'introduction sécurité, les demandes Health Connect et les " +
        "notifications comme déjà faites, pour ne plus les revoir à chaque installation.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WHM)

    extendWith("extensions/extension.mpe")

    execute {
        WhmApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, Lapp/whm/extension/WhmExtension;->onAppCreate(Landroid/content/Context;)V
            """
        )
    }
}

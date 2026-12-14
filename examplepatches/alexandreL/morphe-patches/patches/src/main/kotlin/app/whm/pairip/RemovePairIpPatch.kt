package app.whm.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.whm.shared.Constants.COMPATIBILITY_WHM

/**
 * PairIP (`com.pairip.application.Application`) vérifie la licence Play au démarrage de
 * chaque process : si l'APK n'a pas été installé par le Play Store (donc toute version
 * re-signée), `LicenseClient` affiche `LicenseActivity` puis tue le process.
 *
 * L'application réelle est `nl.deckeron.apps.innerfire.WhmApplication` ; la classe PairIP
 * ne fait que l'étendre et appeler `LicenseClient.checkLicense(context)` dans
 * `attachBaseContext`. On remplace ce corps par un simple appel à `super`, ce qui conserve
 * tout le reste de l'initialisation Android.
 *
 * Ici PairIP est Java pur (aucune lib native, aucun VMRunner dans les splits), donc ce
 * contournement suffit. `LicenseActivity` reste déclarée mais n'est plus jamais atteinte.
 */
object PairIpAttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "checkLicense"
        )
    )
)

@Suppress("unused")
val removePairIpPatch = patch(
    name = "Remove PairIP license check",
    description = "Désactive le contrôle de licence PairIP qui ferme l'application " +
        "lorsqu'elle n'est pas installée par le Play Store."
) {
    compatibleWith(COMPATIBILITY_WHM)

    execute {
        // On garde l'appel à la vraie Application (WhmApplication) mais on saute checkLicense().
        PairIpAttachBaseContextFingerprint.method.addInstructions(
            0,
            """
                invoke-super {p0, p1}, Lnl/deckeron/apps/innerfire/WhmApplication;->attachBaseContext(Landroid/content/Context;)V
                return-void
            """
        )
    }
}

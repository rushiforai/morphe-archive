package app.yair.patches.mysudo.account

import app.morphe.patcher.Fingerprint
import app.yair.patches.mysudo.shared.EXTENSION

/** The app has three versions of its first screen and picks one per phone. */
internal class FirstScreen(version: Int) {
    private val type = "Lcom/anonyome/mysudo/features/onboarding/v$version/LandingV${version}Fragment;"

    /** The name of this screen's way to the QR code screen, in the app's resources. */
    val toQrCode = "action_landingV${version}Fragment_to_importFragment"

    val onCreateView = object : Fingerprint(
        definingClass = type,
        name = "onCreateView",
        returnType = "Landroid/view/View;",
    ) {}
}

internal val FIRST_SCREENS = listOf(3, 4, 5).map { FirstScreen(it) }

/** The original "I already use a MySudo product" button. It has the app's code for opening the QR code screen. */
internal object ImportButtonFingerprint : Fingerprint(
    definingClass = "Lcom/anonyome/mysudo/features/onboarding/v5/c;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
)

/** Our own guide's empty method that the code above is put into. */
internal object GuideNavigateFingerprint : Fingerprint(
    definingClass = "$EXTENSION/WelcomeGuide;",
    name = "navigate",
)

private const val IMPORT = "Lcom/anonyome/mysudo/applicationkit/ui/view/backup/backupimport"

/** The QR code screen itself. */
internal object QrScreenCreatedFingerprint : Fingerprint(
    definingClass = "$IMPORT/ImportFragment;",
    name = "onViewCreated",
)

internal object QrScreenClosedFingerprint : Fingerprint(
    definingClass = "$IMPORT/ImportFragment;",
    name = "onDetach",
)

/** The connection to the server: a new code is ready, the code stopped working, the code was scanned. */
internal object CodeReadyFingerprint : Fingerprint(
    definingClass = "$IMPORT/b;",
    name = "Q",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object CodeLostFingerprint : Fingerprint(
    definingClass = "$IMPORT/b;",
    name = "J0",
    returnType = "V",
    parameters = listOf(),
)

internal object CodeScannedFingerprint : Fingerprint(
    definingClass = "$IMPORT/b;",
    name = "x2",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "[B"),
)

/** Shows "Success!" and restarts the app. */
internal object ImportFinishedFingerprint : Fingerprint(
    definingClass = "$IMPORT/d;",
    name = "b",
    returnType = "V",
    parameters = listOf(),
)

/** Shows "Import failed". */
internal object ImportFailedFingerprint : Fingerprint(
    definingClass = "$IMPORT/d;",
    name = "c",
    returnType = "V",
    parameters = listOf(),
)

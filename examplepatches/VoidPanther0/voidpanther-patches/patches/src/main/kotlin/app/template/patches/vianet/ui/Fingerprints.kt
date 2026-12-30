package app.template.patches.vianet.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * Play Core update listener (`Lf8/a;->h(Ljava/lang/Object;)V`). The class and
 * method name are R8-obfuscated; the InAppUpdateManager log literals and the
 * single-Object parameter pin the callback.
 */
object InAppUpdateBypassFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        "InAppUpdateManager ",
        "InAppUpdateManager Update available",
        "onUpdateNotAvailable",
    ),
)

/*
 * SplashScreenActivity.onActivityResult cancel branch: the log literal is followed
 * by the `r:Z` finishAffinity flag read.
 */
object SplashUpdateCancelResultFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/ui/SplashScreenActivity;",
    name = "onActivityResult",
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
    filters = listOf(
        string("InAppUpdateManager Update flow cancelled!"),
        fieldAccess(
            definingClass = "Lcom/app/vianet/ui/SplashScreenActivity;",
            name = "r",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
)

/*
 * SplashScreenActivity.onActivityResult failure branch: the log literal is followed
 * by the `r:Z` finishAffinity flag read.
 */
object SplashUpdateFailedResultFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/ui/SplashScreenActivity;",
    name = "onActivityResult",
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
    filters = listOf(
        string("InAppUpdateManager Update flow failed!"),
        fieldAccess(
            definingClass = "Lcom/app/vianet/ui/SplashScreenActivity;",
            name = "r",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
)

/*
 * MainScreenActivity.onCreate redirects to LoginActivity when the token expired.
 * The log tag string and the Context.startActivity call pin the launch instruction.
 */
object MainScreenTokenExpiredRedirectFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/ui/MainScreenActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("messageAfterTokenExpired"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "startActivity",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "V",
        ),
    ),
)

/*
 * SplashScreenActivity.k maps the `target_page` extra to a destination class name
 * via the Kotlin equality helper. The ordered filters pin the Notification match.
 */
object SplashTargetRoutingFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/ui/SplashScreenActivity;",
    name = "k",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
    filters = listOf(
        string("target_page"),
        string("Notification"),
        methodCall(
            definingClass = "Lih/k;",
            name = "a",
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "Z",
        ),
    ),
)

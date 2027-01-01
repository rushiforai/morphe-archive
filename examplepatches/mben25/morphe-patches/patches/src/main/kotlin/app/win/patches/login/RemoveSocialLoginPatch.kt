package app.win.patches.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.win.patches.shared.Constants.COMPATIBILITY_WIN
import app.win.patches.shared.Constants.EXTENSION
import app.win.patches.shared.resource.androidManifest
import app.win.patches.shared.resource.removeActivity
import app.win.patches.shared.resource.removeMetaData
import app.win.patches.shared.resource.removeProvider
import app.win.patches.shared.resource.removeQueriesPackage
import app.win.patches.shared.resource.removeReceiver
import app.win.patches.shared.resource.removeService
import org.w3c.dom.Element

// ── Facebook + Google sign-in in WIN 3.2.1 ───────────────────────────────────
//
// Facebook: the SDK only starts through its FacebookInitProvider. Without it, anything that
// reaches `LoginManager.getInstance()` (registerCallback on the login/register screens, logOut
// on every sign-out) would throw "SDK not initialized", so LoginManager becomes an inert shell.
// The app also borrows `FacebookSdk.getApplicationContext()` to read ANDROID_ID in getDeviceID.
//
// Google: the buttons are gated by Remote Config (GoogleSignInOrder / googleSignIn flags) and
// the profile "link account" rows by ProfileSocial; all read false. SignInHubActivity is only
// started from those buttons.

private class GetterFingerprint(definingClass: String, name: String) : Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = "Z",
    parameters = listOf(),
)

private val SIGN_IN_FLAGS = listOf(
    "Lma/inwi/noor/core/model/remoteconfig/RemoteConfig;" to "getGoogleSignInEnabled",
    "Lma/inwi/noor/core/model/remoteconfig/RemoteConfig;" to "getFacebookSignInEnabled",
    "Lma/inwi/noor/core/database/model/RemoteConfigEntity;" to "getGoogleSignInOrderEnabled",
    "Lma/inwi/noor/core/database/model/RemoteConfigEntity;" to "getFacebookSignInEnabled",
    "Lma/inwi/noor/domain/entity/remoteConfig/GoogleSignInOrder;" to "getEnabled",
    "Lma/inwi/noor/data/model/profile/ProfileSocial;" to "getShouldShowGoogleLink",
    "Lma/inwi/noor/data/model/profile/ProfileSocial;" to "getShouldShowFacebookLink",
)

private const val LOGIN_MANAGER = "Lcom/facebook/login/LoginManager;"

private object LoginManagerConstructorFingerprint : Fingerprint(
    definingClass = LOGIN_MANAGER,
    name = "<init>",
    parameters = listOf(),
)

private class LoginManagerMethodFingerprint(name: String, parameters: List<String>) : Fingerprint(
    definingClass = LOGIN_MANAGER,
    name = name,
    returnType = "V",
    parameters = parameters,
)

/** Every LoginManager entry point the app calls. */
private val LOGIN_MANAGER_CALLS = listOf(
    "logOut" to listOf(),
    "registerCallback" to listOf("Lcom/facebook/CallbackManager;", "Lcom/facebook/FacebookCallback;"),
    "logInWithReadPermissions" to listOf("Landroid/app/Activity;", "Ljava/util/Collection;"),
    "logInWithReadPermissions" to listOf("Landroidx/fragment/app/Fragment;", "Ljava/util/Collection;"),
)

private object GetDeviceIdFingerprint : Fingerprint(
    definingClass = "Lma/inwi/noor/util/DeviceExtensionsKt;",
    name = "getDeviceID",
    returnType = "Ljava/lang/String;",
    filters = listOf(methodCall(smali = "Lcom/facebook/FacebookSdk;->getApplicationContext()Landroid/content/Context;")),
)

/** The social button row's first button, per layout (v2 screens are the live ones). */
private val SOCIAL_LAYOUTS = listOf("layout", "layout-ar").flatMap { dir ->
    listOf(
        "res/$dir/fragment_login_v2.xml" to "@id/loginFacebookButton",
        "res/$dir/fragment_register_v2.xml" to "@id/registerFacebookButton",
    )
}

private val removeSocialLoginResourcePatch = resourcePatch {
    execute {
        androidManifest {
            removeProvider("com\\.facebook\\..*")
            removeActivity("com\\.facebook\\..*", "com\\.google\\.android\\.gms\\.auth\\.api\\.signin\\..*")
            removeReceiver("com\\.facebook\\..*")
            removeService("com\\.google\\.android\\.gms\\.auth\\.api\\.signin\\..*")
            removeMetaData("com\\.facebook\\.sdk\\.ApplicationId", "com\\.facebook\\.sdk\\.ClientToken")
            removeQueriesPackage("com\\.facebook\\..*")
        }

        // Hide the Facebook/Google row and the "or" divider under it.
        SOCIAL_LAYOUTS.forEach { (path, buttonId) ->
            document(path).use { doc ->
                val all = doc.getElementsByTagName("*")
                val button = (0 until all.length).map { all.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:id") == buttonId }
                    ?: throw PatchException("$buttonId not found in $path")
                val row = button.parentNode as Element
                row.setAttribute("android:visibility", "gone")

                var next = row.nextSibling
                while (next != null && next !is Element) next = next.nextSibling
                if (next is Element && next.getElementsByTagName("TextView").let { texts ->
                        (0 until texts.length).any { (texts.item(it) as Element).getAttribute("android:text") == "@string/or" }
                    }
                ) {
                    next.setAttribute("android:visibility", "gone")
                }
            }
        }
    }
}

@Suppress("unused")
val removeSocialLoginPatch = bytecodePatch(
    name = "Remove Social Login",
    description = "Removes Facebook and Google sign-in: hides their buttons on the login, register " +
        "and profile screens and strips the Facebook SDK and Google Sign-In components. Email login " +
        "keeps working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WIN)

    dependsOn(removeSocialLoginResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        SIGN_IN_FLAGS.forEach { (definingClass, name) ->
            GetterFingerprint(definingClass, name).method.addInstructions(
                0,
                """
                    const/4 p0, 0x0
                    return p0
                """,
            )
        }

        // Keep Object.<init> (index 0), skip the rest: its next call is Validate.sdkInitialized().
        LoginManagerConstructorFingerprint.method.addInstruction(1, "return-void")
        LOGIN_MANAGER_CALLS.forEach { (name, parameters) ->
            LoginManagerMethodFingerprint(name, parameters).method.addInstruction(0, "return-void")
        }

        GetDeviceIdFingerprint.let { fingerprint ->
            fingerprint.method.replaceInstruction(
                fingerprint.instructionMatches.first().index,
                "invoke-static {}, $EXTENSION->context()Landroid/content/Context;",
            )
        }
    }
}

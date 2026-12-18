package hooman.morphe.patches.swiftkey.login

import app.morphe.patcher.Fingerprint

// 9.13.19.3 inlines the cloud-prompt helper into LauncherActivity.onCreate.
// Match all three preference keys before modifying just the two automatic prompt decisions.
internal object CloudSignInPromptFingerprint : Fingerprint(
    definingClass = "Lcom/touchtype/LauncherActivity;",
    name = "onCreate",
    returnType = "V",
    strings = listOf(
        "onboarding_cloud_sign_in_enabled",
        "onboarding_cloud_sign_in_shown",
        "onboarding_onetime_bypass",
    ),
    parameters = listOf("Landroid/os/Bundle;"),
)

// The MSAL browser pre-flight is inlined into an R8-merged Room coroutine
// lambda (room/d2 in 9.13.19.3, room/a1 in 9.13.21.4). The log string is the
// stable anchor; the failure-descriptor type is derived in the patch itself.
internal object MsalBrowserPreflightFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    strings = listOf(
        "MSAL browser selector threw; blocking sign-in",
    ),
    parameters = listOf("Ljava/lang/Object;"),
)

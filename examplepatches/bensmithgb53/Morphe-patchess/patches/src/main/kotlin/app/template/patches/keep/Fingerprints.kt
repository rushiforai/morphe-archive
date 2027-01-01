package app.template.patches.keep

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object GoogleSignatureVerifierVerifyFingerprint : Fingerprint(
    definingClass = "Lkjc;",
    name = "d",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
    filters = listOf(
        string("com.android.vending")
    )
)

internal object GooglePlayServicesAvailableFingerprint : Fingerprint(
    definingClass = "Lkjb;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        string("GooglePlayServicesUtil")
    )
)

internal object BrowseActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/keep/ui/activities/BrowseActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object RequestGoogleAccountsAccessFingerprint : Fingerprint(
    definingClass = "Lhin;",
    name = "e",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("Failed to request Google accounts access"),
        string("requestGoogleAccountsAccess")
    )
)

internal object EditorToolbarInitFingerprint : Fingerprint(
    definingClass = "Ljoc;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ldyc;"),
    filters = listOf(
        literal(0x7f0a0260L), // id/editor_toolbar
        literal(0x7f0a008dL)  // id/app_bar
    )
)

internal object EditorViewSetupFingerprint : Fingerprint(
    definingClass = "Ljln;",
    returnType = "Landroid/view/View;",
    filters = listOf(
        string("args.EditorNavigationRequest"),
        literal(0x7f0a01f8L) // id/docked_toolbar
    )
)

internal object EditorFindInNoteModeFingerprint : Fingerprint(
    definingClass = "Ljln;",
    name = "az",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("Find in note bar view is null after inflation attempt.")
    )
)

package app.template.patches.quickrename

import app.morphe.patcher.Fingerprint

/*
 * Quick Rename 7.3 (73) fingerprints.
 *
 * App layout (RE of the APKCube bundle, 2026-12-01, issue #68):
 *   - Pairip LICENSE-CHECK tier only: NO SignatureCheck, NO VMRunner, NO
 *     StartupLauncher, NO VM blobs, NO libpairipcore.so. The single Java
 *     trigger is com.pairip.application.Application.attachBaseContext
 *     (LicenseContentProvider is NOT in the manifest). The pairip SDK
 *     build is identical to the one in Lightroom 12.0.11 (same License
 *     Activity anatomy, same r8 lambda names).
 *   - The Pro entitlement decision lives in the r8 class `Luc0;` (its `f`
 *     state machine reads the DataStore Preferences): Pro ==
 *     ("pro_owned" == TRUE) || ("reviewer_pro" == TRUE), keys on `Ly56;`
 *     (theme_mode/is_pro/pro_owned/reviewer_pro/pro_debug_override/
 *     free_rename_count). `is_pro` is only ever WRITTEN (migration in
 *     `dn`), never read — the boolean emitted by the uc0.f
 *     pro_owned/reviewer_pro state IS the isPro flow feeding
 *     RenamePickUiState.isPro (`Lg83;->g:Z`).
 */

/* ---- Pairip license-check surface (identical to the Lightroom 12.0.11 set) ---- */

internal val PairipCheckLicense = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/content/Context;") },
)

internal val PairipInitializeLicenseCheck = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipExitAction = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient\$1;",
    name = "run",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipScheduleAppShutdown = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipLicenseActivityExitApp = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "exitApp",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipLicenseActivityCloseAllTasks = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "closeAllTasks",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipLicenseActivityOnStart = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "onStart",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipStartPaywallActivity = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/app/PendingIntent;") },
)

internal val PairipStartErrorDialogActivity = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipCheckLicenseInternal = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicenseInternal",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/os/IBinder;") },
)

internal val PairipProcessResponse = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("I", "Landroid/os/Bundle;") },
)

internal val PairipBindToLicensingService = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Z") },
)

internal val PairipInitiateFreshConnection = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Z") },
)

internal val PairipReportSuccessfulLicenseCheck = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "reportSuccessfulLicenseCheck",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/os/IBinder;") },
)

internal val PairipScheduleRepeatedLicenseCheck = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleRepeatedLicenseCheck",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Lcom/pairip/licensecheck/RepeatedCheckMetadata;") },
)

internal val PairipStopTrial = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "stopTrial",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/content/Context;") },
)

internal val PairipHandleTrialEnd = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleTrialEnd",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipHandleError = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleError",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Lcom/pairip/licensecheck/LicenseCheckException;") },
)

internal val PairipPaywallLambda = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "lambda\$startPaywallActivity\$0",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/app/PendingIntent;") },
)

internal val PairipErrorDialogLambda = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "lambda\$startErrorDialogActivity\$0",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipVerifyLicenseListener = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient\$2;",
    name = "verifyLicense",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("I", "Landroid/os/Bundle;") },
)

internal val PairipTrialClientStopTrial = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/TrialClient;",
    name = "stopTrial",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/content/Context;") },
)

internal val PairipValidateResponse = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseResponseHelper;",
    name = "validateResponse",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/os/Bundle;", "Ljava/lang/String;") },
)

internal val PairipShowPaywallAndCloseApp = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "showPaywallAndCloseApp",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipPaywallSendLambda = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "lambda\$showPaywallAndCloseApp\$0",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/app/PendingIntent;") },
)

internal val PairipShowErrorDialog = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "showErrorDialog",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipErrorDialogBuilderLambda = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "lambda\$showErrorDialog\$0",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal val PairipErrorDialogButtonLambda = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "lambda\$showErrorDialog\$1",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Landroid/content/DialogInterface;", "I") },
)

internal val PairipLogAndShowErrorDialogMsg = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "logAndShowErrorDialog",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Ljava/lang/String;") },
)

internal val PairipLogAndShowErrorDialogEx = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "logAndShowErrorDialog",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/Exception;") },
)

internal val PairipLicenseActivityCloseApp = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "closeApp",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

/* ---- Pro entitlement ---- */

/**
 * `uc0.f(Object, x80)` — the r8-merged DataStore reader state machine; one
 * packed-switch state reads Preferences["pro_owned"] then Preferences
 * ["reviewer_pro"] and emits their OR as a Boolean — that Boolean IS the
 * isPro flow consumed by the rename UI state (RenamePickUiState.isPro).
 * The Pro-unlock patch NOPs the second branch's `if-eqz` so the state
 * ALWAYS falls through to the true path.
 */
internal val ProEntitlementReader = Fingerprint(
    definingClass = "Luc0;",
    name = "f",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ -> method.parameterTypes == listOf("Ljava/lang/Object;", "Lx80;") },
)

/** Sanity anchor: the Preferences key field for "reviewer_pro" on `y56` (patch-time existence check). */
internal val ProPrefsHolder = Fingerprint(
    definingClass = "Ly56;",
    name = "<clinit>",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

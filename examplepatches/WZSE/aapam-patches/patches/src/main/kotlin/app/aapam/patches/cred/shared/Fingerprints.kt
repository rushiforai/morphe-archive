package app.aapam.patches.cred.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object MinkasuRootCheckFingerprint : Fingerprint(
    strings = listOf(
        "com.topjohnwu.magisk",
        "com.noshufou.android.su",
    ),
    custom = { _, classDef -> classDef.type.startsWith("Lminkasu2fa/") },
)

internal object WibmoInstalledAppsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/PackageManager;",
            name = "getInstalledApplications",
        ),
    ),
    custom = { _, classDef -> classDef.type.startsWith("Lcom/wibmo/threeds2/") },
)

internal object TapAndPayFragmentFactoryFingerprint : Fingerprint(
    returnType = "Landroidx/fragment/app/Fragment;",
    parameters = listOf("Lcom/dreamplug/tap/base/wrapper/ui/TnpFragmentParams;"),
)

internal object CardSecurityCoroutineFingerprint : Fingerprint(
    filters = listOf(
        string("ANDROID_SECURITY_ROOT_HOOK_EXIT"),
    ),
)

internal object AppInitActivityValidationFingerprint : Fingerprint(
    filters = listOf(
        string("validate_app_init_activity"),
    ),
)

internal object DexGuardSecurityResultToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string(", isApkTampered="),
    ),
)

internal object CredVisaSdkGetInstanceFingerprint : Fingerprint(
    filters = listOf(
        string("[CredVisaSDK] getInstance: invoked | isDeviceSecure="),
    ),
)

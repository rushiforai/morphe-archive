package app.template.patches.quickiptv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object HealthManagerBackgroundScanFingerprint : Fingerprint(
    definingClass = "Lx30;",
    name = "f",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lwc3;", "Lu14;", "Lu14;", "Lu14;", "Lu30;", "Lbh0;")
)

internal object PersistentHealthStoreLoadFingerprint : Fingerprint(
    definingClass = "Lrj1;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/util/HashMap;",
    parameters = emptyList()
)

internal object SearchFilterCombineFingerprint : Fingerprint(
    definingClass = "Ld63;",
    name = "invokeSuspend",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("statusOf"),
        methodCall(
            definingClass = "Ly30;",
            name = "<init>"
        )
    )
)

internal object PairipLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object TvLongPressKeyHandlerFingerprint : Fingerprint(
    definingClass = "Lyw;",
    name = "invoke",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/KeyEvent;",
            name = "getRepeatCount"
        ),
        methodCall(
            definingClass = "Lde1;",
            name = "invoke"
        )
    )
)

internal object ComposeClickableOnKeyEventFingerprint : Fingerprint(
    definingClass = "Lw;",
    name = "A",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;")
)

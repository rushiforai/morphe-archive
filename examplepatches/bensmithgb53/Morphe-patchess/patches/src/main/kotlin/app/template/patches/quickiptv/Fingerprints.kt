package app.template.patches.quickiptv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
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

internal object PlayerControllerInitFingerprint : Fingerprint(
    definingClass = "Lc33;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/app/Application;", "Lbs0;", "Lrq2;", "Lhx;"),
    filters = listOf(
        methodCall(
            definingClass = "Lsr1;",
            name = "<init>"
        )
    )
)

internal object PlayerControllerPlayUrlFingerprint : Fingerprint(
    definingClass = "Lc33;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "J")
)

internal object PlayerListenerOnPlaybackStateChangedFingerprint : Fingerprint(
    definingClass = "Lb33;",
    name = "k",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I")
)

internal object PlayerListenerOnIsPlayingChangedFingerprint : Fingerprint(
    definingClass = "Lb33;",
    name = "G",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z")
)

internal object PlayerListenerOnPlayerErrorFingerprint : Fingerprint(
    definingClass = "Lb33;",
    name = "v",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lz31;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lfe3;",
            name = "a"
        )
    )
)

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

internal object SearchSidebarFingerprint : Fingerprint(
    definingClass = "Llt4;",
    name = "o",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("Search"),
        methodCall(
            definingClass = "Llt4;",
            name = "g"
        ),
        methodCall(
            definingClass = "Llt4;",
            name = "f"
        )
    )
)

internal object SearchQueryUpdaterInitFingerprint : Fingerprint(
    definingClass = "Lql;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Lf63;", "Lem2;", "B")
)

internal object SearchDialogFingerprint : Fingerprint(
    definingClass = "Lc5;",
    name = "invoke",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Lup;",
            name = "b"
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

internal object PlayerSetPlayWhenReadyFingerprint : Fingerprint(
    definingClass = "Lq41;",
    name = "P",
    returnType = "V",
    parameters = listOf("Z")
)

internal object ChannelOpenFingerprint : Fingerprint(
    definingClass = "Ln43;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lvu1;"),
    filters = listOf(
        methodCall(
            definingClass = "Lc33;",
            name = "b"
        )
    )
)

internal object M3uParserFingerprint : Fingerprint(
    definingClass = "Lfh1;",
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lo43;",
    parameters = listOf("Ljava/io/InputStream;", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lt24;",
            name = "L0"
        )
    )
)

internal object HttpDataSourceOpenConnectionFingerprint : Fingerprint(
    definingClass = "Lso0;",
    name = "w",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/net/HttpURLConnection;",
    filters = listOf(
        methodCall(
            definingClass = "Ljava/net/HttpURLConnection;",
            name = "setInstanceFollowRedirects"
        )
    )
)

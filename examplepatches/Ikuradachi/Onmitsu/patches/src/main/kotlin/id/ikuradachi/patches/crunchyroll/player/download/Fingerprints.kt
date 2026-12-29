package id.ikuradachi.patches.crunchyroll.player.download

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val DOWNLOAD_KEEP_ALIVE_HELPER_CLASS =
    "Lid/ikuradachi/onmitsu/extension/crunchyroll/DownloadKeepAliveHelper;"

internal const val DOWNLOAD_PROGRESS_HELPER_CLASS =
    "Lid/ikuradachi/onmitsu/extension/crunchyroll/DownloadProgressHelper;"

object SeasonNotificationInvokeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("notificationData"),
        string("with(...)"),
        literal(0x64),
        opcode(Opcode.IPUT),
        opcode(Opcode.IPUT),
        opcode(Opcode.IPUT_BOOLEAN),
    ),
)

object DownloadProgressTickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        string("localVideo"),
        literal(0x462),
        string("1122"),
    ),
)

object NotificationsDismissServiceOnStartCommandFingerprint : Fingerprint(
    definingClass = "Lcom/ellation/crunchyroll/presentation/download/notification/NotificationsDismissService;",
    name = "onStartCommand",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Intent;", "I", "I"),
    returnType = "I",
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Service;", name = "startForeground"),
        string("foreground entered startId="),
        methodCall(
            definingClass = "Landroid/app/Service;",
            name = "stopForeground",
            parameters = listOf("I"),
            returnType = "V",
        ),
    ),
)

object NotificationsDismissServiceOnTaskRemovedFingerprint : Fingerprint(
    classFingerprint = NotificationsDismissServiceOnStartCommandFingerprint,
    name = "onTaskRemoved",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

object NotificationsDismissServiceOnTimeoutSingleFingerprint : Fingerprint(
    classFingerprint = NotificationsDismissServiceOnStartCommandFingerprint,
    name = "onTimeout",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    returnType = "V",
)

object NotificationsDismissServiceOnTimeoutDualFingerprint : Fingerprint(
    classFingerprint = NotificationsDismissServiceOnStartCommandFingerprint,
    name = "onTimeout",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "I"),
    returnType = "V",
)

object NotificationsDismissServiceWrapperPutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        string("notificationsMap"),
        methodCall(definingClass = "Ljava/util/Map;", name = "remove"),
        methodCall(definingClass = "Ljava/util/Map;", name = "isEmpty", returnType = "Z"),
        methodCall(definingClass = "Ljava/util/Map;", name = "put"),
    ),
)

object NotificationsDismissServiceWrapperStopIfEmptyFingerprint : Fingerprint(
    classFingerprint = NotificationsDismissServiceWrapperPutFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/util/Map;"),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        fieldAccess(opcode = Opcode.IGET, type = "I"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Landroid/content/Context;"),
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "stopService",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "Z",
        ),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, type = "Z"),
    ),
)

object NotificationsDismissServiceWrapperClearAllFingerprint : Fingerprint(
    classFingerprint = NotificationsDismissServiceWrapperPutFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        string("notificationsMap"),
        methodCall(definingClass = "Ljava/util/Map;", name = "clear"),
    ),
)

object ExoDownloadingModuleClassFingerprint : Fingerprint(
    filters = listOf(
        string("exo-down"),
    ),
)

object ExoDownloadingModuleGetDownloadManagerFingerprint : Fingerprint(
    classFingerprint = ExoDownloadingModuleClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("applicationContext"),
        literal(6),
        methodCall(definingClass = "Ljava/util/concurrent/Executors;", name = "newFixedThreadPool"),
        opcode(Opcode.SPUT_OBJECT),
    ),
)

object DownloadServiceOnStartCommandFingerprint : Fingerprint(
    name = "onStartCommand",
    parameters = listOf("Landroid/content/Intent;", "I", "I"),
    returnType = "I",
    filters = listOf(
        string("Ignored SET_STOP_REASON: Missing stop_reason extra"),
    ),
)

object DownloadServiceOnCreateFingerprint : Fingerprint(
    classFingerprint = DownloadServiceOnStartCommandFingerprint,
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/app/NotificationManager;", name = "createNotificationChannel"),
        methodCall(parameters = listOf("Z"), returnType = "V"),
    ),
)

object NetworkChangeRegisterCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("Landroid/content/Context;", "Landroid/os/Handler;"),
    returnType = "V",
    filters = listOf(
        string("connectivity"),
        literal(12),
        methodCall(definingClass = "Landroid/net/NetworkRequest\$Builder;", name = "addCapability"),
        methodCall(definingClass = "Landroid/net/ConnectivityManager;", name = "registerNetworkCallback"),
    ),
)

object NetworkChangeRegisterOnLostFingerprint : Fingerprint(
    name = "onLost",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/net/Network;"),
    returnType = "V",
    filters = listOf(
        string("network"),
        literal(10L),
        methodCall(definingClass = "Landroid/os/Handler;", name = "postDelayed"),
    ),
)

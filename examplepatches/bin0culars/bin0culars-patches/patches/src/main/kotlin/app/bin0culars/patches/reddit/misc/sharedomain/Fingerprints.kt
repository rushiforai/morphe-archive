package app.bin0culars.patches.reddit.misc.sharedomain

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val SHORT_URL_ERROR_CLASS = "Lcom/reddit/sharing/custom/url/shortening/ShortUrlError;"

object ShareLinkFactoryPostLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "L",
        "Lcom/reddit/sharing/SharingNavigator\$ShareTrigger;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
    ),
    filters = listOf(
        newInstance("Lcom/reddit/sharing/custom/url/ShareLinkFactory\$generatePostShareLink\$1;"),
        string("https://www.reddit.com"),
    ),
)

object ShareLinkFactoryUrlLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/reddit/sharing/custom/ShareableData\$ShareableUrlData;",
        "L",
        "Lcom/reddit/sharing/SharingNavigator\$ShareTrigger;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
    ),
    filters = listOf(
        newInstance("Lcom/reddit/sharing/custom/url/ShareLinkFactory\$generateShareLink\$1;"),
        string("https://www.reddit.com"),
    ),
)

object ShareLinkUtmFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("utm_source"),
        string("share"),
        string("utm_medium"),
        string("android_app"),
    ),
)

object ShareShortUrlFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    filters = listOf(
        newInstance("Lcom/reddit/sharing/data/source/remote/RemoteGqlSharingDataSource\$getShortUrl\$1;"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = SHORT_URL_ERROR_CLASS, name = "UNKNOWN_ERROR"),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", location = MatchAfterImmediately()),
    ),
)

package app.bin0culars.patches.reddit.layout.postpanel

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object PostDetailPagerPresentationFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerScreen;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(),
    filters = listOf(
        anyInstruction(
            methodCall(
                name = "<init>",
                parameters = listOf("Z", "Z", "Z", "Z", "Z", "I"),
            ),
            methodCall(
                name = "<init>",
                parameters = listOf("I", "Z", "Z", "Z", "Z", "Z"),
            ),
        ),
    ),
)

object ModalPresentationFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/emailcollection/screens/addemail/EmailCollectionAddEmailScreen;",
    name = "<init>",
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf(
                "Z",
                "Lkotlin/jvm/functions/Function0;",
                "Lkotlin/jvm/functions/Function2;",
                "I",
            ),
        ),
    ),
)

object BottomSheetPresentationFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/frontpage/presentation/detail/article/ArticleCommentsBottomSheet;",
    name = "<init>",
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf(
                "Z",
                "L",
                "Lkotlin/jvm/functions/Function0;",
                "Lkotlin/jvm/functions/Function0;",
                "Z",
                "Z",
                "Lkotlin/jvm/functions/Function1;",
                "Z",
                "Z",
                "Z",
                "I",
            ),
        ),
    ),
)

object FeedCardOpenPostFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "L",
        "Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerScreen;",
        "Lcom/reddit/listing/common/ListingType;",
        "L",
    ),
    filters = listOf(
        newInstance("Lcom/reddit/frontpage/presentation/detail/transition/BaliDetailScreenChangeHandler;"),
    ),
)

object ScreenPushFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Lcom/reddit/screen/BaseScreen;",
        "Lcom/reddit/screen/BaseScreen;",
        "Z",
        "I",
        "Ljava/lang/String;",
        "L",
    ),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Lcom/reddit/screen/BaseScreen;",
            parameters = listOf(),
            returnType = "L",
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = listOf("L", "L", "Z"),
            returnType = "V",
        ),
    ),
)

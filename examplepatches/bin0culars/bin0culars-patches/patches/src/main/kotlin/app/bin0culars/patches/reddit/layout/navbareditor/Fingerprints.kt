package app.bin0culars.patches.reddit.layout.navbareditor

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object BottomNavScreenListBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/launch/bottomnav/BottomNavScreen;",
    returnType = "L",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        newInstance("Ljava/util/ArrayList;"),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            smali = "Ljava/util/Iterator;->hasNext()Z",
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/reddit/launch/bottomnav/BottomNavTab;",
        ),
    ),
)

internal object BottomNavTabFactoryConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "label_games"),
    ),
)

internal object BottomNavTabFactoryListFingerprint : Fingerprint(
    classFingerprint = BottomNavTabFactoryConstructorFingerprint,
    returnType = "L",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            smali = "Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;",
        ),
    ),
)

internal object BottomNavTabClickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Lcom/reddit/launch/bottomnav/BottomNavScreen;",
        "L",
        "Lcom/reddit/launch/usecase/BottomNavTabListUseCaseParams;",
    ),
)

internal object HomeTopBarAccountSlotFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lcom/reddit/feedslegacy/switcher/impl/homepager/compose/HomePagerScreen;",
            type = "Lcom/reddit/session/Session;",
        ),
        methodCall(smali = "Lcom/reddit/session/Session;->isLoggedOut()Z"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            smali = "Lcom/reddit/ui/compose/ds/ButtonSize;->Medium:Lcom/reddit/ui/compose/ds/ButtonSize;",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf(
                "Lkotlin/jvm/functions/Function0;",
                "L",
                "Lkotlin/jvm/functions/Function2;",
                "Lkotlin/jvm/functions/Function2;",
                "Z",
                "Z",
                "Lkotlin/jvm/functions/Function2;",
                "Lkotlin/jvm/functions/Function2;",
                "L",
                "L",
                "Lcom/reddit/ui/compose/ds/ButtonSize;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "L",
                "I",
                "I",
                "I",
            ),
        ),
    ),
)

internal object ProfileTabAvatarIconFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "avatar_long_click_label"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/reddit/session/mode/common/SessionMode;",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Lcom/reddit/session/mode/common/SessionMode;"),
            returnType = "Z",
            location = MatchAfterWithin(3),
        ),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("Ljava/lang/Object;", "Z", "I"),
            location = MatchAfterWithin(5),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("I", "L", "L"),
            returnType = "Landroidx/compose/runtime/internal/a;",
            location = MatchAfterWithin(3),
        ),
    ),
)

internal object SearchIconFingerprint : Fingerprint(
    filters = listOf(
        string("main_top_app_bar_search"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            type = "Landroidx/compose/runtime/internal/a;",
            location = MatchAfterWithin(4),
        ),
    ),
)

internal object IconRegistryFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        string("accessibility"),
        string("settings-fill"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("[Lkotlin/Pair;"),
            returnType = "Ljava/util/Map;",
        ),
    ),
)

internal object DrawIconFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "L", "J", "Z", "L", "I", "I"),
)

internal object BarLabelFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("bottom_nav_button_label"),
    ),
)

internal object MyCustomFeedsListFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
        "Z",
    ),
    filters = listOf(
        string("GraphQL response missing 'allMultireddits' field for MyMultiredditsQuery"),
        methodCall(
            definingClass = "Lcom/reddit/domain/model/listing/Listing;",
            name = "<init>",
        ),
    ),
)

internal object MyAuthoredCustomFeedsListFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
        "Z",
    ),
    filters = listOf(
        string("GraphQL response missing 'authoredMultireddits' field for MyAuthoredMultiredditsQuery"),
        methodCall(
            definingClass = "Lcom/reddit/domain/model/listing/Listing;",
            name = "<init>",
        ),
    ),
)

internal object ProfileScreenNavigatorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Z",
        "Lcom/reddit/profile/navigation/UserProfileDestination;",
        "Lcom/reddit/analytics/goodvisits/screenreferrer/AnalyticsScreenReferrer;",
        "Z",
    ),
    filters = listOf(
        string("username"),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            definingClass = "Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;",
            name = "<init>",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/Context;", "Lcom/reddit/screen/BaseScreen;", "L"),
            returnType = "V",
        ),
    ),
)

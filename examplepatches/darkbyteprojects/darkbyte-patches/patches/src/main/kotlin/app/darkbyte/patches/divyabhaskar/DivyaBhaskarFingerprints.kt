package app.darkbyte.patches.divyabhaskar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object FirebaseInstallationCertFingerprint : Fingerprint(
    definingClass = "Lgi4;",
    name = "c",
    returnType = "Ljava/net/HttpURLConnection;",
    parameters = listOf("Ljava/net/URL;", "Ljava/lang/String;"),
    strings = listOf("X-Android-Cert")
)

internal object DbMessagingServiceBuildNotificationInfoFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/notification/service/DBMessagingService;",
    name = "c",
    returnType = "Lcom/dainikbhaskar/notification/model/NotificationInfo;",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("clevertap")
)

internal object CrashlyticsFe2AsyncInitFingerprint : Fingerprint(
    definingClass = "Lfe2;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lyoe;")
)

internal object CrashlyticsFe2SyncInitFingerprint : Fingerprint(
    definingClass = "Lfe2;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lyoe;")
)

internal object BhaskarAnalyticsTrackFingerprint : Fingerprint(
    definingClass = "Lzr0;",
    name = "e",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;")
)

internal object BhaskarAnalyticsIdentifyFingerprint : Fingerprint(
    definingClass = "Lzr0;",
    name = "d",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;")
)

internal object NonDbTrackingFetchFingerprint : Fingerprint(
    definingClass = "Ltj8;",
    name = "fetchFromNetwork",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lha2;")
)

internal object FirebaseLogEventTaskFingerprint : Fingerprint(
    definingClass = "Laxe;",
    name = "a",
    returnType = "V",
    parameters = emptyList()
)

internal object FirebaseUserIdTaskFingerprint : Fingerprint(
    definingClass = "Lbwe;",
    name = "a",
    returnType = "V",
    parameters = emptyList()
)

internal object FacebookSdkFullyInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/FacebookSdk;",
    name = "fullyInitialize",
    returnType = "V",
    parameters = emptyList()
)

internal object FacebookSdkAutoInitFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/FacebookSdk;",
    name = "setAutoInitEnabled",
    returnType = "V",
    parameters = listOf("Z")
)

internal object ComscoreAnalyticsStartFingerprint : Fingerprint(
    definingClass = "Lcom/comscore/Analytics;",
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object MixpanelFlushFingerprint : Fingerprint(
    definingClass = "Lyz7;",
    name = "c",
    returnType = "V",
    parameters = emptyList()
)

internal object AppEventTrackerFingerprint : Fingerprint(
    definingClass = "Lhlb;",
    name = "a",
    returnType = "V",
    parameters = listOf(
        "Lhlb;",
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
        "Ljava/util/Map;",
        "I"
    )
)

internal object RegisterScreenCaptureCallbackFingerprint : Fingerprint(
    definingClass = "Lzta;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lxl0;")
)

internal object MainActivitySecureFlagFingerprint : Fingerprint(
    definingClass = "Lwe1;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lea8;", "Lpa8;", "Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.CONST_16)
    )
)

internal object WebViewSecureFlagFingerprint : Fingerprint(
    definingClass = "Lvp0;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        opcode(Opcode.CONST_16)
    )
)

// ─── Fingerprints: Subscription & E-Paper ─────────────────────────────────────

internal object SubscriptionStatusEntityConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/libraries/appcoredatabase/subscriptioncommons/SubscriptionStatusEntity;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Boolean;",
        "Z"
    ),
    returnType = "V"
)

internal object SubsDataDTOConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/libraries/subscriptioncommons/data/remote/SubsDataDTO;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/Boolean;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z"
    ),
    returnType = "V"
)

internal object EpaperNudgeFilterFingerprint : Fingerprint(
    definingClass = "Lv45;",
    name = "a",
    returnType = "Lss2;",
    parameters = listOf(
        "Lv45;",
        "Lss2;",
        "Lcom/dainikbhaskar/libraries/appcoredatabase/subscriptioncommons/NudgeEntity;"
    )
)

internal object EpaperEditionFetchNetworkFingerprint : Fingerprint(
    definingClass = "Lur3;",
    name = "fetchFromNetwork",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lha2;")
)

internal object EpaperResponseHandlerFingerprint : Fingerprint(
    definingClass = "Les3;",
    name = "g",
    returnType = "V",
    parameters = listOf("Lrs2;", "Z")
)

internal object EpaperSubsIntroFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionIntroFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object EpaperSubsExpireFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionExpireFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object EpaperDetailSubsIntroFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperDetailSubscriptionIntroFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

// ─── Fingerprints: Blocker Prompts & News Detail API ──────────────────────────

internal object BlockerScreenActivityFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/blockerscreen/ui/BlockerScreenActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object NewsDetailDtoSerializationConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "<init>",
    parameters = listOf(
        "I",
        "J",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/a;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/a;",
        "Lkotlinx/serialization/json/a;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/c;",
        "Lz2b;"
    ),
    returnType = "V"
)

internal object NewsDetailDtoGetPromptFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "getPrompt",
    returnType = "Lkotlinx/serialization/json/c;",
    parameters = emptyList()
)

internal object NewsDetailDtoGetArticleLockTypeFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "getArticleLockType",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

internal object NewsDetailRemoteGetNewsDetailFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailRemoteDataSource;",
    name = "getNewsDetail",
    parameters = listOf("J", "Ljava/lang/String;", "Lha2;"),
    returnType = "Ljava/lang/Object;"
)

internal object GetNewsDetailFetchFromNetworkFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/repository/NewsDetailRepository\$getNewsDetail\$1;",
    name = "fetchFromNetwork",
    parameters = listOf("Lha2;"),
    returnType = "Ljava/lang/Object;"
)

internal object NewsDetailSetupToolbarFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "setupToolbar",
    parameters = listOf(
        "Lcom/google/android/material/appbar/MaterialToolbar;",
        "Lqta;"
    ),
    returnType = "V"
)

internal object UpdateOptionMenuShareNudgeStateFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "updateOptionMenuShareNudgeState",
    parameters = listOf(
        "Lcom/dainikbhaskar/features/newsfeed/feed/ui/models/ShareNudgeState;",
        "Lcom/google/android/material/appbar/MaterialToolbar;"
    ),
    returnType = "V"
)

internal object AdsViewHolderBindFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/feed/ui/AdsViewHolder;",
    name = "bind",
    parameters = listOf("Lcom/dainikbhaskar/libraries/newscommonmodels/feed/models/feeditems/AdsFeedItem;"),
    returnType = "V"
)

internal object MediaPreviewSubscriptionNudgeOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/mediapreview/ui/MediaPreviewSubscriptionNudgeFragment;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object VideoViewHolderShowSubscriptionFingerprint : Fingerprint(
    definingClass = "Lxfd;",
    name = "q",
    returnType = "V",
    parameters = listOf("Lqdd;", "Ljava/lang/String;", "Ljava/lang/String;")
)

internal object SubscriptionStatusEmitFingerprint : Fingerprint(
    definingClass = "Lnz8;",
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lha2;")
)
package app.darkbyte.patches.dainikbhaskar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode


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
    name = "p",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lna2;")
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
    definingClass = "Lpc4;",
    name = "c",
    returnType = "V",
    parameters = emptyList()
)

internal object OxeQueueTaskFingerprint : Fingerprint(
    definingClass = "Loxe;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lexe;")
)

internal object RegisterScreenCaptureCallbackFingerprint : Fingerprint(
    definingClass = "Lcua;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lxl0;")
)

internal object WebViewSecureFlagFingerprint : Fingerprint(
    definingClass = "Lvp0;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)

internal object EpaperDestinationSecureFlagFingerprint : Fingerprint(
    definingClass = "Lcf1;",
    name = "a",
    returnType = "V"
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

internal object EpaperEditionFetchNetworkFingerprint : Fingerprint(
    definingClass = "Lzr3;",
    name = "fetchFromNetwork",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lna2;")
)

internal object EpaperResponseHandlerFingerprint : Fingerprint(
    definingClass = "Ljs3;",
    name = "g",
    returnType = "V",
    parameters = listOf("Lws2;", "Z")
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
        "Lb3b;"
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
    parameters = listOf("J", "Ljava/lang/String;", "Lna2;"),
    returnType = "Ljava/lang/Object;"
)

internal object GetNewsDetailFetchFromNetworkFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/repository/NewsDetailRepository\$getNewsDetail\$1;",
    name = "fetchFromNetwork",
    parameters = listOf("Lna2;"),
    returnType = "Ljava/lang/Object;"
)

internal object NewsDetailSetupToolbarFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "setupToolbar",
    parameters = listOf(
        "Lcom/google/android/material/appbar/MaterialToolbar;",
        "Ltta;"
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
    definingClass = "Lzfd;",
    name = "q",
    returnType = "V",
    parameters = listOf("Lrdd;", "Ljava/lang/String;", "Ljava/lang/String;")
)

internal object SubscriptionStatusOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/subscription/ui/SubscriptionStatusFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object SubscriptionStatusEmitFingerprint : Fingerprint(
    definingClass = "Lrz8;",
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lna2;")
)
package local.moovit.misc.subscription

import app.morphe.patcher.Fingerprint

internal object AdFreeSubscriptionPackageCalculateStateMethod : Fingerprint(
    definingClass = "Lcom/moovit/app/subscription/premium/packages/ads/a;",
    name = "a",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    returnType = "Ljava/lang/Enum;",
)

internal object VehicleOnMapSubscriptionPackageCalculateStateMethod : Fingerprint(
    definingClass = "Lcom/moovit/app/subscription/premium/packages/vom/a;",
    name = "a",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    returnType = "Ljava/lang/Enum;",
)

internal object BlockPaywallUserAcquisitionMethod : Fingerprint(
    definingClass = "Lf81;",
    name = "a",
    parameters = listOf("Lcom/moovit/MoovitActivity;"),
    returnType = "Z",
)

internal object MoovitPlusPostOnboardingIntentMethod : Fingerprint(
    definingClass = "Lnc2;",
    name = "a",
    parameters = listOf("Lcom/moovit/MoovitActivity;"),
    returnType = "Ljava/lang/Object;",
)

internal object HomeTabMapperMethod : Fingerprint(
    definingClass = "Lag0;",
    name = "d",
    parameters = listOf("Ljava/lang/Enum;"),
    returnType = "Ljava/lang/Object;",
)

internal object DashboardContentCardPromotionMapperMethod : Fingerprint(
    definingClass = "Lcom/moovit/app/home/dashboard/contentcardsection/ContentCardPromotionSectionViewModel\$special\$\$inlined\$flatMapLatest\$1;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

internal object BrazeInAppMessageDisplayMethod : Fingerprint(
    definingClass = "Lcom/moovit/braze/a;",
    name = "beforeInAppMessageDisplayed",
    parameters = listOf("Lcom/braze/models/inappmessage/IInAppMessage;"),
    returnType = "Lcom/braze/ui/inappmessage/InAppMessageOperation;",
)

internal object SubscriptionPromoCellFactoryMethod : Fingerprint(
    definingClass = "Llp4;",
    name = "f",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroidx/fragment/app/s;",
        "Lcom/moovit/app/ads/promo/MoovitPlusBannerContentCardType;",
        "Z",
        "Luo2;",
    ),
    returnType = "Landroidx/fragment/app/Fragment;",
)

internal object SubscriptionPromoCellOnCreateViewMethod : Fingerprint(
    definingClass = "Lcom/moovit/app/subscription/MoovitSubscriptionsPromoCellFragment;",
    name = "onCreateView",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
    returnType = "Landroid/view/View;",
)

internal object SubscriptionPromoCellUiStateMethod : Fingerprint(
    definingClass = "Lcom/moovit/app/subscription/MoovitSubscriptionsPromoCellFragmentViewModel\$uiState\$1;",
    name = "invoke",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
    returnType = "Ljava/lang/Object;",
)

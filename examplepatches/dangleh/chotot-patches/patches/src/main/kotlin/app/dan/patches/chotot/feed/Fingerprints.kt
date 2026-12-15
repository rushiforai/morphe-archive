package app.dan.patches.chotot.feed

import app.morphe.patcher.Fingerprint

private const val PERSONALIZED_VM =
    "Lcom/chotot/vn/sd/features/homepage/viewmodel/HomePagePersonalizedAdListViewModel;"

// Navigation arguments of the ad detail screen. Built on every ad open.
// 5.58.0 takes 12 arguments, 5.59.0 dropped the 5th String (11 arguments). Both keep
// adId at p1 (String) and listId at p4 (Long), so match on those instead of the full list.
object AdViewParamsConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/feature_adview/presentation/host/AdViewParams;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        val params = method.parameterTypes.map { it.toString() }
        params.size >= 11 &&
            params[0] == "Ljava/lang/String;" &&
            params[1] == "Lcom/chotot/vn/feature_adview/shared/domain/Vertical;" &&
            params[3] == "Ljava/lang/Long;" &&
            params.last() == "Lcom/chotot/vn/feature_adview/shared/presentation/AdViewSeed;"
    },
)

// GET api-uni-ads/{scope}/ads/recommendations?limit&offset&exclude_list_ids&region_v2&category
// 26 registers / 7 ins: p3 (excludeListIds) is v22, so use a range invoke.
object FetchRecommendationAdsFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/homepage/recommendationads/data/repository/HmpRecommendationAdsRepositoryImpl;",
    name = "fetchRecommendationAds",
    parameters = listOf(
        "I", "I", "Ljava/util/List;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

// R8-renamed coroutine (s18 in 5.58.0) that appends a fetched page to the "Dành cho bạn" list
// and sets hasNext = !page.isEmpty(). Matched by its unique constructor signature.
// 4 registers / 4 ins.
object PersonalizedPageAppendFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(PERSONALIZED_VM, "Ljava/util/List;", "Lkotlin/coroutines/Continuation;"),
)

// 26 registers / 3 ins: p0 is v23, use a range invoke.
object PersonalizedAdapterBindFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/sd/features/homepage/adapter/HomePagePersonalizedAdListAdapter;",
    name = "onBindViewHolder",
    returnType = "V",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;", "I"),
)

// Called by AdViewPagePresenter when an ad becomes the visible page of the detail pager
// (AdViewPageFragment hosts GdsAdViewFragment, VehicleAdViewFragment, ...).
// 3 registers / 3 ins: p2 is v2.
object UpdateCurrentDisplayingAdFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/feature_adview/domain/usecase/similarads/AVUpdateCurrentDisplayingAdUseCase;",
    name = "invoke",
    returnType = "V",
    parameters = listOf("I", "Lcom/chotot/vn/core_data/dataset/CoreDataACAd;"),
)

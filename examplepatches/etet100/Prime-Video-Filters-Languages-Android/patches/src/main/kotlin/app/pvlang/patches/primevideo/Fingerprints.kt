package app.pvlang.patches.primevideo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Tile badge (standard/super/charts/list/hero carousels, search).
 * Called directly in the body of the tile Composable.
 * Source: com/amazon/avod/client/views/models/TitleCardViewModel.java:493
 */
internal object TitleCardBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/client/views/models/TitleCardViewModel;",
    name = "getTitleCardBadge",
    returnType = "Lcom/amazon/pv/ui/card/TitleCardBadge;",
    parameters = listOf(),
)

/**
 * Badge in the metadata row of the detail page (older detail page variant, data from HeaderModel).
 * Source: com/amazon/avod/feature/detail/viewmodel/DetailPageHeroViewModel.java:819
 */
internal object DetailHeroBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/feature/detail/viewmodel/DetailPageHeroViewModel;",
    name = "getTitleCardBadge",
    returnType = "Lcom/amazon/pv/ui/card/TitleCardBadge;",
    parameters = listOf("Lcom/amazon/avod/detailpage/data/core/model/HeaderModel;"),
)

/**
 * Badge in the metadata row of the Rover detail page (data from detailPageHeader.getDecodedDatums()).
 * No-arg method; the "TITLE_METADATA_BADGE_SLOT" string filter distinguishes it from the HeaderModel variant.
 * Source: com/amazon/avod/feature/detail/viewmodel/DetailPageHeroViewModel.java:519
 */
internal object RoverHeroBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/feature/detail/viewmodel/DetailPageHeroViewModel;",
    name = "getTitleCardBadge",
    returnType = "Lcom/amazon/pv/ui/card/TitleCardBadge;",
    parameters = listOf(),
    filters = listOf(string("TITLE_METADATA_BADGE_SLOT")),
)

/**
 * Title card Composable in carousels (standard, charts, grid, node, super).
 * The 4th parameter (p3, static method) is the Modifier – replaced with a version that draws the icons.
 * Name in dex: "PVUITitleCarouselCardView-IBETo7Y" (jadx: m4462PVUITitleCarouselCardViewIBETo7Y).
 * Source: com/amazon/pv/ui/card/PVUITitleCarouselCardViewKt.java:290
 */
internal object TitleCarouselCardViewFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/pv/ui/card/PVUITitleCarouselCardViewKt;",
    name = "PVUITitleCarouselCardView-IBETo7Y",
    returnType = "V",
)

/**
 * Title card Composable in list layout (ListCardContainer – e.g. search results in list mode).
 * The 5th parameter (p4, static method) is the Modifier – replaced with a version that draws the icons.
 * The tile's ASIN is provided earlier by TitleCardViewModel.getTitleCardBadge() (ListCardContainerKt.java:333 -> :465).
 * Source: com/amazon/pv/ui/card/PVUITitleListCardViewKt.java:2148
 */
internal object TitleListCardViewFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/pv/ui/card/PVUITitleListCardViewKt;",
    name = "PVUITitleListCardView",
    returnType = "V",
)

/**
 * Label badge Composable: PVUILabelBadge(String text, Modifier, BadgeSize, Color, Boolean, Composer, Int, Int).
 * Draws the TitleCardBadge in the metadata row of the detail page (DetailPageHeroMetadataViewKt.java:642).
 * The hook turns our invisible code in the text into icons (TileIcons.wrapBadgeModifier / stripBadgeText).
 * Source: com/amazon/pv/ui/badge/PVUILabelBadgeKt.java:86
 */
internal object LabelBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/pv/ui/badge/PVUILabelBadgeKt;",
    name = "PVUILabelBadge",
    returnType = "V",
)

/**
 * App version number shown in Settings (main settings screen and "About").
 * Also used by the payment WebView – the extension changes the result only for calls from feature.settings.
 * Source: com/amazon/avod/settings/preference/VersionPreference.java (Companion)
 */
internal object ClientVersionFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/settings/preference/VersionPreference\$Companion;",
    name = "findClientVersionForApplication",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Application.onCreate() of the base application class (ThirdPartyApplication -> ... -> AsyncDependencyInjectingApplication).
 * Used for the "patch active" toast.
 * Source: amazon/android/di/AsyncDependencyInjectingApplication.java:71
 */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lamazon/android/di/AsyncDependencyInjectingApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Used only to locate the HeaderModel class (hook in its primary constructor).
 * Source: com/amazon/avod/detailpage/data/core/model/HeaderModel.java:667
 */
internal object HeaderModelAudioLanguagesFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/detailpage/data/core/model/HeaderModel;",
    name = "getAudioLanguages",
    returnType = "Lcom/google/common/collect/ImmutableSet;",
    parameters = listOf(),
)

/**
 * Builds the tiles of a carousel (home, related titles, bundles) from CollectionModelV3; returns an ArrayList.
 * Every return is wrapped with UserLists.filterTiles (titles hidden by the user / not matching the filters).
 * Source: com/amazon/avod/core/utility/collection/CollectionCardTransformer.java:272
 */
internal object TransformCollectionCardsFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/core/utility/collection/CollectionCardTransformer;",
    name = "transformCollectionCards",
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "Lcom/amazon/avod/discovery/collections/CollectionModelV3;",
        "I",
        "Lkotlin/jvm/functions/Function2;",
    ),
)

/**
 * Search results: maps the entries of one result collection to tiles (grid) or SearchResults (list mode).
 * Source: com/amazon/avod/data/common/repository/SearchResultPageSourceKt.java:29
 */
internal object SearchMapNotNullFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/data/common/repository/SearchResultPageSourceKt;",
    name = "mapNotNullWithImpression",
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/util/List;", "Lcom/amazon/avod/impressions/CarouselId;", "Lkotlin/jvm/functions/Function2;"),
)

/**
 * Browse page (grid with paging): tiles of one page.
 * Source: com/amazon/avod/data/common/repository/BrowsePageSource.java:150
 */
internal object BrowseItemsFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/data/common/repository/BrowsePageSource;",
    name = "getBrowseItems",
    returnType = "Ljava/util/List;",
    parameters = listOf("Lcom/amazon/avod/data/common/repository/service/BrowseApiService\$BrowseApiResponse;"),
)

/**
 * Long-press menu of a tile. Used to locate the class; the hook goes into its primary constructor
 * (16 parameters, BaseTitleCardViewModel 4th, List<DialogOption> additionalOptions 7th).
 * Source: com/amazon/avod/client/dialog/WatchOptionsLongClickListener.java:448 / :823
 */
internal object WatchOptionsLongClickFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/client/dialog/WatchOptionsLongClickListener;",
    name = "onLongClick",
    returnType = "Z",
    parameters = listOf("Landroid/view/View;"),
)

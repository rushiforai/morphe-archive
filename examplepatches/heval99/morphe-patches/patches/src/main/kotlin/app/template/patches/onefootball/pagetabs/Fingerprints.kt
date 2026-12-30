package app.template.patches.onefootball.pagetabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val START_PAGE = "Lcom/onefootball/core/navigation/startpage/"
internal const val TEAM_PAGE_TYPE = "${START_PAGE}TeamPageType;"
internal const val COMPETITION_PAGE_TYPE = "${START_PAGE}CompetitionPageType;"

private const val TEAM_ACTIVITY = "Lcom/onefootball/team/BaseTeamActivity;"
private const val COMPETITION_ACTIVITY = "Lcom/onefootball/competition/CompetitionActivity;"
private const val RESOLVERS = "Lcom/onefootball/core/navigation/deeplink/resolver/"
internal const val VIEW_MATCHER = "Lde/motain/iliga/deeplink/DeepLinkUriViewMatcher;"
internal const val TAB_PAGER = "Lde/motain/iliga/ui/adapters/LegacyTabPagerAdapter;"

// Builds the team page's tabs: one addPage(TabPage) per tab, some behind flags.
internal object TeamPagesFingerprint : Fingerprint(
    definingClass = "Lcom/onefootball/team/BaseTeamActivity\$TeamPagerAdapter;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(TEAM_ACTIVITY, "J"),
)

// Adds the team page's Shop tab later, once the marketplace says the team has a shop.
internal object TeamStorePageFingerprint : Fingerprint(
    definingClass = "Lcom/onefootball/team/BaseTeamActivity\$TeamPagerAdapter;",
    name = "addStorePage",
    returnType = "V",
    parameters = emptyList(),
)

// Builds the competition page's tabs the same way.
internal object CompetitionPagesFingerprint : Fingerprint(
    definingClass = "Lcom/onefootball/competition/CompetitionActivity\$CompetitionPagerAdapter;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(COMPETITION_ACTIVITY),
)

// The team page's start tab: DEFAULT_PAGE_TYPE unless the intent or the saved state names one.
internal object TeamStartPageFingerprint : Fingerprint(
    definingClass = TEAM_ACTIVITY,
    name = "getStartPageType",
    returnType = TEAM_PAGE_TYPE,
    parameters = listOf("[Landroid/os/Bundle;"),
)

// The competition page's start tab when the intent and the saved state name none.
internal object CompetitionDefaultPageFingerprint : Fingerprint(
    definingClass = COMPETITION_ACTIVITY,
    name = "getDefaultPageType",
    returnType = COMPETITION_PAGE_TYPE,
    parameters = emptyList(),
)

// Maps the view name of a team link to a tab ("home" is the page itself).
internal object TeamLinksFingerprint : Fingerprint(
    definingClass = "${RESOLVERS}TeamDeepLinkResolver;",
    name = "<init>",
    returnType = "V",
    strings = listOf("home", "squad", "matches"),
)

// Maps the view name of a competition link to a tab; the matcher's constructor argument is the tab
// of a link without a view name.
internal object CompetitionLinksFingerprint : Fingerprint(
    definingClass = "${RESOLVERS}CompetitionsDeepLinkResolver;",
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = VIEW_MATCHER, name = "<init>", parameters = listOf("Ljava/lang/Enum;"), returnType = "V"),
    ),
)

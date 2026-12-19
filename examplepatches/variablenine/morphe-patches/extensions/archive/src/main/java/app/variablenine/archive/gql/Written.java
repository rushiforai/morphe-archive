package app.variablenine.archive.gql;

/**
 * What is written into Reddit's answers, kind by kind: the names of the fields.
 *
 * <p>The app refuses a whole page if one row in it lacks one field the app insists on,
 * and which fields those are changes from one version of the app to the next. So each
 * patch asks while it is being applied, where a refusal costs nothing: it looks for the
 * code in the app that reads each of these kinds and compares what that code insists on
 * with what is named here (RowCheck.kt, on the patches' side).</p>
 *
 * <p>One line per piece of reading code: the part of this code that writes the kind,
 * which is the patch that asks about it; the kind, as {@code __typename} names it; the
 * field names by which the reading code is recognised in the app, which need not be
 * written; and every field a thing of that kind is written with. The tests hold the
 * last part against what {@link Posts}, {@link Comments} and {@link Forest} really
 * write.</p>
 */
public final class Written {

    private Written() {
    }

    /** The lists on a profile. */
    public static final String PROFILE = "profile";
    /** The page of a post. */
    public static final String THREAD = "thread";

    private static final String CELL_GROUP =
            "__typename id groupId payload adPayload groupRecommendationContext cells crosspostCells";

    private static final String COMMENT =
            "__typename id createdAt score content voteState postInfo commentStats";

    private static final String AUTHOR = "__typename id name isBlocked isCakeDayNow attributes iconSmall"
            + " snoovatarIcon profile accountType isPremiumAvatarTreatment";

    public static final String[] KINDS = {
            "profile | MetadataCell | isOverflowButtonHidden statusIndicators | __typename id createdAt authorName color"
                    + " detailsString detailsLink iconPath iconShape isJoinButtonShown joinSubredditId"
                    + " isOverflowButtonHidden mediaPath mediaDomain isRecommended statusIndicators"
                    + " isBrandAffiliate modUserNoteLabel trend",
            "profile | TitleCell | title isVisited | __typename id title isVisited",
            "profile | IndicatorsCell | indicators isShowDevPlatformPrivacyLink | __typename id appCategories indicators"
                    + " isShowDevPlatformPrivacyLink",
            "profile | PreviewTextCell | text isRead | __typename id text isRead",
            "profile | ImageCell | media interestTags | __typename id media",
            "profile | LinkCell | path domain media | __typename id path domain media",
            "profile | ActionCell | isScoreHidden isShareButtonHidden | __typename id isScoreHidden isModeratable"
                    + " commentCount score voteState shareCount crosspostCount isCrosspostable isTranslatable"
                    + " isTranslated goldenUpvoteInfo isShareButtonHidden",
            "profile | CellMediaSource | isObfuscated obfuscatedPath | __typename path isObfuscated obfuscatedPath size",
            // The app reads a group of cells in two goes.
            "profile | CellGroup | groupId crosspostCells | " + CELL_GROUP,
            "profile | CellGroup | adPayload cells | " + CELL_GROUP,
            // And a comment as well.
            "profile | Comment | createdAt score content voteState | " + COMMENT,
            "profile | Comment | commentStats | " + COMMENT,

            // A comment under a post is read by other code than a comment on a profile.
            "thread | Comment | isAdminTakedown authorCommunityBadge commentStats | __typename id createdAt editedAt"
                    + " isAdminTakedown isRemoved removedByCategory isLocked isGildable isInitiallyCollapsed"
                    + " initiallyCollapsedReason content annotations isTranslatable languageCode authorInfo"
                    + " authorCommunityBadge score voteState authorFlair isSaved followedForNotificationsStatus"
                    + " isStickied isScoreHidden awardings isArchived distinguishedAs permalink moderationInfo isOP"
                    + " isCommercialCommunication commentStats",
            "thread | Content | markdown richtext typeHint translationInfo | __typename markdown html preview richtext"
                    + " typeHint richtextMedia translationInfo",
            // An author is read in two goes too.
            "thread | Redditor | isCakeDayNow snoovatarIcon accountType | " + AUTHOR,
            "thread | Redditor | isPremiumAvatarTreatment | " + AUTHOR,
            "thread | AuthorFlair | textColor richtext template | __typename text richtext textColor template",
            // The text of a post, on the page of that post.
            "thread | PostContent | markdown richtext html richtextMedia preview | markdown richtext html richtextMedia"
                    + " preview",
    };
}

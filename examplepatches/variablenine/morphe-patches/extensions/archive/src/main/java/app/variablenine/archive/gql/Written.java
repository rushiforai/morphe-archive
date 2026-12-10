package app.variablenine.archive.gql;

/**
 * What this patch writes into a list, kind by kind: the names of the fields.
 *
 * <p>The app refuses a whole page if one row in it lacks one field the app insists on,
 * and which fields those are changes from one version of the app to the next. So the
 * patch asks while it is being applied, where a refusal costs nothing: it looks for the
 * code in the app that reads each of these kinds and compares what that code insists on
 * with what is named here (RowCheck.kt, on the patch's side).</p>
 *
 * <p>One line per piece of reading code: the kind, as {@code __typename} names it; the
 * field names by which that code is recognised in the app, which need not be written;
 * and every field a row of that kind is written with. The tests hold the third part
 * against what {@link Posts} and {@link Comments} really write.</p>
 */
public final class Written {

    private Written() {
    }

    private static final String CELL_GROUP =
            "__typename id groupId payload adPayload groupRecommendationContext cells crosspostCells";

    private static final String COMMENT =
            "__typename id createdAt score content voteState postInfo commentStats";

    public static final String[] KINDS = {
            "MetadataCell | isOverflowButtonHidden statusIndicators | __typename id createdAt authorName color"
                    + " detailsString detailsLink iconPath iconShape isJoinButtonShown joinSubredditId"
                    + " isOverflowButtonHidden mediaPath mediaDomain isRecommended statusIndicators"
                    + " isBrandAffiliate modUserNoteLabel trend",
            "TitleCell | title isVisited | __typename id title isVisited",
            "IndicatorsCell | indicators isShowDevPlatformPrivacyLink | __typename id appCategories indicators"
                    + " isShowDevPlatformPrivacyLink",
            "PreviewTextCell | text isRead | __typename id text isRead",
            "ImageCell | media interestTags | __typename id media",
            "LinkCell | path domain media | __typename id path domain media",
            "ActionCell | isScoreHidden isShareButtonHidden | __typename id isScoreHidden isModeratable commentCount"
                    + " score voteState shareCount crosspostCount isCrosspostable isTranslatable isTranslated"
                    + " goldenUpvoteInfo isShareButtonHidden",
            "CellMediaSource | isObfuscated obfuscatedPath | __typename path isObfuscated obfuscatedPath size",
            // The app reads a group of cells in two goes.
            "CellGroup | groupId crosspostCells | " + CELL_GROUP,
            "CellGroup | adPayload cells | " + CELL_GROUP,
            // And a comment as well.
            "Comment | createdAt score content voteState | " + COMMENT,
            "Comment | commentStats | " + COMMENT,
    };
}

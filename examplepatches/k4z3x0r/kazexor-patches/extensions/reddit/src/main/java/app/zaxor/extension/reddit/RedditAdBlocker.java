// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditAdBlocker.java
// Java / Android API 26+ / GraphQL & Search Ad/Telemetry Filter for Reddit X0R
// Portions derived from jkennethcarino/adobo (GPL-3.0).

package app.zaxor.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class RedditAdBlocker {

    private interface AdFilter {
        boolean test(JSONObject item) throws JSONException;
    }

    private static final String APOLLO_OPERATION_HEADER = "X-APOLLO-OPERATION-NAME";
    private static final String PDP_COMMENTS_ADS_OP = "PdpCommentsAds";
    private static final String DATA = "data";
    private static final String ELEMENTS = "elements";
    private static final String EDGES = "edges";
    private static final String NODE = "node";
    private static final String AD_PAYLOAD = "adPayload";
    private static final String GROUP_RECOMMENDATION_CONTEXT = "groupRecommendationContext";
    private static final String GROUP_RECOMMENDATION_TYPE_ID = "typeIdentifier";
    private static final String CELL_TYPE_NAME = "__typename";
    private static final String CELL_RECOMMENDATION_CONTEXT_CALL = "RichtextRecommendationContextCell";
    private static final String TYPE_ID_GAMES = "dev_platform";
    private static final String SEARCH_RECOMMENDATION = "recommendation";
    private static final String SEARCH_TRENDING_QUERIES = "trendingQueries";
    private static final String SEARCH_IS_PROMOTED = "isPromoted";

    private static final Set<String> FEEDS = new HashSet<>(Arrays.asList(
            "homeV3", "popularV3", "allV3", "customFeedV3", "subredditV3"
    ));

    private static final Set<String> NODE_CELLS = new HashSet<>(Arrays.asList(
            "cells", "crosspostCells"
    ));

    private static final Set<String> AD_CELLS = new HashSet<>(Arrays.asList(
            "AdBrandLiftStudyCell",
            "AdFreeFormCell",
            "AdGalleryCell",
            "AdLlmPostSuggestionsCell",
            "AdMetadataCell",
            "AdPromotedCommunityPostCell",
            "AdSpotlightVideoCell",
            "AdSupplementaryTextCell",
            "AppInstallCallToActionCell",
            "CallToActionCell",
            "MerchandisingUnitCell"
    ));

    private static final Set<String> BLOCKED_HOSTS = new HashSet<>(Arrays.asList(
            "alb.reddit.com",
            "e.reddit.com",
            "w3-reporting.reddit.com",
            "api2.branch.io"
    ));

    private RedditAdBlocker() {
    }

    public static boolean isHostOrOperationBlocked(String host, String apolloOp) {
        if (!RedditSettings.isFeatureActive(RedditPatchFeature.REMOVE_ADS_TELEMETRY)) {
            return false;
        }
        if (host != null && BLOCKED_HOSTS.contains(host.toLowerCase(Locale.ROOT))) {
            return true;
        }
        return PDP_COMMENTS_ADS_OP.equals(apolloOp);
    }

    public static String removeAds(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) return jsonString;
        if (!RedditSettings.isFeatureActive(RedditPatchFeature.REMOVE_ADS_TELEMETRY)) {
            return jsonString;
        }
        try {
            JSONObject response = new JSONObject(jsonString);
            JSONObject data = response.optJSONObject(DATA);
            if (data != null) {
                JSONObject searchRecommendation = searchRecommendationOf(data);
                if (searchRecommendation != null) {
                    removeSearchAds(searchRecommendation);
                } else {
                    removeFeedAds(data);
                }
            }
            return response.toString();
        } catch (Throwable ignored) {
            return jsonString;
        }
    }

    private static JSONObject nodeOf(JSONObject edge) {
        return edge.optJSONObject(NODE);
    }

    private static JSONObject contextOf(JSONObject edge) {
        JSONObject node = nodeOf(edge);
        return node == null ? null : node.optJSONObject(GROUP_RECOMMENDATION_CONTEXT);
    }

    private static boolean isAd(JSONObject edge) {
        JSONObject node = nodeOf(edge);
        if (node == null) return false;
        return (node.has(AD_PAYLOAD) && !node.isNull(AD_PAYLOAD)) || isAdCell(node);
    }

    private static boolean isAdCell(JSONObject node) {
        for (String nodeCell : NODE_CELLS) {
            JSONArray cells = node.optJSONArray(nodeCell);
            if (cells == null) continue;
            for (int i = 0; i < cells.length(); i++) {
                JSONObject cell = cells.optJSONObject(i);
                if (cell != null && AD_CELLS.contains(cell.optString(CELL_TYPE_NAME))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isGameRecommendation(JSONObject edge) {
        JSONObject context = contextOf(edge);
        return context != null && TYPE_ID_GAMES.equalsIgnoreCase(context.optString(GROUP_RECOMMENDATION_TYPE_ID));
    }

    private static JSONObject searchRecommendationOf(JSONObject data) {
        JSONObject rec = data.optJSONObject(SEARCH_RECOMMENDATION);
        if (rec == null || !rec.has(SEARCH_TRENDING_QUERIES)) return null;
        return rec;
    }

    private static JSONArray filter(JSONArray items, AdFilter keep) throws JSONException {
        JSONArray result = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null && keep.test(item)) result.put(item);
        }
        return result;
    }

    private static void removeFeedAds(JSONObject data) throws JSONException {
        for (String feed : FEEDS) {
            if (!data.has(feed)) continue;
            JSONObject elements = data.getJSONObject(feed).optJSONObject(ELEMENTS);
            JSONArray edges = elements == null ? null : elements.optJSONArray(EDGES);
            if (edges != null) {
                elements.put(EDGES, filter(edges, RedditAdBlocker::shouldKeepEdge));
            }
            break;
        }
    }

    private static boolean shouldKeepEdge(JSONObject edge) throws JSONException {
        if (isAd(edge) || isGameRecommendation(edge)) return false;
        removeRecommendationContextCell(edge);
        return true;
    }

    private static void removeRecommendationContextCell(JSONObject edge) throws JSONException {
        if (!edge.has(NODE) || contextOf(edge) == null) return;
        JSONObject node = edge.getJSONObject(NODE);
        node.put(GROUP_RECOMMENDATION_CONTEXT, JSONObject.NULL);
        for (String nodeCell : NODE_CELLS) {
            JSONArray cells = node.optJSONArray(nodeCell);
            if (cells != null) {
                node.put(nodeCell, filter(cells, cell -> !CELL_RECOMMENDATION_CONTEXT_CALL.equals(cell.optString(CELL_TYPE_NAME))));
            }
        }
    }

    private static void removeSearchAds(JSONObject recommendation) throws JSONException {
        JSONObject trending = recommendation.getJSONObject(SEARCH_TRENDING_QUERIES);
        JSONArray edges = trending.optJSONArray(EDGES);
        if (edges != null) {
            trending.put(EDGES, filter(edges, edge -> {
                JSONObject node = edge.optJSONObject(NODE);
                return node == null || !node.optBoolean(SEARCH_IS_PROMOTED, false);
            }));
        }
    }

    public static String apolloOperationHeaderName() {
        return APOLLO_OPERATION_HEADER;
    }
}

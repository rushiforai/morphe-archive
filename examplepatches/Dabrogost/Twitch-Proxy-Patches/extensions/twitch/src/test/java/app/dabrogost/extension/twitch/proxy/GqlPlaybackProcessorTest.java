package app.dabrogost.extension.twitch.proxy;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GqlPlaybackProcessorTest {

    @Test
    public void targetsOnlyPostGqlEndpoint() {
        assertTrue(GqlPlaybackProcessor.isTargetGqlRequest("POST", "https://gql.twitch.tv/gql"));
        assertTrue(GqlPlaybackProcessor.isTargetGqlRequest("POST", "https://gql.twitch.tv./gql"));
        assertTrue(GqlPlaybackProcessor.isTargetGqlRequest("post", "https://gql.twitch.tv/gql?foo=1"));
        assertFalse(GqlPlaybackProcessor.isTargetGqlRequest("GET", "https://gql.twitch.tv/gql"));
        assertFalse(GqlPlaybackProcessor.isTargetGqlRequest("POST", "https://gql.twitch.tv/integrity"));
        assertFalse(GqlPlaybackProcessor.isTargetGqlRequest("POST", "https://passport.twitch.tv/protected_login"));
    }

    @Test
    public void classifiesPureHybridAndNormalOperations() throws Exception {
        assertEquals(
                GqlPlaybackProcessor.PlanMode.STRIP_AUTH_ONLY,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"operationName\":\"StreamAccessTokenQuery\",\"variables\":{\"login\":\"x\"}}"
                ).mode
        );
        assertEquals(
                GqlPlaybackProcessor.PlanMode.STRIP_AUTH_ONLY,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"operationName\":\"VodAccessTokenQuery\",\"variables\":{\"id\":\"123\"}}"
                ).mode
        );
        assertEquals(
                GqlPlaybackProcessor.PlanMode.STRIP_AUTH_ONLY,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"operationName\":\"PrefetchPlaybackAccessToken\",\"variables\":{}}"
                ).mode
        );
        assertEquals(
                GqlPlaybackProcessor.PlanMode.STRIP_AUTH_ONLY,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"query\":\"query X { streamPlaybackAccessToken(channelName:\\\"a\\\") { value signature } }\"}"
                ).mode
        );
        assertEquals(
                GqlPlaybackProcessor.PlanMode.PASS_THROUGH,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"operationName\":\"FollowInSearchMutation\",\"query\":\"mutation FollowInSearchMutation { ... ClipModelFragment playbackAccessToken ... }\"}"
                ).mode
        );
        assertEquals(
                GqlPlaybackProcessor.PlanMode.PASS_THROUGH,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"operationName\":\"ProfileHomeQuery\",\"query\":\"query ProfileHomeQuery { ... ClipModelFragment playbackAccessToken ... }\"}"
                ).mode
        );

        GqlPlaybackProcessor.Plan feedPlan = GqlPlaybackProcessor.analyzeRequestBody(
                "{\"operationName\":\"FeedItems\",\"variables\":{\"includePlaybackAccessToken\":true,\"first\":10}}"
        );
        assertEquals(GqlPlaybackProcessor.PlanMode.REWRITE_AUTH_ONLY, feedPlan.mode);
        JSONObject rewritten = new JSONObject(
                new String(feedPlan.rewrittenAuthBody, StandardCharsets.UTF_8)
        );
        assertFalse(rewritten.getJSONObject("variables").getBoolean("includePlaybackAccessToken"));
        assertEquals(10, rewritten.getJSONObject("variables").getInt("first"));

        GqlPlaybackProcessor.Plan browsePlan = GqlPlaybackProcessor.analyzeRequestBody(
                "{\"operationName\":\"BrowseCategoryStreams\",\"variables\":{\"withPreviewToken\":true,\"limit\":20}}"
        );
        assertEquals(GqlPlaybackProcessor.PlanMode.REWRITE_AUTH_ONLY, browsePlan.mode);
        JSONObject browseRewritten = new JSONObject(
                new String(browsePlan.rewrittenAuthBody, StandardCharsets.UTF_8)
        );
        assertFalse(browseRewritten.getJSONObject("variables").getBoolean("withPreviewToken"));
        assertEquals(20, browseRewritten.getJSONObject("variables").getInt("limit"));

        assertEquals(
                GqlPlaybackProcessor.PlanMode.DUAL_FETCH_SINGLE_THEATRE,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"operationName\":\"TheatrePortalPreloadQuery\",\"variables\":{\"channelLogin\":\"shroud\"}}"
                ).mode
        );

        assertEquals(
                GqlPlaybackProcessor.PlanMode.SCRUB_DISCOVERY_RESPONSE,
                GqlPlaybackProcessor.analyzeRequestBody(
                        "{\"operationName\":\"MwebDiscoveryFeedPreloadQuery\",\"variables\":{}}"
                ).mode
        );
    }

    @Test
    public void scrubsDiscoveryFeedStreamTokensWhileKeepingClipsAndUserData() throws Exception {
        String discoveryResp = "{"
                + "\"data\":{"
                + "  \"currentUser\":{\"id\":\"42\"},"
                + "  \"feedItems\":{"
                + "    \"edges\":["
                + "      {\"node\":{\"__typename\":\"FeedStream\",\"content\":{\"id\":\"s1\",\"playbackAccessToken\":{\"value\":\"auth_tok\",\"signature\":\"auth_sig\"}}}},"
                + "      {\"node\":{\"__typename\":\"FeedClip\",\"content\":{\"id\":\"c1\",\"playbackAccessToken\":{\"value\":\"clip_tok\",\"signature\":\"clip_sig\"}}}},"
                + "      {\"node\":{\"__typename\":\"FeedShelf\",\"items\":["
                + "        {\"__typename\":\"FeedStream\",\"content\":{\"id\":\"s2\",\"playbackAccessToken\":{\"value\":\"shelf_tok\",\"signature\":\"shelf_sig\"}}}"
                + "      ]}}"
                + "    ]"
                + "  }"
                + "}}";

        GqlPlaybackProcessor.Plan plan = GqlPlaybackProcessor.analyzeRequestBody(
                "{\"operationName\":\"MwebDiscoveryFeedPreloadQuery\",\"variables\":{}}"
        );
        String scrubbed = GqlPlaybackProcessor.scrubDiscoveryFeedResponse(discoveryResp, plan);
        assertNotNull(scrubbed);

        JSONObject root = new JSONObject(scrubbed);
        JSONObject data = root.getJSONObject("data");
        assertEquals("42", data.getJSONObject("currentUser").getString("id"));
        JSONArray edges = data.getJSONObject("feedItems").getJSONArray("edges");
        // FeedStream token scrubbed (optJSONObject returns null)
        assertNull(edges.getJSONObject(0).getJSONObject("node")
                .getJSONObject("content").optJSONObject("playbackAccessToken"));
        // FeedClip token untouched
        assertEquals("clip_sig", edges.getJSONObject(1).getJSONObject("node")
                .getJSONObject("content").getJSONObject("playbackAccessToken").getString("signature"));
        // FeedShelf nested FeedStream token scrubbed
        assertNull(edges.getJSONObject(2).getJSONObject("node")
                .getJSONArray("items").getJSONObject(0)
                .getJSONObject("content").optJSONObject("playbackAccessToken"));
    }

    @Test
    public void splicesSingleTheatrePreloadAndFailsOpenWhenAnonMissing() throws Exception {
        String authResp = "{"
                + "\"data\":{"
                + "  \"streamPlaybackAccessToken\":{\"value\":\"{\\\"user_id\\\":999}\",\"signature\":\"authsig\"},"
                + "  \"user\":{\"self\":{\"isFollowing\":true,\"subscriptionBenefit\":{\"tier\":\"1000\"}}}"
                + "}}";
        String anonResp = "{"
                + "\"data\":{"
                + "  \"streamPlaybackAccessToken\":{\"value\":\"{\\\"user_id\\\":null}\",\"signature\":\"anonsig\"}"
                + "}}";

        String spliced = GqlPlaybackProcessor.spliceTheatrePreloadResponse(authResp, anonResp);
        assertNotNull(spliced);
        JSONObject data = new JSONObject(spliced).getJSONObject("data");
        assertEquals("anonsig", data.getJSONObject("streamPlaybackAccessToken").getString("signature"));
        assertTrue(data.getJSONObject("user").getJSONObject("self").getBoolean("isFollowing"));

        // If anonymous response lacks a token, auth token remains intact (fail-open).
        String failedAnon = "{\"data\":{\"streamPlaybackAccessToken\":null}}";
        String failOpen = GqlPlaybackProcessor.spliceTheatrePreloadResponse(authResp, failedAnon);
        assertNotNull(failOpen);
        assertEquals(
                "authsig",
                new JSONObject(failOpen).getJSONObject("data")
                        .getJSONObject("streamPlaybackAccessToken")
                        .getString("signature")
        );
    }

    @Test
    public void splitsAndMergesMixedBatchPreservingExactIndicesAndDiscoveryScrub() throws Exception {
        String batch = "["
                + "{\"operationName\":\"Shelves\",\"variables\":{}},"
                + "{\"operationName\":\"PrefetchPlaybackAccessToken\",\"variables\":{\"channel\":\"a\"}},"
                + "{\"operationName\":\"TheatrePortalPreloadQuery\",\"variables\":{\"channel\":\"b\"}},"
                + "{\"operationName\":\"FeedItems\",\"variables\":{\"includePlaybackAccessToken\":true}},"
                + "{\"operationName\":\"StreamAccessTokenQuery\",\"variables\":{\"channel\":\"c\"}},"
                + "{\"operationName\":\"MwebDiscoveryFeedPreloadQuery\",\"variables\":{}}"
                + "]";

        GqlPlaybackProcessor.Plan plan = GqlPlaybackProcessor.analyzeRequestBody(batch);
        assertEquals(GqlPlaybackProcessor.PlanMode.SPLIT_BATCH, plan.mode);
        assertEquals(6, plan.totalBatchSize);

        JSONArray authBatch = new JSONArray(
                new String(plan.rewrittenAuthBody, StandardCharsets.UTF_8)
        );
        JSONArray anonBatch = new JSONArray(
                new String(plan.anonBatchBody, StandardCharsets.UTF_8)
        );
        // Auth batch: 0 (Shelves), 2 (Theatre), 3 (FeedItems w/ false), 5 (MwebDiscoveryFeedPreloadQuery)
        assertEquals(4, authBatch.length());
        assertEquals("Shelves", authBatch.getJSONObject(0).getString("operationName"));
        assertEquals("TheatrePortalPreloadQuery", authBatch.getJSONObject(1).getString("operationName"));
        assertEquals("FeedItems", authBatch.getJSONObject(2).getString("operationName"));
        assertFalse(authBatch.getJSONObject(2).getJSONObject("variables").getBoolean("includePlaybackAccessToken"));
        assertEquals("MwebDiscoveryFeedPreloadQuery", authBatch.getJSONObject(3).getString("operationName"));

        // Anon batch: 1 (Prefetch), 2 companion (Theatre), 4 (StreamAccessTokenQuery)
        assertEquals(3, anonBatch.length());
        assertEquals("PrefetchPlaybackAccessToken", anonBatch.getJSONObject(0).getString("operationName"));
        assertEquals("TheatrePortalPreloadQuery", anonBatch.getJSONObject(1).getString("operationName"));
        assertEquals("StreamAccessTokenQuery", anonBatch.getJSONObject(2).getString("operationName"));

        String authResp = "["
                + "{\"data\":{\"shelves\":\"logged_in\"}},"
                + "{\"data\":{\"streamPlaybackAccessToken\":{\"value\":\"u\",\"signature\":\"old_sig\"},\"user\":{\"self\":{\"follow\":true}}}},"
                + "{\"data\":{\"feed\":[\"ok\"]}},"
                + "{\"data\":{\"feedItems\":{\"edges\":[{\"node\":{\"__typename\":\"FeedStream\",\"content\":{\"playbackAccessToken\":{\"value\":\"v\",\"signature\":\"s\"}}}}]}}}"
                + "]";
        String anonResp = "["
                + "{\"data\":{\"streamPlaybackAccessToken\":{\"value\":\"null_p\",\"signature\":\"sig_p\"}}},"
                + "{\"data\":{\"streamPlaybackAccessToken\":{\"value\":\"null_t\",\"signature\":\"sig_t\"}}},"
                + "{\"data\":{\"streamPlaybackAccessToken\":{\"value\":\"null_s\",\"signature\":\"sig_s\"}}}"
                + "]";

        String mergedStr = GqlPlaybackProcessor.mergeBatchResponses(authResp, anonResp, plan);
        assertNotNull(mergedStr);
        JSONArray merged = new JSONArray(mergedStr);
        assertEquals(6, merged.length());
        assertEquals("logged_in", merged.getJSONObject(0).getJSONObject("data").getString("shelves"));
        assertEquals("sig_p", merged.getJSONObject(1).getJSONObject("data").getJSONObject("streamPlaybackAccessToken").getString("signature"));
        JSONObject mergedTheatre = merged.getJSONObject(2).getJSONObject("data");
        assertEquals("sig_t", mergedTheatre.getJSONObject("streamPlaybackAccessToken").getString("signature"));
        assertTrue(mergedTheatre.getJSONObject("user").getJSONObject("self").getBoolean("follow"));
        assertEquals("ok", merged.getJSONObject(3).getJSONObject("data").getJSONArray("feed").getString(0));
        assertEquals("sig_s", merged.getJSONObject(4).getJSONObject("data").getJSONObject("streamPlaybackAccessToken").getString("signature"));
        assertNull(merged.getJSONObject(5).getJSONObject("data")
                .getJSONObject("feedItems").getJSONArray("edges")
                .getJSONObject(0).getJSONObject("node")
                .getJSONObject("content").optJSONObject("playbackAccessToken"));

        assertNull(GqlPlaybackProcessor.mergeBatchResponses("[{}]", anonResp, plan));
    }

    @Test
    public void routesGeoRequestInfoQueriesAnonymouslyAndSplitsOutOfBatches() throws Exception {
        String[] geoOps = {
                "{\"operationName\":\"GetViewerGeoCountry\",\"query\":\"query GetViewerGeoCountry { requestInfo { countryCodeAlpha2 } }\"}",
                "{\"operationName\":\"IpCountryCodeQuery\",\"query\":\"query IpCountryCodeQuery { requestInfo { countryCodeAlpha2 } }\"}",
                "{\"operationName\":\"NetworkIpQuery\",\"query\":\"query NetworkIpQuery { requestInfo { ipAddress } }\"}",
                "{\"operationName\":\"VaesAdTagRequestInfoQuery\",\"query\":\"query VaesAdTagRequestInfoQuery { requestInfo { countryCode ipAddress } }\"}"
        };
        for (String body : geoOps) {
            GqlPlaybackProcessor.Plan plan = GqlPlaybackProcessor.analyzeRequestBody(body);
            assertEquals(GqlPlaybackProcessor.PlanMode.STRIP_AUTH_ONLY, plan.mode);
        }

        // Batched with an authenticated home query: geo query splits into anon proxied batch while
        // the authenticated query stays direct.
        String batch = "["
                + "{\"operationName\":\"HomeShelvesQuery\",\"variables\":{}},"
                + "{\"operationName\":\"GetViewerGeoCountry\",\"query\":\"query GetViewerGeoCountry { requestInfo { countryCodeAlpha2 } }\"}"
                + "]";
        GqlPlaybackProcessor.Plan split = GqlPlaybackProcessor.analyzeRequestBody(batch);
        assertEquals(GqlPlaybackProcessor.PlanMode.SPLIT_BATCH, split.mode);
        JSONArray authBatch = new JSONArray(new String(split.rewrittenAuthBody, StandardCharsets.UTF_8));
        JSONArray anonBatch = new JSONArray(new String(split.anonBatchBody, StandardCharsets.UTF_8));
        assertEquals(1, authBatch.length());
        assertEquals("HomeShelvesQuery", authBatch.getJSONObject(0).getString("operationName"));
        assertEquals(1, anonBatch.length());
        assertEquals("GetViewerGeoCountry", anonBatch.getJSONObject(0).getString("operationName"));
    }
}

package app.dabrogost.extension.twitch.gql;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GqlFeedFilterTest {
    private static GqlFeedFilter.Flags flags(
            boolean stories,
            boolean turbo,
            boolean continueWatching,
            boolean offline,
            boolean promo,
            boolean leaderboard,
            boolean extIcons,
            boolean extPanels,
            boolean extOverlays
    ) {
        return new GqlFeedFilter.Flags(
                stories,
                turbo,
                continueWatching,
                offline,
                promo,
                leaderboard,
                extIcons,
                extPanels,
                extOverlays
        );
    }

    @Test
    public void targetUrlCheck() {
        assertTrue(GqlFeedFilter.isTargetGqlRequest("POST", "https://gql.twitch.tv/gql"));
        assertTrue(GqlFeedFilter.isTargetGqlRequest("POST", "https://gql-1up7d8v0zlno210x.twitch.tv/gql"));
        assertFalse(GqlFeedFilter.isTargetGqlRequest("GET", "https://gql.twitch.tv/gql"));
        assertFalse(GqlFeedFilter.isTargetGqlRequest("POST", "https://api.twitch.tv/gql"));
    }

    @Test
    public void filtersStoriesInLiveAndPreloadedResponses() throws Exception {
        GqlFeedFilter.Flags f = flags(true, false, false, false, false, false, false, false, false);

        String req = "{\"operationName\":\"StoryShelfPreviews\"}";
        assertTrue(GqlFeedFilter.shouldInspectRequest(req, f));
        assertFalse(GqlFeedFilter.shouldInspectRequest("{\"operationName\":\"PlaybackAccessToken\"}", f));

        String resp = "{\"data\":{\"storyPreviewsWithOrder\":{\"previews\":[{\"id\":\"1\"}],\"hasNextPage\":true,\"isFresh\":true}}}";
        String out = GqlFeedFilter.filterResponseJson(req, resp, f);
        assertNotNull(out);
        JSONObject parsed = new JSONObject(out).getJSONObject("data").getJSONObject("storyPreviewsWithOrder");
        assertEquals(0, parsed.getJSONArray("previews").length());
        assertFalse(parsed.getBoolean("hasNextPage"));

        String preload = "{\"data\":{\"feedItems\":{\"edges\":[]},\"storyPreviewsWithOrder\":{\"previews\":[{\"id\":\"s1\"}],\"hasNextPage\":true},\"storiesCreationAccess\":{\"eligibilities\":[\"CREATE\"]}}}";
        String filteredPreload = GqlFeedFilter.filterPreloadedFeedJson(preload, f);
        JSONObject pData = new JSONObject(filteredPreload).getJSONObject("data");
        assertEquals(0, pData.getJSONObject("storyPreviewsWithOrder").getJSONArray("previews").length());
        assertEquals(0, pData.getJSONObject("storiesCreationAccess").getJSONArray("eligibilities").length());
    }

    @Test
    public void filtersFollowingTurboContinueWatchingAndOfflineInBatch() throws Exception {
        GqlFeedFilter.Flags f = flags(false, true, true, true, false, false, false, false, false);

        String req = "["
                + "{\"operationName\":\"TurboUpsellButton\"},"
                + "{\"operationName\":\"ContinueWatchingFeedVod\"},"
                + "{\"operationName\":\"MwebFollowedOfflineChannelsQuery\"},"
                + "{\"operationName\":\"MWebTurboSubscriptionProduct\"}"
                + "]";
        assertTrue(GqlFeedFilter.shouldInspectRequest(req, f));

        String resp = "["
                + "{\"data\":{\"subscriptionProduct\":{\"id\":\"turbo\",\"offers\":[{\"id\":\"o1\",\"eligibility\":{\"isEligible\":true}}]}}},"
                + "{\"data\":{\"currentUser\":{\"id\":\"u1\",\"viewedVideos\":{\"edges\":[{\"node\":{\"id\":\"v1\"}}]}}}},"
                + "{\"data\":{\"user\":{\"id\":\"u1\",\"follows\":{\"pageInfo\":{\"hasNextPage\":true,\"endCursor\":\"c1\"},\"edges\":[{\"node\":{\"id\":\"off1\"}}]}}}},"
                + "{\"data\":{\"subscriptionProduct\":{\"id\":\"turbo\",\"offers\":[{\"id\":\"settings-offer\"}]}}}"
                + "]";
        String out = GqlFeedFilter.filterResponseJson(req, resp, f);
        assertNotNull(out);
        JSONArray arr = new JSONArray(out);
        assertEquals(0, arr.getJSONObject(0).getJSONObject("data").getJSONObject("subscriptionProduct").getJSONArray("offers").length());
        assertEquals(0, arr.getJSONObject(1).getJSONObject("data").getJSONObject("currentUser").getJSONObject("viewedVideos").getJSONArray("edges").length());
        JSONObject offlineFollows = arr.getJSONObject(2).getJSONObject("data").getJSONObject("user").getJSONObject("follows");
        assertEquals(0, offlineFollows.getJSONArray("edges").length());
        assertFalse(offlineFollows.getJSONObject("pageInfo").getBoolean("hasNextPage"));
        // Settings Turbo query must remain untouched
        assertEquals(1, arr.getJSONObject(3).getJSONObject("data").getJSONObject("subscriptionProduct").getJSONArray("offers").length());
    }

    @Test
    public void filtersPromoBannersAndLeaderboards() throws Exception {
        GqlFeedFilter.Flags f = flags(false, false, false, false, true, true, false, false, false);

        String promoReq = "{\"operationName\":\"CreatorLedPromoStatus\"}";
        String promoResp = "{\"data\":{\"user\":{\"channel\":{\"creatorPromotion\":{\"currentActivation\":{\"id\":\"act1\"}}}}}}";
        String promoOut = GqlFeedFilter.filterResponseJson(promoReq, promoResp, f);
        assertNotNull(promoOut);
        assertTrue(new JSONObject(promoOut).getJSONObject("data").getJSONObject("user")
                .getJSONObject("channel").getJSONObject("creatorPromotion").isNull("currentActivation"));

        String lbReq = "{\"operationName\":\"ChannelLeaderboards\"}";
        String lbResp = "{\"data\":{\"user\":{\"settings\":{\"leaderboard\":{\"isCheerEnabled\":true,\"isSubGiftEnabled\":true,\"isClipEnabled\":true}},"
                + "\"channel\":{\"leaderboardSet\":{\"bits\":{\"items\":{\"edges\":[{\"node\":{}}]}},\"subGift\":{\"items\":{\"edges\":[{\"node\":{}}]}}}}}}}";
        String lbOut = GqlFeedFilter.filterResponseJson(lbReq, lbResp, f);
        assertNotNull(lbOut);
        JSONObject user = new JSONObject(lbOut).getJSONObject("data").getJSONObject("user");
        assertFalse(user.getJSONObject("settings").getJSONObject("leaderboard").getBoolean("isSubGiftEnabled"));
        assertEquals(0, user.getJSONObject("channel").getJSONObject("leaderboardSet")
                .getJSONObject("subGift").getJSONObject("items").getJSONArray("edges").length());
    }

    @Test
    public void filtersExtensionsAllOrByAnchor() throws Exception {
        String req = "{\"operationName\":\"MobileExtensionsForChannel\"}";
        String resp = "{\"data\":{\"user\":{\"channel\":{\"selfInstalledExtensions\":["
                + "{\"installation\":{\"activationConfig\":{\"anchor\":\"video_overlay\"}}},"
                + "{\"installation\":{\"activationConfig\":{\"anchor\":\"panel\"}}}"
                + "]}}}}";

        // Video overlays only
        GqlFeedFilter.Flags overlayOnly = flags(false, false, false, false, false, false, false, false, true);
        String outOverlayOnly = GqlFeedFilter.filterResponseJson(req, resp, overlayOnly);
        assertNotNull(outOverlayOnly);
        JSONArray kept = new JSONObject(outOverlayOnly).getJSONObject("data").getJSONObject("user")
                .getJSONObject("channel").getJSONArray("selfInstalledExtensions");
        assertEquals(1, kept.length());
        assertEquals("panel", kept.getJSONObject(0).getJSONObject("installation")
                .getJSONObject("activationConfig").getString("anchor"));

        // All extensions hidden
        GqlFeedFilter.Flags allExt = flags(false, false, false, false, false, false, true, true, true);
        String outAll = GqlFeedFilter.filterResponseJson(req, resp, allExt);
        assertNotNull(outAll);
        assertEquals(0, new JSONObject(outAll).getJSONObject("data").getJSONObject("user")
                .getJSONObject("channel").getJSONArray("selfInstalledExtensions").length());

        // Disabled passes through untouched (returns null)
        GqlFeedFilter.Flags none = flags(false, false, false, false, false, false, false, false, false);
        assertNull(GqlFeedFilter.filterResponseJson(req, resp, none));
    }

    @Test
    public void filtersResumeWatchingAndFollowedFeedContinueWatchingQueries() throws Exception {
        GqlFeedFilter.Flags f = flags(false, false, true, false, false, false, false, false, false);

        for (String opName : new String[]{
                "ResumeWatchingVideosQuery",
                "DiscoveryFeedFollowedLiveChannels",
                "TabletHomeRowChannelRecsQuery",
                "ContinueWatchingFeedVod"
        }) {
            String req = "{\"operationName\":\"" + opName + "\",\"extensions\":{\"persistedQuery\":{\"version\":1}}}";
            assertTrue("Should inspect " + opName, GqlFeedFilter.shouldInspectRequest(req, f));

            String resp = "{\"data\":{\"currentUser\":{\"viewedVideos\":{\"edges\":[{\"node\":{\"id\":\"v1\"}}]}}}}";
            String out = GqlFeedFilter.filterResponseJson(req, resp, f);
            assertNotNull("Should filter " + opName, out);
            assertEquals(
                    0,
                    new JSONObject(out)
                            .getJSONObject("data")
                            .getJSONObject("currentUser")
                            .getJSONObject("viewedVideos")
                            .getJSONArray("edges")
                            .length()
            );
        }
    }

    @Test
    public void filtersHomeRecapsQueriesAndFeedRecapItemsWithoutAffectingStories() throws Exception {
        GqlFeedFilter.Flags recapsOnly = new GqlFeedFilter.Flags(
                false, true, false, false, false, false, false, false, false, false
        );

        // 1. Both React Native (AnnouncementsRecapsBar) and native (AnnouncementsRecapsBarQuery)
        for (String opName : new String[]{"AnnouncementsRecapsBar", "AnnouncementsRecapsBarQuery"}) {
            String req = "{\"operationName\":\"" + opName + "\",\"variables\":{\"limit\":20}}";
            assertTrue("Should inspect " + opName, GqlFeedFilter.shouldInspectRequest(req, recapsOnly));

            String resp = "{\"data\":{\"announcementsRecapsBar\":{"
                    + "\"creatorSelfRecap\":{\"id\":\"self-1\",\"title\":\"My Recap\"},"
                    + "\"items\":[{\"channel\":{\"login\":\"caseoh_\"},\"content\":{\"__typename\":\"Recap\",\"id\":\"r1\"}}]"
                    + "}}}";
            String out = GqlFeedFilter.filterResponseJson(req, resp, recapsOnly);
            assertNotNull("Should filter " + opName, out);
            JSONObject bar = new JSONObject(out).getJSONObject("data").getJSONObject("announcementsRecapsBar");
            assertTrue(bar.isNull("creatorSelfRecap"));
            assertEquals(0, bar.getJSONArray("items").length());
        }

        // 2. RecapsPreviews is cleared when hideRecaps=true, while StoryShelfPreviews stays untouched
        String recapsPrevReq = "{\"operationName\":\"RecapsPreviews\"}";
        assertTrue(GqlFeedFilter.shouldInspectRequest(recapsPrevReq, recapsOnly));
        String recapsPrevResp = "{\"data\":{\"storyPreviewsWithOrder\":{\"previews\":[{\"id\":\"rp1\"}],\"hasNextPage\":true}}}";
        String recapsPrevOut = GqlFeedFilter.filterResponseJson(recapsPrevReq, recapsPrevResp, recapsOnly);
        assertNotNull(recapsPrevOut);
        JSONObject rpObj = new JSONObject(recapsPrevOut).getJSONObject("data").getJSONObject("storyPreviewsWithOrder");
        assertEquals(0, rpObj.getJSONArray("previews").length());
        assertFalse(rpObj.getBoolean("hasNextPage"));

        String storiesReq = "{\"operationName\":\"StoryShelfPreviews\"}";
        assertFalse(GqlFeedFilter.shouldInspectRequest(storiesReq, recapsOnly));
        assertNull(GqlFeedFilter.filterResponseJson(storiesReq, recapsPrevResp, recapsOnly));

        // 3. FeedItems removes FeedRecap edges while preserving FeedStream edges
        String feedReq = "{\"operationName\":\"FeedItems\"}";
        assertTrue(GqlFeedFilter.shouldInspectRequest(feedReq, recapsOnly));
        String feedResp = "{\"data\":{\"feedItems\":{\"edges\":["
                + "{\"node\":{\"__typename\":\"FeedRecap\",\"id\":\"fr1\"}},"
                + "{\"node\":{\"__typename\":\"FeedItem\",\"item\":{\"__typename\":\"FeedRecap\",\"id\":\"fr2\"}}},"
                + "{\"node\":{\"__typename\":\"FeedItem\",\"item\":{\"__typename\":\"FeedStream\",\"id\":\"fs1\"}}}"
                + "]}}}";
        String feedOut = GqlFeedFilter.filterResponseJson(feedReq, feedResp, recapsOnly);
        assertNotNull(feedOut);
        JSONArray edges = new JSONObject(feedOut).getJSONObject("data")
                .getJSONObject("feedItems").getJSONArray("edges");
        assertEquals(1, edges.length());
        assertEquals("fs1", edges.getJSONObject(0).getJSONObject("node").getJSONObject("item").getString("id"));
    }

    @Test
    public void filtersHypeTrainGqlAndHermesPubSubMessages() throws Exception {
        GqlFeedFilter.Flags hypeOnly = new GqlFeedFilter.Flags(
                false, false, false, false, false, false, false, true, false, false, false
        );

        // 1. Channel Hype Train queries (RN + Native)
        for (String opName : new String[]{"GetOngoingHypeTrain", "GetOngoingPinata", "GetHypeTrainExecution"}) {
            String req = "{\"operationName\":\"" + opName + "\",\"variables\":{\"channelID\":\"123\"}}";
            assertTrue("Should inspect " + opName, GqlFeedFilter.shouldInspectRequest(req, hypeOnly));

            String resp = "{\"data\":{\"user\":{\"id\":\"123\",\"channel\":{\"id\":\"123\",\"hypeTrain\":{"
                    + "\"execution\":{\"id\":\"ht-1\",\"isActive\":true},"
                    + "\"approaching\":{\"id\":\"app-1\"}"
                    + "}}}}}";
            String out = GqlFeedFilter.filterResponseJson(req, resp, hypeOnly);
            assertNotNull("Should filter " + opName, out);
            JSONObject ht = new JSONObject(out).getJSONObject("data").getJSONObject("user")
                    .getJSONObject("channel").getJSONObject("hypeTrain");
            assertTrue(ht.isNull("execution"));
            assertTrue(ht.isNull("approaching"));
        }

        // 2. Bulk active hype train statuses
        String bulkReq = "{\"operationName\":\"BulkAllActiveHypeTrainStatuses\"}";
        assertTrue(GqlFeedFilter.shouldInspectRequest(bulkReq, hypeOnly));
        String bulkResp = "{\"data\":{\"allActiveHypeTrainStatuses\":[{\"id\":\"ht-1\",\"level\":3}]}}";
        String bulkOut = GqlFeedFilter.filterResponseJson(bulkReq, bulkResp, hypeOnly);
        assertNotNull(bulkOut);
        assertEquals(0, new JSONObject(bulkOut).getJSONObject("data")
                .getJSONArray("allActiveHypeTrainStatuses").length());

        // 3. Live Hermes PubSub WebSocket notifications
        String wsHypeStart = "{\"type\":\"notification\",\"notification\":{\"type\":\"pubsub\","
                + "\"pubsub\":\"{\\\"type\\\":\\\"hype-train-start\\\",\\\"data\\\":{\\\"id\\\":\\\"ht-1\\\"}}\"}}";
        String wsHypeApproaching = "{\"type\":\"notification\",\"notification\":{\"type\":\"pubsub\","
                + "\"pubsub\":\"{\\\"type\\\":\\\"hype-train-approaching\\\",\\\"data\\\":{}}\"}}";
        String wsHypeRewards = "{\"type\":\"notification\",\"notification\":{\"type\":\"pubsub\","
                + "\"pubsub\":\"{\\\"type\\\":\\\"hype-train-rewards\\\",\\\"data\\\":{}}\"}}";
        String wsPinata = "{\"type\":\"notification\",\"notification\":{\"type\":\"pubsub\","
                + "\"pubsub\":\"{\\\"type\\\":\\\"pinata-update\\\",\\\"data\\\":{}}\"}}";
        String wsOtherPubsub = "{\"type\":\"notification\",\"notification\":{\"type\":\"pubsub\","
                + "\"pubsub\":\"{\\\"type\\\":\\\"POLL_CREATE\\\",\\\"data\\\":{}}\"}}";
        String wsChatIrc = "@badge-info=;badges= :user!user@user.tmi.twitch.tv PRIVMSG #chan :hype-train-start lol";
        String wsSubscribeAck = "{\"type\":\"subscribeResponse\",\"subscribeResponse\":{\"result\":\"ok\"}}";

        assertTrue(GqlFeedFilter.shouldDropWebSocketMessage(wsHypeStart, true));
        assertTrue(GqlFeedFilter.shouldDropWebSocketMessage(wsHypeApproaching, true));
        assertTrue(GqlFeedFilter.shouldDropWebSocketMessage(wsHypeRewards, true));
        assertTrue(GqlFeedFilter.shouldDropWebSocketMessage(wsPinata, true));
        assertFalse(GqlFeedFilter.shouldDropWebSocketMessage(wsHypeStart, false));
        assertFalse(GqlFeedFilter.shouldDropWebSocketMessage(wsOtherPubsub, true));
        assertFalse(GqlFeedFilter.shouldDropWebSocketMessage(wsChatIrc, true));
        assertFalse(GqlFeedFilter.shouldDropWebSocketMessage(wsSubscribeAck, true));
    }

    @Test
    public void matchesBannerDisplayAdEdgeUrlsOnly() {
        assertTrue(GqlFeedFilter.isBannerAdRequest("https://edge.ads.twitch.tv/ads/feeds?pid=1&afmt=FIRST_FEED_DISPLAY"));
        assertTrue(GqlFeedFilter.isBannerAdRequest("https://edge.ads.twitch.tv/ads/format?afmt=BDA&geoc=US"));
        assertTrue(GqlFeedFilter.isBannerAdRequest("https://edge.ads.twitch.tv/ads?chan=foo&mafs=1"));
        assertTrue(GqlFeedFilter.isBannerAdRequest("https://EDGE.ADS.TWITCH.TV./2018-01-01/ads?x=1"));
        assertTrue(GqlFeedFilter.isBannerAdRequest("https://edge.ads.twitch.tv/2018-01-01/vod-ads?x=1"));

        assertFalse(GqlFeedFilter.isBannerAdRequest("https://gql.twitch.tv/gql"));
        assertFalse(GqlFeedFilter.isBannerAdRequest("https://usher.ttvnw.net/api/channel/hls/foo.m3u8"));
        assertFalse(GqlFeedFilter.isBannerAdRequest("https://edge.ads.twitch.tv/health"));
        assertFalse(GqlFeedFilter.isBannerAdRequest(null));
        assertFalse(GqlFeedFilter.isBannerAdRequest(""));
    }

    @Test
    public void stripsContinueWatchingFromMwebFollowingTabSectionsUserViewedVideos() throws Exception {
        GqlFeedFilter.Flags cwOnly = new GqlFeedFilter.Flags(
                false, false, false, true, false, false, false, false, false, false, false
        );

        String req = "{\"operationName\":\"MwebFollowingTabSections\",\"variables\":{\"sort\":\"RELEVANCE\"}}";
        assertTrue(GqlFeedFilter.shouldInspectRequest(req, cwOnly));

        String resp = "{\"data\":{\"user\":{\"id\":\"u1\","
                + "\"followedGames\":{\"nodes\":[{\"id\":\"g1\"}]},"
                + "\"viewedVideos\":{\"edges\":[{\"node\":{\"id\":\"v1\",\"title\":\"VOD 1\"}}]},"
                + "\"followedLiveUsers\":{\"edges\":[{\"node\":{\"id\":\"c1\"}}]}}}}";
        String out = GqlFeedFilter.filterResponseJson(req, resp, cwOnly);
        assertNotNull(out);

        JSONObject user = new JSONObject(out).getJSONObject("data").getJSONObject("user");
        assertEquals(0, user.getJSONObject("viewedVideos").getJSONArray("edges").length());
        assertEquals(1, user.getJSONObject("followedGames").getJSONArray("nodes").length());
        assertEquals(1, user.getJSONObject("followedLiveUsers").getJSONArray("edges").length());
    }
}

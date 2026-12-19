package app.dabrogost.extension.twitch.gql;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.net.URI;
import java.util.Locale;

/**
 * Pure JSON response filter for Twitch GraphQL payloads (both live OkHttp responses and
 * React Native preloaded feed JSON).
 */
public final class GqlFeedFilter {
    private GqlFeedFilter() {
    }

    public static final class Flags {
        public final boolean hideStories;
        public final boolean hideRecaps;
        public final boolean hideFollowingTurbo;
        public final boolean hideContinueWatching;
        public final boolean hideOfflineChannels;
        public final boolean hidePromoBanners;
        public final boolean hideGiftLeaderboard;
        public final boolean hideHypeTrain;
        public final boolean hideExtensionIcons;
        public final boolean hideExtensionPanels;
        public final boolean hideExtensionVideoOverlays;

        public Flags(
                boolean hideStories,
                boolean hideFollowingTurbo,
                boolean hideContinueWatching,
                boolean hideOfflineChannels,
                boolean hidePromoBanners,
                boolean hideGiftLeaderboard,
                boolean hideExtensionIcons,
                boolean hideExtensionPanels,
                boolean hideExtensionVideoOverlays
        ) {
            this(
                    hideStories,
                    false,
                    hideFollowingTurbo,
                    hideContinueWatching,
                    hideOfflineChannels,
                    hidePromoBanners,
                    hideGiftLeaderboard,
                    false,
                    hideExtensionIcons,
                    hideExtensionPanels,
                    hideExtensionVideoOverlays
            );
        }

        public Flags(
                boolean hideStories,
                boolean hideRecaps,
                boolean hideFollowingTurbo,
                boolean hideContinueWatching,
                boolean hideOfflineChannels,
                boolean hidePromoBanners,
                boolean hideGiftLeaderboard,
                boolean hideExtensionIcons,
                boolean hideExtensionPanels,
                boolean hideExtensionVideoOverlays
        ) {
            this(
                    hideStories,
                    hideRecaps,
                    hideFollowingTurbo,
                    hideContinueWatching,
                    hideOfflineChannels,
                    hidePromoBanners,
                    hideGiftLeaderboard,
                    false,
                    hideExtensionIcons,
                    hideExtensionPanels,
                    hideExtensionVideoOverlays
            );
        }

        public Flags(
                boolean hideStories,
                boolean hideRecaps,
                boolean hideFollowingTurbo,
                boolean hideContinueWatching,
                boolean hideOfflineChannels,
                boolean hidePromoBanners,
                boolean hideGiftLeaderboard,
                boolean hideHypeTrain,
                boolean hideExtensionIcons,
                boolean hideExtensionPanels,
                boolean hideExtensionVideoOverlays
        ) {
            this.hideStories = hideStories;
            this.hideRecaps = hideRecaps;
            this.hideFollowingTurbo = hideFollowingTurbo;
            this.hideContinueWatching = hideContinueWatching;
            this.hideOfflineChannels = hideOfflineChannels;
            this.hidePromoBanners = hidePromoBanners;
            this.hideGiftLeaderboard = hideGiftLeaderboard;
            this.hideHypeTrain = hideHypeTrain;
            this.hideExtensionIcons = hideExtensionIcons;
            this.hideExtensionPanels = hideExtensionPanels;
            this.hideExtensionVideoOverlays = hideExtensionVideoOverlays;
        }

        public static Flags fromConfig() {
            return new Flags(
                    GqlFeedFilterConfig.isHideStoriesEnabled(),
                    GqlFeedFilterConfig.isHideRecapsEnabled(),
                    GqlFeedFilterConfig.isHideFollowingTurboEnabled(),
                    GqlFeedFilterConfig.isHideContinueWatchingEnabled(),
                    GqlFeedFilterConfig.isHideOfflineChannelsEnabled(),
                    GqlFeedFilterConfig.isHidePromoBannersEnabled(),
                    GqlFeedFilterConfig.isHideGiftLeaderboardEnabled(),
                    GqlFeedFilterConfig.isHideHypeTrainEnabled(),
                    GqlFeedFilterConfig.isHideExtensionIconsEnabled(),
                    GqlFeedFilterConfig.isHideExtensionPanelsEnabled(),
                    GqlFeedFilterConfig.isHideExtensionVideoOverlaysEnabled()
            );
        }

        public boolean hideAnyExtension() {
            return hideExtensionIcons || hideExtensionPanels || hideExtensionVideoOverlays;
        }

        public boolean hideAllExtensions() {
            return hideExtensionIcons && hideExtensionPanels && hideExtensionVideoOverlays;
        }

        public boolean isAnyEnabled() {
            return hideStories
                    || hideRecaps
                    || hideFollowingTurbo
                    || hideContinueWatching
                    || hideOfflineChannels
                    || hidePromoBanners
                    || hideGiftLeaderboard
                    || hideHypeTrain
                    || hideAnyExtension();
        }
    }

    public static boolean isBannerAdRequest(String urlString) {
        if (urlString == null || urlString.isEmpty()) {
            return false;
        }
        try {
            URI uri = URI.create(urlString);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lowerHost = host.trim().toLowerCase(Locale.ROOT);
            while (lowerHost.endsWith(".")) {
                lowerHost = lowerHost.substring(0, lowerHost.length() - 1);
            }
            if (!"edge.ads.twitch.tv".equals(lowerHost)) {
                return false;
            }
            String path = uri.getPath();
            if (path == null) {
                return false;
            }
            return "/ads".equals(path)
                    || path.startsWith("/ads/")
                    || path.startsWith("/2018-01-01/ads")
                    || path.startsWith("/2018-01-01/vod-ads");
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isBlockedPrivacyRequest(String urlString) {
        return isBlockedPrivacyRequest(
                urlString,
                GqlFeedFilterConfig.isDisableComscoreEnabled(),
                GqlFeedFilterConfig.isDisableCrashReportingEnabled()
        );
    }

    public static boolean isBlockedPrivacyRequest(
            String urlString,
            boolean blockComscore,
            boolean blockCrashReporting
    ) {
        if (urlString == null || urlString.isEmpty() || (!blockComscore && !blockCrashReporting)) {
            return false;
        }
        try {
            URI uri = URI.create(urlString);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lowerHost = host.trim().toLowerCase(Locale.ROOT);
            while (lowerHost.endsWith(".")) {
                lowerHost = lowerHost.substring(0, lowerHost.length() - 1);
            }
            if (blockComscore && (matchesDomain(lowerHost, "scorecardresearch.com")
                    || matchesDomain(lowerHost, "comscore.com")
                    || matchesDomain(lowerHost, "voicefive.com"))) {
                return true;
            }
            if (blockCrashReporting && (matchesDomain(lowerHost, "sentry.io")
                    || matchesDomain(lowerHost, "bugsnag.com")
                    || matchesDomain(lowerHost, "crashlytics.com")
                    || "crashlyticsreports-pa.googleapis.com".equals(lowerHost)
                    || "firebasecrashlytics-pa.googleapis.com".equals(lowerHost))) {
                return true;
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static boolean matchesDomain(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    public static boolean isTargetGqlRequest(String method, String urlString) {
        if (!"POST".equalsIgnoreCase(method) || urlString == null) {
            return false;
        }
        try {
            URI uri = URI.create(urlString);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lowerHost = host.toLowerCase(Locale.ROOT);
            if (!"gql.twitch.tv".equals(lowerHost)
                    && !"gql-1up7d8v0zlno210x.twitch.tv".equals(lowerHost)) {
                return false;
            }
            String path = uri.getPath();
            return "/gql".equals(path) || "/gql/".equals(path);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean shouldInspectRequest(String requestJson) {
        return shouldInspectRequest(requestJson, Flags.fromConfig());
    }

    public static boolean shouldInspectRequest(String requestJson, Flags flags) {
        if (requestJson == null || requestJson.isEmpty() || !flags.isAnyEnabled()) {
            return false;
        }
        if (flags.hideStories && (requestJson.contains("StoryShelfPreviews")
                || requestJson.contains("RecapsPreviews")
                || requestJson.contains("SelfStoryShelfPreview")
                || requestJson.contains("MwebDiscoveryFeedPreloadQuery")
                || requestJson.contains("StoriesCreationAccess")
                || requestJson.contains("storyPreviewsWithOrder")
                || requestJson.contains("storyPreviewForChannel"))) {
            return true;
        }
        if (flags.hideRecaps && (requestJson.contains("AnnouncementsRecapsBar")
                || requestJson.contains("RecapsPreviews")
                || requestJson.contains("FeedItems")
                || requestJson.contains("MwebDiscoveryFeedPreloadQuery")
                || requestJson.contains("announcementsRecapsBar"))) {
            return true;
        }
        if (flags.hideFollowingTurbo && requestJson.contains("TurboUpsellButton")) {
            return true;
        }
        if (flags.hideContinueWatching && (requestJson.contains("MwebFollowingTabSections")
                || requestJson.contains("ContinueWatchingFeedVod")
                || requestJson.contains("ResumeWatchingVideosQuery")
                || requestJson.contains("DiscoveryFeedFollowedLiveChannels")
                || requestJson.contains("TabletHomeRowChannelRecsQuery")
                || requestJson.contains("viewedVideos"))) {
            return true;
        }
        if (flags.hideOfflineChannels && requestJson.contains("MwebFollowedOfflineChannelsQuery")) {
            return true;
        }
        if (flags.hidePromoBanners && (requestJson.contains("TargetedPromotionOffer")
                || requestJson.contains("CreatorLedPromoStatus"))) {
            return true;
        }
        if (flags.hideGiftLeaderboard && requestJson.contains("ChannelLeaderboards")) {
            return true;
        }
        if (flags.hideHypeTrain && (requestJson.contains("GetOngoingHypeTrain")
                || requestJson.contains("GetOngoingPinata")
                || requestJson.contains("GetHypeTrainExecution")
                || requestJson.contains("BulkAllActiveHypeTrainStatuses")
                || requestJson.contains("hypeTrain"))) {
            return true;
        }
        if (flags.hideAnyExtension() && (requestJson.contains("MobileExtensionsForChannel")
                || requestJson.contains("ChannelExtensionsQuery")
                || requestJson.contains("selfInstalledExtensions"))) {
            return true;
        }
        return false;
    }

    public static String filterPreloadedFeedJson(String preloadedJson) {
        return filterPreloadedFeedJson(preloadedJson, Flags.fromConfig());
    }

    public static String filterPreloadedFeedJson(String preloadedJson, Flags flags) {
        if (preloadedJson == null || preloadedJson.isEmpty()
                || (!flags.hideStories && !flags.hideRecaps && !flags.hideContinueWatching)) {
            return preloadedJson;
        }
        try {
            Object parsed = new JSONTokener(preloadedJson).nextValue();
            if (!(parsed instanceof JSONObject)) {
                return preloadedJson;
            }
            JSONObject root = (JSONObject) parsed;
            JSONObject data = root.optJSONObject("data");
            JSONObject target = data != null ? data : root;
            boolean modified = false;
            if (flags.hideStories) {
                modified |= stripStoriesData(target);
            }
            if (flags.hideRecaps) {
                modified |= stripRecapsData(target, "");
            }
            if (flags.hideContinueWatching) {
                modified |= stripContinueWatchingData(target);
            }
            if (modified) {
                return root.toString();
            }
        } catch (Throwable ignored) {
        }
        return preloadedJson;
    }

    public static String filterResponseJson(String requestJson, String responseJson) {
        return filterResponseJson(requestJson, responseJson, Flags.fromConfig());
    }

    public static String filterResponseJson(String requestJson, String responseJson, Flags flags) {
        if (responseJson == null || responseJson.isEmpty() || !flags.isAnyEnabled()) {
            return null;
        }
        try {
            String[] opNames = extractOperationNames(requestJson);
            Object parsed = new JSONTokener(responseJson).nextValue();
            if (parsed instanceof JSONObject) {
                String opName = opNames != null && opNames.length > 0 ? opNames[0] : "";
                if (filterSingleResponse((JSONObject) parsed, opName, flags)) {
                    return parsed.toString();
                }
                return null;
            }
            if (parsed instanceof JSONArray) {
                JSONArray arr = (JSONArray) parsed;
                boolean modified = false;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    String opName = (opNames != null && i < opNames.length) ? opNames[i] : "";
                    if (filterSingleResponse(item, opName, flags)) {
                        modified = true;
                    }
                }
                return modified ? arr.toString() : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String[] extractOperationNames(String requestJson) {
        if (requestJson == null || requestJson.isEmpty()) {
            return null;
        }
        try {
            Object parsed = new JSONTokener(requestJson).nextValue();
            if (parsed instanceof JSONObject) {
                return new String[]{((JSONObject) parsed).optString("operationName", "")};
            }
            if (parsed instanceof JSONArray) {
                JSONArray arr = (JSONArray) parsed;
                String[] names = new String[arr.length()];
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    names[i] = item != null ? item.optString("operationName", "") : "";
                }
                return names;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean filterSingleResponse(JSONObject envelope, String opName, Flags flags)
            throws JSONException {
        JSONObject data = envelope.optJSONObject("data");
        if (data == null) {
            return false;
        }
        boolean modified = false;

        if (flags.hideStories) {
            modified |= stripStoriesData(data);
        }

        if (flags.hideRecaps) {
            modified |= stripRecapsData(data, opName);
        }

        if (flags.hideFollowingTurbo && "TurboUpsellButton".equals(opName)) {
            JSONObject subProduct = data.optJSONObject("subscriptionProduct");
            if (subProduct != null && subProduct.has("offers")) {
                subProduct.put("offers", new JSONArray());
                modified = true;
            }
        }

        if (flags.hideContinueWatching) {
            modified |= stripContinueWatchingData(data);
        }

        if (flags.hideOfflineChannels && "MwebFollowedOfflineChannelsQuery".equals(opName)) {
            JSONObject user = data.optJSONObject("user");
            if (user != null) {
                JSONObject follows = user.optJSONObject("follows");
                if (follows != null) {
                    if (follows.has("edges")) {
                        follows.put("edges", new JSONArray());
                        modified = true;
                    }
                    JSONObject pageInfo = follows.optJSONObject("pageInfo");
                    if (pageInfo != null) {
                        pageInfo.put("hasNextPage", false);
                        pageInfo.put("endCursor", JSONObject.NULL);
                        modified = true;
                    }
                }
            }
        }

        if (flags.hidePromoBanners) {
            if ("TargetedPromotionOffer".equals(opName)) {
                JSONObject user = data.optJSONObject("user");
                JSONArray products = user != null ? user.optJSONArray("subscriptionProducts") : null;
                if (products != null) {
                    for (int i = 0; i < products.length(); i++) {
                        JSONObject prod = products.optJSONObject(i);
                        if (prod != null && prod.has("offers")) {
                            prod.put("offers", new JSONArray());
                            modified = true;
                        }
                    }
                }
            } else if ("CreatorLedPromoStatus".equals(opName)) {
                JSONObject user = data.optJSONObject("user");
                JSONObject channel = user != null ? user.optJSONObject("channel") : null;
                JSONObject promo = channel != null ? channel.optJSONObject("creatorPromotion") : null;
                if (promo != null && !promo.isNull("currentActivation")) {
                    promo.put("currentActivation", JSONObject.NULL);
                    modified = true;
                }
            }
        }

        if (flags.hideGiftLeaderboard && "ChannelLeaderboards".equals(opName)) {
            JSONObject user = data.optJSONObject("user");
            if (user != null) {
                JSONObject settings = user.optJSONObject("settings");
                JSONObject lbSettings = settings != null ? settings.optJSONObject("leaderboard") : null;
                if (lbSettings != null) {
                    lbSettings.put("isCheerEnabled", false);
                    lbSettings.put("isSubGiftEnabled", false);
                    lbSettings.put("isClipEnabled", false);
                    modified = true;
                }
                JSONObject channel = user.optJSONObject("channel");
                JSONObject lbSet = channel != null ? channel.optJSONObject("leaderboardSet") : null;
                if (lbSet != null) {
                    modified |= clearLeaderboardEdges(lbSet.optJSONObject("bits"));
                    modified |= clearLeaderboardEdges(lbSet.optJSONObject("subGift"));
                    modified |= clearLeaderboardEdges(lbSet.optJSONObject("clip"));
                }
            }
        }

        if (flags.hideHypeTrain) {
            modified |= stripHypeTrainData(data);
        }

        if (flags.hideAnyExtension()) {
            // RN MobileExtensionsForChannel: data.user.channel.selfInstalledExtensions
            JSONObject user = data.optJSONObject("user");
            JSONObject userChannel = user != null ? user.optJSONObject("channel") : null;
            if (userChannel != null && userChannel.has("selfInstalledExtensions")) {
                modified |= filterExtensionsContainer(userChannel, flags);
            }
            // Native ChannelExtensionsQuery: data.channel.selfInstalledExtensions
            JSONObject topChannel = data.optJSONObject("channel");
            if (topChannel != null && topChannel.has("selfInstalledExtensions")) {
                modified |= filterExtensionsContainer(topChannel, flags);
            }
        }

        return modified;
    }

    /**
     * Hooked from React Native's {@code WebSocketModule} text-message listener to drop live
     * Twitch Hermes PubSub Hype Train notifications before they reach JS highlight services.
     */
    public static boolean shouldDropWebSocketMessage(String text) {
        if (!GqlFeedFilterConfig.isHideHypeTrainEnabled()) {
            return false;
        }
        return shouldDropWebSocketMessage(text, true);
    }

    public static boolean shouldDropWebSocketMessage(String text, boolean hideHypeTrain) {
        if (!hideHypeTrain || text == null || text.isEmpty()) {
            return false;
        }
        if (!text.contains("hype-train-") && !text.contains("pinata-")) {
            return false;
        }
        if (text.charAt(0) != '{') {
            return false;
        }
        try {
            JSONObject root = new JSONObject(text);
            if (!"notification".equals(root.optString("type", ""))) {
                return false;
            }
            JSONObject notification = root.optJSONObject("notification");
            if (notification == null || !"pubsub".equals(notification.optString("type", ""))) {
                return false;
            }
            String pubsubPayload = notification.optString("pubsub", "");
            if (pubsubPayload.isEmpty()) {
                return false;
            }
            JSONObject inner = new JSONObject(pubsubPayload);
            String innerType = inner.optString("type", "");
            return innerType.startsWith("hype-train-") || innerType.startsWith("pinata-");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean stripContinueWatchingData(JSONObject data) throws JSONException {
        boolean modified = false;
        modified |= clearViewedVideos(data.optJSONObject("currentUser"));
        modified |= clearViewedVideos(data.optJSONObject("user"));
        return modified;
    }

    private static boolean clearViewedVideos(JSONObject userObj) throws JSONException {
        if (userObj == null) {
            return false;
        }
        JSONObject viewedVideos = userObj.optJSONObject("viewedVideos");
        if (viewedVideos != null && viewedVideos.has("edges")) {
            viewedVideos.put("edges", new JSONArray());
            return true;
        }
        return false;
    }

    private static boolean stripHypeTrainData(JSONObject data) throws JSONException {
        boolean modified = false;
        JSONObject user = data.optJSONObject("user");
        JSONObject channel = user != null ? user.optJSONObject("channel") : null;
        if (channel != null) {
            JSONObject hypeTrain = channel.optJSONObject("hypeTrain");
            if (hypeTrain != null) {
                if (hypeTrain.has("execution") && !hypeTrain.isNull("execution")) {
                    hypeTrain.put("execution", JSONObject.NULL);
                    modified = true;
                }
                if (hypeTrain.has("approaching") && !hypeTrain.isNull("approaching")) {
                    hypeTrain.put("approaching", JSONObject.NULL);
                    modified = true;
                }
            }
        }
        JSONArray activeStatuses = data.optJSONArray("allActiveHypeTrainStatuses");
        if (activeStatuses != null && activeStatuses.length() > 0) {
            data.put("allActiveHypeTrainStatuses", new JSONArray());
            modified = true;
        }
        return modified;
    }

    private static boolean stripRecapsData(JSONObject data, String opName) throws JSONException {
        boolean modified = false;

        JSONObject recapsBar = data.optJSONObject("announcementsRecapsBar");
        if (recapsBar != null) {
            if (recapsBar.has("creatorSelfRecap") && !recapsBar.isNull("creatorSelfRecap")) {
                recapsBar.put("creatorSelfRecap", JSONObject.NULL);
                modified = true;
            }
            JSONArray items = recapsBar.optJSONArray("items");
            if (items != null && items.length() > 0) {
                recapsBar.put("items", new JSONArray());
                modified = true;
            }
        }

        if ("RecapsPreviews".equals(opName)) {
            JSONObject storyPreviews = data.optJSONObject("storyPreviewsWithOrder");
            if (storyPreviews != null) {
                JSONArray previews = storyPreviews.optJSONArray("previews");
                if (previews != null && previews.length() > 0) {
                    storyPreviews.put("previews", new JSONArray());
                    modified = true;
                }
                if (storyPreviews.optBoolean("hasNextPage", false)) {
                    storyPreviews.put("hasNextPage", false);
                    modified = true;
                }
            }
        }

        JSONObject feedItems = data.optJSONObject("feedItems");
        JSONArray edges = feedItems != null ? feedItems.optJSONArray("edges") : null;
        if (edges != null && edges.length() > 0) {
            JSONArray kept = new JSONArray();
            boolean removedAny = false;
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                if (edge != null && isFeedRecapEdge(edge)) {
                    removedAny = true;
                } else {
                    kept.put(edges.get(i));
                }
            }
            if (removedAny) {
                feedItems.put("edges", kept);
                modified = true;
            }
        }

        return modified;
    }

    private static boolean isFeedRecapEdge(JSONObject edge) {
        if ("FeedRecap".equals(edge.optString("__typename", ""))) {
            return true;
        }
        JSONObject node = edge.optJSONObject("node");
        if (node == null) {
            return false;
        }
        if ("FeedRecap".equals(node.optString("__typename", ""))) {
            return true;
        }
        JSONObject item = node.optJSONObject("item");
        if (item != null && "FeedRecap".equals(item.optString("__typename", ""))) {
            return true;
        }
        JSONObject content = node.optJSONObject("content");
        return content != null && "FeedRecap".equals(content.optString("__typename", ""));
    }

    private static boolean stripStoriesData(JSONObject data) throws JSONException {
        boolean modified = false;
        JSONObject storyPreviews = data.optJSONObject("storyPreviewsWithOrder");
        if (storyPreviews != null) {
            JSONArray previews = storyPreviews.optJSONArray("previews");
            if (previews != null && previews.length() > 0) {
                storyPreviews.put("previews", new JSONArray());
                modified = true;
            }
            if (storyPreviews.optBoolean("hasNextPage", false)) {
                storyPreviews.put("hasNextPage", false);
                modified = true;
            }
        }
        if (data.has("storyPreviewForChannel") && !data.isNull("storyPreviewForChannel")) {
            data.put("storyPreviewForChannel", JSONObject.NULL);
            modified = true;
        }
        JSONObject creationAccess = data.optJSONObject("storiesCreationAccess");
        if (creationAccess != null) {
            JSONArray eligibilities = creationAccess.optJSONArray("eligibilities");
            if (eligibilities != null && eligibilities.length() > 0) {
                creationAccess.put("eligibilities", new JSONArray());
                modified = true;
            }
        }
        return modified;
    }

    private static boolean clearLeaderboardEdges(JSONObject lb) throws JSONException {
        if (lb == null) {
            return false;
        }
        JSONObject items = lb.optJSONObject("items");
        if (items != null && items.has("edges")) {
            items.put("edges", new JSONArray());
            return true;
        }
        return false;
    }

    private static boolean filterExtensionsContainer(JSONObject channelObj, Flags flags)
            throws JSONException {
        JSONArray installed = channelObj.optJSONArray("selfInstalledExtensions");
        if (installed == null || installed.length() == 0) {
            return false;
        }
        if (flags.hideAllExtensions()) {
            channelObj.put("selfInstalledExtensions", new JSONArray());
            return true;
        }

        JSONArray kept = new JSONArray();
        boolean removedAny = false;
        for (int i = 0; i < installed.length(); i++) {
            JSONObject entry = installed.optJSONObject(i);
            if (entry == null) {
                continue;
            }
            if (shouldRemoveExtensionEntry(entry, flags)) {
                removedAny = true;
            } else {
                kept.put(entry);
            }
        }
        if (removedAny) {
            channelObj.put("selfInstalledExtensions", kept);
            return true;
        }
        return false;
    }

    private static boolean shouldRemoveExtensionEntry(JSONObject entry, Flags flags) {
        JSONObject installation = entry.optJSONObject("installation");
        JSONObject activation = installation != null ? installation.optJSONObject("activationConfig") : null;
        String anchor = activation != null ? activation.optString("anchor", "").toLowerCase(Locale.ROOT) : "";
        if (anchor.isEmpty()) {
            // Native ChannelExtensionsQuery does not select anchor; hide when both icons & panels are hidden.
            return flags.hideExtensionIcons && flags.hideExtensionPanels;
        }
        if ("video_overlay".equals(anchor) || "component".equals(anchor)) {
            return flags.hideExtensionVideoOverlays;
        }
        if ("panel".equals(anchor) || "mobile".equals(anchor)) {
            return flags.hideExtensionPanels;
        }
        return flags.hideAllExtensions();
    }
}

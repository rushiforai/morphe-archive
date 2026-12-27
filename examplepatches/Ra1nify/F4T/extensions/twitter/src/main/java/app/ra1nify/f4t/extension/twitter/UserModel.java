package app.ra1nify.f4t.extension.twitter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parsed view of a host UrtTimelineUser / MinimalUser item captured from
 * SEARCH_PEOPLE or user-relation timeline streams.
 */
public final class UserModel {

    public String id = "";
    public String screenName = "";
    public String name = "";
    public String avatarUrl = "";
    public String bannerUrl = "";
    public String bio = "";
    public String joinedText = "";
    public String websiteUrl = "";
    public long followingCount = -1;
    public long followersCount = -1;
    public boolean verified;
    public boolean isProtected;
    public boolean following;
    public boolean followingRequested;
    public boolean followedBy;
    public boolean muting;
    public boolean blocking;
    public boolean blockedBy;
    public boolean wantRetweets = true;

    public UserModel() {
    }

    private static final Pattern BANNER_PATTERN =
            Pattern.compile("https://pbs\\.twimg\\.com/profile_banners/[^\\s,\\)\\]]+");
    private static final Pattern FOLLOWING_PATTERN =
            Pattern.compile("(?:Counts|RelationshipCounts)\\([^\\)]*following=(\\d+)");
    private static final Pattern FOLLOWERS_PATTERN =
            Pattern.compile("(?:Counts|RelationshipCounts)\\([^\\)]*followers=(\\d+)");
    private static final Pattern DESC_PATTERN =
            Pattern.compile("profileDescription=(?:ProfileDescription\\(text=)?(.*?)(?:,\\s*entities=|\\),|\\)$)",
                    Pattern.DOTALL);

    static UserModel fromItem(Object item) {
        if (item == null) return null;
        String raw;
        try {
            raw = item.toString();
        } catch (Throwable ignored) {
            return null;
        }
        if (raw == null || (!raw.contains("UrtTimelineUser(")
                && !raw.contains("MinimalUser(")
                && !raw.contains("ProfileUser("))) {
            return null;
        }
        String handle = extractField(raw, "screenName");
        String displayName = extractField(raw, "name");
        if (handle.isEmpty() && displayName.isEmpty()) return null;

        UserModel model = new UserModel();
        model.id = extractField(raw, "id");
        model.screenName = handle;
        model.name = displayName.isEmpty() ? handle : displayName;
        model.avatarUrl = extractField(raw, "profileImageUrlHttps");
        if (model.avatarUrl.isEmpty()) {
            model.avatarUrl = extractField(raw, "profileImageUrl");
        }
        model.isProtected = "true".equals(extractField(raw, "isProtected"));
        model.following = raw.contains("following=true");
        model.followingRequested = raw.contains("followingRequested=true")
                || raw.contains("following_requested=true");
        model.followedBy = raw.contains("followedBy=true") || raw.contains("followed_by=true");
        String verifiedType = extractField(raw, "verifiedType");
        model.verified = !verifiedType.isEmpty() && !"NotVerified".equalsIgnoreCase(verifiedType)
                && !"None".equalsIgnoreCase(verifiedType);

        Matcher bannerMatcher = BANNER_PATTERN.matcher(raw);
        if (bannerMatcher.find()) {
            model.bannerUrl = bannerMatcher.group();
        } else {
            String bgPhoto = extractField(raw, "profileBackgroundPhotoUrl");
            if (!bgPhoto.isEmpty()) model.bannerUrl = bgPhoto;
        }

        Matcher followingMatcher = FOLLOWING_PATTERN.matcher(raw);
        if (followingMatcher.find()) {
            model.followingCount = parseLongSafe(followingMatcher.group(1));
        }
        Matcher followersMatcher = FOLLOWERS_PATTERN.matcher(raw);
        if (followersMatcher.find()) {
            model.followersCount = parseLongSafe(followersMatcher.group(1));
        }

        Matcher descMatcher = DESC_PATTERN.matcher(raw);
        if (descMatcher.find()) {
            String desc = descMatcher.group(1).trim();
            if (!"null".equals(desc) && !desc.isEmpty()) {
                model.bio = desc;
            }
        }
        String joined = extractField(raw, "createdAt");
        if (joined.isEmpty()) joined = extractField(raw, "created_at");
        model.joinedText = formatJoined(joined);
        String website = extractField(raw, "websiteUrl");
        if (website.isEmpty()) website = extractField(raw, "expandedUrl");
        if (website.isEmpty()) website = extractField(raw, "website_url");
        model.websiteUrl = cleanUrl(website);
        return model;
    }

    private static String formatJoined(String raw) {
        if (raw == null || raw.isEmpty() || "null".equals(raw)) return "";
        try {
            long value = Long.parseLong(raw.trim());
            if (value < 1000000000000L) value *= 1000L;
            return "joined " + new java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.US)
                    .format(new java.util.Date(value));
        } catch (Throwable ignored) {
            return raw.startsWith("joined") || raw.startsWith("Joined") ? raw : "joined " + raw;
        }
    }

    private static String cleanUrl(String raw) {
        if (raw == null) return "";
        String v = raw.trim();
        if (v.startsWith("\"") && v.endsWith("\"") && v.length() > 1) {
            v = v.substring(1, v.length() - 1);
        }
        if ("null".equals(v) || v.startsWith("Lazy") || v.contains("@" ) && !v.startsWith("http")) {
            return "";
        }
        return v;
    }

    static List<UserModel> fromItems(List<Object> items) {
        List<UserModel> out = new ArrayList<>();
        if (items == null) return out;
        for (Object item : items) {
            UserModel parsed = fromItem(item);
            if (parsed != null) out.add(parsed);
        }
        return out;
    }

    /** Builds a TweetModel seed so tapping a user row opens the self-drawn UserProfilePage. */
    TweetModel toSeedTweet() {
        TweetModel seed = new TweetModel();
        seed.authorId = id;
        seed.authorName = name;
        seed.authorHandle = screenName;
        seed.avatarUrl = avatarUrl;
        seed.authorBannerUrl = bannerUrl;
        seed.authorDescription = bio;
        seed.authorJoined = joinedText;
        seed.authorWebsite = websiteUrl;
        seed.followingCount = followingCount;
        seed.followersCount = followersCount;
        seed.authorVerified = verified;
        seed.authorProtected = isProtected;
        return seed;
    }

    String toJson() {
        try {
            org.json.JSONObject obj = new org.json.JSONObject();
            obj.put("id", id);
            obj.put("screenName", screenName);
            obj.put("name", name);
            obj.put("avatarUrl", avatarUrl);
            obj.put("bannerUrl", bannerUrl);
            obj.put("bio", bio);
            obj.put("joinedText", joinedText);
            obj.put("websiteUrl", websiteUrl);
            obj.put("followingCount", followingCount);
            obj.put("followersCount", followersCount);
            obj.put("verified", verified);
            obj.put("isProtected", isProtected);
            obj.put("following", following);
            obj.put("followingRequested", followingRequested);
            obj.put("followedBy", followedBy);
            obj.put("muting", muting);
            obj.put("blocking", blocking);
            obj.put("blockedBy", blockedBy);
            return obj.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    static UserModel fromJson(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            org.json.JSONObject obj = new org.json.JSONObject(json);
            UserModel model = new UserModel();
            model.id = obj.optString("id", "");
            model.screenName = obj.optString("screenName", "");
            model.name = obj.optString("name", "");
            model.avatarUrl = obj.optString("avatarUrl", "");
            model.bannerUrl = obj.optString("bannerUrl", "");
            model.bio = obj.optString("bio", "");
            model.joinedText = obj.optString("joinedText", "");
            model.websiteUrl = obj.optString("websiteUrl", "");
            model.followingCount = obj.optLong("followingCount", -1);
            model.followersCount = obj.optLong("followersCount", -1);
            model.verified = obj.optBoolean("verified", false);
            model.isProtected = obj.optBoolean("isProtected", false);
            model.following = obj.optBoolean("following", false);
            model.followingRequested = obj.optBoolean("followingRequested", false);
            model.followedBy = obj.optBoolean("followedBy", false);
            model.muting = obj.optBoolean("muting", false);
            model.blocking = obj.optBoolean("blocking", false);
            model.blockedBy = obj.optBoolean("blockedBy", false);
            if (model.screenName.isEmpty() && model.name.isEmpty()) return null;
            return model;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractField(String raw, String field) {
        Matcher m = Pattern.compile("\\b" + Pattern.quote(field) + "=([^,\\)\\]]+)").matcher(raw);
        if (!m.find()) return "";
        String value = m.group(1).trim();
        return "null".equals(value) ? "" : value;
    }

    private static long parseLongSafe(String raw) {
        try {
            return Long.parseLong(raw);
        } catch (Throwable ignored) {
            return -1;
        }
    }
}

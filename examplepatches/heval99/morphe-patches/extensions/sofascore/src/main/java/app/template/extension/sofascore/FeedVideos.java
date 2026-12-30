package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide shorts and influencer videos" in the Never Miss feed. The feed takes both kinds out of its
 * normal posts and shows them only as groups at fixed places in the list; a place without a group gets
 * the next normal post instead, which is what a hidden group turns into.
 */
@SuppressWarnings("unused")
public final class FeedVideos {

    static final String HIDE_SHORTS = "sofascore.hide_feed_shorts";
    static final String HIDE_INFLUENCERS = "sofascore.hide_feed_influencers";

    private FeedVideos() { }

    /** The switch that hides the group named {@code name}, or null for a group that always stays. */
    static String featureFor(String name) {
        if ("SHORTS_GROUP".equals(name)) return HIDE_SHORTS;
        if ("INFLUENCER_VIDEO_GROUP".equals(name)) return HIDE_INFLUENCERS;
        return null;
    }

    /** Patched into the feed builder, where it has picked the group for a place: null means a normal post. */
    public static Object group(Object group) {
        if (!(group instanceof Enum)) return group;
        String feature = featureFor(((Enum<?>) group).name());
        // isEnabled answers false (stock) on any error.
        return feature != null && HevalSettings.isEnabled(feature) ? null : group;
    }
}

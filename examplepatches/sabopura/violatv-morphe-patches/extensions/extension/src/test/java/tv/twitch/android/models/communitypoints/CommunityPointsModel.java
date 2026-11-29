package tv.twitch.android.models.communitypoints;

/** A stand-in for Twitch's points model in JVM tests: only its class name matters. */
public final class CommunityPointsModel {
    public final String offer;

    public CommunityPointsModel(String offer) {
        this.offer = offer;
    }
}

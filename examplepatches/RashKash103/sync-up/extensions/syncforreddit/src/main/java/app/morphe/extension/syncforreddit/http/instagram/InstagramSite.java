package app.morphe.extension.syncforreddit.http.instagram;

import app.morphe.extension.syncforreddit.mirror.MirrorSite;
import app.morphe.extension.syncforreddit.mirror.MirrorSites;

/**
 * Instagram, read through a Kittygram the reader hosts.
 *
 * <p>Everything about setting one up is shared with every other mirrored site; this says the
 * words and the keys, and nothing else.
 *
 * @noinspection unused
 */
public final class InstagramSite implements MirrorSite {
    public static final InstagramSite IT = new InstagramSite();

    /**
     * The screen's id, which has to be a number no screen of Sync's own uses and has to match
     * the integer the patch adds to the app's resources.
     */
    public static final int SCREEN = 8220;

    static {
        // Registered as the class is first touched, which is before anything asks about it:
        // the settings screen reads the switch through this site on its way up, and the alerts
        // are drawn after that.
        MirrorSites.register(IT);
    }

    private InstagramSite() {}

    @Override
    public String frontEnd() {
        return "Kittygram";
    }

    @Override
    public String service() {
        return "Instagram";
    }

    /** <b>Never rewrite this.</b> Every setting a reader has is stored under it. */
    @Override
    public String keyPrefix() {
        return "sync_up_instagram";
    }

    /**
     * The one endpoint Kittygram serves without a token. It answers JSON naming the instance's
     * own version and needs nothing of Instagram's, so it says whether the server is reachable
     * and willing without spending any of its rate limit.
     */
    @Override
    public String checkPath() {
        return "/api/info";
    }

    @Override
    public int screenId() {
        return SCREEN;
    }

    @Override
    public String screenXml() {
        return "cat_sync_up_instagram";
    }

    @Override
    public String projectUrl() {
        return "https://codeberg.org/irelephant/kittygram";
    }

    @Override
    public boolean isPatchIncluded() {
        return Instagram.isPatchIncluded();
    }
}

package app.morphe.extension.syncforreddit.http.x;

import app.morphe.extension.syncforreddit.mirror.MirrorSite;
import app.morphe.extension.syncforreddit.mirror.MirrorSites;

/**
 * X, read through a Shitter the reader hosts.
 *
 * <p>Everything about setting one up is shared with every other mirrored site; this says the
 * words and the keys, and nothing else.
 *
 * @noinspection unused
 */
public final class XSite implements MirrorSite {
    public static final XSite IT = new XSite();

    /** A number no screen of Sync's own uses, and one clear of Instagram's at 8220. */
    public static final int SCREEN = 8230;

    static {
        MirrorSites.register(IT);
    }

    private XSite() {}

    @Override
    public String frontEnd() {
        return "Shitter";
    }

    @Override
    public String service() {
        return "X";
    }

    /** <b>Never rewrite this.</b> Every setting a reader has is stored under it. */
    @Override
    public String keyPrefix() {
        return "sync_up_x";
    }

    /**
     * What is asked to find out whether the instance is there.
     *
     * <p>Shitter has no endpoint that says what it is — it serves HTML and nothing else, and
     * its only JSON is an oEmbed for one post. Its own health check asks for a real post, so
     * this asks for the front page instead: it costs the instance nothing, needs no session,
     * and an answer at all says there is a server there willing to talk.
     */
    @Override
    public String checkPath() {
        return "/";
    }

    @Override
    public int screenId() {
        return SCREEN;
    }

    @Override
    public String screenXml() {
        return "cat_sync_up_x";
    }

    @Override
    public String projectUrl() {
        return "https://codeberg.org/shitter/shitter";
    }

    @Override
    public boolean isPatchIncluded() {
        return X.isPatchIncluded();
    }
}

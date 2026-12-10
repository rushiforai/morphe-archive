package app.morphe.extension.syncforreddit.mirror;

/**
 * One service this bundle can read through a front end the reader hosts.
 *
 * <p>Everything about setting one up is the same whichever service it is — an address, a
 * username and password where the instance asks for one, a client certificate where it asks for
 * that instead, a row that says whether it answered, and an alert for each of those a backup
 * could not carry. Only the words and the keys differ, so they are the whole of what a site
 * says about itself.
 *
 * <p><b>The keys are built from one prefix and must never be rewritten.</b> They are what a
 * reader's settings are stored under, and renaming one loses whatever it held.
 */
public interface MirrorSite {
    /** What the front end is called, as the reader would say it: `Kittygram`, `Shitter`. */
    String frontEnd();

    /** What it is a front end for, as the reader would say it: `Instagram`, `X`. */
    String service();

    /**
     * What every setting of this site's is named after — `sync_up_instagram`, `sync_up_x`.
     *
     * <p>This is also the key of the switch that turns the site on, so the prefix on its own has
     * to be a usable key.
     */
    String keyPrefix();

    /**
     * What the instance is asked for to find out whether it is there.
     *
     * <p>A path that costs the instance nothing and says plainly that it is the right kind of
     * server: Kittygram's `/api/info` answers its own version, and a front end with no such
     * endpoint is asked for something small and static instead.
     */
    String checkPath();

    /**
     * The id of this site's setting-up screen, which has to be a number no screen of Sync's own
     * uses and has to match the integer the patch adds to the app's resources.
     */
    int screenId();

    /** The name the patch writes that screen's XML under, without the extension. */
    String screenXml();

    /** What the screen is called at the top of it. */
    default String screenTitle() {
        return service() + " mirror";
    }

    /** Where the front end's own project can be read, which is somebody else's work. */
    String projectUrl();

    /** @return Whether the patch for this site was applied at all. */
    boolean isPatchIncluded();

    // region The keys, which are the prefix and nothing else to remember

    default String onKey() {
        return keyPrefix();
    }

    default String addressKey() {
        return keyPrefix() + "_instance";
    }

    default String basicKey() {
        return keyPrefix() + "_basic";
    }

    default String userKey() {
        return keyPrefix() + "_user";
    }

    default String passwordKey() {
        return keyPrefix() + "_password";
    }

    default String certificateSwitchKey() {
        return keyPrefix() + "_mtls";
    }

    default String certificateKey() {
        return keyPrefix() + "_certificate";
    }

    default String certificatePasswordKey() {
        return keyPrefix() + "_certificate_password";
    }

    /** That a certificate was attached at some point, which is what a backup does carry. */
    default String wasCertifiedKey() {
        return keyPrefix() + "_was_certified";
    }

    /** That the switch has been read once since the address stopped being the switch. */
    default String adoptedKey() {
        return keyPrefix() + "_adopted";
    }

    /** The row the address is typed into, and the screen's own rows. */
    default String addressRowKey() {
        return keyPrefix() + "_row";
    }

    default String checkRowKey() {
        return keyPrefix() + "_try";
    }

    default String projectRowKey() {
        return keyPrefix() + "_project";
    }

    // endregion
}

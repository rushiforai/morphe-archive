package app.morphe.extension.syncforreddit.mirrored;

import androidx.annotation.Nullable;

import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirror.MirrorSite;
import app.morphe.extension.syncforreddit.mirror.MirrorSites;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Which service an account belongs to, remembered from the posts it was read in.
 *
 * <p><b>A mirrored feed is named with a leading `@` and nothing else.</b> That mark is what keeps
 * it from ever being mistaken for a subreddit, and it is all a mirror has to go on when Sync
 * asks for a profile — so with two mirrors installed, both claimed every `@handle` and the first
 * in the chain answered. Measured: tapping the author of an **X** post logged
 * `instagram: asking who KomodoSSBM is`, the Instagram mirror asked Kittygram for an account it
 * has never had, and the screen said *There doesn't seem to be anything here*. Every mirrored
 * profile was broken this way, and the one that happened to be first was broken quietly.
 *
 * <p>So a handle is claimed only by the service a post carrying it was actually read from. Every
 * author of every post and reply is noted as a thread is built, which is the same moment the
 * reader is given something to tap.
 *
 * <p><b>Bounded, and allowed to forget.</b> A handle nobody has is simply not claimed, and the
 * screen then falls through to Reddit exactly as it did before any of this existed. If the
 * process has been away, tapping an author in a thread notes it again on the way in.
 */
public final class MirroredHandles {
    /** How many handles are worth keeping. A session reads far fewer than this. */
    private static final int ENOUGH = 512;

    /** Each handle against the key prefix of the site it was read from. */
    private static final Map<String, String> known =
            new LinkedHashMap<String, String>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > ENOUGH;
                }
            };

    private MirroredHandles() {}

    /** Called as a post is built, with the account that wrote it. */
    public static synchronized void note(@Nullable String keyPrefix, @Nullable String handle) {
        String bare = bare(handle);
        if (keyPrefix == null || keyPrefix.isEmpty() || bare == null) {
            return;
        }
        known.put(bare, keyPrefix);
    }

    /**
     * @return Whether this account is one that site has read a post from.
     *
     *         <p>Answered from what this process has seen rather than from the name, because
     *         the name cannot say: `@jack` is a handle on either service.
     */
    public static synchronized boolean isKnownTo(@Nullable String keyPrefix,
                                                 @Nullable String handle) {
        String bare = bare(handle);
        if (keyPrefix == null || bare == null) {
            return false;
        }
        return keyPrefix.equals(known.get(bare));
    }

    /**
     * @return Whether this account may be claimed by that service at all: either a post
     *         carrying it was read from there, or there is no other mirror it could belong to.
     *
     *         <p><b>Ambiguity only exists where two mirrors are set up.</b> With one, an `@` can
     *         mean nothing else — Reddit has never allowed the character in a username — so a
     *         handle nobody has read is still that service's, and the cases where nothing was
     *         noted are answered rather than refused: an account typed into the search panel as
     *         <i>Open u/@handle</i>, and any handle at all after the app has been away long
     *         enough for the process to have been rebuilt. Measured before this: a search for a
     *         real account opened a blank Reddit profile with nothing in the log at all.
     */
    public static boolean mayBeClaimedBy(@Nullable String keyPrefix, @Nullable String handle) {
        if (isKnownTo(keyPrefix, handle)) {
            return true;
        }
        return bare(handle) != null && keyPrefix != null && keyPrefix.equals(theOnlyMirror());
    }

    /**
     * @return The key prefix of the one mirror this copy has an address for, or null where it
     *         has none or more than one.
     */
    @Nullable
    private static String theOnlyMirror() {
        String only = null;
        for (MirrorSite site : MirrorSites.all()) {
            if (!MirrorAddress.isOn(site)) {
                continue;
            }
            if (only != null) {
                return null;
            }
            only = site.keyPrefix();
        }
        return only;
    }

    /** @return The handle as it is kept: without its `@`, and in one case. */
    @Nullable
    private static String bare(@Nullable String handle) {
        if (handle == null) {
            return null;
        }
        String said = handle.trim();
        while (said.startsWith("@")) {
            said = said.substring(1);
        }
        return said.isEmpty() ? null : said.toLowerCase(Locale.ROOT);
    }
}

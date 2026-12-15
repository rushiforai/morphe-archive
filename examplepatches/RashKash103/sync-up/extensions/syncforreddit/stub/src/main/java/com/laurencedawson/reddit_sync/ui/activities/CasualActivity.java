package com.laurencedawson.reddit_sync.ui.activities;

import android.content.Context;

/**
 * The activity a feed opened over another one lives in.
 *
 * <p>Compile only, and named as the app names it — this one keeps its own name, since it is
 * declared in the manifest. Only what is called is declared.
 */
public class CasualActivity {
    /**
     * Opens somebody's profile, by name rather than by address.
     *
     * <p>This is Sync's own way in, and it is the only one: an address of the form
     * <code>reddit.com/user/@name</code> is not recognised — measured, and it opens Sync's own
     * browser showing reddit.com — because the matching rejects the <code>@</code> that keeps a
     * mirrored account from being mistaken for a Reddit one.
     *
     * <p>It builds the feed descriptor itself and starts the activity, so nothing of ours has
     * to know the shape of either.
     *
     * @param named The account, as <code>@handle</code> for a mirrored one.
     */
    public static void e1(Context context, String named) {
        throw new UnsupportedOperationException("Stub");
    }

    /** @return Whether the side panel or the drawer is open, which back closes first. */
    public boolean a() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Closes whichever of the side panel and the drawer is open. */
    public void O0() {
        throw new UnsupportedOperationException("Stub");
    }
}

package app.morphe.extension.syncforreddit.mirrored;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.http.instagram.InstagramLinks;
import app.morphe.extension.syncforreddit.http.x.XLinks;

/**
 * Catches a <b>post</b> that points at a service this bundle mirrors.
 *
 * <p><b>A link tapped in some words and a link post are opened by different doors.</b> Words go
 * through `LinkHelper.b`, which is where this bundle has always caught them. A post goes through
 * `LinkHelper.d`, which takes the post itself, works the address out of it and hands that to the
 * same `c` as everything else — so a Reddit post linking to X opened in the in-app browser while
 * the identical address written in a comment opened as a mirrored thread. Reported from a search
 * for `url:x.com`, where every result did it.
 *
 * <p>`d` cannot carry an injected call at all, because it takes an array — the same refusal that
 * keeps `c` out of reach. What it does do is ask `LinkHelper.a` for the address first, and that
 * one takes a post and answers a string, so it is where the address can be changed.
 *
 * <p><b>Answered from the start of that method, not at its returns.</b> It holds three of them
 * and the branches between them are offsets rather than instruction numbers, so inserting in
 * front of one risks being jumped over — the trap this repository has already paid for twice.
 * Nothing can branch to the first instruction, so the question is asked there: where this is a
 * post of a service we mirror, the address of our own thread is answered and Sync never works
 * one out; where it is anything else, nothing is answered and Sync carries on exactly as it did.
 *
 * @noinspection unused
 */
public final class MirroredLinks {
    private MirroredLinks() {}

    /**
     * What marks the one link that is meant to leave the app.
     *
     * <p>Where a post cannot be shown, this bundle offers <i>The post itself is on X</i> as the
     * way out — and that address is on X, so our own rewriting caught it and opened it straight
     * back in Sync. The reader was handed a way out that went nowhere.
     *
     * <p>A parameter rather than a list of addresses, because the only thing that distinguishes
     * it is that <b>we</b> wrote it: an identical address tapped anywhere else should still be
     * read in the app, which is the whole feature.
     */
    public static final String LEAVES_THE_APP = MirrorAddress.LEAVES_THE_APP;

    /**
     * @return Whether this tap has been dealt with, which means the address has been handed to
     *         whatever opens it outside Sync.
     *
     *         <p>Asked in front of everything else that looks at a tapped link, so the marked
     *         address is still intact: each rewrite refuses it, but only this takes it out of
     *         the app rather than leaving Sync to open it in its own browser.
     */
    public static boolean leavesTheApp(@Nullable Object context, @Nullable String address) {
        try {
            if (address == null || !address.contains(LEAVES_THE_APP)) {
                return false;
            }
            String bare = address
                    .replace("?" + LEAVES_THE_APP, "")
                    .replace("&" + LEAVES_THE_APP, "");
            if (!(context instanceof android.content.Context)) {
                return false;
            }
            android.content.Intent going = new android.content.Intent(
                    android.content.Intent.ACTION_VIEW, android.net.Uri.parse(bare));
            going.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                ((android.content.Context) context).startActivity(going);
                Logger.printInfo(() -> "mirrored: handed " + bare + " out of the app");
            } catch (android.content.ActivityNotFoundException nothing) {
                gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said("Nothing on this device can open " + bare));
            }
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not hand a link out: " + ex);
            return false;
        }
    }

    /**
     * @return Where this post should really be opened, or null to leave it to Sync.
     *
     *         <p>The address is read the way the method this stands in front of reads it, and
     *         anything that cannot be read is simply skipped — a post whose address we cannot
     *         work out is one Sync is left to open, which is what it would have done anyway.
     */
    @Nullable
    public static String insteadOfPost(@Nullable Object post) {
        try {
            if (!(post instanceof xa.d)) {
                return null;
            }
            String address = addressOf((xa.d) post);
            if (address == null || address.isEmpty()) {
                return null;
            }

            String instead = XLinks.insteadOf(address);
            if (instead == null || instead.equals(address)) {
                instead = InstagramLinks.rewrite(address);
            }
            if (instead == null || instead.equals(address)) {
                return null;
            }

            String opening = instead;
            Logger.printInfo(() -> "mirrored: opening a linked post as a mirror: " + opening);
            return instead;
        } catch (Throwable ex) {
            // A post opened the way Sync would have opened it is a far better outcome than a
            // tap that throws.
            Logger.printInfo(() -> "mirrored: could not read where a post points: " + ex);
            return null;
        }
    }

    /**
     * @return The address the post points at, trying what Sync tries in the order Sync tries
     *         it: the overridden address, then the post's own, then its media.
     */
    @Nullable
    private static String addressOf(xa.d post) {
        String overridden = quietly(post, 0);
        if (overridden != null && !overridden.isEmpty()) {
            return overridden;
        }
        String its = quietly(post, 1);
        if (its != null && !its.isEmpty()) {
            return its;
        }
        return quietly(post, 2);
    }

    /**
     * @return One of the three, or null where this build of the app does not answer it.
     *
     *         <p>Each is asked for on its own so that one of them being gone costs only that
     *         one: the three are the minifier's names and the next build of Sync may not have
     *         them, and the right answer then is to let Sync open the post itself.
     */
    @Nullable
    private static String quietly(xa.d post, int which) {
        try {
            switch (which) {
                case 0:
                    return post.H0();
                case 1:
                    return post.Z0();
                default:
                    return post.e1();
            }
        } catch (Throwable ex) {
            return null;
        }
    }
}

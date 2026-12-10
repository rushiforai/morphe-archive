package app.morphe.extension.syncforreddit.http.instagram;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * What a reader can still do with a post that is only mirrored, and what they are told when
 * they try to do something that cannot work.
 *
 * <p>A mirrored post is read-only by construction: voting, saving or replying would send one of
 * our made-up ids to Reddit about a post it has never heard of. Rather than let those fail
 * silently, {@link InstagramPatch} refuses them and calls in here, and what the reader gets is
 * a sentence saying why and a way to open the thing where it can actually be acted on.
 *
 * @noinspection unused
 */
public final class InstagramActions {
    /** Instagram's own address for a post, which its app claims as an app link. */
    private static final String INSTAGRAM = "https://www.instagram.com/p/";

    private static final String READ_ONLY =
            "This post is mirrored from Instagram. Open it there to take part";

    private static final String NOT_INSTALLED = "Nothing on this device opens Instagram links";

    /**
     * The post a refusal was last about.
     *
     * <p>Held so the action can offer the right one without being handed it: an action is
     * carried out from a menu that knows a Reddit post, and what it needs is the Instagram post
     * underneath. Volatile rather than synchronised — one is written and read per tap.
     */
    @Nullable
    private static volatile String lastRefused;

    private InstagramActions() {}

    /** Called where a write was refused, from the thread the interceptor runs on. */
    static void cannotBeActedOn(String shortcode) {
        lastRefused = shortcode;
        Utils.runOnMainThread(() -> gb.p.d(READ_ONLY));
    }

    /**
     * @return The post the reader is looking at, taken from the id Sync knows it by. Answers
     *         nothing for an ordinary Reddit post, which is what makes this safe to ask on
     *         every post: an action offered everywhere must do nothing where it does not apply.
     */
    @Nullable
    public static String shortcodeOf(@Nullable String redditId) {
        String shortcode = Instagram.shortcodeIn(redditId);
        return shortcode != null ? shortcode : lastRefused;
    }

    /**
     * Hands the post to whatever opens Instagram links.
     *
     * <p>No package is named and none has to be: Instagram verifies its own app links, so its
     * app takes the address where it is installed and a browser takes it otherwise. That is the
     * opposite of what the report row needed, where GitHub's app claiming the link was the
     * problem — here being claimed is the entire point.
     */
    public static boolean openInInstagram(Context where, @Nullable String shortcode) {
        if (shortcode == null || shortcode.isEmpty()) {
            return false;
        }
        try {
            Intent view = new Intent(Intent.ACTION_VIEW,
                    Uri.parse(INSTAGRAM + shortcode + "/"));
            view.addCategory(Intent.CATEGORY_BROWSABLE);
            view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            where.startActivity(view);
            Logger.printDebug(() -> "instagram: opened " + shortcode + " outside Sync");
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "instagram: nothing would open " + shortcode + ": " + ex);
            Utils.runOnMainThread(() -> gb.p.d(NOT_INSTALLED));
            return false;
        }
    }
}

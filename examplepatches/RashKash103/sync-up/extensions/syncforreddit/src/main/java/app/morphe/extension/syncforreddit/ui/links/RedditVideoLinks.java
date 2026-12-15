package app.morphe.extension.syncforreddit.ui.links;

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;

/**
 * Opens a link to a video uploaded into a post or a comment in Sync's own player.
 *
 * <p>A video put into the text of a post or a comment is published at
 * {@code reddit.com/link/<post>/video/<id>/player}, and Sync lets that one shape of Reddit
 * address out of the app, to a browser tab, because it cannot draw it as a post. The id in it is
 * the video's own on {@code v.redd.it}, so the address is rewritten to that, and Sync opens it in
 * its video viewer like any other Reddit video.
 *
 * @noinspection unused
 */
public final class RedditVideoLinks {
    private RedditVideoLinks() {}

    private static final Pattern VIDEO = Pattern.compile(
            "^(?:https?://)?(?:[a-z]+\\.)?reddit\\.com/link/[a-z0-9]+/video/([a-z0-9]+)(?:[/?#].*)?$",
            Pattern.CASE_INSENSITIVE);

    /** Called with every address Sync is about to open, before it decides what to do with it. */
    public static String insteadOf(@Nullable String address) {
        String video = videoFor(address);
        if (video == null) {
            return address;
        }
        Logger.printInfo(() -> "video link: playing " + video + " in Sync");
        return video;
    }

    /** @return The {@code v.redd.it} address a video link names, or null where it names none. */
    @Nullable
    static String videoFor(@Nullable String address) {
        if (address == null) {
            return null;
        }
        Matcher matcher = VIDEO.matcher(address.trim());
        return matcher.matches() ? "https://v.redd.it/" + matcher.group(1) : null;
    }
}

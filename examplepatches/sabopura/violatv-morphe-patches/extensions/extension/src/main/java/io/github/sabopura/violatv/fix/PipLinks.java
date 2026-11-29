package io.github.sabopura.violatv.fix;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B8. A link opened while a video plays in picture in picture (a channel from another app) asks the
 * player to shrink to the mini player, so the channel can open; Twitch's player refuses while in picture in
 * picture, and the link comes before Android says picture in picture ended, so the old video came back full
 * screen and the channel never opened (seen on 32.2.0 with a video; a live stream shrinks). While the switch is
 * on, a shrink asked during picture in picture is asked again once picture in picture has really ended.
 */
public final class PipLinks {
    private static final int FEATURE = Features.FIX_PIP_LINKS;
    /** The theatre asked to shrink during picture in picture, and where the ask came from. */
    private static WeakReference<Object> pending = new WeakReference<>(null);
    private static Object source;

    private PipLinks() {
    }

    /** Hook (ReplaceCalls of the theatre's shrink in the theatre screen's shrinkPlayer): asks it, and remembers an ask made in picture in picture. */
    public static boolean shrink(Object theatre, Object from) {
        boolean shrunk = false;
        boolean asked = false;
        try {
            shrunk = shrinkTheatre(theatre, from);
            asked = true;
            if (on() && inPictureInPicture(theatre)) {
                pending = new WeakReference<>(theatre);
                source = from;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return asked ? shrunk : shrinkTheatre(theatre, from);
    }

    /** Hook (ReplaceCalls of the player's picture in picture change in the theatre's listener): after it ends, the ask that waited. */
    public static void pictureInPictureChanged(Object player, boolean inPictureInPicture) {
        boolean told = false;
        try {
            tell(player, inPictureInPicture);
            told = true;
            if (inPictureInPicture) return;
            Object waiting = pending.get();
            pending = new WeakReference<>(null);
            if (waiting != null && on()) shrinkTheatre(waiting, source);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!told) tell(player, inPictureInPicture);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the theatre's shrink to the mini player (where the ask came from). */
    static boolean shrinkTheatre(Object theatre, Object from) {
        return false;
    }

    /** A bridge: the patch fills this with a read of the theatre's picture in picture flag. */
    static boolean inPictureInPicture(Object theatre) {
        return false;
    }

    /** A bridge: the patch fills this with the player's own picture in picture change. */
    static void tell(Object player, boolean inPictureInPicture) {
    }
}

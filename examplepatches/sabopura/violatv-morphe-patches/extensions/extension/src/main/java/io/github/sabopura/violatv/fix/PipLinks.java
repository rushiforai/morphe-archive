package io.github.sabopura.violatv.fix;

import android.app.Activity;
import android.app.Application;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.layout.NamedViews;
import io.github.sabopura.violatv.layout.ScreenWatch;

/**
 * Feature B8. A link opened while a video plays in picture in picture (a channel from another app) asks the
 * player to shrink to the mini player, so the channel can open; Twitch's player refuses while in picture in
 * picture, and the link comes before Android says picture in picture ended, so the old video came back full
 * screen and the channel never opened (seen on 32.2.0 with a video; a live stream shrinks). While the switch is
 * on, a shrink asked during picture in picture is asked again once picture in picture has really ended, and
 * watch-streak callout banners that Twitch leaves visible over the picture-in-picture window are hidden while in PiP.
 */
public final class PipLinks {
    private static final int FEATURE = Features.FIX_PIP_LINKS;
    static final Map<Activity, NamedViews> PIP_CALLOUTS = new WeakHashMap<>();
    /** The theatre asked to shrink during picture in picture, and where the ask came from. */
    private static WeakReference<Object> pending = new WeakReference<>(null);
    private static Object source;

    private PipLinks() {
    }

    public static void start(Application app) {
        ScreenWatch.add(app, new ScreenWatch.Look() {
            @Override
            public void look(Activity activity, View decor) {
                PipLinks.look(activity, decor);
            }

            @Override
            public void gone(Activity activity) {
                releaseCallouts(activity);
            }
        });
    }

    static void look(Activity activity, View decor) {
        try {
            if (on() && activity.isInPictureInPictureMode()) {
                NamedViews callouts = PIP_CALLOUTS.get(activity);
                if (callouts == null) {
                    callouts = new NamedViews(
                            "private_callouts_parent_container",
                            "private_callouts_container",
                            "chat_private_callouts_container",
                            "watch_streak_maintained_callout_compose_view");
                    PIP_CALLOUTS.put(activity, callouts);
                }
                callouts.look(activity, decor, true);
            } else {
                releaseCallouts(activity);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            for (NamedViews callouts : PIP_CALLOUTS.values()) callouts.putBack();
            PIP_CALLOUTS.clear();
        }
    }

    private static void releaseCallouts(Activity activity) {
        NamedViews callouts = PIP_CALLOUTS.remove(activity);
        if (callouts != null) callouts.putBack();
    }

    /**
     * Hook (ReplaceCalls of the theatre's shrink in the theatre screen's shrinkPlayer): asks it, once, and remembers
     * an ask made in picture in picture. An error of the theatre's goes on to Twitch as it would without ViolaTV; one
     * of the remembering stops the feature.
     */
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
            if (!asked) throw error;
            Guard.failed(FEATURE, error);
        }
        return shrunk;
    }

    /**
     * Hook (ReplaceCalls of the player's picture in picture change in the theatre's listener): tells it, once, and
     * after it ends, the ask that waited. An error of the player's goes on to Twitch as it would without ViolaTV; one
     * of the ask stops the feature.
     */
    public static void pictureInPictureChanged(Object player, boolean inPictureInPicture) {
        boolean told = false;
        try {
            tell(player, inPictureInPicture);
            told = true;
            if (on()) ScreenWatch.refresh(PipLinks::look);
            if (inPictureInPicture) return;
            Object waiting = pending.get();
            pending = new WeakReference<>(null);
            if (waiting != null && on()) shrinkTheatre(waiting, source);
        } catch (Throwable error) {
            if (!told) throw error;
            Guard.failed(FEATURE, error);
        }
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

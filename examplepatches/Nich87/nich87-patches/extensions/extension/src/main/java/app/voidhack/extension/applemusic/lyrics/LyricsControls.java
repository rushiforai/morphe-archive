package app.voidhack.extension.applemusic.lyrics;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import java.lang.ref.WeakReference;

import app.voidhack.extension.applemusic.tablet.LandscapeLyricsPreview;
import app.voidhack.extension.applemusic.tablet.SplitControls;

public final class LyricsControls {
    private static final String KEY = "keep_controls_visible";
    private static WeakReference<Host> active = new WeakReference<>(null);

    public interface Host {
        View getView();
        Bundle getArguments();
        boolean isHidden();
        boolean isResumed();
        void voidhackRefreshLyricsControls(boolean enabled);
    }

    private LyricsControls() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("voidhack_lyrics", Context.MODE_PRIVATE);
    }

    static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY, false);
    }

    static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY, enabled).apply();
        Host host = active.get();
        if (host != null && host.isResumed() && !host.isHidden() && hasPlaybackControls(host)) {
            host.voidhackRefreshLyricsControls(enabled);
        }
    }

    public static boolean shouldBlockFade(Object fragment, int visibility) {
        if (visibility != View.INVISIBLE || !(fragment instanceof Host host) || !hasPlaybackControls(host)) {
            return false;
        }
        if (active.get() != host) active = new WeakReference<>(host);
        return isEnabled(host.getView().getContext());
    }

    private static boolean hasPlaybackControls(Host host) {
        View root = host.getView();
        // Split layouts already keep playback controls visible and fade the lyrics source separately.
        return root != null && !LandscapeLyricsPreview.isPreview(host.getArguments())
                && !SplitControls.isInstalled(root);
    }
}

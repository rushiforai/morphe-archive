package app.spotifybyd.extension.widget;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;

import java.util.HashSet;
import java.util.Set;

/** BYD Destroyer Launcher's colours, for the widgets on its pages; other launchers' widgets keep their own. */
final class LauncherLook {
    /** Sent by the launcher when its colours may have changed. */
    static final String CHANGED = "com.gil.byd.destroyer.launcher.COLORS";
    private static final Uri LOOK = Uri.parse("content://com.gil.byd.destroyer.launcher.look");
    /** BYD Destroyer Launcher tells only the BYD Destroyer apps when its colours change, so this looks again now and then. */
    static final long KEEP_MS = 10_000;

    private Look day, night;
    private final Set<Integer> widgets = new HashSet<>();
    private long asked;

    /** Whether any widget here is on BYD Destroyer Launcher, so has colours that may change. */
    boolean shares() {
        return !widgets.isEmpty();
    }

    void forget() {
        asked = 0;
    }

    /** May wait for the launcher: not on the main thread. */
    Look of(Context context, int widget, boolean dark) {
        long now = SystemClock.elapsedRealtime();
        if (asked == 0 || now - asked >= KEEP_MS) {
            asked = now;
            ask(context);
        }
        Look shared = widgets.contains(widget) ? dark ? night : day : null;
        return shared != null ? shared : dark ? Look.NIGHT : Look.DAY;
    }

    private void ask(Context context) {
        widgets.clear();
        try {
            Bundle b = context.getContentResolver().call(LOOK, "colors", null, null);
            if (b == null) return;
            int[] ids = b.getIntArray("widgets");
            day = read(b.getBundle("day"));
            night = read(b.getBundle("night"));
            if (ids != null && day != null && night != null) for (int id : ids) widgets.add(id);
        } catch (Throwable ignored) {
            // Another launcher.
        }
    }

    private static Look read(Bundle b) {
        if (b == null) return null;
        for (String role : new String[]{"frame", "tile", "secondary_container", "primary", "on_primary", "on_surface", "on_surface_variant"}) {
            if (!b.containsKey(role)) return null;
        }
        return new Look(b.getInt("frame"), b.getInt("tile"), b.getInt("secondary_container"), b.getInt("primary"),
                b.getInt("on_primary"), b.getInt("on_surface"), b.getInt("on_surface_variant"));
    }
}

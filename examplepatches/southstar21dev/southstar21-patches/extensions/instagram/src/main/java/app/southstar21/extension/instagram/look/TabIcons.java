package app.southstar21.extension.instagram.look;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Keeps Look's color on the tab bar's icons. As the app starts they are tinted from the layout's
 * icon color, which Look recolors. But each tab switch tints them again, from the theme's
 * icon attribute, which in dark mode is the primary text color (left white): after a visit to
 * Reels, or anywhere else, the tab bar lost its color for good. So while a tab other than Reels
 * is selected, an icon tinted anything else gets the layout's color back. Over Reels the icons
 * stay as Instagram has them there, light over the video.
 */
public final class TabIcons {
    private static final String TAG = "southstar21/Look";
    private static final String PKG = "com.instagram.android";
    /** How often to look again for the tab bar while it is missing. */
    private static final long LOOKUP_MS = 1000;
    private static final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();

    private TabIcons() {
    }

    /** Starts keeping the tab icons in Look's color, when Look colors icons. Safe to call repeatedly. */
    public static void watch(Activity activity) {
        try {
            if (!LookEngine.supported() || !LookPatch.SETTINGS.isActive() || !LookSettings.icons()) return;
            if (watched.containsKey(activity)) return;
            int bar = id(activity, "tab_bar", "id");
            int icon = id(activity, "tab_icon", "id");
            int reels = id(activity, "clips_tab", "id");
            int color = id(activity, "igds_primary_icon", "color");
            if (bar == 0 || icon == 0 || color == 0) return;
            watched.put(activity, Boolean.TRUE);
            View decor = activity.getWindow().getDecorView();
            decor.getViewTreeObserver().addOnPreDrawListener(new Watcher(activity, decor, bar, icon, reels, color));
        } catch (Throwable t) {
            Log.e(TAG, "Tab icon color failed", t);
        }
    }

    /** The id of Instagram's resource [name], also when the app runs under another package name. */
    private static int id(Activity activity, String name, String type) {
        Resources res = activity.getResources();
        int id = res.getIdentifier(name, type, PKG);
        return id != 0 ? id : res.getIdentifier(name, type, activity.getPackageName());
    }

    private static final class Watcher implements ViewTreeObserver.OnPreDrawListener {
        private final Activity activity;
        private final View decor;
        private final int barId, iconId, reelsId, colorId;
        private WeakReference<ViewGroup> bar;
        private long lookupAt;
        /** The icon color, and the night mode it was read for. */
        private int color, colorFor = -1;

        Watcher(Activity activity, View decor, int barId, int iconId, int reelsId, int colorId) {
            this.activity = activity;
            this.decor = decor;
            this.barId = barId;
            this.iconId = iconId;
            this.reelsId = reelsId;
            this.colorId = colorId;
        }

        @Override
        public boolean onPreDraw() {
            try {
                frame();
            } catch (Throwable t) {
                decor.getViewTreeObserver().removeOnPreDrawListener(this);
                Log.e(TAG, "Tab icon color failed", t);
            }
            return true;
        }

        private void frame() {
            ViewGroup tabs = bar != null ? bar.get() : null;
            if (tabs == null || !tabs.isAttachedToWindow()) {
                long now = SystemClock.uptimeMillis();
                if (now < lookupAt) return;
                lookupAt = now + LOOKUP_MS;
                View found = decor.findViewById(barId);
                tabs = found instanceof ViewGroup ? (ViewGroup) found : null;
                bar = tabs != null ? new WeakReference<>(tabs) : null;
                if (tabs == null) return;
            }
            if (!tabs.isShown()) return;
            if (reelsId != 0) {
                View reels = tabs.findViewById(reelsId);
                if (reels != null && reels.isSelected()) return;
            }
            int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (night != colorFor) {
                colorFor = night;
                color = activity.getColor(colorId);
            }
            for (int i = 0; i < tabs.getChildCount(); i++) {
                View tab = tabs.getChildAt(i);
                View found = tab.getId() == iconId ? tab : tab.findViewById(iconId);
                if (!(found instanceof ImageView)) continue;
                ImageView icon = (ImageView) found;
                ColorStateList tint = icon.getImageTintList();
                // Only an icon Instagram tints: one it draws in its own colors is left alone.
                if (tint == null || !tint.isStateful() && tint.getDefaultColor() == color) continue;
                icon.setImageTintList(ColorStateList.valueOf(color));
            }
        }
    }
}

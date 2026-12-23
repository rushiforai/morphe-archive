package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Outline;
import android.graphics.Path;
import android.os.Build;
import android.view.View;
import android.view.ViewOutlineProvider;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Subreddit icons in one of Material 3 Expressive's shapes, the 9-sided cookie, where chosen.
 * Android can only clip a view to an outline that is not convex from Android 13, so below that
 * they stay round.
 */
final class Avatars {
    private Avatars() {}

    private static final String[] ICONS = {"subview", "section_header_view_subview"};

    /** Each icon's own outline and clipping, given back where the style is off. */
    private static final Map<View, Object[]> had = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static final ViewOutlineProvider COOKIE = new ViewOutlineProvider() {
        private final Path path = new Path();

        @Override
        public void getOutline(View view, Outline outline) {
            float cx = view.getWidth() / 2f;
            float cy = view.getHeight() / 2f;
            float reach = Math.min(cx, cy);
            path.reset();
            int points = 90;
            for (int at = 0; at < points; at++) {
                double angle = 2 * Math.PI * at / points - Math.PI / 2;
                // Broad, round lobes and narrower notches, as Material's cookie: a star whose
                // inner radius is 0.8 with its corners well rounded. A plain cosine made the
                // lobes pointed and read as a badge.
                double notch = (1 - Math.cos(9 * (angle + Math.PI / 2))) / 2;
                float distance = (float) ((1 - 0.12 * Math.pow(notch, 1.7)) * reach);
                float x = cx + (float) Math.cos(angle) * distance;
                float y = cy + (float) Math.sin(angle) * distance;
                if (at == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            path.close();
            if (Build.VERSION.SDK_INT >= 30) outline.setPath(path);
        }
    };

    static boolean nothingWorn() {
        return had.isEmpty();
    }

    static void dress(View root, boolean on, float density) {
        boolean can = Build.VERSION.SDK_INT >= 33;
        for (String name : ICONS) {
            for (View icon : ExpressiveLook.all(root, name)) {
                if (on && can) {
                    if (!had.containsKey(icon)) {
                        had.put(icon, new Object[] {icon.getOutlineProvider(),
                                icon.getClipToOutline()});
                    }
                    if (icon.getOutlineProvider() != COOKIE) {
                        icon.setOutlineProvider(COOKIE);
                        icon.setClipToOutline(true);
                    }
                } else {
                    Object[] was = had.remove(icon);
                    if (was != null) {
                        icon.setOutlineProvider((ViewOutlineProvider) was[0]);
                        icon.setClipToOutline((Boolean) was[1]);
                    }
                }
            }
        }
    }
}

package app.southstar21.extension.instagram.look;

import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.Map;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Look's Large stories: bigger profile pictures in the Home stories row.
 *
 * Each item's avatar view (picture, ring, badges, the "Your story" plus) is measured at Instagram's
 * own size and then reported 1.2 times as big, so the item and the name under it make room for it,
 * and its content is scaled by the same amount about its top corner. The content keeps Instagram's
 * geometry, so the ring stays centered on the picture whatever Instagram sets when it binds a
 * story. The scale is a view property set once per view; nothing is redrawn or laid out again.
 * Real sizes would mean overriding the pixel sizes Instagram gives each part at every bind, so the
 * scale stays, and a story animation that reads the picture's unscaled size is a little smaller.
 */
public final class LayoutStories {
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Large stories");
    static final float FACTOR = 1.2f;
    /** How far up from the avatar view the tray's container may be. */
    private static final int TRAY_DEPTH = 4;

    private LayoutStories() {
    }

    /** 0 until the settings are read, then 1 for off (or after a failure) and 2 for on. */
    private static int state;
    private static int trayId;
    /** Every scaled content view, to put back if something goes wrong. */
    private static final Map<View, Boolean> SCALED = new WeakHashMap<>();

    /** Hook, before the avatar view measures: the width spec to measure its content with. */
    public static int widthSpec(View avatar, int spec) {
        if (state == 1) return spec;
        try {
            if (!inTray(avatar)) return spec;
            ViewGroup.LayoutParams lp = avatar.getLayoutParams();
            return lp != null && lp.width >= 0 ? spec : shrink(spec);
        } catch (Throwable t) {
            fail(t);
            return spec;
        }
    }

    /** Hook, before the avatar view measures: the height spec to measure its content with. */
    public static int heightSpec(View avatar, int spec) {
        if (state == 1) return spec;
        try {
            if (!inTray(avatar)) return spec;
            ViewGroup.LayoutParams lp = avatar.getLayoutParams();
            return lp != null && lp.height >= 0 ? spec : shrink(spec);
        } catch (Throwable t) {
            fail(t);
            return spec;
        }
    }

    /**
     * Hook, after the avatar view measured: the width to report, or -1 to keep Instagram's. Also
     * scales the content, the first time only.
     */
    public static int measuredWidth(View avatar) {
        if (state == 1) return -1;
        try {
            if (!(avatar instanceof ViewGroup)) return -1;
            if (!inTray(avatar)) {
                unscale((ViewGroup) avatar);
                return -1;
            }
            ViewGroup group = (ViewGroup) avatar;
            if (group.getChildCount() == 0) return -1;
            View content = group.getChildAt(0);
            float pivotX = group.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? content.getMeasuredWidth() : 0f;
            if (content.getScaleX() != FACTOR || content.getPivotX() != pivotX) {
                content.setPivotX(pivotX);
                content.setPivotY(0f);
                content.setScaleX(FACTOR);
                content.setScaleY(FACTOR);
                SCALED.put(content, Boolean.TRUE);
            }
            return Math.round(avatar.getMeasuredWidth() * FACTOR);
        } catch (Throwable t) {
            fail(t);
            return -1;
        }
    }

    /** Hook, after the avatar view measured: the height to report. Only called after measuredWidth said so. */
    public static int measuredHeight(View avatar) {
        try {
            return Math.round(avatar.getMeasuredHeight() * FACTOR);
        } catch (Throwable t) {
            fail(t);
            return avatar.getMeasuredHeight();
        }
    }

    /**
     * Instagram's size again for an avatar view measured outside the row. Avatar views are
     * recycled between the row and other trays (the floating one that drops under the header on a
     * warm start), and one coming from the row still had its content scaled: in a slot of
     * Instagram's size the picture was cut off and the names ran into it.
     */
    private static void unscale(ViewGroup avatar) {
        if (avatar.getChildCount() == 0) return;
        View content = avatar.getChildAt(0);
        if (SCALED.remove(content) == null) return;
        content.setScaleX(1f);
        content.setScaleY(1f);
    }

    private static int shrink(int spec) {
        int mode = View.MeasureSpec.getMode(spec);
        if (mode == View.MeasureSpec.UNSPECIFIED) return spec;
        return View.MeasureSpec.makeMeasureSpec(Math.round(View.MeasureSpec.getSize(spec) / FACTOR), mode);
    }

    /** Whether [avatar] is an item of the Home stories row. */
    private static boolean inTray(View avatar) {
        if (state == 0) read(avatar);
        if (state != 2) return false;
        ViewParent p = avatar.getParent();
        for (int i = 0; i < TRAY_DEPTH && p instanceof View; i++, p = p.getParent()) {
            if (((View) p).getId() == trayId) return true;
        }
        return false;
    }

    private static void read(View view) {
        state = 1;
        if (!LookEngine.supported() || !LookPatch.SETTINGS.isActive() || !LookSettings.largeStories()) return;
        Resources r = view.getResources();
        trayId = r.getIdentifier("reels_tray_container", "id", view.getContext().getPackageName());
        if (trayId != 0) state = 2;
    }

    private static void fail(Throwable t) {
        if (state == 1) return;
        state = 1;
        Health.report(FEATURE, t);
        // Instagram's size again: the items are measured at it from now on.
        for (View content : SCALED.keySet()) {
            try {
                content.setScaleX(1f);
                content.setScaleY(1f);
                content.requestLayout();
            } catch (Throwable ignored) {
            }
        }
        SCALED.clear();
    }
}

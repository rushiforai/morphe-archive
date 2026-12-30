package app.southstar21.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.reddit.bar.RedditApp;
import app.southstar21.extension.shared.bar.Logo;
import app.southstar21.extension.shared.menu.PatchesMenu;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The way to our menu in Reddit's sidebar: the first row of its list, one of Reddit's own with an icon and a
 * line of text. Reddit lays it out, colors it, scrolls it and tells of its taps as with the others; only the
 * logo, the text and what a tap does are ours. Reddit has these rows twice, composed and as ordinary views,
 * and decides itself which it shows.
 */
@SuppressWarnings("unused")
public final class SidebarRow {
    /** A picture that Reddit has but none of its rows here. The logo stands in for it. */
    private static final String STAND_IN = "icon_accessibility"; // i18n: skip
    private static final int TEXT = android.R.string.untitled;
    private static final float ICON_DP = 24;
    /** The menu has grown over the whole screen by then. */
    private static final long COVERED_MS = 600;

    private static Context app;
    private static Object row;
    private static int icon;
    private static Bitmap logo;
    /** What shows our row. */
    private static WeakReference<View> shown = new WeakReference<>(null);

    private SidebarRow() {
    }

    static void start(Context context) {
        app = context.getApplicationContext();
    }

    // region From Reddit, most of it while it composes: nothing in here may throw

    /** Reddit's rows with ours above them. */
    public static List<?> add(List<?> rows) {
        try {
            if (row == null && app != null) {
                icon = Res.id(app, STAND_IN, "drawable");
                if (icon != 0) row = Bridge.newSidebarRow(TEXT, icon);
            }
            if (row == null || rows == null || rows.contains(row)) return rows;
            List<Object> all = new ArrayList<>(rows.size() + 1);
            all.add(row);
            all.addAll(rows);
            return all;
        } catch (Throwable t) {
            // The settings have the card.
            Log.e(RedditHooks.TAG, "The row can't be put into the sidebar", t);
            return rows;
        }
    }

    /** Whether {@code item} is our row, which {@code view} is about to show. */
    public static boolean shows(Object item, View view) {
        if (item == null || item != row) return false;
        shown = new WeakReference<>(view);
        return true;
    }

    /** Fills an ordinary view if {@code item} is our row, and says whether it is. */
    public static boolean fill(Object item, TextView text, View badge) {
        if (!shows(item, text)) return false;
        try {
            text.setText(name());
            text.setContentDescription(name());
            text.setEllipsize(TextUtils.TruncateAt.END);
            text.setCompoundDrawablesRelativeWithIntrinsicBounds(new BitmapDrawable(text.getResources(), logo()), null, null, null);
            text.setCompoundDrawableTintList(text.getTextColors());
            badge.setVisibility(View.GONE);
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The row in the sidebar can't be filled", t);
        }
        return true;
    }

    /** What a composed row says in place of Reddit's text {@code id}, or null for that one. */
    public static String text(int id) {
        return id == TEXT ? name() : null;
    }

    /** The picture in place of Reddit's icon {@code id}, or null for that one. */
    public static Bitmap icon(int id) {
        try {
            return id != 0 && id == icon ? logo() : null;
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The logo in the sidebar can't be drawn", t);
            return null;
        }
    }

    /** A tap on the row at {@code place} in {@code rows}. Opens the menu if it's ours, and says whether it is. */
    public static boolean open(List<?> rows, int place) {
        if (row == null || rows == null || place < 0 || place >= rows.size() || rows.get(place) != row) return false;
        try {
            View view = shown.get();
            Activity activity = view == null ? null : SettingsCard.activity(view.getContext());
            if (activity == null) return true;
            PatchesMenu.open(activity, RedditApp.MENU, view);
            // Under the menu, once that covers it: two things moving at a time look broken.
            view.postDelayed(() -> close(view), COVERED_MS);
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The menu can't be opened out of the sidebar", t);
        }
        return true;
    }

    // endregion

    private static String name() {
        return Tr.t("southstar21 Patches");
    }

    /** On the way back from the menu the page is there again, not the sidebar. */
    private static void close(View view) {
        try {
            for (ViewParent up = view.getParent(); up != null; up = up.getParent()) {
                if (Bridge.closeDrawer(up)) return;
            }
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The sidebar can't be closed", t);
        }
    }

    /**
     * The Orbit 21 mark as wide as Reddit's icons, in one color: Reddit gives it that of the others. This small
     * the logo's own shades, shadow and rim would only blur it.
     */
    private static Bitmap logo() {
        int size = Math.round(ICON_DP * app.getResources().getDisplayMetrics().density);
        if (logo != null && logo.getWidth() == size) return logo;
        Path[] mark = Logo.mark();
        RectF box = new RectF(), part = new RectF();
        for (Path shape : mark) {
            shape.computeBounds(part, true);
            box.union(part);
        }
        Bitmap picture = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(picture);
        float scale = size / box.width();
        canvas.translate(0, (size - box.height() * scale) / 2f);
        canvas.scale(scale, scale);
        canvas.translate(-box.left, -box.top);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (Path shape : mark) canvas.drawPath(shape, paint);
        return logo = picture;
    }
}

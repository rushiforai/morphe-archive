package app.morphe.extension.syncforreddit.ui.glass;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Comments drawn as one pane of glass per thread, with a fine etched line between comments.
 *
 * <p>Drawn as the background of the comments list rather than on each row, from where every row
 * is drawn on this frame, so it holds through scrolling, recycled rows, a thread that began above
 * the screen, and the fold of a collapse. The rows themselves wear only a press ripple.
 *
 * <p>A thread begins at a top-level comment, which is the comment indented least: the first
 * comment under the post always is one, so the smallest indent a list has shown is the top
 * level's.
 */
final class ThreadPanes extends android.graphics.drawable.Drawable {
    private final GlassLook.Palette palette;
    private final float density;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shade = new Paint();
    private final Paint light = new Paint();
    private final RectF pane = new RectF();

    /** The smallest indent each list has shown, which is the top level's. */
    private static final Map<View, Integer> topLevel = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** What each list was last drawn from, so a frame that moves nothing draws nothing anew. */
    private static final Map<View, Integer> drawnFrom = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Holds no view: the drawing is kept in a weak map keyed by the list it is drawn behind, and a
     * value that held its own key would keep the list, and its screen, in memory for good. The
     * list is the drawing's callback, which Android holds weakly.
     */
    ThreadPanes(GlassLook.Palette palette, float density) {
        this.palette = palette;
        this.density = density;
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(palette.fill());
        int rim = palette.edge();
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(Math.max(1f, GlassLook.EDGE_DP * density));
        edge.setColor(rim);
        // An etch is a groove: a dark hairline with a light one under it.
        boolean dark = palette.dark;
        shade.setColor(dark ? 0x59000000 : 0x1F000000);
        light.setColor(dark ? 0x14FFFFFF : 0xB3FFFFFF);
    }

    /** Whether a row is a comment, or the row that loads more of them, rather than the post. */
    static boolean isComment(View row) {
        return indentOf(row) >= 0;
    }

    /** @return How far in a comment's words begin, or -1 for a row that is not a comment. */
    static int indentOf(View row) {
        View info = row.findViewById(GlassLook.id("comment_row_info"));
        if (info != null) {
            int left = 0;
            for (View at = info; at != null && at != row; ) {
                left += at.getLeft();
                Object up = at.getParent();
                at = up instanceof View ? (View) up : null;
            }
            return left;
        }
        // "View more" is a text view of its own, indented by its padding.
        if (row instanceof TextView && row.getClass().getSimpleName().equals("LoadingTextView")) {
            return ((TextView) row).getTotalPaddingLeft();
        }
        return -1;
    }

    /** @return Whether a row begins a thread. */
    static boolean beginsAThread(ViewGroup list, View row) {
        int indent = indentOf(row);
        if (indent < 0) return false;
        Integer least = topLevel.get(list);
        if (least == null || indent < least) {
            topLevel.put(list, indent);
            least = indent;
        }
        return indent <= least + Math.round(2 * list.getResources().getDisplayMetrics().density);
    }

    /** Redraws the panes where anything they are drawn from has moved since the last frame. */
    static void follow(ViewGroup list) {
        int hash = 17;
        for (int at = 0; at < list.getChildCount(); at++) {
            View row = list.getChildAt(at);
            Rect clip = row.getClipBounds();
            hash = 31 * hash + Math.round(row.getY());
            hash = 31 * hash + row.getHeight();
            hash = 31 * hash + (clip == null ? -1 : clip.bottom);
            hash = 31 * hash + (row.getVisibility() == View.VISIBLE ? 1 : 0);
        }
        Integer was = drawnFrom.put(list, hash);
        if (was == null || was != hash) list.invalidate();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (!(getCallback() instanceof ViewGroup)) return;
        ViewGroup list = (ViewGroup) getCallback();
        List<View> rows = new ArrayList<>();
        for (int at = 0; at < list.getChildCount(); at++) {
            View row = list.getChildAt(at);
            if (row.getVisibility() == View.VISIBLE && row.getHeight() > 0 && isComment(row)) {
                rows.add(row);
            }
        }
        if (rows.isEmpty()) return;
        Collections.sort(rows, (a, b) -> Float.compare(a.getY(), b.getY()));
        float radius = GlassConfig.cornerDp * density;
        float hair = Math.max(1f, density * 0.75f);
        int bottomOfList = list.getHeight();
        int start = 0;
        while (start < rows.size()) {
            int end = start + 1;
            while (end < rows.size() && !beginsAThread(list, rows.get(end))) end++;
            View first = rows.get(start);
            View last = rows.get(end - 1);
            float top = first.getY();
            float bottom = last.getY() + drawnHeight(last);
            // A thread that began above the screen, or goes on below it, has its rounding there.
            if (!beginsAThread(list, first)) top = Math.min(top, -radius);
            if (end == rows.size() && bottom >= bottomOfList - 1) bottom += radius;
            pane.set(first.getX(), top, first.getX() + first.getWidth(), bottom);
            canvas.drawRoundRect(pane, radius, radius, fill);
            if ((edge.getColor() >>> 24) != 0) {
                float inset = edge.getStrokeWidth() / 2f;
                pane.inset(inset, inset);
                canvas.drawRoundRect(pane, radius, radius, edge);
            }
            for (int at = start + 1; at < end; at++) {
                View row = rows.get(at);
                float y = row.getY();
                float from = row.getX() + Math.max(0, indentOf(row)) - 4 * density;
                float to = row.getX() + row.getWidth() - 12 * density;
                if (to <= from) continue;
                canvas.drawRect(from, y - hair, to, y, shade);
                canvas.drawRect(from, y, to, y + hair, light);
            }
            start = end;
        }
    }

    /** How tall a row is drawn, which a collapse's fold clips to less than its height. */
    private static float drawnHeight(View row) {
        Rect clip = row.getClipBounds();
        return clip != null ? Math.min(row.getHeight(), clip.bottom) : row.getHeight();
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(@Nullable ColorFilter filter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

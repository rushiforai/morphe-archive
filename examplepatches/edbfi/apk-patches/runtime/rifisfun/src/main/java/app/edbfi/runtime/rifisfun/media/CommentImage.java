// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.media;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.style.ReplacementSpan;
import android.text.style.URLSpan;
import android.util.Log;
import android.widget.TextView;
import app.edbfi.behaviour.rifisfun.media.ImageLinks;
import com.bumptech.glide.c;
import com.bumptech.glide.m;
import com.bumptech.glide.n;
import com.bumptech.glide.request.target.h;
import com.bumptech.glide.request.target.i;
import r6.e;
import s6.b;

/**
 * An image in a comment, drawn over its link's text. Its box has the same size before and after the image loads, so the
 * row keeps its height. It is also the target rif's own Glide loads the image into, as rif's flair emoji are.
 */
final class CommentImage extends ReplacementSpan implements i<Drawable> {
    /** Space above and below the box. */
    private static final int GAP_DP = 4;
    /** The box is a faint shade of the text's color, which suits every theme. */
    private static final int BOX_ALPHA = 0x18000000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final TextView view;
    private final URLSpan link;
    private final CommentText.Setting setting;
    private final Resources resources;
    private final int height;
    private final int gap;
    private final float density;
    private final Paint box = new Paint();
    /** What the image is being or was loaded with, or null. */
    private n requests;
    private e request;
    private Drawable image;

    CommentImage(TextView view, URLSpan link, CommentText.Setting setting) {
        this.view = view;
        this.link = link;
        this.setting = setting;
        resources = view.getResources();
        density = resources.getDisplayMetrics().density;
        height = Math.round(ImageLinks.HEIGHT_DP * density);
        gap = Math.round(GAP_DP * density);
    }

    /** The box's width now: rif keeps its rows when its window changes its size, and lays their text out again. */
    private int width() {
        return Math.round(ImageLinks.widthDp(resources.getConfiguration().screenWidthDp) * density);
    }

    /** Loads the image, unless it already is, for as long as the row's activity lives or until {@link #clear}. */
    void load() {
        if (requests != null) return;
        n glide = c.t(view.getContext());
        // Fitted inside the box as it is decoded, never by its shorter side: Glide's default would decode all of a very
        // tall screenshot.
        m<?> load = (m<?>) glide.k(link.getURL()).Q();
        requests = glide;
        load.r0(this);
    }

    /** Stops loading the image and gives its memory back to Glide. */
    void clear() {
        n glide = requests;
        requests = null;
        if (glide != null) glide.e(this);
    }

    /** Selectable text keeps a drawing of its lines, which the view renews when the span is set again where it is. */
    private void redraw() {
        if (view.getText() instanceof Spannable) {
            Spannable text = (Spannable) view.getText();
            int start = text.getSpanStart(this);
            if (start >= 0) text.setSpan(this, start, text.getSpanEnd(this), text.getSpanFlags(this));
        }
        view.invalidate();
    }

    /** Shows the link again, and has Glide forget the image, which it would load once the phone is back online. */
    private void giveUp() {
        if (view.getText() instanceof Spannable) ((Spannable) view.getText()).removeSpan(this);
        // Not now: Glide is in the middle of this request.
        MAIN.post(this::clear);
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
        if (metrics != null) {
            metrics.ascent = metrics.top = -height - gap;
            metrics.descent = metrics.bottom = gap;
        }
        return width();
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
        int left = Math.round(x);
        // A card in a list of several columns can be narrower than the box.
        int room = view.getWidth() - view.getTotalPaddingLeft() - view.getTotalPaddingRight() - left;
        int width = room > 0 ? Math.min(width(), room) : width();
        box.setColor(paint.getColor() & 0xFFFFFF | BOX_ALPHA);
        canvas.drawRect(left, y - height, left + width, y, box);
        if (image == null) return;
        float scale = ImageLinks.scale(image.getIntrinsicWidth(), image.getIntrinsicHeight(), width, height, density);
        int drawnWidth = Math.max(1, Math.round(image.getIntrinsicWidth() * scale));
        int drawnHeight = Math.max(1, Math.round(image.getIntrinsicHeight() * scale));
        int drawnLeft = left + (width - drawnWidth) / 2;
        int drawnTop = y - height + (height - drawnHeight) / 2;
        image.setBounds(drawnLeft, drawnTop, drawnLeft + drawnWidth, drawnTop + drawnHeight);
        try {
            image.draw(canvas);
        } catch (RuntimeException error) {
            // Android 8 draws selected text that is dragged in software, which can't draw Glide's hardware bitmaps.
            Log.w(CommentText.TAG, "Can't draw a comment's image", error);
        }
    }

    @Override
    public void onResourceReady(Drawable resource, b<? super Drawable> transition) {
        image = resource;
        redraw();
    }

    @Override
    public void onLoadFailed(Drawable placeholder) {
        image = null;
        CommentText.failed(link);
        giveUp();
    }

    /** Glide takes the image back, and may draw another in its bitmap: when cleared, or when the activity ends. */
    @Override
    public void onLoadCleared(Drawable placeholder) {
        image = null;
        redraw();
    }

    /**
     * Glide asks this at the start of a load, also of one it resumes. The phone may have left Wi-Fi since rif filled the row
     * or left the screen.
     */
    @Override
    public void getSize(h ready) {
        if (setting.allowsImages()) ready.d(width(), height);
        else giveUp();
    }

    @Override
    public void setRequest(e request) {
        this.request = request;
    }

    @Override
    public e getRequest() {
        return request;
    }

    @Override
    public void removeCallback(h ready) {}

    @Override
    public void onLoadStarted(Drawable placeholder) {}

    @Override
    public void onStart() {}

    @Override
    public void onStop() {}

    @Override
    public void onDestroy() {}
}

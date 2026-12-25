package app.hushmessenger.extension;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

/**
 * HushGram's DescriptionInfo on a category page's switch rows: the switch shows its name alone with a small round "?"
 * at the end of it, and a tap on the "?" opens the help sheet with what the switch does (and a picture of it, for a look
 * setting). The rest of the row still flips the switch. The descriptions come back under the names with the main
 * page's view switch, during a search and while a screen reader explores by touch, and a row with a picture keeps its
 * "?" then, so the picture stays a tap away. A new row's dot stays, with the "?" after it.
 */
final class DescriptionInfo {
    private DescriptionInfo() {}

    /**
     * Puts [summary] behind a "?" on [title] when [behind], keeps the "?" alone when [pictured], or puts the row back as
     * it was built. [open] shows the help sheet.
     */
    @SuppressLint("ClickableViewAccessibility") // A screen reader gets the description in the row's own words instead.
    static void bind(SettingsUi ui, TextView title, TextView summary, boolean behind, boolean pictured, Runnable open) {
        Drawable end = title.getCompoundDrawablesRelative()[2];
        Drawable dot = end instanceof Beside ? ((Beside) end).first : end instanceof NewRowDots.Dot ? end : null;
        if (summary != null) summary.setVisibility(behind ? View.GONE : View.VISIBLE);
        if (!behind && !pictured) {
            if (end instanceof Beside || end instanceof Mark) title.setCompoundDrawablesRelative(null, null, dot, null);
            title.setOnTouchListener(null);
            return;
        }
        if (end instanceof Mark || end instanceof Beside) return;
        // As tall as the title's letters, so a larger font size grows it with them.
        int size = Math.max(ui.dp(16), Math.round(title.getTextSize()));
        Mark mark = new Mark(Mark.fill(ui), ui.heading, size);
        mark.setBounds(0, 0, size, size);
        if (dot != null) title.setCompoundDrawablesRelative(null, null, new Beside(dot, mark, ui.dp(6)), null);
        else {
            title.setCompoundDrawablesRelative(null, null, mark, null);
            title.setCompoundDrawablePadding(ui.dp(6));
        }
        title.setOnTouchListener((view, event) -> {
            if (!onMark((TextView) view, event.getX(), ui.dp(12))) return false;
            if (event.getActionMasked() == MotionEvent.ACTION_UP) open.run();
            return true;
        });
    }

    /** Whether [title] shows a "?". */
    static boolean marked(TextView title) {
        Drawable end = title.getCompoundDrawablesRelative()[2];
        return end instanceof Mark || end instanceof Beside;
    }

    /** Where the "?" is across [title], for the tests: the middle of it, from the view's left. */
    static float markX(TextView title) {
        Drawable end = title.getCompoundDrawablesRelative()[2];
        int wide = end instanceof Beside ? ((Beside) end).second.getBounds().width() : end.getBounds().width();
        boolean rtl = title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        return rtl ? title.getPaddingLeft() + wide / 2f : title.getWidth() - title.getPaddingRight() - wide / 2f;
    }

    /** Whether [x] in [title] falls on its "?", with [give] before it for a finger's width. */
    static boolean onMark(TextView title, float x, int give) {
        Drawable end = title.getCompoundDrawablesRelative()[2];
        if (!(end instanceof Mark) && !(end instanceof Beside)) return false;
        int reach = end instanceof Beside ? ((Beside) end).second.getBounds().width() + ((Beside) end).gap + give
            : end.getBounds().width() + title.getCompoundDrawablePadding() + give;
        boolean rtl = title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        return rtl ? x <= title.getPaddingLeft() + reach : x >= title.getWidth() - title.getPaddingRight() - reach;
    }

    /** A new row's dot and the "?" side by side at the end of the title, the dot first. */
    static final class Beside extends Drawable {
        final Drawable first, second;
        final int gap;

        Beside(Drawable first, Drawable second, int gap) {
            this.first = first;
            this.second = second;
            this.gap = gap;
            setBounds(0, 0, first.getBounds().width() + gap + second.getBounds().width(),
                Math.max(first.getBounds().height(), second.getBounds().height()));
        }

        @Override public int getIntrinsicWidth() { return getBounds().width(); }

        @Override public int getIntrinsicHeight() { return getBounds().height(); }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            // The title hands its reading direction on, so right to left puts the "?" on the left.
            boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            Drawable left = rtl ? second : first, right = rtl ? first : second;
            place(canvas, left, bounds.left, bounds);
            place(canvas, right, bounds.right - right.getBounds().width(), bounds);
        }

        private static void place(Canvas canvas, Drawable drawable, int left, Rect bounds) {
            Rect own = drawable.getBounds();
            int saved = canvas.save();
            canvas.translate(left - own.left, bounds.top + (bounds.height() - own.height()) / 2f - own.top);
            drawable.draw(canvas);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) {
            first.setAlpha(alpha);
            second.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public void setColorFilter(ColorFilter filter) {
            first.setColorFilter(filter);
            second.setColorFilter(filter);
            invalidateSelf();
        }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** The round "?": the heading blue on a disc of that blue at a tenth over the card, 4.5:1 or more in every look. */
    static final class Mark extends Drawable {
        final int fill, color;
        private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG), letter = new Paint(Paint.ANTI_ALIAS_FLAG);

        Mark(int fill, int color, int size) {
            this.fill = fill;
            this.color = color;
            disc.setColor(fill);
            letter.setColor(color);
            letter.setTextAlign(Paint.Align.CENTER);
            letter.setTextSize(size * 0.66f);
            letter.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        }

        // The "?" on it: light 4.68:1, dark 5.13:1.
        static int fill(SettingsUi ui) { return PicturePair.Palette.blend(ui.heading, ui.card, 0.1f); }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float x = bounds.exactCenterX(), y = bounds.exactCenterY();
            canvas.drawCircle(x, y, Math.min(bounds.width(), bounds.height()) / 2f, disc);
            Paint.FontMetrics metrics = letter.getFontMetrics();
            canvas.drawText("?", x, y - (metrics.ascent + metrics.descent) / 2, letter);
        }

        @Override public void setAlpha(int alpha) {
            disc.setAlpha(alpha);
            letter.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public void setColorFilter(ColorFilter filter) {
            disc.setColorFilter(filter);
            letter.setColorFilter(filter);
            invalidateSelf();
        }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}

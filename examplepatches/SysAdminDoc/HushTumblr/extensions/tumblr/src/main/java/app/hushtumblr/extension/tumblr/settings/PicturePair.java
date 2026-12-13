/*
 * Ported from https://github.com/SysAdminDoc/HushGram (GPL-3.0), pictures/PicturePair.java,
 * modified for HushTumblr (Tumblr), 2026: Tumblr's dashboard posts, header and bottom bar in
 * place of Instagram's screens, plain shapes in place of the app's own icons.
 */
package app.hushtumblr.extension.tumblr.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.function.Consumer;

/**
 * What a visual setting does, as two small phone sketches side by side: the setting off (or at one
 * end of its choices) and on (or at the other), each with its label under it. The sketches come
 * from {@link Sketches}.
 *
 * <p>Nothing here is Tumblr's artwork or a screenshot: every shape is drawn in code from the
 * {@link Palette}, so the repo carries none of the company's material. Sized in dp, so it scales
 * with the screen's density. In a right-to-left layout the pair is mirrored as a whole: the first
 * frame sits on the right, as its label does, and each sketch reads the other way. Drawing never
 * throws: a sketch that fails is reported once and the whole block hides, so the sheet shows
 * without it.
 */
final class PicturePair extends LinearLayout {
    /** One phone's width, bezel included, in dp. */
    static final int PHONE_DP = 84;
    /** The most room each half of the pair takes, in dp: a phone and the space round it. */
    static final int HALF_DP = 112;
    /** The gap between a phone and its label, in dp. */
    static final int LABEL_GAP_DP = 6;

    /** The colors a picture is drawn in, all opaque. */
    static final class Palette {
        /** The phone's screen, behind everything a sketch draws. */
        final int screen;
        /** The phone's bezel round the screen. */
        final int edge;
        /** Quiet blocks: photos, cards, a video. */
        final int block;
        /** Quiet bars: the bottom bar, the band round a header. */
        final int bar;
        /** Quiet marks: lines of text, icons, avatars on a block. */
        final int line;
        /** Something near white, the way Tumblr draws a white search bar or Follow button. */
        final int light;
        /** The part the setting changes. */
        final int accent;
        /** The labels under the frames. */
        final int label;

        Palette(int screen, int edge, int block, int bar, int line, int light, int accent, int label) {
            this.screen = screen | 0xff000000;
            this.edge = edge | 0xff000000;
            this.block = block | 0xff000000;
            this.bar = bar | 0xff000000;
            this.line = line | 0xff000000;
            this.light = light | 0xff000000;
            this.accent = accent | 0xff000000;
            this.label = label | 0xff000000;
        }

        /** [over] laid on [under] at [amount], 0 to 1. */
        static int blend(int over, int under, float amount) {
            int r = Math.round(Color.red(over) * amount + Color.red(under) * (1 - amount));
            int g = Math.round(Color.green(over) * amount + Color.green(under) * (1 - amount));
            int b = Math.round(Color.blue(over) * amount + Color.blue(under) * (1 - amount));
            return Color.rgb(r, g, b);
        }
    }

    private final Frames frames;
    private final TextView first;
    private final TextView second;

    /**
     * The pair for [sketch] in [palette], [offLabel] under the first frame and [onLabel] under the
     * second, read by a screen reader as [description]. [failed] hears of a sketch that throws, once.
     */
    PicturePair(Context context, Sketches.Sketch sketch, Palette palette, CharSequence offLabel,
            CharSequence onLabel, CharSequence description, @Nullable Consumer<Throwable> failed) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        // One stop for a screen reader: the description says both frames and their labels.
        setContentDescription(description);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        if (Build.VERSION.SDK_INT >= 28) setScreenReaderFocusable(true);
        frames = new Frames(context, sketch, palette, failed);
        frames.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        addView(frames, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(HORIZONTAL);
        labels.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        first = label(context, offLabel, palette.label);
        second = label(context, onLabel, palette.label);
        labels.addView(first, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        labels.addView(second, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LayoutParams under = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        under.topMargin = dp(context, LABEL_GAP_DP);
        addView(labels, under);
    }

    private static TextView label(Context context, CharSequence text, int color) {
        TextView label = new TextView(context);
        label.setText(text);
        label.setTextColor(color);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setGravity(Gravity.CENTER);
        return label;
    }

    /** The label under the first frame and the one under the second, for the tests. */
    TextView firstLabel() {
        return first;
    }

    TextView secondLabel() {
        return second;
    }

    /** The view that draws the two frames, for the tests. */
    View frames() {
        return frames;
    }

    /** Whether its sketch threw, which hides the pair. */
    boolean failed() {
        return frames.failed;
    }

    /** No wider than two halves, centered by whatever holds it, so the labels stay under their phones. */
    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int most = dp(getContext(), HALF_DP * 2);
        if (MeasureSpec.getMode(widthSpec) == MeasureSpec.UNSPECIFIED || MeasureSpec.getSize(widthSpec) > most) {
            widthSpec = MeasureSpec.makeMeasureSpec(most, MeasureSpec.EXACTLY);
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    /**
     * Draws [sketch]'s frame, the setting [on] or off, as a whole phone filling [bounds]'s width, in
     * [palette]. For the frames view and the tests; it throws what the sketch throws.
     */
    static void drawPhone(Canvas canvas, RectF bounds, Sketches.Sketch sketch, boolean on, Palette palette) {
        Phone phone = new Phone(canvas, bounds, palette);
        int saved = canvas.save();
        try {
            phone.body();
            sketch.drawer.draw(phone, on);
        } finally {
            canvas.restoreToCount(saved);
        }
    }

    /** A phone's height for [width], bezel included. */
    static float phoneHeight(float width) {
        return width * Phone.OUTER_HEIGHT / Phone.OUTER_WIDTH;
    }

    /** The two phones, each centered in its half of the width. */
    static final class Frames extends View {
        private final Sketches.Sketch sketch;
        private final Palette palette;
        @Nullable private final Consumer<Throwable> failedHere;
        private final RectF phone = new RectF();
        boolean failed;

        Frames(Context context, Sketches.Sketch sketch, Palette palette, @Nullable Consumer<Throwable> failed) {
            super(context);
            this.sketch = sketch;
            this.palette = palette;
            this.failedHere = failed;
        }

        private float phoneWidth(int width) {
            float half = width / 2f;
            return Math.max(0, Math.min(dp(getContext(), PHONE_DP), half - dp(getContext(), 8)));
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            if (MeasureSpec.getMode(widthSpec) == MeasureSpec.UNSPECIFIED) width = dp(getContext(), HALF_DP * 2);
            setMeasuredDimension(width, Math.round(phoneHeight(phoneWidth(width))));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (failed) return;
            float wide = phoneWidth(getWidth());
            if (wide <= 0) return;
            int saved = canvas.save();
            try {
                // Right to left mirrors the pair: Off on the right, as its label is, and each sketch turned round.
                if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) canvas.scale(-1, 1, getWidth() / 2f, 0);
                float half = getWidth() / 2f;
                for (int frame = 0; frame < 2; frame++) {
                    float center = half * frame + half / 2f;
                    phone.set(center - wide / 2f, 0, center + wide / 2f, phoneHeight(wide));
                    drawPhone(canvas, phone, sketch, frame == 1, palette);
                }
            } catch (Throwable failure) {
                failed = true;
                if (failedHere != null) failedHere.accept(failure);
                // Hidden after this draw, so the sheet shows the rest without it.
                post(() -> {
                    if (getParent() instanceof View) ((View) getParent()).setVisibility(GONE);
                });
            } finally {
                canvas.restoreToCount(saved);
            }
        }
    }

    /**
     * One phone a sketch draws on. Its screen is {@link #WIDTH} by {@link #HEIGHT} units, whatever
     * size it's drawn at, with (0, 0) at the screen's top left; everything outside the screen is cut
     * off. The shapes below are the whole kit: blocks, lines of text, circles and rings, the phone's
     * bars, and Tumblr's header, posts and bottom bar. Each takes its color, so a sketch draws the
     * part its setting changes in {@link #accent} and the rest in the quiet {@link #block},
     * {@link #bar} and {@link #line}.
     */
    static final class Phone {
        /** The screen's size, in units. */
        static final float WIDTH = 84;
        static final float HEIGHT = 168;
        /** The bezel round the screen, in units. */
        static final float BEZEL = 3;
        static final float OUTER_WIDTH = WIDTH + BEZEL * 2;
        static final float OUTER_HEIGHT = HEIGHT + BEZEL * 2;
        /** The status bar's and the navigation bar's heights, Tumblr's header's and its bottom bar's. */
        static final float STATUS = 8;
        static final float NAVIGATION = 8;
        static final float HEADER = 12;
        static final float TAB_BAR = 12;
        /** Where the bottom bar starts, over the navigation bar. */
        static final float TABS_TOP = HEIGHT - NAVIGATION - TAB_BAR;

        /** Tumblr's bottom bar tabs, in its own order. */
        static final int HOME = 0;
        static final int EXPLORE = 1;
        static final int COMMUNITIES = 2;
        static final int TV = 3;
        static final int NOTIFICATIONS = 4;
        static final int ACCOUNT = 5;
        static final int[] ALL_TABS = {HOME, EXPLORE, COMMUNITIES, TV, NOTIFICATIONS, ACCOUNT};

        final int screen;
        final int block;
        final int bar;
        final int line;
        final int light;
        final int accent;
        /** The accent laid faintly on the screen: a changed surface that's still a surface. */
        final int soft;
        private final Canvas canvas;
        private final RectF outer;
        private final RectF inner = new RectF();
        private final RectF scratch = new RectF();
        private final Path path = new Path();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Palette palette;
        private final float scale;

        Phone(Canvas canvas, RectF bounds, Palette palette) {
            this.canvas = canvas;
            this.palette = palette;
            scale = bounds.width() / OUTER_WIDTH;
            outer = new RectF(bounds.left, bounds.top, bounds.right, bounds.top + OUTER_HEIGHT * scale);
            screen = palette.screen;
            block = palette.block;
            bar = palette.bar;
            line = palette.line;
            light = palette.light;
            accent = palette.accent;
            soft = Palette.blend(palette.accent, palette.screen, 0.35f);
        }

        /** The bezel and the screen, which everything after is cut to. */
        void body() {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.edge);
            canvas.drawRoundRect(outer, 12 * scale, 12 * scale, paint);
            inner.set(outer.left + BEZEL * scale, outer.top + BEZEL * scale,
                    outer.right - BEZEL * scale, outer.bottom - BEZEL * scale);
            paint.setColor(palette.screen);
            canvas.drawRoundRect(inner, 9 * scale, 9 * scale, paint);
            path.rewind();
            path.addRoundRect(inner, 9 * scale, 9 * scale, Path.Direction.CW);
            canvas.clipPath(path);
        }

        private float x(float units) {
            return inner.left + units * scale;
        }

        private float y(float units) {
            return inner.top + units * scale;
        }

        // The kit's shapes, in screen units.

        /** A block from ([left], [top]) to ([right], [bottom]) with [round] corners. */
        void rect(float left, float top, float right, float bottom, float round, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            scratch.set(x(left), y(top), x(right), y(bottom));
            canvas.drawRoundRect(scratch, round * scale, round * scale, paint);
        }

        /** The whole screen from [top] to [bottom] in [color], over what's drawn there. */
        void fill(float top, float bottom, int color) {
            rect(0, top, WIDTH, bottom, 0, color);
        }

        /** [color] laid at [alpha] (0 to 255) over what's already drawn from [top] to [bottom], so it shows through. */
        void veil(float top, float bottom, int color, int alpha) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((color & 0x00ffffff) | (alpha << 24));
            canvas.drawRect(x(0), y(top), x(WIDTH), y(bottom), paint);
        }

        /** A line of text [wide] long starting at [left], centered on [middle], [thick] tall. */
        void text(float left, float middle, float wide, int color) {
            text(left, middle, wide, 2.4f, color);
        }

        void text(float left, float middle, float wide, float thick, int color) {
            rect(left, middle - thick / 2f, left + wide, middle + thick / 2f, thick / 2f, color);
        }

        void circle(float centerX, float centerY, float radius, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(x(centerX), y(centerY), radius * scale, paint);
        }

        /** A ring [thick] wide whose outside is [radius]. */
        void ring(float centerX, float centerY, float radius, float thick, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(thick * scale);
            paint.setColor(color);
            canvas.drawCircle(x(centerX), y(centerY), (radius - thick / 2f) * scale, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        /** A rounded outline [thick] wide just inside the block it would be. */
        void outline(float left, float top, float right, float bottom, float round, float thick, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(thick * scale);
            paint.setColor(color);
            float half = thick / 2f;
            scratch.set(x(left + half), y(top + half), x(right - half), y(bottom - half));
            canvas.drawRoundRect(scratch, round * scale, round * scale, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        /** A filled shape through the points [xy], given as x, y pairs. */
        void shape(int color, float... xy) {
            path.rewind();
            path.moveTo(x(xy[0]), y(xy[1]));
            for (int at = 2; at + 1 < xy.length; at += 2) path.lineTo(x(xy[at]), y(xy[at + 1]));
            path.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawPath(path, paint);
        }

        // The phone's own bars.

        /** The status bar across the top: the clock and icons. */
        void statusBar() {
            text(7, STATUS / 2f, 8, line);
            circle(66, STATUS / 2f, 1.2f, line);
            circle(70, STATUS / 2f, 1.2f, line);
            rect(73, STATUS / 2f - 1.4f, 79, STATUS / 2f + 1.4f, 0.6f, line);
        }

        /** The navigation bar across the bottom, its gesture line on it. */
        void navigationBar() {
            fill(HEIGHT - NAVIGATION, HEIGHT, screen);
            text(WIDTH / 2f - 13, HEIGHT - NAVIGATION / 2f, 26, line);
        }

        // Tumblr's screens.

        /**
         * The dashboard's header from [top]: its Following and For you tabs, the first one underlined,
         * with the side menu's button before them in [menu] (0 leaves it out) and the Premium diamond
         * at the end in [diamond] (0 leaves it out).
         */
        float header(float top, int menu, int diamond) {
            return header(top, menu, diamond, block);
        }

        /** The dashboard's header as {@link #header(float, int, int)} draws it, its For you tab in [forYou] (0 leaves it out). */
        float header(float top, int menu, int diamond, int forYou) {
            float middle = top + HEADER / 2f;
            float start = 5;
            if (menu != 0) {
                for (int bar = -1; bar <= 1; bar++) text(4, middle + bar * 2.4f, 6, 1.2f, menu);
                start = 14;
            }
            text(start, middle - 0.5f, 16, line);
            rect(start, middle + 3, start + 16, middle + 4, 0.5f, line);
            if (forYou != 0) text(start + 21, middle - 0.5f, 13, forYou);
            if (diamond != 0) diamond(WIDTH - 8, middle, 2.6f, diamond);
            return top + HEADER;
        }

        /** A diamond, the Premium badge's shape, on ([centerX], [centerY]). */
        void diamond(float centerX, float centerY, float radius, int color) {
            shape(color, centerX, centerY - radius, centerX + radius, centerY,
                    centerX, centerY + radius, centerX - radius, centerY);
        }

        /** The status bar, the dashboard's header and posts down to the bottom bar, then the bar and the navigation bar. */
        void dashboard() {
            statusBar();
            float top = header(STATUS, 0, 0);
            feed(top + 2, TABS_TOP);
            tabBar(ALL_TABS, -1, 0, -1, 0);
            navigationBar();
        }

        /** Posts from [top] down to [bottom], one after another as the dashboard lists them. */
        void feed(float top, float bottom) {
            int saved = canvas.save();
            canvas.clipRect(x(0), y(top), x(WIDTH), y(bottom));
            float at = top;
            while (at < bottom) at = draw(post(), at) + 4;
            canvas.restoreToCount(saved);
        }

        /** A quiet post, every part in place, for a sketch to change a part of before {@link #draw}. */
        Post post() {
            return new Post(this);
        }

        /**
         * Draws [post] with its top at [top], the way Tumblr's dashboard lays one out: the blog's
         * avatar and name with Follow beside it, the post's image and its lines of text, the tags,
         * then the footer with the note count at the start and the buttons at the end. Answers where
         * the post ends.
         */
        float draw(Post post, float top) {
            float middle = top + 6;
            rect(4, middle - 3.5f, 11, middle + 3.5f, 1.6f, post.avatar);
            text(14, middle - (post.timestamp != 0 ? 1.6f : 0), 20, post.name);
            if (post.mutual != 0) circle(37, middle - (post.timestamp != 0 ? 1.6f : 0), 1.8f, post.mutual);
            if (post.timestamp != 0) text(14, middle + 2.4f, 12, 1.6f, post.timestamp);
            if (post.follow != 0) text(post.mutual != 0 ? 42 : 38, middle, 11, post.follow);
            for (int dot = 0; dot < 3; dot++) circle(72 + dot * 3.4f, middle, 0.8f, line);
            float at = top + 13;
            if (post.image > 0) {
                rect(0, at, WIDTH, at + post.image, 0, post.imageColor);
                at += post.image;
                if (post.description != 0) {
                    text(4, at + 3, 50, 1.8f, post.description);
                    text(4, at + 6.5f, 34, 1.8f, post.description);
                    at += 8;
                }
                at += 2;
            }
            for (int row = 0; row < post.lines; row++) {
                boolean last = row == post.lines - 1;
                text(4, at + 2.5f + row * post.lineGap, last ? 44 : 74, post.lineThick, post.text);
            }
            at += post.lines * post.lineGap + (post.lines > 0 ? 2 : 0);
            if (post.tags != 0) {
                text(4, at + 2, 12, 1.8f, post.tags);
                text(19, at + 2, 15, 1.8f, post.tags);
                text(37, at + 2, 10, 1.8f, post.tags);
                at += 5;
            }
            float footer = at + 4;
            if (post.notes != 0) text(4, footer, 16, 2, post.notes);
            float[] spots = {46, 54, 62, 70, 78};
            int[] buttons = {post.save, post.share, post.comment, post.reblog, post.like};
            for (int button = 0; button < buttons.length; button++) {
                if (buttons[button] != 0) circle(spots[button], footer, 1.9f, buttons[button]);
            }
            return footer + 4;
        }

        /**
         * Tumblr's bottom bar: [shown] tabs spread evenly, the tab [marked] in [markedColor], and a
         * count's badge on the tab [badged] in [badgeColor] (-1 for none).
         */
        void tabBar(int[] shown, int marked, int markedColor, int badged, int badgeColor) {
            fill(TABS_TOP, TABS_TOP + TAB_BAR, bar);
            float slot = WIDTH / shown.length;
            float middle = TABS_TOP + TAB_BAR / 2f;
            for (int at = 0; at < shown.length; at++) {
                float center = slot * (at + 0.5f);
                tab(shown[at], center, middle, shown[at] == marked ? markedColor : line);
                if (shown[at] == badged) {
                    // Over the tab's corner and cut out of the bar round it, as Tumblr's own badge is.
                    circle(center + 3, middle - 2.8f, 2.9f, bar);
                    circle(center + 3, middle - 2.8f, 2.2f, badgeColor);
                }
            }
        }

        /** A plain shape for Tumblr's [tab], centered on ([centerX], [centerY]) in [color]. */
        void tab(int tab, float centerX, float centerY, int color) {
            float cx = centerX;
            float cy = centerY;
            switch (tab) {
                case HOME:
                    shape(color, cx, cy - 2.6f, cx + 2.6f, cy - 0.4f, cx + 2.2f, cy - 0.4f, cx + 2.2f, cy + 2.4f,
                            cx - 2.2f, cy + 2.4f, cx - 2.2f, cy - 0.4f, cx - 2.6f, cy - 0.4f);
                    break;
                case EXPLORE:
                    ring(cx, cy, 2.6f, 0.9f, color);
                    diamond(cx, cy, 1, color);
                    break;
                case COMMUNITIES:
                    circle(cx - 1.3f, cy - 0.6f, 1.3f, color);
                    circle(cx + 1.3f, cy - 0.6f, 1.3f, color);
                    rect(cx - 2.7f, cy + 1, cx + 2.7f, cy + 2.4f, 0.7f, color);
                    break;
                case TV:
                    outline(cx - 2.8f, cy - 2, cx + 2.8f, cy + 2.2f, 0.8f, 0.9f, color);
                    shape(color, cx - 0.7f, cy - 0.9f, cx + 1.1f, cy + 0.1f, cx - 0.7f, cy + 1.1f);
                    break;
                case NOTIFICATIONS:
                    shape(color, cx + 0.6f, cy - 2.8f, cx - 1.8f, cy + 0.4f, cx - 0.1f, cy + 0.4f,
                            cx - 0.6f, cy + 2.8f, cx + 1.8f, cy - 0.4f, cx + 0.1f, cy - 0.4f);
                    break;
                default:
                    circle(cx, cy - 1.1f, 1.3f, color);
                    rect(cx - 2.3f, cy + 0.8f, cx + 2.3f, cy + 2.6f, 0.9f, color);
                    break;
            }
        }

        /** A search box across the screen from [top] in [fill], with a magnifier and, in [label], its words (0 leaves them out). */
        void searchBox(float top, int fill, int icon, int label) {
            rect(4, top, WIDTH - 4, top + 8, 4, fill);
            ring(10, top + 3.6f, 1.8f, 0.7f, icon);
            rect(11.2f, top + 4.8f, 12.6f, top + 6.2f, 0.5f, icon);
            if (label != 0) text(15, top + 4, 22, 1.8f, label);
        }
    }

    /**
     * A dashboard post's parts, each the color it's drawn in, or 0 to leave it out. A new one is
     * quiet throughout; a sketch sets the part its setting changes.
     */
    static final class Post {
        int avatar;
        int name;
        int follow;
        /** The mutual marker after the name, and the time under it. Neither shows to start. */
        int mutual;
        int timestamp;
        /** The image's height in units (0 for none) and its color, and the image description under it. */
        float image = 30;
        int imageColor;
        int description;
        /** The lines of text after the image, how far apart they sit and how thick each is. */
        int lines = 2;
        float lineGap = 4;
        float lineThick = 2.2f;
        int text;
        int tags;
        int notes;
        int save;
        int share;
        int comment;
        int reblog;
        int like;

        Post(Phone phone) {
            avatar = phone.block;
            name = phone.line;
            follow = phone.line;
            imageColor = phone.block;
            text = phone.line;
            tags = phone.line;
            notes = phone.line;
            share = phone.line;
            comment = phone.line;
            reblog = phone.line;
            like = phone.line;
        }
    }
}

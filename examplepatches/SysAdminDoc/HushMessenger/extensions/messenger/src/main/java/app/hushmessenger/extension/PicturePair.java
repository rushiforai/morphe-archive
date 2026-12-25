package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Consumer;

/**
 * HushGram's PicturePair: what a look setting changes, as two small phone screens side by side, Off and then On, each
 * labeled under it. The part the setting changes is drawn in the page's accent and the rest in quiet greys from the
 * page's own colors, so it follows every look. Right to left mirrors the pair, Off on the right. Plain shapes only,
 * drawn here in code: no screenshots and none of Messenger's artwork. A sketch that throws hides the pair, once
 * reported, and the help sheet shows its text alone.
 */
final class PicturePair extends LinearLayout {
    /** A phone's width; its height is twice that. */
    static final int PHONE_DP = 84;
    /** The room between the two phones. */
    static final int GAP_DP = 28;

    final Frames frames;
    final TextView offLabel, onLabel;
    private boolean failed;

    PicturePair(Context context, SettingsUi ui, Sketches.Sketch sketch, CharSequence off, CharSequence on,
                CharSequence said, Consumer<Throwable> failure) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setContentDescription(said);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        frames = new Frames(context, sketch, new Palette(ui), thrown -> {
            if (failed) return;
            failed = true;
            setVisibility(GONE);
            failure.accept(thrown);
        });
        frames.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(frames, new LayoutParams(-2, -2));
        LinearLayout labels = new LinearLayout(context);
        labels.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        offLabel = label(ui, off);
        onLabel = label(ui, on);
        int phone = ui.dp(PHONE_DP);
        labels.addView(offLabel, new LayoutParams(phone, -2));
        LayoutParams onSpace = new LayoutParams(phone, -2);
        onSpace.setMarginStart(ui.dp(GAP_DP));
        labels.addView(onLabel, onSpace);
        LayoutParams labelSpace = new LayoutParams(-2, -2);
        labelSpace.topMargin = ui.dp(6);
        addView(labels, labelSpace);
    }

    private static TextView label(SettingsUi ui, CharSequence words) {
        TextView view = ui.text(words.toString(), 13, ui.muted, false);
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setMaxLines(2);
        return view;
    }

    /** Whether the sketch threw, which hides the pair. */
    boolean failed() { return failed; }

    /** The page's colors as a picture's: the phone's screen is the page, its edge the hairline between rows. */
    static final class Palette {
        final int screen, edge, block, bar, line, accent;

        Palette(SettingsUi ui) {
            this(ui.background, ui.divider, blend(ui.text, ui.background, 0.16f), blend(ui.text, ui.background, 0.09f),
                blend(ui.text, ui.background, 0.42f), ui.accent);
        }

        Palette(int screen, int edge, int block, int bar, int line, int accent) {
            this.screen = screen;
            this.edge = edge;
            this.block = block;
            this.bar = bar;
            this.line = line;
            this.accent = accent;
        }

        static int blend(int over, int under, float amount) {
            return Color.rgb(Math.round(Color.red(over) * amount + Color.red(under) * (1 - amount)),
                Math.round(Color.green(over) * amount + Color.green(under) * (1 - amount)),
                Math.round(Color.blue(over) * amount + Color.blue(under) * (1 - amount)));
        }

        /** [color] at [alpha] (0 to 255). */
        static int alpha(int color, int alpha) { return (color & 0x00ffffff) | (alpha << 24); }
    }

    /** The two phones. */
    static final class Frames extends View {
        private final Sketches.Sketch sketch;
        private final Palette palette;
        private final Consumer<Throwable> failure;

        Frames(Context context, Sketches.Sketch sketch, Palette palette, Consumer<Throwable> failure) {
            super(context);
            this.sketch = sketch;
            this.palette = palette;
            this.failure = failure;
        }

        private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int phone = dp(PHONE_DP);
            setMeasuredDimension(phone * 2 + dp(GAP_DP), phone * 2);
        }

        @Override protected void onDraw(Canvas canvas) {
            int saved = canvas.save();
            try {
                // Right to left reads the pair from the right, and each sketch's screen is mirrored with it.
                if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) canvas.scale(-1, 1, getWidth() / 2f, 0);
                float phone = dp(PHONE_DP);
                draw(canvas, new RectF(0, 0, phone, phone * 2), false);
                draw(canvas, new RectF(phone + dp(GAP_DP), 0, phone * 2 + dp(GAP_DP), phone * 2), true);
            } catch (Throwable thrown) {
                failure.accept(thrown);
            } finally {
                canvas.restoreToCount(saved);
            }
        }

        private void draw(Canvas canvas, RectF bounds, boolean on) {
            int saved = canvas.save();
            Phone phone = new Phone(canvas, bounds, palette);
            phone.body();
            canvas.clipRect(phone.screen);
            sketch.draw(phone, on);
            canvas.restoreToCount(saved);
            phone.bezel();
        }
    }

    /**
     * A phone screen in units: 84 wide and 168 tall, with an 8 unit status bar on top and an 8 unit navigation bar at the
     * bottom. Messenger's pieces (the chat list, a chat, the tab bar) are built from plain shapes in the palette's greys.
     */
    static final class Phone {
        static final float WIDTH = 84, HEIGHT = 168, STATUS = 8, NAVIGATION = 8;
        /** Where the tab bar starts and the chat list's first row. */
        static final float TAB_BAR = 146, CHATS = 60;
        final Canvas canvas;
        final Palette palette;
        final RectF screen;
        private final float scale;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF scratch = new RectF();

        Phone(Canvas canvas, RectF bounds, Palette palette) {
            this.canvas = canvas;
            this.palette = palette;
            scale = bounds.width() / WIDTH;
            float edge = 1.5f * scale;
            screen = new RectF(bounds.left + edge, bounds.top + edge, bounds.right - edge, bounds.bottom - edge);
        }

        float x(float units) { return screen.left + units * screen.width() / WIDTH; }

        float y(float units) { return screen.top + units * screen.height() / HEIGHT; }

        /** The screen and its two system bars. */
        void body() {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.screen);
            canvas.drawRoundRect(screen, 7 * scale, 7 * scale, paint);
            rect(0, 0, WIDTH, STATUS, 0, palette.bar);
            rect(32, HEIGHT - 4.5f, 52, HEIGHT - 3, 1, palette.line);
        }

        void bezel() {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.5f * scale);
            paint.setColor(palette.edge);
            canvas.drawRoundRect(screen, 7 * scale, 7 * scale, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        void rect(float left, float top, float right, float bottom, float round, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            scratch.set(x(left), y(top), x(right), y(bottom));
            canvas.drawRoundRect(scratch, round * scale, round * scale, paint);
        }

        void outline(float left, float top, float right, float bottom, float round, float thick, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(thick * scale);
            paint.setColor(color);
            scratch.set(x(left), y(top), x(right), y(bottom));
            canvas.drawRoundRect(scratch, round * scale, round * scale, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        void circle(float centerX, float centerY, float radius, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(x(centerX), y(centerY), radius * scale, paint);
        }

        void ring(float centerX, float centerY, float radius, float thick, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(thick * scale);
            paint.setColor(color);
            canvas.drawCircle(x(centerX), y(centerY), radius * scale, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        /** A line of text, as a rounded bar 3 units tall centered on [middle]. */
        void text(float left, float middle, float wide, int color) { rect(left, middle - 1.5f, left + wide, middle + 1.5f, 1.5f, color); }

        /** A profile picture: a circle, or a square with [round] corners. */
        void avatar(float centerX, float centerY, float radius, boolean square, float round, int color) {
            if (square) rect(centerX - radius, centerY - radius, centerX + radius, centerY + radius, round, color);
            else circle(centerX, centerY, radius, color);
        }

        /** The chat list's top: a picture, the wordmark and the new message button at the end. */
        void header(int wordmark, boolean button, int buttonColor) {
            circle(9, 16, 4, palette.block);
            text(17, 16, 24, wordmark);
            if (button) circle(76, 16, 4, buttonColor);
        }

        void search(float top, int color) { rect(5, top, WIDTH - 5, top + 8, 4, color); }

        /** The row of stories and notes: [count] pictures with rings, the first one a + to make a story when [create]. */
        void stories(float middle, float radius, float ring, int ringColor, boolean create, int createColor) {
            float step = radius * 2 + 6;
            float centerX = 4 + radius + 1;
            for (int i = 0; centerX - radius < WIDTH; i++, centerX += step) {
                if (i == 0 && create) {
                    circle(centerX, middle, radius, createColor);
                    rect(centerX - radius * 0.45f, middle - 0.6f, centerX + radius * 0.45f, middle + 0.6f, 0.5f, palette.screen);
                    rect(centerX - 0.6f, middle - radius * 0.45f, centerX + 0.6f, middle + radius * 0.45f, 0.5f, palette.screen);
                    continue;
                }
                circle(centerX, middle, radius - ring, palette.block);
                if (ring > 0) ring(centerX, middle, radius - ring / 2, ring, ringColor);
            }
        }

        /** Chats from [top] down to [bottom], one every 15 units. */
        void chats(float top, float bottom, boolean square, float round, int avatarColor) {
            for (float row = top; row + 12 <= bottom; row += 15) {
                avatar(11, row + 6, 6, square, round, avatarColor);
                text(21, row + 3.5f, 38, palette.line);
                text(21, row + 9, 26, palette.block);
            }
        }

        /** The tab bar from [top] to the navigation bar: [count] tabs, the first one picked. */
        void tabBar(float top, int count, int marked, int markedColor, boolean labels) {
            rect(0, top, WIDTH, HEIGHT - NAVIGATION + 2, 0, palette.bar);
            tabs(top, count, marked, markedColor, labels);
        }

        void tabs(float top, int count, int marked, int markedColor, boolean labels) {
            float step = WIDTH / count;
            float middle = labels ? top + 5 : top + 7;
            for (int i = 0; i < count; i++) {
                float centerX = step * i + step / 2;
                int color = i == marked ? markedColor : i == 0 ? palette.line : palette.block;
                rect(centerX - 3, middle - 3, centerX + 3, middle + 3, 1.5f, color);
                if (labels) text(centerX - 4, middle + 6, 8, i == marked ? markedColor : palette.block);
            }
        }

        /** An open chat's top bar: back, a picture and the name, with the call buttons at the end. */
        void chatTop(boolean calls, int callColor) {
            rect(0, STATUS, WIDTH, 22, 0, palette.bar);
            rect(4, 14, 8, 16, 1, palette.line);
            circle(15, 15, 4, palette.block);
            text(22, 15, 22, palette.line);
            if (calls) {
                circle(64, 15, 3, callColor);
                circle(74, 15, 3, callColor);
            }
        }

        /** Bubbles from [top] to [bottom], theirs at the start and yours at the end. */
        void bubbles(float top, float bottom, int yours) {
            boolean mine = false;
            for (float row = top; row + 9 <= bottom; row += 13, mine = !mine) {
                if (mine) rect(WIDTH - 46, row, WIDTH - 5, row + 9, 4.5f, yours);
                else {
                    circle(7, row + 5, 2.5f, palette.block);
                    rect(12, row, 50, row + 9, 4.5f, palette.block);
                }
            }
        }

        /** The message box at the bottom: buttons, then the box. */
        void composer(int buttons, int buttonColor) {
            float top = HEIGHT - NAVIGATION - 13;
            rect(0, top - 2, WIDTH, HEIGHT - NAVIGATION + 2, 0, palette.bar);
            float left = 4;
            for (int i = 0; i < buttons; i++, left += 8) circle(left + 3, top + 5, 3, buttonColor);
            rect(left + 1, top + 1, WIDTH - 5, top + 9, 4, palette.block);
        }

        /** A see-through wash over [top] to [bottom], [color] at [alpha]. */
        void wash(float top, float bottom, int color, int alpha) { rect(0, top, WIDTH, bottom, 0, Palette.alpha(color, alpha)); }
    }
}

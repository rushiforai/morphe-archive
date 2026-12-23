/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Looper;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * What Read as text (#124) made of a voice message, drawn under its bubble in a box of its own. The
 * chat's message cell asks {@link #measured} how tall it should be, with Telegram's own height for
 * it, and calls {@link #draw} before it draws itself. Telegram counts the added height the way it
 * counts its own empty space under a short last message, so the bubble, its time and its reactions
 * stay where they are. A message with no text gets Telegram's height back untouched.
 *
 * <p>Main thread only, as Telegram's own drawing is.
 */
public final class VoiceTextBubble {
    private VoiceTextBubble() {}

    /** The most lines a box shows. Text options opens or copies the rest. */
    static final int MOST_LINES = 120;
    private static final int SIDE_ROOM = 80, WIDEST = 420, PAD_X = 11, PAD_Y = 7, ABOVE = 2, BELOW = 5, EDGE = 6, RADIUS = 13;

    /** Every cell on screen that shows a voice message, with the message it was last measured for. */
    private static final Map<View, VoiceTextStore.Key> cells = new WeakHashMap<>();
    private static final Map<View, Box> boxes = new WeakHashMap<>();

    /** One message's box: its words laid out, and where it starts in the cell. */
    static final class Box {
        final VoiceTextStore.Key key;
        final VoiceText.Shown shown;
        final int room;
        final StaticLayout head;
        final StaticLayout body;
        final int width;
        final int height;
        final float density;
        final boolean outgoing;
        int top;

        Box(VoiceTextStore.Key key, VoiceText.Shown shown, int room, float density, float scaled, boolean outgoing) {
            this.key = key;
            this.shown = shown;
            this.room = room;
            this.density = density;
            this.outgoing = outgoing;
            int inner = Math.max(1, room - 2 * Math.round(PAD_X * density));
            head = shown.head == null ? null : layout(shown.head, 12 * scaled, 0xB3FFFFFF, inner, 1, true);
            body = shown.body == null ? null : layout(shown.body, 15 * scaled, 0xFFFFFFFF, inner, MOST_LINES, false);
            int widest = Math.max(widest(head), widest(body));
            width = widest + 2 * Math.round(PAD_X * density);
            height = height(head) + height(body) + 2 * Math.round(PAD_Y * density);
        }

        private static StaticLayout layout(String text, float size, int color, int inner, int lines, boolean bold) {
            TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            paint.setTextSize(size);
            paint.setColor(color);
            if (bold) paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            return StaticLayout.Builder.obtain(text, 0, text.length(), paint, inner)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
                    .setMaxLines(lines)
                    .setEllipsize(TextUtils.TruncateAt.END)
                    .setIncludePad(false)
                    .build();
        }

        private static int widest(StaticLayout layout) {
            float widest = 0;
            for (int line = 0; layout != null && line < layout.getLineCount(); line++) widest = Math.max(widest, layout.getLineWidth(line));
            return (int) Math.ceil(widest);
        }

        private static int height(StaticLayout layout) {
            return layout == null ? 0 : layout.getHeight();
        }

        /** The space the box takes in the cell, the gaps around it included. */
        int taken() {
            return height + Math.round((ABOVE + BELOW) * density);
        }

        /** The box's left edge: under the bubble's start, or its end for a message of yours, and always inside the cell. */
        int left(int bubbleLeft, int bubbleRight, int cellWidth) {
            int edge = Math.round(EDGE * density);
            int at = outgoing ? bubbleRight - edge - width : bubbleLeft + edge;
            return Math.max(edge, Math.min(at, cellWidth - edge - width));
        }

        void draw(Canvas canvas, int left) {
            float y = top + ABOVE * density;
            canvas.drawRoundRect(new RectF(left, y, left + width, y + height), RADIUS * density, RADIUS * density, back());
            int saved = canvas.save();
            // Laid out in all the room there was, so words that read from the right end at the box's right edge.
            canvas.translate(left + PAD_X * density, y + PAD_Y * density);
            line(canvas, head);
            canvas.translate(0, height(head));
            line(canvas, body);
            canvas.restoreToCount(saved);
        }

        private void line(Canvas canvas, StaticLayout layout) {
            if (layout == null) return;
            int saved = canvas.save();
            if (layout.getParagraphDirection(0) == Layout.DIR_RIGHT_TO_LEFT) {
                canvas.translate(width - 2 * Math.round(PAD_X * density) - layout.getWidth(), 0);
            }
            layout.draw(canvas);
            canvas.restoreToCount(saved);
        }
    }

    private static Paint back;

    private static Paint back() {
        if (back == null) {
            back = new Paint(Paint.ANTI_ALIAS_FLAG);
            back.setColor(0xB0000000);
        }
        return back;
    }

    /**
     * The height the message cell should take.
     *
     * @param natural   the height Telegram worked out for the message itself
     * @param height    the height Telegram is about to use, more than {@code natural} when it keeps space under the last message
     * @param widthSpec the width the cell is given, as Android's measure spec
     */
    public static int measured(Object cell, int natural, int height, int widthSpec) {
        try {
            if (!(cell instanceof View) || Looper.myLooper() != Looper.getMainLooper()) return height;
            View view = (View) cell;
            if (!VoiceText.on()) {
                if (!cells.isEmpty()) forget(view);
                return height;
            }
            Object message = message(cell);
            VoiceTextStore.Key key = VoiceText.key(message);
            if (key == null) {
                forget(view);
                return height;
            }
            cells.put(view, key);
            VoiceTextStore.load(VoiceTextBubble::refresh);
            VoiceText.Shown shown = VoiceText.shown(key);
            int width = View.MeasureSpec.getSize(widthSpec);
            if (shown == null || width <= 0) {
                boxes.remove(view);
                return height;
            }
            float density = view.getResources().getDisplayMetrics().density;
            int room = Math.min(width - Math.round(SIDE_ROOM * density), Math.round(WIDEST * density));
            Box box = boxes.get(view);
            if (box == null || !box.key.equals(key) || !box.shown.equals(shown) || box.room != room) {
                box = new Box(key, shown, room, density, view.getResources().getDisplayMetrics().scaledDensity, outgoing(message));
                boxes.put(view, box);
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "text under a voice message");
            }
            box.top = natural;
            return Math.max(height, natural + box.taken());
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "voice text height", failure);
            return height;
        }
    }

    /** Draws the cell's box, if the message it shows has one. */
    public static void draw(Object cell, Canvas canvas) {
        if (boxes.isEmpty()) return;
        try {
            Box box = boxes.get(cell);
            if (box == null) return;
            View view = (View) cell;
            // Turned off, or the cell has moved on to another message since it was measured.
            if (!VoiceText.on() || !box.key.equals(VoiceText.key(message(cell)))) {
                boxes.remove(view);
                Utils.runOnMainThread(view::requestLayout);
                return;
            }
            box.draw(canvas, box.left(left(cell), right(cell), view.getWidth()));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "voice text drawing", failure);
        }
    }

    private static void forget(View view) {
        cells.remove(view);
        boxes.remove(view);
    }

    /** Has every cell showing the message measure and draw itself again. */
    static void changed(VoiceTextStore.Key key) {
        for (Map.Entry<View, VoiceTextStore.Key> each : new ArrayList<>(cells.entrySet())) {
            if (each.getKey() != null && key.equals(each.getValue())) again(each.getKey());
        }
    }

    /** The same for every voice message on screen, once the kept texts have been read. */
    static void refresh() {
        for (View view : new ArrayList<>(cells.keySet())) {
            if (view != null) again(view);
        }
    }

    private static void again(View view) {
        view.requestLayout();
        view.invalidate();
    }

    static Box boxForTests(View view) { return boxes.get(view); }

    static void clearForTests() {
        cells.clear();
        boxes.clear();
    }

    /** The message the cell shows. Replaced when patching. */
    public static Object message(Object cell) { return null; }

    /** Where the cell's bubble starts and ends across it. Replaced when patching. */
    public static int left(Object cell) { return 0; }
    public static int right(Object cell) { return 0; }

    /** Whether the message is one you sent, whose bubble sits on the right. Replaced when patching. */
    public static boolean outgoing(Object message) { return false; }
}

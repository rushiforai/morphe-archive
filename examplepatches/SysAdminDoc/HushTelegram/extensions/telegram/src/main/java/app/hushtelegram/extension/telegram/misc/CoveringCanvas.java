/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static app.hushtelegram.extension.telegram.misc.ContactMarks.alone;
import static app.hushtelegram.extension.telegram.misc.ContactMarks.edge;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Picture;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.fonts.Font;
import android.graphics.text.MeasuredText;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a chat is drawn into for a picture with Hide names and photos on (#130). A phone number,
 * @username or Telegram link in any text drawn here comes out as a solid block in the text's own
 * color, whichever view draws it, and so does a known person's full name. The letters under a block
 * are never drawn, so nothing in the picture holds them.
 */
final class CoveringCanvas extends Canvas {
    /** Fewest letters of a longer secret, split over two lines or runs, that count as a piece of it. */
    private static final int SHORTEST_PIECE = 2;
    private static final int PLAIN = 0xFF9E9E9E;

    private final ScreenshotPeople people;
    /** Numbers and names found in the messages' whole texts. A line drawn by itself may hold only a piece of one. */
    private final List<String> secrets;
    /** The images that show someone's photo. */
    private final Map<Object, Boolean> photos = new IdentityHashMap<>();
    private String lastText;
    private List<int[]> lastRanges;
    /** Set while Android draws a text through another of these methods. */
    private boolean inside;

    CoveringCanvas(Bitmap bitmap, ScreenshotPeople people, List<String> secrets) {
        super(bitmap);
        this.people = people;
        this.secrets = secrets;
    }

    void photo(Object image) {
        if (image != null) photos.put(image, Boolean.TRUE);
    }

    boolean showsPhoto(Object image) {
        return photos.containsKey(image);
    }

    /** A plain circle where a photo would be. */
    void drawPlainCircle(RectF box) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(PLAIN);
        drawCircle(box.centerX(), box.centerY(), Math.min(box.width(), box.height()) / 2, paint);
    }

    // What to cover

    /** The parts of [text] that can't be shown, in order. */
    List<int[]> covered(CharSequence text) {
        String copy = text.toString();
        // Several runs of one text come one after another.
        if (copy.equals(lastText)) return lastRanges;
        List<int[]> ranges = new ArrayList<>(ContactMarks.find(copy));
        ranges.addAll(people.mentions(copy));
        for (String secret : secrets) pieces(copy, secret, ranges);
        lastText = copy;
        lastRanges = ContactMarks.joined(ranges);
        return lastRanges;
    }

    private static void pieces(String text, String secret, List<int[]> ranges) {
        for (int at = text.indexOf(secret); at >= 0; at = text.indexOf(secret, at + 1)) {
            if (alone(text, at, at + secret.length())) ranges.add(new int[] {at, at + secret.length()});
        }
        String line = text.trim();
        int from = text.indexOf(line);
        if (line.length() >= SHORTEST_PIECE && line.length() < secret.length() && inSecret(secret, line)) {
            ranges.add(new int[] {from, from + line.length()});
            return;
        }
        int most = Math.min(line.length(), secret.length()) - 1;
        for (int size = most; size >= SHORTEST_PIECE; size--) {
            if (line.endsWith(secret.substring(0, size)) && edge(line, line.length() - size)) {
                ranges.add(new int[] {from + line.length() - size, from + line.length()});
                break;
            }
        }
        for (int size = most; size >= SHORTEST_PIECE; size--) {
            if (line.startsWith(secret.substring(secret.length() - size)) && edge(line, size)) {
                ranges.add(new int[] {from, from + size});
                break;
            }
        }
    }

    /** Whether [line] is a stretch of [secret] that isn't cut out of the middle of a word of it. */
    private static boolean inSecret(String secret, String line) {
        for (int at = secret.indexOf(line); at >= 0; at = secret.indexOf(line, at + 1)) {
            if (at == 0 || at + line.length() == secret.length() || alone(secret, at, at + line.length())) return true;
        }
        return false;
    }

    // Drawing with the parts left out

    private interface Run {
        /** How far into the run, from its reading start, the letter at [offset] begins. */
        float advance(int offset);
    }

    private void cover(List<int[]> ranges, int start, int end, float x, float y, boolean rtl, Paint paint, Run run, Runnable draw) {
        List<RectF> blocks = new ArrayList<>();
        float total = run.advance(end);
        float left = x;
        if (paint.getTextAlign() == Paint.Align.CENTER) left -= total / 2;
        else if (paint.getTextAlign() == Paint.Align.RIGHT) left -= total;
        Paint.FontMetrics metrics = paint.getFontMetrics();
        for (int[] range : ranges) {
            int from = Math.max(start, range[0]);
            int to = Math.min(end, range[1]);
            if (from >= to) continue;
            float a = run.advance(from);
            float b = run.advance(to);
            blocks.add(rtl ? new RectF(left + total - b, y + metrics.ascent, left + total - a, y + metrics.descent)
                    : new RectF(left + a, y + metrics.ascent, left + b, y + metrics.descent));
        }
        if (blocks.isEmpty()) {
            inside(draw);
            return;
        }
        int saved = save();
        for (RectF block : blocks) {
            // Letters can reach past their own line, so what's cut out is taller than the block.
            clipOutRect(block.left, block.top - block.height(), block.right, block.bottom + block.height());
        }
        inside(draw);
        restoreToCount(saved);
        if (Color.alpha(paint.getColor()) == 0) return;
        Paint solid = new Paint();
        solid.setColor(paint.getColor() | 0xFF000000);
        for (RectF block : blocks) drawRect(block, solid);
    }

    private void inside(Runnable draw) {
        inside = true;
        try {
            draw.run();
        } finally {
            inside = false;
        }
    }

    private static boolean twoWay(CharSequence text, int start, int end) {
        for (int i = start; i < end; i++) {
            byte way = Character.getDirectionality(text.charAt(i));
            if (way == Character.DIRECTIONALITY_RIGHT_TO_LEFT || way == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
                    || way == Character.DIRECTIONALITY_ARABIC_NUMBER) return true;
        }
        return false;
    }

    /** A whole text drawn without a layout. When it runs both ways, any part of it to cover covers all of it. */
    private void line(CharSequence text, int start, int end, float x, float y, Paint paint, Runnable draw) {
        List<int[]> ranges = inside ? Collections.<int[]>emptyList() : covered(text);
        if (ranges.isEmpty()) {
            draw.run();
            return;
        }
        if (twoWay(text, start, end)) {
            for (int[] range : ranges) {
                if (range[0] < end && range[1] > start) {
                    float width = paint.measureText(text, start, end);
                    cover(Collections.singletonList(new int[] {start, end}), start, end, x, y, false, paint, offset -> offset <= start ? 0 : width, draw);
                    return;
                }
            }
        }
        cover(ranges, start, end, x, y, false, paint, offset -> paint.getRunAdvance(text, start, end, start, end, false, offset), draw);
    }

    @Override
    public void drawText(@NonNull char[] text, int index, int count, float x, float y, @NonNull Paint paint) {
        line(new String(text, index, count), 0, count, x, y, paint, () -> super.drawText(text, index, count, x, y, paint));
    }

    @Override
    public void drawText(@NonNull String text, float x, float y, @NonNull Paint paint) {
        line(text, 0, text.length(), x, y, paint, () -> super.drawText(text, x, y, paint));
    }

    @Override
    public void drawText(@NonNull String text, int start, int end, float x, float y, @NonNull Paint paint) {
        line(text, start, end, x, y, paint, () -> super.drawText(text, start, end, x, y, paint));
    }

    @Override
    public void drawText(@NonNull CharSequence text, int start, int end, float x, float y, @NonNull Paint paint) {
        line(text, start, end, x, y, paint, () -> super.drawText(text, start, end, x, y, paint));
    }

    @Override
    public void drawTextRun(@NonNull CharSequence text, int start, int end, int contextStart, int contextEnd, float x, float y, boolean rtl,
            @NonNull Paint paint) {
        Runnable draw = () -> super.drawTextRun(text, start, end, contextStart, contextEnd, x, y, rtl, paint);
        List<int[]> ranges = inside ? Collections.<int[]>emptyList() : covered(text);
        if (ranges.isEmpty()) {
            draw.run();
            return;
        }
        cover(ranges, start, end, x, y, rtl, paint, offset -> paint.getRunAdvance(text, start, end, contextStart, contextEnd, rtl, offset), draw);
    }

    @Override
    public void drawTextRun(@NonNull char[] text, int index, int count, int contextIndex, int contextCount, float x, float y, boolean rtl,
            @NonNull Paint paint) {
        Runnable draw = () -> super.drawTextRun(text, index, count, contextIndex, contextCount, x, y, rtl, paint);
        List<int[]> ranges = inside ? Collections.<int[]>emptyList() : covered(new String(text, contextIndex, contextCount));
        if (ranges.isEmpty()) {
            draw.run();
            return;
        }
        int start = index - contextIndex;
        cover(ranges, start, start + count, x, y, rtl, paint,
                offset -> paint.getRunAdvance(text, index, index + count, contextIndex, contextIndex + contextCount, rtl, contextIndex + offset), draw);
    }

    // Text these take can't be read back or measured in place, and Telegram's messages use none of them.

    @RequiresApi(Build.VERSION_CODES.Q)
    @Override
    public void drawTextRun(@NonNull MeasuredText text, int start, int end, int contextStart, int contextEnd, float x, float y, boolean rtl,
            @NonNull Paint paint) {}

    @RequiresApi(Build.VERSION_CODES.S)
    @Override
    public void drawGlyphs(@NonNull int[] glyphs, int glyphOffset, @NonNull float[] positions, int positionOffset, int count, @NonNull Font font,
            @NonNull Paint paint) {}

    @Override
    public void drawPicture(@NonNull Picture picture) {}

    @Override
    public void drawPicture(@NonNull Picture picture, @NonNull RectF to) {}

    @Override
    public void drawPicture(@NonNull Picture picture, @NonNull Rect to) {}

    @Override
    public void drawPosText(@NonNull char[] text, int index, int count, @NonNull float[] at, @NonNull Paint paint) {
        if (covered(new String(text, index, count)).isEmpty()) super.drawPosText(text, index, count, at, paint);
    }

    @Override
    public void drawPosText(@NonNull String text, @NonNull float[] at, @NonNull Paint paint) {
        if (covered(text).isEmpty()) super.drawPosText(text, at, paint);
    }

    @Override
    public void drawTextOnPath(@NonNull char[] text, int index, int count, @NonNull Path path, float across, float down, @NonNull Paint paint) {
        if (covered(new String(text, index, count)).isEmpty()) super.drawTextOnPath(text, index, count, path, across, down, paint);
    }

    @Override
    public void drawTextOnPath(@NonNull String text, @NonNull Path path, float across, float down, @NonNull Paint paint) {
        if (covered(text).isEmpty()) super.drawTextOnPath(text, path, across, down, paint);
    }
}

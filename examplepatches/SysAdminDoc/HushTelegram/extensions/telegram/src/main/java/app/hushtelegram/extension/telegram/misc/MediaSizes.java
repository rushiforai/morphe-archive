/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;
import android.util.LruCache;
import android.view.View;

import java.util.List;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Shows how big a message's media is (#169). Telegram prints a size only on a single video it hasn't
 * downloaded yet and on documents. With the switch on, every photo, video and GIF gets a small label
 * in its top corner, drawn with the paints Telegram's own video label uses, on each item of an album
 * and on timed and view-once media too. A voice message, a round video and a song get the size after
 * their length instead, where Telegram writes that. Stickers get the label only with a switch of
 * their own. The number is the one the message itself carries, so nothing is downloaded and nothing
 * more is asked of Telegram.
 */
public final class MediaSizes {
    private static final String FAMILY = FamilyNames.SHOW_LOCAL_IDS;

    /** Telegram's own numbers for what a message is. */
    static final int PHOTO = 1, VOICE = 2, VIDEO = 3, ROUND = 5, GIF = 8, STICKER = 13, MUSIC = 14, MOVING_STICKER = 15;

    /** Telegram's label: its distance from the picture's corner, one line's height, and the space beside the text. */
    private static final float EDGE = 4, LINE = 16.5f, ASIDE = 6, TOP = 1.5f, CORNER = 8;
    /** Where the label goes on a live photo, below the badge Telegram draws in that corner. */
    private static final float BELOW_BADGE = 32;

    /** What the label needs from Telegram, replaced in tests. */
    interface Host {
        Object message(Object cell);
        int type(Object message);
        boolean live(Object message);
        long documentBytes(Object message);
        List<?> photoSizes(Object message);
        int photoSizeBytes(Object size);
        String words(long bytes);
        boolean picture(Object cell, RectF out);
        float shown(Object cell);
        Paint back(Object cell);
        TextPaint ink();
        int inkColor(Object cell);
    }

    private static final Host TELEGRAM = new Host() {
        @Override public Object message(Object cell) { return cellMessage(cell); }
        @Override public int type(Object message) { return messageType(message); }
        @Override public boolean live(Object message) { return livePhoto(message); }
        @Override public long documentBytes(Object message) { return documentSize(message); }
        @Override public List<?> photoSizes(Object message) { return messagePhotoSizes(message); }
        @Override public int photoSizeBytes(Object size) { return photoSize(size); }
        @Override public String words(long bytes) { return sizeWords(bytes); }
        @Override public boolean picture(Object cell, RectF out) { return pictureBounds(cell, out); }
        @Override public float shown(Object cell) { return labelAlpha(cell); }
        @Override public Paint back(Object cell) { return labelBack(cell); }
        @Override public TextPaint ink() { return labelInk(); }
        @Override public int inkColor(Object cell) { return labelColor(cell); }
    };

    static Host host = TELEGRAM;

    /** Where Telegram drew its own label on the picture being drawn, and whether it drew one. The drawing thread's only. */
    private static final RectF stock = new RectF();
    private static boolean labelled;
    private static final RectF picture = new RectF();
    private static final RectF box = new RectF();
    /** The sizes seen last in Telegram's words, since a label is drawn again on every frame. */
    private static final LruCache<Long, String> words = new LruCache<>(128);

    private MediaSizes() {}

    /** Telegram is about to draw its own label, a video's length or a timer, at [where]. */
    public static void labelAt(RectF where) {
        labelled = where != null;
        if (where != null) stock.set(where);
    }

    /** Telegram drew what goes over [cell]'s picture; the size goes on now. */
    public static void draw(Object cell, Canvas canvas) {
        boolean under = labelled;
        labelled = false;
        try {
            if (cell == null || canvas == null || !on(Settings.MEDIA_SIZES)) return;
            Object message = host.message(cell);
            if (message == null) return;
            int type = host.type(message);
            if (!drawnOn(type) || isSticker(type) && !on(Settings.STICKER_SIZES)) return;
            String text = text(message, type);
            if (text == null || !host.picture(cell, picture)) return;
            TextPaint ink = host.ink();
            Paint back = host.back(cell);
            if (ink == null || back == null) return;
            float dp = ((View) cell).getResources().getDisplayMetrics().density;
            if (!place(picture, under ? stock : null, type == PHOTO && host.live(message), ink.measureText(text), dp, box)) return;
            paint(canvas, text, ink, back, host.inkColor(cell), Math.max(0, Math.min(1, host.shown(cell))), dp);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "media size label", failure);
        }
    }

    /** The length Telegram is about to write on a voice message, round video or song, with the size after it. */
    public static String length(Object cell, String length) {
        if (cell == null || length == null || length.isEmpty()) return length;
        try {
            if (!on(Settings.MEDIA_SIZES)) return length;
            Object message = host.message(cell);
            if (message == null) return length;
            int type = host.type(message);
            if (!writtenOn(type)) return length;
            String text = text(message, type);
            // A separator only, the way a forward's date is written.
            return text == null ? length : length + " · " + text;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "media size after a length", failure);
            return length;
        }
    }

    /**
     * The same text where Telegram only measures it, to fit the bubble. A song's time moves to a
     * line of its own when the length comes near it, but Telegram leaves no room for the ticks an
     * outgoing message has there, so a length with the size after it ran into the time (#169).
     */
    public static String measured(Object cell, String length) {
        String text = length(cell, length);
        if (text == length) return text;
        try {
            return host.type(host.message(cell)) == MUSIC ? text + TICKS : text;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "media size after a length", failure);
            return text;
        }
    }

    /** Three em spaces, 36 dp at the length's 12 dp: the ticks' 26 and a gap. Only ever measured. */
    private static final String TICKS = new String(new char[]{(char) 0x2003, (char) 0x2003, (char) 0x2003});

    /** Whether media of this kind has a picture the label is drawn on. */
    static boolean drawnOn(int type) {
        return type == PHOTO || type == VIDEO || type == GIF || isSticker(type);
    }

    static boolean isSticker(int type) {
        return type == STICKER || type == MOVING_STICKER;
    }

    /** Whether media of this kind shows its size after its length. A document already prints its own. */
    static boolean writtenOn(int type) {
        return type == VOICE || type == ROUND || type == MUSIC;
    }

    /**
     * Where the label goes: the picture's top left corner, below Telegram's own label or a live
     * photo's badge when one is there. False when Telegram's label is already two lines high, since
     * the second one is the size, or when the picture is too small to hold ours.
     */
    static boolean place(RectF picture, RectF stock, boolean live, float text, float dp, RectF out) {
        if (stock != null && stock.height() > (LINE + EDGE) * dp) return false;
        float left = picture.left + EDGE * dp;
        float top = stock != null ? stock.bottom + EDGE / 2 * dp : picture.top + (live ? BELOW_BADGE : EDGE) * dp;
        out.set(left, top, left + (float) Math.ceil(text) + 2 * ASIDE * dp, top + LINE * dp);
        return out.right <= picture.right - EDGE * dp && out.bottom <= picture.bottom - EDGE * dp;
    }

    /** Both paints are Telegram's and shared, so each goes back to what it was. */
    private static void paint(Canvas canvas, String text, TextPaint ink, Paint back, int color, float shown, float dp) {
        int backAlpha = back.getAlpha();
        int inkColor = ink.getColor();
        Paint.Align align = ink.getTextAlign();
        try {
            back.setAlpha((int) (backAlpha * shown));
            canvas.drawRoundRect(box, CORNER * dp, CORNER * dp, back);
            ink.setColor(color & 0xFFFFFF | (int) (255 * shown) << 24);
            ink.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(text, box.left + ASIDE * dp, box.top + TOP * dp - ink.getFontMetrics().ascent, ink);
        } finally {
            back.setAlpha(backAlpha);
            ink.setColor(inkColor);
            ink.setTextAlign(align);
        }
    }

    /** [message]'s size in Telegram's words, or null when it doesn't carry one. */
    static String text(Object message, int type) {
        long bytes = type == PHOTO ? photoBytes(message) : host.documentBytes(message);
        if (bytes <= 0) return null;
        String known = words.get(bytes);
        if (known != null) return known;
        String made = host.words(bytes);
        if (made == null || made.isEmpty()) return null;
        words.put(bytes, made);
        HookStatus.counted(FAMILY, "media size shown");
        return made;
    }

    /** A photo comes in several sizes; the biggest is the one a full download fetches. */
    private static long photoBytes(Object message) {
        List<?> sizes = host.photoSizes(message);
        long most = 0;
        if (sizes != null) for (Object size : sizes) if (size != null) most = Math.max(most, host.photoSizeBytes(size));
        return most;
    }

    private static boolean on(BooleanSetting setting) {
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "media sizes switch", failure);
            return false;
        }
    }

    static void resetForTests() {
        host = TELEGRAM;
        labelled = false;
        words.evictAll();
    }

    // Replaced when patching. Each reads one thing of Telegram's and changes nothing.

    /** The message [cell], one of Telegram's message cells, is showing. */
    public static Object cellMessage(Object cell) { return null; }

    /** Telegram's number for what [message] is. */
    public static int messageType(Object message) { return -1; }

    /** Whether [message] is a photo with a clip behind it, which gets a badge in its corner. */
    public static boolean livePhoto(Object message) { return false; }

    /** The size of [message]'s document, 0 when it has none. */
    public static long documentSize(Object message) { return 0; }

    /** The sizes [message]'s photo comes in, null when it has none. */
    public static List<?> messagePhotoSizes(Object message) { return null; }

    /** The bytes in [size], one of a photo's sizes. */
    public static int photoSize(Object size) { return 0; }

    /** [bytes] as Telegram writes a file size. */
    public static String sizeWords(long bytes) { return null; }

    /** Puts the place [cell]'s picture is drawn at into [out]; false when it isn't showing one. */
    public static boolean pictureBounds(Object cell, RectF out) { return false; }

    /** How far [cell]'s own labels are faded in, 0 to 1. */
    public static float labelAlpha(Object cell) { return 0; }

    /** The paint behind [cell]'s own label. */
    public static Paint labelBack(Object cell) { return null; }

    /** The paint a label's text is drawn with. */
    public static TextPaint labelInk() { return null; }

    /** The color [cell]'s theme gives that text. */
    public static int labelColor(Object cell) { return 0; }
}

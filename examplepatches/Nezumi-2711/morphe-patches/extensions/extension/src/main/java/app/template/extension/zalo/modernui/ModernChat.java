package app.template.extension.zalo.modernui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.text.Layout;
import android.text.TextPaint;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

import app.template.extension.zalo.appearance.AccentColor;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Modern UI chat screen, phase 1 (bubbles): rounded bubbles without a tail whose corners join along a
 * run of messages, a faint accent tint for every sent bubble (theme text colour, accent links), grey
 * received bubbles, wider padding, tighter spacing and a 75% maximum width.
 *
 * <p>Hooks, called from the patched {@code ChatRow} (smali passes plain values, so nothing here sees
 * Zalo's types):
 * <ul>
 *   <li>{@link #drawBubble}: prologue of {@code ChatRow.R(Canvas, l, t, r, b)}. Returns true when it
 *   drew the bubble; false falls through to Zalo's own drawable.</li>
 *   <li>{@link #sentText} and {@link #sentTextPaint}: {@code ChatRowHasCaption.y2}, where the message text's
 *   StaticLayout is built (off the main thread). A sent text message is laid out with a copy of the
 *   shared chat paint whose link colour is the sent link colour; the shared paint itself is never changed.</li>
 *   <li>{@link #paddingHorizontal}, {@link #paddingTop}, {@link #paddingBottom}, {@link #maxWidth}, {@link #minWidth},
 *   {@link #marginTop}, {@link #marginBottom}: ChatRow's own size getters. They return -1 to keep
 *   Zalo's value.</li>
 * </ul>
 * Only bubbles of the normal chat mode with {@code getBubbleStyle() == 0} are restyled (the patch
 * checks that before calling), and the pref is read each time a row is measured or drawn through a
 * short-lived snapshot, so a change applies when a chat is (re)opened. Every hook falls back to stock
 * rendering on failure.
 *
 * <p>Phase 3 (time, status, date separator) lives in {@link ModernFooter}.
 *
 * <p>Text rows ({@code ChatRowText}) get the full look. Other bubbles of style 0 get the shape, colours
 * and spacing but keep Zalo's padding and width.
 */
public final class ModernChat {
    private ModernChat() { }

    private static final String TAG = "ModernChat";
    private static final String TEXT_ROW = "com.zing.zalo.ui.chat.chatrow.ChatRowText";
    /** Group call invitation card: a neutral card with an accent button instead of a soft accent card. */
    private static final String GROUP_CALL_ROW = "com.zing.zalo.ui.chat.chatrow.ChatRowGroupCall";
    private static final int STOCK_MIN_WIDTH_DP = 160;
    /** The floor Zalo puts under a text layout's measured width. */
    private static final int STOCK_TEXT_FLOOR_DP = 60;
    private static final long LOOK_TTL_MS = 1000;
    private static final int FALLBACK_ACCENT = 0xFF0068FF;

    /** Set once a hook has run: the patch is in this build. */
    private static volatile boolean patched;

    // ==================== look ====================

    /** Colours and the pref for one context, recomputed at most once a second. */
    static final class Look {
        WeakReference<Context> owner;
        long at;
        boolean enabled;
        boolean dark;
        boolean amoled;
        int accent;
        int onAccent;
        int sentFill;
        int sentLink;
        int received;
        int nameColor;
        int quoteSent;
        int quoteReceived;
        float density;
        float scaledDensity;
        int footer;
        int headerSurface;
        int headerDivider;
        int headerTitle;
        int headerSubtitle;
    }

    private static volatile Look lastLook;

    static Look look(Context context) {
        Look look = lastLook;
        long now = SystemClock.uptimeMillis();
        if (look != null && look.owner.get() == context && now - look.at < LOOK_TTL_MS) return look;
        Look fresh = new Look();
        fresh.owner = new WeakReference<>(context);
        fresh.at = now;
        fresh.enabled = NezumiPrefs.modernUi(context);
        fresh.density = context.getResources().getDisplayMetrics().density;
        fresh.scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        if (fresh.enabled) {
            fresh.dark = ZaloUi.isDarkMode(context);
            boolean amoled = fresh.dark && ZaloUi.attrColor(context, "layer_background", 0) == 0xFF000000;
            fresh.amoled = amoled;
            fresh.accent = ZaloUi.brand(FALLBACK_ACCENT);
            fresh.onAccent = onColor(fresh.accent);
            int page = fresh.dark
                ? ZaloUi.attrColor(context, "layer_background", 0xFF121212) | 0xFF000000
                : ChatStyle.CHAT_BACKGROUND_LIGHT;
            fresh.sentFill = ChatStyle.sentFill(fresh.accent, page, fresh.dark);
            fresh.sentLink = ChatStyle.sentLinkColor(fresh.accent, fresh.dark);
            fresh.received = ChatStyle.receivedFill(fresh.dark, amoled);
            fresh.nameColor = ChatStyle.senderNameColor(fresh.dark);
            fresh.footer = ChatStyle.footerColor(fresh.dark);
            fresh.quoteSent = ChatStyle.quoteFill(fresh.sentFill, fresh.dark);
            fresh.quoteReceived = ChatStyle.quoteFill(fresh.received, fresh.dark);
            fresh.headerSurface = ModernHeader.surfaceColor(context, fresh.dark);
            fresh.headerDivider = ZaloUi.divider(context, fresh.dark);
            fresh.headerTitle = ZaloUi.attrColor(context, "TextColor1", fresh.dark ? 0xFFE9EAEC : 0xFF081B3A) | 0xFF000000;
            fresh.headerSubtitle = ZaloUi.secondaryText(fresh.dark);
        }
        lastLook = fresh;
        return fresh;
    }

    /** {@code ChatFrameLayout.getImageBackground()}: the colour or wallpaper it paints behind the messages, or null. */
    static Drawable chatBackground(View frame) {
        try {
            return (Drawable) frame.getClass().getMethod("getImageBackground").invoke(frame);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chat background unavailable", failure);
            return null;
        }
    }

    private static int onColor(int background) {
        try {
            return AccentColor.uiOnColor(background, 0xFFFFFFFF);
        } catch (LinkageError failure) {
            return 0xFFFFFFFF;
        }
    }

    private static int px(Look look, int dp) {
        return Math.round(dp * look.density);
    }

    private static boolean isTextRow(View row) {
        return TEXT_ROW.equals(row.getClass().getName());
    }

    private static boolean isStickerRow(View row) {
        for (Class<?> type = row.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            if (ChatStyle.isStickerRow(type.getName())) return true;
        }
        return false;
    }

    /** The row is restyled: the pref is on and the bubble is a plain one of the normal chat mode. */
    static Look activeLook(View row, int style, int mode) {
        patched = true;
        if (!ChatStyle.restyles(style, mode)) return null;
        Look look = look(row.getContext());
        return look.enabled ? look : null;
    }

    // ==================== bubble ====================

    private static final Path PATH = new Path();
    private static final RectF RECT = new RectF();
    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);

    /**
     * Prologue of {@code ChatRow.R}: draws the bubble in {@code [l, t, r, b]}. {@code flags} is built by
     * the patch (see {@link ChatStyle}): run position, direction, pressed and highlight state, the
     * row's bubble style and chat mode.
     */
    public static boolean drawBubble(int flags, View row, Canvas canvas, int l, int t, int r, int b) {
        try {
            Look look = activeLook(row, ChatStyle.style(flags), ChatStyle.mode(flags));
            if (look == null) return false;
            // Stickers sit directly on the chat background.
            if (isStickerRow(row)) return true;
            boolean sent = ChatStyle.has(flags, ChatStyle.FLAG_SENT);
            boolean dark = look.dark;
            boolean callCard = GROUP_CALL_ROW.equals(row.getClass().getName());
            int fill = sent ? look.sentFill : look.received;
            if (ChatStyle.has(flags, ChatStyle.FLAG_PRESSED)) fill = ChatStyle.pressed(fill, dark);

            float radius = px(look, ChatStyle.RADIUS_DP);
            float join = px(look, ChatStyle.JOIN_RADIUS_DP);
            // A card stands on its own: all corners round, whatever the rows around it.
            float[] radii = ChatStyle.corners(radius, join, sent,
                callCard || ChatStyle.has(flags, ChatStyle.FLAG_FIRST), callCard || ChatStyle.has(flags, ChatStyle.FLAG_LAST));
            RECT.set(l, t, r, b);
            PATH.reset();
            PATH.addRoundRect(RECT, radii, Path.Direction.CW);
            PAINT.setStyle(Paint.Style.FILL);
            PAINT.setColor(fill);
            canvas.drawPath(PATH, PAINT);

            if (ChatStyle.has(flags, ChatStyle.FLAG_HIGHLIGHT) && !ChatStyle.has(flags, ChatStyle.FLAG_PRESSED)) {
                float stroke = px(look, ChatStyle.HIGHLIGHT_DP);
                RECT.inset(stroke / 2f, stroke / 2f);
                PATH.reset();
                PATH.addRoundRect(RECT, radii, Path.Direction.CW);
                PAINT.setStyle(Paint.Style.STROKE);
                PAINT.setStrokeWidth(stroke);
                PAINT.setColor(look.accent);
                canvas.drawPath(PATH, PAINT);
                PAINT.setStyle(Paint.Style.FILL);
            }
            return true;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "bubble drawing failed", failure);
            return false;
        }
    }

    // ==================== group call card ====================

    private static Field callButton;
    private static Field callButtonText;
    private static boolean callFieldsFailed;
    /** Stock colour of each button text paint, put back when the modern look is off. */
    private static final WeakHashMap<Paint, Integer> CALL_TEXT_STOCK = new WeakHashMap<>();

    /**
     * Prologue of {@code ChatRowGroupCall.W(Canvas)}: the "Join" button ({@code C7}, a shared gradient shape)
     * is tinted the solid accent and its label ({@code x7}) the on-accent colour on modern rows; both go back
     * to Zalo's look otherwise. Runs on every draw, so a look change applies at once.
     */
    public static void groupCall(View row) {
        if (callFieldsFailed) return;
        try {
            if (callButton == null) {
                Class<?> type = row.getClass();
                Field button = type.getDeclaredField("C7");
                Field text = type.getDeclaredField("x7");
                button.setAccessible(true);
                text.setAccessible(true);
                callButtonText = text;
                callButton = button;
            }
            Drawable button = (Drawable) callButton.get(row);
            Paint text = (Paint) callButtonText.get(row);
            Look look = look(row.getContext());
            boolean modern = look.enabled;
            if (button != null) {
                if (modern) button.setTint(look.accent);
                else button.setTintList(null);
            }
            if (text != null) {
                Integer stock = CALL_TEXT_STOCK.get(text);
                if (stock == null) {
                    stock = text.getColor();
                    CALL_TEXT_STOCK.put(text, stock);
                }
                int wanted = modern ? look.onAccent : stock;
                if (text.getColor() != wanted) text.setColor(wanted);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            callFieldsFailed = true;
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "group call card colours unavailable", failure);
        }
    }

    // ==================== text colour ====================

    /** Copies of the shared chat paint with the sent link colour, one per source paint. */
    private static final WeakHashMap<TextPaint, SentPaint> SENT_PAINTS = new WeakHashMap<>();

    private static final class SentPaint {
        final TextPaint paint;
        final float size;
        final Typeface typeface;
        final int flags;
        final int color;

        SentPaint(TextPaint paint, TextPaint base, int color) {
            this.paint = paint;
            this.size = base.getTextSize();
            this.typeface = base.getTypeface();
            this.flags = base.getFlags();
            this.color = color;
        }

        boolean matches(TextPaint base, int color) {
            return size == base.getTextSize() && typeface == base.getTypeface()
                && flags == base.getFlags() && this.color == color;
        }
    }

    /**
     * Start of {@code ChatRowHasCaption.y2}: a sent text message of the normal chat mode is laid out in
     * a copy of the chat paint. Called with the sending state decided by the patch ({@code sent}); runs on
     * Zalo's layout thread as well as the main thread.
     */
    public static boolean sentText(View row, int mode) {
        try {
            Look look = activeLook(row, 0, mode);
            return look != null && isTextRow(row);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "sent text check failed", failure);
            return false;
        }
    }

    /**
     * The message's shared chat paint, replaced by a copy with the sent link colour (the text colour stays the theme's). The copy
     * is cached per source paint, because Zalo reuses a built layout only while its paint is the same
     * object; it is rebuilt when the source's size, typeface or flags (Custom font) change.
     */
    public static TextPaint sentTextPaint(TextPaint base) {
        try {
            Look look = lastLook;
            if (base == null || look == null) return base;
            synchronized (SENT_PAINTS) {
                SentPaint cached = SENT_PAINTS.get(base);
                if (cached != null && cached.matches(base, look.sentLink)) return cached.paint;
                TextPaint copy = new TextPaint(base);
                copy.linkColor = look.sentLink;
                SENT_PAINTS.put(base, new SentPaint(copy, base, look.sentLink));
                return copy;
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "sent text paint failed", failure);
            return base;
        }
    }

    // ==================== padding, width and margins ====================

    /** {@code getBubblePaddingLeft/Right} of ChatRow; -1 keeps Zalo's value. */
    public static int paddingHorizontal(View row, int mode) {
        try {
            Look look = activeLook(row, 0, mode);
            return look != null && isTextRow(row) ? px(look, ChatStyle.PADDING_HORIZONTAL_DP) : -1;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "horizontal padding failed", failure);
            return -1;
        }
    }

    /** {@code getDefaultBubblePaddingTop} of ChatRow; -1 keeps Zalo's value. */
    public static int paddingTop(View row, int mode) {
        return paddingVertical(row, mode);
    }

    /** {@code getDefaultBubblePaddingBottom} of ChatRow; -1 keeps Zalo's value. */
    public static int paddingBottom(View row, int mode) {
        return paddingVertical(row, mode);
    }

    private static int paddingVertical(View row, int mode) {
        try {
            Look look = activeLook(row, 0, mode);
            return look != null && isTextRow(row) ? px(look, ChatStyle.PADDING_VERTICAL_DP) : -1;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "vertical padding failed", failure);
            return -1;
        }
    }

    /** {@code getBubbleMaxWidth} of ChatRow; -1 keeps Zalo's value. */
    public static int maxWidth(View row, int mode, int chatWidth) {
        try {
            Look look = activeLook(row, 0, mode);
            if (look == null || !isTextRow(row) || chatWidth <= 0) return -1;
            int width = ChatStyle.maxWidth(chatWidth, ChatStyle.MAX_WIDTH_PERCENT,
                px(look, ChatStyle.PADDING_HORIZONTAL_DP), px(look, ChatStyle.STOCK_TEXT_INSET_DP));
            return Math.max(width, px(look, STOCK_MIN_WIDTH_DP));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "max width failed", failure);
            return -1;
        }
    }

    /** {@code getBubbleMinWidth} of ChatRow (total width, paddings included); -1 keeps Zalo's value. */
    public static int minWidth(View row, int mode) {
        try {
            Look look = activeLook(row, 0, mode);
            return look != null && isTextRow(row) ? px(look, ChatStyle.MIN_BUBBLE_WIDTH_DP) : -1;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "min width failed", failure);
            return -1;
        }
    }

    /** {@code getBubbleMarginTop} of ChatRow; {@code first} starts a run. -1 keeps Zalo's value. */
    public static int marginTop(View row, int mode, boolean first) {
        try {
            Look look = activeLook(row, 0, mode);
            if (look == null) return -1;
            return px(look, ChatStyle.marginTop(first, ChatStyle.RUN_GAP_DP, ChatStyle.RUN_INNER_GAP_DP));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "top margin failed", failure);
            return -1;
        }
    }

    /** {@code getBubbleMarginBottom} of ChatRow (not called for the newest row, which keeps Zalo's gap). */
    public static int marginBottom(View row, int mode) {
        try {
            Look look = activeLook(row, 0, mode);
            if (look == null) return -1;
            return px(look, ChatStyle.marginBottom(ChatStyle.RUN_INNER_GAP_DP));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "bottom margin failed", failure);
            return -1;
        }
    }

    // ==================== runs: avatar and sender name ====================

    /** Whether a message ends its run: Zalo's answer, or the next (newer) row cannot join a run (a system line). */
    public static boolean runEnds(boolean stock, boolean nextCanJoin) {
        return stock || !nextCanJoin && NezumiPrefs.modernUi(ZaloEnv.appContext(Patch.MODERN_UI));
    }

    /**
     * Prologue of {@code ChatRow.y(h04, sy3)} (style 0 only): true when the avatar belongs on this row. The
     * patch answers "avatar on the last message of a run" ({@code sy3.f}, for a received message) when
     * this returns true; otherwise Zalo's rule (the first message, {@code sy3.q}) applies.
     */
    public static boolean avatarOnLast(View row, int mode) {
        try {
            return activeLook(row, 0, mode) != null;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "avatar rule failed", failure);
            return false;
        }
    }

    /**
     * After {@code ChatRow.l1} placed the avatar at the top of the row's bubble region: its top
     * so that the avatar is bottom-aligned with the bubble. -1 keeps Zalo's value. Taps follow, because
     * Zalo hit-tests and draws the avatar from the same field.
     */
    public static int avatarTop(View row, int mode, int bubbleBottom, int regionTop) {
        try {
            Look look = activeLook(row, 0, mode);
            if (look == null) return -1;
            return ChatStyle.avatarTop(regionTop, bubbleBottom, px(look, ChatStyle.AVATAR_DP));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "avatar position failed", failure);
            return -1;
        }
    }

    /**
     * Start of {@code ChatRow.e0(canvas, selection)}, the sender name of the first received bubble of a run in
     * a group. Returns true to draw it plain (small grey text, no pill; the patch translates and draws the
     * layout); the layout's paint is the row's own, so its colour is set here.
     */
    public static boolean senderName(View row, int mode, boolean selection, Layout layout) {
        try {
            if (selection || layout == null) return false;
            Look look = activeLook(row, 0, mode);
            if (look == null) return false;
            layout.getPaint().setColor(look.nameColor);
            return true;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "sender name failed", failure);
            return false;
        }
    }

    /** Horizontal offset of the sender name from the bubble's left edge, in px. */
    public static int senderNameInset(View row) {
        return Math.round(ChatStyle.NAME_INSET_DP * row.getResources().getDisplayMetrics().density);
    }

    // ==================== reply (quote) card ====================

    /** Mode in the low four bits, the sent flag at bit 4: what the patch packs for the quote hooks. */
    private static final int QUOTE_SENT = 1 << 4;

    /**
     * {@code ChatRow.Q}, where Zalo draws the reply card above the bubble (a card of its own, with an
     * accent bar and a title and a text line). Replaces the card's background and bar: a rounded card
     * tinted to sit with the bubble, a bar in the accent.
     * Returns true when drawn, so the patch skips Zalo's background and bar.
     */
    public static boolean quoteBackground(Drawable background, Canvas canvas, View row, int modeSent, RectF bar) {
        try {
            Look look = activeLook(row, 0, modeSent & 0xF);
            if (look == null) return false;
            boolean sent = (modeSent & QUOTE_SENT) != 0;
            android.graphics.Rect bounds = background.getBounds();
            RECT.set(bounds);
            float radius = px(look, ChatStyle.QUOTE_RADIUS_DP);
            PAINT.setStyle(Paint.Style.FILL);
            PAINT.setColor(sent ? look.quoteSent : look.quoteReceived);
            canvas.drawRoundRect(RECT, radius, radius, PAINT);
            PAINT.setColor(look.accent);
            float round = Math.min(bar.width(), bar.height()) / 2f;
            canvas.drawRoundRect(bar, round, round, PAINT);
            return true;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "quote card failed", failure);
            return false;
        }
    }

    /** The shared quote paints, with the colour they hold in stock and the one this class gave them. */
    private static final WeakHashMap<Paint, int[]> QUOTE_PAINTS = new WeakHashMap<>();

    /**
     * Before the quote's text is drawn: the title and text layouts of Zalo's reply card share two static paints
     * across all rows; any colour this class once gave them is put back, so the text keeps the stock colour.
     */
    public static void quoteText(View row, int modeSent, Layout title, Layout text) {
        try {
            tintQuote(title, 0);
            tintQuote(text, 0);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "quote text failed", failure);
        }
    }

    /** Paints {@code layout} in {@code color}, or back in its stock colour when {@code color} is 0. */
    private static void tintQuote(Layout layout, int color) {
        if (layout == null) return;
        Paint paint = layout.getPaint();
        synchronized (QUOTE_PAINTS) {
            int[] saved = QUOTE_PAINTS.get(paint);
            if (color == 0) {
                // Restore only what this class set; a re-measure has already reset the paint otherwise.
                if (saved != null && paint.getColor() == saved[1]) paint.setColor(saved[0]);
                return;
            }
            if (saved == null) {
                saved = new int[2];
                QUOTE_PAINTS.put(paint, saved);
            }
            if (paint.getColor() != saved[1]) saved[0] = paint.getColor();
            saved[1] = color;
            paint.setColor(color);
        }
    }

    /**
     * {@code ChatRowHasCaption.i2} stores the text width ({@code C7}); Zalo's text layout floors it at
     * 60dp (see {@code h04.g0}). For a plain text row whose width is only that floor, the measured
     * width of the widest line is used instead. {@code stock} is returned in every other case.
     */
    public static int textWidth(View row, int stock) {
        try {
            if (!isTextRow(row) || stock <= 0) return stock;
            Object delegate = reflectCall(row, "getDelegate");
            Object mode = delegate == null ? null : reflectCall(delegate, "Y0");
            if (!(mode instanceof Integer)) return stock;
            Look look = activeLook(row, 0, (Integer) mode);
            if (look == null || stock > px(look, STOCK_TEXT_FLOOR_DP) + 1) return stock;
            Object layout = reflectField(row, "A7");
            if (!(layout instanceof Layout)) return stock;
            Layout text = (Layout) layout;
            float widest = 0f;
            for (int line = 0; line < text.getLineCount(); line++) {
                widest = Math.max(widest, text.getLineWidth(line) + text.getLineLeft(line));
            }
            int width = (int) Math.ceil(widest);
            return width > 0 && width < stock ? width : stock;
        } catch (RuntimeException | ReflectiveOperationException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "text width failed", failure);
            return stock;
        }
    }

    private static Object reflectCall(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                java.lang.reflect.Method method = type.getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }

    private static Object reflectField(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }
}

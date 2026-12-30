package app.template.extension.zalo.modernui;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Pure numbers and colours of the Modern UI chat bubbles. No Android types, so the shape, spacing and
 * colour rules are unit tested; {@link ModernChat} applies them. Dimensions are parameters, not
 * constants of the drawing code, so presets can be added later.
 */
final class ChatStyle {
    private ChatStyle() { }

    // ==================== dimensions (dp) ====================

    static final int RADIUS_DP = 18;
    /** Corner that joins another bubble of the same run, on the sender's side. */
    static final int JOIN_RADIUS_DP = 4;
    static final int PADDING_HORIZONTAL_DP = 12;
    static final int PADDING_VERTICAL_DP = 8;
    /** Gap between two bubbles of one run. */
    static final int RUN_INNER_GAP_DP = 2;
    /** Gap between two runs (different sender, or a pause). */
    static final int RUN_GAP_DP = 8;
    static final int MAX_WIDTH_PERCENT = 75;
    /** Width of the border that marks a highlighted (jump, search) bubble. */
    static final int HIGHLIGHT_DP = 2;
    /** Zalo's avatar circle. */
    static final int AVATAR_DP = 28;
    /** Corner radius of the reply (quote) card above a bubble. */
    static final int QUOTE_RADIUS_DP = 12;
    /** Gap between the sender name and the bubble's left edge. */
    static final int NAME_INSET_DP = 0;
    /** Smallest total width of a plain text bubble (paddings included), so short messages hug their text. */
    static final int MIN_BUBBLE_WIDTH_DP = 44;
    /** Zalo's own horizontal text inset, which {@code ChatRowHasCaption.A2} subtracts from the bubble width. */
    static final int STOCK_TEXT_INSET_DP = 10;

    // ==================== row flags (built by the patch's smali) ====================

    static final int FLAG_FIRST = 1;
    static final int FLAG_LAST = 1 << 1;
    static final int FLAG_SENT = 1 << 2;
    static final int FLAG_PRESSED = 1 << 3;
    static final int FLAG_HIGHLIGHT = 1 << 4;
    static final int STYLE_SHIFT = 8;
    static final int MODE_SHIFT = 12;
    private static final int FIELD_MASK = 0xF;

    /** {@code ChatRow.getBubbleStyle()}: 0 = bubble, 1 = borderless media. */
    static int style(int flags) {
        return (flags >> STYLE_SHIFT) & FIELD_MASK;
    }

    /** {@code getDelegate().Y0()}: 1 = normal chat. */
    static int mode(int flags) {
        return (flags >> MODE_SHIFT) & FIELD_MASK;
    }

    static boolean has(int flags, int flag) {
        return (flags & flag) != 0;
    }

    /** Only bubbles of the normal chat mode are restyled. */
    static boolean restyles(int style, int mode) {
        return style == 0 && mode == 1;
    }

    // ==================== shape ====================

    /**
     * Corner radii in {@code Path.addRoundRect} order (top-left, top-right, bottom-right, bottom-left, x and y
     * each). On the sender's side (right for sent, left for received) a corner that joins another bubble
     * of the run drops to {@code join}: the top one unless this is the first bubble, the bottom one unless
     * it is the last.
     */
    static float[] corners(float radius, float join, boolean sent, boolean first, boolean last) {
        float top = first ? radius : join;
        float bottom = last ? radius : join;
        float topLeft = sent ? radius : top;
        float topRight = sent ? top : radius;
        float bottomRight = sent ? bottom : radius;
        float bottomLeft = sent ? radius : bottom;
        return new float[] {
            topLeft, topLeft, topRight, topRight, bottomRight, bottomRight, bottomLeft, bottomLeft,
        };
    }

    // ==================== spacing ====================

    /** Top margin of a row: the run gap below the previous run's bottom half-gap, or the inner half-gap. */
    static int marginTop(boolean first, int runGap, int innerGap) {
        int half = innerGap / 2;
        return first ? runGap - half : half;
    }

    /** Bottom margin of a row that is not the newest one. */
    static int marginBottom(int innerGap) {
        return innerGap / 2;
    }

    /**
     * Max bubble width: a share of the chat width, less what the stock text width calculation
     * ({@code A2}: {@code max - 2 x 10dp}) leaves over once the wider padding is added back.
     */
    static int maxWidth(int chatWidth, int percent, int paddingHorizontal, int stockInset) {
        int share = Math.round(chatWidth * percent / 100f);
        return Math.max(0, share - 2 * Math.max(0, paddingHorizontal - stockInset));
    }

    /**
     * Top of the avatar: bottom-aligned with the bubble (Messenger), but never above the top of the row's
     * bubble region (the name header and top margin), so a bubble shorter than the avatar does not push it up.
     */
    static int avatarTop(int regionTop, int bubbleBottom, int avatarSize) {
        return Math.max(regionTop, bubbleBottom - avatarSize);
    }

    // ==================== row kinds ====================

    private static final String ROW_PACKAGE = "com.zing.zalo.ui.chat.chatrow.";

    /** Sticker rows are drawn without any bubble. */
    static boolean isStickerRow(String className) {
        return (ROW_PACKAGE + "ChatRowPhotoSticker").equals(className)
            || (ROW_PACKAGE + "ChatRowRecommendSticker").equals(className)
            || (ROW_PACKAGE + "ChatRowMultiStickers").equals(className);
    }

    // ==================== footer: time and status ====================

    /** Size of the footer line (time, status) and of the date separator. */
    static final int FOOTER_TEXT_SP = 11;
    /** Gap between the footer line and the bubble's side edge. */
    static final int FOOTER_INSET_DP = 4;
    static final String FOOTER_SEPARATOR = " \u00b7 ";
    private static final long DAY_MS = 86_400_000L;
    /** Messages up to this many calendar days old show their weekday instead of their date. */
    static final int WEEKDAY_DAYS = 6;

    /** Message types ({@code h04.p}) whose bubble reveals its time when tapped: plain text and its variants. */
    static boolean revealsOnTap(int messageType) {
        return messageType == 0 || messageType == 3 || messageType == 4 || messageType == 19;
    }

    private static final String[] ROW_KEEPING_OWN_FOOTER = {
        "ChatRowCollapsedMsgInfoGroup", "ChatRowEcardInfo", "ChatRowMsgInfo", "ChatRowMsgFeed",
    };

    /** Rows that override {@code ChatRow.E} with a footer rule of their own are left alone. */
    static boolean keepsOwnFooter(String className) {
        for (String name : ROW_KEEPING_OWN_FOOTER) {
            if ((ROW_PACKAGE + name).equals(className)) return true;
        }
        return false;
    }

    /** Small grey footer text (time, status) and date separator. */
    static int footerColor(boolean dark) {
        return senderNameColor(dark);
    }

    /**
     * Whether the footer line is shown. Rows whose footer Zalo (or Keep recalled messages) wants to keep (a
     * failed send, a recalled message) follow Zalo's own answer; every other row shows it only when its time is
     * revealed or when it carries the status line of the last sent message.
     */
    static boolean footerVisible(boolean stock, boolean keepsStock, boolean revealed, boolean lastSent) {
        if (stock && keepsStock) return true;
        return revealed || lastSent;
    }

    /** The row that is revealed after a tap on {@code tapped}: tapping the revealed one hides it. */
    static Object nextReveal(Object current, Object tapped) {
        return tapped != null && tapped.equals(current) ? null : tapped;
    }

    /** Left edge of the footer text: flush with the bubble's side (right for sent, left for received). */
    static float footerX(boolean sent, float left, float right, float textWidth, float inset) {
        return sent ? right - inset - textWidth : left + inset;
    }

    /** {@code time} and {@code status} joined by a dot; either may be empty. */
    static String footerLine(String time, String status) {
        boolean hasTime = time != null && !time.isEmpty();
        boolean hasStatus = status != null && !status.isEmpty();
        if (hasTime && hasStatus) return time + FOOTER_SEPARATOR + status;
        if (hasTime) return time;
        return hasStatus ? status : "";
    }

    private static final String[] WEEKDAYS_VI = {"CN", "Th 2", "Th 3", "Th 4", "Th 5", "Th 6", "Th 7"};
    private static final String[] WEEKDAYS_EN = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    /**
     * Time of a message as shown under its bubble: today {@code 14:32}; the six days before, the weekday
     * ({@code Th 2 14:32}, {@code Mon 14:32}); older {@code 12/11/2026 14:32}. A time in the future (a skewed
     * clock) counts as today. {@code now} and {@code zone} are parameters so the rule is testable.
     */
    static String formatTime(long time, long now, TimeZone zone, boolean vietnamese) {
        Calendar when = Calendar.getInstance(zone);
        when.setTimeInMillis(time);
        String clock = twoDigits(when.get(Calendar.HOUR_OF_DAY)) + ":" + twoDigits(when.get(Calendar.MINUTE));
        long days = dayNumber(now, zone) - dayNumber(time, zone);
        if (days <= 0) return clock;
        if (days <= WEEKDAY_DAYS) {
            String[] names = vietnamese ? WEEKDAYS_VI : WEEKDAYS_EN;
            return names[when.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY] + " " + clock;
        }
        return twoDigits(when.get(Calendar.DAY_OF_MONTH)) + "/" + twoDigits(when.get(Calendar.MONTH) + 1)
            + "/" + when.get(Calendar.YEAR) + " " + clock;
    }

    private static long dayNumber(long time, TimeZone zone) {
        return Math.floorDiv(time + zone.getOffset(time), DAY_MS);
    }

    private static String twoDigits(int value) {
        return value < 10 ? "0" + value : Integer.toString(value);
    }

    // ==================== colours ====================

    /** Small grey sender name above the first bubble of a received run. */
    static int senderNameColor(boolean dark) {
        return dark ? 0xFFB0B3B8 : 0xFF65676B;
    }

    /** Share of the accent in a sent bubble's fill, Light theme. */
    static final float SENT_TINT_LIGHT = 0.08f;
    /** Share of the accent in a sent bubble's fill, Dark and AMOLED themes. */
    static final float SENT_TINT_DARK = 0.12f;
    /** Share of white in a sent link on the dark fill: the accent lightened so it reads there. */
    static final float SENT_LINK_LIGHTEN = 0.35f;

    /**
     * Fill of every sent bubble: the accent blended onto the chat page colour at 8% (Light) or 12% (Dark,
     * AMOLED), so the theme's own text colour stays readable on it. Opaque when {@code page} is.
     */
    static int sentFill(int accent, int page, boolean dark) {
        return blend(accent, page, dark ? SENT_TINT_DARK : SENT_TINT_LIGHT);
    }

    /** Colour of a link in a sent text bubble: the accent, lightened towards white on the dark fill only. */
    static int sentLinkColor(int accent, boolean dark) {
        return dark ? blend(0xFFFFFFFF, accent, SENT_LINK_LIGHTEN) : accent;
    }

    /** Fill of the reply card above a bubble: the bubble's fill, a little off. */
    static int quoteFill(int bubbleFill, boolean dark) {
        return dark ? blend(0xFFFFFFFF, bubbleFill, 0.07f) : blend(0xFF000000, bubbleFill, 0.045f);
    }

    static final int RECEIVED_LIGHT = 0xFFF0F2F5;
    static final int RECEIVED_DARK = 0xFF303030;
    static final int RECEIVED_AMOLED = 0xFF1C1C1E;

    static int receivedFill(boolean dark, boolean amoled) {
        if (!dark) return RECEIVED_LIGHT;
        return amoled ? RECEIVED_AMOLED : RECEIVED_DARK;
    }

    /** Feedback while the bubble is pressed: a little darker, or lighter on dark fills. */
    static int pressed(int fill, boolean dark) {
        return dark ? blend(0xFFFFFFFF, fill, 0.10f) : blend(0xFF000000, fill, 0.10f);
    }

    /** {@code amount} (0..1) of {@code over} on {@code base}; the result is opaque when {@code base} is. */
    static int blend(int over, int base, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        int a = mix(over >>> 24, base >>> 24, t);
        int r = mix((over >> 16) & 0xFF, (base >> 16) & 0xFF, t);
        int g = mix((over >> 8) & 0xFF, (base >> 8) & 0xFF, t);
        int b = mix(over & 0xFF, base & 0xFF, t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    // ==================== phase 4: header, composer, background ====================

    /** Chat header avatar: Zalo's circle, shown between the back button and the name. */
    static final int HEADER_AVATAR_DP = 32;
    static final int HEADER_AVATAR_START_DP = 4;
    static final int HEADER_AVATAR_END_DP = 10;
    /** Size of the avatar module Zalo's chat info menu builds (scaled down to {@link #HEADER_AVATAR_DP}). */
    static final int AVATAR_SOURCE_DP = 90;
    /** Group conversation ids start with this; their avatar is bound from the group info. */
    static final String GROUP_PREFIX = "group_";
    /** Composer input field: a pill behind the text, as high as the field less this inset at the top and bottom. */
    static final int PILL_RADIUS_DP = 20;
    static final int PILL_INSET_VERTICAL_DP = 6;
    /** Room between the pill's edge and the text, added with spacer drawables (the field has no side padding). */
    static final int PILL_TEXT_INSET_DP = 14;
    /** Light chat background (Q30) when the conversation has no Zalo chat theme. */
    static final int CHAT_BACKGROUND_LIGHT = 0xFFFFFFFF;

    /** The header yields to a Zalo chat theme (gradient header, white title): the conversation has one. */
    static boolean headerYieldsToTheme(boolean themeEnabled, boolean hasTheme) {
        return themeEnabled && hasTheme;
    }

    /** Every conversation gets the header avatar while the option is on. */
    static boolean hasHeaderAvatar(String conversationId, boolean optionOn) {
        return optionOn && conversationId != null && !conversationId.isEmpty();
    }

    static boolean isGroup(String conversationId) {
        return conversationId.startsWith(GROUP_PREFIX);
    }

    static float avatarScale(int targetPx, int sourcePx) {
        return sourcePx <= 0 ? 1f : (float) targetPx / sourcePx;
    }

    /** Corner radius of the input pill: the wanted radius, never more than half the pill's height. */
    static float pillRadius(float pillHeight, float radius) {
        return Math.max(0f, Math.min(radius, pillHeight / 2f));
    }

    /** Vertical inset of the pill inside the field: the wanted inset, but it never swallows the field. */
    static float pillInset(float fieldHeight, float inset) {
        return Math.max(0f, Math.min(inset, fieldHeight / 4f));
    }

    /**
     * Whether a chat background is swapped for white: Light theme only, a plain colour (not a wallpaper or a
     * transition between bitmaps) that equals Zalo's default chat background. A theme's own solid colour stays.
     */
    static boolean swapsBackground(boolean dark, boolean plainColor, int color, int stock) {
        return !dark && plainColor && color == stock;
    }

    /** The header subtitle takes the secondary colour unless it is a chip (typing, status), which has its own. */
    static boolean subtitleNeedsColor(int current, int target, boolean chip) {
        return !chip && current != target;
    }

    /** An icon or button is tinted once per drawable/colour; Zalo's own re-tint is corrected the next time the header is applied. */
    static boolean needsTint(Integer applied, int color) {
        return applied == null || applied != color;
    }

    private static int mix(int over, int base, float t) {
        return Math.round(over * t + base * (1f - t));
    }
}

package app.template.extension.zalo.chat;

import android.content.Context;

import app.template.extension.zalo.settings.NezumiPrefs;

/** Simple on/off chat options read by the chat patches. */
public final class ChatOptions {
    private ChatOptions() { }

    public static boolean isReactionEnabled(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.REACTION, true);
    }

    public static boolean isTypingHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_TYPING, false);
    }

    public static boolean isReadReceiptsHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_READ_RECEIPTS, false);
    }

    public static boolean isMarkAsReadButtonShown(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.SHOW_MARK_AS_READ_BUTTON, true);
    }

    public static boolean isDeliveryReceiptsHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_DELIVERY_RECEIPTS, false);
    }

    /** "Text formatting toolbar": shows the Aa button and sends toolbar styles as rich text. */
    public static boolean isRichTextEnabled(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.RICH_TEXT, true);
    }

    public static boolean isConversationProtectionBypassed(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.BYPASS_CONVERSATION_PROTECTION, true);
    }

    /** "Never collapse": the header buttons always show, without the more button. */
    public static final int HEADER_NEVER_COLLAPSE = 0;

    /** Selectable "Auto-collapse header buttons" delays in milliseconds. */
    public static final int[] HEADER_AUTO_COLLAPSE_CHOICES = { 3000, 5000, 10000, 15000, HEADER_NEVER_COLLAPSE };

    public static final int HEADER_AUTO_COLLAPSE_DEFAULT = 5000;

    /** Delay before the expanded chat header buttons collapse by themselves, in ms; anything but a choice counts as the default. */
    public static long headerAutoCollapseMs(Context context) {
        int ms = NezumiPrefs.integer(context, NezumiPrefs.CHAT_HEADER_AUTO_COLLAPSE_MS, HEADER_AUTO_COLLAPSE_DEFAULT);
        for (int choice : HEADER_AUTO_COLLAPSE_CHOICES) {
            if (choice == ms) return ms;
        }
        return HEADER_AUTO_COLLAPSE_DEFAULT;
    }

    /** Label of an auto-collapse choice: "After 5 seconds" or "Never collapse". */
    public static String headerAutoCollapseLabel(int ms, boolean vietnamese) {
        if (ms == HEADER_NEVER_COLLAPSE) return vietnamese ? "Không thu gọn" : "Never collapse";
        int seconds = ms / 1000;
        return vietnamese ? "Sau " + seconds + " giây" : "After " + seconds + " seconds";
    }
}

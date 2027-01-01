package app.template.extension.zalo.chat;

import android.content.Context;
import android.text.Layout;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Reactions that are a short text. Zalo sends and keeps any string as a reaction, but gives each one the room of a
 * single emoji; the hooks here make room for the text wherever a reaction is drawn.
 *
 * <p>Obfuscated names pinned to 26.12.01: {@code ff4} is the chip under a message, {@code j8l} one reaction drawn in
 * it ({@code a} its paint, {@code c} its width), {@code p9l} the tabs of the reaction details and {@code e9l.f} the
 * notification text.
 */
public final class TextReactions {
    private TextReactions() { }

    private static final String TAG = "TextReactions";
    /** Same as the web script the feature comes from; the server's own limit is unknown. */
    static final int MAX_LENGTH = 15;
    /** Widest text of one reaction in the chip, which can hold three. */
    private static final int CHIP_TEXT_DP = 90;
    /** The chip's room for an emoji, per pixel of text size ({@code ff4.e}). */
    private static final float EMOJI_ROOM = 1.1f;
    /** From this width on, per pixel of text size, it is not a single emoji. */
    private static final float TEXT_WIDTH = 1.6f;

    /** Texts as the chip shows them; measuring is too slow for every bind of a row. */
    private static final LruCache<String, String> CHIP_TEXTS = new LruCache<>(200);
    private static Field paintField;
    private static Field widthField;

    private static Context context() {
        return ZaloEnv.appContext(Patch.CUSTOM_REACTIONS);
    }

    private static boolean off() {
        Context context = context();
        return context == null || !ChatOptions.isReactionEnabled(context);
    }

    private static void failed(String what, Throwable failure) {
        NezumiLog.swallowedOnce(Patch.CUSTOM_REACTIONS, TAG, what + " failed", failure);
    }

    // ==================== what can be sent ====================

    /** One line without spaces around it; empty when there is nothing to send. */
    static String clean(CharSequence raw) {
        return raw == null ? "" : raw.toString().replaceAll("\\s+", " ").trim();
    }

    static boolean tooLong(String text) {
        return text.codePointCount(0, text.length()) > MAX_LENGTH;
    }

    // ==================== the chip under a message ====================

    /** What the chip shows for {@code reaction}: a long text is cut with an ellipsis. */
    public static String chipText(String reaction, int textSize) {
        if (reaction == null || reaction.codePointCount(0, reaction.length()) <= 2) return reaction;
        try {
            if (off()) return reaction;
            String key = textSize + ":" + reaction;
            String shown = CHIP_TEXTS.get(key);
            if (shown == null) {
                shown = shorten(clean(reaction), textSize, ZaloUi.px(context(), CHIP_TEXT_DP));
                CHIP_TEXTS.put(key, shown);
            }
            return shown;
        } catch (Throwable failure) {
            failed("chip text", failure);
            return reaction;
        }
    }

    private static String shorten(String text, int textSize, int room) {
        String shown = text;
        int end = text.length();
        while (end > 0 && width(shown, textSize) > room) {
            end = text.offsetByCodePoints(end, -1);
            shown = text.substring(0, end) + "…";
        }
        return shown;
    }

    private static float width(String reaction, float textSize) {
        TextPaint paint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        return Layout.getDesiredWidth(DefaultReaction.picture(reaction, textSize), paint);
    }

    /** The pixels a reaction {@code width} wide needs beyond the room of an emoji; 0 for an emoji. */
    static int extraRoom(int width, float textSize) {
        return width <= textSize * TEXT_WIDTH ? 0 : width - Math.round(textSize * EMOJI_ROOM);
    }

    private static int extraRoom(List<?> reactions, int count) throws ReflectiveOperationException {
        int extra = 0;
        for (int index = 0; index < count; index++) {
            Object reaction = reactions.get(index);
            if (paintField == null) {
                paintField = reaction.getClass().getField("a");
                widthField = reaction.getClass().getField("c");
            }
            TextPaint paint = (TextPaint) paintField.get(reaction);
            if (paint != null) extra += extraRoom(widthField.getInt(reaction), paint.getTextSize());
        }
        return extra;
    }

    /** The left edge of reaction {@code index} in the chip, moved past the texts before it. */
    public static int chipLeft(List<?> reactions, int index, int left) {
        try {
            return off() ? left : left + extraRoom(reactions, index);
        } catch (Throwable failure) {
            failed("chip position", failure);
            return left;
        }
    }

    /** {@code value}, the width of the chip's number or its left edge, plus the room all its texts need. */
    public static int chipEnd(List<?> reactions, int value) {
        return chipLeft(reactions, reactions.size(), value);
    }

    /** Zalo never sets a colour because emoji have their own, so a text would be black in the dark theme too. */
    public static void tint(TextPaint paint) {
        try {
            if (off()) return;
            Context context = context();
            paint.setColor(ZaloUi.primaryText(context, ZaloUi.isDarkMode(context)));
        } catch (Throwable failure) {
            failed("text colour", failure);
        }
    }

    // ==================== reaction details ====================

    /** The reaction on a tab of the details: a label for a text, else {@code emoji}, Zalo's own view. */
    public static View tab(View emoji, String reaction) {
        try {
            Context context = emoji.getContext();
            float size = ZaloUi.px(context, 14);
            CharSequence picture = DefaultReaction.picture(reaction, size);
            // A code such as ":o" has letters too, but Zalo turns it into a picture.
            boolean drawn = picture instanceof Spanned
                && ((Spanned) picture).getSpans(0, picture.length(), ReplacementSpan.class).length > 0;
            if (off() || width(reaction, size) <= size * TEXT_WIDTH && (drawn || !hasLetter(reaction))) return emoji;
            boolean dark = ZaloUi.isDarkMode(context);
            TextView label = ZaloUi.text(context, "", dark);
            label.setText(picture);
            label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            label.setTextColor(ZaloUi.secondaryText(dark));
            label.setGravity(Gravity.CENTER_VERTICAL);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            label.setMaxWidth(ZaloUi.px(context, 160));
            label.setPadding(0, 0, ZaloUi.px(context, 6), 0);
            return label;
        } catch (Throwable failure) {
            failed("details tab", failure);
            return emoji;
        }
    }

    /** Whether a reaction as narrow as an emoji is a text, such as "ok". */
    static boolean hasLetter(String reaction) {
        return reaction.codePoints().anyMatch(Character::isLetterOrDigit);
    }

    public static int tabWidth(View reaction, int stock) {
        return reaction instanceof TextView ? ViewGroup.LayoutParams.WRAP_CONTENT : stock;
    }

    // ==================== notifications ====================

    /** Whether a notification shows the reaction itself; Zalo puts a heart for anything but an emoji. */
    public static boolean inNotification(boolean stock, String reaction) {
        return stock || !off() && !clean(reaction).isEmpty();
    }
}

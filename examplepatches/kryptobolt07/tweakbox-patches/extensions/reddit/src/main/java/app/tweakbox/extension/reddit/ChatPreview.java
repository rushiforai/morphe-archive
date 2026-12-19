package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;

/** Short words for a chat's last message, and the mark of a deleted account. */
final class ChatPreview {
    /** More than one line can show, however narrow the letters. */
    private static final int LONGEST = 160;

    private ChatPreview() {}

    /** In a direct chat only the user's own messages need a name in front. */
    static String text(Context context, ChatSearchIndex.Message message, boolean group, String me) {
        String prefix = message.isSelf(me) ? context.getString(string(context, "you_prefix"))
                : group ? author(context, message) + ": " : "";
        return prefix + body(context, message);
    }

    private static String body(Context context, ChatSearchIndex.Message message) {
        if (message.isMedia()) {
            return context.getString(string(context, message.isGif() ? "sent_gif"
                    : "sticker".equals(message.media) ? "sent_sticker" : "sent_image"));
        }
        return line(message.body);
    }

    static String line(String body) {
        String start = body.length() > 4 * LONGEST ? body.substring(0, 4 * LONGEST) : body;
        String line = start.trim().replaceAll("\\s+", " ");
        if (line.length() <= LONGEST) return line;
        int end = Character.isLowSurrogate(line.charAt(LONGEST)) ? LONGEST - 1 : LONGEST;
        return line.substring(0, end);
    }

    /** Reddit's placeholder is not a name. */
    static String author(Context context, ChatSearchIndex.Message message) {
        return ChatNames.weak(message.sender) ? context.getString(string(context, "no_username")) : message.sender;
    }

    /** The username stays as it is. A small bin behind it says that the account is gone. */
    static CharSequence name(Context context, String name, boolean gone) {
        if (!gone) return name;
        SpannableStringBuilder out = new SpannableStringBuilder(name).append("  ");
        int start = out.length();
        // A screen reader reads the words that the icon covers.
        out.append(context.getString(string(context, "status_deleted")));
        Drawable bin = bin(context);
        out.setSpan(new ImageSpan(bin, ImageSpan.ALIGN_BASELINE), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }

    private static Drawable bin(Context context) {
        Drawable bin = context.getDrawable(icon(context, "icon_delete")).mutate();
        bin.setTint(color(context, "rdt_meta_text_color"));
        bin.setBounds(0, 0, dp(context, 14), dp(context, 14));
        return bin;
    }
}

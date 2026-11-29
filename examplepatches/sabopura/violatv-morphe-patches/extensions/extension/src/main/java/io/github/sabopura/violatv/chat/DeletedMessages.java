package io.github.sabopura.violatv.chat;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E7. When a moderator deletes a message already on screen, Twitch redraws its line as the name
 * and "<message deleted>": it copies the line up to the end of the name, then appends the placeholder. While
 * the switch is on, the copy takes the whole line and the message is struck through and dimmed instead. A
 * moderator's clear of the whole chat is also kept from emptying it (Twitch is told to clear a user no one is).
 */
public final class DeletedMessages {
    private static final int FEATURE = Features.CHAT_DELETED_MESSAGES;
    static final int DIM = 0x99FFFFFF;
    static final String CLEARED_USER = "target-user-id";
    /** The line being redrawn and where its message starts, between the two hooks (Twitch draws on its main thread). */
    private static SpannedString line;
    private static int body = -1;

    private DeletedMessages() {
    }

    /** Hook (ReplaceCalls of getSpanEnd where a deleted line is redrawn, finding the end of the name): the whole line while on. */
    public static int nameEnd(SpannedString redrawn, Object name) {
        int end = -1;
        boolean read = false;
        try {
            end = redrawn.getSpanEnd(name);
            read = true;
            if (on() && end >= 0) {
                line = redrawn;
                body = Math.min(redrawn.length(), end + (startsWith(redrawn, end, ": ") ? 2 : 0));
                return redrawn.length();
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        line = null;
        return read ? end : redrawn.getSpanEnd(name);
    }

    /** Hook (ReplaceCalls of SpannableStringBuilder.append there): the whole line, struck through, instead of the placeholder. */
    public static SpannableStringBuilder append(SpannableStringBuilder builder, CharSequence text) {
        try {
            SpannedString redrawn = line;
            if (redrawn != null && builder.length() == redrawn.length() && builder.toString().equals(redrawn.toString())) {
                line = null;
                if (body < builder.length()) {
                    builder.setSpan(new StrikethroughSpan(), body, builder.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    builder.setSpan(new ForegroundColorSpan(DIM), body, builder.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                return builder;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return builder.append(text);
    }

    /** Hook (ReplaceCalls of Map.get where a chat clear is read): a user no one is, for a clear of the whole chat. */
    public static Object clearTag(java.util.Map<?, ?> tags, Object key) {
        Object value = null;
        boolean read = false;
        try {
            value = tags.get(key);
            read = true;
            if (CLEARED_USER.equals(key) && (value == null || "".equals(value)) && on()) return "0";
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return read ? value : tags.get(key);
    }

    static boolean startsWith(CharSequence text, int at, String part) {
        return at + part.length() <= text.length() && text.subSequence(at, at + part.length()).toString().equals(part);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}

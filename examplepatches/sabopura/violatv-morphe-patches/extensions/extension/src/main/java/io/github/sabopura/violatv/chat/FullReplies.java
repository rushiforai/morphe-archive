package io.github.sabopura.violatv.chat;

import android.text.TextUtils;
import android.widget.TextView;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature chat.full_replies. Above a reply, Twitch's regular chat row shows "Replying to @name: the message",
 * cut to one line with "…" until the row is tapped, when it lets it run to all its lines. That line is the only
 * one the row's bind cuts: it sets the lines and the cutting of the reply's line only. While the switch is on,
 * the line keeps all its lines, as when tapped.
 */
public final class FullReplies {
    private static final int FEATURE = Features.CHAT_FULL_REPLIES;

    private FullReplies() {
    }

    /** Hook (ReplaceCalls of TextView.setMaxLines where the row is bound): all lines while on. */
    public static void lines(TextView line, int lines) {
        int shown = lines;
        try {
            if (on()) shown = Integer.MAX_VALUE;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        line.setMaxLines(shown);
    }

    /** Hook (ReplaceCalls of TextView.setEllipsize where the row is bound): no cutting while on. */
    public static void cut(TextView line, TextUtils.TruncateAt where) {
        TextUtils.TruncateAt shown = where;
        try {
            if (on()) shown = null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        line.setEllipsize(shown);
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}

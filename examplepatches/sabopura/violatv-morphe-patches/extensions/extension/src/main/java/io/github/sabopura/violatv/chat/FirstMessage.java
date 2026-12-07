package io.github.sabopura.violatv.chat;

import android.view.View;

import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E8. Twitch's chat server marks a viewer's first message in a channel with the tag
 * "first-msg=1", which Twitch keeps with the message's other tags but doesn't show. While the switch is
 * on, such a message's row turns faintly green when it is bound (see RowPaint).
 */
public final class FirstMessage {
    private static final int FEATURE = Features.CHAT_FIRST_MESSAGE;
    static final String TAG = "first-msg";

    private FirstMessage() {
    }

    /**
     * Hook (ReplaceCalls of the rows' shared bind in the regular row's bind): binds, once, then paints a first
     * message. An error of Twitch's bind goes on to Twitch as it would without ViolaTV; one of the paint stops the
     * feature.
     */
    public static void bind(Object holder, Object item, boolean selected) {
        boolean bound = false;
        try {
            rowBind(holder, item, selected);
            bound = true;
            View row = itemView(holder);
            if (row != null) RowPaint.first(row, on() && first(item));
        } catch (Throwable error) {
            if (!bound) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    /** Whether the live message behind a row [item] is its sender's first in the channel. */
    static boolean first(Object item) {
        Map<?, ?> tags;
        try {
            tags = tagsOf(messageOf(makerOf(item)));
        } catch (ClassCastException notALiveMessage) {
            return false;
        }
        return tags != null && "1".equals(tags.get(TAG));
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the rows' shared bind. */
    static void rowBind(Object holder, Object item, boolean selected) {
    }

    /** A bridge: the patch fills this with a read of a row holder's view. */
    static View itemView(Object holder) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a row item's maker of its text (a lambda over the live message). */
    static Object makerOf(Object item) {
        return null;
    }

    /** A bridge: the patch fills this with a read of that lambda's live message (a cast that fails for other lambdas). */
    static Object messageOf(Object maker) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's tags. */
    static Map<?, ?> tagsOf(Object message) {
        return null;
    }
}

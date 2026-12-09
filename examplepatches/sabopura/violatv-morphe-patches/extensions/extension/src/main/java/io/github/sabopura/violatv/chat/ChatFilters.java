package io.github.sabopura.violatv.chat;

import android.text.SpannedString;
import android.view.View;
import android.widget.TextView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E3, and E12 for videos. Each live chat message is made into a row of the chat list, and the
 * chat adds its new rows to the list in batches, or one at a time; a video's chat replay reads its
 * comments a page at a time. While the switch is on, a message whose text holds a word of the hidden words,
 * or whose sender is one of the hidden people, is left out of the list; one with a highlight word or from
 * a highlighted person is tinted when its row is shown. A message's text is read from its tokens as Twitch
 * prints them, and matched without letter case or full width.
 */
public final class ChatFilters {
    private static final int FEATURE = Features.CHAT_FILTERS;
    static final String HIDE = "hide";
    static final String HIGHLIGHT = "highlight";
    private static final int REMEMBERED = 4000;
    /** What was decided for each recent message, by its ID. */
    private static final Map<String, String> DECIDED = Collections.synchronizedMap(new LinkedHashMap<String, String>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > REMEMBERED;
        }
    });
    /** What was decided for each chat replay row, by the text it shows. */
    private static final Map<Object, String> REPLAY_TEXTS = Collections.synchronizedMap(new WeakHashMap<>());
    /** Whether the chat replay row being bound is highlighted (rows are bound one at a time, on the main thread). */
    private static boolean bound;
    /** Classes added to a chat replay's lists that are not comments. */
    private static final Map<Class<?>, Boolean> NOT_COMMENTS = Collections.synchronizedMap(new WeakHashMap<>());
    /** Classes added to the chat's lists that are not rows. */
    private static final Map<Class<?>, Boolean> NOT_ROWS = Collections.synchronizedMap(new WeakHashMap<>());

    private ChatFilters() {
    }

    /**
     * Hook (SkipIf at the entry of the making of a chat row from a message, which never skips): decides, and hears the
     * message's time ([SentClock]). The same hook serves chat.layers, which guards itself.
     */
    public static boolean message(Object message) {
        try {
            String id = on() ? messageId(message) : null;
            if (id != null) {
                String verdict = verdict(message);
                if (verdict == null) DECIDED.remove(id);
                else DECIDED.put(id, verdict);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        try {
            // Twitch's clock is learned from each live message as it comes, for the features that tell live from
            // history; its failure stops the learning alone, never the filters (QA 1.1.0, Q13d).
            if (SentClock.learns()) SentClock.heard(tagsOf(message));
        } catch (Throwable error) {
            SentClock.failed(error);
        }
        try {
            Layers.message(message);
        } catch (Throwable error) {
            // Layers guards itself; this catches what fails before its code runs (its class failing to load).
            Guard.failed(Features.CHAT_LAYERS, error);
        }
        return false;
    }

    /** What the lists make of [message]: hide, highlight, or null. */
    static String verdict(Object message) {
        Object sender = sender(message);
        return verdict(sender == null ? null : username(sender), sender == null ? null : displayName(sender), ChatText.matched(tokens(message)));
    }

    /** What the lists make of a message from [user] (shown as [name]) that reads [text]. */
    static String verdict(String user, String name, String text) {
        String plain = plain(text == null ? "" : text);
        if (isOneOf(Features.LIST_CHAT_FILTERS_HIDDEN_USERS, user, name) || holds(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, plain)) return HIDE;
        if (isOneOf(Features.LIST_CHAT_FILTERS_HIGHLIGHT_USERS, user, name) || holds(Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS, plain)) return HIGHLIGHT;
        return null;
    }

    /** Hook (ReplaceCalls of ArrayList.add where a page of a video's chat replay is read): leaves hidden comments out. */
    public static boolean addComment(ArrayList<Object> list, Object item) {
        boolean hide = false;
        try {
            hide = on() && HIDE.equals(commentVerdict(item));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return !hide && list.add(item);
    }

    /**
     * Hook (ReplaceCalls of the making of a chat replay comment's text): makes it once, and notes the comment's
     * verdict by that text. An error of Twitch's making goes on to Twitch as it would without ViolaTV; one of the
     * noting stops the feature.
     */
    public static SpannedString commentSpans(Object maker, Object comment) {
        SpannedString text = null;
        boolean made = false;
        try {
            text = spansOf(maker, comment);
            made = true;
            if (on() && text != null) {
                String verdict = commentVerdict(comment);
                if (verdict == null) REPLAY_TEXTS.remove(text);
                else REPLAY_TEXTS.put(text, verdict);
            }
        } catch (Throwable error) {
            if (!made) throw error;
            Guard.failed(FEATURE, error);
        }
        return text;
    }

    /** Hook (ReplaceCalls of TextView.setText where a chat replay row is bound): notes whether the row is highlighted. */
    public static void commentText(TextView view, CharSequence text) {
        boolean highlight = false;
        try {
            highlight = on() && HIGHLIGHT.equals(REPLAY_TEXTS.get(text));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        bound = highlight;
        view.setText(text);
    }

    /** Hook (ReplaceCalls of View.setBackgroundColor where a chat replay row is bound): the color, highlighted or not. */
    public static void commentBackground(View row, int color) {
        boolean painted = false;
        try {
            RowPaint.twitchColor(row, color, bound);
            painted = true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!painted) row.setBackgroundColor(color);
    }

    /** What the lists make of [item], when it is a comment of a video's chat replay. */
    static String commentVerdict(Object item) {
        if (item == null || NOT_COMMENTS.containsKey(item.getClass())) return null;
        try {
            Object commenter = commenter(item);
            Object message = commentMessage(item);
            return verdict(commenter == null ? null : commenterName(commenter), commenter == null ? null : commenterDisplayName(commenter),
                    message == null ? null : commentBody(message));
        } catch (ClassCastException notAComment) {
            NOT_COMMENTS.put(item.getClass(), Boolean.TRUE);
            return null;
        }
    }

    /** Whether [text] (already plain) holds a word of [list]. */
    static boolean holds(int list, String text) {
        for (String word : Settings.words(list)) {
            if (text.contains(plain(word))) return true;
        }
        return false;
    }

    /** Whether [user] or [name] is a person of [list]; a leading @ in the list is fine. */
    static boolean isOneOf(int list, String user, String name) {
        for (String person : Settings.words(list)) {
            String wanted = plain(person);
            if (wanted.startsWith("@")) wanted = wanted.substring(1);
            if (wanted.equals(plain(user)) || wanted.equals(plain(name))) return true;
        }
        return false;
    }

    /**
     * [text] as matched: full-width letters and digits as their plain forms (NFKC, as a Japanese keyboard
     * types "ｗ" for "w") and without letter case; null stays null.
     */
    static String plain(String text) {
        return text == null ? null : Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
    }

    /**
     * Hook (ReplaceCalls of ArrayList.add where the chat adds its new rows, the batch of history): leaves hidden
     * messages out; chat.layers lets the history be (it guards itself).
     */
    public static boolean add(ArrayList<Object> list, Object item) {
        boolean leave = false;
        try {
            leave = on() && HIDE.equals(decision(item));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return !leave && !counted(item, false) && list.add(item);
    }

    /**
     * Hook (ReplaceCalls of listOf where the chat hands over a single new row, a live message): an empty list for a
     * hidden message or one chat.layers counts (a hidden one it doesn't see).
     */
    public static List<Object> single(Object item) {
        boolean leave = false;
        try {
            leave = on() && HIDE.equals(decision(item));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return leave || counted(item, true) ? new ArrayList<>() : listOf(item);
    }

    /**
     * Whether chat.layers counts the row [item] ([live], or of the history) instead of adding it; a failure of it (its
     * class failing to load) stops it alone.
     */
    private static boolean counted(Object item, boolean live) {
        try {
            return Layers.folds(item, live);
        } catch (Throwable error) {
            Guard.failed(Features.CHAT_LAYERS, error);
            return false;
        }
    }

    /** Hook (SkipIf at the entry of a chat row's bind, which never skips): tints a highlighted message. */
    public static boolean bind(Object holder, Object row) {
        try {
            RowPaint.highlight(itemView(holder), on() && HIGHLIGHT.equals(decision(row)));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** What was decided for the message of [item], when it is a chat row. */
    static String decision(Object item) {
        String id = idOfRow(item);
        return id == null ? null : DECIDED.get(id);
    }

    /** The message ID of [item], when it is a chat row; null for other items. */
    static String idOfRow(Object item) {
        if (item == null || NOT_ROWS.containsKey(item.getClass())) return null;
        try {
            return rowId(item);
        } catch (ClassCastException notARow) {
            NOT_ROWS.put(item.getClass(), Boolean.TRUE);
            return null;
        }
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a live message's tags. */
    static Map<?, ?> tagsOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a message's ID. */
    static String messageId(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a message's sender. */
    static Object sender(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a message's tokens. */
    static List<?> tokens(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's user name. */
    static String username(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's display name. */
    static String displayName(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a chat row's message ID (a cast that fails for other items). */
    static String rowId(Object row) {
        return null;
    }

    /** A bridge: the patch fills this with Kotlin's listOf of one item. */
    static List<Object> listOf(Object item) {
        return null;
    }

    /** A bridge: the patch fills this with the making of a chat replay comment's text. */
    static SpannedString spansOf(Object maker, Object comment) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a replay comment's commenter (a cast that fails for other items). */
    static Object commenter(Object comment) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a replay comment's message. */
    static Object commentMessage(Object comment) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a replay message's body. */
    static String commentBody(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a commenter's user name. */
    static String commenterName(Object commenter) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a commenter's display name. */
    static String commenterDisplayName(Object commenter) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a row holder's view. */
    static View itemView(Object holder) {
        return null;
    }
}

package io.github.sabopura.violatv.chat;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature chat.streamer_notes. Each new live message reaches the chat list as a row the chat hands to its list's
 * adapter. While the switch is on, the streamer's messages (and, if checked, the moderators', bots left out) are
 * kept, newest first, in a thin bar over the top of the live chat, so they stay after the chat moves on. A reply
 * carries the message it answers in its tags, and the bar shows that too. Tapping the bar opens the last ones in
 * full; its cross empties it until the next one comes. The notes belong to one channel (the messages' "room-id"),
 * and a message from another empties them. In a shared chat, the messages of the other channels in it (their
 * "source-room-id") are not kept, and the streamer is the one whose "user-id" is the channel's, not any
 * broadcaster there.
 *
 * <p>Twitch's chat scrolls back to its newest message whenever the list moves without a finger on it, so the bar
 * shows a message in full rather than scrolling the chat to it. Twitch makes the live chat's list once per chat;
 * the bar is added over it (in the list's FrameLayout) only once there is something to show. Once the switch is off
 * (or the feature stopped), the notes go and the bar hides before the next frame, though the chat is quiet, so it
 * does not come back with old notes when switched on again. Everything runs on the main thread, where Twitch binds
 * and adds its rows.
 */
public final class StreamerNotes {
    private static final int FEATURE = Features.CHAT_STREAMER_NOTES;
    /** How many notes are kept, and how many the open bar shows. */
    static final int KEPT = 20, SHOWN = 5;
    static final int STREAMER = 0xFFE91916, MODERATOR = 0xFF00AD03;
    /** The bar's colours: its text and its card, on a dark screen and a light one. */
    static final int LIGHT_TEXT = 0xFFEFEFF1, DARK_TEXT = 0xFF0E0E10, DARK_CARD = 0xFF1F1F23, LIGHT_CARD = 0xFFFFFFFF;
    /** Moderators that are bots: their messages are commands' answers and timers, not the channel talking. */
    static final Set<String> BOTS = new HashSet<>(Arrays.asList("nightbot", "streamelements", "moobot", "fossabot", "streamlabs",
            "wizebot", "sery_bot", "soundalerts", "botisimo", "deepbot", "coebot", "vivbot", "phantombot", "ankhbot", "pretzelrocks",
            "kofistreambot", "commanderroot", "stay_hydrated_bot", "creatisbot", "blerp", "tangiabot", "own3d", "lumiastream"));

    /** One kept message. */
    static final class Note {
        final String id;
        final String name;
        final boolean streamer;
        final String text;
        /** The message it answers, as "name: text", or null when it is no reply. */
        final String answers;
        /** When it was sent, by Twitch's clock ("tmi-sent-ts"); -1 when unknown. */
        long sent = -1;

        Note(String id, String name, boolean streamer, String text, String answers) {
            this.id = id;
            this.name = name;
            this.streamer = streamer;
            this.text = text;
            this.answers = answers;
        }
    }

    /** The notes, newest first, and the channel they belong to. */
    static final List<Note> NOTES = new ArrayList<>();
    static String room;
    /** Whether the bars show the last notes in full. */
    static boolean open;
    /**
     * The live chat lists Twitch made. A list's bar is found among its FrameLayout's children (its view holds it), so
     * nothing here keeps a list, its bar or its screen alive.
     */
    static final Map<View, Boolean> LISTS = new WeakHashMap<>();

    private StreamerNotes() {
    }

    /**
     * Hook (ReplaceCalls of the touch listener the live chat's view gives its list): sets it, once, and notes the
     * list. An error of the setting goes on to Twitch as it would without ViolaTV; one of the noting stops the feature.
     */
    public static void list(Object list, View.OnTouchListener listener) {
        boolean set = false;
        try {
            ((View) list).setOnTouchListener(listener);
            set = true;
            LISTS.put((View) list, Boolean.TRUE);
        } catch (Throwable error) {
            if (!set) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Hook (ReplaceCalls of the chat adapter's adding of new rows, where a live message is added): adds, once, then
     * notes. An error of Twitch's adding goes on to Twitch as it would without ViolaTV; one of the noting stops the
     * feature.
     */
    public static void rows(Object adapter, List<?> rows) {
        boolean added = false;
        try {
            add(adapter, rows);
            added = true;
            // The same hook serves chat.search, which guards itself.
            ChatSearch.rows(rows);
            boolean changed = false;
            if (on()) {
                for (Object row : rows) changed |= note(message(row));
            } else if (!NOTES.isEmpty()) {
                NOTES.clear();
                changed = true;
            }
            if (changed) show();
        } catch (Throwable error) {
            if (!added) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    /** The live message behind a row, or null for a row of another kind. */
    static Object message(Object row) {
        try {
            return messageOf(makerOf(row));
        } catch (ClassCastException notALiveMessage) {
            return null;
        }
    }

    /** Keeps [message] (null for a row of another kind) when it is the streamer's or a moderator's; whether the notes changed. */
    static boolean note(Object message) {
        if (message == null) return false;
        Map<?, ?> tags = tagsOf(message);
        if (tags == null) return false;
        boolean changed = false;
        String channel = tag(tags, "room-id");
        if (channel != null && !channel.equals(room)) {
            changed = !NOTES.isEmpty();
            NOTES.clear();
            room = channel;
        }
        String source = tag(tags, "source-room-id");
        if (source != null && !source.equals(channel)) return changed;
        String badges = tag(tags, "badges");
        String user = tag(tags, "user-id");
        boolean streamer = channel != null && user != null ? channel.equals(user)
                : badges != null && (badges.startsWith("broadcaster/") || badges.contains(",broadcaster/"));
        Object sender = senderOf(message);
        String login = sender == null ? null : usernameOf(sender);
        boolean moderator = !streamer && Settings.checked(Features.CHECK_CHAT_STREAMER_NOTES_MODERATORS)
                && ("1".equals(tag(tags, "mod")) || (badges != null && (badges.startsWith("moderator/") || badges.contains(",moderator/"))))
                && (login == null || !BOTS.contains(login.toLowerCase(Locale.ROOT)));
        String id = idOf(message);
        if (!(streamer || moderator) || id == null) return changed;
        for (Note note : NOTES) {
            if (note.id.equals(id)) return changed;
        }
        String name = sender == null ? null : displayNameOf(sender);
        if (name == null || name.isEmpty()) name = login == null ? "" : login;
        String parent = tag(tags, "reply-parent-msg-body");
        String parentName = tag(tags, "reply-parent-display-name");
        String answers = parent == null ? null : (parentName == null ? "" : parentName + ": ") + cut(parent);
        Note made = new Note(id, name, streamer, cut(ChatText.of(tokensOf(message))), answers);
        made.sent = SentClock.sent(tags);
        // Newest first by when it was sent: a reply thread's screen hands over its old replies as it opens, and an
        // old one is no new note (QA 1.1.0, Q6-R2-06).
        int at = 0;
        if (made.sent >= 0) while (at < NOTES.size() && NOTES.get(at).sent > made.sent) at++;
        if (at >= KEPT) return changed;
        NOTES.add(at, made);
        while (NOTES.size() > KEPT) NOTES.remove(NOTES.size() - 1);
        return true;
    }

    /** A tag's value, or null when it is missing or empty. */
    private static String tag(Map<?, ?> tags, String name) {
        Object value = tags.get(name);
        return value == null || String.valueOf(value).isEmpty() ? null : String.valueOf(value);
    }

    private static String cut(String text) {
        return ChatText.cut(text, ChatText.LONGEST);
    }

    /** Shows the notes on each live chat list on screen, adding its bar the first time; hides the bars when there are none. */
    static void show() {
        for (View list : new ArrayList<>(LISTS.keySet())) {
            if (!(list.getParent() instanceof FrameLayout)) continue;
            FrameLayout frame = (FrameLayout) list.getParent();
            Bar bar = null;
            for (int i = 0; i < frame.getChildCount(); i++) {
                if (frame.getChildAt(i) instanceof Bar.Card) bar = ((Bar.Card) frame.getChildAt(i)).bar;
            }
            if (bar == null && !NOTES.isEmpty() && list.isAttachedToWindow()) {
                bar = new Bar(list.getContext());
                frame.addView(bar.root, bar.place());
            }
            if (bar != null) bar.render();
        }
    }

    /** Before a frame of a screen with a bar: switched off (or stopped), the notes go and the bars hide. */
    static void follow() {
        if (on() || (NOTES.isEmpty() && !open)) return;
        NOTES.clear();
        open = false;
        show();
    }

    /** Opens or closes the bars. */
    static void toggle() {
        open = !open;
        show();
    }

    /** Empties the notes and so hides the bars, until the next note comes. */
    static void close() {
        NOTES.clear();
        open = false;
        show();
    }

    /** [note] as a line: a dot of its sender's role, the name in bold and the text; the message it answers above, dim, when open. */
    static CharSequence line(Note note, boolean full, int text, int dim) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        if (full && note.answers != null) {
            out.append("↪ ").append(note.answers).append('\n');
            out.setSpan(new ForegroundColorSpan(dim), 0, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        int start = out.length();
        out.append("● ");
        out.setSpan(new ForegroundColorSpan(note.streamer ? STREAMER : MODERATOR), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        start = out.length();
        out.append(note.name);
        if (!full && note.answers != null) out.append(" ↪");
        out.append(": ");
        out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        start = out.length();
        out.append(note.text);
        out.setSpan(new ForegroundColorSpan(text), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the chat adapter's adding of new rows. */
    static void add(Object adapter, List<?> rows) {
    }

    /** A bridge: the patch fills this with a read of a row item's maker of its text (a lambda over the live message). */
    static Object makerOf(Object row) {
        return null;
    }

    /** A bridge: the patch fills this with a read of that lambda's live message (a cast that fails for other lambdas). */
    static Object messageOf(Object maker) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's ID. */
    static String idOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's tags. */
    static Map<?, ?> tagsOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's sender. */
    static Object senderOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's tokens. */
    static List<?> tokensOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's user name. */
    static String usernameOf(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's display name. */
    static String displayNameOf(Object sender) {
        return null;
    }

    /**
     * The bar over one list: a rounded card at the top with the newest note on one line, how many there are with an
     * arrow that opens or closes it, and a cross; open, that line shows the newest in full and the ones before it
     * follow, [SHOWN] in all.
     */
    static final class Bar {
        /** The bar's own view, which holds the bar, and follows the switch before each frame while on screen. */
        static final class Card extends LinearLayout {
            final Bar bar;
            private final ViewTreeObserver.OnPreDrawListener follow = () -> {
                click(StreamerNotes::follow);
                return true;
            };

            Card(Context context, Bar bar) {
                super(context);
                this.bar = bar;
            }

            @Override
            protected void onAttachedToWindow() {
                super.onAttachedToWindow();
                click(() -> getViewTreeObserver().addOnPreDrawListener(follow));
            }

            @Override
            protected void onDetachedFromWindow() {
                click(() -> getViewTreeObserver().removeOnPreDrawListener(follow));
                super.onDetachedFromWindow();
            }
        }

        final Card root;
        final TextView newest;
        final TextView count;
        final LinearLayout all;
        private final Context context;
        private final int text, dim;

        Bar(Context context) {
            this.context = context;
            boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            text = dark ? LIGHT_TEXT : DARK_TEXT;
            dim = dark ? 0xFFADADB8 : 0xFF53535F;
            root = new Card(context, this);
            root.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable card = new GradientDrawable();
            card.setColor(dark ? DARK_CARD : LIGHT_CARD);
            card.setCornerRadius(dp(context, 8));
            card.setStroke(Math.max(1, dp(context, 1) / 2), dark ? 0x33FFFFFF : 0x1F000000);
            root.setBackground(card);
            root.setElevation(dp(context, 2));
            root.setClickable(true);
            LinearLayout head = new LinearLayout(context);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.setMinimumHeight(dp(context, 48));
            head.setPadding(dp(context, 10), 0, 0, 0);
            newest = label(context, 13);
            newest.setSingleLine(true);
            newest.setEllipsize(TextUtils.TruncateAt.END);
            newest.setPadding(0, dp(context, 6), 0, dp(context, 6));
            head.addView(newest, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            count = label(context, 12);
            count.setTextColor(dim);
            count.setPadding(dp(context, 6), 0, dp(context, 2), 0);
            head.addView(count, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView cross = label(context, 15);
            cross.setText("✕");
            cross.setTextColor(dim);
            cross.setGravity(Gravity.CENTER);
            cross.setContentDescription(context.getString(android.R.string.cancel));
            cross.setOnClickListener(view -> click(StreamerNotes::close));
            head.addView(cross, new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
            head.setOnClickListener(view -> click(StreamerNotes::toggle));
            root.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            all = new LinearLayout(context);
            all.setOrientation(LinearLayout.VERTICAL);
            all.setPadding(dp(context, 10), 0, dp(context, 10), dp(context, 8));
            root.addView(all, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        /** Where the bar sits in the list's FrameLayout: across its top, 6dp in from the edges. */
        FrameLayout.LayoutParams place() {
            FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
            int side = dp(context, 6);
            place.setMargins(side, side, side, 0);
            return place;
        }

        /** Shows the notes now: none hides the bar; open, the last ones in full. */
        void render() {
            if (!on() || NOTES.isEmpty()) {
                root.setVisibility(View.GONE);
                return;
            }
            root.setVisibility(View.VISIBLE);
            // Open, the newest is shown in full where it was, and the ones before it under it.
            newest.setSingleLine(!open);
            newest.setText(line(NOTES.get(0), open, text, dim));
            count.setText((NOTES.size() > 1 ? NOTES.size() + " " : "") + (open ? "▴" : "▾"));
            all.removeAllViews();
            all.setVisibility(open ? View.VISIBLE : View.GONE);
            if (!open) return;
            for (int i = 1; i < Math.min(SHOWN, NOTES.size()); i++) {
                TextView note = label(context, 13);
                note.setText(line(NOTES.get(i), true, text, dim));
                note.setPadding(0, dp(context, 4), 0, dp(context, 4));
                all.addView(note, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        }

        private TextView label(Context context, int sp) {
            TextView label = new TextView(context);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            label.setTextColor(text);
            return label;
        }

        static void click(Runnable action) {
            try {
                action.run();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        private static int dp(Context context, float dp) {
            return Math.round(dp * context.getResources().getDisplayMetrics().density);
        }
    }
}

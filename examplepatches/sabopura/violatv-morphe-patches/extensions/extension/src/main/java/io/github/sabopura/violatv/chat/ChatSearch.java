package io.github.sabopura.violatv.chat;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import io.github.sabopura.violatv.appearance.PlayerStyle;
import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.emotes.Emotes;

/**
 * Feature chat.search. Twitch has no search of the chat, and only moderators see a person's messages (the mod logs of
 * the viewer card). While the switch is on, each live message the chat adds to its list (through
 * chat.streamer_notes' hook of the chat adapter's adding) is kept as text, the newest [KEPT], for the channel it was
 * sent in (its "room-id"): another channel's message empties them. When Twitch binds a row on screen (through
 * chat.message_menu), its styled text, badges, emotes, reply header and chat styling are snapshotted as detached data
 * (no views, drawables or Twitch callbacks kept) so search results match the live stream's chat. The menu of a
 * long-pressed message offers to search them, or to list that person's alone (with long names shortened so the action
 * stays readable): a window with a search field and the matching messages, newest first, [SHOWN] at most. Every word
 * typed must be in the message or its sender's name; a tap on a message lists its sender's. Nothing is fetched by
 * ViolaTV, and off, the messages are forgotten. A message a moderator deleted leaves them when its row shows
 * "<message deleted>" (chat.message_menu tells).
 */
public final class ChatSearch {
    private static final int FEATURE = Features.CHAT_SEARCH;
    static final int KEPT = 500, SHOWN = 100;
    /** Maximum display width units (ASCII = 1, wide/CJK = 2) for a username in the popup menu before shortening. */
    static final int NAME_LIMIT = 12, NAME_CUT = 10;
    static final int LIGHT_TEXT = 0xFFEFEFF1, DARK_TEXT = 0xFF0E0E10, DARK_CARD = 0xFF1F1F23, LIGHT_CARD = 0xFFFFFFFF;
    static final int DARK_CHAT = 0xFF0E0E10, LIGHT_CHAT = 0xFFFFFFFF;

    /** The live chat's visual style, snapshotted from bound rows as plain values (no View or Context kept). */
    static final class Style {
        final float textSizePx;
        final Typeface typeface;
        final int textColor;
        final float lineExtra;
        final float lineMult;
        final int padLeft, padTop, padRight, padBottom;
        final int bgColor;

        Style(float textSizePx, Typeface typeface, int textColor, float lineExtra, float lineMult,
              int padLeft, int padTop, int padRight, int padBottom, int bgColor) {
            this.textSizePx = textSizePx;
            this.typeface = typeface;
            this.textColor = textColor;
            this.lineExtra = lineExtra;
            this.lineMult = lineMult;
            this.padLeft = padLeft;
            this.padTop = padTop;
            this.padRight = padRight;
            this.padBottom = padBottom;
            this.bgColor = bgColor;
        }
    }

    /** One visual text span captured from a live chat row. */
    static final class Span {
        static final int COLOR = 1, BG = 2, STYLE = 3, SIZE = 4, STRIKE = 5, UNDERLINE = 6;
        final int start, end, flags, kind, value;
        final float scale;

        Span(int start, int end, int flags, int kind, int value, float scale) {
            this.start = start;
            this.end = end;
            this.flags = flags;
            this.kind = kind;
            this.value = value;
            this.scale = scale;
        }

        Object build() {
            switch (kind) {
                case COLOR: return new ForegroundColorSpan(value);
                case BG: return new BackgroundColorSpan(value);
                case STYLE: return new StyleSpan(value);
                case SIZE: return new RelativeSizeSpan(scale);
                case STRIKE: return new StrikethroughSpan();
                default: return new UnderlineSpan();
            }
        }
    }

    /** One Twitch badge or emote image span captured as detached values so it can be reloaded into a fresh drawable. */
    static final class TwitchImage {
        final int start, end, flags;
        final String url;
        final Object kind;
        final boolean landscape;
        final int width, height;

        TwitchImage(int start, int end, int flags, String url, Object kind, boolean landscape, int width, int height) {
            this.start = start;
            this.end = end;
            this.flags = flags;
            this.url = url;
            this.kind = kind;
            this.landscape = landscape;
            this.width = width;
            this.height = height;
        }
    }

    /** A bound live chat row's rendered content, detached from Twitch's views and drawables. */
    static final class Snapshot {
        final String plain;
        final List<Span> spans;
        final List<TwitchImage> images;
        final String header;
        final int headerColor;
        final float headerSizePx;

        Snapshot(String plain, List<Span> spans, List<TwitchImage> images, String header, int headerColor, float headerSizePx) {
            this.plain = plain;
            this.spans = spans;
            this.images = images;
            this.header = header;
            this.headerColor = headerColor;
            this.headerSizePx = headerSizePx;
        }
    }

    /** The messages kept, oldest first, their IDs, and their bound snapshots. */
    static final ArrayDeque<MessageMenu.Seen> KEPT_MESSAGES = new ArrayDeque<>();
    static final Set<String> IDS = new HashSet<>();
    static final Map<String, Snapshot> SNAPSHOTS = new HashMap<>();
    static Style style;
    static String room;
    /** Makes the search's window (tests hand in their own). */
    static java.util.function.Function<Context, Dialog> dialogs = Dialog::new;

    private ChatSearch() {
    }

    /** Shared hook (chat.streamer_notes' hook, after the chat adapter added [rows]): keeps their messages. On the main thread. */
    public static void rows(List<?> rows) {
        try {
            if (!MessageMenu.applied(FEATURE)) return;
            if (!on()) {
                forget();
                return;
            }
            for (Object row : rows) {
                Object message = MessageMenu.message(row);
                if (message != null) keep(MessageMenu.seen(message));
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Keeps [seen], once; one from another channel empties the others first. */
    static void keep(MessageMenu.Seen seen) {
        if (seen.room != null && !seen.room.equals(room)) {
            forget();
            room = seen.room;
        }
        if (seen.id != null && !IDS.add(seen.id)) return;
        KEPT_MESSAGES.addLast(seen);
        while (KEPT_MESSAGES.size() > KEPT) {
            MessageMenu.Seen oldest = KEPT_MESSAGES.pollFirst();
            if (oldest.id != null) {
                IDS.remove(oldest.id);
                SNAPSHOTS.remove(oldest.id);
            }
        }
    }

    /**
     * Shared hook (chat.message_menu, after Twitch bound [row]): captures the live chat's visual style and [seen]'s
     * rendered spans, badges, emotes and reply header so search results match the live chat.
     */
    static void bound(View row, MessageMenu.Seen seen) {
        try {
            if (!on() || seen == null || seen.hidden) return;
            View found = row.findViewById(messageText());
            if (!(found instanceof TextView)) return;
            TextView view = (TextView) found;
            style = styleOf(row, view);
            if (seen.id != null && IDS.contains(seen.id)) {
                Snapshot snap = snapshot(row, view);
                if (snap != null) SNAPSHOTS.put(seen.id, snap);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Shared hook (chat.message_menu, when a row shows [seen] deleted, its text hidden): lets that message go. */
    static void deleted(MessageMenu.Seen seen) {
        try {
            if (seen.id == null || !IDS.remove(seen.id)) return;
            SNAPSHOTS.remove(seen.id);
            KEPT_MESSAGES.removeIf(kept -> seen.id.equals(kept.id));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static void forget() {
        KEPT_MESSAGES.clear();
        IDS.clear();
        SNAPSHOTS.clear();
        style = null;
        room = null;
    }

    /** The menu's rows for [seen]: search the chat, and that person's messages; none while off. */
    static List<MessageMenu.Row> rows(MessageMenu.Seen seen, Context context) {
        if (!on()) return new ArrayList<>();
        boolean japanese = Translate.japanese();
        List<MessageMenu.Row> rows = new ArrayList<>();
        rows.add(new MessageMenu.Row(FEATURE, japanese ? "チャットを探す" : "Search the chat", searchIcon(), () -> open(context, null, null)));
        if (!seen.login.isEmpty()) {
            rows.add(new MessageMenu.Row(FEATURE, personLabel(seen.name, japanese), personIcon(),
                    () -> open(context, seen.login, seen.name)));
        }
        return rows;
    }

    /** The popup menu label for [name]'s messages, shortening long names so the action text is never truncated away. */
    static String personLabel(String name, boolean japanese) {
        String shown = shortName(name);
        return japanese ? shown + " の発言" : "Messages from " + shown;
    }

    /** [name] shortened to [NAME_CUT] display-width units + "…" when wider than [NAME_LIMIT]; never splits a code point. */
    static String shortName(String name) {
        int total = 0;
        for (int i = 0; i < name.length(); ) {
            int cp = name.codePointAt(i);
            total += cp >= 0x1100 ? 2 : 1;
            i += Character.charCount(cp);
        }
        if (total <= NAME_LIMIT) return name;
        int width = 0, cut = 0;
        while (cut < name.length()) {
            int cp = name.codePointAt(cut);
            int w = cp >= 0x1100 ? 2 : 1;
            if (width + w > NAME_CUT) break;
            width += w;
            cut += Character.charCount(cp);
        }
        return name.substring(0, cut).trim() + "…";
    }

    /** Captures the live chat's typography, row padding and chat background color from a bound row. */
    static Style styleOf(View row, TextView view) {
        return new Style(
                view.getTextSize(), view.getTypeface(), view.getCurrentTextColor(),
                view.getLineSpacingExtra(), view.getLineSpacingMultiplier() > 0 ? view.getLineSpacingMultiplier() : 1f,
                row.getPaddingLeft(), row.getPaddingTop(), row.getPaddingRight(), row.getPaddingBottom(),
                chatBackground(row));
    }

    /** First opaque ColorDrawable background on [row]'s ancestors (up to 8 levels), or 0 when none. */
    static int chatBackground(View row) {
        ViewParent parent = row.getParent();
        for (int depth = 0; parent instanceof View && depth < 8; depth++) {
            Drawable bg = ((View) parent).getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                if ((color >>> 24) != 0) return color;
            }
            parent = parent.getParent();
        }
        return 0;
    }

    /** Captures a detached snapshot of [view]'s text, visual spans, Twitch image descriptors and optional reply header. */
    static Snapshot snapshot(View row, TextView view) {
        CharSequence raw = view.getText();
        if (raw == null || raw.length() == 0) return null;
        CharSequence restored = Translate.restored(raw);
        if (restored != null) raw = restored;
        int cut = Translate.markAt(raw);
        int limit = cut >= 0 ? cut : raw.length();
        if (limit == 0) return null;
        String plain = raw.subSequence(0, limit).toString();
        List<Span> spans = new ArrayList<>();
        List<TwitchImage> images = new ArrayList<>();
        if (raw instanceof Spanned) {
            Spanned spanned = (Spanned) raw;
            Object[] all = spanned.getSpans(0, limit, Object.class);
            if (all != null) {
                for (Object each : all) {
                    int start = spanned.getSpanStart(each);
                    int end = spanned.getSpanEnd(each);
                    if (start < 0 || end <= start || end > limit) continue;
                    int flags = spanned.getSpanFlags(each);
                    if (each instanceof ForegroundColorSpan) {
                        spans.add(new Span(start, end, flags, Span.COLOR, ((ForegroundColorSpan) each).getForegroundColor(), 0));
                    } else if (each instanceof BackgroundColorSpan) {
                        spans.add(new Span(start, end, flags, Span.BG, ((BackgroundColorSpan) each).getBackgroundColor(), 0));
                    } else if (each instanceof StyleSpan) {
                        spans.add(new Span(start, end, flags, Span.STYLE, ((StyleSpan) each).getStyle(), 0));
                    } else if (each instanceof RelativeSizeSpan) {
                        spans.add(new Span(start, end, flags, Span.SIZE, 0, ((RelativeSizeSpan) each).getSizeChange()));
                    } else if (each instanceof StrikethroughSpan) {
                        spans.add(new Span(start, end, flags, Span.STRIKE, 0, 0));
                    } else if (each instanceof UnderlineSpan) {
                        spans.add(new Span(start, end, flags, Span.UNDERLINE, 0, 0));
                    } else if (each instanceof ImageSpan) {
                        TwitchImage image = twitchImage((ImageSpan) each, start, end, flags);
                        if (image != null) images.add(image);
                    }
                }
            }
        }
        String header = null;
        int headerColor = 0;
        float headerSizePx = 0;
        View headerFound = row.findViewById(messageHeader());
        if (headerFound instanceof TextView && headerFound.getVisibility() == View.VISIBLE) {
            TextView headerView = (TextView) headerFound;
            CharSequence headerText = headerView.getText();
            if (headerText != null && headerText.length() > 0) {
                header = headerText.toString();
                headerColor = headerView.getCurrentTextColor();
                headerSizePx = headerView.getTextSize();
            }
        }
        return new Snapshot(plain, spans, images, header, headerColor, headerSizePx);
    }

    /** Extracts a detached descriptor for a Twitch chat image span (il60), or null for any other ImageSpan. */
    static TwitchImage twitchImage(ImageSpan span, int start, int end, int flags) {
        Drawable drawable = span.getDrawable();
        if (drawable == null) return null;
        try {
            String url = imageUrlOf(drawable);
            Object kind = imageKindOf(drawable);
            if (url == null || kind == null) return null;
            Rect bounds = drawable.getBounds();
            int w = bounds == null ? 0 : Math.max(0, bounds.width());
            int h = bounds == null ? 0 : Math.max(0, bounds.height());
            return new TwitchImage(start, end, flags, url, kind, imageLandscapeOf(drawable), w, h);
        } catch (ClassCastException notATwitchImage) {
            return null;
        }
    }

    /** Rebuilds a live-styled SpannableStringBuilder from [snap] with fresh Twitch chat image drawables. */
    static SpannableStringBuilder hydrate(Snapshot snap) {
        SpannableStringBuilder out = new SpannableStringBuilder(snap.plain);
        for (Span span : snap.spans) out.setSpan(span.build(), span.start, span.end, span.flags);
        for (TwitchImage image : snap.images) {
            Object made = makeTwitchImage(image.url, image.kind, image.landscape);
            if (!(made instanceof Drawable)) continue;
            Drawable drawable = (Drawable) made;
            if (image.width > 0 && image.height > 0) drawable.setBounds(0, 0, image.width, image.height);
            ChatLook.noteImage(drawable);
            Object span = makeTwitchSpan(drawable);
            if (span != null) out.setSpan(span, image.start, image.end, image.flags);
        }
        return out;
    }

    /** The kept messages that match [query] (every word of it) and, unless null, come from [login]: newest first, [SHOWN] at most. */
    static List<MessageMenu.Seen> find(String query, String login) {
        List<String> words = new ArrayList<>();
        for (String word : ChatText.plain(query).trim().split("\\s+")) if (!word.isEmpty()) words.add(word);
        List<MessageMenu.Seen> found = new ArrayList<>();
        for (Iterator<MessageMenu.Seen> newest = KEPT_MESSAGES.descendingIterator(); newest.hasNext() && found.size() < SHOWN; ) {
            MessageMenu.Seen seen = newest.next();
            if (login != null && !login.equalsIgnoreCase(seen.login)) continue;
            String text = ChatText.plain(seen.text + " " + seen.login + " " + seen.name);
            boolean all = true;
            for (String word : words) all &= text.contains(word);
            if (all) found.add(seen);
        }
        return found;
    }

    /** Fallback line for a message that arrived off-screen (never bound): optional timestamp, colored bold name, text. */
    static CharSequence line(MessageMenu.Seen seen, int text, int dim) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        if (seen.sent > 0 && Settings.enabled(Features.CHAT_TIMESTAMPS)) {
            out.append(new SimpleDateFormat("HH:mm ", Locale.ROOT).format(new Date(seen.sent)));
            out.setSpan(new ForegroundColorSpan(dim), 0, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        int start = out.length();
        out.append(seen.name);
        out.append(": ");
        out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (seen.color != 0) out.setSpan(new ForegroundColorSpan(seen.color), start, start + seen.name.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        start = out.length();
        out.append(seen.text);
        out.setSpan(new ForegroundColorSpan(text), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }

    /** Opens the search over the chat, of [login]'s messages alone unless null. */
    static void open(Context context, String login, String name) {
        Dialog dialog = new Search(context, login, name).dialog;
        dialog.show();
        ScreenDialogs.keep(dialog, FEATURE);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the resource ID of Twitch's search icon. */
    static int searchIcon() {
        return 0;
    }

    /** A bridge: the patch fills this with the resource ID of Twitch's person icon. */
    static int personIcon() {
        return 0;
    }

    /** A bridge: the patch fills this with the resource ID of a chat row's message text (chat_message_item). */
    static int messageText() {
        return 0;
    }

    /** A bridge: the patch fills this with the resource ID of a chat row's reply header (chat_message_header). */
    static int messageHeader() {
        return 0;
    }

    /** A bridge: the patch fills this with Twitch's loading of its badges and emotes into a TextView. */
    static List<?> loadTwitchImages(Context context, Spanned spanned, TextView view) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a Twitch chat image's address. */
    static String imageUrlOf(Object image) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a Twitch chat image's size class. */
    static Object imageKindOf(Object image) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a Twitch chat image's landscape flag. */
    static boolean imageLandscapeOf(Object image) {
        return false;
    }

    /** A bridge: the patch fills this with a new Twitch chat image (il60) for a URL, size class and landscape flag. */
    static Object makeTwitchImage(String url, Object kind, boolean landscape) {
        return null;
    }

    /** A bridge: the patch fills this with a new Twitch chat image span (bu4) wrapping [drawable]. */
    static Object makeTwitchSpan(Drawable drawable) {
        return null;
    }

    /** The search's window: its title (and the person it lists, with a cross), the field, how many match, and the messages. */
    static final class Search {
        final Dialog dialog;
        final EditText field;
        final TextView title;
        final TextView count;
        final LinearLayout results;
        /** Searches again at each letter typed. */
        final TextWatcher typing = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int before, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int after) { }
            @Override public void afterTextChanged(Editable typed) {
                click(Search.this::render);
            }
        };
        private final Context context;
        private final boolean japanese;
        private final int text, dim;
        String login, name;

        Search(Context context, String login, String name) {
            this.context = context;
            this.login = login;
            this.name = name;
            japanese = Translate.japanese();
            boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            text = dark ? LIGHT_TEXT : DARK_TEXT;
            dim = dark ? 0xFFADADB8 : 0xFF53535F;
            dialog = dialogs.apply(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            int radius = dp(12);
            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable card = new GradientDrawable();
            card.setColor(dark ? DARK_CARD : LIGHT_CARD);
            card.setCornerRadius(radius);
            root.setBackground(card);
            LinearLayout top = new LinearLayout(context);
            top.setOrientation(LinearLayout.VERTICAL);
            top.setPadding(dp(16), dp(12), dp(16), dp(6));
            LinearLayout head = new LinearLayout(context);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            title = label(16);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            TextView close = label(18);
            close.setText("✕");
            close.setTextColor(dim);
            close.setGravity(Gravity.CENTER);
            close.setContentDescription(context.getString(android.R.string.cancel));
            close.setOnClickListener(view -> click(dialog::dismiss));
            head.addView(close, new LinearLayout.LayoutParams(dp(48), dp(48)));
            top.addView(head);
            field = new EditText(context);
            field.setSingleLine(true);
            field.setTextColor(text);
            field.setHintTextColor(dim);
            field.setHint(japanese ? "言葉か名前" : "Words or a name");
            if (Nocturne.on()) {
                field.setBackground(PlayerStyle.search(context));
                field.setPadding(dp(18), dp(8), dp(18), dp(8));
                field.setMinHeight(dp(48));
            }
            field.addTextChangedListener(typing);
            top.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            count = label(12);
            count.setTextColor(dim);
            count.setPadding(0, dp(4), 0, dp(2));
            top.addView(count);
            root.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            View divider = new View(context);
            divider.setBackgroundColor(dark ? 0x22FFFFFF : 0x1A000000);
            root.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
            ScrollView scroll = new ScrollView(context);
            GradientDrawable chatSurface = new GradientDrawable();
            chatSurface.setColor(style != null && style.bgColor != 0 ? style.bgColor : (dark ? DARK_CHAT : LIGHT_CHAT));
            chatSurface.setCornerRadii(new float[] {0, 0, 0, 0, radius, radius, radius, radius});
            scroll.setBackground(chatSurface);
            results = new LinearLayout(context);
            results.setOrientation(LinearLayout.VERTICAL);
            results.setPadding(0, dp(4), 0, dp(8));
            scroll.addView(results);
            int tall = Math.round(context.getResources().getDisplayMetrics().heightPixels * 0.5f);
            root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, tall));
            dialog.setContentView(root);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(0));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            render();
        }

        /** Shows the messages that match what is typed now, and of the person listed, styled like the live chat. */
        void render() {
            title.setText(login == null ? (japanese ? "チャットを探す" : "Search the chat")
                    : (japanese ? name + " の発言  ✕" : "Messages from " + name + "  ✕"));
            title.setOnClickListener(login == null ? null : view -> click(() -> person(null, null)));
            Editable typed = field.getText();
            List<MessageMenu.Seen> found = find(typed == null ? "" : typed.toString(), login);
            int kept = KEPT_MESSAGES.size();
            count.setText(japanese ? found.size() + " 件（この配信で見た " + kept + " 件から）" : found.size() + " of the " + kept + " messages seen in this stream");
            results.removeAllViews();
            Style look = style;
            boolean chatLook = ChatLook.on();
            float scale = chatLook ? ChatLook.scale(Settings.choice(Features.CHOICE_CHAT_LOOK_TEXT_SIZE)) : 1f;
            float spacing = chatLook ? ChatLook.spacing(Settings.choice(Features.CHOICE_CHAT_LOOK_SPACING)) : (look != null ? look.lineMult : 1f);
            boolean tinted = chatLook && "tinted".equals(Settings.choice(Features.CHOICE_CHAT_LOOK_ROWS));
            float baseSize = look != null && look.textSizePx > 0 ? look.textSizePx : sp(14);
            float textSize = baseSize * scale;
            int msgColor = look != null && look.textColor != 0 ? look.textColor : text;
            int gap = chatLook ? ChatLook.gap(spacing, textSize) : 0;
            int pL = look != null ? look.padLeft : dp(16);
            int pR = look != null ? look.padRight : dp(16);
            int pT = (look != null ? look.padTop : dp(5)) + gap;
            int pB = (look != null ? look.padBottom : dp(5)) + gap;
            for (int i = 0; i < found.size(); i++) {
                MessageMenu.Seen seen = found.get(i);
                View row = resultRow(seen, look, textSize, msgColor, spacing, scale, pL, pT, pR, pB, tinted && (i % 2 == 1));
                results.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        }

        /** One search result row styled like Twitch's live chat row (badges, emotes, colors, reply header, translation). */
        private View resultRow(MessageMenu.Seen seen, Style look, float textSize, int msgColor, float spacing, float scale,
                               int pL, int pT, int pR, int pB, boolean stripe) {
            TextView message = new TextView(context);
            message.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
            message.setTextColor(msgColor);
            if (look != null && look.typeface != null) message.setTypeface(look.typeface);
            message.setLineSpacing(look != null ? look.lineExtra : 0f, spacing);
            Snapshot snap = seen.id == null ? null : SNAPSHOTS.get(seen.id);
            if (snap != null) {
                SpannableStringBuilder built = hydrate(snap);
                CharSequence decorated = Emotes.decorateIfOn(message, built);
                if (!snap.images.isEmpty() && decorated instanceof Spanned) loadTwitchImages(context, (Spanned) decorated, message);
                message.setText(decorated, TextView.BufferType.SPANNABLE);
            } else {
                CharSequence fallback = Emotes.decorateIfOn(message, line(seen, msgColor, dim));
                message.setText(fallback, TextView.BufferType.SPANNABLE);
            }
            if (Translate.on()) Translate.draw(message, seen);
            View row;
            if (snap != null && snap.header != null) {
                LinearLayout group = new LinearLayout(context);
                group.setOrientation(LinearLayout.VERTICAL);
                TextView header = new TextView(context);
                header.setText(snap.header);
                header.setTextColor(snap.headerColor != 0 ? snap.headerColor : dim);
                header.setTextSize(TypedValue.COMPLEX_UNIT_PX, (snap.headerSizePx > 0 ? snap.headerSizePx : sp(12)) * scale);
                if (look != null && look.typeface != null) header.setTypeface(look.typeface);
                if (!Settings.enabled(Features.CHAT_FULL_REPLIES)) {
                    header.setMaxLines(1);
                    header.setEllipsize(TextUtils.TruncateAt.END);
                }
                group.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                group.addView(message, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                row = group;
            } else {
                row = message;
            }
            row.setPadding(pL, pT, pR, pB);
            if (stripe) row.setBackgroundColor(ChatLook.tint(msgColor));
            row.setOnClickListener(view -> click(() -> person(seen.login, seen.name)));
            return row;
        }

        /** Lists [login]'s messages alone, or everyone's for null. */
        void person(String login, String name) {
            this.login = login == null || login.isEmpty() ? null : login;
            this.name = name;
            render();
        }

        private TextView label(int sp) {
            TextView label = new TextView(context);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            label.setTextColor(text);
            return label;
        }

        private float sp(float sp) {
            return sp * context.getResources().getDisplayMetrics().scaledDensity;
        }

        private int dp(float dp) {
            return Math.round(dp * context.getResources().getDisplayMetrics().density);
        }

        static void click(Runnable action) {
            try {
                action.run();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }
    }
}

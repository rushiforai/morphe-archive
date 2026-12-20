package io.github.sabopura.violatv.chat;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;
import io.github.sabopura.violatv.emotes.Emotes;

/**
 * Feature chat.translate. A live chat message's words (its text tokens, without the third-party emotes' codes) are
 * translated into the phone's language and shown in small, dim text on a line of its own under the message, after an
 * arrow; the message stays as it was. The viewer asks for it from Twitch's menu of a long-pressed message (a row of
 * chat.message_menu), or, with "automatically" ticked, each message the phone tells is in another language is
 * translated as its row is bound. The phone translates by default (Translators); an online service can be chosen, and
 * when it fails the phone translates instead, and after its limit or a refused key for [REST_MS] the phone alone.
 *
 * <p>Each text is translated once, on one thread of its own, and the answer kept for the session ([KEPT] of them);
 * the rows showing that text get the line when it comes. At most [WAITING] texts wait, the oldest asked automatically
 * let go first, and automatic ones go online at most [ONLINE_PER_MINUTE] times a minute. The work waiting is dropped
 * when the chat moves to another channel or the switch goes off; nothing of Twitch's is kept (rows by their views,
 * weakly; texts as strings).
 *
 * <p>Twitch draws a row's text in its own bind of the row, and again when the row is long-pressed and let go: each
 * time, right after setting the text (and after the third-party emotes put theirs in), it gives the text its key
 * listener, which is where the line is added. Off, or for a message with nothing to show, the line is taken away,
 * so the row reads as Twitch made it. Turned off or paused while the chat is on screen, the lines go from the rows
 * shown when the chat's screen comes back (the settings are a screen of their own) or the next row is bound; turned
 * on again, they come back. A message a moderator deleted, shown as "<message deleted>", is not translated.
 */
public final class Translate {
    private static final int FEATURE = Features.CHAT_TRANSLATE;
    static final int KEPT = 500;
    static final int WAITING = 30;
    static final int WORKERS = 3;
    static final int ONLINE_PER_MINUTE = 30;
    static final int GOOGLE_PER_MINUTE = 120;
    static final long REST_MS = 30 * 60 * 1000L;
    static final long GOOGLE_REST_MS = 2 * 60 * 1000L;
    /** The line's size against the message's, and its opacity. */
    static final float SIZE = 0.85f;
    static final int DIM = 0xB3000000;
    static final String ARROW = "↳ ";
    static final String GOOGLE = "google", DEVICE = "device", MYMEMORY = "mymemory", DEEPL = "deepl";
    static final String BELOW = "below", REPLACE = "replace", ABOVE = "above", INLINE = "inline", TAG = "tag";

    /** A text's translation as kept: how it came out, the translation, its language, and whether the viewer asked. */
    static final class Result {
        final int state;
        final String text;
        final String from;
        final boolean asked;

        Result(int state, String text, String from, boolean asked) {
            this.state = state;
            this.text = text;
            this.from = from;
            this.asked = asked;
        }

        /** The line to show under the message, or null for none: a translation always, else what came of it when asked. */
        String line(boolean japanese) {
            if (state == Translators.DONE) return ARROW + text;
            if (!asked) return null;
            switch (state) {
                case Translators.SAME:
                    return ARROW + (japanese ? "（自分の言語の発言です）" : "(Already in your language)");
                case Translators.OUT:
                    return ARROW + (japanese ? "（翻訳サービスの上限に達しました）" : "(The service's limit is used up)");
                case Translators.BAD_KEY:
                    return ARROW + (japanese ? "（DeepL のキーが通りません）" : "(DeepL didn't accept the key)");
                case Translators.UNAVAILABLE:
                    return ARROW + (from == null ? (japanese ? "（言語が分かりませんでした）" : "(Couldn't tell the language)")
                            : (japanese ? "（この端末では訳せません。設定で外部の翻訳を選べます）" : "(This phone can't translate it; an online service can be picked in the settings)"));
                default:
                    return ARROW + (japanese ? "（訳せませんでした）" : "(Couldn't translate it)");
            }
        }
    }

    /** One text waiting to be translated, and the chat it was asked in. */
    static final class Job {
        final String words;
        final boolean asked;
        final int chat;

        Job(String words, boolean asked, int chat) {
            this.words = words;
            this.asked = asked;
            this.chat = chat;
        }
    }

    /** A message's text view and what it shows: Twitch's text as it was bound (without the line), and the message. */
    static final class Shown {
        final String base;
        final MessageMenu.Seen seen;

        Shown(String base, MessageMenu.Seen seen) {
            this.base = base;
            this.seen = seen;
        }
    }

    /** Marks text ViolaTV changed, keeping the untouched original text and a render signature for clean restores. */
    static final class Mark {
        final CharSequence original;
        final String signature;

        Mark(CharSequence original, String signature) {
            this.original = original;
            this.signature = signature;
        }
    }

    static final Object LOCK = new Object();
    static final Map<String, Result> KEPT_RESULTS = new LinkedHashMap<String, Result>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Result> eldest) {
            return size() > KEPT;
        }
    };
    static final ArrayDeque<Job> JOBS = new ArrayDeque<>();
    static final Set<String> QUEUED = new HashSet<>();
    /** Words whose original text the viewer toggled back on while using a replacing display format. */
    static final Set<String> REVEALED = new HashSet<>();
    static final ArrayDeque<Long> ONLINE = new ArrayDeque<>();
    /** The message text views on screen, weakly. */
    static final Map<TextView, Shown> VIEWS = new WeakHashMap<>();
    /** The feature's own threads, and where its work goes (tests run it in place). */
    static final Executor OWN = pool();
    static Executor worker = OWN;
    static Consumer<Runnable> main = work -> new Handler(Looper.getMainLooper()).post(work);
    static volatile Context context;
    static String room;
    /** Counts the chats seen, so work asked in one is dropped in the next. */
    static int chat;
    static int working;
    static volatile long restUntil;
    static boolean wasOn;
    /** Whether the app's screens are watched for the chat's coming back. */
    static boolean watching;

    private Translate() {
    }

    private static Executor pool() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(WORKERS, WORKERS, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), work -> {
            Thread thread = new Thread(work, "ViolaTV translate");
            thread.setDaemon(true);
            return thread;
        });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    /**
     * Hook (ReplaceCalls of the key listener the regular row's own bind gives its message's text, right after setting
     * it): sets it, once, then adds the line, if the text is the one last bound. An error of the setting goes on to
     * Twitch as it would without ViolaTV; one of the line stops the feature.
     */
    public static void keys(View view, View.OnKeyListener listener) {
        boolean set = false;
        try {
            view.setOnKeyListener(listener);
            set = true;
            Shown shown = view instanceof TextView ? VIEWS.get(view) : null;
            if (shown != null && same(base(((TextView) view).getText()), shown.base)) draw((TextView) view, shown.seen);
        } catch (Throwable error) {
            if (!set) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    /** Shared hook (chat.message_menu, after Twitch bound [row]): notes the message its text shows and draws its line. */
    static void bound(View row, MessageMenu.Seen seen) {
        try {
            View found = row.findViewById(messageText());
            if (!(found instanceof TextView)) return;
            TextView view = (TextView) found;
            if (context == null) context = row.getContext().getApplicationContext();
            watch(context);
            boolean on = on();
            if (follow(on, seen)) refresh();
            if (seen == null || seen.hidden) {
                VIEWS.remove(view);
                draw(view, null);
                return;
            }
            VIEWS.put(view, new Shown(base(view.getText()), seen));
            draw(view, seen);
            String words = words(seen);
            if (on && Settings.checked(Features.CHECK_CHAT_TRANSLATE_AUTO) && worth(words)) ask(words, false);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The menu's row for [seen]: Translate, or toggle original/translation when a replacing format already translated it. */
    static List<MessageMenu.Row> rows(MessageMenu.Seen seen) {
        String words = words(seen);
        if (!on() || words.isEmpty() || seen.hidden) return Collections.emptyList();
        boolean jp = japanese();
        if (replaces(style())) {
            Result kept;
            boolean revealed;
            synchronized (LOCK) {
                kept = KEPT_RESULTS.get(words);
                revealed = REVEALED.contains(words);
            }
            if (kept != null && kept.state == Translators.DONE) {
                String label = revealed ? (jp ? "訳文を表示" : "Show translation") : (jp ? "原文を表示" : "Show original");
                return Collections.singletonList(new MessageMenu.Row(FEATURE, label, translateIcon(), () -> toggleOriginal(words)));
            }
        }
        return Collections.singletonList(new MessageMenu.Row(FEATURE, jp ? "訳す" : "Translate", translateIcon(), () -> ask(words, true)));
    }

    /** Toggles showing the original text for [words] when a replacing display format is active. */
    static void toggleOriginal(String words) {
        synchronized (LOCK) {
            if (!REVEALED.remove(words)) {
                if (REVEALED.size() >= KEPT) REVEALED.clear();
                REVEALED.add(words);
            }
        }
        redraw(words);
    }

    /** The chosen display format for translations (defaults to [BELOW]). */
    public static String style() {
        String picked = Settings.choice(Features.CHOICE_CHAT_TRANSLATE_STYLE);
        return picked == null ? BELOW : picked;
    }

    /** Whether [style] replaces the original message body instead of showing both at once. */
    public static boolean replaces(String style) {
        return REPLACE.equals(style) || TAG.equals(style);
    }

    /** Inline translation suffix for [INLINE] format, in the viewer's language style. */
    static String inlineTail(String translation, boolean japanese) {
        return japanese ? " （" + translation + "）" : " (" + translation + ")";
    }

    /** Short uppercase source language tag for [TAG] format (e.g. "[ES] "), or "" when unknown. */
    static String langTag(String from) {
        if (from == null || from.isEmpty()) return "";
        String code = Translators.main(from);
        return code.isEmpty() ? "" : "[" + code.toUpperCase(Locale.ROOT) + "] ";
    }

    /**
     * Notes the chat's channel: work waiting from another channel is dropped. Off, everything waiting and the phone's
     * translators go. Whether it was just turned off.
     */
    static boolean follow(boolean on, MessageMenu.Seen seen) {
        synchronized (LOCK) {
            if (!on) {
                boolean was = wasOn;
                if (was) {
                    JOBS.clear();
                    QUEUED.clear();
                    REVEALED.clear();
                    chat++;
                    worker.execute(Translate::forget);
                }
                wasOn = false;
                return was;
            }
            wasOn = true;
            String channel = seen == null ? null : seen.room;
            if (channel != null && !channel.equals(room)) {
                room = channel;
                chat++;
                JOBS.clear();
                QUEUED.clear();
                REVEALED.clear();
            }
            return false;
        }
    }

    /** Watches the screens of the app [app], once: the settings, where the switch is, are a screen of their own. */
    static void watch(Context app) {
        if (watching || !(app instanceof Application)) return;
        watching = true;
        ((Application) app).registerActivityLifecycleCallbacks(new Screens());
    }

    /** A screen came back, maybe from the settings: the rows on screen get their lines as the switch now says. */
    static void resumed() {
        try {
            follow(on(), null);
            refresh();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Draws each row on screen again, with its line or without it, as the switch says. On the main thread. */
    static void refresh() {
        for (Map.Entry<TextView, Shown> entry : new ArrayList<>(VIEWS.entrySet())) {
            TextView view = entry.getKey();
            if (view != null && view.isAttachedToWindow() && same(base(view.getText()), entry.getValue().base)) draw(view, entry.getValue().seen);
        }
    }

    /**
     * Whether a row's text [now] is still the message bound as [bound]: the same, or, while the message is selected
     * (long-pressed), Twitch's text of it without one piece, a reply's mention before the message.
     */
    static boolean same(String now, String bound) {
        if (now.equals(bound)) return true;
        if (now.isEmpty() || now.length() >= bound.length()) return false;
        int start = 0;
        while (start < now.length() && now.charAt(start) == bound.charAt(start)) start++;
        int end = 0;
        while (end < now.length() - start && now.charAt(now.length() - 1 - end) == bound.charAt(bound.length() - 1 - end)) end++;
        return start > 0 && end > 0 && start + end == now.length();
    }

    /** The app's screens: only their coming back matters. */
    static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            resumed();
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle saved) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle out) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }

    private static void forget() {
        try {
            Translators.clearSharedCache();
            if (Translators.sdk >= 31) Translators.Device.forget();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The words of [seen] that are translated: its text tokens without the third-party emotes' codes. */
    static String words(MessageMenu.Seen seen) {
        if (seen == null || seen.words.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        for (String word : seen.words.split(" ")) {
            if (Emotes.urlOf(word) != null) continue;
            if (out.length() > 0) out.append(' ');
            out.append(word);
        }
        return out.toString();
    }

    /** Whether [words] are worth translating unasked: three letters at least. */
    static boolean worth(String words) {
        int letters = 0;
        for (int i = 0; i < words.length() && letters < 3; i = words.offsetByCodePoints(i, 1)) {
            if (Character.isLetter(words.codePointAt(i))) letters++;
        }
        return letters >= 3;
    }

    /** Asks for [words]' translation, once: asked by the viewer, it goes first and shows whatever comes of it. */
    static void ask(String words, boolean asked) {
        if (words.isEmpty()) return;
        synchronized (LOCK) {
            Result kept = KEPT_RESULTS.get(words);
            if (kept != null && (kept.asked || !asked)) return;
            if (kept != null && (kept.state == Translators.DONE || (kept.state == Translators.SAME && kept.from != null))) {
                KEPT_RESULTS.put(words, new Result(kept.state, kept.text, kept.from, true));
                main.accept(() -> redraw(words));
                return;
            }
            if (QUEUED.contains(words) && !asked) return;
            if (asked) {
                JOBS.removeIf(job -> job.words.equals(words));
                JOBS.addFirst(new Job(words, true, chat));
            } else {
                JOBS.addLast(new Job(words, false, chat));
            }
            QUEUED.add(words);
            while (JOBS.size() > WAITING) {
                Job dropped = dropOne();
                if (dropped == null) break;
                QUEUED.remove(dropped.words);
            }
            if (working >= WORKERS) return;
            working++;
        }
        worker.execute(Translate::work);
    }

    /** Lets the oldest job asked automatically go (the last one when all were asked). */
    private static Job dropOne() {
        for (Job job : JOBS) {
            if (!job.asked) {
                JOBS.remove(job);
                return job;
            }
        }
        return JOBS.pollLast();
    }

    /** The worker: translates the waiting texts one by one, until none waits. */
    static void work() {
        while (true) {
            Job job;
            synchronized (LOCK) {
                // Asked messages sit at the front; unasked ones follow in arrival order (old ones drop if the queue fills),
                // so a busy chat translates visible rows evenly instead of starving earlier rows behind newer bursts.
                job = JOBS.pollFirst();
                if (job == null) {
                    working = Math.max(0, working - 1);
                    return;
                }
            }
            try {
                boolean current;
                synchronized (LOCK) {
                    current = job.chat == chat && on();
                }
                Result result = current ? translate(job.words, job.asked) : null;
                synchronized (LOCK) {
                    QUEUED.remove(job.words);
                    if (result != null) KEPT_RESULTS.put(job.words, result);
                }
                if (result != null) main.accept(() -> redraw(job.words));
            } catch (Throwable error) {
                synchronized (LOCK) {
                    QUEUED.remove(job.words);
                }
                Guard.failed(FEATURE, error);
            }
        }
    }

    /** [words] translated as chosen: online first if chosen and not resting, the phone when that fails. */
    static Result translate(String words, boolean asked) {
        long start = System.currentTimeMillis();
        String to = Translators.phoneLanguage();
        String service = Settings.choice(Features.CHOICE_CHAT_TRANSLATE_SERVICE);
        Translators.Answer shared = Translators.cached(service, to, words);
        if (shared != null) {
            int state = shared.from != null && Translators.sameLanguage(shared.from, to) ? Translators.SAME : shared.state;
            return new Result(state, state == Translators.DONE ? shared.text : null, shared.from, asked);
        }
        String[] told = Translators.detect(context, words);
        String from = told == null ? null : told[0];
        if (from != null && Translators.sameLanguage(from, to)) return new Result(Translators.SAME, null, from, asked);
        // Unasked, a message whose language the phone can't tell is translated only when its letters can't be the
        // phone's language: Latin letters for a reader of a language written otherwise.
        if (from == null && !asked && !foreign(words, to)) return new Result(Translators.SAME, null, null, false);
        Translators.Answer answer = null;
        String via = DEVICE;
        int limit = GOOGLE.equals(service) ? GOOGLE_PER_MINUTE : ONLINE_PER_MINUTE;
        boolean throttled = !asked && !online(start, limit);
        if (!DEVICE.equals(service) && start >= restUntil && !throttled) {
            via = service;
            try {
                if (GOOGLE.equals(service)) answer = Translators.google(words, to);
                else if (MYMEMORY.equals(service)) answer = Translators.myMemory(words, from, to);
                else answer = Translators.deepL(words, to, key());
            } catch (IOException unreachable) {
                answer = new Translators.Answer(Translators.FAILED, null, from);
            }
            if (answer.state == Translators.OUT || answer.state == Translators.BAD_KEY) {
                restUntil = start + (GOOGLE.equals(service) ? GOOGLE_REST_MS : REST_MS);
            }
        }
        if (answer == null || (answer.state != Translators.DONE && answer.state != Translators.SAME)) {
            String known = answer != null && answer.from != null ? answer.from : from;
            Translators.Answer phone = Translators.onPhone(context, words, known, to);
            if (answer == null || phone.state == Translators.DONE || phone.state == Translators.SAME) {
                answer = phone;
                via = DEVICE;
            }
        }
        long took = System.currentTimeMillis() - start;
        // Languages and the way, never the text.
        String note = "translated by " + via + ": state " + answer.state + ", " + from + (told == null ? "" : " by " + told[1]) + " to " + to + " in " + took + " ms";
        Log.i(Guard.TAG, note);
        Trace.note(FEATURE, note);
        if (!asked && answer.state != Translators.DONE && answer.state != Translators.SAME) return null;
        return new Result(answer.state, answer.text, answer.from != null ? answer.from : from, asked);
    }

    /** Whether the automatic ones may go online now: at most [limit] times a minute. */
    static boolean online(long now, int limit) {
        synchronized (LOCK) {
            while (!ONLINE.isEmpty() && now - ONLINE.peekFirst() > 60_000) ONLINE.pollFirst();
            if (ONLINE.size() >= limit) return false;
            ONLINE.addLast(now);
            return true;
        }
    }

    /** Whether [words] are in Latin letters for a reader of [to], a language not written in them. */
    static boolean foreign(String words, String to) {
        Set<String> latin = new HashSet<>(java.util.Arrays.asList("en", "es", "fr", "de", "it", "pt", "nl", "pl", "tr", "sv", "da",
                "no", "nb", "fi", "cs", "ro", "hu", "id", "ms", "vi", "tl", "sk", "sl", "hr", "et", "lv", "lt", "ca"));
        if (latin.contains(Translators.main(to))) return false;
        int latinLetters = 0, letters = 0;
        for (int i = 0; i < words.length(); i = words.offsetByCodePoints(i, 1)) {
            int c = words.codePointAt(i);
            if (!Character.isLetter(c)) continue;
            letters++;
            if (Character.UnicodeScript.of(c) == Character.UnicodeScript.LATIN) latinLetters++;
        }
        return letters > 0 && latinLetters == letters;
    }

    /** The viewer's DeepL key: this feature's own first, then shared across Danmaku and Live Captions. */
    static String key() {
        return Translators.sharedDeepLKey(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY);
    }

    /** Draws the line again on each row on screen that shows [words]. On the main thread. */
    static void redraw(String words) {
        try {
            for (Map.Entry<TextView, Shown> entry : new ArrayList<>(VIEWS.entrySet())) {
                TextView view = entry.getKey();
                if (view != null && view.isAttachedToWindow() && words.equals(words(entry.getValue().seen))) draw(view, entry.getValue().seen);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Shows [seen]'s translation on [view] in the chosen format, or restores the original when none should show. */
    static void draw(TextView view, MessageMenu.Seen seen) {
        String words = words(seen);
        Result result;
        boolean revealed;
        synchronized (LOCK) {
            result = seen == null || !on() ? null : KEPT_RESULTS.get(words);
            revealed = seen != null && REVEALED.contains(words);
        }
        String picked = style();
        boolean jp = japanese();
        if (result != null && result.state == Translators.DONE && replaces(picked) && revealed) result = null;
        String line = result == null ? null : result.line(jp);
        CharSequence text = view.getText();
        Mark existing = markOf(text);
        CharSequence orig = original(text);
        if (line == null) {
            if (existing != null) view.setText(orig, TextView.BufferType.SPANNABLE);
            return;
        }
        String effective = result.state == Translators.DONE ? picked : BELOW;
        int bodyAt = REPLACE.equals(effective) || ABOVE.equals(effective) || TAG.equals(effective)
                ? bodyStart(orig.toString(), seen) : -1;
        if ((REPLACE.equals(effective) || ABOVE.equals(effective) || TAG.equals(effective)) && bodyAt < 0) {
            effective = BELOW;
        }
        String sig = effective + "\0" + line + "\0" + (result.from == null ? "" : result.from);
        if (existing != null) {
            if (sig.equals(existing.signature)) return;
            if (existing.signature == null && BELOW.equals(effective)) {
                int at = markAt(text);
                if (at >= 0 && text.subSequence(at, text.length()).toString().equals("\n" + line)) return;
            }
        }
        int dim = (view.getCurrentTextColor() & 0x00FFFFFF) | DIM;
        SpannableStringBuilder out;
        if (INLINE.equals(effective)) {
            out = new SpannableStringBuilder(orig);
            int start = out.length();
            out.append(inlineTail(result.text, jp));
            out.setSpan(new Mark(orig, sig), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new RelativeSizeSpan(SIZE), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new ForegroundColorSpan(dim), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else if (REPLACE.equals(effective) || ABOVE.equals(effective) || TAG.equals(effective)) {
            int prefixEnd = afterMentions(orig.toString(), bodyAt);
            out = new SpannableStringBuilder(orig.subSequence(0, prefixEnd));
            int markStart = out.length();
            if (TAG.equals(effective)) {
                String tag = langTag(result.from);
                if (!tag.isEmpty()) {
                    int tagStart = out.length();
                    out.append(tag);
                    out.setSpan(new RelativeSizeSpan(SIZE), tagStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    out.setSpan(new ForegroundColorSpan(dim), tagStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
            int transStart = out.length();
            appendWithEmotes(out, orig, prefixEnd, result.text);
            if (hasStrike(orig, prefixEnd)) {
                out.setSpan(new StrikethroughSpan(), transStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (ABOVE.equals(effective)) {
                int origStart = out.length();
                out.append('\n');
                out.append(ARROW);
                out.append(words);
                out.setSpan(new RelativeSizeSpan(SIZE), origStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                out.setSpan(new ForegroundColorSpan(dim), origStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            out.setSpan(new Mark(orig, sig), markStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else {
            out = new SpannableStringBuilder(orig);
            int start = out.length();
            out.append('\n');
            out.append(line);
            out.setSpan(new Mark(orig, sig), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new RelativeSizeSpan(SIZE), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new ForegroundColorSpan(dim), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        view.setText(out, TextView.BufferType.SPANNABLE);
    }

    /**
     * Index in [raw] where the message body starts after Twitch's sender header (timestamp, badges, username and
     * separator), or -1 when it cannot be identified safely.
     */
    static int bodyStart(String raw, MessageMenu.Seen seen) {
        if (raw == null || raw.isEmpty() || seen == null) return -1;
        if (seen.login != null && !seen.login.isEmpty()) {
            int at = findHeader(raw, "(" + seen.login + "): ", false);
            if (at >= 0) return at;
        }
        if (seen.name != null && !seen.name.isEmpty()) {
            int at = findHeader(raw, seen.name + ": ", true);
            if (at >= 0) return at;
        }
        if (seen.login != null && !seen.login.isEmpty()) {
            int at = findHeader(raw, seen.login + ": ", true);
            if (at >= 0) return at;
        }
        if (seen.text != null && !seen.text.isEmpty() && raw.endsWith(seen.text)) {
            int at = raw.length() - seen.text.length();
            if (at > 0 && raw.charAt(at - 1) == ' ' && !raw.substring(0, at).contains(": ")) return at;
        }
        return -1;
    }

    private static int findHeader(String raw, String token, boolean requireBoundary) {
        String lowerRaw = raw.toLowerCase(Locale.ROOT);
        String lowerTok = token.toLowerCase(Locale.ROOT);
        int from = 0;
        while (true) {
            int idx = lowerRaw.indexOf(lowerTok, from);
            if (idx < 0) return -1;
            if (!requireBoundary || idx == 0 || isBoundary(raw.charAt(idx - 1))) {
                int end = idx + token.length();
                if (end < raw.length()) return end;
            }
            from = idx + 1;
        }
    }

    private static boolean isBoundary(char c) {
        return Character.isWhitespace(c) || c == '\uFFFC' || c == ':';
    }

    /** Advances [bodyAt] past any leading "@mention " tokens in [raw] when text follows them. */
    static int afterMentions(String raw, int bodyAt) {
        int pos = bodyAt;
        int len = raw.length();
        while (pos < len && raw.charAt(pos) == '@') {
            int end = pos + 1;
            while (end < len && !Character.isWhitespace(raw.charAt(end))) end++;
            while (end < len && Character.isWhitespace(raw.charAt(end))) end++;
            if (end >= len) return bodyAt;
            pos = end;
        }
        return pos;
    }

    /** Appends [translation] to [out], preserving leading and trailing ImageSpan emotes from [orig] after [prefixEnd]. */
    static void appendWithEmotes(SpannableStringBuilder out, CharSequence orig, int prefixEnd, String translation) {
        if (!(orig instanceof Spanned)) {
            out.append(translation);
            return;
        }
        Spanned spanned = (Spanned) orig;
        ImageSpan[] found = spanned.getSpans(prefixEnd, orig.length(), ImageSpan.class);
        if (found == null || found.length == 0) {
            out.append(translation);
            return;
        }
        List<int[]> spans = new ArrayList<>();
        for (ImageSpan span : found) {
            int s = spanned.getSpanStart(span), e = spanned.getSpanEnd(span);
            if (s >= prefixEnd && e > s && e <= orig.length()) spans.add(new int[] {s, e});
        }
        if (spans.isEmpty()) {
            out.append(translation);
            return;
        }
        spans.sort((a, b) -> Integer.compare(a[0], b[0]));
        int cursor = prefixEnd;
        int lead = 0;
        while (lead < spans.size() && onlySpaces(orig, cursor, spans.get(lead)[0])) {
            out.append(orig.subSequence(spans.get(lead)[0], spans.get(lead)[1]));
            out.append(' ');
            cursor = spans.get(lead)[1];
            lead++;
        }
        out.append(translation);
        for (int i = lead; i < spans.size(); i++) {
            out.append(' ');
            out.append(orig.subSequence(spans.get(i)[0], spans.get(i)[1]));
        }
    }

    private static boolean onlySpaces(CharSequence text, int start, int end) {
        if (end < start) return false;
        for (int i = start; i < end; i++) {
            if (!Character.isWhitespace(text.charAt(i))) return false;
        }
        return true;
    }

    private static boolean hasStrike(CharSequence orig, int prefixEnd) {
        if (!(orig instanceof Spanned)) return false;
        StrikethroughSpan[] found = ((Spanned) orig).getSpans(prefixEnd, orig.length(), StrikethroughSpan.class);
        return found != null && found.length > 0;
    }

    /** The Mark span on [text], or null when ViolaTV has not changed it. */
    static Mark markOf(CharSequence text) {
        if (!(text instanceof Spanned)) return null;
        Spanned spanned = (Spanned) text;
        Mark[] marks = spanned.getSpans(0, spanned.length(), Mark.class);
        return marks == null || marks.length == 0 ? null : marks[0];
    }

    /** Where ViolaTV's mark starts in [text], or -1 when it has none. */
    static int markAt(CharSequence text) {
        Mark mark = markOf(text);
        return mark == null ? -1 : ((Spanned) text).getSpanStart(mark);
    }

    /** The untouched original CharSequence kept inside a Mark, or null when unmarked or legacy. */
    static CharSequence restored(CharSequence text) {
        Mark mark = markOf(text);
        return mark == null ? null : mark.original;
    }

    /** [text] restored to Twitch's original text, as a CharSequence. */
    static CharSequence original(CharSequence text) {
        if (text == null) return "";
        Mark mark = markOf(text);
        if (mark == null) return text;
        if (mark.original != null) return mark.original;
        int at = ((Spanned) text).getSpanStart(mark);
        return at >= 0 ? text.subSequence(0, at) : text;
    }

    /** [text] without ViolaTV's translation, as a string. */
    static String base(CharSequence text) {
        return original(text).toString();
    }

    /**
     * What the settings say of the way chosen, given to [shown] on the main thread: whether this phone translates by
     * itself (and why not), the DeepL key missing, or the service resting after its limit.
     */
    public static void status(Context settings, boolean japanese, TextView shown) {
        Context app = settings.getApplicationContext();
        String service = Settings.choice(Features.CHOICE_CHAT_TRANSLATE_SERVICE);
        worker.execute(() -> {
            try {
                int phone = Translators.phone(app);
                int[] languages = Translators.phoneLanguages(app, Translators.phoneLanguage());
                android.app.PendingIntent languagesPage = DEVICE.equals(service) && phone == Translators.READY ? Translators.phoneSettings(app) : null;
                String said = said(phone, languages, languagesPage != null, service, japanese, System.currentTimeMillis());
                main.accept(() -> {
                    shown.setText(said);
                    // A tap opens Android's settings of the phone's translation, where its languages are downloaded.
                    shown.setOnClickListener(languagesPage == null ? null : view -> open(languagesPage, Translators.sdk));
                });
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        });
    }

    /**
     * Opens Android's page that [page] stands for. The page is the system's, which may not start an activity from the
     * background since Android 14 (API 34): ViolaTV's settings, on screen, allow it.
     */
    @android.annotation.TargetApi(34)
    static void open(android.app.PendingIntent page, int sdk) {
        try {
            if (sdk < 34) {
                page.send();
                return;
            }
            android.app.ActivityOptions options = android.app.ActivityOptions.makeBasic();
            options.setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
            page.send(null, 0, null, null, null, null, options.toBundle());
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The settings' words for a phone that [phone] (Translators' READY…) translates [languages] languages, and [service] chosen. */
    static String said(int phone, int[] languages, boolean page, String service, boolean japanese, long now) {
        StringBuilder out = new StringBuilder();
        if (GOOGLE.equals(service)) {
            out.append(japanese ? "Google 翻訳で訳します（アカウントやキーは不要です）。"
                    : "Translates with Google Translate (no account or key needed).");
        } else if (DEVICE.equals(service)) {
            if (phone == Translators.READY && languages[1] == 0) {
                out.append(japanese ? "この端末の翻訳サービスは、あなたの言語に訳せません。Google 翻訳など外部の翻訳を選んでください。"
                        : "This phone's translation service translates nothing into your language. Pick Google Translate or another online service.");
            } else if (phone == Translators.READY) {
                out.append(japanese ? "この端末は、" + languages[1] + " の言語をあなたの言語に、何も送らずに訳せます（今入っているのは " + languages[0] + "）。"
                        : "This phone translates " + languages[1] + " languages into yours by itself, sending nothing (" + languages[0] + " on the phone now).");
                if (languages[0] < languages[1] && page) {
                    out.append(japanese ? "ほかの言語は、ここを押して開く Android の翻訳の設定で入れられます。"
                            : " Tap here to download others in Android's translation settings.");
                }
            } else if (phone == Translators.OLD_ANDROID) {
                out.append(japanese ? "端末の中で訳すには Android 12 以降が要ります。Google 翻訳など外部の翻訳を選んでください。"
                        : "Translating on the phone needs Android 12 or later. Pick Google Translate or another online service.");
            } else {
                out.append(japanese ? "この端末には、端末の会社の翻訳サービスが無いため、端末の中では訳せません。Google 翻訳など外部の翻訳を選んでください。"
                        : "This phone has no translation service from its maker, so it can't translate by itself. Pick Google Translate or another online service.");
            }
        } else if (DEEPL.equals(service)) {
            out.append(key() == null
                    ? (japanese ? "DeepL のキーを入れてください。" : "Enter your DeepL key.")
                    : (japanese ? "DeepL で訳します。" : "Translates with DeepL."));
        } else {
            out.append(japanese ? "MyMemory の無料の上限は 1 日に約 5,000 字です。人の多いチャットで自動で訳すと、すぐに使い切ります。"
                    : "MyMemory's free limit is about 5,000 characters a day; translating a busy chat automatically uses it up quickly.");
        }
        if (!DEVICE.equals(service) && now < restUntil) {
            out.append(japanese ? "\n外部の翻訳が上限に達したか、キーが通らなかったため、" + minutes(now) + " 分ほど休止します。"
                    : "\nThe online service ran out or refused the key, so it will rest for about " + minutes(now) + " minutes.");
        }
        return out.toString();
    }

    private static long minutes(long now) {
        return Math.max(1, (restUntil - now + 59_999) / 60_000);
    }

    static boolean japanese() {
        return "ja".equals(Locale.getDefault().getLanguage());
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the resource ID of a chat row's message text (chat_message_item). */
    static int messageText() {
        return 0;
    }

    /** A bridge: the patch fills this with the resource ID of Twitch's language icon. */
    static int translateIcon() {
        return 0;
    }
}

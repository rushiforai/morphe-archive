/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Utils;

import app.mix.extension.syncforreddit.settings.MorpheSettings;
import app.mix.extension.syncforreddit.settings.SyncPreferences;

/**
 * Translations of posts and comments shown so far, made in the background the first time a text is
 * shown. Each post or comment can be switched back to its original.
 */
final class AutoTranslation {
    static final String AUTO_KEY = "morphe_translate_auto";
    /** The translate icon's opacity while a post or comment shows its original. */
    static final float ORIGINAL_ALPHA = 0.5f;
    private static final int MAX_TEXTS = 1000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // One at a time, as the translator works through one text after another anyway.
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    // Google answers several requests at once.
    private static final ExecutorService ONLINE = Executors.newFixedThreadPool(4);

    /**
     * Translations by text and target language, then by a hash of the text translated. Two views can hold
     * different versions of a post, so each version keeps its own. A null HTML marks a text needing none.
     */
    private static final Map<String, Map<String, HtmlTranslator.Result>> done = Collections.synchronizedMap(
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Map<String, HtmlTranslator.Result>> eldest) {
                    return size() > MAX_TEXTS;
                }
            });
    private static final Set<String> pending = Collections.synchronizedSet(new HashSet<>());
    /** The posts and comments waiting for their language's model to download. */
    private static final Set<String> waitingForModel = Collections.synchronizedSet(new HashSet<>());
    /** The language each translated post or comment was written in. */
    private static final Map<String, String> sources = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_TEXTS;
        }
    });
    /** The language and service chosen for one post or comment from its translate icon, over the settings. */
    private static final Map<String, String> targets = Collections.synchronizedMap(new HashMap<>());
    private static final Map<String, Boolean> services = Collections.synchronizedMap(new HashMap<>());
    /** The menu choice before the one being tried, restored if the new one gives no translation. */
    private static final Map<String, Choice> previous = Collections.synchronizedMap(new HashMap<>());
    // The text parts of posts and comments.
    private static final String[] PARTS = {"title", "body", "preview"};
    /** Posts and comments translated from their menu, whether or not auto-translate would. */
    private static final Set<String> requested = Collections.synchronizedSet(new HashSet<>());
    /** The posts and comments switched back to their original. */
    private static final Set<String> original = Collections.synchronizedSet(new HashSet<>());
    /** What each text view shows, as views are reused for other posts and comments. Main thread only. */
    private static final Map<View, Shown> shown = new WeakHashMap<>();

    static {
        HtmlTranslator.onModelReady(AutoTranslation::modelReady);
    }

    /** Shows a post or comment again in [view]. Must not hold the view itself, or closed screens are never freed. */
    interface Redraw {
        void run(View view);
    }

    private static final class Shown {
        final String id;
        final Redraw redraw;

        Shown(String id, Redraw redraw) {
            this.id = id;
            this.redraw = redraw;
        }
    }

    private AutoTranslation() {
    }

    static boolean enabled() {
        return MorpheSettings.withDefaults(SyncPreferences.active()).getBoolean(AUTO_KEY, false);
    }

    /** Whether the post or comment [id] is shown translated. */
    static boolean wanted(String id) {
        return enabled() || requested.contains(id);
    }

    /**
     * Translates the post or comment [id] as asked from its menu, ignoring the languages left alone. A text
     * that got no translation before is tried again, so asking again always answers.
     */
    static void request(String id) {
        requested.add(id);
        original.remove(id);
        for (String part : PARTS) {
            Iterator<HtmlTranslator.Result> versions = versions(key(id, part)).values().iterator();
            while (versions.hasNext()) if (versions.next().html == null) versions.remove();
        }
        redraw(id);
    }

    /** The language the post or comment [id] is translated into. */
    static String target(String id) {
        String target = targets.get(id);
        return target != null ? target : Translation.target();
    }

    /** Whether the post or comment [id] is translated by Google Translate. */
    static boolean online(String id) {
        Boolean online = services.get(id);
        return online != null ? online : Translation.online();
    }

    /**
     * Translates the post or comment [id] into [target] with Google when [online], leaving the settings alone.
     * If that gives no translation, the previous choice comes back.
     */
    static void choose(String id, String target, boolean online) {
        previous.put(id, new Choice(targets.get(id), services.get(id)));
        targets.put(id, target);
        services.put(id, online);
        original.remove(id);
        redraw(id);
    }

    /** A choice from the translate icon's menu. Null values follow the settings. */
    private static final class Choice {
        final String target;
        final Boolean online;

        Choice(String target, Boolean online) {
            this.target = target;
            this.online = online;
        }

        void apply(String id) {
            if (target == null) targets.remove(id);
            else targets.put(id, target);
            if (online == null) services.remove(id);
            else services.put(id, online);
        }
    }

    /** Whether no text of the post or comment [id] is still being translated or got a translation, as chosen now. */
    private static boolean untranslated(String id) {
        for (String part : PARTS) {
            String stored = base(id, part) + '#';
            synchronized (pending) {
                for (String text : pending) if (text.startsWith(stored)) return false;
            }
            if (hasTranslation(id, part)) return false;
        }
        return true;
    }

    /** Shows why the post or comment [id] got no translation, going back to the previous menu choice if any. */
    private static void noTranslation(String id, String source) {
        Choice before = previous.remove(id);
        if (before != null) {
            before.apply(id);
            redraw(id);
            Utils.showToastShort("Couldn't translate this that way");
        } else if (requested.contains(id)) {
            Utils.showToastShort(source != null && !source.isEmpty() && Translation.code(source).equals(target(id))
                    ? "Already in your language" : "Couldn't translate this");
        }
    }

    /** Whether the languages left alone apply to [id]. */
    private static boolean skips(String id, String source) {
        return !requested.contains(id) && Translation.skips(source);
    }

    /** Records that [view] shows the post or comment [id], and how to show it again. Main thread only. */
    static void bind(View view, String id, Redraw redraw) {
        shown.put(view, new Shown(id, redraw));
    }

    static void unbind(View view) {
        shown.remove(view);
    }

    /**
     * Shows the post or comment [id] again in every view showing it. Views just scrolled off are included,
     * as the list may put them back without binding them again.
     */
    static void redraw(String id) {
        for (Map.Entry<View, Shown> entry : new ArrayList<>(shown.entrySet())) {
            if (entry.getValue().id.equals(id)) entry.getValue().redraw.run(entry.getKey());
        }
    }

    /** Shows every post and comment again, after a translation setting changed. */
    static void redrawAll() {
        for (Map.Entry<View, Shown> entry : new ArrayList<>(shown.entrySet())) {
            entry.getValue().redraw.run(entry.getKey());
        }
    }

    /**
     * The translated HTML of the text [part] of the post or comment [id], or null to show the original.
     * Starts translating it if not done yet, and shows the post or comment again once done.
     */
    static String translated(String id, String part, String html) {
        return translated(id, part, html, false);
    }

    /** As [translated], for plain text such as a post title. */
    static String translatedPlain(String id, String part, String text) {
        return translated(id, part, text, true);
    }

    private static String translated(String id, String part, String text, boolean plain) {
        String key = key(id, part);
        String hash = Integer.toHexString(text.hashCode());
        // An edited text is translated again.
        HtmlTranslator.Result result = versions(key).get(hash);
        if (result != null) return original.contains(id) ? null : result.html;
        String stored = base(id, part) + '#' + hash;
        if (pending.add(stored)) {
            boolean online = online(id);
            String target = target(id);
            if (!online) {
                WORKER.execute(() -> run(id, key, hash, stored, text, target, false, plain));
                return null;
            }
            // Only Google's translations are stored, as each one costs a request.
            ONLINE.execute(() -> {
                HtmlTranslator.Result cached = TranslationCache.get(stored);
                if (cached != null) finish(id, key, hash, stored, skips(id, cached.source)
                        ? new HtmlTranslator.Result(null, cached.source) : cached);
                else run(id, key, hash, stored, text, target, true, plain);
            });
        }
        return null;
    }

    private static void run(String id, String key, String hash, String stored, String text, String target, boolean online, boolean plain) {
        try {
            boolean[] local = {false};
            HtmlTranslator.Result result = translate(online, text, target, plain, !requested.contains(id), local);
            // A translation made on the phone, even when Google failed, isn't stored.
            if (online && !local[0]) TranslationCache.put(stored, result);
            if (skips(id, result.source)) result = new HtmlTranslator.Result(null, result.source);
            finish(id, key, hash, stored, result);
        } catch (HtmlTranslator.ModelPending waiting) {
            pending.remove(stored);
            // Tried again when the language's model is ready. A model already on the phone may
            // have been ready before this was noted.
            waitingForModel.add(id);
            if (!HtmlTranslator.downloading()) modelReady();
        } catch (Exception error) {
            Log.w("MixTranslate", "Translation failed: " + describe(error));
            finish(id, key, hash, stored, new HtmlTranslator.Result(null, ""));
        }
    }

    private static void finish(String id, String key, String hash, String stored, HtmlTranslator.Result result) {
        synchronized (done) {
            Map<String, HtmlTranslator.Result> versions = done.get(key);
            if (versions == null) done.put(key, versions = new ConcurrentHashMap<>());
            versions.put(hash, result);
        }
        if (result.html != null && result.source != null && !result.source.isEmpty()) sources.put(id, result.source);
        pending.remove(stored);
        MAIN.post(() -> {
            redraw(id);
            // Only answers for the language and service chosen now.
            if (!current(id, key)) return;
            if (result.html != null) previous.remove(id);
            else if (untranslated(id)) noTranslation(id, result.source);
        });
    }

    /** The finished translations of each version of the text stored under [key]. */
    private static Map<String, HtmlTranslator.Result> versions(String key) {
        Map<String, HtmlTranslator.Result> versions = done.get(key);
        return versions != null ? versions : Collections.emptyMap();
    }

    private static boolean current(String id, String key) {
        for (String part : PARTS) if (key.equals(key(id, part))) return true;
        return false;
    }

    /**
     * Translates with Google when [online], or on the phone when not or when Google fails. [local] is set
     * when the result didn't come from Google. Languages left alone are only checked when [skipping].
     */
    private static HtmlTranslator.Result translate(boolean online, String text, String target, boolean plain, boolean skipping,
                                                   boolean[] local) throws Exception {
        if (online) {
            // A language left alone isn't sent to Google at all.
            if (skipping && !Translation.skipped().isEmpty() && HtmlTranslator.skipped(text, plain)) {
                local[0] = true;
                return new HtmlTranslator.Result(null, "");
            }
            try {
                return GoogleTranslation.translate(text, target, plain);
            } catch (Exception error) {
                Log.w("MixTranslate", "Google Translate failed, translating on the phone: "
                        + (error instanceof GoogleTranslation.ServiceError failed ? "HTTP " + failed.status : describe(error)));
                local[0] = true;
            }
        }
        return plain ? HtmlTranslator.translatePlain(text, target) : HtmlTranslator.translate(text, target);
    }

    /** A text's key, as whether it is translated depends on the languages left alone too. */
    private static String key(String id, String part) {
        return base(id, part) + '!' + (requested.contains(id) ? "" : String.join(",", Translation.skipped()));
    }

    /** A translation's key, as it depends on the target language and the translator. */
    private static String base(String id, String part) {
        return id + '/' + part + '>' + target(id) + (online(id) ? "@google" : "");
    }

    /** Shows the posts and comments again that waited for a model, so they are translated now. */
    private static void modelReady() {
        List<String> ids;
        synchronized (waitingForModel) {
            ids = new ArrayList<>(waitingForModel);
            waitingForModel.clear();
        }
        MAIN.post(() -> {
            for (String id : ids) redraw(id);
        });
    }

    /** The error's type, cause and the translator's error code, without its message. */
    static String describe(Throwable error) {
        StringBuilder text = new StringBuilder(error instanceof TaskResult.TranslationStepException ? error.getMessage() : error.getClass().getSimpleName());
        for (Throwable cause = error.getCause(); cause != null; cause = cause.getCause()) {
            text.append(" < ").append(cause.getClass().getSimpleName());
            try {
                text.append(" code=").append(cause.getClass().getMethod("getErrorCode").invoke(cause));
            } catch (ReflectiveOperationException ignored) {
                // Not a translator error.
            }
        }
        return text.toString();
    }

    /** Whether the text [part] of [id] has a translation, shown or not. */
    static boolean hasTranslation(String id, String part) {
        for (HtmlTranslator.Result result : versions(key(id, part)).values()) if (result.html != null) return true;
        return false;
    }

    /** The language the post or comment [id] was translated from, or null. */
    static String source(String id) {
        return sources.get(id);
    }

    static boolean showsOriginal(String id) {
        return original.contains(id);
    }

    static void switchOriginal(String id) {
        if (!original.remove(id)) original.add(id);
        redraw(id);
    }
}

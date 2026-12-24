package app.template.extension.translation;

import android.content.Context;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.SpannableStringBuilder;
import android.os.Handler;
import android.os.Looper;
import android.text.style.CharacterStyle;
import android.text.style.ParagraphStyle;
import android.text.style.URLSpan;
import android.util.Log;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;
import app.template.extension.settings.Prefs;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Translates only rendered content; never changes the original model or sends text to a server. */
public final class AutoTranslation {
    public static final String REVIEWS = "auto_translate_reviews";
    public static final String COMMENTS = "auto_translate_comments";
    public static final String LANGUAGE = "auto_translate_language";
    private static final String ML = "com.google.mlkit.nl.";
    private static final String TRANSLATE = ML + "translate.";
    private static final String LANGUAGE_ID = ML + "languageid.";
    private static final WeakHashMap<TextView, Row> rows = new WeakHashMap<>();
    private static final WeakHashMap<View, Session> screens = new WeakHashMap<>();
    private static final LruCache<String, String> cache = new LruCache<>(256);
    private static final ThreadPoolExecutor worker = new ThreadPoolExecutor(
            2, 2, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(48));
    static { worker.allowCoreThreadTimeOut(true); }
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static boolean available;

    private AutoTranslation() {}
    public static void enable() { available = true; }
    public static boolean available() { return available; }

    public static String[] languageCodes() {
        List<String> result = new ArrayList<>();
        result.add("app");
        try {
            Object all = Class.forName(TRANSLATE + "TranslateLanguage").getMethod("getAllLanguages").invoke(null);
            for (Object code : (List<?>) all) if (code instanceof String) result.add((String) code);
            Collections.sort(result.subList(1, result.size()), (a, b) -> languageLabel(a).compareToIgnoreCase(languageLabel(b)));
        } catch (Exception ignored) { result.add("en"); }
        return result.toArray(new String[0]);
    }

    public static boolean isSupportedLanguage(String code) {
        if ("app".equals(code)) return true;
        for (String supported : languageCodes()) {
            if (supported.equals(code)) return true;
        }
        return false;
    }

    public static String languageLabel(String code) {
        if ("app".equals(code)) return "App language";
        String name = Locale.forLanguageTag(code).getDisplayLanguage();
        return name.isEmpty() ? code : name;
    }

    private static String target(Context context) {
        String code = Prefs.getString(LANGUAGE, "app");
        if ("app".equals(code)) {
            code = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
        }
        try {
            String normalized = (String) Class.forName(TRANSLATE + "TranslateLanguage")
                    .getMethod("fromLanguageTag", String.class).invoke(null, code);
            return normalized == null ? "en" : normalized;
        } catch (ReflectiveOperationException e) {
            return "en";
        }
    }

    private static final class Session {
        boolean enabled, warned;
        final boolean comments;
        Session(boolean comments) {
            this.comments = comments;
            enabled = Prefs.getBoolean(comments ? COMMENTS : REVIEWS, false);
        }
    }
    private static final class Row {
        final CharSequence original;
        final boolean comments;
        int generation;
        boolean pending;
        CharSequence displayedOriginal;
        CharSequence displayedTranslation;
        String translatedLanguage;
        Runnable job;
        Row(CharSequence text, boolean comments) {
            original = text instanceof Spanned ? new SpannedString(text) : text.toString();
            this.comments = comments;
        }
    }

    public static void reviewText(TextView view, CharSequence text) { bind(view, text, false); }
    public static void commentText(TextView view, CharSequence text) { bind(view, text, true); }

    private static void bind(TextView view, CharSequence text, boolean comments) {
        view.setText(text); // exact original operation, even if a later hook fails
        try {
            Prefs.load(view.getContext());
            Row previous = rows.remove(view);
            if (previous != null) cancel(previous);
            // Suppressed/deleted comments are native plain labels; actual comment bodies are spannable.
            if (text == null || text.length() < 2 || (comments && !(text instanceof Spanned))) return;
            Row row = new Row(text, comments);
            row.displayedOriginal = view.getText();
            rows.put(view, row);
            if (previous == null) {
                view.removeOnAttachStateChangeListener(ATTACH);
                view.addOnAttachStateChangeListener(ATTACH);
            }
            if (view.isAttachedToWindow()) view.post(() -> apply(view));
        } catch (Throwable ignored) { /* keep native content */ }
    }
    private static final View.OnAttachStateChangeListener ATTACH = new View.OnAttachStateChangeListener() {
        @Override public void onViewAttachedToWindow(View v) { v.post(() -> apply((TextView) v)); }
        @Override public void onViewDetachedFromWindow(View v) {
            Row row = rows.get(v);
            if (row != null) cancel(row);
        }
    };

    private static Session session(View view, boolean comments) {
        for (View v = view; v != null; ) {
            Session s = screens.get(v);
            if (s != null && s.comments == comments) return s;
            v = v.getParent() instanceof View ? (View) v.getParent() : null;
        }
        return null;
    }
    private static boolean enabled(TextView view, Row row) {
        Session session = session(view, row.comments);
        return session != null ? session.enabled : Prefs.getBoolean(row.comments ? COMMENTS : REVIEWS, false);
    }

    private static void cancel(Row row) {
        row.generation++;
        row.pending = false;
        if (row.job != null) worker.remove(row.job);
        row.job = null;
    }

    private static void apply(TextView view) {
        Row row = rows.get(view);
        if (row == null || !view.isAttachedToWindow()) return;
        boolean enabled = enabled(view, row);
        String target = enabled ? target(view.getContext()) : null;
        if (row.displayedTranslation != null && view.getText() == row.displayedTranslation
                && (!enabled || !target.equals(row.translatedLanguage))) {
            view.setText(row.original);
            row.displayedOriginal = view.getText();
            row.displayedTranslation = null;
        }
        if (!enabled || !view.isShown()) {
            cancel(row);
            return;
        }
        if (row.pending || view.getText() != row.displayedOriginal) return;
        String original = row.original.toString();
        if (original.length() > 12000 || isLinkOnly(row.original)) return;
        String key = target + "\n" + original;
        String hit = cache.get(key);
        if (hit != null) { show(view, row, hit, target); return; }
        row.pending = true;
        int generation = ++row.generation;
        WeakReference<TextView> weak = new WeakReference<>(view);
        try {
            row.job = () -> {
                String result = null;
                try { result = translate(original, target); if (result != null) cache.put(key, result); }
                catch (Exception | LinkageError e) {
                    Log.d("MorpheTranslation", "Translation unavailable", e);
                }
                String translated = result;
                main.post(() -> {
                    TextView current = weak.get();
                    if (current == null || rows.get(current) != row || generation != row.generation) return;
                    row.pending = false;
                    row.job = null;
                    if (!current.isAttachedToWindow() || !current.isShown() || !enabled(current, row)
                            || current.getText() != row.displayedOriginal) return;
                    if (!target.equals(target(current.getContext()))) {
                        apply(current);
                        return;
                    }
                    if (translated != null) show(current, row, translated, target);
                    else {
                        Session screen = session(current, row.comments);
                        if (screen != null && !screen.warned) {
                            screen.warned = true;
                            Toast.makeText(current.getContext(), "Some translations are unavailable. Try again when online.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            };
            worker.execute(row.job);
        } catch (java.util.concurrent.RejectedExecutionException e) {
            cancel(row);
            main.postDelayed(() -> {
                if (rows.get(view) == row && view.isAttachedToWindow()) apply(view);
            }, 500);
        }
    }

    private static boolean isLinkOnly(CharSequence text) {
        if (!(text instanceof Spanned)) return false;
        Spanned spans = (Spanned) text;
        for (URLSpan link : spans.getSpans(0, spans.length(), URLSpan.class)) {
            int start = spans.getSpanStart(link);
            int end = spans.getSpanEnd(link);
            if (spans.subSequence(0, start).toString().trim().isEmpty()
                    && spans.subSequence(end, spans.length()).toString().trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void show(TextView view, Row row, String value, String target) {
        if (value.trim().isEmpty() || value.equals(row.original.toString())) return;
        CharSequence display = value;
        // Keep rich-text spans on their original words. Translation changes word order and length.
        if (row.original instanceof Spanned) {
            Spanned original = (Spanned) row.original;
            if (original.getSpans(0, original.length(), CharacterStyle.class).length > 0
                    || original.getSpans(0, original.length(), ParagraphStyle.class).length > 0) {
                display = new SpannableStringBuilder(value).append("\n\n").append(original);
            }
        }
        view.setText(display);
        row.displayedTranslation = view.getText();
        row.translatedLanguage = target;
    }

    private static Object await(Object task) throws Exception {
        Class<?> type = Class.forName("com.google.android.gms.tasks.Task");
        return Class.forName("com.google.android.gms.tasks.Tasks").getMethod("await", type, long.class, TimeUnit.class)
                .invoke(null, task, 120L, TimeUnit.SECONDS);
    }
    private static String translate(String text, String target) throws Exception {
        Class<?> language = Class.forName(TRANSLATE + "TranslateLanguage");
        String dest = (String) language.getMethod("fromLanguageTag", String.class).invoke(null, target);
        if (dest == null) return text;
        Class<?> idType = Class.forName(LANGUAGE_ID + "LanguageIdentifier");
        Object identifier = Class.forName(LANGUAGE_ID + "LanguageIdentification").getMethod("getClient").invoke(null);
        String source;
        try { source = (String) await(idType.getMethod("identifyLanguage", String.class).invoke(identifier, text)); }
        finally { idType.getMethod("close").invoke(identifier); }
        source = (String) language.getMethod("fromLanguageTag", String.class).invoke(null, source);
        if (source == null || source.equals(dest)) return text;
        Class<?> builderType = Class.forName(TRANSLATE + "TranslatorOptions$Builder");
        Object builder = builderType.getConstructor().newInstance();
        builderType.getMethod("setSourceLanguage", String.class).invoke(builder, source);
        builderType.getMethod("setTargetLanguage", String.class).invoke(builder, dest);
        Object options = builderType.getMethod("build").invoke(builder);
        Class<?> translatorType = Class.forName(TRANSLATE + "Translator");
        Object translator = Class.forName(TRANSLATE + "Translation").getMethod("getClient", Class.forName(TRANSLATE + "TranslatorOptions")).invoke(null, options);
        try {
            Class<?> conditions = Class.forName("com.google.mlkit.common.model.DownloadConditions");
            Object download = Class.forName("com.google.mlkit.common.model.DownloadConditions$Builder")
                    .getConstructor().newInstance();
            Object built = download.getClass().getMethod("build").invoke(download);
            await(translatorType.getMethod("downloadModelIfNeeded", conditions).invoke(translator, built));
            return (String) await(translatorType.getMethod("translate", String.class).invoke(translator, text));
        } finally { translatorType.getMethod("close").invoke(translator); }
    }

    public static void commentsScreen(View root) { setup(root, true); }
    public static void reviewsScreen(View root) { setup(root, false); }

    private static void setup(View root, boolean comments) {
        try {
            if (screens.containsKey(root)) return;
            Prefs.load(root.getContext());
            Session session = new Session(comments);
            Context ctx = root.getContext();
            Button button = new Button(ctx);
            button.setAllCaps(false);
            int style = ctx.getResources().getIdentifier("TextAppearance.Letterboxd.TextButton", "style", ctx.getPackageName());
            if (style != 0) button.setTextAppearance(style);
            button.setGravity(Gravity.CENTER);
            button.setFocusable(true);
            button.setStateListAnimator(null);
            button.setMinHeight(Math.round(48 * ctx.getResources().getDisplayMetrics().density));
            button.setId(View.generateViewId());
            android.util.TypedValue bg = new android.util.TypedValue();
            if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, bg, true) && bg.resourceId != 0)
                button.setBackgroundResource(bg.resourceId);
            button.setText(session.enabled ? "Show originals" : "Translate all");
            int listId = ctx.getResources().getIdentifier("list_view", "id", ctx.getPackageName());
            View list = root.findViewById(listId);
            if (list == null) {
                listId = ctx.getResources().getIdentifier("listView", "id", ctx.getPackageName());
                list = root.findViewById(listId);
            }
            if (list == null || !(list.getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) list.getParent();
            if (parent instanceof LinearLayout && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL) {
                parent.addView(button, parent.indexOfChild(list), new LinearLayout.LayoutParams(-1, -2));
            } else {
                ViewGroup.LayoutParams listParams = list.getLayoutParams();
                Class<?> paramsType = Class.forName("androidx.constraintlayout.widget.ConstraintLayout$LayoutParams");
                if (!paramsType.isInstance(listParams)) return;
                ViewGroup.LayoutParams params = (ViewGroup.LayoutParams) paramsType.getConstructor(int.class, int.class).newInstance(0, -2);
                paramsType.getField("topToTop").setInt(params, 0);
                paramsType.getField("startToStart").setInt(params, 0);
                paramsType.getField("endToEnd").setInt(params, 0);
                Field topToTop = paramsType.getField("topToTop");
                Field topToBottom = paramsType.getField("topToBottom");
                parent.addView(button, params);
                topToTop.setInt(listParams, -1);
                topToBottom.setInt(listParams, button.getId());
                list.setLayoutParams(listParams);
                int scrollId = ctx.getResources().getIdentifier("scroll_to_top_button", "id", ctx.getPackageName());
                View scroll = root.findViewById(scrollId);
                if (scroll != null && paramsType.isInstance(scroll.getLayoutParams())) {
                    ViewGroup.LayoutParams scrollParams = scroll.getLayoutParams();
                    topToTop.setInt(scrollParams, -1);
                    topToBottom.setInt(scrollParams, button.getId());
                    scroll.setLayoutParams(scrollParams);
                }
            }
            screens.put(root, session);
            View content = list;
            parent.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                int visibility = content.getVisibility() == View.VISIBLE ? View.VISIBLE : View.GONE;
                if (button.getVisibility() != visibility) button.setVisibility(visibility);
            });
            button.setOnClickListener(v -> {
                session.enabled = !session.enabled;
                session.warned = false;
                button.setText(session.enabled ? "Show originals" : "Translate all");
                if (session.enabled) Toast.makeText(ctx, "Translating. Language models may need to download.", Toast.LENGTH_SHORT).show();
                refresh(root);
            });
            refresh(root);
        } catch (Throwable ignored) { /* no UI change on unsupported layouts */ }
    }

    private static void refresh(View root) {
        if (root instanceof TextView) apply((TextView) root);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) refresh(group.getChildAt(i));
        }
    }
}

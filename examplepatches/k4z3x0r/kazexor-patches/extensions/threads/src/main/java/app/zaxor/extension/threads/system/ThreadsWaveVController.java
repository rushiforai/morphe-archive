/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.zaxor.extension.threads.media.ThreadsMediaCreation;
import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Wave V runtime engine for Threads X0R:
 * 1. Anti-doomscroll session budget & break reminder
 * 2. Offline private post bookmark vault (UTF-8 JSON)
 * 3. High-contrast post timestamps & replies (WCAG AA/AAA)
 * 4. Metered cellular auto-mute & video preload guard
 * 5. Pre-upload photo EXIF & GPS metadata stripper
 */
@SuppressWarnings("unused")
public final class ThreadsWaveVController {

    public static final int DEFAULT_SESSION_BUDGET_MIN = 20;
    public static final int MAX_BOOKMARKS = 150;
    public static final String KEY_POST_VAULT_JSON = "zaxor_threads_offline_post_vault_json";
    private static final String VAULT_PREF_FILE = "zaxor_threads_post_vault";
    private static volatile String memoryVaultJson = "";
    private static long nextBookmarkIdSeq = 1L;

    // WCAG AAA high-contrast tokens (Dark: #F8FAFC on #0B0F14 -> ~18:1; Light: #0F172A on #FFFFFF -> ~17.8:1)
    public static final int HC_DARK_TEXT_ARGB = 0xFFF8FAFC;
    public static final int HC_DARK_BG_REF_ARGB = 0xFF0B0F14;
    public static final int HC_LIGHT_TEXT_ARGB = 0xFF0F172A;
    public static final int HC_LIGHT_BG_REF_ARGB = 0xFFFFFFFF;

    private static final Pattern TIMESTAMP_OR_REPLY_PATTERN = Pattern.compile(
            "^(?:\\d+[smhdw]|\\d+\\s*(?:min|hr|hrs|sec|day|days|phút|giờ|ngày|tuần)|"
                    + "\\d+(?:[.,]\\d+)?[KMkm]?\\s*(?:repl(?:y|ies)|bình\\s*luận|trả\\s*lời|likes?|thích|reposts?)|"
                    + "\\d{1,2}:\\d{2}(?:\\s?[AP]M)?)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final WeakHashMap<TextView, SavedMetaStyle> OWNED_META_VIEWS = new WeakHashMap<>();

    private static volatile long sessionStartedElapsedMs;
    private static volatile long sessionAccumulatedMs;
    private static volatile long lastBreakPromptElapsedMs;
    private static final long BREAK_COOLDOWN_MS = 10L * 60L * 1000L;

    private ThreadsWaveVController() {
    }

    // ---- 1. Anti-Doomscroll Session Budget & Break Reminder ----

    public static boolean isSessionBreakDue(long accumulatedMs, int budgetMinutes, long nowMs, long lastPromptMs) {
        if (!Utils.settingsReady() || !Settings.THREADS_ANTI_DOOMSCROLL_TIMER.get()) {
            return false;
        }
        int clampedMin = Math.max(5, Math.min(180, budgetMinutes));
        if (accumulatedMs < clampedMin * 60_000L) return false;
        return lastPromptMs <= 0L || (nowMs - lastPromptMs) >= BREAK_COOLDOWN_MS;
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !Utils.settingsReady()) return;
        if (SettingsStatus.threadsAntiDoomscrollTimer() && Settings.THREADS_ANTI_DOOMSCROLL_TIMER.get()) {
            HookStatus.invoked(FamilyNames.THREADS_ANTI_DOOMSCROLL_TIMER);
            long now = SystemClock.elapsedRealtime();
            if (sessionStartedElapsedMs <= 0L) {
                sessionStartedElapsedMs = now;
            } else {
                long elapsed = sessionAccumulatedMs + Math.max(0L, now - sessionStartedElapsedMs);
                if (isSessionBreakDue(elapsed, DEFAULT_SESSION_BUDGET_MIN, now, lastBreakPromptElapsedMs)) {
                    lastBreakPromptElapsedMs = now;
                    HookStatus.counted(FamilyNames.THREADS_ANTI_DOOMSCROLL_TIMER, "break reminder shown");
                    try {
                        Toast.makeText(activity,
                                L10n.t("You have been scrolling Threads for " + DEFAULT_SESSION_BUDGET_MIN
                                        + " min — time for a short break."),
                                Toast.LENGTH_LONG).show();
                    } catch (Throwable ignored) {
                    }
                }
            }
        } else {
            sessionStartedElapsedMs = 0L;
            sessionAccumulatedMs = 0L;
        }
    }

    public static void onActivityPaused() {
        long start = sessionStartedElapsedMs;
        if (start > 0L) {
            long now = SystemClock.elapsedRealtime();
            sessionAccumulatedMs += Math.max(0L, now - start);
            sessionStartedElapsedMs = 0L;
        }
    }

    // ---- 2. Offline Private Post Bookmark Vault (UTF-8 JSON) ----

    public static final class PostBookmark {
        public final long id;
        public final String author;
        public final String text;
        public final String permalink;
        public final long savedAtMs;

        public PostBookmark(long id, String author, String text, String permalink, long savedAtMs) {
            this.id = id;
            this.author = author;
            this.text = text;
            this.permalink = permalink;
            this.savedAtMs = savedAtMs;
        }
    }

    public static String sanitizeText(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\t') continue;
            if ((c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static List<PostBookmark> addBookmark(
            List<PostBookmark> current,
            String author,
            String text,
            String permalink,
            long nowMs
    ) {
        if (!Utils.settingsReady() || !Settings.THREADS_OFFLINE_POST_VAULT.get()) {
            return current != null ? current : Collections.emptyList();
        }
        String cleanText = sanitizeText(text, 500);
        if (cleanText.isEmpty()) return current != null ? current : Collections.emptyList();
        String cleanAuthor = sanitizeText(author, 64);
        String cleanLink = sanitizeText(permalink, 256);
        List<PostBookmark> next = new ArrayList<>(current != null ? current : Collections.emptyList());
        long id = nowMs > 0L ? nowMs : System.currentTimeMillis();
        next.add(0, new PostBookmark(id, cleanAuthor, cleanText, cleanLink, id));
        while (next.size() > MAX_BOOKMARKS) {
            next.remove(next.size() - 1);
        }
        HookStatus.counted(FamilyNames.THREADS_OFFLINE_POST_VAULT, "post bookmark saved");
        return next;
    }

    public static String exportBookmarksJson(List<PostBookmark> items) {
        if (!Utils.settingsReady() || !Settings.THREADS_OFFLINE_POST_VAULT.get()) {
            return "";
        }
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-threads-bookmarks-v1");
            JSONArray arr = new JSONArray();
            if (items != null) {
                int count = 0;
                for (PostBookmark b : items) {
                    if (b == null || count >= MAX_BOOKMARKS) break;
                    JSONObject o = new JSONObject();
                    o.put("id", b.id);
                    o.put("author", b.author);
                    o.put("text", b.text);
                    o.put("url", b.permalink);
                    o.put("ts", b.savedAtMs);
                    arr.put(o);
                    count++;
                }
            }
            root.put("bookmarks", arr);
            return root.toString(2);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static List<PostBookmark> parseBookmarksJson(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        List<PostBookmark> out = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-threads-bookmarks-v1".equals(root.optString("schema", ""))) return Collections.emptyList();
            JSONArray arr = root.optJSONArray("bookmarks");
            if (arr == null) return Collections.emptyList();
            int limit = Math.min(arr.length(), MAX_BOOKMARKS);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String text = sanitizeText(o.optString("text", ""), 500);
                if (text.isEmpty()) continue;
                out.add(new PostBookmark(
                        o.optLong("id", i + 1L),
                        sanitizeText(o.optString("author", ""), 64),
                        text,
                        sanitizeText(o.optString("url", ""), 256),
                        o.optLong("ts", 0L)
                ));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static synchronized List<PostBookmark> loadBookmarks() {
        if (!Utils.settingsReady() || !Settings.THREADS_OFFLINE_POST_VAULT.get()) {
            return Collections.emptyList();
        }
        return parseBookmarksJson(readVaultRaw());
    }

    public static synchronized List<PostBookmark> searchBookmarks(String query) {
        List<PostBookmark> all = loadBookmarks();
        if (query == null || query.trim().isEmpty()) return all;
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<PostBookmark> out = new ArrayList<>();
        for (PostBookmark b : all) {
            if (b.text.toLowerCase(Locale.ROOT).contains(needle)
                    || b.author.toLowerCase(Locale.ROOT).contains(needle)
                    || b.permalink.toLowerCase(Locale.ROOT).contains(needle)) {
                out.add(b);
            }
        }
        return out;
    }

    public static synchronized List<PostBookmark> saveBookmark(String author, String text, String permalink) {
        if (!Utils.settingsReady() || !Settings.THREADS_OFFLINE_POST_VAULT.get()) {
            return Collections.emptyList();
        }
        List<PostBookmark> existing = loadBookmarks();
        long now = System.currentTimeMillis();
        long id = Math.max(now, nextBookmarkIdSeq);
        nextBookmarkIdSeq = id + 1L;
        List<PostBookmark> updated = addBookmark(existing, author, text, permalink, id);
        if (updated.size() != existing.size()
                || (!updated.isEmpty() && (existing.isEmpty() || updated.get(0).id != existing.get(0).id))) {
            writeVaultRaw(exportBookmarksJson(updated));
        }
        return updated;
    }

    public static synchronized boolean removeBookmark(long id) {
        if (!Utils.settingsReady() || !Settings.THREADS_OFFLINE_POST_VAULT.get()) {
            return false;
        }
        List<PostBookmark> items = new ArrayList<>(loadBookmarks());
        boolean removed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).id == id) {
                items.remove(i);
                removed = true;
            }
        }
        if (removed) {
            writeVaultRaw(exportBookmarksJson(items));
        }
        return removed;
    }

    public static synchronized int importBookmarksJson(String json) {
        if (!Utils.settingsReady() || !Settings.THREADS_OFFLINE_POST_VAULT.get()) {
            return -1;
        }
        if (json == null || json.trim().isEmpty()) return -1;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-threads-bookmarks-v1".equals(root.optString("schema", ""))) return -1;
            List<PostBookmark> parsed = parseBookmarksJson(json);
            writeVaultRaw(exportBookmarksJson(parsed));
            return parsed.size();
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static synchronized void clearBookmarks() {
        memoryVaultJson = "";
        try {
            Context ctx = Utils.getContext();
            if (ctx != null) {
                ctx.getSharedPreferences(VAULT_PREF_FILE, Context.MODE_PRIVATE)
                        .edit().remove(KEY_POST_VAULT_JSON).commit();
            }
        } catch (Throwable ignored) {
        }
    }

    public static AlertDialog openBookmarkVaultDialog(Context context) {
        return openBookmarkVaultDialog(context, android.R.style.Theme_DeviceDefault_Dialog_Alert, null);
    }

    public static AlertDialog openBookmarkVaultDialog(Context context, int themeResId, Runnable onUpdated) {
        if (context == null) return null;
        if (!Utils.settingsReady() || !Settings.THREADS_OFFLINE_POST_VAULT.get()) {
            Toast.makeText(context,
                    L10n.t(context, "Enable Offline private post bookmark vault first."),
                    Toast.LENGTH_SHORT).show();
            return null;
        }
        HookStatus.invoked(FamilyNames.THREADS_OFFLINE_POST_VAULT);
        ScrollView scroll = new ScrollView(context);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 14);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        EditText searchEt = new EditText(context);
        searchEt.setHint(L10n.t("Search saved bookmarks..."));
        searchEt.setSingleLine(true);
        root.addView(searchEt);

        EditText authorEt = new EditText(context);
        authorEt.setHint(L10n.t("Author handle (optional, e.g. @username)"));
        authorEt.setSingleLine(true);
        root.addView(authorEt);

        EditText linkEt = new EditText(context);
        linkEt.setHint(L10n.t("Post URL (optional)"));
        linkEt.setSingleLine(true);
        root.addView(linkEt);

        EditText textEt = new EditText(context);
        textEt.setHint(L10n.t("Post excerpt or private note (max 500 chars)..."));
        textEt.setMinLines(2);
        textEt.setMaxLines(5);
        root.addView(textEt);

        LinearLayout listBox = new LinearLayout(context);
        listBox.setOrientation(LinearLayout.VERTICAL);

        Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listBox.removeAllViews();
            List<PostBookmark> items = searchBookmarks(searchEt.getText().toString());
            if (items.isEmpty()) {
                TextView empty = new TextView(context);
                empty.setText(L10n.t("No offline post bookmarks saved yet."));
                empty.setPadding(0, dp(context, 8), 0, dp(context, 8));
                listBox.addView(empty);
                return;
            }
            for (PostBookmark b : items) {
                LinearLayout card = new LinearLayout(context);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8));
                card.setBackgroundColor(0x228888AA);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(context, 6);
                card.setLayoutParams(lp);

                if (!b.author.isEmpty()) {
                    TextView aTv = new TextView(context);
                    aTv.setText(b.author);
                    aTv.setTypeface(Typeface.DEFAULT_BOLD);
                    aTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    card.addView(aTv);
                }
                TextView bodyTv = new TextView(context);
                bodyTv.setText(b.text);
                bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                card.addView(bodyTv);
                if (!b.permalink.isEmpty()) {
                    TextView urlTv = new TextView(context);
                    urlTv.setText(b.permalink);
                    urlTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    card.addView(urlTv);
                }

                LinearLayout btnRow = new LinearLayout(context);
                btnRow.setOrientation(LinearLayout.HORIZONTAL);
                Button copyBtn = new Button(context);
                copyBtn.setText(L10n.t("Copy"));
                copyBtn.setOnClickListener(v -> {
                    String payload = (!b.author.isEmpty() ? b.author + ": " : "") + b.text
                            + (!b.permalink.isEmpty() ? "\n" + b.permalink : "");
                    copySensitiveToClipboard(context, "Threads X0R Bookmark", payload);
                    Toast.makeText(context, L10n.t(context, "Copied bookmark to clipboard."), Toast.LENGTH_SHORT).show();
                });
                Button delBtn = new Button(context);
                delBtn.setText(L10n.t("Delete"));
                delBtn.setOnClickListener(v -> {
                    removeBookmark(b.id);
                    renderRef[0].run();
                    if (onUpdated != null) onUpdated.run();
                });
                btnRow.addView(copyBtn);
                btnRow.addView(delBtn);
                card.addView(btnRow);
                listBox.addView(card);
            }
        };

        Button saveBtn = new Button(context);
        saveBtn.setText(L10n.t("Save bookmark"));
        saveBtn.setOnClickListener(v -> {
            String rawText = textEt.getText().toString();
            if (sanitizeText(rawText, 500).isEmpty()) {
                Toast.makeText(context, L10n.t(context, "Enter post text before saving."), Toast.LENGTH_SHORT).show();
                return;
            }
            saveBookmark(authorEt.getText().toString(), rawText, linkEt.getText().toString());
            authorEt.setText("");
            linkEt.setText("");
            textEt.setText("");
            renderRef[0].run();
            if (onUpdated != null) onUpdated.run();
        });
        root.addView(saveBtn);
        root.addView(listBox);

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { renderRef[0].run(); }
        });

        renderRef[0].run();

        AlertDialog dialog = new AlertDialog.Builder(context, themeResId)
                .setTitle(L10n.t("Offline private post bookmark vault (JSON)"))
                .setView(scroll)
                .setPositiveButton(L10n.t("Close"), null)
                .setNeutralButton(L10n.t("Export JSON"), (d, w) -> {
                    String json = exportBookmarksJson(loadBookmarks());
                    if (json.isEmpty()) return;
                    copySensitiveToClipboard(context, "Threads X0R Bookmarks JSON", json);
                    Toast.makeText(context, L10n.t(context, "Copied bookmarks JSON to clipboard."), Toast.LENGTH_SHORT).show();
                })
                .create();
        ThreadsWindowController.applyPrivacyFlagToWindow(dialog.getWindow());
        dialog.show();
        return dialog;
    }

    private static String readVaultRaw() {
        try {
            Context ctx = Utils.getContext();
            if (ctx != null) {
                SharedPreferences sp = ctx.getSharedPreferences(VAULT_PREF_FILE, Context.MODE_PRIVATE);
                return sp.getString(KEY_POST_VAULT_JSON, "");
            }
        } catch (Throwable ignored) {
        }
        return memoryVaultJson;
    }

    private static void writeVaultRaw(String json) {
        memoryVaultJson = json != null ? json : "";
        try {
            Context ctx = Utils.getContext();
            if (ctx != null) {
                ctx.getSharedPreferences(VAULT_PREF_FILE, Context.MODE_PRIVATE)
                        .edit().putString(KEY_POST_VAULT_JSON, memoryVaultJson).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void copySensitiveToClipboard(Context context, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText(label, text);
            if (Build.VERSION.SDK_INT >= 24) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    // ---- 3. High-Contrast Post Timestamps & Replies (WCAG AA) ----

    private static final class SavedMetaStyle {
        final ColorStateList colors;
        final Typeface typeface;

        SavedMetaStyle(TextView tv) {
            this.colors = tv.getTextColors();
            this.typeface = tv.getTypeface();
        }
    }

    public static boolean isTimestampOrReplyMeta(CharSequence text) {
        if (text == null) return false;
        String s = text.toString().trim();
        if (s.isEmpty() || s.length() > 36) return false;
        return TIMESTAMP_OR_REPLY_PATTERN.matcher(s).matches();
    }

    public static double computeContrastRatio(int fgArgb, int bgArgb) {
        double l1 = relativeLuminance(fgArgb);
        double l2 = relativeLuminance(bgArgb);
        return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearize(((argb >>> 16) & 0xFF) / 255.0);
        double g = linearize(((argb >>> 8) & 0xFF) / 255.0);
        double b = linearize((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static int resolveHighContrastMetaColor(boolean darkMode) {
        if (!Utils.settingsReady() || !Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS.get()) {
            return 0;
        }
        return darkMode ? HC_DARK_TEXT_ARGB : HC_LIGHT_TEXT_ARGB;
    }

    public static void applyHighContrastTimestamps(Activity activity) {
        if (activity == null) return;
        if (!SettingsStatus.threadsHighContrastTimestamps() || !Utils.settingsReady()
                || !Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS.get()) {
            restoreOwnedMetaViews();
            return;
        }
        HookStatus.invoked(FamilyNames.THREADS_HIGH_CONTRAST_TIMESTAMPS);
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int targetColor = dark ? HC_DARK_TEXT_ARGB : HC_LIGHT_TEXT_ARGB;
        decor.post(() -> {
            if (!Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS.get()) {
                restoreOwnedMetaViews();
                return;
            }
            walkTimestampViews((ViewGroup) decor, targetColor, 0);
        });
    }

    private static void walkTimestampViews(ViewGroup root, int targetColor, int depth) {
        if (root == null || depth > 14) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                if (isTimestampOrReplyMeta(tv.getText())) {
                    synchronized (OWNED_META_VIEWS) {
                        if (!OWNED_META_VIEWS.containsKey(tv)) {
                            OWNED_META_VIEWS.put(tv, new SavedMetaStyle(tv));
                        }
                    }
                    tv.setTextColor(targetColor);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                    HookStatus.counted(FamilyNames.THREADS_HIGH_CONTRAST_TIMESTAMPS, "timestamps boosted");
                }
            } else if (child instanceof ViewGroup) {
                walkTimestampViews((ViewGroup) child, targetColor, depth + 1);
            }
        }
    }

    private static void restoreOwnedMetaViews() {
        synchronized (OWNED_META_VIEWS) {
            Iterator<Map.Entry<TextView, SavedMetaStyle>> it = OWNED_META_VIEWS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, SavedMetaStyle> e = it.next();
                TextView tv = e.getKey();
                SavedMetaStyle orig = e.getValue();
                if (tv != null && orig != null) {
                    try {
                        if (orig.colors != null) tv.setTextColor(orig.colors);
                        tv.setTypeface(orig.typeface);
                    } catch (Throwable ignored) {
                    }
                }
                it.remove();
            }
        }
    }

    // ---- 4. Metered Cellular Auto-Mute & Video Preload Guard ----

    public static boolean isCurrentNetworkMetered() {
        try {
            Context ctx = Utils.getContext();
            if (ctx == null) return false;
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean shouldSkipMeteredPreload(boolean isMetered) {
        if (!isMetered || !Utils.settingsReady() || !Settings.THREADS_METERED_MEDIA_GUARD.get()) {
            return false;
        }
        HookStatus.counted(FamilyNames.THREADS_METERED_MEDIA_GUARD, "metered video preload skipped");
        return true;
    }

    public static float resolveMeteredVideoVolume(float requestedVolume, boolean isMetered) {
        if (!isMetered || !Utils.settingsReady() || !Settings.THREADS_METERED_MEDIA_GUARD.get()) {
            return requestedVolume;
        }
        HookStatus.counted(FamilyNames.THREADS_METERED_MEDIA_GUARD, "metered video auto-muted");
        return 0.0f;
    }

    // ---- 5. Pre-Upload Photo EXIF & GPS Metadata Stripper ----

    public static boolean isPreUploadExifStripActive() {
        return Utils.settingsReady() && Settings.THREADS_PRE_UPLOAD_EXIF_STRIP.get();
    }

    public static byte[] stripJpegIfEnabled(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 4 || !isPreUploadExifStripActive()) {
            return jpegBytes;
        }
        HookStatus.counted(FamilyNames.THREADS_PRE_UPLOAD_EXIF_STRIP, "pre-upload JPEG stripped");
        return ThreadsMediaCreation.scrubJpegExifGps(jpegBytes);
    }

    public static void onActivityDestroyed() {
        if (!Utils.settingsReady() || !Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS.get()) {
            restoreOwnedMetaViews();
        }
    }

    public static void resetForTests() {
        sessionStartedElapsedMs = 0L;
        sessionAccumulatedMs = 0L;
        lastBreakPromptElapsedMs = 0L;
        nextBookmarkIdSeq = 1L;
        clearBookmarks();
        synchronized (OWNED_META_VIEWS) {
            OWNED_META_VIEWS.clear();
        }
    }
}

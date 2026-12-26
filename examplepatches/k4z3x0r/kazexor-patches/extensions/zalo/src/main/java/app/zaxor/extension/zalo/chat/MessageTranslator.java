/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.shared.SimpleJson;

import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Inline message translator triggered from Zalo's message long-press menu. Uses HTTPS-only
 * client-side Google Translate GTX endpoint with strict timeouts, zero API keys, target language
 * selector, and 1-tap copy.
 */
public final class MessageTranslator {
    private static final String TAG = "MessageTranslator";
    public static final int MENU_ITEM_ID = 0x5A585452; // "ZXTR"
    private static final int MAX_INPUT_CHARS = 3500;
    private static final int CONNECT_TIMEOUT_MS = 6000;
    private static final int READ_TIMEOUT_MS = 8000;

    public static final String[] LANG_CODES = { "vi", "en", "zh-CN", "ja", "ko", "fr", "de", "th" };
    public static final String[] LANG_LABELS = {
        "Tiếng Việt (VI)", "English (EN)", "中文 (ZH)", "日本語 (JA)",
        "한국어 (KO)", "Français (FR)", "Deutsch (DE)", "ภาษาไทย (TH)",
    };

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-translator");
        t.setDaemon(true);
        return t;
    });

    private MessageTranslator() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.INLINE_TRANSLATOR, false);
    }

    public static String normalizeLang(String code) {
        if (code == null || code.trim().isEmpty()) return "vi";
        String trimmed = code.trim();
        for (String c : LANG_CODES) {
            if (c.equalsIgnoreCase(trimmed)) return c;
        }
        return "vi";
    }

    public static String targetLang(Context context) {
        if (context == null) return "vi";
        return normalizeLang(ZaxorPrefs.of(context).getString(ZaxorPrefs.INLINE_TRANSLATOR_LANG, "vi"));
    }

    public static void setTargetLang(Context context, String code) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.INLINE_TRANSLATOR_LANG, normalizeLang(code)).apply();
    }

    /** The language last picked in this chat, else the last pick anywhere. */
    static String targetLang(Context context, String chatKey) {
        if (context == null || chatKey == null) return targetLang(context);
        return normalizeLang(ZaxorPrefs.of(context).getString(
            ZaxorPrefs.INLINE_TRANSLATOR_LANG + "_" + chatKey, targetLang(context)));
    }

    static void setTargetLang(Context context, String chatKey, String code) {
        setTargetLang(context, code);
        if (context == null || chatKey == null) return;
        ZaxorPrefs.of(context).edit()
            .putString(ZaxorPrefs.INLINE_TRANSLATOR_LANG + "_" + chatKey, normalizeLang(code)).apply();
    }

    public static String langDisplayLabel(String code) {
        String norm = normalizeLang(code);
        for (int i = 0; i < LANG_CODES.length; i++) {
            if (LANG_CODES[i].equals(norm)) return LANG_LABELS[i];
        }
        return LANG_LABELS[0];
    }

    public static boolean isTranslatableText(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return false;
        if (trimmed.length() >= 4 && trimmed.startsWith("{") && trimmed.endsWith("}") && trimmed.contains("\":")) {
            return false;
        }
        return true;
    }

    /** Pure JSON response parser for Google Translate GTX response arrays (unit-tested directly). */
    public static TranslationResult parseGtxResponse(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            List<Object> root = SimpleJson.parseArray(json);
            if (root.isEmpty() || !(root.get(0) instanceof List)) return null;
            List<?> segments = (List<?>) root.get(0);
            if (segments.isEmpty()) return null;
            // The fallback route answers [["text","lang"]] instead of nested segments.
            if (segments.get(0) instanceof String) {
                String text = ((String) segments.get(0)).trim();
                if (text.isEmpty()) return null;
                return new TranslationResult(text,
                    segments.size() > 1 && segments.get(1) instanceof String ? (String) segments.get(1) : "auto");
            }
            StringBuilder out = new StringBuilder();
            for (Object item : segments) {
                if (item instanceof List) {
                    List<?> seg = (List<?>) item;
                    if (!seg.isEmpty() && seg.get(0) instanceof String) {
                        String piece = (String) seg.get(0);
                        if (!piece.isEmpty()) out.append(piece);
                    }
                }
            }
            String translated = out.toString().trim();
            if (translated.isEmpty()) return null;
            String detected = "auto";
            if (root.size() > 2 && root.get(2) instanceof String) {
                String d = ((String) root.get(2)).trim();
                if (!d.isEmpty()) detected = d;
            }
            return new TranslationResult(translated, detected);
        } catch (Exception ignored) {
            return null;
        }
    }

    public static final class TranslationResult {
        public final String text;
        public final String detectedSource;

        public TranslationResult(String text, String detectedSource) {
            this.text = text;
            this.detectedSource = detectedSource == null ? "auto" : detectedSource;
        }
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isEnabled(context)) return;
                String text = MessageMenuRegistry.extractText(message);
                if (!isTranslatableText(text)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, context);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        "zds_ic_translate_line_24", "zds_ic_language_line_24", "zds_ic_globe_line_24", "zds_ic_search_line_24");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        vi ? "Dịch tin nhắn" : "Translate", icon));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "append translate item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != MENU_ITEM_ID) return false;
                String text = MessageMenuRegistry.extractText(message);
                Context safeCtx = context != null ? context : ZaloEnv.topActivity(null);
                if (safeCtx == null) safeCtx = ZaloEnv.appContext(Patch.INLINE_MESSAGE_TRANSLATOR);
                if (safeCtx != null && isTranslatableText(text)) {
                    Hits.inlineMessageTranslator();
                    final Context dialogCtx = safeCtx;
                    final String dialogText = text;
                    final String convId = MessageMenuRegistry.extractConvId(message, chatSession);
                    String owner = ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR);
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Activity host = ZaloEnv.topActivity(dialogCtx);
                        if (host == null || host.isFinishing() || host.isDestroyed() || !isEnabled(host)
                                || owner == null || owner.isEmpty() || !owner.equals(ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR))) return;
                        boolean vi = ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, host);
                        new android.app.AlertDialog.Builder(host)
                            .setTitle(vi ? "Dịch tin nhắn" : "Translate message")
                            .setMessage(vi ? "Gửi nội dung tin đã chọn tới Google Dịch?" : "Send the selected message to Google Translate?")
                            .setNegativeButton(android.R.string.cancel, null)
                            .setPositiveButton(vi ? "Dịch" : "Translate", (dialog, which) -> {
                                if (host == ZaloEnv.topActivity(host) && isEnabled(host)
                                        && owner.equals(ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR))) showDialog(host, dialogText, convId);
                            }).show();
                    });
                } else if (safeCtx != null) {
                    ZaxorLog.swallowedOnce(
                        Patch.INLINE_MESSAGE_TRANSLATOR,
                        TAG,
                        "translate click had empty text (msg=" + (message == null ? "null" : message.getClass().getName()) + ")",
                        new IllegalStateException("empty message text")
                    );
                    final Context toastCtx = safeCtx;
                    final boolean vi = ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, toastCtx);
                    new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(
                        toastCtx,
                        vi ? "Không đọc được nội dung tin nhắn để dịch" : "Could not read message text to translate",
                        Toast.LENGTH_SHORT
                    ).show());
                }
                return true;
            }
        });
    }

    public static void showDialog(Context context, String rawText) {
        showDialog(context, rawText, null);
    }

    private static void showDialog(Context context, String rawText, String convId) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String text = rawText.trim();
        if (text.length() > MAX_INPUT_CHARS) text = text.substring(0, MAX_INPUT_CHARS);
        final String sourceText = text;
        final String owner = ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR);
        if (owner == null || owner.isEmpty()) return;
        final boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        final boolean vi = ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, activity);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        final String chatKey = convId == null || convId.isEmpty() ? null : owner + "_" + convId;
        final String[] currentLang = { targetLang(activity, chatKey) };
        final String[] latestResult = { null };

        TextView header = ZaloUi.text(activity, vi ? "Dịch tin nhắn" : "Translate message", darkMode);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(header);

        TextView langBadge = ZaloUi.text(activity, "", darkMode);
        langBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        langBadge.setTextColor(ZaloUi.accentColor(darkMode));
        langBadge.setPadding(0, ZaloUi.px(activity, 4), 0, ZaloUi.px(activity, 10));
        box.addView(langBadge);

        int maxHeight = Math.max(ZaloUi.px(activity, 180),
            (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.42f));
        ScrollView scroll = new ScrollView(activity) {
            @Override
            protected void onMeasure(int w, int h) {
                super.onMeasure(w, View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST));
            }
        };
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(darkMode ? 0xFF1F2228 : 0xFFF3F5F8);
        cardBg.setCornerRadius(ZaloUi.px(activity, 12));
        scroll.setBackground(cardBg);
        scroll.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));

        TextView resultView = ZaloUi.text(activity, vi ? "Đang dịch..." : "Translating...", darkMode);
        resultView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        resultView.setLineSpacing(0f, 1.28f);
        resultView.setTextIsSelectable(true);
        scroll.addView(resultView, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = ZaloUi.px(activity, 14);

        TextView switchLangBtn = makeActionBtn(activity, vi ? "Đổi ngôn ngữ" : "Language",
            ZaloUi.secondaryText(darkMode));
        TextView copyBtn = makeActionBtn(activity, vi ? "Sao chép" : "Copy", ZaloUi.accentColor(darkMode));
        TextView closeBtn = makeActionBtn(activity, vi ? "Đóng" : "Close", ZaloUi.secondaryText(darkMode));

        Handler main = new Handler(Looper.getMainLooper());
        AtomicInteger requestSeq = new AtomicInteger(0);
        Runnable runTranslate = new Runnable() {
            @Override
            public void run() {
                if (!isEnabled(activity) || !owner.equals(ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR))) return;
                final int seq = requestSeq.incrementAndGet();
                String tl = currentLang[0];
                latestResult[0] = null;
                langBadge.setText((vi ? "Đích: " : "Target: ") + langDisplayLabel(tl));
                resultView.setText(vi ? "Đang dịch..." : "Translating...");
                EXECUTOR.execute(() -> {
                    if (requestSeq.get() != seq || !owner.equals(ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR)) || !isEnabled(activity)) return;
                    TranslationResult res = fetchTranslation(sourceText, tl);
                    main.post(() -> {
                        if (requestSeq.get() != seq || !owner.equals(ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR)) || !isEnabled(activity)) return;
                        if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                        if (res != null) {
                            latestResult[0] = res.text;
                            langBadge.setText(res.detectedSource.toUpperCase(Locale.ROOT) + " → " + langDisplayLabel(tl));
                            resultView.setText(res.text);
                        } else {
                            resultView.setText(vi
                                ? "Không thể kết nối máy chủ dịch. Kiểm tra mạng và thử lại."
                                : "Translation failed. Check network connection and retry.");
                        }
                    });
                });
            }
        };

        switchLangBtn.setOnClickListener(v -> {
            int next = 0;
            for (int i = 0; i < LANG_CODES.length; i++) {
                if (LANG_CODES[i].equals(currentLang[0])) {
                    next = (i + 1) % LANG_CODES.length;
                    break;
                }
            }
            currentLang[0] = LANG_CODES[next];
            setTargetLang(activity, chatKey, currentLang[0]);
            runTranslate.run();
        });

        copyBtn.setOnClickListener(v -> {
            String out = latestResult[0];
            if (out == null || out.isEmpty()) return;
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("Zaxor Translation", out);
                    if (android.os.Build.VERSION.SDK_INT >= 24) {
                        android.os.PersistableBundle extras = new android.os.PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                    Toast.makeText(activity, vi ? "Đã sao chép bản dịch" : "Translation copied", Toast.LENGTH_SHORT).show();
                }
            } catch (RuntimeException ignored) { }
            dialog.dismiss();
        });
        closeBtn.setOnClickListener(v -> dialog.dismiss());

        actions.addView(switchLangBtn);
        actions.addView(copyBtn);
        actions.addView(closeBtn);
        box.addView(actions, actLp);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.setOnDismissListener(d -> requestSeq.incrementAndGet());
        dialog.show();
        runTranslate.run();
    }

    private static TextView makeActionBtn(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(color);
        tv.setPadding(ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 10), ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 10));
        return tv;
    }

    static TranslationResult fetchTranslation(String text, String targetLang) {
        String tl = normalizeLang(targetLang);
        TranslationResult result = post("https://translate.googleapis.com/translate_a/single?client=gtx&dt=t", text, tl);
        // Google answers 429 per public IP on one route while the other still serves.
        return result != null ? result
            : post("https://clients5.google.com/translate_a/t?client=dict-chrome-ex", text, tl);
    }

    private static TranslationResult post(String route, String text, String targetLang) {
        HttpURLConnection conn = null;
        try {
            String urlStr = route + "&sl=auto&tl=" + URLEncoder.encode(targetLang, "UTF-8");
            byte[] bodyBytes = ("q=" + URLEncoder.encode(text, "UTF-8")).getBytes(StandardCharsets.UTF_8);
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(false);
            // Google redirects the default Android agent to its block page.
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            conn.setFixedLengthStreamingMode(bodyBytes.length);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bodyBytes);
            }
            int status = conn.getResponseCode();
            if (status != 200) {
                ZaxorLog.w(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "translation request failed: HTTP " + status);
                return null;
            }
            StringBuilder sb = new StringBuilder();
            try (Reader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                char[] chunk = new char[4096];
                int n;
                while ((n = reader.read(chunk)) >= 0) {
                    int remaining = 65536 - sb.length();
                    if (remaining <= 0) break;
                    sb.append(chunk, 0, Math.min(n, remaining));
                }
            }
            return parseGtxResponse(sb.toString());
        } catch (Exception failure) {
            ZaxorLog.w(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "translation request failed: " + failure.getClass().getSimpleName());
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}

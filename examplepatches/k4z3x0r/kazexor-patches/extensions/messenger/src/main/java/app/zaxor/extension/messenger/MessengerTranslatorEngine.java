/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room on-demand Inline Message Translator for Messenger X0R.
 *
 * <p>Surfaces a floating {@code Dịch (X0R)} pill whenever a user long-presses a text message.
 * Performs translation strictly on explicit user tap (zero background exfiltration), caches up to
 * 200 translations in-memory, supports VI/EN/JA/KO/ZH target languages, and allows pinning a
 * translated {@code [Dịch: ...]} mustache badge directly below the message bubble.
 * 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerTranslatorEngine {
    private static final String TAG_TRANSLATE_PILL = "zaxor_inline_translate_pill";
    private static final int MAX_CACHE_ENTRIES = 200;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService NET_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-msg-translate");
        t.setDaemon(true);
        return t;
    });

    private static final Map<String, String> TRANSLATION_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            });

    private static final Map<String, String> PINNED_BY_MSG_ID = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > 100;
                }
            });

    private static volatile String lastActionMsgId = "";
    private static volatile String lastActionText = "";
    private static volatile Runnable pendingAutoDismiss;

    private MessengerTranslatorEngine() {}

    /**
     * Hook entrypoint called when Messenger builds message long-press actions for {@code vsYOrVsb}.
     */
    public static void onMessageLongPressed(Object vsYOrVsb) {
        if (vsYOrVsb == null) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.INLINE_TRANSLATE)) return;
        try {
            Object vsb = resolveVsbFromCarrier(vsYOrVsb);
            if (vsb == null) return;
            String[] pair = MessengerRecalledMessageKeeper.extractTextAndIdFromVsb(vsb);
            if (pair == null || pair.length < 2 || pair[1] == null || pair[1].trim().isEmpty()) {
                return;
            }
            final String msgId = pair[0] != null ? pair[0] : "";
            final String text = pair[1].trim();
            if (text.length() < 2) return;
            lastActionMsgId = msgId;
            lastActionText = text;
            MAIN.post(() -> showTranslatePill(msgId, text));
        } catch (Throwable t) {
            MessengerLogger.w("onMessageLongPressed translate skipped: " + t.getMessage());
        }
    }

    /** Returns any user-pinned translated snippet for {@code msgId}, or empty string. */
    public static String getPinnedTranslation(String msgId) {
        if (msgId == null || msgId.isEmpty()) return "";
        String v = PINNED_BY_MSG_ID.get(msgId);
        return v != null ? v : "";
    }

    static void pinTranslation(String msgId, String translated) {
        if (msgId != null && !msgId.isEmpty() && translated != null && !translated.trim().isEmpty()) {
            PINNED_BY_MSG_ID.put(msgId, translated.trim());
        }
    }

    private static Object resolveVsbFromCarrier(Object carrier) {
        if (carrier == null) return null;
        // If carrier already looks like a T6N/Vsb (has getId() returning String), use directly
        try {
            Method gid = carrier.getClass().getMethod("getId");
            if (gid.getReturnType() == String.class) {
                return carrier;
            }
        } catch (Throwable ignored) {}
        // Otherwise look for a 0-arg accessor returning an object whose class has getId(): String (VsY.BeP() -> Vsb)
        try {
            for (Method m : carrier.getClass().getMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                Class<?> rt = m.getReturnType();
                if (rt.isPrimitive() || rt == String.class || rt == Object.class || rt.getName().startsWith("java.")) {
                    continue;
                }
                if (rt.getName().startsWith("X.") || rt.getName().contains("messaging")) {
                    try {
                        Object val = m.invoke(carrier);
                        if (val != null) {
                            Method subId = val.getClass().getMethod("getId");
                            if (subId.getReturnType() == String.class) {
                                return val;
                            }
                        }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return carrier;
    }

    private static void showTranslatePill(final String msgId, final String text) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.INLINE_TRANSLATE)) return;
        final Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (act instanceof MessengerSettingsActivity) return;
        try {
            View content = act.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            final FrameLayout root = (FrameLayout) content;
            View prev = root.findViewWithTag(TAG_TRANSLATE_PILL);
            if (prev != null) root.removeView(prev);
            if (pendingAutoDismiss != null) {
                MAIN.removeCallbacks(pendingAutoDismiss);
                pendingAutoDismiss = null;
            }

            final TextView pill = new TextView(act);
            pill.setTag(TAG_TRANSLATE_PILL);
            pill.setText(MessengerI18n.t("🌐 Dịch (X0R)", "🌐 Translate (X0R)"));
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            int px = dp(act, 16);
            int py = dp(act, 9);
            pill.setPadding(px, py, px, py);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE0284C7);
            bg.setCornerRadius(dp(act, 22));
            bg.setStroke(dp(act, 1), 0x887DD3FC);
            pill.setBackground(bg);
            pill.setElevation(dp(act, 12));
            pill.setOnClickListener(v -> {
                try { root.removeView(pill); } catch (Throwable ignored) {}
                showTranslateSheet(act, msgId, text);
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            lp.topMargin = getStatusBarHeight(act) + dp(act, 14);
            root.addView(pill, lp);

            Runnable dismiss = () -> {
                try {
                    if (pill.getParent() == root) root.removeView(pill);
                } catch (Throwable ignored) {}
            };
            pendingAutoDismiss = dismiss;
            MAIN.postDelayed(dismiss, 9_000L);
        } catch (Throwable ignored) {}
    }

    public static void showTranslateSheet(final Activity activity, final String msgId, final String originalText) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (originalText == null || originalText.trim().isEmpty()) return;

        final boolean light = MessengerSettings.resolveUiLight(activity);
        final MessengerSettingsUi ui = new MessengerSettingsUi(activity, light);
        final Dialog dialog = new Dialog(activity,
                light ? android.R.style.Theme_Material_Light_Dialog_NoActionBar : android.R.style.Theme_Material_Dialog_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = ui.column();
        root.setBackground(ui.shape(ui.background, ui.rimBorder, 20));
        root.setPadding(ui.dp(18), ui.dp(16), ui.dp(18), ui.dp(16));

        LinearLayout header = ui.row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = ui.text(MessengerI18n.t("Dịch tin nhắn (X0R)", "Inline Translator (X0R)"), 17.5f, ui.text, true);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout closeBtn = ui.circleIconButton(MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Đóng", "Close"), v -> {
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                });
        header.addView(closeBtn, new LinearLayout.LayoutParams(ui.dp(34), ui.dp(34)));
        ui.add(root, header, 0);

        final String[] langHolder = new String[]{MessengerSettings.getTranslateTargetLang()};
        final String[] translatedHolder = new String[]{""};

        // Language chips
        final MessengerSettingsUi.WrapFlowLayout langFlow =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
        ui.add(root, langFlow, 10);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout bodyCol = ui.column();

        LinearLayout origCard = ui.card();
        origCard.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
        ui.add(origCard, ui.text(MessengerI18n.t("Tin nhắn gốc", "Original"), 11.5f, ui.muted, true), 0);
        ui.add(origCard, ui.text(originalText, 14f, ui.text, false), 4);
        ui.add(bodyCol, origCard, 0);

        LinearLayout outCard = ui.card();
        outCard.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
        final TextView outHeader = ui.text("", 11.5f, 0xFF0EA5E9, true);
        final TextView outBody = ui.text(MessengerI18n.t("Đang dịch...", "Translating..."), 14.5f, ui.text, false);
        ui.add(outCard, outHeader, 0);
        ui.add(outCard, outBody, 4);
        ui.add(bodyCol, outCard, 10);

        scroll.addView(bodyCol);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scLp.topMargin = ui.dp(10);
        root.addView(scroll, scLp);

        MessengerSettingsUi.WrapFlowLayout actions =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(6));
        Button copyBtn = ui.pillChip(MessengerI18n.t("Sao chép bản dịch", "Copy translation"), false);
        copyBtn.setOnClickListener(v -> {
            if (translatedHolder[0].isEmpty()) return;
            copySensitive(activity, translatedHolder[0]);
            Toast.makeText(activity, MessengerI18n.t("Đã sao chép bản dịch!", "Copied translation!"), Toast.LENGTH_SHORT).show();
        });
        actions.addView(copyBtn);

        if (msgId != null && !msgId.isEmpty()) {
            Button pinBtn = ui.pillChip(MessengerI18n.t("Ghim dưới tin nhắn", "Pin below bubble"), false);
            pinBtn.setOnClickListener(v -> {
                if (translatedHolder[0].isEmpty()) return;
                pinTranslation(msgId, translatedHolder[0]);
                Toast.makeText(activity, MessengerI18n.t(
                        "Đã ghim bản dịch [Dịch: ...] dưới tin nhắn!",
                        "Pinned [Translated: ...] badge below message!"), Toast.LENGTH_SHORT).show();
                try { dialog.dismiss(); } catch (Throwable ignored) {}
            });
            actions.addView(pinBtn);
        }
        ui.add(root, actions, 12);

        final String[][] langs = {
                {"vi", "Tiếng Việt"},
                {"en", "English"},
                {"ja", "日本語"},
                {"ko", "한국어"},
                {"zh-CN", "中文"}
        };

        final Runnable[] triggerTranslate = new Runnable[1];
        triggerTranslate[0] = () -> {
            langFlow.removeAllViews();
            for (final String[] l : langs) {
                Button chip = ui.pillChip(l[1], l[0].equals(langHolder[0]));
                chip.setOnClickListener(v -> {
                    langHolder[0] = l[0];
                    MessengerSettings.setTranslateTargetLang(l[0]);
                    triggerTranslate[0].run();
                });
                langFlow.addView(chip);
            }
            final String targetLang = langHolder[0];
            outHeader.setText(MessengerI18n.t("Bản dịch (" + targetLang + ")", "Translation (" + targetLang + ")"));
            String cacheKey = targetLang + "|" + originalText;
            String cached = TRANSLATION_CACHE.get(cacheKey);
            if (cached != null) {
                translatedHolder[0] = cached;
                outBody.setText(cached);
                return;
            }
            outBody.setText(MessengerI18n.t("Đang dịch...", "Translating..."));
            NET_EXEC.submit(() -> {
                final String result = translateBlocking(originalText, targetLang);
                MAIN.post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed() || !dialog.isShowing()) return;
                    if (result != null && !result.isEmpty()) {
                        TRANSLATION_CACHE.put(cacheKey, result);
                        translatedHolder[0] = result;
                        outBody.setText(result);
                    } else {
                        outBody.setText(MessengerI18n.t(
                                "Không thể kết nối dịch vụ dịch. Kiểm tra mạng và thử lại.",
                                "Could not reach translation endpoint. Check connectivity and retry."));
                    }
                });
            });
        };

        triggerTranslate[0].run();
        dialog.setContentView(root);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - ui.dp(32), ui.dp(460));
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    /** Blocking HTTPS translation (strictly called on user tap on background executor). */
    static String translateBlocking(String text, String targetLang) {
        if (text == null || text.trim().isEmpty()) return null;
        String cleanLang = MessengerSettings.normalizeTranslateLang(targetLang);
        String clipped = text.length() > 1200 ? text.substring(0, 1200) : text;
        HttpURLConnection conn = null;
        try {
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
                    + URLEncoder.encode(cleanLang, "UTF-8")
                    + "&dt=t&q=" + URLEncoder.encode(clipped, "UTF-8");
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(6_000);
            conn.setReadTimeout(8_000);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() != 200) return null;
            try (InputStream is = conn.getInputStream()) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                int total = 0;
                while ((n = is.read(buf)) != -1) {
                    total += n;
                    if (total > 256 * 1024) return null;
                    bos.write(buf, 0, n);
                }
                return parseGoogleTranslateJson(new String(bos.toByteArray(), StandardCharsets.UTF_8));
            }
        } catch (Throwable t) {
            MessengerLogger.w("translateBlocking failed: " + t.getMessage());
            return null;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    /** Pure-JVM JSON parser for Google Translate {@code translate_a/single} response arrays. */
    public static String parseGoogleTranslateJson(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            JSONArray root = new JSONArray(json);
            JSONArray sentences = root.optJSONArray(0);
            if (sentences == null || sentences.length() == 0) return null;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < sentences.length(); i++) {
                JSONArray seg = sentences.optJSONArray(i);
                if (seg != null && seg.length() > 0 && !seg.isNull(0)) {
                    String part = seg.optString(0, "");
                    if (!part.isEmpty()) sb.append(part);
                }
            }
            String res = sb.toString().trim();
            return res.isEmpty() ? null : res;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void copySensitive(Context ctx, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText("Messenger X0R Translation", text);
            if (Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) {}
    }

    private static int getStatusBarHeight(Context ctx) {
        try {
            int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) return ctx.getResources().getDimensionPixelSize(resId);
        } catch (Throwable ignored) {}
        return dp(ctx, 28);
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }

    static void clearTestState() {
        TRANSLATION_CACHE.clear();
        PINNED_BY_MSG_ID.clear();
        lastActionMsgId = "";
        lastActionText = "";
    }
}

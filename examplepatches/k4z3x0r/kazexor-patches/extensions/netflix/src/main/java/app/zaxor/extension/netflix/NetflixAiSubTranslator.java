/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAiSubTranslator.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Clean-room AI Dual-Subtitle Translator (OpenAI-compatible REST) + Inline Word Lookup + Study Auto-Pause + Aspect Zoom.
 *
 * <p>Uses a bounded 2-worker executor with DiscardOldestPolicy, deduplicates in-flight requests,
 * applies bounded retry backoff on transient errors instead of permanently caching empty strings,
 * and checks whether the subtitle cue is still active before applying translations.</p>
 */
public final class NetflixAiSubTranslator {

    private static final String PREF_API_KEY = "nf_ai_sub_api_key";
    private static final String PREF_TARGET_LANG = "nf_ai_sub_target_lang";
    private static final String PREF_ASPECT_MODE = "nf_player_aspect_mode";

    private static final int MAX_CONCURRENT_TRANSLATIONS = 2;
    private static final int MAX_QUEUED_TRANSLATIONS = 16;
    private static final int MAX_RETRIES_PER_CUE = 2;
    private static final long BASE_RETRY_BACKOFF_MS = 10_000L;

    private static final Map<String, String> TRANSLATION_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > 512;
                }
            }
    );

    private static final Set<String> IN_FLIGHT = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private static final class RetryState {
        final int failures;
        final long nextAllowedAtMs;

        RetryState(int failures, long nextAllowedAtMs) {
            this.failures = failures;
            this.nextAllowedAtMs = nextAllowedAtMs;
        }
    }

    private static final Map<String, RetryState> FAILURE_BACKOFF = new ConcurrentHashMap<>();

    private static final ExecutorService TRANSLATOR_POOL = new ThreadPoolExecutor(
            1,
            MAX_CONCURRENT_TRANSLATIONS,
            30L,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<Runnable>(MAX_QUEUED_TRANSLATIONS),
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "x0r-aisub");
                    t.setDaemon(true);
                    t.setPriority(Thread.MIN_PRIORITY + 1);
                    return t;
                }
            },
            new ThreadPoolExecutor.DiscardOldestPolicy()
    );

    private static volatile String lastActiveCue = "";
    private static volatile long lastStudyPauseMs = 0L;

    public static final String[] ASPECT_MODES = {"Fit", "Fill", "16:9", "18:9", "21:9", "120%", "135%"};

    private NetflixAiSubTranslator() {
    }

    public static String getLastActiveCue() {
        return lastActiveCue;
    }

    public static void recordActiveCue(String cue) {
        String prev = lastActiveCue;
        String next = cue == null ? "" : cue.trim();
        lastActiveCue = next;
        if (NetflixSettings.isActive(NetflixPatchFeature.STUDY_AUTO_PAUSE)
                && !prev.isEmpty()
                && next.isEmpty()) {
            long now = System.currentTimeMillis();
            if (now - lastStudyPauseMs > 600L) {
                lastStudyPauseMs = now;
                NetflixLogger.info("Study Auto-Pause triggered after subtitle cue");
                NetflixRuntime.pausePlaybackForStudy();
            }
        }
    }

    public static String translateIfCachedOrPrefetch(final String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.AI_SUB_TRANSLATOR)) {
            return text;
        }
        final String apiKey = NetflixSettings.getString(PREF_API_KEY, "");
        if (apiKey.isEmpty()) {
            return text;
        }
        final String trimmed = text.trim();
        final String lang = NetflixSettings.getString(PREF_TARGET_LANG, "vi");
        final String cacheKey = lang + ":" + trimmed;
        String cached = TRANSLATION_CACHE.get(cacheKey);
        if (cached != null && !cached.isEmpty()) {
            return text + "\n" + cached;
        }
        prefetchTranslation(trimmed, lang, apiKey, cacheKey);
        return text;
    }

    static boolean shouldAllowRetryForTest(String cacheKey, long nowMs) {
        RetryState state = FAILURE_BACKOFF.get(cacheKey);
        if (state == null) {
            return true;
        }
        if (state.failures >= MAX_RETRIES_PER_CUE) {
            return false;
        }
        return nowMs >= state.nextAllowedAtMs;
    }

    static void recordFailureForTest(String cacheKey, long nowMs) {
        RetryState prev = FAILURE_BACKOFF.get(cacheKey);
        int failures = prev == null ? 1 : prev.failures + 1;
        long backoff = BASE_RETRY_BACKOFF_MS * (1L << Math.min(3, failures - 1));
        FAILURE_BACKOFF.put(cacheKey, new RetryState(failures, nowMs + backoff));
    }

    static void resetCachesForTest() {
        TRANSLATION_CACHE.clear();
        IN_FLIGHT.clear();
        FAILURE_BACKOFF.clear();
        lastActiveCue = "";
    }

    private static void prefetchTranslation(final String source, final String lang, final String apiKey, final String cacheKey) {
        long now = System.currentTimeMillis();
        if (TRANSLATION_CACHE.containsKey(cacheKey) || !shouldAllowRetryForTest(cacheKey, now)) {
            return;
        }
        if (!IN_FLIGHT.add(cacheKey)) {
            return;
        }
        TRANSLATOR_POOL.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                boolean succeeded = false;
                try {
                    // Skip stale queued work if subtitle already advanced before request started.
                    String active = lastActiveCue;
                    if (!active.isEmpty() && !active.equals(source)) {
                        return;
                    }
                    URL url = new URL("https://api.openai.com/v1/chat/completions");
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(4500);
                    conn.setReadTimeout(4500);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setRequestProperty("Authorization", "Bearer " + apiKey);

                    JSONObject msg = new JSONObject();
                    msg.put("role", "user");
                    msg.put("content", "Translate concisely to " + lang + " (output translation only): " + source);
                    JSONArray messages = new JSONArray();
                    messages.put(msg);

                    JSONObject body = new JSONObject();
                    body.put("model", "gpt-4o-mini");
                    body.put("messages", messages);
                    body.put("max_tokens", 120);

                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    }
                    if (conn.getResponseCode() == 200) {
                        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = br.readLine()) != null) {
                                sb.append(line);
                            }
                            JSONObject json = new JSONObject(sb.toString());
                            String out = json.getJSONArray("choices").getJSONObject(0)
                                    .getJSONObject("message").getString("content").trim();
                            if (!out.isEmpty()) {
                                TRANSLATION_CACHE.put(cacheKey, out);
                                FAILURE_BACKOFF.remove(cacheKey);
                                succeeded = true;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    IN_FLIGHT.remove(cacheKey);
                    if (!succeeded && !TRANSLATION_CACHE.containsKey(cacheKey)) {
                        String active = lastActiveCue;
                        if (active.isEmpty() || active.equals(source)) {
                            recordFailureForTest(cacheKey, System.currentTimeMillis());
                        }
                    }
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        });
    }

    public static String getAspectMode() {
        return NetflixSettings.getString(PREF_ASPECT_MODE, "Fit");
    }

    public static String cycleAspectMode() {
        String cur = getAspectMode();
        int idx = 0;
        for (int i = 0; i < ASPECT_MODES.length; i++) {
            if (ASPECT_MODES[i].equals(cur)) {
                idx = (i + 1) % ASPECT_MODES.length;
                break;
            }
        }
        String next = ASPECT_MODES[idx];
        NetflixSettings.putString(PREF_ASPECT_MODE, next);
        return next;
    }

    public static float resolveAspectScale(String mode) {
        if ("18:9".equals(mode)) return 1.08f;
        if ("21:9".equals(mode)) return 1.18f;
        if ("120%".equals(mode)) return 1.20f;
        if ("135%".equals(mode)) return 1.35f;
        if ("Fill".equals(mode)) return 1.12f;
        return 1.0f;
    }

    public static void openWordLookupDialog(final Activity activity) {
        if (activity == null) {
            return;
        }
        String cue = lastActiveCue;
        if (cue.isEmpty()) {
            Toast.makeText(activity, NetflixI18n.t("Chưa có câu phụ đề nào đang phát.", "No active subtitle cue captured yet."), Toast.LENGTH_SHORT).show();
            return;
        }
        final String[] tokens = cue.replaceAll("[^\\p{L}\\p{N}'-]+", " ").trim().split("\\s+");
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("📖 Tra từ nhanh trong câu", "📖 Inline Word Lookup"))
                .setItems(tokens, (d, which) -> {
                    String word = tokens[which];
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://translate.google.com/?sl=auto&tl=vi&text=" + Uri.encode(word)));
                        activity.startActivity(intent);
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(NetflixI18n.t("Đóng", "Close"), null)
                .show();
    }

    public static void openTranslatorConfigDialog(final Activity activity) {
        if (activity == null) {
            return;
        }
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView hint = new TextView(activity);
        hint.setText(NetflixI18n.t(
                "Cấu hình API Key (OpenAI-compatible) & ngôn ngữ đích.\nLưu ý bảo mật: Khi bật, nội dung câu phụ đề đang xem sẽ được gửi tới api.openai.com để dịch (API Key chỉ lưu cục bộ trên máy).",
                "Configure OpenAI-compatible API Key & target language.\nPrivacy notice: When enabled, active subtitle lines are sent to api.openai.com for translation (API Key is stored locally on device only)."));
        root.addView(hint);

        final EditText etKey = new EditText(activity);
        etKey.setHint("sk-...");
        etKey.setText(NetflixSettings.getString(PREF_API_KEY, ""));
        etKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(etKey);

        final EditText etLang = new EditText(activity);
        etLang.setHint("vi / en / ja / ko");
        etLang.setText(NetflixSettings.getString(PREF_TARGET_LANG, "vi"));
        root.addView(etLang);

        new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("🤖 AI Dịch Phụ Đề Song Ngữ", "🤖 AI Subtitle Translator"))
                .setView(root)
                .setPositiveButton(NetflixI18n.t("Lưu", "Save"), (d, w) -> {
                    String key = etKey.getText().toString().trim();
                    NetflixSettings.putString(PREF_API_KEY, key);
                    String lang = etLang.getText().toString().trim();
                    NetflixSettings.putString(PREF_TARGET_LANG, lang.isEmpty() ? "vi" : lang);
                    NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AI_SUB_TRANSLATOR, !key.isEmpty());
                    Toast.makeText(activity, NetflixI18n.t("Đã lưu cấu hình AI Dịch Sub!", "AI Translator saved!"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(NetflixI18n.t("Hủy", "Cancel"), null)
                .show();
    }
}

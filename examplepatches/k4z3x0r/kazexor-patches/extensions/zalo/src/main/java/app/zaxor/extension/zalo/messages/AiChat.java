/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ChatInfoRows;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Per-chat AI replies through an OpenAI-compatible endpoint the user configures, sent with the
 * notification quick reply of {@link SmartAutoReply}. Off for every chat until picked in Chat info.
 */
public final class AiChat {
    private AiChat() { }

    private static final String TAG = "AiChat";
    // Separate file: the API key must stay out of settings backup and export.
    private static final String PREFS = "zaxor_ai";
    private static final String URL_KEY = "url";
    private static final String MODEL_KEY = "model";
    private static final String API_KEY = "key";
    private static final String PERSONA_KEY = "persona";
    private static final String MODE_PREFIX = "mode:";
    private static final String PERSONA_PREFIX = "persona:";
    private static final String DEFAULT_URL = "https://generativelanguage.googleapis.com/v1beta/openai";
    private static final String DEFAULT_MODEL = "gemini-flash-latest";
    private static final String DEFAULT_PERSONA =
        "Bạn là trợ lý trả lời tin nhắn Zalo. Trả lời ngắn, tự nhiên, cùng ngôn ngữ với người hỏi.";
    private static final int ROW_ID = 0x4e90;
    private static final int HISTORY_TURNS = 6;

    private static final AiChatCore.Limiter LIMITER = new AiChatCore.Limiter();
    private static final Map<String, List<String[]>> HISTORY = new ConcurrentHashMap<>();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "zaxor-ai-chat");
        thread.setDaemon(true);
        return thread;
    });

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String get(Context context, String key, String fallback) {
        String value = prefs(context).getString(key, "");
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private static String chatKey(String uid) {
        String account = ZaloEnv.currentAccount(Patch.SMART_AUTO_REPLY);
        return (account == null ? "" : account) + ":" + uid;
    }

    private static int mode(Context context, String chat) {
        return prefs(context).getInt(MODE_PREFIX + chat, AiChatCore.MODE_OFF);
    }

    static void reset() {
        LIMITER.clear();
        HISTORY.clear();
    }

    /** Removes the endpoint, key and every per-chat choice. */
    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
        reset();
    }

    /** True when AI is on for this chat, so the fixed away reply must stay quiet. */
    static boolean onNotification(Context context, String convId, Notification notification,
            Notification.Action reply) {
        String chat = chatKey(convId);
        int mode = mode(context, chat);
        if (mode == AiChatCore.MODE_OFF) return false;
        // Without a usable endpoint and key the away reply keeps working.
        String url = AiChatCore.endpoint(get(context, URL_KEY, DEFAULT_URL));
        String key = get(context, API_KEY, "");
        if (url == null || key.isEmpty()) return false;
        CharSequence extra = notification.extras == null ? null
            : notification.extras.getCharSequence(Notification.EXTRA_TEXT);
        String text = extra == null ? "" : extra.toString();
        if (!AiChatCore.triggers(mode, text)) return true;
        if (!LIMITER.acquire(chat, text, SystemClock.elapsedRealtime())) return true;

        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            String sent = null;
            try {
                List<String[]> history = HISTORY.containsKey(chat) ? HISTORY.get(chat) : new ArrayList<>();
                String persona = get(app, PERSONA_PREFIX + chat, get(app, PERSONA_KEY, DEFAULT_PERSONA));
                String answer = AiChatCore.complete(url, key,
                    AiChatCore.requestBody(get(app, MODEL_KEY, DEFAULT_MODEL), persona, history, text));
                // The user may have switched the chat off while the request was running.
                if (mode(app, chat) == AiChatCore.MODE_OFF) return;
                SmartAutoReply.send(app, reply, answer);
                sent = answer;
                Hits.smartAutoReply();
                List<String[]> next = new ArrayList<>(history);
                next.add(new String[] { "user", text });
                next.add(new String[] { "assistant", answer });
                while (next.size() > HISTORY_TURNS) next.remove(0);
                HISTORY.put(chat, next);
            } catch (Throwable failure) {
                ZaxorLog.w(Patch.SMART_AUTO_REPLY, TAG, "AI reply failed", failure);
            } finally {
                LIMITER.release(chat, sent);
            }
        });
        return true;
    }

    private static String modeLabel(int mode, boolean vi) {
        if (mode == AiChatCore.MODE_MENTION) return vi ? "Chỉ khi có @ai" : "Only on @ai";
        if (mode == AiChatCore.MODE_ALWAYS) return vi ? "Luôn trả lời" : "Always reply";
        return vi ? "Tắt" : "Off";
    }

    /** Called from {@code ChatInfoRows} once SmartAutoReplyPatch registers it. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.SMART_AUTO_REPLY; }

            @Override public int[] ids() { return new int[] { ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                if (chat.type != 1 && chat.type != 2) return;
                Context context = ZaloEnv.appContext(Patch.SMART_AUTO_REPLY);
                boolean vi = ZaloEnv.isVietnamese(Patch.SMART_AUTO_REPLY, context);
                rows.add(new ChatInfoRows.Row(ROW_ID, 0, 0, vi ? "AI trả lời" : "AI replies",
                    modeLabel(mode(context, chatKey(chat.uid)), vi), null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                pickMode(chat);
                return false;
            }
        });
    }

    private static void pickMode(ChatInfoRows.Chat chat) {
        Context context = ZaloEnv.appContext(Patch.SMART_AUTO_REPLY);
        boolean vi = ZaloEnv.isVietnamese(Patch.SMART_AUTO_REPLY, context);
        boolean dark = ZaloUi.isDarkMode(context);
        String key = chatKey(chat.uid);
        String[] options = {
            modeLabel(AiChatCore.MODE_OFF, vi),
            modeLabel(AiChatCore.MODE_MENTION, vi),
            modeLabel(AiChatCore.MODE_ALWAYS, vi),
            vi ? "Tính cách riêng cho đoạn chat này" : "Persona for this chat",
        };
        ZaloUi.showGlassSingleChoice(context, vi ? "AI trả lời" : "AI replies",
            vi ? "Chỉ trả lời khi Zalo hiện thông báo" : "Replies only when Zalo posts a notification",
            options, mode(context, key), which -> {
                if (which == 3) {
                    edit(context, vi ? "Tính cách AI" : "AI persona",
                        vi ? "Để trống để dùng cấu hình chung" : "Empty uses the global persona",
                        PERSONA_PREFIX + key, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                        null);
                    return;
                }
                Runnable apply = () -> {
                    prefs(context).edit().putInt(MODE_PREFIX + key, which).apply();
                    chat.refresh();
                };
                if (which == AiChatCore.MODE_OFF) {
                    apply.run();
                    return;
                }
                ZaloUi.confirm(context, dark, vi ? "Bật AI cho đoạn chat này?" : "Turn AI on for this chat?",
                    vi ? "Tin nhắn trong đoạn chat sẽ được gửi tới nhà cung cấp AI đã cấu hình, và câu trả lời được gửi bằng tài khoản của bạn."
                        : "Messages in this chat go to your AI provider, and replies are sent from your account.",
                    vi ? "Hủy" : "Cancel", vi ? "Bật" : "Turn on", null, apply);
            });
    }

    private static void edit(Context context, String title, String subtitle, String key, int inputType,
            Runnable onSaved) {
        boolean secret = API_KEY.equals(key);
        ZaloUi.showGlassInput(context, title, subtitle, "", secret ? "" : prefs(context).getString(key, ""),
            inputType, 2000, "OK", text -> {
                prefs(context).edit().putString(key, text == null ? "" : text.trim()).apply();
                if (onSaved != null) onSaved.run();
            });
    }

    /** AI rows under Settings &gt; Smart auto-reply. */
    public static void addSettingsRows(LinearLayout group, Context context, boolean dark, boolean vi) {
        int plain = InputType.TYPE_CLASS_TEXT;
        addRow(group, context, dark, vi ? "AI: Địa chỉ API" : "AI: API base URL", URL_KEY, DEFAULT_URL,
            "https://… (http: localhost)", plain);
        addRow(group, context, dark, "AI: Model", MODEL_KEY, DEFAULT_MODEL, "OpenAI-compatible", plain);
        addRow(group, context, dark, "AI: API key", API_KEY, "",
            vi ? "Nhập key mới, để trống để xóa" : "Enter a new key, empty removes it",
            plain | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        addRow(group, context, dark, vi ? "AI: Tính cách chung" : "AI: Persona", PERSONA_KEY, DEFAULT_PERSONA,
            vi ? "Xưng hô, ngôn ngữ, giọng điệu" : "Tone, language, form of address",
            plain | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        View test = ZaloUi.row(context, vi ? "AI: Gửi thử một câu" : "AI: Send a test question",
            ZaloUi.zdsIcon(context, "chat", dark), true, dark, null);
        test.setOnClickListener(v -> ZaloUi.showGlassInput(context, vi ? "Thử AI" : "Test AI",
            vi ? "Không gửi vào đoạn chat nào" : "Nothing is sent to a chat", "2+3?", "", plain, 500, "OK",
            text -> test(context.getApplicationContext(), text)));
        group.addView(test);
    }

    private static void addRow(LinearLayout group, Context context, boolean dark, String title, String key,
            String fallback, String help, int inputType) {
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "edit_text", dark), true, dark, null);
        Runnable note = () -> {
            String value = get(context, key, fallback);
            if (API_KEY.equals(key)) value = value.isEmpty() ? "—" : "••••••";
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, value, dark);
        };
        note.run();
        row.setOnClickListener(v -> edit(context, title, help, key, inputType, note));
        group.addView(row);
    }

    private static void test(Context app, String text) {
        String url = AiChatCore.endpoint(get(app, URL_KEY, DEFAULT_URL));
        EXECUTOR.execute(() -> {
            String result;
            try {
                if (url == null) throw new IllegalStateException("URL: https, or http://localhost");
                result = AiChatCore.complete(url, get(app, API_KEY, ""), AiChatCore.requestBody(
                    get(app, MODEL_KEY, DEFAULT_MODEL), get(app, PERSONA_KEY, DEFAULT_PERSONA),
                    new ArrayList<>(), text));
            } catch (Exception failure) {
                result = "AI: " + failure.getMessage();
            }
            String shown = result;
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(app, shown, Toast.LENGTH_LONG).show());
        });
    }
}

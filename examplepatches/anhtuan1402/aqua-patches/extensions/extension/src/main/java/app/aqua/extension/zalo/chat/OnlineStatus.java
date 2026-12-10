package app.aqua.extension.zalo.chat;

import android.os.Bundle;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/** Private online status: masks our own presence while still showing peers online. */
@SuppressWarnings("unused")
public final class OnlineStatus {
    private static final String TAG = "AquaOnlineStatus";

    private OnlineStatus() { }

    private static final Object ONLINE_LOCK = new Object();
    private static final Set<String> ONLINE_USERS = new HashSet<>();
    private static final WeakHashMap<TextView, ChatPresence> CHAT_SUBTITLES = new WeakHashMap<>();
    private static final WeakHashMap<Object, String> CHAT_TARGETS = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> CHAT_REFRESH = new ThreadLocal<>();

    private static long onlineObservedAt;
    private static long lastChatRefresh;
    private static long lastChatAttempt;
    private static String onlineAccount;

    public static boolean shouldFetchOnlineStatus() {
        return isOnlineHidden() || originalOnlineSharing();
    }

    public static void traceOnlineResponse(JSONObject data) {
        // Diagnostic hook point kept for parity with bytecode patch.
    }

    public static void traceLastSeenResponse(JSONObject data) {
        // Diagnostic hook point kept for parity with bytecode patch.
    }

    public static void traceFriendListResponse(JSONObject data) {
        // Diagnostic hook point kept for parity with bytecode patch.
    }

    public static void updateChatOnlineUsers(JSONObject data) {
        Set<String> onlineUsers = new HashSet<>();
        JSONArray onlines = data == null ? null : data.optJSONArray("onlines");
        if (onlines != null) {
            for (int index = 0; index < onlines.length(); index++) {
                JSONObject entry = onlines.optJSONObject(index);
                if (entry == null) continue;
                String userId = entry.optString("userId");
                if (!TextUtils.isEmpty(userId)) onlineUsers.add(userId);
            }
        }
        ArrayList<TextView> views;
        synchronized (ONLINE_LOCK) {
            ONLINE_USERS.clear();
            ONLINE_USERS.addAll(onlineUsers);
            onlineObservedAt = SystemClock.elapsedRealtime();
            onlineAccount = ZaloEnv.currentAccount();
            views = new ArrayList<>(CHAT_SUBTITLES.keySet());
        }
        for (TextView view : views) {
            ChatPresence presence;
            synchronized (ONLINE_LOCK) {
                presence = CHAT_SUBTITLES.get(view);
            }
            if (presence != null) view.post(presence::render);
        }
    }

    public static void setChatPresenceTarget(Object chatView, Bundle arguments) {
        String userId = arguments == null ? null : arguments.getString("extra_chat_profile_uid");
        synchronized (ONLINE_LOCK) {
            if (TextUtils.isEmpty(userId)) CHAT_TARGETS.remove(chatView);
            else CHAT_TARGETS.put(chatView, userId);
        }
    }

    public static void bindChatSubtitle(Object chatView, TextView subtitle) {
        if (subtitle == null) return;
        synchronized (ONLINE_LOCK) {
            String userId = CHAT_TARGETS.get(chatView);
            ChatPresence presence = CHAT_SUBTITLES.get(subtitle);
            if (presence == null) {
                presence = new ChatPresence(subtitle);
                CHAT_SUBTITLES.put(subtitle, presence);
            }
            presence.userId = userId;
            presence.start();
        }
    }

    public static boolean isChatOnlineRefresh() {
        return Boolean.TRUE.equals(CHAT_REFRESH.get());
    }

    public static long onlineRefreshInterval() {
        return isChatOnlineRefresh() ? 10000L : 60000L;
    }

    public static void traceChatOnlineDispatch() {
        if (isChatOnlineRefresh()) {
            lastChatRefresh = SystemClock.elapsedRealtime();
        }
    }

    public static void traceChatOnlineGate(Object repository) {
        // Diagnostic hook point kept for parity with bytecode patch.
    }

    public static boolean retainChatOnlineSubtitle(TextView subtitle) {
        ChatPresence presence;
        synchronized (ONLINE_LOCK) {
            presence = CHAT_SUBTITLES.get(subtitle);
        }
        return presence != null && presence.render(true);
    }

    private static final class ChatPresence implements Runnable, View.OnAttachStateChangeListener {
        private final WeakReference<TextView> view;
        private final Object marker = new Object();
        private String userId;
        private boolean scheduled;

        private ChatPresence(TextView subtitle) {
            view = new WeakReference<>(subtitle);
            subtitle.addOnAttachStateChangeListener(this);
        }

        private void start() {
            TextView subtitle = view.get();
            if (subtitle == null || scheduled || !subtitle.isAttachedToWindow()) return;
            scheduled = true;
            subtitle.post(this);
        }

        @Override
        public void onViewAttachedToWindow(View attachedView) {
            start();
        }

        @Override
        public void onViewDetachedFromWindow(View detachedView) {
            detachedView.removeCallbacks(this);
            scheduled = false;
        }

        private void render() {
            render(false);
        }

        private boolean render(boolean nativeClear) {
            TextView subtitle = view.get();
            if (subtitle == null) return false;
            boolean online;
            synchronized (ONLINE_LOCK) {
                online = userId != null && ONLINE_USERS.contains(userId)
                    && onlineObservedAt > 0
                    && SystemClock.elapsedRealtime() - onlineObservedAt < 90000
                    && onlineAccount != null && onlineAccount.equals(ZaloEnv.currentAccount());
            }
            CharSequence text = subtitle.getText();
            boolean managed = text instanceof Spanned
                && ((Spanned) text).getSpanStart(marker) >= 0;
            if (isOnlineHidden() && online && (nativeClear || TextUtils.isEmpty(text) || managed)) {
                SpannableString label = new SpannableString(
                    ZaloEnv.isVietnamese(subtitle.getContext()) ? "Đang hoạt động" : "Online");
                label.setSpan(marker, 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (!managed) subtitle.setText(label, TextView.BufferType.SPANNABLE);
                subtitle.setVisibility(View.VISIBLE);
                return true;
            } else if (managed) {
                subtitle.setText("");
                subtitle.setVisibility(View.GONE);
            }
            return false;
        }

        @Override
        public void run() {
            TextView subtitle = view.get();
            if (subtitle == null) return;
            render();
            if (!subtitle.isAttachedToWindow()) {
                scheduled = false;
                return;
            }
            if (!TextUtils.isEmpty(userId) && isOnlineHidden()
                && subtitle.getWindowVisibility() == View.VISIBLE && subtitle.hasWindowFocus()
                && subtitle.getRootView().isShown()) {
                long now = SystemClock.elapsedRealtime();
                if ((lastChatRefresh == 0 || now - lastChatRefresh > 10000)
                    && (lastChatAttempt == 0 || now - lastChatAttempt > 5000)) {
                    lastChatAttempt = now;
                    CHAT_REFRESH.set(true);
                    try {
                        requestChatOnlineList();
                    } catch (LinkageError | RuntimeException failure) {
                        Log.w(TAG, "Chat online refresh unavailable", failure);
                    } finally {
                        CHAT_REFRESH.remove();
                    }
                }
            }
            scheduled = true;
            subtitle.postDelayed(this, 2000);
        }
    }

    public static int mapOnlineState(int state) {
        return state == 103 && isOnlineHidden() ? 102 : state;
    }

    static boolean isOnlineHidden() {
        return AquaPrefs.bool(ZaloEnv.appContext(), AquaPrefs.HIDE_ONLINE_STATUS, AquaPrefs.DEFAULT_HIDE_ONLINE_STATUS);
    }

    // Bridge stubs: ViewOnlineStatusPrivatelyPatch replaces these bodies with calls into Zalo,
    // so their names and signatures must not change.

    public static void requestChatOnlineList() {
        throw new IllegalStateException("Chat online request bridge was not patched");
    }

    public static void publishOnlineState(int state) {
        throw new IllegalStateException("Online state bridge was not patched");
    }

    public static boolean originalOnlineSharing() {
        return false;
    }

    public static void applyOriginalOnlineSharing(boolean enabled) {
        throw new IllegalStateException("Online sharing setter bridge was not patched");
    }

    public static boolean isOnlinePatchAvailable() {
        return false;
    }
}

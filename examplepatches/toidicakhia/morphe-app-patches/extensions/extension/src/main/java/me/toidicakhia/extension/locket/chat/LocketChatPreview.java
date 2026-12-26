package me.toidicakhia.extension.locket.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.accessibility.AccessibilityNodeInfo;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketFriendExtras;
import me.toidicakhia.extension.locket.friends.LocketFriendInfo;
import me.toidicakhia.extension.locket.friends.LocketFriendRows;
import me.toidicakhia.extension.locket.friends.LocketPins;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Long-press (hold ~450ms) on a conversation row in the Chat inbox to preview
 * its messages in a dialog without opening the chat or marking it as seen.
 */
@SuppressWarnings("unused")
public final class LocketChatPreview {
    private static final String TAG = "LocketChatPreview";
    private static final long HOLD_DELAY_MS = 450L;
    private static final float MAX_ROW_HEIGHT_DP = 180f;
    private static volatile Handler cachedMainHandler;
    private static final AtomicBoolean LIFECYCLE_REGISTERED = new AtomicBoolean(false);
    private static final WeakHashMap<Activity, ChatPreviewCallbackHandler> HANDLERS = new WeakHashMap<>();

    public static final class ConvoSnapshot {
        public final String id;
        public final String peerUid;
        public final String peerName;
        public final String latestBody;
        public final long timestampMs;
        public final boolean unread;

        ConvoSnapshot(String id, String peerUid, String peerName, String latestBody, long timestampMs, boolean unread) {
            this.id = id == null ? "" : id;
            this.peerUid = peerUid == null ? "" : peerUid;
            this.peerName = peerName == null ? "" : peerName;
            this.latestBody = latestBody == null ? "" : latestBody;
            this.timestampMs = timestampMs;
            this.unread = unread;
        }
    }

    private static volatile List<ConvoSnapshot> latestConversations = Collections.emptyList();

    private LocketChatPreview() {}

    /** Hooked on Lkg4;-><init>(Ljava/util/List;ZZLrw3;Z)V (DirectInboxState). */
    public static void onInboxConversations(Object listObj) {
        if (!(listObj instanceof List<?>)) return;
        try {
            List<?> raw = (List<?>) listObj;
            List<ConvoSnapshot> parsed = new ArrayList<>(raw.size());
            boolean recordMoments = LocketSettings.isFriendLastSendActive();
            Context appCtx = recordMoments ? LocketSettings.getAppContext() : null;
            List<LocketFriendExtras.FriendMomentEntry> momentBatch =
                    (recordMoments && appCtx != null) ? new ArrayList<>() : null;
            for (Object item : raw) {
                if (item == null) continue;
                String id = readString(item, "a");
                String peerUid = readString(item, "b");
                Object latestMsg = readObject(item, "c");
                // 2.5.2 qe4: d = unread_count, e = isRead. The latest
                // message timestamp lives in ig4.d (DirectTimestamp
                // seconds in field "a", nanos in "b").
                boolean unread = readUnreadFlag(item);
                long ts = readDirectTimestampMs(latestMsg);
                String body = extractMessageText(latestMsg, id, peerUid);
                LocketFriendInfo.UserRecord user = LocketFriendInfo.findByUid(peerUid);
                String peerName = user != null ? user.displayName() : peerUid;
                parsed.add(new ConvoSnapshot(id, peerUid, peerName, body, ts, unread));
                if (momentBatch != null && ts > 0L && peerUid != null && !peerUid.isEmpty()) {
                    momentBatch.add(new LocketFriendExtras.FriendMomentEntry(peerUid, peerName, ts));
                }
            }
            if (momentBatch != null && !momentBatch.isEmpty()) {
                LocketFriendExtras.recordFriendMoments(appCtx, momentBatch);
            }
            latestConversations = parsed;
        } catch (Throwable t) {
            LocketLogger.d(TAG, "onInboxConversations skipped: " + t.getMessage());
        }
    }

    public static void install(Activity activity) {
        if (activity == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        final Window.Callback original = window.getCallback();
        if (original == null) return;
        if (isAlreadyWrapped(original)) {
            return;
        }

        ensureLifecycleRegistered(activity);
        float slop = 24f * activity.getResources().getDisplayMetrics().density;
        ChatPreviewCallbackHandler handler = new ChatPreviewCallbackHandler(activity, original, slop);
        Window.Callback wrapped = (Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(), new Class<?>[] {Window.Callback.class}, handler);
        synchronized (HANDLERS) {
            ChatPreviewCallbackHandler prev = HANDLERS.put(activity, handler);
            if (prev != null) {
                prev.cancelPending();
            }
        }
        window.setCallback(wrapped);
    }

    static boolean isAlreadyWrapped(Window.Callback callback) {
        if (callback == null || !Proxy.isProxyClass(callback.getClass())) {
            return false;
        }
        return Proxy.getInvocationHandler(callback) instanceof ChatPreviewCallbackHandler;
    }

    private static void ensureLifecycleRegistered(Activity activity) {
        if (!LIFECYCLE_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        Application app = activity.getApplication();
        if (app == null) {
            LIFECYCLE_REGISTERED.set(false);
            return;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity a, Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(Activity a) {}

            @Override
            public void onActivityResumed(Activity a) {}

            @Override
            public void onActivityPaused(Activity a) {
                cancelPendingFor(a, false);
            }

            @Override
            public void onActivityStopped(Activity a) {}

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity a) {
                cancelPendingFor(a, true);
            }
        });
    }

    private static void cancelPendingFor(Activity activity, boolean remove) {
        if (activity == null) return;
        ChatPreviewCallbackHandler handler;
        synchronized (HANDLERS) {
            handler = remove ? HANDLERS.remove(activity) : HANDLERS.get(activity);
        }
        if (handler != null) {
            handler.cancelPending();
        }
    }

    private static Handler mainHandler() {
        Handler h = cachedMainHandler;
        if (h == null) {
            try {
                Looper looper = Looper.getMainLooper();
                if (looper != null) {
                    h = new Handler(looper);
                    cachedMainHandler = h;
                }
            } catch (Throwable ignored) {
            }
        }
        return h;
    }

    private static final class ChatPreviewCallbackHandler implements InvocationHandler {
        private final WeakReference<Activity> activityRef;
        private final Window.Callback original;
        private final float slop;
        private final float[] downPos = new float[2];
        private boolean triggered;
        private Runnable pendingHold;

        ChatPreviewCallbackHandler(Activity activity, Window.Callback original, float slop) {
            this.activityRef = new WeakReference<>(activity);
            this.original = original;
            this.slop = slop;
        }

        void cancelPending() {
            if (pendingHold != null) {
                Handler h = mainHandler();
                if (h != null) {
                    h.removeCallbacks(pendingHold);
                }
                pendingHold = null;
            }
            triggered = false;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName())
                    && args != null
                    && args.length == 1
                    && args[0] instanceof MotionEvent
                    && !LocketSettings.isPaused()
                    && !latestConversations.isEmpty()) {
                MotionEvent ev = (MotionEvent) args[0];
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downPos[0] = ev.getRawX();
                    downPos[1] = ev.getRawY();
                    triggered = false;
                    Handler h = mainHandler();
                    if (h != null) {
                        if (pendingHold != null) {
                            h.removeCallbacks(pendingHold);
                        }
                        final float holdX = downPos[0];
                        final float holdY = downPos[1];
                        pendingHold = () -> {
                            pendingHold = null;
                            Activity activity = activityRef.get();
                            if (activity == null
                                    || LocketSettings.isPaused()
                                    || !LocketUiKit.isActivityAlive(activity)) {
                                return;
                            }
                            ConvoSnapshot hit = hitTestConversation(activity, holdX, holdY);
                            if (hit != null) {
                                triggered = true;
                                long now = SystemClock.uptimeMillis();
                                MotionEvent cancel =
                                        MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, holdX, holdY, 0);
                                try {
                                    original.dispatchTouchEvent(cancel);
                                } finally {
                                    cancel.recycle();
                                }
                                showPreviewDialog(activity, hit);
                            }
                        };
                        h.postDelayed(pendingHold, HOLD_DELAY_MS);
                    }
                } else if (action == MotionEvent.ACTION_MOVE) {
                    if (Math.hypot(ev.getRawX() - downPos[0], ev.getRawY() - downPos[1]) > slop) {
                        if (pendingHold != null) {
                            Handler h = mainHandler();
                            if (h != null) {
                                h.removeCallbacks(pendingHold);
                            }
                            pendingHold = null;
                        }
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    if (pendingHold != null) {
                        Handler h = mainHandler();
                        if (h != null) {
                            h.removeCallbacks(pendingHold);
                        }
                        pendingHold = null;
                    }
                    if (triggered) {
                        triggered = false;
                        return Boolean.TRUE;
                    }
                }
            }
            try {
                return method.invoke(original, args);
            } catch (InvocationTargetException ite) {
                throw ite.getCause() != null ? ite.getCause() : ite;
            }
        }
    }

    private static ConvoSnapshot hitTestConversation(Activity activity, float rawX, float rawY) {
        try {
            Window window = activity.getWindow();
            if (window == null) return null;
            View decor = window.getDecorView();
            if (decor == null) return null;
            AccessibilityNodeInfo root = decor.createAccessibilityNodeInfo();
            if (root == null) return null;
            try {
                float density = activity.getResources().getDisplayMetrics().density;
                int maxRowHeightPx = Math.max(120, Math.round(MAX_ROW_HEIGHT_DP * density));
                int x = Math.round(rawX);
                int y = Math.round(rawY);
                List<String> textsAtRow = new ArrayList<>();
                boolean[] flags = new boolean[2]; // [0] = hitShutter, [1] = sawInboxMarker
                collectRowTexts(root, x, y, maxRowHeightPx, textsAtRow, flags);
                if (flags[0] || textsAtRow.isEmpty()) {
                    return null;
                }
                return matchConversation(textsAtRow, latestConversations, flags[1]);
            } finally {
                root.recycle();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static ConvoSnapshot matchConversation(List<String> textsAtRow,
            List<ConvoSnapshot> conversations, boolean sawInboxMarker) {
        if (textsAtRow == null || textsAtRow.isEmpty() || conversations == null || conversations.isEmpty()) {
            return null;
        }
        for (ConvoSnapshot c : conversations) {
            if (c == null) continue;
            boolean matchedPeer = false;
            boolean matchedBody = false;
            for (String rawText : textsAtRow) {
                if (rawText == null) continue;
                String t = rawText.trim();
                if (t.isEmpty()) continue;
                if (!c.peerName.isEmpty() && t.equalsIgnoreCase(c.peerName.trim())) {
                    matchedPeer = true;
                }
                if (!c.latestBody.isEmpty()) {
                    String body = c.latestBody.trim();
                    if (t.equalsIgnoreCase(body) || (body.length() >= 3 && t.contains(body))) {
                        matchedBody = true;
                    }
                }
            }
            // Restrict activation to Chat inbox screen or rows matching both peer name and body.
            if (sawInboxMarker && (matchedPeer || matchedBody)) {
                return c;
            }
            if (matchedPeer && matchedBody) {
                return c;
            }
        }
        return null;
    }

    private static boolean isShutterControl(CharSequence desc) {
        if (desc == null || desc.length() == 0) return false;
        String lower = desc.toString().toLowerCase(Locale.ROOT);
        return lower.contains("shutter")
                || lower.contains("record")
                || lower.contains("capture")
                || lower.contains("camera");
    }

    private static boolean isInboxMarkerText(CharSequence cs) {
        if (cs == null || cs.length() == 0) return false;
        String lower = cs.toString().trim().toLowerCase(Locale.ROOT);
        return "messages".equals(lower)
                || "chat".equals(lower)
                || "inbox".equals(lower)
                || "direct".equals(lower)
                || lower.startsWith("messages (")
                || lower.startsWith("chats");
    }

    private static void collectRowTexts(AccessibilityNodeInfo node, int x, int y, int maxRowHeightPx,
            List<String> out, boolean[] flags) {
        if (node == null) return;
        try {
            CharSequence text = node.getText();
            CharSequence desc = node.getContentDescription();
            if (!flags[1] && (isInboxMarkerText(text) || isInboxMarkerText(desc))) {
                flags[1] = true;
            }
            Rect r = new Rect();
            node.getBoundsInScreen(r);
            boolean inside = !r.isEmpty() && r.left <= x && x <= r.right && y >= r.top && y <= r.bottom;
            if (inside && isShutterControl(desc)) {
                flags[0] = true;
                return;
            }
            if (inside && r.height() <= maxRowHeightPx) {
                if (text != null && text.length() > 0) {
                    out.add(text.toString());
                }
                if (node.getChildCount() > 0) {
                    collectSubtreeTexts(node, out, flags);
                    return;
                }
            }
            int childCount = node.getChildCount();
            for (int i = 0; i < childCount; i++) {
                AccessibilityNodeInfo child = node.getChild(i);
                if (child != null) {
                    try {
                        collectRowTexts(child, x, y, maxRowHeightPx, out, flags);
                    } finally {
                        child.recycle();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectSubtreeTexts(AccessibilityNodeInfo node, List<String> out, boolean[] flags) {
        if (node == null) return;
        int childCount = node.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                try {
                    CharSequence desc = child.getContentDescription();
                    if (isShutterControl(desc)) {
                        flags[0] = true;
                    }
                    CharSequence text = child.getText();
                    if (text != null && text.length() > 0) {
                        out.add(text.toString());
                    }
                    if (!flags[1] && (isInboxMarkerText(text) || isInboxMarkerText(desc))) {
                        flags[1] = true;
                    }
                    collectSubtreeTexts(child, out, flags);
                } finally {
                    child.recycle();
                }
            }
        }
    }

    private static void showPreviewDialog(Activity activity, ConvoSnapshot convo) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        LocketFriendInfo.UserRecord user = LocketFriendInfo.findByUid(convo.peerUid);
        StringBuilder msg = new StringBuilder();
        if (user != null && !user.username.isEmpty()) {
            msg.append("@").append(user.username).append(" · ").append(convo.peerUid).append("\n\n");
        } else if (!convo.peerUid.isEmpty()) {
            msg.append(LocketStrings.t("locket.uid_s", convo.peerUid)).append("\n\n");
        }
        msg.append(convo.latestBody.isEmpty()
                ? LocketStrings.t("locket.media_attachment_message")
                : convo.latestBody);
        if (convo.timestampMs > 0) {
            String time = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(new Date(convo.timestampMs));
            msg.append("\n\n").append(time);
        }
        msg.append("\n").append(convo.unread
                ? LocketStrings.t("locket.status_unread_not_marked_as_seen")
                : LocketStrings.t("locket.status_read"));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(LocketStrings.t("locket.chat_preview_s", convo.peerName))
                .setMessage(msg.toString())
                .setPositiveButton(LocketStrings.t("locket.close"), null);
        if (LocketSettings.PIN_FRIENDS.isActive() && !convo.peerUid.isEmpty()) {
            builder.setNeutralButton(
                    LocketStrings.t(LocketPins.isPinned(convo.peerUid) ? "locket.unpin" : "locket.pin_to_top"),
                    (dialog, which) -> LocketFriendRows.togglePin(activity, convo.peerUid, convo.peerName));
        }
        LocketUiKit.showIfAlive(activity, builder.create());
    }

    static String extractMessageText(Object mf4) {
        return extractMessageText(mf4, null, null);
    }

    static String extractMessageText(Object mf4, String convoId, String peerUid) {
        if (mf4 == null) return "";
        // DirectMessage (Lig4) string fields: pick the first non-ID human message body.
        // Exclude fallback field "b" which can hold message IDs or sender UIDs.
        for (String name : new String[] {"c", "e", "f", "g"}) {
            String s = readString(mf4, name);
            if (s != null) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()
                        && !trimmed.startsWith("http")
                        && trimmed.length() < 500
                        && (convoId == null || !trimmed.equals(convoId))
                        && (peerUid == null || !trimmed.equals(peerUid))) {
                    return trimmed;
                }
            }
        }
        return "";
    }

    private static Object readObject(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readString(Object obj, String field) {
        Object v = readObject(obj, field);
        return v instanceof String ? (String) v : null;
    }

    static long readDirectTimestampMs(Object latestMsg) {
        if (latestMsg == null) return 0L;
        try {
            Object tsObj = readObject(latestMsg, "d");
            if (tsObj == null) return 0L;
            long seconds = tsObj.getClass().getField("a").getLong(tsObj);
            if (seconds <= 0L) return 0L;
            // DirectTimestamp stores epoch seconds; values already in
            // millis (> ~2286 as seconds) are passed through.
            return seconds > 100_000_000_000L ? seconds : seconds * 1000L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    static boolean readUnreadFlag(Object obj) {
        if (obj == null) return false;
        try {
            Field f = obj.getClass().getField("e");
            if (f.getType() == boolean.class) {
                return !f.getBoolean(obj);
            }
            Object v = f.get(obj);
            if (v instanceof Boolean) {
                return !((Boolean) v);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static List<ConvoSnapshot> getLatestConversationsForTest() {
        return latestConversations;
    }

    static void clearForTest() {
        latestConversations = Collections.emptyList();
    }
}

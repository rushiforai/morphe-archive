package me.toidicakhia.extension.locket.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.accessibility.AccessibilityNodeInfo;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketFriendInfo;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Long-press (hold ~450ms) on a conversation row in the Chat inbox to preview
 * its messages in a dialog without opening the chat or marking it as seen.
 */
@SuppressWarnings("unused")
public final class LocketChatPreview {
    private static final String TAG = "LocketChatPreview";
    private static final long HOLD_DELAY_MS = 450L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static final class ConvoSnapshot {
        public final String id;
        public final String peerUid;
        public final String peerName;
        public final String latestBody;
        public final long timestampMs;
        public final boolean unread;

        ConvoSnapshot(String id, String peerUid, String peerName,
                      String latestBody, long timestampMs, boolean unread) {
            this.id = id == null ? "" : id;
            this.peerUid = peerUid == null ? "" : peerUid;
            this.peerName = peerName == null ? "" : peerName;
            this.latestBody = latestBody == null ? "" : latestBody;
            this.timestampMs = timestampMs;
            this.unread = unread;
        }
    }

    private static volatile List<ConvoSnapshot> latestConversations = Collections.emptyList();

    private LocketChatPreview() {
    }

    /** Hooked on Lkg4;-><init>(Ljava/util/List;ZZLrw3;Z)V (DirectInboxState). */
    public static void onInboxConversations(Object listObj) {
        if (!(listObj instanceof List<?>)) return;
        try {
            List<?> raw = (List<?>) listObj;
            List<ConvoSnapshot> parsed = new ArrayList<>(raw.size());
            for (Object item : raw) {
                if (item == null) continue;
                String id = readString(item, "a");
                String peerUid = readString(item, "b");
                Object latestMsg = readObject(item, "c");
                // 2.5.2 qe4: d = unread_count, e = isRead. The latest
                // message timestamp lives in ig4.d (DirectTimestamp
                // seconds in field "a", nanos in "b").
                boolean unread = !readBoolean(item, "e");
                long ts = readDirectTimestampMs(latestMsg);
                String body = extractMessageText(latestMsg);
                LocketFriendInfo.UserRecord user = LocketFriendInfo.findByUid(peerUid);
                String peerName = user != null ? user.displayName() : peerUid;
                parsed.add(new ConvoSnapshot(id, peerUid, peerName, body, ts, unread));
                if (ts > 0L && peerUid != null && !peerUid.isEmpty()
                        && LocketSettings.isFriendLastSendActive()) {
                    android.content.Context ctx = LocketSettings.getAppContext();
                    if (ctx != null) {
                        me.toidicakhia.extension.locket.friends.LocketFriendExtras
                                .recordFriendMoment(ctx, peerUid, peerName, ts);
                    }
                }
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

        final float slop = 24f * activity.getResources().getDisplayMetrics().density;
        final float[] downPos = new float[2];
        final boolean[] triggered = new boolean[1];
        final Runnable[] pendingHold = new Runnable[1];

        InvocationHandler handler = (proxy, method, args) -> {
            if ("dispatchTouchEvent".equals(method.getName())
                    && args != null && args.length == 1 && args[0] instanceof MotionEvent
                    && !LocketSettings.isPaused() && !latestConversations.isEmpty()) {
                MotionEvent ev = (MotionEvent) args[0];
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downPos[0] = ev.getRawX();
                    downPos[1] = ev.getRawY();
                    triggered[0] = false;
                    if (pendingHold[0] != null) {
                        MAIN.removeCallbacks(pendingHold[0]);
                    }
                    pendingHold[0] = () -> {
                        ConvoSnapshot hit = hitTestConversation(activity, downPos[0], downPos[1]);
                        if (hit != null) {
                            triggered[0] = true;
                            long now = SystemClock.uptimeMillis();
                            MotionEvent cancel = MotionEvent.obtain(
                                    now, now, MotionEvent.ACTION_CANCEL, downPos[0], downPos[1], 0);
                            try {
                                original.dispatchTouchEvent(cancel);
                            } finally {
                                cancel.recycle();
                            }
                            showPreviewDialog(activity, hit);
                        }
                    };
                    MAIN.postDelayed(pendingHold[0], HOLD_DELAY_MS);
                } else if (action == MotionEvent.ACTION_MOVE) {
                    if (Math.hypot(ev.getRawX() - downPos[0], ev.getRawY() - downPos[1]) > slop) {
                        if (pendingHold[0] != null) {
                            MAIN.removeCallbacks(pendingHold[0]);
                            pendingHold[0] = null;
                        }
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    if (pendingHold[0] != null) {
                        MAIN.removeCallbacks(pendingHold[0]);
                        pendingHold[0] = null;
                    }
                    if (triggered[0]) {
                        triggered[0] = false;
                        return Boolean.TRUE;
                    }
                }
            }
            try {
                return method.invoke(original, args);
            } catch (java.lang.reflect.InvocationTargetException ite) {
                throw ite.getCause() != null ? ite.getCause() : ite;
            }
        };

        Window.Callback wrapped = (Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class},
                handler);
        window.setCallback(wrapped);
    }

    private static ConvoSnapshot hitTestConversation(Activity activity, float rawX, float rawY) {
        if (Build.VERSION.SDK_INT < 21) return null;
        try {
            Window window = activity.getWindow();
            if (window == null) return null;
            View decor = window.getDecorView();
            AccessibilityNodeInfo root = decor.createAccessibilityNodeInfo();
            if (root == null) return null;
            List<String> textsAtRow = new ArrayList<>();
            collectRowTexts(root, Math.round(rawY), textsAtRow);
            root.recycle();
            if (textsAtRow.isEmpty()) return null;
            for (ConvoSnapshot c : latestConversations) {
                for (String t : textsAtRow) {
                    if ((!c.peerName.isEmpty() && t.equalsIgnoreCase(c.peerName))
                            || (!c.latestBody.isEmpty() && t.contains(c.latestBody))) {
                        return c;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void collectRowTexts(AccessibilityNodeInfo node, int y, List<String> out) {
        if (node == null) return;
        try {
            Rect r = new Rect();
            node.getBoundsInScreen(r);
            if (!r.isEmpty() && y >= r.top - 40 && y <= r.bottom + 40) {
                CharSequence text = node.getText();
                if (text != null && text.length() > 0) {
                    out.add(text.toString());
                }
            }
            for (int i = 0; i < node.getChildCount(); i++) {
                AccessibilityNodeInfo child = node.getChild(i);
                if (child != null) {
                    collectRowTexts(child, y, out);
                    child.recycle();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void showPreviewDialog(Activity activity, ConvoSnapshot convo) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        LocketFriendInfo.UserRecord user = LocketFriendInfo.findByUid(convo.peerUid);
        StringBuilder msg = new StringBuilder();
        if (user != null && !user.username.isEmpty()) {
            msg.append("@").append(user.username).append(" · ").append(convo.peerUid).append("\n\n");
        } else if (!convo.peerUid.isEmpty()) {
            msg.append("UID: ").append(convo.peerUid).append("\n\n");
        }
        msg.append(convo.latestBody.isEmpty() ? "(Media / attachment message)" : convo.latestBody);
        if (convo.timestampMs > 0) {
            String time = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                    .format(new Date(convo.timestampMs));
            msg.append("\n\n").append(time);
        }
        msg.append(convo.unread ? "\nStatus: Unread (not marked as seen)" : "\nStatus: Read");

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle("Chat Preview — " + convo.peerName)
                .setMessage(msg.toString())
                .setPositiveButton("Close", null);
        LocketUiKit.showIfAlive(activity, builder.create());
    }

    private static String extractMessageText(Object mf4) {
        if (mf4 == null) return "";
        // DirectMessage (Lig4) string fields: pick the first non-ID human message body.
        for (String name : new String[]{"c", "e", "f", "g", "b"}) {
            String s = readString(mf4, name);
            if (s != null && !s.trim().isEmpty() && !s.startsWith("http") && s.length() < 500) {
                return s.trim();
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

    private static long readDirectTimestampMs(Object latestMsg) {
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

    private static long readLong(Object obj, String field) {
        try {
            return obj.getClass().getField(field).getLong(obj);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static boolean readBoolean(Object obj, String field) {
        try {
            return obj.getClass().getField(field).getBoolean(obj);
        } catch (Throwable ignored) {
            return false;
        }
    }
}

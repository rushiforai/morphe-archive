package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Spotlight comment usernames: hooks the generic view binder (gy61.p) after each bind, extracts
 * posterUserId from CommentViewModel.toString() ("CommentViewModel(... comment=Comment(id=...,
 * posterUserId=<uuid>, ...)"), resolves the username through the captured IdentityDelegate
 * (h010.fetchSnapchatterInfos) and prepends " (username)" to the comment's creator badge/timestamp
 * TextView (R.id 0x7f0b075f, binder field t0).
 */
public final class SpotlightCommentsUsernames {
    private static final String TAG = "SnapTweaksCommentNames";
    private static final int CREATOR_BADGE_TIMESTAMP_ID = 0x7f0b075f;
    private static final int TAG_KEY = 0x7E57A001;
    private static final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SnapTweaksCommentNames");
        t.setDaemon(true);
        return t;
    });
    private static volatile Object identityDelegate;

    private SpotlightCommentsUsernames() {}

    /** h010.<init> tail hook: `h010 extends IdentityDelegate` is the concrete Java delegate. */
    public static void captureDelegate(Object delegate) {
        if (delegate == null || identityDelegate != null) return;
        try {
            identityDelegate = delegate;
            android.util.Log.i(TAG, "IdentityDelegate captured: " + delegate.getClass().getName());
        } catch (Throwable ignored) {
        }
    }

    /** gy61.p tail hook: called after a view binder finished binding prevModel to its itemView. */
    public static void onBound(Object binder, Object prevModel) {
        try {
            if (binder == null || prevModel == null) return;
            if (!Prefs.getBool(Prefs.SPOTLIGHT_COMMENT_USERNAME, false)) return;
            String text = String.valueOf(prevModel.toString());
            if (text == null || !text.startsWith("Comment")) return;
            int idx = text.indexOf("posterUserId=");
            if (idx < 0) return;
            String rest = text.substring(idx + "posterUserId=".length());
            int end = rest.length();
            int comma = rest.indexOf(',');
            if (comma >= 0 && comma < end) end = comma;
            int paren = rest.indexOf(')');
            if (paren >= 0 && paren < end) end = paren;
            final String posterUserId = rest.substring(0, end).trim();
            if (posterUserId.isEmpty() || "null".equalsIgnoreCase(posterUserId)) return;
            final View view = resolveView(binder);
            if (view == null) return;
            final TextView target = findTimestampView(binder, view);
            if (target == null) return;
            try {
                view.setTag(TAG_KEY, posterUserId);
            } catch (Throwable ignored) {
            }
            String cached = cache.get(posterUserId);
            if (cached != null) {
                applyUsername(view, target, posterUserId, cached);
                return;
            }
            executor.execute(() -> {
                String username = resolveUsername(posterUserId);
                if (username == null || username.isEmpty()) return;
                cache.put(posterUserId, username);
                main.post(() -> applyUsername(view, target, posterUserId, username));
            });
        } catch (Throwable ignored) {
        }
    }

    private static View resolveView(Object binder) {
        try {
            for (Class<?> c = binder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField("a");
                    f.setAccessible(true);
                    Object v = f.get(binder);
                    if (v instanceof View) return (View) v;
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method m = binder.getClass().getMethod("v");
            Object v = m.invoke(binder);
            if (v instanceof View) return (View) v;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static TextView findTimestampView(Object binder, View view) {
        try {
            View v = view.findViewById(CREATOR_BADGE_TIMESTAMP_ID);
            if (v instanceof TextView) return (TextView) v;
        } catch (Throwable ignored) {
        }
        try {
            for (Class<?> c = binder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField("t0");
                    f.setAccessible(true);
                    Object v = f.get(binder);
                    if (v instanceof TextView) return (TextView) v;
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void applyUsername(View view, TextView target, String posterUserId, String username) {
        try {
            if (view.getTag(TAG_KEY) == null || !posterUserId.equals(view.getTag(TAG_KEY))) return;
            CharSequence cur = target.getText();
            String s = cur == null ? "" : cur.toString();
            String marker = "(" + username + ")";
            if (s.contains(marker)) return;
            target.setText(Loc.t(" (") + username + Loc.t(")") + s);
        } catch (Throwable ignored) {
        }
    }

    private static String resolveUsername(String posterUserId) {
        try {
            Object delegate = identityDelegate;
            if (delegate == null) return null;
            byte[] idBytes = uuidBytes(posterUserId);
            if (idBytes == null) return null;
            Class<?> uuidClass = Class.forName("com.snapchat.client.messaging.UUID");
            Object uuid = uuidClass.getConstructor(byte[].class).newInstance((Object) idBytes);
            ArrayList<Object> ids = new ArrayList<>();
            ids.add(uuid);
            Method fetch = null;
            for (Class<?> c = delegate.getClass(); c != null && c != Object.class && fetch == null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    if (!"fetchSnapchatterInfos".equals(m.getName())) continue;
                    if (m.getParameterCount() == 2 || m.getParameterCount() == 1) {
                        fetch = m;
                        break;
                    }
                }
            }
            if (fetch == null) return null;
            fetch.setAccessible(true);
            Object result = fetch.getParameterCount() == 2
                    ? fetch.invoke(delegate, ids, Boolean.FALSE)
                    : fetch.invoke(delegate, ids);
            if (!(result instanceof Future)) return null;
            Object value = ((Future<?>) result).get(8, TimeUnit.SECONDS);
            if (!(value instanceof java.util.List)) return null;
            java.util.List<?> infos = (java.util.List<?>) value;
            if (infos.isEmpty() || infos.get(0) == null) return null;
            Object info = infos.get(0);
            Object uname = info.getClass().getMethod("getUsername").invoke(info);
            if (uname instanceof String) {
                String s = ((String) uname).trim();
                return s.isEmpty() ? null : s;
            }
            return null;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "username lookup failed for " + posterUserId + ": " + t);
            return null;
        }
    }

    private static byte[] uuidBytes(String s) {
        try {
            String clean = s.trim();
            if (clean.startsWith("{") && clean.endsWith("}")) clean = clean.substring(1, clean.length() - 1);
            if (clean.length() == 32 && clean.matches("[0-9a-fA-F]{32}")) {
                byte[] out = new byte[16];
                for (int i = 0; i < 16; i++) {
                    out[i] = (byte) Integer.parseInt(clean.substring(i * 2, i * 2 + 2), 16);
                }
                return out;
            }
            UUID u = UUID.fromString(clean);
            ByteBuffer bb = ByteBuffer.allocate(16);
            bb.putLong(u.getMostSignificantBits());
            bb.putLong(u.getLeastSignificantBits());
            return bb.array();
        } catch (Throwable t) {
            return null;
        }
    }
}

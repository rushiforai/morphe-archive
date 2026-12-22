/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.friends;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Captures deserialized Locket User objects (Lyc5) so the Friends list can
 * display @username + UID and tapping a friend opens a User Info dialog.
 */
@SuppressWarnings("unused")
public final class LocketFriendInfo {
    private static final String TAG = "LocketFriendInfo";
    private static final int VIRTUAL_ID_LIMIT = 400;
    private static final int MAX_CACHED_USERS = 1000;
    static final long LAYOUT_SCAN_DEBOUNCE_MS = 250L;
    private static final Map<Activity, InstallSession> SESSIONS = new WeakHashMap<>();
    private static volatile boolean lifecycleRegistered;
    private static volatile Handler cachedMainHandler;

    interface Scheduler {
        void removeCallbacks(Runnable runnable);

        void postDelayed(Runnable runnable, long delayMs);
    }

    static final class ScanDebouncer {
        private final Scheduler scheduler;
        private final long delayMs;
        private final Runnable scanTask;
        private boolean paused;
        private boolean cancelled;
        private boolean pending;

        ScanDebouncer(Scheduler scheduler, long delayMs, Runnable action) {
            this.scheduler = scheduler;
            this.delayMs = Math.max(0L, delayMs);
            this.scanTask = () -> {
                if (paused || cancelled) {
                    pending = false;
                    return;
                }
                pending = false;
                if (action != null) {
                    action.run();
                }
            };
        }

        void onLayout() {
            if (paused || cancelled || scheduler == null) {
                return;
            }
            scheduler.removeCallbacks(scanTask);
            pending = true;
            scheduler.postDelayed(scanTask, delayMs);
        }

        void onPause() {
            paused = true;
            cancelPending();
        }

        void onResume() {
            if (cancelled) {
                return;
            }
            paused = false;
        }

        void cancel() {
            cancelled = true;
            cancelPending();
        }

        void cancelPending() {
            pending = false;
            if (scheduler != null) {
                scheduler.removeCallbacks(scanTask);
            }
        }

        boolean isPending() {
            return pending;
        }

        boolean isPaused() {
            return paused;
        }

        boolean isCancelled() {
            return cancelled;
        }
    }

    private static final class InstallSession {
        final WeakReference<FrameLayout> decorRef;
        final ScanDebouncer debouncer;
        final ViewTreeObserver.OnGlobalLayoutListener layoutListener;
        ViewTreeObserver observedTree;
        View.OnAttachStateChangeListener attachListener;
        WeakReference<FrameLayout> badgeLayerRef = new WeakReference<>(null);
        WeakReference<View> badgeHostRef = new WeakReference<>(null);
        String lastBadgeSignature = "";
        String lastStateSignature = "";
        String lastErrorSignature = "";

        InstallSession(FrameLayout decor, ScanDebouncer debouncer) {
            this.decorRef = new WeakReference<>(decor);
            this.debouncer = debouncer;
            this.layoutListener = debouncer::onLayout;
        }

        void hideBadgeLayer() {
            FrameLayout layer = badgeLayerRef.get();
            if (layer != null) {
                layer.removeAllViews();
                layer.setVisibility(View.GONE);
            }
            lastBadgeSignature = "";
        }

        void detach() {
            debouncer.cancel();
            hideBadgeLayer();
            FrameLayout layer = badgeLayerRef.get();
            if (layer != null && layer.getParent() instanceof ViewGroup) {
                ((ViewGroup) layer.getParent()).removeView(layer);
            }
            badgeLayerRef = new WeakReference<>(null);
            badgeHostRef = new WeakReference<>(null);
            FrameLayout decor = decorRef.get();
            ViewTreeObserver vto = observedTree != null && observedTree.isAlive()
                    ? observedTree
                    : (decor != null ? decor.getViewTreeObserver() : null);
            if (vto != null && vto.isAlive()) {
                vto.removeOnGlobalLayoutListener(layoutListener);
            }
            observedTree = null;
            if (decor != null && attachListener != null) {
                decor.removeOnAttachStateChangeListener(attachListener);
            }
            attachListener = null;
        }
    }

    public static final class UserRecord {
        public final String uid;
        public final String firstName;
        public final String lastName;
        public final String username;
        public final String profilePictureUrl;
        public final String badge;
        public final String celebrity;
        public String originalDisplayName;

        UserRecord(String uid, String firstName, String lastName, String username, String profilePictureUrl,
                String badge, String celebrity) {
            this.uid = uid == null ? "" : uid;
            this.firstName = firstName == null ? "" : firstName;
            this.lastName = lastName == null ? "" : lastName;
            this.username = username == null ? "" : username;
            this.profilePictureUrl = profilePictureUrl == null ? "" : profilePictureUrl;
            this.badge = badge == null ? "" : badge;
            this.celebrity = celebrity == null ? "" : celebrity;
            this.originalDisplayName = displayName();
        }

        public String displayName() {
            String full = (firstName + " " + lastName).trim();
            if (!full.isEmpty()) return full;
            if (!username.isEmpty()) return "@" + username;
            return uid;
        }
    }

    private static final Map<String, UserRecord> BY_UID =
            Collections.synchronizedMap(new LinkedHashMap<String, UserRecord>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, UserRecord> eldest) {
                    return size() > MAX_CACHED_USERS;
                }
            });

    private LocketFriendInfo() {}

    /** Hooked on Lyc5;->c(Lwz3;)Ljava/lang/Object; and Llz3;->D(Ljava/lang/String;)Lmm0;. */
    public static void recordParsedUser(Object parsed) {
        if (parsed == null || LocketSettings.isPaused()) return;
        try {
            if ("km0".equals(parsed.getClass().getName())) {
                recordUser(readObject(parsed, "a"));
            } else {
                recordUser(parsed);
            }
        } catch (Throwable t) {
            LocketLogger.d(TAG, "recordParsedUser skipped: " + t.getMessage());
        }
    }

    public static void recordUser(Object user) {
        if (user == null || LocketSettings.isPaused()) return;
        try {
            String uid = readString(user, "a");
            if (uid == null || uid.isEmpty()) return;
            String first = readString(user, "b");
            String last = readString(user, "c");
            String cls = user.getClass().getName();
            String username;
            String picUrl;
            String badge;
            String celeb;
            if ("g21".equals(cls)) {
                // AuthProfileProjection: a uid, b first, c last, d temp,
                // e deleted, f username, g phone, h profile_picture_url, i birthday.
                username = unwrapFogString(user, "f");
                picUrl = unwrapFogString(user, "h");
                badge = "";
                celeb = "";
            } else {
                // ad5 (FetchedUser): e username, f profile_picture_url, h badge, i celebrity.
                username = unwrapFogString(user, "e");
                picUrl = unwrapFogString(user, "f");
                badge = unwrapFogString(user, "h");
                celeb = unwrapFogString(user, "i");
            }
            UserRecord baseRecord = new UserRecord(uid, first, last, username, picUrl, badge, celeb);
            String originalName = baseRecord.displayName();
            String nickname = LocketFriendExtras.resolveDisplayName(uid, originalName);
            UserRecord record = baseRecord;
            if (nickname != null && !nickname.equals(originalName)) {
                applyDisplayNickname(user, nickname);
                record = new UserRecord(uid, nickname, "", username, picUrl, badge, celeb);
            }
            record.originalDisplayName = originalName;
            BY_UID.put(uid, record);
        } catch (Throwable t) {
            LocketLogger.d(TAG, "recordUser skipped: " + t.getMessage());
        }
    }

    private static void applyDisplayNickname(Object user, String nickname) {
        try {
            Field first = user.getClass().getField("b");
            Field last = user.getClass().getField("c");
            if (first.getType() != String.class || last.getType() != String.class) {
                return;
            }
            first.setAccessible(true);
            last.setAccessible(true);
            first.set(user, nickname);
            last.set(user, "");
        } catch (Throwable ignored) {
        }
    }

    public static UserRecord findByUid(String uid) {
        return uid == null ? null : BY_UID.get(uid);
    }

    public static UserRecord findByDisplayName(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        String needle = text.trim().toLowerCase(Locale.ROOT);
        synchronized (BY_UID) {
            for (UserRecord u : BY_UID.values()) {
                if (u.displayName().toLowerCase(Locale.ROOT).equals(needle)
                        || (u.originalDisplayName != null
                                && u.originalDisplayName
                                        .toLowerCase(Locale.ROOT)
                                        .equals(needle))
                        || (!u.username.isEmpty()
                                && u.username.toLowerCase(Locale.ROOT).equals(needle))) {
                    return u;
                }
            }
        }
        return null;
    }

    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        android.view.Window window = activity.getWindow();
        if (window == null) return;
        android.view.View decorView = window.getDecorView();
        if (!(decorView instanceof FrameLayout)) return;
        registerLifecycleCallbacks(activity);
        FrameLayout decor = (FrameLayout) decorView;
        decor.post(() -> {
            InstallSession session = attachDebouncedListener(activity, decor);
            if (session != null) {
                session.debouncer.onLayout();
            }
        });
    }

    private static Handler mainHandler() {
        Handler h = cachedMainHandler;
        if (h == null) {
            try {
                Looper looper = Looper.getMainLooper();
                if (looper == null) {
                    return null;
                }
                h = new Handler(looper);
                cachedMainHandler = h;
            } catch (Throwable ignored) {
                // Pure-JVM unit tests have no Android Looper.
                return null;
            }
        }
        return h;
    }

    private static Scheduler createMainScheduler() {
        Handler h = mainHandler();
        if (h == null) {
            return null;
        }
        return new Scheduler() {
            @Override
            public void removeCallbacks(Runnable runnable) {
                h.removeCallbacks(runnable);
            }

            @Override
            public void postDelayed(Runnable runnable, long delayMs) {
                h.postDelayed(runnable, delayMs);
            }
        };
    }

    private static InstallSession attachDebouncedListener(Activity activity, FrameLayout decor) {
        if (activity == null
                || activity.isFinishing()
                || activity.isDestroyed()
                || decor == null
                || !decor.isAttachedToWindow()) {
            return null;
        }
        InstallSession previous;
        synchronized (SESSIONS) {
            InstallSession existing = SESSIONS.get(activity);
            if (existing != null && existing.decorRef.get() == decor && !existing.debouncer.isCancelled()) {
                return existing;
            }
            previous = existing;
            SESSIONS.remove(activity);
        }
        if (previous != null) {
            previous.detach();
        }
        Scheduler scheduler = createMainScheduler();
        if (scheduler == null) {
            return null;
        }
        final InstallSession[] sessionRef = new InstallSession[1];
        ScanDebouncer debouncer = new ScanDebouncer(scheduler, LAYOUT_SCAN_DEBOUNCE_MS, () -> {
            InstallSession current = sessionRef[0];
            if (current == null || activity.isFinishing() || activity.isDestroyed() || !decor.isAttachedToWindow()) {
                return;
            }
            syncFriendListBadges(activity, decor, current);
        });
        InstallSession session = new InstallSession(decor, debouncer);
        sessionRef[0] = session;
        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto == null || !vto.isAlive()) {
            debouncer.cancel();
            return null;
        }
        session.observedTree = vto;
        vto.addOnGlobalLayoutListener(session.layoutListener);
        View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}

            @Override
            public void onViewDetachedFromWindow(View v) {
                synchronized (SESSIONS) {
                    if (SESSIONS.get(activity) == session) {
                        SESSIONS.remove(activity);
                    }
                }
                session.detach();
            }
        };
        session.attachListener = attachListener;
        decor.addOnAttachStateChangeListener(attachListener);
        synchronized (SESSIONS) {
            SESSIONS.put(activity, session);
        }
        return session;
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (LocketFriendInfo.class) {
            if (lifecycleRegistered) {
                return;
            }
            lifecycleRegistered = true;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPaused(Activity paused) {
                if (paused == null) return;
                InstallSession session;
                synchronized (SESSIONS) {
                    session = SESSIONS.get(paused);
                }
                if (session != null) {
                    session.debouncer.onPause();
                }
            }

            @Override
            public void onActivityResumed(Activity resumed) {
                if (resumed == null) return;
                InstallSession session;
                synchronized (SESSIONS) {
                    session = SESSIONS.get(resumed);
                }
                if (session != null) {
                    session.debouncer.onResume();
                }
            }

            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed == null) return;
                InstallSession session;
                synchronized (SESSIONS) {
                    session = SESSIONS.remove(destroyed);
                }
                if (session != null) {
                    session.detach();
                }
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {}

            @Override
            public void onActivityStarted(Activity a) {}

            @Override
            public void onActivityStopped(Activity a) {}

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        });
    }

    private static void syncFriendListBadges(Activity activity, FrameLayout decor, InstallSession session) {
        if (LocketSettings.isPaused() || BY_UID.isEmpty()) {
            return;
        }
        try {
            View hostRoot = null;
            List<MatchedRow> matches = new ArrayList<>();
            for (View root : collectRootViews(decor)) {
                List<MatchedRow> local = new ArrayList<>();
                if (scanViewTree(root, local)) {
                    dedupeMatches(local);
                    hostRoot = root;
                    matches = local;
                    break;
                }
            }
            String state = BY_UID.size() + ":" + (hostRoot != null) + ":" + matches.size();
            if (!state.equals(session.lastStateSignature)) {
                session.lastStateSignature = state;
                LocketLogger.d(
                        TAG,
                        "friends-ui users=" + BY_UID.size() + " header=" + (hostRoot != null) + " matches="
                                + matches.size());
            }
            if (hostRoot == null || matches.isEmpty() || !(hostRoot instanceof ViewGroup)) {
                session.hideBadgeLayer();
                return;
            }
            FrameLayout badgeLayer = findOrCreateBadgeLayer(activity, hostRoot, session);
            if (badgeLayer == null) {
                return;
            }
            String sig = hostRoot.hashCode() + "|" + buildLayoutSignature(matches);
            if (sig.equals(session.lastBadgeSignature) && badgeLayer.getChildCount() == matches.size()) {
                return;
            }
            session.lastBadgeSignature = sig;
            badgeLayer.removeAllViews();
            if (badgeLayer.getVisibility() != View.VISIBLE) {
                badgeLayer.setVisibility(View.VISIBLE);
            }
            int[] loc = new int[2];
            hostRoot.getLocationOnScreen(loc);
            float d = activity.getResources().getDisplayMetrics().density;
            for (MatchedRow row : matches) {
                TextView chip = new TextView(activity);
                String label = (row.user.username.isEmpty() ? "" : "@" + row.user.username + " · ") + row.user.uid;
                chip.setText(label);
                chip.setTextSize(10.5f);
                chip.setTextColor(0xFFE8B84B);
                chip.setSingleLine(true);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xCC161616);
                bg.setCornerRadius(6 * d);
                chip.setBackground(bg);
                int padH = Math.round(6 * d);
                int padV = Math.round(2 * d);
                chip.setPadding(padH, padV, padH, padV);
                chip.setClickable(true);
                chip.setOnClickListener(v -> showUserInfoDialog(activity, row.user));
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.LEFT | Gravity.TOP);
                lp.leftMargin = Math.max(0, row.bounds.left - loc[0]);
                lp.topMargin = Math.max(0, row.bounds.bottom - loc[1]);
                badgeLayer.addView(chip, lp);
            }
        } catch (Throwable error) {
            String err = String.valueOf(error);
            if (!err.equals(session.lastErrorSignature)) {
                session.lastErrorSignature = err;
                LocketLogger.w(TAG, "syncFriendListBadges failed", error);
            }
        }
    }

    private static String buildLayoutSignature(List<MatchedRow> matches) {
        StringBuilder sb = new StringBuilder();
        for (MatchedRow row : matches) {
            sb.append(row.user.uid)
                    .append('@')
                    .append(row.bounds.left)
                    .append(',')
                    .append(row.bounds.top)
                    .append(',')
                    .append(row.bounds.right)
                    .append(',')
                    .append(row.bounds.bottom)
                    .append(';');
        }
        return sb.toString();
    }

    private static FrameLayout findOrCreateBadgeLayer(Activity activity, View hostRoot, InstallSession session) {
        FrameLayout existingLayer = session.badgeLayerRef.get();
        View existingHost = session.badgeHostRef.get();
        if (existingLayer != null && existingHost == hostRoot && existingLayer.getParent() == hostRoot) {
            return existingLayer;
        }
        if (existingLayer != null && existingLayer.getParent() instanceof ViewGroup) {
            ((ViewGroup) existingLayer.getParent()).removeView(existingLayer);
        }
        FrameLayout layer = new FrameLayout(activity);
        layer.setClickable(false);
        layer.setFocusable(false);
        ViewGroup root = (ViewGroup) hostRoot;
        ViewGroup.LayoutParams params = root instanceof FrameLayout
                ? new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                : new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        root.addView(layer, params);
        session.badgeLayerRef = new WeakReference<>(layer);
        session.badgeHostRef = new WeakReference<>(hostRoot);
        return layer;
    }

    private static final class MatchedRow {
        final UserRecord user;
        final Rect bounds;

        MatchedRow(UserRecord user, Rect bounds) {
            this.user = user;
            this.bounds = bounds;
        }
    }

    private static List<View> collectRootViews(View decor) {
        List<View> roots = new ArrayList<>();
        try {
            Class<?> wmg = Class.forName("android.view.WindowManagerGlobal");
            Object instance = wmg.getMethod("getInstance").invoke(null);
            Field viewsField = wmg.getDeclaredField("mViews");
            viewsField.setAccessible(true);
            Object value = viewsField.get(instance);
            if (value instanceof List) {
                for (Object item : (List<?>) value) {
                    if (item instanceof View && ((View) item).isAttachedToWindow()) {
                        roots.add((View) item);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (roots.isEmpty() && decor != null) {
            roots.add(decor);
        }
        return roots;
    }

    private static void dedupeMatches(List<MatchedRow> matches) {
        for (int i = matches.size() - 1; i >= 0; i--) {
            MatchedRow a = matches.get(i);
            for (int j = 0; j < i; j++) {
                MatchedRow b = matches.get(j);
                if (a.user.uid.equals(b.user.uid) && a.bounds.equals(b.bounds)) {
                    matches.remove(i);
                    break;
                }
            }
        }
    }

    private static boolean scanViewTree(View view, List<MatchedRow> out) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        boolean found = false;
        try {
            AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
            if (provider != null) {
                // Compose assigns virtual view ids straight from its semantics node ids,
                // which start at 1 and stay small. Querying them directly avoids the
                // hidden-API child-id array and works without an accessibility service.
                for (int id = 1; id <= VIRTUAL_ID_LIMIT; id++) {
                    AccessibilityNodeInfo node = null;
                    try {
                        node = provider.createAccessibilityNodeInfo(id);
                        if (node != null && processTextNode(node, out)) found = true;
                    } catch (Throwable ignored) {
                    } finally {
                        if (node != null) node.recycle();
                    }
                }
            } else {
                AccessibilityNodeInfo info = view.createAccessibilityNodeInfo();
                if (info != null) {
                    found |= processTextNode(info, out);
                    info.recycle();
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (scanViewTree(group.getChildAt(i), out)) found = true;
                }
            }
        } catch (Throwable ignored) {
        }
        return found;
    }

    private static boolean processTextNode(AccessibilityNodeInfo node, List<MatchedRow> out) {
        CharSequence text = node.getText();
        if (text == null) return false;
        String s = text.toString();
        String lower = s.trim().toLowerCase(Locale.ROOT);
        boolean foundHeader = lower.contains("your friends")
                || lower.contains("bạn bè")
                || lower.contains("friends added")
                || (lower.contains("friends") && lower.contains("out of"));
        UserRecord u = findByDisplayName(s);
        if (u != null) {
            Rect r = new Rect();
            node.getBoundsInScreen(r);
            if (!r.isEmpty() && r.top > 200) {
                out.add(new MatchedRow(u, r));
            }
        }
        return foundHeader;
    }

    public static void showUserInfoDialog(Activity activity, UserRecord user) {
        if (!LocketUiKit.isActivityAlive(activity) || user == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append(LocketStrings.t("locket.name_s", user.displayName())).append("\n");
        if (user.originalDisplayName != null && !user.originalDisplayName.equals(user.displayName())) {
            sb.append(LocketStrings.t("locket.original_name_s", user.originalDisplayName)).append("\n");
        }
        sb.append(LocketStrings.t("locket.username_s",
                        user.username.isEmpty() ? LocketStrings.t("locket.none") : "@" + user.username))
                .append("\n");
        sb.append(LocketStrings.t("locket.uid_s", user.uid));
        if (!user.badge.isEmpty()) {
            sb.append("\n").append(LocketStrings.t("locket.badge_s", user.badge));
        }
        if (!user.celebrity.isEmpty()) {
            sb.append("\n").append(LocketStrings.t("locket.celebrity_s", user.celebrity));
        }
        if (!user.profilePictureUrl.isEmpty()) {
            sb.append("\n").append(LocketStrings.t("locket.avatar_s", user.profilePictureUrl));
        }
        final String fullInfo = sb.toString();
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(user.displayName())
                .setMessage(fullInfo)
                .setPositiveButton(LocketStrings.t("locket.copy_uid"),
                        (d, w) -> copy(activity, LocketStrings.t("locket.uid_label"), user.uid))
                .setNeutralButton(LocketStrings.t("locket.copy_at_user"),
                        (d, w) -> copy(activity, LocketStrings.t("locket.username_label"),
                                user.username.isEmpty() ? user.uid : "@" + user.username))
                .setNegativeButton(LocketStrings.t("locket.close"), null);
        LocketUiKit.showIfAlive(activity, builder.create());
    }

    private static void copy(Context context, String label, String value) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, value));
            if (LocketUiKit.shouldShowClipboardToast()) {
                Toast.makeText(context, LocketStrings.t("locket.copied_s", label), Toast.LENGTH_SHORT).show();
            }
        }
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
        try {
            Field f = obj.getClass().getField(field);
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String unwrapFogString(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            Object fog = f.get(obj);
            if (fog == null) return "";
            Field val = fog.getClass().getField("a");
            Object inner = val.get(fog);
            return inner == null ? "" : String.valueOf(inner);
        } catch (Throwable ignored) {
            return "";
        }
    }
}

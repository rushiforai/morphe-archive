/*
 * Copyright (C) 2026 zax4r0
 * Based on original StoryViewerAlerts contribution for piko <https://github.com/crimera/piko>
 *
 * Licensed under GNU General Public License v3.0.
 */

package com.zax4r0.morphe.extension.instagram;

import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Watches Instagram's own story-viewer responses locally. No request, token, media, or viewer
 * data is sent off-device. A short debounce combines paginated viewer responses before comparing.
 */
@SuppressWarnings({"unused", "unchecked"})
public final class StoryViewerAlerts {
    private static final String TAG = "ZaxStoryViewerAlerts";
    private static final String STORE = "zax_story_viewer_alerts_local";
    private static final String CHANNEL = "zax_story_viewer_alerts";
    private static final String SET_PREFIX = "seen_";
    private static final String INITIALIZED_PREFIX = "initialized_";
    private static final String UPDATED_PREFIX = "updated_";
    private static final long RETENTION_MILLIS = TimeUnit.DAYS.toMillis(7);
    private static final int MAX_VIEWERS_PER_STORY = 5000;
    private static final ScheduledExecutorService EXECUTOR =
            Executors.newSingleThreadScheduledExecutor();
    private static final Map<String, Map<String, Viewer>> PENDING = new HashMap<>();
    private static final Map<String, ScheduledFuture<?>> TASKS = new HashMap<>();

    private StoryViewerAlerts() {}

    // Patch-time configuration hooks (overridden via returnEarly by StoryViewerAlertsPatch).
    private static boolean getAlertAll() { return false; }
    private static boolean getAlertNonFollowers() { return true; }
    private static String getTargetUsernames() { return ""; }

    // Patch-time resolved Instagram symbol names (overridden via returnEarly by StoryViewerAlertsPatch).
    private static String getUserInfoFieldName() { return ""; }
    private static String getUserIdGetterName() { return "getId"; }
    private static String getUsernameGetterName() { return ""; }
    private static String getFriendshipStatusGetterName() { return ""; }
    private static String getFriendshipHelperClassName() { return ""; }
    private static String getFriendshipHelperMethodName() { return ""; }
    private static String getFriendshipStatusClassName() { return ""; }

    /** Called at the beginning of Instagram's successful reel-dashboard callback. */
    public static void onViewerResponse(Object callback, Object response) {
        if (callback == null || response == null) return;
        EXECUTOR.execute(() -> collect(callback, response));
    }

    private static Context getAppContext() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Method currentApp = activityThread.getDeclaredMethod("currentApplication");
            Object app = currentApp.invoke(null);
            if (app instanceof Application) {
                return ((Application) app).getApplicationContext();
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to obtain application context", e);
        }
        return null;
    }

    private static void collect(Object callback, Object response) {
        try {
            String storyId = findStoryId(callback);
            if (storyId == null) return;
            List<?> nativeViewers = findViewerList(response);
            if (nativeViewers == null) return;

            Map<String, Viewer> batch = PENDING.computeIfAbsent(
                    storyId, ignored -> new LinkedHashMap<>());
            for (Object nativeViewer : nativeViewers) {
                Viewer viewer = decodeViewer(nativeViewer);
                if (viewer != null) batch.put(viewer.id, viewer);
            }

            ScheduledFuture<?> previous = TASKS.remove(storyId);
            if (previous != null) previous.cancel(false);
            TASKS.put(storyId, EXECUTOR.schedule(
                    () -> finishBatch(storyId), 5, TimeUnit.SECONDS));
        } catch (Exception e) {
            Log.e(TAG, "Error collecting story viewers", e);
        }
    }

    private static void finishBatch(String storyId) {
        TASKS.remove(storyId);
        Map<String, Viewer> batch = PENDING.remove(storyId);
        if (batch == null) return;

        Context context = getAppContext();
        if (context == null) return;
        SharedPreferences store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        cleanup(store);

        String setKey = SET_PREFIX + storyId;
        Set<String> seen = new HashSet<>(
                store.getStringSet(setKey, Collections.emptySet()));
        boolean initialized = store.getBoolean(INITIALIZED_PREFIX + storyId, false);
        List<Viewer> alerts = new ArrayList<>();

        Set<String> targets = targetUsernames();
        boolean alertAll = getAlertAll();
        boolean alertNonFollowers = getAlertNonFollowers();
        for (Viewer viewer : batch.values()) {
            if (seen.add(viewer.id) && initialized &&
                    (alertAll || targets.contains(viewer.usernameLower) ||
                            (alertNonFollowers && Boolean.FALSE.equals(viewer.followsYou)))) {
                alerts.add(viewer);
            }
        }

        if (seen.size() > MAX_VIEWERS_PER_STORY) {
            seen = new HashSet<>(new ArrayList<>(seen).subList(
                    seen.size() - MAX_VIEWERS_PER_STORY, seen.size()));
        }
        store.edit()
                .putStringSet(setKey, seen)
                .putBoolean(INITIALIZED_PREFIX + storyId, true)
                .putLong(UPDATED_PREFIX + storyId, System.currentTimeMillis())
                .apply();
        if (!alerts.isEmpty()) notify(context, alerts);
    }

    private static Object getFieldValue(Object target, String fieldName) throws Exception {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        if (target == null || methodName == null || methodName.isEmpty()) return null;
        Method m = target.getClass().getMethod(methodName);
        return m.invoke(target);
    }

    private static Viewer decodeViewer(Object value) {
        if (value == null) return null;
        try {
            Object idObj = invokeNoArg(value, getUserIdGetterName());
            String id = idObj instanceof String ? (String) idObj : null;

            String infoField = getUserInfoFieldName();
            Object infoTarget = (infoField == null || infoField.isEmpty())
                    ? value
                    : getFieldValue(value, infoField);
            if (infoTarget == null) return null;

            Object usernameObj = invokeNoArg(infoTarget, getUsernameGetterName());
            String username = usernameObj instanceof String ? (String) usernameObj : null;
            if (id == null || id.isEmpty() || username == null || username.isEmpty()) return null;

            Boolean followsYou = null;
            try {
                String fsGetter = getFriendshipStatusGetterName();
                String helperClass = getFriendshipHelperClassName();
                String helperMethod = getFriendshipHelperMethodName();
                String statusClass = getFriendshipStatusClassName();
                if (!fsGetter.isEmpty() && !helperClass.isEmpty()
                        && !helperMethod.isEmpty() && !statusClass.isEmpty()) {
                    Object statusObj = invokeNoArg(infoTarget, fsGetter);
                    if (statusObj != null) {
                        Class<?> helper = Class.forName(helperClass);
                        Class<?> statusType = Class.forName(statusClass);
                        Method mapper = helper.getMethod(helperMethod, statusType);
                        Object mapObj = mapper.invoke(null, statusObj);
                        if (mapObj instanceof Map) {
                            Object followedBy = ((Map<?, ?>) mapObj).get("followed_by");
                            if (followedBy instanceof Boolean) {
                                followsYou = (Boolean) followedBy;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}

            return new Viewer(id, username, followsYou);
        } catch (Exception ignored) {
            return null;
        }
    }

    /** Finds the response list whose elements decode as Instagram users. */
    private static List<?> findViewerList(Object response) throws IllegalAccessException {
        List<?> best = null;
        int bestScore = 0;
        for (Class<?> type = response.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!List.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object value = field.get(response);
                if (!(value instanceof List)) continue;
                List<?> candidate = (List<?>) value;
                int score = 0;
                for (Object item : candidate) {
                    if (decodeViewer(item) != null) score++;
                    if (score >= 3) break;
                }
                if (score > bestScore) {
                    best = candidate;
                    bestScore = score;
                }
            }
        }
        return bestScore == 0 ? null : best;
    }

    private static String findStoryId(Object callback) throws IllegalAccessException {
        String fallback = null;
        for (Class<?> type = callback.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != String.class) continue;
                field.setAccessible(true);
                String value = (String) field.get(callback);
                if (value == null || value.isEmpty()) continue;
                if (value.matches("[0-9]{5,}(_[0-9]+)?")) return value;
                if (fallback == null) fallback = value;
            }
        }
        return fallback;
    }

    private static Set<String> targetUsernames() {
        Set<String> targets = new HashSet<>();
        String configured = getTargetUsernames();
        if (configured == null || configured.isEmpty()) return targets;
        for (String value : configured.split(",")) {
            String normalized = value.trim().toLowerCase(Locale.ROOT);
            while (normalized.startsWith("@")) normalized = normalized.substring(1);
            if (!normalized.isEmpty()) targets.add(normalized);
        }
        return targets;
    }

    private static void cleanup(SharedPreferences store) {
        long cutoff = System.currentTimeMillis() - RETENTION_MILLIS;
        SharedPreferences.Editor editor = null;
        for (Map.Entry<String, ?> entry : store.getAll().entrySet()) {
            if (!entry.getKey().startsWith(UPDATED_PREFIX) ||
                    !(entry.getValue() instanceof Long) || (Long) entry.getValue() >= cutoff) continue;
            String storyId = entry.getKey().substring(UPDATED_PREFIX.length());
            if (editor == null) editor = store.edit();
            editor.remove(UPDATED_PREFIX + storyId)
                    .remove(INITIALIZED_PREFIX + storyId)
                    .remove(SET_PREFIX + storyId);
        }
        if (editor != null) editor.apply();
    }

    private static void notify(Context context, List<Viewer> viewers) {
        try {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL, "Story viewer alerts",
                        NotificationManager.IMPORTANCE_DEFAULT);
                channel.setDescription("Local alerts when a new viewer appears in your Instagram story list");
                manager.createNotificationChannel(channel);
            }

            Intent launch = context.getPackageManager().getLaunchIntentForPackage(
                    context.getPackageName());
            PendingIntent pending = launch == null ? null : PendingIntent.getActivity(
                    context, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT |
                            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                                    ? PendingIntent.FLAG_IMMUTABLE : 0));

            String title = viewers.size() == 1
                    ? "New story viewer"
                    : viewers.size() + " new story viewers";
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < viewers.size() && i < 4; i++) {
                Viewer viewer = viewers.get(i);
                labels.add(Boolean.FALSE.equals(viewer.followsYou)
                        ? "@" + viewer.username + " (not following you)"
                        : "@" + viewer.username);
            }
            if (viewers.size() > 4) labels.add("+" + (viewers.size() - 4));

            int icon = context.getApplicationInfo().icon;
            Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? new Notification.Builder(context, CHANNEL)
                    : new Notification.Builder(context);
            builder.setSmallIcon(icon != 0 ? icon : android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText(String.join(", ", labels))
                    .setStyle(new Notification.BigTextStyle().bigText(String.join("\n", labels)))
                    .setAutoCancel(true)
                    .setCategory(Notification.CATEGORY_SOCIAL);
            if (pending != null) builder.setContentIntent(pending);
            manager.notify((int) (System.currentTimeMillis() & Integer.MAX_VALUE), builder.build());
        } catch (Exception e) {
            Log.e(TAG, "Failed to post story viewer notification", e);
        }
    }

    private static final class Viewer {
        final String id;
        final String username;
        final String usernameLower;
        final Boolean followsYou;

        Viewer(String id, String username, Boolean followsYou) {
            this.id = id;
            this.username = username;
            this.usernameLower = username.toLowerCase(Locale.ROOT);
            this.followsYou = followsYou;
        }
    }
}

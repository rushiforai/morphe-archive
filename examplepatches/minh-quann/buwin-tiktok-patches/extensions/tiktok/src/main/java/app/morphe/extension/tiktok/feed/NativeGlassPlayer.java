/* Copyright 2026 Buwin contributors. */
package app.morphe.extension.tiktok.feed;

import android.view.View;
import android.view.ViewGroup;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import app.morphe.extension.shared.ResourceIdCache;
import app.morphe.extension.tiktok.settings.Settings;

/** Selects TikTok's existing texture renderer only for live glass on the main feed. */
public final class NativeGlassPlayer {
    private static final ResourceIdCache IDS = new ResourceIdCache();
    private static final Map<Class<?>, Field> CONTAINERS = new WeakHashMap<>();
    private NativeGlassPlayer() { }

    public static boolean preferTexture(Object configuration) {
        if (!NativeGlassBar.isGlass() || !Settings.GLASS_LIVE_VIDEO_BACKGROUND.get()) return false;
        View container = container(configuration);
        if (container == null) return false;
        int playerId = IDS.resolve(container.getResources(), container.getContext().getPackageName(), "player_view", false);
        if (playerId == 0 || container.getId() != playerId) return false;
        View bar = NativeBottomBar.tabs(container);
        if (bar == null) {
            android.app.Activity activity = SeeThroughStatusBar.activityOf(container);
            if (activity != null) bar = NativeBottomBar.tabs(activity.getWindow().getDecorView());
        }
        if (bar == null || !(bar.getParent() instanceof View)) return false;
        View mask = (View)bar.getParent();
        for (android.view.ViewParent p = container.getParent(); p instanceof View; p = p.getParent())
            if (p == mask) return true;
        // The native feed also creates offscreen cells before attaching them to its
        // pager. Require its actual cell ancestry and the main Activity's tabs.
        if (container.isAttachedToWindow()) return false;
        int cellId = IDS.resolve(container.getResources(), container.getContext().getPackageName(), "view_rootview", false);
        for (android.view.ViewParent p = container.getParent(); p instanceof View; p = p.getParent())
            if (cellId != 0 && ((View)p).getId() == cellId) return true;
        return false;
    }

    private static View container(Object configuration) {
        if (configuration instanceof View) return (View)configuration;
        if (configuration == null) return null;
        try {
            Class<?> type = configuration.getClass();
            if (!CONTAINERS.containsKey(type)) {
                Field match = null;
                for (Field field : type.getFields()) {
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                            || !ViewGroup.class.isAssignableFrom(field.getType())) continue;
                    if (match != null) return null;
                    match = field;
                }
                CONTAINERS.put(type, match);
            }
            Field field = CONTAINERS.get(type);
            return field == null ? null : (View)field.get(configuration);
        } catch (ReflectiveOperationException | RuntimeException ignored) { return null; }
    }
}

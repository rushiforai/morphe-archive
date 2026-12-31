/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.download;

import com.ss.android.ugc.aweme.feed.model.Aweme;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.pinedrama.blockauthor.Reflect;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An episode in a drama's numbered episode grid, the in-player panel's default look. Its cell
 * holds PineDrama's episode entry (PaidCollectionEpisode, a name PineDrama keeps along with its
 * fields): the episode's id and its paid flags, but not the post. So a pick keeps this, and the
 * post is fetched by id when Save runs ({@link #fetch}).
 *
 * <p>{@link #locked} follows the lock PineDrama draws on those cells (SeriesPanelSquareListCell
 * reads the same four flags on 48.3.4): a paid episode is open when the account bought it, when
 * it is the series intro, or while the drama is free for a limited time. A locked episode, or one
 * whose paid flag can't be read, gets no circle and is never fetched (Discussion #12).
 */
final class GridEpisode {
    static final String EPISODE_ENTRY = "com.ss.android.ugc.aweme.model.PaidCollectionEpisode";
    /** PineDrama's single-video detail request; its method name is R8's, so it's found by type. */
    static final String DETAIL_PROXY = "com.ss.android.ugc.aweme.detail.api.DetailApiProxyImpl";

    /** For the tests: answers a fetch instead of PineDrama's servers. */
    interface Fetcher {
        Object fetch(String vid);
    }

    static volatile Fetcher fetcherForTests;

    private static final Map<Class<?>, List<Field>> ENTRY_FIELDS = new HashMap<>();
    private static volatile Method detailMethod;

    final String vid;
    final boolean locked;

    GridEpisode(String vid, boolean locked) {
        this.vid = vid;
        this.locked = locked;
    }

    /** The episode a grid row stands for, or null when the row holds no episode entry with an id. */
    static GridEpisode of(Object row) {
        if (row == null) return null;
        for (Field field : entryFields(row.getClass())) {
            Object entry;
            try {
                entry = field.get(row);
            } catch (Throwable ignored) {
                continue;
            }
            Object vid = Reflect.readField(entry, "vid");
            if (!(vid instanceof String) || ((String) vid).isEmpty()) continue;
            Object paid = Reflect.readField(entry, "isPaid");
            boolean open = Boolean.FALSE.equals(paid)
                    || isTrue(entry, "hasPurchased") || isTrue(entry, "isIntro") || isTrue(entry, "isLimitedFree");
            return new GridEpisode((String) vid, !open);
        }
        return null;
    }

    private static boolean isTrue(Object entry, String name) {
        return Boolean.TRUE.equals(Reflect.readField(entry, name));
    }

    private static List<Field> entryFields(Class<?> type) {
        synchronized (ENTRY_FIELDS) {
            List<Field> fields = ENTRY_FIELDS.get(type);
            if (fields != null) return fields;
            fields = new ArrayList<>();
            for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || !EPISODE_ENTRY.equals(field.getType().getName())) continue;
                    try {
                        field.setAccessible(true);
                        fields.add(field);
                    } catch (Throwable ignored) {
                        // Left out: a field that can't be opened can't be read either.
                    }
                }
            }
            ENTRY_FIELDS.put(type, fields);
            return fields;
        }
    }

    /**
     * The episode's post, asked of PineDrama's servers the way PineDrama opens a single video
     * (DetailApiProxyImpl's one String-to-Aweme method on 48.3.4, which calls DetailApi's
     * /aweme/v1/aweme/detail/). Null when the request fails or answers with another post. The
     * request runs synchronously, so call this off the main thread, and never for a locked episode.
     */
    static Object fetch(String vid) {
        Fetcher fake = fetcherForTests;
        if (fake != null) return fake.fetch(vid);
        try {
            Method detail = detailMethod();
            if (detail == null) return null;
            Constructor<?> constructor = detail.getDeclaringClass().getDeclaredConstructor();
            constructor.setAccessible(true);
            Object post = detail.invoke(constructor.newInstance(), vid);
            return post instanceof Aweme && vid.equals(((Aweme) post).getAid()) ? post : null;
        } catch (Throwable failure) {
            Logger.printException(() -> "Could not fetch a picked episode", failure);
            return null;
        }
    }

    private static Method detailMethod() throws ClassNotFoundException {
        Method cached = detailMethod;
        if (cached != null) return cached;
        Method found = null;
        for (Method method : Class.forName(DETAIL_PROXY).getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) || parameters.length != 1 || parameters[0] != String.class
                    || !Aweme.class.isAssignableFrom(method.getReturnType())) continue;
            if (found != null) {
                Logger.printInfo(() -> "PineDrama's detail request has more than one shape; episodes stay unfetched");
                return null;
            }
            found = method;
        }
        if (found == null) return null;
        found.setAccessible(true);
        detailMethod = found;
        return found;
    }
}

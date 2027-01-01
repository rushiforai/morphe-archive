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

    /** PineDrama's store of the posts it has loaded; it keeps this name and getAwemeById. */
    static final String AWEME_SERVICE = "com.ss.android.ugc.aweme.awemeservice.AwemeService";

    /** For the tests: answers a lookup in PineDrama's loaded posts. */
    interface Loaded {
        Object post(String vid);
    }

    static volatile Loaded loadedForTests;

    private static final Map<Class<?>, List<Field>> ENTRY_FIELDS = new HashMap<>();
    private static final Map<Class<?>, List<Field[]>> NUMBER_FIELDS = new HashMap<>();
    private static volatile Method detailMethod;
    private static volatile Object awemeService;
    private static volatile Method awemeById;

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

    /**
     * The post a cell of the mix player's number sheet stands for (DramaMixVideoDialog's
     * EpisodePanelNumberCell), or null. That cell's row (X/05fY on 48.3.4) holds a small model
     * (X/05fL) with the episode's number and id, built from the panel response with every paid
     * flag dropped, so the row has no lock to read. The post comes from PineDrama's own store of
     * the posts it has loaded instead, and the picker's paid lock answers for it. Nothing is
     * requested: an episode PineDrama hasn't loaded gets no circle, so a locked one is never fetched.
     */
    static Object loadedPost(Object row) {
        String vid = numberedId(row);
        if (vid == null) return null;
        Loaded fake = loadedForTests;
        if (fake != null) return fake.post(vid);
        try {
            Object service = awemeService;
            Method lookup = awemeById;
            if (service == null || lookup == null) {
                Class<?> type = Class.forName(AWEME_SERVICE);
                lookup = type.getMethod("getAwemeById", String.class);
                service = type.getDeclaredConstructor().newInstance();
                awemeById = lookup;
                awemeService = service;
            }
            Object post = lookup.invoke(service, vid);
            return post instanceof Aweme && vid.equals(((Aweme) post).getAid()) ? post : null;
        } catch (Throwable failure) {
            Logger.printException(() -> "Could not look up a number sheet episode", failure);
            return null;
        }
    }

    /**
     * The episode id in a number sheet row: the one String of a model the row holds beside an int
     * (the episode's number), when it is all digits. PineDrama renames both classes between
     * builds, so they are found by that shape. Null for any other row.
     */
    static String numberedId(Object row) {
        if (row == null) return null;
        for (Field[] pair : numberFields(row.getClass())) {
            try {
                Object model = pair[0].get(row);
                Object id = model == null ? null : pair[1].get(model);
                if (id instanceof String && isDigits((String) id)) return (String) id;
            } catch (Throwable ignored) {
                // An unreadable model holds no id.
            }
        }
        return null;
    }

    private static boolean isDigits(String text) {
        if (text.isEmpty()) return false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    /** Each field of the row's class holding a model with one String and an int, paired with that String field. */
    private static List<Field[]> numberFields(Class<?> type) {
        synchronized (NUMBER_FIELDS) {
            List<Field[]> pairs = NUMBER_FIELDS.get(type);
            if (pairs != null) return pairs;
            pairs = new ArrayList<>();
            for (Field field : type.getDeclaredFields()) {
                Class<?> model = field.getType();
                if (Modifier.isStatic(field.getModifiers()) || model.isPrimitive() || model.isArray()
                        || model.isInterface() || isPlatform(model)) continue;
                Field id = null;
                int strings = 0;
                boolean number = false;
                for (Field member : model.getDeclaredFields()) {
                    if (Modifier.isStatic(member.getModifiers())) continue;
                    if (member.getType() == String.class) {
                        strings++;
                        id = member;
                    } else if (member.getType() == int.class) {
                        number = true;
                    }
                }
                if (strings != 1 || !number) continue;
                try {
                    field.setAccessible(true);
                    id.setAccessible(true);
                    pairs.add(new Field[]{field, id});
                } catch (Throwable ignored) {
                    // Left out: a field that can't be opened can't be read either.
                }
            }
            NUMBER_FIELDS.put(type, pairs);
            return pairs;
        }
    }

    private static boolean isPlatform(Class<?> type) {
        String name = type.getName();
        return name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("kotlin.")
                || name.startsWith("android.") || name.startsWith("androidx.");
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

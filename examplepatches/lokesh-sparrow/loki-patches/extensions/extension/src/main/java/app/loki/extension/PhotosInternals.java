/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The two Google Photos tasks Loki runs, exactly as Photos' own buttons run them:
 * - "Back up now": UploadInBackgroundManagerImpl$StartBackgroundUpload(account, media, MANUAL_BACKUP).
 * - "Move to trash": MoveToTrashActionWrapper(account, media group, REMOTE_ONLY, source) - only Google's copy.
 * Both take Photos' AllMedia handle (account, media._id, timestamp, type), built here from Photos' own database, and
 * load everything else themselves. Each task's body is called directly on Loki's worker thread, which is what Photos'
 * task runner does on its own background thread.
 */
public final class PhotosInternals {
    private PhotosInternals() {
    }

    static final String UPLOAD_TASK =
            "com.google.android.apps.photos.upload.background.full.UploadInBackgroundManagerImpl$StartBackgroundUpload";
    static final String SYNC_TASK = "com.google.android.apps.photos.metasync.async.GetAllPhotosTask";
    static final String TRASH_TASK = "com.google.android.apps.photos.trash.MoveToTrashActionWrapper";

    /** Why the last call failed, for the report. */
    public static volatile String lastError = "";

    public static boolean canUpload() {
        return PhotosNames.has("media", "result.status") && classOrNull(UPLOAD_TASK) != null;
    }

    public static boolean canTrash() {
        return PhotosNames.has("media", "result.status", "trash.source.class", "trash.source.method", "load.class",
                "load.method", "trash.features.class", "trash.features.field") && classOrNull(TRASH_TASK) != null;
    }

    private static Class<?> classOrNull(String name) {
        try {
            return Class.forName(name);
        } catch (Throwable error) {
            return null;
        }
    }

    // ---- AllMedia ---------------------------------------------------------------------------------------------

    /** Photos' AllMedia for each dedup key that has a media row, in the order given. */
    static List<Object> allMedia(Context context, int account, Collection<String> dedupKeys) throws Exception {
        return media(context, account, dedupKeys, null);
    }

    /** The same rows as AllMedia, or as the given kind of item: TrashMedia is what Photos' Trash screen holds. */
    private static List<Object> media(Context context, int account, Collection<String> dedupKeys, Class<?> trash)
            throws Exception {
        Class<?> media = Class.forName(PhotosNames.get("media"));
        Constructor<?> make = null;
        for (Constructor<?> c : media.getDeclaredConstructors()) {
            if (c.getParameterTypes().length == 7 && c.getParameterTypes()[0] == int.class) make = c;
        }
        if (make == null) throw new IllegalStateException("AllMedia constructor not found");
        make.setAccessible(true);
        Class<?>[] p = make.getParameterTypes();
        Constructor<?> id = p[1].getDeclaredConstructor(long.class);
        Constructor<?> time = p[2].getDeclaredConstructor(long.class, long.class);
        id.setAccessible(true);
        time.setAccessible(true);
        Object emptyFeatures = staticOfOwnType(p[5]);

        List<Object> out = new ArrayList<>();
        File file = context.getDatabasePath("gphotos" + account + ".db");
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) {
            for (String key : dedupKeys) {
                try (Cursor c = db.rawQuery("SELECT _id, utc_timestamp, timezone_offset, type FROM media WHERE dedup_key = ? LIMIT 1",
                        new String[]{key})) {
                    if (!c.moveToFirst()) continue;
                    Object type = mediaType(p[3], c.isNull(3) ? null : c.getString(3));
                    Object rowId = id.newInstance(c.getLong(0));
                    Object taken = time.newInstance(c.getLong(1), c.getLong(2));
                    if (trash == null) {
                        out.add(make.newInstance(account, rowId, taken, type, null, emptyFeatures, null));
                    } else {
                        // (account, id, time, type, features)
                        Constructor<?> item = null;
                        for (Constructor<?> t : trash.getDeclaredConstructors()) {
                            if (t.getParameterTypes().length == 5 && t.getParameterTypes()[0] == int.class) item = t;
                        }
                        if (item == null) throw new IllegalStateException("TrashMedia constructor not found");
                        item.setAccessible(true);
                        out.add(item.newInstance(account, rowId, taken, type, emptyFeatures));
                    }
                }
            }
        }
        return out;
    }

    /** Photos stores the type as its enum number (UNKNOWN 0, IMAGE 1, VIDEO 2, ...) or, in older rows, its name. */
    private static Object mediaType(Class<?> enumType, String stored) {
        Object[] all = enumType.getEnumConstants();
        if (all == null || all.length == 0) throw new IllegalStateException("media type is not an enum");
        if (stored != null) {
            try {
                int number = Integer.parseInt(stored.trim());
                if (number >= 0 && number < all.length) return all[number];
            } catch (NumberFormatException ignored) {
                for (Object value : all) if (((Enum<?>) value).name().equalsIgnoreCase(stored.trim())) return value;
            }
        }
        return all[0];
    }

    /** The one static field of an interface or class whose type is that class (Photos' empty FeatureSet). */
    private static Object staticOfOwnType(Class<?> type) throws Exception {
        for (Field f : type.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getType() == type) {
                f.setAccessible(true);
                return f.get(null);
            }
        }
        throw new IllegalStateException("empty " + type.getName() + " not found");
    }

    /** The constant with this name: Enum.valueOf, or, should a build strip the enum's values(), its static fields. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String name) {
        try {
            return Enum.valueOf((Class) type, name);
        } catch (Throwable ignored) {
            for (Field f : type.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) || f.getType() != type) continue;
                try {
                    f.setAccessible(true);
                    Object value = f.get(null);
                    if (value instanceof Enum && ((Enum<?>) value).name().equals(name)) return value;
                } catch (Throwable skip) {
                    // not readable: not the one
                }
            }
            throw new IllegalStateException(type.getName() + "." + name + " not found");
        }
    }

    // ---- tasks ------------------------------------------------------------------------------------------------

    /** Runs the task's body (its one (Context) method that returns Photos' TaskResult) and returns true on 200. */
    static boolean run(Context context, Object task) throws Exception {
        Method body = null;
        for (Class<?> c = task.getClass(); c != null && body == null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (Modifier.isAbstract(m.getModifiers()) || m.getParameterTypes().length != 1
                        || m.getParameterTypes()[0] != Context.class) continue;
                if (hasField(m.getReturnType(), PhotosNames.get("result.status"))) {
                    body = m;
                    break;
                }
            }
        }
        if (body == null) throw new IllegalStateException("task body not found on " + task.getClass().getName());
        body.setAccessible(true);
        Object result = body.invoke(task, context);
        if (result == null) throw new IllegalStateException("task returned nothing");
        Field status = field(result.getClass(), PhotosNames.get("result.status"));
        int code = status.getInt(result);
        if (code == 200) return true;
        Exception error = null;
        for (Class<?> c = result.getClass(); c != null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Exception.class.isAssignableFrom(f.getType()) && !Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    error = (Exception) f.get(result);
                }
            }
        }
        lastError = "Photos answered " + code + (error == null ? "" : ": " + error);
        return false;
    }

    private static boolean hasField(Class<?> type, String name) {
        try {
            return name != null && field(type, name).getType() == int.class;
        } catch (Throwable error) {
            return false;
        }
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * Photos' "Back up now" for these items (MANUAL_BACKUP, the attribution of its own button). Returns how many were
     * handed over, or -1 when Photos refused.
     */
    public static int backUpNow(Context context, int account, Collection<String> dedupKeys) {
        try {
            context = context.getApplicationContext();
            if (!canUpload()) throw new IllegalStateException("not available in this Photos version");
            List<Object> media = allMedia(context, account, dedupKeys);
            if (media.isEmpty()) return 0;
            Class<?> task = Class.forName(UPLOAD_TASK);
            Constructor<?> make = null;
            for (Constructor<?> c : task.getDeclaredConstructors()) {
                int ints = 0, lists = 0, enums = 0;
                for (Class<?> t : c.getParameterTypes()) {
                    if (t == int.class) ints++;
                    else if (List.class.isAssignableFrom(t)) lists++;
                    else if (t.isEnum()) enums++;
                }
                if (ints == 1 && lists == 1 && enums == 1) make = c;
            }
            if (make == null) throw new IllegalStateException("StartBackgroundUpload constructor not found");
            make.setAccessible(true);
            Class<?>[] p = make.getParameterTypes();
            Object[] args = new Object[p.length];
            for (int i = 0; i < p.length; i++) {
                if (p[i] == int.class) args[i] = account;
                else if (List.class.isAssignableFrom(p[i])) args[i] = media;
                else if (p[i].isEnum()) args[i] = enumValue(p[i], "MANUAL_BACKUP");
                else args[i] = null; // the enclosing screen, which the task body does not read
            }
            boolean ok = run(context, make.newInstance(args));
            LokiLog.debug("photos: back up now " + media.size() + " -> " + ok);
            return ok ? media.size() : -1;
        } catch (Throwable error) {
            lastError = "Back up now failed: " + root(error);
            LokiLog.note("photos: " + lastError);
            return -1;
        }
    }

    /** Photos' own library refresh, so an upload Google has finished shows up now and not at the next periodic sync. */
    static void refreshLibrary(Context context, int account) {
        try {
            for (Constructor<?> c : Class.forName(SYNC_TASK).getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length != 2 || p[0] != int.class || !p[1].isEnum()) continue;
                c.setAccessible(true);
                boolean ok = run(context.getApplicationContext(), c.newInstance(account, enumValue(p[1], "BACKUP_COMPLETE")));
                LokiLog.debug("photos: library refresh -> " + ok);
                return;
            }
        } catch (Throwable error) {
            // Photos still syncs by itself, only later.
            LokiLog.note("photos: library refresh failed: " + root(error));
        }
    }

    /** Photos' "Move to trash" for Google's copy only (REMOTE_ONLY); files on the phone are left alone. */
    public static boolean trashCloudCopy(Context context, int account, Collection<String> dedupKeys) {
        try {
            context = context.getApplicationContext();
            if (!canTrash()) throw new IllegalStateException("not available in this Photos version");
            List<Object> media = allMedia(context, account, dedupKeys);
            if (media.size() != dedupKeys.size()) throw new IllegalStateException("some items have no media row");
            media = withTrashFeatures(context, media);
            Class<?> task = Class.forName(TRASH_TASK);
            Constructor<?> make = null;
            for (Constructor<?> c : task.getDeclaredConstructors()) {
                if (c.getParameterTypes().length == 4 && c.getParameterTypes()[0] == int.class) make = c;
            }
            if (make == null) throw new IllegalStateException("MoveToTrashActionWrapper constructor not found");
            Class<?>[] p = make.getParameterTypes();
            Object group = p[1].getDeclaredConstructor(Collection.class).newInstance(media);
            Object remoteOnly = enumValue(p[2], "REMOTE_ONLY");
            Method sourceOf = Class.forName(PhotosNames.get("trash.source.class"))
                    .getDeclaredMethod(PhotosNames.get("trash.source.method"), Context.class);
            sourceOf.setAccessible(true);
            Object source = sourceOf.invoke(null, context);
            make.setAccessible(true);
            boolean ok = run(context, make.newInstance(account, group, remoteOnly, source));
            LokiLog.debug("photos: trash cloud copy " + media.size() + " -> " + ok);
            return ok;
        } catch (Throwable error) {
            lastError = "Move to trash failed: " + root(error);
            LokiLog.note("photos: " + lastError);
            return false;
        }
    }

    /**
     * The items again, loaded by Photos' own loader with the data its trash code reads from each one (dedup key and
     * Google's copy) - what Photos' Trash button has on its items.
     */
    private static List<Object> withTrashFeatures(Context context, List<Object> media) throws Exception {
        Field spec = Class.forName(PhotosNames.get("trash.features.class")).getDeclaredField(PhotosNames.get("trash.features.field"));
        spec.setAccessible(true);
        Object request = spec.get(null);
        Method load = null;
        for (Method m : Class.forName(PhotosNames.get("load.class")).getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getName().equals(PhotosNames.get("load.method")) && p.length == 3 && p[0] == Context.class
                    && p[1] == List.class && p[2].isInstance(request)) load = m;
        }
        if (load == null) throw new IllegalStateException("Photos' media loader not found");
        load.setAccessible(true);
        Object loaded = load.invoke(null, context, media, request);
        if (!(loaded instanceof List) || ((List<?>) loaded).size() != media.size()) {
            throw new IllegalStateException("Photos loaded " + (loaded instanceof List ? ((List<?>) loaded).size() : 0)
                    + " of " + media.size() + " items");
        }
        return new ArrayList<>((List<?>) loaded);
    }

    static final String RESTORE_TASK = "com.google.android.apps.photos.trash.restore.RestoreActionTask";

    /** Photos' own "Restore" in Trash: account, the media group, and false for no extra screen behaviour. */
    static int restoreFromTrash(Context context, int account, Collection<String> dedupKeys) {
        try {
            context = context.getApplicationContext();
            if (!canTrash() || !PhotosNames.has("trash.media")) {
                throw new IllegalStateException("not available in this Photos version");
            }
            List<Object> media = media(context, account, dedupKeys, Class.forName(PhotosNames.get("trash.media")));
            if (media.isEmpty()) throw new IllegalStateException("Photos has no record of the originals");
            for (Constructor<?> make : Class.forName(RESTORE_TASK).getDeclaredConstructors()) {
                Class<?>[] p = make.getParameterTypes();
                if (p.length != 3 || p[0] != int.class || p[2] != boolean.class) continue;
                make.setAccessible(true);
                Constructor<?> group = p[1].getDeclaredConstructor(Collection.class);
                group.setAccessible(true);
                boolean ok = run(context, make.newInstance(account, group.newInstance(media), false));
                LokiLog.debug("photos: restore " + media.size() + " -> " + ok);
                if (!ok) LokiLog.note("photos restore: " + lastError);
                return ok ? media.size() : 0;
            }
            throw new IllegalStateException("RestoreActionTask changed");
        } catch (Throwable error) {
            lastError = "Restore failed: " + root(error);
            LokiLog.note("photos: " + lastError);
            return 0;
        }
    }

    static String root(Throwable error) {
        Throwable t = error;
        while (t.getCause() != null && t.getCause() != t) t = t.getCause();
        return t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
    }
}

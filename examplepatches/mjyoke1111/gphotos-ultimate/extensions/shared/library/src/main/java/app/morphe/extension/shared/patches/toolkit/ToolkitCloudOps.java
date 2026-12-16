package app.morphe.extension.shared.patches.toolkit;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import java.io.File;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.patches.PhotosTimelineFilter;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.*;

/** Google Photos TaskRunner, ActionQueue, Album, Trash, Archive, Favorite, Mars, and CoreMediaLoader bridge. */
final class ToolkitCloudOps {
    private static volatile Class<?> sAddMediaBuilder, sCoreLoader;
    private static volatile Method sSyncTask, sAsyncTask;
    private static volatile Object sDefaultFeatures;
    private static volatile boolean sRunnerResolved, sLoaderResolved;

    private interface ChunkOp<T> { boolean apply(List<T> chunk) throws Exception; }
    private ToolkitCloudOps() {}

    private static Class<?> firstClass(List<String> names) {
        for (String n : names) { Class<?> c = ReflectionCache.findClassOrNull(n); if (c != null) return c; }
        return null;
    }
    private static Class<?> dedupFeatCls() { return firstClass(ToolkitBindings.candidates(ToolkitBindings.getDedupKeyFeatureClass(), ToolkitMappings.DEDUP_KEY_FEATURE_CLASSES)); }
    private static Class<?> remoteFeatCls() { return firstClass(ToolkitBindings.candidates(ToolkitBindings.getRemoteMediaKeyFeatureClass(), ToolkitMappings.REMOTE_MEDIA_KEY_FEATURE_CLASSES)); }
    private static void emitProgress(String msg) { if (StorageScanner.sActionProgressCallback != null) StorageScanner.sActionProgressCallback.accept(msg); }

    private static Field field(Class<?> c, String n) throws NoSuchFieldException {
        Field f; try { f = c.getField(n); } catch (Throwable e) { f = c.getDeclaredField(n); }
        f.setAccessible(true); return f;
    }
    private static void setField(Object o, String n, Object v) throws Exception { field(o.getClass(), n).set(o, v); }
    private static Object getField(Object o, String n) { try { return o != null ? field(o.getClass(), n).get(o) : null; } catch (Throwable e) { return null; } }
    private static Object getStatic(Class<?> c, String n) { try { return c != null ? c.getField(n).get(null) : null; } catch (Throwable e) { return null; } }
    private static Object unwrapTask(Object qdp) throws Exception {
        Object qdn = qdp != null ? qdp.getClass().getMethod("b").invoke(qdp) : null;
        return qdn != null ? qdn.getClass().getMethod("a").invoke(qdn) : null;
    }
    private static Object wrapCollection(Class<?> type, Collection<?> items) throws Exception { return type.getConstructor(Collection.class).newInstance(items); }
    private static boolean runChunked(List<MediaItem> items, int step, ChunkOp<MediaItem> op) {
        if (items == null || items.isEmpty()) return false;
        int ok = 0;
        for (int i = 0; i < items.size(); i += step) {
            try { if (op.apply(items.subList(i, Math.min(i + step, items.size())))) ok++; }
            catch (Throwable t) { SafeLog.e("morphe: StorageScanner", "Cloud op chunk failed", t); }
        }
        return ok > 0;
    }

    private static boolean tryBindTaskRunner(Class<?> c, Class<?> base) {
        if (c == null) return false;
        Method sync = null, async = null;
        for (Method m : c.getMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (Modifier.isStatic(m.getModifiers()) && p.length == 2 && Context.class.isAssignableFrom(p[0])
                    && (base == null || p[1].isAssignableFrom(base) || base.isAssignableFrom(p[1]))) {
                m.setAccessible(true);
                if (m.getReturnType() != void.class && sync == null) sync = m;
                else if (m.getReturnType() == void.class && async == null) async = m;
            }
        }
        if (sync == null) return false;
        sSyncTask = sync; if (async != null) sAsyncTask = async; return true;
    }

    static synchronized void resolveTaskRunner() {
        if (sRunnerResolved && sSyncTask != null) return;
        sRunnerResolved = true;
        try {
            Class<?> base = null;
            try { base = ReflectionCache.findClass("com.google.android.apps.photos.actionqueue.ActionWrapper").getSuperclass(); } catch (Throwable ignored) {}
            for (String n : ToolkitBindings.candidates(ToolkitBindings.getTaskRunnerClass(), ToolkitMappings.TASK_RUNNER_CLASSES)) {
                if (tryBindTaskRunner(ReflectionCache.findClassOrNull(n), base)) return;
            }
            Class<?> upd = ReflectionCache.findClassOrNull("com.google.android.apps.photos.folderstatus.mixin.UpdateFolderStatusTask");
            if (upd != null) for (Method m : upd.getDeclaredMethods())
                if (Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length >= 1 && tryBindTaskRunner(m.getParameterTypes()[0], base)) return;
            Class<?> alb = ReflectionCache.findClassOrNull("com.google.android.apps.photos.envelope.AlbumActivity");
            if (alb != null) for (Field f : alb.getDeclaredFields()) if (tryBindTaskRunner(f.getType(), base)) return;
        } catch (Throwable t) { Logger.printException(() -> "Error resolving TaskRunner", t); }
    }

    static Object runTaskSync(Context ctx, Object task) {
        if (ctx == null || task == null) return null;
        resolveTaskRunner();
        if (sSyncTask != null) try { return sSyncTask.invoke(null, ctx, task); } catch (Throwable t) { Logger.printInfo(() -> "runTaskSync error: " + t.getMessage()); }
        return null;
    }

    static void runTaskAsync(Context ctx, Object task) {
        if (ctx == null || task == null) return;
        resolveTaskRunner();
        if (sAsyncTask != null) try { sAsyncTask.invoke(null, ctx, task); return; } catch (Throwable ignored) {}
        new Thread(() -> runTaskSync(ctx, task)).start();
    }

    static int getTaskStatusCode(Object res) {
        if (res == null) return -1;
        try { return res.getClass().getField("d").getInt(res); } catch (Throwable t) {
            try { return Boolean.TRUE.equals(res.getClass().getMethod("e").invoke(res)) ? 200 : 500; } catch (Throwable ignored) { return -1; }
        }
    }

    static Bundle getTaskResultBundle(Object res) {
        try { return res != null ? (Bundle) res.getClass().getMethod("b").invoke(res) : null; } catch (Throwable ignored) { return null; }
    }

    static Object getServiceLocator(Context ctx, Class<?> svc) {
        if (ctx == null || svc == null) return null;
        List<String> ms = ToolkitBindings.candidates(ToolkitBindings.getServiceLocatorMethod(), ToolkitMappings.SERVICE_LOCATOR_METHOD, "e");
        for (String sln : ToolkitBindings.candidates(ToolkitBindings.getServiceLocatorClass(), ToolkitMappings.SERVICE_LOCATOR_CLASSES)) {
            Class<?> sl = ReflectionCache.findClassOrNull(sln);
            if (sl == null) continue;
            for (String mn : ms) try {
                Method m = ReflectionCache.getMethod(sl, mn, Context.class, Class.class);
                Object r = m != null ? m.invoke(null, ctx, svc) : null;
                if (r != null) return r;
            } catch (Throwable ignored) {}
        }
        return StructuralSymbolResolver.resolveServiceLocator(ctx, svc);
    }

    static void flushActionQueue(Context ctx, int accId, long actId) {
        if (ctx == null || actId <= 0) return;
        for (String n : ToolkitBindings.candidates(ToolkitBindings.getActionFlusherClass(), ToolkitMappings.ACTION_FLUSHER_CLASSES)) {
            try {
                Class<?> c = ReflectionCache.findClassOrNull(n);
                if (c != null) { c.getMethod("a", Context.class).invoke(c.getConstructor(int.class, long.class).newInstance(accId, actId), ctx); return; }
            } catch (Throwable ignored) {}
        }
    }

    private static boolean flushBundleActionId(Context ctx, int accId, Object res) {
        Bundle b = getTaskResultBundle(res);
        long aid = b != null ? b.getLong("LocalResult__action_id", -1L) : -1L;
        if (aid != -1L) { flushActionQueue(ctx, accId, aid); return true; }
        return false;
    }

    static Object resolveMediaKey(String key) {
        if (key == null) return null;
        Object r = tryLocalId(ReflectionCache.findClassOrNull(ToolkitBindings.getLocalIdClass()), key);
        if (r != null) return r;
        try {
            for (Constructor<?> c : ReflectionCache.findClass("com.google.android.apps.photos.album.removealbum.DeleteSharedCollectionTask").getConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length >= 2 && pt[0] == int.class && (r = tryLocalId(pt[1], key)) != null) return r;
            }
        } catch (Throwable ignored) {}
        for (String cn : new String[]{"ajzv", "ajxa", "akch", "ahnr"}) if ((r = tryLocalId(ReflectionCache.findClassOrNull(cn), key)) != null) return r;
        return null;
    }

    private static Object tryLocalId(Class<?> c, String k) {
        if (c == null) return null;
        try { return c.getMethod("a", String.class).invoke(null, k); }
        catch (Throwable ignored) { try { return c.getConstructor(String.class).newInstance(k); } catch (Throwable e2) { return null; } }
    }

    private static Object wrapAction(int accId, Object act) throws Exception {
        Class<?> w = Class.forName("com.google.android.apps.photos.actionqueue.ActionWrapper");
        Class<?> iface = ReflectionCache.findClassOrNull(ToolkitBindings.getActionInterfaceClass());
        if (iface != null && iface.isInstance(act)) return w.getConstructor(int.class, iface).newInstance(accId, act);
        for (Constructor<?> c : w.getConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
            if (pt.length == 2 && pt[0] == int.class && pt[1].isAssignableFrom(act.getClass())) return c.newInstance(accId, act);
        }
        throw new NoSuchMethodException("No ActionWrapper(int, Action) for " + act.getClass().getName());
    }

    private static Object toImmutableList(Collection<?> items) {
        List<String[]> pairs = new ArrayList<>();
        if (!ToolkitBindings.getImmutableListClass().isEmpty() && !ToolkitBindings.getImmutableListCopyMethod().isEmpty())
            pairs.add(new String[]{ToolkitBindings.getImmutableListClass(), ToolkitBindings.getImmutableListCopyMethod()});
        Collections.addAll(pairs, new String[]{"ccrg", "h"}, new String[]{"cgmi", "h"}, new String[]{"com.google.common.collect.ImmutableList", "copyOf"});
        for (String[] p : pairs) try {
            Class<?> c = ReflectionCache.findClassOrNull(p[0]);
            Method m = c != null ? ReflectionCache.getMethodOrNull(c, p[1], Collection.class) : null;
            if (m != null) return m.invoke(null, items);
        } catch (Throwable ignored) {}
        return items;
    }

    private static Class<?> resolveAddMediaBuilder() {
        if (sAddMediaBuilder != null) return sAddMediaBuilder;
        Class<?> c = ReflectionCache.findClassOrNull(ToolkitBindings.getAddMediaToAlbumBuilderClass());
        if (c != null) return sAddMediaBuilder = c;
        try {
            for (Constructor<?> ctor : ReflectionCache.findClass("com.google.android.apps.photos.album.tasks.AddMediaToAlbumTask").getDeclaredConstructors()) {
                if (ctor.getParameterTypes().length == 1 && ctor.getParameterTypes()[0] != Object.class) return sAddMediaBuilder = ctor.getParameterTypes()[0];
            }
        } catch (Throwable t) { Logger.printInfo(() -> "Could not resolve builder from AddMediaToAlbumTask: " + t.getMessage()); }
        return sAddMediaBuilder = firstClass(Arrays.asList(ToolkitMappings.ADD_MEDIA_TO_ALBUM_BUILDER_CLASSES));
    }

    private static Object runAddMediaToAlbumTask(Context ctx, int accId, String title, String albumKey, List<String> keys) throws Exception {
        Class<?> bc = resolveAddMediaBuilder();
        if (bc == null) throw new ClassNotFoundException("Missing AddMediaToAlbumTask builder");
        Constructor<?> ctor = null;
        for (Constructor<?> c : bc.getDeclaredConstructors()) {
            if (c.getParameterTypes().length == 1 && (c.getParameterTypes()[0] == int.class || c.getParameterTypes()[0] == Integer.class)) { ctor = c; break; }
        }
        if (ctor == null && bc.getDeclaredConstructors().length > 0) ctor = bc.getDeclaredConstructors()[0];
        if (ctor == null) throw new NoSuchMethodException("No constructor for " + bc.getName());
        ctor.setAccessible(true);
        Object b = ctor.newInstance(accId);
        if (title != null) setField(b, "c", title);
        if (albumKey != null) setField(b, "b", albumKey);
        if (keys != null && !keys.isEmpty()) setField(b, "d", keys);
        Method build = null;
        for (Method m : bc.getDeclaredMethods()) if (m.getReturnType().getName().contains("AddMediaToAlbumTask") && m.getParameterTypes().length == 0) { build = m; break; }
        if (build == null) build = bc.getMethod("a");
        build.setAccessible(true);
        Object task = build.invoke(b);
        return task != null ? runTaskSync(ctx, task) : null;
    }

    static String createNativeCloudAlbum(Context ctx, int accId, String title, List<String> keys, int[] outAdded) {
        String key = null; int added = 0;
        try {
            try {
                Object res = runAddMediaToAlbumTask(ctx, accId, title, null, keys);
                if (res != null && getTaskStatusCode(res) == 200) {
                    Bundle b = getTaskResultBundle(res);
                    if (b != null) { key = b.getString("album_media_key"); added = b.getInt("num_added", keys != null ? keys.size() : 0); }
                    if (key != null && !key.isEmpty()) {
                        if (outAdded != null && outAdded.length > 0) outAdded[0] = added;
                        triggerOnlineSync(ctx, accId); notifyUiChanges(ctx, accId); return key;
                    }
                }
            } catch (Throwable t) { Logger.printException(() -> "AddMediaToAlbumTask failed, trying CreateEnvelopeTask", t); }
            Class<?> bemf = ReflectionCache.findClassOrNull("bemf");
            if (bemf != null) try {
                Object bldr = bemf.getConstructor(long.class).newInstance(System.currentTimeMillis());
                bemf.getField("x").setInt(bldr, 4); bemf.getField("g").set(bldr, title);
                try { bemf.getField("r").setBoolean(bldr, title != null && !title.isEmpty()); } catch (Throwable ignored) {}
                Class<?> bemg = Class.forName("bemg");
                Object t = Class.forName("adwr").getMethod("d", int.class, bemg).invoke(null, accId, bemg.getConstructor(bemf).newInstance(bldr));
                Bundle b = getTaskResultBundle(t != null ? runTaskSync(ctx, t) : null);
                if (b != null) {
                    key = b.getString("envelope_media_key");
                    if (key == null || key.isEmpty()) {
                        Parcelable sd = b.getParcelable("envelope_share_details");
                        if (sd != null) key = (String) Class.forName("bemk").getField("a").get(sd);
                    }
                }
                if (key != null && !key.isEmpty() && keys != null && !keys.isEmpty()) added = addMediaToCloudAlbum(ctx, accId, key, keys);
            } catch (Throwable ignored) {}
            if (key != null && !key.isEmpty()) {
                if (title != null && !title.isEmpty()) setCloudAlbumTitle(ctx, accId, key, title);
                if (outAdded != null && outAdded.length > 0) outAdded[0] = added;
                triggerOnlineSync(ctx, accId); notifyUiChanges(ctx, accId); return key;
            }
        } catch (Throwable t) { Logger.printException(() -> "Error in createNativeCloudAlbum", t); }
        return null;
    }

    static boolean setCloudAlbumTitle(Context ctx, int accId, String key, String title) {
        if (ctx == null || key == null || key.isEmpty() || title == null || title.isEmpty()) return false;
        boolean ok = false;
        try {
            try {
                Class<?> mbwC = Class.forName("mbw"); Constructor<?> mc = mbwC.getDeclaredConstructor(); mc.setAccessible(true);
                Object mbw = mc.newInstance();
                mbwC.getField("c").set(mbw, key); mbwC.getField("e").set(mbw, title); mbwC.getField("b").setInt(mbw, 7);
                Constructor<?> mbsC = Class.forName("mbs").getDeclaredConstructor(Context.class, int.class, mbwC); mbsC.setAccessible(true);
                if (flushBundleActionId(ctx, accId, runTaskSync(ctx, wrapAction(accId, mbsC.newInstance(ctx, accId, mbw))))) ok = true;
            } catch (Throwable ignored) {}
            try {
                Class<?> ahnv = Class.forName("ahnv"), cetrC = Class.forName("cetr");
                Object rpc = Class.forName("mms").getConstructor(ahnv, String.class, int.class).newInstance(ahnv.getMethod("a", String.class).invoke(null, key), title, 2);
                Object cetr = getServiceLocator(ctx, cetrC);
                if (cetr != null) { cetrC.getMethod("b", Integer.class, Class.forName("ceup")).invoke(cetr, accId, rpc); ok = true; }
            } catch (Throwable ignored) {}
            try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, true)) {
                if (db != null) {
                    ContentValues cv = new ContentValues(); cv.put("title", title);
                    if (StorageScanner.hasTable(db, "envelopes") && db.update("envelopes", cv, "media_key = ?", new String[]{key}) > 0) ok = true;
                    if (StorageScanner.hasTable(db, "collections") && db.update("collections", cv, "associated_envelope_media_key = ? OR collection_media_key = ?", new String[]{key, key}) > 0) ok = true;
                }
            } catch (Throwable ignored) {}
        } catch (Throwable t) { Logger.printException(() -> "Error in setCloudAlbumTitle", t); }
        return ok;
    }

    static int addMediaToCloudAlbum(Context ctx, int accId, String key, List<String> keys) {
        if (ctx == null || key == null || key.isEmpty() || keys == null || keys.isEmpty()) return 0;
        boolean isPrivate = false;
        try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, false)) {
            if (db != null && StorageScanner.hasTable(db, "collections")) {
                try (Cursor c = db.rawQuery("SELECT 1 FROM collections WHERE collection_media_key = ? LIMIT 1", new String[]{key})) { isPrivate = c != null && c.moveToFirst(); }
            }
        } catch (Throwable ignored) {}
        if (isPrivate) try {
            Object res = runAddMediaToAlbumTask(ctx, accId, null, key, keys);
            if (res != null && getTaskStatusCode(res) == 200) {
                Bundle b = getTaskResultBundle(res); return b != null ? b.getInt("num_added", keys.size()) : keys.size();
            }
        } catch (Throwable ignored) {}
        Class<?> lamwa = firstClass(ToolkitBindings.candidates(ToolkitBindings.getAddMediaToEnvelopeBuilderClass(), ToolkitMappings.ADD_MEDIA_TO_ENVELOPE_BUILDER_CLASSES));
        if (lamwa == null) return 0;
        int total = 0;
        for (int i = 0; i < keys.size(); i += 100) {
            List<String> chunk = keys.subList(i, Math.min(i + 100, keys.size()));
            try {
                Constructor<?> ctor = null;
                for (Constructor<?> c : lamwa.getDeclaredConstructors()) if (c.getParameterTypes().length == 1) { ctor = c; break; }
                if (ctor == null) ctor = lamwa.getConstructor(byte[].class);
                ctor.setAccessible(true);
                Object b = ctor.newInstance(new Object[]{null});
                lamwa.getField("a").setInt(b, accId); lamwa.getField("g").set(b, key); lamwa.getField("h").set(b, chunk);
                try { lamwa.getField("d").set(b, Collections.emptyMap()); } catch (Throwable ignored) {}
                Object res = runTaskSync(ctx, lamwa.getMethod("d").invoke(b));
                if (res != null && getTaskStatusCode(res) == 200) {
                    Bundle bn = getTaskResultBundle(res); total += bn != null ? bn.getInt("added_media_count", chunk.size()) : chunk.size();
                } else if (chunk.size() > 1) {
                    int mid = chunk.size() / 2;
                    total += addMediaToCloudAlbum(ctx, accId, key, chunk.subList(0, mid)) + addMediaToCloudAlbum(ctx, accId, key, chunk.subList(mid, chunk.size()));
                }
            } catch (Throwable t) { Logger.printException(() -> "Error in addMediaToCloudAlbum chunk", t); }
        }
        return total;
    }

    static boolean deleteCloudAlbum(Context ctx, int accId, String key) {
        if (ctx == null || key == null || key.isEmpty()) return false;
        try {
            Object optKey = resolveMediaKey(key);
            boolean shared = false, owner = true, ok = false;
            try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, false)) {
                if (db != null && StorageScanner.hasTable(db, "envelopes")) {
                    try (Cursor c = db.rawQuery("SELECT owner_actor_id, viewer_actor_id FROM envelopes WHERE media_key = ? LIMIT 1", new String[]{key})) {
                        if (c != null && c.moveToFirst()) { shared = true; if (c.getString(0) != null && c.getString(1) != null) owner = c.getString(0).equals(c.getString(1)); }
                    }
                }
            } catch (Throwable ignored) {}
            try {
                Object task = (shared && optKey != null)
                        ? Class.forName("com.google.android.apps.photos.album.removealbum.DeleteSharedCollectionTask").getConstructors()[0].newInstance(accId, optKey, !owner, owner)
                        : Class.forName("com.google.android.apps.photos.album.removealbum.RemoteOptimisticallyDeleteCollectionTask").getConstructor(int.class, String.class).newInstance(accId, key);
                ok = getTaskStatusCode(runTaskSync(ctx, task)) == 200;
            } catch (Throwable ignored) {}
            try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, true)) {
                if (db != null) {
                    db.delete("collections", "collection_media_key = ?", new String[]{key});
                    db.delete("envelopes", "media_key = ?", new String[]{key});
                    ContentValues cv = new ContentValues(); cv.putNull("collection_id");
                    db.update("remote_media", cv, "collection_id = ?", new String[]{key});
                    db.update("shared_media", cv, "collection_id = ?", new String[]{key});
                    ok = true;
                }
            } catch (Throwable ignored) {}
            return ok;
        } catch (Throwable t) { Logger.printException(() -> "Error in deleteCloudAlbum", t); return false; }
    }

    private static Object createKeysColl(Context ctx, int accId, List<String> keys) {
        if (keys == null || keys.isEmpty()) return null;
        for (String[] p : ToolkitBindings.pairCandidates(ToolkitBindings.getKeysCollectionClass(), ToolkitBindings.getKeysCollectionMethod(), ToolkitMappings.KEYS_COLLECTION_FACTORIES)) {
            try {
                Class<?> c = ReflectionCache.findClassOrNull(p[0]);
                Method m = c != null ? ReflectionCache.getMethodOrNull(c, p[1], int.class, List.class) : null;
                if (m != null) return m.invoke(null, accId, keys);
            } catch (Throwable ignored) {}
        }
        for (String bn : ToolkitBindings.candidates(ToolkitBindings.getKeysCollectionBuilder(), ToolkitMappings.KEYS_COLLECTION_BUILDERS)) {
            try {
                Class<?> bc = ReflectionCache.findClassOrNull(bn);
                if (bc != null) {
                    Object b = bc.getConstructor().newInstance();
                    bc.getField("a").setInt(b, accId); bc.getField("b").set(b, keys);
                    bc.getField("d").setBoolean(b, true); bc.getField("e").setBoolean(b, true);
                    return bc.getMethod("a").invoke(b);
                }
            } catch (Throwable ignored) {}
        }
        return StructuralSymbolResolver.resolveKeysMediaCollection(ctx, accId, keys);
    }

    private static Object createIdsColl(int accId, List<Long> mediaIds) {
        if (mediaIds == null || mediaIds.isEmpty()) return null;
        try {
            Class<?> ahnj = null;
            for (String n : new String[]{"ahnj", "ahed", "ahdy"}) {
                Class<?> c = ReflectionCache.findClassOrNull(n);
                if (c != null) try { c.getConstructor(long.class); ahnj = c; break; } catch (NoSuchMethodException ignored) {}
            }
            List<Object> ids = new ArrayList<>(mediaIds.size());
            if (ahnj != null) { Constructor<?> ct = ahnj.getConstructor(long.class); for (Long id : mediaIds) ids.add(ct.newInstance(id)); } else ids.addAll(mediaIds);
            for (String n : new String[]{"pfr", "pda", "pgw", "nbw"}) {
                Class<?> cc = ReflectionCache.findClassOrNull(n);
                if (cc != null) try { return cc.getConstructor(int.class, List.class).newInstance(accId, ids); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static synchronized void resolveLoader() {
        if (sLoaderResolved) return;
        for (String n : ToolkitBindings.candidates(ToolkitBindings.getCoreMediaLoaderClass(), ToolkitMappings.CORE_MEDIA_LOADER_CLASSES)) {
            Class<?> c = ReflectionCache.findClassOrNull(n);
            if (c == null) continue;
            for (Method m : c.getMethods()) if (Modifier.isStatic(m.getModifiers()) && List.class.isAssignableFrom(m.getReturnType())
                    && m.getParameterCount() >= 2 && m.getParameterTypes()[0] == Context.class) {
                sCoreLoader = c; if (m.getParameterCount() >= 3) sDefaultFeatures = getStatic(m.getParameterTypes()[2], "a"); break;
            }
            if (sCoreLoader != null) break;
        }
        if (sDefaultFeatures == null) for (String n : ToolkitBindings.candidates(ToolkitBindings.getFeaturesRequestClass(), "zex", "yqf", "ytc", "yyr", "wqb", "yvp")) {
            Class<?> c = ReflectionCache.findClassOrNull(n);
            if (c != null && Parcelable.class.isAssignableFrom(c)) { Object v = getStatic(c, "a"); if (v != null) { sDefaultFeatures = v; break; } }
        }
        sLoaderResolved = true;
    }

    private static List<?> loadColl(Context ctx, Object coll, Object featOverride) {
        if (ctx == null || coll == null) return Collections.emptyList();
        resolveLoader();
        Class<?> loader = sCoreLoader; Object feat = featOverride != null ? featOverride : sDefaultFeatures;
        if (loader == null) return Collections.emptyList();
        for (Method m : loader.getMethods()) {
            if (!Modifier.isStatic(m.getModifiers()) || !List.class.isAssignableFrom(m.getReturnType()) || m.getParameterCount() < 2
                    || m.getParameterTypes()[0] != Context.class || !m.getParameterTypes()[1].isAssignableFrom(coll.getClass())) continue;
            try {
                if (m.getParameterCount() == 3 && feat != null && m.getParameterTypes()[2].isAssignableFrom(feat.getClass())) {
                    List<?> r = (List<?>) m.invoke(null, ctx, coll, feat); if (r != null) return r;
                }
                Object[] a = new Object[m.getParameterCount()]; a[0] = ctx; a[1] = coll;
                for (int i = 2; i < a.length; i++) {
                    Class<?> pc = m.getParameterTypes()[i];
                    a[i] = (feat != null && pc.isAssignableFrom(feat.getClass())) ? feat : getStatic(pc, "a");
                }
                List<?> r = (List<?>) m.invoke(null, a); if (r != null) return r;
            } catch (Throwable ignored) {}
        }
        return Collections.emptyList();
    }

    private static Object buildFeaturesRequest(Context ctx) {
        try {
            Class<?> bCls = null, rCls = null;
            for (String[] p : ToolkitBindings.pairCandidates(ToolkitBindings.getFeaturesRequestBuilderClass(), ToolkitBindings.getFeaturesRequestClass(), ToolkitMappings.FEATURES_REQUEST_PAIRS)) {
                Class<?> b = ReflectionCache.findClassOrNull(p[0]), r = ReflectionCache.findClassOrNull(p[1]);
                if (b != null && r != null) { bCls = b; rCls = r; break; }
            }
            if (bCls == null || rCls == null) return sDefaultFeatures;
            Object b = bCls.getConstructor(boolean.class).newInstance(true);
            Method dm = bCls.getMethod("d", rCls);
            try {
                Method bm = bCls.getMethod("b", Class.class);
                Class<?> dc = dedupFeatCls(), rc = remoteFeatCls();
                if (dc != null) bm.invoke(b, dc);
                if (rc != null) bm.invoke(b, rc);
            } catch (Throwable ignored) {}
            for (String[] cf : new String[][]{{"neb", "a"}, {"com.google.android.apps.photos.favorites.FavoritesTask", "c"}, {"bjiq", "a"}, {"ajbk", "b"}}) {
                try { Field f = Class.forName(cf[0]).getDeclaredField(cf[1]); f.setAccessible(true); Object v = f.get(null); if (v != null) dm.invoke(b, v); } catch (Throwable ignored) {}
            }
            if (ctx != null) try { Object ov = Class.forName("out").getMethod("a", Context.class).invoke(null, ctx); if (ov != null) dm.invoke(b, ov); } catch (Throwable ignored) {}
            Object av = getStatic(firstClass(ToolkitBindings.candidates(ToolkitBindings.getArchiveServiceClass(), ToolkitMappings.ARCHIVE_SERVICE_CLASSES)), "a");
            if (av != null) dm.invoke(b, av);
            return bCls.getMethod("a").invoke(b);
        } catch (Throwable t) { return sDefaultFeatures; }
    }

    private static List<Long> resolveIds(Context ctx, int accId, List<MediaItem> items) {
        List<Long> ids = new ArrayList<>();
        if (items == null || items.isEmpty()) return ids;
        try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, false)) {
            if (db == null) return ids;
            for (MediaItem it : items) {
                if (it.dedupKey == null || it.dedupKey.trim().isEmpty()) continue;
                for (String t : new String[]{"media", "account_local_locked_media", "remote_locked_media"}) {
                    if (!StorageScanner.hasTable(db, t)) continue;
                    try (Cursor c = db.rawQuery("SELECT _id FROM " + t + " WHERE dedup_key = ? LIMIT 1", new String[]{it.dedupKey.trim()})) {
                        if (c != null && c.moveToFirst()) { ids.add(c.getLong(0)); break; }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return ids;
    }

    static List<?> loadCoreMediaItems(Context ctx, int accId, List<MediaItem> items, boolean forTrash) {
        List<Object> out = new ArrayList<>();
        if (ctx == null || items == null || items.isEmpty()) return out;
        Object feat = null;
        if (forTrash) {
            resolveLoader();
            feat = getStatic(firstClass(Arrays.asList(ToolkitMappings.TRASH_PROVIDER_CLASSES)), "a");
            if (feat == null) feat = buildFeaturesRequest(ctx);
        }
        List<String> keys = StorageScanner.resolveRemoteMediaKeys(ctx, accId, items);
        for (int i = 0; i < keys.size(); i += 100) loadSplitting(ctx, accId, keys.subList(i, Math.min(i + 100, keys.size())), null, feat, out);
        if (out.size() < items.size()) {
            List<Long> ids = resolveIds(ctx, accId, items);
            for (int i = 0; i < ids.size(); i += 100) loadSplitting(ctx, accId, null, ids.subList(i, Math.min(i + 100, ids.size())), feat, out);
        }
        return out;
    }

    private static void loadSplitting(Context ctx, int accId, List<String> keys, List<Long> ids, Object feat, List<Object> out) {
        int sz = keys != null ? keys.size() : (ids != null ? ids.size() : 0);
        if (sz == 0) return;
        try {
            Object coll = keys != null ? createKeysColl(ctx, accId, keys) : createIdsColl(accId, ids);
            List<?> loaded = coll != null ? loadColl(ctx, coll, feat) : null;
            if (loaded != null && (loaded.size() >= sz || (sz == 1 && !loaded.isEmpty()))) { out.addAll(loaded); return; }
        } catch (Throwable t) { SafeLog.e("morphe: StorageScanner", "Error loading core media chunk (" + sz + ")", t); }
        if (sz >= 2) {
            int h = sz / 2;
            loadSplitting(ctx, accId, keys != null ? keys.subList(0, h) : null, ids != null ? ids.subList(0, h) : null, feat, out);
            loadSplitting(ctx, accId, keys != null ? keys.subList(h, sz) : null, ids != null ? ids.subList(h, sz) : null, feat, out);
        }
    }

    private static Object resolveSourceToken(Context ctx, Class<?> srcCls) {
        if (ctx == null) return null;
        String bc = ToolkitBindings.getMoveToTrashSourceHelperClass(), bm = ToolkitBindings.getMoveToTrashSourceHelperMethod();
        if (!bc.isEmpty() && !bm.isEmpty()) try {
            Class<?> h = ReflectionCache.findClassOrNull(bc);
            Method m = h != null ? ReflectionCache.getMethodOrNull(h, bm, Context.class) : null;
            Object r = m != null ? m.invoke(null, ctx) : null;
            if (r != null && (srcCls == null || srcCls.isInstance(r))) return r;
        } catch (Throwable ignored) {}
        for (String hn : ToolkitBindings.candidates(bc, "udm", "ttk", "trf", "two", "rom", "tpk", "trn")) {
            Class<?> h = ReflectionCache.findClassOrNull(hn);
            if (h == null) continue;
            for (Method m : h.getMethods()) if (Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 1
                    && Context.class.isAssignableFrom(m.getParameterTypes()[0])
                    && (srcCls != null ? m.getReturnType().equals(srcCls) : m.getReturnType() != void.class)) {
                try { Object r = m.invoke(null, ctx); if (r != null) return r; } catch (Throwable ignored) {}
            }
        }
        return getStatic(srcCls, "a");
    }

    private static Object feature(Object media, Class<?> fc) {
        if (media != null && fc != null) for (String m : new String[]{"b", "c"}) {
            try { return ReflectionCache.getMethod(media.getClass(), m, Class.class).invoke(media, fc); } catch (Throwable ignored) {}
        }
        return null;
    }

    private static String extractDedupKey(Object media, Class<?> zon) {
        Object f = feature(media, zon);
        if (f == null) return null;
        try {
            Method am = ReflectionCache.getMethodOrNull(f.getClass(), "a");
            if (am != null && am.getReturnType() == String.class) { String s = (String) am.invoke(f); if (s != null && !s.isEmpty()) return s; }
            Object opt = ReflectionCache.getDeclaredField(f.getClass(), "a").get(f);
            if (opt != null) try {
                if (Boolean.TRUE.equals(ReflectionCache.getMethod(opt.getClass(), "isPresent").invoke(opt))) {
                    Object v = ReflectionCache.getMethod(opt.getClass(), "get").invoke(opt);
                    if (v != null) { Object b = getField(v, "b"); return b != null ? b.toString() : v.toString(); }
                }
            } catch (Throwable ignored) { return opt.toString(); }
        } catch (Throwable ignored) {}
        return null;
    }

    private static List<String> extractMediaKeys(Object media, Class<?> bams) {
        List<String> res = new ArrayList<>();
        Object f = feature(media, bams);
        if (f != null) try {
            Object v = ReflectionCache.getDeclaredField(f.getClass(), "a").get(f);
            if (v instanceof List) for (Object k : (List<?>) v) { if (k != null) res.add(k.toString()); }
            else if (v != null) res.add(v.toString());
        } catch (Throwable ignored) {}
        return res;
    }

    private static List<Object> filterByKeys(List<?> loaded, List<MediaItem> items, boolean substr) {
        List<Object> matched = new ArrayList<>();
        if (loaded == null || loaded.isEmpty()) return matched;
        if (!substr && (items == null || items.isEmpty() || items.size() == loaded.size())) { matched.addAll(loaded); return matched; }
        Set<String> dks = new HashSet<>(), mks = new HashSet<>();
        if (items != null) for (MediaItem it : items) {
            if (it.dedupKey != null && !it.dedupKey.trim().isEmpty()) dks.add(substr ? it.dedupKey.trim().toLowerCase() : it.dedupKey);
            if (it.mediaKey != null && !it.mediaKey.trim().isEmpty()) (substr ? mks : dks).add(substr ? it.mediaKey.trim().toLowerCase() : it.mediaKey);
        }
        Class<?> zon = dedupFeatCls(), bams = substr ? remoteFeatCls() : null;
        for (Object m : loaded) {
            if (m == null) continue;
            boolean hit = false;
            String dk = zon != null ? extractDedupKey(m, zon) : null;
            if (dk != null && !dk.isEmpty()) hit = !substr ? dks.contains(dk) : anyContains(dks, dk.toLowerCase());
            if (!hit && bams != null) for (String k : extractMediaKeys(m, bams)) if (anyContains(mks, k.toLowerCase())) { hit = true; break; }
            if (hit) matched.add(m);
        }
        if (matched.isEmpty()) matched.addAll(loaded);
        return matched;
    }
    private static boolean anyContains(Set<String> set, String c) { for (String t : set) if (c.contains(t) || t.contains(c)) return true; return false; }

    static boolean executeOnlineTrashTask(Context ctx, int accId, List<MediaItem> items) {
        return ctx != null && runChunked(items, 100, ch -> {
            boolean ok = false;
            try {
                List<?> core = loadCoreMediaItems(ctx, accId, ch, true);
                if (!core.isEmpty()) {
                    Constructor<?> ct = Class.forName("com.google.android.apps.photos.trash.MoveToTrashActionWrapper").getConstructors()[0];
                    Class<?>[] pt = ct.getParameterTypes();
                    Object mode = getStatic(pt[2], "b");
                    if (mode == null && pt[2].getEnumConstants() != null && pt[2].getEnumConstants().length > 1) mode = pt[2].getEnumConstants()[1];
                    ok = getTaskStatusCode(runTaskSync(ctx, ct.newInstance(accId, wrapCollection(pt[1], core), mode, resolveSourceToken(ctx, pt[3])))) == 200;
                }
            } catch (Throwable t) { SafeLog.w("morphe: StorageScanner", "MoveToTrashActionWrapper chunk failed", t); }
            return ok || fallbackMoveToTrash(ctx, accId, ch);
        });
    }

    private static boolean fallbackMoveToTrash(Context ctx, int accId, List<MediaItem> ch) {
        try {
            List<String> mKeys = StorageScanner.resolveRemoteMediaKeys(ctx, accId, ch);
            LinkedHashSet<String> dSet = new LinkedHashSet<>();
            for (MediaItem it : ch) if (it.dedupKey != null && !it.dedupKey.trim().isEmpty()) dSet.add(it.dedupKey.trim());
            List<String> dKeys = new ArrayList<>(dSet);
            Method rm = null;
            List<String> mNames = ToolkitBindings.candidates(ToolkitBindings.getMoveToTrashActionMethod(), "r");
            if (!mKeys.isEmpty() || !dKeys.isEmpty()) out: for (String cand : ToolkitBindings.candidates(ToolkitBindings.getMoveToTrashActionClass(), ToolkitMappings.MOVE_TO_TRASH_ACTION_CLASSES)) {
                Class<?> c = ReflectionCache.findClassOrNull(cand);
                if (c != null) for (Method m : c.getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (mNames.contains(m.getName()) && Modifier.isStatic(m.getModifiers()) && pt.length == 6 && pt[0] == int.class && Collection.class.isAssignableFrom(pt[1])) { rm = m; break out; }
                }
            }
            if (rm == null) return false;
            List<Object> localIds = new ArrayList<>();
            for (String k : (!mKeys.isEmpty() ? mKeys : dKeys)) { Object id = resolveMediaKey(k); if (id != null) localIds.add(id); }
            Object act = rm.invoke(null, accId, localIds, mKeys, dKeys, localIds, resolveSourceToken(ctx, rm.getParameterTypes()[5]));
            try {
                Object w = wrapAction(accId, act);
                try { w.getClass().getMethod("c").invoke(w); } catch (Throwable ignored) {}
                if (getTaskStatusCode(runTaskSync(ctx, w)) == 200) return true;
            } catch (Throwable ignored) {}
            try { act.getClass().getMethod("a", Context.class).invoke(act, ctx); } catch (Throwable ignored) {}
            Object res = act.getClass().getMethod("d", Context.class, int.class).invoke(act, ctx, 0);
            return res != null && res.toString().contains("SUCCESS");
        } catch (Throwable ignored) { return false; }
    }

    private static Object createTrashColl(Context ctx, int accId) {
        for (String[] p : ToolkitBindings.pairCandidates(ToolkitBindings.getTrashFactoryClass(), ToolkitBindings.getTrashFactoryMethod(), ToolkitMappings.TRASH_FACTORIES)) {
            try { Class<?> c = ReflectionCache.findClassOrNull(p[0]); Object r = c != null ? c.getMethod(p[1], int.class).invoke(null, accId) : null; if (r != null) return r; } catch (Throwable ignored) {}
        }
        for (String tn : ToolkitBindings.candidates(ToolkitBindings.getTrashCollectionClass(), ToolkitMappings.TRASH_COLLECTION_CLASSES)) {
            Class<?> c = ReflectionCache.findClassOrNull(tn);
            if (c == null) continue;
            try { return c.getConstructor(int.class).newInstance(accId); } catch (Throwable ignored) {}
            for (String m : new String[]{"a", "b"}) try { Object r = c.getMethod(m, int.class).invoke(null, accId); if (r != null) return r; } catch (Throwable ignored) {}
        }
        return StructuralSymbolResolver.resolveTrashMediaCollection(ctx, accId);
    }

    static void syncCloudTrashToLocalDb(Context ctx, AccountInfo acc) {
        if (ctx == null || acc == null) return;
        try {
            Object ref = createTrashColl(ctx, acc.accountId);
            List<?> all = ref != null ? loadColl(ctx, ref, null) : Collections.emptyList();
            if (all.isEmpty()) return;
            Class<?> zon = dedupFeatCls(), bams = remoteFeatCls();
            List<String> dKeys = new ArrayList<>(), mKeys = new ArrayList<>();
            for (Object m : all) {
                String d = zon != null ? extractDedupKey(m, zon) : null;
                if (d != null && !d.isEmpty()) dKeys.add(d);
                if (bams != null) mKeys.addAll(extractMediaKeys(m, bams));
            }
            try (SQLiteDatabase db = StorageScanner.openDb(new File(acc.dbPath), true)) {
                if (db == null) return;
                db.beginTransaction();
                try {
                    long now = System.currentTimeMillis();
                    boolean hasSt = StorageScanner.hasColumn(db, "remote_media", "state"), hasM = StorageScanner.hasTable(db, "media");
                    ContentValues cv = new ContentValues(); if (hasSt) cv.put("state", 2); cv.put("trash_timestamp", now);
                    ContentValues mCv = new ContentValues(); mCv.put("trash_timestamp", now); mCv.put("is_deleted", 1);
                    for (String dk : dKeys) {
                        db.update("remote_media", cv, "dedup_key = ? AND (state != 2 OR trash_timestamp IS NULL OR trash_timestamp = 0)", new String[]{dk});
                        if (hasM) db.update("media", mCv, "dedup_key = ?", new String[]{dk});
                    }
                    for (String mk : mKeys) db.update("remote_media", cv, "media_key = ? AND (state != 2 OR trash_timestamp IS NULL OR trash_timestamp = 0)", new String[]{mk});
                    db.setTransactionSuccessful();
                } finally { db.endTransaction(); }
            }
        } catch (Throwable ignored) {}
    }

    static boolean executeOnlineRestoreTask(Context ctx, int accId, List<MediaItem> items) {
        return ctx != null && runChunked(items, 100, ch -> {
            Object ref = createTrashColl(ctx, accId);
            List<?> all = ref != null ? loadColl(ctx, ref, null) : Collections.emptyList();
            List<?> core = all.isEmpty() ? loadCoreMediaItems(ctx, accId, ch, false) : filterByKeys(all, ch, true);
            if (core.isEmpty()) return false;
            Constructor<?> ct = Class.forName("com.google.android.apps.photos.trash.restore.RestoreActionTask").getConstructors()[0];
            if (getTaskStatusCode(runTaskSync(ctx, ct.newInstance(accId, wrapCollection(ct.getParameterTypes()[1], core), true))) == 200) return true;
            Class<?> ri = firstClass(ToolkitBindings.candidates(ToolkitBindings.getRestoreServiceClass(), "bmpt", "bjim"));
            Object impl = ri != null ? getServiceLocator(ctx, ri) : null;
            if (impl == null) {
                Class<?> ic = firstClass(ToolkitBindings.candidates(ToolkitBindings.getRestoreImplClass(), "bmrk"));
                if (ic != null) impl = ic.getConstructor(Context.class).newInstance(ctx);
            }
            if (impl != null) for (Method m : impl.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if ("a".equals(m.getName()) && pt.length == 4 && pt[0] == int.class && Collection.class.isAssignableFrom(pt[1]) && pt[2] == boolean.class) {
                    Object src = resolveSourceToken(ctx, pt[3]), act = src != null ? m.invoke(impl, accId, core, false, src) : null;
                    if (act != null) { act.getClass().getMethod("a").invoke(act); return true; }
                }
            }
            return false;
        });
    }

    static boolean executeOnlineArchiveTask(Context ctx, int accId, List<MediaItem> items, boolean arch) {
        return ctx != null && runChunked(items, 100, ch -> {
            List<String> rKeys = StorageScanner.resolveRemoteMediaKeys(ctx, accId, ch);
            List<?> core = loadCoreMediaItems(ctx, accId, ch, false);
            if (!core.isEmpty()) {
                try {
                    Constructor<?> tCt = Class.forName("com.google.android.apps.photos.undoaction.MediaUndoActionTask").getConstructors()[0];
                    Class<?> iface = tCt.getParameterTypes()[1];
                    for (String n : ToolkitBindings.candidates(ToolkitBindings.getArchiveUndoActionClass(), "shn", "rxq", "rvh", "rzl", "ptf")) {
                        Class<?> c = ReflectionCache.findClassOrNull(n);
                        if (c == null || !iface.isAssignableFrom(c)) continue;
                        for (Constructor<?> ac : c.getConstructors()) {
                            Class<?>[] pt = ac.getParameterTypes();
                            if (pt.length == 5 && pt[0] == int.class && pt[1] == boolean.class && pt[2] == int.class && pt[4] == String.class) {
                                Object ua = ac.newInstance(accId, arch, 2, wrapCollection(pt[3], core), "UndoableActionManager-Act");
                                if (getTaskStatusCode(runTaskSync(ctx, tCt.newInstance("UndoableActionManager-Act", ua, false, true))) == 200) return true;
                                break;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
                if (arch) try {
                    Class<?> tc = ReflectionCache.findClassOrNull("com.google.android.apps.photos.archive.ArchiveTask");
                    if (tc != null && getTaskStatusCode(runTaskSync(ctx, tc.getConstructor(int.class, Set.class, int.class).newInstance(accId, new LinkedHashSet<>(core), 2))) == 200) return true;
                } catch (Throwable ignored) {}
                if (fallbackArchiveSvc(ctx, accId, core, arch)) return true;
            }
            return !rKeys.isEmpty() && fallbackArchiveBuilder(ctx, accId, rKeys, arch);
        });
    }

    private static boolean fallbackArchiveSvc(Context ctx, int accId, List<?> core, boolean arch) throws Exception {
        for (String n : ToolkitBindings.candidates(ToolkitBindings.getArchiveServiceClass(), ToolkitMappings.ARCHIVE_SERVICE_CLASSES)) {
            Class<?> sc = ReflectionCache.findClassOrNull(n);
            if (sc == null) continue;
            Object svc = getServiceLocator(ctx, sc);
            if (svc == null) try { svc = sc.getConstructor(Context.class).newInstance(ctx); } catch (Throwable ignored) {}
            if (svc == null) continue;
            for (String mn : ToolkitBindings.candidates(ToolkitBindings.getArchiveServiceMethod(), "a")) {
                Method m = ReflectionCache.getMethodOrNull(sc, mn, int.class, List.class, boolean.class, int.class);
                Object r = m != null ? m.invoke(svc, accId, core, arch, 2) : null;
                if (r != null) {
                    if (r instanceof Future) ((Future<?>) r).get(15, TimeUnit.SECONDS); else try { r.getClass().getMethod("a").invoke(r); } catch (Throwable ignored) {}
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean fallbackArchiveBuilder(Context ctx, int accId, List<String> keys, boolean arch) throws Exception {
        Class<?> bc = null;
        for (String cn : ToolkitBindings.candidates(ToolkitBindings.getArchiveBuilderClass(), ToolkitMappings.ARCHIVE_BUILDER_CLASSES)) {
            Class<?> c = ReflectionCache.findClassOrNull(cn);
            if (c != null && ReflectionCache.getMethodOrNull(c, "d", int.class) != null) { bc = c; break; }
        }
        if (bc == null) return false;
        Object b = bc.getConstructor().newInstance();
        bc.getMethod("d", int.class).invoke(b, accId); bc.getField("b").setBoolean(b, arch); bc.getField("c").setInt(b, 2);
        Method cm = ReflectionCache.getMethodOrNull(bc, "c", List.class); if (cm != null) cm.invoke(b, keys);
        Object act = bc.getMethod("a").invoke(b);
        try {
            Object res = runTaskSync(ctx, wrapAction(accId, act));
            if (flushBundleActionId(ctx, accId, res) || getTaskStatusCode(res) == 200) return true;
        } catch (Throwable ignored) {}
        Object fut = act.getClass().getMethod("h", Context.class, int.class).invoke(act, ctx, 0);
        if (fut instanceof Future) { ((Future<?>) fut).get(15, TimeUnit.SECONDS); return true; }
        return false;
    }

    static boolean executeOnlineFavoriteTask(Context ctx, int accId, List<MediaItem> items, boolean fav) {
        return ctx != null && runChunked(items, 100, ch -> {
            List<?> core = loadCoreMediaItems(ctx, accId, ch, false);
            if (core.isEmpty()) return false;
            Constructor<?> fc = Class.forName("com.google.android.apps.photos.favorites.FavoritesTask").getConstructors()[0];
            Class<?> rc = fc.getParameterTypes()[3];
            Object reason = getStatic(rc, "a");
            if (reason == null && rc.getEnumConstants() != null && rc.getEnumConstants().length > 0) reason = rc.getEnumConstants()[0];
            return getTaskStatusCode(runTaskSync(ctx, fc.newInstance(accId, core, fav, reason))) == 200;
        });
    }

    private static Class<?> loadPhotosClass(Context ctx, String name) throws ClassNotFoundException {
        try { return ctx != null ? ctx.getClassLoader().loadClass(name) : Class.forName(name); }
        catch (Throwable ignored) { return Class.forName(name); }
    }

    private static Object createMarsMoveTask(Context ctx, int accId, Collection<?> core) {
        try {
            Class<?> tc = loadPhotosClass(ctx, "com.google." + "android.apps.photos.mars.actionhandler.impl.MarsMoveTask");
            for (Constructor<?> ct : tc.getDeclaredConstructors()) {
                ct.setAccessible(true); Class<?>[] p = ct.getParameterTypes();
                if (p.length == 3 && p[0] == Context.class && p[1] == int.class && Collection.class.isAssignableFrom(p[2])) return ct.newInstance(ctx, accId, core);
                if (p.length == 2 && p[0] == int.class && Collection.class.isAssignableFrom(p[1])) return ct.newInstance(accId, core);
                if (p.length == 1 && p[0] == String.class) {
                    Object t = ct.newInstance("mars_move_result");
                    for (Field f : tc.getDeclaredFields()) {
                        f.setAccessible(true);
                        if (f.getType() == int.class && !Modifier.isStatic(f.getModifiers())) f.setInt(t, accId);
                        else if (Collection.class.isAssignableFrom(f.getType())) f.set(t, core);
                    }
                    return t;
                }
            }
        } catch (Throwable t) { Logger.printException(() -> "createMarsMoveTask error", t); }
        return null;
    }

    static boolean executeOnlineMarsMoveTask(Context ctx, int accId, List<MediaItem> items) {
        if (ctx == null || items == null || items.isEmpty()) return false;
        int movedCount = 0;
        for (int i = 0; i < items.size(); i += 5) {
            int end = Math.min(i + 5, items.size());
            emitProgress("Encrypting & moving items (" + (i + 1) + "–" + end + " of " + items.size() + ")...");
            try {
                List<?> core = loadCoreMediaItems(ctx, accId, items.subList(i, end), false);
                Bundle b = getTaskResultBundle(!core.isEmpty() ? runTaskSync(ctx, createMarsMoveTask(ctx, accId, core)) : null);
                if (b != null) {
                    b.setClassLoader(ctx.getClassLoader());
                    Object moved = getField(b.getParcelable("mars_move_result"), "a");
                    if (moved instanceof Collection) movedCount += ((Collection<?>) moved).size();
                }
            } catch (Throwable ignored) {}
        }
        return movedCount > 0;
    }

    private static Object buildMarsRemoveTask(String name, int accId, Object imm, String[] cfg) {
        if (cfg == null || cfg.length != 5) return null;
        try {
            Class<?> ac = Class.forName(cfg[0]); Constructor<?> ctor = null;
            for (Constructor<?> c : ac.getDeclaredConstructors()) if (c.getParameterTypes().length == 3) { ctor = c; break; }
            if (ctor == null) return null;
            ctor.setAccessible(true);
            Object arg = ctor.getParameterTypes()[0] == int.class ? ctor.newInstance(accId, imm, 7) : ctor.newInstance(imm, accId, 7);
            Object enumVal = Class.forName(cfg[1]).getField(cfg[2]).get(null);
            for (Method m : Class.forName(cfg[3]).getMethods()) if (m.getName().equals(cfg[4]) && m.getParameterTypes().length == 4) {
                m.setAccessible(true); return unwrapTask(m.invoke(null, name, enumVal, "mars_remove_result", arg));
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static boolean executeOnlineMarsRemoveTask(Context ctx, int accId, List<MediaItem> items) {
        if (ctx == null || items == null || items.isEmpty()) return false;
        List<?> allCore = null;
        for (String cn : ToolkitBindings.candidates(ToolkitBindings.getMarsCollectionClass(), ToolkitMappings.MARS_COLLECTION_CLASSES)) {
            try {
                Constructor<?> c = Class.forName(cn).getConstructor(int.class); c.setAccessible(true);
                List<?> loaded = loadColl(ctx, c.newInstance(accId), null);
                if (!loaded.isEmpty()) { allCore = filterByKeys(loaded, items, false); break; }
            } catch (Throwable ignored) {}
        }
        if (allCore == null || allCore.isEmpty()) allCore = loadCoreMediaItems(ctx, accId, items, false);
        if (allCore == null || allCore.isEmpty()) return false;
        List<String[]> configs = new ArrayList<>();
        String bound = ToolkitBindings.getMarsRemoveConfig();
        if (!bound.isEmpty() && bound.split(",").length == 5) configs.add(bound.split(","));
        Collections.addAll(configs, ToolkitMappings.MARS_REMOVE_CONFIGS);
        String tName = "com.google." + "android.apps.photos.mars.actionhandler.impl.MarsMoveHandlerImpl.MarsRemoveTask";
        int okCount = 0;
        for (int i = 0; i < allCore.size(); i += 25) {
            int end = Math.min(i + 25, allCore.size());
            emitProgress("Decrypting & moving items (" + (i + 1) + "–" + end + " of " + allCore.size() + ")...");
            boolean ok = false;
            try {
                Object imm = toImmutableList(allCore.subList(i, end)), task = null;
                for (String[] cfg : configs) if ((task = buildMarsRemoveTask(tName, accId, imm, cfg)) != null) break;
                if (task == null) task = buildMarsRemoveTask(tName, accId, imm, StructuralSymbolResolver.resolveMarsRemoveConfig(ctx));
                if (task != null) {
                    Object res = runTaskSync(ctx, task); Bundle b = getTaskResultBundle(res);
                    if (b != null) { b.setClassLoader(ctx.getClassLoader()); Object r = getField(b.getParcelable("mars_remove_result"), "a"); if (r instanceof Collection && !((Collection<?>) r).isEmpty()) ok = true; }
                    if (!ok && getTaskStatusCode(res) == 200) ok = true;
                }
                if (!ok) {
                    Class<?> ajacC = Class.forName("ajac"); Object ajac = getServiceLocator(ctx, ajacC);
                    Object fut = ajac != null ? ajacC.getMethod("a", int.class, Collection.class, Executor.class).invoke(ajac, accId, imm, (Executor) Runnable::run) : null;
                    if (fut instanceof Future && ((Future<?>) fut).get(15, TimeUnit.SECONDS) != null) ok = true;
                }
            } catch (Throwable ignored) {}
            if (ok) { okCount++; syncUnlockedChunkDb(ctx, accId, i < items.size() ? items.subList(i, Math.min(i + 25, items.size())) : Collections.emptyList()); }
        }
        return okCount > 0;
    }

    private static void syncUnlockedChunkDb(Context ctx, int accId, List<MediaItem> chunk) {
        try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, true)) {
            if (db == null) return;
            db.beginTransaction();
            try {
                boolean hasLocked = StorageScanner.hasTable(db, "remote_locked_media"), hasRem = StorageScanner.hasTable(db, "remote_media");
                boolean hasLocLocked = StorageScanner.hasTable(db, "account_local_locked_media"), hasM = StorageScanner.hasTable(db, "media");
                for (MediaItem it : chunk) {
                    boolean hasMk = it.mediaKey != null && !it.mediaKey.isEmpty() && !it.mediaKey.equals(it.dedupKey);
                    String w = hasMk ? "(dedup_key = ? OR media_key = ?)" : "dedup_key = ?";
                    String[] args = hasMk ? new String[]{it.dedupKey, it.mediaKey} : new String[]{it.dedupKey};
                    ContentValues rv = new ContentValues(); boolean inLocked = false;
                    if (hasLocked && hasRem) try (Cursor c = db.query("remote_locked_media", null, w, args, null, null, null, "1")) {
                        if (c != null && c.moveToFirst()) {
                            inLocked = true;
                            for (int ci = 0; ci < c.getColumnCount(); ci++) {
                                String col = c.getColumnName(ci);
                                if ("_id".equalsIgnoreCase(col) || !StorageScanner.hasColumn(db, "remote_media", col)) continue;
                                int t = c.getType(ci);
                                if (t == Cursor.FIELD_TYPE_INTEGER) rv.put(col, c.getLong(ci));
                                else if (t == Cursor.FIELD_TYPE_FLOAT) rv.put(col, c.getDouble(ci));
                                else if (t == Cursor.FIELD_TYPE_STRING) rv.put(col, c.getString(ci));
                                else if (t == Cursor.FIELD_TYPE_BLOB) rv.put(col, c.getBlob(ci));
                                else if (t == Cursor.FIELD_TYPE_NULL) rv.putNull(col);
                            }
                        }
                    } catch (Throwable ignored) {}
                    if (hasRem) {
                        for (String cn : new String[]{"state", "is_archived", "trash_timestamp"}) if (StorageScanner.hasColumn(db, "remote_media", cn)) rv.put(cn, 0);
                        if (inLocked || it.isCloudBackedUp) {
                            if (!rv.containsKey("dedup_key") && it.dedupKey != null) rv.put("dedup_key", it.dedupKey);
                            if (!rv.containsKey("media_key") && it.mediaKey != null) rv.put("media_key", it.mediaKey);
                            if (!rv.containsKey("capture_timestamp") && it.captureTimestamp > 0) rv.put("capture_timestamp", it.captureTimestamp);
                            if (!rv.containsKey("utc_timestamp") && it.captureTimestamp > 0) rv.put("utc_timestamp", it.captureTimestamp);
                            if (!rv.containsKey("filename") && it.filename != null) rv.put("filename", it.filename);
                            if (!rv.containsKey("size_bytes") && it.sizeBytes > 0) rv.put("size_bytes", it.sizeBytes);
                            if (!rv.containsKey("type")) rv.put("type", (it.duration > 0 || (it.mimeType != null && it.mimeType.startsWith("video/"))) ? 2 : 1);
                            if (!rv.containsKey("mime_type") && it.mimeType != null && !it.mimeType.isEmpty()) rv.put("mime_type", it.mimeType);
                            if (!rv.containsKey("quota_charged_bytes") && it.quotaBytes >= 0 && StorageScanner.hasColumn(db, "remote_media", "quota_charged_bytes")) rv.put("quota_charged_bytes", it.quotaBytes);
                            db.insertWithOnConflict("remote_media", null, rv, SQLiteDatabase.CONFLICT_REPLACE);
                        } else {
                            boolean useMk = StorageScanner.hasColumn(db, "remote_media", "media_key") && hasMk;
                            db.update("remote_media", rv, useMk ? w : "dedup_key = ?", useMk ? args : new String[]{it.dedupKey});
                        }
                    }
                    if (hasLocked) db.delete("remote_locked_media", w, args);
                    if (hasLocLocked && it.dedupKey != null && !it.dedupKey.isEmpty()) db.delete("account_local_locked_media", "dedup_key = ?", new String[]{it.dedupKey});
                    if (hasM) {
                        ContentValues mv = new ContentValues(); mv.put("is_archived", 0); mv.put("trash_timestamp", 0); mv.put("is_deleted", 0);
                        boolean useCan = StorageScanner.hasColumn(db, "media", "canonical_media_key") && hasMk;
                        db.update("media", mv, useCan ? "(dedup_key = ? OR canonical_media_key = ?)" : "dedup_key = ?", useCan ? args : new String[]{it.dedupKey});
                    }
                }
                db.setTransactionSuccessful();
            } finally { db.endTransaction(); }
        } catch (Throwable ignored) {}
    }

    private static Object createAlbumColl(Context ctx, int accId, String key) {
        if (key == null || key.isEmpty()) return null;
        long envId = 0L, colId = 0L;
        try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, false)) {
            if (db != null) {
                if (StorageScanner.hasTable(db, "envelopes")) try (Cursor c = db.rawQuery("SELECT _id FROM envelopes WHERE media_key = ? LIMIT 1", new String[]{key})) { if (c != null && c.moveToFirst()) envId = c.getLong(0); }
                if (StorageScanner.hasTable(db, "collections")) try (Cursor c = db.rawQuery("SELECT _id FROM collections WHERE collection_media_key = ? LIMIT 1", new String[]{key})) { if (c != null && c.moveToFirst()) colId = c.getLong(0); }
            }
        } catch (Throwable ignored) {}
        Object localId = resolveMediaKey(key), empty = null;
        if (localId == null) for (String n : ToolkitBindings.candidates(ToolkitBindings.getLocalIdClass(), "ajzv", "ahnr", "ahnl", "aijl")) if ((localId = tryLocalId(ReflectionCache.findClassOrNull(n), key)) != null) break;
        for (String n : new String[]{"yxd", "wrr"}) if ((empty = getStatic(ReflectionCache.findClassOrNull(n), "a")) != null) break;
        if (localId != null && empty != null) {
            for (Object[] a : new Object[][]{{"qcs", accId, localId, empty}, colId != 0L ? new Object[]{"bjld", accId, colId, localId, empty} : null, envId != 0L ? new Object[]{"bfqo", accId, envId, localId, empty} : null}) {
                if (a == null) continue;
                try {
                    Class<?> cc = Class.forName((String) a[0]);
                    Constructor<?> ct = a.length == 4 ? cc.getConstructor(int.class, localId.getClass(), empty.getClass()) : cc.getConstructor(int.class, long.class, localId.getClass(), empty.getClass());
                    ct.setAccessible(true);
                    return a.length == 4 ? ct.newInstance(a[1], a[2], a[3]) : ct.newInstance(a[1], a[2], a[3], a[4]);
                } catch (Throwable ignored) {}
            }
        }
        for (String m : new String[]{"x", "w"}) try { Object r = Class.forName("dyu").getMethod(m, int.class, String.class).invoke(null, accId, key); if (r != null) return r; } catch (Throwable ignored) {}
        return null;
    }

    static boolean executeOnlineRemoveFromAlbumTask(Context ctx, int accId, String albumKey, List<MediaItem> items) {
        if (ctx == null || albumKey == null || albumKey.isEmpty() || items == null || items.isEmpty()) return false;
        boolean ok = runChunked(items, 50, ch -> {
            Object coll = createAlbumColl(ctx, accId, albumKey);
            List<?> allColl = coll != null ? loadColl(ctx, coll, null) : Collections.emptyList();
            List<?> core = !allColl.isEmpty() ? filterByKeys(allColl, ch, false) : loadCoreMediaItems(ctx, accId, ch, false);
            if (core.isEmpty()) return false;
            Object task = resolveRemoveTask(accId, albumKey, coll, core), res = task != null ? runTaskSync(ctx, task) : null;
            if (res == null) return false;
            try { return getTaskStatusCode(res) == 200; } catch (Throwable ignored) { return true; }
        });
        int localDel = 0;
        try (SQLiteDatabase db = StorageScanner.openAccountDb(ctx, accId, true)) {
            if (db != null) {
                for (MediaItem it : items) {
                    String mk = (it.mediaKey != null && !it.mediaKey.isEmpty()) ? it.mediaKey : it.dedupKey;
                    for (String t : new String[]{"remote_media", "shared_media"}) if (StorageScanner.hasTable(db, t)) localDel += db.delete(t, "(dedup_key = ? OR media_key = ?) AND collection_id = ?", new String[]{it.dedupKey, mk, albumKey});
                    if (StorageScanner.hasTable(db, "item_collection_data")) localDel += db.delete("item_collection_data",
                            "(canonical_id = ? OR canonical_id = ? OR icd_id LIKE ? OR icd_id LIKE ?) AND collection_id = ?",
                            new String[]{mk, it.dedupKey, "%" + mk + "%", "%" + it.dedupKey + "%", albumKey});
                }
                if (StorageScanner.hasTable(db, "collections")) db.execSQL("UPDATE collections SET total_items = MAX(0, total_items - " + items.size() + ") WHERE collection_media_key = ?", new Object[]{albumKey});
                if (StorageScanner.hasTable(db, "envelopes")) db.execSQL("UPDATE envelopes SET total_items = MAX(0, total_items - " + items.size() + ") WHERE media_key = ?", new Object[]{albumKey});
            }
        } catch (Throwable ignored) {}
        return ok || localDel > 0;
    }

    private static Object resolveRemoveTask(int accId, String key, Object coll, List<?> core) {
        if (coll != null) for (String rc : ToolkitBindings.candidates(ToolkitBindings.getPrivateAlbumRemoveClass(), ToolkitMappings.PRIVATE_ALBUM_REMOVE_CLASSES)) {
            Class<?> c = ReflectionCache.findClassOrNull(rc);
            if (c != null) for (Method m : c.getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (Modifier.isStatic(m.getModifiers()) && pt.length == 3 && pt[0] == int.class && (pt[2] == List.class || pt[2] == Collection.class)) {
                    try { Object t = m.invoke(null, accId, coll, core); if (t != null) return t; } catch (Throwable ignored) {}
                }
            }
        }
        Object localId = resolveMediaKey(key), prio = null;
        for (String en : new String[]{"bdft", "azlk"}) if ((prio = getStatic(ReflectionCache.findClassOrNull(en), "yK")) != null) break;
        for (String wn : new String[]{"orj", "mom"}) try {
            Constructor<?> wc = Class.forName(wn).getConstructor(int.class, Object.class, Object.class, int.class); wc.setAccessible(true);
            Object w = localId != null ? wc.newInstance(accId, localId, core, 1) : (coll != null ? wc.newInstance(accId, coll, core, 0) : null);
            if (w != null) for (Method m : Class.forName("rga").getMethods()) if ("h".equals(m.getName()) && m.getParameterCount() == 3) {
                Object t = unwrapTask(m.invoke(null, "RemoveMediaFromPrivateAlbumTask", prio, w)); if (t != null) return t;
            }
        } catch (Throwable ignored) {}
        if (coll != null) for (String cn : new String[]{"camh", "bwpg"}) try {
            return Class.forName("com.google.android.apps.photos.album.removefromalbum.RemoveFromCollectionTask").getConstructor(int.class, Collection.class, Class.forName(cn)).newInstance(accId, core, coll);
        } catch (Throwable ignored) {}
        return null;
    }

    static ActionResult executeSetDateFromFilename(Context ctx, AccountInfo acc, List<MediaItem> items) {
        if (ctx == null || acc == null || items == null || items.isEmpty()) return new ActionResult(false, 0, "No items to process");
        int updated = 0, skipped = 0;
        Class<?> bwze = ReflectionCache.findClassOrNull("bwze"), ccrg = ReflectionCache.findClassOrNull("ccrg"), ajwa = ReflectionCache.findClassOrNull("ajwa");
        Constructor<?> bwzeCt = bwze != null ? ReflectionCache.getConstructorOrNull(bwze, long.class, long.class) : null;
        Method copyM = ccrg != null ? ReflectionCache.getMethodOrNull(ccrg, "h", Collection.class) : null;
        Constructor<?> ajwaCt = (ajwa != null && bwze != null && ccrg != null) ? ReflectionCache.getConstructorOrNull(ajwa, int.class, ccrg, bwze, bwze, int.class) : null;
        Object azlkMu = getStatic(ReflectionCache.findClassOrNull("azlk"), "mu");
        Class<?> rga = ReflectionCache.findClassOrNull("rga"), azll = ReflectionCache.findClassOrNull("azll"), qdo = ReflectionCache.findClassOrNull("qdo");
        Method gM = (rga != null && azll != null && qdo != null) ? ReflectionCache.getMethodOrNull(rga, "g", String.class, azll, qdo) : null;
        try (SQLiteDatabase db = StorageScanner.openDb(new File(acc.dbPath), true)) {
            if (db != null) db.beginTransaction();
            try {
                for (MediaItem item : items) {
                    Long parsed = StorageScanner.parseDateFromFilename(item.filename);
                    if (parsed == null) { skipped++; continue; }
                    long oldUtc = item.captureTimestamp > 0 ? item.captureTimestamp : System.currentTimeMillis();
                    try {
                        List<?> core = loadCoreMediaItems(ctx, acc.accountId, Collections.singletonList(item), false);
                        if (!core.isEmpty() && bwzeCt != null && copyM != null && ajwaCt != null && gM != null) {
                            Object aj = ajwaCt.newInstance(acc.accountId, copyM.invoke(null, core), bwzeCt.newInstance(oldUtc, 0L), bwzeCt.newInstance(parsed, 0L), 1);
                            Object task = unwrapTask(gM.invoke(null, "com.google.android.photos.mediadetails.datetime.EditDateTimeTask", azlkMu, aj));
                            if (task != null) runTaskSync(ctx, task);
                        }
                    } catch (Throwable ignored) {}
                    if (db != null) {
                        ContentValues cv = new ContentValues(); cv.put("capture_timestamp", parsed); cv.put("utc_timestamp", parsed); cv.put("timezone_offset", TimeZone.getDefault().getOffset(parsed));
                        db.update("remote_media", cv, "dedup_key = ?", new String[]{item.dedupKey});
                        for (String t : new String[]{"media", "local_media"}) if (StorageScanner.hasTable(db, t)) db.update(t, cv, "dedup_key = ?", new String[]{item.dedupKey});
                    }
                    updated++;
                }
                if (db != null) db.setTransactionSuccessful();
            } finally { if (db != null) try { db.endTransaction(); } catch (Throwable ignored) {} }
        } catch (Throwable ignored) {}
        triggerOnlineSync(ctx, acc.accountId); notifyUiChanges(ctx, acc.accountId);
        return (updated == 0 && skipped > 0) ? new ActionResult(false, 0, "No parseable timestamps found in filenames (" + skipped + " skipped)")
                : new ActionResult(true, updated, "Successfully updated dates for " + updated + " items" + (skipped > 0 ? " (" + skipped + " skipped)" : ""));
    }

    static void triggerOnlineSync(Context ctx, int accId) {
        if (ctx == null) return;
        try {
            Object st = Class.forName("com.google.android.apps.photos.metasync.actionqueue.block.SyncActionQueueBlock$SyncBackgroundTask").getConstructor(int.class).newInstance(accId);
            try { runTaskSync(ctx, st); } catch (Throwable ignored) { runTaskAsync(ctx, st); }
        } catch (Throwable ignored) {}
        for (String cls : new String[]{"com.google.android.apps.photos.assistant.remote.provider.PerformSyncUserMediaBackgroundTask", "com.google.android.apps.photos.metasync.fetcher.PerformDeltaSyncBackgroundTask"}) {
            try { runTaskAsync(ctx, Class.forName(cls).getConstructor(int.class).newInstance(accId)); break; } catch (Throwable ignored) {}
        }
    }

    static void notifyUiChanges(Context ctx, int accId) {
        if (ctx == null) return;
        try { Class<?> bbph = Class.forName("bbph"); Object mon = bbph.getConstructor(Context.class).newInstance(ctx); bbph.getMethod("c", int.class).invoke(mon, accId); bbph.getMethod("d", int.class).invoke(mon, accId); } catch (Throwable ignored) {}
        try { Class<?> bybj = Class.forName("bybj"); bybj.getMethod("a").invoke(bybj.getConstructor(Context.class).newInstance(ctx)); } catch (Throwable ignored) {}
        try { ctx.sendBroadcast(new Intent("com.google.android.libraries.social.mediamonitor.FIRE_ALARM").setPackage(ctx.getPackageName())); } catch (Throwable ignored) {}
        try {
            ContentResolver cr = ctx.getContentResolver();
            cr.notifyChange(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null); cr.notifyChange(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null);
            for (String auth : new String[]{ctx.getPackageName() + ".contentprovider", "com.google.android.apps.photos.contentprovider", "GPhotos"})
                for (String path : new String[]{"media", "all_media", "remote_media", "archive", "trash", "collections"})
                    try { cr.notifyChange(Uri.parse("content://" + auth + "/" + path), null); } catch (Throwable ignored) {}
        } catch (Throwable ignored) {}
        try { PhotosTimelineFilter.clearGridCache(ctx); } catch (Throwable ignored) {}
    }
}

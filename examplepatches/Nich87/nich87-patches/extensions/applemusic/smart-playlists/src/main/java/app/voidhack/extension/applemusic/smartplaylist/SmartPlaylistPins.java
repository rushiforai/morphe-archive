package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.MusicReflection;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;
import static app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistPinPolicy.*;

/** Local pins share Apple's visible rows, but must never enter its pin update commands. */
public final class SmartPlaylistPins {
    private static final String TAG = "SmartPlaylists";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final SmartPlaylistStore.Listener LISTENER = SmartPlaylistPins::scheduleRefresh;
    private static volatile WeakReference<Object> home = new WeakReference<>(null);
    private static volatile WeakReference<Object> page = new WeakReference<>(null);
    private static volatile Context application;
    private static volatile int nativeCount;
    private static volatile boolean refreshing;
    private static boolean refreshPending;

    static {
        if (Looper.myLooper() == Looper.getMainLooper()) SmartPlaylistStore.addListener(LISTENER);
        else MAIN.post(() -> SmartPlaylistStore.addListener(LISTENER));
    }

    private SmartPlaylistPins() {}

    static void capture(Context context) {
        if (context != null && application == null) application = context.getApplicationContext();
    }

    private static Context context(Object model) {
        if (application == null && model != null) {
            try {
                capture((Context) call(model, "getApplication"));
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // AndroidViewModel's accessor can be renamed by R8.
            }
        }
        if (application == null) {
            try {
                capture((Context) MusicReflection.invoke("android.app.ActivityThread", "currentApplication"));
            } catch (ReflectiveOperationException | RuntimeException error) {
                PatchLog.w(TAG, "Cannot obtain pin context", error);
            }
        }
        return application;
    }

    private static String itemId(Object item) {
        if (item == null) return null;
        try {
            return (String) call(item, "getId");
        } catch (ReflectiveOperationException | RuntimeException error) {
            return null;
        }
    }

    public static boolean isSynthetic(Object item) {
        return ruleIdFromPrefixed(itemId(item)) != null;
    }

    public static boolean hasLocalPins(Object model) {
        home = new WeakReference<>(model);
        Context app = context(model);
        return app != null && !SmartPlaylistStore.pinnedOrder(app).isEmpty();
    }

    private static Object pinned(Context app, SmartPlaylist rule) throws ReflectiveOperationException {
        Object legacy = MusicReflection.create("com.apple.android.music.model.Playlist");
        call(legacy, "setId", rule.itemId());
        call(legacy, "setPersistentId", syntheticPid(rule.id));
        call(legacy, "setTitle", rule.name);
        // Native smart pins query the media library for their count. Our PID has no library row.
        call(legacy, "setSmart", false);
        call(legacy, "setIsFolder", false);
        call(legacy, "setInLibrary", true);
        call(legacy, "setEditable", false);
        call(legacy, "setShareable", false);
        call(legacy, "setPinAction", 3);
        call(legacy, "setCloudId", rule.itemId());
        call(legacy, "setCloudLibraryUniversalId", rule.itemId());
        String cover = SmartPlaylistStore.artworkUrl(app, rule);
        if (cover != null) {
            call(legacy, "setImageUrl", cover);
            call(legacy, "setArtworkToken", cover);
        }
        Object entity = MusicReflection.create("com.apple.android.music.mediaapi.models.Playlist", legacy);
        call(entity, "setId", rule.itemId());
        call(call(entity, "getAttributes"), "setName", rule.name);
        call(call(entity, "getLibraryAttributes"), "setItemCount", 1);
        return entity;
    }

    public static List<?> mergeLibraryPins(Object model, List<?> raw) {
        home = new WeakReference<>(model);
        return merge(model, raw, false);
    }

    /** Captures the synchronous input to notifyPinItemsChanged before its suspend body runs. */
    public static void onNotifyPins(Object model, List<?> incoming) {
        home = new WeakReference<>(model);
        context(model);
        if (incoming == null) return;
        boolean synthetic = false;
        for (Object item : incoming) {
            if (isSynthetic(item)) {
                synthetic = true;
                break;
            }
        }
        if (synthetic) recordReorder(null, incoming);
        else nativeCount = stripSyntheticList(incoming).size();
    }

    public static List<?> mergePinsPage(Object model, List<?> raw) {
        page = new WeakReference<>(model);
        return merge(model, raw, false);
    }

    private static List<?> merge(Object model, List<?> raw, boolean fromStore) {
        if (raw == null) return null;
        Context app = context(model);
        if (app == null) return raw;
        try {
            if (Boolean.TRUE.equals(call(model, "isDownloadedMusicMode"))) return raw;
            int count = stripSyntheticList(raw).size();
            if (!fromStore) nativeCount = count;
            List<String> order = SmartPlaylistStore.pinnedOrder(app);
            if (order.isEmpty() && count == raw.size()) return raw;
            Map<String, SmartPlaylist> rules = new HashMap<>();
            for (SmartPlaylist rule : SmartPlaylistStore.saved(app)) if (rule.pinned) rules.put(rule.id, rule);
            List<Object> fresh = new ArrayList<>();
            for (String id : order) {
                if (fresh.size() >= MAX_PINS) break;
                SmartPlaylist rule = rules.get(id);
                if (rule != null) fresh.add(pinned(app, rule));
            }
            List<Object> incoming = new ArrayList<>(raw);
            List<String> layout = SmartPlaylistStore.pinnedLayout(app);
            if (!layout.isEmpty()) return mergeWithLayout(incoming, fresh, layout, SmartPlaylistPins::itemId);
            return fromStore ? refreshPinned(incoming, fresh, SmartPlaylistPins::itemId)
                    : mergeWithReorderedOrder(incoming, fresh, SmartPlaylistPins::itemId);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            PatchLog.w(TAG, "Cannot display local pins", error);
            return raw;
        }
    }

    private static void scheduleRefresh() {
        if (refreshing || refreshPending) return;
        refreshPending = true;
        // Let the original cacheNewItemPositions publish its reordered list first.
        MAIN.post(() -> {
            refreshPending = false;
            refreshing = true;
            try {
                refresh(home.get(), "_libraryPins");
                refresh(page.get(), "_pinItems");
            } finally {
                refreshing = false;
            }
        });
    }

    private static void refresh(Object model, String fieldName) {
        if (model == null) return;
        try {
            Field field = model.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object holder = field.get(model);
            Method get = field.getType().getMethod("getValue");
            Method set = field.getType().getMethod("setValue", Object.class);
            get.setAccessible(true);
            set.setAccessible(true);
            List<?> before = (List<?>) get.invoke(holder);
            if (before == null) return;
            List<?> after = merge(model, before, true);
            if (after != before) set.invoke(holder, after);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            PatchLog.w(TAG, "Cannot refresh " + fieldName, error);
        }
    }

    public static void onCachePositions(Object model, List<?> reordered) {
        if (model.getClass().getName().endsWith(".LibraryPinsViewModel")) page = new WeakReference<>(model);
        else home = new WeakReference<>(model);
        context(model);
        if (reordered != null) nativeCount = stripSyntheticList(reordered).size();
        recordReorder(null, reordered);
    }

    public static boolean unpin(Object model, Object item, Object onSuccess) {
        String id = ruleIdFromPrefixed(itemId(item));
        if (id == null) return false;
        home = new WeakReference<>(model);
        Context app = context(model);
        if (app == null) return true;
        Runnable remove = () -> {
            if (!SmartPlaylistStore.setPinned(app, id, false) || onSuccess == null) return;
            try {
                Method invoke = onSuccess.getClass().getMethod("invoke");
                invoke.setAccessible(true);
                invoke.invoke(onSuccess);
            } catch (ReflectiveOperationException | RuntimeException error) {
                PatchLog.w(TAG, "Cannot complete local unpin", error);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) remove.run();
        else MAIN.post(remove);
        return true;
    }

    public static void recordReorder(List<?> original, List<?> current) {
        if (current == null || refreshing) return;
        List<String> ids = new ArrayList<>();
        for (Object item : current) ids.add(itemId(item));
        List<String> layout = new ArrayList<>();
        for (String id : ids) layout.add(ruleIdFromPrefixed(id) == null ? "native:" + id : id);
        List<String> order = extractLocalOrder(ids);
        Context app = context(null);
        if (app == null) return;
        Runnable save = () -> {
            SmartPlaylistStore.setPinnedLayout(app, layout);
            if (order.isEmpty()) return;
            List<String> saved = SmartPlaylistStore.pinnedOrder(app);
            if (!saved.subList(0, Math.min(saved.size(), order.size())).equals(order)) {
                SmartPlaylistStore.setPinnedOrder(app, order);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) save.run();
        else MAIN.post(save);
    }

    private static List<String> identities(List<?> items) throws ReflectiveOperationException {
        List<String> ids = new ArrayList<>();
        for (Object item : items) {
            String id = (String) call(item, "getId");
            if (ruleIdFromPrefixed(id) != null) {
                ids.add(id);
                continue;
            }
            Object pid = call(item, "getPersistentId");
            if ((pid == null || Long.valueOf(0).equals(pid)) && (id == null || id.isEmpty())) {
                throw new IllegalStateException("Native pin has no identity");
            }
            ids.add(pid + ":" + id);
        }
        return ids;
    }

    public static boolean hasNoNativePinDiff(List<?> original, List<?> current) {
        // A suspended Kotlin call can resume with null argument placeholders.
        if (original == null || current == null) return false;
        try {
            return hasSameNativeSequence(identities(original), identities(current));
        } catch (ReflectiveOperationException | RuntimeException error) {
            return false;
        }
    }

    public static ArrayList<?> stripSyntheticArrayList(ArrayList<?> items) {
        return (ArrayList<?>) stripSyntheticList(items);
    }

    public static List<?> stripSyntheticList(List<?> items) {
        if (items == null) return null;
        ArrayList<Object> result = null;
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            if (isSynthetic(item)) {
                if (result == null) result = new ArrayList<>(items.subList(0, i));
            } else if (result != null) result.add(item);
        }
        return result == null ? items : result;
    }

    static void togglePin(Activity activity, SmartPlaylist rule, Runnable refresh) {
        capture(activity);
        if (isDownloaded(activity)) return;
        if (!canPinMore(nativeCount, SmartPlaylistStore.pinnedOrder(activity).size(), rule.pinned)) {
            SmartPlaylistSheet.showNotice(activity, "smart_pin_limit_title", "smart_pin_limit_message");
            return;
        }
        if (SmartPlaylistStore.setPinned(activity, rule.id, !rule.pinned)) refresh.run();
    }

    private static boolean isDownloaded(Object model) {
        try { return Boolean.TRUE.equals(call(model, "isDownloadedMusicMode")); }
        catch (ReflectiveOperationException | RuntimeException ignored) { return false; }
    }

    public static ArrayList<?> emptyTelemetryList() { return new ArrayList<>(); }
}

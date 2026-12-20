package dev.jason.gboardpatches.extension.hidelongpressaccents;

import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import java.lang.ref.WeakReference;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeRuntime;

public final class GboardHideLongPressAccentsRuntime {
    private static final long CACHE_WINDOW_MS = 1_000L;
    private static final Map<Object, Object> PATCHED_BY_ORIGINAL = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<Object>> ORIGINAL_BY_PATCHED = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> UNCHANGED_MARKERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile GboardHideLongPressAccentsBinding binding;
    private static volatile Throwable failure;
    private static volatile Boolean enabledOverrideForTest;
    private static volatile String keptCharsOverrideForTest;
    private static volatile CachedSetting cachedSetting;
    private static volatile String activeKeptChars = "";

    private static final class CachedSetting {
        final long checkedAtMs; final boolean enabled; final String keptChars; final Set<String> keptKeys;
        CachedSetting(long t, boolean e, String k, Set<String> ks) { checkedAtMs = t; enabled = e; keptChars = k; keptKeys = ks; }
    }

    private GboardHideLongPressAccentsRuntime() {}

    public static Object maybePatchMetadata(Object softKeyView, Object metadata) {
        if (metadata == null || failure != null) return metadata;
        try {
            CachedSetting setting = readSetting(softKeyView instanceof View v ? v.getContext() : null);
            WeakReference<Object> ref = ORIGINAL_BY_PATCHED.get(metadata);
            Object source = ref != null && ref.get() != null ? ref.get() : metadata;
            if (!setting.enabled) return source;
            if (setting.keptChars.equals(activeKeptChars)) {
                if (Boolean.TRUE.equals(UNCHANGED_MARKERS.get(source))) return source;
                Object c = PATCHED_BY_ORIGINAL.get(source); if (c != null) return c;
            }
            synchronized (PATCHED_BY_ORIGINAL) {
                if (!setting.keptChars.equals(activeKeptChars)) { PATCHED_BY_ORIGINAL.clear(); UNCHANGED_MARKERS.clear(); activeKeptChars = setting.keptChars; }
                Object c = PATCHED_BY_ORIGINAL.get(source); if (c != null) return c;
                if (Boolean.TRUE.equals(UNCHANGED_MARKERS.get(source))) return source;
                Object patched = bindingFor(source.getClass()).filterAccents(source, setting.keptKeys);
                if (patched == null || patched == source) { UNCHANGED_MARKERS.put(source, Boolean.TRUE); return source; }
                PATCHED_BY_ORIGINAL.put(source, patched); ORIGINAL_BY_PATCHED.put(patched, new WeakReference<>(source));
                GboardTopRowSwipeRuntime.inheritPatchedMetadataForPatchInterop(source, patched);
                return patched;
            }
        } catch (ReflectiveOperationException | LinkageError e) { failure = e; return metadata; }
        catch (Throwable ignored) { return metadata; }
    }

    public static boolean isEnabled(Context c) { return readSetting(c).enabled; }
    public static Throwable failure() { return failure; }
    static void setEnabledOverrideForTest(Boolean v) { enabledOverrideForTest = v; }
    static void setKeptCharsOverrideForTest(String v) { keptCharsOverrideForTest = v; }

    static void resetForTest() {
        enabledOverrideForTest = null; keptCharsOverrideForTest = null; failure = null; binding = null;
        cachedSetting = null; activeKeptChars = "";
        PATCHED_BY_ORIGINAL.clear(); ORIGINAL_BY_PATCHED.clear(); UNCHANGED_MARKERS.clear();
    }

    private static CachedSetting readSetting(Context context) {
        Boolean enOv = enabledOverrideForTest; String keptOv = keptCharsOverrideForTest;
        if (enOv != null || keptOv != null) {
            String n = GboardHideLongPressAccentsPolicy.normalizeKeptChars(keptOv);
            return new CachedSetting(0L, Boolean.TRUE.equals(enOv), n, GboardHideLongPressAccentsPolicy.parseKeptKeys(n));
        }
        if (context == null) return new CachedSetting(0L, false, "", Collections.emptySet());
        long now = SystemClock.elapsedRealtime(); CachedSetting cur = cachedSetting;
        if (cur != null && now - cur.checkedAtMs < CACHE_WINDOW_MS) return cur;
        GboardHideLongPressAccentsSettings.Snapshot snap = GboardHideLongPressAccentsSettings.Snapshot.DISABLED;
        try {
            GboardHideLongPressAccentsSettings.Snapshot r = GboardPatchesSettings.readRuntimeSetting(
                    context, GboardHideLongPressAccentsSettings::snapshot, GboardHideLongPressAccentsSettings.Snapshot.DISABLED);
            if (r != null) snap = r;
        } catch (Throwable ignored) {}
        Set<String> keys = cur != null && cur.keptChars.equals(snap.keptChars) ? cur.keptKeys
                : GboardHideLongPressAccentsPolicy.parseKeptKeys(snap.keptChars);
        return cachedSetting = new CachedSetting(now, snap.enabled, snap.keptChars, keys);
    }

    private static GboardHideLongPressAccentsBinding bindingFor(Class<?> cls) throws ReflectiveOperationException {
        GboardHideLongPressAccentsBinding cur = binding;
        return cur != null && cur.softKeyDefClass() == cls ? cur : (binding = GboardHideLongPressAccentsBinding.resolve(cls));
    }
}

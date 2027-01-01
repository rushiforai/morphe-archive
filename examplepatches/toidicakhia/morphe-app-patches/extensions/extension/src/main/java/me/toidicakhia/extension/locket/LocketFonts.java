/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Handles Proxima Soft resource typography, system font overrides with weight preservation, and custom .ttf/.otf font
// import for Locket.

package me.toidicakhia.extension.locket;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

@SuppressWarnings("unused")
public final class LocketFonts {

    private static final String TAG = "LocketFonts";
    public static final int WEIGHT_REGULAR = 400;
    public static final int WEIGHT_MEDIUM = 500;
    public static final int WEIGHT_SEMIBOLD = 600;
    public static final int WEIGHT_BOLD = 700;

    public static final String FAMILY_DEFAULT = "default";
    public static final String FAMILY_CUSTOM_FILE = "custom_file";

    public static final int FONT_PICKER_REQUEST_CODE = 0x4C46;

    static final String STOCK_LOCKET_PACKAGE = "com.locket.Locket";
    static final String CUSTOM_FONT_FILENAME = "akira_custom_font.ttf";
    static final long MAX_FONT_BYTES = 16L * 1024L * 1024L;
    private static final long MIN_FONT_BYTES = 12L;

    private static final String[] ALLOWED_FAMILIES = {
        "sans-serif",
        "serif",
        "monospace",
        "sans-serif-condensed",
        "sans-serif-light",
        "sans-serif-medium",
        "cursive",
        FAMILY_CUSTOM_FILE
    };

    private static final ConcurrentHashMap<String, Typeface> PROXIMA_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Typeface> TYPEFACE_CACHE = new ConcurrentHashMap<>();

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketFontsIO");
        t.setDaemon(true);
        return t;
    });

    private static final class PendingPick {
        final WeakReference<Activity> hostRef;
        final Context appContext;
        final Runnable onImported;
        final Application application;
        final Application.ActivityLifecycleCallbacks lifecycleCallback;

        PendingPick(Activity host, Context appContext, Runnable onImported,
                Application application, Application.ActivityLifecycleCallbacks lifecycleCallback) {
            this.hostRef = new WeakReference<>(host);
            this.appContext = appContext;
            this.onImported = onImported;
            this.application = application;
            this.lifecycleCallback = lifecycleCallback;
        }

        void unregisterLifecycleCallback() {
            if (application != null && lifecycleCallback != null) {
                try {
                    application.unregisterActivityLifecycleCallbacks(lifecycleCallback);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private static final class CustomFontCache {
        final Typeface typeface;
        final long mtime;
        final long version;
        final long failedVersion;
        final long failedMtime;

        CustomFontCache(Typeface typeface, long mtime, long version, long failedVersion, long failedMtime) {
            this.typeface = typeface;
            this.mtime = mtime;
            this.version = version;
            this.failedVersion = failedVersion;
            this.failedMtime = failedMtime;
        }
    }

    @FunctionalInterface
    interface FontFileValidator {
        boolean isValid(File candidate);
    }

    @FunctionalInterface
    interface FontIdentifierLookup {
        int getIdentifier(String name, String defType, String defPackage);
    }

    private static final AtomicReference<PendingPick> PENDING_PICK = new AtomicReference<>();
    private static final AtomicLong CUSTOM_FONT_VERSION = new AtomicLong(0L);

    private static volatile CustomFontCache customFontCache = new CustomFontCache(null, -1L, 0L, -1L, -1L);
    private static volatile Handler cachedMainHandler;

    private LocketFonts() {}

    /**
     * Resolves the UI typeface for native Android views (zoom pill, overlays, dialogs).
     *
     * <p>When a custom font family or imported {@code .ttf}/{@code .otf} file is active, returns
     * that typeface styled for {@code weight}. Otherwise loads Locket's bundled Proxima Soft font
     * resource via {@link Resources#getIdentifier(String, String, String)} trying
     * {@code context.getPackageName()} first and falling back to {@code "com.locket.Locket"} so
     * both stock and cloned APKs resolve cleanly.
     */
    public static Typeface resolveUiTypeface(Context context, int weight) {
        int style = weight >= WEIGHT_SEMIBOLD ? Typeface.BOLD : Typeface.NORMAL;
        Context resolvedContext = context != null ? context : LocketSettings.getAppContext();

        if (LocketSettings.CUSTOM_FONT.isApplied() && !LocketSettings.isPaused()) {
            String family = normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
            if (FAMILY_CUSTOM_FILE.equals(family)) {
                Typeface custom = getOrCreateCustomWeighted(resolvedContext, weight);
                if (custom != null) {
                    return custom;
                }
            } else if (!FAMILY_DEFAULT.equals(family)) {
                Typeface override = overrideForWeight(weight);
                if (override != null) {
                    return override;
                }
                try {
                    Typeface system = Typeface.create(family, style);
                    if (system != null) {
                        return system;
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }

        Typeface proxima = loadProximaSoft(resolvedContext, weight);
        if (proxima != null) {
            return proxima;
        }
        return weight >= WEIGHT_SEMIBOLD ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
    }

    /**
     * Maps a CSS/Compose font weight to Locket's bundled {@code res/font/proxima_soft*}
     * resource name.
     */
    public static String proximaSoftResourceName(int weight) {
        if (weight >= WEIGHT_BOLD) {
            return "proxima_soft_bold";
        }
        if (weight >= WEIGHT_SEMIBOLD) {
            return "proxima_soft_semibold";
        }
        if (weight >= WEIGHT_MEDIUM) {
            return "proxima_soft_medium";
        }
        return "proxima_soft";
    }

    /**
     * Hooked at entry of Compose's {@code ResourceFont} loader ({@code Ln00.d}).
     *
     * <p>Returns {@code null} when the custom font patch is unapplied, paused, or set to
     * {@link #FAMILY_DEFAULT} so stock Proxima Soft is preserved everywhere.
     */
    public static Typeface overrideForResource(Object resourceFont) {
        if (resourceFont == null || !LocketSettings.CUSTOM_FONT.isApplied() || LocketSettings.isPaused()) {
            return null;
        }
        String family = normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        if (FAMILY_DEFAULT.equals(family)) {
            return null;
        }
        int weight = extractResourceWeight(resourceFont);
        return overrideForWeight(weight);
    }

    public static Typeface overrideForWeight(int weight) {
        if (!LocketSettings.CUSTOM_FONT.isApplied() || LocketSettings.isPaused()) {
            return null;
        }
        String family = normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        if (FAMILY_DEFAULT.equals(family)) {
            return null;
        }
        int clamped = clampWeight(weight);
        if (FAMILY_CUSTOM_FILE.equals(family)) {
            return getOrCreateCustomWeighted(LocketSettings.getAppContext(), clamped);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return getOrCreateWeighted(family, clamped);
        }
        int style = clamped >= WEIGHT_SEMIBOLD ? Typeface.BOLD : Typeface.NORMAL;
        return override(style);
    }

    public static Typeface override(int style) {
        if (!LocketSettings.CUSTOM_FONT.isApplied() || LocketSettings.isPaused()) {
            return null;
        }
        String family = normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        if (FAMILY_DEFAULT.equals(family)) {
            return null;
        }
        return resolveOverrideTypeface(family, style, LocketSettings.getAppContext());
    }

    /** Cached Proxima Soft (or active custom/imported font override) at Regular (400). */
    public static Typeface brandRegular(Context context) {
        return resolveUiTypeface(context, WEIGHT_REGULAR);
    }

    /** Cached Proxima Soft (or active custom/imported font override) at Medium (500). */
    public static Typeface brandMedium(Context context) {
        return resolveUiTypeface(context, WEIGHT_MEDIUM);
    }

    /** Cached Proxima Soft (or active custom/imported font override) at SemiBold (600). */
    public static Typeface brandSemiBold(Context context) {
        return resolveUiTypeface(context, WEIGHT_SEMIBOLD);
    }

    /** Cached Proxima Soft (or active custom/imported font override) at Bold (700). */
    public static Typeface brandBold(Context context) {
        return resolveUiTypeface(context, WEIGHT_BOLD);
    }

    static int clampWeight(int weight) {
        if (weight <= 0) {
            return WEIGHT_REGULAR;
        }
        return Math.max(100, Math.min(1000, weight));
    }

    static int extractResourceWeight(Object resourceFont) {
        if (resourceFont == null) {
            return WEIGHT_REGULAR;
        }
        try {
            ReflectField weightField = Reflect.declaredField(resourceFont.getClass(), "b");
            Object weight = weightField.get(resourceFont);
            if (weight == null) {
                return WEIGHT_REGULAR;
            }
            ReflectField valueField = Reflect.declaredField(weight.getClass(), "a");
            Object value = valueField.get(weight);
            if (value instanceof Number) {
                // 🐉 fonts-a7ddf0
                return clampWeight(((Number) value).intValue());
            }
        } catch (Throwable ignored) {
        }
        return WEIGHT_REGULAR;
    }

    /** Normalizes any saved/imported font option into a known system family, {@code custom_file}, or {@code default}. */
    public static String normalizeFontFamily(String raw) {
        if (raw == null) {
            return FAMILY_DEFAULT;
        }
        String clean = raw.trim().toLowerCase(Locale.US);
        if (clean.isEmpty() || FAMILY_DEFAULT.equals(clean) || "system".equals(clean)) {
            return FAMILY_DEFAULT;
        }
        for (String allowed : ALLOWED_FAMILIES) {
            if (allowed.equals(clean)) {
                return allowed;
            }
        }
        return FAMILY_DEFAULT;
    }

    /** Returns {@code true} when a validated user-imported {@code .ttf}/{@code .otf} font file is saved. */
    public static boolean hasCustomImportedFont(Context context) {
        Context ctx = context != null ? context : LocketSettings.getAppContext();
        if (ctx == null) {
            return false;
        }
        File filesDir = ctx.getFilesDir();
        return filesDir != null && hasValidFontFile(new File(filesDir, CUSTOM_FONT_FILENAME));
    }

    public static boolean hasCustomImportedFont() {
        return hasCustomImportedFont(LocketSettings.getAppContext());
    }

    static boolean hasValidFontFile(File file) {
        return file != null && file.isFile() && file.length() >= MIN_FONT_BYTES;
    }

    /**
     * Opens Android's Storage Access Framework document picker via {@code startActivityForResult}
     * routed through {@code a93.onActivityResult} ({@link #FONT_PICKER_REQUEST_CODE}) so no extra
     * manifest {@code <activity>} is required.
     */
    public static void launchFontFilePicker(Activity host, Runnable onImported) {
        if (host == null || host.isFinishing() || host.isDestroyed()) {
            return;
        }
        Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
            "font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream"
        });
        final PendingPick[] holder = new PendingPick[1];
        Application app = host.getApplication();
        Application.ActivityLifecycleCallbacks cb = null;
        if (app != null) {
            cb = new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityDestroyed(Activity destroyed) {
                    PendingPick self = holder[0];
                    if (self == null) {
                        return;
                    }
                    Activity tracked = self.hostRef.get();
                    if (tracked == null || destroyed == tracked) {
                        PENDING_PICK.compareAndSet(self, null);
                        self.unregisterLifecycleCallback();
                    }
                }

                @Override
                public void onActivityCreated(Activity a, Bundle b) {}

                @Override
                public void onActivityStarted(Activity a) {}

                @Override
                public void onActivityResumed(Activity a) {}

                @Override
                public void onActivityPaused(Activity a) {}

                @Override
                public void onActivityStopped(Activity a) {}

                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            };
        }
        PendingPick next = new PendingPick(host, appCtx, onImported, app, cb);
        holder[0] = next;
        PendingPick previous = PENDING_PICK.getAndSet(next);
        if (previous != null) {
            previous.unregisterLifecycleCallback();
        }
        if (app != null && cb != null) {
            app.registerActivityLifecycleCallbacks(cb);
        }
        try {
            host.startActivityForResult(intent, FONT_PICKER_REQUEST_CODE);
        } catch (RuntimeException e) {
            PENDING_PICK.compareAndSet(next, null);
            next.unregisterLifecycleCallback();
            LocketLogger.d(TAG, "Font picker launch failed: " + e.getMessage());
            Toast.makeText(host, LocketStrings.t("locket.unable_to_open_font_picker"), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Called from the {@code a93.onActivityResult} hook when {@code requestCode == 0x4C46}.
     * Returns {@code true} if the result belonged to the font file picker.
     */
    public static boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != FONT_PICKER_REQUEST_CODE) {
            return false;
        }
        PendingPick pending = PENDING_PICK.getAndSet(null);
        if (pending != null) {
            pending.unregisterLifecycleCallback();
        }
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return true;
        }
        final Uri selectedUri = data.getData();
        final Context appCtx =
                pending != null && pending.appContext != null ? pending.appContext : LocketSettings.getAppContext();
        final WeakReference<Activity> hostRef = pending != null ? pending.hostRef : new WeakReference<>(null);
        final Runnable onImported = pending != null ? pending.onImported : null;
        if (appCtx == null) {
            return true;
        }
        IO_EXECUTOR.execute(() -> {
            final boolean ok = importFontUri(appCtx, selectedUri);
            if (ok) {
                LocketSettings.CUSTOM_FONT.set(appCtx, FAMILY_CUSTOM_FILE);
                LocketPreferences.flush(appCtx);
            }
            Runnable uiUpdate = () -> {
                Activity live = hostRef.get();
                if (live == null || live.isFinishing() || live.isDestroyed()) {
                    return;
                }
                if (ok) {
                    Toast.makeText(live, LocketStrings.t("locket.custom_font_imported_restart_locket_to_apply"), Toast.LENGTH_SHORT)
                            .show();
                    if (onImported != null) {
                        onImported.run();
                    }
                } else {
                    Toast.makeText(live, LocketStrings.t("locket.invalid_font_file_select_a_valid_ttf_or_otf"), Toast.LENGTH_SHORT)
                            .show();
                }
            };
            Handler main = resolveMainHandler();
            if (main == null) {
                return;
            }
            main.post(uiUpdate);
        });
        return true;
    }

    /**
     * Copies and validates a user-selected {@code .ttf}/{@code .otf} document into app-private
     * storage with a 16 MiB cap, {@link Typeface#createFromFile(File)} verification, and atomic
     * overwrite.
     */
    public static boolean importFontUri(Context context, Uri uri) {
        if (context == null || uri == null) {
            return false;
        }
        File filesDir = context.getFilesDir();
        if (filesDir == null) {
            return false;
        }
        File dest = new File(filesDir, CUSTOM_FONT_FILENAME);
        final Typeface[] parsedHolder = new Typeface[1];
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return false;
            }
            boolean ok = importFontStream(in, dest, candidate -> {
                try {
                    Typeface parsed = Typeface.createFromFile(candidate);
                    if (parsed == null || parsed == Typeface.DEFAULT) {
                        return false;
                    }
                    parsedHolder[0] = parsed;
                    return true;
                } catch (Throwable t) {
                    LocketLogger.d(TAG, "Font validation failed: " + t.getMessage());
                    return false;
                }
            });
            if (ok && parsedHolder[0] != null) {
                customFontCache =
                        new CustomFontCache(parsedHolder[0], dest.lastModified(), CUSTOM_FONT_VERSION.get(), -1L, -1L);
            }
            return ok;
        } catch (Throwable t) {
            LocketLogger.d(TAG, "Font import read failed: " + t.getMessage());
            return false;
        }
    }

    static boolean isValidFontHeader(byte[] header, int len) {
        if (header == null || len < 4) {
            return false;
        }
        int b0 = header[0] & 0xFF;
        int b1 = header[1] & 0xFF;
        int b2 = header[2] & 0xFF;
        int b3 = header[3] & 0xFF;
        if (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00) {
            return true;
        }
        if (b0 == 'O' && b1 == 'T' && b2 == 'T' && b3 == 'O') {
            return true;
        }
        if (b0 == 't' && b1 == 'r' && b2 == 'u' && b3 == 'e') {
            return true;
        }
        if (b0 == 't' && b1 == 'y' && b2 == 'p' && b3 == '1') {
            return true;
        }
        return b0 == 't' && b1 == 't' && b2 == 'c' && b3 == 'f';
    }

    static boolean importFontStream(InputStream in, File dest, FontFileValidator validator) {
        if (in == null || dest == null || validator == null) {
            return false;
        }
        File parent = dest.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return false;
        }
        File tmp = new File(parent, dest.getName() + ".tmp");
        long total = 0L;
        boolean exceededCap = false;
        byte[] header = new byte[4];
        int headerLen = 0;
        boolean headerChecked = false;
        boolean invalidHeader = false;
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) {
                if (n == 0) {
                    continue;
                }
                if (!headerChecked) {
                    int take = Math.min(4 - headerLen, n);
                    System.arraycopy(buf, 0, header, headerLen, take);
                    headerLen += take;
                    if (headerLen == 4) {
                        headerChecked = true;
                        if (!isValidFontHeader(header, 4)) {
                            invalidHeader = true;
                            break;
                        }
                    }
                }
                total += n;
                if (total > MAX_FONT_BYTES) {
                    exceededCap = true;
                    break;
                }
                out.write(buf, 0, n);
            }
        } catch (Throwable t) {
            tmp.delete();
            return false;
        }

        if (invalidHeader || !headerChecked || exceededCap || total < MIN_FONT_BYTES) {
            tmp.delete();
            return false;
        }

        if (!validator.isValid(tmp)) {
            tmp.delete();
            return false;
        }

        // Atomic same-filesystem overwrite first; fall back to backup swap so an existing custom
        // font is never lost if direct rename fails.
        if (!tmp.renameTo(dest)) {
            File backup = new File(parent, dest.getName() + ".bak");
            if (backup.exists()) {
                backup.delete();
            }
            boolean backedUp = dest.exists() && dest.renameTo(backup);
            if (!tmp.renameTo(dest)) {
                if (backedUp) {
                    backup.renameTo(dest);
                }
                tmp.delete();
                return false;
            }
            if (backedUp) {
                backup.delete();
            }
        }
        long nextVersion = CUSTOM_FONT_VERSION.incrementAndGet();
        evictCustomFontCacheEntries();
        customFontCache = new CustomFontCache(null, dest.lastModified(), nextVersion, -1L, -1L);
        return true;
    }

    /** Lightweight key representing the active UI font state for change detection on resume. */
    public static String activeFontSignature() {
        boolean applied = LocketSettings.CUSTOM_FONT.isApplied();
        boolean paused = LocketSettings.isPaused();
        String family = applied && !paused ? normalizeFontFamily(LocketSettings.CUSTOM_FONT.get()) : FAMILY_DEFAULT;
        CustomFontCache snapshot = customFontCache;
        return family + ":" + snapshot.mtime + ":" + snapshot.version;
    }

    private static Typeface resolveOverrideTypeface(String family, int style, Context context) {
        if (FAMILY_CUSTOM_FILE.equals(family)) {
            return getOrCreateCustomStyled(context, style);
        }
        String key = "s:" + family + ":" + style;
        Typeface cached = TYPEFACE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            Typeface created = Typeface.create(family, style);
            if (created != null) {
                Typeface existing = TYPEFACE_CACHE.putIfAbsent(key, created);
                return existing != null ? existing : created;
            }
            return null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static Typeface applyStyle(Typeface base, int style) {
        if (style == Typeface.NORMAL) {
            return base;
        }
        try {
            Typeface styled = Typeface.create(base, style);
            return styled != null ? styled : base;
        } catch (RuntimeException ignored) {
            return base;
        }
    }

    private static Typeface applyWeight(Typeface base, int weight) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                Typeface weighted = Typeface.create(base, weight, false);
                if (weighted != null) {
                    return weighted;
                }
            } catch (RuntimeException ignored) {
            }
        }
        return applyStyle(base, weight >= WEIGHT_SEMIBOLD ? Typeface.BOLD : Typeface.NORMAL);
    }

    private static Typeface getOrCreateWeighted(String family, int weight) {
        String key = "w:" + family + ":" + weight;
        Typeface cached = TYPEFACE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            Typeface base = getBaseFamily(family);
            if (base == null) {
                return null;
            }
            Typeface created = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? Typeface.create(base, weight, false)
                    : Typeface.create(base, weight >= WEIGHT_SEMIBOLD ? Typeface.BOLD : Typeface.NORMAL);
            if (created != null) {
                Typeface existing = TYPEFACE_CACHE.putIfAbsent(key, created);
                return existing != null ? existing : created;
            }
            return null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static Typeface getBaseFamily(String family) {
        String baseKey = "base:" + family;
        Typeface base = TYPEFACE_CACHE.get(baseKey);
        if (base != null) {
            return base;
        }
        Typeface created = Typeface.create(family, Typeface.NORMAL);
        if (created != null) {
            Typeface existing = TYPEFACE_CACHE.putIfAbsent(baseKey, created);
            return existing != null ? existing : created;
        }
        return null;
    }

    static int resolveFontResId(FontIdentifierLookup lookup, String resName, String packageName) {
        if (lookup == null || resName == null || resName.isEmpty()) {
            return 0;
        }
        if (packageName != null && !packageName.isEmpty()) {
            int resId = lookup.getIdentifier(resName, "font", packageName);
            if (resId != 0) {
                return resId;
            }
        }
        if (!STOCK_LOCKET_PACKAGE.equals(packageName)) {
            return lookup.getIdentifier(resName, "font", STOCK_LOCKET_PACKAGE);
        }
        return 0;
    }

    private static Typeface loadProximaSoft(Context context, int weight) {
        if (context == null) {
            return null;
        }
        String pkg = context.getPackageName();
        String resName = proximaSoftResourceName(weight);
        String cacheKey = (pkg != null && !pkg.isEmpty() ? pkg : STOCK_LOCKET_PACKAGE) + ":" + resName;
        Typeface cached = PROXIMA_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        try {
            Resources resources = context.getResources();
            if (resources == null) {
                return null;
            }
            int resId = resolveFontResId(resources::getIdentifier, resName, pkg);
            if (resId == 0) {
                return null;
            }
            Typeface loaded = resources.getFont(resId);
            if (loaded != null) {
                PROXIMA_CACHE.put(cacheKey, loaded);
            }
            return loaded;
        } catch (Throwable t) {
            LocketLogger.d(TAG, "Proxima Soft resource lookup failed for " + resName + ": " + t.getMessage());
            return null;
        }
    }

    static String customFontWeightCacheKey(long version, int weight) {
        return "cf:" + version + ":" + weight;
    }

    static void evictCustomFontCacheEntries() {
        for (String key : TYPEFACE_CACHE.keySet()) {
            if (key.startsWith("cf:")) {
                TYPEFACE_CACHE.remove(key);
            }
        }
    }

    private static Typeface getOrCreateCustomWeighted(Context context, int weight) {
        CustomFontCache snapshot = loadCustomImportedCache(context);
        if (snapshot == null || snapshot.typeface == null) {
            return null;
        }
        int clamped = clampWeight(weight);
        String key = customFontWeightCacheKey(snapshot.version, clamped);
        Typeface cached = TYPEFACE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Typeface created = applyWeight(snapshot.typeface, clamped);
        if (created != null) {
            Typeface existing = TYPEFACE_CACHE.putIfAbsent(key, created);
            return existing != null ? existing : created;
        }
        return snapshot.typeface;
    }

    private static Typeface getOrCreateCustomStyled(Context context, int style) {
        CustomFontCache snapshot = loadCustomImportedCache(context);
        if (snapshot == null || snapshot.typeface == null) {
            return null;
        }
        if (style == Typeface.NORMAL) {
            return snapshot.typeface;
        }
        String key = "cf:" + snapshot.version + ":s:" + style;
        Typeface cached = TYPEFACE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Typeface created = applyStyle(snapshot.typeface, style);
        if (created != null) {
            Typeface existing = TYPEFACE_CACHE.putIfAbsent(key, created);
            return existing != null ? existing : created;
        }
        return snapshot.typeface;
    }

    @FunctionalInterface
    interface CustomFontLoader {
        Typeface load(File file);
    }

    private static CustomFontCache loadCustomImportedCache(Context context) {
        CustomFontCache snapshot = customFontCache;
        if (snapshot.typeface != null) {
            return snapshot;
        }
        long currentVersion = CUSTOM_FONT_VERSION.get();
        if (snapshot.failedVersion == currentVersion) {
            return null;
        }
        Context ctx = context != null ? context : LocketSettings.getAppContext();
        if (ctx == null) {
            return null;
        }
        File filesDir = ctx.getFilesDir();
        if (filesDir == null) {
            return null;
        }
        File dest = new File(filesDir, CUSTOM_FONT_FILENAME);
        return loadCustomImportedCache(dest, file -> Typeface.createFromFile(file));
    }

    static CustomFontCache loadCustomImportedCache(File dest, CustomFontLoader loader) {
        CustomFontCache snapshot = customFontCache;
        if (snapshot.typeface != null) {
            return snapshot;
        }
        long currentVersion = CUSTOM_FONT_VERSION.get();
        if (snapshot.failedVersion == currentVersion) {
            return null;
        }
        if (dest == null || !hasValidFontFile(dest)) {
            customFontCache = new CustomFontCache(null, -1L, currentVersion, currentVersion, -1L);
            return null;
        }
        long mtime = dest.lastModified();
        try {
            Typeface loaded = loader.load(dest);
            if (loaded == null || loaded == Typeface.DEFAULT) {
                customFontCache = new CustomFontCache(null, mtime, currentVersion, currentVersion, mtime);
                return null;
            }
            long version = snapshot.mtime == mtime ? snapshot.version : CUSTOM_FONT_VERSION.incrementAndGet();
            CustomFontCache next = new CustomFontCache(loaded, mtime, version, -1L, -1L);
            customFontCache = next;
            return next;
        } catch (Throwable t) {
            LocketLogger.d(TAG, "Custom font load failed: " + t.getMessage());
            customFontCache = new CustomFontCache(null, mtime, currentVersion, currentVersion, mtime);
            return null;
        }
    }

    static int typefaceCacheSizeForTest() {
        return TYPEFACE_CACHE.size();
    }

    static boolean hasTypefaceCacheKeyForTest(String key) {
        return TYPEFACE_CACHE.containsKey(key);
    }

    private static Handler resolveMainHandler() {
        Handler cached = cachedMainHandler;
        if (cached != null) {
            return cached;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                Handler handler = new Handler(main);
                cachedMainHandler = handler;
                return handler;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    static boolean isCustomFontLoadNegativeCachedForTest() {
        CustomFontCache snapshot = customFontCache;
        return snapshot.typeface == null && snapshot.failedVersion == CUSTOM_FONT_VERSION.get();
    }

    static long bumpCustomFontVersionForTest() {
        return CUSTOM_FONT_VERSION.incrementAndGet();
    }

    static void clearCacheForTest() {
        PROXIMA_CACHE.clear();
        TYPEFACE_CACHE.clear();
        customFontCache = new CustomFontCache(null, -1L, 0L, -1L, -1L);
    }
}

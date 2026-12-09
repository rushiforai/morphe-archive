// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketFonts.java
// Java / Android API 26+ / Icon-safe React Native custom system font override
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (79ee42de: React Native Typeface loader override concept)

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Replaces Locket's bundled UI text fonts with a user-selected Android system font family while
 * explicitly preserving vector icon font families ({@code Ionicons}, {@code MaterialIcons},
 * {@code FontAwesome}, {@code Feather}, {@code AntDesign}, {@code Octicons}, etc.) so icons never
 * degrade into tofu boxes.
 */
@SuppressWarnings("unused")
public final class LocketFonts {

    public static final String FAMILY_DEFAULT = "default";
    public static final String FAMILY_CUSTOM_FILE = "custom_file";
    private static final String CUSTOM_FONT_FILENAME = "akira_custom_font.ttf";
    private static final long MAX_FONT_BYTES = 16L * 1024L * 1024L;

    private static volatile Typeface cachedCustomBaseTypeface;
    private static volatile long cachedCustomFileMtime = -1L;
    private static volatile Handler cachedMainHandler;
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketFontsIO");
        t.setDaemon(true);
        return t;
    });

    private static final String[] PROTECTED_ICON_TOKENS = {
            "ionicons",
            "material",
            "fontawesome",
            "feather",
            "antdesign",
            "octicons",
            "entypo",
            "evilicons",
            "foundation",
            "simplelineicons",
            "simple-line-icons",
            "zocial",
            "fontisto",
            "icomoon",
            "vectoricons",
            "vector-icons",
            "glyph",
            "iconfont",
            "icons"
    };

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

    private LocketFonts() {
    }

    /**
     * Hooked at entry of React Native's {@code ReactFontManager} asset font loader
     * {@code (String fontFamilyName, int style, AssetManager) -> Typeface}.
     *
     * <p>Returns {@code null} to keep stock font loading whenever the feature is paused/disabled,
     * set to {@link #FAMILY_DEFAULT}, or when {@code fontFamilyName} belongs to an icon font.
     */
    public static Typeface override(String fontFamilyName, int style) {
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_FONT)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_FONT)) {
            return null;
        }
        if (isProtectedIconFont(fontFamilyName)) {
            return null;
        }
        String raw = LocketPatchesSettings.getOptionString(LocketPatchOption.CUSTOM_FONT_FAMILY);
        String family = normalizeFontFamily(raw);
        if (FAMILY_DEFAULT.equals(family)) {
            return null;
        }
        if (FAMILY_CUSTOM_FILE.equals(family)) {
            Typeface base = loadCustomImportedTypeface();
            if (base == null) {
                return null;
            }
            try {
                return style == Typeface.NORMAL ? base : Typeface.create(base, style);
            } catch (RuntimeException ignored) {
                return base;
            }
        }
        try {
            return Typeface.create(family, style);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /** Returns {@code true} when a validated user-imported `.ttf`/`.otf` font file is saved. */
    public static boolean hasCustomImportedFont() {
        Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx == null) {
            return false;
        }
        File f = new File(ctx.getFilesDir(), CUSTOM_FONT_FILENAME);
        return f.isFile() && f.length() > 0L;
    }

    /** Opens Android SAF document picker via {@link LocketResultActivity} to import a `.ttf`/`.otf` font. */
    public static void launchFontFilePicker(final Activity host, final Runnable onImported) {
        if (host == null || host.isFinishing() || host.isDestroyed()) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "font/ttf",
                "font/otf",
                "application/x-font-ttf",
                "application/x-font-otf",
                "application/octet-stream"
        });
        final WeakReference<Activity> hostRef = new WeakReference<>(host);
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        LocketResultActivity.launch(host, intent, new LocketResultActivity.Callback() {
            @Override
            public void onResult(int resultCode, Intent data) {
                if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                    return;
                }
                final Uri selectedUri = data.getData();
                IO_EXECUTOR.execute(() -> {
                    final boolean ok = importFontUri(appCtx, selectedUri);
                    if (ok) {
                        LocketPatchesSettings.setEnabled(appCtx, LocketPatchFeature.CUSTOM_FONT, true);
                        LocketPatchesSettings.setOptionString(appCtx, LocketPatchOption.CUSTOM_FONT_FAMILY, FAMILY_CUSTOM_FILE);
                        LocketPatchesSettings.markPendingRestart();
                    }
                    Runnable uiUpdate = () -> {
                        Activity live = hostRef.get();
                        if (live == null || live.isFinishing() || live.isDestroyed()) {
                            return;
                        }
                        if (ok) {
                            Toast.makeText(live, "Custom font imported (restart Locket to apply)", Toast.LENGTH_SHORT).show();
                            if (onImported != null) {
                                onImported.run();
                            }
                        } else {
                            Toast.makeText(live, "Invalid font file (select a valid .ttf or .otf)", Toast.LENGTH_SHORT).show();
                        }
                    };
                    Handler main = resolveMainHandler();
                    if (main != null) {
                        main.post(uiUpdate);
                    } else {
                        uiUpdate.run();
                    }
                });
            }
        });
    }

    private static Handler resolveMainHandler() {
        Handler cached = cachedMainHandler;
        if (cached != null) {
            return cached;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                Handler h = new Handler(main);
                cachedMainHandler = h;
                return h;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    static boolean importFontUri(Context context, Uri uri) {
        if (context == null || uri == null) {
            return false;
        }
        File tmp = new File(context.getFilesDir(), CUSTOM_FONT_FILENAME + ".tmp");
        File dest = new File(context.getFilesDir(), CUSTOM_FONT_FILENAME);
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(tmp)) {
            if (in == null) {
                return false;
            }
            byte[] buf = new byte[8192];
            long total = 0L;
            int n;
            while ((n = in.read(buf)) >= 0) {
                total += n;
                if (total > MAX_FONT_BYTES) {
                    tmp.delete();
                    return false;
                }
                out.write(buf, 0, n);
            }
            if (total < 12L) {
                tmp.delete();
                return false;
            }
        } catch (Throwable t) {
            tmp.delete();
            LocketPatchesLogger.warn("Fonts", "Font import read failed: " + t.getMessage());
            return false;
        }
        try {
            Typeface parsed = Typeface.createFromFile(tmp);
            if (parsed == null || parsed == Typeface.DEFAULT) {
                tmp.delete();
                return false;
            }
            // Attempt atomic same-filesystem overwrite first so an existing custom font is never
            // lost if rename fails; fall back to a backup swap only when direct overwrite fails.
            if (!tmp.renameTo(dest)) {
                File backup = new File(dest.getParentFile(), CUSTOM_FONT_FILENAME + ".bak");
                if (backup.exists()) {
                    backup.delete();
                }
                boolean backedUp = dest.exists() && dest.renameTo(backup);
                if (!tmp.renameTo(dest)) {
                    if (backedUp && !backup.renameTo(dest)) {
                        LocketPatchesLogger.warn("Fonts", "Failed restoring previous font backup after rename failure");
                    }
                    tmp.delete();
                    return false;
                }
                if (backedUp) {
                    backup.delete();
                }
            }
            cachedCustomBaseTypeface = parsed;
            cachedCustomFileMtime = dest.lastModified();
            return true;
        } catch (Throwable t) {
            tmp.delete();
            LocketPatchesLogger.warn("Fonts", "Font validation failed: " + t.getMessage());
            return false;
        }
    }

    private static Typeface loadCustomImportedTypeface() {
        Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx == null) {
            return null;
        }
        File dest = new File(ctx.getFilesDir(), CUSTOM_FONT_FILENAME);
        if (!dest.isFile() || dest.length() < 12L) {
            return null;
        }
        long mtime = dest.lastModified();
        Typeface cached = cachedCustomBaseTypeface;
        if (cached != null && cachedCustomFileMtime == mtime) {
            return cached;
        }
        try {
            Typeface loaded = Typeface.createFromFile(dest);
            cachedCustomBaseTypeface = loaded;
            cachedCustomFileMtime = mtime;
            return loaded;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Fonts", "Custom font load failed: " + t.getMessage());
            return null;
        }
    }

    /**
     * Returns {@code true} when {@code familyName} identifies a vector/glyph icon font that must
     * never be replaced by a text font.
     */
    static boolean isProtectedIconFont(String familyName) {
        if (familyName == null || familyName.trim().isEmpty()) {
            return false;
        }
        String lower = familyName.trim().toLowerCase(Locale.US);
        for (String token : PROTECTED_ICON_TOKENS) {
            if (lower.contains(token)) {
                return true;
            }
        }
        return false;
    }

    /** Normalizes any saved/imported font option into a known system family or {@code "default"}. */
    static String normalizeFontFamily(String raw) {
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
}

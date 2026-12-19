package app.tikkamasalla.stremio.subs;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.system.Os;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * "Subtitle font folder": every ASS/SSA renderer of the app (mpv, ExoPlayer libass, VLC) asks libass'
 * fontconfig provider with no config file of its own, so fontconfig reads FONTCONFIG_FILE each time a
 * renderer starts. We point it at a fonts.conf listing the system font dirs plus the user's folder.
 * No folder (or switched off / unreadable) = the variable is removed and the stock built-in config is used.
 */
public final class SubFonts {
    private SubFonts() {}

    static final String TAG = "SubFonts";
    public static final String ENV = "FONTCONFIG_FILE";
    /** Fonts that VLC's --ssa-fontsdir would load into memory (top level only); above this only fontconfig is used. */
    private static final long VLC_DIR_MAX_BYTES = 64L * 1024 * 1024;
    private static final String ACTIVITY = "app.tikkamasalla.stremio.subs.SubFontActivity";

    /** Patch-time stub, replaced with "row=...;rowName=...;click=..." (Stremio's link row composable). */
    public static String config() {
        return "";
    }

    static Context app() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            return (Application) at.getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /** The folder to use now: enabled, set, a readable directory. Otherwise null. */
    public static String usableFolder(Context ctx) {
        try {
            if (ctx == null || !FontPrefs.isEnabled(ctx)) return null;
            String p = FontPrefs.folder(ctx);
            if (p == null) return null;
            File d = new File(p);
            if (!d.isDirectory() || !d.canRead() || d.list() == null) return null;
            return d.getAbsolutePath();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Writes fonts.conf and sets FONTCONFIG_FILE, or removes both. Safe to call any time. */
    public static void apply(Context context) {
        try {
            Context ctx = context == null ? app() : context.getApplicationContext();
            if (ctx == null) return;
            File confDir = new File(ctx.getFilesDir(), "fontconfig");
            File conf = new File(confDir, "fonts.conf");
            String folder = usableFolder(ctx);
            if (folder == null) {
                Os.unsetenv(ENV);
                if (conf.exists() && !conf.delete()) Log.w(TAG, "could not delete " + conf);
                String set = FontPrefs.folder(ctx);
                Log.i(TAG, "apply: off (" + (set == null ? "no folder" : !FontPrefs.isEnabled(ctx) ? "disabled" : "unreadable " + set) + ")");
                return;
            }
            File cache = new File(ctx.getCacheDir(), "fontconfig");
            if (!cache.isDirectory() && !cache.mkdirs()) Log.w(TAG, "cachedir " + cache);
            if (!confDir.isDirectory() && !confDir.mkdirs()) throw new IllegalStateException("mkdirs " + confDir);
            String xml = SubFontsCore.buildFontsConf(folder, cache.getAbsolutePath());
            File tmp = new File(confDir, "fonts.conf.tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(xml.getBytes("UTF-8"));
            }
            if (!tmp.renameTo(conf)) throw new IllegalStateException("rename " + tmp);
            Os.setenv(ENV, conf.getAbsolutePath(), true);
            Log.i(TAG, "apply: " + ENV + "=" + conf.getAbsolutePath() + " folder=" + folder);
        } catch (Throwable t) {
            Log.w(TAG, "apply", t);
        }
    }

    /** VLC argument list (ds7.c on 2.7.1): adds --ssa-fontsdir when the folder's top level is small enough. */
    public static void vlcArgs(ArrayList<Object> args) {
        try {
            if (args == null) return;
            String folder = usableFolder(app());
            if (folder == null) return;
            long total = 0;
            int n = 0;
            File[] files = new File(folder).listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isFile() && SubFontsCore.isFontName(f.getName())) {
                        total += f.length();
                        n++;
                    }
                }
            }
            if (n == 0) {
                Log.i(TAG, "vlc: no fonts at top level, fontconfig only");
                return;
            }
            if (total > VLC_DIR_MAX_BYTES) {
                Log.i(TAG, "vlc: top-level fonts " + (total >> 20) + " MB > cap, fontconfig only");
                return;
            }
            args.add("--ssa-fontsdir=" + folder);
            Log.i(TAG, "vlc: --ssa-fontsdir=" + folder + " (" + n + " fonts)");
        } catch (Throwable t) {
            Log.w(TAG, "vlcArgs", t);
        }
    }

    /** True when the settings screen is declared (the manifest part of the patch ran). */
    public static boolean available(Context ctx) {
        try {
            if (ctx == null) return false;
            ctx.getPackageManager().getActivityInfo(new ComponentName(ctx, ACTIVITY), 0);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void open(Context context) {
        try {
            Context ctx = context != null ? context : app();
            if (ctx == null) return;
            Intent i = new Intent();
            i.setClassName(ctx, ACTIVITY);
            if (!(ctx instanceof android.app.Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable t) {
            Log.w(TAG, "open", t);
        }
    }

    /** Summary text: the folder, or a "not set" / "off" note. */
    public static String summary(Context ctx) {
        String f = ctx == null ? null : FontPrefs.folder(ctx);
        if (f == null) return SubI18n.t(SubI18n.NOT_SET);
        if (!FontPrefs.isEnabled(ctx)) return SubI18n.f(SubI18n.SUMMARY_OFF, f);
        return f;
    }

    // ------------------------------------------------------------------ Stremio Settings row

    private static Map<String, String> cfg;
    private static Method rowMethod;
    private static Object clickProxy;
    private static boolean rowBroken;

    private static synchronized Map<String, String> cfg() {
        if (cfg == null) {
            cfg = new HashMap<>();
            for (String kv : config().split(";")) {
                int i = kv.indexOf('=');
                if (i > 0) cfg.put(kv.substring(0, i), kv.substring(i + 1));
            }
        }
        return cfg;
    }

    private static boolean resolveRow() throws Exception {
        if (rowMethod != null) return true;
        String row = cfg().get("row");
        String name = cfg().get("rowName");
        String click = cfg().get("click");
        if (row == null || name == null || click == null || row.isEmpty()) return false;
        Class<?> c = Class.forName(row);
        final Class<?> clickIface = Class.forName(click);
        Method found = null;
        for (Method m : c.getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getName().equals(name) && p.length == 11 && p[1] == String.class && p[2] == String.class
                && p[3] == Integer.class && p[4] == boolean.class && p[5] == clickIface && p[6] == Integer.class
                && p[9] == int.class && p[10] == int.class) {
                found = m;
            }
        }
        if (found == null) throw new NoSuchMethodException(row + "." + name);
        found.setAccessible(true);
        clickProxy = Proxy.newProxyInstance(clickIface.getClassLoader(), new Class<?>[] {clickIface}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] a) {
                String n = method.getName();
                if ("equals".equals(n)) return a != null && a.length == 1 && proxy == a[0];
                if ("hashCode".equals(n)) return System.identityHashCode(proxy);
                if ("toString".equals(n)) return "SubFontsSettingsClick";
                open(null);
                return null;
            }
        });
        rowMethod = found;
        return true;
    }

    /**
     * Called inside Stremio's Subtitles settings card (Compose content lambda) with its Composer: draws
     * Stremio's own link row (title, subtitle, onClick) that opens the font folder screen. Anything
     * unexpected before the call -> no row, logged once.
     */
    public static void settingsRow(Object composer) {
        if (rowBroken || composer == null) return;
        Method m;
        try {
            if (!resolveRow()) {
                rowBroken = true;
                Log.w(TAG, "settings row: no config");
                return;
            }
            m = rowMethod;
        } catch (Throwable t) {
            rowBroken = true;
            Log.w(TAG, "settings row unavailable", t);
            return;
        }
        Context ctx = app();
        String title = SubI18n.t(SubI18n.TITLE);
        String sub = summary(ctx);
        try {
            // (modifier, title, subtitle, icon, external, onClick, trailingIcon, color, composer, changed, defaults)
            // defaults 217 = modifier, icon, external, trailingIcon, color defaulted (as Stremio's own rows).
            m.invoke(null, null, title, sub, null, Boolean.FALSE, clickProxy, null, null, composer, 0, 217);
        } catch (Throwable t) {
            rowBroken = true;
            Log.w(TAG, "settings row failed", t);
            return;
        }
        settingsDescription(composer);
    }

    private static Method textMethod;
    private static Method themeMethod;
    private static Method styleMethod;
    private static boolean textBroken;
    private static boolean textResolved;
    private static long descColor = SubFontsCore.COLOR_UNSPECIFIED;
    private static boolean colorResolved;

    private static boolean resolveText(Object composer) throws Exception {
        if (textResolved) return textMethod != null;
        textResolved = true;
        String text = cfg().get("text");
        String textName = cfg().get("textName");
        if (text == null || textName == null || text.isEmpty()) return false;
        for (Method m : Class.forName(text).getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getName().equals(textName) && p.length == 19 && p[0] == String.class && p[2] == long.class
                && p[3] == long.class && p[15].isInstance(composer) && p[16] == int.class && p[17] == int.class
                && p[18] == int.class) {
                m.setAccessible(true);
                textMethod = m;
            }
        }
        if (textMethod == null) throw new NoSuchMethodException(text + "." + textName);
        // The TextStyle must be passed explicitly (null crashes inside Text, mid-composition): no getter, no line.
        String style = cfg().get("style");
        String styleName = cfg().get("styleName");
        if (style == null || styleName == null || style.isEmpty()) {
            textMethod = null;
            return false;
        }
        for (Method m : Class.forName(style).getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getName().equals(styleName) && p.length == 1 && p[0].isInstance(composer)
                && m.getReturnType() == textMethod.getParameterTypes()[14]) {
                m.setAccessible(true);
                styleMethod = m;
            }
        }
        if (styleMethod == null) {
            textMethod = null;
            throw new NoSuchMethodException(style + "." + styleName);
        }
        String theme = cfg().get("theme");
        String themeName = cfg().get("themeName");
        if (theme != null && themeName != null && !theme.isEmpty()) {
            for (Method m : Class.forName(theme).getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (m.getName().equals(themeName) && p.length == 1 && p[0].isInstance(composer)
                    && m.getReturnType() != void.class) {
                    m.setAccessible(true);
                    themeMethod = m;
                }
            }
        }
        return true;
    }

    /** Stremio's secondary text colour of the current theme, read from the theme's data-class toString. */
    private static long secondaryColor(Object composer) {
        if (colorResolved || themeMethod == null) return descColor;
        colorResolved = true;
        try {
            Object theme = themeMethod.invoke(null, composer);
            if (theme == null) return descColor;
            String dump = String.valueOf(theme);
            ArrayList<Long> values = new ArrayList<>();
            for (Method m : theme.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType() == long.class) {
                    values.add((Long) m.invoke(theme));
                }
            }
            long[] arr = new long[values.size()];
            for (int i = 0; i < arr.length; i++) arr[i] = values.get(i);
            descColor = SubFontsCore.themeColor(dump, "foregroundColorSecondary=", arr);
            if (descColor == SubFontsCore.COLOR_UNSPECIFIED) Log.i(TAG, "settings description: theme colour not matched");
        } catch (Throwable t) {
            Log.w(TAG, "settings description: theme colour unavailable", t);
        }
        return descColor;
    }

    /** One line of secondary text under the row (Compose Text), in the device language. Optional. */
    private static void settingsDescription(Object composer) {
        if (textBroken) return;
        try {
            if (!resolveText(composer)) {
                textBroken = true;
                return;
            }
        } catch (Throwable t) {
            textBroken = true;
            Log.w(TAG, "settings description unavailable", t);
            return;
        }
        long color = secondaryColor(composer);
        Object style;
        try {
            // Composable getter, called outside Text: reads a CompositionLocal (no groups of its own to unbalance).
            style = styleMethod.invoke(null, composer);
        } catch (Throwable t) {
            textBroken = true;
            Log.w(TAG, "settings description: text style unavailable", t);
            return;
        }
        if (style == null) {
            textBroken = true;
            Log.w(TAG, "settings description: null text style");
            return;
        }
        try {
            // Compose Text as compiled in 2.7.1 (19 params): text, modifier, color, fontSize, fontStyle, fontWeight,
            // letterSpacing, decoration, align, lineHeight, overflow, softWrap, maxLines, minLines, style,
            // composer, changed, changed1, defaults. Defaults mask keeps text, color and fontSize.
            textMethod.invoke(null, SubI18n.t(SubI18n.SETTINGS_DESC), null, color, SubFontsCore.sp(13f), null, null,
                0L, null, null, 0L, 0, Boolean.FALSE, 0, 0, style, composer, 0, 0, SubFontsCore.TEXT_DEFAULTS);
        } catch (Throwable t) {
            textBroken = true;
            Log.w(TAG, "settings description failed", t);
        }
    }
}

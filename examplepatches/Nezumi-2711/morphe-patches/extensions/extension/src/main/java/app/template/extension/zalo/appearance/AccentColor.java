package app.template.extension.zalo.appearance;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewParent;
import android.widget.ImageView;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.RestartPrompt;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Custom accent color at runtime (Android 11+).
 *
 * <p>The patch turned every brand-blue literal of Zalo's themes, drawables and layouts into a color
 * resource and baked the list of colors to override into {@link #spec()}. When an accent is chosen,
 * the first theme application of the process (Zalo's {@code il1.a}) builds a small resources.arsc
 * with the new values, resolving every id by name, caches it, and attaches it with one
 * {@link ResourcesLoader} to every Resources that Zalo themes. Unconfigured, nothing is loaded.
 *
 * <p>Also called from Zalo hooks for hardcoded colors: brand {@code Color.parseColor} literals, two
 * int literals, the call notification title, the legacy ActionBar title/icons (including the main
 * tab's search and notification buttons), Zinstant image tints and the main screen's status bar
 * icons. Nezumi's own screens take their blues from here too. Every entry point is a no-op below
 * Android 11 and never throws.
 */
@SuppressWarnings("unused")
public final class AccentColor {
    private AccentColor() { }

    /** Option key in {@link RestartPrompt}: the colors only change on the next start. */
    public static final String RESTART_KEY = "accent_color";

    private static final String TAG = "AccentColor";

    private static final String ACTION_BAR = "com.zing.zalo.zview.actionbar.ActionBar";

    private static final String ORIGINAL_PACKAGE = "com.zing.zalo";

    private static final int WHITE = 0xFFFFFFFF;

    /**
     * Replaced at patch time with the colors to override, one {@code name=role} per line: p (from the
     * palette curve), hs/he (light header start/end), oh (on the header), oa (on the accent).
     */
    static String spec() {
        return "";
    }

    /** The ResourcesLoader API exists from Android 11. */
    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= 30;
    }

    static boolean isApplied() {
        return !spec().isEmpty();
    }

    // ==================== chosen colors ====================

    /** The saved choice, or null for Zalo's own colors. */
    static final class Choice {
        final int accent;
        final boolean customEnd;
        final int end;

        Choice(int accent, boolean customEnd, int end) {
            this.accent = 0xFF000000 | accent;
            this.customEnd = customEnd;
            this.end = 0xFF000000 | end;
        }

        static Choice read(Context context) {
            if (context == null) return null;
            SharedPreferences prefs = NezumiPrefs.of(context);
            if (!prefs.contains(NezumiPrefs.ACCENT_COLOR)) return null;
            int accent = NezumiPrefs.integer(context, NezumiPrefs.ACCENT_COLOR, AccentPalette.ZALO_BLUE);
            boolean custom = prefs.getBoolean(NezumiPrefs.ACCENT_HEADER_END_CUSTOM, false);
            int end = NezumiPrefs.integer(context, NezumiPrefs.ACCENT_HEADER_END, AccentPalette.autoHeaderEnd(accent));
            return new Choice(accent, custom, end);
        }

        int headerEnd() {
            return customEnd ? end : AccentPalette.autoHeaderEnd(accent);
        }

        /** Identity of what is applied: compared for the restart prompt and part of the cache key. */
        String key() {
            return String.format(java.util.Locale.US, "%08x/%08x", accent, headerEnd());
        }
    }

    /** Restart-prompt identity of the saved choice ("zalo" when unconfigured). */
    static String choiceKey(Context context) {
        Choice choice = Choice.read(context);
        return choice == null ? "zalo" : choice.key();
    }

    /** Starts tracking the choice for {@link RestartPrompt}; the first call of the process wins. */
    public static void trackForRestart(Context context) {
        if (context != null) RestartPrompt.track(RESTART_KEY, choiceKey(context));
    }

    /** Records a newly saved choice for {@link RestartPrompt}. */
    static void changed(Context context) {
        RestartPrompt.changed(RESTART_KEY, choiceKey(context));
    }

    // ==================== process state ====================

    /** The colors this process runs with; fixed at the first lookup, changes apply after a restart. */
    static final class State {
        final int accent;
        final int headerStart;
        final int headerEnd;
        final int onHeader;
        final int onAccent;
        private final Map<Integer, Integer> remapped = new HashMap<>();

        State(Choice choice) {
            accent = choice.accent;
            headerStart = choice.accent;
            headerEnd = choice.headerEnd();
            onHeader = AccentPalette.onGradient(headerStart, headerEnd);
            onAccent = AccentPalette.onColor(accent);
        }

        synchronized int remap(int color) {
            Integer cached = remapped.get(color);
            if (cached != null) return cached;
            int value = AccentPalette.remap(color, accent);
            remapped.put(color, value);
            return value;
        }

        int value(String role, int original) {
            int alpha = original >>> 24;
            switch (role) {
                case "hs": return AccentPalette.withAlpha(headerStart, alpha);
                case "he": return AccentPalette.withAlpha(headerEnd, alpha);
                case "oh": return AccentPalette.withAlpha(onHeader, alpha);
                case "oa": return AccentPalette.withAlpha(onAccent, alpha);
                default: return remap(original);
            }
        }

        boolean darkOnHeader() {
            return onHeader != WHITE;
        }
    }

    private static volatile boolean stateRead;

    private static volatile State state;

    private static State state(Context context) {
        if (stateRead) return state;
        synchronized (AccentColor.class) {
            if (stateRead) return state;
            if (context == null) context = ZaloEnv.appContext(Patch.CUSTOM_ACCENT_COLOR);
            if (context == null) return null;
            State computed = null;
            if (isSupported() && isApplied()) {
                trackForRestart(context);
                Choice choice = Choice.read(context);
                if (choice != null) computed = new State(choice);
            }
            state = computed;
            stateRead = true;
            return computed;
        }
    }

    private static State state() {
        return stateRead ? state : state(null);
    }

    // ==================== resources loader ====================

    private static volatile ResourcesLoader loader;

    private static volatile boolean loaderFailed;

    /** Resources that already carry the loader (weak: activity Resources go away with them). */
    private static final Set<Resources> ATTACHED = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * Start of Zalo's theme funnel, with the contexts about to be themed. Attaches the accent loader
     * to each one (and its base contexts). True when a loader was newly attached, so Zalo's color
     * caches must be cleared.
     */
    public static boolean onApplyTheme(ArrayList<?> contexts) {
        try {
            if (contexts == null || !isSupported() || !isApplied()) return false;
            Context first = null;
            for (Object item : contexts) {
                if (item instanceof Context) {
                    first = (Context) item;
                    break;
                }
            }
            if (first == null) return false;
            ResourcesLoader current = loader(first);
            if (current == null) return false;
            boolean attached = false;
            for (Object item : contexts) {
                if (item instanceof Context) attached |= attach((Context) item, current);
            }
            return attached;
        } catch (Throwable failure) {
            swallow("attaching the accent colors failed", failure);
            return false;
        }
    }

    @TargetApi(30)
    private static boolean attach(Context context, ResourcesLoader current) {
        boolean attached = false;
        Context level = context;
        for (int depth = 0; level != null && depth < 8; depth++) {
            Resources resources = level.getResources();
            if (resources != null) {
                synchronized (ATTACHED) {
                    // addLoaders ignores a loader that is already there; the set tells what is new.
                    if (ATTACHED.add(resources)) {
                        resources.addLoaders(current);
                        attached = true;
                    }
                }
            }
            if (!(level instanceof ContextWrapper)) break;
            Context base = ((ContextWrapper) level).getBaseContext();
            if (base == level) break;
            level = base;
        }
        return attached;
    }

    @TargetApi(30)
    private static synchronized ResourcesLoader loader(Context context) {
        if (loader != null) return loader;
        if (loaderFailed) return null;
        State current = state(context.getApplicationContext() != null ? context.getApplicationContext() : context);
        if (current == null) return null;
        try {
            File table = table(context, current);
            ResourcesProvider provider;
            try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(table, ParcelFileDescriptor.MODE_READ_ONLY)) {
                provider = ResourcesProvider.loadFromTable(descriptor, null);
            }
            ResourcesLoader created = new ResourcesLoader();
            created.addProvider(provider);
            loader = created;
            NezumiLog.i(Patch.CUSTOM_ACCENT_COLOR, TAG, String.format(java.util.Locale.US,
                "accent %08x, header end %08x, on-header %08x, on-accent %08x",
                current.accent, current.headerEnd, current.onHeader, current.onAccent));
            return created;
        } catch (Throwable failure) {
            loaderFailed = true;
            NezumiLog.e(Patch.CUSTOM_ACCENT_COLOR, TAG, "accent resources unavailable, keeping Zalo's colors", failure);
            return null;
        }
    }

    /** The cached table for this choice, Zalo build and spec; built (once) when missing. */
    private static File table(Context context, State current) throws Exception {
        String spec = spec();
        long build = 0;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            build = info.getLongVersionCode() * 31 + info.lastUpdateTime;
        } catch (Exception unknown) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_ACCENT_COLOR, TAG, "package info unavailable", unknown);
        }
        String key = String.format(java.util.Locale.US, "%08x%08x%016x_%08x_%08x",
            spec.hashCode(), spec.length(), build, current.accent, current.headerEnd);
        File directory = new File(context.getCacheDir(), "nezumi_accent");
        File file = new File(directory, key + ".arsc");
        if (file.isFile() && file.length() > 0) return file;

        byte[] bytes = buildTable(context.getResources(), context, current, spec);
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IllegalStateException("cannot create " + directory);
        File[] stale = directory.listFiles();
        if (stale != null) {
            for (File old : stale) {
                if (!old.delete()) NezumiLog.w(Patch.CUSTOM_ACCENT_COLOR, TAG, "cannot delete " + old.getName());
            }
        }
        File temporary = new File(directory, key + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temporary)) {
            out.write(bytes);
            out.getFD().sync();
        }
        if (!temporary.renameTo(file)) throw new IllegalStateException("cannot store " + file);
        return file;
    }

    /** Reads the original value of every spec color (no loader attached yet) and writes the table. */
    private static byte[] buildTable(Resources resources, Context context, State current, String spec) {
        String tablePackage = tablePackage(resources, context);
        TreeMap<Integer, AccentArsc.Entry> entries = new TreeMap<>();
        int packageId = -1;
        int typeId = -1;
        int missing = 0;
        TypedValue value = new TypedValue();
        for (String line : spec.split("\n")) {
            int split = line.indexOf('=');
            if (split <= 0) continue;
            String name = line.substring(0, split);
            String role = line.substring(split + 1);
            int id = resources.getIdentifier(name, "color", tablePackage);
            if (id == 0) {
                missing++;
                continue;
            }
            int thisPackage = id >>> 24;
            int thisType = (id >> 16) & 0xFF;
            if (packageId < 0) {
                packageId = thisPackage;
                typeId = thisType;
            } else if (packageId != thisPackage || typeId != thisType) {
                missing++;
                continue;
            }
            resources.getValue(id, value, true);
            if (value.type < TypedValue.TYPE_FIRST_COLOR_INT || value.type > TypedValue.TYPE_LAST_COLOR_INT) {
                missing++;
                continue;
            }
            entries.put(id & 0xFFFF, new AccentArsc.Entry(name, current.value(role, value.data)));
        }
        if (missing > 0) NezumiLog.w(Patch.CUSTOM_ACCENT_COLOR, TAG, missing + " accent colors not resolved");
        if (entries.isEmpty()) throw new IllegalStateException("no accent colors resolved in " + tablePackage);
        return AccentArsc.build(tablePackage, packageId, typeId, entries);
    }

    /** Package name of Zalo's resource table (Clone package keeps the original one). */
    private static String tablePackage(Resources resources, Context context) {
        int id = resources.getIdentifier("b55", "color", context.getPackageName());
        if (id == 0) id = resources.getIdentifier("b55", "color", ORIGINAL_PACKAGE);
        if (id == 0) throw new IllegalStateException("color/b55 not found");
        return resources.getResourcePackageName(id);
    }

    // ==================== hardcoded colors ====================

    /** Brand {@code Color.parseColor} literals. Parses exactly like the original call. */
    public static int parseColor(String value) {
        int color = Color.parseColor(value);
        try {
            State current = state();
            return current == null ? color : current.remap(color);
        } catch (Throwable failure) {
            swallow("parseColor remap failed", failure);
            return color;
        }
    }

    /** Brand int literals. */
    public static int color(int color) {
        try {
            State current = state();
            return current == null ? color : current.remap(color);
        } catch (Throwable failure) {
            swallow("color remap failed", failure);
            return color;
        }
    }

    /**
     * Incoming-call notification title. The Custom app icon's color wins while its preset is not
     * Original; otherwise the accent; otherwise Zalo's blue.
     */
    public static int notificationBrandColor(String value) {
        int color = Color.parseColor(value);
        try {
            if (!isSupported()) return color;
            Context context = ZaloEnv.appContext(Patch.CUSTOM_ACCENT_COLOR);
            int icon = context == null ? 0 : CustomIcon.presetAccent(context);
            if (icon != 0) return icon;
            State current = state(context);
            return current == null ? color : current.remap(color);
        } catch (Throwable failure) {
            swallow("notification color failed", failure);
            return color;
        }
    }

    // ==================== legacy ActionBar ====================

    /**
     * ActionBar title/subtitle color when the text view is created. Zalo's white defaults become the
     * on-header color when this bar is drawn with the accent header gradient.
     */
    public static int headerTextColor(View bar, int color) {
        try {
            State current = state();
            if (current == null || !current.darkOnHeader() || (color & 0xFFFFFF) != 0xFFFFFF) return color;
            if (!isAccentHeader(current, bar)) return color;
            return AccentPalette.withAlpha(current.onHeader, color >>> 24);
        } catch (Throwable failure) {
            swallow("header text color failed", failure);
            return color;
        }
    }

    /** ActionBarMenu item icon: tinted with the on-header color once the item sits on the accent header. */
    public static void tintHeaderIcon(View menu, ImageView icon) {
        try {
            State current = state();
            if (current == null || !current.darkOnHeader() || icon == null) return;
            icon.post(() -> {
                try {
                    if (isAccentHeader(current, menu)) icon.setImageTintList(ColorStateList.valueOf(current.onHeader));
                } catch (Throwable failure) {
                    swallow("header icon tint failed", failure);
                }
            });
        } catch (Throwable failure) {
            swallow("header icon tint failed", failure);
        }
    }

    /** ActionBar back button. */
    public static void tintHeaderIcon(ImageView icon) {
        tintHeaderIcon(icon, icon);
    }

    /** True when the ActionBar containing {@code view} is drawn with the accent light header. */
    private static boolean isAccentHeader(State current, View view) {
        View bar = view;
        while (bar != null && !ACTION_BAR.equals(bar.getClass().getName())) {
            ViewParent parent = bar.getParent();
            bar = parent instanceof View ? (View) parent : null;
        }
        return bar != null && isHeaderDrawable(current, bar.getBackground(), 0);
    }

    private static boolean isHeaderDrawable(State current, Drawable drawable, int depth) {
        if (drawable == null || depth > 3) return false;
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) drawable;
            for (int index = 0; index < layers.getNumberOfLayers(); index++) {
                if (isHeaderDrawable(current, layers.getDrawable(index), depth + 1)) return true;
            }
            return false;
        }
        if (drawable instanceof GradientDrawable) {
            GradientDrawable gradient = (GradientDrawable) drawable;
            int[] colors = gradient.getColors();
            if (colors != null) {
                for (int color : colors) {
                    if (color == current.headerStart || color == current.headerEnd) return true;
                }
                return false;
            }
            ColorStateList solid = gradient.getColor();
            return solid != null && isHeaderColor(current, solid.getDefaultColor());
        }
        return drawable instanceof ColorDrawable && isHeaderColor(current, ((ColorDrawable) drawable).getColor());
    }

    private static boolean isHeaderColor(State current, int color) {
        return color == current.headerStart || color == current.headerEnd;
    }

    // ==================== bottom tabs ====================

    /** Blue of the selected bottom-tab bitmaps (icn_tab_*_o.png): 1194FF shapes with white strokes. */
    private static final int TAB_BLUE = 0xFF1194FF;

    /**
     * Selected bottom-tab icon. The vector ones follow the overridden resources; the bitmaps
     * (Messages, Contacts, ...) get a color matrix keyed on the red channel, which runs from 0x11 in
     * the blue to 0xFF in the white strokes: white stays white, the blue becomes the accent and the
     * antialiased edges blend between them.
     */
    public static Drawable tabIcon(Drawable icon) {
        try {
            State current = state();
            if (current == null || !(icon instanceof android.graphics.drawable.BitmapDrawable)) return icon;
            int target = current.remap(TAB_BLUE);
            float range = 255 - Color.red(TAB_BLUE);
            float[] scale = {
                (255 - Color.red(target)) / range, (255 - Color.green(target)) / range, (255 - Color.blue(target)) / range,
            };
            Drawable tinted = icon.mutate();
            tinted.setColorFilter(new android.graphics.ColorMatrixColorFilter(new float[] {
                scale[0], 0, 0, 0, 255 * (1 - scale[0]),
                scale[1], 0, 0, 0, 255 * (1 - scale[1]),
                scale[2], 0, 0, 0, 255 * (1 - scale[2]),
                0, 0, 0, 1, 0,
            }));
            return tinted;
        } catch (Throwable failure) {
            swallow("tab icon tint failed", failure);
            return icon;
        }
    }

    // ==================== Zinstant ====================

    /** Hue window (radians) around Zalo's blue that counts as a brand tint in server-driven layouts. */
    private static final double ZINSTANT_HUE_WINDOW = 0.35;

    /**
     * Zinstant image tint (server-driven layouts such as the Me tab rows). The tint comes with the
     * layout, not from Zalo's resources, so brand blues are remapped here; other colors stay.
     */
    public static int zinstantTint(int color) {
        try {
            if ((color >>> 24) == 0) return color;
            State current = state();
            if (current == null) return color;
            double[] tint = AccentPalette.oklch(color);
            double[] blue = AccentPalette.oklch(AccentPalette.ZALO_BLUE);
            double hue = Math.abs(Math.IEEEremainder(tint[2] - blue[2], 2 * Math.PI));
            if (tint[1] < 0.05 || hue > ZINSTANT_HUE_WINDOW) return color;
            return current.remap(color);
        } catch (Throwable failure) {
            swallow("zinstant tint failed", failure);
            return color;
        }
    }

    // ==================== Nezumi UI ====================

    /** The colors in effect for Nezumi's own screens: only while the accent resources are live. */
    private static State uiState() {
        try {
            return loader != null ? state() : null;
        } catch (Throwable failure) {
            swallow("accent state unavailable", failure);
            return null;
        }
    }

    /** A stock Zalo blue used by Nezumi UI, moved onto the accent like the overridden resources. */
    public static int uiColor(int stock) {
        State current = uiState();
        return current == null ? stock : current.remap(stock);
    }

    /** Content color on {@code background} (an accent fill): {@code stock} without an accent. */
    public static int uiOnColor(int background, int stock) {
        return uiState() == null ? stock : AccentPalette.onColor(background);
    }

    /** Light header {start, end, on-header} of the accent, or null for Zalo's own header. */
    public static int[] uiHeader() {
        State current = uiState();
        return current == null ? null : new int[] { current.headerStart, current.headerEnd, current.onHeader };
    }

    // ==================== status bar ====================

    /** Main screen: with no explicit request, the status bar icons follow the light header. */
    public static boolean defaultLightStatusBar(boolean original) {
        try {
            State current = state();
            if (current == null || !current.darkOnHeader()) return original;
            Context context = ZaloEnv.appContext(Patch.CUSTOM_ACCENT_COLOR);
            return context != null && !ZaloUi.isDarkMode(context) || original;
        } catch (Throwable failure) {
            swallow("status bar default failed", failure);
            return original;
        }
    }

    private static void swallow(String message, Throwable failure) {
        try {
            NezumiLog.swallowedOnce(Patch.CUSTOM_ACCENT_COLOR, TAG, message, failure);
        } catch (Throwable ignored) {
            // Logging must never break drawing.
        }
    }
}

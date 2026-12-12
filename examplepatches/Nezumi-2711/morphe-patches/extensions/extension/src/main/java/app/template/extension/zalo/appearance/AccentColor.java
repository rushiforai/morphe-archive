package app.template.extension.zalo.appearance;

import android.annotation.TargetApi;
import android.content.Context;
import android.app.Activity;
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
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.TextView;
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
 * the first theme application of the process (Zalo's {@code qo1.a}) builds a small resources.arsc
 * with the new values, resolving every id by name, caches it, and attaches it with one
 * {@link ResourcesLoader} to every Resources that Zalo themes. Unconfigured, nothing is loaded.
 *
 * <p>Also called from Zalo hooks for hardcoded colors: brand {@code Color.parseColor} literals, two
 * int literals, the call notification title, the legacy ActionBar title/icons (including the main
 * tab's search and notification buttons), ZDS headers (chat screen, in-app browser), Zinstant image
 * tints and the main screen's status bar icons. Nezumi's own screens take their blues from here too.
 * Every entry point is a no-op below Android 11 and never throws.
 */
@SuppressWarnings("unused")
public final class AccentColor {
    private AccentColor() { }

    /** Option key in {@link RestartPrompt}: the colors only change on the next start. */
    public static final String RESTART_KEY = "accent_color";

    private static final String TAG = "AccentColor";

    private static final String ACTION_BAR = "com.zing.zalo.zview.actionbar.ActionBar";

    /** ZDS header (chat screen and newer screens), drawn with the same header gradient. */
    private static final String ZDS_ACTION_BAR = "com.zing.zalo.zdesign.component.header.ZdsActionBar";

    /** In-app browser header: draws the header background behind its own (transparent) ActionBar. */
    private static final String MINIMIZABLE_ACTION_BAR = "com.zing.zalo.zview.actionbar.MinimizableActionBar";

    /** ZDS button: the header's back button and its stock trailing buttons. */
    private static final String ZDS_BUTTON = "com.zing.zalo.zdesign.component.Button";

    /** Chat header call/video/menu buttons: icon in the left compound drawable, badge dots drawn apart. */
    private static final String CHAT_HEADER_BUTTON = "com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton";

    private static final String ORIGINAL_PACKAGE = "com.zing.zalo";

    private static final int WHITE = 0xFFFFFFFF;

    /** {@link #headerForeground} result: leave the header as Zalo drew it. */
    private static final int STOCK = 0;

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

    /** The saved choice, or null for Zalo's own colors (none stored, or the switch is off). */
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
            if (!prefs.getBoolean(NezumiPrefs.ACCENT_ENABLED, prefs.contains(NezumiPrefs.ACCENT_COLOR))) return null;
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
            build = (Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode) * 31 + info.lastUpdateTime;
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
     * Incoming-call notification title. The Custom app icon and name patch's color wins while its preset is not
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
     * Header text color that Zalo sets in code (ActionBar title/subtitle on creation, ZDS setters).
     * Only Zalo's white means "foreground on a colored header": it follows the header foreground.
     * Other colors are a theme's own (dark text on a white header may equal the black on-header
     * color), so they pass.
     */
    public static int headerTextColor(View bar, int color) {
        try {
            return isWhite(color) ? foregroundText(color, headerForeground(bar)) : color;
        } catch (Throwable failure) {
            swallow("header text color failed", failure);
            return color;
        }
    }

    /**
     * In-app browser (ZaloWebView.g9), end of the legacy header's accent styling: title and subtitle
     * were set white directly on their views, and the back/close/menu icons are white drawables set
     * in code. All follow the header foreground; again once g9's caller has finished.
     */
    public static void syncActionBar(View bar) {
        try {
            if (bar == null || state() == null) return;
            applyActionBar(bar);
            bar.post(() -> applyActionBar(bar));
        } catch (Throwable failure) {
            swallow("action bar sync failed", failure);
        }
    }

    private static void applyActionBar(View bar) {
        try {
            int foreground = headerForeground(bar);
            if (foreground == STOCK) return;
            recolorText(middleText(bar, "action_bar_title"), foreground);
            recolorText(middleText(bar, "action_bar_subtitle"), foreground);
            tintImages(bar, foreground, viewId(bar, "id_btn_home_web"));
        } catch (Throwable failure) {
            swallow("action bar sync failed", failure);
        }
    }

    /** Every icon in the bar except {@code skip} (the browser's home button shows a site's own image). */
    private static void tintImages(View view, int foreground, int skip) {
        if (view.getId() == skip && skip != 0) return;
        if (view instanceof ImageView) {
            ((ImageView) view).setImageTintList(ColorStateList.valueOf(foreground));
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) tintImages(group.getChildAt(index), foreground, skip);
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

    /** True when the header bar containing {@code view} is drawn with the accent light header. */
    private static boolean isAccentHeader(State current, View view) {
        View bar = headerBar(view);
        return bar != null && isHeaderDrawable(current, headerBackground(bar), 0);
    }

    /** The bar's background, or the MinimizableActionBar's that a background-less ActionBar sits in. */
    private static Drawable headerBackground(View bar) {
        Drawable own = bar.getBackground();
        ViewParent parent = bar.getParent();
        if (own == null && parent instanceof View && MINIMIZABLE_ACTION_BAR.equals(parent.getClass().getName())) {
            return ((View) parent).getBackground();
        }
        return own;
    }

    /** The legacy ActionBar or ZdsActionBar that is {@code view} or contains it, or null. */
    private static View headerBar(View view) {
        View bar = view;
        while (bar != null) {
            String name = bar.getClass().getName();
            if (ACTION_BAR.equals(name) || ZDS_ACTION_BAR.equals(name)) return bar;
            ViewParent parent = bar.getParent();
            bar = parent instanceof View ? (View) parent : null;
        }
        return null;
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

    // ==================== ZDS header ====================

    /**
     * The one rule for a ZDS header's foreground (back button, title, subtitle, trailing icons): the
     * on-header color on the accent header, stock white on any other background (chat theme gradient,
     * gray, postfeed), or {@link #STOCK} when the accent never darkens the header foreground (no
     * accent, light text on the accent, dark theme).
     */
    private static int headerForeground(View view) {
        State current = state();
        if (view == null || current == null || !current.darkOnHeader() || ZaloUi.isDarkMode(view.getContext())) return STOCK;
        if (modernChatHeader(view)) return STOCK;
        return isAccentHeader(current, view) ? current.onHeader : WHITE;
    }

    /**
     * The chat header is Modern UI's flat header, which sets its own foreground; neither the accent's
     * on-header colour nor the white of "any other background" belongs on it.
     */
    private static boolean modernChatHeader(View view) {
        try {
            return app.template.extension.zalo.modernui.ModernChatHeader.owns(view);
        } catch (LinkageError failure) {
            return false;
        }
    }

    /**
     * ChatView.Pb (after the subtitle color): applies the foreground to the whole ZdsActionBar, and
     * again once Pb returns, since Pb clears the subtitle chip background after the hook and trailing
     * buttons may be swapped meanwhile. Pb also forces white status bar icons before it picks the
     * background, so the status bar follows here, once the background is known.
     */
    public static void syncHeader(View bar) {
        try {
            if (bar == null || state() == null) return;
            applyHeader(bar);
            bar.post(() -> {
                applyHeader(bar);
                applyLightStatusBar(bar);
            });
        } catch (Throwable failure) {
            swallow("header sync failed", failure);
        }
    }

    /**
     * ZdsActionBar.setMiddleTitleTextColor / setMiddleSubTitleTextColor, before the color is stored:
     * {@link #headerTextColor}. When Zalo sets white, the bar's buttons follow once the caller has
     * finished styling it.
     */
    public static int zdsHeaderTextColor(View bar, int color) {
        try {
            if (isWhite(color) && headerForeground(bar) != STOCK) bar.post(() -> applyHeader(bar));
        } catch (Throwable failure) {
            swallow("header sync failed", failure);
        }
        return headerTextColor(bar, color);
    }

    /**
     * ChatViewActionBarButton.setIconDrawable/setIconResId: Zalo tints the icon white and only then adds
     * the button to the header, so the decision is posted until it is attached.
     */
    public static void tintChatHeaderButton(TextView button) {
        try {
            if (button == null || state() == null) return;
            button.post(() -> {
                try {
                    int foreground = headerForeground(button);
                    if (foreground != STOCK) tintIcon(button, foreground);
                } catch (Throwable failure) {
                    swallow("chat header button tint failed", failure);
                }
            });
        } catch (Throwable failure) {
            swallow("chat header button tint failed", failure);
        }
    }

    /**
     * ChatView's subtitle color setter (vc), used for the plain subtitle and after a typing/status
     * chip ends: the color Zalo is about to set, moved onto the header foreground.
     */
    public static int chatSubtitleColor(TextView subtitle, int color) {
        try {
            int foreground = headerForeground(subtitle);
            if (foreground == STOCK || isChip(subtitle)) return color;
            tintSubtitleIcon(subtitle, foreground);
            return foregroundText(color, foreground);
        } catch (Throwable failure) {
            swallow("chat subtitle color failed", failure);
            return color;
        }
    }

    /** a410's crossfade (350 ms) plus margin: by then the subtitle text and background have settled. */
    private static final long SUBTITLE_SETTLE_MS = 400;

    /**
     * ChatView's subtitle text (tc, e.g. a group's member count) and icon (uc, the disappearing
     * messages countdown) setters, which change the subtitle without vc. Called at their start; the
     * sync runs after them, and again once a410's animated text/background change has landed.
     */
    public static void syncChatSubtitle(TextView subtitle) {
        try {
            if (subtitle == null || state() == null) return;
            Runnable sync = () -> {
                try {
                    recolorSubtitle(subtitle, headerForeground(subtitle));
                } catch (Throwable failure) {
                    swallow("chat subtitle sync failed", failure);
                }
            };
            subtitle.post(sync);
            subtitle.postDelayed(sync, SUBTITLE_SETTLE_MS);
        } catch (Throwable failure) {
            swallow("chat subtitle sync failed", failure);
        }
    }

    private static void applyHeader(View bar) {
        try {
            int foreground = headerForeground(bar);
            if (foreground == STOCK) return;
            recolorText(middleText(bar, "actionbar_txtTitle"), foreground);
            recolorSubtitle(middleText(bar, "actionbar_txtSubTitle"), foreground);
            tintButtons(bar, foreground);
        } catch (Throwable failure) {
            swallow("header sync failed", failure);
        }
    }

    /** Subtitle text and its left icon (the white countdown vector), unless it is a chip. */
    private static void recolorSubtitle(TextView subtitle, int foreground) {
        if (subtitle == null || foreground == STOCK || isChip(subtitle)) return;
        recolorText(subtitle, foreground);
        tintSubtitleIcon(subtitle, foreground);
    }

    /**
     * A subtitle chip (typing, status, chat bot) draws its own background and keeps its colors. Zalo's
     * a410 subtitle setter also gives a plain subtitle a background: a transparent ColorDrawable(0),
     * crossfaded from the previous background with a TransitionDrawable whose last layer is the
     * background it settles on. So only a background that actually draws counts.
     */
    private static boolean isChip(TextView subtitle) {
        return subtitle != null && draws(subtitle.getBackground());
    }

    private static boolean draws(Drawable background) {
        if (background == null) return false;
        if (background instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) background;
            int count = layers.getNumberOfLayers();
            return count > 0 && draws(layers.getDrawable(count - 1));
        }
        if (background instanceof ColorDrawable) return (((ColorDrawable) background).getColor() >>> 24) != 0;
        return true;
    }

    private static void recolorText(TextView text, int foreground) {
        if (text == null) return;
        int color = text.getCurrentTextColor();
        int recolored = foregroundText(color, foreground);
        if (recolored != color) text.setTextColor(recolored);
    }

    /**
     * Header text color under {@code foreground}: Zalo's white (or text already following the
     * on-header color) takes the foreground, keeping its alpha. Other colors are Zalo's own states.
     */
    private static int foregroundText(int color, int foreground) {
        State current = state();
        if (current == null || foreground == STOCK) return color;
        if (!isWhite(color) && (color & 0xFFFFFF) != (current.onHeader & 0xFFFFFF)) return color;
        return AccentPalette.withAlpha(foreground, color >>> 24);
    }

    private static boolean isWhite(int color) {
        return (color & 0xFFFFFF) == (WHITE & 0xFFFFFF);
    }

    /** Subtitle icon (uc sets only ic_countdown_actionbar, a white vector); mutated, it is shared. */
    private static void tintSubtitleIcon(TextView subtitle, int foreground) {
        Drawable[] drawables = subtitle.getCompoundDrawables();
        if (drawables[0] == null) return;
        Drawable icon = drawables[0].mutate();
        icon.setTint(foreground);
        if (icon != drawables[0]) subtitle.setCompoundDrawables(icon, drawables[1], drawables[2], drawables[3]);
    }

    /** Ids of header views, resolved once by name. */
    private static final Map<String, Integer> VIEW_IDS = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * A header title/subtitle by view id: only views already in the bar (ZdsActionBar's getters
     * would create them).
     */
    private static TextView middleText(View bar, String idName) {
        int id = viewId(bar, idName);
        View view = id == 0 ? null : bar.findViewById(id);
        return view instanceof TextView ? (TextView) view : null;
    }

    private static int viewId(View view, String idName) {
        Integer id = VIEW_IDS.get(idName);
        if (id == null) {
            Context context = view.getContext();
            int found = context.getResources().getIdentifier(idName, "id", context.getPackageName());
            if (found == 0) found = context.getResources().getIdentifier(idName, "id", ORIGINAL_PACKAGE);
            id = found;
            VIEW_IDS.put(idName, id);
        }
        return id;
    }

    /**
     * The attached header buttons: ZDS buttons (back, stock trailing) and chat buttons. Walking the
     * views avoids the bar's lazy getters, which would create buttons the header does not show.
     */
    private static void tintButtons(View view, int foreground) throws ReflectiveOperationException {
        String name = view.getClass().getName();
        if (ZDS_BUTTON.equals(name)) {
            view.getClass().getMethod("setSupportiveIconTintColor", ColorStateList.class)
                .invoke(view, ColorStateList.valueOf(foreground));
        } else if (CHAT_HEADER_BUTTON.equals(name)) {
            tintIcon((TextView) view, foreground);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) tintButtons(group.getChildAt(index), foreground);
        }
    }

    /** Chat header button icon (left compound drawable); the red/green dots are drawn separately. */
    private static void tintIcon(TextView button, int foreground) {
        Drawable icon = button.getCompoundDrawables()[0];
        if (icon != null) icon.setTint(foreground);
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

    // ==================== chat info icons ====================

    /** Tint per downloaded icon bitmap; {@link #NO_TINT} when the icon is not a plain brand blue. */
    private static final java.util.Map<android.graphics.Bitmap, android.graphics.ColorFilter> infoIconTints =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static final android.graphics.ColorFilter NO_TINT = new android.graphics.ColorMatrixColorFilter(new float[20]);

    /**
     * Centered chat info rows (ChatRowMsgInfo, e.g. "Group call ended") draw an icon downloaded from
     * Zalo's server, so its brand blue is baked into the bitmap. A single-color blue icon is tinted
     * with that blue moved onto the accent (SRC_IN keeps its antialiased alpha); icons with any other
     * color, white or gray stay as they are. Called on every draw, so the verdict is cached.
     */
    public static void infoIcon(Drawable icon) {
        try {
            if (icon == null || state() == null) return;
            if (icon instanceof android.graphics.drawable.LayerDrawable) { // fade-in TransitionDrawable
                android.graphics.drawable.LayerDrawable layers = (android.graphics.drawable.LayerDrawable) icon;
                for (int i = 0; i < layers.getNumberOfLayers(); i++) tintInfoBitmap(layers.getDrawable(i));
            } else {
                tintInfoBitmap(icon);
            }
        } catch (Throwable failure) {
            swallow("info icon tint failed", failure);
        }
    }

    private static void tintInfoBitmap(Drawable drawable) {
        if (!(drawable instanceof android.graphics.drawable.BitmapDrawable)) return;
        android.graphics.Bitmap bitmap = ((android.graphics.drawable.BitmapDrawable) drawable).getBitmap();
        if (bitmap == null || bitmap.isRecycled()) return;
        android.graphics.ColorFilter filter = infoIconTints.get(bitmap);
        if (filter == null) {
            int blue = singleBrandColor(bitmap);
            State current = state();
            filter = blue == 0 || current == null ? NO_TINT
                : new android.graphics.PorterDuffColorFilter(current.remap(blue), android.graphics.PorterDuff.Mode.SRC_IN);
            infoIconTints.put(bitmap, filter);
        }
        if (filter != NO_TINT && drawable.getColorFilter() != filter) drawable.setColorFilter(filter);
    }

    /** The icon's color when every visible pixel is one brand blue (small ARGB icons only), else 0. */
    private static int singleBrandColor(android.graphics.Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width > 256 || height > 256) return 0;
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        int strongest = 0;
        for (int pixel : pixels) {
            if ((pixel >>> 24) > (strongest >>> 24)) strongest = pixel;
        }
        if ((strongest >>> 24) < 0x80) return 0;
        int color = strongest | 0xFF000000;
        if (zinstantTint(color) == color) return 0; // not a brand blue (or no accent)
        for (int pixel : pixels) {
            if ((pixel >>> 24) < 0x80) continue; // antialiased edges are premultiplied blends
            if (Math.abs(Color.red(pixel) - Color.red(color)) > 24 || Math.abs(Color.green(pixel) - Color.green(color)) > 24
                    || Math.abs(Color.blue(pixel) - Color.blue(color)) > 24) {
                return 0;
            }
        }
        return color;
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

    /** Dark status bar icons belong over a header that gets the dark on-header foreground. */
    private static boolean wantsLightStatusBar(View bar) {
        State current = state();
        return current != null && headerForeground(bar) == current.onHeader;
    }

    /**
     * In-app browser (ZaloWebView.g9): its accent paths request white status bar icons
     * ({@code Boolean.FALSE}); over a light accent header they become dark ({@code TRUE}).
     */
    public static Boolean lightStatusBarOnHeader(View bar, Boolean original) {
        try {
            return wantsLightStatusBar(bar) ? Boolean.TRUE : original;
        } catch (Throwable failure) {
            swallow("status bar request failed", failure);
            return original;
        }
    }

    /** The chat screen's one-shot status bar call (lcq.f(false) in Ub), redone for the accent header. */
    @TargetApi(30)
    private static void applyLightStatusBar(View bar) {
        try {
            if (!isSupported() || !wantsLightStatusBar(bar)) return;
            Window window = window(bar.getContext());
            WindowInsetsController controller = window == null ? null : window.getInsetsController();
            if (controller == null) return;
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
            controller.setSystemBarsAppearance(light, light);
        } catch (Throwable failure) {
            swallow("status bar update failed", failure);
        }
    }

    private static Window window(Context context) {
        for (int depth = 0; context != null && depth < 8; depth++) {
            if (context instanceof Activity) return ((Activity) context).getWindow();
            if (!(context instanceof ContextWrapper)) return null;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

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

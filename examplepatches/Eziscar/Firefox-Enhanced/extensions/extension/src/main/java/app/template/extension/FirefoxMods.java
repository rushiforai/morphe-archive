package app.template.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import android.content.Context;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.WeakHashMap;
import java.lang.ref.WeakReference;
import android.view.ViewTreeObserver;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.ColorFilter;
import android.graphics.drawable.Drawable;

public final class FirefoxMods {
    private static final String PREFS = "firefox_mods";
    private static final String SHAPE = "shape";
    private static final String GAP = "bottom_gap";
    private static final String STYLE = "style";
    private static final String WIDTH = "width";
    private static final String HEIGHT = "height";
    private static final String CORNERS = "corners";
    private static final String CORNER_STYLE = "corner_style";
    private static final String SCROLL = "scroll";
    private static final String SPACING = "spacing";
    private static final String PROGRESS = "progress";
    /** Loading line thickness, in tenths of a dp. */
    private static final String PROGRESS_WIDTH = "progress_width";

    private static final String[] SHAPES = {"Pill", "Rounded", "Soft square", "Off (normal Firefox bar)",
            "Search widget (pill and circle)"};
    private static final int[] CORNERS_DP = {40, 20, 10, 0, 40};
    private static final String[] STYLES = {"Solid", "Tinted (wallpaper color)"};

    /** The settings each bar was last drawn with. */
    private static final WeakHashMap<View, String> APPLIED = new WeakHashMap<>();

    /**
     * Called before Firefox downloads a site icon. A shortcut added by URL has no icon address
     * yet, so point Firefox at the site's own standard icon files.
     * Firefox's class names change every build, so members are found by their types.
     */
    public static Object icons(Object request, Class<?> resourceClass) {
        try {
            String url = null;
            List<?> resources = null;
            for (Field field : request.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getType() == String.class) url = (String) field.get(request);
                if (field.getType() == List.class) resources = (List<?>) field.get(request);
            }
            if (url == null || resources == null) return request;
            Uri uri = Uri.parse(url.contains("://") ? url : "https://" + url);
            String scheme = uri.getScheme();
            if (!("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    || uri.getEncodedAuthority() == null) return request;
            String site = scheme + "://" + uri.getEncodedAuthority();

            Constructor<?> create = null;
            for (Constructor<?> c : resourceClass.getDeclaredConstructors()) {
                if (c.getParameterTypes().length == 5) create = c;
            }
            if (create == null) return request;
            create.setAccessible(true);
            Class<?> types = create.getParameterTypes()[1];

            // GitHub's own icons are dark, which disappears on a dark tile.
            // This is GitHub's logo on a white square.
            boolean github = "github.com".equalsIgnoreCase(uri.getHost());
            boolean empty = resources.isEmpty();
            // Keep the site's icons, and also try the large one so small favicons aren't stretched.
            List<Object> found = new ArrayList<>();
            if (!github) found.addAll(resources);
            String[][] files = {
                    {"APPLE_TOUCH_ICON", "/apple-touch-icon.png"},
                    {"APPLE_TOUCH_ICON", "/apple-touch-icon-precomposed.png"},
                    {"FAVICON", "/favicon.ico"}};
            if (github) {
                files = new String[][] {
                        {"APPLE_TOUCH_ICON", "https://avatars.githubusercontent.com/u/9919?s=256"}};
            }
            for (String[] file : files) {
                // With icons already listed, favicon.ico adds nothing sharper.
                if (!github && !empty && file[0].equals("FAVICON")) continue;
                for (Field field : types.getDeclaredFields()) {
                    if (field.getType() != types || !Modifier.isStatic(field.getModifiers())) continue;
                    field.setAccessible(true);
                    Object type = field.get(null);
                    if (((Enum<?>) type).name().equals(file[0])) {
                        found.add(create.newInstance(github ? file[1] : site + file[1], type,
                                Collections.emptyList(), null, false));
                    }
                }
            }

            for (Method copy : request.getClass().getDeclaredMethods()) {
                Class<?>[] wanted = copy.getParameterTypes();
                if (Modifier.isStatic(copy.getModifiers()) && wanted.length == 2
                        && wanted[0] == request.getClass() && wanted[1] == List.class) {
                    copy.setAccessible(true);
                    return copy.invoke(null, request, found);
                }
            }
        } catch (Exception e) {
            Log.w("FirefoxMods", "Could not add site icons", e);
        }
        return request;
    }

    /** Called from HomeActivity.onCreate. */
    public static void install(final Activity activity) {
        // Set now, not in the post below, so it is on before Firefox first reads it.
        activity.getSharedPreferences("fenix_preferences", Activity.MODE_PRIVATE)
                .edit()
                .putBoolean("pref_key_enable_menu_customization_screen", true)
                .apply();
        // Post so that Firefox finishes setting up its window first.
        Backdrop.remember(activity);
        new Handler(Looper.getMainLooper()).post(() -> {
            // Firefox only shows this switch in Nightly, so turn the feature on here.
            activity.getSharedPreferences("fenix_preferences", Activity.MODE_PRIVATE)
                    .edit()
                    // No sponsored shortcuts: only sites should appear that you use or add.
                    .putBoolean("pref_key_enable_contile", false)
                    .apply();

            SharedPreferences mine = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
            // The glass style and transparency are gone.
            if (mine.getInt(STYLE, 0) > 1) mine.edit().remove(STYLE).apply();
            mine.edit().remove("transparency").apply();

            View root = activity.getWindow().getDecorView();
            watch(activity, root);
        });
    }

    /*
     * A theme change creates the activity again but can keep the same window, so listeners of
     * the old activity stay on it. Each window must only ever have one set, or every theme
     * change makes each frame slower and lets old colors fight the new ones.
     */
    private static final WeakHashMap<View, WeakReference<ViewTreeObserver.OnPreDrawListener>>
            DRAWING = new WeakHashMap<>();
    private static final WeakHashMap<View,
            WeakReference<ViewTreeObserver.OnWindowFocusChangeListener>> FOCUS = new WeakHashMap<>();

    private static void watch(Activity activity, View root) {
        ViewTreeObserver observer = root.getViewTreeObserver();
        WeakReference<ViewTreeObserver.OnPreDrawListener> draw = DRAWING.get(root);
        if (draw != null && draw.get() != null) observer.removeOnPreDrawListener(draw.get());
        WeakReference<ViewTreeObserver.OnWindowFocusChangeListener> focus = FOCUS.get(root);
        if (focus != null && focus.get() != null) {
            observer.removeOnWindowFocusChangeListener(focus.get());
        }
        // Redraw on focus changes, so the weather pill hides behind search and dialogs.
        ViewTreeObserver.OnWindowFocusChangeListener focused = has -> root.invalidate();
        ViewTreeObserver.OnPreDrawListener drawing = () -> {
            if (activity.isDestroyed()) return true;
            settingsShown = false;
            boolean moved = cards(activity, root);
            header(activity, root);
            Backdrop.window(activity, surfaceOf(activity));
            Weather.update(activity, root);
            style(activity, root);
            // Skip a frame with full-width rows, so they never visibly jump into place.
            return !moved;
        };
        observer.addOnWindowFocusChangeListener(focused);
        observer.addOnPreDrawListener(drawing);
        FOCUS.put(root, new WeakReference<>(focused));
        DRAWING.put(root, new WeakReference<>(drawing));
    }

    /** The first settings page's views, the only page that goes without descriptions. */
    private static final WeakHashMap<View, Boolean> MAIN_PAGES = new WeakHashMap<>();

    /** Called from SettingsFragment.onViewCreated. */
    public static void mainPage(View view) {
        MAIN_PAGES.put(view, true);
    }

    private static boolean onMainPage(View view) {
        for (View v = view; v != null;
                v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (MAIN_PAGES.containsKey(v)) return true;
        }
        return false;
    }

    private static final WeakHashMap<View, Integer> HEIGHTS = new WeakHashMap<>();
    private static final WeakHashMap<View, Wedges> WEDGES = new WeakHashMap<>();

    /** getIdentifier is slow and this runs on every frame, so each id is looked up once. */
    private static final java.util.HashMap<String, Integer> IDS = new java.util.HashMap<>();

    static View find(Activity activity, View root, String name) {
        Integer id = IDS.get(name);
        if (id == null) {
            id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
            IDS.put(name, id);
        }
        return id == 0 ? null : root.findViewById(id);
    }

    private static final WeakHashMap<View, Drawable> CARDS = new WeakHashMap<>();
    private static final WeakHashMap<View, String> CARD_STATE = new WeakHashMap<>();

    private static final WeakHashMap<View, int[]> PADDING = new WeakHashMap<>();

    private static boolean card(Activity activity, ViewGroup list) {
        boolean moved = false;
        boolean main = onMainPage(list);
        // Child order can differ from screen order while the list recycles rows.
        View[] rows = new View[list.getChildCount()];
        for (int i = 0; i < rows.length; i++) rows[i] = list.getChildAt(i);
        // Hidden rows (Sync Debug) get no card and no gap.
        rows = Arrays.stream(rows).filter(v -> v.getVisibility() == View.VISIBLE).toArray(View[]::new);
        Arrays.sort(rows, (a, b) -> Integer.compare(a.getTop(), b.getTop()));

        float dp = activity.getResources().getDisplayMetrics().density;
        int level = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE).getInt(SPACING, 1);
        boolean night = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int color = Cards.color(activity);
        // Light mode: white cards on a tinted page, like the homepage menu.

        for (int i = 0; i < rows.length; i++) {
            View row = rows[i];
            // Before the check below, so that no row of the first page keeps its description.
            // Radio rows are left to radio().
            if (main && find(activity, row, "radio_button") == null
                    && hide(row.findViewById(android.R.id.summary))) {
                moved = true;
            }
            // Section headings are the only rows that can't be tapped. Disabled rows still can.
            if (!row.isClickable() || !(row.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
                continue;
            }
            moved |= radio(activity, row);
            rename(activity, row);
            // At the edge of the screen the neighbour may exist but not be attached yet.
            boolean first = i == 0 ? !list.canScrollVertically(-1) : !rows[i - 1].isClickable();
            boolean last = i == rows.length - 1 ? !list.canScrollVertically(1)
                    : !rows[i + 1].isClickable();
            float big = 16 * dp, small = 4 * dp;
            float t = first ? big : small, b = last ? big : small;
            float[] radii = {t, t, t, t, b, b, b, b};
            // Inset the card inside the row. The row itself never moves, so nothing slides.
            int side = (int) (12 * dp), gap = (int) (2 * dp);
            String wanted = t + "," + b + "," + color + "," + level;
            Drawable old = CARDS.get(row);
            if (old != null && row.getBackground() == old) {
                // Only repaint the existing card. A new background would force a new layout.
                if (!wanted.equals(CARD_STATE.get(row))) {
                    GradientDrawable card = CARD_SHAPES.get(row);
                    card.setColor(color);
                    card.setCornerRadii(radii);
                    space(row, PADDING.get(row), level, side, gap, dp);
                    CARD_STATE.put(row, wanted);
                }
                continue;
            }
            int[] pad = PADDING.get(row);
            if (pad == null) {
                pad = new int[] {row.getPaddingLeft(), row.getPaddingTop(),
                        row.getPaddingRight(), row.getPaddingBottom()};
                PADDING.put(row, pad);
                // Fixed-height rows clip two-line titles, so let them grow.
                ViewGroup.LayoutParams size = row.getLayoutParams();
                if (size.height > 0) {
                    row.setMinimumHeight(size.height);
                    size.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    row.setLayoutParams(size);
                }
            }
            GradientDrawable card = new GradientDrawable();
            card.setColor(color);
            card.setCornerRadii(radii);
            InsetDrawable background = new InsetDrawable(new RippleDrawable(
                    ColorStateList.valueOf(0x33888888), card, null), side, 0, side, gap);
            row.setBackground(background);
            space(row, pad, level, side, gap, dp);
            CARD_STATE.put(row, wanted);
            CARD_SHAPES.put(row, card);
            CARDS.put(row, background);
            moved = true;
        }
        // Skip frames only while the screen is opening, never later while scrolling. The window
        // starts with the first real row: an empty list must not use it up.
        if (rows.length == 0) return false;
        Long opened = STYLED.get(list);
        long now = android.os.SystemClock.uptimeMillis();
        if (opened == null) STYLED.put(list, opened = now);
        return moved && now - opened < OPENING_MS;
    }

    /** Opening screen choices have their own group in Firefox, which our fourth one isn't in. */
    /** True if another row of this list has one of Firefox's other opening screen titles. */
    private static boolean openingScreen(Activity activity, View row) {
        if (!(row.getParent() instanceof ViewGroup)) return false;
        ViewGroup list = (ViewGroup) row.getParent();
        String last = text(activity, "opening_screen_last_tab");
        String later = text(activity, "opening_screen_after_four_hours_of_inactivity");
        for (int i = 0; i < list.getChildCount(); i++) {
            View title = find(activity, list.getChildAt(i), "title");
            if (!(title instanceof TextView)) continue;
            String shown = ((TextView) title).getText().toString();
            if (shown.equals(last) || shown.equals(later) || shown.equals(FreshStart.TITLE)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hide(View view) {
        if (view == null || view.getVisibility() == View.GONE) return false;
        view.setVisibility(View.GONE);
        return true;
    }

    private static View summary(Activity activity, View row) {
        View found = find(activity, row, "widget_summary");
        if (found == null) found = find(activity, row, "summary");
        return found != null ? found : row.findViewById(android.R.id.summary);
    }

    /** A line under each opening screen choice saying what it does. True if it changed. */
    private static boolean describe(Activity activity, View row, String key) {
        View summary = summary(activity, row);
        if (!(summary instanceof TextView)) return false;
        String text = key.equals(FreshStart.KEY) ? "Close old tabs and start with a new one"
                : key.endsWith("_always") ? "Always open your homepage"
                : key.endsWith("_never") ? "Continue where you left off"
                : "Homepage after four hours away";
        boolean changed = false;
        if (summary.getVisibility() != View.VISIBLE) {
            summary.setVisibility(View.VISIBLE);
            changed = true;
        }
        if (!text.contentEquals(((TextView) summary).getText())) {
            ((TextView) summary).setText(text);
            changed = true;
        }
        return changed;
    }

    private static boolean radio(Activity activity, View row) {
        View button = find(activity, row, "radio_button");
        View title = find(activity, row, "title");
        if (!(button instanceof RadioButton) || !(title instanceof TextView)) return false;
        CharSequence shown = ((TextView) title).getText();
        String[][] choices = {
                {"opening_screen_homepage", "pref_key_start_on_home_always"},
                {"opening_screen_last_tab", "pref_key_start_on_home_never"},
                {"opening_screen_after_four_hours_of_inactivity",
                        "pref_key_start_on_home_after_four_hours"}};
        String key = FreshStart.TITLE.contentEquals(shown) ? FreshStart.KEY : null;
        for (String[] choice : choices) {
            String name = text(activity, choice[0]);
            if (name != null && name.contentEquals(shown)) key = choice[1];
        }
        // The toolbar shortcut list also has a "Homepage" choice. Leave that one alone.
        if (key == null || (key.equals("pref_key_start_on_home_always")
                && !openingScreen(activity, row))) {
            return false;
        }
        SharedPreferences prefs =
                activity.getSharedPreferences("fenix_preferences", Activity.MODE_PRIVATE);
        boolean changed = describe(activity, row, key);
        if (!prefs.contains(key)) return changed;
        boolean wanted = prefs.getBoolean(key, false);
        if (((RadioButton) button).isChecked() != wanted) ((RadioButton) button).setChecked(wanted);
        return changed;
    }

    /**
     * Values are what gets saved: compact, normal, comfortable, spacious, cozy.
     * Cozy is last so that already saved choices keep their meaning.
     */
    private static final int[] SPACING_DP = {-6, 0, 4, 9, -3};
    /** Per row: its own minimum height, then the top and bottom padding of each child. */
    private static final WeakHashMap<View, int[]> SIZES = new WeakHashMap<>();

    private static void space(View row, int[] pad, int level, int side, int gap, float dp) {
        int extra = (int) (SPACING_DP[level] * dp);
        int more = Math.max(0, extra), less = Math.min(0, extra);
        row.setPadding(pad[0] + side, pad[1] + more, pad[2] + side, pad[3] + gap + more);
        if (!(row instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) row;
        int[] own = SIZES.get(row);
        if (own == null || own.length != 1 + 2 * group.getChildCount()) {
            own = new int[1 + 2 * group.getChildCount()];
            own[0] = row.getMinimumHeight();
            for (int i = 0; i < group.getChildCount(); i++) {
                own[1 + 2 * i] = group.getChildAt(i).getPaddingTop();
                own[2 + 2 * i] = group.getChildAt(i).getPaddingBottom();
            }
            SIZES.put(row, own);
        }
        // Compact takes space from inside the row, keeping it big enough to tap.
        if (own[0] > 0) {
            row.setMinimumHeight(Math.max(Math.min(own[0], (int) (44 * dp)), own[0] + 2 * less));
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            int top = own[1 + 2 * i], bottom = own[2 + 2 * i], least = (int) (4 * dp);
            child.setPadding(child.getPaddingLeft(), Math.max(Math.min(top, least), top + less),
                    child.getPaddingRight(), Math.max(Math.min(bottom, least), bottom + less));
        }
    }

    /** Gives the "More" rows of Advanced and About their own names and icons. */
    private static void rename(Activity activity, View row) {
        View title = row.findViewById(android.R.id.title);
        View summary = row.findViewById(android.R.id.summary);
        if (!(title instanceof TextView) || !(summary instanceof TextView)) return;
        String more = text(activity, "expand_button_title");
        if (more == null || !more.contentEquals(((TextView) title).getText())) return;
        matchFont(more, row, (TextView) title);
        // The row's (invisible) summary lists what is hidden behind it.
        String hidden = ((TextView) summary).getText().toString();
        String name, picture;
        if (lists(activity, hidden, "preferences_debug_settings", "preferences_nimbus_experiments")) {
            name = "Developer settings";
            picture = "fxmods_ic_developer";
        } else if (lists(activity, hidden, "preferences_open_links_in_apps",
                "preferences_remote_debugging", "preferences_enable_gecko_logs",
                "preferences_local_network_access", "preferences_link_sharing")) {
            name = "Advanced";
            picture = "fxmods_ic_advanced";
        } else {
            return;
        }
        ((TextView) title).setText(name);
        View icon = row.findViewById(android.R.id.icon);
        int drawable = activity.getResources()
                .getIdentifier(picture, "drawable", activity.getPackageName());
        if (icon instanceof ImageView && drawable != 0) ((ImageView) icon).setImageResource(drawable);
    }

    /** The "More" rows come out smaller, so copy the font of an ordinary row. */
    private static void matchFont(String more, View row, TextView title) {
        if (!(row.getParent() instanceof ViewGroup)) return;
        ViewGroup list = (ViewGroup) row.getParent();
        for (int i = 0; i < list.getChildCount(); i++) {
            View other = list.getChildAt(i);
            if (other == row || !other.isClickable()) continue;
            View found = other.findViewById(android.R.id.title);
            if (!(found instanceof TextView)) continue;
            TextView usual = (TextView) found;
            String name = usual.getText().toString();
            if (name.equals(more) || name.equals("Advanced")
                    || name.equals("Developer settings")) continue;
            title.setTextSize(TypedValue.COMPLEX_UNIT_PX, usual.getTextSize());
            title.setTypeface(usual.getTypeface());
            return;
        }
    }

    private static boolean lists(Activity activity, String hidden, String... names) {
        for (String name : names) {
            String title = text(activity, name);
            if (title != null && hidden.contains(title)) return true;
        }
        return false;
    }

    private static String text(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "string", activity.getPackageName());
        return id == 0 ? null : activity.getString(id);
    }

    private static final WeakHashMap<View, GradientDrawable> CARD_SHAPES = new WeakHashMap<>();
    /** When each settings list first had rows. */
    private static final WeakHashMap<View, Long> STYLED = new WeakHashMap<>();
    private static final long OPENING_MS = 250;

    /** Keeps the last row clear of the navigation bar or gesture area, on any display. */
    private static void clearBottom(Activity activity, ViewGroup list) {
        View root = list.getRootView();
        WindowInsets insets = root.getRootWindowInsets();
        if (insets == null) return;
        int[] at = new int[2];
        list.getLocationInWindow(at);
        int covered = at[1] + list.getHeight() - (root.getHeight() - insets.getStableInsetBottom());
        int space = Math.max(0, covered)
                + (int) (24 * activity.getResources().getDisplayMetrics().density);
        if (list.getPaddingBottom() != space) {
            list.setClipToPadding(false);
            list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), space);
        }
    }

    private static boolean settingsShown;
    private static final WeakHashMap<View, Drawable> HEADERS = new WeakHashMap<>();

    private static boolean night(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** The browser's background: black in the darkest theme, else its surface color. */
    static int surfaceOf(Context context) {
        boolean oled = night(context) && context
                .getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE)
                .getBoolean("pref_key_oled_theme", false);
        return oled ? 0xFF000000 : surface(context);
    }

    private static boolean painted(View view, int color) {
        return view.getBackground() instanceof ColorDrawable
                && ((ColorDrawable) view.getBackground()).getColor() == color;
    }

    /** Colors the top bar like the page below it: settings, the menu editor, app icons. */
    private static void header(Activity activity, View root) {
        View bar = find(activity, root, "navigationToolbar");
        if (bar == null) return;
        if (settingsShown || !Backdrop.secret(activity)) {
            if (!HEADERS.containsKey(bar)) HEADERS.put(bar, bar.getBackground());
            int color = surfaceOf(activity);
            if (!painted(bar, color)) bar.setBackgroundColor(color);
        } else if (HEADERS.containsKey(bar)) {
            bar.setBackground(HEADERS.remove(bar));
        }
    }

    /** Returns true if rows moved, so that frame must not be shown. */
    private static boolean cards(Activity activity, View view) {
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        if (group.getId() == android.R.id.list_container) {
            View list = find(activity, group, "recycler_view");
            if (!(list instanceof ViewGroup)) return false;
            settingsShown = true;
            int color = surfaceOf(activity);
            if (!painted(group, color)) group.setBackgroundColor(color);
            clearBottom(activity, (ViewGroup) list);
            return card(activity, (ViewGroup) list);
        }
        boolean moved = false;
        for (int i = 0; i < group.getChildCount(); i++) moved |= cards(activity, group.getChildAt(i));
        return moved;
    }

    private static final WeakHashMap<View, Boolean> HIDDEN = new WeakHashMap<>();

    /** Without this, an empty navigation bar rides up on top of the keyboard. */
    private static boolean hideForKeyboard(Activity activity, View root, View bar) {
        // Never hide a bar that holds the address box, or typing would be impossible.
        boolean hide = (Weather.typing(root) || ShareRow.editing(activity, root))
                && find(activity, bar, "composable_toolbar") == null;
        if (hide) {
            if (bar.getVisibility() == View.VISIBLE) {
                HIDDEN.put(bar, true);
                bar.setVisibility(View.GONE);
            }
        } else if (HIDDEN.remove(bar) != null) {
            bar.setVisibility(View.VISIBLE);
        }
        return hide;
    }

    /** Page view to the bottom margin Firefox gave it. */
    private static final WeakHashMap<View, Integer> BOTTOMS = new WeakHashMap<>();

    private static void under(Activity activity, View root, boolean floating, int gap) {
        View page = find(activity, root, "swipeRefresh");
        if (page == null || !(page.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) page.getLayoutParams();
        if (floating && margins.bottomMargin > 0 && !Weather.typing(root)) {
            int bar = margins.bottomMargin;
            BOTTOMS.put(page, bar);
            margins.bottomMargin = 0;
            page.setLayoutParams(margins);
            // Tells the website how much is covered, so its own bottom bar stays above ours.
            covered(page, bar + gap);
        } else if (!floating && BOTTOMS.containsKey(page)) {
            margins.bottomMargin = BOTTOMS.remove(page);
            page.setLayoutParams(margins);
            covered(page, 0);
        }
    }

    private static void covered(View view, int height) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals("org.mozilla.geckoview.GeckoView")) continue;
            try {
                type.getMethod("setDynamicToolbarMaxHeight", int.class).invoke(view, height);
            } catch (Exception e) {
                Log.w("FirefoxMods", "Could not tell the page about the bar", e);
            }
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) covered(group.getChildAt(i), height);
    }

    private static void style(Activity activity, View root) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
        corners(activity, root, prefs);

        ShareRow.update(activity, root);

        View bar = find(activity, root, "navigation_bar");
        if (bar == null || !(bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        if (hideForKeyboard(activity, root, bar)) return;
        if (bar.getWidth() == 0 || bar.getHeight() == 0 || !(bar.getParent() instanceof View)) return;
        if (!HEIGHTS.containsKey(bar)) HEIGHTS.put(bar, bar.getHeight());

        // Fade out with Firefox's scroll animation, so no edge or gap strip stays on screen.
        float gone = hidden(bar);
        bar.setAlpha(1f - gone);
        float dp = activity.getResources().getDisplayMetrics().density;
        WindowInsets insets = root.getRootWindowInsets();
        if (insets != null) {
            int[] at = new int[2];
            ((View) bar.getParent()).getLocationInWindow(at);
            // Work from where the bar rests: lifting it against Firefox's scrolling would keep
            // the see-through bar on screen, over the website's own bar.
            float parents = 0;
            for (View v = (View) bar.getParent(); v != null;
                    v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                parents += v.getTranslationY();
            }
            int rest = at[1] - Math.round(parents) + baseTop(bar);
            int limit = root.getHeight() - insets.getStableInsetBottom()
                    - (int) (prefs.getInt(GAP, 8) * dp);
            int lift = prefs.getInt(SHAPE, 0) == 3 ? 0
                    : Math.max(Math.min(0, limit - (rest + bar.getHeight())), (int) (-64 * dp));
            // Once scrolled away, the bar must be fully below the screen.
            float moved = parents + bar.getTranslationY();
            int push = moved > 0 ? Math.max(0, root.getHeight() - Math.round(rest + moved)) : 0;
            shift(bar, Math.round(lift * (1f - gone) + push * gone));
        }

        int shape = prefs.getInt(SHAPE, 0);
        int width = prefs.getInt(WIDTH, 92);
        int extra = prefs.getInt(HEIGHT, 0);
        int gap = prefs.getInt(GAP, 8);
        int look = prefs.getInt(STYLE, 0);
        int parent = ((View) bar.getParent()).getWidth();


        boolean floating = CORNERS_DP[shape] > 0;
        // Firefox's containers are only as big as its own bar, and cut off the moved one.
        // This runs every frame, because Firefox can turn the cutting back on.
        for (View v = bar; floating && v.getParent() instanceof ViewGroup; v = (View) v.getParent()) {
            ViewGroup holder = (ViewGroup) v.getParent();
            if (holder.getClipChildren()) holder.setClipChildren(false);
            if (holder.getClipToPadding()) holder.setClipToPadding(false);
        }

        under(activity, root, floating, (int) (gap * activity.getResources()
                .getDisplayMetrics().density));

        String wanted = shape + "," + width + "," + extra + "," + gap + "," + look + "," + parent + "," + night(activity);
        if (wanted.equals(APPLIED.get(bar))) return;
        APPLIED.put(bar, wanted);

        float density = activity.getResources().getDisplayMetrics().density;
        final float radius = CORNERS_DP[shape] * density;
        bar.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        bar.setClipToOutline(floating);
        bar.setElevation(floating ? 6 * density : 0);
        boolean widget = shape == 4 && find(activity, bar, "composable_toolbar") == null;
        bar.setForeground(widget ? SearchWidget.foreground(bar)
                : floating ? overlay(activity, look, radius) : null);

        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        margins.leftMargin = margins.rightMargin = floating ? parent * (100 - width) / 200 : 0;
        margins.bottomMargin = floating ? (int) (gap * density) : 0;
        int change = (int) (extra * density);
        // A floating bar keeps its full height, even where Firefox's container is smaller.
        margins.height = !floating && change == 0
                ? ViewGroup.LayoutParams.WRAP_CONTENT : HEIGHTS.get(bar) + change;
        // Keep the buttons in the middle of a taller bar. A shorter bar centers them itself, and
        // moving its contents up would leave an empty strip that cuts off the rounded bottom.
        if (bar instanceof ViewGroup && ((ViewGroup) bar).getChildCount() > 0) {
            ((ViewGroup) bar).getChildAt(0).setTranslationY(Math.max(0, change) / 2f);
        }
        // Fill the strip that a taller bar's moved contents leave at the top.
        if (change > 0) bar.setBackgroundColor(surface(activity));
        else if (bar.getBackground() instanceof ColorDrawable) bar.setBackground(null);
        bar.setLayoutParams(margins);
    }

    /** How far Firefox has scrolled a toolbar away: 0 is fully shown, 1 is gone. */
    private static float hidden(View bar) {
        float moved = 0;
        for (View v = bar; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            moved += v.getTranslationY();
        }
        return bar.getHeight() == 0 ? 0 : Math.min(1f, Math.abs(moved) / bar.getHeight());
    }

    /** A color of the accent palette, so our drawings match Firefox's menus. */
    static int themed(Context context, int id, int fallback) {
        if (Build.VERSION.SDK_INT < 31) return fallback;
        try {
            if (!(Boolean) Class.forName("app.fxaccent.FxColors").getMethod("enabled").invoke(null)) {
                return fallback;
            }
            int color = (Integer) Class.forName("app.fxaccent.FxPalette")
                    .getMethod("color", int.class).invoke(null, id);
            return color != 0 ? color : context.getColor(id);
        } catch (Exception e) {
            return fallback;
        }
    }

    private static int surfaceId;

    /**
     * The color Firefox's own menu, menu editor and app icon screen are drawn on. Read from
     * Firefox's resources, so it follows Material You, a picked palette and the plain theme.
     */
    static int surface(Context context) {
        if (surfaceId == 0) {
            surfaceId = context.getResources()
                    .getIdentifier("fx_mobile_surface", "color", context.getPackageName());
        }
        if (surfaceId != 0) return context.getColor(surfaceId);
        boolean night = night(context);
        int id = Build.VERSION.SDK_INT >= 36 ? (night ? 0x0106009b : 0x01060070)
                : (night ? 0x01060028 : 0x0106001f);
        return themed(context, id, night ? 0xFF1D1B1F : 0xFFF7F6FB);
    }

    /** Per view: {top we left it at, pixels we moved it}. */
    private static final WeakHashMap<View, int[]> SHIFTS = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> MARGINS = new WeakHashMap<>();

    /** Where Firefox's layout put the view, without our movement. */
    private static int baseTop(View v) {
        int[] s = SHIFTS.get(v);
        return s != null && v.getTop() == s[0] ? v.getTop() - s[1] : v.getTop();
    }

    /** Moves a view without touching its translation, which Firefox's scrolling owns. */
    private static void shift(View v, int wanted) {
        int moved = v.getTop() - baseTop(v);
        if (wanted != moved) v.offsetTopAndBottom(wanted - moved);
        SHIFTS.put(v, new int[] {v.getTop(), wanted});
    }

    /** Lets the web page reach under the status bar once the address bar is gone. */
    private static void page(Activity activity, View root, boolean extend, float away) {
        View page = find(activity, root, "swipeRefresh");
        View holder = find(activity, root, "browserLayout");
        if (page == null || holder == null
                || !(page.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        int[] place = new int[2];
        holder.getLocationInWindow(place);
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) page.getLayoutParams();
        if (!MARGINS.containsKey(page)) MARGINS.put(page, margins.topMargin);
        int inset = extend ? Math.max(0, place[1]) : 0;
        int wanted = MARGINS.get(page) - inset;
        if (margins.topMargin != wanted) {
            margins.topMargin = wanted;
            page.setLayoutParams(margins);
            for (View v = holder; v instanceof ViewGroup;
                    v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                ((ViewGroup) v).setClipChildren(false);
                ((ViewGroup) v).setClipToPadding(false);
            }
        }
        if (extend) shift(page, Math.round(inset * (1f - away)));
    }

    /** The address bar: its corners, and what happens to it while scrolling. */
    private static void corners(Activity activity, View root, SharedPreferences prefs) {
        Wedges wedges = WEDGES.get(root);
        if (wedges == null) {
            wedges = new Wedges();
            WEDGES.put(root, wedges);
            ((ViewGroup) root).getOverlay().add(wedges);
        }
        View bar = find(activity, root, "composable_toolbar");
        if (bar == null || !bar.isShown() || bar.getHeight() == 0) {
            LoadingBar.active = false;
            page(activity, root, false, 0);
            wedges.update(0, 0, 0, 0, false, 0, 0);
            return;
        }
        float radius = prefs.getInt(CORNERS, 24) * activity.getResources().getDisplayMetrics().density;
        boolean curved = prefs.getInt(CORNER_STYLE, 1) == 1;
        int mode = prefs.getInt(SCROLL, 2);
        int[] place = new int[2];
        bar.getLocationInWindow(place);
        boolean top = place[1] < root.getHeight() / 2;
        float away = hidden(bar);

        // 0: keep the address bar where it is, and the page below it.
        boolean keep = top && mode == 0;
        shift(bar, keep ? -Math.round(bar.getTranslationY()) : 0);
        View web = find(activity, root, "swipeRefresh");
        if (web != null && mode != 1) shift(web, keep ? Math.round(bar.getHeight() * away) : 0);
        if (keep) away = 0;

        // 1: nothing left of the address bar, and the page fills the status bar area.
        bar.setAlpha(top && mode == 1 ? 1f - away : 1f);
        page(activity, root, top && mode == 1, away);

        // 2: a solid status bar with curved corners stays.
        bar.getLocationInWindow(place);
        float edge = top ? place[1] + bar.getHeight() : place[1];
        float round = curved ? radius : 0;
        float fill = 0;
        if (top && mode == 1) round *= 1f - away;
        if (top && mode == 2) {
            View holder = find(activity, root, "browserLayout");
            int[] start = new int[2];
            if (holder != null) holder.getLocationInWindow(start);
            edge = Math.max(edge, start[1]);
            if (away > 0) fill = start[1];
            if (!curved) round = radius * away;
        }
        LoadingBar.active = true;
        LoadingBar.style = prefs.getInt(PROGRESS, 0);
        LoadingBar.thickness = prefs.getInt(PROGRESS_WIDTH, LoadingBar.style == 0 ? 30 : 20) / 10f;
        if (LoadingBar.style >= 2 && LoadingBar.value > 0) {
            RectF box = SearchWidget.addressBox(bar, LoadingBar.load);
            box.offset(place[0], place[1]);
            LoadingBar.box.set(box);
        }
        LoadingBar.redraw = wedges::invalidateSelf;
        wedges.accent = Reflect.system(activity,
                Reflect.night(activity) ? "system_accent1_200" : "system_accent1_600", 0xFF7B61FF);
        wedges.update(place[0], edge, bar.getWidth(), round, top, surface(activity), fill);
    }

    /** Two small corner pieces drawn just past the address bar. */
    private static final class Wedges extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private String last = "";
        private float x, y, w, r, fill;
        private boolean top;
        int accent;

        void update(float x, float y, float w, float r, boolean top, int color, float fill) {
            String next = x + "," + y + "," + w + "," + r + "," + top + "," + color + "," + fill
                    + "," + LoadingBar.value + "," + LoadingBar.style + "," + LoadingBar.box + "," + LoadingBar.active + "," + LoadingBar.thickness;
            if (next.equals(last)) return;
            last = next;
            this.x = x;
            this.y = y;
            this.w = w;
            this.r = r;
            this.top = top;
            this.fill = fill;
            paint.setColor(color);
            setBounds(0, 0, 10000, 10000);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            if (fill > 0) canvas.drawRect(x, 0, x + w, fill, paint);
            // Firefox leaves a grey line on this edge; paint over it in the bar's color.
            float line = 2 * android.content.res.Resources.getSystem().getDisplayMetrics().density;
            // Overlap both sides of the edge, so no seam shows between bar and corners.
            float over = r > 0 ? line / 2 : 0;
            if (w > 0 && (top || r > 0)) canvas.drawRect(x, y - line, x + w, y + (top ? over : line), paint);
            // The straight line goes first, so the corners cut its ends.
            if (LoadingBar.style == 0) LoadingBar.draw(canvas, x, y, w, r, top, accent);
            if (r > 0) draw(canvas, paint, x, top ? y + over : y - over, w, r, top);
            if (LoadingBar.style != 0) LoadingBar.draw(canvas, x, y, w, r, top, accent);
        }

        static void draw(Canvas canvas, Paint paint, float x, float y, float w, float r, boolean top) {
            float a = top ? y : y - 2 * r;
            Path path = new Path();
            path.moveTo(x, y);
            path.lineTo(x + r, y);
            path.arcTo(new RectF(x, a, x + 2 * r, a + 2 * r), top ? 270 : 90, top ? -90 : 90);
            path.close();
            path.moveTo(x + w, y);
            path.lineTo(x + w - r, y);
            path.arcTo(new RectF(x + w - 2 * r, a, x + w, a + 2 * r), top ? 270 : 90, top ? 90 : -90);
            path.close();
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** A small drawing of the browser that follows the current settings. */
    private static final class Preview extends View {
        private final SharedPreferences prefs;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Preview(Context context, SharedPreferences prefs) {
            super(context);
            this.prefs = prefs;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float dp = getResources().getDisplayMetrics().density;
            float w = getWidth(), h = getHeight();
            paint.setColor(0xFF6F8FB0);
            canvas.drawRect(0, 0, w, h, paint);

            // Address bar.
            float top = 40 * dp;
            float r = prefs.getInt(CORNERS, 24) * dp;
            int base = surface(getContext());
            int accent = Build.VERSION.SDK_INT >= 31
                    ? themed(getContext(), android.R.color.system_accent1_300, 0xFF8AB4F8) : 0xFF8AB4F8;
            int design = prefs.getInt(CORNER_STYLE, 1);
            paint.setColor(base);
            canvas.drawRect(0, 0, w, top, paint);
            int line = Reflect.system(getContext(), Reflect.night(getContext())
                    ? "system_accent1_200" : "system_accent1_600", 0xFF7B61FF);
            int progress = prefs.getInt(PROGRESS, 0);
            float thick = prefs.getInt(PROGRESS_WIDTH, progress == 0 ? 30 : 20) / 10f;
            if (progress == 0) {
                float side = design == 1 ? r : 0;
                LoadingBar.line(canvas, side, top, w - 2 * side, 0, false, line, -thick, thick, 60);
            }
            if (design == 1) {
                paint.setColor(base);
                Wedges.draw(canvas, paint, 0, top, w, r, true);
            }
            if (progress == 1) {
                LoadingBar.line(canvas, 0, top, w, design == 1 ? r : 0, true, line, 0, thick, 60);
            }
            paint.setColor((accent & 0x00FFFFFF) | 0x40000000);
            RectF box = new RectF(24 * dp, 7 * dp, w - 24 * dp, top - 5 * dp);
            canvas.drawRoundRect(box, 14 * dp, 14 * dp, paint);
            if (progress == 2) LoadingBar.around(canvas, box, line, thick, 60);
            if (progress == 3) LoadingBar.inside(canvas, box, line, thick, 60);

            // Navigation bar.
            int shape = prefs.getInt(SHAPE, 0);
            boolean floating = CORNERS_DP[shape] > 0;
            float side = floating ? w * (100 - prefs.getInt(WIDTH, 92)) / 200 : 0;
            float bottom = h - (floating ? prefs.getInt(GAP, 8) * dp : 0);
            float height = (48 + prefs.getInt(HEIGHT, 0)) * dp;
            float round = Math.min(CORNERS_DP[shape] * dp, height / 2);
            RectF bar = new RectF(side, bottom - height, w - side, bottom);
            paint.setColor(surface(getContext()));
            canvas.drawRoundRect(bar, round, round, paint);
            int look = prefs.getInt(STYLE, 0);
            if (floating && look > 0) {
                paint.setColor(look == 1 ? 0x228AB4F8 : 0x24FFFFFF);
                canvas.drawRoundRect(bar, round, round, paint);
            }
            if (shape == 4) SearchWidget.frame(canvas, getContext(), bar,
                    bar.left + bar.width() * 0.9f);
            paint.setColor(night(getContext()) ? 0xFFFFFFFF : 0xFF1D1B20);
            paint.setTextSize(18 * dp);
            paint.setTextAlign(Paint.Align.CENTER);
            String[] icons = {"\u2039", "\u203A", "+", "\u25A2", "\u22EE"};
            for (int i = 0; i < icons.length; i++) {
                canvas.drawText(icons[i], bar.left + bar.width() * (i + 0.5f) / icons.length,
                        bar.centerY() + 6 * dp, paint);
            }
        }
    }

    /** A see-through layer drawn over the bar. */
    private static GradientDrawable overlay(Activity activity, int look, float radius) {
        if (look == 0) return null;
        GradientDrawable layer = new GradientDrawable();
        layer.setCornerRadius(radius);
        if (look == 2) {
            // A light reflection from the top. This is not a real blur.
            layer.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            layer.setColors(new int[] {0x38FFFFFF, 0x0AFFFFFF, 0x1AFFFFFF});
        } else {
            int color = Build.VERSION.SDK_INT >= 31
                    ? activity.getColor(android.R.color.system_accent1_300)
                    : 0x808080;
            layer.setColor((color & 0x00FFFFFF) | 0x22000000);
        }
        return layer;
    }

    /** Shows one option as a dialog over Firefox's settings, or picks a wallpaper. */
    public static final class OptionActivity extends Activity {
        private static final int PICK = 1;

        @Override
        protected void onCreate(Bundle state) {
            super.onCreate(state);
            String option = getIntent().getAction();
            if (option == null) {
                finish();
            } else if (option.equals("custom_wallpaper")) {
                if (state == null) pick();
            } else if (option.equals("wallpaper")) {
                // After a rotation, the picker is still open and will return here.
                if (state == null || !state.getBoolean("picking")) sheet();
            } else if (option.equals("weather_pill")) {
                if (state == null) Weather.options(this);
                else finish();
            } else if (option.equals("weather_city")) {
                if (state == null) Weather.choose(this);
                else finish();
            } else {
                edit(option);
            }
        }

        private boolean picking;

        @Override
        protected void onSaveInstanceState(Bundle state) {
            super.onSaveInstanceState(state);
            state.putBoolean("picking", picking);
        }

        private void pick() {
            picking = true;
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, PICK);
        }

        /** The folder of the wallpaper selected in Firefox, or null if it has no picture. */
        private File selected() {
            String current = getSharedPreferences("fenix_preferences", MODE_PRIVATE)
                    .getString("pref_key_current_wallpaper", "");
            File folder = new File(new File(getFilesDir(), "wallpapers"), current);
            return current.isEmpty() || !folder.isDirectory() ? null : folder;
        }

        /** A bottom sheet, like the ones in Google's apps. */
        private void sheet() {
            boolean night = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            float dp = getResources().getDisplayMetrics().density;
            int text = night ? 0xFFE6E1E5 : 0xFF1D1B20;
            Dialog dialog = new Dialog(this, night
                    ? android.R.style.Theme_DeviceDefault_Dialog
                    : android.R.style.Theme_DeviceDefault_Light_Dialog);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout layout = new LinearLayout(dialog.getContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(0, (int) (20 * dp), 0, (int) (24 * dp));
            GradientDrawable back = new GradientDrawable();
            back.setColor(surface(this));
            float r = 28 * dp;
            back.setCornerRadii(new float[] {r, r, r, r, 0, 0, 0, 0});
            layout.setBackground(back);

            TextView title = new TextView(dialog.getContext());
            title.setText("Wallpaper");
            title.setTextSize(22);
            title.setTextColor(text);
            title.setPadding((int) (24 * dp), 0, (int) (24 * dp), (int) (12 * dp));
            layout.addView(title);

            File folder = selected();
            boolean custom = folder != null && new File(folder, "portrait.png.orig").exists();
            if (custom) {
                ImageView preview = new ImageView(dialog.getContext());
                preview.setImageBitmap(BitmapFactory.decodeFile(
                        new File(folder, "thumbnail.png").getPath()));
                preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                preview.setClipToOutline(true);
                preview.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 16 * dp);
                    }
                });
                LinearLayout.LayoutParams size =
                        new LinearLayout.LayoutParams((int) (110 * dp), (int) (180 * dp));
                size.gravity = Gravity.CENTER_HORIZONTAL;
                size.bottomMargin = (int) (12 * dp);
                layout.addView(preview, size);
            }

            if (folder == null) {
                TextView hint = item(dialog, "First pick any picture wallpaper in Firefox, "
                        + "then come back here.", 0, text);
                hint.setTextSize(14);
                layout.addView(hint);
            } else {
                TextView choose = item(dialog, custom ? "Change photo" : "Choose photo",
                        android.R.drawable.ic_menu_gallery, text);
                choose.setOnClickListener(v -> {
                    dialog.dismiss();
                    pick();
                });
                layout.addView(choose);
            }
            if (custom) {
                TextView remove = item(dialog, "Remove photo",
                        android.R.drawable.ic_menu_delete, text);
                remove.setOnClickListener(v -> {
                    restore();
                    Toast.makeText(this, "Removed. Force stop Firefox, open it and pick a "
                            + "wallpaper again.", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                    finish();
                });
                layout.addView(remove);
            }

            dialog.setContentView(layout);
            dialog.setOnCancelListener(d -> finish());
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.getDecorView().setPadding(0, 0, 0, 0);
            window.setGravity(Gravity.BOTTOM);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.5f);
            dialog.show();
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        /** One row of the sheet: an icon and a label. */
        private TextView item(Dialog dialog, String label, int icon, int color) {
            float dp = getResources().getDisplayMetrics().density;
            TextView row = new TextView(dialog.getContext());
            row.setText(label);
            row.setTextSize(16);
            row.setTextColor(color);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinHeight((int) (56 * dp));
            row.setPadding((int) (24 * dp), 0, (int) (24 * dp), 0);
            if (icon != 0) {
                Drawable picture = dialog.getContext().getDrawable(icon).mutate();
                picture.setTint(color);
                picture.setBounds(0, 0, (int) (24 * dp), (int) (24 * dp));
                row.setCompoundDrawablesRelative(picture, null, null, null);
                row.setCompoundDrawablePadding((int) (16 * dp));
                TypedValue ripple = new TypedValue();
                dialog.getContext().getTheme().resolveAttribute(
                        android.R.attr.selectableItemBackground, ripple, true);
                row.setBackgroundResource(ripple.resourceId);
            }
            return row;
        }

        private AlertDialog.Builder dialog(String title) {
            int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            int theme = night == Configuration.UI_MODE_NIGHT_YES
                    ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
            return new AlertDialog.Builder(this, theme)
                    .setTitle(title)
                    .setOnDismissListener(d -> finish());
        }

        private void edit(String key) {
            SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
            String title;
            String[] names = null;
            int[] values = null;
            int min = 0, max = 0, fallback = 0;
            if (key.equals(SHAPE)) {
                title = "Bar shape";
                names = SHAPES;
            } else if (key.equals(STYLE)) {
                title = "Bar style";
                names = STYLES;
            } else if (key.equals(CORNER_STYLE)) {
                title = "Address bar design";
                names = new String[] {"Default", "Rounded corners"};
                fallback = 1;
            } else if (key.equals(PROGRESS)) {
                title = "Loading bar";
                names = new String[] {"Default, under the corners",
                        "Thin line, follows the corners", "Around the address bar",
                        "Inside the address bar, like DuckDuckGo"};
            } else if (key.equals(SCROLL)) {
                title = "When scrolling";
                names = new String[] {"Keep the address bar", "Hide it completely",
                        "Hide it, keep a curved status bar"};
                fallback = 2;
            } else if (key.equals(WIDTH)) {
                title = "Bar width (%)";
                min = 60;
                max = 100;
                fallback = 92;
            } else if (key.equals(HEIGHT)) {
                title = "Bar height (change)";
                min = -8;
                max = 16;
            } else if (key.equals(GAP)) {
                title = "Bottom gap";
                max = 32;
                fallback = 8;
            } else if (key.equals(CORNERS)) {
                title = "Address bar corner size";
                max = 40;
                fallback = 24;
            } else if (key.equals(SPACING)) {
                title = "Settings spacing";
                names = new String[] {"Compact", "Cozy", "Normal", "Comfortable", "Spacious"};
                values = new int[] {0, 4, 1, 2, 3};
                fallback = 1;
            } else {
                finish();
                return;
            }

            AlertDialog.Builder builder = dialog(title);
            Context context = builder.getContext();
            float dp = getResources().getDisplayMetrics().density;
            LinearLayout layout = new LinearLayout(context);
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (20 * dp);
            layout.setPadding(pad, pad / 2, pad, 0);
            final Preview preview = new Preview(context, prefs);
            // The browser drawing says nothing about spacing.
            if (!key.equals(SPACING)) {
                layout.addView(preview, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, (int) (180 * dp)));
            }

            if (names != null) {
                RadioGroup group = new RadioGroup(context);
                for (int i = 0; i < names.length; i++) {
                    RadioButton button = new RadioButton(context);
                    button.setText(names[i]);
                    button.setId(values == null ? i + 1 : values[i] + 1);
                    group.addView(button);
                }
                group.check(prefs.getInt(key, fallback) + 1);
                LinearLayout thick = key.equals(PROGRESS) ? thickness(context, prefs, preview) : null;
                if (thick != null) {
                    thick.setVisibility(prefs.getInt(key, fallback) >= 0 ? View.VISIBLE : View.GONE);
                }
                group.setOnCheckedChangeListener((g, id) -> {
                    prefs.edit().putInt(key, id - 1).apply();
                    if (thick != null) thick.setVisibility(id > 0 ? View.VISIBLE : View.GONE);
                    preview.invalidate();
                });
                layout.addView(group);
                if (thick != null) layout.addView(thick);
            } else {
                final int low = min;
                TextView label = new TextView(context);
                label.setText(String.valueOf(prefs.getInt(key, fallback)));
                SeekBar seek = new SeekBar(context);
                seek.setMax(max - low);
                seek.setProgress(prefs.getInt(key, fallback) - low);
                seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                        label.setText(String.valueOf(value + low));
                        prefs.edit().putInt(key, value + low).apply();
                        preview.invalidate();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar bar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar bar) {}
                });
                layout.addView(label);
                layout.addView(seek);
            }
            ScrollView scroll = new ScrollView(context);
            scroll.addView(layout);
            builder.setView(scroll).setPositiveButton("Done", null).show();
        }

        /** A slider from 1 to 4 dp in half steps; the preview above follows it. */
        private LinearLayout thickness(Context context, SharedPreferences prefs, View preview) {
            float dp = getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(0, (int) (12 * dp), 0, 0);
            TextView label = new TextView(context);
            int now = prefs.getInt(PROGRESS_WIDTH, 20);
            label.setText("Thickness: " + now / 10f + " dp");
            SeekBar seek = new SeekBar(context);
            seek.setMax(6);
            seek.setProgress((now - 10) / 5);
            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                    int width = 10 + value * 5;
                    label.setText("Thickness: " + width / 10f + " dp");
                    prefs.edit().putInt(PROGRESS_WIDTH, width).apply();
                    preview.invalidate();
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {}

                @Override
                public void onStopTrackingTouch(SeekBar bar) {}
            });
            box.addView(label);
            box.addView(seek);
            return box;
        }

        @Override
        protected void onActivityResult(int request, int result, Intent data) {
            super.onActivityResult(request, result, data);
            if (request != PICK || result != RESULT_OK || data == null || data.getData() == null) {
                finish();
                return;
            }
            final Uri uri = data.getData();
            final boolean add = "custom_wallpaper".equals(getIntent().getAction());
            new Thread(() -> {
                final String message = add ? Wallpapers.add(this, uri) : save(uri);
                runOnUiThread(() -> {
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    finish();
                });
            }).start();
        }

        /** Puts Firefox's own wallpaper pictures back. */
        private void restore() {
            SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
            File[] folders = new File(getFilesDir(), "wallpapers").listFiles(File::isDirectory);
            if (folders == null) return;
            // The old version overwrote every wallpaper without a backup. Delete those
            // once, so that Firefox downloads them again when they are selected.
            boolean repaired = prefs.getBoolean("repaired", false);
            for (File folder : folders) {
                for (String name : new String[] {"portrait.png", "landscape.png", "thumbnail.png"}) {
                    File file = new File(folder, name);
                    File backup = new File(folder, name + ".orig");
                    if (backup.exists()) {
                        file.delete();
                        backup.renameTo(file);
                    } else if (!repaired && !name.equals("thumbnail.png")) {
                        file.delete();
                    }
                }
            }
            prefs.edit().putBoolean("repaired", true).apply();
        }

        /** Puts the picture in the selected wallpaper's place only, keeping a backup. */
        private String save(Uri uri) {
            try {
                String current = getSharedPreferences("fenix_preferences", MODE_PRIVATE)
                        .getString("pref_key_current_wallpaper", "");
                File folder = new File(new File(getFilesDir(), "wallpapers"), current);
                if (current.isEmpty() || !folder.isDirectory()) {
                    return "First choose any picture wallpaper inside Firefox, then try again.";
                }

                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    BitmapFactory.decodeStream(in, null, options);
                }
                options.inSampleSize = 1;
                while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 3000) {
                    options.inSampleSize *= 2;
                }
                options.inJustDecodeBounds = false;

                Bitmap bitmap;
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    bitmap = BitmapFactory.decodeStream(in, null, options);
                }
                if (bitmap == null) return "Could not read that picture.";

                restore();
                // A small copy, so the wallpaper grid shows a preview of your picture.
                float scale = Math.min(1f, 400f / Math.max(bitmap.getWidth(), bitmap.getHeight()));
                Bitmap thumbnail = Bitmap.createScaledBitmap(bitmap,
                        Math.max(1, Math.round(bitmap.getWidth() * scale)),
                        Math.max(1, Math.round(bitmap.getHeight() * scale)), true);

                write(folder, "portrait.png", bitmap);
                write(folder, "landscape.png", bitmap);
                write(folder, "thumbnail.png", thumbnail);
                return "Saved. Force stop Firefox and open it again.";
            } catch (Exception e) {
                return "Failed: " + e.getMessage();
            }
        }

        private void write(File folder, String name, Bitmap bitmap) throws java.io.IOException {
            File file = new File(folder, name);
            File backup = new File(folder, name + ".orig");
            if (file.exists() && !backup.exists()) file.renameTo(backup);
            try (OutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
        }
    }
}

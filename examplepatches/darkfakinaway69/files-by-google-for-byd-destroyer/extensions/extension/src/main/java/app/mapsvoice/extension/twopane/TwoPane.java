package app.mapsvoice.extension.twopane;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.mapsvoice.extension.settings.BydSettings;

/**
 * "Two panes" (Files): Files' wide-screen layout (home on one side, a folder on the other) on Android versions without
 * Android's activity embedding, which Files uses for it from Android 12L on.
 * <p>
 * On a wide screen (at least {@link #MIN_WIDTH_DP} wide) Files' home screen gets a second pane, left or right of it as
 * chosen, with Files' own folder screen (the screen its folder activity shows) in it: Recents at first, then whatever
 * folder or category the home screen opens, as Files' split does. Each pane is laid out for half the width (see
 * {@link app.mapsvoice.extension.display.ActivityContext}). Back (or the folder's up arrow) at the top of the opened
 * folder brings the pane back to Recents (with "Disable Recents": to an empty pane with a hint).
 * <p>
 * Chosen in Settings › BYD Settings › Two panes (on Android 12 and older only).
 */
@SuppressWarnings("unused")
public final class TwoPane {
    public static final String TITLE = "Two panes";
    private static final String TAG = "TwoPane";
    private static final String PREFERENCES = "mapsvoice_two_panes";
    private static final String KEY_SIDE = "side";
    private static final String RIGHT = "right";
    private static final String LEFT = "left";
    private static final String OFF = "off";
    private static final String[] SIDES = {RIGHT, LEFT, OFF};
    private static final String[] NAMES = {"Folders on the right", "Folders on the left", "Off"};
    /** Android's split by width for "expanded" windows; Files' own split needs 1200dp. */
    static final int MIN_WIDTH_DP = 840;
    /** The first Android version with activity embedding (12L). */
    private static final int EMBEDDING_SDK = 32;
    /** Testing only: makes newer Android versions use the two panes too (adb shell setprop debug.mapsvoice.two_panes 1). */
    private static final String FORCE_PROPERTY = "debug.mapsvoice.two_panes";
    private static final String HOME = "com.google.android.apps.nbu.files.home.HomeActivity";
    /** The storage screen (Internal storage, Other storage). */
    private static final String STORAGE =
            "com.google.android.apps.nbu.files.advancedbrowsing.browser.AdvancedBrowsingActivity";
    private static final String FOLDERS =
            "com.google.android.apps.nbu.files.documentbrowser.filebrowser.FileBrowserRegularActivity";
    /** The folder pane's view id (outside Android's and Files' resource ids, the same in every process). */
    private static final int PANE_ID = 0x00B1D001;
    private static final String EXTRA_OPENED = "app.mapsvoice.two_panes.opened";
    /** The back stack depth below the storage screen's subfolders (-1: no storage screen in the pane). */
    private static final String EXTRA_STORAGE_BASE = "app.mapsvoice.two_panes.storage_base";

    /** Home screens laid out in two panes, and those whose pane shows an opened folder (not Recents). */
    private static final Map<Activity, Boolean> SPLIT = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Boolean> OPENED = Collections.synchronizedMap(new WeakHashMap<>());
    /** Android 13 and later: the Back callbacks of the home screens with an opened folder. */
    private static final Map<Activity, Object> BACK = Collections.synchronizedMap(new WeakHashMap<>());

    private TwoPane() {
    }

    /** Turned on by the patch (BYD Settings lists it, and the home screen uses it). */
    public static boolean patched() {
        return false;
    }

    /** Android versions without activity embedding (and newer ones with the testing property). */
    public static boolean supported() {
        return Build.VERSION.SDK_INT < EMBEDDING_SDK || "1".equals(property(FORCE_PROPERTY));
    }

    // From the activities' context (ActivityContext).

    /** Whether [activity] is the home screen and gets two panes, at [widthDp] wide; remembered for attach. */
    public static boolean split(Activity activity, Context base, int widthDp) {
        if (!patched() || activity == null || !HOME.equals(activity.getClass().getName())) return false;
        boolean split = supported() && widthDp >= MIN_WIDTH_DP && !OFF.equals(side(base));
        SPLIT.put(activity, split);
        if (split) Log.i(TAG, "two panes at " + widthDp + "dp, folders " + side(base));
        return split;
    }

    /** Each pane's width for a window [widthDp] wide. */
    public static int paneWidthDp(int widthDp) {
        return widthDp / 2;
    }

    // Injection points (the home screen).

    /** The end of the home screen's onCreate: adds the folder pane beside the home screen's content. */
    public static void attach(Activity home) {
        if (!patched() || !SPLIT.containsKey(home)) return;
        if (!Boolean.TRUE.equals(SPLIT.get(home))) {
            keepRestoredPane(home);
            return;
        }
        try {
            ViewGroup content = home.findViewById(android.R.id.content);
            if (content == null || content.getChildCount() != 1) {
                Log.w(TAG, "unexpected home layout");
                SPLIT.put(home, false);
                return;
            }
            View main = content.getChildAt(0);
            content.removeView(main);

            LinearLayout row = new LinearLayout(home);
            row.setOrientation(LinearLayout.HORIZONTAL);
            // Baseline alignment measures the panes loosely first, which Files' drawer (DrawerLayout) refuses.
            row.setBaselineAligned(false);
            FrameLayout pane = new FrameLayout(home);
            pane.setId(PANE_ID);
            boolean left = LEFT.equals(side(home));
            card(home, pane, left);
            hint(home, pane);
            LinearLayout.LayoutParams paneParams =
                    pane.getTag() instanceof LinearLayout.LayoutParams ? (LinearLayout.LayoutParams) pane.getTag() : half();
            pane.setTag(null);
            if (left) row.addView(pane, paneParams);
            row.addView(main, half());
            flattenBars(row);
            if (!left) row.addView(pane, paneParams);
            listen(home, pane);
            content.addView(row, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            rest(home, false);
            // Rebuilt (after a rotation): the pane gets back the folder it showed, still to be closed by Back.
            if (opened(home)) {
                showHint(home, false);
                OPENED.put(home, true);
                watchBack(home);
            }
        } catch (Throwable t) {
            Log.e(TAG, "could not add the folder pane", t);
        }
    }

    /**
     * A home screen without two panes (now narrower, after a rotation or in a smaller window) may get back a folder
     * screen saved in the pane: a hidden pane keeps its views (Files looks them up in the activity) so it doesn't fail.
     */
    private static void keepRestoredPane(Activity home) {
        try {
            ViewGroup content = home.findViewById(android.R.id.content);
            if (content == null || content.findViewById(PANE_ID) != null) return;
            FrameLayout pane = new FrameLayout(home);
            pane.setId(PANE_ID);
            pane.setVisibility(View.GONE);
            content.addView(pane, new ViewGroup.LayoutParams(0, 0));
            listen(home, pane);
        } catch (Throwable t) {
            Log.w(TAG, "could not keep the pane", t);
        }
    }

    /**
     * The start of the home screen's startActivity: a folder the home screen opens goes to the pane (null: handled)
     * instead of a screen of its own.
     */
    public static Intent open(Activity home, Intent intent) {
        if (intent == null || intent.getComponent() == null || !Boolean.TRUE.equals(SPLIT.get(home))) return intent;
        String target = intent.getComponent().getClassName();
        if (!FOLDERS.equals(target) && !STORAGE.equals(target)) return intent;
        try {
            closeStorage(home);
            if (STORAGE.equals(target)) {
                setStorageBase(home, storageDepth(home));
                showStorage(home, PANE_ID, storageParams(intent), false);
            } else {
                showFolder(home, PANE_ID, intent, true);
            }
            showHint(home, false);
            OPENED.put(home, true);
            setOpened(home, true);
            watchBack(home);
            return null;
        } catch (Throwable t) {
            Log.e(TAG, "could not open the folder in the pane", t);
            return intent;
        }
    }

    /**
     * The start of the activities' finishAfterTransition (where Back ends when nothing else takes it): on the home
     * screen with a folder opened in the pane, brings the pane back to Recents instead of closing Files.
     */
    public static boolean back(Activity activity) {
        if (!Boolean.TRUE.equals(OPENED.get(activity))) return false;
        try {
            closeStorage(activity);
            rest(activity, true);
            OPENED.put(activity, false);
            setOpened(activity, false);
            unwatchBack(activity);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "could not bring the pane back", t);
            return false;
        }
    }

    /**
     * The start of the home screen's onOptionsItemSelected: the pane's toolbar is the home screen's action bar, and the
     * home screen takes its up arrow for its drawer; with a folder opened in the pane, it brings Recents back instead.
     */
    public static boolean up(Activity home, MenuItem item) {
        if (item == null || item.getItemId() != android.R.id.home || !Boolean.TRUE.equals(OPENED.get(home))) {
            return false;
        }
        // As Back: a storage subfolder goes up one folder (Files' own back stack), the top brings Recents back.
        home.onBackPressed();
        return true;
    }

    /**
     * Android 13 and later (with the testing property): Files takes Back as predictive Back, which no longer passes
     * through onBackPressed, so the opened folder also gets a Back callback of Android's own while it is open.
     */
    private static void watchBack(Activity home) {
        if (Build.VERSION.SDK_INT < 33 || BACK.containsKey(home)) return;
        try {
            android.window.OnBackInvokedCallback callback = home::onBackPressed;
            home.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            BACK.put(home, callback);
        } catch (Throwable t) {
            Log.w(TAG, "could not watch Back", t);
        }
    }

    private static void unwatchBack(Activity home) {
        Object callback = BACK.remove(home);
        if (callback == null || Build.VERSION.SDK_INT < 33) return;
        try {
            home.getOnBackInvokedDispatcher()
                    .unregisterOnBackInvokedCallback((android.window.OnBackInvokedCallback) callback);
        } catch (Throwable t) {
            Log.w(TAG, "could not stop watching Back", t);
        }
    }

    /**
     * What the pane shows with nothing opened: Recents, or (with "Disable Recents") nothing but a hint, so Recents stays
     * out of reach. Keeps what a rebuilt pane got back unless [replace].
     */
    private static void rest(Activity home, boolean replace) {
        if (!recentsHidden()) {
            showFolder(home, PANE_ID, null, replace);
            return;
        }
        showHint(home, true);
        if (!replace && paneFilled(home, PANE_ID)) return;
        clearPane(home, PANE_ID);
    }

    private static final String HINT_TAG = "app.mapsvoice.two_panes.hint";

    /** The empty pane's hint (with "Disable Recents"), under the fragments. */
    private static void hint(Activity home, FrameLayout pane) {
        if (!recentsHidden()) return;
        try {
            android.widget.TextView hint = new android.widget.TextView(home);
            hint.setTag(HINT_TAG);
            hint.setText("Open a folder or a category to see it here");
            hint.setGravity(android.view.Gravity.CENTER);
            hint.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16);
            hint.setTextColor(BydSettings.color(home, "colorOnSurfaceVariant", android.R.attr.textColorSecondary));
            int pad = Math.round(BydSettings.dp(home, 24));
            hint.setPadding(pad, pad, pad, pad);
            hint.setVisibility(View.GONE);
            pane.addView(hint, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable t) {
            Log.w(TAG, "could not add the hint", t);
        }
    }

    private static void showHint(Activity home, boolean show) {
        View pane = home.findViewById(PANE_ID);
        View hint = pane == null ? null : pane.findViewWithTag(HINT_TAG);
        if (hint != null) hint.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /** Turned on by "Disable Recents". */
    private static boolean recentsHidden() {
        return false;
    }

    /**
     * Files' screens put their top bar (the home screen's search bar, a folder's toolbar and tabs) on a tinted strip,
     * Material's AppBarLayout, laid out for a whole screen: in a half it is a rectangle cut off at the pane (or inset in
     * the card). Made see-through, the bars sit on the page and on the card, as beside Files' own split. Files adds
     * them later (and again for each folder), so they are looked for at each layout.
     */
    private static void flattenBars(View row) {
        try {
            row.getViewTreeObserver().addOnGlobalLayoutListener(() -> flattenIn(row));
        } catch (Throwable t) {
            Log.w(TAG, "could not flatten the top bars", t);
        }
    }

    private static void flattenIn(View view) {
        if (isA(view.getClass(), "com.google.android.material.appbar.AppBarLayout")) {
            if (!(view.getBackground() instanceof FlatBackground)) {
                view.setBackground(new FlatBackground());
                view.setStateListAnimator(null);
                view.setElevation(0);
            }
            return;
        }
        // Lists hold no top bar.
        if (!(view instanceof ViewGroup) || isA(view.getClass(), "androidx.recyclerview.widget.RecyclerView")) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) flattenIn(group.getChildAt(i));
    }

    private static boolean isA(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != View.class; c = c.getSuperclass()) {
            if (c.getName().equals(name)) return true;
        }
        return false;
    }

    private static final class FlatBackground extends android.graphics.drawable.ColorDrawable {
        FlatBackground() {
            super(android.graphics.Color.TRANSPARENT);
        }
    }

    /** The pane as a card, as in Files' own split: rounded, on Files' surface color, apart from the home screen. */
    private static void card(Activity home, View pane, boolean left) {
        try {
            int gap = Math.round(BydSettings.dp(home, 16));
            android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
            shape.setColor(BydSettings.color(home, "colorSurface", android.R.attr.colorBackground));
            shape.setCornerRadius(BydSettings.dp(home, 24));
            pane.setBackground(shape);
            pane.setClipToOutline(true);
            LinearLayout.LayoutParams params = half();
            params.setMargins(left ? gap : gap / 2, gap / 2, left ? gap / 2 : gap, gap);
            pane.setLayoutParams(params);
            pane.setTag(params);
            // Files draws behind the status and navigation bars: the card stays clear of them.
            pane.setOnApplyWindowInsetsListener((view, insets) -> {
                ViewGroup.LayoutParams current = view.getLayoutParams();
                if (current instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) current;
                    int top = gap / 2 + insets.getSystemWindowInsetTop();
                    int bottom = gap + insets.getSystemWindowInsetBottom();
                    if (margins.topMargin != top || margins.bottomMargin != bottom) {
                        margins.topMargin = top;
                        margins.bottomMargin = bottom;
                        view.setLayoutParams(margins);
                    }
                }
                // The folder screen inside is clear of them now too.
                return insets.replaceSystemWindowInsets(
                        insets.getSystemWindowInsetLeft(), 0, insets.getSystemWindowInsetRight(), 0);
            });
        } catch (Throwable t) {
            Log.w(TAG, "could not round the pane", t);
        }
    }

    /**
     * The storage screen's fragment tells its activity (by events up the views) to go up, to a breadcrumb, to a
     * subfolder, or to update the menu; in the pane, the pane takes them (before the home screen's own listeners).
     */
    private static void listen(Activity home, View pane) {
        try {
            Class<?> type = listenerType();
            Object handled = handled();
            Class<?>[] events = {upEvent(), crumbEvent(), openEvent(), menuEvent()};
            for (int i = 0; i < events.length; i++) {
                int which = i;
                Object listener = java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                        (proxy, method, args) -> {
                            if (method.getDeclaringClass() == Object.class) {
                                switch (method.getName()) {
                                    case "equals": return proxy == args[0];
                                    case "hashCode": return System.identityHashCode(proxy);
                                    default: return "TwoPane listener " + which;
                                }
                            }
                            onEvent(home, which, args == null ? null : args[0]);
                            return handled;
                        });
                addListener(pane, events[i], listener);
            }
        } catch (Throwable t) {
            Log.e(TAG, "could not listen to the storage screen", t);
        }
    }

    private static void onEvent(Activity home, int which, Object event) {
        try {
            switch (which) {
                case 0: // up, at the top of the storage screen
                    back(home);
                    break;
                case 1: // a breadcrumb: back to that folder
                    popStorage(home, Integer.toString(crumbName(event)));
                    break;
                case 2: // a subfolder
                    showStorage(home, PANE_ID, onlyField(event), true);
                    break;
                default: // the menu changed
                    home.invalidateOptionsMenu();
            }
        } catch (Throwable t) {
            Log.e(TAG, "could not handle the storage screen's event " + which, t);
        }
    }

    private static Object onlyField(Object event) throws IllegalAccessException {
        for (java.lang.reflect.Field field : event.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            return field.get(event);
        }
        throw new IllegalStateException("no folder in " + event.getClass().getName());
    }

    /** Takes the storage screen's subfolders off the back stack, before something else goes in the pane. */
    private static void closeStorage(Activity home) {
        Intent intent = home.getIntent();
        int base = intent == null ? -1 : intent.getIntExtra(EXTRA_STORAGE_BASE, -1);
        if (base < 0) return;
        setStorageBase(home, -1);
        if (storageDepth(home) > base) popStorage(home, Integer.toString(base));
    }

    private static void setStorageBase(Activity home, int base) {
        Intent intent = home.getIntent();
        if (intent == null) return;
        if (base < 0) intent.removeExtra(EXTRA_STORAGE_BASE);
        else intent.putExtra(EXTRA_STORAGE_BASE, base);
    }

    // Written by the patch, with Files' own (minified) calls.

    /** Shows the storage screen's fragment for [params] in the pane; on Files' back stack when [push]. */
    private static void showStorage(Activity home, int paneId, Object params, boolean push) {
        throw new UnsupportedOperationException("not patched");
    }

    /** The storage screen's parameters in [intent] (its folder). */
    private static Object storageParams(Intent intent) {
        throw new UnsupportedOperationException("not patched");
    }

    /** Puts an empty fragment (no view) in the pane [paneId]. */
    private static void clearPane(Activity home, int paneId) {
        throw new UnsupportedOperationException("not patched");
    }

    /** Whether the pane [paneId] has a fragment (one given back to a rebuilt home screen). */
    private static boolean paneFilled(Activity home, int paneId) {
        throw new UnsupportedOperationException("not patched");
    }

    /** The home screen's back stack depth. */
    private static int storageDepth(Activity home) {
        throw new UnsupportedOperationException("not patched");
    }

    /** Pops the home screen's back stack to the entry [name], included. */
    private static void popStorage(Activity home, String name) {
        throw new UnsupportedOperationException("not patched");
    }

    /** Adds [listener] for [event] on [view]. */
    private static void addListener(View view, Class<?> event, Object listener) {
        throw new UnsupportedOperationException("not patched");
    }

    private static Class<?> listenerType() {
        throw new UnsupportedOperationException("not patched");
    }

    /** What a listener returns once it handled its event. */
    private static Object handled() {
        throw new UnsupportedOperationException("not patched");
    }

    private static Class<?> upEvent() {
        throw new UnsupportedOperationException("not patched");
    }

    private static Class<?> crumbEvent() {
        throw new UnsupportedOperationException("not patched");
    }

    private static Class<?> openEvent() {
        throw new UnsupportedOperationException("not patched");
    }

    private static Class<?> menuEvent() {
        throw new UnsupportedOperationException("not patched");
    }

    /** The back stack entry of a breadcrumb event. */
    private static int crumbName(Object event) {
        throw new UnsupportedOperationException("not patched");
    }

    /**
     * Shows Files' folder screen in the pane [paneId], for [intent]'s folder (its "activity_params"; null: Recents),
     * as Files' folder activity does; unless [replace] is false and the pane already shows one. Its body is written by
     * the patch, with Files' own (minified) calls.
     */
    private static void showFolder(Activity home, int paneId, Intent intent, boolean replace) {
        throw new UnsupportedOperationException("not patched");
    }

    /** Whether the pane shows an opened folder, kept on the home screen's Intent (the same after a rebuild). */
    private static boolean opened(Activity home) {
        Intent intent = home.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_OPENED, false);
    }

    private static void setOpened(Activity home, boolean opened) {
        Intent intent = home.getIntent();
        if (intent == null) return;
        if (opened) intent.putExtra(EXTRA_OPENED, true);
        else intent.removeExtra(EXTRA_OPENED);
    }

    private static LinearLayout.LayoutParams half() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
    }

    private static String side(Context context) {
        try {
            String side = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_SIDE, RIGHT);
            for (String known : SIDES) if (known.equals(side)) return side;
        } catch (Throwable t) {
            Log.w(TAG, "could not read the side", t);
        }
        return RIGHT;
    }

    private static String property(String name) {
        try {
            return (String) Class.forName("android.os.SystemProperties")
                    .getMethod("get", String.class).invoke(null, name);
        } catch (Throwable t) {
            return null;
        }
    }

    // BYD Settings › Two panes.

    public static String summary(Context context) {
        return NAMES[index(side(context))];
    }

    public static void choose(Activity host) {
        String current = side(host);
        CharSequence[] labels = new CharSequence[SIDES.length];
        for (int i = 0; i < SIDES.length; i++) labels[i] = NAMES[i];
        BydSettings.show(host, BydSettings.builder(host)
                .setTitle(TITLE)
                .setSingleChoiceItems(labels, index(current), (dialog, which) -> {
                    dialog.dismiss();
                    String side = SIDES[which];
                    if (side.equals(current)) return;
                    // commit, not apply: the process ends right after.
                    BydSettings.confirmRestart(host, TITLE, "Files restarts to use " + NAMES[which] + ".",
                            () -> host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                                    .putString(KEY_SIDE, side).commit());
                })
                .setNegativeButton(android.R.string.cancel, null));
    }

    private static int index(String side) {
        for (int i = 0; i < SIDES.length; i++) if (SIDES[i].equals(side)) return i;
        return 0;
    }
}

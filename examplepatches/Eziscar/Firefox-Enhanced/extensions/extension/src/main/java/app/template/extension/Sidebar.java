package app.template.extension;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.window.*;

import org.json.JSONArray;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A favorites and bookmarks drawer, pulled in from the upper left edge. */
public final class Sidebar {
    private static final String PREFS = "fxmods_sidebar";
    /** How far in from the edge (past Android's own gesture strip) a swipe may start. */
    private static final int EDGE_DP = 48;
    private static final ExecutorService DISK = Executors.newSingleThreadExecutor();
    private static final ExecutorService NET = Executors.newFixedThreadPool(3);
    private static final Map<String, Bitmap> ICONS = new HashMap<>();
    private static final Map<String, List<Runnable>> WAITING = new HashMap<>();
    private static final WeakHashMap<Activity, Sidebar> BARS = new WeakHashMap<>();

    private static final class Item {
        String id, parent, title, url;
        boolean folder;
        long added;
        Item(String title, String url) { this.title = title; this.url = url; }
    }

    private final Activity activity;
    private final ViewGroup root;
    private final float dp;
    private final Handler main = new Handler(Looper.getMainLooper());
    private List<Item> bookmarks = new ArrayList<>();
    private FrameLayout host;
    private View scrim, flare;
    private LinearLayout panel, list;
    private EditText search;
    private ValueAnimator running;
    private Object backWhileOpen;
    private float progress;
    private int width;
    /** The address bar's corner size, in dp. */
    private int corner = 24;
    private boolean open, home;
    private int travel;
    private String page;
    private String folder;
    private final List<View> group = new ArrayList<>();
    private LinearLayout head, back, foot;
    private View viewAll;
    private String shownPage = "";
    private TextView title;
    private int onPrimary, soft;
    private int surface, primary, header, rowColor, text, onTonal;

    private Sidebar(Activity activity) {
        this.activity = activity;
        root = (ViewGroup) activity.getWindow().getDecorView();
        dp = activity.getResources().getDisplayMetrics().density;
    }

    /** Called from HomeActivity.onCreate. */
    public static void install(Activity activity) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (activity.isDestroyed() || BARS.containsKey(activity)) return;
            // Only marks the activity as done; the listeners below keep the sidebar alive.
            Sidebar bar = new Sidebar(activity);
            BARS.put(activity, null);
            bar.touches();
            if (Build.VERSION.SDK_INT >= 29) bar.exclude();
        });
    }

    /** Only on the homepage and on websites, not in settings or while typing an address. */
    private boolean allowed() {
        for (String name : new String[] {"composable_toolbar", "swipeRefresh", "homepageView"}) {
            View view = FirefoxMods.find(activity, root, name);
            if (view != null && view.isShown()) return !ShareRow.editing(activity, root);
        }
        return false;
    }

    // ---- Gestures ----

    private boolean onToolbar(float x, float y) {
        View bar = FirefoxMods.find(activity, root, "composable_toolbar");
        if (bar == null || !bar.isShown()) return false;
        int[] at = new int[2];
        bar.getLocationInWindow(at);
        return x >= at[0] && x < at[0] + bar.getWidth() && y >= at[1] && y < at[1] + bar.getHeight();
    }

    private int edgeInset() {
        WindowInsets insets = root.getRootWindowInsets();
        return Build.VERSION.SDK_INT >= 29 && insets != null ? (flag("right", false) ? insets.getSystemGestureInsets().right
                : insets.getSystemGestureInsets().left) : 0;
    }

    /** The strip of the left edge taken from Android's back gesture, at most 200 dp tall. */
    private Rect band() {
        int tall = (int) (200 * dp);
        int bottom = flag("high", false) ? (int) (root.getHeight() * 0.16f) + tall
                : root.getHeight() / 2;
        int wide = edgeInset() + (int) (EDGE_DP * dp);
        int from = flag("right", false) ? root.getWidth() - wide : 0;
        return new Rect(from, Math.max(0, bottom - tall), from + wide, bottom);
    }

    /** Android lets an app take at most 200 dp of an edge. */
    @TargetApi(29)
    private void exclude() {
        final Rect[] last = new Rect[1];
        root.getViewTreeObserver().addOnPreDrawListener(() -> {
            Rect wanted = flag("enabled", true) && !Immersive.on && allowed() ? band() : new Rect();
            if (!wanted.equals(last[0])) {
                last[0] = wanted;
                root.setSystemGestureExclusionRects(Collections.singletonList(wanted));
            }
            return true;
        });
        root.invalidate();
    }

    private boolean right() {
        return flag("right", false);
    }

    private void touches() {
        Window window = activity.getWindow();
        Window.Callback real = window.getCallback();
        final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        final float[] start = new float[2];
        final boolean[] watching = new boolean[2]; // {watching, dragging}
        final VelocityTracker[] speed = new VelocityTracker[1];
        // Touches the page hasn't seen yet, so it can't start a long press under a swipe.
        final List<MotionEvent> held = new ArrayList<>();
        final Runnable release = () -> {
            for (MotionEvent one : held) {
                real.dispatchTouchEvent(one);
                one.recycle();
            }
            held.clear();
        };
        window.setCallback((Window.Callback) Proxy.newProxyInstance(Sidebar.class.getClassLoader(),
                new Class<?>[] {Window.Callback.class}, (proxy, method, args) -> {
            if (method.getName().equals("dispatchKeyEvent") && (open || Immersive.on)) {
                KeyEvent key = (KeyEvent) args[0];
                if (key.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (key.getAction() == KeyEvent.ACTION_UP) {
                        if (open) settle(false); else Immersive.set(activity, false, true);
                    }
                    return true;
                }
            }
            if (method.getName().equals("dispatchTouchEvent")) {
                MotionEvent e = (MotionEvent) args[0];
                int action = e.getActionMasked();
                float side = right() ? -1 : 1;
                if (action == MotionEvent.ACTION_DOWN) {
                    main.removeCallbacks(release);
                    for (MotionEvent one : held) one.recycle();
                    held.clear();
                    watching[1] = false;
                    int inset = edgeInset();
                    // Outside the band, Android keeps its own strip for the back gesture.
                    Rect band = band();
                    float from = e.getRawY() >= band.top && e.getRawY() < band.bottom ? 0 : inset;
                    float edge = right() ? root.getWidth() - e.getRawX() : e.getRawX();
                    watching[0] = flag("enabled", true) && !Immersive.on && !open
                            && e.getRawY() < Math.max(root.getHeight() / 2f, band.bottom)
                            && edge >= from && edge <= inset + EDGE_DP * dp
                            && !onToolbar(e.getRawX(), e.getRawY()) && allowed();
                    start[0] = e.getRawX();
                    start[1] = e.getRawY();
                    if (watching[0]) {
                        speed[0] = VelocityTracker.obtain();
                        speed[0].addMovement(e);
                        held.add(MotionEvent.obtain(e));
                        // A finger resting here is meant for the page.
                        main.postDelayed(release, 300);
                        return true;
                    }
                }
                if (watching[0] || watching[1]) {
                    speed[0].addMovement(e);
                    float dx = (e.getRawX() - start[0]) * side, dy = e.getRawY() - start[1];
                    boolean end = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL;
                    boolean swallow = false;
                    if (watching[0]) {
                        boolean move = action == MotionEvent.ACTION_MOVE;
                        if (move && dx > slop && dx > 1.5f * Math.abs(dy)) {
                            watching[0] = false;
                            main.removeCallbacks(release);
                            if (held.isEmpty()) {
                                MotionEvent cancel = MotionEvent.obtain(e);
                                cancel.setAction(MotionEvent.ACTION_CANCEL);
                                real.dispatchTouchEvent(cancel);
                                cancel.recycle();
                            }
                            for (MotionEvent one : held) one.recycle();
                            held.clear();
                            watching[1] = prepare();
                            swallow = true;
                        } else if (end || !move || Math.abs(dy) > slop || dx < -slop) {
                            // Not a swipe: give the page everything it missed.
                            watching[0] = false;
                            main.removeCallbacks(release);
                            release.run();
                        } else if (!held.isEmpty()) {
                            held.add(MotionEvent.obtain(e));
                            swallow = true;
                        }
                    }
                    boolean dragging = watching[1];
                    if (dragging) show(dx / width);
                    if (end) {
                        if (dragging) {
                            speed[0].computeCurrentVelocity(1000);
                            float v = speed[0].getXVelocity() * side;
                            settle(action == MotionEvent.ACTION_UP
                                    && (v > 500 * dp || (progress > 0.4f && v > -500 * dp)));
                        }
                        watching[0] = watching[1] = false;
                    }
                    if (!watching[0] && !watching[1]) speed[0].recycle();
                    if (dragging || swallow) return true;
                }
            }
            try {
                return method.invoke(real, args);
            } catch (InvocationTargetException x) {
                throw x.getCause();
            }
        }));
    }

    // ---- Movement ----

    private void show(float p) {
        if (running != null) running.cancel();
        progress = Math.max(0, Math.min(1, p));
        panel.setTranslationX((progress - 1) * travel * (right() ? -1 : 1));
        flare.setTranslationX((progress - 1) * travel * (right() ? -1 : 1));
        scrim.setAlpha(progress);
    }

    private void settle(boolean toOpen) {
        if (host == null) return;
        if (running != null) running.cancel();
        open = toOpen;
        if (!toOpen) keyboardAway();
        if (Build.VERSION.SDK_INT >= 33) {
            if (toOpen && backWhileOpen == null) {
                OnBackInvokedCallback callback = () -> settle(false);
                activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
                backWhileOpen = callback;
            } else if (!toOpen && backWhileOpen != null) {
                activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (OnBackInvokedCallback) backWhileOpen);
                backWhileOpen = null;
            }
        }
        ValueAnimator a = ValueAnimator.ofFloat(progress, toOpen ? 1 : 0);
        a.setDuration((long) (180 + 200 * Math.abs((toOpen ? 1 : 0) - progress)));
        a.setInterpolator(Motion.EASE);
        a.addUpdateListener(v -> {
            progress = (float) v.getAnimatedValue();
            panel.setTranslationX((progress - 1) * travel * (right() ? -1 : 1));
            flare.setTranslationX((progress - 1) * travel * (right() ? -1 : 1));
                scrim.setAlpha(progress);
            if (progress == 0 && !open) host.setVisibility(View.GONE);
        });
        running = a;
        a.start();
    }

    private void keyboardAway() {
        ((InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(root.getWindowToken(), 0);
    }


    private int px(float value) { return (int) (value * dp); }

    /** Builds the drawer fresh, so it follows the current theme and corner settings. */
    private boolean prepare() {
        try {
            build();
            return true;
        } catch (RuntimeException e) {
            android.util.Log.e("FirefoxMods", "Could not build the sidebar", e);
            if (host != null) root.removeView(host);
            host = null;
            list = null;
            open = false;
            say("Sidebar error: " + e.getClass().getSimpleName());
            return false;
        }
    }


    // ---- Customizing ----

    private boolean flag(String key, boolean usual) {
        return activity.getSharedPreferences(PREFS, 0).getBoolean(key, usual);
    }

    private Set<String> hidden() {
        return new HashSet<>(activity.getSharedPreferences(PREFS, 0)
                .getStringSet("hidden", Collections.<String>emptySet()));
    }

    private void hide(String id, boolean hide) {
        Set<String> ids = hidden();
        if (hide) ids.add(id); else ids.remove(id);
        activity.getSharedPreferences(PREFS, 0).edit().putStringSet("hidden", ids).apply();
        render();
    }

    private Item byId(String id) {
        for (Item i : bookmarks) if (i.id.equals(id)) return i;
        return null;
    }

    /** Hidden itself, or inside a hidden folder. */
    private boolean isHidden(Item item) {
        Set<String> ids = hidden();
        if (ids.isEmpty()) return false;
        Item i = item;
        for (int depth = 0; i != null && i.id != null && depth < 32; depth++) {
            if (ids.contains(i.id)) return true;
            i = byId(i.parent);
        }
        return false;
    }

    private void open(String next) {
        if (search != null) search.setText("");
        page = next;
        render();
    }

    /** What holding an icon or a row offers. */
    private void menu(Item i) {
        boolean favorite = false, starred = false;
        for (Item f : saved("fav")) favorite |= f.url.equals(i.url);
        for (Item f : saved("star")) starred |= f.url.equals(i.url);
        List<String> names = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        if (i.url != null) {
            boolean in = favorite;
            names.add(in ? "Remove from favorites" : "Add to favorites");
            actions.add(() -> change("fav", i, !in));
        }
        if (starred) {
            names.add("Remove from Starred");
            actions.add(() -> change("star", i, false));
        }
        if (i.id != null) {
            names.add("Hide from sidebar");
            actions.add(() -> hide(i.id, true));
        }
        Popups.show(new android.app.AlertDialog.Builder(activity).setTitle(i.title)
                .setItems(names.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .create());
    }

    private void addFavorite() {
        String[] now = ShareRow.page();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(24), px(8), px(24), 0);
        EditText name = new EditText(activity), address = new EditText(activity);
        name.setHint("Name");
        name.setSingleLine(true);
        address.setHint("Address");
        address.setSingleLine(true);
        address.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        if (now != null) {
            address.setText(now[0]);
            name.setText(now[1]);
        }
        box.addView(name);
        box.addView(address);
        Popups.show(new android.app.AlertDialog.Builder(activity).setTitle("Add favorite").setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (d, which) -> {
                    String url = address.getText().toString().trim();
                    if (url.isEmpty()) return;
                    if (!url.contains("://")) url = "https://" + url;
                    String title = name.getText().toString().trim();
                    if (title.isEmpty()) title = String.valueOf(Uri.parse(url).getHost());
                    change("fav", new Item(title, url), true);
                }).create());
    }

    private static String builtIn(String id) {
        if (id == null) return null;
        switch (id) {
            case "mobile______": return "Mobile Bookmarks";
            case "toolbar_____": return "Bookmarks Toolbar";
            case "menu________": return "Bookmarks Menu";
            case "unfiled_____": return "Other Bookmarks";
            default: return null;
        }
    }

    private List<Item> all() {
        List<Item> found = new ArrayList<>(saved("star"));
        found.addAll(bookmarks);
        return found;
    }

    // ---- Building ----

    private int mix(int a, int b, float t) {
        return Color.rgb((int) (Color.red(a) * (1 - t) + Color.red(b) * t),
                (int) (Color.green(a) * (1 - t) + Color.green(b) * t),
                (int) (Color.blue(a) * (1 - t) + Color.blue(b) * t));
    }

    private GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius * dp);
        return d;
    }

    private Drawable press(Drawable back) {
        return new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888), back, null);
    }

    private void colors() {
        boolean night = Reflect.night(activity);
        surface = FirefoxMods.surfaceOf(activity);
        primary = FirefoxMods.themed(activity, night ? android.R.color.system_accent1_200
                : android.R.color.system_accent1_600, night ? 0xFFD0BCFF : 0xFF6750A4);
        onPrimary = FirefoxMods.themed(activity, night ? android.R.color.system_accent1_800
                : android.R.color.system_accent1_0, night ? 0xFF381E72 : 0xFFFFFFFF);
        header = FirefoxMods.themed(activity, night ? android.R.color.system_accent2_800
                : android.R.color.system_accent2_100, night ? 0xFF332D41 : 0xFFE8DEF8);
        onTonal = FirefoxMods.themed(activity, night ? android.R.color.system_accent1_100
                : android.R.color.system_accent1_900, night ? 0xFFEADDFF : 0xFF21005D);
        rowColor = mix(surface, primary, night ? 0.08f : 0.07f);
        text = night ? 0xFFE6E1E5 : 0xFF1D1B20;
        soft = mix(rowColor, text, 0.65f);
    }

    /** True when the settings are opened from Firefox's settings, without the panel. */
    private boolean standalone;

    /** The sidebar's own settings screen, full page. */
    static void settingsPage(Activity a) {
        Sidebar s = new Sidebar(a);
        s.standalone = true;
        s.colors();
        s.corner = a.getSharedPreferences("firefox_mods", 0).getInt("corners", 24);
        s.list = new LinearLayout(a);
        s.list.setOrientation(LinearLayout.VERTICAL);
        s.list.setPadding(s.px(16), 0, s.px(16), s.px(24));
        s.rowColor = Cards.color(a);
        s.list.setPadding(s.px(12), 0, s.px(12), s.px(32));
        Pages.open(a, "Sidebar", s.list);
        s.page = "settings";
        s.render();
        s.load();
    }

    private void build() {
        if (host != null) root.removeView(host);
        boolean night = Reflect.night(activity);
        colors();

        SharedPreferences mods = activity.getSharedPreferences("firefox_mods", Context.MODE_PRIVATE);
        View start = FirefoxMods.find(activity, root, "homepageView");
        home = start != null && start.isShown();
        // The homepage view can stay around behind a website, so the tab has the last word.
        for (Tabs.Tab tab : Tabs.visible()) if (tab.selected) home &= tab.home();
        // Always the address bar's own corner size.
        corner = mods.getInt("corners", 24);
        float r = corner * dp;
        final boolean flip = right();
        // On the homepage the drawer floats, so every corner is simply rounded.
        boolean inward = !home && mods.getInt("corner_style", 1) == 1;

        WindowInsets insets = root.getRootWindowInsets();
        int top = insets == null ? 0 : insets.getStableInsetTop();
        int bottom = insets == null ? 0 : insets.getStableInsetBottom();
        boolean underBar = false;
        View toolbar = FirefoxMods.find(activity, root, "composable_toolbar");
        if (toolbar != null && toolbar.isShown()) {
            int[] at = new int[2];
            toolbar.getLocationInWindow(at);
            if (at[1] < root.getHeight() / 2) {
                top = at[1] + toolbar.getHeight();
                underBar = true;
            }
            else bottom = root.getHeight() - at[1];
        }
        width = Math.min(px(360), (int) (root.getWidth() * 0.8f));
        int margin = home ? px(10) : 0;
        travel = width + margin;

        host = new FrameLayout(activity) {
            private float x, y;

            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    x = e.getX();
                    y = e.getY();
                }
                float d = (x - e.getX()) * (flip ? -1 : 1);
                return e.getActionMasked() == MotionEvent.ACTION_MOVE
                        && d > px(12) && d > 1.5f * Math.abs(y - e.getY());
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                float d = (x - e.getX()) * (flip ? -1 : 1);
                if (e.getActionMasked() == MotionEvent.ACTION_MOVE && d > px(12)) {
                    show(1 - d / width);
                } else if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                    settle(progress > 0.75f && (d > px(12) || (flip ? x > getWidth() - width : x < width)));
                } else if (e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                    settle(true);
                }
                return true;
            }
        };
        host.setElevation(16 * dp);
        host.setTag("fxmods_sidebar");
        scrim = new View(activity);
        // The dimming follows the page's rounded corners, leaving the bar's curves untouched.
        GradientDrawable shade = round(0x66000000, 0);
        if (inward && underBar) shade.setCornerRadii(new float[] {r, r, r, r, 0, 0, 0, 0});
        scrim.setBackground(shade);
        host.addView(scrim, -1, -1);

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(surface);
        panel.setClickable(true);
        panel.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline o) {
                o.setRoundRect(home || flip ? 0 : (int) -r, home || !inward ? 0 : (int) -r,
                        v.getWidth() + (flip && !home ? (int) r : 0), v.getHeight(), r);
            }
        });
        panel.setClipToOutline(true);
        // On the homepage the dimming covers the whole screen, status bar included,
        // and only the drawer keeps clear of the bars.
        FrameLayout.LayoutParams card = new FrameLayout.LayoutParams(width, -1);
        card.gravity = flip ? Gravity.RIGHT : Gravity.LEFT;
        if (home) {
            card.leftMargin = card.rightMargin = margin;
            card.topMargin = top + margin;
            card.bottomMargin = bottom + margin;
        }
        host.addView(panel, card);

        // The corner piece reaches under the drawer, so no hairline can show between them.
        final int lap = px(2);
        flare = new View(activity) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(Canvas canvas) {
                paint.setColor(surface);
                if (flip) canvas.scale(-1, 1, getWidth() / 2f, 0);
                Path path = new Path();
                path.moveTo(0, 0);
                path.lineTo(r + lap, 0);
                path.arcTo(new RectF(lap, 0, 2 * r + lap, 2 * r), 270, -90);
                path.lineTo(0, r);
                path.close();
                canvas.drawPath(path, paint);
            }
        };
        if (inward) {
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams((int) r + lap, (int) r);
            at.gravity = flip ? Gravity.RIGHT : Gravity.LEFT;
            at.leftMargin = at.rightMargin = width - lap;
            host.addView(flare, at);
        }

        head = new LinearLayout(activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(px(16), px(16), px(16), px(4));
        title = label("Bookmarks", 28, text);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setPadding(px(6), 0, 0, px(14));
        title.setVisibility(flag("title", true) ? View.VISIBLE : View.GONE);
        head.addView(title);
        search = new EditText(activity);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(text);
        search.setHintTextColor(soft);
        search.setHint("Search bookmarks");
        search.setPadding(px(16), 0, px(16), 0);
        search.setBackground(round(rowColor, corner));
        Drawable glass = icon("M10 4a6M15 15l5 5", soft);
        glass.setBounds(0, 0, px(20), px(20));
        search.setCompoundDrawablesRelative(glass, null, null, null);
        search.setCompoundDrawablePadding(px(10));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { render(); }
            public void afterTextChanged(Editable s) {}
        });
        head.addView(search, new LinearLayout.LayoutParams(-1, px(48)));
        panel.addView(head);

        back = new LinearLayout(activity);
        back.setGravity(Gravity.CENTER_VERTICAL);
        back.setPadding(px(12), px(14), px(16), px(2));
        back.addView(round("M19 12H5M11 6l-6 6l6 6", "Back", () -> {
            page = "folders".equals(page) ? "settings" : null;
            render();
        }));
        TextView heading = label("Customize", 22, text);
        heading.setPadding(px(12), 0, 0, 0);
        back.addView(heading);
        panel.addView(back);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(px(16), 0, px(16), px(12));
        scroll.addView(list);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        foot = new LinearLayout(activity);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPadding(px(16), px(10), px(16), px(14));
        View add = addButton();
        foot.addView(add, new LinearLayout.LayoutParams(0, px(48), 1));
        View all = round("M7 4h10v16l-5-4l-5 4z", "View all bookmarks", () -> link("urls_bookmarks"));
        View edit = round("M4 7h9M17 7h3M15 5v4M4 17h3M11 17h9M9 15v4", "Customize",
                () -> open("settings"));
        ((LinearLayout.LayoutParams) all.getLayoutParams()).leftMargin = px(8);
        ((LinearLayout.LayoutParams) edit.getLayoutParams()).leftMargin = px(8);
        viewAll = all;
        View full = round("M4 9V4h5M15 4h5v5M20 15v5h-5M9 20H4v-5", "Full screen", () -> {
            settle(false);
            Immersive.set(activity, true, true);
        });
        ((LinearLayout.LayoutParams) full.getLayoutParams()).leftMargin = px(8);
        foot.addView(full);
        foot.addView(all);
        foot.addView(edit);
        panel.addView(foot);

        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(-1, -1);
        if (!home) {
            place.topMargin = top - (underBar ? 1 : 0);
            place.bottomMargin = bottom;
        }
        root.addView(host, place);
        progress = 0;
        folder = null;
        page = null;
        render();
        show(0);
        load();
    }

    private TextView label(String value, int size, int color) {
        TextView v = new TextView(activity);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        return v;
    }

    /** A tonal "Add" button that squeezes, squares off and springs back. */
    private View addButton() {
        LinearLayout add = new LinearLayout(activity);
        add.setGravity(Gravity.CENTER);
        add.setContentDescription("Add");
        boolean night = Reflect.night(activity);
        int tertiary = FirefoxMods.themed(activity, night ? android.R.color.system_accent3_200
                : android.R.color.system_accent3_500, night ? 0xFFFFB0C8 : 0xFFD0457A);
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {primary, tertiary});
        shape.setCornerRadius(corner * dp);
        add.setBackground(press(shape));
        ImageView plus = new ImageView(activity);
        plus.setImageDrawable(icon("M12 6v12M6 12h12", onPrimary));
        add.addView(plus, new LinearLayout.LayoutParams(px(22), px(22)));
        TextView words = label("Add", 15, onPrimary);
        words.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        words.setPadding(px(8), 0, 0, 0);
        add.addView(words);
        add.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            boolean down = action == MotionEvent.ACTION_DOWN;
            if (down || action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                shape.setCornerRadius((down ? corner * 0.6f : corner) * dp);
                v.animate().scaleX(down ? 0.93f : 1).scaleY(down ? 0.93f : 1).setDuration(220)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(3));
            }
            return false;
        });
        add.setOnClickListener(v -> {
            plus.setRotation(0);
            plus.animate().rotation(90).setDuration(300).setInterpolator(Motion.EASE);
            addSheet();
        });
        return add;
    }

    /** A round tonal icon button. */
    private View round(String data, String name, Runnable action) {
        ImageView v = new ImageView(activity);
        v.setImageDrawable(icon(data, onTonal));
        v.setScaleType(ImageView.ScaleType.CENTER);
        v.setContentDescription(name);
        v.setBackground(press(round(header, corner)));
        v.setOnClickListener(x -> action.run());
        v.setLayoutParams(new LinearLayout.LayoutParams(px(48), px(48)));
        return v;
    }

    /** Line icons on a 24 grid: M, L, l, H, h, V, v, z, and "a" for a circle below the point. */
    private Drawable icon(String data, int color) {
        Path path = new Path();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("([MLlHhVvaz])([^MLlHhVvaz]*)")
                .matcher(data);
        float x = 0, y = 0;
        while (m.find()) {
            float[] n = new float[2];
            java.util.regex.Matcher number = java.util.regex.Pattern
                    .compile("-?\\d*\\.?\\d+").matcher(m.group(2));
            for (int i = 0; i < n.length && number.find(); i++) {
                n[i] = Float.parseFloat(number.group());
            }
            switch (m.group(1)) {
                case "M": path.moveTo(x = n[0], y = n[1]); continue;
                case "L": x = n[0]; y = n[1]; break;
                case "l": x += n[0]; y += n[1]; break;
                case "H": x = n[0]; break;
                case "h": x += n[0]; break;
                case "V": y = n[0]; break;
                case "v": y += n[0]; break;
                case "a": path.addCircle(x, y + n[0], n[0], Path.Direction.CW); continue;
                default: path.close(); continue;
            }
            path.lineTo(x, y);
        }
        ShapeDrawable d = new ShapeDrawable(
                new android.graphics.drawable.shapes.PathShape(path, 24, 24));
        Paint p = d.getPaint();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        d.setIntrinsicWidth(px(22));
        d.setIntrinsicHeight(px(22));
        return d;
    }

    // ---- Contents ----

    private static final String FOLDER = "M3 6h6l2 2h10v11H3z";
    private static final String STAR =
            "M12 4l2.4 5l5.6 .8l-4 3.9l1 5.5l-5-2.7l-5 2.7l1-5.5l-4-3.9l5.6-.8z";
    private static final String NEXT = "M10 7l5 5l-5 5";

    private void render() {
        if (list == null) return;
        list.removeAllViews();
        group.clear();
        if (standalone) {
            if ("folders".equals(page)) {
                row("M19 12H5M11 6l-6 6l6 6", "Back", null, null, () -> open("settings"));
                chooseFolders();
            } else {
                settings();
            }
            seal();
            return;
        }
        String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        boolean customizing = page != null && query.isEmpty();
        if (!flag("bookmarks", true)) query = "";
        head.setVisibility(customizing ? View.GONE : View.VISIBLE);
        back.setVisibility(customizing ? View.VISIBLE : View.GONE);
        foot.setVisibility(customizing ? View.GONE : View.VISIBLE);
        boolean marks = flag("bookmarks", true);
        if (!marks) folder = null;
        search.setVisibility(marks ? View.VISIBLE : View.GONE);
        viewAll.setVisibility(marks ? View.VISIBLE : View.GONE);
        title.setText(marks ? "Bookmarks" : flag("tabs", true) ? "Tabs" : "Favorites");
        String now = page + "/" + folder;
        if (!now.equals(shownPage) && progress == 1) {
            list.setAlpha(0);
            list.setTranslationX(24 * dp);
            list.animate().alpha(1).translationX(0).setDuration(260)
                    .setInterpolator(Motion.EASE).start();
        }
        shownPage = now;
        if (customizing) {
            if ("folders".equals(page)) chooseFolders();
            else settings();
        } else if (!query.isEmpty()) {
            section("Results");
            int count = 0;
            for (Item i : all()) {
                if (!i.folder && !isHidden(i)
                        && (i.title + " " + i.url).toLowerCase(Locale.ROOT).contains(query)) {
                    link(i);
                    if (++count == 60) break;
                }
            }
            if (count == 0) note("No bookmarks match");
        } else if ("starred".equals(folder)) {
            upRow("Starred", null);
            for (Item i : saved("star")) link(i);
            if (saved("star").isEmpty()) note("Tap Add to keep a page here");
        } else if (folder != null) {
            Item current = byId(folder);
            String up = current == null ? null : current.parent;
            upRow(current == null ? "Folder" : current.title,
                    up == null || up.startsWith("root") ? null : up);
            for (Item i : bookmarks) {
                if (folder.equals(i.parent) && !isHidden(i)) entry(i);
            }
        } else {
            if (flag("favorites", true)) favorites();
            if (marks) {
                section("Folders");
                if (flag("starred", true)) {
                    row(STAR, "Starred", null, chevron(), () -> { folder = "starred"; render(); });
                }
                for (Item i : bookmarks) {
                    if (i.folder && !isHidden(i) && !duplicate(i)
                            && (builtIn(i.id) != null || builtIn(i.parent) != null)) entry(i);
                }
                if (flag("recent", false)) {
                    List<Item> recent = new ArrayList<>();
                    for (Item i : bookmarks) if (!i.folder && !isHidden(i)) recent.add(i);
                    Collections.sort(recent, (a, b) -> Long.compare(b.added, a.added));
                    section("Recent");
                    for (Item i : recent.subList(0, Math.min(8, recent.size()))) link(i);
                }
            }
            if (flag("tabs", true)) tabs();
        }
        seal();
    }

    /** An imported folder with the same name as one of Firefox's own, such as "Other Bookmarks". */
    private boolean duplicate(Item item) {
        if (builtIn(item.id) != null) return false;
        for (Item i : bookmarks) {
            if (builtIn(i.id) != null && i.title.equalsIgnoreCase(item.title)) return true;
        }
        return false;
    }

    // ---- Open tabs ----

    private void tabs() {
        section("Tabs");
        for (Tabs.Tab tab : Tabs.visible()) {
            ImageView close = new ImageView(activity);
            close.setImageDrawable(icon("M7 7l10 10M17 7l-10 10", soft));
            close.setScaleType(ImageView.ScaleType.CENTER);
            close.setContentDescription("Close tab");
            close.setBackground(press(round(Color.TRANSPARENT, 18)));
            close.setLayoutParams(new LinearLayout.LayoutParams(px(32), px(32)));
            // A private site's address is never sent to an icon service or saved to disk.
            View lead = tab.home() || tab.isPrivate ? symbol("M4 6h16v12H4zM4 10h16")
                    : tile(tab.url, 22, 7);
            String name = tab.home() ? "New tab" : tab.title.isEmpty() ? tab.url : tab.title;
            View row = addRow(lead, name, null, close, () -> {
                settle(false);
                Tabs.select(activity, tab.id);
            });
            compact(row);
            if (tab.selected) row.setTag(Boolean.TRUE);
            close.setOnClickListener(v -> closeTab(row, tab));
        }
        compact(row("M12 6v12M6 12h12", "New tab", null, null, () -> {
            Tabs.create();
            link("home");
        }));
    }

    private void closeTab(View row, Tabs.Tab tab) {
        row.setEnabled(false);
        row.animate().alpha(0).translationX(-row.getWidth() / 2f).setDuration(180)
                .setInterpolator(Motion.EASE).withEndAction(() -> {
            if (!Tabs.close(tab.id)) {
                say("Could not close the tab");
            } else if (tab.selected && !home) {
                // Show whichever tab Firefox picked next, or the homepage.
                String next = Tabs.selectedId();
                if (next != null) Tabs.select(activity, next);
                else link("home");
            }
            render();
        }).start();
    }

    /** Rounds the rows since the last heading into one Material group. */
    private void seal() {
        // The settings screen groups its cards as Firefox's settings do.
        float outer = (standalone ? 16 : corner) * dp;
        float inner = (standalone ? 2 : Math.min(5, corner)) * dp;
        for (int n = 0; n < group.size(); n++) {
            float t = n == 0 ? outer : inner, b = n == group.size() - 1 ? outer : inner;
            GradientDrawable shape = round(Boolean.TRUE.equals(group.get(n).getTag())
                    ? mix(rowColor, primary, 0.22f) : rowColor, 0);
            shape.setCornerRadii(new float[] {t, t, t, t, b, b, b, b});
            group.get(n).setBackground(press(shape));
        }
        group.clear();
    }

    private void section(String name) {
        seal();
        TextView v = label(name, standalone ? 14 : 13, primary);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setPadding(px(8), px(18), 0, px(8));
        list.addView(v);
    }

    private void note(String message) {
        TextView v = label(message, 13, soft);
        v.setSingleLine(false);
        v.setPadding(px(8), px(12), px(8), px(12));
        list.addView(v);
    }

    private View symbol(String data) {
        ImageView v = new ImageView(activity);
        v.setImageDrawable(icon(data, primary));
        return v;
    }

    private View chevron() {
        ImageView v = new ImageView(activity);
        v.setImageDrawable(icon(NEXT, soft));
        return v;
    }

    private View addRow(View lead, String name, String detail, View end, Runnable action) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(px(standalone ? 22 : 14), px(standalone ? 12 : 6),
                px(standalone ? 20 : 14), px(standalone ? 12 : 6));
        row.setMinimumHeight(px(detail != null ? 68 : flag("small", true) ? 50 : 58));
        if (lead != null) row.addView(lead);
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPadding(lead == null ? px(4) : px(14), 0, px(8), 0);
        // Settings rows use Firefox's own sizes; the bookmark list stays compact.
        boolean setting = standalone || "settings".equals(page) || "folders".equals(page);
        words.addView(label(name, setting ? 16 : 15, text));
        if (detail != null) {
            TextView second = label(detail, setting ? 14 : 12, soft);
            second.setSingleLine(false);
            words.addView(second);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        if (end != null) row.addView(end);
        row.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, -2);
        at.topMargin = px(2);
        list.addView(row, at);
        group.add(row);
        return row;
    }

    private View row(String data, String name, String detail, View end, Runnable action) {
        return addRow(data == null ? null : symbol(data), name, detail, end, action);
    }

    private void upRow(String name, String parent) {
        section(name);
        row("M19 12H5M11 6l-6 6l6 6", "Back", null, null, () -> {
            folder = parent;
            render();
        });
    }

    private void entry(Item i) {
        if (i.folder) {
            row(FOLDER, i.title, null, chevron(), () -> { folder = i.id; render(); })
                    .setOnLongClickListener(v -> {
                        menu(i);
                        return true;
                    });
        } else {
            link(i);
        }
    }

    private void link(Item i) {
        addRow(tile(i.url, flag("small", true) ? 28 : 36, 9), i.title, null, null, () -> visit(i.url))
                .setOnLongClickListener(v -> {
                    menu(i);
                    return true;
                });
    }

    private void favorites() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(px(8), px(8), px(8), px(8));
        card.setBackground(round(rowColor, corner));
        LinearLayout heading = new LinearLayout(activity);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = label("Quick Favorites", 14, text);
        name.setPadding(px(8), 0, 0, 0);
        heading.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        View plus = round("M12 6v12M6 12h12", "Add favorite", this::addFavorite);
        plus.setLayoutParams(new LinearLayout.LayoutParams(px(36), px(36)));
        heading.addView(plus);
        card.addView(heading);
        boolean small = flag("small", true), names = flag("names", true);
        int columns = small ? 5 : 4;
        List<Item> items = saved("fav");
        LinearLayout line = null;
        for (int n = 0; n < items.size(); n++) {
            if (n % columns == 0) card.addView(line = new LinearLayout(activity));
            Item i = items.get(n);
            LinearLayout cell = new LinearLayout(activity);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(0, px(8), 0, px(4));
            cell.setContentDescription(i.title);
            cell.addView(tile(i.url, small ? 42 : 52, small ? 14 : 18));
            if (names) {
                TextView under = label(i.title, 11, soft);
                under.setGravity(Gravity.CENTER);
                under.setPadding(px(2), px(4), px(2), 0);
                cell.addView(under, -1, -2);
            }
            cell.setOnClickListener(v -> visit(i.url));
            cell.setOnLongClickListener(v -> {
                menu(i);
                return true;
            });
            line.addView(cell, new LinearLayout.LayoutParams((width - px(48)) / columns, -2));
        }
        if (items.isEmpty()) {
            TextView empty = label("Tap + to add a site", 13, soft);
            empty.setPadding(px(8), px(10), px(8), px(10));
            card.addView(empty);
        }
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, -2);
        at.topMargin = px(12);
        list.addView(card, at);
    }

    // ---- Switches ----

    /** A Material 3 switch in the picked colors. */
    private final class Toggle extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float at;

        Toggle(boolean on) {
            super(activity);
            at = on ? 1 : 0;
            setLayoutParams(new LinearLayout.LayoutParams(px(52), px(32)));
        }

        void set(boolean on) {
            ValueAnimator a = ValueAnimator.ofFloat(at, on ? 1 : 0).setDuration(220);
            a.setInterpolator(Motion.EASE);
            a.addUpdateListener(v -> {
                at = (float) v.getAnimatedValue();
                invalidate();
            });
            a.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float h = getHeight(), w = getWidth();
            int edge = mix(rowColor, text, 0.45f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(mix(rowColor, primary, at));
            canvas.drawRoundRect(0, 0, w, h, h / 2, h / 2, paint);
            if (at < 0.5f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * dp);
                paint.setColor(edge);
                canvas.drawRoundRect(dp, dp, w - dp, h - dp, h / 2, h / 2, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            paint.setColor(mix(edge, onPrimary, at));
            canvas.drawCircle(h / 2 + (w - h) * at, h / 2, (8 + 4 * at) * dp, paint);
        }
    }

    private void toggle(String name, String detail, String key, boolean usual) {
        Toggle knob = new Toggle(flag(key, usual));
        row(null, name, detail, knob, () -> {
            boolean on = !flag(key, usual);
            activity.getSharedPreferences(PREFS, 0).edit().putBoolean(key, on).apply();
            knob.set(on);
            if (key.equals("title") && title != null) title.setVisibility(on ? View.VISIBLE : View.GONE);
            if (key.equals("high")) root.invalidate();
            if (key.equals("right")) {
                if (!standalone) settle(false);
                root.invalidate();
            }
        });
    }

    private void settings() {
        // Inside the sidebar the real thing is already showing.
        if (standalone) list.addView(new Mock(activity, Mock.SIDEBAR), new LinearLayout.LayoutParams(-1, px(420)));
        section("General");
        toggle("Sidebar", "Swipe in from the screen edge", "enabled", true);
        section("Appearance");
        toggle("Small icons", "Five favorites in a row", "small", true);
        toggle("Icon names", "Show a name under each favorite", "names", true);
        toggle("Sidebar title", null, "title", true);
        toggle("Icon background", "A tinted square behind each site icon", "icon_back", false);
        section("Show");
        toggle("Quick Favorites", null, "favorites", true);
        toggle("Bookmarks", "Search and folders", "bookmarks", true);
        toggle("Open tabs", "A list of your tabs below the bookmarks", "tabs", true);
        toggle("Starred", "Pages you saved as Starred", "starred", true);
        toggle("Recent bookmarks", null, "recent", false);
        row(null, "Folders", "Choose which ones appear", chevron(), () -> open("folders"));
        section("Gesture");
        toggle("Open from the right", "Swipe in from the right edge", "right", false);
        toggle("Messages", "Short notes after you add or remove something", "messages", true);
        toggle("Swipe higher up", "Open from nearer the top of the screen", "high", false);
        section("Reset");
        row(null, "Show hidden items", null, null, () -> {
            activity.getSharedPreferences(PREFS, 0).edit().remove("hidden").apply();
            say("Hidden items are back");
        });
        row(null, "Restore starting favorites", null, null, () -> {
            activity.getSharedPreferences(PREFS, 0).edit().remove("fav").apply();
            open(null);
        });
        section("Firefox");
        row(null, "Sync", null, chevron(), () -> link("turn_on_sync"));
        row(null, "Firefox settings", null, chevron(), () -> link("settings"));
    }

    private void chooseFolders() {
        section("Folders to show");
        Set<String> ids = hidden();
        for (Item i : bookmarks) {
            if (!i.folder || duplicate(i)) continue;
            Item up = byId(i.parent);
            Toggle knob = new Toggle(!ids.contains(i.id));
            row(null, i.title, up == null ? null : "In " + up.title, knob, () -> {
                Set<String> now = hidden();
                boolean show = now.remove(i.id);
                if (!show) now.add(i.id);
                activity.getSharedPreferences(PREFS, 0).edit().putStringSet("hidden", now).apply();
                knob.set(show);
            });
        }
    }

    // ---- Site icons ----

    /** The site's icon on a tonal square, or its first letter until the icon arrives. */
    private View tile(String url, int size, int radius) {
        String site = Uri.parse(url).getHost();
        String key = site == null ? url : site;
        String shown = key.startsWith("www.") ? key.substring(4) : key;
        TextView letter = label(shown.isEmpty() ? "?" : shown.substring(0, 1).toUpperCase(),
                size / 3 + 3, onTonal);
        letter.setGravity(Gravity.CENTER);
        ImageView image = new ImageView(activity);
        boolean backed = flag("icon_back", false);
        int pad = backed ? px(size / 6f) : px(size / 20f);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // Square icons get the same soft corners as the rest.
        image.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline o) {
                int w = v.getWidth() - 2 * v.getPaddingLeft(), h = v.getHeight() - 2 * v.getPaddingTop();
                o.setRoundRect(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingLeft() + w,
                        v.getPaddingTop() + h, Math.min(w, h) * 0.24f);
            }
        });
        image.setClipToOutline(true);
        image.setPadding(pad, pad, pad, pad);
        FrameLayout tile = new FrameLayout(activity);
        tile.setBackground(round(header, radius));
        tile.addView(letter, -1, -1);
        tile.addView(image, -1, -1);
        tile.setLayoutParams(new LinearLayout.LayoutParams(px(size), px(size)));
        Runnable apply = () -> {
            Bitmap icon = ICONS.get(key);
            if (icon == null) return;
            image.setImageBitmap(icon);
            if (!backed) tile.setBackground(null);
            letter.setVisibility(View.INVISIBLE);
        };
        if (ICONS.containsKey(key)) {
            apply.run();
        } else if (site != null) {
            // Every tile waiting for this site is told, not only the first one.
            List<Runnable> waiting = WAITING.get(key);
            if (waiting != null) {
                waiting.add(apply);
            } else {
                WAITING.put(key, waiting = new ArrayList<>());
                waiting.add(apply);
                File store = new File(activity.getCacheDir(), "fxmods_icons");
                NET.execute(() -> {
                    Bitmap got = siteIcon(store, key);
                    main.post(() -> {
                        ICONS.put(key, got);
                        List<Runnable> told = WAITING.remove(key);
                        if (told != null) for (Runnable one : told) one.run();
                    });
                });
            }
        }
        return tile;
    }

    /** From disk, else from the site itself, else from DuckDuckGo's icon service. */
    private static Bitmap siteIcon(File store, String host) {
        File saved = new File(store, host + ".png");
        Bitmap icon = BitmapFactory.decodeFile(saved.getPath());
        if (icon != null) return icon;
        String site = "https://" + host;
        if (host.endsWith("github.com")) {
            icon = fetch("https://avatars.githubusercontent.com/u/9919?s=128");
        }
        if (icon == null) icon = fetch(site + "/apple-touch-icon.png");
        if (icon == null) {
            byte[] html = download(site + "/", 300_000);
            if (html != null) {
                java.util.regex.Matcher link = java.util.regex.Pattern
                        .compile("(?i)<link\\b[^>]*rel=[\"']?[^\"'>]*icon[^>]*>")
                        .matcher(new String(html, java.nio.charset.StandardCharsets.UTF_8));
                while (icon == null && link.find()) {
                    java.util.regex.Matcher href = java.util.regex.Pattern
                            .compile("(?i)href=[\"']?([^\"' >]+)").matcher(link.group());
                    if (!href.find() || href.group(1).contains(".svg")) continue;
                    try {
                        icon = fetch(new URL(new URL(site + "/"), href.group(1)).toString());
                    } catch (java.net.MalformedURLException ignored) {
                        // Try the next one.
                    }
                }
            }
        }
        if (icon == null) icon = fetch(site + "/favicon.ico");
        if (icon == null) icon = fetch("https://icons.duckduckgo.com/ip3/" + host + ".ico");
        if (icon != null) {
            store.mkdirs();
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(saved)) {
                icon.compress(Bitmap.CompressFormat.PNG, 100, out);
            } catch (java.io.IOException e) {
                saved.delete();
            }
        }
        return icon;
    }

    private static byte[] download(String address, int limit) {
        if (!address.startsWith("https://")) return null;
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            // Some sites turn away requests that don't look like a browser.
            c.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Android 14; Mobile; rv:140.0) Gecko/140.0 Firefox/140.0");
            try (InputStream in = c.getInputStream()) {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] part = new byte[8192];
                for (int n; out.size() < limit && (n = in.read(part)) > 0; ) out.write(part, 0, n);
                return out.toByteArray();
            } finally {
                c.disconnect();
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap fetch(String address) {
        byte[] data = download(address, 2_000_000);
        if (data == null) return null;
        Bitmap b = BitmapFactory.decodeByteArray(data, 0, data.length);
        return b == null || b.getWidth() <= 192 ? b : Bitmap.createScaledBitmap(b, 128, 128, true);
    }

    // ---- Actions ----

    private void visit(String url) {
        settle(false);
        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .setPackage(activity.getPackageName()));
    }

    /** Opens one of Firefox's own screens. The scheme differs between release channels. */
    private void link(String screen) {
        if (!standalone) settle(false);
        for (String scheme : new String[] {"firefox", "fenix-nightly", "firefox-beta", "fenix"}) {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(scheme + "://" + screen)).setPackage(activity.getPackageName()));
                return;
            } catch (android.content.ActivityNotFoundException ignored) {
                // Try the next channel's scheme.
            }
        }
    }

    private static void compact(View row) {
        row.setMinimumHeight((int) (40 * row.getResources().getDisplayMetrics().density));
        row.setPadding(row.getPaddingLeft(), 0, row.getPaddingRight(), 0);
    }

    /** A Material bottom sheet asking where to keep the open page. */
    private void addSheet() {
        String[] page = ShareRow.page();
        if (page == null) {
            say("Open a website first");
            return;
        }
        String url = page[0], name = page[1].isEmpty() ? page[0] : page[1];
        android.app.Dialog sheet = new android.app.Dialog(activity);
        sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(16), px(12), px(16), px(20));
        GradientDrawable back = round(surface, 0);
        float r = corner * dp;
        back.setCornerRadii(new float[] {r, r, r, r, 0, 0, 0, 0});
        box.setBackground(back);
        View handle = new View(activity);
        handle.setBackground(round(soft, 2));
        LinearLayout.LayoutParams bar = new LinearLayout.LayoutParams(px(32), px(4));
        bar.gravity = Gravity.CENTER_HORIZONTAL;
        box.addView(handle, bar);
        TextView heading = label("Add this page to", 20, text);
        heading.setPadding(px(8), px(16), 0, px(2));
        box.addView(heading);
        TextView which = label(name, 13, soft);
        which.setPadding(px(8), 0, px(8), px(12));
        box.addView(which);
        option(box, sheet, "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z", "Quick Favorites",
                true, false, () -> change("fav", new Item(name, url), true));
        option(box, sheet, "M12 4v16M4 12h16", "Home shortcuts", false, false,
                () -> addShortcut(name, url));
        option(box, sheet, STAR, "Starred", false, false,
                () -> change("star", new Item(name, url), true));
        option(box, sheet, "M7 4h10v16l-5-4l-5 4z", "Bookmarks", false, true,
                () -> bookmarkSheet(name, url));
        sheet.setContentView(box);
        Window window = sheet.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM);
        window.setLayout(Math.min(root.getWidth(), px(520)), -2);
        window.setWindowAnimations(android.R.style.Animation_InputMethod);
        sheet.show();
    }

    private void option(LinearLayout box, android.app.Dialog sheet, String data, String name,
            boolean first, boolean last, Runnable action) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(px(18), 0, px(18), 0);
        row.addView(symbol(data));
        TextView words = label(name, 16, text);
        words.setPadding(px(16), 0, 0, 0);
        row.addView(words);
        GradientDrawable shape = round(rowColor, 0);
        float t = (first ? corner : Math.min(5, corner)) * dp,
                b = (last ? corner : Math.min(5, corner)) * dp;
        shape.setCornerRadii(new float[] {t, t, t, t, b, b, b, b});
        row.setBackground(press(shape));
        row.setOnClickListener(v -> {
            sheet.dismiss();
            action.run();
        });
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1, px(56));
        at.topMargin = px(2);
        box.addView(row, at);
    }

    /** Firefox's shortcuts live in an ordinary database of its own. */
    private void addShortcut(String name, String url) {
        DISK.execute(() -> {
            String message = "Added to shortcuts";
            File file = activity.getDatabasePath("top_sites");
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null,
                    SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) {
                try (Cursor c = db.rawQuery("SELECT 1 FROM top_sites WHERE url = ?",
                        new String[] {url})) {
                    if (c.moveToFirst()) message = "Already in shortcuts";
                }
                if (message.startsWith("Added")) {
                    android.content.ContentValues row = new android.content.ContentValues();
                    row.put("title", name);
                    row.put("url", url);
                    row.put("is_default", 0);
                    row.put("created_at", System.currentTimeMillis());
                    db.insertOrThrow("top_sites", null, row);
                }
            } catch (RuntimeException e) {
                android.util.Log.w("FirefoxMods", "Could not add the shortcut", e);
                message = "Could not add the shortcut";
            }
            String told = message;
            main.post(() -> say(told));
        });
    }

    private static Object places;

    /** Called by the patch when Firefox opens its bookmark and history database. */
    public static void places(Object api) {
        places = api;
    }

    /** A Material You note inside the window: no app icon, and it can be turned off. */
    private void say(String message) {
        if (!flag("messages", true)) return;
        boolean night = Reflect.night(activity);
        TextView v = new TextView(activity);
        v.setText(message);
        v.setTextSize(14);
        v.setTextColor(Reflect.system(activity, night ? "system_accent1_100"
                : "system_accent1_900", night ? 0xFFEADDFF : 0xFF21005D));
        v.setPadding(px(20), px(12), px(20), px(12));
        v.setBackground(round(Reflect.system(activity, night ? "system_accent2_800"
                : "system_accent2_100", night ? 0xFF332D41 : 0xFFE8DEF8),
                activity.getSharedPreferences("firefox_mods", 0).getInt("corners", 24)));
        v.setElevation(24 * dp);
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(-2, -2,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        at.bottomMargin = px(112);
        root.addView(v, at);
        v.setAlpha(0);
        v.setTranslationY(16 * dp);
        v.animate().alpha(1).translationY(0).setDuration(250).setInterpolator(Motion.EASE);
        main.postDelayed(() -> v.animate().alpha(0).setDuration(200)
                .withEndAction(() -> root.removeView(v)), 2200);
    }

    /** Name and folder for a new bookmark, with the option of a new folder. */
    private void bookmarkSheet(String name, String url) {
        List<String> ids = new ArrayList<>(), names = new ArrayList<>();
        for (Item i : bookmarks) {
            if (i.folder && i.id != null) {
                ids.add(i.id);
                names.add(i.title);
            }
        }
        if (!ids.contains("mobile______")) {
            ids.add(0, "mobile______");
            names.add(0, "Mobile Bookmarks");
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(24), px(8), px(24), 0);
        EditText title = new EditText(activity), fresh = new EditText(activity);
        title.setSingleLine(true);
        title.setText(name);
        title.setHint("Name");
        fresh.setSingleLine(true);
        fresh.setHint("New folder inside it (optional)");
        Spinner folders = new Spinner(activity);
        folders.setAdapter(new ArrayAdapter<>(activity,
                android.R.layout.simple_spinner_dropdown_item, names));
        folders.setSelection(Math.max(0, ids.indexOf("mobile______")));
        box.addView(title);
        box.addView(folders, new LinearLayout.LayoutParams(-1, px(52)));
        box.addView(fresh);
        Popups.show(new android.app.AlertDialog.Builder(activity).setTitle("Add bookmark").setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, which) -> addBookmark(
                        title.getText().toString().trim(), url,
                        ids.get(folders.getSelectedItemPosition()),
                        fresh.getText().toString().trim())).create());
    }

    /** Through Mozilla's own library, so syncing and the bookmark screens stay right. */
    private void addBookmark(String name, String url, String parent, String newFolder) {
        Object api = places;
        DISK.execute(() -> {
            String message = "Could not add the bookmark. Open Bookmarks once, then try again";
            try {
                for (java.lang.reflect.Method get : api.getClass().getMethods()) {
                    if (!get.getName().equals("getWriter")
                            || !get.getReturnType().getName().endsWith("PlacesWriterConnection")) {
                        continue;
                    }
                    Object writer = get.invoke(api);
                    java.lang.reflect.Method item = null, folder = null;
                    for (java.lang.reflect.Method m : writer.getClass().getMethods()) {
                        if (m.getName().startsWith("createBookmarkItem")
                                && m.getParameterTypes().length == 4) item = m;
                        if (m.getName().startsWith("createFolder")
                                && m.getParameterTypes().length == 3) folder = m;
                    }
                    String into = parent;
                    if (!newFolder.isEmpty() && folder != null) {
                        into = (String) folder.invoke(writer, parent, newFolder, null);
                    }
                    if (item != null) {
                        item.invoke(writer, into, url, name, null);
                        message = "Added to bookmarks";
                    }
                }
            } catch (Exception e) {
                android.util.Log.w("FirefoxMods", "Could not add the bookmark", e);
            }
            String told = message;
            main.post(() -> {
                say(told);
                load();
            });
        });
    }

    /** The sidebar's own lists, stored as [title, url] pairs. */
    private List<Item> saved(String key) {
        String start = "[]";
        if (key.equals("fav")) {
            start = "[[\"Wikipedia\",\"https://wikipedia.org\"],[\"GitHub\",\"https://github.com\"],"
                    + "[\"Reddit\",\"https://www.reddit.com\"],[\"YouTube\",\"https://youtube.com\"],"
                    + "[\"MDN Web Docs\",\"https://developer.mozilla.org\"],"
                    + "[\"StackOverflow\",\"https://stackoverflow.com\"],"
                    + "[\"NYTimes\",\"https://www.nytimes.com\"],"
                    + "[\"DuckDuckGo\",\"https://duckduckgo.com\"]]";
        }
        List<Item> items = new ArrayList<>();
        try {
            JSONArray all = new JSONArray(
                    activity.getSharedPreferences(PREFS, 0).getString(key, start));
            for (int i = 0; i < all.length(); i++) {
                items.add(new Item(all.getJSONArray(i).getString(0), all.getJSONArray(i).getString(1)));
            }
        } catch (org.json.JSONException e) {
            android.util.Log.w("FirefoxMods", "Could not read the sidebar's list", e);
        }
        return items;
    }

    private void change(String key, Item item, boolean add) {
        JSONArray out = new JSONArray();
        for (Item i : saved(key)) {
            if (!i.url.equals(item.url)) out.put(new JSONArray().put(i.title).put(i.url));
        }
        if (add) out.put(new JSONArray().put(item.title).put(item.url));
        activity.getSharedPreferences(PREFS, 0).edit().putString(key, out.toString()).apply();
        say((add ? "Added to " : "Removed from ")
                + (key.equals("fav") ? "favorites" : "Starred"));
        render();
    }

    /**
     * Reads Firefox's bookmarks from a copy. The live database is never opened here: a second
     * SQLite in the same process can drop Firefox's file locks. "cp" runs in its own process.
     */
    private void load() {
        DISK.execute(() -> {
            File from = new File(activity.getFilesDir(), "places.sqlite");
            if (!from.exists()) return;
            File dir = new File(activity.getCacheDir(), "fxmods_sidebar");
            dir.mkdirs();
            File copy = new File(dir, "places.copy");
            List<Item> found = new ArrayList<>();
            try {
                for (String end : new String[] {"", "-wal", "-shm"}) {
                    new File(copy.getPath() + end).delete();
                }
                copy(from, copy);
                File wal = new File(from.getPath() + "-wal");
                if (wal.exists()) copy(wal, new File(copy.getPath() + "-wal"));
                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(copy.getPath(), null,
                        SQLiteDatabase.OPEN_READWRITE
                                | SQLiteDatabase.NO_LOCALIZED_COLLATORS);
                     Cursor c = db.rawQuery("SELECT b.guid, p.guid, b.type, b.title, h.url,"
                             + " b.dateAdded FROM moz_bookmarks b"
                             + " JOIN moz_bookmarks p ON p.id = b.parent"
                             + " LEFT JOIN moz_places h ON h.id = b.fk"
                             + " WHERE b.type IN (1, 2) ORDER BY b.parent, b.position", null)) {
                    while (c.moveToNext()) {
                        Item i = new Item(c.getString(3), c.getString(4));
                        i.id = c.getString(0);
                        i.parent = c.getString(1);
                        i.folder = c.getInt(2) == 2;
                        i.added = c.getLong(5);
                        if (builtIn(i.id) != null) i.title = builtIn(i.id);
                        if (i.title == null || i.title.isEmpty()) i.title = i.folder ? "Folder" : i.url;
                        if (i.folder || i.url != null) found.add(i);
                    }
                }
                // Leave out empty desktop folders.
                Set<String> used = new HashSet<>();
                for (Item i : found) used.add(i.parent);
                for (Iterator<Item> it = found.iterator(); it.hasNext(); ) {
                    Item i = it.next();
                    if (builtIn(i.id) != null && !i.id.startsWith("mobile") && !used.contains(i.id)) {
                        it.remove();
                    }
                }
            } catch (Exception e) {
                android.util.Log.w("FirefoxMods", "Could not read bookmarks", e);
                return;
            }
            main.post(() -> whenStill(found));
        });
    }

    /** Never rebuilds the list in the middle of a slide, which would drop frames. */
    private void whenStill(List<Item> found) {
        if (running != null && running.isRunning() || progress > 0 && progress < 1) {
            main.postDelayed(() -> whenStill(found), 50);
            return;
        }
        bookmarks = found;
        render();
    }

    private static void copy(File from, File to) throws Exception {
        if (new ProcessBuilder("/system/bin/cp", from.getPath(), to.getPath()).start().waitFor() != 0) {
            throw new java.io.IOException("cp failed");
        }
    }
}

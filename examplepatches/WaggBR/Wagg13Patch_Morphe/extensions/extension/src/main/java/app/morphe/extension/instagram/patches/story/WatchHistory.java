/*
 * Watch history: records the stories, posts, reels and profiles you open (never ads), with cover,
 * author and time, and shows them in a searchable 2-column grid with one tab per type.
 *
 * Where the entry lives:
 *  - Instagram's "gear" menu of the author's main bundle present  -> that menu opens the history by
 *    calling {@link #show(Context)} by reflection, and this class adds nothing to the story "..." menu;
 *  - gear menu absent (this patch applied alone)                    -> a "Watch history" entry is added
 *    to the story "..." menu, right below "Story likes".
 * The gear is detected at runtime (its class exists in the patched app), because the bundles are applied
 * independently and the patcher cannot see across them.
 *
 * Recording entry points, each called from a hook added by WatchHistoryPatch:
 *  - {@link #recordPost(Object)}            feed row bind (Media)
 *  - {@link #onClipsBind(Object)}           reels viewer bind / touch
 *  - {@link #recordStory(Object)}           story marked as consumed (ReelItem)
 *  - {@link #onProfileScreen(Object)}       profile screen resumed (UserDetailFragment)
 */
package app.morphe.extension.wagg13.stories;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SuppressWarnings("unused")
public final class WatchHistory {
    private static final String TAG = "Wagg13WatchHistory";

    public static final String TYPE_POST = "Post";
    public static final String TYPE_STORY = "Story";
    public static final String TYPE_REEL = "Reel";
    public static final String TYPE_PROFILE = "Profile";
    private static final String[] TABS = {TYPE_POST, TYPE_STORY, TYPE_REEL, TYPE_PROFILE};

    /** Class of the main bundle's gear menu; its presence means that menu hosts the history entry. */
    private static final String GEAR_CLASS = "app.morphe.extension.instagram.ui.RexDialogs";

    private static final String PREFS = "wagg13_watch_history";
    private static final String KEY = "entries_v1";
    private static final int MAX_ENTRIES = 300;
    private static final long REPEAT_WINDOW_MS = 15_000L;
    private static final long CLIPS_SCAN_GAP_MS = 500L;
    private static final int ACCENT = 0xFFE94B68;
    private static final int BG = 0xFF000000;
    private static final int SECONDARY = 0xFFA8A8A8;

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "wagg13-watch-history");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> THUMBS = new LruCache<String, Bitmap>(24 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };
    private static final Object LOCK = new Object();
    /** key -> last time it was recorded; keeps a row that rebinds while scrolling from rewriting storage. */
    private static final Map<String, Long> RECENT = new HashMap<>();
    private static long lastClipsScan;

    private WatchHistory() {
    }

    // ------------------------------------------------------------------ patched at build time

    /**
     * Replaced by WatchHistoryPatch with a call to the media's own "is ad" predicate, so ads are never
     * recorded. Without the patch it reports "not an ad".
     */
    static boolean isAdMedia(Object media) {
        return false;
    }

    private static boolean isAd(Object media) {
        try {
            return media != null && isAdMedia(media);
        } catch (Throwable t) {
            return false;
        }
    }

    // ------------------------------------------------------------------ menu wiring

    static String label() {
        return StoryMenuEntries.watchLabel();
    }

    /** True when the main bundle's gear menu is in the app (it then owns the entry). */
    public static boolean isGearPresent() {
        try {
            Class.forName(GEAR_CLASS);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Story "..." menu: adds the entry unless the gear menu already hosts it. */
    public static CharSequence[] addButtons(CharSequence[] items) {
        try {
            if (items == null || isGearPresent()) return items;
            return StoryMenuEntries.insert(items, label(), StoryMenuEntries.RANK_WATCH);
        } catch (Throwable t) {
            Log.e(TAG, "addButtons failed", t);
            return items;
        }
    }

    /** Story "..." menu tap; true when the label was ours. */
    public static boolean buttonAction(CharSequence text, Context context) {
        try {
            if (text == null || !label().contentEquals(text)) return false;
            show(context);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "buttonAction failed", t);
            return false;
        }
    }

    // ------------------------------------------------------------------ recording

    /** Feed row bind: {@code media} is the row's Media. */
    public static void recordPost(Object media) {
        recordMedia(media, TYPE_POST);
    }

    /** Story shown: {@code reelItem} is the ReelItem; its Media sits in field A17 (used for the ad check). */
    public static void recordStory(Object reelItem) {
        if (reelItem == null) return;
        try {
            Application app = application();
            if (app == null) return;
            Object media = StoryLikeHistoryRecorder.readField(reelItem, "A17");
            if (isAd(media)) return;
            String id = StoryLikeHistoryRecorder.text(StoryLikeHistoryRecorder.readField(reelItem, "A1F"));
            if (id.isEmpty() || !firstTime(TYPE_STORY + ":" + id)) return;

            Object user = StoryLikeHistoryRecorder.readField(reelItem, "A1D");
            String username = StoryLikeHistoryRecorder.readUsername(user);
            String name = StoryLikeHistoryRecorder.callString(user, "A7a");
            if (name.isEmpty()) name = username;
            String thumb = StoryLikeHistoryRecorder.imageUrl(reelItem, app);
            boolean video = StoryLikeHistoryRecorder.isVideo(reelItem);
            String link = username.isEmpty() ? "" : "https://www.instagram.com/stories/" + username + "/" + id + "/";
            store(app, TYPE_STORY, id, username, name, thumb, link, video);
        } catch (Throwable t) {
            Log.e(TAG, "recordStory failed", t);
        }
    }

    /** Reels viewer bind or touch: finds the reel on screen and records it. Cheap when nothing changed. */
    public static void onClipsBind(final Object host) {
        try {
            long now = System.currentTimeMillis();
            if (now - lastClipsScan < CLIPS_SCAN_GAP_MS) return;
            lastClipsScan = now;
            View view = host instanceof View ? (View) host : viewField(host);
            if (view == null) return;
            final View target = view;
            target.post(() -> {
                try {
                    Object media = mediaOnScreen(target);
                    if (media != null) recordMedia(media, TYPE_REEL);
                } catch (Throwable t) {
                    Log.w(TAG, "clips scan failed: " + t);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "onClipsBind failed: " + t);
        }
    }

    /** Profile screen resumed. The user may load a moment later, so it is read again after short delays. */
    public static void onProfileScreen(final Object fragment) {
        if (fragment == null) return;
        for (long delay : new long[]{300L, 1200L, 3000L}) {
            MAIN.postDelayed(() -> recordProfileOf(fragment), delay);
        }
    }

    private static void recordProfileOf(Object fragment) {
        try {
            Application app = application();
            if (app == null) return;
            Object user = MediaReflect.find(fragment, MediaReflect.USER, 3);
            if (user == null) return;
            String id = MediaReflect.userId(user);
            String username = MediaReflect.username(user);
            if (id.isEmpty() || username.isEmpty()) return;
            Object session = MediaReflect.find(fragment, MediaReflect.USER_SESSION, 3);
            if (session != null && id.equals(sessionUserId(session))) return; // your own profile
            if (!firstTime(TYPE_PROFILE + ":" + id)) return;
            final String name = MediaReflect.fullName(user);
            final String thumb = MediaReflect.profilePicture(user);
            store(app, TYPE_PROFILE, id, username, name, thumb, "https://www.instagram.com/" + username + "/", false);
        } catch (Throwable t) {
            Log.w(TAG, "recordProfile failed: " + t);
        }
    }

    private static String sessionUserId(Object session) {
        Object id = MediaReflect.call0(session, "getUserId");
        if (!(id instanceof String)) id = StoryLikeHistoryRecorder.readFieldAnywhere(session, "userId");
        return id == null ? "" : String.valueOf(id);
    }

    private static void recordMedia(Object media, String type) {
        if (media == null) return;
        try {
            if (isAd(media)) return;
            final String id = MediaReflect.mediaId(media);
            if (id.isEmpty() || "0".equals(id) || !firstTime(type + ":" + id)) return;
            final Application app = application();
            if (app == null) return;
            // The cheap checks are done; the rest walks objects and goes off the calling thread.
            final Object m = media;
            IO.execute(() -> {
                try {
                    Object user = MediaReflect.userOf(m);
                    String username = user == null ? "" : MediaReflect.username(user);
                    String name = user == null ? "" : MediaReflect.fullName(user);
                    String thumb = MediaReflect.coverUrl(m);
                    boolean video = TYPE_REEL.equals(type) || MediaReflect.hasVideo(m);
                    String code = MediaReflect.shortcode(id);
                    String link = code.isEmpty() ? ""
                            : "https://www.instagram.com/" + (TYPE_REEL.equals(type) ? "reel/" : "p/") + code + "/";
                    if (link.isEmpty() && !username.isEmpty()) link = "https://www.instagram.com/" + username + "/";
                    storeNow(app, type, id, username, name, thumb, link, video);
                } catch (Throwable t) {
                    Log.w(TAG, "recordMedia failed: " + t);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "recordMedia failed: " + t);
        }
    }

    /** True the first time a key is seen in the last {@link #REPEAT_WINDOW_MS}. */
    private static boolean firstTime(String key) {
        long now = System.currentTimeMillis();
        synchronized (RECENT) {
            Long last = RECENT.get(key);
            if (last != null && now - last < REPEAT_WINDOW_MS) return false;
            if (RECENT.size() > 200) RECENT.clear();
            RECENT.put(key, now);
            return true;
        }
    }

    private static View viewField(Object host) {
        if (host == null) return null;
        try {
            for (Class<?> c = host.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!View.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object v = f.get(host);
                    if (v instanceof View) return (View) v;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** The Media shown by the visible part of the screen: first one found in the view tree. */
    private static Object mediaOnScreen(View start) {
        View root = start.getRootView();
        if (root == null) return null;
        return findMedia(root, new IdentityHashMap<Object, Boolean>(), 0);
    }

    private static Object findMedia(Object obj, IdentityHashMap<Object, Boolean> seen, int depth) {
        if (obj == null || depth > 5 || seen.containsKey(obj)) return null;
        seen.put(obj, Boolean.TRUE);
        Class<?> cls = obj.getClass();
        String name = cls.getName();
        if (MediaReflect.MEDIA.equals(name)) return obj;
        if (obj instanceof View) {
            View v = (View) obj;
            if (v.getVisibility() != View.VISIBLE) return null;
            Object tag = v.getTag();
            if (tag != null) {
                Object m = findMedia(tag, seen, depth + 1);
                if (m != null) return m;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    Object m = findMedia(g.getChildAt(i), seen, depth + 1);
                    if (m != null) return m;
                }
            }
        }
        if (name.startsWith("android.") || name.startsWith("java.")) return null;
        try {
            for (Field f : cls.getDeclaredFields()) {
                String ft = f.getType().getName();
                if (f.getType().isPrimitive() || ft.startsWith("java.") || ft.startsWith("android.")) continue;
                if (!MediaReflect.MEDIA.equals(ft) && depth >= 3) continue;
                f.setAccessible(true);
                Object val = f.get(obj);
                if (val == null) continue;
                if (MediaReflect.MEDIA.equals(ft)) return val;
                Object m = findMedia(val, seen, depth + 1);
                if (m != null) return m;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // ------------------------------------------------------------------ storage

    private static void store(Context app, String type, String id, String username, String name,
                              String thumb, String link, boolean video) {
        IO.execute(() -> storeNow(app, type, id, username, name, thumb, link, video));
    }

    private static void storeNow(Context app, String type, String id, String username, String name,
                                 String thumb, String link, boolean video) {
        synchronized (LOCK) {
            try {
                JSONArray old = read(app);
                JSONArray next = new JSONArray();
                JSONObject entry = new JSONObject();
                entry.put("type", type);
                entry.put("id", id);
                entry.put("user", username);
                entry.put("name", name);
                entry.put("thumb", thumb);
                entry.put("link", link);
                entry.put("video", video);
                entry.put("ts", System.currentTimeMillis());
                next.put(entry);
                for (int i = 0; i < old.length() && next.length() < MAX_ENTRIES * TABS.length; i++) {
                    JSONObject item = old.optJSONObject(i);
                    if (item == null) continue;
                    if (type.equals(item.optString("type")) && id.equals(item.optString("id"))) continue;
                    next.put(item);
                }
                write(app, next);
            } catch (Throwable t) {
                Log.w(TAG, "store failed", t);
            }
        }
    }

    private static SharedPreferences prefs(Context app) {
        return app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static JSONArray read(Context app) {
        try {
            return new JSONArray(prefs(app).getString(KEY, "[]"));
        } catch (Throwable t) {
            return new JSONArray();
        }
    }

    private static void write(Context app, JSONArray array) {
        prefs(app).edit().putString(KEY, array.toString()).apply();
    }

    private static void remove(Context app, String type, String id) {
        synchronized (LOCK) {
            JSONArray old = read(app);
            JSONArray next = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item == null) continue;
                if (type.equals(item.optString("type")) && id.equals(item.optString("id"))) continue;
                next.put(item);
            }
            write(app, next);
        }
    }

    private static Application application() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    // ------------------------------------------------------------------ viewer

    private static boolean pt() {
        return StoryMenuEntries.pt();
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** Opens the history. Public and stable: the gear menu of the main bundle calls it by reflection. */
    public static void show(Context context) {
        try {
            Activity activity = activityOf(context);
            final Context ctx = activity != null ? activity : context;
            final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;

            final Dialog dialog = new Dialog(ctx, android.R.style.Theme_DeviceDefault_NoActionBar);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(BG);
            root.setFitsSystemWindows(true);

            // ---- toolbar: back, title, search, clear
            LinearLayout toolbar = new LinearLayout(ctx);
            toolbar.setGravity(Gravity.CENTER_VERTICAL);
            toolbar.setPadding(dp(ctx, 12), dp(ctx, 4), dp(ctx, 12), dp(ctx, 4));
            TextView back = glyph(ctx, "←", 24);
            back.setOnClickListener(v -> dialog.dismiss());
            toolbar.addView(back, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));
            TextView title = new TextView(ctx);
            title.setText("Watch History");
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            title.setGravity(Gravity.CENTER);
            toolbar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView searchIcon = glyph(ctx, "⌕", 28);
            toolbar.addView(searchIcon, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));
            TextView clear = glyph(ctx, "🗑", 18);
            toolbar.addView(clear, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));
            root.addView(toolbar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 52)));

            // ---- search box (hidden until the magnifier is tapped)
            final EditText search = new EditText(ctx);
            search.setHint(pt() ? "Buscar nome ou usuário" : "Search name or username");
            search.setHintTextColor(SECONDARY);
            search.setTextColor(Color.WHITE);
            search.setSingleLine(true);
            search.setInputType(InputType.TYPE_CLASS_TEXT);
            search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            GradientDrawable searchBg = new GradientDrawable();
            searchBg.setColor(0xFF1B1F24);
            searchBg.setCornerRadius(dp(ctx, 12));
            search.setBackground(searchBg);
            search.setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8));
            search.setVisibility(View.GONE);
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            searchLp.setMargins(dp(ctx, 12), 0, dp(ctx, 12), dp(ctx, 6));
            root.addView(search, searchLp);

            // ---- tabs
            LinearLayout tabRow = new LinearLayout(ctx);
            root.addView(tabRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // ---- grid
            final LinearLayout grid = new LinearLayout(ctx);
            grid.setOrientation(LinearLayout.VERTICAL);
            grid.setPadding(dp(ctx, 6), dp(ctx, 8), dp(ctx, 6), dp(ctx, 24));
            ScrollView scroll = new ScrollView(ctx);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.addView(grid);
            root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            final TextView[] tabViews = new TextView[TABS.length];
            final View[] tabLines = new View[TABS.length];
            final int[] selected = {0};
            final Runnable[] render = new Runnable[1];
            render[0] = () -> {
                for (int i = 0; i < TABS.length; i++) {
                    boolean active = i == selected[0];
                    tabViews[i].setTextColor(active ? ACCENT : Color.WHITE);
                    tabLines[i].setBackgroundColor(active ? ACCENT : Color.TRANSPARENT);
                }
                grid.removeAllViews();
                String query = search.getText().toString().trim().toLowerCase(Locale.getDefault());
                List<JSONObject> items = filtered(app, TABS[selected[0]], query);
                if (items.isEmpty()) {
                    TextView empty = new TextView(ctx);
                    empty.setText(query.isEmpty()
                            ? (pt() ? "Nada assistido em " + TABS[selected[0]] + " ainda"
                                    : "Nothing watched in " + TABS[selected[0]] + " yet")
                            : (pt() ? "Nenhum resultado" : "No results"));
                    empty.setTextColor(SECONDARY);
                    empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                    empty.setGravity(Gravity.CENTER);
                    empty.setPadding(dp(ctx, 22), dp(ctx, 48), dp(ctx, 22), dp(ctx, 24));
                    grid.addView(empty);
                    return;
                }
                for (int i = 0; i < items.size(); i += 2) {
                    LinearLayout row = new LinearLayout(ctx);
                    for (int c = 0; c < 2; c++) {
                        LinearLayout.LayoutParams lp =
                                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        lp.setMargins(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
                        if (i + c < items.size()) {
                            row.addView(card(ctx, app, items.get(i + c), () -> render[0].run()), lp);
                        } else {
                            row.addView(new View(ctx), lp);
                        }
                    }
                    grid.addView(row, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                }
            };

            for (int i = 0; i < TABS.length; i++) {
                final int index = i;
                LinearLayout cell = new LinearLayout(ctx);
                cell.setOrientation(LinearLayout.VERTICAL);
                TextView tab = new TextView(ctx);
                tab.setText(TABS[i]);
                tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                tab.setGravity(Gravity.CENTER);
                tab.setPadding(0, dp(ctx, 12), 0, dp(ctx, 10));
                View line = new View(ctx);
                cell.addView(tab, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                cell.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 2)));
                cell.setOnClickListener(v -> {
                    selected[0] = index;
                    render[0].run();
                });
                tabRow.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                tabViews[i] = tab;
                tabLines[i] = line;
            }

            searchIcon.setOnClickListener(v -> {
                boolean show = search.getVisibility() != View.VISIBLE;
                search.setVisibility(show ? View.VISIBLE : View.GONE);
                if (show) {
                    search.requestFocus();
                } else {
                    search.setText("");
                }
            });
            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void afterTextChanged(Editable s) { render[0].run(); }
            });

            clear.setOnClickListener(v -> new AlertDialog.Builder(ctx)
                    .setTitle(pt() ? "Limpar histórico" : "Clear watch history")
                    .setMessage(pt() ? "Remover todos os itens do histórico?" : "Remove every item from the history?")
                    .setPositiveButton(pt() ? "Limpar" : "Clear", (d, w) -> {
                        synchronized (LOCK) {
                            write(app, new JSONArray());
                        }
                        synchronized (RECENT) {
                            RECENT.clear();
                        }
                        render[0].run();
                        Toast.makeText(app, pt() ? "Histórico limpo" : "Watch history cleared", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(pt() ? "Cancelar" : "Cancel", null)
                    .show());

            render[0].run();
            dialog.setContentView(root);
            dialog.setCancelable(true);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(BG));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.setStatusBarColor(BG);
                window.setNavigationBarColor(BG);
            }
            dialog.show();
        } catch (Throwable t) {
            Log.e(TAG, "show failed", t);
        }
    }

    private static List<JSONObject> filtered(Context app, String tab, String query) {
        List<JSONObject> out = new ArrayList<>();
        JSONArray all = read(app);
        for (int i = 0; i < all.length() && out.size() < MAX_ENTRIES; i++) {
            JSONObject item = all.optJSONObject(i);
            if (item == null || !tab.equals(item.optString("type"))) continue;
            if (!query.isEmpty()) {
                String hay = (item.optString("user") + " " + item.optString("name")).toLowerCase(Locale.getDefault());
                if (!hay.contains(query)) continue;
            }
            out.add(item);
        }
        return out;
    }

    private static View card(Context ctx, Context app, JSONObject item, Runnable onChanged) {
        final String type = item.optString("type");
        final String id = item.optString("id");
        final String user = item.optString("user");
        final String name = item.optString("name");
        final String link = item.optString("link");

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xFF14181C);
        cardBg.setCornerRadius(dp(ctx, 16));
        card.setBackground(cardBg);
        card.setClipToOutline(true);

        FrameLayout media = new FrameLayout(ctx);
        final ImageView thumb = new ImageView(ctx);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumb.setBackgroundColor(0xFF000000);
        media.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        loadThumb(thumb, item.optString("thumb"));

        if (item.optBoolean("video")) {
            TextView play = new TextView(ctx);
            play.setText("▶");
            play.setTextColor(Color.WHITE);
            play.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            play.setGravity(Gravity.CENTER);
            GradientDrawable playBg = new GradientDrawable();
            playBg.setShape(GradientDrawable.OVAL);
            playBg.setColor(0x88000000);
            play.setBackground(playBg);
            media.addView(play, new FrameLayout.LayoutParams(dp(ctx, 56), dp(ctx, 56), Gravity.CENTER));
        }

        TextView stamp = new TextView(ctx);
        stamp.setText(new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a", Locale.getDefault())
                .format(new Date(item.optLong("ts"))));
        stamp.setTextColor(Color.WHITE);
        stamp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        stamp.setSingleLine(true);
        GradientDrawable stampBg = new GradientDrawable();
        stampBg.setColor(0xAA20262C);
        stampBg.setCornerRadius(dp(ctx, 12));
        stamp.setBackground(stampBg);
        stamp.setPadding(dp(ctx, 8), dp(ctx, 3), dp(ctx, 8), dp(ctx, 3));
        FrameLayout.LayoutParams stampLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        stampLp.topMargin = dp(ctx, 8);
        media.addView(stamp, stampLp);
        card.addView(media, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 190)));

        LinearLayout footer = new LinearLayout(ctx);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 2), dp(ctx, 8));
        LinearLayout labels = new LinearLayout(ctx);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView nameView = new TextView(ctx);
        nameView.setText(name.isEmpty() ? user : name);
        nameView.setTextColor(Color.WHITE);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        TextView userView = new TextView(ctx);
        userView.setText(user);
        userView.setTextColor(ACCENT);
        userView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        userView.setSingleLine(true);
        userView.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView(nameView);
        labels.addView(userView);
        footer.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView more = glyph(ctx, "⋮", 20);
        more.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(ctx, v);
            menu.getMenu().add(0, 1, 0, pt() ? "Abrir" : "Open");
            menu.getMenu().add(0, 2, 1, pt() ? "Copiar link" : "Copy link");
            menu.getMenu().add(0, 3, 2, pt() ? "Copiar usuário" : "Copy username");
            menu.getMenu().add(0, 4, 3, pt() ? "Remover do histórico" : "Remove from history");
            menu.setOnMenuItemClickListener(m -> {
                switch (m.getItemId()) {
                    case 1: open(ctx, link, user); break;
                    case 2: copy(ctx, link); break;
                    case 3: copy(ctx, user); break;
                    case 4: remove(app, type, id); onChanged.run(); break;
                    default: break;
                }
                return true;
            });
            menu.show();
        });
        footer.addView(more, new LinearLayout.LayoutParams(dp(ctx, 36), dp(ctx, 36)));
        card.addView(footer);
        card.setOnClickListener(v -> open(ctx, link, user));
        return card;
    }

    private static void open(Context ctx, String link, String user) {
        String target = !link.isEmpty() ? link : (!user.isEmpty() ? "https://www.instagram.com/" + user + "/" : "");
        if (target.isEmpty()) {
            Toast.makeText(ctx, pt() ? "Nada para abrir" : "Nothing to open", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent in = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
            in.setPackage(ctx.getPackageName()); // let Instagram itself handle its links
            if (!(ctx instanceof Activity)) in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(in);
        } catch (Throwable t) {
            try {
                Intent in = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
                if (!(ctx instanceof Activity)) in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(in);
            } catch (Throwable t2) {
                Log.w(TAG, "open failed", t2);
            }
        }
    }

    private static void copy(Context ctx, String text) {
        try {
            if (text == null || text.isEmpty()) {
                Toast.makeText(ctx, pt() ? "Nada para copiar" : "Nothing to copy", Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.setPrimaryClip(ClipData.newPlainText("wagg13", text));
            Toast.makeText(ctx, pt() ? "Copiado" : "Copied", Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Log.w(TAG, "copy failed", t);
        }
    }

    private static TextView glyph(Context ctx, String text, int sp) {
        TextView view = new TextView(ctx);
        view.setText(text);
        view.setTextColor(Color.WHITE);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private static void loadThumb(ImageView target, String url) {
        if (url == null || url.isEmpty()) return;
        Bitmap cached = THUMBS.get(url);
        if (cached != null) {
            target.setImageBitmap(cached);
            return;
        }
        IO.execute(() -> {
            Bitmap bitmap = null;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                try (InputStream in = connection.getInputStream()) {
                    byte[] bytes = readAll(in);
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
                    int sample = 1;
                    while (bounds.outWidth / (sample * 2) >= 480) sample *= 2;
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = sample;
                    bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
                }
            } catch (Throwable ignored) {
            } finally {
                if (connection != null) connection.disconnect();
            }
            final Bitmap result = bitmap;
            if (result == null) return;
            THUMBS.put(url, result);
            MAIN.post(() -> target.setImageBitmap(result));
        });
    }

    private static byte[] readAll(InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
            if (out.size() > 6 * 1024 * 1024) break;
        }
        return out.toByteArray();
    }

    private static int dp(Context ctx, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                ctx.getResources().getDisplayMetrics()));
    }
}

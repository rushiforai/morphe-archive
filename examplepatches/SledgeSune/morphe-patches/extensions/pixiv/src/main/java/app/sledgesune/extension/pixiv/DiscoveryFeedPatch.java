package app.sledgesune.extension.pixiv;

import app.sledgesune.extension.pixiv.aiflag.AiDetectionHelper;
import app.sledgesune.extension.pixiv.aiflag.AiFilterConfig;
import app.sledgesune.extension.pixiv.aiflag.AiUiHelper;
import app.sledgesune.extension.pixiv.aiflag.WorkInfo;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * "Discovery feed" patch: a second tab on pixiv's home screen (and a drawer row that goes there) with pixiv.net's
 * discovery feed (R-18 included), which the app's own home feed never shows. Data comes from {@code www.pixiv.net/ajax/discovery/artworks} with a pixiv.net website
 * session (signed in once in a WebView here). Tabs: All / R-18 / Safe, and "New" versions of each without artists
 * you follow. The pictures are pixiv's own thumbnail views (see {@link NativeWork}), with its heart, mutes and
 * long-press menu; if those can't be built, a plain copy of them is used. Tapping one opens pixiv's work screen. Every entry point falls back to doing nothing on error.
 */
@SuppressWarnings("unused")
public final class DiscoveryFeedPatch {
    private static final String TAG = "DiscoveryFeedPatch";
    /** Menu id for our drawer row; far outside the resource id range (0x7f......). */
    private static final int ITEM_ID = 0x0D15C0;
    private static final String WEB = "https://www.pixiv.net/";
    private static final String LOGIN_URL = "https://accounts.pixiv.net/login?return_to="
            + "https%3A%2F%2Fwww.pixiv.net%2F&source=touch&view_type=page";
    private static final String PREFS = "sledgesune_discovery";
    private static final String[] MODES = {"all", "safe", "r18", "unfollowed", "unfollowed_safe", "unfollowed_r18"};
    /** The buttons for {@link #MODES}: two lists, each with three ratings. */
    private static final String[] LISTS = {"Discovery", "New"};
    private static final String[] RATINGS = {"All", "Safe", "R-18"};
    /** The "New" tabs are the All / R-18 / Safe feeds without artists you follow. */
    private static final String UNFOLLOWED = "unfollowed";
    /** Ids of the artists you follow on pixiv.net, and when they were fetched. */
    private static volatile Set<String> followed;
    private static volatile long followedAt;
    private static final int ACCENT = 0xFF0096FA;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService FEED = Executors.newSingleThreadExecutor();
    private static final ExecutorService IMAGES = Executors.newFixedThreadPool(4);
    private static final LruCache<String, Bitmap> THUMBS =
            new LruCache<String, Bitmap>((int) Math.min(Runtime.getRuntime().maxMemory() / 8, 48L << 20)) {
                @Override
                protected int sizeOf(String key, Bitmap value) {
                    return value.getByteCount();
                }
            };

    private DiscoveryFeedPatch() {
    }

    // ---- Drawer hook ----------------------------------------------------------------------------------------

    /** Called at the start of {@code NavigationView.setNavigationItemSelectedListener}. */
    public static void addDrawerItem(Object navigationView) {
        try {
            View view = (View) navigationView;
            Menu menu = (Menu) view.getClass().getMethod("getMenu").invoke(view);
            if (menu == null || menu.findItem(ITEM_ID) != null) return;
            Context context = view.getContext();
            // Only pixiv's main drawer menu (it has the Home row), not some other NavigationView.
            int homeId = context.getResources().getIdentifier("drawer_menu_home", "id", context.getPackageName());
            if (homeId == 0 || menu.findItem(homeId) == null) return;

            MenuItem item = menu.add(Menu.NONE, ITEM_ID, Menu.NONE, "Discovery (R-18)");
            int icon = context.getResources().getIdentifier(
                    "feature_navigationdrawer_ic_nav_search", "drawable", context.getPackageName());
            if (icon != 0) item.setIcon(icon);
            moveBelow(menu, item, menu.findItem(homeId));
            // Runs before pixiv's drawer listener; returning true stops it there.
            item.setOnMenuItemClickListener(clicked -> {
                try {
                    onDiscovery = true; // where a home screen that is only now being built starts
                    menu.performIdentifierAction(homeId, 0);
                    selectTab(30);
                } catch (Throwable t) {
                    Log.e(TAG, "open tab", t);
                }
                return true;
            });
        } catch (Throwable t) {
            Log.e(TAG, "addDrawerItem", t);
        }
    }

    /**
     * Menu.add() can only append (every pixiv row has order 0), so move the row right below Home in the menu's
     * item list (an ArrayList field of the obfuscated MenuBuilder) and toggle its visibility, which makes the menu
     * rebuild its visible rows from that list.
     */
    private static void moveBelow(Menu menu, MenuItem item, MenuItem anchor) {
        try {
            boolean moved = false;
            for (Class<?> c = menu.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (f.getType() != ArrayList.class) continue;
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    ArrayList<Object> list = (ArrayList<Object>) f.get(menu);
                    if (list == null || !list.contains(item) || !list.contains(anchor)) continue;
                    list.remove(item);
                    list.add(list.indexOf(anchor) + 1, item);
                    moved = true;
                }
            }
            if (moved) {
                item.setVisible(false);
                item.setVisible(true);
            }
        } catch (Throwable t) {
            Log.w(TAG, "moveBelow", t);
        }
    }

    // ---- Home tab hooks ---------------------------------------------------------------------------------------

    /**
     * Our tab is shown second. pixiv only knows its own Home / Illust / Manga / Novel as 0-3, so every tab number
     * that passes between the pager and pixiv's code is translated. Free of Android classes so it can be tested.
     */
    static final class HomeTabs {
        static final int OURS = 1;
        private static String waiting;

        /** The number pixiv knows this tab by, or -1 for ours. */
        static int toPixiv(int shown) {
            return shown < OURS ? shown : shown == OURS ? -1 : shown - 1;
        }

        static int toShown(int pixiv) {
            return pixiv < OURS ? pixiv : pixiv + 1;
        }

        /** pixiv names tabs left to right in its own order: slip ours in and pass each later name one tab on. */
        static String name(int shown, String pixivName) {
            if (shown < OURS) return pixivName;
            String name = shown == OURS ? "Discovery" : waiting;
            waiting = pixivName;
            return name;
        }
    }

    private static boolean onDiscovery;
    private static int savedTab;
    private static WeakReference<ViewGroup> tabLayout = new WeakReference<>(null);

    /** Clicks our tab as soon as the home screen is there (going home can take a moment). */
    private static void selectTab(int triesLeft) {
        ViewGroup tabs = tabLayout.get();
        ViewGroup strip = tabs == null || !tabs.isAttachedToWindow() ? null : (ViewGroup) tabs.getChildAt(0);
        if (strip != null && strip.getChildCount() > 4) strip.getChildAt(HomeTabs.OURS).performClick();
        else if (triesLeft > 0) MAIN.postDelayed(() -> selectTab(triesLeft - 1), 100);
    }

    /** Called when pixiv runs out of tab names, at the fifth tab. {@link #tabName} replaces the result. */
    public static String tabTitle(Object layout) {
        try {
            ViewGroup tabs = (ViewGroup) layout;
            tabLayout = new WeakReference<>(tabs);
            // Five equal columns are too narrow for the longer names: size them by their text instead.
            tabs.post(() -> {
                ViewGroup strip = (ViewGroup) tabs.getChildAt(0);
                int side = Math.round(4 * tabs.getResources().getDisplayMetrics().density);
                for (int i = 0; strip != null && i < strip.getChildCount(); i++) {
                    View tab = strip.getChildAt(i);
                    tab.setPadding(side, tab.getPaddingTop(), side, tab.getPaddingBottom());
                    tab.getLayoutParams().width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    tab.requestLayout();
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "tabTitle", t);
        }
        return "";
    }

    /** Called with the name pixiv picked for each tab. */
    public static String tabName(int shown, String pixivName) {
        return HomeTabs.name(shown, pixivName);
    }

    /** Called where pixiv picks the page for a tab. */
    public static int pixivTab(int shown) {
        return HomeTabs.toPixiv(shown);
    }

    /** Called where pixiv turns the shown tab into a screen name; ours counts as Home. */
    public static int screenTab(int shown) {
        return Math.max(0, HomeTabs.toPixiv(shown));
    }

    /** Called when a home tab is shown: the number pixiv should save, or -1 for ours. */
    public static int onTab(int shown) {
        onDiscovery = shown == HomeTabs.OURS;
        return HomeTabs.toPixiv(shown);
    }

    /** Called with the tab pixiv saved, right before it is shown on a new home screen. */
    public static int startTab(int saved) {
        savedTab = saved;
        return onDiscovery ? HomeTabs.OURS : HomeTabs.toShown(saved);
    }

    /** Called right after that: what pixiv knows as the current tab. */
    public static int savedTab() {
        return savedTab;
    }

    // ---- pixiv.net session -------------------------------------------------------------------------------------

    private static String cookies() {
        try {
            return CookieManager.getInstance().getCookie(WEB);
        } catch (Throwable t) {
            return null;
        }
    }

    /** A signed-in pixiv.net session id looks like {@code PHPSESSID=<user id>_<token>}. */
    static boolean signedIn() {
        String c = cookies();
        if (c == null) return false;
        for (String part : c.split(";")) {
            String p = part.trim();
            if (p.startsWith("PHPSESSID=") && p.matches("PHPSESSID=\\d+_.+")) return true;
        }
        return false;
    }

    private static void setSession(String value) {
        CookieManager manager = CookieManager.getInstance();
        manager.setAcceptCookie(true);
        manager.setCookie(WEB, "PHPSESSID=" + value + "; Domain=.pixiv.net; Path=/; Secure; Max-Age=31536000");
        manager.flush();
    }

    private static void signOut() {
        CookieManager manager = CookieManager.getInstance();
        manager.setCookie(WEB, "PHPSESSID=; Domain=.pixiv.net; Path=/; Max-Age=0");
        manager.flush();
    }

    // ---- Network ---------------------------------------------------------------------------------------------

    static final class Work {
        String id;
        String title;
        String user;
        String thumb;
        String userId;
        int xRestrict;
        int pages;
        /** The same work as pixiv's own object, or null if it couldn't be built. */
        Object nativeWork;
        /** What the AI flagger looks at. */
        WorkInfo info;
        /** Non-null when the work is bookmarked. */
        String bookmarkId;
        boolean bookmarkBusy;
    }

    private static byte[] get(String url, String userAgent, boolean withCookies) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        try {
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(20000);
            conn.setRequestProperty("Referer", WEB);
            if (userAgent != null) conn.setRequestProperty("User-Agent", userAgent);
            if (withCookies) {
                String c = cookies();
                if (c != null) conn.setRequestProperty("Cookie", c);
                conn.setRequestProperty("Accept", "application/json");
            }
            int code = conn.getResponseCode();
            if (code != 200) throw new Exception("HTTP " + code);
            return readAll(conn.getInputStream());
        } finally {
            conn.disconnect();
        }
    }

    private static byte[] readAll(InputStream stream) throws Exception {
        try (InputStream in = stream) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    /** One batch from pixiv.net/discovery (random each call). */
    static List<Work> fetchDiscovery(String mode, String userAgent) throws Exception {
        String url = WEB + "ajax/discovery/artworks?mode=" + mode + "&limit=60&lang="
                + Locale.getDefault().getLanguage();
        JSONObject json = new JSONObject(new String(get(url, userAgent, true), "UTF-8"));
        if (json.optBoolean("error")) throw new Exception(json.optString("message", "pixiv.net error"));
        JSONObject body = json.optJSONObject("body");
        JSONObject thumbnails = body == null ? null : body.optJSONObject("thumbnails");
        JSONArray illusts = thumbnails == null ? null : thumbnails.optJSONArray("illust");
        List<Work> works = new ArrayList<>();
        if (illusts == null) return works;
        for (int i = 0; i < illusts.length(); i++) {
            JSONObject o = illusts.optJSONObject(i);
            if (o == null || o.optBoolean("isMasked")) continue;
            Work w = new Work();
            w.id = o.optString("id");
            if (w.id.isEmpty()) continue;
            w.title = o.optString("title");
            w.user = o.optString("userName");
            w.userId = o.optString("userId");
            JSONObject urls = o.optJSONObject("urls");
            // Two columns, like pixiv's own grid: take the largest square crop available.
            w.thumb = urls != null && urls.has("540x540") ? urls.optString("540x540")
                    : urls != null && urls.has("360x360") ? urls.optString("360x360") : o.optString("url");
            JSONObject bookmark = o.optJSONObject("bookmarkData");
            w.bookmarkId = bookmark == null ? null : bookmark.optString("id", null);
            w.xRestrict = o.optInt("xRestrict");
            w.pages = o.optInt("pageCount", 1);
            JSONArray tags = o.optJSONArray("tags");
            List<String> tagNames = new ArrayList<>();
            for (int t = 0; tags != null && t < tags.length(); t++) tagNames.add(tags.optString(t));
            w.info = new WorkInfo(o.optInt("aiType"), w.userId, w.user, tagNames);
            try {
                w.nativeWork = NativeWork.create(NativeWork.fromWeb(o, w.thumb));
            } catch (Throwable t) {
                Log.w(TAG, "native work " + w.id, t);
            }
            works.add(w);
        }
        return works;
    }

    /** Your pixiv user id: the digits before "_" in the signed-in PHPSESSID cookie. */
    static String selfId() {
        String c = cookies();
        if (c == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("PHPSESSID=([0-9]+)_").matcher(c);
        return m.find() ? m.group(1) : null;
    }

    /** Everyone you follow on pixiv.net, public and private, 100 per request. */
    static Set<String> fetchFollowing(String userAgent) throws Exception {
        String self = selfId();
        if (self == null) throw new Exception("not signed in to pixiv.net");
        Set<String> ids = new HashSet<>();
        ids.add(self); // your own works aren't "new" either
        for (String rest : new String[]{"show", "hide"}) {
            for (int offset = 0; offset < 20000; offset += 100) {
                JSONObject json = new JSONObject(new String(get(WEB + "ajax/user/" + self
                        + "/following?offset=" + offset + "&limit=100&rest=" + rest + "&lang=en",
                        userAgent, true), "UTF-8"));
                if (json.optBoolean("error")) throw new Exception(json.optString("message", "pixiv.net error"));
                JSONObject body = json.optJSONObject("body");
                JSONArray users = body == null ? null : body.optJSONArray("users");
                if (users == null || users.length() == 0) break;
                for (int i = 0; i < users.length(); i++) {
                    JSONObject u = users.optJSONObject(i);
                    if (u != null && !u.optString("userId").isEmpty()) ids.add(u.optString("userId"));
                }
                if (offset + 100 >= body.optInt("total", 0)) break;
            }
        }
        return ids;
    }

    static final String APP_API = "https://app-api.pixiv.net/";

    /**
     * The access token pixiv's app keeps in Android's account store (account type "net.pixiv", token type
     * "unlimited"). This code runs inside the app, which owns that account, so it may read it.
     */
    static String appToken(Context context) {
        android.accounts.AccountManager manager = android.accounts.AccountManager.get(context);
        for (android.accounts.Account account : manager.getAccountsByType("net.pixiv")) {
            String token = manager.peekAuthToken(account, "unlimited");
            if (token != null && !token.isEmpty()) return token;
        }
        return null;
    }

    /** The signed-in user's id, kept by the app next to that token. */
    public static String appUserId(Context context) {
        android.accounts.AccountManager manager = android.accounts.AccountManager.get(context);
        for (android.accounts.Account account : manager.getAccountsByType("net.pixiv")) {
            String token = manager.peekAuthToken(account, "unlimited");
            if (token != null && !token.isEmpty()) return manager.getUserData(account, "userId");
        }
        return null;
    }

    /** Calls pixiv's app API with the app's own sign-in, the way the app does; form is null for a GET. */
    public static String appApi(Context context, String method, String path, String form) throws Exception {
        String token = appToken(context);
        if (token == null) throw new Exception("not signed in to the app");
        String version;
        try {
            version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Throwable t) {
            version = "6.207.0";
        }
        HttpURLConnection conn = (HttpURLConnection) new URL(APP_API + path).openConnection();
        try {
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(20000);
            conn.setRequestMethod(method);
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setRequestProperty("App-OS", "android");
            conn.setRequestProperty("App-OS-Version", Build.VERSION.RELEASE);
            conn.setRequestProperty("App-Version", version);
            conn.setRequestProperty("User-Agent", "PixivAndroidApp/" + version + " (Android "
                    + Build.VERSION.RELEASE + "; " + Build.MODEL + ")");
            conn.setRequestProperty("Accept-Language", Locale.getDefault().toLanguageTag());
            if (form != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=utf-8");
                try (java.io.OutputStream out = conn.getOutputStream()) {
                    out.write(form.getBytes("UTF-8"));
                }
            }
            int code = conn.getResponseCode();
            if (code / 100 == 2) return new String(readAll(conn.getInputStream()), "UTF-8");
            String message = "HTTP " + code;
            try (InputStream in = conn.getErrorStream()) {
                if (in != null) {
                    JSONObject error = new JSONObject(new String(readAll(in), "UTF-8")).optJSONObject("error");
                    if (error != null) {
                        String detail = error.optString("user_message", "");
                        if (detail.isEmpty()) detail = error.optString("message", "");
                        if (!detail.isEmpty()) message += ": " + detail;
                        // The app renews its token when it next talks to pixiv; until then it may be stale.
                        if (detail.contains("invalid_grant") || detail.contains("OAuth")) {
                            message += " (open any work once, then try again)";
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            throw new Exception(message);
        } finally {
            conn.disconnect();
        }
    }

    static void addBookmark(Context context, String illustId) throws Exception {
        appApi(context, "POST", "v2/illust/bookmark/add", "illust_id=" + illustId + "&restrict=public");
    }

    static void deleteBookmark(Context context, String illustId) throws Exception {
        appApi(context, "POST", "v1/illust/bookmark/delete", "illust_id=" + illustId);
    }

    static void openWork(Activity activity, String id) {
        // pixiv's own single-work screen, the same one its "open by id" code starts. The website link
        // (https://www.pixiv.net/artworks/<id>) goes through the app's start-up screen first.
        try {
            Intent intent = new Intent();
            intent.setClassName(activity.getPackageName(),
                    "jp.pxv.android.feature.illustviewer.detail.IllustDetailSingleActivity");
            intent.putExtra("ILLUST_ID", Long.parseLong(id));
            activity.startActivity(intent);
            return;
        } catch (Throwable t) {
            Log.w(TAG, "open detail directly", t);
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(WEB + "artworks/" + id));
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "open work", t);
            Toast.makeText(activity, "Couldn't open work " + id, Toast.LENGTH_SHORT).show();
        }
    }

    static void loadThumb(final ImageView view, final String url) {
        view.setTag(url);
        Bitmap cached = url == null ? null : THUMBS.get(url);
        view.setImageBitmap(cached);
        if (cached != null || url == null || url.isEmpty()) return;
        IMAGES.execute(() -> {
            try {
                if (!url.equals(view.getTag())) return; // scrolled away before we started
                byte[] data = get(url, null, false);
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inPreferredConfig = Bitmap.Config.RGB_565;
                Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, opts);
                if (bitmap == null) return;
                THUMBS.put(url, bitmap);
                MAIN.post(() -> {
                    if (url.equals(view.getTag())) view.setImageBitmap(bitmap);
                });
            } catch (Throwable t) {
                Log.w(TAG, "thumb " + url + ": " + t);
            }
        });
    }

    // ---- Page ------------------------------------------------------------------------------------------------

    /** Square image cell. */
    static final class SquareImageView extends ImageView {
        SquareImageView(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, widthMeasureSpec);
        }
    }

    /** Lets a horizontal swipe over the grid switch tabs; vertical scrolling still goes to the grid. */
    static final class SwipeFrame extends FrameLayout {
        interface Listener {
            /** -1 = previous tab, +1 = next tab; returns false if there is no tab that way. */
            boolean onSwipe(int direction);

            /** True when the grid is scrolled to the very top, so a pull down means "refresh". */
            boolean atTop();

            void onRefresh();
        }

        final int slop;
        final int pullDistance;
        final android.widget.ProgressBar spinner;
        Listener listener;
        float downX;
        float downY;
        boolean dragging;
        boolean pulling;
        boolean refreshing;
        android.view.VelocityTracker velocity;

        SwipeFrame(Context context) {
            super(context);
            slop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
            float density = context.getResources().getDisplayMetrics().density;
            pullDistance = Math.round(72 * density);
            spinner = new android.widget.ProgressBar(context);
            spinner.setIndeterminate(true);
            spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(ACCENT));
            int pad = Math.round(6 * density);
            spinner.setPadding(pad, pad, pad, pad);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(0xFFFFFFFF);
            spinner.setBackground(circle);
            spinner.setElevation(6 * density);
            spinner.setVisibility(View.GONE);
            int size = Math.round(40 * density);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            lp.topMargin = Math.round(8 * density);
            addView(spinner, lp);
        }

        /** Shows or hides the spinner; called by the page when a pull-to-refresh load ends. */
        void setRefreshing(boolean on) {
            refreshing = on;
            if (on) {
                spinner.setVisibility(View.VISIBLE);
                spinner.setAlpha(1f);
                spinner.animate().translationY(0).setDuration(150).start();
            } else if (spinner.getVisibility() == View.VISIBLE) {
                spinner.animate().alpha(0f).setDuration(200).withEndAction(() -> {
                    spinner.setVisibility(View.GONE);
                    spinner.setAlpha(1f);
                }).start();
            }
        }

        View content() {
            // The spinner is added in the constructor, so the grid is the second child.
            for (int i = 0; i < getChildCount(); i++) {
                if (getChildAt(i) != spinner) return getChildAt(i);
            }
            return null;
        }

        @Override
        public boolean onInterceptTouchEvent(android.view.MotionEvent ev) {
            switch (ev.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    downX = ev.getX();
                    downY = ev.getY();
                    dragging = false;
                    pulling = false;
                    if (velocity != null) velocity.recycle();
                    velocity = android.view.VelocityTracker.obtain();
                    velocity.addMovement(ev);
                    break;
                case android.view.MotionEvent.ACTION_MOVE:
                    if (velocity != null) velocity.addMovement(ev);
                    float dx = ev.getX() - downX;
                    float dy = ev.getY() - downY;
                    if (Math.abs(dx) > slop * 2 && Math.abs(dx) > Math.abs(dy) * 2) {
                        dragging = true;
                        return true;
                    }
                    if (!refreshing && dy > slop * 2 && dy > Math.abs(dx) * 2 && listener != null
                            && listener.atTop()) {
                        pulling = true;
                        spinner.setVisibility(View.VISIBLE);
                        return true;
                    }
                    break;
                default:
                    break;
            }
            return false;
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent ev) {
            View content = content();
            if (velocity != null) velocity.addMovement(ev);
            float dx = ev.getX() - downX;
            if (pulling) {
                float pulled = Math.max(0, (ev.getY() - downY) * 0.5f);
                switch (ev.getActionMasked()) {
                    case android.view.MotionEvent.ACTION_MOVE:
                        spinner.setTranslationY(Math.min(pulled, pullDistance * 1.5f) - spinner.getHeight());
                        spinner.setAlpha(Math.min(1f, pulled / pullDistance));
                        spinner.setRotation(pulled * 2);
                        return true;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        pulling = false;
                        if (velocity != null) {
                            velocity.recycle();
                            velocity = null;
                        }
                        if (ev.getActionMasked() == android.view.MotionEvent.ACTION_UP && pulled >= pullDistance
                                && listener != null) {
                            setRefreshing(true);
                            listener.onRefresh();
                        } else {
                            spinner.setVisibility(View.GONE);
                        }
                        return true;
                    default:
                        return true;
                }
            }
            switch (ev.getActionMasked()) {
                case android.view.MotionEvent.ACTION_MOVE:
                    if (dragging && content != null) {
                        content.setTranslationX(dx * 0.6f);
                        content.setAlpha(1f - Math.min(0.5f, Math.abs(dx) / Math.max(1, getWidth())));
                    }
                    return true;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    float vx = 0;
                    if (velocity != null) {
                        velocity.computeCurrentVelocity(1000);
                        vx = velocity.getXVelocity();
                        velocity.recycle();
                        velocity = null;
                    }
                    boolean fling = Math.abs(vx) > 1200 && Math.signum(vx) == Math.signum(dx);
                    boolean far = Math.abs(dx) > getWidth() / 4f;
                    int direction = dx < 0 ? 1 : -1;
                    if (dragging && content != null && ev.getActionMasked() == android.view.MotionEvent.ACTION_UP
                            && (fling || far) && listener != null && listener.onSwipe(direction)) {
                        // New tab slides in from the side the finger moved away from.
                        content.setTranslationX(direction * getWidth() * 0.3f);
                        content.setAlpha(0.4f);
                    }
                    if (content != null) content.animate().translationX(0).alpha(1f).setDuration(180).start();
                    dragging = false;
                    return true;
                default:
                    return true;
            }
        }
    }

    /** Square cell around pixiv's thumbnail view. */
    static final class SquareFrame extends FrameLayout {
        SquareFrame(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, widthMeasureSpec);
        }
    }

    /** Set when pixiv's thumbnail view couldn't be used; the plain copy takes over. */
    private static boolean nativeBroken;
    /** The lists by mode, kept while pixiv runs so leaving the tab doesn't lose your place. */
    private static final java.util.Map<String, Feed> FEEDS = new java.util.HashMap<>();
    /** The page on screen, which gets the results of loads an earlier one started. */
    private static Page current;

    /** One tab's list. */
    static final class Feed {
        final String mode;
        final List<Work> works = new ArrayList<>();
        final Set<String> seen = new HashSet<>();
        int generation;
        boolean loading;
        boolean exhausted;
        String message;
        int firstPosition;
        int firstTop;

        Feed(String mode) {
            this.mode = mode;
        }
    }

    static final class Page {
        final Activity activity;
        final int background;
        final int primaryText;
        final int secondaryText;
        final int placeholder;
        final int chipBackground;
        final int chipText;
        final int likeColor;
        final boolean night;
        final int icLike;
        final int icLiked;
        final int icMultiple;
        final SharedPreferences prefs;
        final String userAgent;

        /** The shown tab's list (what the grid adapter reads). */
        List<Work> works = new ArrayList<>();
        String mode;
        SwipeFrame content;

        GridView grid;
        TextView status;
        TextView signInButton;
        final TextView[] lists = new TextView[LISTS.length];
        final TextView[] ratings = new TextView[RATINGS.length];
        Adapter adapter;

        Page(Activity activity) {
            this.activity = activity;
            boolean systemNight = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            // pixiv's own theme colours (its "charcoal" palette), so the page looks like the app.
            background = attr("colorCharcoalBackground1", systemNight ? Color.BLACK : Color.WHITE);
            night = Color.red(background) + Color.green(background) + Color.blue(background) < 384;
            primaryText = attr("colorCharcoalText1", night ? 0xFFF5F5F5 : 0xFF1F1F1F);
            secondaryText = attr("colorCharcoalText3", night ? 0xFF9E9E9E : 0xFF707070);
            placeholder = attr("colorCharcoalSurface3", night ? 0xFF2A2A2A : 0xFFEDEDED);
            chipBackground = attr("colorCharcoalSurface4", 0x99000000);
            chipText = attr("colorCharcoalText5", Color.WHITE);
            likeColor = attr("colorCharcoalLike", 0xFFFF4060);
            icLike = drawable("feature_component_ic_button_like");
            icLiked = drawable("feature_component_ic_button_liked");
            icMultiple = drawable("feature_commonlist_ic_thumbnail_multiple");
            prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            mode = prefs.getString("mode", "all");
            String ua;
            try {
                ua = WebSettings.getDefaultUserAgent(activity).replace("; wv", "");
            } catch (Throwable t) {
                ua = null;
            }
            userAgent = ua;
        }

        int attr(String name, int fallback) {
            try {
                int id = activity.getResources().getIdentifier(name, "attr", activity.getPackageName());
                if (id == 0) return fallback;
                TypedValue value = new TypedValue();
                if (!activity.getTheme().resolveAttribute(id, value, true)) return fallback;
                if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                    return value.data;
                }
                if (value.resourceId != 0) return activity.getColor(value.resourceId);
            } catch (Throwable ignored) {
            }
            return fallback;
        }

        int drawable(String name) {
            return activity.getResources().getIdentifier(name, "drawable", activity.getPackageName());
        }

        int dp(float value) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                    activity.getResources().getDisplayMetrics()));
        }

        TextView text(float sizeSp, int color, boolean bold) {
            TextView view = new TextView(activity);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
            view.setTextColor(color);
            if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
            return view;
        }

        /** Full-screen dialog with a ← / title header. */
        Dialog openDialog(String title, View body) {
            final Dialog d = new Dialog(activity, night
                    ? android.R.style.Theme_DeviceDefault_NoActionBar
                    : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(background);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                view.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
                return insets.consumeSystemWindowInsets();
            });

            FrameLayout header = new FrameLayout(activity);
            TextView back = text(24, primaryText, false);
            back.setText("←");
            back.setGravity(Gravity.CENTER);
            back.setOnClickListener(v -> d.dismiss());
            header.addView(back, new FrameLayout.LayoutParams(dp(56), dp(56), Gravity.START | Gravity.CENTER_VERTICAL));
            TextView titleView = text(18, primaryText, true);
            titleView.setText(title);
            titleView.setSingleLine(true);
            FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL);
            tlp.setMarginStart(dp(64));
            header.addView(titleView, tlp);
            root.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
            root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

            d.requestWindowFeature(Window.FEATURE_NO_TITLE);
            d.setContentView(root);
            Window window = d.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.setBackgroundDrawable(new ColorDrawable(background));
                window.setWindowAnimations(0);
                // The sign-in page needs the keyboard; dialogs block it by default.
                window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                window.setStatusBarColor(background);
                window.setNavigationBarColor(background);
                if (!night && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }
            }
            d.show();
            return d;
        }

        View view() {
            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setBackgroundColor(background);

            // Which list, then which rating, in one row.
            LinearLayout tabRow = new LinearLayout(activity);
            tabRow.setOrientation(LinearLayout.HORIZONTAL);
            tabRow.setPadding(dp(12), dp(8), dp(4), dp(8));
            for (int i = 0; i < LISTS.length; i++) {
                final int list = i;
                lists[i] = chip(tabRow, LISTS[i], v -> selectMode(MODES[list * RATINGS.length + modeIndex() % RATINGS.length]));
            }
            View divider = new View(activity);
            divider.setBackgroundColor(placeholder);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(1), dp(20));
            dlp.gravity = Gravity.CENTER_VERTICAL;
            dlp.setMargins(dp(4), 0, dp(10), 0);
            tabRow.addView(divider, dlp);
            for (int i = 0; i < RATINGS.length; i++) {
                final int rating = i;
                ratings[i] = chip(tabRow, RATINGS[i],
                        v -> selectMode(MODES[modeIndex() / RATINGS.length * RATINGS.length + rating]));
            }
            styleTabs();
            android.widget.HorizontalScrollView tabScroller = new android.widget.HorizontalScrollView(activity);
            tabScroller.setHorizontalScrollBarEnabled(false);
            tabScroller.addView(tabRow);
            TextView more = text(22, primaryText, true);
            more.setText("⋮");
            more.setContentDescription("Discovery options");
            more.setGravity(Gravity.CENTER);
            more.setOnClickListener(this::showMenu);
            LinearLayout bar = new LinearLayout(activity);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.addView(tabScroller, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            bar.addView(more, new LinearLayout.LayoutParams(dp(40), dp(48)));
            body.addView(bar);

            content = new SwipeFrame(activity);
            content.listener = new SwipeFrame.Listener() {
                @Override
                public boolean onSwipe(int direction) {
                    int index = modeIndex() + direction;
                    if (index < 0 || index >= MODES.length) return false;
                    selectMode(MODES[index]);
                    return true;
                }

                @Override
                public boolean atTop() {
                    return grid.getChildCount() == 0 || grid.getFirstVisiblePosition() == 0
                            && grid.getChildAt(0).getTop() >= grid.getPaddingTop();
                }

                @Override
                public void onRefresh() {
                    reload();
                }
            };
            // pixiv's own illustration grid: 2 columns of square thumbnails, no captions.
            grid = new GridView(activity);
            grid.setNumColumns(2);
            grid.setHorizontalSpacing(dp(4));
            grid.setVerticalSpacing(dp(4));
            grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
            grid.setScrollContainer(true);
            grid.setNestedScrollingEnabled(true); // pixiv's toolbar scrolls away with it, as on the other tabs
            grid.setSelector(new ColorDrawable(Color.TRANSPARENT));
            adapter = new Adapter();
            grid.setAdapter(adapter);
            grid.setOnScrollListener(new AbsListView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(AbsListView view, int scrollState) {
                }

                @Override
                public void onScroll(AbsListView view, int first, int visible, int total) {
                    if (total > 0 && first + visible >= total - 6) loadMore();
                }
            });
            content.addView(grid, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            LinearLayout center = new LinearLayout(activity);
            center.setOrientation(LinearLayout.VERTICAL);
            center.setGravity(Gravity.CENTER_HORIZONTAL);
            center.setPadding(dp(32), 0, dp(32), 0);
            status = text(15, secondaryText, false);
            status.setGravity(Gravity.CENTER);
            center.addView(status);
            signInButton = text(15, Color.WHITE, true);
            signInButton.setText("Sign in to pixiv.net");
            signInButton.setGravity(Gravity.CENTER);
            signInButton.setPadding(dp(24), dp(12), dp(24), dp(12));
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(ACCENT);
            pill.setCornerRadius(dp(24));
            signInButton.setBackground(pill);
            signInButton.setOnClickListener(v -> openSignIn());
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = dp(16);
            center.addView(signInButton, blp);
            content.addView(center, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            body.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

            current = this;
            showFeed();
            restorePlace();
            return body;
        }

        /** The tab's view is going away; the lists stay. */
        void close() {
            savePlace();
            if (current == this) current = null;
        }

        void savePlace() {
            Feed f = feed();
            f.firstPosition = grid.getFirstVisiblePosition();
            f.firstTop = grid.getChildCount() > 0 ? grid.getChildAt(0).getTop() - grid.getPaddingTop() : 0;
        }

        void restorePlace() {
            final int top = feed().firstTop;
            grid.setSelection(feed().firstPosition);
            if (top != 0) grid.post(() -> grid.scrollListBy(-top));
        }

        Feed feed() {
            Feed f = FEEDS.get(mode);
            if (f == null) {
                f = new Feed(mode);
                FEEDS.put(mode, f);
            }
            return f;
        }

        /** Tapping the shown tab scrolls to the top; another tab switches to it, keeping each tab's place. */
        void selectMode(String m) {
            if (m.equals(mode)) {
                scrollToTop();
                return;
            }
            savePlace();
            mode = m;
            prefs.edit().putString("mode", m).apply();
            styleTabs();
            content.setRefreshing(false);
            showFeed();
            restorePlace();
        }

        void scrollToTop() {
            if (grid.getFirstVisiblePosition() > 20) grid.setSelection(0);
            else grid.smoothScrollToPosition(0);
        }

        /** Shows the current tab: its kept list, or starts loading it. */
        void showFeed() {
            Feed f = feed();
            works = f.works;
            adapter.notifyDataSetChanged();
            if (!signedIn()) {
                setStatus("pixiv's app hides R-18 works from its recommendations. This tab shows "
                        + "pixiv.net's Discovery feed instead, which needs a one-time sign-in to the website.", true);
                return;
            }
            if (!f.works.isEmpty()) {
                setStatus(null, false);
            } else if (f.loading) {
                setStatus("Loading…", false);
            } else if (f.message != null) {
                setStatus(f.message, f.message.startsWith("Couldn't"));
            } else {
                setStatus("Loading…", false);
                loadMore();
            }
        }

        void styleTabs() {
            for (int i = 0; i < LISTS.length; i++) style(lists[i], i == modeIndex() / RATINGS.length);
            for (int i = 0; i < RATINGS.length; i++) style(ratings[i], i == modeIndex() % RATINGS.length);
        }

        private void style(TextView chip, boolean selected) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(18));
            bg.setColor(selected ? primaryText : placeholder);
            chip.setBackground(bg);
            chip.setTextColor(selected ? background : primaryText);
            chip.setSelected(selected);
        }

        private TextView chip(LinearLayout row, String label, View.OnClickListener onClick) {
            TextView chip = text(13, primaryText, true);
            chip.setText(label);
            chip.setPadding(dp(11), dp(6), dp(11), dp(6));
            chip.setOnClickListener(onClick);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(dp(6));
            row.addView(chip, lp);
            return chip;
        }

        private int modeIndex() {
            return Math.max(0, java.util.Arrays.asList(MODES).indexOf(mode));
        }

        void showMenu(View anchor) {
            PopupMenu menu = new PopupMenu(activity, anchor);
            menu.getMenu().add(0, 1, 0, "Refresh");
            menu.getMenu().add(0, 2, 1, signedIn() ? "Sign in again" : "Sign in to pixiv.net");
            menu.getMenu().add(0, 3, 2, "Paste session cookie…");
            if (signedIn()) menu.getMenu().add(0, 4, 3, "Sign out of pixiv.net");
            menu.setOnMenuItemClickListener(item -> {
                switch (item.getItemId()) {
                    case 1: content.setRefreshing(true); reload(); break;
                    case 2: openSignIn(); break;
                    case 3: pasteCookie(); break;
                    case 4: signOut(); resetAll(); break;
                    default: break;
                }
                return true;
            });
            menu.show();
        }

        void setStatus(String message, boolean showSignIn) {
            status.setText(message);
            status.setVisibility(message == null ? View.GONE : View.VISIBLE);
            signInButton.setVisibility(showSignIn ? View.VISIBLE : View.GONE);
        }

        /** Fresh batch for the shown tab (pull down, ⋮ → Refresh). The list is swapped when it arrives. */
        void reload() {
            Feed f = feed();
            f.generation++;
            f.loading = false;
            f.exhausted = false;
            f.message = null;
            if (!signedIn()) {
                f.works.clear();
                f.seen.clear();
                content.setRefreshing(false);
                showFeed();
                return;
            }
            if (f.works.isEmpty()) setStatus("Loading…", false);
            loadMore(true);
        }

        /** After signing in or out: forget every tab. */
        void resetAll() {
            followed = null; // may be another account now
            FEEDS.clear();
            content.setRefreshing(false);
            showFeed();
        }

        void loadMore() {
            loadMore(false);
        }

        void loadMore(final boolean replace) {
            final Feed f = feed();
            if (f.loading || f.exhausted || !signedIn()) return;
            f.loading = true;
            final int gen = f.generation;
            final String m = f.mode;
            final boolean unfollowed = m.startsWith(UNFOLLOWED);
            // "unfollowed" = all, "unfollowed_r18" / "unfollowed_safe" = that feed, minus followed artists.
            final String apiMode = !unfollowed ? m : m.equals(UNFOLLOWED) ? "all" : m.substring(UNFOLLOWED.length() + 1);
            FEED.execute(() -> {
                List<Work> batch = null;
                String error = null;
                try {
                    // Follow list: once an hour, or on a pull-to-refresh of this tab (you may have followed someone).
                    if (unfollowed && (followed == null || replace
                            || System.currentTimeMillis() - followedAt > 60 * 60 * 1000L)) {
                        followed = fetchFollowing(userAgent);
                        followedAt = System.currentTimeMillis();
                    }
                    batch = fetchDiscovery(apiMode, userAgent);
                } catch (Throwable t) {
                    Log.w(TAG, "discovery", t);
                    error = t.getMessage();
                }
                final List<Work> result = batch;
                final String err = error;
                MAIN.post(() -> {
                    if (gen != f.generation) return;
                    f.loading = false;
                    final Page page = current;
                    boolean shown = page != null && FEEDS.get(page.mode) == f;
                    if (replace && shown) page.content.setRefreshing(false);
                    if (result == null) {
                        if (f.works.isEmpty()) {
                            f.message = "Couldn't load pixiv.net Discovery (" + err + ").\n"
                                    + "Pull down to retry, or sign in again from ⋮.";
                            f.exhausted = true;
                        } else if (shown) {
                            Toast.makeText(activity, "Couldn't load: " + err, Toast.LENGTH_SHORT).show();
                        }
                        if (shown) page.showFeed();
                        return;
                    }
                    if (replace) {
                        f.works.clear();
                        f.seen.clear();
                    }
                    int fresh = 0;
                    int added = 0;
                    Set<String> skip = unfollowed ? followed : null;
                    boolean hideAi = AiFilterConfig.getHideCompletely(activity);
                    for (Work w : result) {
                        if (!f.seen.add(w.id)) continue;
                        fresh++;
                        if (skip != null && skip.contains(w.userId)) continue;
                        if (hideAi && AiDetectionHelper.isFlagged(activity, w.info)) continue;
                        f.works.add(w);
                        added++;
                    }
                    if (fresh == 0) f.exhausted = true;
                    // A batch that was nearly all followed artists can't fill the screen to trigger the next one.
                    boolean more = !f.exhausted && added < 12;
                    if (f.works.isEmpty()) {
                        f.message = "r18".equals(apiMode)
                                ? "No R-18 works. Turn on R-18 in pixiv.net → Settings → Viewing restrictions, "
                                        + "then pull down to refresh."
                                : unfollowed ? "Only artists you already follow came up. Pull down to refresh."
                                : "No works found. Pull down to refresh.";
                    }
                    if (shown) {
                        page.showFeed();
                        if (replace) page.grid.setSelection(0);
                        if (more) MAIN.post(page::loadMore);
                    }
                });
            });
        }

        void toggleBookmark(final Work work) {
            if (work.bookmarkBusy) return;
            final boolean wasLiked = work.bookmarkId != null;
            work.bookmarkBusy = true;
            work.bookmarkId = wasLiked ? null : "liked"; // show the new state right away
            adapter.notifyDataSetChanged();
            IMAGES.execute(() -> {
                String error = null;
                try {
                    if (wasLiked) deleteBookmark(activity, work.id);
                    else addBookmark(activity, work.id);
                } catch (Throwable t) {
                    Log.w(TAG, "bookmark", t);
                    error = t.getMessage();
                }
                final String err = error;
                MAIN.post(() -> {
                    work.bookmarkBusy = false;
                    if (err != null) {
                        work.bookmarkId = wasLiked ? "liked" : null;
                        Toast.makeText(activity, "Bookmark failed: " + err, Toast.LENGTH_LONG).show();
                    }
                    adapter.notifyDataSetChanged();
                });
            });
        }

        void openSignIn() {
            final WebView web = new WebView(activity);
            WebSettings settings = web.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            CookieManager.getInstance().setAcceptCookie(true);
            CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
            final Dialog[] holder = new Dialog[1];
            web.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String scheme = request.getUrl().getScheme();
                    // Stay in the WebView; never hand pixiv:// or intent:// links to other apps.
                    return !"https".equals(scheme) && !"http".equals(scheme);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (holder[0] != null && signedIn()) {
                        CookieManager.getInstance().flush();
                        holder[0].dismiss();
                    }
                }
            });
            TextView note = text(13, secondaryText, false);
            note.setText("Sign in with your pixiv ID / email and password. Google and Apple sign-in don't work "
                    + "inside the app. The session is only sent to www.pixiv.net.");
            note.setPadding(dp(16), 0, dp(16), dp(8));
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(note);
            box.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            holder[0] = openDialog("pixiv.net sign-in", box);
            holder[0].setOnDismissListener(d -> {
                web.destroy();
                resetAll();
            });
            web.loadUrl(LOGIN_URL);
        }

        void pasteCookie() {
            final EditText input = new EditText(activity);
            input.setHint("12345678_AbCdEf…");
            input.setSingleLine(true);
            FrameLayout wrap = new FrameLayout(activity);
            wrap.setPadding(dp(20), dp(8), dp(20), 0);
            wrap.addView(input);
            new AlertDialog.Builder(activity)
                    .setTitle("PHPSESSID cookie")
                    .setMessage("From a browser signed in to pixiv.net: the value of the PHPSESSID cookie.")
                    .setView(wrap)
                    .setPositiveButton("Save", (d, w) -> {
                        String value = input.getText().toString().trim();
                        if (value.startsWith("PHPSESSID=")) value = value.substring("PHPSESSID=".length());
                        if (!value.matches("\\d+_[A-Za-z0-9]+")) {
                            Toast.makeText(activity, "That doesn't look like a PHPSESSID value",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        setSession(value);
                                resetAll();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }

        final class Adapter extends BaseAdapter {
            @Override
            public int getCount() {
                return works.size();
            }

            @Override
            public Object getItem(int position) {
                return works.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public int getViewTypeCount() {
                return 2;
            }

            @Override
            public int getItemViewType(int position) {
                return nativeBroken || works.get(position).nativeWork == null ? 0 : 1;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                if (getItemViewType(position) == 1) {
                    try {
                        return nativeCell(works.get(position), convertView);
                    } catch (Throwable t) {
                        Log.e(TAG, "native thumbnail", t);
                        nativeBroken = true;
                    }
                }
                Cell cell;
                if (convertView == null || !(convertView.getTag() instanceof Cell)) {
                    cell = new Cell();
                    convertView = cell.root;
                    convertView.setTag(cell);
                } else {
                    cell = (Cell) convertView.getTag();
                }
                cell.bind(works.get(position));
                return convertView;
            }
        }

        /** pixiv's own thumbnail view. Its heart, and the double tap, work as on every other pixiv list. */
        View nativeCell(Work work, View old) throws Exception {
            SquareFrame root = old instanceof SquareFrame ? (SquareFrame) old : new SquareFrame(activity);
            if (root.getChildCount() == 0) {
                root.addView(NativeWork.thumbnail(activity), new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            View thumbnail = root.getChildAt(0);
            NativeWork.bind(thumbnail, work.nativeWork);
            thumbnail.setOnClickListener(v -> openWork(activity, work.id));
            thumbnail.setOnLongClickListener(v -> {
                showWorkMenu(v, work.id);
                return true;
            });
            return root;
        }

        /** Saving needs the original files, which pixiv.net's list doesn't have: ask the app API for the full work. */
        void showWorkMenu(View thumbnail, String id) {
            IMAGES.execute(() -> {
                try {
                    Object work = NativeWork.create(new JSONObject(
                            appApi(activity, "GET", "v1/illust/detail?illust_id=" + id, null)).getJSONObject("illust"));
                    MAIN.post(() -> {
                        try {
                            if (thumbnail.isAttachedToWindow()) NativeWork.showMenu(thumbnail, work);
                        } catch (Throwable t) {
                            Log.e(TAG, "menu", t);
                        }
                    });
                } catch (Throwable t) {
                    Log.w(TAG, "menu", t);
                    MAIN.post(() -> Toast.makeText(activity, "Couldn't open the menu: " + t.getMessage(),
                            Toast.LENGTH_SHORT).show());
                }
            });
        }

        /** Plain copy of pixiv's thumbnail cell (feature_commonlist_view_thumbnail): image, page count, heart. */
        final class Cell {
            final FrameLayout root;
            final ImageView image;
            final TextView pages;
            final ImageView heart;
            Work work;

            Cell() {
                root = new FrameLayout(activity);
                image = new SquareImageView(activity);
                image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                image.setBackgroundColor(placeholder);
                root.addView(image, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));

                pages = text(12, chipText, true);
                pages.setBackgroundColor(chipBackground);
                pages.setPadding(dp(8), dp(6), dp(8), dp(6));
                pages.setGravity(Gravity.CENTER_VERTICAL);
                if (icMultiple != 0) {
                    android.graphics.drawable.Drawable icon = activity.getDrawable(icMultiple);
                    if (icon != null) {
                        icon = icon.mutate();
                        icon.setTint(chipText);
                        pages.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
                        pages.setCompoundDrawablePadding(dp(4));
                    }
                }
                root.addView(pages, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END));

                heart = new ImageView(activity);
                heart.setScaleType(ImageView.ScaleType.CENTER);
                heart.setPadding(dp(6), dp(6), dp(6), dp(6));
                heart.setOnClickListener(v -> {
                    if (work != null) toggleBookmark(work);
                });
                root.addView(heart, new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.BOTTOM | Gravity.END));

                image.setOnClickListener(v -> {
                    final Work tapped = work;
                    if (tapped == null) return;
                    DoubleTapBookmarkPatch.tap(tapped.id, () -> openWork(activity, tapped.id), () -> {
                        if (tapped.bookmarkId == null) toggleBookmark(tapped);
                        int[] at = new int[2];
                        root.getLocationOnScreen(at);
                        DoubleTapBookmarkPatch.pop(root, at[0] + root.getWidth() / 2f, at[1] + root.getHeight() / 2f);
                    });
                });
            }

            void bind(Work w) {
                work = w;
                loadThumb(image, w.thumb);
                AiUiHelper.onWebThumbnailBound(root, w.info);
                if (w.pages > 1) {
                    pages.setText(String.valueOf(w.pages));
                    pages.setVisibility(View.VISIBLE);
                } else {
                    pages.setVisibility(View.GONE);
                }
                boolean liked = w.bookmarkId != null;
                if (liked && icLiked != 0) {
                    heart.setImageResource(icLiked);
                    heart.setColorFilter(likeColor);
                } else if (icLike != 0) {
                    heart.setImageResource(icLike);
                    heart.clearColorFilter();
                } else {
                    heart.setImageDrawable(null);
                }
            }
        }
    }
}

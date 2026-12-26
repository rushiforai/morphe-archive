package app.morphe.extension.syncforreddit.ui.previews;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.api.RedditCredentials;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.haptics.Haptics;

/**
 * Sliding through a gallery while holding it to peek.
 *
 * <p>Sync's peek of a Reddit gallery shows the post's preview, which is the first picture, and
 * nothing else; every move of the held finger is swallowed until it lifts. Here the gallery is
 * asked of Reddit as the peek opens, and the finger moving right steps through its pictures, one
 * per {@link #STEP_DP} travelled, back again moving left. A small label over the foot of the
 * picture says which picture this is and which way to slide. Where there is no room to the
 * right of the finger, as with a thumbnail at the right of a row, the slide is down or up.
 *
 * <p>Nothing changes where the post is not a gallery, where the gallery holds one picture, or
 * where the switch is off; Sync's own peek is left exactly as it was.
 */
public final class AlbumPeek {
    private AlbumPeek() {}

    public static final String KEY = "sync_up_peek_album_swipe";

    /** How far the finger travels for each picture, at most and at least. */
    private static final float STEP_DP = 48;
    private static final float LEAST_STEP_DP = 20;

    /** Which way the finger slides to go forward: right, down, or up. */
    private static final int RIGHT = 0, DOWN = 1, UP = 2;

    /** Sync's kind for a Reddit gallery. */
    private static final int GALLERY = 10;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORK = Executors.newFixedThreadPool(3);

    /** Where the finger went down, which the peek opened under. */
    private static float downX = Float.NaN;
    private static float downY = Float.NaN;

    /** Which way forward is for this peek, and how far each picture is. */
    private static int way = RIGHT;
    private static float step;
    private static boolean slid;

    /** The peek being slid through, and what is known about it. Only ever touched on main. */
    private static WeakReference<Object> peek = new WeakReference<>(null);
    @Nullable private static WeakReference<ImageView> image;
    @Nullable private static WeakReference<TextView> label;
    @Nullable private static List<String> pictures;
    private static final Map<Integer, Bitmap> LOADED = new HashMap<>();
    private static int showing;
    private static int generation;

    public static boolean isPatchIncluded() {
        return false;
    }

    /** Asked as Sync's peek works out what to show, with the post being peeked at. */
    public static void opened(Object fragment, xa.d post) {
        try {
            if (!isPatchIncluded() || !SyncUpSettings.flag(KEY, true)) return;
            forget();
            if (post == null || post.Y0() != GALLERY) return;
            String id = post.U();
            if (id == null || !id.matches("[a-z0-9]+")) return;
            ImageView view = field(fragment, "mImageView", ImageView.class);
            if (view == null) return;
            peek = new WeakReference<>(fragment);
            image = new WeakReference<>(view);
            int mine = ++generation;
            WORK.execute(() -> {
                List<String> found = galleryOf(id);
                MAIN.post(() -> {
                    if (mine != generation || found == null || found.size() < 2) return;
                    pictures = found;
                    showing = 0;
                    chooseTheWay(view, found.size());
                    label(fragment, view);
                    for (int at = 0; at < found.size(); at++) {
                        load(at, mine);
                    }
                });
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "album peek: could not open" + ": " + ex);
        }
    }

    /** Asked with every touch the screen is given, before Sync sees it. */
    public static void touched(Activity activity, MotionEvent event) {
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = event.getX();
                downY = event.getY();
                return;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (pictures != null) {
                    // Sliding down can end over the peek's buttons along the foot, and Sync acts
                    // on whichever is under the finger as it lifts. Once the finger has been
                    // sliding through pictures, the lift counts where the finger went down.
                    if (slid && way != RIGHT) event.setLocation(downX, downY);
                    forget();
                }
                return;
            }
            List<String> all = pictures;
            if (all == null || action != MotionEvent.ACTION_MOVE || Float.isNaN(downX)) return;
            float moved = way == RIGHT ? event.getX() - downX
                    : way == DOWN ? event.getY() - downY : downY - event.getY();
            int at = (int) Math.floor(moved / step);
            at = Math.max(0, Math.min(all.size() - 1, at));
            if (at != showing) {
                showing = at;
                slid = true;
                show(at);
                ImageView view = image != null ? image.get() : null;
                Haptics.perform(view, Haptics.TICK, Haptics.PEEK);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "album peek: could not follow the finger" + ": " + ex);
        }
    }

    private static void forget() {
        generation++;
        pictures = null;
        slid = false;
        LOADED.clear();
        showing = 0;
        peek = new WeakReference<>(null);
        image = null;
        label = null;
    }

    private static void show(int at) {
        ImageView view = image != null ? image.get() : null;
        Bitmap bitmap = LOADED.get(at);
        if (view != null && bitmap != null) view.setImageBitmap(bitmap);
        TextView words = label != null ? label.get() : null;
        List<String> all = pictures;
        if (words != null && all != null) words.setText(says(at, all.size()));
    }

    /**
     * Right where there is room to the right for the whole gallery, or at least a third of the
     * screen; otherwise down or up, whichever has more room. A preview at the right of the
     * screen (a thumbnail in List view) leaves the finger nowhere to go right. Each picture is
     * then as far apart as the room allows, within limits.
     */
    private static void chooseTheWay(View view, int count) {
        android.util.DisplayMetrics screen = view.getResources().getDisplayMetrics();
        float most = STEP_DP * screen.density;
        float least = LEAST_STEP_DP * screen.density;
        float needed = most * (count - 1);
        float right = screen.widthPixels - downX;
        float below = screen.heightPixels - downY;
        float above = downY;
        float room;
        if (right >= needed || right >= screen.widthPixels / 3f) {
            way = RIGHT;
            room = right;
        } else if (below >= above) {
            way = DOWN;
            room = below;
        } else {
            way = UP;
            room = above;
        }
        step = Math.max(least, Math.min(most, room * 0.9f / Math.max(1, count - 1)));
    }

    private static String says(int at, int of) {
        String back = way == RIGHT ? "\u2039 " : way == DOWN ? "\u2191 " : "\u2193 ";
        String on = way == RIGHT ? "\u203A" : way == DOWN ? "\u2193" : "\u2191";
        return (at > 0 ? back : "") + (at + 1) + " / " + of
                + (at < of - 1 ? (at == 0 ? "   slide " + on : " " + on) : "");
    }

    /** The label over the foot of the picture, added to the peek's own root. */
    private static void label(Object fragment, ImageView view) {
        RelativeLayout root = field(fragment, "mRootView", RelativeLayout.class);
        List<String> all = pictures;
        if (root == null || all == null) return;
        float density = view.getResources().getDisplayMetrics().density;
        TextView words = new TextView(view.getContext());
        words.setTextColor(0xFFFFFFFF);
        words.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        words.setGravity(Gravity.CENTER);
        int across = Math.round(10 * density);
        int down = Math.round(4 * density);
        words.setPadding(across, down, across, down);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(0x99000000);
        pill.setCornerRadius(100 * density);
        words.setBackground(pill);
        words.setText(says(0, all.size()));
        RelativeLayout.LayoutParams at = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        // Over the top of the picture: the peek's own buttons run along its foot.
        if (view.getId() != View.NO_ID) {
            at.addRule(RelativeLayout.ALIGN_TOP, view.getId());
        }
        at.addRule(RelativeLayout.CENTER_HORIZONTAL);
        at.topMargin = Math.round(12 * density);
        root.addView(words, at);
        words.setAlpha(0f);
        words.animate().alpha(1f).setDuration(150).start();
        label = new WeakReference<>(words);
    }

    private static void load(int at, int mine) {
        List<String> all = pictures;
        ImageView view = image != null ? image.get() : null;
        if (all == null || view == null) return;
        String address = all.get(at);
        int wide = Math.max(320, view.getResources().getDisplayMetrics().widthPixels);
        WORK.execute(() -> {
            Bitmap bitmap = fetch(address, wide);
            MAIN.post(() -> {
                if (mine != generation || bitmap == null) return;
                LOADED.put(at, bitmap);
                if (at == showing && at != 0) show(at);
            });
        });
    }

    @Nullable
    private static Bitmap fetch(String address, int wide) {
        try {
            byte[] bytes = read(address, null);
            if (bytes == null) return null;
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 1;
            while (bounds.outWidth / (options.inSampleSize * 2) >= wide) options.inSampleSize *= 2;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "album peek: could not fetch a picture" + ": " + ex);
            return null;
        }
    }

    /** The gallery's pictures in order, each at the size nearest a screen's width. */
    @Nullable
    static List<String> galleryOf(String id) {
        try {
            String authorization = RedditCredentials.authorization();
            if (authorization == null) return null;
            // The post's own thread, with as little of the thread as Reddit will send: api/info
            // answers 403 to the app's credentials.
            byte[] answer = read("https://oauth.reddit.com/comments/" + id
                    + "?raw_json=1&limit=1&depth=1", authorization);
            if (answer == null) return null;
            JSONArray children = new JSONArray(new String(answer, "UTF-8")).getJSONObject(0)
                    .getJSONObject("data").getJSONArray("children");
            if (children.length() == 0) return null;
            JSONObject post = children.getJSONObject(0).getJSONObject("data");
            if (!post.has("gallery_data")) {
                JSONArray parents = post.optJSONArray("crosspost_parent_list");
                if (parents != null && parents.length() > 0) post = parents.getJSONObject(0);
            }
            return picturesIn(post);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "album peek: could not read the gallery" + ": " + ex);
            return null;
        }
    }

    @Nullable
    static List<String> picturesIn(JSONObject post) throws Exception {
        JSONObject data = post.optJSONObject("gallery_data");
        JSONObject meta = post.optJSONObject("media_metadata");
        if (data == null || meta == null) return null;
        JSONArray items = data.getJSONArray("items");
        List<String> found = new ArrayList<>();
        for (int at = 0; at < items.length(); at++) {
            JSONObject entry = meta.optJSONObject(items.getJSONObject(at).optString("media_id"));
            String address = entry == null ? null : stillOf(entry);
            if (address != null) found.add(address);
        }
        return found;
    }

    /** A still of the picture about a screen wide: a preview size, or the picture itself. */
    @Nullable
    private static String stillOf(JSONObject entry) {
        JSONArray sizes = entry.optJSONArray("p");
        String best = null;
        if (sizes != null) {
            for (int at = 0; at < sizes.length(); at++) {
                JSONObject size = sizes.optJSONObject(at);
                if (size == null) continue;
                best = size.optString("u", best);
                if (size.optInt("x") >= 960) break;
            }
        }
        if (best == null) {
            JSONObject source = entry.optJSONObject("s");
            if (source != null && source.has("u")) best = source.optString("u");
        }
        return best == null || best.isEmpty() ? null : best.replace("&amp;", "&");
    }

    @Nullable
    private static byte[] read(String address, @Nullable String authorization) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(8000);
            String agent = RedditCredentials.userAgent();
            if (agent != null) connection.setRequestProperty("User-Agent", agent);
            if (authorization != null) connection.setRequestProperty("Authorization", authorization);
            if (connection.getResponseCode() != 200) return null;
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[16384];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                return out.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    @Nullable
    private static <T> T field(Object owner, String name, Class<T> type) {
        for (Class<?> on = owner.getClass(); on != null; on = on.getSuperclass()) {
            try {
                Field field = on.getDeclaredField(name);
                field.setAccessible(true);
                Object value = field.get(owner);
                return type.isInstance(value) ? type.cast(value) : null;
            } catch (NoSuchFieldException ignored) {
                // Further up.
            } catch (Throwable ex) {
                return null;
            }
        }
        return null;
    }
}

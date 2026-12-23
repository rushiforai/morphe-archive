package app.morphe.extension.syncforreddit.ui.flair;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.util.LruCache;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;

/**
 * Draws the emoji in a subreddit's flairs as the pictures they stand for, in the list the Flairs
 * chip opens, whether it is a sheet or a dropdown.
 *
 * <p>Reddit writes a flair made of emoji and words as codes, {@code :cat3: CATS :cat1:}, and
 * Sync drew the codes. {@code FlairListPatch} notes which picture each code stands for as it
 * answers the list; here each code a row's words hold is covered by its picture, fetched once
 * and kept. The characters stay as they were, so a tap still searches Reddit by the flair's own
 * text, which is how Reddit stores it.
 *
 * @noinspection unused
 */
public final class FlairEmoji {
    private FlairEmoji() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    private static final Pattern CODE = Pattern.compile(":[A-Za-z0-9_\\-+]+:");

    /** Each subreddit's emoji, by code, as the flair lists named them. */
    private static final Map<String, Map<String, String>> pictures = new HashMap<>();

    private static final LruCache<String, Bitmap> fetched = new LruCache<>(200);
    private static final Set<String> fetching = new HashSet<>();
    private static final ExecutorService loader = Executors.newFixedThreadPool(3);
    private static final Handler main = new Handler(Looper.getMainLooper());

    /** The subreddit last found to use no post flairs, and when, for the sheet to say so. */
    @Nullable private static volatile String without;
    private static volatile long withoutAt;

    /** Called by the flair list where a subreddit has no flairs to list. */
    public static void noFlairs(String subreddit) {
        without = subreddit;
        withoutAt = android.os.SystemClock.uptimeMillis();
    }

    /**
     * What the flair list says where it could not load: that the subreddit uses no post flairs
     * where that is why, and Sync's own words otherwise.
     */
    public static String couldNotLoad(String sync) {
        String subreddit = without;
        if (subreddit != null && android.os.SystemClock.uptimeMillis() - withoutAt < 30_000) {
            without = null;
            return "r/" + subreddit + "'s posts carry no flairs";
        }
        return sync;
    }

    /** Called by the flair list as it answers: which picture this subreddit's code stands for. */
    public static synchronized void note(String subreddit, String code, String picture) {
        Map<String, String> own = of(subreddit);
        if (own == null) own = new HashMap<>();
        if (picture.equals(own.get(code))) return;
        own.put(code, picture);
        pictures.put(subreddit, own);
        // Kept: Sync keeps the list itself for an hour and reads it back without asking Reddit,
        // so after a restart nothing would say which picture a code stands for. Public picture
        // addresses, in a file of ours that no backup carries.
        try {
            android.content.SharedPreferences kept = kept();
            if (kept != null) {
                kept.edit().putString(subreddit, new org.json.JSONObject(own).toString()).apply();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "flairs: could not keep the emoji: " + ex);
        }
    }

    @Nullable
    private static synchronized Map<String, String> of(String subreddit) {
        Map<String, String> own = pictures.get(subreddit);
        if (own == null) {
            try {
                android.content.SharedPreferences kept = kept();
                String saved = kept == null ? null : kept.getString(subreddit, null);
                if (saved != null) {
                    org.json.JSONObject json = new org.json.JSONObject(saved);
                    own = new HashMap<>();
                    java.util.Iterator<String> codes = json.keys();
                    while (codes.hasNext()) {
                        String code = codes.next();
                        own.put(code, json.getString(code));
                    }
                    pictures.put(subreddit, own);
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "flairs: could not read the kept emoji: " + ex);
            }
        }
        return own == null ? null : new HashMap<>(own);
    }

    @Nullable
    private static android.content.SharedPreferences kept() {
        android.content.Context context = app.morphe.extension.shared.Utils.getContext();
        return context == null ? null
                : context.getSharedPreferences("sync_up_flair_emoji", android.content.Context.MODE_PRIVATE);
    }

    /** Called as one of Sync's sheets is given its view: the flair list is watched. */
    public static void watch(Object sheet, @Nullable View view) {
        if (view == null || !isPatchIncluded()) return;
        try {
            Object title = sheet.getClass().getMethod("getTitle").invoke(sheet);
            if (!(title instanceof String) || !((String) title).endsWith(" post flair")) return;
            String subreddit = ((String) title).substring(0, ((String) title).length()
                    - " post flair".length()).trim().toLowerCase(Locale.ROOT);
            View root = view.getRootView();
            root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (!root.isAttachedToWindow()) {
                        root.getViewTreeObserver().removeOnPreDrawListener(this);
                        return true;
                    }
                    Map<String, String> own = of(subreddit);
                    if (own != null && !own.isEmpty()) dress(root, own);
                    return true;
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "flairs: could not watch the flair list: " + ex);
        }
    }

    private static void dress(View view, Map<String, String> own) {
        if (view instanceof TextView) {
            dressText((TextView) view, own);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) dress(group.getChildAt(at), own);
    }

    /** Covers each known code in the words with its picture, once the picture is to hand. */
    private static void dressText(TextView text, Map<String, String> own) {
        CharSequence words = text.getText();
        if (words == null || words.length() < 3 || words.toString().indexOf(':') < 0) return;
        Matcher codes = CODE.matcher(words);
        SpannableString dressed = null;
        boolean changed = false;
        int size = Math.round(text.getTextSize() * 1.15f);
        while (codes.find()) {
            String picture = own.get(codes.group());
            if (picture == null) continue;
            if (words instanceof Spanned && ((Spanned) words).getSpans(codes.start(), codes.end(),
                    Picture.class).length > 0) {
                continue;
            }
            Bitmap bitmap = fetched.get(picture);
            if (bitmap == null) {
                fetch(picture, text);
                continue;
            }
            if (dressed == null) dressed = new SpannableString(words);
            Drawable drawn = new BitmapDrawable(text.getResources(), bitmap);
            int wide = bitmap.getHeight() == 0 ? size
                    : Math.round(size * bitmap.getWidth() / (float) bitmap.getHeight());
            drawn.setBounds(0, 0, wide, size);
            dressed.setSpan(new Picture(drawn), codes.start(), codes.end(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            changed = true;
        }
        if (changed) text.setText(dressed);
    }

    private static void fetch(String picture, TextView text) {
        synchronized (fetching) {
            if (!fetching.add(picture)) return;
        }
        loader.execute(() -> {
            Bitmap bitmap = null;
            try {
                HttpURLConnection connection =
                        (HttpURLConnection) new URL(picture).openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                try (InputStream in = connection.getInputStream()) {
                    bitmap = BitmapFactory.decodeStream(in);
                } finally {
                    connection.disconnect();
                }
            } catch (Exception ex) {
                Logger.printInfo(() -> "flairs: could not fetch an emoji: " + ex);
            }
            Bitmap got = bitmap;
            synchronized (fetching) {
                fetching.remove(picture);
            }
            if (got == null) return;
            fetched.put(picture, got);
            // Drawn on the next frame of the list.
            main.post(text::invalidate);
        });
    }

    /** An emoji drawn over its code, centered on the line, and known as ours. */
    private static final class Picture extends ImageSpan {
        Picture(Drawable drawn) {
            super(drawn, android.os.Build.VERSION.SDK_INT >= 29
                    ? ImageSpan.ALIGN_CENTER : ImageSpan.ALIGN_BASELINE);
        }
    }
}

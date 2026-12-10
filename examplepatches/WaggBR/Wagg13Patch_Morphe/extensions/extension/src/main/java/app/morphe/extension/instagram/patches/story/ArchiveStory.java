/*
 * Wagg13 stories bundle: "Archive current story" for the popup of the story tray's own avatar (long press).
 *
 * Archives the OLDEST active story of the logged account with Instagram's own routine
 * (X.0Fqz.A0A(Context, callback, UserSession, Media, X.06AK.A04, X.0LZU), the one behind the story
 * "..." menu: it posts media/<id>/only_me/ and shows its own error toast "archive_story_failed").
 * Own reel: ReelStore X.03sa.A03(session) -> map X.03sd.A00 -> X.03sm whose user is the logged user ->
 * list of com.instagram.model.reels.ReelItem (field A17 = Media).
 * Obfuscated names are those of Instagram 452.1.0.53.64 and are resolved reflectively: any mismatch is
 * logged (tag OpenPrimeProbe) and nothing happens. A cooldown keeps the user from firing many requests.
 */
package app.morphe.extension.wagg13.stories;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


@SuppressWarnings({"unchecked", "rawtypes"})
public final class ArchiveStory {
    private static final String TAG = "OpenPrimeProbe";
    public static final long COOLDOWN_MS = 8000L;
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static final Set<String> DONE = new HashSet<>();
    private static long lastAt = 0;

    private ArchiveStory() {}

    public static long cooldownLeft() {
        long left = COOLDOWN_MS - (System.currentTimeMillis() - lastAt);
        return Math.max(0, left);
    }

    /** Runs the archive of the oldest active own story. Call on the main thread. Returns false if on cooldown. */
    public static boolean run(Activity activity) {
        if (cooldownLeft() > 0) return false;
        lastAt = System.currentTimeMillis();
        appContext = activity.getApplicationContext();
        try {
            Class<?> sessionCls = Class.forName("com.instagram.common.session.UserSession");
            Object session = findSession(activity, sessionCls);
            if (session == null) {
                fail("session not found");
                return true;
            }
            Object media = oldestOwnStoryMedia(session, sessionCls);
            if (media == null) {
                toast(isPt() ? "Nenhum story ativo para arquivar" : "No active story to archive");
                lastAt = 0;
                return true;
            }
            String id = mediaId(media);
            Class<?> fqz = Class.forName("X.0Fqz");
            Object inst = fqz.getDeclaredField("A00").get(null);
            // 2nd parameter (X.09yU) is an optional success callback (null-checked by Instagram)
            Object cb = null;
            Class<?> feature = Class.forName("X.06AK");
            Object only = feature.getDeclaredField("A04").get(null);
            Method a0a = null;
            for (Method m : fqz.getDeclaredMethods()) {
                if (m.getName().equals("A0A") && m.getParameterTypes().length == 6
                        && m.getParameterTypes()[0] == Context.class) a0a = m;
            }
            if (a0a == null) {
                fail("X.0Fqz.A0A not found");
                return true;
            }
            a0a.setAccessible(true);
            a0a.invoke(inst, activity, cb, session, media, only, null);
            if (id != null) DONE.add(id);
            toast(isPt() ? "Arquivando story..." : "Archiving story...");
        } catch (Throwable t) {
            fail("archive failed: " + t + (t.getCause() != null ? " / " + t.getCause() : ""));
        }
        return true;
    }

    private static void toast(String text) {
        try {
            Context app = appContext;
            if (app != null) Toast.makeText(app, text, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    private static Context appContext;

    private static void fail(String why) {
        Log.w(TAG, "archive story: " + why);
        toast(isPt() ? "Não foi possível arquivar (veja o log)" : "Could not archive (see log)");
        lastAt = 0;
    }

    private static boolean isPt() {
        return java.util.Locale.getDefault().getLanguage().equals("pt");
    }

    private static Object findSession(Activity a, Class<?> sessionCls) {
        try {
            for (Class<?> c = a.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getParameterTypes().length == 0 && sessionCls.isAssignableFrom(m.getReturnType())) {
                        m.setAccessible(true);
                        Object o = m.invoke(a);
                        if (o != null) return o;
                    }
                }
                for (Field f : c.getDeclaredFields()) {
                    if (sessionCls.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object o = f.get(a);
                        if (o != null) return o;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "archive story: session lookup threw " + t);
        }
        return null;
    }

    private static Object field(Object o, String name) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static String mediaId(Object media) {
        try {
            Object m = field(media, "A04");
            return (String) field(m, "AAl");
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object oldestOwnStoryMedia(Object session, Class<?> sessionCls) throws Exception {
        Class<?> storeCls = Class.forName("X.03sa");
        Object store = storeCls.getDeclaredMethod("A03", sessionCls).invoke(null, session);
        Object sd = field(store, "A02");
        Map<?, ?> reels = (Map<?, ?>) field(sd, "A00");
        String myId = String.valueOf(field(session, "userId"));
        Object own = null;
        for (Object reel : new ArrayList<>(reels.values())) {
            try {
                Object holder = field(reel, "A0i");
                if (holder == null) continue;
                Object user = holder.getClass().getMethod("Dy7").invoke(holder);
                if (user == null) continue;
                Object uid = user.getClass().getMethod("A7J").invoke(user);
                if (myId.equals(String.valueOf(uid))) {
                    own = reel;
                    break;
                }
            } catch (Throwable ignored) {
            }
        }
        if (own == null) {
            Log.w(TAG, "archive story: own reel not found in ReelStore (" + reels.size() + " reels)");
            return null;
        }
        Class<?> itemCls = Class.forName("com.instagram.model.reels.ReelItem");
        List<?> items = null;
        // A0Z(session)/A0a(session) = the reel's ReelItem list (the A0V..A0Y getters are other lists)
        for (String n : new String[]{"A0Z", "A0a"}) {
            try {
                List<?> l = (List<?>) own.getClass().getMethod(n, sessionCls).invoke(own, session);
                if (l != null && !l.isEmpty() && itemCls.isInstance(l.get(0))) {
                    items = l;
                    break;
                }
            } catch (Throwable t) {
                Log.w(TAG, "archive story: " + n + " threw " + t);
            }
        }
        if (items == null) {
            for (String n : new String[]{"A0V", "A0W", "A0X", "A0Y"}) {
                try {
                    List<?> l = (List<?>) own.getClass().getMethod(n).invoke(own);
                    if (l != null && !l.isEmpty() && itemCls.isInstance(l.get(0))) {
                        items = l;
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (items == null) {
            Log.w(TAG, "archive story: own reel has no ReelItem list");
            return null;
        }
        Log.i(TAG, "archive story: own reel items=" + items.size());
        // stories are listed oldest first; skip the ones already archived from here
        for (Object item : items) {
            Object media = field(item, "A17");
            if (media == null) continue;
            String id = mediaId(media);
            if (id != null && DONE.contains(id)) continue;
            return media;
        }
        return null;
    }

    /**
     * The story ring of the avatar only disappears when the tray is reloaded. After a successful archive
     * (give the server a moment to apply it) pull the feed down once, exactly like a pull-to-refresh.
     */
    public static void refreshFeedLater(final Activity activity) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                View decor = activity.getWindow().getDecorView();
                int w = decor.getWidth(), h = decor.getHeight();
                if (w <= 0 || h <= 0 || activity.isFinishing()) return;
                final float x = w * 0.5f, y0 = h * 0.32f, y1 = h * 0.62f;
                final long t0 = SystemClock.uptimeMillis();
                final int steps = 14;
                send(decor, t0, t0, MotionEvent.ACTION_DOWN, x, y0);
                for (int i = 1; i <= steps; i++) {
                    final int k = i;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        long now = SystemClock.uptimeMillis();
                        send(decor, t0, now, MotionEvent.ACTION_MOVE, x, y0 + (y1 - y0) * k / steps);
                    }, i * 16L);
                }
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    send(decor, t0, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y1);
                    Log.i(TAG, "archive story: feed refresh gesture sent");
                }, (steps + 2) * 16L);
            } catch (Throwable t) {
                Log.w(TAG, "archive story: feed refresh failed " + t);
            }
        }, 2500);
    }

    private static void send(View decor, long down, long now, int action, float x, float y) {
        MotionEvent e = MotionEvent.obtain(down, now, action, x, y, 0);
        e.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
        try {
            decor.dispatchTouchEvent(e);
        } finally {
            e.recycle();
        }
    }
}

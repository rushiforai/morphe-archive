package app.template.extension;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Set;

/**
 * Prevents Google Photos black screen when opening a photo immediately after
 * capture
 * by deferring the REVIEW intent until in-progress HDR+ processing completes.
 */
public final class PixelCamPhotosReviewHelper {

    private static final String TAG = "PixelCamPhotosReview";
    private static final long POLL_INTERVAL_MS = 150L;
    private static final int MAX_POLL_COUNT = 80; // 12 seconds max

    private static volatile boolean sPendingLaunch;
    private static Toast sActiveToast;

    private PixelCamPhotosReviewHelper() {
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException(cls.getName() + "." + name);
    }

    /**
     * Called at the entry of Liho;.b(Lj$/util/Optional;)V.
     * Returns true if the target photo is still processing (launch deferred), false
     * to proceed immediately.
     */
    public static boolean shouldDeferLaunch(Object iho, Object optional) {
        if (iho == null) {
            return false;
        }
        try {
            Method isLaunchingMethod = findMethod(iho.getClass(), "c");
            if (Boolean.TRUE.equals(isLaunchingMethod.invoke(iho))) {
                return false;
            }

            if (!isTargetInProgress(iho, optional)) {
                return false;
            }

            if (sPendingLaunch) {
                return true;
            }

            final Activity activity = (Activity) findField(iho.getClass(), "h").get(iho);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return false;
            }

            Log.i(TAG, "Deferring Photos launch while HDR+ finishes");
            sPendingLaunch = true;
            cancelToast();
            sActiveToast = Toast.makeText(activity, "Processing photo\u2026", Toast.LENGTH_SHORT);
            sActiveToast.show();

            final Handler handler = new Handler(Looper.getMainLooper());
            final int[] attempts = { 0 };

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus()) {
                            cancelToast();
                            sPendingLaunch = false;
                            return;
                        }
                        attempts[0]++;
                        if (isTargetInProgress(iho, optional) && attempts[0] < MAX_POLL_COUNT) {
                            handler.postDelayed(this, POLL_INTERVAL_MS);
                            return;
                        }

                        cancelToast();
                        sPendingLaunch = false;
                        Log.i(TAG, "HDR+ finished (attempts=" + attempts[0] + "), launching Photos");
                        if (optional != null) {
                            Method launchMethod = findMethod(iho.getClass(), "b", optional.getClass());
                            launchMethod.invoke(iho, optional);
                        }
                    } catch (Throwable t) {
                        cancelToast();
                        sPendingLaunch = false;
                        Log.e(TAG, "Deferred launch failed", t);
                    }
                }
            }, POLL_INTERVAL_MS);

            return true;
        } catch (Throwable t) {
            Log.e(TAG, "shouldDeferLaunch error", t);
            return false;
        }
    }

    private static void cancelToast() {
        Toast toast = sActiveToast;
        if (toast != null) {
            toast.cancel();
            sActiveToast = null;
        }
    }

    private static boolean isTargetInProgress(Object iho, Object optional) throws Exception {
        if (optional != null) {
            Method isPresent = findMethod(optional.getClass(), "isPresent");
            if (Boolean.TRUE.equals(isPresent.invoke(optional))) {
                Object ling = findMethod(optional.getClass(), "get").invoke(optional);
                if (ling != null) {
                    return findField(ling.getClass(), "d").getBoolean(ling);
                }
            }
        }

        Object wfm = findField(iho.getClass(), "c").get(iho);
        if (wfm == null) {
            return false;
        }
        Object fxn = findMethod(wfm.getClass(), "a").invoke(wfm);
        if (fxn == null) {
            return false;
        }
        if (Boolean.TRUE.equals(findMethod(fxn.getClass(), "n").invoke(fxn))) {
            return false;
        }

        Object mzp = findField(iho.getClass(), "q").get(iho);
        Set<?> hiddenShots = (mzp != null) ? (Set<?>) findField(mzp.getClass(), "a").get(mzp) : null;

        Iterator<?> it = (Iterator<?>) findMethod(fxn.getClass(), "iterator").invoke(fxn);
        while (it.hasNext()) {
            Object fxi = it.next();
            if (fxi == null) {
                continue;
            }
            Object fxj = findMethod(fxi.getClass(), "a").invoke(fxi);
            if (fxj == null) {
                continue;
            }
            boolean inProgress = Boolean.TRUE.equals(findMethod(fxj.getClass(), "k").invoke(fxj));
            if (!inProgress) {
                return false;
            }
            Object shotId = findMethod(fxj.getClass(), "d").invoke(fxj);
            if (shotId != null && hiddenShots != null && hiddenShots.contains(shotId)) {
                continue;
            }
            return true;
        }
        return false;
    }
}
